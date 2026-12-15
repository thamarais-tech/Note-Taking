# Android Notes App

A theme-aware Android Notes application built with **Kotlin**, **MVVM**, **StateFlow**, **Room**, **ViewBinding**, and a **Jetpack Compose** splash screen. It supports live debounced search, multi-criteria sorting, tag categorization with Material `ChipGroup`, and multi-select bulk operations.

---

## Features

* **Create, View & Edit Notes:** Add and edit notes with title, description, date, optional image attachment, and tag assignment, pre-selecting the existing tag when editing.
* **Tag Categorization (`ChipGroup`):** Assign tags during note creation and editing from default tags (`Morning`, `Evening`, `Night`, `Plan`, `Study`, `Personal`, `Work`) using a single-selection `ChipGroup`.
* **Debounced Live Search:** Filter notes in real time by title or description using `MutableStateFlow`, `debounce(350L)`, `distinctUntilChanged()`, and `flatMapLatest`.
* **Sorting Options:** Sort notes via a `PopupMenu` anchored to the filter action:
  * **Title (A - Z)**
  * **Title (Z - A)**
  * **Date (Newest first)**
  * **Date (Oldest first)**
* **Multi-Select Bulk Actions:** Toggle selection mode to select individual notes or use Select All / Deselect All with a custom state selector (`ic_check_box`) for bulk operations such as deletion.
* **Lifecycle-Aware Back Handling:** Uses `OnBackPressedDispatcher` and `OnBackPressedCallback` (wired to both system back and header back controls) to exit selection mode or clear an active search query before leaving the screen.
* **Light & Dark Theme Support (`DayNight`):** Uses `DayNight` themes, `values/` and `values-night/` color resources, theme attributes (`?attr/colorOnSurface`, `?attr/colorSurface`, `?attr/colorOnPrimary`), and `AppCompatDelegate`.
* **Jetpack Compose Splash Screen:** Launches through a Compose-powered splash screen (`SplashActivity` / `SplashScreen`) before transitioning to `MainActivity`.

---

## Architecture & Tech Stack

* **Language:** Kotlin
* **Architecture:** MVVM (Model–View–ViewModel) with reactive `StateFlow` and `combine` pipelines
* **Asynchronous Streams:** Kotlin Coroutines & Flow (`debounce`, `distinctUntilChanged`, `flatMapLatest`, `stateIn`, `repeatOnLifecycle`)
* **Local Persistence:** Room Database (`NoteModel` entity with `tag` support)
* **UI Layer:** XML layouts with **ViewBinding**, `RecyclerView`, Material `ChipGroup` / `Chip`, `AppCompat`, and **Jetpack Compose** (`activity-compose`, Material 3) for the splash screen
* **Dependency Injection:** Hilt (`@HiltViewModel`, `@AndroidEntryPoint`)

---

## Project Structure

```text
app/
├── src/
│   ├── main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/example/notesapp/
│   │   │   ├── data/
│   │   │   │   ├── local/          # Room Database, DAO, migrations
│   │   │   │   ├── model/          # NoteModel (Room entity) & Note (UI/domain model)
│   │   │   │   └── repository/     # NoteRepository
│   │   │   ├── di/               # Hilt modules
│   │   │   ├── ui/
│   │   │   │   ├── main/           # MainActivity, NoteAdapter, NoteViewModel, SortOrder
│   │   │   │   ├── note/           # Create / Edit Note activity & logic
│   │   │   │   └── splash/         # SplashActivity & Compose SplashScreen
│   │   │   └── util/             # Date formatting & helper utilities
│   │   └── res/
│   │       ├── drawable/         # Selectors (ic_check_box, row backgrounds), vectors
│   │       ├── font/             # Custom font families
│   │       ├── layout/           # XML layouts (activity_main, create/edit note, item_note)
│   │       ├── menu/             # Filter/sort popup menu (menu_filter_notes.xml)
│   │       ├── values/           # Light/default colors, strings, DayNight themes
│   │       └── values-night/     # Dark mode colors & DayNight theme overrides
│   └── test/ & androidTest/
└── build.gradle.kts
