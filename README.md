# HRM Management System (Mobile App)

A simple Android HRM application built with Kotlin and Android Studio.

## Features
- Employee login
- Dashboard with today's attendance status
- Mark attendance once per day
- View the latest 30 attendance records
- View monthly salary records and payment status
- Store application data in a private internal JSON file

## Demo Login
- Employee ID: `EMP001`
- Password: `1234`

The app creates a demo employee and a sample salary record on first launch.

## Requirements
- Android Studio (recent version)
- Android SDK 35
- JDK 17 (Android Studio bundled JBR is suitable)
- Android 6.0 / API 23 or newer device or emulator

## Run
1. Extract this ZIP.
2. Open Android Studio and choose **Open**.
3. Select the `HRMManagementSystem` folder.
4. Wait for Gradle sync to finish.
5. Start an emulator or connect an Android phone with USB debugging enabled.
6. Click **Run**.

## Storage
Data is saved in `hrm_data.json` inside the app's private internal storage. No external storage permission is needed. App data is removed when the app is uninstalled or its data is cleared.

## Project Structure
```text
HRMManagementSystem/
├── app/
│   ├── src/main/
│   │   ├── java/com/rafin/hrm/MainActivity.kt
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Limitations
This is a beginner-friendly academic demonstration. Demo credentials are stored locally and are not suitable for real authentication. Salary records are read-only in this version. A production HR system needs secure authentication, role-based access and server-side payroll controls.

## Author
Rashedul Islam Rafin
