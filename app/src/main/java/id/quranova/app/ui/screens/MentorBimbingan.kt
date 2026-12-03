package id.quranova.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.quranova.app.data.AttendanceSession
import id.quranova.app.data.Live
import id.quranova.app.data.Progress
import id.quranova.app.data.RepoWrite
import id.quranova.app.data.Sample
import id.quranova.app.data.Sync
import id.quranova.app.data.Weights
import id.quranova.app.data.letterFor
import id.quranova.app.ui.components.AttendanceKind
import id.quranova.app.ui.components.AttendanceStrip
import id.quranova.app.ui.components.DividerLine
import id.quranova.app.ui.components.FilterChips
import id.quranova.app.ui.components.PageHead
import id.quranova.app.ui.components.PrimaryButton
import id.quranova.app.ui.components.QCard
import id.quranova.app.ui.components.QSearchField
import id.quranova.app.ui.components.ScoreBarRow
import id.quranova.app.ui.components.SecondaryButton
import id.quranova.app.ui.components.SectionHead
import id.quranova.app.ui.components.StatusPill
import id.quranova.app.ui.components.Tone
import id.quranova.app.ui.components.fmt1
import id.quranova.app.ui.components.fmtScore
import id.quranova.app.ui.theme.Geist
import id.quranova.app.ui.theme.GeistMono
import id.quranova.app.ui.theme.Q
import kotlinx.coroutines.launch

@Composable
fun MentorBimbinganScreen(
    groupName: String,
    onOpenPresensi: () -> Unit,
    onOpenHafalan: () -> Unit,
    onOpenJadwal: () -> Unit,
) {
    val w = Weights()
    val list = Sample.akhwatProgress
    val mentorName = if (groupName.startsWith("Akhwat")) Sample.mentorAkhwat.name else Sample.mentorIkhwan.name
    val mySlotCount = Sample.slots.count { it.mentor == mentorName }
    val avgScore = list.map { it.recommended(w) }.average()
    val avgHadir = list.map { it.attendancePct }.average()
    val tugasDone = list.sumOf { it.tugasDone }
    val tugasTotal = list.size * 4
    var openStudent by remember { mutableStateOf<Progress?>(null) }
    var query by remember { mutableStateOf("") }
    val mentorScores = remember { mutableStateMapOf<String, Double>() }
    val lagging = list.minBy { it.recommended(w) }

    PageHead("List Pementoring", "$groupName · ${list.size} mahasiswa · ${Sample.classInfo.meetingsTotal} pertemuan")
    Text(
        "${lagging.student.name} tertinggal: ${lagging.hadir} dari ${lagging.meetingsHeld} hadir, " +
            "${lagging.surahPassed} surah lulus, nilai rekomendasi ${fmt1(lagging.recommended(w))}.",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp),
    )

    Spacer(Modifier.height(14.dp))
    PrimaryButton("Catat presensi pertemuan 7", onClick = onOpenPresensi)
    Spacer(Modifier.height(10.dp))
    QCard(onClick = onOpenJadwal) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Atur jadwal bimbingan", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(2.dp))
                Text(
                    "$mySlotCount dari 3 slot dipublikasikan untuk War Booking PJ",
                    fontSize = 11.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text("Buka", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
        }
    }

    Spacer(Modifier.height(14.dp))
    QCard(padding = 0) {
        Row(Modifier.fillMaxWidth()) {
            MiniStat("Hadir", "${fmtScore(avgHadir)}%", Modifier.weight(1f))
            Box(Modifier.width(1.dp).height(52.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant))
            MiniStat("Tugas", "$tugasDone/$tugasTotal", Modifier.weight(1f))
            Box(Modifier.width(1.dp).height(52.dp).background(androidx.compose.material3.MaterialTheme.colorScheme.outlineVariant))
            MiniStat("Rata-rata", fmt1(avgScore), Modifier.weight(1f))
        }
    }

    SectionHead("Mahasiswa bimbingan", action = "Setoran", onAction = onOpenHafalan)
    QSearchField(query, { query = it }, placeholder = "Cari nama atau NIM")
    Spacer(Modifier.height(8.dp))
    QCard(padding = 0) {
        Column {
            val rows = list
                .sortedByDescending { it.recommended(w) }
                .filter {
                    query.isBlank() ||
                        it.student.name.contains(query.trim(), ignoreCase = true) ||
                        it.student.nim.contains(query.trim())
                }
            rows.forEachIndexed { index, p ->
                if (index > 0) Box(Modifier.padding(horizontal = 16.dp)) { DividerLine() }
                val mentorValue = mentorScores[p.student.id] ?: p.mentorScore
                val score = ProgressScore(p, w, mentorValue)
                val letter = letterFor(score, p.surahPassed, mentorValue)
                val capped = score >= 85 && letter != "A"
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { openStudent = p }
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(p.student.name, fontSize = 14.sp, lineHeight = 19.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "${p.hadir}/${p.meetingsHeld} hadir · ${p.tugasDone}/4 tugas · ${p.surahPassed}/25 surah",
                            fontSize = 11.sp,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(fmt1(score), fontFamily = GeistMono, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                        Spacer(Modifier.height(2.dp))
                        if (capped) {
                            StatusPill("A terkunci", Tone.WARNING)
                        } else {
                            Text(letter, fontSize = 11.sp, color = if (score < 60) androidx.compose.material3.MaterialTheme.colorScheme.error else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            if (rows.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Tidak ada mahasiswa yang cocok dengan pencarian.", fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(
        "Progres diagregasi otomatis dari presensi, tugas, kuis, dan hafalan. Nilai mentoring diisi manual di tiap mahasiswa.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    )

    openStudent?.let { p ->
        MentorStudentSheet(
            p = p,
            w = w,
            savedScore = mentorScores[p.student.id],
            onClose = { openStudent = null },
            onSave = { value ->
                mentorScores[p.student.id] = value
                openStudent = null
            },
        )
    }
}

private fun ProgressScore(p: Progress, w: Weights, mentor: Double): Double =
    p.attendancePct * w.attendance / 100.0 +
        p.avgAssignment * w.assignment / 100.0 +
        p.avgQuiz * w.quiz / 100.0 +
        p.hafalanPct * w.memorization / 100.0 +
        mentor * w.mentor / 100.0

@Composable
fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(vertical = 12.dp, horizontal = 14.dp)) {
        Text(label, fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Text(value, fontFamily = GeistMono, fontSize = 18.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun MentorStudentSheet(
    p: Progress,
    w: Weights,
    savedScore: Double?,
    onClose: () -> Unit,
    onSave: (Double) -> Unit,
) {
    val options = listOf(70, 75, 80, 85, 90, 95)
    var mentorText by remember { mutableStateOf(fmtScore(savedScore ?: p.mentorScore)) }
    val mentor = mentorText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
    val score = ProgressScore(p, w, mentor)
    val letter = letterFor(score, p.surahPassed, mentor)
    val capped = score >= 85 && letter != "A"

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(Modifier.fillMaxSize(), color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("List Pementoring", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                    }
                }
                Text(p.student.name, fontSize = 22.sp, lineHeight = 28.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(2.dp))
                Text("${p.student.nim} · ${p.student.group}", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(14.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(fmt1(score), fontFamily = GeistMono, fontSize = 40.sp, lineHeight = 44.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                    Text("  $letter", fontSize = 20.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(bottom = 6.dp))
                    Spacer(Modifier.weight(1f))
                    if (capped) StatusPill("Belum layak A", Tone.WARNING)
                }
                Text("Rekomendasi dengan penilaian mentoring ${fmt1(mentor)}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                if (capped) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Angka sudah mencapai batas A, tetapi huruf ditahan: " +
                            (if (p.surahPassed < 20) "hafalan ${p.surahPassed}/20 surah" else "mentoring ${fmt1(mentor)}/60") +
                            ". Lengkapi syarat agar A terbuka.",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = id.quranova.app.ui.theme.LocalExtendedColors.current.statusPending.onContainer,
                    )
                }
                Spacer(Modifier.height(16.dp))

                QCard {
                    ScoreBarRow("Kehadiran", w.attendance, p.attendancePct)
                    ScoreBarRow("Tugas rangkuman", w.assignment, p.avgAssignment)
                    ScoreBarRow("Kuis latihan", w.quiz, p.avgQuiz)
                    ScoreBarRow("Capaian hafalan", w.memorization, p.hafalanPct)
                    ScoreBarRow("Progres mentoring", w.mentor, mentor)
                }

                SectionHead("Kehadiran 7 pertemuan")
                QCard { AttendanceStrip(p.attendance) }

                SectionHead("Nilai Progres Mentoring")
                Text(
                    "Diisi manual oleh Pementor: kedisiplinan, adab, dan keaktifan selama bimbingan.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .width(96.dp)
                            .height(48.dp)
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                            .border(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        BasicTextField(
                            value = mentorText,
                            onValueChange = { input -> mentorText = input.filter { it.isDigit() }.take(3) },
                            singleLine = true,
                            textStyle = TextStyle(fontFamily = GeistMono, fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(androidx.compose.material3.MaterialTheme.colorScheme.primary),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text("dari 100 · wajib di atas C (60)", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { option ->
                        val selected = mentorText.toDoubleOrNull() == option.toDouble()
                        Box(
                            Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(if (selected) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                                .border(1.dp, if (selected) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                                .clickable { mentorText = option.toString() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                option.toString(),
                                fontFamily = GeistMono,
                                fontSize = 12.sp,
                                color = if (selected) androidx.compose.material3.MaterialTheme.colorScheme.onPrimary else androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                PrimaryButton(
                    "Simpan penilaian",
                    onClick = { onSave(mentor) },
                    enabled = mentorText.toDoubleOrNull() != null,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MentorPresensiScreen(groupName: String) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val list = Sample.akhwatProgress
    val extraSessions = remember { mutableStateListOf<AttendanceSession>() }
    val sessions = Sample.attendanceSessions + extraSessions
    var meeting by remember { mutableStateOf(Sample.attendanceSessions.lastOrNull()?.meeting ?: 7) }
    val marks = remember {
        mutableStateMapOf<String, AttendanceKind>().apply {
            list.forEachIndexed { index, p ->
                put("$meeting:${p.student.id}", if (index == 5 || index == 8) AttendanceKind.IZIN else AttendanceKind.HADIR)
            }
        }
    }
    var savedMeeting by remember { mutableStateOf<Int?>(null) }
    var newSession by remember { mutableStateOf(false) }
    val notes = remember { mutableStateMapOf<String, String>() }
    var noteFor by remember { mutableStateOf<Pair<String, AttendanceKind>?>(null) }

    fun markFor(studentId: String): AttendanceKind =
        marks["$meeting:$studentId"] ?: AttendanceKind.HADIR

    val session = sessions.firstOrNull { it.meeting == meeting }
        ?: sessions.firstOrNull()
        ?: AttendanceSession(meeting, "-", "Belum ada sesi", AttendanceKind.HADIR)
    val hadir = list.count { markFor(it.student.id) == AttendanceKind.HADIR }

    PageHead("Presensi", "$groupName · ${session.date} · Pertemuan $meeting")
    Text(
        "Topik: ${session.topic}. ${list.size} mahasiswa, $hadir hadir.",
        fontSize = 13.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(top = 8.dp),
    )

    Spacer(Modifier.height(12.dp))
    FilterChips(
        options = sessions.map { "Pertemuan ${it.meeting}" },
        selected = "Pertemuan $meeting",
        onSelect = { label -> meeting = label.filter { it.isDigit() }.toInt() },
    )
    Spacer(Modifier.height(8.dp))
    SecondaryButton("Sesi baru", onClick = { newSession = true })
    Spacer(Modifier.height(12.dp))

    QCard(padding = 0) {
        Column {
            list.forEachIndexed { index, p ->
                if (index > 0) Box(Modifier.padding(horizontal = 16.dp)) { DividerLine() }
                val active = markFor(p.student.id)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(p.student.name, fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(2.dp))
                        Text(p.student.nim, fontFamily = GeistMono, fontSize = 10.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                        val note = notes["$meeting:${p.student.id}"]
                        if (!note.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(note, fontSize = 10.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    AttendanceKind.entries.filter { it != AttendanceKind.BELUM }.forEach { kind ->
                        val selected = active == kind
                        Box(
                            Modifier
                                .padding(start = 3.dp)
                                .size(width = 30.dp, height = 32.dp)
                                .background(if (selected) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.surface, RoundedCornerShape(4.dp))
                                .border(1.dp, if (selected) androidx.compose.material3.MaterialTheme.colorScheme.primary else androidx.compose.material3.MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
                                .clickable {
                                    marks["$meeting:${p.student.id}"] = kind
                                    savedMeeting = null
                                    if (kind == AttendanceKind.IZIN || kind == AttendanceKind.SAKIT) {
                                        noteFor = p.student.id to kind
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                kind.label.first().toString(),
                                fontSize = 12.sp,
                                color = if (selected) androidx.compose.material3.MaterialTheme.colorScheme.onPrimary else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Text(
        "H hadir · I izin · S sakit · A alpa. Presensi tersambung ke laporan perkembangan dan dashboard Dosen.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(14.dp))
    PrimaryButton(
        if (savedMeeting == meeting) "Presensi pertemuan $meeting tersimpan" else "Simpan presensi pertemuan $meeting",
        onClick = {
            val profile = Live.profile
            val sid = session.id
            if (profile == null || sid == null) {
                savedMeeting = meeting
            } else {
                scope.launch {
                    var failed: String? = null
                    list.forEach { p ->
                        val studentId = p.student.id.toLongOrNull() ?: return@forEach
                        val res = RepoWrite.saveAttendance(
                            sessionId = sid,
                            studentId = studentId,
                            status = markFor(p.student.id).name,
                            notes = notes["$meeting:${p.student.id}"],
                        )
                        if (res.isFailure) failed = res.exceptionOrNull()?.message
                    }
                    if (failed == null) {
                        savedMeeting = meeting
                        Sync.refresh(profile)
                    } else {
                        Toast.makeText(context, failed, Toast.LENGTH_LONG).show()
                    }
                }
            }
        },
    )
    Spacer(Modifier.height(8.dp))
    if (savedMeeting == meeting) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusPill("Tersimpan", Tone.POSITIVE)
            Spacer(Modifier.width(8.dp))
            Text("$hadir hadir, ${list.size - hadir} tidak hadir", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    if (newSession) {
        val nextMeetingNumber = (sessions.maxOfOrNull { it.meeting } ?: 0) + 1
        NewSessionDialog(
            nextMeeting = nextMeetingNumber,
            onClose = { newSession = false },
            onSave = { topic, date ->
                val next = nextMeetingNumber
                extraSessions.add(AttendanceSession(next, date, topic, AttendanceKind.HADIR))
                meeting = next
                newSession = false
            },
        )
    }
    noteFor?.let { (studentId, kind) ->
        val studentName = list.firstOrNull { it.student.id == studentId }?.student?.name.orEmpty()
        AttendanceNoteDialog(
            studentName = studentName,
            kind = kind,
            initial = notes["$meeting:$studentId"].orEmpty(),
            onClose = { noteFor = null },
            onSave = { note ->
                if (note.isBlank()) notes.remove("$meeting:$studentId") else notes["$meeting:$studentId"] = note
                noteFor = null
            },
        )
    }
}

@Composable
private fun AttendanceNoteDialog(
    studentName: String,
    kind: AttendanceKind,
    initial: String,
    onClose: () -> Unit,
    onSave: (String) -> Unit,
) {
    var text by remember { mutableStateOf(initial) }

    Dialog(onDismissRequest = onClose) {
        Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(18.dp)) {
                Text("Catatan ${kind.label.lowercase()}", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(studentName, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 84.dp)
                        .border(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                        .padding(10.dp),
                ) {
                    if (text.isEmpty()) {
                        Text("Contoh: izin acara keluarga, tugas menyusul.", fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        textStyle = TextStyle(fontFamily = Geist, fontSize = 14.sp, lineHeight = 20.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(androidx.compose.material3.MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Simpan catatan", onClick = { onSave(text.trim()) })
            }
        }
    }
}

@Composable
private fun NewSessionDialog(
    nextMeeting: Int,
    onClose: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var topic by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("25 Nov 2026") }

    Dialog(onDismissRequest = onClose) {
        Surface(color = MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.large) {
            Column(Modifier.padding(18.dp)) {
                Text("Sesi pertemuan $nextMeeting", fontSize = 16.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text("Sesi baru langsung tampil di pemilih pertemuan.", fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                SessionField("Tanggal", date) { date = it }
                Spacer(Modifier.height(10.dp))
                SessionField("Topik", topic) { topic = it }
                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    "Buat sesi",
                    onClick = { onSave(topic.trim(), date.trim()) },
                    enabled = topic.isNotBlank() && date.isNotBlank(),
                )
            }
        }
    }
}

@Composable
private fun SessionField(label: String, value: String, onChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 46.dp)
                .border(1.dp, androidx.compose.material3.MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 13.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = Geist, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(androidx.compose.material3.MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
