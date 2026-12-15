package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalAppSettings
import com.example.domain.model.ChessPiece
import com.example.domain.model.Exercise
import com.example.domain.model.LearningTrack
import com.example.domain.model.LessonMemoryGuide
import com.example.domain.model.LessonNode
import com.example.domain.model.MemoryCardItem
import com.example.domain.model.TrackCategory
import com.example.ui.components.ExpressiveButton
import com.example.ui.components.ExpressiveHaloBox
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveOutlinedButton
import com.example.ui.components.ExpressiveWavyProgressBar
import com.example.ui.components.InteractiveChessBoard
import com.example.ui.components.M3LingoMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.expressivePress
import com.example.ui.components.rememberExpressiveCornerRadius
import com.example.ui.components.rememberExpressiveMorphShape
import com.example.ui.components.rememberExpressivePressState
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.EmeraldPrimaryLight
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SquircleExpressiveShape
import com.example.ui.theme.StarburstExpressiveShape
import com.example.ui.theme.StreakFlame
import com.example.ui.theme.StreakGold
import com.example.ui.theme.TangerineTertiaryLight

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LessonScreen(
    track: LearningTrack,
    lesson: LessonNode,
    streakDays: Int,
    onSpeak: (String, String?) -> Unit,
    onLessonFinished: (earnedXp: Int) -> Unit,
    onShareStreakAfterLesson: () -> Unit,
    onExit: () -> Unit
) {
    var showMemoryWarmup by remember(lesson.id) { mutableStateOf(lesson.memoryGuide != null) }
    var showStorySheet by remember { mutableStateOf(false) }

    BackHandler {
        if (showStorySheet) {
            showStorySheet = false
        } else {
            onExit()
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(5) }
    var correctCount by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var isCompleted by remember { mutableStateOf(false) }

    val appSettings = LocalAppSettings.current
    val haptic = LocalHapticFeedback.current

    // Per-exercise state
    var selectedMcIndex by remember { mutableStateOf<Int?>(null) }
    val selectedOrderWords = remember(currentIndex) { mutableStateListOf<String>() }
    var selectedLeftPair by remember(currentIndex) { mutableStateOf<String?>(null) }
    val matchedLefts = remember(currentIndex) { mutableStateMapOf<String, Boolean>() }
    var selectedMathChoice by remember(currentIndex) { mutableStateOf<String?>(null) }
    var showHintHook by remember(currentIndex, appSettings.autoShowMemoryHints) {
        mutableStateOf(appSettings.autoShowMemoryHints)
    }

    // Chess puzzle state
    var chessSelectedSq by remember(currentIndex) { mutableStateOf<String?>(null) }
    var chessMovedFrom by remember(currentIndex) { mutableStateOf<String?>(null) }
    var chessMovedTo by remember(currentIndex) { mutableStateOf<String?>(null) }

    var checkedState by remember(currentIndex) { mutableStateOf<Boolean?>(null) } // null = not checked, true = correct, false = wrong

    val exercises = lesson.exercises
    val currentExercise = exercises.getOrNull(currentIndex)

    if (isCompleted || currentExercise == null) {
        val accuracy = ((correctCount.toFloat() / exercises.size.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)
        val totalXpEarned = lesson.xpReward + (correctCount * 5)

        LessonCompleteCelebration(
            lessonTitle = lesson.title,
            xpEarned = totalXpEarned,
            accuracyPercent = accuracy,
            streakDays = streakDays,
            memoryGuide = lesson.memoryGuide,
            onShareStreak = onShareStreakAfterLesson,
            onContinue = onExit
        )
        return
    }

    val activeGuide = lesson.memoryGuide
    if (showMemoryWarmup && activeGuide != null) {
        LessonMemoryWarmup(
            track = track,
            lessonTitle = lesson.title,
            guide = activeGuide,
            onSpeak = onSpeak,
            onStartExercises = { showMemoryWarmup = false },
            onExit = onExit
        )
        return
    }

    val progress by animateFloatAsState(
        targetValue = (currentIndex + (if (checkedState == true) 1 else 0)) / exercises.size.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "lesson_progress"
    )

    val mascotMood = when (checkedState) {
        true -> MascotMood.CELEBRATING
        false -> MascotMood.ENCOURAGING
        null -> when (currentExercise) {
            is Exercise.ChessPuzzle -> MascotMood.CHESS_MASTER
            is Exercise.MathInput -> MascotMood.MATH_WIZARD
            else -> MascotMood.HAPPY
        }
    }

    val canCheck = when (currentExercise) {
        is Exercise.MultipleChoice -> selectedMcIndex != null
        is Exercise.WordOrder -> selectedOrderWords.isNotEmpty()
        is Exercise.MatchPairs -> matchedLefts.size == currentExercise.pairs.size
        is Exercise.MathInput -> selectedMathChoice != null
        is Exercise.ChessPuzzle -> chessMovedFrom != null && chessMovedTo != null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("lesson_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Dersten Çık")
                }

                ExpressiveWavyProgressBar(
                    progress = progress,
                    modifier = Modifier.weight(1f),
                    color = EmeraldPrimaryLight,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    height = 15.dp
                )

                Spacer(modifier = Modifier.width(8.dp))

                if (activeGuide != null) {
                    IconButton(
                        onClick = { showStorySheet = true },
                        modifier = Modifier.testTag("lesson_story_reopen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = "Ders Hikayesini Aç",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Favorite, contentDescription = "Can", tint = HeartCrimson, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$hearts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = HeartCrimson
                    )
                }
            }

            // Main exercise area
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // M3-Lingo prompt header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    M3LingoMascot(size = 64.dp, mood = mascotMood)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (comboCount >= 2) {
                            Text(
                                text = "🔥 $comboCount Üst Üste Doğru!",
                                style = MaterialTheme.typography.labelMedium,
                                color = StreakFlame,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = currentExercise.prompt,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (currentExercise.memoryHook.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val hintInteraction = remember { MutableInteractionSource() }
                        val hintPressed = rememberExpressivePressState(hintInteraction)
                        val hintPillShape = rememberExpressiveCornerRadius(
                            selected = showHintHook,
                            pressed = hintPressed,
                            unselectedRadius = 16.dp,
                            selectedRadius = 26.dp,
                            pressedRadius = 9.dp
                        )
                        val hintScale by animateFloatAsState(
                            targetValue = if (hintPressed) 0.96f else 1f,
                            animationSpec = ExpressiveMotion.spatialFast,
                            label = "hint_pill_scale"
                        )
                        Surface(
                            onClick = { showHintHook = !showHintHook },
                            shape = hintPillShape,
                            color = if (showHintHook) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            interactionSource = hintInteraction,
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = hintScale
                                    scaleY = hintScale
                                }
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("exercise_memory_hook_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = TangerineTertiaryLight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (showHintHook) "Akılda Tutma İpucunu Gizle" else "💡 Akılda Tutma İpucu",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = if (showHintHook) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = showHintHook) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        TangerineTertiaryLight.copy(alpha = 0.45f),
                                        RoundedCornerShape(18.dp)
                                    )
                            ) {
                                Text(
                                    text = "🧠 ${currentExercise.memoryHook}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                // Exercise Body
                when (currentExercise) {
                    is Exercise.MultipleChoice -> {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = currentExercise.highlightText,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                if (currentExercise.speakText != null && track.ttsLocaleTag != null) {
                                    IconButton(
                                        onClick = { onSpeak(currentExercise.speakText, track.ttsLocaleTag) },
                                        modifier = Modifier.testTag("tts_speak_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Seslendir",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }

                        currentExercise.options.forEachIndexed { idx, option ->
                            val isSelected = selectedMcIndex == idx
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed = rememberExpressivePressState(interactionSource)
                            val optionShape = rememberExpressiveCornerRadius(
                                selected = isSelected,
                                pressed = isPressed && checkedState == null,
                                unselectedRadius = 18.dp,
                                selectedRadius = 28.dp,
                                pressedRadius = 10.dp
                            )
                            val scale by animateFloatAsState(
                                targetValue = if (isPressed && checkedState == null) 0.97f else 1f,
                                animationSpec = ExpressiveMotion.spatialFast,
                                label = "mc_scale"
                            )
                            val letterLabel = ('A' + idx).toString()
                            Surface(
                                onClick = { if (checkedState == null) selectedMcIndex = idx },
                                shape = optionShape,
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerLowest,
                                tonalElevation = if (isSelected) 4.dp else 2.dp,
                                interactionSource = interactionSource,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .defaultMinSize(minHeight = 48.dp)
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        shape = optionShape
                                    )
                                    .testTag("mc_option_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(
                                                if (isSelected) CookieExpressiveShape(lobes = 8)
                                                else SquircleExpressiveShape(0.75f)
                                            )
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceContainerHigh
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letterLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    is Exercise.WordOrder -> {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentExercise.sourceSentence,
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                if (currentExercise.speakText != null && track.ttsLocaleTag != null) {
                                    IconButton(onClick = { onSpeak(currentExercise.speakText, track.ttsLocaleTag) }) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Dinle", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }

                        // Answer tray
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                        ) {
                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (selectedOrderWords.isEmpty()) {
                                    Text(
                                        text = "Aşağıdaki kelimelere dokunarak cümleyi kur...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    selectedOrderWords.forEach { word ->
                                        val wordInteraction = remember { MutableInteractionSource() }
                                        val wordPressed = rememberExpressivePressState(wordInteraction)
                                        val wordShape = rememberExpressiveMorphShape(wordInteraction, defaultRadius = 22.dp, pressedRadius = 8.dp)
                                        val wordScale by animateFloatAsState(
                                            targetValue = if (wordPressed && checkedState == null) 0.94f else 1f,
                                            animationSpec = ExpressiveMotion.spatialFast,
                                            label = "word_tray_scale"
                                        )
                                        Surface(
                                            onClick = { if (checkedState == null) selectedOrderWords.remove(word) },
                                            shape = wordShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            interactionSource = wordInteraction,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = wordScale
                                                scaleY = wordScale
                                            }
                                        ) {
                                            Text(
                                                text = word,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Word bank
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            currentExercise.wordBank.forEach { word ->
                                val alreadyUsed = word in selectedOrderWords
                                val bankInteraction = remember { MutableInteractionSource() }
                                val bankPressed = rememberExpressivePressState(bankInteraction)
                                val bankShape = rememberExpressiveMorphShape(bankInteraction, defaultRadius = 24.dp, pressedRadius = 9.dp)
                                val bankScale by animateFloatAsState(
                                    targetValue = if (bankPressed && !alreadyUsed && checkedState == null) 0.94f else 1f,
                                    animationSpec = ExpressiveMotion.spatialFast,
                                    label = "word_bank_scale"
                                )
                                Surface(
                                    onClick = {
                                        if (checkedState == null && !alreadyUsed) {
                                            selectedOrderWords.add(word)
                                        }
                                    },
                                    enabled = !alreadyUsed,
                                    shape = bankShape,
                                    color = if (alreadyUsed) MaterialTheme.colorScheme.surfaceContainerHighest
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    interactionSource = bankInteraction,
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = bankScale
                                            scaleY = bankScale
                                        }
                                        .defaultMinSize(minHeight = 48.dp)
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant,
                                            bankShape
                                        )
                                ) {
                                    Text(
                                        text = word,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (alreadyUsed) Color.Transparent else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }

                    is Exercise.MatchPairs -> {
                        val rightItems = remember(currentIndex) { currentExercise.pairs.map { it.second }.shuffled() }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                currentExercise.pairs.forEach { (left, _) ->
                                    val isMatched = matchedLefts[left] == true
                                    val isSel = selectedLeftPair == left
                                    val pairInteraction = remember { MutableInteractionSource() }
                                    val pairPressed = rememberExpressivePressState(pairInteraction)
                                    val pairShape = rememberExpressiveCornerRadius(
                                        selected = isSel,
                                        pressed = pairPressed && !isMatched && checkedState == null,
                                        unselectedRadius = 18.dp,
                                        selectedRadius = 26.dp,
                                        pressedRadius = 9.dp
                                    )
                                    val pairScale by animateFloatAsState(
                                        targetValue = if (pairPressed && !isMatched && checkedState == null) 0.96f else 1f,
                                        animationSpec = ExpressiveMotion.spatialFast,
                                        label = "pair_left_scale"
                                    )
                                    Surface(
                                        onClick = { if (!isMatched && checkedState == null) selectedLeftPair = left },
                                        enabled = !isMatched,
                                        shape = pairShape,
                                        color = when {
                                            isMatched -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                            isSel -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                                        },
                                        interactionSource = pairInteraction,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .graphicsLayer {
                                                scaleX = pairScale
                                                scaleY = pairScale
                                            }
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(
                                            text = left,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rightItems.forEach { right ->
                                    val isMatched = currentExercise.pairs.any { it.second == right && matchedLefts[it.first] == true }
                                    val rightInteraction = remember { MutableInteractionSource() }
                                    val rightPressed = rememberExpressivePressState(rightInteraction)
                                    val rightShape = rememberExpressiveMorphShape(rightInteraction, defaultRadius = 18.dp, pressedRadius = 9.dp)
                                    val rightScale by animateFloatAsState(
                                        targetValue = if (rightPressed && !isMatched && checkedState == null) 0.96f else 1f,
                                        animationSpec = ExpressiveMotion.spatialFast,
                                        label = "pair_right_scale"
                                    )
                                    Surface(
                                        onClick = {
                                            val chosenLeft = selectedLeftPair
                                            if (chosenLeft != null && !isMatched && checkedState == null) {
                                                val matchCorrect = currentExercise.pairs.any { it.first == chosenLeft && it.second == right }
                                                if (matchCorrect) {
                                                    matchedLefts[chosenLeft] = true
                                                    selectedLeftPair = null
                                                    if (matchedLefts.size == currentExercise.pairs.size) {
                                                        checkedState = true
                                                        correctCount += 1
                                                        comboCount += 1
                                                    }
                                                } else {
                                                    hearts = (hearts - 1).coerceAtLeast(1)
                                                    selectedLeftPair = null
                                                }
                                            }
                                        },
                                        enabled = !isMatched,
                                        shape = rightShape,
                                        color = if (isMatched) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                        else MaterialTheme.colorScheme.surfaceContainerLowest,
                                        interactionSource = rightInteraction,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .graphicsLayer {
                                                scaleX = rightScale
                                                scaleY = rightScale
                                            }
                                            .defaultMinSize(minHeight = 48.dp)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, rightShape)
                                    ) {
                                        Text(
                                            text = right,
                                            style = MaterialTheme.typography.titleSmall,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is Exercise.MathInput -> {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currentExercise.equationDisplay,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "İpucu: ${currentExercise.hint}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            currentExercise.quickChoices.forEach { choice ->
                                val isSel = selectedMathChoice == choice
                                val mathInteraction = remember { MutableInteractionSource() }
                                val mathPressed = rememberExpressivePressState(mathInteraction)
                                val choiceShape = rememberExpressiveCornerRadius(
                                    selected = isSel,
                                    pressed = mathPressed && checkedState == null,
                                    unselectedRadius = 18.dp,
                                    selectedRadius = 28.dp,
                                    pressedRadius = 9.dp
                                )
                                val mathScale by animateFloatAsState(
                                    targetValue = if (mathPressed && checkedState == null) 0.96f else 1f,
                                    animationSpec = ExpressiveMotion.spatialFast,
                                    label = "math_choice_scale"
                                )
                                Surface(
                                    onClick = { if (checkedState == null) selectedMathChoice = choice },
                                    shape = choiceShape,
                                    color = if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceContainerLow,
                                    interactionSource = mathInteraction,
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .widthIn(min = 130.dp)
                                        .graphicsLayer {
                                            scaleX = mathScale
                                            scaleY = mathScale
                                        }
                                        .defaultMinSize(minHeight = 48.dp)
                                        .border(
                                            width = if (isSel) 2.dp else 1.dp,
                                            color = if (isSel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                                            shape = choiceShape
                                        )
                                ) {
                                    Text(
                                        text = choice,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = if (isSel) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(vertical = 16.dp, horizontal = 20.dp)
                                    )
                                }
                            }
                        }
                    }

                    is Exercise.ChessPuzzle -> {
                        Text(
                            text = currentExercise.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Compute displayed pieces after tentative move
                        val displayedPieces = remember(currentIndex, chessMovedFrom, chessMovedTo) {
                            val map = currentExercise.boardPieces.toMutableMap()
                            val from = chessMovedFrom
                            val to = chessMovedTo
                            if (from != null && to != null && map.containsKey(from)) {
                                val movedPiece: ChessPiece = map.remove(from)!!
                                map[to] = movedPiece
                            }
                            map
                        }

                        InteractiveChessBoard(
                            pieces = displayedPieces,
                            selectedSquare = chessSelectedSq,
                            movedFrom = chessMovedFrom,
                            movedTo = chessMovedTo,
                            onSquareClick = { square ->
                                if (checkedState != null) return@InteractiveChessBoard
                                val currentSelected = chessSelectedSq
                                if (currentSelected == null) {
                                    if (currentExercise.boardPieces[square] != null) {
                                        chessSelectedSq = square
                                        chessMovedFrom = null
                                        chessMovedTo = null
                                    }
                                } else if (currentSelected == square) {
                                    chessSelectedSq = null
                                } else {
                                    chessMovedFrom = currentSelected
                                    chessMovedTo = square
                                    chessSelectedSq = null
                                }
                            }
                        )

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (chessMovedFrom != null && chessMovedTo != null) {
                                    "Seçilen hamle: $chessMovedFrom → $chessMovedTo"
                                } else if (chessSelectedSq != null) {
                                    "Seçili taş: $chessSelectedSq — Şimdi hedef kareye dokun!"
                                } else {
                                    "İpucu: ${currentExercise.hint}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Action & Feedback Banner
            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = when (checkedState) {
                    true -> MaterialTheme.colorScheme.primaryContainer
                    false -> MaterialTheme.colorScheme.tertiaryContainer
                    null -> MaterialTheme.colorScheme.surface
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedVisibility(visible = checkedState != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (checkedState == true) "Harika! Tam isabet! ✨" else "Neredeyse! Doğru çözüm:",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (checkedState == true) EmeraldPrimaryLight else TangerineTertiaryLight
                            )
                            Text(
                                text = currentExercise.explanation,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (currentExercise.memoryHook.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "🧠 Aklında Tut: ${currentExercise.memoryHook}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    ExpressiveButton(
                        onClick = {
                            if (checkedState == null) {
                                val isRight = when (currentExercise) {
                                    is Exercise.MultipleChoice -> selectedMcIndex == currentExercise.correctIndex
                                    is Exercise.WordOrder -> selectedOrderWords.toList() == currentExercise.correctWords
                                    is Exercise.MatchPairs -> matchedLefts.size == currentExercise.pairs.size
                                    is Exercise.MathInput -> selectedMathChoice == currentExercise.correctAnswer
                                    is Exercise.ChessPuzzle ->
                                        chessMovedFrom == currentExercise.expectedFrom &&
                                            chessMovedTo == currentExercise.expectedTo
                                }
                                checkedState = isRight
                                if (appSettings.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                if (isRight) {
                                    correctCount += 1
                                    comboCount += 1
                                } else {
                                    comboCount = 0
                                    hearts = (hearts - 1).coerceAtLeast(1)
                                }
                            } else {
                                if (currentIndex < exercises.lastIndex) {
                                    currentIndex += 1
                                    selectedMcIndex = null
                                } else {
                                    val totalXpEarned = lesson.xpReward + (correctCount * 5)
                                    onLessonFinished(totalXpEarned)
                                    isCompleted = true
                                }
                            }
                        },
                        enabled = checkedState != null || canCheck,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (checkedState) {
                                true -> EmeraldPrimaryLight
                                false -> TangerineTertiaryLight
                                null -> MaterialTheme.colorScheme.primary
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("lesson_check_or_next_button")
                    ) {
                        Text(
                            text = when (checkedState) {
                                null -> "Kontrol Et"
                                else -> if (currentIndex < exercises.lastIndex) "Devam Et" else "Dersi Bitir"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (showStorySheet && activeGuide != null) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showStorySheet = false },
                sheetState = sheetState,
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
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "📖 ${lesson.title} — Hafıza Rehberi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    MemoryGuideStorySection(
                        track = track,
                        guide = activeGuide,
                        onSpeak = onSpeak
                    )
                    ExpressiveButton(
                        onClick = { showStorySheet = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("Soruya Geri Dön", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LessonMemoryWarmup(
    track: LearningTrack,
    lessonTitle: String,
    guide: LessonMemoryGuide,
    onSpeak: (String, String?) -> Unit,
    onStartExercises: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("lesson_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Dersten Çık")
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Hikayeli Ön Hazırlık",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.width(48.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "${track.emoji} $lessonTitle",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                MemoryGuideStorySection(
                    track = track,
                    guide = guide,
                    onSpeak = onSpeak
                )
            }

            Surface(
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    ExpressiveButton(
                        onClick = onStartExercises,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("start_lesson_exercises_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hafızama Kazıdım — Sorulara Başla!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryGuideStorySection(
    track: LearningTrack,
    guide: LessonMemoryGuide,
    onSpeak: (String, String?) -> Unit
) {
    val mood = when (track.category) {
        TrackCategory.CHESS -> MascotMood.CHESS_MASTER
        TrackCategory.MATHEMATICS -> MascotMood.MATH_WIZARD
        TrackCategory.LANGUAGE -> MascotMood.HAPPY
    }

    val revealedIndices = remember(guide.hookTitle) { mutableStateMapOf(0 to true) }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                RoundedCornerShape(26.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                M3LingoMascot(size = 72.dp, mood = mood)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = guide.hookTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Text(
                text = guide.storyIntro,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "🎯 Zihin Çapası: ${guide.visualAnchor}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StreakGold.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, StreakGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = "⭐ Altın Kural: ${guide.goldenRule}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }

    if (guide.keyCards.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "🃏 Akılda Kalıcı Kartlar (Dokun ve Sırrını Gör)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            guide.keyCards.forEachIndexed { idx, card ->
                val isExpanded = revealedIndices[idx] == true
                MemoryTrickCard(
                    card = card,
                    ttsLocaleTag = track.ttsLocaleTag,
                    isExpanded = isExpanded,
                    onToggle = { revealedIndices[idx] = !isExpanded },
                    onSpeak = onSpeak,
                    modifier = Modifier.testTag("memory_card_$idx")
                )
            }
        }
    }
}

@Composable
private fun MemoryTrickCard(
    card: MemoryCardItem,
    ttsLocaleTag: String?,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSpeak: (String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = rememberExpressiveCornerRadius(
        selected = isExpanded,
        unselectedRadius = 18.dp,
        selectedRadius = 26.dp
    )
    Surface(
        onClick = onToggle,
        shape = cardShape,
        color = if (isExpanded) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        tonalElevation = if (isExpanded) 3.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .expressivePress()
            .border(
                width = if (isExpanded) 1.5.dp else 1.dp,
                color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape
            )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.term,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = card.meaning,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (card.speakText != null && ttsLocaleTag != null) {
                        IconButton(
                            onClick = { onSpeak(card.speakText, ttsLocaleTag) },
                            modifier = Modifier.testTag("memory_card_speak_${card.term}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Seslendir",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Hafıza sırrını gizle" else "Hafıza sırrını gör",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "💡 ${card.memoryTrick}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonCompleteCelebration(
    lessonTitle: String,
    xpEarned: Int,
    accuracyPercent: Int,
    streakDays: Int,
    memoryGuide: LessonMemoryGuide?,
    onShareStreak: () -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        ExpressiveHaloBox(
            haloColor = StreakGold.copy(alpha = 0.24f),
            size = 188.dp,
            shape = StarburstExpressiveShape(points = 12)
        ) {
            M3LingoMascot(size = 148.dp, mood = MascotMood.CELEBRATING)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Ders Tamamlandı!",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = lessonTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CelebrationStatCard(
                label = "Kazanılan XP",
                value = "+$xpEarned",
                color = StreakGold,
                modifier = Modifier.weight(1f)
            )
            CelebrationStatCard(
                label = "Doğruluk",
                value = "%$accuracyPercent",
                color = EmeraldPrimaryLight,
                modifier = Modifier.weight(1f)
            )
            CelebrationStatCard(
                label = "Günlük Seri",
                value = "🔥 $streakDays",
                color = StreakFlame,
                modifier = Modifier.weight(1f)
            )
        }

        if (memoryGuide != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                        RoundedCornerShape(22.dp)
                    )
                    .testTag("celebration_memory_recap_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🧠 Bugün Aklında Kalan Altın Kural",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = memoryGuide.goldenRule,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "🎯 ${memoryGuide.visualAnchor}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        ExpressiveButton(
            onClick = onShareStreak,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("celebration_share_streak_button")
        ) {
            Icon(Icons.Default.LocalFireDepartment, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Serini Uygulamada Paylaş!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        ExpressiveOutlinedButton(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("celebration_continue_button")
        ) {
            Text("Öğrenmeye Dön", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CelebrationStatCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = SquircleExpressiveShape(cornerTension = 0.80f),
        color = color.copy(alpha = 0.14f),
        modifier = modifier.border(1.dp, color.copy(alpha = 0.25f), SquircleExpressiveShape(cornerTension = 0.80f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CloverExpressiveShape())
                    .background(color.copy(alpha = 0.65f))
            )
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
