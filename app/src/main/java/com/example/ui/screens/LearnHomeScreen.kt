package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClassroomDoc
import com.example.data.model.ClassroomStudentDoc
import com.example.data.model.TrackProgressDoc
import com.example.data.model.UserProfileDoc
import com.example.data.repository.AiPracticeResponse
import com.example.domain.curriculum.WorldLanguagesCurriculum
import com.example.domain.model.CourseUnit
import com.example.domain.model.LearningTrack
import com.example.domain.model.LessonNode
import com.example.domain.model.TrackCategory
import com.example.domain.model.TrackColorToken
import com.example.ui.components.ExpressiveButton
import com.example.ui.components.ExpressiveFilledTonalButton
import com.example.ui.components.ExpressiveHaloBox
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveShapeIconBadge
import com.example.ui.components.ExpressiveWavyProgressBar
import com.example.ui.components.M3LingoMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.StudentClassroomCard
import com.example.ui.components.TeacherClassroomCard
import com.example.ui.components.expressivePress
import com.example.ui.components.rememberExpressiveCornerRadius
import com.example.ui.components.rememberExpressiveMorphShape
import com.example.ui.components.rememberExpressivePressState
import com.example.ui.theme.ChessAccent
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CobaltSecondaryLight
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.MathAccent
import com.example.ui.theme.SoftBurstExpressiveShape
import com.example.ui.theme.SquircleExpressiveShape
import com.example.ui.theme.StarburstExpressiveShape
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import com.example.ui.theme.TangerineTertiaryLight
import kotlinx.coroutines.launch
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LearnHomeScreen(
    profile: UserProfileDoc,
    activeTrack: LearningTrack,
    trackProgress: TrackProgressDoc?,
    mascotTip: String,
    aiNotice: String,
    aiResponse: AiPracticeResponse?,
    aiError: String?,
    isAiLoading: Boolean,
    onTapMascot: () -> Unit,
    onOpenCoursePicker: () -> Unit,
    onStartLesson: (LessonNode) -> Unit,
    onRequestAiPractice: (String) -> Unit,
    onClearAiPractice: () -> Unit,
    onNavigateToShare: () -> Unit,
    modifier: Modifier = Modifier,
    isGuest: Boolean = false,
    onRequestGoogleSignIn: () -> Unit = {},
    onOpenMascotCustomizer: () -> Unit = {},
    cydLanguageTracks: List<LearningTrack> = emptyList(),
    onSelectTrack: (LearningTrack) -> Unit = {},
    onSelectSecondaryCydTrack: (LearningTrack) -> Unit = {},
    classroom: ClassroomDoc? = null,
    classroomStudents: List<ClassroomStudentDoc> = emptyList(),
    onCreateOrUpdateClassroom: (String, String, Int) -> Unit = { _, _, _ -> },
    onJoinClassroom: (String) -> Unit = {},
    onLeaveClassroom: () -> Unit = {}
) {
    val completedLessonIds = trackProgress?.completedLessonIds?.toSet() ?: emptySet()
    var showAiPracticeSheet by remember { mutableStateOf(false) }
    var showCydSecondPickerSheet by remember { mutableStateOf(false) }

    val trackPrimaryColor = when (activeTrack.colorToken) {
        TrackColorToken.COBALT -> CobaltSecondaryLight
        TrackColorToken.TANGERINE -> TangerineTertiaryLight
        TrackColorToken.TEAL -> ChessAccent
        TrackColorToken.PLUM -> MathAccent
        TrackColorToken.GOLD -> Color(0xFFD97706)
        TrackColorToken.EMERALD -> EmeraldPrimaryLight
    }

    val mascotMood = when (activeTrack.category) {
        TrackCategory.CHESS -> MascotMood.CHESS_MASTER
        TrackCategory.MATHEMATICS -> MascotMood.MATH_WIZARD
        else -> MascotMood.HAPPY
    }

    val isTeacher = profile.learnerRole == "Öğretmen"
    val flatLessons = remember(activeTrack) { activeTrack.units.flatMap { it.lessons } }
    val firstIncompleteGlobalIndex = remember(flatLessons, completedLessonIds) {
        flatLessons.indexOfFirst { it.id !in completedLessonIds }
            .let { if (it == -1) flatLessons.size else it }
    }
    val unitOffsets = remember(activeTrack) {
        var runningLessons = 0
        activeTrack.units.mapIndexed { idx, unit ->
            val offset = idx + runningLessons
            runningLessons += unit.lessons.size
            offset
        }
    }
    val headerItemCount = 4 + (if (profile.cydProgram) 1 else 0) + (if (isGuest) 1 else 0)
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val switcherInteraction = remember { MutableInteractionSource() }
                val switcherPressed = rememberExpressivePressState(switcherInteraction)
                val switcherShape = rememberExpressiveMorphShape(switcherInteraction, defaultRadius = 26.dp, pressedRadius = 10.dp)
                val switcherScale by animateFloatAsState(
                    targetValue = if (switcherPressed) 0.96f else 1f,
                    animationSpec = ExpressiveMotion.spatialFast,
                    label = "switcher_scale"
                )
                Surface(
                    onClick = onOpenCoursePicker,
                    shape = switcherShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    interactionSource = switcherInteraction,
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = switcherScale
                            scaleY = switcherScale
                        }
                        .defaultMinSize(minHeight = 48.dp)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            switcherShape
                        )
                        .testTag("course_switcher_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(activeTrack.emoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeTrack.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Kurs Değiştir",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatBadge(
                        icon = Icons.Default.LocalFireDepartment,
                        value = "${profile.streakDays}",
                        tint = StreakFlame,
                        onClick = onNavigateToShare,
                        testTag = "top_streak_badge"
                    )
                    StatBadge(
                        icon = Icons.Default.Bolt,
                        value = "${profile.totalXp}",
                        tint = StreakGold,
                        onClick = {},
                        testTag = "top_xp_badge"
                    )
                    StatBadge(
                        icon = Icons.Default.Favorite,
                        value = "${profile.hearts}",
                        tint = HeartCrimson,
                        onClick = {},
                        testTag = "top_hearts_badge"
                    )
                }
            }
        }

        if (profile.cydProgram) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
                            RoundedCornerShape(24.dp)
                        )
                        .testTag("cyd_dual_language_bar")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🚀 ÇYD İkili Dil Programın",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "2 dil hakkı",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            cydLanguageTracks.take(2).forEachIndexed { idx, langTrack ->
                                val isActiveLang = langTrack.id == activeTrack.id
                                val langInteraction = remember { MutableInteractionSource() }
                                val langPressed = rememberExpressivePressState(langInteraction)
                                val langShape = rememberExpressiveCornerRadius(
                                    selected = isActiveLang,
                                    pressed = langPressed,
                                    unselectedRadius = 18.dp,
                                    selectedRadius = 26.dp,
                                    pressedRadius = 9.dp
                                )
                                val langScale by animateFloatAsState(
                                    targetValue = if (langPressed) 0.96f else 1f,
                                    animationSpec = ExpressiveMotion.spatialFast,
                                    label = "cyd_pill_scale"
                                )
                                Surface(
                                    onClick = { onSelectTrack(langTrack) },
                                    shape = langShape,
                                    color = if (isActiveLang) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    },
                                    tonalElevation = if (isActiveLang) 3.dp else 0.dp,
                                    interactionSource = langInteraction,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .graphicsLayer {
                                            scaleX = langScale
                                            scaleY = langScale
                                        }
                                        .border(
                                            width = if (isActiveLang) 1.5.dp else 1.dp,
                                            color = if (isActiveLang) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = langShape
                                        )
                                        .testTag("cyd_switch_track_${langTrack.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(langTrack.emoji, fontSize = 18.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${idx + 1}. ${langTrack.title}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            color = if (isActiveLang) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                            if (cydLanguageTracks.size < 2) {
                                val pickInteraction = remember { MutableInteractionSource() }
                                val pickPressed = rememberExpressivePressState(pickInteraction)
                                val pickShape = rememberExpressiveMorphShape(pickInteraction, defaultRadius = 22.dp, pressedRadius = 9.dp)
                                Surface(
                                    onClick = { showCydSecondPickerSheet = true },
                                    shape = pickShape,
                                    color = MaterialTheme.colorScheme.secondary,
                                    interactionSource = pickInteraction,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("cyd_pick_second_track_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "➕ 2. Dili Seç",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isGuest) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Misafir Modu",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "İlerlemen cihazda saklanıyor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        ExpressiveFilledTonalButton(
                            onClick = onRequestGoogleSignIn,
                            defaultRadius = 24.dp,
                            pressedRadius = 9.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("guest_upgrade_banner_button")
                        ) {
                            Text("Google'a Bağla", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        item {
            if (profile.learnerRole == "Öğretmen") {
                TeacherClassroomCard(
                    profile = profile,
                    classroom = classroom,
                    students = classroomStudents,
                    isGuest = isGuest,
                    onCreateOrUpdateClassroom = onCreateOrUpdateClassroom,
                    onRequestGoogleSignIn = onRequestGoogleSignIn
                )
            } else {
                StudentClassroomCard(
                    classroom = classroom,
                    isGuest = isGuest,
                    onJoinClassroom = onJoinClassroom,
                    onLeaveClassroom = onLeaveClassroom,
                    onRequestGoogleSignIn = onRequestGoogleSignIn
                )
            }
        }

        item {
            val dailyGoal = profile.dailyGoalXp.coerceAtLeast(1L)
            val dailyProgress = (profile.todayXp.toFloat() / dailyGoal.toFloat()).coerceIn(0f, 1f)
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 4.dp,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    trackPrimaryColor.copy(alpha = 0.12f),
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                )
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExpressiveHaloBox(
                            haloColor = trackPrimaryColor.copy(alpha = 0.16f),
                            size = 98.dp,
                            shape = SoftBurstExpressiveShape(petals = 12)
                        ) {
                            M3LingoMascot(
                                size = 84.dp,
                                mood = mascotMood,
                                onTap = onTapMascot,
                                modifier = Modifier
                                    .expressivePress(pressedScale = 0.92f)
                                    .testTag("home_mascot_button")
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = trackPrimaryColor.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (profile.learnerRole == "Öğretmen") {
                                            "👩‍🏫 Öğretmen"
                                        } else {
                                            "🎓 ${profile.gradeLevel.ifBlank { "5. Sınıf" }}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = trackPrimaryColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                if (activeTrack.category == TrackCategory.LANGUAGE && profile.cydProgram) {
                                    Surface(
                                        shape = RoundedCornerShape(99.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "🚀 ÇYD",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Merhaba, ${profile.name}!",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = mascotTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Günlük Hedef",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${profile.todayXp} / ${profile.dailyGoalXp} XP",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = trackPrimaryColor
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            ExpressiveWavyProgressBar(
                                progress = dailyProgress,
                                color = trackPrimaryColor,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                height = 12.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExpressiveFilledTonalButton(
                                    onClick = { showAiPracticeSheet = true },
                                    defaultRadius = 24.dp,
                                    pressedRadius = 9.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("open_ai_practice_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Akıllı Pratik", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                ExpressiveFilledTonalButton(
                                    onClick = onOpenMascotCustomizer,
                                    defaultRadius = 24.dp,
                                    pressedRadius = 9.dp,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("home_customize_mascot_button")
                                ) {
                                    Icon(Icons.Default.Palette, contentDescription = "Maskotu Özelleştir", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Maskot", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        item(key = "track_progress_jump_strip") {
            val completedInTrack = remember(flatLessons, completedLessonIds) {
                flatLessons.count { it.id in completedLessonIds }
            }
            val trackProgressRatio = if (flatLessons.isNotEmpty()) {
                (completedInTrack.toFloat() / flatLessons.size.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        RoundedCornerShape(24.dp)
                    )
                    .testTag("track_unit_jump_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${activeTrack.units.size} Ünite • ${flatLessons.size} Ders",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isTeacher) {
                                    "Öğretmen erişimi: Tüm ${flatLessons.size} ders önizlemeye açık"
                                } else {
                                    "$completedInTrack / ${flatLessons.size} ders tamamlandı"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (flatLessons.isNotEmpty() && firstIncompleteGlobalIndex < flatLessons.size) {
                            val activeUnitIdx = remember(activeTrack, firstIncompleteGlobalIndex) {
                                var acc = 0
                                var found = 0
                                for (uIdx in activeTrack.units.indices) {
                                    acc += activeTrack.units[uIdx].lessons.size
                                    if (firstIncompleteGlobalIndex < acc) {
                                        found = uIdx
                                        break
                                    }
                                }
                                found
                            }
                            val targetIndex = headerItemCount + activeUnitIdx + firstIncompleteGlobalIndex + 1
                            ExpressiveFilledTonalButton(
                                onClick = {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(targetIndex)
                                    }
                                },
                                defaultRadius = 20.dp,
                                pressedRadius = 9.dp,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("jump_to_current_lesson_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aktif Ders", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    ExpressiveWavyProgressBar(
                        progress = trackProgressRatio,
                        color = trackPrimaryColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        height = 8.dp
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(activeTrack.units, key = { _, u -> "${u.id}_chip" }) { unitIdx, unit ->
                            val unitCompletedCount = unit.lessons.count { it.id in completedLessonIds }
                            val isUnitDone = unit.lessons.isNotEmpty() && unitCompletedCount == unit.lessons.size
                            FilterChip(
                                selected = isUnitDone,
                                onClick = {
                                    val targetBannerIndex = headerItemCount + (unitOffsets.getOrNull(unitIdx) ?: 0)
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(targetBannerIndex)
                                    }
                                },
                                label = {
                                    Text("Ü${unitIdx + 1} ($unitCompletedCount/${unit.lessons.size})")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = trackPrimaryColor.copy(alpha = 0.18f),
                                    selectedLabelColor = trackPrimaryColor
                                ),
                                modifier = Modifier.testTag("unit_jump_chip_${unitIdx + 1}")
                            )
                        }
                    }
                }
            }
        }

        activeTrack.units.forEachIndexed { unitIdx, unit ->
            item(key = unit.id) {
                UnitBannerCard(
                    unit = unit,
                    unitIndex = unitIdx,
                    accentColor = trackPrimaryColor
                )
            }

            val allLessonsBefore = activeTrack.units.take(unitIdx).sumOf { it.lessons.size }
            itemsIndexed(
                items = unit.lessons,
                key = { _, lesson -> lesson.id }
            ) { lessonIdx, lesson ->
                val globalIdx = allLessonsBefore + lessonIdx
                val isCompleted = lesson.id in completedLessonIds
                val isCurrent = globalIdx == firstIncompleteGlobalIndex
                val isLocked = !isTeacher && globalIdx > firstIncompleteGlobalIndex
                val horizontalShift = (sin(globalIdx * 1.15) * 56.0).dp

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    LessonPathNode(
                        lesson = lesson,
                        isCompleted = isCompleted,
                        isCurrent = isCurrent,
                        isLocked = isLocked,
                        accentColor = trackPrimaryColor,
                        modifier = Modifier.offset(x = horizontalShift),
                        onClick = {
                            if (!isLocked) {
                                onStartLesson(lesson)
                            }
                        }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showAiPracticeSheet) {
        var promptText by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = {
                onClearAiPractice()
                showAiPracticeSheet = false
            },
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 8.dp)
                        .size(width = 44.dp, height = 5.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExpressiveHaloBox(
                        haloColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        size = 66.dp
                    ) {
                        M3LingoMascot(size = 54.dp, mood = MascotMood.THINKING)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "M3-Lingo Akıllı Pratik (${activeTrack.title})",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "İstediğin konuda canlı çalışma kartı oluştur",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExpressiveShapeIconBadge(
                            icon = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            iconTint = MaterialTheme.colorScheme.primary,
                            size = 34.dp,
                            iconSize = 18.dp,
                            shape = CloverExpressiveShape()
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = aiNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = promptText,
                        onValueChange = { promptText = it },
                        placeholder = { Text("Örn: Seyahat cümleleri, çatal taktiği, kesirler...") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_practice_prompt_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    ExpressiveButton(
                        onClick = { onRequestAiPractice(promptText) },
                        enabled = !isAiLoading,
                        defaultRadius = 26.dp,
                        pressedRadius = 10.dp,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("ai_practice_send_button")
                    ) {
                        if (isAiLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Send, contentDescription = "Gönder")
                        }
                    }
                }

                if (aiError != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (aiResponse != null) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = aiResponse.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = aiResponse.content,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            aiResponse.samplePhrases.forEach { (term, desc) ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(term, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                        Text(desc, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCydSecondPickerSheet) {
        val availableLanguages = remember(activeTrack.id) {
            WorldLanguagesCurriculum.allBuiltInTracks
                .filter { it.category == TrackCategory.LANGUAGE && it.id != activeTrack.id }
                .take(12)
        }
        ModalBottomSheet(
            onDismissRequest = { showCydSecondPickerSheet = false },
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 8.dp)
                        .size(width = 44.dp, height = 5.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "🌍 2. ÇYD Yabancı Dilini Seç",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ÇYD sınıfında iki yabancı dil hakkın var. ${activeTrack.title} yanına ikinci dilini seç:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableLanguages.forEach { langTrack ->
                        val isSel = langTrack.id == profile.secondaryTrackId
                        val itemInteraction = remember { MutableInteractionSource() }
                        val itemShape = rememberExpressiveMorphShape(itemInteraction, defaultRadius = 22.dp, pressedRadius = 9.dp)
                        Surface(
                            onClick = {
                                onSelectSecondaryCydTrack(langTrack)
                                showCydSecondPickerSheet = false
                            },
                            shape = itemShape,
                            color = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            interactionSource = itemInteraction,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .border(
                                    width = if (isSel) 2.dp else 1.dp,
                                    color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = itemShape
                                )
                                .testTag("home_cyd_second_pick_${langTrack.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(langTrack.emoji, fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(langTrack.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = rememberExpressivePressState(interactionSource)
    val badgeShape = rememberExpressiveMorphShape(interactionSource, defaultRadius = 22.dp, pressedRadius = 8.dp)
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "stat_badge_scale"
    )
    Surface(
        onClick = onClick,
        shape = badgeShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        interactionSource = interactionSource,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 40.dp)
            .border(
                1.dp,
                tint.copy(alpha = 0.25f),
                badgeShape
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CookieExpressiveShape(lobes = 6, lobeDepth = 0.10f))
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            }
            Spacer(modifier = Modifier.width(5.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun UnitBannerCard(
    unit: CourseUnit,
    unitIndex: Int,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = accentColor,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 22.dp, y = (-20).dp)
                    .size(96.dp)
                    .clip(StarburstExpressiveShape(points = 10))
                    .background(Color.White.copy(alpha = 0.10f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "BÖLÜM ${unitIndex + 1}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = unit.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = unit.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CookieExpressiveShape(lobes = 8))
                        .background(Color.White.copy(alpha = 0.24f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${unit.lessons.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonPathNode(
    lesson: LessonNode,
    isCompleted: Boolean,
    isCurrent: Boolean,
    isLocked: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val pulseScale = if (isCurrent) {
        val pulseTransition = rememberInfiniteTransition(label = "node_pulse")
        val animated by pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )
        animated
    } else {
        1f
    }

    val nodeColor = when {
        isCompleted -> StreakGold
        isCurrent -> accentColor
        !isLocked -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val nodeShape = when {
        isCompleted -> StarburstExpressiveShape(points = 10)
        isCurrent -> CookieExpressiveShape(lobes = 8, lobeDepth = 0.09f)
        else -> SquircleExpressiveShape(cornerTension = 0.78f)
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isCurrent) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.onSurface,
                shadowElevation = 3.dp,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text(
                    text = "BAŞLA • +${lesson.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.expressivePress(enabled = !isLocked, pressedScale = 0.92f)
        ) {
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .size(98.dp)
                        .scale(pulseScale)
                        .clip(SoftBurstExpressiveShape(petals = 12))
                        .background(accentColor.copy(alpha = 0.22f))
                )
            }
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .scale(pulseScale)
                    .clip(nodeShape)
                    .background(nodeColor)
                    .clickable(enabled = !isLocked, onClick = onClick)
                    .testTag("lesson_node_${lesson.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isCompleted -> Icons.Default.Check
                        isCurrent || !isLocked -> Icons.Default.PlayArrow
                        else -> Icons.Default.Lock
                    },
                    contentDescription = lesson.title,
                    tint = when {
                        isLocked -> MaterialTheme.colorScheme.onSurfaceVariant
                        !isCompleted && !isCurrent -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> Color.White
                    },
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
    }
}
