# OPM Workout — iOS Host App

The `iosApp/` directory hosts the native SwiftUI shell wrapping the Kotlin Multiplatform + Compose Multiplatform `OpmWorkoutShared` static framework.

## Building on macOS with Xcode

1. Install Xcode 16+ and JDK 21 on macOS.
2. From the repository root, build the shared iOS framework:
   ```bash
   ./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
   # Or for physical iPhone:
   ./gradlew :shared:linkReleaseFrameworkIosArm64
   ```
3. Create or open an iOS App target in Xcode using the Swift files in `iosApp/iosApp/` (`iOSApp.swift`, `ContentView.swift`, `Info.plist`) with deployment target **iOS 16.0+**.
4. Add a Run Script Build Phase before **Compile Sources**:
   ```bash
   cd "$SRCROOT/.."
   ./gradlew :shared:embedAndSignAppleFrameworkForXcode
   ```
5. Link `OpmWorkoutShared.framework` and build & run on an iOS Simulator or device.

## Native iOS Capabilities Wired via KMP `iosMain`

- **Persistence**: `NSUserDefaults` (`KeyValueStorage.ios.kt`)
- **Haptics**: `UIImpactFeedbackGenerator` & `UINotificationFeedbackGenerator` (`HapticEngine.ios.kt`)
- **Daily Reminders**: `UNUserNotificationCenter` with repeating `UNCalendarNotificationTrigger` (`NotificationScheduler.ios.kt`)
- **GitHub Releases Update Check**: `NSURLSession` + `UIApplication.shared.open` (`HttpPlatformClient.ios.kt`, `UrlOpener.ios.kt`)
