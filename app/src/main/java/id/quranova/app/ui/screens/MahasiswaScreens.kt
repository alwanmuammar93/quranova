package id.quranova.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.quranova.app.data.AttendanceSession
import id.quranova.app.data.Sample
import id.quranova.app.data.Weights
import id.quranova.app.ui.components.AttendanceKind
import id.quranova.app.ui.components.AttendanceStrip
import id.quranova.app.ui.components.DividerLine
import id.quranova.app.ui.components.HeroScoreCard
import id.quranova.app.ui.components.PageHead
import id.quranova.app.ui.components.PrimaryButton
import id.quranova.app.ui.components.ProgressRing
import id.quranova.app.ui.components.ProgressTrack
import id.quranova.app.ui.components.QCard
import id.quranova.app.ui.components.ScoreBarRow
import id.quranova.app.ui.components.SectionHead
import id.quranova.app.ui.components.StatusPill
import id.quranova.app.ui.components.Tone
import id.quranova.app.ui.components.fmt1
import id.quranova.app.ui.components.fmtScore
import id.quranova.app.ui.theme.GeistMono
import id.quranova.app.ui.theme.Q
import id.quranova.app.ui.theme.QBrush

@Composable
fun MahasiswaBerandaScreen(
    onOpenBelajar: (String) -> Unit,
    onOpenHafalan: () -> Unit,
    onOpenNilai: () -> Unit,
) {
    val p = Sample.myProgress()
    val w = Weights()
    val score = p.recommended(w)
    val nextTask = Sample.assignments.firstOrNull { !it.submitted }
    val nextSurah = Sample.surahs.getOrNull(p.surahPassed)
    val bookedSlot = Sample.slots.firstOrNull { it.takenBy?.endsWith(Sample.demoStudent.group) == true }
    var attendanceOpen by remember { mutableStateOf(false) }

    PageHead(
        title = "Beranda",
        subline = "Assalamu'alaikum, Rafaella · Akhwat 1 · Pertemuan 7 dari 16",
    )
    Text(
        if (p.blockedFromA(w))
            "Nilai ${fmt1(score)} sudah di atas 85, tetapi huruf A tertahan syarat hafalan/mentoring."
        else
            "Hafalan menahan nilaimu: ${p.surahPassed} dari 25 surah, syarat nilai A butuh 20.",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = Q.text,
        modifier = Modifier.padding(top = 8.dp),
    )

    Spacer(Modifier.height(14.dp))
    QCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Jadwal bimbingan", fontSize = 12.sp, color = Q.muted, modifier = Modifier.weight(1f))
            if (bookedSlot != null) StatusPill("Terkunci", Tone.POSITIVE)
        }
        if (bookedSlot != null) {
            Spacer(Modifier.height(8.dp))
            Text("${bookedSlot.day}, ${bookedSlot.date}", fontSize = 20.sp, lineHeight = 26.sp, color = Q.text)
            Spacer(Modifier.height(2.dp))
            Text("${bookedSlot.time} · ${bookedSlot.mentor}", fontSize = 13.sp, color = Q.muted)
            if (bookedSlot.subuh) {
                Spacer(Modifier.height(6.dp))
                StatusPill("Sesi subuh", Tone.DATA)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Dipesan PJ ${Sample.demoStudent.group} lewat War Booking. Batalkan lewat PJ bila berhalangan.",
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = Q.faint,
            )
        } else {
            Spacer(Modifier.height(6.dp))
            Text("Belum ada slot terkunci pekan ini. Hubungi PJ kelompok.", fontSize = 12.sp, color = Q.muted)
        }
    }

    Spacer(Modifier.height(16.dp))
    if (nextTask != null) {
        QCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tugas terdekat", fontSize = 12.sp, color = Q.muted, modifier = Modifier.weight(1f))
                StatusPill(nextTask.dueNote, Tone.WARNING)
            }
            Spacer(Modifier.height(8.dp))
            Text(nextTask.title, fontSize = 20.sp, lineHeight = 26.sp, color = Q.text)
            Spacer(Modifier.height(4.dp))
            Text(
                "Pertemuan ${nextTask.meeting} · tenggat ${nextTask.due}",
                fontSize = 13.sp,
                color = Q.muted,
            )
            Spacer(Modifier.height(16.dp))
            ProgressTrack(
                ratio = p.tugasDone.toFloat() / p.tugasTotal,
                left = "Terkumpul",
                right = "${p.tugasDone} dari ${p.tugasTotal} tugas",
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Kumpulkan tugas", onClick = { onOpenBelajar("Tugas") })
        }
    }

    Spacer(Modifier.height(12.dp))
    HeroScoreCard(
        label = "Rekomendasi nilai",
        score = fmt1(score),
        letter = p.letter(w),
        note = "Dihitung dari 5 komponen · belum disahkan Dosen",
        ratio = (score / 100.0).toFloat(),
        left = "Batas A 85,0",
        right = "${fmt1(score)} dari 100",
        trailing = "Rincian",
        onClick = onOpenNilai,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        "Kontribusi 20% ke nilai Agama di SIAKAD: ${fmt1(p.siakadContribution(w))}.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = Q.faint,
    )

    SectionHead("Kehadiran", action = "Riwayat", onAction = { attendanceOpen = true })
    QCard(onClick = { attendanceOpen = true }) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${p.hadir}", fontFamily = GeistMono, fontSize = 24.sp, color = Q.text)
            Text("  dari ${p.meetingsHeld} pertemuan", fontSize = 13.sp, color = Q.muted, modifier = Modifier.padding(bottom = 3.dp))
            Spacer(Modifier.weight(1f))
            Text("${fmtScore(p.attendancePct)}%", fontFamily = GeistMono, fontSize = 13.sp, color = Q.text)
        }
        Spacer(Modifier.height(12.dp))
        AttendanceStrip(p.attendance)
        Spacer(Modifier.height(10.dp))
        Text(
            "Satu izin tercatat pekan ini. Ketuk untuk riwayat per pertemuan.",
            fontSize = 11.sp,
            color = Q.faint,
        )
    }

    SectionHead("Hafalan wajib", action = "Lihat semua", onAction = onOpenHafalan)
    QCard(onClick = onOpenHafalan) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("${p.surahPassed}", fontFamily = GeistMono, fontSize = 24.sp, color = Q.text)
                    Text("  dari 25 surah lulus", fontSize = 13.sp, color = Q.muted, modifier = Modifier.padding(bottom = 3.dp))
                }
                Spacer(Modifier.height(2.dp))
                Text("Syarat nilai A butuh 20 surah", fontSize = 11.sp, color = Q.faint)
            }
            Spacer(Modifier.width(10.dp))
            ProgressRing(
                ratio = p.surahPassed / 25f,
                label = "${fmtScore(p.hafalanPct)}%",
                size = 56,
            )
        }
        Spacer(Modifier.height(10.dp))
        ProgressTrack(ratio = (p.surahPassed / 25f), markerRatio = 0.8f)
        Spacer(Modifier.height(10.dp))
        Text(
            if (nextSurah != null)
                "Setoran berikutnya: ${nextSurah.latin} (${nextSurah.ayah} ayat), Rabu 25 Nov bersama ${Sample.mentorAkhwat.name}."
            else "Seluruh 25 surah wajib sudah lulus.",
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = Q.muted,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "Capaian hafalan = ${p.surahPassed} ÷ 25 × 100 = ${fmtScore(p.hafalanPct)}%.",
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = Q.faint,
        )
    }

    SectionHead("Kuis latihan", action = "Kerjakan", onAction = { onOpenBelajar("Kuis") })
    QCard {
        Sample.quizzes.forEachIndexed { index, quiz ->
            if (index > 0) {
                Spacer(Modifier.height(10.dp))
                DividerLine()
                Spacer(Modifier.height(10.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(quiz.title, fontSize = 14.sp, lineHeight = 20.sp, color = Q.text)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "${quiz.window} · ${quiz.durationMin} menit · satu kali",
                        fontSize = 12.sp,
                        color = Q.muted,
                    )
                }
                Spacer(Modifier.width(10.dp))
                if (quiz.done) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(fmtScore(quiz.score ?: 0.0), fontFamily = GeistMono, fontSize = 16.sp, color = Q.text)
                        Text("nilai", fontSize = 11.sp, color = Q.muted)
                    }
                } else {
                    StatusPill("Belum", Tone.NEUTRAL)
                }
            }
        }
    }

    if (attendanceOpen) {
        AttendanceHistoryDialog(Sample.attendanceSessions, onClose = { attendanceOpen = false })
    }
}

@Composable
private fun AttendanceHistoryDialog(sessions: List<AttendanceSession>, onClose: () -> Unit) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(Modifier.fillMaxSize(), color = Q.ground) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Riwayat presensi", fontSize = 14.sp, color = Q.muted, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Tutup", tint = Q.ink, modifier = Modifier.size(20.dp))
                    }
                }
                Text("Kehadiran", fontSize = 22.sp, lineHeight = 28.sp, color = Q.text)
                Spacer(Modifier.height(2.dp))
                val hadir = sessions.count { it.status == AttendanceKind.HADIR }
                val izin = sessions.count { it.status == AttendanceKind.IZIN }
                Text(
                    "${sessions.size} pertemuan tercatat · $hadir hadir · $izin izin",
                    fontSize = 12.sp,
                    color = Q.muted,
                )
                Spacer(Modifier.height(14.dp))
                QCard(padding = 0) {
                    Column {
                        sessions.forEachIndexed { index, session ->
                            if (index > 0) Box(Modifier.padding(horizontal = 16.dp)) { DividerLine() }
                            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "Pertemuan ${session.meeting} · ${session.date}",
                                            fontFamily = GeistMono,
                                            fontSize = 11.sp,
                                            color = Q.muted,
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(session.topic, fontSize = 14.sp, lineHeight = 19.sp, color = Q.text)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StatusPill(session.status.label, toneFor(session.status))
                                }
                                if (session.note != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        session.note,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = Q.muted,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Presensi diisi Pementor setiap pertemuan. Izin dan sakit perlu keterangan.",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Q.faint,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun toneFor(kind: AttendanceKind): Tone = when (kind) {
    AttendanceKind.HADIR -> Tone.POSITIVE
    AttendanceKind.IZIN -> Tone.DATA
    AttendanceKind.SAKIT -> Tone.WARNING
    AttendanceKind.ALPA -> Tone.NEGATIVE
    AttendanceKind.BELUM -> Tone.NEUTRAL
}

@Composable
fun MahasiswaNilaiScreen() {
    val p = Sample.myProgress()
    val w = Weights()
    val score = p.recommended(w)

    PageHead("Nilai saya", "Rekomendasi sistem untuk ${Sample.classInfo.code} · belum disahkan")

    HeroScoreCard(
        label = "Rekomendasi sistem",
        score = fmt1(score),
        letter = p.letter(w),
        note = if (p.blockedFromA(w))
            "Nilai A tertahan: ${p.surahPassed}/20 surah dan mentoring ${fmt1(p.mentorScore)}/60."
        else "Rekomendasi sementara · pengesahan oleh Dosen Pengampu setelah pertemuan 16.",
        ratio = (score / 100.0).toFloat(),
        left = "Batas A 85,0",
        right = "${fmt1(score)} dari 100",
        pill = "Draf",
    )
    Spacer(Modifier.height(8.dp))
    Text(
        "Kontribusi 20% ke nilai mata kuliah Agama: ${fmt1(p.siakadContribution(w))} dari ${fmt1(score)}.",
        fontSize = 11.sp,
        lineHeight = 16.sp,
        color = Q.faint,
    )

    SectionHead("Komponen nilai")
    QCard {
        ScoreBarRow("Kehadiran", w.attendance, p.attendancePct)
        ScoreBarRow("Tugas rangkuman", w.assignment, p.avgAssignment)
        ScoreBarRow("Kuis latihan", w.quiz, p.avgQuiz)
        ScoreBarRow("Capaian hafalan", w.memorization, p.hafalanPct, note = "surah lulus ÷ 25 × 100")
        ScoreBarRow("Progres mentoring", w.mentor, p.mentorScore)
        Spacer(Modifier.height(10.dp))
        DividerLine()
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Nilai rekomendasi", fontSize = 14.sp, color = Q.text)
                Text("Total bobot ${w.total}%", fontSize = 11.sp, color = Q.muted)
            }
            Text(fmt1(score), fontFamily = GeistMono, fontSize = 20.sp, color = Q.text)
        }
    }

    SectionHead("Syarat nilai A")
    QCard {
        RequirementRow("Surah wajib lulus", "20 surah", "${p.surahPassed} surah", p.surahPassed >= 20)
        Spacer(Modifier.height(10.dp))
        DividerLine()
        Spacer(Modifier.height(10.dp))
        RequirementRow("Kehadiran", "14 pertemuan", "${p.hadir} pertemuan", p.hadir >= 14)
        Spacer(Modifier.height(10.dp))
        DividerLine()
        Spacer(Modifier.height(10.dp))
        RequirementRow("Nilai mentoring", "60,0 (di atas C)", fmt1(p.mentorScore), p.mentorScore >= 60.0)
        Spacer(Modifier.height(10.dp))
        DividerLine()
        Spacer(Modifier.height(10.dp))
        RequirementRow("Nilai rekomendasi", "85,0", fmt1(score), score >= 85)
        Spacer(Modifier.height(12.dp))
        Text(
            "Syarat A ditetapkan Admin pada konfigurasi bobot. Bila salah satu syarat belum terpenuhi, huruf A diturunkan ke A-.",
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = Q.faint,
        )
    }

    SectionHead("Pengesahan")
    QCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(36.dp)
                    .background(Q.control, RoundedCornerShape(2.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Menunggu Dosen Pengampu", fontSize = 14.sp, color = Q.text)
                Spacer(Modifier.height(2.dp))
                Text("${Sample.classInfo.dosen}", fontSize = 12.sp, color = Q.muted)
            }
        }
    }
}

@Composable
private fun RequirementRow(label: String, target: String, actual: String, met: Boolean) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 13.sp, color = Q.text)
            Spacer(Modifier.height(2.dp))
            Text("Target $target", fontSize = 11.sp, color = Q.muted)
        }
        Text(actual, fontFamily = GeistMono, fontSize = 13.sp, color = Q.text)
        Spacer(Modifier.width(10.dp))
        StatusPill(if (met) "Terpenuhi" else "Belum", if (met) Tone.POSITIVE else Tone.NEGATIVE)
    }
}

@Composable
fun GradeSummaryRow(name: String, meta: String, score: Double, letter: String, trailing: @Composable (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, fontSize = 14.sp, lineHeight = 19.sp, color = Q.text)
            Spacer(Modifier.height(2.dp))
            Text(meta, fontSize = 11.sp, color = Q.muted)
        }
        Text(fmt1(score), fontFamily = GeistMono, fontSize = 14.sp, color = Q.text, textAlign = TextAlign.End)
        Spacer(Modifier.width(8.dp))
        Text(letter, fontSize = 13.sp, color = Q.text, modifier = Modifier.width(24.dp), textAlign = TextAlign.End)
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun FillBar(ratio: Float, modifier: Modifier = Modifier, height: Int = 6) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height.dp)
            .background(Q.raised, RoundedCornerShape((height / 2).dp)),
    ) {
        if (ratio > 0f) {
            Box(
                Modifier
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(QBrush.bar, RoundedCornerShape((height / 2).dp)),
            )
        }
    }
}

@Composable
fun MiniStats(items: List<Pair<String, String>>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        items.forEach { (label, value) ->
            Column(
                Modifier
                    .weight(1f)
                    .background(Q.surface)
                    .padding(vertical = 12.dp, horizontal = 12.dp),
            ) {
                Text(label, fontSize = 11.sp, color = Q.muted)
                Spacer(Modifier.height(4.dp))
                Text(value, fontFamily = GeistMono, fontSize = 18.sp, color = Q.text)
            }
        }
    }
}
