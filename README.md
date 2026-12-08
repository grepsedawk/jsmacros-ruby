# JsMacros Ruby

JRuby scripting language support for [JsMacros Reloaded](https://modrinth.com/mod/jsmacros-reloaded), packaged as a standalone Fabric mod.

It lets you write JsMacros scripts in Ruby (`.rb`). The mod is discovered at runtime by JsMacros Reloaded through the `jsmacros` Fabric entrypoint, and the JRuby runtime is embedded via Fabric's jar-in-jar.

## Requirements

- Java 25
- Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3, or 26.4 (Fabric)
- [JsMacros Reloaded](https://modrinth.com/mod/jsmacros-reloaded) 2.x
- [fabric-language-kotlin](https://modrinth.com/mod/fabric-language-kotlin)

Drop all three jars into your `mods/` folder. JRuby itself ships inside this mod, so there is nothing else to install.

## Building

The Gradle 8.14 launcher must run on JDK 21; the Java toolchain compiles with JDK 25.

```sh
JAVA_HOME=/path/to/jdk-21 ./gradlew build
```

Output: `build/libs/jsmacros-ruby-1.2.0.jar`.

To verify against an unreleased JsMacros jar, pass its exact path instead of the published
compile dependency:

```sh
JAVA_HOME=/path/to/jdk-21 ./gradlew build -PjsmacrosJar=/path/to/jsmacros-26.4.jar
```

For a client smoke test, run `scripts/compatibility-smoke.rb` from JsMacros. It
logs Ruby startup and the first tick callback.

## License

MIT — see [LICENSE](LICENSE).

## Credits

- [JsMacros](https://github.com/wagyourtail/JsMacros) by WagYourTail — the scripting mod this builds on.
