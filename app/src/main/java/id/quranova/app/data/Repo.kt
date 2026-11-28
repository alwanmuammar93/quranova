package id.quranova.app.data

import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// DTO = cermin kolom tabel Supabase.

@Serializable
data class UserDto(
    val id: Long,
    @SerialName("auth_user_id") val authUserId: String? = null,
    @SerialName("nim_nip") val nimNip: String? = null,
    @SerialName("full_name") val fullName: String,
    val email: String,
    @SerialName("phone_number") val phone: String? = null,
    val role: String,
    val gender: String? = null,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class ClassDto(
    val id: Long,
    @SerialName("class_code") val code: String,
    @SerialName("class_name") val name: String,
    @SerialName("department_name") val department: String? = null,
    @SerialName("academic_year") val year: String,
    @SerialName("dosen_id") val dosenId: Long,
)

@Serializable
data class GroupDto(
    val id: Long,
    @SerialName("class_id") val classId: Long? = null,
    val gender: String,
    @SerialName("group_name") val name: String,
    @SerialName("is_combined_group") val combined: Boolean = false,
    @SerialName("pj_user_id") val pjId: Long? = null,
    @SerialName("active_mentor_id") val mentorId: Long? = null,
    @SerialName("target_meetings") val target: Int = 16,
)

@Serializable
data class MaterialDto(
    val id: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("mentor_id") val mentorId: Long,
    @SerialName("meeting_number") val meeting: Int,
    val title: String,
    @SerialName("content_text") val content: String? = null,
    @SerialName("file_storage_url") val fileUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class AssignmentDto(
    val id: Long,
    @SerialName("material_id") val materialId: Long? = null,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("mentor_id") val mentorId: Long,
    val title: String,
    val instructions: String,
    @SerialName("submission_type") val submissionType: String = "BOTH",
    @SerialName("due_date") val dueDate: String,
)

@Serializable
data class SubmissionDto(
    val id: Long,
    @SerialName("assignment_id") val assignmentId: Long,
    @SerialName("student_id") val studentId: Long,
    @SerialName("version_no") val version: Int = 1,
    @SerialName("is_latest") val isLatest: Boolean = true,
    @SerialName("summary_text") val summary: String? = null,
    @SerialName("file_storage_url") val fileUrl: String? = null,
    @SerialName("submitted_at") val submittedAt: String? = null,
    val score: Double? = null,
    @SerialName("mentor_feedback") val feedback: String? = null,
)

@Serializable
data class MemorizationDto(
    val id: Long,
    @SerialName("student_id") val studentId: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("surah_id") val surahId: Int,
    @SerialName("is_passed") val isPassed: Boolean = false,
    val status: String,
    @SerialName("mentor_score") val score: Double? = null,
    @SerialName("mentor_notes") val notes: String? = null,
    @SerialName("video_storage_path") val videoPath: String? = null,
    @SerialName("video_storage_url") val videoUrl: String? = null,
    @SerialName("submitted_at") val submittedAt: String? = null,
)

@Serializable
data class AvailabilityDto(
    val id: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("day_of_week") val day: Int,
    @SerialName("start_time") val start: String,
    @SerialName("end_time") val end: String,
)

@Serializable
data class SurahRef(
    val id: Int,
    @SerialName("surah_number") val number: Int,
)

@Serializable
data class SessionDto(
    val id: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("meeting_number") val meeting: Int,
    @SerialName("session_date") val date: String,
    val topic: String,
)

@Serializable
data class AttendanceRecordDto(
    val id: Long,
    @SerialName("session_id") val sessionId: Long,
    @SerialName("student_id") val studentId: Long,
    val status: String,
    val notes: String? = null,
)

@Serializable
data class SlotDto(
    val id: Long,
    @SerialName("mentor_id") val mentorId: Long,
    @SerialName("slot_number") val number: Int,
    val gender: String,
    @SerialName("schedule_date") val date: String,
    @SerialName("start_time") val start: String,
    @SerialName("end_time") val end: String,
    @SerialName("is_subuh_session") val subuh: Boolean = false,
    val status: String,
)

@Serializable
data class BookingDto(
    val id: Long,
    @SerialName("slot_id") val slotId: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("booked_by_pj_id") val pjId: Long,
    @SerialName("booking_status") val status: String,
    @SerialName("booked_at_server") val bookedAt: String? = null,
    @SerialName("cancel_reason") val cancelReason: String? = null,
)

@Serializable
data class QuestionDto(
    val id: Long,
    @SerialName("topic_category") val topic: String,
    @SerialName("question_text") val question: String,
    @SerialName("correct_option") val correct: String,
    @SerialName("is_active") val active: Boolean = true,
)

@Serializable
data class WhitelistDto(
    val nim: String,
    @SerialName("student_name") val name: String,
    @SerialName("class_id") val classId: Long,
    @SerialName("assigned_group_id") val groupId: Long? = null,
    val gender: String,
    @SerialName("is_pj_designated") val isPj: Boolean = false,
    @SerialName("is_registered") val isRegistered: Boolean = false,
    @SerialName("registered_user_id") val registeredUserId: Long? = null,
)

@Serializable
data class SurahDto(
    val id: Int,
    @SerialName("surah_number") val number: Int,
    @SerialName("surah_name_latin") val latin: String,
    @SerialName("surah_name_arabic") val arabic: String,
    @SerialName("total_ayah") val ayah: Int,
)

object Repo {
    private fun db() = Cloud.client

    suspend fun users(): List<UserDto> =
        db().from("users").select().decodeList<UserDto>()

    suspend fun classes(): List<ClassDto> =
        db().from("classes").select().decodeList<ClassDto>()

    suspend fun groups(): List<GroupDto> =
        db().from("class_groups").select().decodeList<GroupDto>()

    suspend fun materials(groupIds: List<Long>): List<MaterialDto> {
        if (groupIds.isEmpty()) return emptyList()
        return db().from("learning_materials").select {
            filter { isIn("class_group_id", groupIds) }
        }.decodeList<MaterialDto>()
    }

    suspend fun assignments(groupIds: List<Long>): List<AssignmentDto> {
        if (groupIds.isEmpty()) return emptyList()
        return db().from("assignments").select {
            filter { isIn("class_group_id", groupIds) }
        }.decodeList<AssignmentDto>()
    }

    suspend fun submissions(assignmentIds: List<Long>): List<SubmissionDto> {
        if (assignmentIds.isEmpty()) return emptyList()
        return db().from("assignment_submissions").select {
            filter { isIn("assignment_id", assignmentIds) }
        }.decodeList<SubmissionDto>()
    }

    suspend fun memorizations(groupIds: List<Long>): List<MemorizationDto> {
        if (groupIds.isEmpty()) return emptyList()
        return db().from("memorization_checklists").select {
            filter { isIn("class_group_id", groupIds) }
        }.decodeList<MemorizationDto>()
    }

    suspend fun sessions(groupIds: List<Long>): List<SessionDto> {
        if (groupIds.isEmpty()) return emptyList()
        return db().from("attendance_sessions").select {
            filter { isIn("class_group_id", groupIds) }
        }.decodeList<SessionDto>()
    }

    suspend fun attendanceRecords(sessionIds: List<Long>): List<AttendanceRecordDto> {
        if (sessionIds.isEmpty()) return emptyList()
        return db().from("attendance_records").select {
            filter { isIn("session_id", sessionIds) }
        }.decodeList<AttendanceRecordDto>()
    }

    suspend fun slots(): List<SlotDto> =
        db().from("mentor_slots").select().decodeList<SlotDto>()

    suspend fun availability(groupIds: List<Long>): List<AvailabilityDto> {
        if (groupIds.isEmpty()) return emptyList()
        return db().from("class_availability").select {
            filter { isIn("class_group_id", groupIds) }
        }.decodeList<AvailabilityDto>()
    }

    suspend fun bookings(groupIds: List<Long>): List<BookingDto> {
        if (groupIds.isEmpty()) return emptyList()
        return db().from("war_bookings").select {
            filter { isIn("class_group_id", groupIds) }
        }.decodeList<BookingDto>()
    }

    suspend fun questions(): List<QuestionDto> =
        db().from("question_bank").select().decodeList<QuestionDto>()

    suspend fun whitelist(): List<WhitelistDto> =
        db().from("nim_whitelists").select().decodeList<WhitelistDto>()

    suspend fun surahs(): List<SurahDto> =
        db().from("surah_catalog").select().decodeList<SurahDto>()
}
