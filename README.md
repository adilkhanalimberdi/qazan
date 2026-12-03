# Qazan

**Cook with what you've got.**

Qazan is an Android recipe app that helps you decide what to cook with the ingredients you
already have at home. Add your products to the virtual fridge, and the app finds matching
recipes from [TheMealDB](https://www.themealdb.com/), ranked by how many of your
ingredients they use.

## Features

- **Home:** recipe of the day, categories and a shortcut to the fridge.
- **Fridge:** your ingredients, common products and suggestions from TheMealDB, with
  protection against duplicates.
- **Search:** by name, category or fridge contents. Results are sorted by the number of
  matching ingredients, then by recipe name.
- **Recipe:** photo, ingredients, instructions, missing ingredients and saving to favorites.
- **Favorites and shopping list:** saved recipes, bought marks and clearing bought items.
- **Backup:** favorites, fridge items and the shopping list can be exported to a JSON file
  and restored from it. Imported data is added without duplicates; nothing is deleted.
- **Themes:** light and dark, switched on the home screen and remembered.
- **Large screens:** search and favorites show the list and a recipe preview side by side.

An internet connection is required to load recipes and photos. Without it, the screens show
an error with a retry button. Favorites, fridge items and the shopping list are stored on
the device in Room, and the theme setting is stored in Preferences DataStore.

The app interface is in Russian, while recipe data from TheMealDB is in English. For
example, add `Chicken` and `Rice` to the fridge.

## Technologies

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- MVVM, Repository pattern, `ViewModel` with `StateFlow`, manual dependency injection
- Coroutines and Flow: parallel requests, database and file work off the main thread
- Retrofit with kotlinx.serialization, Coil
- Room and Preferences DataStore
- Storage Access Framework for file import and export
- JUnit and kotlinx-coroutines-test

## Screenshots

| Home | Fridge | Search | Recipe |
|---|---|---|---|
| ![Home](screenshots/home_light.png) | ![Fridge](screenshots/fridge_light.png) | ![Search](screenshots/search_light.png) | ![Recipe](screenshots/detail_light.png) |
| ![Home, dark theme](screenshots/home_dark.png) | ![Fridge, dark theme](screenshots/fridge_dark.png) | ![Search, dark theme](screenshots/search_dark.png) | ![Recipe, dark theme](screenshots/detail_dark.png) |

| Favorites | Shopping list | Backup |
|---|---|---|
| ![Favorites](screenshots/favorites_light.png) | ![Shopping list](screenshots/shopping_light.png) | ![Backup](screenshots/backup_light.png) |
| ![Favorites, dark theme](screenshots/favorites_dark.png) | ![Shopping list, dark theme](screenshots/shopping_dark.png) | ![Backup, dark theme](screenshots/backup_dark.png) |

## Getting started

1. Open the project in Android Studio and wait for the Gradle sync.
2. Install Android SDK 37. Gradle uses JDK 25, as set in
   `gradle/gradle-daemon-jvm.properties`.
3. Run `app` on a device with Android 7.0 (API 24) or newer.

The local SDK path is set in `local.properties`, which is not part of the repository.
Checks from PowerShell:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
```

The built APK is at `app/build/outputs/apk/debug/app-debug.apk`.

## Project structure

```text
app/src/main/java/com/css216/qazan/
├── data/
│   ├── model/       domain models and ingredient name matching
│   ├── network/     TheMealDB requests, responses and mapping
│   ├── local/       Room: favorites, fridge and shopping list
│   ├── backup/      backup file format and file access
│   ├── sample/      sample recipes for previews and tests
│   └── repository/  data source interfaces and implementations
└── ui/
    ├── components/  shared UI elements
    ├── navigation/  string routes
    ├── screens/     screens, view models and UI states
    └── theme/       colors, fonts and shapes
```

Each screen is split into a Route and a Screen. The Route gets the ViewModel, and the Screen
draws the state and passes user actions back. `AppContainer` creates the repositories once
in `QazanApplication`, without a dependency injection library.

## Manual check

1. Add `Chicken` and `Rice` to the fridge. Entering ` chicken ` again must not create
   another product.
2. Find recipes by your products, open a dish and add the missing ingredients to the
   shopping list.
3. Save the dish to favorites and mark one item as bought.
4. Restart the app: fridge items, favorites and the shopping list must remain.
5. Switch the theme on the home screen, restart the app and check the choice.
6. Open search and favorites on a large screen: the selected recipe must appear on the
   right, and the open button must lead to the full screen.
7. Turn off the network and check the error message and retry.
8. Open the backup screen from home, save a file, remove a favorite and restore the data
   from the file. Choosing an unrelated file must show an error.

## Team

- [Adilkhan Kerimshe](https://github.com/adilkhanalimberdi): project setup and theme, domain
  models and repositories, navigation and dependency injection, recipe screen, TheMealDB
  integration, Room for favorites and fridge, backup file format and repository, invalid
  server response handling, unit tests.
- [Bekarys Bakhytzhan](https://github.com/ChiriNNi): shared components, home, fridge, search,
  favorites and shopping screens, photo loading, loading and error states, ingredient
  suggestions, shopping list in Room, theme setting, large screen layout.

## Licenses

The code is licensed under [MIT](LICENSE). The Manrope and Playfair Display fonts are
licensed under the SIL Open Font License: [Manrope](licenses/manrope-OFL.txt),
[Playfair Display](licenses/playfair-OFL.txt).

Recipe data and photos: [TheMealDB](https://www.themealdb.com/).
