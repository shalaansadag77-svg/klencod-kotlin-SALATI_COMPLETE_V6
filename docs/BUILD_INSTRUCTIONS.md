# SALATI (`صلاتي`) — Build Instructions

## Option 1: Build APK via Klencod IDE (GitHub Actions)
1. Download **`SALATI_COMPLETE_V6.zip`** and import it into **Klencod IDE** as an **Android (Kotlin)** project.
2. Confirm your GitHub account token in Klencod Settings has **`repo`** and **`workflow`** scopes.
3. Start the APK build — every file in this ZIP is strictly `<= 180 KB` to ensure fast, reliable batch uploads without timeout errors.
4. Once GitHub Actions finishes, download and install the generated APK on your Android device (Android 8.0+ / API 26–34).

## Option 2: Build via Android Studio
1. Extract `SALATI_COMPLETE_V6.zip` to a local folder.
2. Open the extracted `salati_pro` directory in **Android Studio (Ladybug or newer)** with **JDK 17**.
3. Wait for Gradle Sync (`AGP 8.6.1`, `Kotlin 2.0.21`, `compileSdk = 34`, `targetSdk = 34`).
4. Build and run on a physical Android device or emulator:
   ```bash
   ./gradlew assembleDebug
   ```
5. For a signed release APK/AAB, configure your keystore in `app/build.gradle.kts` and run:
   ```bash
   ./gradlew assembleRelease
   ```

## Optional: Bundling a Licensed Muadhin Video Inside the APK
If you want a Muadhin video bundled directly inside the APK (instead of picking one from device storage at runtime):
1. Place a properly licensed H.264/AAC `.mp4` video at:
   `app/src/main/res/raw/adhan_muadhin.mp4`
2. `AdhanActivity.kt` automatically detects `res/raw/adhan_muadhin` at runtime via `resources.getIdentifier("adhan_muadhin", "raw", packageName)` with no code changes required.
3. Alternatively, open the Adhan screen inside the app and tap **«اختيار فيديو المؤذن»** to select any local Muadhin video from your phone without increasing APK size.
