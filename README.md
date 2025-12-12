# Installation Instructions

## 1. Requirements
- **Android Studio Meerkat (2024.3.1 Patch 1)** or later  
- **JDK 11** (project uses Java 11 source compatibility)  
- **Gradle 8.11.1** (handled automatically by Android Studio)  
- **Android device or emulator with Android 7.0+**  
  - **Min SDK Version:** 24  
  - **Target SDK Version:** 35 (Android 15.0)  
- **Compile SDK Version:** 36  

---

## 2. Clone the Repository
```bash
git clone https://github.com/dgulerd/Milk_Predictor.git
cd Milk_Predictor
```

## 3. Open the Project in Android Studio
1. Launch Android Studio.
2. Select “Open an existing project”.
3. Choose the Milk_Predictor folder.
4. Wait for Gradle sync to complete (dependencies download automatically).

## 4. Build the Project
- Go to **Build > Make Project** in Android Studio.
- Ensure the project builds successfully without errors.

## 5. Run the Application
**On a physical device**
1. Enable USB debugging on your Android device.
2. Connect the device via USB.
3. Click **Run > Run 'app'** in Android Studio.

**On an emulator**
1. Open **Device Manager** in Android Studio.
2. Create a new virtual device (Android 7.0 or higher).
3. Start the emulator and run the app via **Run > Run 'app'**.

## 6. Optional: Install Using the APK
If you prefer to install the APK directly:
1. After building the project, locate the APK at:
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```
2. Copy the file to your device.
3. Open the APK to install the application.

## 7. Additional Notes
- The machine learning model is included as a serialized file within the project and runs locally on the device—no internet connection is required for predictions.
- Background inference is handled through ExecutorService, ensuring the UI remains responsive.
