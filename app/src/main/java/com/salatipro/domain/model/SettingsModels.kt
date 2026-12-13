package com.salatipro.domain.model

import kotlinx.serialization.Serializable

enum class AppThemeMode(val arabicName: String) {
    SYSTEM("تلقائي حسب النظام"),
    LIGHT("الوضع النهاري"),
    DARK("الوضع الليلي")
}

enum class AppColorAccent(val arabicName: String, val primaryHex: Long, val deepHex: Long) {
    EMERALD("الأخضر الإسلامي الأصيل", 0xFF0E6B47, 0xFF073D28),
    DEEP_FOREST("أخضر الحرم العميق", 0xFF0B583B, 0xFF052E1E),
    SAGE_EMERALD("الأخضر الزمردي الهادئ", 0xFF147D55, 0xFF09422C),
    OLIVE_GREEN("الأخضر الزيتوني الهادئ", 0xFF2B6E4B, 0xFF153D28)
}

enum class AppLanguage(val arabicName: String, val code: String) {
    ARABIC("العربية", "ar"),
    ENGLISH("English", "en")
}

enum class AiRoutingMode(val arabicName: String) {
    LOCAL_ONLY("الذكاء المحلي المستقل (خصوصية كاملة)"),
    AUTOMATIC("تلقائي (محلي موثّق)"),
    CLOUD_ONLY("خادم خاص اختياري")
}

enum class DhikrAlertStyle(val arabicName: String) {
    SOUND("نغمة تنبيه"),
    VIBRATE("اهتزاز فقط"),
    SILENT("إشعار صامت")
}

@Serializable
data class AdhkarSchedulePlan(
    val id: String,
    val titleArabic: String,
    val categoryId: String,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val repeatDaily: Boolean = true,
    val lastCompletedDateIso: String = ""
)

object AuthenticDhikrCatalog {
    data class Option(val id: String, val text: String)

    val ALL = listOf(
        Option("subhanallah", "سبحان الله"),
        Option("astaghfirullah", "أستغفر الله العظيم"),
        Option("alhamdulillah", "الحمد لله"),
        Option("tahlil", "لا إله إلا الله"),
        Option("salawat", "اللهم صل وسلم على نبينا محمد"),
        Option("subhan_bihamdih", "سبحان الله وبحمده، سبحان الله العظيم"),
        Option("hawqala", "لا حول ولا قوة إلا بالله العلي العظيم"),
        Option("istighfar_full", "أستغفر الله العظيم الذي لا إله إلا هو الحي القيوم وأتوب إليه")
    )

    fun defaultIds(): List<String> = listOf(
        "subhanallah",
        "astaghfirullah",
        "alhamdulillah",
        "tahlil",
        "salawat"
    )
}

@Serializable
data class DhikrReminderSettings(
    val enabled: Boolean = true,
    val intervalHours: Int = 2,
    val dailyCount: Int = 6,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 6,
    val morningEveningEnabled: Boolean = true,
    val afterPrayerEnabled: Boolean = true,
    val istighfarSalawatEnabled: Boolean = true,
    val alertStyle: DhikrAlertStyle = DhikrAlertStyle.VIBRATE,
    val selectedDhikrIds: List<String> = AuthenticDhikrCatalog.defaultIds(),
    val schedules: List<AdhkarSchedulePlan> = defaultAdhkarSchedules()
) {
    companion object {
        fun defaultAdhkarSchedules(): List<AdhkarSchedulePlan> = listOf(
            AdhkarSchedulePlan("sched_morning", "أذكار الصباح", "morning", 6, 30, true, true),
            AdhkarSchedulePlan("sched_evening", "أذكار المساء", "evening", 17, 15, true, true),
            AdhkarSchedulePlan("sched_after_prayer", "أذكار بعد الصلاة", "after_prayer", 12, 45, true, true),
            AdhkarSchedulePlan("sched_sleep", "أذكار النوم", "sleep", 22, 0, true, true),
            AdhkarSchedulePlan("sched_general", "ورد الذكر اليومي", "morning", 10, 0, false, true)
        )
    }
}

@Serializable
data class AppSettings(
    val language: AppLanguage = AppLanguage.ARABIC,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val colorAccent: AppColorAccent = AppColorAccent.EMERALD,
    val quranFontSizeSp: Float = 24f,
    val quranNightMode: Boolean = false,
    val quranMushafContinuousMode: Boolean = false,
    val quranDailyGoalAyahs: Int = 20,
    val quranDailyReadAyahs: Int = 0,
    val quranDailyReadDateIso: String = "",
    val selectedReciterId: String = "ar.alafasy",
    val useGpsLocation: Boolean = false,
    val selectedCity: CityInfo = DEFAULT_CITY,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMethod: AsrJuristicMethod = AsrJuristicMethod.SHAFI,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    val manualOffsets: ManualTimeOffsets = ManualTimeOffsets(),
    val hijriDayOffset: Int = 0,
    val adhanVolumePercent: Int = 85,
    val vibrationEnabled: Boolean = true,
    val vibrationPattern: VibrationPattern = VibrationPattern.STANDARD,
    val respectSilentMode: Boolean = false,
    val respectDndMode: Boolean = false,
    val tasbihSoundEnabled: Boolean = false,
    val showMuezzinAnimation: Boolean = true,
    val adhanVideoEnabled: Boolean = true,
    val adhanVideoAudioEnabled: Boolean = true,
    val customAdhanVideoUri: String? = null,
    val reducedMotion: Boolean = false,
    val showAyahOnHome: Boolean = true,
    val showWorshipOnHome: Boolean = true,
    val aiMemoryEnabled: Boolean = true,
    val preferGpuForLlm: Boolean = true,
    val aiRoutingMode: AiRoutingMode = AiRoutingMode.LOCAL_ONLY,
    val cloudProxyUrl: String = "",
    val cloudAppToken: String = "",
    val cloudModelId: String = "salati-local-v5",
    val fridayReminderEnabled: Boolean = true,
    val suhoorAlertEnabled: Boolean = true,
    val iftarAlertEnabled: Boolean = true,
    val imsakMinutesBeforeFajr: Int = 10,
    val dhikrReminders: DhikrReminderSettings = DhikrReminderSettings(),
    val prayerAlerts: Map<PrayerType, PrayerAlertConfig> = defaultPrayerAlerts()
) {
    companion object {
        val DEFAULT_CITY = CityInfo(
            id = "makkah",
            arabicName = "مكة المكرمة",
            englishName = "Makkah",
            countryArabic = "المملكة العربية السعودية",
            countryEnglish = "Saudi Arabia",
            latitude = 21.4225,
            longitude = 39.8262,
            timeZoneId = "Asia/Riyadh"
        )

        fun defaultPrayerAlerts(): Map<PrayerType, PrayerAlertConfig> = mapOf(
            PrayerType.FAJR to PrayerAlertConfig(
                prayerType = PrayerType.FAJR,
                mode = AlertMode.FULL_ADHAN,
                soundId = "adhan_fajr",
                preAdhanMinutes = 15,
                preAdhanEnabled = true,
                vibrate = true
            ),
            PrayerType.DHUHR to PrayerAlertConfig(PrayerType.DHUHR, AlertMode.FULL_ADHAN, "adhan_default"),
            PrayerType.ASR to PrayerAlertConfig(PrayerType.ASR, AlertMode.FULL_ADHAN, "adhan_default"),
            PrayerType.MAGHRIB to PrayerAlertConfig(PrayerType.MAGHRIB, AlertMode.FULL_ADHAN, "adhan_default"),
            PrayerType.ISHA to PrayerAlertConfig(PrayerType.ISHA, AlertMode.FULL_ADHAN, "adhan_default")
        )
    }
}

@Serializable
data class PrayerLogEntry(
    val dateIso: String,
    val fajr: Boolean = false,
    val dhuhr: Boolean = false,
    val asr: Boolean = false,
    val maghrib: Boolean = false,
    val isha: Boolean = false
) {
    fun completedCount(): Int = listOf(fajr, dhuhr, asr, maghrib, isha).count { it }
}

@Serializable
data class FastingLogEntry(
    val dateIso: String,
    val fasted: Boolean = false,
    val note: String = ""
)
