# 🚀 SwiftDash AI — Intelligent Expense Tracker

**SwiftDash AI** is a premium, high-performance Android application designed to automate your financial life. Built with **Jetpack Compose** and powered by on-device AI patterns, SwiftDash detects, parses, and logs your bank transactions instantly from SMS alerts.

---

## ✨ Key Features

### 🧠 Smart Automation
- **Real-time SMS Parsing**: Advanced regex-based detection for 50+ Indian and international banks (SBI, HDFC, ICICI, etc.).
- **Auto-Categorization**: Intelligently maps merchants to categories (Food, Shopping, Travel) using keyword analysis.
- **Historical Inbox Scan**: Automatically imports your last 30 days of spending on the first launch.

### 🎨 Modern & Fluid UI
- **Glassmorphic Dashboard**: A beautiful, translucent UI with interactive "SwiftDash" branding.
- **Micro-Animations**:
    - **FAB Heartbeat**: A subtle pulsing "Add" button to guide user action.
    - **Chart Growth**: Spending trend bars animate vertically on load.
    - **Cascading Transactions**: Recent items slide into view with a staggered fade-in effect.
- **Refined Bottom Navigation**: High-contrast active states with smooth scaling and a glowing highlight.

### 🛠 Powerful Management
- **Interactive Analytics**: Visualize the last 7 days of spending with a custom-built bar graph.
- **Swipe Actions**: Gestures for quick management—swipe **Left to Delete** and **Right to Edit**.
- **Privacy First**: Biometric authentication support and a dedicated, transparent Privacy Policy.
- **Streamlined Profiles**: Clean initial-based avatars for a professional, clutter-free look.

---

## 🛠 Tech Stack

- **Language**: 100% Kotlin
- **UI Framework**: Jetpack Compose (Material 3)
- **Architecture**: MVVM + Clean Architecture + Repository Pattern
- **Dependency Injection**: Hilt
- **Local Database**: Room (SQLite)
- **Persistence**: DataStore (Preferences)
- **Backend/Auth**: Firebase (Authentication & Firestore sync)
- **Image Handling**: Coil
- **Animation**: Compose Animation APIs (InfiniteTransition, AnimatedVisibility)

---

## 🚀 Getting Started

### 1. Prerequisites
- Android Studio Hedgehog (2023.1.1+)
- JDK 17
- Android SDK 35 (API 35)

### 2. Setup Firebase
1. Create a new project in the [Firebase Console](https://console.firebase.google.com).
2. Register the Android app with package name `com.smartspend.ai`.
3. Download `google-services.json` and place it in the `app/` directory.
4. Enable **Email/Password** in Authentication settings.
5. Enable **Cloud Firestore** in test mode.

### 3. Clone & Build
```bash
git clone <your-repo-url>
# Open in Android Studio and Sync Gradle
```

---

## 📂 Project Directory Structure

```
SmartSpendAI/
├── app/
│   ├── src/main/
│   │   ├── java/com/smartspend/ai/
│   │   │   ├── data/
│   │   │   │   ├── local/       # Room Database, DAOs, and Entities
│   │   │   │   └── repository/  # Data Repositories (Expense, Budget, Auth)
│   │   │   ├── di/              # Hilt Dependency Injection Modules
│   │   │   ├── domain/
│   │   │   │   └── model/       # Domain Models (Expense, Budget, User)
│   │   │   ├── service/         # SMS BroadcastReceiver & Services
│   │   │   ├── ui/
│   │   │   │   ├── navigation/  # NavGraph & Bottom Navigation Logic
│   │   │   │   ├── theme/       # Design System (Color, Shape, Type, Theme)
│   │   │   │   └── screens/
│   │   │   │       ├── home/    # Dashboard with Animated Charts
│   │   │   │       ├── auth/    # Branded Auth Screens (Login, SignUp)
│   │   │   │       ├── profile/ # User Settings & Privacy Policy
│   │   │   │       ├── budget/  # Budget Management
│   │   │   │       ├── expense/ # Add/Edit Expense Workflows
│   │   │   │       └── transactions/ # Gesture-based List
│   │   │   ├── util/            # Utilities (Formatters, Mappers, Preferences)
│   │   │   ├── viewmodel/       # UI State Management (Hilt ViewModels)
│   │   │   ├── MainActivity.kt  # Main Entry Activity
│   │   │   └── SmartSpendApp.kt # Application Class
│   │   ├── res/                 # Resources (Drawables, Mipmaps, Values)
│   │   └── AndroidManifest.xml  # App Manifest & Permissions
├── build.gradle.kts             # Project-level build script
└── README.md                    # Documentation
```

---

## 📲 Sharing with Friends (Direct APK)

1. In Android Studio, go to **Build** > **Build Bundle(s) / APK(s)** > **Build APK(s)**.
2. Once finished, click **Locate** in the popup to find the `app-debug.apk`.
3. Send this file to your friends via WhatsApp, Telegram, or Drive.
4. Note: Friends will need to allow "Installation from Unknown Sources" on their phones to install it.

---

## 🔒 Security & Permissions
SwiftDash AI values your privacy:
- **Local processing**: All SMS data is parsed locally on your device.
- **Permissions**: Requests `READ_SMS` and `RECEIVE_SMS` only when the auto-detect feature is enabled.
- **Biometric Lock**: Secured access via fingerprint or face-unlock.

---

## 📄 License
Copyright © 2024 SwiftDash AI. 
Licensed under the **MIT License**. Free for personal and commercial use.
