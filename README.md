# DnD-App

Native Android **character sheet for Dungeons & Dragons 5e (2014)**, made to be used at the table. It is the client of [DnD-Server](https://github.com/FedericoValsagna/DnD-Server), my own REST API in Kotlin and Spring Boot. Personal project, **work in progress**.

The server applies the game rules and computes the derived values (modifiers, proficiency bonus, armor class, spell slots...). The app displays them and sends back what the player does.

## What it does

- **Characters** – list, create, edit and delete. The sheet is read-only by default; an edit mode unlocks name, class, subclass, ability scores, skills and maximum HP.
- **Combat** – damage, healing and temporary hit points with a custom keypad, death saves, revive, and the available actions grouped by type (action, bonus action, reaction).
- **Class resources** – limited uses (Ki, Channel Divinity...) tracked by tapping.
- **Spell slots** – slots per level, Warlock Pact Magic and Mystic Arcanum.
- **Skills, proficiencies and features** – saving throws, skills, passive perception, and class and subclass features with their text.
- **Rests and conditions** – short rest (spending Hit Dice), long rest, exhaustion and inspiration.

The interface is in Spanish, with the D&D terms in English. Light and dark themes follow the system setting.

## Stack

| Area | Tools |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3, Navigation 3 |
| State | ViewModel, StateFlow, Coroutines |
| Network | Retrofit, OkHttp, kotlinx.serialization |
| Testing | JUnit 4, Compose UI tests on Robolectric, Kover with an **80% minimum** that fails the build |
| Static analysis | ktlint and detekt (both with Compose rules), Android Lint |
| CI/CD | GitHub Actions, Dependabot |

Requires Android 16 (API 36): it targets my own phone, so older versions are not supported.

## Architecture

MVVM with unidirectional data flow, layered by package:

```
com.valsagnapps.dndapp
├── ui/        # One package per screen: Composables + ViewModel
├── domain/    # App models in plain Kotlin. No Android, no DTOs.
└── data/      # Repositories (interface + implementation), HTTP client, DTOs and mappers
```

- Each ViewModel exposes an immutable `StateFlow<UiState>` and receives events. Composables get state and lambdas, and never call the network.
- API DTOs never leave `data/`; mappers turn them into domain models.
- Network and server errors are part of the `UiState`, not exceptions that reach the UI.
- Dependencies are wired by hand in `AppContainer`, without a DI framework.

## CI/CD

- **CI** – every pull request runs ktlint, detekt, Android Lint, the tests, the coverage check and a full build.
- **Release** – when CI passes on `main`, a second workflow builds the signed APK and publishes it as a [GitHub Release](https://github.com/FedericoValsagna/DnD-App/releases).

The published APK points to my private server, so it will not work on its own. To try the app, run it against a local server as described below.

## Running locally

Requirements: Android Studio, an emulator with API 36 or later, and Docker for the server.

1. Start [DnD-Server](https://github.com/FedericoValsagna/DnD-Server#running-locally) in dev mode. It listens on `localhost:8081`.
2. Open this project in Android Studio and run the `app` configuration on the emulator. Debug builds use `http://10.0.2.2:8081/` by default, which is the host machine as seen from the emulator.

To use another server, set its URL in `local.properties`:

```properties
dndapp.devBaseUrl=https://your-server.example/
```

Tests and checks (JDK 21):

```bash
./gradlew testDebugUnitTest              # unit and Compose UI tests, no device needed
./gradlew ktlintCheck detekt lintDebug   # static analysis
./gradlew build                          # full build, including the coverage minimum
```

## How this project is built

Like the server, this is an **experiment in AI-assisted development**. The code was developed with [Claude Code](https://claude.com/claude-code). I defined the architecture, the design and the quality gates that the generated code has to pass. The agent's working instructions are in [`CLAUDE.md`](CLAUDE.md).

## Legal

Unofficial fan project, not affiliated with or endorsed by Wizards of the Coast. Game content comes from the server; see its [legal note](https://github.com/FedericoValsagna/DnD-Server#legal).
