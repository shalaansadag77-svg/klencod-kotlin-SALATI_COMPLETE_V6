# SALATI (`صلاتي`) — Comprehensive Project Audit (Phase 1)

**Audit Scope:** Existing Android codebase under `salati_pro/` (`applicationId = "com.salatipro"`).  
**Target Transformation:** Upgrade from `SALATI PRO` / `صلاتي برو` into the polished, unified **SALATI / صلاتي** Islamic Android application (V6), preserving all working architecture, user data, and independent local SALATI AI integration.

---

## 1. Existing Architecture & Module Inventory

| Layer | Location | Key Files | Status Before V6 |
|---|---|---|---|
| **App Entry & DI** | `com.salatipro` / `di/` | `MainActivity.kt`, `SalatiProApplication.kt`, `AppContainer.kt` | Clean manual DI container; `applicationId = "com.salatipro"`, `compileSdk = 34`, `minSdk = 26`, `targetSdk = 34`, Kotlin 2.0.21, Compose BOM `2024.09.03`. |
| **Domain Models** | `domain/model/` | `PrayerModels.kt`, `QuranModels.kt`, `AdhkarModels.kt`, `AdhanModels.kt`, `CalendarModels.kt`, `SettingsModels.kt` | Complete Kotlinx Serialization models; `DhikrReminderSettings` lacked custom Dhikr selection & structured Adhkar reading schedules; `AppSettings` lacked custom Adhan video URI and daily Quran reading goal. |
| **Calculation Engines** | `core/calculation/` | `PrayerTimesCalculator.kt`, `HijriCalendarEngine.kt`, `QiblaCalculator.kt` | Verified offline astronomical calculations (Umm al-Qura, MWL, ISNA, Egypt, Karachi), Umm al-Qura / tabular Hijri conversion with day offset, great-circle Qibla bearing & Kaaba distance. |
| **Audio & Foreground Service** | `core/audio/` | `AdhanAudioPlayer.kt`, `AdhanForegroundService.kt`, `AdhanPlaybackState.kt`, `AdhanStorageHelper.kt`, `QuranAudioController.kt` | Android 14 (`FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK`) compliant; Media3 ExoPlayer for Adhan & Quran audio; `res/raw/` includes `adhan_default.wav` (174 KB), `adhan_fajr.wav` (168 KB), `pre_adhan_tone.wav` (41 KB). |
| **Scheduling & Notifications** | `core/scheduling/`, `core/notifications/` | `AdhanAlarmScheduler.kt`, `AdhanAlarmReceiver.kt`, `DhikrReminderScheduler.kt`, `DhikrReminderReceiver.kt`, `BootAndTimeChangeReceiver.kt`, `DailyRescheduleWorker.kt`, `NotificationHelper.kt` | Exact alarm scheduling with boot persistence. **Defect found:** `DhikrReminderScheduler` inserted `"ذكر الله — صلاتي برو"` as notification title (violating the clean `"اذكر الله"` requirement with zero app name) and had no dedicated scheduled Adhkar reading plans (Morning, Evening, After-Prayer, Sleep, Personal) with deep linking. |
| **Sensors, Location & Widget** | `core/sensors/`, `core/location/`, `core/widget/` | `CompassSensorManager.kt`, `LocationManagerHelper.kt`, `PrayerTimesWidgetProvider.kt` | Magnetometer + rotation vector sensor fusion with magnetic interference detection (µT) and tilt angles; home-screen widget used old Deep Blue theme and old `"صلاتي برو"` name. |
| **Persistence** | `data/local/` | `SalatiDatabase.kt` (Room), `Daos.kt`, `Entities.kt`, `SettingsDataStore.kt` (DataStore), `LocalAssetDataSource.kt` | Preserves prayer logs, fasting logs, bookmarks, favorite surahs, tasbih counters, Hifz progress, AI chats/memories, and settings in `salati_pro_prefs`. Must keep `applicationId` and storage keys unchanged to protect user data. |
| **Independent SALATI AI** | `core/ai/`, `presentation/ai/` | `SalatiAiEngine.kt`, `AiEngineRouter.kt`, `IslamicKnowledgeRepository.kt`, `LocalLlmInferenceEngine.kt`, `OnDeviceModelManager.kt`, `CloudAiEngine.kt`, `SalatiAiScreen.kt` | Integrated as one feature module. **Audit finding:** `AiRoutingMode.AUTOMATIC` defaulted to cloud-first and `AppSettings` referenced external proxy fields. For V6, we keep SALATI AI strictly local/independent (verified local Islamic KB + optional on-device engine) with no third-party LLM API calls required. |
| **UI & Theme** | `presentation/` | `theme/`, `components/`, `splash/`, `home/`, `adhan/`, `quran/`, `qibla/`, `adhkar/`, `worship/`, `more/`, `navigation/` | **Major visual gap:** Used a Deep Navy Blue (`#0B2340`) identity with flat Material cards and `"SALATI PRO"` / `"صلاتي برو"` branding across 21 files. |

---

## 2. Verified Gaps & Issues Identified for V6 Transformation

1. **Brand Identity Mismatch (21 files):** User-facing strings, splash screen, widget, notifications, About section, and headers still displayed `SALATI PRO` / `Salati Pro` / `صلاتي برو` instead of `SALATI` / `صلاتي`.
2. **Visual Identity Mismatch (Deep Blue vs. Premium Islamic Green 3D):** `Color.kt`, `Theme.kt`, `colors.xml`, `widget_bg.xml`, `ic_launcher_foreground.xml`, `HomeScreen.kt`, `QiblaScreen.kt`, `SplashScreen.kt`, and `AdhanActivity.kt` were anchored on Deep Navy (`#0B2340`) instead of a unified **Premium Islamic Green + White + Neutral** 3D-inspired design system (with zero gold).
3. **Adhan Experience Lacked Video Player:** `AdhanActivity.kt` rendered a 2D Canvas illustration rather than a dedicated medium-sized (~40–50% screen height) rounded 3D-framed video player for a Muadhin calling the Adhan (`أذان الفجر`, `أذان الظهر`, etc.) with play/pause, mute, original aspect ratio, and local video import/preview support.
4. **Quran Reader Needed Nusuk-Inspired Redesign:** `QuranScreen.kt` had basic Surah list & reader, but lacked a calm Nusuk-inspired distraction-free full-screen reading mode, dedicated Juz/Page quick navigation, daily reading goal tracker, instant font/theme overlay controls, and clear verified-offline vs. external text status.
5. **Qibla Compass Needed Complete 3D Green Redesign:** `QiblaScreen.kt` used a dark navy metallic dial instead of a refined 3D-inspired Islamic green multi-ring compass with crisp Kaaba pointer, alignment glow, sensor accuracy banner, and calibration guide.
6. **Smart Dhikr Reminders & Adhkar Reading Schedules:**
   - `DhikrReminderScheduler.kt` put `"ذكر الله — صلاتي برو"` in the title instead of strictly `"اذكر الله"` with rotating authentic Dhikr bodies and zero app name.
   - Users could not choose which Dhikr phrases rotate or schedule dedicated Adhkar reading sessions (Morning, Evening, After-Prayer, Sleep, General, Personal) with completion tracking and deep-linking straight to the relevant Adhkar category.
7. **Klencod IDE Build & Upload Compatibility:** Previous builds proved that keeping every single file in the ZIP `<= 180 KB` ensures smooth GitHub Actions batch uploads in Klencod IDE (`compileSdk = 34`, `targetSdk = 34`, Kotlin `2.0.21`, AGP `8.6.1`).

---

## 3. Preservation Guarantees
- **Application ID:** Kept as `com.salatipro` so existing installations, Room DB, and DataStore preferences upgrade seamlessly without data loss.
- **Verified Offline Data Preserved:** `quran_surahs.json`, `quran_verified_surahs.json`, `adhkar_data.json`, `asma_ul_husna.json`, `cities_world.json`, `salati_ai_kb.json`, and raw Adhan audio files remain intact and unmodified in religious text accuracy.
- **Working Modules Preserved:** Prayer calculator, Hijri calendar, Ramadan tracker, Prayer/Fasting log, Asma ul Husna, Hifz center, Worship center, Unified search, Backup/Restore, Widget, and independent SALATI AI remain fully wired and accessible.
