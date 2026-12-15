package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.animation.AnimatedVisibility
import com.example.data.local.AppSettings
import com.example.data.local.AppThemeMode
import com.example.data.model.UserProfileDoc
import com.example.domain.curriculum.WorldLanguagesCurriculum
import com.example.domain.model.LearningTrack
import com.example.domain.model.TrackCategory
import com.example.ui.components.ExpressiveButton
import com.example.ui.components.ExpressiveFilledTonalButton
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.ExpressiveShapeIconBadge
import com.example.ui.components.M3LingoMascot
import com.example.ui.components.MascotColorTheme
import com.example.ui.components.MascotMood
import com.example.ui.components.MascotShape
import com.example.ui.components.rememberExpressiveCornerRadius
import com.example.ui.components.rememberExpressivePressState
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CookieExpressiveShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    profile: UserProfileDoc,
    isGuest: Boolean,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleSlowSpeech: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleAutoHints: (Boolean) -> Unit,
    onUpdateGoal: (Int) -> Unit,
    onUpdateStudyPreferences: (String, Boolean) -> Unit,
    onSelectSecondaryCydTrack: (LearningTrack) -> Unit = {},
    onUpdateAccountRole: (String) -> Unit = {},
    onOpenMascotCustomizer: () -> Unit,
    onRetakeOnboarding: () -> Unit,
    onConnectGoogleAccount: () -> Unit,
    onSignOut: () -> Unit,
    onResetDefaults: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    ExpressiveShapeIconBadge(
                        icon = Icons.Default.Settings,
                        contentDescription = null,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        iconTint = MaterialTheme.colorScheme.primary,
                        size = 42.dp,
                        iconSize = 22.dp,
                        shape = CookieExpressiveShape(lobes = 8)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ayarlar",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tema, ses, öğrenme ve hesap tercihlerin",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Section 1: Görünüm ve Tema
            item {
                SettingsGroupCard(
                    title = "Görünüm ve Tema",
                    icon = Icons.Default.Palette,
                    badgeShape = CloverExpressiveShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Text(
                        text = "Tema Modu",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val themeOptions = listOf(
                            Triple(AppThemeMode.SYSTEM, "Sistem", Icons.Default.BrightnessAuto),
                            Triple(AppThemeMode.LIGHT, "Açık", Icons.Default.LightMode),
                            Triple(AppThemeMode.DARK, "Koyu", Icons.Default.DarkMode)
                        )
                        themeOptions.forEach { (mode, label, icon) ->
                            val isSelected = settings.themeMode == mode
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed = rememberExpressivePressState(interactionSource)
                            val cardShape = rememberExpressiveCornerRadius(
                                selected = isSelected,
                                pressed = isPressed,
                                unselectedRadius = 18.dp,
                                selectedRadius = 26.dp,
                                pressedRadius = 9.dp
                            )
                            val scale by animateFloatAsState(
                                targetValue = if (isPressed) 0.95f else 1f,
                                animationSpec = ExpressiveMotion.spatialFast,
                                label = "theme_chip_scale"
                            )
                            Surface(
                                onClick = { onSelectThemeMode(mode) },
                                shape = cardShape,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                border = if (isSelected) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                },
                                interactionSource = interactionSource,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 56.dp)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .testTag("theme_mode_${mode.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        SettingsSwitchRow(
                            icon = Icons.Default.Tune,
                            title = "Material You Dinamik Renk",
                            subtitle = "Cihaz duvar kağıdındaki renkleri uygulamaya yansıt",
                            checked = settings.dynamicColor,
                            onCheckedChange = onToggleDynamicColor,
                            testTag = "settings_dynamic_color_switch"
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    val shapeLabel = MascotShape.fromId(profile.mascotShape).label
                    val colorLabel = MascotColorTheme.fromId(profile.mascotColor).label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            M3LingoMascot(size = 48.dp, mood = MascotMood.HAPPY)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "M3-Lingo Maskotu",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$shapeLabel • $colorLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        ExpressiveFilledTonalButton(
                            onClick = onOpenMascotCustomizer,
                            defaultRadius = 22.dp,
                            pressedRadius = 9.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_open_mascot_customizer")
                        ) {
                            Text("Özelleştir", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Section 2: Ses ve Ders Deneyimi
            item {
                SettingsGroupCard(
                    title = "Ses ve Ders Deneyimi",
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    badgeShape = CookieExpressiveShape(lobes = 8),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    SettingsSwitchRow(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = "Sesli Telaffuz",
                        subtitle = "Kelime ve cümle örneklerini sesli dinle",
                        checked = settings.soundEffectsEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "settings_sound_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SettingsSwitchRow(
                        icon = Icons.Default.SlowMotionVideo,
                        title = "Yavaş Telaffuz Modu",
                        subtitle = "Konuşma hızını yavaşlatarak heceleri daha net duy",
                        checked = settings.slowSpeechEnabled,
                        enabled = settings.soundEffectsEnabled,
                        onCheckedChange = onToggleSlowSpeech,
                        testTag = "settings_slow_speech_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SettingsSwitchRow(
                        icon = Icons.Default.Lightbulb,
                        title = "Hafıza İpuçlarını Otomatik Aç",
                        subtitle = "Sorularda akılda tutma ipucu kutusunu başlangıçta göster",
                        checked = settings.autoShowMemoryHints,
                        onCheckedChange = onToggleAutoHints,
                        testTag = "settings_auto_hints_switch"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SettingsSwitchRow(
                        icon = Icons.Default.Vibration,
                        title = "Dokunsal Titreşim",
                        subtitle = "Cevap kontrolünde dokunsal geri bildirim ver",
                        checked = settings.hapticsEnabled,
                        onCheckedChange = onToggleHaptics,
                        testTag = "settings_haptics_switch"
                    )
                }
            }

            // Section 3: Çalışma Hedefi ve Program
            item {
                SettingsGroupCard(
                    title = "Öğrenme Tercihleri",
                    icon = Icons.Default.Tune,
                    badgeShape = CloverExpressiveShape(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                ) {
                    Text(
                        text = "Hesap Türü",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = profile.learnerRole != "Öğretmen",
                            onClick = { onUpdateAccountRole("Öğrenci") },
                            label = { Text("🎒 Öğrenci") },
                            modifier = Modifier.testTag("settings_role_student_chip")
                        )
                        FilterChip(
                            selected = profile.learnerRole == "Öğretmen",
                            onClick = { onUpdateAccountRole("Öğretmen") },
                            label = { Text("👩‍🏫 Öğretmen") },
                            modifier = Modifier.testTag("settings_role_teacher_chip")
                        )
                    }

                    Text(
                        text = "Günlük XP Hedefi",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20, 50, 100, 150).forEach { goal ->
                            FilterChip(
                                selected = profile.dailyGoalXp == goal.toLong(),
                                onClick = { onUpdateGoal(goal) },
                                label = { Text("$goal XP") },
                                modifier = Modifier.testTag("settings_goal_$goal")
                            )
                        }
                    }

                    Text(
                        text = "Yabancı Dil Programı (${profile.gradeLevel.ifBlank { "5. Sınıf" }})",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = profile.cydProgram,
                            onClick = { onUpdateStudyPreferences(profile.gradeLevel.ifBlank { "5. Sınıf" }, true) },
                            label = { Text("🚀 ÇYD Sınıfı") },
                            modifier = Modifier.testTag("settings_cyd_yes")
                        )
                        FilterChip(
                            selected = !profile.cydProgram,
                            onClick = { onUpdateStudyPreferences(profile.gradeLevel.ifBlank { "5. Sınıf" }, false) },
                            label = { Text("📘 Standart") },
                            modifier = Modifier.testTag("settings_cyd_no")
                        )
                    }

                    AnimatedVisibility(visible = profile.cydProgram) {
                        val candidateTracks = WorldLanguagesCurriculum.allBuiltInTracks
                            .filter {
                                it.category == TrackCategory.LANGUAGE &&
                                    (it.id != profile.activeTrackId || it.id == profile.secondaryTrackId)
                            }
                            .take(8)
                        Column(
                            modifier = Modifier.testTag("settings_cyd_second_lang_section"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "2. ÇYD Yabancı Dili",
                                style = MaterialTheme.typography.labelLarge
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                candidateTracks.forEach { langTrack ->
                                    FilterChip(
                                        selected = profile.secondaryTrackId == langTrack.id,
                                        onClick = { onSelectSecondaryCydTrack(langTrack) },
                                        label = { Text("${langTrack.emoji} ${langTrack.title}") },
                                        modifier = Modifier.testTag("settings_cyd_second_${langTrack.id}")
                                    )
                                }
                            }
                        }
                    }

                    ExpressiveOutlinedButton(
                        onClick = {
                            onBack()
                            onRetakeOnboarding()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_retake_onboarding_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sınıf & Seviye Tanışmasını Yenile", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Section 4: Hesap & Sıfırlama
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isGuest) {
                        ExpressiveButton(
                            onClick = {
                                onBack()
                                onConnectGoogleAccount()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("settings_connect_google_button")
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Google Hesabına Bağla ve Yedekle", fontWeight = FontWeight.Bold)
                        }
                    }

                    ExpressiveOutlinedButton(
                        onClick = onResetDefaults,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_reset_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ayarları Varsayılana Sıfırla", fontWeight = FontWeight.SemiBold)
                    }

                    ExpressiveOutlinedButton(
                        onClick = {
                            onBack()
                            onSignOut()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isGuest) "Giriş Ekranına Dön" else "Google Hesabından Çıkış Yap")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    icon: ImageVector,
    badgeShape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ExpressiveShapeIconBadge(
                    icon = icon,
                    contentDescription = null,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    size = 36.dp,
                    iconSize = 18.dp,
                    shape = badgeShape
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}
