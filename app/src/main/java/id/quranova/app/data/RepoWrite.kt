package id.quranova.app.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant

@Serializable
private data class MaterialInsert(
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("mentor_id") val mentorId: Long,
    @SerialName("meeting_number") val meeting: Int,
    val title: String,
    @SerialName("content_text") val content: String?,
    @SerialName("file_storage_url") val fileUrl: String?,
)

@Serializable
private data class SubmissionInsert(
    @SerialName("assignment_id") val assignmentId: Long,
    @SerialName("student_id") val studentId: Long,
    @SerialName("version_no") val version: Int,
    @SerialName("is_latest") val isLatest: Boolean = true,
    @SerialName("summary_text") val summary: String?,
    @SerialName("file_storage_url") val fileUrl: String? = null,
)

@Serializable
private data class AttendanceUpsert(
    @SerialName("session_id") val sessionId: Long,
    @SerialName("student_id") val studentId: Long,
    val status: String,
    val notes: String? = null,
)

@Serializable
private data class MemorizationUpsert(
    @SerialName("student_id") val studentId: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("surah_id") val surahId: Int,
    @SerialName("is_passed") val isPassed: Boolean,
    val status: String,
    @SerialName("mentor_score") val score: Double? = null,
    @SerialName("mentor_notes") val notes: String? = null,
    @SerialName("verified_by_mentor_id") val mentorId: Long? = null,
)

@Serializable
private data class HafalanVideoUpsert(
    @SerialName("student_id") val studentId: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("surah_id") val surahId: Int,
    val status: String = "MENUNGGU_REVIEW",
    @SerialName("video_storage_path") val videoPath: String,
    @SerialName("video_storage_url") val videoUrl: String,
    @SerialName("submitted_at") val submittedAt: String,
)

@Serializable
private data class BookingInsert(
    @SerialName("slot_id") val slotId: Long,
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("booked_by_pj_id") val pjId: Long,
    @SerialName("booking_status") val status: String = "ACTIVE",
)

@Serializable
private data class SlotInsert(
    @SerialName("mentor_id") val mentorId: Long,
    @SerialName("slot_number") val slotNumber: Int,
    val gender: String,
    @SerialName("schedule_date") val date: String,
    @SerialName("start_time") val start: String,
    @SerialName("end_time") val end: String,
    @SerialName("is_subuh_session") val subuh: Boolean,
    val status: String = "AVAILABLE",
)

@Serializable
private data class AvailabilityInsert(
    @SerialName("class_group_id") val groupId: Long,
    @SerialName("day_of_week") val day: Int,
    @SerialName("start_time") val start: String,
    @SerialName("end_time") val end: String,
)

private fun safeName(fileName: String): String =
    fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").take(60)

private fun nowIso(): String = Instant.now().toString()

object RepoWrite {
    private fun db() = Cloud.client

    suspend fun uploadMaterial(
        groupId: Long,
        mentorId: Long,
        meeting: Int,
        title: String,
        content: String,
        bytes: ByteArray,
        fileName: String,
        mime: String,
    ): Result<Unit> = runCatching {
        val bucket = db().storage.from("materials")
        val path = "g$groupId/m$meeting-${System.currentTimeMillis()}-${safeName(fileName)}"
        bucket.upload(path, bytes) {
            upsert = true
            contentType = mime.let { io.ktor.http.ContentType.parse(it) }
        }
        val url = bucket.publicUrl(path)
        db().from("learning_materials").insert(
            MaterialInsert(
                groupId = groupId,
                mentorId = mentorId,
                meeting = meeting,
                title = title.ifBlank { fileName },
                content = content.ifBlank { null },
                fileUrl = url,
            ),
        )
    }

    suspend fun uploadAssignmentFile(
        assignmentId: Long,
        studentId: Long,
        bytes: ByteArray,
        fileName: String,
        mime: String,
    ): Result<String> = runCatching {
        val bucket = db().storage.from("submissions")
        val path = "a$assignmentId/u$studentId-${System.currentTimeMillis()}-${safeName(fileName)}"
        bucket.upload(path, bytes) {
            upsert = true
            contentType = mime.let { io.ktor.http.ContentType.parse(it) }
        }
        bucket.publicUrl(path)
    }

    suspend fun submitAssignment(
        assignmentId: Long,
        studentId: Long,
        summary: String,
        fileUrl: String? = null,
    ): Result<Unit> = runCatching {
        val existing = db().from("assignment_submissions").select {
            filter {
                eq("assignment_id", assignmentId)
                eq("student_id", studentId)
            }
        }.decodeList<SubmissionDto>()
        val version = (existing.maxOfOrNull { it.version } ?: 0) + 1
        db().from("assignment_submissions").update({ set("is_latest", false) }) {
            filter {
                eq("assignment_id", assignmentId)
                eq("student_id", studentId)
            }
        }
        db().from("assignment_submissions").insert(
            SubmissionInsert(
                assignmentId = assignmentId,
                studentId = studentId,
                version = version,
                summary = summary.ifBlank { null },
                fileUrl = fileUrl,
            ),
        )
    }

    suspend fun gradeSubmission(
        submissionId: Long,
        score: Double,
        feedback: String?,
        mentorId: Long,
    ): Result<Unit> = runCatching {
        db().from("assignment_submissions").update({
            set("score", score)
            set("mentor_feedback", feedback)
            set("graded_by_mentor_id", mentorId)
            set("graded_at", nowIso())
        }) {
            filter { eq("id", submissionId) }
        }
    }

    suspend fun saveAttendance(
        sessionId: Long,
        studentId: Long,
        status: String,
        notes: String?,
    ): Result<Unit> = runCatching {
        db().from("attendance_records").upsert(
            AttendanceUpsert(sessionId, studentId, status, notes),
        ) { onConflict = "session_id,student_id" }
    }

    suspend fun saveMemorization(
        studentId: Long,
        groupId: Long,
        surahId: Int,
        status: String,
        score: Double?,
        notes: String?,
        mentorId: Long?,
    ): Result<Unit> = runCatching {
        db().from("memorization_checklists").upsert(
            MemorizationUpsert(
                studentId = studentId,
                groupId = groupId,
                surahId = surahId,
                isPassed = status == "LULUS",
                status = status,
                score = score,
                notes = notes,
                mentorId = mentorId,
            ),
        ) { onConflict = "student_id,surah_id" }
    }

    suspend fun uploadHafalanVideo(
        studentId: Long,
        groupId: Long,
        surahCatalogId: Int,
        bytes: ByteArray,
        fileName: String,
        mime: String,
    ): Result<Unit> = runCatching {
        val bucket = db().storage.from("hafalan")
        val path = "u$studentId/s$surahCatalogId-${System.currentTimeMillis()}-${safeName(fileName)}"
        bucket.upload(path, bytes) {
            upsert = true
            contentType = mime.let { io.ktor.http.ContentType.parse(it) }
        }
        val url = bucket.publicUrl(path)
        db().from("memorization_checklists").upsert(
            HafalanVideoUpsert(
                studentId = studentId,
                groupId = groupId,
                surahId = surahCatalogId,
                videoPath = path,
                videoUrl = url,
                submittedAt = nowIso(),
            ),
        ) { onConflict = "student_id,surah_id" }
    }

    suspend fun reviewSetoran(
        memId: Long,
        approve: Boolean,
        score: Double,
        notes: String?,
        mentorId: Long,
    ): Result<Unit> = runCatching {
        db().from("memorization_checklists").update({
            set("status", if (approve) "LULUS" else "PERLU_PERBAIKAN")
            set("is_passed", approve)
            set("mentor_score", score)
            set("mentor_notes", notes)
            set("verified_by_mentor_id", mentorId)
            set("verified_at", nowIso())
            set("reviewed_at", nowIso())
            set("video_storage_path", null as String?)
            set("video_storage_url", null as String?)
        }) {
            filter { eq("id", memId) }
        }
    }

    suspend fun deleteHafalanVideo(path: String): Result<Unit> = runCatching {
        db().storage.from("hafalan").delete(path)
    }

    suspend fun bookSlot(slotId: Long, groupId: Long, pjId: Long): Result<Unit> = runCatching {
        db().from("war_bookings").insert(
            BookingInsert(slotId = slotId, groupId = groupId, pjId = pjId),
        )
    }

    suspend fun cancelBooking(bookingId: Long, reason: String?): Result<Unit> = runCatching {
        db().from("war_bookings").update({
            set("booking_status", "CANCELLED")
            set("cancelled_at", nowIso())
            set("cancel_reason", reason)
        }) {
            filter { eq("id", bookingId) }
        }
    }

    suspend fun addSlot(
        mentorId: Long,
        slotNumber: Int,
        gender: String,
        isoDate: String,
        start: String,
        end: String,
        subuh: Boolean,
    ): Result<Unit> = runCatching {
        db().from("mentor_slots").insert(
            SlotInsert(
                mentorId = mentorId,
                slotNumber = slotNumber,
                gender = gender,
                date = isoDate,
                start = start,
                end = end,
                subuh = subuh,
            ),
        )
    }

    suspend fun deleteSlot(slotId: Long): Result<Unit> = runCatching {
        db().from("mentor_slots").delete { filter { eq("id", slotId) } }
    }

    suspend fun setSlotStatus(slotId: Long, status: String): Result<Unit> = runCatching {
        db().from("mentor_slots").update({ set("status", status) }) {
            filter { eq("id", slotId) }
        }
    }

    suspend fun addAvailability(
        groupId: Long,
        day: Int,
        start: String,
        end: String,
    ): Result<Unit> = runCatching {
        db().from("class_availability").insert(
            AvailabilityInsert(groupId = groupId, day = day, start = start, end = end),
        )
    }

    suspend fun removeAvailability(id: Long): Result<Unit> = runCatching {
        db().from("class_availability").delete { filter { eq("id", id) } }
    }
}
