# 🏫 Shaale-Vikas

> **School-Alumni Transparency & Infrastructure Support Android App**

**Student:** Ankit Singh | **USN:** 1MV22EC021  
**Platform:** Android (API 26+) | **Language:** Kotlin | **Backend:** Firebase + Cloudinary

---

## 📋 Project Overview

Shaale-Vikas is a digital bridge connecting schools, alumni, donors, and communities for transparent school infrastructure development. Schools post infrastructure needs; supporters track progress and pledge support — all in real time.

---

## ✨ Features

| Feature | Status |
|---|---|
| Needs Dashboard (search + category filter) | ✅ |
| Real-time Progress Tracking Bar | ✅ |
| Donor Hall of Fame (podium + ranked list) | ✅ |
| Before / After Impact Photos | ✅ |
| Pledge Support Button (simulated) | ✅ |
| Admin Editable Dashboard | ✅ |
| Firebase Authentication | ✅ |
| Firebase Firestore (real-time) | ✅ |
| Cloudinary (image hosting alternative) | ✅ |
| Push Notifications (FCM) | ✅ |
| Dark Mode toggle | ✅ |
| Role-based access (Admin / User) | ✅ |

---

## 🏗️ Architecture

```
User/Admin
   │
   ▼
Android App (Kotlin)
   │    ├── SplashActivity
   │    ├── AuthActivity         ← Firebase Auth
   │    ├── MainActivity
   │    │     ├── DashboardFragment   ← Firestore (needs)
   │    │     ├── HallOfFameFragment  ← Firestore (donors)
   │    │     ├── ProgressFragment    ← Firestore (needs + updates)
   │    │     └── ProfileFragment     ← Firestore (users)
   │    ├── NeedDetailActivity   ← Pledge + Updates
   │    ├── AdminDashboardActivity
   │    ├── AddEditNeedActivity  ← Cloudinary (images)
   │    └── ImpactPhotosActivity ← Cloudinary
   │
   ▼
Backend Services
   ├── Firebase
   │     ├── Authentication
   │     └── Cloud Firestore
   │           ├── users/{uid}
   │           ├── needs/{needId}
   │           ├── donors/{uid}
   │           └── updates/{updateId}
   └── Cloudinary
         └── shaale_vikas/ (images)
```

---

## 🚀 Setup Instructions

### Step 1 – Firebase Console
1. Go to **https://console.firebase.google.com**
2. Create a project: **ShaaleVikas**
3. Enable **Email/Password** Authentication
4. Create a **Cloud Firestore** database (Start in **test mode**, then apply rules below)
5. Add an **Android app** with package name: `com.shaalevikas.app`
6. Download **`google-services.json`** and place it at:
   ```
   ShaaleVikas/app/google-services.json
   ```

### Step 2 – Cloudinary (Image Hosting)
1. Sign up at **https://cloudinary.com**
2. Get your **Cloud Name** from the Dashboard.
3. In **Settings → Upload**, add an **Unsigned Upload Preset** named `ml_default`.
4. Update `ShaaleVikasApp.kt` with your Cloud Name:
   ```kotlin
   "cloud_name" to "your_cloud_name"
   ```

### Step 3 – Apply Security Rules
Copy `firestore.rules` contents into Firebase Console → Firestore Rules.

### Step 4 – Set Admin Role
After creating your first user account, open Firestore → `users/{uid}` → set `role = "admin"`.

### Step 5 – Open in Android Studio
1. Open Android Studio (Ladybug / 2023.3+)
2. **File → Open** → select the `ShaaleVikas/` folder
3. Wait for Gradle sync to complete
4. Run on an emulator or physical device (API 26+)

---

## 📂 Project Structure

```
ShaaleVikas/
├── app/
│   ├── src/main/
│   │   ├── java/com/shaalevikas/app/
│   │   │   ├── ShaaleVikasApp.kt           # Application class (Cloudinary init)
│   │   │   ├── activities/
│   │   │   │   ├── SplashActivity.kt
│   │   │   │   ├── AuthActivity.kt
│   │   │   │   ├── MainActivity.kt
│   │   │   │   ├── NeedDetailActivity.kt
│   │   │   │   ├── AddEditNeedActivity.kt
│   │   │   │   ├── AdminDashboardActivity.kt
│   │   │   │   └── ImpactPhotosActivity.kt
│   │   │   ├── fragments/
│   │   │   │   ├── DashboardFragment.kt
│   │   │   │   ├── HallOfFameFragment.kt
│   │   │   │   ├── ProgressFragment.kt
│   │   │   │   └── ProfileFragment.kt
│   │   │   ├── adapters/
│   │   │   │   ├── NeedAdapter.kt
│   │   │   │   ├── DonorAdapter.kt
│   │   │   │   ├── ProgressNeedAdapter.kt
│   │   │   │   ├── UpdateAdapter.kt
│   │   │   │   ├── AdminNeedAdapter.kt
│   │   │   │   └── ImpactPhotoAdapter.kt
│   │   │   ├── models/
│   │   │   │   ├── SchoolNeed.kt
│   │   │   │   ├── Donor.kt
│   │   │   │   ├── User.kt
│   │   │   │   └── Update.kt
│   │   │   └── utils/
│   │   │       ├── FirebaseRepository.kt   # All DB + Cloudinary operations
│   │   │       ├── Extensions.kt           # Kotlin extension helpers
│   │   │       ├── ThemeManager.kt         # Dark mode
│   │   │       └── ShaaleVikasMessagingService.kt # FCM
│   │   ├── res/
│   │   │   ├── layout/         # XML layouts
│   │   │   ├── drawable/       # Icons + backgrounds
│   │   │   ├── values/         # strings, colors, themes (NoActionBar fixed)
│   │   │   ├── navigation/     # nav_graph.xml
│   │   │   ├── menu/           # bottom nav + toolbar menus
│   │   │   └── xml/            # network_security_config.xml
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   └── google-services.json
├── firestore.rules
└── README.md
```

---

## 📜 Tech Stack

- **Language:** Kotlin 1.9.22
- **Min SDK:** 26 (Android 8.0) | **Target SDK:** 34
- **Backend:** Firebase (Auth, Firestore, FCM)
- **Image Hosting:** Cloudinary SDK 3.1.2
- **Navigation:** Jetpack Navigation Component
- **Image loading:** Glide 4.16.0
- **Image picker:** dhaval2404/imagepicker 2.1
- **Animations:** Lottie 6.3.0
- **Architecture:** Single-activity + fragments

---

*Shaale-Vikas — Building Better Schools Together* 🏫
