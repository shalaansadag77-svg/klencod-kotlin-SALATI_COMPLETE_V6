package com.salatipro.presentation.home

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.core.util.DateTimeUtils
import com.salatipro.domain.model.AlertMode
import com.salatipro.domain.model.PrayerAlertConfig
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.adhan.AdhanActivity
import com.salatipro.presentation.components.*
import com.salatipro.presentation.theme.IslamicGreenBright
import com.salatipro.presentation.theme.IslamicGreenDeep
import com.salatipro.presentation.theme.IslamicGreenPrimary
import java.time.LocalDate

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.homeState.collectAsState()
    val todayLog by viewModel.todayPrayerLog.collectAsState()
    val readingProgress by viewModel.readingProgress.collectAsState()
    val todayTimes = state.todayTimes
    val nextPrayer = state.nextPrayer
    val todayIso = LocalDate.now().toString()

    val schedulesDone = state.settings.dhikrReminders.schedules.count { it.lastCompletedDateIso == todayIso }
    val schedulesTotal = state.settings.dhikrReminders.schedules.count { it.enabled }.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clean Brand Header (صلاتي + Hijri & Gregorian Dates + City Pill)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "صلاتي",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = state.hijriDate.formattedArabic(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = DateTimeUtils.formatGregorianArabic(state.gregorianDate),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                        text = state.settings.selectedCity.arabicName,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        icon = Icons.Rounded.LocationOn
                    )
                }
            }
        }

        // 2. 3D Islamic Green Next Prayer Hero Card with Adhan Video Preview Button
        item {
            SalatiHeroCard {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (nextPrayer?.isTomorrow == true) "الصلاة القادمة (غداً)" else "الصلاة القادمة",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFC5F2DF),
                            fontWeight = FontWeight.SemiBold
                        )
                        StatusPill(
                            text = if (state.readiness.hasExactAlarmPermission && state.readiness.hasNotificationPermission)
                                "الأذان مفعّل" else "تفعيل التنبيهات",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White,
                            icon = Icons.Rounded.NotificationsActive
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = nextPrayer?.prayerType?.arabicName ?: "—",
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        nextPrayer?.let {
                            Text(
                                text = DateTimeUtils.formatTime(it.targetTime),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFC5F2DF),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = nextPrayer?.let { DateTimeUtils.formatCountdown(it.remainingMillis) } ?: "00:00:00",
                                fontSize = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Surface(
                            onClick = {
                                val intent = Intent(context, AdhanActivity::class.java).apply {
                                    putExtra(AdhanActivity.EXTRA_PREVIEW_PRAYER, nextPrayer?.prayerType?.arabicName ?: "الفجر")
                                }
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayCircleOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("معاينة الأذان", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. 3D-Inspired Quick Access Grid (Balanced Islamic App Priority)
        item {
            SalatiSectionHeader(title = "الخدمات الأساسية")
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Quick3DTile("القرآن الكريم", "تلاوة ومصحف", Icons.Rounded.MenuBook, Modifier.weight(1f), highlighted = true) { onNavigate("quran") }
                    Quick3DTile("بوصلة القبلة", "اتجاه دقيق 3D", Icons.Rounded.Explore, Modifier.weight(1f)) { onNavigate("qibla") }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Quick3DTile("الأذكار والمواعيد", "تذكير وجدولة", Icons.Rounded.AutoStories, Modifier.weight(1f)) { onNavigate("adhkar") }
                    Quick3DTile("التسبيح", "عداد إلكتروني", Icons.Rounded.TouchApp, Modifier.weight(1f)) { onNavigate("tasbih") }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Quick3DTile("مركز العبادات", "السجل والحفظ", Icons.Rounded.FactCheck, Modifier.weight(1f)) { onNavigate("worship_center") }
                    Quick3DTile("مساعد صلاتي", "استعلام محلي", Icons.Rounded.AutoAwesome, Modifier.weight(1f)) { onNavigate("salati_ai") }
                }
            }
        }

        // 4. Daily Worship & Quran Progress Card
        item {
            val done = todayLog.completedCount()
            val progressFraction = done / 5f
            SalatiCard(onClick = { onNavigate("prayer_log") }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("تقدمك اليومي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Spacer(Modifier.height(4.dp))
                        Text("$done من 5 صلوات • $schedulesDone/$schedulesTotal أوراد أذكار", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Text("آخر قراءة: سورة ${readingProgress.lastSurahName} (آية ${readingProgress.lastAyahNumber})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(62.dp)) {
                        CircularProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 6.dp
                        )
                        Text("${(progressFraction * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 5. Daily Prayer Times Section
        item {
            SalatiSectionHeader(
                title = "مواقيت الصلاة اليوم",
                subtitle = state.settings.calculationMethod.arabicName,
                trailing = {
                    TextButton(onClick = { onNavigate("adhan_manager") }) { Text("إعدادات الأذان") }
                }
            )
        }
        todayTimes?.allOrdered()?.forEach { (type, zdt) ->
            item(key = type.name) {
                val isNext = nextPrayer?.prayerType == type && !nextPrayer.isTomorrow
                val alertMode = state.settings.prayerAlerts[type]?.mode ?: AlertMode.OFF
                SalatiCard(
                    onClick = { if (type.isObligatory) onNavigate("adhan_manager") },
                    elevationDp = if (isNext) 6.dp else 2.dp,
                    containerColor = if (isNext) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isNext) {
                                Surface(shape = RoundedCornerShape(10.dp), color = IslamicGreenPrimary) {
                                    Text(
                                        text = type.arabicName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = type.arabicName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = DateTimeUtils.formatTime(zdt),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (type.isObligatory) {
                            Switch(
                                checked = alertMode != AlertMode.OFF,
                                onCheckedChange = { enabled ->
                                    val cur = state.settings.prayerAlerts[type] ?: PrayerAlertConfig(type)
                                    val nextMode = if (enabled) AlertMode.FULL_ADHAN else AlertMode.OFF
                                    viewModel.updateSettings { s ->
                                        s.copy(prayerAlerts = s.prayerAlerts + (type to cur.copy(mode = nextMode)))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // 6. Daily Dhikr & Ayah of the Day
        state.duaOfTheDay?.let { dhikr ->
            item {
                SalatiCard(onClick = { onNavigate("adhkar") }) {
                    Text("ذكر اليوم", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(dhikr.arabicText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(dhikr.reference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        state.ayahOfTheDay?.let { (ayahText, ayahRef) ->
            item {
                SalatiCard(onClick = { onNavigate("quran") }) {
                    Text("آية اليوم", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text(ayahText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(ayahRef, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun Quick3DTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(92.dp)
            .shadow(
                elevation = if (highlighted) 8.dp else 4.dp,
                shape = shape,
                ambientColor = IslamicGreenDeep.copy(alpha = 0.18f),
                spotColor = IslamicGreenDeep.copy(alpha = 0.22f)
            ),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) Color.White.copy(alpha = 0.28f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        val bgModifier = if (highlighted) {
            Modifier.background(Brush.linearGradient(listOf(IslamicGreenDeep, IslamicGreenPrimary, IslamicGreenBright)))
        } else {
            Modifier.background(MaterialTheme.colorScheme.surface)
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .then(bgModifier)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (highlighted) Color.White.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = title,
                        tint = if (highlighted) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (highlighted) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (highlighted) Color(0xFFC5F2DF) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
