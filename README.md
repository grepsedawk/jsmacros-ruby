<p align="center">
  <img src="src/main/resources/assets/jsmacros-ruby/icon.png" alt="JsMacros Ruby" width="128">
</p>

# JsMacros Ruby

Write JsMacros scripts in Ruby. Runs under JRuby, bundled in the mod, with the full JsMacros API.

Write your [JsMacros 26+](https://modrinth.com/mod/jsmacros-reloaded) scripts in Ruby. Drop `.rb` files into your macros folder and they run under JRuby with the full JsMacros API, bound to keys and events just like JavaScript scripts.

**[jsmacros.com](https://jsmacros.com/)** · **[Ruby docs](https://jsmacros.com/languages/ruby/)** · [Examples](https://jsmacros.com/guides/examples/) · [API reference](https://jsmacros.com/api/)

## Install

Put these 3 jars in `mods`:

- [JsMacros 26+](https://modrinth.com/mod/jsmacros-reloaded) 2.0.0 or newer (this is a companion mod, it does nothing on its own)
- [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
- JsMacros Ruby

JRuby ships inside the mod, so there's no separate Ruby install. Works on Minecraft 26.1 through 26.4.1.

## Example

The API is the same one JavaScript uses, in snake_case, like so:

```ruby
player = Player.get_player
Chat.log "You are at #{player.get_x.round}, #{player.get_y.round}, #{player.get_z.round}"

def on_key(e, ctx)
  Chat.log "Pressed #{e.key}" if e.action == 1
end

JsMacros.on("Key", JavaWrapper.method_to_java(method(:on_key)))
```

`Player.get_player` is `Player.getPlayer`, `Client.wait_tick` is `Client.waitTick`, and so on. Every example in the docs has a Ruby tab, and the [Ruby page](https://jsmacros.com/languages/ruby/) covers the few spots where Ruby differs (like `Time` being `FTime`, and `event`, `file` and `context` being top-level variables).

## Source

MIT licensed. Source and issues are on [GitHub](https://github.com/grepsedawk/jsmacros-ruby).

## Building

The Gradle 8.14 launcher must run on JDK 21; the Java toolchain compiles with JDK 25.

```sh
JAVA_HOME=/path/to/jdk-21 ./gradlew build
```

Output: `build/libs/jsmacros-ruby-1.2.1.jar`.

To verify against an unreleased JsMacros jar, pass its exact path instead of the published
compile dependency:

```sh
JAVA_HOME=/path/to/jdk-21 ./gradlew build -PjsmacrosJar=/path/to/jsmacros-26.4.jar
```

For a client smoke test, run `scripts/compatibility-smoke.rb` from JsMacros. It
logs Ruby startup and the first tick callback.

## License

MIT — see [LICENSE](https://github.com/grepsedawk/jsmacros-ruby/blob/main/LICENSE).

## Credits

- [JsMacros](https://github.com/wagyourtail/JsMacros) by WagYourTail — the scripting mod this builds on.
