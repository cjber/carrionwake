# Contributing

Use JDK 25 or newer to run Gradle. The mod compiles for Java 17 and targets Minecraft 1.20.1.

Run these before opening a pull request:

```sh
./gradlew checkstyleMain checkstyleClient checkstyleGametest
./gradlew build runGametest
```

Add a gametest under `src/gametest` for gameplay changes and a unit test under `src/test` for pure rules. Include steps to reproduce gameplay changes in your pull request.
