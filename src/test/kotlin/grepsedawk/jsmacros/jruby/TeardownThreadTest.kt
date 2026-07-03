package grepsedawk.jsmacros.jruby

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class TeardownThreadTest {

    companion object {
        // Boot+terminate one runtime so JRuby class-loading is warm; then the only cost left in
        // an unused-context close is the wasteful Ruby.newInstance the guard is meant to skip,
        // keeping the timing assertion order-independent.
        @JvmStatic
        @BeforeAll
        fun warmJRuby() {
            InteropRig().use { it.eval("1 + 1") }
        }
    }

    private fun waitUntilDead(thread: Thread, deadlineMs: Long): Boolean {
        val end = System.currentTimeMillis() + deadlineMs
        while (System.currentTimeMillis() < end) {
            if (!thread.isAlive) return true
            Thread.sleep(10)
        }
        return !thread.isAlive
    }

    // A CPU-bound Ruby loop is the rosegold idiom; closing the context must stop it.
    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    fun closingContextStopsCpuBoundRubyThread() {
        InteropRig().use { rig ->
            rig.eval(
                """
                ${'$'}started = false
                ${'$'}t = Thread.new { ${'$'}started = true; i = 0; while true; i += 1; end }
                sleep 0.01 until ${'$'}started
                ${'$'}native = ${'$'}t.to_java.getNativeThread
                """.trimIndent()
            )
            val native = rig.eval("\$native") as Thread?
            assertNotNull(native, "should have captured the native thread")
            assertTrue(native!!.isAlive, "thread should be alive before teardown")

            rig.ctx.closeContext()

            assertTrue(
                waitUntilDead(native, 5_000),
                "CPU-bound Ruby thread should be dead after closeContext()"
            )
        }
    }

    // Teardown must never hang even on a busy thread: the bounded join has a deadline.
    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    fun closingContextCompletesPromptlyEvenWithBusyThread() {
        InteropRig().use { rig ->
            rig.eval(
                """
                ${'$'}started = false
                ${'$'}t = Thread.new { ${'$'}started = true; i = 0; while true; i += 1; end }
                sleep 0.01 until ${'$'}started
                """.trimIndent()
            )
            val start = System.currentTimeMillis()
            rig.ctx.closeContext()
            val elapsed = System.currentTimeMillis() - start
            assertTrue(
                elapsed < 3_000,
                "closeContext() must complete promptly (bounded join), took ${elapsed}ms"
            )
        }
    }

    // A foreign host thread (e.g. the Minecraft render thread) that runs a script callback gets
    // adopted by JRuby and stays registered in the ThreadService. Closing the context must NOT
    // interrupt it: the host owns that thread and a stray interrupt detonates later in the client.
    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    fun closingContextDoesNotInterruptAdoptedForeignThread() {
        InteropRig().use { rig ->
            val adopted = CountDownLatch(1)
            val stop = AtomicBoolean(false)
            val sawInterrupt = AtomicBoolean(false)

            val foreign = Thread {
                // Executing Ruby on this thread makes JRuby adopt it, mirroring a script callback
                // dispatched onto the render thread via FWrapper.
                rig.container.runScriptlet("1 + 1")
                adopted.countDown()
                while (!stop.get()) {
                    if (Thread.currentThread().isInterrupted) sawInterrupt.set(true)
                    // A stray interrupt lands as InterruptedException in the interruptible wait
                    // (the same class of wait that corrupts the client); catching it here keeps
                    // the flag-clearing throw from hiding the interrupt from the assertion.
                    try {
                        Thread.sleep(5)
                    } catch (_: InterruptedException) {
                        sawInterrupt.set(true)
                    }
                }
                if (Thread.currentThread().isInterrupted) sawInterrupt.set(true)
            }
            foreign.start()
            assertTrue(adopted.await(10, TimeUnit.SECONDS), "foreign thread should have run Ruby")

            rig.ctx.closeContext()
            // closeContext's core wave interrupts the bound caller (this thread) by design;
            // clear that expected flag so it can't be confused with the sweep's stray interrupt
            // of the adopted foreign thread, which is what this test is about.
            Thread.interrupted()

            Thread.sleep(200)
            stop.set(true)
            foreign.join(5_000)

            assertFalse(
                sawInterrupt.get(),
                "adopted foreign (host-owned) thread must not be interrupted by closeContext()"
            )
        }
    }

    // Closing a context whose script never ran must not force-boot a runtime. With JRuby warmed
    // (see @BeforeAll), booting a fresh runtime still costs ~200ms+, while the guarded skip is
    // ~1ms; 100ms cleanly separates them.
    @Test
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    fun closingUnusedContextDoesNotForceBootRuntime() {
        InteropRig().use { rig ->
            assertFalse(
                rig.container.provider.isRuntimeInitialized,
                "precondition: runtime not yet initialized"
            )
            val start = System.currentTimeMillis()
            rig.ctx.closeContext()
            val elapsed = System.currentTimeMillis() - start
            assertTrue(
                elapsed < 100,
                "closing an unused context must not boot a runtime (took ${elapsed}ms)"
            )
        }
    }
}
