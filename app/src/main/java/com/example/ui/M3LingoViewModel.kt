package com.example.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GuestSnapshot
import com.example.data.model.ClassroomDoc
import com.example.data.model.ClassroomStudentDoc
import com.example.data.model.SharedStreakPostDoc
import com.example.data.model.TrackProgressDoc
import com.example.data.model.UserProfileDoc
import com.example.data.repository.AiPracticeResponse
import com.example.data.repository.AiTutorRepository
import com.example.data.repository.M3LingoRepository
import com.example.domain.curriculum.WorldLanguagesCurriculum
import com.example.domain.model.LearningTrack
import com.example.domain.model.LessonNode
import com.example.domain.model.TrackCategory
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale

private const val TAG = "M3LingoVM"

class TtsHelper(appContext: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(appContext.applicationContext, this)
    private var ready: Boolean = false

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, localeTag: String?, enabled: Boolean = true, slowMode: Boolean = false) {
        if (!enabled) {
            tts?.stop()
            return
        }
        if (!ready || text.isBlank()) return
        val locale = if (!localeTag.isNullOrBlank()) Locale.forLanguageTag(localeTag) else Locale.getDefault()
        tts?.language = locale
        tts?.setSpeechRate(if (slowMode) 0.70f else 1.0f)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "m3lingo_tts")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

sealed interface StreamResult<out T> {
    data object Loading : StreamResult<Nothing>
    data class Success<T>(val value: T) : StreamResult<T>
    data class Error(val message: String) : StreamResult<Nothing>
}

data class M3LingoUiState(
    val isLoading: Boolean = true,
    val isGuest: Boolean = false,
    val streamError: String? = null,
    val actionError: String? = null,
    val profile: UserProfileDoc? = null,
    val activeTrack: LearningTrack = WorldLanguagesCurriculum.allBuiltInTracks.first(),
    val enrolledTracks: List<TrackProgressDoc> = emptyList(),
    val streakFeed: List<SharedStreakPostDoc> = emptyList(),
    val likedPostIds: Set<String> = emptySet(),
    val activeLesson: LessonNode? = null,
    val mascotTip: String = "Merhaba! Bugün yeni bir şeyler keşfetmeye hazır mısın?",
    val aiNotice: String = "",
    val aiPracticeResponse: AiPracticeResponse? = null,
    val aiError: String? = null,
    val isAiLoading: Boolean = false,
    val classroom: ClassroomDoc? = null,
    val classroomStudents: List<ClassroomStudentDoc> = emptyList()
)

class M3LingoViewModel(
    private val repository: M3LingoRepository,
    private val aiTutorRepository: AiTutorRepository,
    private val currentUserId: String,
    private val ttsHelper: TtsHelper
) : ViewModel() {

    private val activeLessonFlow = MutableStateFlow<LessonNode?>(null)
    private val mascotTipIndexFlow = MutableStateFlow(0)
    private val aiResponseFlow = MutableStateFlow<AiPracticeResponse?>(null)
    private val aiErrorFlow = MutableStateFlow<String?>(null)
    private val isAiLoadingFlow = MutableStateFlow(false)
    private val actionErrorFlow = MutableStateFlow<String?>(null)

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toStreamResult(label: String): kotlinx.coroutines.flow.Flow<StreamResult<T>> =
        this.map<T, StreamResult<T>> { StreamResult.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(StreamResult.Error(rootError.message ?: "Veri yüklenemedi ($label)"))
            }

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

    @OptIn(ExperimentalCoroutinesApi::class)
    private val profileFlow = repository.observeProfile(currentUserId).toStreamResult("profile")

    @OptIn(ExperimentalCoroutinesApi::class)
    private val classroomFlow = profileFlow.flatMapLatest { profileRes ->
        val profile = (profileRes as? StreamResult.Success)?.value
        when {
            profile == null -> flowOf(null)
            profile.learnerRole == "Öğretmen" -> repository.observeTeacherClassroom(currentUserId)
            profile.classroomCode.isNotBlank() -> repository.observeClassroomByCode(profile.classroomCode)
            else -> flowOf(null)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val classroomStudentsFlow = combine(profileFlow, classroomFlow) { profileRes, classroom ->
        val profile = (profileRes as? StreamResult.Success)?.value
        if (profile?.learnerRole == "Öğretmen" && classroom != null && classroom.classCode.isNotBlank()) {
            classroom.classCode
        } else {
            ""
        }
    }.flatMapLatest { classCode ->
        if (classCode.isBlank()) flowOf(emptyList()) else repository.observeClassroomStudents(classCode)
    }

    private val firestoreStreams = combine(
        profileFlow,
        repository.observeTracks(currentUserId).toStreamResult("tracks"),
        repository.observeStreakFeed().toStreamResult("streak_posts"),
        repository.observeLikedPostIds(currentUserId).toStreamResult("liked_posts")
    ) { profileRes, tracksRes, feedRes, likedRes ->
        Quad(profileRes, tracksRes, feedRes, likedRes)
    }

    val uiState: StateFlow<M3LingoUiState> = combine(
        firestoreStreams,
        extraFlow,
        classroomFlow,
        classroomStudentsFlow
    ) { streams, extra, classroom, classroomStudents ->
        val profileRes = streams.first
        val tracksRes = streams.second
        val feedRes = streams.third
        val likedRes = streams.fourth

        val isLoading = profileRes is StreamResult.Loading || tracksRes is StreamResult.Loading
        val streamError = listOfNotNull(
            (profileRes as? StreamResult.Error)?.message,
            (tracksRes as? StreamResult.Error)?.message,
            (feedRes as? StreamResult.Error)?.message,
            (likedRes as? StreamResult.Error)?.message
        ).firstOrNull()

        val profile = (profileRes as? StreamResult.Success)?.value
        val tracks = (tracksRes as? StreamResult.Success)?.value ?: emptyList()
        val feed = (feedRes as? StreamResult.Success)?.value ?: emptyList()
        val liked = (likedRes as? StreamResult.Success)?.value ?: emptySet()

        val activeId = profile?.activeTrackId ?: "english"
        val customTitle = tracks.firstOrNull { it.trackId == activeId }?.trackTitle
        val activeTrack = WorldLanguagesCurriculum.getTrackById(activeId, customTitle)
        val userName = profile?.name?.ifBlank { "Kaşif" } ?: "Kaşif"
        val gradeText = profile?.gradeLevel?.ifBlank { "5. Sınıf" } ?: "5. Sınıf"
        val cydExtra = if (activeTrack.category == TrackCategory.LANGUAGE && profile?.cydProgram == true) {
            " ÇYD yoğun temposuyla süper ilerliyorsun!"
        } else {
            ""
        }
        val tips = if (profile?.learnerRole == "Öğretmen") {
            listOf(
                "Hoş geldin $userName Öğretmenim! Sınıf kodunu öğrencilerinle paylaşarak ilerlemelerini canlı takip edebilirsin.",
                "${activeTrack.title} derslerini kendin de önizleyebilir, Akıllı Pratik ile sınıfın için örnek çalışma kartı üretebilirsin!",
                "Sınıf duyurusu ve günlük XP ödevi belirleyerek öğrencilerine hedef koyabilirsin."
            )
        } else {
            listOf(
                "Harika gidiyorsun $userName ($gradeText)! ${activeTrack.title} derslerinde bir adım daha atalım.$cydExtra",
                "Her gün sadece ${profile?.dailyGoalXp ?: 50} XP kazanmak serini canlı tutar! 🔥",
                "Akıllı Pratik ile $gradeText seviyene özel çalışma kartı alabilirsin!",
                "Serini 'Seri Paylaş' sekmesinde toplulukla paylaşarak diğer öğrencilere ilham ver!"
            )
        }

        M3LingoUiState(
            isLoading = isLoading,
            streamError = streamError,
            actionError = extra.actionError,
            profile = profile,
            activeTrack = activeTrack,
            enrolledTracks = tracks,
            streakFeed = feed,
            likedPostIds = liked,
            activeLesson = extra.activeLesson,
            mascotTip = tips[extra.tipIndex % tips.size],
            aiNotice = aiTutorRepository.statusNotice,
            aiPracticeResponse = extra.aiResponse,
            aiError = extra.aiError,
            isAiLoading = extra.isAiLoading,
            classroom = classroom,
            classroomStudents = classroomStudents
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = M3LingoUiState(isLoading = true)
    )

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
        viewModelScope.launch {
            repository.saveOnboardingProfile(
                name = name,
                learnerRole = learnerRole,
                nativeLanguageCode = nativeLanguageCode,
                gradeLevel = gradeLevel,
                cydProgram = cydProgram,
                initialTrackId = track.id,
                initialTrackTitle = track.title,
                initialTrackEmoji = track.emoji,
                initialTrackCategory = track.category.name,
                isCustomLanguage = track.isCustom,
                secondaryTrackId = secondaryTrack?.id.orEmpty(),
                secondaryTrackTitle = secondaryTrack?.title.orEmpty(),
                secondaryTrackEmoji = secondaryTrack?.emoji.orEmpty(),
                secondaryTrackCategory = secondaryTrack?.category?.name ?: "LANGUAGE",
                isSecondaryCustomLanguage = secondaryTrack?.isCustom ?: false,
                skillLevel = skillLevel,
                dailyGoalXp = dailyGoalXp,
                learningMotivation = learningMotivation
            ).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Profil kaydedilemedi."
            }
        }
    }

    fun importGuestSnapshotIfNewUser(snapshot: GuestSnapshot, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.migrateGuestDataIfEmpty(snapshot.profile, snapshot.tracks)
                .onSuccess { onDone() }
                .onFailure {
                    onDone()
                    actionErrorFlow.value = it.localizedMessage ?: "Misafir ilerlemesi buluta aktarılamadı."
                }
        }
    }

    fun selectTrack(track: LearningTrack) {
        viewModelScope.launch {
            repository.enrollTrack(
                trackId = track.id,
                trackTitle = track.title,
                trackEmoji = track.emoji,
                category = track.category.name,
                isCustomLanguage = track.isCustom
            ).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Kurs değiştirilemedi."
            }
        }
    }

    fun selectSecondaryCydTrack(track: LearningTrack) {
        viewModelScope.launch {
            repository.selectSecondaryCydTrack(
                trackId = track.id,
                trackTitle = track.title,
                trackEmoji = track.emoji,
                category = track.category.name,
                isCustomLanguage = track.isCustom
            ).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "İkinci ÇYD dili kaydedilemedi."
            }
        }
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
        val track = uiState.value.activeTrack
        viewModelScope.launch {
            repository.recordLessonCompletion(
                trackId = track.id,
                trackTitle = track.title,
                trackEmoji = track.emoji,
                category = track.category.name,
                isCustomLanguage = track.isCustom,
                lessonId = lesson.id,
                earnedXp = earnedXp
            ).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Ders ilerlemesi kaydedilemedi."
            }
        }
    }

    fun shareStreakInApp(customMessage: String, onShared: () -> Unit) {
        val state = uiState.value
        val profile = state.profile ?: return
        val badge = when {
            profile.streakDays >= 30 -> "Efsane Seri"
            profile.streakDays >= 7 -> "Haftalık Yıldız"
            profile.totalXp >= 100 -> "Hızlı Kaşif"
            else -> "M3-Lingo Öğrencisi"
        }
        viewModelScope.launch {
            repository.shareStreakInApp(
                authorName = profile.name,
                avatarEmoji = state.activeTrack.emoji,
                streakDays = profile.streakDays,
                totalXp = profile.totalXp,
                trackTitle = state.activeTrack.title,
                badge = badge,
                message = customMessage
            ).onSuccess {
                onShared()
            }.onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Seri paylaşılamadı."
            }
        }
    }

    fun toggleKudos(post: SharedStreakPostDoc) {
        val currentlyLiked = post.id in uiState.value.likedPostIds
        viewModelScope.launch {
            repository.toggleKudos(post, currentlyLiked).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Tebrik güncellenemedi."
            }
        }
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
        viewModelScope.launch {
            repository.updateGoalAndLevel(dailyGoalXp, skillLevel).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Hedef güncellenemedi."
            }
        }
    }

    fun updateMascotAppearance(shapeId: String, colorId: String) {
        viewModelScope.launch {
            repository.updateMascotAppearance(shapeId, colorId).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Maskot görünümü kaydedilemedi."
            }
        }
    }

    fun updateStudyPreferences(gradeLevel: String, cydProgram: Boolean) {
        viewModelScope.launch {
            repository.updateStudyPreferences(gradeLevel, cydProgram).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Sınıf bilgileri güncellenemedi."
            }
        }
    }

    fun retakeOnboarding() {
        viewModelScope.launch {
            repository.setOnboardingCompleted(false).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Tanışma ekranı açılamadı."
            }
        }
    }

    fun updateAccountRole(learnerRole: String) {
        viewModelScope.launch {
            repository.updateAccountRole(learnerRole).onFailure {
                actionErrorFlow.value = it.localizedMessage ?: "Hesap türü güncellenemedi."
            }
        }
    }

    fun createOrUpdateClassroom(className: String, announcement: String, dailyTargetXp: Int) {
        viewModelScope.launch {
            repository.createOrUpdateTeacherClassroom(className, announcement, dailyTargetXp)
                .onFailure {
                    actionErrorFlow.value = it.localizedMessage ?: "Sınıf oluşturulamadı."
                }
        }
    }

    fun joinClassroom(code: String) {
        val totalCompleted = uiState.value.enrolledTracks.sumOf { it.completedLessonIds.size }
        viewModelScope.launch {
            repository.joinClassroomByCode(code, totalCompleted)
                .onFailure {
                    actionErrorFlow.value = it.localizedMessage ?: "Sınıfa katılınamadı."
                }
        }
    }

    fun leaveClassroom() {
        viewModelScope.launch {
            repository.leaveClassroom()
                .onFailure {
                    actionErrorFlow.value = it.localizedMessage ?: "Sınıftan ayrılınamadı."
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
