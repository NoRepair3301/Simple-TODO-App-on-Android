# ToDone

A not-so-simple to-do app for Android. It started out as a plain checklist and grew a clock,
stopwatch, classic timer and pomodoro focus mode, so you can plan the work and time the work in
one place.

Built with Kotlin, Jetpack Compose and Material 3, following MVVM.

## Screenshots

### Interactive design overview

[![Design overview](docs/screenshots/design-overview.png)](docs/design-viewer.html)

All 46 design screens laid out as on the Figma canvas, as a single pannable and zoomable page
([`docs/design-viewer.html`](docs/design-viewer.html)). GitHub does not run HTML inside a README, so
the image above is a static preview. To use the interactive viewer, download
[`design-viewer.html`](docs/design-viewer.html) (or clone the repo) and open it in any browser:
drag to pan, scroll or pinch to zoom, double-click to zoom in, press `0` to fit.

You can also visit the full design in figma [here](https://www.figma.com/design/8rCxqWWmcOn5s7QcIppCxL/ComposeApp?node-id=0-1&t=a8d7h8DLQgsb1BAM-1) (password : `1234`)

### Screen by screen

These are the Figma design references the screens were built from. Live screenshots can be added
next to them in `docs/screenshots/`.

**Launch**

| Splash | Onboarding 1 | Onboarding 2 | Onboarding 3 |
| :---: | :---: | :---: | :---: |
| ![Splash](docs/screenshots/design-splash.png) | ![Onboarding 1](docs/screenshots/design-onboarding-1.png) | ![Onboarding 2](docs/screenshots/design-onboarding-2.png) | ![Onboarding 3](docs/screenshots/design-onboarding-3.png) |

**Tasks**

| List | Selection mode | Add task | Edit task |
| :---: | :---: | :---: | :---: |
| ![Task list](docs/screenshots/design-tasks.png) | ![Selection mode](docs/screenshots/design-tasks-selection.png) | ![Add task](docs/screenshots/design-tasks-add.png) | ![Edit task](docs/screenshots/design-tasks-edit.png) |

**Clock**

| Clock | Stopwatch |
| :---: | :---: |
| ![Clock](docs/screenshots/design-clock.png) | ![Stopwatch](docs/screenshots/design-stopwatch.png) |

**Focus**

| Setup | Classic timer | Pomodoro | Work session | Break |
| :---: | :---: | :---: | :---: | :---: |
| ![Focus setup](docs/screenshots/design-focus-setup.png) | ![Classic timer](docs/screenshots/design-focus-classic.png) | ![Pomodoro](docs/screenshots/design-focus-pomodoro.png) | ![Work session](docs/screenshots/design-focus-run-work.png) | ![Break](docs/screenshots/design-focus-run-relax.png) |

## Features

- **Tasks**
  - Checklist with pending tasks first and completed ones struck through below.
  - Important star, recurring (daily / weekly / monthly) and auto-delete flags per task.
  - Add and edit dialogs, with a confirmation before discarding unsaved changes.
  - Long-press for selection mode, with "Select All" and delete-with-confirmation.
- **Clock**
  - Digital clock with date and time zone, and a warning when the device time zone is not automatic.
  - Stopwatch with start, pause and reset.
  - Dim mode, a colour palette and press-and-hold full screen, including a landscape layout.
- **Focus**
  - Three steps: pick tasks, pick a classic timer or a pomodoro, adjust it.
  - Pomodoro wizard for work, short break, long break, sessions per set and number of sets.
  - Saved presets, and a run screen with pause, resume, stop and ticking off tasks as you go.
- First-launch onboarding and a dark-first theme taken from the design.

Known gaps: nothing sounds or notifies when a focus timer finishes, recurring tasks and
auto-delete are stored but not yet scheduled to act, and the digital font from the design is
replaced by the platform monospace font.

## Architecture

Single-activity, MVVM, unidirectional data flow. Each screen has one `ViewModel` that exposes a
`StateFlow` of UI state; composables render that state and send events back as function calls.
Screens that drive a modal (add / edit task) get their own ViewModel for it.

```mermaid
flowchart TD
    Activity[MainActivity] --> Root[ToDoneApp<br/>root composable]
    Root -->|stage| AppVM[AppViewModel]
    Root --> Splash[SplashScreen]
    Root --> Onboarding[OnboardingScreen]
    Root --> Main[MainScreen<br/>header + pager]

    Main --> Tasks[TasksScreen] --> TasksVM[TasksViewModel<br/>TodoScreenState]
    Tasks --> NewVM[NewTaskViewModel]
    Tasks --> EditVM[EditTaskViewModel]
    Main --> Clock[ClockScreen] --> ClockVM[ClockViewModel]
    Clock --> StopVM[StopwatchViewModel]
    Main --> Focus[FocusScreen] --> FocusVM[FocusViewModel]
    Focus --> TimerVM[TimerViewModel]
    Focus --> PomoVM[PomodoroViewModel]

    TasksVM & NewVM & EditVM & FocusVM --> TaskRepo[TaskRepository]
    FocusVM --> PresetRepo[PresetRepository]
    AppVM --> OnboardingRepo[OnboardingRepository]
    ClockVM & StopVM --> ClockSrc[ClockSource]
    TimerVM & PomoVM --> TimeSrc[ElapsedTimeSource]

    TaskRepo --> Room[(Room database)]
    PresetRepo & OnboardingRepo --> DataStore[(DataStore)]
```

Time-dependent code (clock, stopwatch, timer, pomodoro) reads time through `ClockSource` /
`ElapsedTimeSource`, so tests drive it with a fake instead of waiting.

### Package layout (`com.apep.todone`)

| Package | Contents |
| --- | --- |
| `domain.model` | Plain Kotlin models: `Task`, `Time`, `Timer`, `Pomodoro` (and its `steps()`) |
| `data.local` | Room entity, DAO and database |
| `data.repository` | `TaskRepository` interface and its Room implementation |
| `data.preferences` | `OnboardingRepository` and `PresetRepository` (DataStore) |
| `tasks` | Task list, selection mode, add / edit dialogs, `TodoScreenState` |
| `clock` | Clock and stopwatch screens, ViewModels, `ClockSource` |
| `focus` | Setup, run screen, dialogs, `FocusViewModel`, `TimerViewModel`, `PomodoroViewModel` |
| `onboarding` | Splash, onboarding pages and the root `AppViewModel` |
| `ui.theme` | Colours, typography, shapes, spacing, `ToDoneTheme` |
| `ui.components` | Shared composables (buttons, checkbox, dialog, number wheel, status icons) |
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

Reports are written to `app/build/reports/tests/testDebugUnitTest/index.html`.

## Contributing

Branch from `development`, one feature per branch, and open pull requests into `development`.
Commit messages follow [Conventional Commits](https://www.conventionalcommits.org/)
(`feat:`, `fix:`, `test:`, `docs:`, `chore:`). Every feature ships with unit tests, and public
classes carry KDoc.
