package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    val userId: String = "",
    val name: String = "",
    val learnerRole: String = "Kaşif",
    val nativeLanguageCode: String = "tr",
    val activeTrackId: String = "english",
    val skillLevel: String = "Başlangıç",
    val dailyGoalXp: Long = 50L,
    val learningMotivation: String = "Kişisel Gelişim",
    val streakDays: Long = 1L,
    val totalXp: Long = 0L,
    val todayXp: Long = 0L,
    val hearts: Long = 5L,
    val gems: Long = 120L,
    val lastActiveDayEpoch: Long = 0L,
    val onboardingCompleted: Boolean = false,
    val mascotShape: String = "COOKIE",
    val mascotColor: String = "EMERALD",
    val gradeLevel: String = "5. Sınıf",
    val cydProgram: Boolean = false,
    val secondaryTrackId: String = "",
    val classroomCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TrackProgressDoc(
    val userId: String = "",
    val trackId: String = "",
    val trackTitle: String = "",
    val trackEmoji: String = "🌐",
    val category: String = "LANGUAGE",
    val completedLessonIds: List<String> = emptyList(),
    val xpEarned: Long = 0L,
    val customLanguage: Boolean = false,
    val lastStudiedAt: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SharedStreakPostDoc(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorAvatarEmoji: String = "🌟",
    val streakDays: Long = 1L,
    val totalXp: Long = 0L,
    val trackTitle: String = "",
    val trackBadge: String = "",
    val message: String = "",
    val kudosCount: Long = 0L,
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LikedPostDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val postId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassroomDoc(
    @DocumentId val id: String = "",
    val classCode: String = "",
    val teacherUid: String = "",
    val teacherName: String = "",
    val className: String = "",
    val gradeLevel: String = "5. Sınıf",
    val cydProgram: Boolean = false,
    val primaryTrackId: String = "english",
    val secondaryTrackId: String = "",
    val dailyTargetXp: Long = 50L,
    val announcement: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassroomStudentDoc(
    @DocumentId val id: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val totalXp: Long = 0L,
    val todayXp: Long = 0L,
    val streakDays: Long = 1L,
    val activeTrackId: String = "english",
    val completedLessonsCount: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
