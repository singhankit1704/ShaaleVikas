# 🏫 Shaale-Vikas

> **School-Alumni Transparency & Infrastructure Support Android App**

**Student:** Ankit Singh | **USN:** 1MV22EC021  
**Platform:** Android (API 24+) | **Language:** Kotlin | **Backend:** Firebase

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
| Firebase Storage (image upload) | ✅ |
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
   │    ├── AddEditNeedActivity  ← Firebase Storage (images)
   │    └── ImpactPhotosActivity ← Firebase Storage
   │
   ▼
Firebase
   ├── Authentication
   ├── Cloud Firestore
   │     ├── users/{uid}
   │     ├── needs/{needId}
   │     ├── donors/{uid}
   │     └── updates/{updateId}
   └── Cloud Storage
         ├── needs/before/
         ├── needs/after/
         └── avatars/{uid}/
```

---

## 🚀 Setup Instructions

### Step 1 – Firebase Console
1. Go to **https://console.firebase.google.com**
2. Create a project: **ShaaleVikas**
3. Enable **Email/Password** Authentication
4. Create a **Cloud Firestore** database (Start in **test mode**, then apply rules below)
5. Enable **Firebase Storage**
6. Add an **Android app** with package name: `com.shaalevikas.app`
7. Download **`google-services.json`** and place it at:
   ```
   ShaaleVikas/app/google-services.json
   ```

### Step 2 – Apply Security Rules
Copy `firestore.rules` and `storage.rules` contents into Firebase Console → Firestore Rules / Storage Rules.

### Step 3 – Set Admin Role
After creating your first user account, open Firestore → `users/{uid}` → set `role = "admin"`.

### Step 4 – Open in Android Studio
1. Open Android Studio (Ladybug / 2023.3+)
2. **File → Open** → select the `ShaaleVikas/` folder
3. Wait for Gradle sync to complete
4. Run on an emulator or physical device (API 24+)

### Step 5 – Add JitPack for MPAndroidChart & ImagePicker
Add to **`settings.gradle`** under `repositories`:
```groovy
maven { url 'https://jitpack.io' }
```

---

## 📂 Project Structure

```
ShaaleVikas/
├── app/
│   ├── src/main/
│   │   ├── java/com/shaalevikas/app/
│   │   │   ├── ShaaleVikasApp.kt           # Application class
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
│   │   │       ├── FirebaseRepository.kt   # All DB operations
│   │   │       ├── Extensions.kt           # Kotlin extension helpers
│   │   │       ├── ThemeManager.kt         # Dark mode
│   │   │       └── ShaaleVikasMessagingService.kt # FCM
│   │   ├── res/
│   │   │   ├── layout/         # 17 XML layouts
│   │   │   ├── drawable/       # Icons + backgrounds
│   │   │   ├── values/         # strings, colors, themes, dimens
│   │   │   ├── navigation/     # nav_graph.xml
│   │   │   ├── menu/           # bottom nav + toolbar menus
│   │   │   ├── anim/           # fade_in, fade_out, slide_up
│   │   │   └── xml/            # network_security_config.xml
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── google-services.json    ← ADD THIS (see Step 1)
├── firestore.rules
├── storage.rules
├── build.gradle
├── settings.gradle
├── gradle.properties
└── README.md
```

---

## 🔑 Firestore Data Schema

### `needs` collection
```json
{
  "id": "auto-generated",
  "title": "Fix leaking classroom roof",
  "description": "3 classrooms have severe water leakage...",
  "category": "Classroom",
  "priority": "High",
  "status": "Open",
  "targetAmount": 50000,
  "raisedAmount": 12000,
  "pledgeCount": 24,
  "schoolName": "Govt High School, Hubli",
  "location": "Hubli, Karnataka",
  "beforeImageUrl": "https://...",
  "afterImageUrl": "",
  "schoolId": "uid",
  "createdAt": 1715000000000,
  "updatedAt": 1715000000000
}
```

### `donors` collection (keyed by user UID)
```json
{
  "id": "uid",
  "name": "Rahul Sharma",
  "email": "rahul@example.com",
  "pledgeCount": 7,
  "totalContribution": 21000,
  "badge": "Champion",
  "isAlumni": true,
  "graduationYear": 2018,
  "pledgedNeedIds": ["needId1", "needId2"]
}
```

### `updates` collection
```json
{
  "needId": "needId",
  "title": "Foundation work complete",
  "description": "Brickwork started today...",
  "progressPercent": 45,
  "postedBy": "Admin",
  "postedAt": 1715000000000
}
```

---

## 🎨 Design System

| Token | Value |
|---|---|
| Primary | `#3B5BDB` (Deep Indigo) |
| Secondary | `#F76707` (Vibrant Orange) |
| Background | `#F8F9FA` |
| Surface | `#FFFFFF` |
| Priority Critical | `#C92A2A` |
| Priority High | `#FF6B6B` |
| Priority Medium | `#FCC419` |
| Priority Low | `#51CF66` |
| Font | Inter (Google Fonts) |
| Card radius | 16 dp |

---

## 📜 Tech Stack

- **Language:** Kotlin 1.9.22
- **Min SDK:** 24 (Android 7.0) | **Target SDK:** 34
- **Firebase BOM:** 32.7.0
- **Navigation:** Jetpack Navigation Component 2.7.6
- **Image loading:** Glide 4.16.0
- **Image picker:** dhaval2404/imagepicker 2.1
- **Animations:** Lottie 6.3.0
- **Dots indicator:** tbuonomo/dotsindicator 5.0
- **Architecture:** Single-activity + fragments (MVVM-lite with coroutines)

---

## 📱 Screen Walkthrough

1. **Splash** – Animated logo with school building icon
2. **Login/Register** – Email/password auth, alumni toggle
3. **Dashboard** – Needs cards with priority colour, progress bar, search & filter
4. **Need Detail** – Full description, before/after photos, pledge dialog, update timeline
5. **Hall of Fame** – Gold/silver/bronze podium + ranked donor list with badges
6. **Progress** – Overall progress bar + per-need progress list + Impact Photos gallery
7. **Profile** – Avatar, badge, pledge stats, dark mode toggle, logout
8. **Admin Panel** (admin only) – Stats header + full CRUD for needs + Add Need FAB

---

*Shaale-Vikas — Building Better Schools Together* 🏫
