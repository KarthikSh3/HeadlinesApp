# HeadlinesApp

A modern Android News Application built with Jetpack Compose, following Clean Architecture principles and modern Android development practices.

## 🚀 Features

-   **Live Headlines**: Stay updated with the latest news from around the world.
-   **Source Filtering**: Personalize your feed by selecting specific news sources.
-   **Offline Support**: Save articles to read later even without an internet connection.
-   **In-App WebView**: Read full articles without leaving the application.
-   **Material 3 Design**: Clean and responsive user interface using the latest Material Design components.
-   **Persistent Cache**: Smart memory caching for a smooth browsing experience.

## 🛠 Tech Stack

-   **Language**: [Kotlin](https://kotlinlang.org/)
-   **UI**: [Jetpack Compose](https://developer.android.com/jetpack/compose) with Material 3
-   **Dependency Injection**: [Hilt](https://developer.android.com/training/dependency-injection/hilt-android)
-   **Networking**: [Retrofit](https://square.github.io/retrofit/) & [OkHttp](https://square.github.io/okhttp/)
-   **Database**: [Room](https://developer.android.com/training/data-storage/room)
-   **Architecture**: MVVM (Model-View-ViewModel) + Clean Architecture
-   **Async & Streams**: [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) & [Flow](https://kotlinlang.org/docs/flow.html)
-   **Navigation**: [Compose Navigation](https://developer.android.com/jetpack/compose/navigation)
-   **Image Loading**: [Coil](https://coil-kt.github.io/coil/)
-   **Testing**: MockK, Turbine, JUnit4

## 🏗 Project Structure

-   `api/`: Network service definitions (Retrofit).
-   `data/`: Data models and repository implementations.
    -   `local/`: Room Database and DAOs for offline storage.
    -   `remote/`: Network DTOs.
    -   `repository/`: Single source of truth for data.
-   `di/`: Hilt Modules for dependency injection.
-   `presentation/`: UI layer (ViewModels and Compose Screens).
    -   `headlines/`: Main news feed.
    -   `sources/`: News source selection and filtering.
    -   `savedHeadlines/`: Local saved articles.
    -   `webview/`: Full article view.
-   `navigation/`: App navigation logic.

## ⚙️ Setup

1.  Get an API Key from [NewsAPI.org](https://newsapi.org/).
2.  The app uses `buildConfigField` for the API Key. You can update it in `app/build.gradle.kts`:
    ```kotlin
    defaultConfig {
        buildConfigField("String", "API_KEY", "\"YOUR_API_KEY_HERE\"")
    }
    ```
3.  Build and run the project using Android Studio.

## 🧪 Testing

The project includes both unit tests and instrumented tests:
-   **Unit Tests**: Located in `src/test`, covering ViewModels and Repositories.
-   **Instrumented Tests**: Located in `src/androidTest`, covering Database (DAO) operations.

---
Developed as a showcase of modern Android development.
