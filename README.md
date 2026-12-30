# ShareDiscount

[![CI](https://github.com/adenvt/ShareDiscount/actions/workflows/ci.yml/badge.svg)](https://github.com/adenvt/ShareDiscount/actions/workflows/ci.yml)

A Paper plugin that shares a villager's zombie-cure discount with every player who trades with that villager.

## Compatibility

- Paper 26.4.1
- Java 25
- Paper plugins only; not compatible with Spigot or Bukkit servers.

## What it does

When a player right-clicks a villager, ShareDiscount finds the highest `MAJOR_POSITIVE` and `MINOR_POSITIVE` cure reputation values recorded on that villager and merges them into the player's reputation before the trade screen opens. Vanilla then calculates the player's trade prices using that reputation.

- Works with villagers cured before ShareDiscount was installed.
- Players joining later receive the discount the first time they interact with the villager.
- The shared cure reputation is stored in the villager's data and persists with world saves.
- Each player's other reputation (including negative and trading gossip) stays personal.
- Curing a villager writes an informational line to the server console; it does not broadcast a chat message.
- No commands, permissions, or configuration are needed.

## Install

1. Download the `ShareDiscount-<version>.jar` asset from [GitHub Releases](https://github.com/adenvt/ShareDiscount/releases).
2. Put the jar in your Paper server's `plugins/` directory.
3. Restart the server and confirm the console reports `ShareDiscount enabled`.

## Build and test

Requirements: Git and JDK 25. The repository includes a Gradle wrapper. `.sdkmanrc` pins Amazon Corretto 25.0.5; SDKMAN auto-switching requires `sdkman_auto_env=true` in your SDKMAN configuration.

```sh
./gradlew build
./gradlew test
```

Build output: `build/libs/ShareDiscount-1.0.0.jar`.

## Local development server

Run a local Paper 26.4.1 server with the plugin loaded:

```sh
./gradlew runServer
```

The development task configures the Mojang EULA agreement system property automatically. Run it only if you have read and agree to the [Minecraft EULA](https://www.minecraft.net/eula). Local server data is stored in the ignored `run/` directory.

## Releases

Pushing a `v*` tag starts the release workflow. The tag must match the version in `build.gradle.kts` (for example, `v1.0.0`); the workflow builds the plugin and attaches the jar to a GitHub Release.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) for build and pull request guidance, and [SECURITY.md](SECURITY.md) for vulnerability reporting. Use the [bug report](https://github.com/adenvt/ShareDiscount/issues/new?template=bug_report.yml) or [feature request](https://github.com/adenvt/ShareDiscount/issues/new?template=feature_request.yml) form for project issues.

## License

ShareDiscount is licensed under the [MIT License](LICENSE).
