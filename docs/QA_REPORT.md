# SALATI (`صلاتي`) — Quality Assurance Report (V6)

## 1. Environment Transparency
- **Verification Environment:** Linux x86_64 sandbox with Python 3.11.
- **Android Toolchain Availability:** Neither the Android SDK nor Gradle (`./gradlew`) nor an Android emulator is installed in this sandbox environment.
- **Honest Build Scope:** APK compilation (`assembleDebug` / `assembleRelease`) and on-device runtime testing were **not** executed in this sandbox and must be run in **Klencod IDE (GitHub Actions)** or **Android Studio** following `docs/BUILD_INSTRUCTIONS.md`.

## 2. Automated Static Verification Performed
All checks below were executed programmatically against the packaged `salati_pro/` source tree:

| Check Category | Scope | Result |
|---|---|---|
| **Kotlin Lexical & Brace Integrity** | All `.kt` source files under `app/src/main/java/` | Verified balanced `{ }`, `( )`, `[ ]` and valid package declarations across all Kotlin files. |
| **XML Well-Formedness** | All `.xml` files (`AndroidManifest.xml`, `res/values*`, `res/drawable*`, `res/layout*`, `res/mipmap*`, `res/xml*`) | Verified valid XML parsing via `xml.etree.ElementTree`. |
| **JSON Asset Integrity** | All 6 bundled JSON assets (`adhkar_data.json`, `asma_ul_husna.json`, `cities_world.json`, `quran_surahs.json`, `quran_verified_surahs.json`, `salati_ai_kb.json`) | Verified valid UTF-8 JSON parsing via `json.loads`. |
| **Brand Rename Audit** | All `.kt` and `.xml` files under `app/src/main/` | Verified **0** remaining user-facing occurrences of `SALATI PRO`, `Salati Pro`, or `صلاتي برو`. |
| **Zero-Gold Design Audit** | All `.kt` and `.xml` files under `app/src/main/` | Verified **0** gold hex color codes (`#D4AF37`, `#FFD700`, `#C9A227`, `#E5C158`, `#B8860B`, `#DAA520`, etc.). |
| **Clean Dhikr Notification Audit** | `DhikrReminderScheduler.kt` & `DhikrReminderReceiver.kt` | Verified notification title is strictly `"اذكر الله"` with rotating authentic Dhikr bodies and **0** app name references in notification text. |
| **Klencod IDE File-Size Safety** | Every file packaged inside `SALATI_COMPLETE_V6.zip` | Verified every individual file is `<= 180 KB` so Klencod IDE GitHub Actions batch uploads complete without HTTP 401/timeout hangs. |
| **ZIP Archive Integrity** | `SALATI_COMPLETE_V6.zip` | Verified via Python `zipfile.ZipFile.testzip()` with zero corrupted entries. |

## 3. Recommended On-Device Verification Checklist (Post-Build)
1. Install the compiled APK from Klencod IDE or Android Studio and confirm launcher icon & display name show **صلاتي** (Arabic) / **SALATI** (English).
2. Open Home → tap **معاينة الأذان** → verify prayer title (`أذان ...`), medium ~44% height rounded video frame, and pick a local Muadhin `.mp4` via **اختيار فيديو المؤذن** to confirm playback, aspect ratio, pause/play, and mute.
3. Open **القرآن الكريم** → test Surah/Juz/Pages/Bookmarks tabs, Daily Reading Goal dialog, Continuous Mushaf toggle, Light/Dark reading mode, font size +/-, and full-screen tap-to-toggle mode.
4. Open **بوصلة القبلة** → verify 3D Islamic green compass rotation, alignment haptic feedback, calibration dialog, and manual city fallback.
5. Open **الأذكار** → tap the bell icon → tap **تجربة إشعار «اذكر الله» الآن** → verify the notification displays strictly `اذكر الله` as title and an authentic Dhikr as body with no app name.
6. Open **الأذكار → مواعيد القراءة** → toggle a schedule, mark a session read, and confirm tapping a scheduled reminder opens the matching Adhkar category.
