# SALATI (`صلاتي`) — Known Limitations & Notes

1. **Muadhin Video File Must Be Provided Locally or Bundled by Developer:**
   - No synthetic or unlicensed Muadhin `.mp4` is bundled in `SALATI_COMPLETE_V6.zip`. The dedicated Adhan video player (`AdhanActivity.kt`) is fully implemented and ready: users can pick any local Muadhin video directly from their phone inside the Adhan screen (**«اختيار فيديو المؤذن»**), or developers can drop a licensed `adhan_muadhin.mp4` into `app/src/main/res/raw/`.
2. **Qibla Compass Reference Image:**
   - The 3D-inspired Islamic green Qibla compass (`QiblaScreen.kt`) was designed from scratch to match the SALATI Islamic green 3D design system because no reference compass image was attached in the transformation prompt. If a specific reference image is provided later, the Canvas ring/needle styling can be refined to match it closely.
3. **Offline vs. First-Time Online Surahs & Tafsir:**
   - Surahs included in `quran_verified_surahs.json` work 100% offline immediately. Other Surahs and Al-Tafsir Al-Muyassar fetch verified Uthmani text on first open and cache it locally in Room for subsequent offline reading.
4. **Android 14 Full-Screen Intent & Exact Alarm Permissions:**
   - On Android 14+ (API 34), launching `AdhanActivity` over the lock screen requires the user to grant `USE_FULL_SCREEN_INTENT` and `POST_NOTIFICATIONS` / `SCHEDULE_EXACT_ALARM` in system settings. When full-screen intent is restricted by the OS, `AdhanForegroundService` falls back cleanly to a high-priority actionable Adhan notification.
5. **VM Build Verification:**
   - Because this sandbox does not include the Android SDK or Gradle, APK compilation and physical device testing must be performed in Klencod IDE or Android Studio.
