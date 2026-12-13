# SALATI (`صلاتي`) — Implemented Features (V6)

## 1. Brand & Visual Identity Transformation (Phase 2)
- **Complete User-Facing Rename:** Renamed from `SALATI PRO` / `صلاتي برو` to **`SALATI` / `صلاتي`** across launcher strings (`values/strings.xml`, `values-ar/strings.xml`), `SplashScreen.kt`, `HomeScreen.kt`, `QiblaScreen.kt`, `AdhanActivity.kt`, widget layout & provider, notifications, and About/Settings screens.
- **Upgrade & Data Safety:** Preserved `applicationId = "com.salatipro"`, Room database schema, and DataStore preferences (`salati_pro_prefs`) so existing user data upgrades safely.
- **Premium Islamic Green 3D Design System (Zero Gold):**
  - `Color.kt`, `Theme.kt`, `colors.xml`, `widget_bg.xml`, and `ic_launcher_foreground.xml` unified around Islamic Green (`#0E6B47`, `#073D28`, `#189865`), pure white (`#FFFFFF`), and clean sage neutrals (`#F3F7F4`), with full Light and Dark theme support and **zero gold colors**.
  - `CommonComponents.kt` upgraded with 3D-inspired layered `SalatiCard`, `SalatiHeroCard`, and `SalatiPrimaryButton` featuring subtle top-edge light borders and ambient emerald shadows.
  - `SplashScreen.kt` redesigned with animated 3D 8-point Islamic geometric star emblem and `صلاتي / SALATI` branding.

## 2. Dedicated Adhan Experience with Muadhin Video (Phase 3)
- **`AdhanActivity.kt`:**
  - Displays prominent dynamic prayer title above the video (`أذان الفجر`, `أذان الظهر`, `أذان العصر`, `أذان المغرب`, `أذان العشاء`) plus city name.
  - Renders a **medium-sized 3D-framed video container occupying ~44% of usable screen height** (`40–50%` spec, rounded `26.dp` corners, original aspect ratio preserved inside `VideoView`).
  - Supports both a bundled `res/raw/adhan_muadhin.mp4` resource (resolved dynamically via `resources.getIdentifier`) and user-imported local video files (`customAdhanVideoUri` with persistable URI permission).
  - Includes clean minimal Play/Pause and Mute controls, Stop Adhan button, Audio Mute toggle, Dismiss button, and a dignified Islamic green fallback panel with an inline **"اختيار فيديو المؤذن"** picker when no MP4 is installed yet.
  - Accessible directly from the Home screen via **"معاينة الأذان"** for immediate previewing, and launched via `AdhanForegroundService` full-screen intent on Android 14+.

## 3. Nusuk-Inspired Quran Experience (Phase 4)
- **`QuranScreen.kt` (`QuranScreen` & `SurahReaderScreen`):**
  - **Continue Reading 3D Hero Card** (`آخر قراءة`) with instant resume, Juz indicator, and completion bar.
  - **Daily Quran Reading Goal Tracker** (`الورد القرآني اليومي`) with customizable daily Ayah target (`10 / 20 / 40 / 100`) and live progress bar.
  - **4-Tab Navigation:** `السور` (Surahs), `الأجزاء` (30 Juz), `الصفحات` (604-page Madani index), and `العلامات` (Bookmarks).
  - **Calm Distraction-Free Reader:** Warm ivory-white (`#FCFDFB`) & deep forest night (`#0A1B14`) paper modes (zero gold), ornamental Islamic green Surah banner, toggle between **Continuous Mushaf Mode** and **Verse-by-Verse Mode**, tap-to-toggle full-screen distraction-free reading, font size controls (`18sp–40sp`), Tafsir sheet, audio recitation playback, copy/share, and bookmarks.
  - Strictly preserves verified offline Quran text without AI generation or modification.

## 4. 3D-Inspired Islamic Green Qibla Compass (Phase 5)
- **`QiblaScreen.kt`:**
  - Multi-ring 3D Islamic green compass with beveled emerald outer ring, recessed deep-forest dial dish, live degree ticks (`0°–360°`), tilt perspective (`rotationX`/`rotationY`), crisp white pointer with Kaaba indicator, and white/emerald alignment halo (`<= 4°`) with haptic feedback.
  - Displays bearing angle, Arabic cardinal direction, phone heading, distance to Kaaba (km), sensor accuracy status, magnetic interference warning (µT), calibration instructions dialog, GPS update, and manual city selector fallback.

## 5. Smart Adhkar Reminder System (Phase 6)
- **`DhikrReminderScheduler.kt` & `DhikrReminderReceiver.kt`:**
  - Notification title is strictly **`اذكر الله`** with rotating authentic Dhikr bodies (`سبحان الله`, `أستغفر الله العظيم`, `الحمد لله`, `لا إله إلا الله`, `اللهم صل وسلم على نبينا محمد`, etc.) and **zero app name inserted into title or body**.
  - Customizable interval (`1–4h`), quiet hours, alert style (`Sound / Vibrate / Silent`), toggle on/off, user-selectable Dhikr rotation list, instant test notification button, and boot/time-change rescheduling via `BootAndTimeChangeReceiver`.

## 6. Adhkar Reading Schedules (Phase 7)
- **`AdhkarScreens.kt` & `MainActivity.kt` & `SalatiNavigation.kt`:**
  - Dedicated **"مواعيد القراءة"** tab inside Adhkar with pre-configured daily reading schedules: Morning (`أذكار الصباح`), Evening (`أذكار المساء`), After-Prayer (`أذكار بعد الصلاة`), Before Sleep (`أذكار النوم`), General (`ورد الذكر اليومي`), plus custom user-created personal schedules.
  - Supports enabling/disabling each schedule, adjusting time, marking today's session completed, viewing daily completion progress, and **direct deep-linking** from notifications straight to the corresponding Adhkar category.

## 7. Home Screen Redesign & Independent SALATI AI Integration (Phases 8–9)
- **`HomeScreen.kt`:** 3D-layered Islamic green Home dashboard with next prayer countdown, Adhan video preview button, balanced 3D quick access tiles (Quran, Qibla, Adhkar, Tasbih, Worship Center, SALATI AI), daily prayer + Adhkar schedule progress card, today's prayer times list, Daily Dhikr, and Ayah of the Day.
- **Independent SALATI AI:** Defaults to `AiRoutingMode.LOCAL_ONLY` using the local engine and verified offline Islamic knowledge base (`salati_ai_kb.json`) with no third-party LLM API calls required.
