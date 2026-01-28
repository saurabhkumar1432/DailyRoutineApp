# Build Instructions for DailyFlow Android App

## Quick Start

### Option 1: Using Android Studio (Recommended)

1. **Install Android Studio**
   - Download from: https://developer.android.com/studio
   - Install with default settings

2. **Open the Project**
   - Launch Android Studio
   - Click "Open" and select the `DailyRoutineApp` folder
   - Wait for Gradle sync to complete (may take a few minutes on first run)

3. **Update SDK Path** (if needed)
   - Open `local.properties`
   - Update `sdk.dir` to point to your Android SDK location
   - Example Windows: `sdk.dir=C\:\\Users\\YourUsername\\AppData\\Local\\Android\\Sdk`
   - Example Mac: `sdk.dir=/Users/YourUsername/Library/Android/sdk`

4. **Run the App**
   - Connect an Android device (enable USB debugging) OR start an emulator
   - Click the green "Run" button (or press Shift+F10)
   - Select your device/emulator
   - App will build and install automatically

### Option 2: Using Command Line

1. **Prerequisites**
   - Install JDK 8 or higher
   - Install Android SDK
   - Set ANDROID_HOME environment variable

2. **Build APK**
   ```bash
   cd DailyRoutineApp
   
   # Windows
   gradlew.bat assembleDebug
   
   # Mac/Linux
   ./gradlew assembleDebug
   ```

3. **Install on Device**
   ```bash
   # Find the APK at: app/build/outputs/apk/debug/app-debug.apk
   
   # Install via ADB
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

## Troubleshooting

### Gradle Sync Failed
- Check internet connection (Gradle needs to download dependencies)
- Update Gradle wrapper: `./gradlew wrapper --gradle-version=8.2`
- Invalidate caches: File → Invalidate Caches / Restart

### SDK Not Found
- Open SDK Manager in Android Studio
- Install Android SDK Platform 34
- Install Android SDK Build-Tools 34.0.0

### Build Errors
- Clean project: Build → Clean Project
- Rebuild: Build → Rebuild Project
- Check `build.gradle` files for correct versions

## Project Requirements

- **Minimum Android Version**: Android 7.0 (API 24)
- **Target Android Version**: Android 14 (API 34)
- **Gradle Version**: 8.2
- **Kotlin Version**: 1.9.20
- **Android Gradle Plugin**: 8.2.0

## App Features

✅ Offline-first (no internet required)
✅ Local SQLite database
✅ Material Design 3 UI
✅ Dark theme
✅ Simple navigation
✅ Task management
✅ Progress tracking

## Next Steps After Building

1. Launch the app
2. Click "Create My Daily Routine" on welcome screen
3. Sample tasks will be added automatically
4. Start checking off tasks as you complete them
5. View your progress in the History tab

## Customization

Want to customize the app? Check these files:
- **Colors**: `app/src/main/res/values/colors.xml`
- **Strings**: `app/src/main/res/values/strings.xml`
- **Theme**: `app/src/main/res/values/themes.xml`
- **Database**: `app/src/main/java/com/dailyflow/routine/data/DatabaseHelper.kt`

## Support

For issues or questions:
1. Check the README.md file
2. Review the code comments
3. Check Android Studio's Build output for specific errors
