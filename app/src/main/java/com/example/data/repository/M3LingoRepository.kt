package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.ClassroomDoc
import com.example.data.model.ClassroomStudentDoc
import com.example.data.model.LikedPostDoc
import com.example.data.model.SharedStreakPostDoc
import com.example.data.model.TrackProgressDoc
import com.example.data.model.UserProfileDoc
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class M3LingoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Devam etmek için Google ile giriş yapmalısınız.")
    }

    fun observeProfile(userId: String): Flow<UserProfileDoc?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeTracks(userId: String): Flow<List<TrackProgressDoc>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/tracks"
        emitAll(
            db.collection("users").document(userId).collection("tracks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TrackProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.lastStudiedAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLikedPostIds(userId: String): Flow<Set<String>> = flow {
        if (userId.isBlank()) {
            emit(emptySet())
            return@flow
        }
        val path = "users/$userId/liked_posts"
        emitAll(
            db.collection("users").document(userId).collection("liked_posts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LikedPostDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.postId.ifBlank { it.id } }
                        .toSet()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeStreakFeed(): Flow<List<SharedStreakPostDoc>> = flow {
        val uid = requireUserId()
        val path = "streak_posts"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SharedStreakPostDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveOnboardingProfile(
        name: String,
        learnerRole: String,
        nativeLanguageCode: String,
        gradeLevel: String,
        cydProgram: Boolean,
        initialTrackId: String,
        initialTrackTitle: String,
        initialTrackEmoji: String,
        initialTrackCategory: String,
        isCustomLanguage: Boolean,
        secondaryTrackId: String = "",
        secondaryTrackTitle: String = "",
        secondaryTrackEmoji: String = "",
        secondaryTrackCategory: String = "LANGUAGE",
        isSecondaryCustomLanguage: Boolean = false,
        skillLevel: String,
        dailyGoalXp: Int,
        learningMotivation: String
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val existingSnap = userRef.get().await()
            val todayEpoch = System.currentTimeMillis() / 86_400_000L
            val safeName = name.trim().ifBlank { "Kaşif" }.take(60)
            val safeGoal = dailyGoalXp.toLong().coerceIn(10L, 500L)
            val safeGrade = gradeLevel.trim().ifBlank { "5. Sınıf" }.take(30)
            val safeSecondaryId = if (cydProgram && secondaryTrackId.isNotBlank()) sanitizeId(secondaryTrackId) else ""

            if (existingSnap.exists()) {
                userRef.update(
                    mapOf(
                        "name" to safeName,
                        "learnerRole" to learnerRole.take(40),
                        "nativeLanguageCode" to nativeLanguageCode.take(10),
                        "gradeLevel" to safeGrade,
                        "cydProgram" to cydProgram,
                        "secondaryTrackId" to safeSecondaryId,
                        "activeTrackId" to sanitizeId(initialTrackId),
                        "skillLevel" to skillLevel.take(40),
                        "dailyGoalXp" to safeGoal,
                        "learningMotivation" to learningMotivation.take(60),
                        "onboardingCompleted" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to safeName,
                        "learnerRole" to learnerRole.take(40),
                        "nativeLanguageCode" to nativeLanguageCode.take(10),
                        "gradeLevel" to safeGrade,
                        "cydProgram" to cydProgram,
                        "secondaryTrackId" to safeSecondaryId,
                        "activeTrackId" to sanitizeId(initialTrackId),
                        "skillLevel" to skillLevel.take(40),
                        "dailyGoalXp" to safeGoal,
                        "learningMotivation" to learningMotivation.take(60),
                        "streakDays" to 1L,
                        "totalXp" to 0L,
                        "todayXp" to 0L,
                        "hearts" to 5L,
                        "gems" to 120L,
                        "lastActiveDayEpoch" to todayEpoch,
                        "onboardingCompleted" to true,
                        "mascotShape" to "COOKIE",
                        "mascotColor" to "EMERALD",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            enrollTrack(
                trackId = initialTrackId,
                trackTitle = initialTrackTitle,
                trackEmoji = initialTrackEmoji,
                category = initialTrackCategory,
                isCustomLanguage = isCustomLanguage,
                setAsActive = true
            ).getOrThrow()

            if (safeSecondaryId.isNotBlank() && safeSecondaryId != sanitizeId(initialTrackId)) {
                enrollTrack(
                    trackId = secondaryTrackId,
                    trackTitle = secondaryTrackTitle.ifBlank { secondaryTrackId },
                    trackEmoji = secondaryTrackEmoji.ifBlank { "🌐" },
                    category = secondaryTrackCategory,
                    isCustomLanguage = isSecondaryCustomLanguage,
                    setAsActive = false
                ).getOrThrow()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun migrateGuestDataIfEmpty(
        guestProfile: UserProfileDoc?,
        guestTracks: List<TrackProgressDoc>
    ): Result<Boolean> {
        if (guestProfile == null || !guestProfile.onboardingCompleted) {
            return Result.success(false)
        }
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val existingSnap = userRef.get().await()
            if (existingSnap.exists()) {
                return Result.success(false)
            }

            val safeTrackId = sanitizeId(guestProfile.activeTrackId)
            val todayEpoch = System.currentTimeMillis() / 86_400_000L
            userRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to guestProfile.name.trim().ifBlank { "Kaşif" }.take(60),
                    "learnerRole" to guestProfile.learnerRole.ifBlank { "Kaşif" }.take(40),
                    "nativeLanguageCode" to guestProfile.nativeLanguageCode.ifBlank { "tr" }.take(10),
                    "activeTrackId" to safeTrackId,
                    "skillLevel" to guestProfile.skillLevel.ifBlank { "Başlangıç" }.take(40),
                    "dailyGoalXp" to guestProfile.dailyGoalXp.coerceIn(10L, 500L),
                    "learningMotivation" to guestProfile.learningMotivation.ifBlank { "Kişisel Gelişim" }.take(60),
                    "streakDays" to guestProfile.streakDays.coerceIn(0L, 10000L),
                    "totalXp" to guestProfile.totalXp.coerceIn(0L, 10000000L),
                    "todayXp" to guestProfile.todayXp.coerceIn(0L, 100000L),
                    "hearts" to guestProfile.hearts.coerceIn(0L, 5L),
                    "gems" to guestProfile.gems.coerceIn(0L, 10000000L),
                    "lastActiveDayEpoch" to guestProfile.lastActiveDayEpoch.coerceAtLeast(todayEpoch),
                    "onboardingCompleted" to true,
                    "mascotShape" to safeMascotShape(guestProfile.mascotShape),
                    "mascotColor" to safeMascotColor(guestProfile.mascotColor),
                    "gradeLevel" to guestProfile.gradeLevel.ifBlank { "5. Sınıf" }.take(30),
                    "cydProgram" to guestProfile.cydProgram,
                    "secondaryTrackId" to guestProfile.secondaryTrackId.take(80),
                    "classroomCode" to guestProfile.classroomCode.take(24),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val validCategories = setOf("LANGUAGE", "MATHEMATICS", "CHESS")
            guestTracks.forEach { track ->
                val trackId = sanitizeId(track.trackId)
                val safeCategory = if (track.category in validCategories) track.category else "LANGUAGE"
                val safeLessons = track.completedLessonIds.filter { it.isNotBlank() }.distinct().take(200)
                userRef.collection("tracks").document(trackId).set(
                    mapOf(
                        "userId" to uid,
                        "trackId" to trackId,
                        "trackTitle" to track.trackTitle.ifBlank { trackId }.take(80),
                        "trackEmoji" to track.trackEmoji.ifBlank { "🌐" }.take(16),
                        "category" to safeCategory,
                        "completedLessonIds" to safeLessons,
                        "xpEarned" to track.xpEarned.coerceIn(0L, 1000000L),
                        "customLanguage" to track.customLanguage,
                        "lastStudiedAt" to track.lastStudiedAt.coerceAtLeast(0L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun enrollTrack(
        trackId: String,
        trackTitle: String,
        trackEmoji: String,
        category: String,
        isCustomLanguage: Boolean,
        setAsActive: Boolean = true
    ): Result<Unit> {
        var docPath = "users/unknown/tracks/$trackId"
        return try {
            val uid = requireUserId()
            val safeTrackId = sanitizeId(trackId)
            docPath = "users/$uid/tracks/$safeTrackId"
            val trackRef = db.collection("users").document(uid).collection("tracks").document(safeTrackId)
            val snap = trackRef.get().await()
            val nowMillis = System.currentTimeMillis()

            if (snap.exists()) {
                trackRef.update(
                    mapOf(
                        "lastStudiedAt" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                trackRef.set(
                    mapOf(
                        "userId" to uid,
                        "trackId" to safeTrackId,
                        "trackTitle" to trackTitle.take(80),
                        "trackEmoji" to trackEmoji.take(16),
                        "category" to category,
                        "completedLessonIds" to emptyList<String>(),
                        "xpEarned" to 0L,
                        "customLanguage" to isCustomLanguage,
                        "lastStudiedAt" to nowMillis,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (setAsActive) {
                db.collection("users").document(uid).update(
                    mapOf(
                        "activeTrackId" to safeTrackId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun selectSecondaryCydTrack(
        trackId: String,
        trackTitle: String,
        trackEmoji: String,
        category: String,
        isCustomLanguage: Boolean
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val safeSecondaryId = sanitizeId(trackId)
            enrollTrack(
                trackId = safeSecondaryId,
                trackTitle = trackTitle,
                trackEmoji = trackEmoji,
                category = category,
                isCustomLanguage = isCustomLanguage,
                setAsActive = false
            ).getOrThrow()

            db.collection("users").document(uid).update(
                mapOf(
                    "secondaryTrackId" to safeSecondaryId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordLessonCompletion(
        trackId: String,
        trackTitle: String,
        trackEmoji: String,
        category: String,
        isCustomLanguage: Boolean,
        lessonId: String,
        earnedXp: Int
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val profile = userSnap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: throw IllegalStateException("Profil bulunamadı.")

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

            userRef.update(
                mapOf(
                    "streakDays" to newStreak,
                    "totalXp" to profile.totalXp + earnedXp,
                    "todayXp" to newTodayXp,
                    "gems" to profile.gems + (earnedXp / 2).coerceAtLeast(5),
                    "hearts" to 5L,
                    "lastActiveDayEpoch" to todayEpoch,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val safeTrackId = sanitizeId(trackId)
            val trackRef = userRef.collection("tracks").document(safeTrackId)
            val trackSnap = trackRef.get().await()
            if (trackSnap.exists()) {
                val existingTrack = trackSnap.toObject(TrackProgressDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                val updatedLessons = ((existingTrack?.completedLessonIds ?: emptyList()) + lessonId).distinct().take(200)
                trackRef.update(
                    mapOf(
                        "completedLessonIds" to updatedLessons,
                        "xpEarned" to (existingTrack?.xpEarned ?: 0L) + earnedXp,
                        "lastStudiedAt" to System.currentTimeMillis(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                trackRef.set(
                    mapOf(
                        "userId" to uid,
                        "trackId" to safeTrackId,
                        "trackTitle" to trackTitle.take(80),
                        "trackEmoji" to trackEmoji.take(16),
                        "category" to category,
                        "completedLessonIds" to listOf(lessonId),
                        "xpEarned" to earnedXp.toLong(),
                        "customLanguage" to isCustomLanguage,
                        "lastStudiedAt" to System.currentTimeMillis(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (profile.classroomCode.isNotBlank() && profile.learnerRole != "Öğretmen") {
                val safeCode = sanitizeClassCode(profile.classroomCode)
                if (safeCode.length >= 4) {
                    runCatching {
                        val tracksSnap = userRef.collection("tracks").get().await()
                        val totalCompleted = tracksSnap.documents
                            .sumOf { doc -> (doc.get("completedLessonIds") as? List<*>)?.size ?: 0 }
                            .toLong()
                        val studentRef = db.collection("classrooms").document(safeCode)
                            .collection("students").document(uid)
                        val studentSnap = studentRef.get().await()
                        if (studentSnap.exists()) {
                            studentRef.update(
                                mapOf(
                                    "studentName" to profile.name.trim().ifBlank { "Öğrenci" }.take(60),
                                    "totalXp" to profile.totalXp + earnedXp,
                                    "todayXp" to newTodayXp,
                                    "streakDays" to newStreak,
                                    "activeTrackId" to safeTrackId,
                                    "completedLessonsCount" to totalCompleted,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGoalAndLevel(dailyGoalXp: Int, skillLevel: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "dailyGoalXp" to dailyGoalXp.toLong().coerceIn(10L, 500L),
                    "skillLevel" to skillLevel.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "onboardingCompleted" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateMascotAppearance(shapeId: String, colorId: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "mascotShape" to safeMascotShape(shapeId),
                    "mascotColor" to safeMascotColor(colorId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateStudyPreferences(gradeLevel: String, cydProgram: Boolean): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val safeGrade = gradeLevel.trim().ifBlank { "5. Sınıf" }.take(30)
            db.collection("users").document(uid).update(
                mapOf(
                    "gradeLevel" to safeGrade,
                    "cydProgram" to cydProgram,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun shareStreakInApp(
        authorName: String,
        avatarEmoji: String,
        streakDays: Long,
        totalXp: Long,
        trackTitle: String,
        badge: String,
        message: String
    ): Result<Unit> {
        var docPath = "streak_posts"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("streak_posts").document()
            docPath = postRef.path
            val safeMessage = message.trim()
                .ifBlank { "$streakDays günlük M3-Lingo serimi tamamladım! 🔥" }
                .take(280)

            postRef.set(
                mapOf(
                    "authorUid" to uid,
                    "authorName" to authorName.trim().ifBlank { "Kaşif" }.take(60),
                    "authorAvatarEmoji" to avatarEmoji.ifBlank { "🌟" }.take(16),
                    "streakDays" to streakDays.coerceIn(0L, 10000L),
                    "totalXp" to totalXp.coerceIn(0L, 10000000L),
                    "trackTitle" to trackTitle.ifBlank { "M3-Lingo" }.take(80),
                    "trackBadge" to badge.ifBlank { "Öğrenci" }.take(60),
                    "message" to safeMessage,
                    "kudosCount" to 0L,
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleKudos(post: SharedStreakPostDoc, currentlyLiked: Boolean): Result<Unit> {
        var docPath = "streak_posts/${post.id}"
        return try {
            val uid = requireUserId()
            require(post.id.isNotBlank()) { "Gönderi kimliği eksik." }
            val postRef = db.collection("streak_posts").document(post.id)
            val likedRef = db.collection("users").document(uid).collection("liked_posts").document(post.id)
            docPath = postRef.path

            val batch = db.batch()
            if (currentlyLiked) {
                batch.delete(likedRef)
                if (post.kudosCount > 0L) {
                    batch.update(
                        postRef,
                        mapOf(
                            "kudosCount" to FieldValue.increment(-1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            } else {
                batch.set(
                    likedRef,
                    mapOf(
                        "userId" to uid,
                        "postId" to post.id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "kudosCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeClassroomByCode(classCode: String): Flow<ClassroomDoc?> = flow {
        val safeCode = sanitizeClassCode(classCode)
        if (safeCode.length < 4) {
            emit(null)
            return@flow
        }
        val path = "classrooms/$safeCode"
        emitAll(
            db.collection("classrooms").document(safeCode)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(ClassroomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser != null) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    fun observeTeacherClassroom(teacherUid: String): Flow<ClassroomDoc?> = flow {
        if (teacherUid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "classrooms"
        emitAll(
            db.collection(path)
                .whereEqualTo("teacherUid", teacherUid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ClassroomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == teacherUid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    emit(null)
                }
        )
    }

    fun observeClassroomStudents(classCode: String): Flow<List<ClassroomStudentDoc>> = flow {
        val safeCode = sanitizeClassCode(classCode)
        if (safeCode.length < 4) {
            emit(emptyList())
            return@flow
        }
        val path = "classrooms/$safeCode/students"
        emitAll(
            db.collection("classrooms").document(safeCode).collection("students")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ClassroomStudentDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalXp }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(emptyList())
                }
        )
    }

    suspend fun updateAccountRole(learnerRole: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            db.collection("users").document(uid).update(
                mapOf(
                    "learnerRole" to learnerRole.trim().ifBlank { "Öğrenci" }.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateTeacherClassroom(
        className: String,
        announcement: String,
        dailyTargetXp: Int
    ): Result<String> {
        var docPath = "classrooms/unknown"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val profile = userSnap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: throw IllegalStateException("Öğretmen profili bulunamadı.")

            val existingTeacherSnap = db.collection("classrooms")
                .whereEqualTo("teacherUid", uid)
                .get()
                .await()
            val existingClassDoc = existingTeacherSnap.documents.firstOrNull()
            val classCode = existingClassDoc?.id ?: generateClassCode()

            docPath = "classrooms/$classCode"
            val safeClassName = className.trim().ifBlank { "${profile.gradeLevel.ifBlank { "5. Sınıf" }} Sınıfım" }.take(80)
            val safeAnnouncement = announcement.trim().take(280)
            val safeGoal = dailyTargetXp.toLong().coerceIn(10L, 500L)
            val safeTeacherName = profile.name.trim().ifBlank { "Öğretmen" }.take(60)
            val safeGrade = profile.gradeLevel.trim().ifBlank { "5. Sınıf" }.take(30)
            val safePrimary = sanitizeId(profile.activeTrackId.ifBlank { "english" })
            val safeSecondary = if (profile.cydProgram && profile.secondaryTrackId.isNotBlank()) {
                sanitizeId(profile.secondaryTrackId)
            } else {
                ""
            }

            if (existingClassDoc != null && existingClassDoc.exists()) {
                db.collection("classrooms").document(classCode).update(
                    mapOf(
                        "teacherName" to safeTeacherName,
                        "className" to safeClassName,
                        "gradeLevel" to safeGrade,
                        "cydProgram" to profile.cydProgram,
                        "primaryTrackId" to safePrimary,
                        "secondaryTrackId" to safeSecondary,
                        "dailyTargetXp" to safeGoal,
                        "announcement" to safeAnnouncement,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                db.collection("classrooms").document(classCode).set(
                    mapOf(
                        "classCode" to classCode,
                        "teacherUid" to uid,
                        "teacherName" to safeTeacherName,
                        "className" to safeClassName,
                        "gradeLevel" to safeGrade,
                        "cydProgram" to profile.cydProgram,
                        "primaryTrackId" to safePrimary,
                        "secondaryTrackId" to safeSecondary,
                        "dailyTargetXp" to safeGoal,
                        "announcement" to safeAnnouncement,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            userRef.update(
                mapOf(
                    "classroomCode" to classCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(classCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinClassroomByCode(rawCode: String, totalCompletedLessons: Int): Result<ClassroomDoc> {
        val code = sanitizeClassCode(rawCode)
        if (code.length < 4) {
            return Result.failure(IllegalArgumentException("Geçerli bir sınıf kodu girin (en az 4 karakter)."))
        }
        var docPath = "classrooms/$code"
        return try {
            val uid = requireUserId()
            val classRef = db.collection("classrooms").document(code)
            val classSnap = classRef.get().await()
            val classroom = classSnap.toObject(ClassroomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("'$code' kodlu bir sınıf bulunamadı."))

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.get().await()
            val profile = userSnap.toObject(UserProfileDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Profil bulunamadı."))

            docPath = "classrooms/$code/students/$uid"
            val studentRef = classRef.collection("students").document(uid)
            val existingStudent = studentRef.get().await()
            if (existingStudent.exists()) {
                studentRef.update(
                    mapOf(
                        "studentName" to profile.name.trim().ifBlank { "Öğrenci" }.take(60),
                        "totalXp" to profile.totalXp.coerceIn(0L, 10000000L),
                        "todayXp" to profile.todayXp.coerceIn(0L, 100000L),
                        "streakDays" to profile.streakDays.coerceIn(0L, 10000L),
                        "activeTrackId" to sanitizeId(profile.activeTrackId.ifBlank { "english" }),
                        "completedLessonsCount" to totalCompletedLessons.toLong().coerceAtLeast(0L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                studentRef.set(
                    mapOf(
                        "studentUid" to uid,
                        "studentName" to profile.name.trim().ifBlank { "Öğrenci" }.take(60),
                        "totalXp" to profile.totalXp.coerceIn(0L, 10000000L),
                        "todayXp" to profile.todayXp.coerceIn(0L, 100000L),
                        "streakDays" to profile.streakDays.coerceIn(0L, 10000L),
                        "activeTrackId" to sanitizeId(profile.activeTrackId.ifBlank { "english" }),
                        "completedLessonsCount" to totalCompletedLessons.toLong().coerceAtLeast(0L),
                        "joinedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            userRef.update(
                mapOf(
                    "classroomCode" to code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(classroom)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun leaveClassroom(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val code = snap.getString("classroomCode").orEmpty()
            if (code.isNotBlank()) {
                runCatching {
                    db.collection("classrooms").document(sanitizeClassCode(code))
                        .collection("students").document(uid)
                        .delete()
                        .await()
                }
            }
            userRef.update(
                mapOf(
                    "classroomCode" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun generateClassCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val suffix = (1..4).map { alphabet.random() }.joinToString("")
        return "M3$suffix"
    }

    private fun sanitizeClassCode(raw: String): String =
        raw.trim().uppercase().replace(Regex("[^A-Z0-9_\\-]"), "").take(24)

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80).ifBlank { "track" }

    private fun safeMascotShape(raw: String): String =
        if (raw in VALID_MASCOT_SHAPES) raw else "COOKIE"

    private fun safeMascotColor(raw: String): String =
        if (raw in VALID_MASCOT_COLORS) raw else "EMERALD"

    companion object {
        private val VALID_MASCOT_SHAPES = setOf(
            "COOKIE", "CLOVER", "SQUIRCLE", "STARBURST", "PILL",
            "FLOWER", "SUN", "DIAMOND", "HEXAGON", "CLOUD", "HEART", "DROPLET"
        )
        private val VALID_MASCOT_COLORS = setOf(
            "EMERALD", "COBALT", "TANGERINE", "BERRY", "AMETHYST", "SUNSHINE", "TEAL",
            "CORAL", "SKY", "LIME", "CHERRY", "ROSE_GOLD", "OCEAN", "MANGO", "MATCHA", "MIDNIGHT"
        )
    }
}
