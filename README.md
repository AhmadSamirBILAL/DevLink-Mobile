# 📱 DevLink Mobile - Android Freelance Platform (Kotlin & Jetpack Compose)

A modern, full-featured Android application adapting the **DevLink** freelance matchmaking platform for mobile devices. Built with **Kotlin**, **Jetpack Compose**, and **Room Database**.

---

## 🚀 Key Features

- **Multi-Role Authentication**: Seamless role-based user management for `Client`, `Developer`, and `Admin`.
- **Project Discovery & Filtering**: Interactive catalog allowing developers to browse, filter, and apply for freelance software projects.
- **Client Project Management**: Clients can post new project offers, review developer applications, and approve/reject candidates.
- **Private Collaborative Workspace**: Real-time project dashboard featuring:
  - Messaging channel between client and developer
  - Deliverable file attachment submission
  - Live GPS Location Sharing integration
- **Review & Rating System**: Post-delivery feedback and rating system for completed projects.
- **Admin Supervision Dashboard**: Administrative oversight for managing users, project moderation, and platform statistics.
- **Modern Jetpack Compose UI**: Dynamic UI transitions built using `AnimatedContent` and `AnimatedVisibility`.
- **Offline First Architecture**: Local database persistence powered by **Room DB**.
- **Unit Testing**: Comprehensive business logic test suite.

---

## 🔑 Demo Credentials

> **Default Password for all demo accounts**: `password123`

| Role | Email Address |
| :--- | :--- |
| **Admin** | `admin@example.com` |
| **Client** | `client1@example.com` |
| **Client** | `client2@example.com` |
| **Developer** | `dev1@example.com` |
| **Developer** | `dev2@example.com` |
| **Developer** | `dev3@example.com` |

---

## 🛠️ Built With

- **Language**: Kotlin 1.9+
- **UI Framework**: Jetpack Compose (Material3)
- **Architecture**: MVVM (Model-View-ViewModel) with StateFlow / LiveData
- **Database**: Android Room Database (SQLite abstraction)
- **Asynchronous Processing**: Kotlin Coroutines & Flow
- **Device Sensors**: Location Gateway (GPS Location Sharing)
- **Build System**: Gradle (Kotlin DSL)

---

## 🚀 Getting Started

### Open in Android Studio

1. Clone or download the repository.
2. Open Android Studio and select **Open** -> Navigate to the `DevLinkMobile` directory.
3. Allow Gradle to sync dependencies.
4. Run on an Android Emulator or physical device (Android 8.0+ / API 26+).

### Local Command Line Build

From the root directory:

```bash
# Build Debug APK
./gradlew assembleDebug

# Run Unit Tests
./gradlew testDebugUnitTest
```

---

## 📝 Course Project Context

Developed as part of the **SY43** mobile development course at **UTBM** (Université de Technologie de Belfort-Montbéliard).
