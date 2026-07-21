# Personal Expense Tracker

![CI](https://github.com/panicDev/personal-expense-tracker-Technical-Assessment-/actions/workflows/ci.yml/badge.svg)

A simple expense tracker built with Compose Multiplatform. Works on Android and iOS from a single Kotlin codebase.

## Stack

- **UI:** Compose Multiplatform + Material 3
- **Architecture:** MVVM
- **DB:** SQLDelight
- **Async:** Coroutines + Flow

## Project Structure

```
composeApp/src/
├── commonMain/   # Shared code — models, repo, ViewModel, UI
├── androidMain/  # Android entry point + platform drivers
└── iosMain/      # iOS entry point + platform drivers
```

## Features

- Add expenses with title, amount, date, and category
- List view with total summary
- Search by title (case-insensitive)
- Filter by category
- Swipe to delete with confirmation
- 8 built-in categories
- Input validation
- Empty/loading/error states

## Run

```bash
# Android
./gradlew :composeApp:assembleDebug

# Tests
./gradlew :composeApp:testDebugUnitTest
```

## Screenshots

<div align="center">

| Empty | List | Search |
|---|---|---|
| ![empty](screenshots/empty.png) | ![list](screenshots/list.png) | ![search](screenshots/search.png) |

| Category Filter | Swipe | Confirm |
|---|---|---|
| ![filter](screenshots/filter.png) | ![swipe](screenshots/swipe.png) | ![confirm](screenshots/confirm.png) |

| Add Form | Validation |
|---|---|
| ![add](screenshots/add.png) | ![validation](screenshots/validation.png) |

</div>

## Notes

- Navigation is state-based via sealed class — no extra library for 3 screens
- Search and filter run in-memory on loaded data (no SQL re-query)
- `expect/actual` for platform-specific DB driver and currency formatting
- Repository interface extracted when tests needed it, not earlier
