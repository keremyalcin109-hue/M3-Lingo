package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.curriculum.WorldLanguagesCurriculum
import com.example.domain.model.LearningTrack
import com.example.domain.model.TrackCategory
import com.example.ui.components.ExpressiveButton
import com.example.ui.components.ExpressiveHaloBox
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.ExpressiveShapeIconBadge
import com.example.ui.components.ExpressiveWavyProgressBar
import com.example.ui.components.M3LingoMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.rememberExpressiveCornerRadius
import com.example.ui.components.rememberExpressivePressState
import com.example.ui.theme.CloverExpressiveShape
import com.example.ui.theme.CookieExpressiveShape
import com.example.ui.theme.StreakGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String = "",
    initialRole: String = "Öğrenci",
    initialGradeLevel: String = "5. Sınıf",
    initialCydProgram: Boolean = false,
    initialSecondaryTrackId: String = "",
    onBackFromStart: (() -> Unit)? = null,
    onFinishOnboarding: (
        name: String,
        role: String,
        nativeLangCode: String,
        gradeLevel: String,
        cydProgram: Boolean,
        track: LearningTrack,
        secondaryTrack: LearningTrack?,
        skillLevel: String,
        dailyGoalXp: Int,
        motivation: String
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }

    BackHandler(enabled = step > 0 || onBackFromStart != null) {
        if (step > 0) {
            step -= 1
        } else {
            onBackFromStart?.invoke()
        }
    }
    val languageTracks = remember {
        WorldLanguagesCurriculum.allBuiltInTracks.filter { it.category == TrackCategory.LANGUAGE }
    }
    var name by remember { mutableStateOf(initialName) }
    var gradeLevel by remember { mutableStateOf(initialGradeLevel.ifBlank { "5. Sınıf" }) }
    var learnerRole by remember { mutableStateOf(initialRole.ifBlank { "Öğrenci" }) }
    var nativeLangCode by remember { mutableStateOf("tr") }
    var selectedTrack by remember { mutableStateOf(WorldLanguagesCurriculum.allBuiltInTracks.first()) }
    var customLanguageInput by remember { mutableStateOf("") }
    var isCydProgram by remember { mutableStateOf(initialCydProgram) }
    var secondTrack by remember {
        mutableStateOf(
            languageTracks.firstOrNull { it.id == initialSecondaryTrackId && it.id != selectedTrack.id }
                ?: languageTracks.firstOrNull { it.id == "german" && it.id != selectedTrack.id }
                ?: languageTracks.firstOrNull { it.id != selectedTrack.id }
                ?: languageTracks.first()
        )
    }
    var secondCustomLanguageInput by remember { mutableStateOf("") }
    var skillLevel by remember { mutableStateOf("Başlangıç") }
    var dailyGoalXp by remember { mutableIntStateOf(50) }
    var motivation by remember {
        mutableStateOf(if (initialRole == "Öğretmen") "Sınıf & Öğrenci Takibi" else "Okul & Sınav")
    }

    val isTeacher = learnerRole == "Öğretmen"
    val isLanguageSelected = customLanguageInput.isNotBlank() || selectedTrack.category == TrackCategory.LANGUAGE

    val totalSteps = 4
    val animatedProgress by animateFloatAsState(
        targetValue = (step + 1) / totalSteps.toFloat(),
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
        label = "onboarding_progress"
    )

    val mascotMood = when (step) {
        0 -> MascotMood.CURIOUS
        1 -> MascotMood.HAPPY
        2 -> MascotMood.THINKING
        else -> MascotMood.CELEBRATING
    }

    val mascotSpeech = when (step) {
        0 -> if (isTeacher) {
            "Hoş geldin Öğretmenim! Adını ve ders verdiğin sınıf düzeyini seçersen sınıf panelini hemen hazırlayayım!"
        } else {
            "Selam! Ben M3-Lingo! Seni tanımam için adını ve kaçıncı sınıf olduğunu paylaşır mısın?"
        }
        1 -> when {
            isLanguageSelected && isCydProgram ->
                "Harika ${name.ifBlank { "dostum" }}! ÇYD sınıfında 2 yabancı dil seçme hakkın var — ikisini de seçebilirsin!"
            isLanguageSelected ->
                "Harika ${name.ifBlank { "dostum" }}! Bir dil seçtiğin için ÇYD (Çoklu Yabancı Dil) sınıfında olup olmadığını da sorayım!"
            else ->
                "Süper seçim ${name.ifBlank { "dostum" }}! ${selectedTrack.title} yolculuğun için hazırız!"
        }
        2 -> "Çok iyi! Sana özel program hazırlamam için seviyeni, hedefini ve amacını öğrenebilir miyim?"
        else -> "Her şeyi not ettim ${name.ifBlank { "Kaşif" }}! İşte M3-Lingo'nun $gradeLevel için hazırladığı kişisel öğrenme planı!"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top navigation & progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0 || onBackFromStart != null) {
                    IconButton(
                        onClick = {
                            if (step > 0) step -= 1 else onBackFromStart?.invoke()
                        },
                        modifier = Modifier.testTag("onboarding_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri"
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }
                ExpressiveWavyProgressBar(
                    progress = animatedProgress,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    height = 14.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${step + 1}/$totalSteps",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // M3-Lingo Mascot + Speech Bubble
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveHaloBox(
                    haloColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    size = 112.dp
                ) {
                    M3LingoMascot(
                        size = 94.dp,
                        mood = mascotMood
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Surface(
                    shape = RoundedCornerShape(
                        topStart = 8.dp,
                        topEnd = 24.dp,
                        bottomEnd = 24.dp,
                        bottomStart = 24.dp
                    ),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = mascotSpeech,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Step content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (currentStep) {
                            0 -> {
                                Text(
                                    text = "Seni Tanıyalım",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Adın veya takma adın") },
                                    placeholder = { Text("Örn: Kerem") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_name_input")
                                )

                                Text(
                                    text = if (isTeacher) "Ders verdiğin sınıf düzeyi 👩‍🏫" else "Kaçıncı sınıfsın? 🎓",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val grades = listOf(
                                    "1. Sınıf", "2. Sınıf", "3. Sınıf", "4. Sınıf",
                                    "5. Sınıf", "6. Sınıf", "7. Sınıf", "8. Sınıf",
                                    "9. Sınıf", "10. Sınıf", "11. Sınıf", "12. Sınıf",
                                    "Üniversite", "Mezun / Yetişkin"
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    grades.forEach { grade ->
                                        ExpressiveChoicePill(
                                            label = grade,
                                            selected = gradeLevel == grade,
                                            onClick = { gradeLevel = grade },
                                            testTag = "grade_$grade"
                                        )
                                    }
                                }

                                Text(
                                    text = "Giriş Türü / Rolün",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val roles = listOf(
                                    "Öğrenci" to "🎒",
                                    "Öğretmen" to "👩‍🏫",
                                    "Profesyonel" to "💼",
                                    "Kaşif" to "🧭"
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    roles.forEach { (roleLabel, icon) ->
                                        ExpressiveChoicePill(
                                            label = "$icon $roleLabel",
                                            selected = learnerRole == roleLabel,
                                            onClick = { learnerRole = roleLabel },
                                            testTag = "role_$roleLabel"
                                        )
                                    }
                                }

                                Text(
                                    text = "Ana Dilin / Arayüz Dili",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val nativeLangs = listOf(
                                    "tr" to "🇹🇷 Türkçe",
                                    "en" to "🇬🇧 English",
                                    "es" to "🇪🇸 Español",
                                    "de" to "🇩🇪 Deutsch",
                                    "fr" to "🇫🇷 Français",
                                    "ar" to "🇸🇦 العربية"
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    nativeLangs.forEach { (code, label) ->
                                        ExpressiveChoicePill(
                                            label = label,
                                            selected = nativeLangCode == code,
                                            onClick = { nativeLangCode = code },
                                            testTag = "native_$code"
                                        )
                                    }
                                }
                            }

                            1 -> {
                                Text(
                                    text = "İlk Alanını Seç",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = "Daha sonra dilediğin kadar dil, Matematik ve Satranç dersi ekleyebilirsin.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                val featured = WorldLanguagesCurriculum.allBuiltInTracks.take(10)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    featured.forEach { track ->
                                        val isSel = selectedTrack.id == track.id && customLanguageInput.isBlank()
                                        val interactionSource = remember { MutableInteractionSource() }
                                        val isPressed = rememberExpressivePressState(interactionSource)
                                        val cardShape = rememberExpressiveCornerRadius(
                                            selected = isSel,
                                            pressed = isPressed,
                                            unselectedRadius = 18.dp,
                                            selectedRadius = 26.dp,
                                            pressedRadius = 10.dp
                                        )
                                        val scale by animateFloatAsState(
                                            targetValue = if (isPressed) 0.96f else 1f,
                                            animationSpec = ExpressiveMotion.spatialFast,
                                            label = "track_card_scale"
                                        )
                                        Surface(
                                            onClick = {
                                                customLanguageInput = ""
                                                selectedTrack = track
                                                if (secondTrack.id == track.id) {
                                                    secondTrack = languageTracks.firstOrNull { it.id != track.id } ?: secondTrack
                                                }
                                            },
                                            shape = cardShape,
                                            color = if (isSel) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainerLow,
                                            tonalElevation = if (isSel) 3.dp else 0.dp,
                                            interactionSource = interactionSource,
                                            modifier = Modifier
                                                .graphicsLayer {
                                                    scaleX = scale
                                                    scaleY = scale
                                                }
                                                .defaultMinSize(minHeight = 48.dp)
                                                .border(
                                                    width = if (isSel) 2.dp else 1.dp,
                                                    color = if (isSel) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant,
                                                    shape = cardShape
                                                )
                                                .testTag("onboarding_track_${track.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(track.emoji, fontSize = 22.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = track.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = customLanguageInput,
                                    onValueChange = { customLanguageInput = it },
                                    label = { Text("Veya listede olmayan herhangi bir dil yaz") },
                                    placeholder = { Text("Örn: Latince, Korece, Yunanca, Fince...") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_custom_lang_input")
                                )

                                AnimatedVisibility(visible = isLanguageSelected) {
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
                                            .testTag("onboarding_cyd_section")
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = "🏫 ÇYD (Çoklu Yabancı Dil) Sınıfında mısın?",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "MEB Çoklu Yabancı Dil Eğitim Modeli (ÇYD) sınıfındaysan yoğunlaştırılmış dil temposuna göre hazırlanalım.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            ExpressiveWideOptionCard(
                                                title = "🚀 Evet, ÇYD Sınıfındayım",
                                                subtitle = "Çoklu Yabancı Dil • 2 yabancı dil seçme hakkı",
                                                selected = isCydProgram,
                                                onClick = { isCydProgram = true },
                                                testTag = "cyd_yes_option"
                                            )
                                            ExpressiveWideOptionCard(
                                                title = "📘 Hayır, Standart Program",
                                                subtitle = "Normal okul veya bireysel dil programı",
                                                selected = !isCydProgram,
                                                onClick = { isCydProgram = false },
                                                testTag = "cyd_no_option"
                                            )

                                            AnimatedVisibility(visible = isCydProgram) {
                                                val primaryDisplayName = if (customLanguageInput.isNotBlank()) {
                                                    customLanguageInput.trim()
                                                } else {
                                                    selectedTrack.title
                                                }
                                                val availableSecondLangs = languageTracks.filter {
                                                    customLanguageInput.isNotBlank() || it.id != selectedTrack.id
                                                }.take(9)
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(top = 8.dp)
                                                        .testTag("onboarding_cyd_second_lang_section"),
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Text(
                                                        text = "🌍 2. Yabancı Dilini Seç (ÇYD)",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "1. dilin olan $primaryDisplayName yanına çalışacağın 2. yabancı dili seç:",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        availableSecondLangs.forEach { langTrack ->
                                                            val isSecondSel = secondTrack.id == langTrack.id && secondCustomLanguageInput.isBlank()
                                                            val secInteraction = remember { MutableInteractionSource() }
                                                            val secPressed = rememberExpressivePressState(secInteraction)
                                                            val secShape = rememberExpressiveCornerRadius(
                                                                selected = isSecondSel,
                                                                pressed = secPressed,
                                                                unselectedRadius = 18.dp,
                                                                selectedRadius = 26.dp,
                                                                pressedRadius = 9.dp
                                                            )
                                                            val secScale by animateFloatAsState(
                                                                targetValue = if (secPressed) 0.96f else 1f,
                                                                animationSpec = ExpressiveMotion.spatialFast,
                                                                label = "second_lang_scale"
                                                            )
                                                            Surface(
                                                                onClick = {
                                                                    secondCustomLanguageInput = ""
                                                                    secondTrack = langTrack
                                                                },
                                                                shape = secShape,
                                                                color = if (isSecondSel) {
                                                                    MaterialTheme.colorScheme.secondary
                                                                } else {
                                                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                                                },
                                                                tonalElevation = if (isSecondSel) 3.dp else 0.dp,
                                                                interactionSource = secInteraction,
                                                                modifier = Modifier
                                                                    .graphicsLayer {
                                                                        scaleX = secScale
                                                                        scaleY = secScale
                                                                    }
                                                                    .defaultMinSize(minHeight = 48.dp)
                                                                    .border(
                                                                        width = if (isSecondSel) 2.dp else 1.dp,
                                                                        color = if (isSecondSel) {
                                                                            MaterialTheme.colorScheme.secondary
                                                                        } else {
                                                                            MaterialTheme.colorScheme.outlineVariant
                                                                        },
                                                                        shape = secShape
                                                                    )
                                                                    .testTag("onboarding_cyd_second_track_${langTrack.id}")
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    Text(langTrack.emoji, fontSize = 18.sp)
                                                                    Spacer(modifier = Modifier.width(6.dp))
                                                                    Text(
                                                                        text = langTrack.title,
                                                                        style = MaterialTheme.typography.labelLarge,
                                                                        fontWeight = FontWeight.Bold,
                                                                        color = if (isSecondSel) {
                                                                            MaterialTheme.colorScheme.onSecondary
                                                                        } else {
                                                                            MaterialTheme.colorScheme.onSurface
                                                                        }
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                    OutlinedTextField(
                                                        value = secondCustomLanguageInput,
                                                        onValueChange = { secondCustomLanguageInput = it },
                                                        label = { Text("Veya 2. ÇYD dili olarak başka bir dil yaz") },
                                                        placeholder = { Text("Örn: İtalyanca, Korece, Yunanca...") },
                                                        singleLine = true,
                                                        shape = RoundedCornerShape(18.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("onboarding_cyd_second_custom_input")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                Text(
                                    text = "Seviyen ve Hedefin",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    text = "Mevcut Seviyen",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val levels = listOf(
                                    "Başlangıç" to "Sıfırdan başlıyorum 🌱",
                                    "Orta" to "Temel bilgim var ⚡",
                                    "İleri" to "Ustalaşmak istiyorum 🏆"
                                )
                                levels.forEach { (lvl, desc) ->
                                    ExpressiveWideOptionCard(
                                        title = lvl,
                                        subtitle = desc,
                                        selected = skillLevel == lvl,
                                        onClick = { skillLevel = lvl },
                                        testTag = "level_$lvl"
                                    )
                                }

                                Text(
                                    text = "Günlük XP Hedefin",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val goals = listOf(
                                    20 to "Rahat • 5 dk",
                                    50 to "Düzenli • 10 dk",
                                    100 to "Ciddi • 15 dk",
                                    150 to "Efsane • 30 dk"
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    goals.forEach { (xp, desc) ->
                                        ExpressiveChoicePill(
                                            label = "$xp XP ($desc)",
                                            selected = dailyGoalXp == xp,
                                            onClick = { dailyGoalXp = xp },
                                            testTag = "goal_$xp"
                                        )
                                    }
                                }

                                Text(
                                    text = "Öğrenme Amacın",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                val reasons = listOf(
                                    "Okul & Sınav",
                                    "Kariyer",
                                    "Seyahat",
                                    "Beyin Jimnastiği",
                                    "Kişisel Gelişim"
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    reasons.forEach { reason ->
                                        ExpressiveChoicePill(
                                            label = reason,
                                            selected = motivation == reason,
                                            onClick = { motivation = reason },
                                            testTag = "reason_$reason"
                                        )
                                    }
                                }
                            }

                            3 -> {
                                val resolvedTrack = buildResolvedTrack(customLanguageInput, selectedTrack)
                                val resolvedSecondTrack = if (isCydProgram && resolvedTrack.category == TrackCategory.LANGUAGE) {
                                    resolveSecondaryCydTrack(
                                        secondCustomInput = secondCustomLanguageInput,
                                        selectedSecondTrack = secondTrack,
                                        primaryTrack = resolvedTrack,
                                        languageTracks = languageTracks
                                    )
                                } else {
                                    null
                                }
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    tonalElevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            ExpressiveShapeIconBadge(
                                                icon = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                containerColor = StreakGold.copy(alpha = 0.2f),
                                                iconTint = StreakGold,
                                                size = 42.dp,
                                                iconSize = 22.dp,
                                                shape = CookieExpressiveShape(lobes = 8)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = "M3-Lingo Öğrenme Profilin",
                                                style = MaterialTheme.typography.titleLarge
                                            )
                                        }
                                        SummaryRow("Öğrenci", "${name.ifBlank { "Kaşif" }} ($learnerRole)")
                                        SummaryRow("Sınıf", gradeLevel)
                                        SummaryRow("Ana Dil", nativeLangCode.uppercase())
                                        if (resolvedTrack.category == TrackCategory.LANGUAGE && resolvedSecondTrack != null) {
                                            SummaryRow("1. Yabancı Dil", "${resolvedTrack.emoji} ${resolvedTrack.title}")
                                            SummaryRow("2. Yabancı Dil (ÇYD)", "${resolvedSecondTrack.emoji} ${resolvedSecondTrack.title}")
                                            SummaryRow("Dil Programı", "ÇYD (Çoklu Yabancı Dil • 2 Dil) 🚀")
                                        } else {
                                            SummaryRow("İlk Kurs", "${resolvedTrack.emoji} ${resolvedTrack.title}")
                                            if (resolvedTrack.category == TrackCategory.LANGUAGE) {
                                                SummaryRow("Dil Programı", "Standart Program")
                                            }
                                        }
                                        SummaryRow("Seviye", skillLevel)
                                        SummaryRow("Günlük Hedef", "$dailyGoalXp XP 🔥")
                                        SummaryRow("Motivasyon", motivation)

                                        Text(
                                            text = "Not: Her gün ders tamamladıkça serin artar ve serilerini uygulama içinde arkadaşlarınla paylaşabilirsin!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Start
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Continue / Finish CTA
            ExpressiveButton(
                onClick = {
                    if (step < totalSteps - 1) {
                        step += 1
                    } else {
                        val finalTrack = buildResolvedTrack(customLanguageInput, selectedTrack)
                        val finalCyd = finalTrack.category == TrackCategory.LANGUAGE && isCydProgram
                        val finalSecondTrack = if (finalCyd) {
                            resolveSecondaryCydTrack(
                                secondCustomInput = secondCustomLanguageInput,
                                selectedSecondTrack = secondTrack,
                                primaryTrack = finalTrack,
                                languageTracks = languageTracks
                            )
                        } else {
                            null
                        }
                        onFinishOnboarding(
                            name.ifBlank { "Kaşif" },
                            learnerRole,
                            nativeLangCode,
                            gradeLevel,
                            finalCyd,
                            finalTrack,
                            finalSecondTrack,
                            skillLevel,
                            dailyGoalXp,
                            motivation
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_next_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (step < totalSteps - 1) "Devam Et" else "M3-Lingo'ya Başla!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (step < totalSteps - 1) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Check,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
private fun ExpressiveChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = rememberExpressivePressState(interactionSource)
    val pillShape = rememberExpressiveCornerRadius(
        selected = selected,
        pressed = isPressed,
        unselectedRadius = 18.dp,
        selectedRadius = 28.dp,
        pressedRadius = 9.dp
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "choice_pill_scale"
    )
    Surface(
        onClick = onClick,
        shape = pillShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = if (selected) 3.dp else 0.dp,
        interactionSource = interactionSource,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 48.dp)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = pillShape
            )
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ExpressiveWideOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed = rememberExpressivePressState(interactionSource)
    val cardShape = rememberExpressiveCornerRadius(
        selected = selected,
        pressed = isPressed,
        unselectedRadius = 20.dp,
        selectedRadius = 28.dp,
        pressedRadius = 10.dp
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = ExpressiveMotion.spatialFast,
        label = "wide_card_scale"
    )
    Surface(
        onClick = onClick,
        shape = cardShape,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = if (selected) 3.dp else 0.dp,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 48.dp)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = cardShape
            )
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (selected) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CloverExpressiveShape())
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Seçili",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

private fun buildResolvedTrack(customInput: String, fallbackTrack: LearningTrack): LearningTrack {
    val clean = customInput.trim()
    if (clean.isBlank()) return fallbackTrack
    val slug = clean.lowercase()
        .replace("ç", "c").replace("ğ", "g").replace("ı", "i")
        .replace("ö", "o").replace("ş", "s").replace("ü", "u")
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifBlank { "lang_${System.currentTimeMillis()}" }
    return WorldLanguagesCurriculum.buildCustomLanguageTrack("custom_$slug", clean)
}

private fun resolveSecondaryCydTrack(
    secondCustomInput: String,
    selectedSecondTrack: LearningTrack,
    primaryTrack: LearningTrack,
    languageTracks: List<LearningTrack>
): LearningTrack {
    val candidate = buildResolvedTrack(secondCustomInput, selectedSecondTrack)
    return if (candidate.id != primaryTrack.id) {
        candidate
    } else {
        languageTracks.firstOrNull { it.id != primaryTrack.id } ?: candidate
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
