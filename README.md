# ToDone

A not-so-simple to-do app for Android. It started out as a plain checklist and grew a clock,
stopwatch, timer and pomodoro focus mode, so you can plan the work and time the work in one place.

Built with Kotlin, Jetpack Compose and Material 3, following MVVM.

## Screenshots

Design reference from the Figma file (live screenshots are added as each feature lands).

| Splash | Onboarding 1 | Onboarding 2 | Onboarding 3 |
| :---: | :---: | :---: | :---: |
| ![Splash](docs/screenshots/design-splash.png) | ![Onboarding 1](docs/screenshots/design-onboarding-1.png) | ![Onboarding 2](docs/screenshots/design-onboarding-2.png) | ![Onboarding 3](docs/screenshots/design-onboarding-3.png) |

| Tasks | Clock |
| :---: | :---: |
| ![Tasks](docs/screenshots/design-tasks.png) | ![Clock](docs/screenshots/design-clock.png) |

## Features

- **Tasks** – checklist with important, recurring and auto-delete options, multi-select delete.
- **Clock** – minimalist digital clock, stopwatch and timer.
- **Focus** – pomodoro timer with configurable work / break lengths and sets.
- First-launch onboarding, dark-first theme taken from the design.

Status: the foundation (theme, navigation, data layer, onboarding) is in place; Tasks, Clock and
Focus currently show placeholder content while each feature is built on its own branch.

## Architecture

Single-activity, MVVM, unidirectional data flow. Each screen has one `ViewModel` that exposes a
`StateFlow` of UI state; composables render that state and send events back as function calls.

```mermaid
flowchart TD
    Activity[MainActivity] --> Root[ToDoneApp<br/>root composable]
    Root -->|stage| AppVM[AppViewModel]
    Root --> Splash[SplashScreen]
    Root --> Onboarding[OnboardingScreen]
    Root --> Main[MainScreen<br/>header + pager]
    Main --> Tasks[TasksScreen] --> TasksVM[TasksViewModel]
    Main --> Clock[ClockScreen] --> ClockVM[ClockViewModel]
    Main --> Focus[FocusScreen] --> FocusVM[FocusViewModel]
    TasksVM --> TaskRepo[TaskRepository]
    AppVM --> OnboardingRepo[OnboardingRepository]
    TaskRepo --> Room[(Room database)]
    OnboardingRepo --> DataStore[(DataStore)]
```

### Package layout (`com.apep.todone`)

| Package | Contents |
| --- | --- |
| `domain.model` | Plain Kotlin models: `Task`, `Time`, `Timer`, `Pomodoro` |
| `data.local` | Room entity, DAO and database |
| `data.repository` | `TaskRepository` interface and its Room implementation |
| `data.preferences` | `OnboardingRepository` (DataStore) |
| `tasks` / `clock` / `focus` | One package per feature: screen composable + ViewModel (+ state) |
| `onboarding` | Splash, onboarding pages and the root `AppViewModel` |
| `ui.theme` | Colours, typography, shapes, spacing, `ToDoneTheme` |
| `ui.components` | Shared composables (buttons, checkbox, carousel indicator) |
| `ui.navigation` | Root composable, top-level header and pager |
| `ui` | `ToDoneViewModelFactory` |

Dependencies are wired by hand in `AppContainer` (created by `ToDoneApplication`), and ViewModels
are built by `ToDoneViewModelFactory`.

## Setup

Requirements: Android Studio (current stable), JDK 21, Android SDK with API 37.

```bash
git clone <repo-url>
cd ToDone
./gradlew assembleDebug
```

Open the folder in Android Studio and run the `app` configuration on a device or emulator
(Android 13 / API 33 or newer).

## Running the tests

Unit tests only (JVM, no emulator needed):

```bash
./gradlew test
```

Full check, as run before every pull request:

```bash
./gradlew build test
```

## Contributing

Branch from `development`, one feature per branch, and open pull requests into `development`.
Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/)
(`feat:`, `fix:`, `test:`, `docs:`, `chore:`). Every feature ships with unit tests.
