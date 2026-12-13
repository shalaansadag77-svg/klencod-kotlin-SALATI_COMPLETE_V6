package com.salatipro.presentation.adhan

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.salatipro.SalatiProApplication
import com.salatipro.core.audio.AdhanForegroundService
import com.salatipro.core.audio.AdhanPlaybackState
import com.salatipro.domain.model.AppSettings
import com.salatipro.presentation.theme.IslamicGreenBright
import com.salatipro.presentation.theme.IslamicGreenDarkest
import com.salatipro.presentation.theme.IslamicGreenDeep
import com.salatipro.presentation.theme.IslamicGreenPrimary
import com.salatipro.presentation.theme.SalatiProTheme
import kotlinx.coroutines.launch

class AdhanActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        val app = applicationContext as? SalatiProApplication
        val previewPrayer = intent?.getStringExtra(EXTRA_PREVIEW_PRAYER)

        setContent {
            val scope = rememberCoroutineScope()
            val settings by (app?.container?.settingsRepository?.settings
                ?: kotlinx.coroutines.flow.flowOf(AppSettings())).collectAsState(initial = AppSettings())

            SalatiProTheme(
                themeMode = settings.themeMode,
                accent = settings.colorAccent,
                language = settings.language
            ) {
                AdhanVideoExperienceScreen(
                    settings = settings,
                    overridePrayerName = previewPrayer,
                    onPickVideoUri = { uri ->
                        runCatching {
                            contentResolver.takePersistableUriPermission(
                                uri,
                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                        scope.launch {
                            app?.container?.settingsRepository?.updateSettings {
                                it.copy(customAdhanVideoUri = uri.toString(), adhanVideoEnabled = true)
                            }
                        }
                    },
                    onStop = {
                        startService(Intent(this, AdhanForegroundService::class.java).apply {
                            action = AdhanForegroundService.ACTION_STOP
                        })
                        finish()
                    },
                    onToggleServiceMute = {
                        startService(Intent(this, AdhanForegroundService::class.java).apply {
                            action = AdhanForegroundService.ACTION_TOGGLE_MUTE
                        })
                    },
                    onDismiss = { finish() }
                )
            }
        }
    }

    companion object {
        const val EXTRA_PREVIEW_PRAYER = "extra_preview_prayer"
    }
}

private fun formatAdhanTitle(prayerName: String): String {
    val clean = prayerName.trim()
    return when {
        clean.isBlank() -> "أذان الصلاة"
        clean.startsWith("أذان") -> clean
        else -> "أذان $clean"
    }
}

@Composable
private fun AdhanVideoExperienceScreen(
    settings: AppSettings,
    overridePrayerName: String?,
    onPickVideoUri: (Uri) -> Unit,
    onStop: () -> Unit,
    onToggleServiceMute: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val liveState by AdhanPlaybackState.state.collectAsState()

    val prayerName = (overridePrayerName ?: liveState.prayerName).ifBlank { "الفجر" }
    val prayerTitle = remember(prayerName) { formatAdhanTitle(prayerName) }

    // Resolve either a bundled res/raw/adhan_muadhin.mp4 or a user-imported local video URI
    val videoUri: Uri? = remember(settings.customAdhanVideoUri, settings.adhanVideoEnabled) {
        if (!settings.adhanVideoEnabled) return@remember null
        val custom = settings.customAdhanVideoUri
        if (!custom.isNullOrBlank()) {
            Uri.parse(custom)
        } else {
            val rawId = context.resources.getIdentifier("adhan_muadhin", "raw", context.packageName)
            if (rawId != 0) Uri.parse("android.resource://${context.packageName}/$rawId") else null
        }
    }

    var isVideoPlaying by remember { mutableStateOf(true) }
    var isVideoMuted by remember(settings.adhanVideoAudioEnabled, liveState.isPlaying) {
        // If AdhanForegroundService is already playing audio, mute video audio by default to avoid echo,
        // otherwise respect user's adhanVideoAudioEnabled setting.
        mutableStateOf(!settings.adhanVideoAudioEnabled || liveState.isPlaying)
    }
    var videoPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var videoLoadError by remember { mutableStateOf(false) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            videoLoadError = false
            onPickVideoUri(uri)
        }
    }

    LaunchedEffect(isVideoMuted, videoPlayerRef) {
        val vol = if (isVideoMuted) 0f else 1f
        runCatching { videoPlayerRef?.setVolume(vol, vol) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(IslamicGreenDarkest, IslamicGreenDeep, IslamicGreenPrimary)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Medium-sized video frame occupying ~44% of usable screen height (40–50% spec)
        val targetVideoHeight = (maxHeight * 0.44f).coerceIn(240.dp, 380.dp)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. TOP SECTION: Prominent Prayer Name Title Above Video
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = "صلاتي • حان وقت الصلاة",
                        color = Color(0xFFD1F5E5),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = prayerTitle,
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                if (liveState.cityName.isNotBlank() || settings.selectedCity.arabicName.isNotBlank()) {
                    Text(
                        text = liveState.cityName.ifBlank { settings.selectedCity.arabicName },
                        color = Color(0xFFC5F2DF),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // 2. MIDDLE SECTION: Medium-Sized 3D-Framed Muadhin Video Player (40–50% Screen Height)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(targetVideoHeight)
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color.Black.copy(alpha = 0.45f),
                        spotColor = Color.Black.copy(alpha = 0.45f)
                    ),
                shape = RoundedCornerShape(26.dp),
                color = Color(0xFF041C13),
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.40f), IslamicGreenBright.copy(alpha = 0.35f))
                    )
                )
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (videoUri != null && !videoLoadError) {
                        AndroidView(
                            factory = { ctx ->
                                FrameLayout(ctx).apply {
                                    setBackgroundColor(android.graphics.Color.parseColor("#041C13"))
                                    val vv = VideoView(ctx).apply {
                                        layoutParams = FrameLayout.LayoutParams(
                                            FrameLayout.LayoutParams.MATCH_PARENT,
                                            FrameLayout.LayoutParams.WRAP_CONTENT,
                                            Gravity.CENTER
                                        )
                                        setVideoURI(videoUri)
                                        setOnPreparedListener { mp ->
                                            videoPlayerRef = mp
                                            mp.isLooping = true
                                            val vol = if (isVideoMuted) 0f else 1f
                                            mp.setVolume(vol, vol)
                                            start()
                                            isVideoPlaying = true
                                        }
                                        setOnErrorListener { _, _, _ ->
                                            videoLoadError = true
                                            true
                                        }
                                    }
                                    videoViewRef = vv
                                    addView(vv)
                                }
                            },
                            update = { container ->
                                val vv = container.getChildAt(0) as? VideoView
                                if (vv != null) {
                                    videoViewRef = vv
                                }
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(26.dp))
                        )

                        // Clean minimal video controls overlay (Play/Pause + Mute only)
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = {
                                    val vv = videoViewRef
                                    if (vv != null) {
                                        if (isVideoPlaying) {
                                            vv.pause()
                                            isVideoPlaying = false
                                        } else {
                                            vv.start()
                                            isVideoPlaying = true
                                        }
                                    }
                                },
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Icon(
                                    imageVector = if (isVideoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isVideoPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp).size(22.dp)
                                )
                            }
                            Surface(
                                onClick = { isVideoMuted = !isVideoMuted },
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.55f)
                            ) {
                                Icon(
                                    imageVector = if (isVideoMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = if (isVideoMuted) "تشغيل صوت الفيديو" else "كتم صوت الفيديو",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp).size(22.dp)
                                )
                            }
                        }
                    } else {
                        // Clean dignified fallback when no local Muadhin MP4 has been added yet
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        listOf(IslamicGreenPrimary.copy(alpha = 0.55f), Color(0xFF041C13))
                                    )
                                )
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Mosque,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "إطار فيديو المؤذن جاهز للتشغيل",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "اختر فيديو مؤذن من جهازك أو أضف ملف adhan_muadhin.mp4 في res/raw لعرضه هنا تلقائياً عند الأذان.",
                                color = Color(0xFFC5F2DF),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("اختيار فيديو المؤذن", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 3. BOTTOM SECTION: Prayer Time Info & Clean Action Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (liveState.prayerTimeFormatted.isNotBlank()) {
                    Text(
                        text = liveState.prayerTimeFormatted,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Button(
                    onClick = {
                        runCatching { videoViewRef?.stopPlayback() }
                        onStop()
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD6454D),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.StopCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("إيقاف الأذان", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onToggleServiceMute()
                            isVideoMuted = !isVideoMuted
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            if (liveState.isMuted && isVideoMuted) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (liveState.isMuted && isVideoMuted) "تشغيل الصوت" else "كتم الصوت",
                            color = Color.White
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching { videoViewRef?.pause() }
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("إغلاق", color = Color.White)
                    }
                }
            }
        }
    }
}
