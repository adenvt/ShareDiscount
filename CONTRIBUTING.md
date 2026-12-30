# Contributing

Thanks for considering a contribution to ShareDiscount.

## Development setup

- Use JDK 25. The repository includes a Gradle wrapper, so a separate Gradle installation is not required.
- Optional: SDKMAN users can run `sdk env` in the project directory; `.sdkmanrc` pins the project JDK.

```sh
./gradlew build
./gradlew test
```

To start a local Paper 26.4.1 server with the plugin loaded, run:

```sh
./gradlew runServer
```

That development task automatically sets the Mojang EULA agreement system property. Run it only after reading and agreeing to the [Minecraft EULA](https://www.minecraft.net/eula).

## Changes and pull requests

- Keep changes focused and follow the existing Java and Gradle conventions.
- Add or update unit tests when behavior changes.
- Run `./gradlew build` before opening a pull request.
- For Paper API or plugin compatibility changes, verify against the intended Paper version; include the version and verification details in the PR.
- Update documentation when setup, compatibility, or user-visible behavior changes.
- Use the pull request template to describe the change and checks performed.

For bugs, open a [bug report](https://github.com/adenvt/ShareDiscount/issues/new?template=bug_report.yml). For proposed behavior changes, open a [feature request](https://github.com/adenvt/ShareDiscount/issues/new?template=feature_request.yml) first so the approach can be discussed.
