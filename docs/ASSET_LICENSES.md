# SALATI (`صلاتي`) — Asset Licenses & Attribution

## 1. Visual & Vector Assets
- **App Launcher Icon (`ic_launcher_foreground.xml`), Notification Icon (`ic_notification_mosque.xml`), Widget Background (`widget_bg.xml`), Splash Geometric Star, and 3D Qibla Compass:** Original procedural Android Vector / Jetpack Compose Canvas artwork authored specifically for SALATI. Free for use and redistribution within this project.
- **Material Icons:** Provided via `androidx.compose.material:material-icons-extended` under the Apache License 2.0.

## 2. Islamic Text & Local Datasets
- **`quran_surahs.json` & `quran_verified_surahs.json`:** Verified Uthmani Surah metadata and bundled local Surah text preserved intact from the existing project. Never AI-generated or altered.
- **`adhkar_data.json`, `asma_ul_husna.json`, `cities_world.json`, `salati_ai_kb.json`:** Preserved local verified Islamic references and world city coordinates from the existing project.

## 3. Audio & Video Assets
- **`res/raw/adhan_default.wav`, `res/raw/adhan_fajr.wav`, `res/raw/pre_adhan_tone.wav`:** Existing lightweight local audio assets (`<= 175 KB` each) preserved from the existing project.
- **Muadhin Video (`res/raw/adhan_muadhin.mp4` — Not Bundled):**
  - **Why not bundled:** This offline build environment has no access to verified, redistributable Creative Commons / public-domain Muadhin video footage, and bundling an unverified or multi-MB video would also violate licensing hygiene and Klencod IDE batch upload size limits (`<= 180 KB` per file).
  - **How supported:** `AdhanActivity.kt` implements the complete real `VideoView`/`MediaPlayer` frame (`44%` screen height, rounded 3D frame, original aspect ratio, play/pause, mute) and supports both `res/raw/adhan_muadhin.mp4` (if added by the developer with a verified license) and runtime selection of any local video on the user's phone via **«اختيار فيديو المؤذن»**.
