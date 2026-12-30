# Contributing to Jurassic Cages

Thanks for wanting to help! This is a small hobby project. The most useful thing you can do is **play it and tell us how it
felt**: [open an issue](https://github.com/joelharkes/jurassic-cages/issues/new/choose).

## Code

For anything bigger than a small fix, open an issue first, so we can agree on the design.

You need **Java 25**. The Gradle wrapper downloads everything else.

```sh
./gradlew build                # compile and build the jar in build/libs/
./gradlew runClient            # start a dev client
./gradlew runClientGameTest    # a "robot player" that plays the mod and takes screenshots
```

- [DESIGN.md](DESIGN.md): what the mod does, decisions, and what still needs a playtest.
- [CLAUDE.md](CLAUDE.md): code map and conventions. (Notes for an AI coding assistant, but it's the best map of the code.)
- Tabs for indentation. Player-facing text goes in `lang/en_us.json`, in **simple English** (kids read it).
- Game logic runs on the server: test on a dedicated server if you change gameplay.

By contributing you agree that your contribution is licensed under the [MIT license](LICENSE).
