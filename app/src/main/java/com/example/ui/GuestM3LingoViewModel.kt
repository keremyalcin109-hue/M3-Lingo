package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GuestSessionStore
import com.example.data.local.GuestSnapshot
import com.example.data.model.ClassroomDoc
import com.example.data.model.TrackProgressDoc
import com.example.data.model.UserProfileDoc
import com.example.data.repository.AiPracticeResponse
import com.example.data.repository.AiTutorRepository
import com.example.domain.curriculum.WorldLanguagesCurriculum
import com.example.domain.model.LearningTrack
import com.example.domain.model.LessonNode
import com.example.domain.model.TrackCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuestM3LingoViewModel(
    private val guestStore: GuestSessionStore,
    private val aiTutorRepository: AiTutorRepository,
    private val ttsHelper: TtsHelper
) : ViewModel() {

    private val snapshotFlow = MutableStateFlow(guestStore.loadSnapshot())
    private val activeLessonFlow = MutableStateFlow<LessonNode?>(null)
    private val mascotTipIndexFlow = MutableStateFlow(0)
    private val aiResponseFlow = MutableStateFlow<AiPracticeResponse?>(null)
    private val aiErrorFlow = MutableStateFlow<String?>(null)
    private val isAiLoadingFlow = MutableStateFlow(false)
    private val actionErrorFlow = MutableStateFlow<String?>(null)

    private data class ExtraState(
        val activeLesson: LessonNode?,
        val tipIndex: Int,
        val aiResponse: AiPracticeResponse?,
        val aiError: String?,
        val isAiLoading: Boolean,
        val actionError: String?
    )

    private val extraFlow = combine(
        combine(activeLessonFlow, mascotTipIndexFlow, aiResponseFlow) { l, t, r -> Triple(l, t, r) },
        combine(aiErrorFlow, isAiLoadingFlow, actionErrorFlow) { e, loading, actErr -> Triple(e, loading, actErr) }
    ) { left, right ->
        ExtraState(
            activeLesson = left.first,
            tipIndex = left.second,
            aiResponse = left.third,
            aiError = right.first,
            isAiLoading = right.second,
            actionError = right.third
        )
    }

    val uiState: StateFlow<M3LingoUiState> = combine(
        snapshotFlow,
        extraFlow
    ) { snapshot, extra ->
        val profile = snapshot.profile
        val tracks = snapshot.tracks.sortedByDescending { it.lastStudiedAt }
        val activeId = profile?.activeTrackId ?: "english"
        val customTitle = tracks.firstOrNull { it.trackId == activeId }?.trackTitle
        val activeTrack = WorldLanguagesCurriculum.getTrackById(activeId, customTitle)
        val userName = profile?.name?.ifBlank { "Misafir" } ?: "Misafir"
        val gradeText = profile?.gradeLevel?.ifBlank { "5. Sınıf" } ?: "5. Sınıf"
        val cydExtra = if (activeTrack.category == TrackCategory.LANGUAGE && profile?.cydProgram == true) {
            " ÇYD yoğun dil programıyla harika gidiyorsun!"
        } else {
            ""
        }
        val tips = if (profile?.learnerRole == "Öğretmen") {
            listOf(
                "Hoş geldin $userName Öğretmenim! Google hesabına bağlanarak canlı öğrenci takibi yapabileceğin sınıf kodu oluşturabilirsin.",
                "${activeTrack.title} derslerini inceleyip Akıllı Pratik ile örnek çalışma kartları oluşturabilirsin!"
            )
        } else {
            listOf(
                "Hoş geldin $userName ($gradeText)! ${activeTrack.title} derslerine hemen başlayabilirsin.$cydExtra",
                "Her gün sadece ${profile?.dailyGoalXp ?: 50} XP kazanmak serini canlı tutar! 🔥",
                "İlerlemeni buluta yedeklemek ve serini paylaşmak için dilediğinde Google hesabına bağlanabilirsin.",
                "Akıllı Pratik ile $gradeText seviyene özel çalışma kartı alabilirsin!"
            )
        }

        M3LingoUiState(
            isLoading = false,
            isGuest = true,
            streamError = null,
            actionError = extra.actionError,
            profile = profile,
            activeTrack = activeTrack,
            enrolledTracks = tracks,
            streakFeed = emptyList(),
            likedPostIds = emptySet(),
            activeLesson = extra.activeLesson,
            mascotTip = tips[extra.tipIndex % tips.size],
            aiNotice = aiTutorRepository.statusNotice,
            aiPracticeResponse = extra.aiResponse,
            aiError = extra.aiError,
            isAiLoading = extra.isAiLoading,
            classroom = snapshot.classroom,
            classroomStudents = emptyList()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = M3LingoUiState(isLoading = false, isGuest = true)
    )

    fun currentSnapshot(): GuestSnapshot = snapshotFlow.value

    fun speakText(text: String, localeTag: String?, enabled: Boolean = true, slowMode: Boolean = false) {
        ttsHelper.speak(text, localeTag, enabled = enabled, slowMode = slowMode)
    }

    fun tapMascot() {
        mascotTipIndexFlow.value += 1
    }

    fun clearActionError() {
        actionErrorFlow.value = null
    }

    fun completeOnboarding(
        name: String,
        learnerRole: String,
        nativeLanguageCode: String,
        gradeLevel: String,
        cydProgram: Boolean,
        track: LearningTrack,
        secondaryTrack: LearningTrack? = null,
        skillLevel: String,
        dailyGoalXp: Int,
        learningMotivation: String
    ) {
        val current = snapshotFlow.value
        val todayEpoch = System.currentTimeMillis() / 86_400_000L
        val safeName = name.trim().ifBlank { "Misafir Kaşif" }.take(60)
        val safeGoal = dailyGoalXp.toLong().coerceIn(10L, 500L)
        val safeTrackId = sanitizeId(track.id)
        val safeGrade = gradeLevel.trim().ifBlank { "5. Sınıf" }.take(30)
        val safeSecondaryId = if (cydProgram && secondaryTrack != null && sanitizeId(secondaryTrack.id) != safeTrackId) {
            sanitizeId(secondaryTrack.id)
        } else {
            ""
        }

        val updatedProfile = (current.profile ?: UserProfileDoc(
            userId = GuestSessionStore.GUEST_USER_ID,
            streakDays = 1L,
            totalXp = 0L,
            todayXp = 0L,
            hearts = 5L,
            gems = 120L,
            lastActiveDayEpoch = todayEpoch
        )).copy(
            userId = GuestSessionStore.GUEST_USER_ID,
            name = safeName,
            learnerRole = learnerRole.take(40),
            nativeLanguageCode = nativeLanguageCode.take(10),
            gradeLevel = safeGrade,
            cydProgram = cydProgram,
            secondaryTrackId = safeSecondaryId,
            activeTrackId = safeTrackId,
            skillLevel = skillLevel.take(40),
            dailyGoalXp = safeGoal,
            learningMotivation = learningMotivation.take(60),
            onboardingCompleted = true
        )

        var updatedTracks = upsertTrack(
            existing = current.tracks,
            trackId = safeTrackId,
            trackTitle = track.title.take(80),
            trackEmoji = track.emoji.take(16),
            category = track.category.name,
            isCustom = track.isCustom
        )

        if (safeSecondaryId.isNotBlank() && secondaryTrack != null) {
            updatedTracks = upsertTrack(
                existing = updatedTracks,
                trackId = safeSecondaryId,
                trackTitle = secondaryTrack.title.take(80),
                trackEmoji = secondaryTrack.emoji.take(16),
                category = secondaryTrack.category.name,
                isCustom = secondaryTrack.isCustom
            )
        }

        persistSnapshot(current.copy(profile = updatedProfile, tracks = updatedTracks))
    }

    fun selectTrack(track: LearningTrack) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        val safeTrackId = sanitizeId(track.id)
        val updatedTracks = upsertTrack(
            existing = current.tracks,
            trackId = safeTrackId,
            trackTitle = track.title.take(80),
            trackEmoji = track.emoji.take(16),
            category = track.category.name,
            isCustom = track.isCustom
        )
        persistSnapshot(
            current.copy(
                profile = profile.copy(activeTrackId = safeTrackId),
                tracks = updatedTracks
            )
        )
    }

    fun selectSecondaryCydTrack(track: LearningTrack) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        val safeSecondaryId = sanitizeId(track.id)
        val updatedTracks = upsertTrack(
            existing = current.tracks,
            trackId = safeSecondaryId,
            trackTitle = track.title.take(80),
            trackEmoji = track.emoji.take(16),
            category = track.category.name,
            isCustom = track.isCustom
        )
        persistSnapshot(
            current.copy(
                profile = profile.copy(secondaryTrackId = safeSecondaryId),
                tracks = updatedTracks
            )
        )
    }

    fun addAndSelectCustomLanguage(languageName: String) {
        val clean = languageName.trim()
        if (clean.isBlank()) return
        val slug = clean.lowercase()
            .replace("ç", "c").replace("ğ", "g").replace("ı", "i")
            .replace("ö", "o").replace("ş", "s").replace("ü", "u")
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "lang_${System.currentTimeMillis()}" }
        val track = WorldLanguagesCurriculum.buildCustomLanguageTrack("custom_$slug", clean)
        selectTrack(track)
    }

    fun startLesson(lesson: LessonNode) {
        activeLessonFlow.value = lesson
    }

    fun closeLesson() {
        activeLessonFlow.value = null
    }

    fun completeLesson(lesson: LessonNode, earnedXp: Int) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        val activeTrack = uiState.value.activeTrack
        val todayEpoch = System.currentTimeMillis() / 86_400_000L

        val newStreak = when {
            profile.lastActiveDayEpoch == 0L -> 1L
            profile.lastActiveDayEpoch == todayEpoch -> profile.streakDays.coerceAtLeast(1L)
            profile.lastActiveDayEpoch == todayEpoch - 1L -> profile.streakDays + 1L
            else -> 1L
        }
        val newTodayXp = if (profile.lastActiveDayEpoch == todayEpoch) {
            profile.todayXp + earnedXp
        } else {
            earnedXp.toLong()
        }

        val updatedProfile = profile.copy(
            streakDays = newStreak,
            totalXp = profile.totalXp + earnedXp,
            todayXp = newTodayXp,
            gems = profile.gems + (earnedXp / 2).coerceAtLeast(5),
            hearts = 5L,
            lastActiveDayEpoch = todayEpoch
        )

        val safeTrackId = sanitizeId(activeTrack.id)
        val nowMillis = System.currentTimeMillis()
        val existingTrack = current.tracks.firstOrNull { it.trackId == safeTrackId }
        val updatedTrack = if (existingTrack != null) {
            existingTrack.copy(
                completedLessonIds = (existingTrack.completedLessonIds + lesson.id).distinct().take(500),
                xpEarned = existingTrack.xpEarned + earnedXp,
                lastStudiedAt = nowMillis
            )
        } else {
            TrackProgressDoc(
                userId = GuestSessionStore.GUEST_USER_ID,
                trackId = safeTrackId,
                trackTitle = activeTrack.title.take(80),
                trackEmoji = activeTrack.emoji.take(16),
                category = activeTrack.category.name,
                completedLessonIds = listOf(lesson.id),
                xpEarned = earnedXp.toLong(),
                customLanguage = activeTrack.isCustom,
                lastStudiedAt = nowMillis
            )
        }
        val updatedTracks = current.tracks.filterNot { it.trackId == safeTrackId } + updatedTrack
        persistSnapshot(current.copy(profile = updatedProfile, tracks = updatedTracks))
    }

    fun requestAiPractice(prompt: String) {
        val state = uiState.value
        val profile = state.profile ?: return
        viewModelScope.launch {
            isAiLoadingFlow.value = true
            aiErrorFlow.value = null
            aiTutorRepository.generatePracticeTip(
                trackTitle = state.activeTrack.title,
                userName = profile.name,
                gradeLevel = profile.gradeLevel,
                cydProgram = state.activeTrack.category == TrackCategory.LANGUAGE && profile.cydProgram,
                skillLevel = profile.skillLevel,
                nativeLanguageCode = profile.nativeLanguageCode,
                questionPrompt = prompt.ifBlank { "Günlük pratik önerisi" }
            ).onSuccess { response ->
                aiResponseFlow.value = response
            }.onFailure { err ->
                aiErrorFlow.value = err.localizedMessage ?: "Çalışma kartı yanıtı alınamadı."
            }
            isAiLoadingFlow.value = false
        }
    }

    fun clearAiPractice() {
        aiResponseFlow.value = null
        aiErrorFlow.value = null
    }

    fun updateGoalAndLevel(dailyGoalXp: Int, skillLevel: String) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        val updated = profile.copy(
            dailyGoalXp = dailyGoalXp.toLong().coerceIn(10L, 500L),
            skillLevel = skillLevel.take(40)
        )
        persistSnapshot(current.copy(profile = updated))
    }

    fun updateMascotAppearance(shapeId: String, colorId: String) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        val updated = profile.copy(
            mascotShape = shapeId,
            mascotColor = colorId
        )
        persistSnapshot(current.copy(profile = updated))
    }

    fun updateStudyPreferences(gradeLevel: String, cydProgram: Boolean) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        val updated = profile.copy(
            gradeLevel = gradeLevel.trim().ifBlank { "5. Sınıf" }.take(30),
            cydProgram = cydProgram
        )
        persistSnapshot(current.copy(profile = updated))
    }

    fun retakeOnboarding() {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        persistSnapshot(current.copy(profile = profile.copy(onboardingCompleted = false)))
    }

    fun updateAccountRole(learnerRole: String) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        persistSnapshot(current.copy(profile = profile.copy(learnerRole = learnerRole.take(40))))
    }

    fun createOrUpdateClassroom(className: String, announcement: String, dailyTargetXp: Int) {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        val code = current.classroom?.classCode?.ifBlank { null }
            ?: "DEMO" + (10..99).random().toString()
        val updatedClassroom = ClassroomDoc(
            id = code,
            classCode = code,
            teacherUid = GuestSessionStore.GUEST_USER_ID,
            teacherName = profile.name.ifBlank { "Öğretmen" },
            className = className.trim().ifBlank { "${profile.gradeLevel} Sınıfım" }.take(80),
            gradeLevel = profile.gradeLevel,
            cydProgram = profile.cydProgram,
            primaryTrackId = profile.activeTrackId,
            secondaryTrackId = profile.secondaryTrackId,
            dailyTargetXp = dailyTargetXp.toLong().coerceIn(10L, 500L),
            announcement = announcement.trim().take(280)
        )
        persistSnapshot(
            current.copy(
                profile = profile.copy(classroomCode = code),
                classroom = updatedClassroom
            )
        )
    }

    fun joinClassroom(@Suppress("UNUSED_PARAMETER") code: String) {
        actionErrorFlow.value = "Sınıf koduna katılmak için Google hesabınızla giriş yapın."
    }

    fun leaveClassroom() {
        val current = snapshotFlow.value
        val profile = current.profile ?: return
        persistSnapshot(current.copy(profile = profile.copy(classroomCode = "")))
    }

    private fun upsertTrack(
        existing: List<TrackProgressDoc>,
        trackId: String,
        trackTitle: String,
        trackEmoji: String,
        category: String,
        isCustom: Boolean
    ): List<TrackProgressDoc> {
        val nowMillis = System.currentTimeMillis()
        val found = existing.firstOrNull { it.trackId == trackId }
        val updated = if (found != null) {
            found.copy(lastStudiedAt = nowMillis)
        } else {
            TrackProgressDoc(
                userId = GuestSessionStore.GUEST_USER_ID,
                trackId = trackId,
                trackTitle = trackTitle,
                trackEmoji = trackEmoji,
                category = category,
                completedLessonIds = emptyList(),
                xpEarned = 0L,
                customLanguage = isCustom,
                lastStudiedAt = nowMillis
            )
        }
        return existing.filterNot { it.trackId == trackId } + updated
    }

    private fun persistSnapshot(snapshot: GuestSnapshot) {
        guestStore.saveSnapshot(snapshot)
        snapshotFlow.value = snapshot
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifBlank { "track" }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
    }
}
