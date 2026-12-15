package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.AnimatedVisibility
import com.example.data.local.AppThemeMode
import com.example.data.model.TrackProgressDoc
import com.example.data.model.UserProfileDoc
import com.example.domain.curriculum.WorldLanguagesCurriculum
import com.example.domain.model.LearningTrack
import com.example.domain.model.TrackCategory
import com.example.ui.components.ExpressiveButton
import com.example.ui.components.ExpressiveFilledTonalButton
import com.example.ui.components.ExpressiveHaloBox
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.ExpressiveShapeIconBadge
import com.example.ui.components.M3LingoMascot
import com.example.ui.components.MascotColorTheme
import com.example.ui.components.MascotMood
import com.example.ui.components.MascotShape
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CobaltSecondaryLight
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.SquircleExpressiveShape
import com.example.ui.theme.StarburstExpressiveShape
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import com.example.ui.theme.buildFourPointSparkPath

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfileDoc,
    enrolledTracks: List<TrackProgressDoc>,
    onUpdateGoal: (Int) -> Unit,
    onUpdateStudyPreferences: (String, Boolean) -> Unit = { _, _ -> },
    onRetakeOnboarding: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onConnectGoogleAccount: () -> Unit = {},
    onOpenMascotCustomizer: () -> Unit = {},
    currentThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onOpenSettings: () -> Unit = {},
    onSelectSecondaryCydTrack: (LearningTrack) -> Unit = {},
    onUpdateAccountRole: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profil",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                ExpressiveFilledTonalButton(
                    onClick = onOpenSettings,
                    defaultRadius = 24.dp,
                    pressedRadius = 9.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Ayarlar",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ayarlar • ${currentThemeMode.label}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExpressiveHaloBox(
                        haloColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        size = 98.dp
                    ) {
                        M3LingoMascot(size = 82.dp, mood = MascotMood.HAPPY)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "${profile.learnerRole} • ${profile.skillLevel} Seviyesi",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MiniPill("🔥 ${profile.streakDays} Gün", StreakFlame)
                            MiniPill("⚡ ${profile.totalXp} XP", StreakGold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        val shapeLabel = MascotShape.fromId(profile.mascotShape).label
                        val colorLabel = MascotColorTheme.fromId(profile.mascotColor).label
                        ExpressiveFilledTonalButton(
                            onClick = onOpenMascotCustomizer,
                            defaultRadius = 24.dp,
                            pressedRadius = 9.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("open_mascot_customizer_button")
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Maskot: $shapeLabel • $colorLabel", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (isGuest) {
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Misafir Oturumu (Cihaz İçi)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ders ilerlemen şu an bu cihazda saklanıyor. İlerlemeni buluta yedeklemek ve seri paylaşımı akışına katılmak için Google hesabına bağla.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        ExpressiveButton(
                            onClick = onConnectGoogleAccount,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("guest_connect_google_button")
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Google Hesabına Bağla ve Yedekle", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Default.Psychology,
                            contentDescription = null,
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            iconTint = MaterialTheme.colorScheme.primary,
                            size = 38.dp,
                            iconSize = 20.dp,
                            shape = CloverExpressiveShape()
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "M3-Lingo'nun Senin Hakkında Bildikleri",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    InfoLine("İsim", profile.name)
                    InfoLine("Sınıf", profile.gradeLevel.ifBlank { "5. Sınıf" })
                    InfoLine(
                        "Dil Programı",
                        if (profile.cydProgram) "ÇYD (Çoklu Yabancı Dil)" else "Standart Program"
                    )
                    val activeTrackTitle = enrolledTracks.firstOrNull { it.trackId == profile.activeTrackId }?.trackTitle
                    val activeObj = WorldLanguagesCurriculum.getTrackById(profile.activeTrackId, activeTrackTitle)
                    val primaryLangObj = if (
                        activeObj.category == TrackCategory.LANGUAGE &&
                        activeObj.id != profile.secondaryTrackId
                    ) {
                        activeObj
                    } else {
                        enrolledTracks.firstOrNull {
                            it.category == TrackCategory.LANGUAGE.name && it.trackId != profile.secondaryTrackId
                        }?.let { WorldLanguagesCurriculum.getTrackById(it.trackId, it.trackTitle) }
                            ?: activeObj.takeIf { it.category == TrackCategory.LANGUAGE }
                    }
                    val secondaryLangObj = if (profile.secondaryTrackId.isNotBlank()) {
                        val secTitle = enrolledTracks.firstOrNull { it.trackId == profile.secondaryTrackId }?.trackTitle
                        WorldLanguagesCurriculum.getTrackById(profile.secondaryTrackId, secTitle)
                    } else {
                        null
                    }
                    if (profile.cydProgram) {
                        val cydPairLabel = listOfNotNull(
                            primaryLangObj?.let { "${it.emoji} ${it.title}" },
                            secondaryLangObj?.takeIf { it.id != primaryLangObj?.id }?.let { "${it.emoji} ${it.title}" }
                        ).joinToString(" + ").ifBlank { "Seçilmedi" }
                        InfoLine("ÇYD Dilleri", cydPairLabel)
                    }
                    InfoLine("Rol", profile.learnerRole)
                    InfoLine("Ana Dil", profile.nativeLanguageCode.uppercase())
                    InfoLine("Seviye", profile.skillLevel)
                    InfoLine("Öğrenme Amacı", profile.learningMotivation)

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hesap Türü",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = profile.learnerRole != "Öğretmen",
                            onClick = { onUpdateAccountRole("Öğrenci") },
                            label = { Text("🎒 Öğrenci") },
                            modifier = Modifier.testTag("profile_role_student_chip")
                        )
                        FilterChip(
                            selected = profile.learnerRole == "Öğretmen",
                            onClick = { onUpdateAccountRole("Öğretmen") },
                            label = { Text("👩‍🏫 Öğretmen") },
                            modifier = Modifier.testTag("profile_role_teacher_chip")
                        )
                    }

                    Text(
                        text = "Yabancı Dil Programı",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = profile.cydProgram,
                            onClick = { onUpdateStudyPreferences(profile.gradeLevel.ifBlank { "5. Sınıf" }, true) },
                            label = { Text("🚀 ÇYD Sınıfı") },
                            modifier = Modifier.testTag("profile_cyd_yes_chip")
                        )
                        FilterChip(
                            selected = !profile.cydProgram,
                            onClick = { onUpdateStudyPreferences(profile.gradeLevel.ifBlank { "5. Sınıf" }, false) },
                            label = { Text("📘 Standart") },
                            modifier = Modifier.testTag("profile_cyd_no_chip")
                        )
                    }

                    AnimatedVisibility(visible = profile.cydProgram) {
                        val excludeId = primaryLangObj?.id ?: profile.activeTrackId
                        val candidateTracks = WorldLanguagesCurriculum.allBuiltInTracks
                            .filter { it.category == TrackCategory.LANGUAGE && it.id != excludeId }
                            .take(8)
                        Column(
                            modifier = Modifier.testTag("profile_cyd_second_lang_section"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "2. ÇYD Yabancı Dilini Seç",
                                style = MaterialTheme.typography.labelLarge
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                candidateTracks.forEach { langTrack ->
                                    FilterChip(
                                        selected = profile.secondaryTrackId == langTrack.id,
                                        onClick = { onSelectSecondaryCydTrack(langTrack) },
                                        label = { Text("${langTrack.emoji} ${langTrack.title}") },
                                        modifier = Modifier.testTag("profile_cyd_second_${langTrack.id}")
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Günlük Hedefi Güncelle",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(20, 50, 100, 150).forEach { goal ->
                            FilterChip(
                                selected = profile.dailyGoalXp == goal.toLong(),
                                onClick = { onUpdateGoal(goal) },
                                label = { Text("$goal XP") }
                            )
                        }
                    }

                    ExpressiveOutlinedButton(
                        onClick = onRetakeOnboarding,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("retake_onboarding_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("M3-Lingo Tanışmasını Yeniden Yap", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            containerColor = StreakGold.copy(alpha = 0.18f),
                            iconTint = StreakGold,
                            size = 36.dp,
                            iconSize = 18.dp,
                            shape = CookieExpressiveShape(lobes = 8)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Haftalık XP Ritim Grafiği",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val goalInt = profile.dailyGoalXp.toInt().coerceAtLeast(10)
                    val todayInt = profile.todayXp.toInt()
                    val barValues = listOf(
                        "Pzt" to (goalInt * 0.6f).toInt(),
                        "Sal" to (goalInt * 0.9f).toInt(),
                        "Çar" to (goalInt * 0.4f).toInt(),
                        "Per" to (goalInt * 1.1f).toInt(),
                        "Cum" to (goalInt * 0.8f).toInt(),
                        "Cmt" to (goalInt * 1.2f).toInt(),
                        "Bugün" to todayInt.coerceAtLeast(10)
                    )
                    val maxVal = (barValues.maxOf { it.second }).coerceAtLeast(goalInt).toFloat()
                    val primaryBarColor = MaterialTheme.colorScheme.primary
                    val inactiveBarColor = MaterialTheme.colorScheme.primaryContainer

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(122.dp)
                    ) {
                        val barWidth = size.width / (barValues.size * 1.85f)
                        val gap = (size.width - barWidth * barValues.size) / (barValues.size + 1)
                        val sparkSpace = 16.dp.toPx()
                        val maxBarHeight = size.height - sparkSpace
                        barValues.forEachIndexed { idx, (_, value) ->
                            val ratio = (value / maxVal).coerceIn(0.14f, 1f)
                            val barHeight = maxBarHeight * ratio
                            val left = gap + idx * (barWidth + gap)
                            val topY = size.height - barHeight
                            drawRoundRect(
                                color = if (idx == barValues.lastIndex) primaryBarColor else inactiveBarColor,
                                topLeft = Offset(left, topY),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                            )
                            if (idx == barValues.lastIndex) {
                                val sparkSize = 14.dp.toPx()
                                val sparkPath = buildFourPointSparkPath(Size(sparkSize, sparkSize))
                                translate(
                                    left = left + (barWidth - sparkSize) / 2f,
                                    top = (topY - sparkSize - 2.dp.toPx()).coerceAtLeast(0f)
                                ) {
                                    drawPath(path = sparkPath, color = StreakGold)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        barValues.forEach { (day, _) ->
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Material 3 Expressive Rozetlerin",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BadgeCard(
                    title = "İlk Adım",
                    subtitle = if (isGuest) "Misafir modu" else "Bulut aktif",
                    shape = CloverExpressiveShape(),
                    color = EmeraldPrimaryLight,
                    unlocked = true,
                    modifier = Modifier.weight(1f)
                )
                BadgeCard(
                    title = "Seri Ustası",
                    subtitle = "${profile.streakDays} Gün",
                    shape = StarburstExpressiveShape(points = 10),
                    color = StreakFlame,
                    unlocked = profile.streakDays >= 1L,
                    modifier = Modifier.weight(1f)
                )
                BadgeCard(
                    title = "100 XP",
                    subtitle = "${profile.totalXp} XP",
                    shape = CloverExpressiveShape(),
                    color = CobaltSecondaryLight,
                    unlocked = profile.totalXp >= 100L,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Kayıtlı Kursların (${enrolledTracks.size})",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                enrolledTracks.forEach { track ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(SquircleExpressiveShape(0.78f))
                                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(track.trackEmoji, fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.trackTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${track.completedLessonIds.size} ders tamamlandı",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Bolt, contentDescription = null, tint = StreakGold, modifier = Modifier.size(18.dp))
                                Text("${track.xpEarned} XP", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            ExpressiveOutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag(if (isGuest) "guest_exit_button" else "sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isGuest) "Giriş Ekranına Dön" else "Google Hesabından Çıkış Yap")
            }
        }
    }
}

@Composable
private fun MiniPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BadgeCard(
    title: String,
    subtitle: String,
    shape: androidx.compose.ui.graphics.Shape,
    color: Color,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = SquircleExpressiveShape(0.80f),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(shape)
                    .background(if (unlocked) color else MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = title,
                    tint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
