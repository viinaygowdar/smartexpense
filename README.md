# SmartExpense 💰

> An AI-powered, offline-first expense tracker for Android — built with Jetpack Compose, Clean Architecture, Room, Hilt, CameraX and ML Kit OCR.

SmartExpense lets you log spending in seconds: type it in manually, or point your camera at a receipt and let on-device OCR extract the merchant, amount and date for you. Everything is stored locally, works fully offline, and is visualized through a clean Material 3 analytics dashboard.

---

## ✨ Features

- **Manual expense entry** with validation (required fields, positive amounts)
- **Receipt scanning** via CameraX + Google ML Kit on-device text recognition
- **Smart OCR parsing** — extracts merchant, amount and date using regex heuristics
- **Rule-based auto-categorization** (Uber → Transport, Swiggy → Food, Amazon → Shopping, …)
- **Analytics dashboard** — pie/donut breakdown by category, 6-month trend line, top category, average transaction
- **Home dashboard** — monthly total, transaction count, top category, recent expenses, trend chart
- **Search, filter & sort** — by text, category, date or amount, with swipe-to-delete
- **CSV export** — share all expenses via the Android share sheet
- **Dark mode** — persisted with DataStore across restarts
- **100% offline** — no network permission required

---

## 🏛 Architecture

SmartExpense follows **Clean Architecture** with **MVVM** in the presentation layer and the **Repository pattern** for data access.

```
┌──────────────────────────────────────────────┐
│ Presentation (Compose UI + ViewModels)        │
│   screens / components / state / navigation    │
└───────────────┬──────────────────────────────┘
                │ StateFlow / UiState
┌───────────────▼──────────────────────────────┐
│ Domain (pure Kotlin)                           │
│   models / repository interfaces / use cases   │
└───────────────┬──────────────────────────────┘
                │ interfaces
┌───────────────▼──────────────────────────────┐
│ Data                                           │
│   Room (local) / DataStore / ML Kit / mappers  │
│   repository implementations                   │
└──────────────────────────────────────────────┘
```

- The **domain layer** has no Android dependencies — it is unit-testable in isolation.
- **ViewModels** expose immutable `StateFlow` state objects (`Loading / Success / Error`).
- **Hilt** wires everything together via `@Module` providers and `@Binds`.

---

## 🧰 Tech Stack

| Concern            | Technology                                   |
|--------------------|----------------------------------------------|
| Language           | Kotlin                                       |
| UI                 | Jetpack Compose, Material 3                  |
| Architecture       | Clean Architecture, MVVM, Repository pattern |
| Navigation         | Navigation Compose                          |
| Persistence        | Room                                         |
| Preferences        | DataStore                                    |
| DI                 | Hilt                                         |
| Async              | Coroutines, Flow, StateFlow                 |
| Camera             | CameraX                                       |
| OCR                | Google ML Kit Text Recognition              |
| Charts             | Vico Compose                                 |
| Testing            | JUnit, MockK, Turbine, coroutines-test      |

---

## 📁 Folder Structure

```
app/src/main/java/com/smartexpense/
├── SmartExpenseApp.kt          # @HiltAndroidApp Application
├── MainActivity.kt
├── data/
│   ├── local/                  # Room entity, DAO, database, DataStore
│   ├── mapper/                 # Entity <-> domain mappers
│   └── repository/             # Repository + ML Kit scanner implementations
├── domain/
│   ├── model/                  # Expense, ExpenseCategory, AnalyticsSummary, ...
│   ├── repository/             # Repository interfaces
│   └── usecase/                # Add/Update/Delete/Get/Search/Analytics/Export/Scan
├── presentation/
│   ├── navigation/             # Routes, nav graph, bottom nav
│   ├── screens/                # splash, home, add, list, detail, scanner, analytics, settings
│   ├── components/             # Reusable UI (cards, charts, states)
│   ├── state/                  # UiState classes
│   ├── viewmodel/              # Shared ViewModels (theme)
│   └── theme/                  # Color, Type, Theme
├── di/                         # Hilt modules
└── utils/                      # OcrParser, CategoryClassifier, CsvExporter, DateUtils
```

---

## 📸 Screenshots

| Home | Add Expense | Scanner | Analytics |
|------|-------------|---------|-----------|
| _add screenshot_ | _add screenshot_ | _add screenshot_ | _add screenshot_ |

> Drop your screenshots into a `/screenshots` folder and reference them here.

---

## ▶️ How To Run

1. **Clone** the repository:
   ```bash
   git clone https://github.com/yourusername/SmartExpense.git
   ```
2. Open the project in **Android Studio** (Ladybug or newer).
3. Let Gradle sync (JDK 17, Android Gradle Plugin 8.7+).
4. Run on a device or emulator (min SDK 24).
5. Grant **camera permission** when prompted to use the receipt scanner.

Run the unit tests:
```bash
./gradlew test
```
Run the instrumented Room tests:
```bash
./gradlew connectedAndroidTest
```

---

## 🚀 Future Enhancements

- Budgets & monthly spending limits with notifications
- Cloud sync (Firebase / Supabase) with conflict resolution
- Multi-currency support and live exchange rates
- Recurring expenses
- Biometric app lock
- Widget for quick-add on the home screen
- Smarter ML-based categorization

---

## 🏆 Resume Highlights

This project demonstrates production-grade Android engineering:

- ✅ **Kotlin** + **Jetpack Compose** + **Material 3**
- ✅ **Clean Architecture** with clear domain / data / presentation separation
- ✅ **MVVM** with unidirectional `StateFlow` state
- ✅ **Room** offline-first persistence + **DataStore** preferences
- ✅ **Hilt** dependency injection across all layers
- ✅ **Coroutines + Flow** for reactive, async data
- ✅ **CameraX** + **ML Kit OCR** for receipt scanning
- ✅ **Analytics dashboard** with Vico charts
- ✅ **CSV export** with FileProvider sharing
- ✅ **Unit + instrumentation tests** (JUnit, MockK, Turbine)

---

## 📄 License

Released under the MIT License. Built as a portfolio project.
