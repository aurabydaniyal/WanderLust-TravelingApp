# WanderLust Travel (VisionLensAI)

Android travel booking & tour management app featuring a Liquid Glass UI, local SQLite persistence, Admin Control Center, and Cloud Firestore synchronization.

## Features
- **User Dashboard**: Browse tour destinations in Linear or Grid view, filter by continent, view destination maps, and contact 24/7 travel support.
- **Seat Scheduler & Ticket Reservations**: Interactive date picker, city/area input, multi-seat stepper, live total balance calculation, and `#WL-XXXXXX` ticket generation with pay-at-sight instructions in User Profile.
- **Admin Control Center**: Manage tour places (CRUD + image upload), registered students/users (CRUD), and user bookings (confirm payment or delete), with one-tap SQLite → Firebase sync.
- **Dual Persistence**: Local SQLite (`WanderLust.db`) synchronized with Firebase Cloud Firestore (`places`, `users`, `bookings`).

## Setup After Cloning
Firebase credentials (`app/google-services.json` and `.env`) are intentionally excluded via `.gitignore`.

1. Open [Firebase Console](https://console.firebase.google.com/) and create or select your project with **Cloud Firestore** enabled (`places`, `users`, `bookings` collections).
2. Register an Android app with package name `com.example.visionlensai`.
3. Download `google-services.json` and place it at:
   ```text
   app/google-services.json
   ```
   *(See `app/google-services.json.example` and `.env.example` for the expected structure.)*
4. Sync Gradle and run the app from Android Studio.
