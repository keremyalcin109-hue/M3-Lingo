package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOut
import com.example.data.local.AppSettings
import com.example.data.local.AppSettingsStore
import com.example.data.local.AppThemeMode
import com.example.data.local.GuestSessionStore
import com.example.data.local.GuestSnapshot
import com.example.data.local.LocalAppSettings
import com.example.data.model.SharedStreakPostDoc
import com.example.data.repository.FirebaseAiTutorRepository
import com.example.data.repository.M3LingoRepository
import com.example.domain.curriculum.WorldLanguagesCurriculum
import com.example.domain.model.LearningTrack
import com.example.domain.model.LessonNode
import com.example.domain.model.TrackCategory
import com.example.ui.GuestM3LingoViewModel
import com.example.ui.M3LingoUiState
import com.example.ui.M3LingoViewModel
import com.example.ui.TtsHelper
import com.example.ui.components.CoursePickerSheet
import com.example.ui.components.ExpressiveMotion
import com.example.ui.components.LocalMascotAppearance
import com.example.ui.components.MascotAppearance
import com.example.ui.components.MascotCustomizerSheet
import com.example.ui.components.rememberExpressiveMorphShape
import com.example.ui.components.rememberExpressivePressState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LearnHomeScreen
import com.example.ui.screens.LessonScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StreakShareScreen
import com.example.ui.theme.M3LingoTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsStore = remember(context) { AppSettingsStore(context) }
            val settings by settingsStore.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            M3LingoTheme(
                darkTheme = darkTheme,
                dynamicColor = settings.dynamicColor
            ) {
                CompositionLocalProvider(LocalAppSettings provides settings) {
                    AppContent(settingsStore = settingsStore, settings = settings)
                }
            }
        }
    }
}

@Composable
fun AppContent(
    settingsStore: AppSettingsStore,
    settings: AppSettings
) {
    val context = LocalContext.current
    val guestStore = remember(context) { GuestSessionStore(context) }
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    var isGuestMode by remember { mutableStateOf(guestStore.isGuestModeEnabled()) }
    var pendingGuestMigration by remember { mutableStateOf<GuestSnapshot?>(null) }
    var pendingAuthRole by rememberSaveable { mutableStateOf<String?>(null) }

    when {
        user != null -> {
            key(user.uid) {
                AuthenticatedM3LingoShell(
                    currentUserId = user.uid,
                    defaultDisplayName = user.displayName.orEmpty(),
                    pendingGuestMigration = pendingGuestMigration,
                    pendingAuthRole = pendingAuthRole,
                    onPendingAuthRoleConsumed = { pendingAuthRole = null },
                    settingsStore = settingsStore,
                    settings = settings,
                    onGuestMigrationHandled = {
                        pendingGuestMigration = null
                        guestStore.clearSession()
                        isGuestMode = false
                    }
                )
            }
        }
        isGuestMode -> {
            GuestM3LingoShell(
                guestStore = guestStore,
                settingsStore = settingsStore,
                settings = settings,
                pendingAuthRole = pendingAuthRole,
                onPendingAuthRoleConsumed = { pendingAuthRole = null },
                onExitGuestMode = {
                    pendingAuthRole = null
                    guestStore.setGuestModeEnabled(false)
                    isGuestMode = false
                },
                onPrepareGoogleUpgrade = { snapshot ->
                    pendingGuestMigration = snapshot
                },
                onCancelGoogleUpgrade = {
                    pendingGuestMigration = null
                },
                onGoogleUpgradeSuccess = {
                    guestStore.setGuestModeEnabled(false)
                    isGuestMode = false
                }
            )
        }
        else -> {
            AuthScreen(
                onAuthSuccess = { selectedRole ->
                    pendingAuthRole = selectedRole
                    guestStore.setGuestModeEnabled(false)
                    isGuestMode = false
                },
                onContinueAsGuest = { selectedRole ->
                    pendingAuthRole = selectedRole
                    guestStore.setGuestModeEnabled(true)
                    isGuestMode = true
                }
            )
        }
    }
}

@Composable
fun AuthenticatedM3LingoShell(
    currentUserId: String,
    defaultDisplayName: String,
    pendingGuestMigration: GuestSnapshot?,
    pendingAuthRole: String?,
    onPendingAuthRoleConsumed: () -> Unit,
    settingsStore: AppSettingsStore,
    settings: AppSettings,
    onGuestMigrationHandled: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: M3LingoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                M3LingoViewModel(
                    repository = M3LingoRepository(db, Firebase.auth),
                    aiTutorRepository = FirebaseAiTutorRepository(),
                    currentUserId = currentUserId,
                    ttsHelper = TtsHelper(app)
                )
            }
        }
    )

    var isMigratingGuest by remember(currentUserId) { mutableStateOf(pendingGuestMigration != null) }

    LaunchedEffect(currentUserId, pendingGuestMigration) {
        val snapshot = pendingGuestMigration
        if (snapshot != null) {
            isMigratingGuest = true
            viewModel.importGuestSnapshotIfNewUser(snapshot) {
                isMigratingGuest = false
                onGuestMigrationHandled()
            }
        }
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isMigratingGuest, state.isLoading, state.profile?.onboardingCompleted, pendingAuthRole) {
        val role = pendingAuthRole ?: return@LaunchedEffect
        val currentProfile = state.profile
        if (!isMigratingGuest && !state.isLoading && currentProfile != null && currentProfile.onboardingCompleted) {
            if (currentProfile.learnerRole != role) {
                viewModel.updateAccountRole(role)
            }
            onPendingAuthRoleConsumed()
        }
    }

    if (isMigratingGuest) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    M3LingoShellContent(
        shellKey = currentUserId,
        currentUserId = currentUserId,
        defaultDisplayName = defaultDisplayName,
        pendingAuthRole = pendingAuthRole,
        state = state,
        settingsStore = settingsStore,
        settings = settings,
        onClearActionError = { viewModel.clearActionError() },
        onCompleteOnboarding = { name, role, nativeLang, gradeLevel, cydProgram, track, secondaryTrack, skillLevel, dailyGoal, motivation ->
            onPendingAuthRoleConsumed()
            viewModel.completeOnboarding(
                name = name,
                learnerRole = role,
                nativeLanguageCode = nativeLang,
                gradeLevel = gradeLevel,
                cydProgram = cydProgram,
                track = track,
                secondaryTrack = secondaryTrack,
                skillLevel = skillLevel,
                dailyGoalXp = dailyGoal,
                learningMotivation = motivation
            )
        },
        onSpeak = { text, localeTag ->
            viewModel.speakText(
                text = text,
                localeTag = localeTag,
                enabled = settings.soundEffectsEnabled,
                slowMode = settings.slowSpeechEnabled
            )
        },
        onCompleteLesson = { lesson, earnedXp -> viewModel.completeLesson(lesson, earnedXp) },
        onCloseLesson = { viewModel.closeLesson() },
        onTapMascot = { viewModel.tapMascot() },
        onStartLesson = { lesson -> viewModel.startLesson(lesson) },
        onRequestAiPractice = { prompt -> viewModel.requestAiPractice(prompt) },
        onClearAiPractice = { viewModel.clearAiPractice() },
        onShareInApp = { msg, onShared -> viewModel.shareStreakInApp(msg, onShared) },
        onToggleKudos = { post -> viewModel.toggleKudos(post) },
        onUpdateGoal = { goal ->
            val level = state.profile?.skillLevel ?: "Başlangıç"
            viewModel.updateGoalAndLevel(goal, level)
        },
        onUpdateStudyPreferences = { grade, cyd -> viewModel.updateStudyPreferences(grade, cyd) },
        onUpdateAccountRole = { role -> viewModel.updateAccountRole(role) },
        onCreateOrUpdateClassroom = { className, announcement, dailyTargetXp ->
            viewModel.createOrUpdateClassroom(className, announcement, dailyTargetXp)
        },
        onJoinClassroom = { code -> viewModel.joinClassroom(code) },
        onLeaveClassroom = { viewModel.leaveClassroom() },
        onRetakeOnboarding = { viewModel.retakeOnboarding() },
        onSignOut = { signOut(credentialManager = credentialManager, scope = scope) },
        onSelectTrack = { track -> viewModel.selectTrack(track) },
        onSelectSecondaryCydTrack = { track -> viewModel.selectSecondaryCydTrack(track) },
        onAddCustomLanguage = { langName -> viewModel.addAndSelectCustomLanguage(langName) },
        onUpdateMascotAppearance = { shapeId, colorId -> viewModel.updateMascotAppearance(shapeId, colorId) }
    )
}

@Composable
fun GuestM3LingoShell(
    guestStore: GuestSessionStore,
    settingsStore: AppSettingsStore,
    settings: AppSettings,
    pendingAuthRole: String?,
    onPendingAuthRoleConsumed: () -> Unit,
    onExitGuestMode: () -> Unit,
    onPrepareGoogleUpgrade: (GuestSnapshot) -> Unit,
    onCancelGoogleUpgrade: () -> Unit,
    onGoogleUpgradeSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: GuestM3LingoViewModel = viewModel(
        key = GuestSessionStore.GUEST_USER_ID,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                GuestM3LingoViewModel(
                    guestStore = guestStore,
                    aiTutorRepository = FirebaseAiTutorRepository(),
                    ttsHelper = TtsHelper(app)
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isLoading, state.profile?.onboardingCompleted, pendingAuthRole) {
        val role = pendingAuthRole ?: return@LaunchedEffect
        val currentProfile = state.profile
        if (!state.isLoading && currentProfile != null && currentProfile.onboardingCompleted) {
            if (currentProfile.learnerRole != role) {
                viewModel.updateAccountRole(role)
            }
            onPendingAuthRoleConsumed()
        }
    }

    val startGoogleUpgrade = {
        onPrepareGoogleUpgrade(viewModel.currentSnapshot())
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                onGoogleUpgradeSuccess()
            },
            onAuthError = { msg ->
                onCancelGoogleUpgrade()
                scope.launch {
                    snackbarHostState.showSnackbar(msg)
                }
            },
            scope = scope,
            onAuthCancelled = {
                onCancelGoogleUpgrade()
            }
        )
    }

    M3LingoShellContent(
        shellKey = GuestSessionStore.GUEST_USER_ID,
        currentUserId = GuestSessionStore.GUEST_USER_ID,
        defaultDisplayName = "",
        pendingAuthRole = pendingAuthRole,
        state = state,
        settingsStore = settingsStore,
        settings = settings,
        externalSnackbarHostState = snackbarHostState,
        onBackFromOnboardingStart = onExitGuestMode,
        onRequestGoogleSignIn = startGoogleUpgrade,
        onClearActionError = { viewModel.clearActionError() },
        onCompleteOnboarding = { name, role, nativeLang, gradeLevel, cydProgram, track, secondaryTrack, skillLevel, dailyGoal, motivation ->
            onPendingAuthRoleConsumed()
            viewModel.completeOnboarding(
                name = name,
                learnerRole = role,
                nativeLanguageCode = nativeLang,
                gradeLevel = gradeLevel,
                cydProgram = cydProgram,
                track = track,
                secondaryTrack = secondaryTrack,
                skillLevel = skillLevel,
                dailyGoalXp = dailyGoal,
                learningMotivation = motivation
            )
        },
        onSpeak = { text, localeTag ->
            viewModel.speakText(
                text = text,
                localeTag = localeTag,
                enabled = settings.soundEffectsEnabled,
                slowMode = settings.slowSpeechEnabled
            )
        },
        onCompleteLesson = { lesson, earnedXp -> viewModel.completeLesson(lesson, earnedXp) },
        onCloseLesson = { viewModel.closeLesson() },
        onTapMascot = { viewModel.tapMascot() },
        onStartLesson = { lesson -> viewModel.startLesson(lesson) },
        onRequestAiPractice = { prompt -> viewModel.requestAiPractice(prompt) },
        onClearAiPractice = { viewModel.clearAiPractice() },
        onShareInApp = { _, _ -> startGoogleUpgrade() },
        onToggleKudos = { _ -> startGoogleUpgrade() },
        onUpdateGoal = { goal ->
            val level = state.profile?.skillLevel ?: "Başlangıç"
            viewModel.updateGoalAndLevel(goal, level)
        },
        onUpdateStudyPreferences = { grade, cyd -> viewModel.updateStudyPreferences(grade, cyd) },
        onUpdateAccountRole = { role -> viewModel.updateAccountRole(role) },
        onCreateOrUpdateClassroom = { className, announcement, dailyTargetXp ->
            viewModel.createOrUpdateClassroom(className, announcement, dailyTargetXp)
        },
        onJoinClassroom = { code -> viewModel.joinClassroom(code) },
        onLeaveClassroom = { viewModel.leaveClassroom() },
        onRetakeOnboarding = { viewModel.retakeOnboarding() },
        onSignOut = onExitGuestMode,
        onSelectTrack = { track -> viewModel.selectTrack(track) },
        onSelectSecondaryCydTrack = { track -> viewModel.selectSecondaryCydTrack(track) },
        onAddCustomLanguage = { langName -> viewModel.addAndSelectCustomLanguage(langName) },
        onUpdateMascotAppearance = { shapeId, colorId -> viewModel.updateMascotAppearance(shapeId, colorId) }
    )
}

@Composable
private fun M3LingoShellContent(
    shellKey: String,
    currentUserId: String,
    defaultDisplayName: String,
    pendingAuthRole: String? = null,
    state: M3LingoUiState,
    settingsStore: AppSettingsStore,
    settings: AppSettings,
    externalSnackbarHostState: SnackbarHostState? = null,
    onBackFromOnboardingStart: (() -> Unit)? = null,
    onRequestGoogleSignIn: () -> Unit = {},
    onClearActionError: () -> Unit,
    onCompleteOnboarding: (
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
    ) -> Unit,
    onSpeak: (String, String?) -> Unit,
    onCompleteLesson: (LessonNode, Int) -> Unit,
    onCloseLesson: () -> Unit,
    onTapMascot: () -> Unit,
    onStartLesson: (LessonNode) -> Unit,
    onRequestAiPractice: (String) -> Unit,
    onClearAiPractice: () -> Unit,
    onShareInApp: (String, () -> Unit) -> Unit,
    onToggleKudos: (SharedStreakPostDoc) -> Unit,
    onUpdateGoal: (Int) -> Unit,
    onUpdateStudyPreferences: (String, Boolean) -> Unit,
    onUpdateAccountRole: (String) -> Unit,
    onCreateOrUpdateClassroom: (String, String, Int) -> Unit,
    onJoinClassroom: (String) -> Unit,
    onLeaveClassroom: () -> Unit,
    onRetakeOnboarding: () -> Unit,
    onSignOut: () -> Unit,
    onSelectTrack: (LearningTrack) -> Unit,
    onSelectSecondaryCydTrack: (LearningTrack) -> Unit,
    onAddCustomLanguage: (String) -> Unit,
    onUpdateMascotAppearance: (String, String) -> Unit
) {
    var selectedTab by rememberSaveable(shellKey) { mutableIntStateOf(0) }
    var showCoursePicker by remember { mutableStateOf(false) }
    var showMascotCustomizer by remember { mutableStateOf(false) }
    var showSettings by rememberSaveable(shellKey) { mutableStateOf(false) }
    val snackbarHostState = externalSnackbarHostState ?: remember { SnackbarHostState() }

    LaunchedEffect(state.actionError) {
        val err = state.actionError
        if (err != null) {
            snackbarHostState.showSnackbar(err)
            onClearActionError()
        }
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val profile = state.profile
    if (profile == null || !profile.onboardingCompleted) {
        OnboardingScreen(
            initialName = profile?.name?.ifBlank { defaultDisplayName } ?: defaultDisplayName,
            initialRole = pendingAuthRole ?: profile?.learnerRole?.ifBlank { "Öğrenci" } ?: "Öğrenci",
            initialGradeLevel = profile?.gradeLevel?.ifBlank { "5. Sınıf" } ?: "5. Sınıf",
            initialCydProgram = profile?.cydProgram ?: false,
            initialSecondaryTrackId = profile?.secondaryTrackId.orEmpty(),
            onBackFromStart = onBackFromOnboardingStart,
            onFinishOnboarding = onCompleteOnboarding
        )
        return
    }

    val mascotAppearance = MascotAppearance.fromIds(profile.mascotShape, profile.mascotColor)
    CompositionLocalProvider(LocalMascotAppearance provides mascotAppearance) {
        val activeLesson = state.activeLesson
    if (activeLesson != null) {
        LessonScreen(
            track = state.activeTrack,
            lesson = activeLesson,
            streakDays = profile.streakDays.toInt(),
            onSpeak = onSpeak,
            onLessonFinished = { earnedXp -> onCompleteLesson(activeLesson, earnedXp) },
            onShareStreakAfterLesson = {
                onCloseLesson()
                selectedTab = 1
            },
            onExit = onCloseLesson
        )
        return@CompositionLocalProvider
    }

    val navItems = listOf(
        Triple("Öğren", Icons.Filled.School, Icons.Outlined.School),
        Triple("Seri Paylaş", Icons.Filled.LocalFireDepartment, Icons.Outlined.LocalFireDepartment),
        Triple("Profil", Icons.Filled.Person, Icons.Outlined.Person)
    )

    if (showSettings) {
        SettingsScreen(
            settings = settings,
            profile = profile,
            isGuest = state.isGuest,
            onSelectThemeMode = { settingsStore.setThemeMode(it) },
            onToggleDynamicColor = { settingsStore.setDynamicColor(it) },
            onToggleSound = { settingsStore.setSoundEffectsEnabled(it) },
            onToggleSlowSpeech = { settingsStore.setSlowSpeechEnabled(it) },
            onToggleHaptics = { settingsStore.setHapticsEnabled(it) },
            onToggleAutoHints = { settingsStore.setAutoShowMemoryHints(it) },
            onUpdateGoal = onUpdateGoal,
            onUpdateStudyPreferences = onUpdateStudyPreferences,
            onSelectSecondaryCydTrack = onSelectSecondaryCydTrack,
            onUpdateAccountRole = onUpdateAccountRole,
            onOpenMascotCustomizer = { showMascotCustomizer = true },
            onRetakeOnboarding = onRetakeOnboarding,
            onConnectGoogleAccount = onRequestGoogleSignIn,
            onSignOut = onSignOut,
            onResetDefaults = { settingsStore.resetDefaults() },
            onBack = { showSettings = false }
        )
    } else {
        val cydLanguageTracks = remember(profile, state.enrolledTracks, state.activeTrack) {
            if (!profile.cydProgram) {
                emptyList()
            } else {
                val primaryLang = if (
                    state.activeTrack.category == TrackCategory.LANGUAGE &&
                    state.activeTrack.id != profile.secondaryTrackId
                ) {
                    state.activeTrack
                } else {
                    state.enrolledTracks.firstOrNull {
                        it.category == TrackCategory.LANGUAGE.name && it.trackId != profile.secondaryTrackId
                    }?.let { WorldLanguagesCurriculum.getTrackById(it.trackId, it.trackTitle) }
                        ?: state.activeTrack.takeIf { it.category == TrackCategory.LANGUAGE }
                }
                val secondaryLang = if (profile.secondaryTrackId.isNotBlank()) {
                    val secTitle = state.enrolledTracks.firstOrNull { it.trackId == profile.secondaryTrackId }?.trackTitle
                    WorldLanguagesCurriculum.getTrackById(profile.secondaryTrackId, secTitle)
                } else {
                    null
                }
                listOfNotNull(primaryLang, secondaryLang).distinctBy { it.id }
            }
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 640.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        ExpressiveFloatingNavBar(
                            items = navItems,
                            selectedTab = selectedTab,
                            onSelectTab = { selectedTab = it }
                        )
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (state.streamError != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = state.streamError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Row(modifier = Modifier.weight(1f)) {
                        if (useRail) {
                            NavigationRail {
                                navItems.forEachIndexed { index, (label, filledIcon, outlinedIcon) ->
                                    NavigationRailItem(
                                        selected = selectedTab == index,
                                        onClick = { selectedTab = index },
                                        icon = {
                                            Icon(
                                                imageVector = if (selectedTab == index) filledIcon else outlinedIcon,
                                                contentDescription = label
                                            )
                                        },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("rail_tab_$index")
                                    )
                                }
                            }
                        }

                        val currentTrackProgress = state.enrolledTracks.firstOrNull { it.trackId == state.activeTrack.id }

                        when (selectedTab) {
                            0 -> LearnHomeScreen(
                                profile = profile,
                                activeTrack = state.activeTrack,
                                trackProgress = currentTrackProgress,
                                mascotTip = state.mascotTip,
                                aiNotice = state.aiNotice,
                                aiResponse = state.aiPracticeResponse,
                                aiError = state.aiError,
                                isAiLoading = state.isAiLoading,
                                onTapMascot = onTapMascot,
                                onOpenCoursePicker = { showCoursePicker = true },
                                onStartLesson = onStartLesson,
                                onRequestAiPractice = onRequestAiPractice,
                                onClearAiPractice = onClearAiPractice,
                                onNavigateToShare = { selectedTab = 1 },
                                modifier = Modifier.weight(1f),
                                isGuest = state.isGuest,
                                onRequestGoogleSignIn = onRequestGoogleSignIn,
                                onOpenMascotCustomizer = { showMascotCustomizer = true },
                                cydLanguageTracks = cydLanguageTracks,
                                onSelectTrack = onSelectTrack,
                                onSelectSecondaryCydTrack = onSelectSecondaryCydTrack,
                                classroom = state.classroom,
                                classroomStudents = state.classroomStudents,
                                onCreateOrUpdateClassroom = onCreateOrUpdateClassroom,
                                onJoinClassroom = onJoinClassroom,
                                onLeaveClassroom = onLeaveClassroom
                            )
                            1 -> StreakShareScreen(
                                profile = profile,
                                activeTrack = state.activeTrack,
                                feed = state.streakFeed,
                                likedPostIds = state.likedPostIds,
                                currentUserId = currentUserId,
                                snackbarHostState = snackbarHostState,
                                onShareInApp = onShareInApp,
                                onToggleKudos = onToggleKudos,
                                modifier = Modifier.weight(1f),
                                isGuest = state.isGuest,
                                onRequestGoogleSignIn = onRequestGoogleSignIn
                            )
                            else -> ProfileScreen(
                                profile = profile,
                                enrolledTracks = state.enrolledTracks,
                                onUpdateGoal = onUpdateGoal,
                                onUpdateStudyPreferences = onUpdateStudyPreferences,
                                onRetakeOnboarding = onRetakeOnboarding,
                                onSignOut = onSignOut,
                                modifier = Modifier.weight(1f),
                                isGuest = state.isGuest,
                                onConnectGoogleAccount = onRequestGoogleSignIn,
                                onOpenMascotCustomizer = { showMascotCustomizer = true },
                                currentThemeMode = settings.themeMode,
                                onOpenSettings = { showSettings = true },
                                onSelectSecondaryCydTrack = onSelectSecondaryCydTrack,
                                onUpdateAccountRole = onUpdateAccountRole
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCoursePicker) {
        CoursePickerSheet(
            activeTrackId = state.activeTrack.id,
            onSelectTrack = onSelectTrack,
            onAddCustomLanguage = onAddCustomLanguage,
            onDismiss = { showCoursePicker = false }
        )
    }

    if (showMascotCustomizer) {
        MascotCustomizerSheet(
            currentShapeId = profile.mascotShape,
            currentColorId = profile.mascotColor,
            onSave = onUpdateMascotAppearance,
            onDismiss = { showMascotCustomizer = false }
        )
    }
    }
}

@Composable
private fun ExpressiveFloatingNavBar(
    items: List<Triple<String, ImageVector, ImageVector>>,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val interactionSources = remember(items.size) { List(items.size) { MutableInteractionSource() } }
    val pressedStates = interactionSources.map { rememberExpressivePressState(it) }
    val isLeftEdgePressed = pressedStates.firstOrNull() == true
    val isRightEdgePressed = pressedStates.lastOrNull() == true

    val pressSnapSpec = spring<androidx.compose.ui.unit.Dp>(dampingRatio = 0.85f, stiffness = 1100f)
    val releaseBounceSpec = spring<androidx.compose.ui.unit.Dp>(dampingRatio = 0.54f, stiffness = 460f)

    val barStartRadius by animateDpAsState(
        targetValue = if (isLeftEdgePressed) 12.dp else 36.dp,
        animationSpec = if (isLeftEdgePressed) pressSnapSpec else releaseBounceSpec,
        label = "nav_bar_start_radius"
    )
    val barEndRadius by animateDpAsState(
        targetValue = if (isRightEdgePressed) 12.dp else 36.dp,
        animationSpec = if (isRightEdgePressed) pressSnapSpec else releaseBounceSpec,
        label = "nav_bar_end_radius"
    )
    val barShape = RoundedCornerShape(
        topStart = barStartRadius,
        bottomStart = barStartRadius,
        topEnd = barEndRadius,
        bottomEnd = barEndRadius
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = barShape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .widthIn(max = 296.dp)
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    shape = barShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, (label, filledIcon, outlinedIcon) ->
                    val isSelected = selectedTab == index
                    val navInteractionSource = interactionSources[index]
                    val isNavPressed = pressedStates[index]

                    val containerColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0f)
                        },
                        label = "nav_pill_bg"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.15f else 1f,
                        animationSpec = ExpressiveMotion.spatialBouncy,
                        label = "nav_icon_scale"
                    )
                    val navShape = rememberExpressiveMorphShape(
                        interactionSource = navInteractionSource,
                        defaultRadius = 26.dp,
                        pressedRadius = 10.dp
                    )
                    val navScale by animateFloatAsState(
                        targetValue = if (isNavPressed) 0.94f else 1f,
                        animationSpec = ExpressiveMotion.spatialFast,
                        label = "nav_press_scale"
                    )

                    Surface(
                        onClick = { onSelectTab(index) },
                        shape = navShape,
                        color = containerColor,
                        interactionSource = navInteractionSource,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .graphicsLayer {
                                scaleX = navScale
                                scaleY = navScale
                            }
                            .testTag("nav_tab_$index")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) filledIcon else outlinedIcon,
                                contentDescription = label,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier
                                    .size(26.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}
