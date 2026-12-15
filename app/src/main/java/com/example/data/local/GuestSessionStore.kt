package com.example.data.local

import android.content.Context
import com.example.data.model.ClassroomDoc
import com.example.data.model.TrackProgressDoc
import com.example.data.model.UserProfileDoc
import org.json.JSONArray
import org.json.JSONObject

data class GuestSnapshot(
    val profile: UserProfileDoc? = null,
    val tracks: List<TrackProgressDoc> = emptyList(),
    val classroom: ClassroomDoc? = null
)

class GuestSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isGuestModeEnabled(): Boolean = prefs.getBoolean(KEY_IS_GUEST_MODE, false)

    fun setGuestModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_IS_GUEST_MODE, enabled).apply()
    }

    fun loadSnapshot(): GuestSnapshot {
        val profileJson = prefs.getString(KEY_PROFILE_JSON, null)
        val tracksJson = prefs.getString(KEY_TRACKS_JSON, null)
        val classroomJson = prefs.getString(KEY_CLASSROOM_JSON, null)
        val profile = profileJson?.let(::decodeProfile)
        val tracks = tracksJson?.let(::decodeTracks) ?: emptyList()
        val classroom = classroomJson?.let(::decodeClassroom)
        return GuestSnapshot(profile = profile, tracks = tracks, classroom = classroom)
    }

    fun saveSnapshot(snapshot: GuestSnapshot) {
        prefs.edit().apply {
            if (snapshot.profile != null) {
                putString(KEY_PROFILE_JSON, encodeProfile(snapshot.profile).toString())
            } else {
                remove(KEY_PROFILE_JSON)
            }
            putString(KEY_TRACKS_JSON, encodeTracks(snapshot.tracks).toString())
            if (snapshot.classroom != null) {
                putString(KEY_CLASSROOM_JSON, encodeClassroom(snapshot.classroom).toString())
            } else {
                remove(KEY_CLASSROOM_JSON)
            }
            apply()
        }
    }

    fun clearSession() {
        prefs.edit()
            .remove(KEY_IS_GUEST_MODE)
            .remove(KEY_PROFILE_JSON)
            .remove(KEY_TRACKS_JSON)
            .remove(KEY_CLASSROOM_JSON)
            .apply()
    }

    private fun encodeProfile(p: UserProfileDoc): JSONObject = JSONObject().apply {
        put("userId", p.userId)
        put("name", p.name)
        put("learnerRole", p.learnerRole)
        put("nativeLanguageCode", p.nativeLanguageCode)
        put("activeTrackId", p.activeTrackId)
        put("skillLevel", p.skillLevel)
        put("dailyGoalXp", p.dailyGoalXp)
        put("learningMotivation", p.learningMotivation)
        put("streakDays", p.streakDays)
        put("totalXp", p.totalXp)
        put("todayXp", p.todayXp)
        put("hearts", p.hearts)
        put("gems", p.gems)
        put("lastActiveDayEpoch", p.lastActiveDayEpoch)
        put("onboardingCompleted", p.onboardingCompleted)
        put("mascotShape", p.mascotShape)
        put("mascotColor", p.mascotColor)
        put("gradeLevel", p.gradeLevel)
        put("cydProgram", p.cydProgram)
        put("secondaryTrackId", p.secondaryTrackId)
        put("classroomCode", p.classroomCode)
    }

    private fun decodeProfile(raw: String): UserProfileDoc? = try {
        val obj = JSONObject(raw)
        UserProfileDoc(
            userId = obj.optString("userId", GUEST_USER_ID),
            name = obj.optString("name", "Misafir"),
            learnerRole = obj.optString("learnerRole", "Kaşif"),
            nativeLanguageCode = obj.optString("nativeLanguageCode", "tr"),
            activeTrackId = obj.optString("activeTrackId", "english"),
            skillLevel = obj.optString("skillLevel", "Başlangıç"),
            dailyGoalXp = obj.optLong("dailyGoalXp", 50L),
            learningMotivation = obj.optString("learningMotivation", "Kişisel Gelişim"),
            streakDays = obj.optLong("streakDays", 1L),
            totalXp = obj.optLong("totalXp", 0L),
            todayXp = obj.optLong("todayXp", 0L),
            hearts = obj.optLong("hearts", 5L),
            gems = obj.optLong("gems", 120L),
            lastActiveDayEpoch = obj.optLong("lastActiveDayEpoch", 0L),
            onboardingCompleted = obj.optBoolean("onboardingCompleted", false),
            mascotShape = obj.optString("mascotShape", "COOKIE"),
            mascotColor = obj.optString("mascotColor", "EMERALD"),
            gradeLevel = obj.optString("gradeLevel", "5. Sınıf"),
            cydProgram = obj.optBoolean("cydProgram", false),
            secondaryTrackId = obj.optString("secondaryTrackId", ""),
            classroomCode = obj.optString("classroomCode", "")
        )
    } catch (_: Exception) {
        null
    }

    private fun encodeClassroom(c: ClassroomDoc): JSONObject = JSONObject().apply {
        put("classCode", c.classCode)
        put("teacherUid", c.teacherUid)
        put("teacherName", c.teacherName)
        put("className", c.className)
        put("gradeLevel", c.gradeLevel)
        put("cydProgram", c.cydProgram)
        put("primaryTrackId", c.primaryTrackId)
        put("secondaryTrackId", c.secondaryTrackId)
        put("dailyTargetXp", c.dailyTargetXp)
        put("announcement", c.announcement)
    }

    private fun decodeClassroom(raw: String): ClassroomDoc? = try {
        val obj = JSONObject(raw)
        val code = obj.optString("classCode", "")
        if (code.isBlank()) null else ClassroomDoc(
            id = code,
            classCode = code,
            teacherUid = obj.optString("teacherUid", GUEST_USER_ID),
            teacherName = obj.optString("teacherName", "Öğretmen"),
            className = obj.optString("className", "M3-Lingo Sınıfı"),
            gradeLevel = obj.optString("gradeLevel", "5. Sınıf"),
            cydProgram = obj.optBoolean("cydProgram", false),
            primaryTrackId = obj.optString("primaryTrackId", "english"),
            secondaryTrackId = obj.optString("secondaryTrackId", ""),
            dailyTargetXp = obj.optLong("dailyTargetXp", 50L),
            announcement = obj.optString("announcement", "")
        )
    } catch (_: Exception) {
        null
    }

    private fun encodeTracks(tracks: List<TrackProgressDoc>): JSONArray = JSONArray().apply {
        tracks.forEach { t ->
            put(
                JSONObject().apply {
                    put("userId", t.userId)
                    put("trackId", t.trackId)
                    put("trackTitle", t.trackTitle)
                    put("trackEmoji", t.trackEmoji)
                    put("category", t.category)
                    put("completedLessonIds", JSONArray(t.completedLessonIds))
                    put("xpEarned", t.xpEarned)
                    put("customLanguage", t.customLanguage)
                    put("lastStudiedAt", t.lastStudiedAt)
                }
            )
        }
    }

    private fun decodeTracks(raw: String): List<TrackProgressDoc> = try {
        val array = JSONArray(raw)
        buildList {
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val lessonsArray = obj.optJSONArray("completedLessonIds") ?: JSONArray()
                val lessons = buildList {
                    for (j in 0 until lessonsArray.length()) {
                        val id = lessonsArray.optString(j)
                        if (id.isNotBlank()) add(id)
                    }
                }
                add(
                    TrackProgressDoc(
                        userId = obj.optString("userId", GUEST_USER_ID),
                        trackId = obj.optString("trackId", ""),
                        trackTitle = obj.optString("trackTitle", ""),
                        trackEmoji = obj.optString("trackEmoji", "🌐"),
                        category = obj.optString("category", "LANGUAGE"),
                        completedLessonIds = lessons,
                        xpEarned = obj.optLong("xpEarned", 0L),
                        customLanguage = obj.optBoolean("customLanguage", false),
                        lastStudiedAt = obj.optLong("lastStudiedAt", 0L)
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }

    companion object {
        const val GUEST_USER_ID = "local_guest"
        private const val PREFS_NAME = "m3lingo_guest_prefs"
        private const val KEY_IS_GUEST_MODE = "is_guest_mode"
        private const val KEY_PROFILE_JSON = "guest_profile_json"
        private const val KEY_TRACKS_JSON = "guest_tracks_json"
        private const val KEY_CLASSROOM_JSON = "guest_classroom_json"
    }
}
