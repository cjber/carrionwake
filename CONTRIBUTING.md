# Contributing

Use JDK 25 or newer to run Gradle. One source tree builds every Minecraft version and loader cell (see AGENTS.md); Java 17, 21 and 25 are used per cell.

Run these before opening a pull request:

```sh
./gradlew --max-workers=2 :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest
```

Add a gametest under `src/gametest` for gameplay changes and a unit test under `src/test` for pure rules. Include steps to reproduce gameplay changes in your pull request.
