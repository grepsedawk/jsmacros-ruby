def tick_callback(_event, _context)
  puts "[JsMacros Ruby compatibility] Tick"
end

puts "[JsMacros Ruby compatibility] engine loaded"
JsMacros.once("Tick", JavaWrapper.method_to_java(method(:tick_callback)))
