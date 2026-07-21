# Personal Expense Tracker

![CI](https://github.com/USERNAME/personal-expense-tracker/actions/workflows/ci.yml/badge.svg)

A cross-platform Personal Expense Tracker built with Compose Multiplatform (CMP).

## Tech Stack

| Layer | Technology |
|---|---|
| **UI** | Jetpack Compose (Material 3) |
| **Shared UI** | Compose Multiplatform |
| **Architecture** | MVVM |
| **Local DB** | SQLDelight |
| **Async** | Kotlin Coroutines + Flow |
| **Navigation** | State-based (sealed class) |
| **Date/Time** | kotlinx-datetime |

## Project Structure

```
composeApp/src/
├── commonMain/kotlin/com/neurogine/expensetracker/
│   ├── data/
│   │   ├── DatabaseDriverFactory.kt   # expect class
│   │   └── ExpenseRepository.kt       # data access
│   ├── domain/
│   │   └── Expense.kt                 # domain models + validation
│   └── ui/
│       ├── App.kt                     # root composable + nav
│       ├── ExpenseListScreen.kt       # list with summary
│       ├── AddExpenseScreen.kt        # add form
│       ├── ExpenseViewModel.kt        # state management
│       └── FormatUtil.kt              # currency formatting
├── androidMain/                       # Android-specific
│   ├── AndroidManifest.xml
│   └── kotlin/.../
│       ├── MainActivity.kt
│       └── data/DatabaseDriverFactory.android.kt
└── iosMain/                           # iOS-specific
    └── kotlin/.../
        ├── MainViewController.kt
        └── data/DatabaseDriverFactory.ios.kt
```

## Features

- ✅ Add expense (title, amount, date, category)
- ✅ List all expenses with total summary
- ✅ Search expenses by title (case-insensitive)
- ✅ Filter by category (chip row)
- ✅ Swipe-to-delete with confirmation dialog
- ✅ Delete expense
- ✅ 8 expense categories (Food, Transport, Shopping, Bills, Entertainment, Health, Education, Other)
- ✅ Input validation
- ✅ Empty state, loading state, error handling
- ✅ Local persistence with SQLDelight
- ✅ Unit tests (ViewModel, domain)

## How to Run

### Android

```bash
./gradlew composeApp:assembleDebug
# Install APK from composeApp/build/outputs/apk/debug/
```

Or open in Android Studio and run the `composeApp` configuration.

### iOS

Open `iosApp/` in Xcode, configure the Kotlin framework path, and run.

## Documentation

- [Architecture & Layers](docs/ARCHITECTURE.md) — component diagram, layer responsibilities, key decisions
- [Why Compose Multiplatform?](docs/ANSWERS.md) — reasoning, trade-offs, alternatives comparison, time breakdown

## Architecture Decisions

- **Repository interface**: Extracted interface when testing demanded it, not before
- **State-based nav**: No navigation library overhead — sealed class `Screen` keeps it simple for 2 screens
- **SQLDelight**: Mature KMP-compatible local DB with compile-time SQL verification
- **expect/actual**: Platform-specific DB driver and currency formatter
- **Material 3**: Modern Material Design components with dynamic color support
- **In-memory filtering**: Search and category filters run on loaded data, no SQL re-query

## Testing

Unit tests cover ViewModel (async + state), domain validation, and search/filter logic.

```bash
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

## Edge Cases Handled

- Empty list with contextual message
- Search/filter result empty with different message than initial empty
- Input validation (blank title, non-positive amount, blank date)
- DB operation errors caught and shown to user
- Loading indicator during data fetch
- Date defaults to today
- Case-insensitive search
- Combined search + category filter (AND logic)
- Accidental delete prevented with confirmation dialog
- Swipe-to-dismiss with animated red background
