package id.quranova.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.ui.graphics.vector.ImageVector
import id.quranova.app.ui.components.CardHeader
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import id.quranova.app.ui.components.GenderBadge
import id.quranova.app.ui.components.GradeAMilestoneBanner
import id.quranova.app.ui.components.HeroScoreCard
import id.quranova.app.ui.components.PageHead
import id.quranova.app.ui.components.PrimaryButton
import id.quranova.app.ui.components.ProgressRing
import id.quranova.app.ui.components.ProgressTrack
import id.quranova.app.ui.components.QCard
import id.quranova.app.ui.components.ScoreBarRow
import id.quranova.app.ui.components.SectionHead
import id.quranova.app.ui.components.StatusPill
import id.quranova.app.ui.components.TintedIconBox
import id.quranova.app.ui.components.Tone
import id.quranova.app.ui.components.fmt1
import id.quranova.app.ui.components.fmtScore
import id.quranova.app.ui.theme.GeistMono
import id.quranova.app.ui.theme.LocalExtendedColors
import id.quranova.app.ui.theme.QuranTextStyles
import id.quranova.app.ui.theme.SemanticColorPair

@Composable
fun MahasiswaBerandaScreen(
    onOpenBelajar: (String) -> Unit,
    onOpenHafalan: () -> Unit,
    onOpenNilai: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val ext = LocalExtendedColors.current
    val p = Sample.myProgress()
    val w = Sample.weights ?: Weights()
    val approved = Sample.myApprovedGrade()
    val score = approved?.score ?: p.recommended(w)
    val letter = approved?.letter ?: p.letter(w)
    val siakadScore = approved?.siakadContribution ?: p.siakadContribution(w)
    val nextTask = Sample.assignments.firstOrNull { !it.submitted }
    val nextSurah = Sample.surahs.getOrNull(p.surahPassed)
    val myGroup = Sample.myGroupName.ifBlank { p.student.group }
    val bookedSlot = Sample.slots.firstOrNull {
        myGroup.isNotBlank() && (it.takenBy == myGroup || it.takenBy?.endsWith(myGroup) == true)
    }
    var attendanceOpen by remember { mutableStateOf(false) }

    Spacer(Modifier.height(6.dp))
    MahasiswaQuickMenuGrid(
        items = listOf(
            QuickMenuAction("Tugas", Icons.Rounded.Edit) { onOpenBelajar("Tugas") },
            QuickMenuAction("Materi", Icons.AutoMirrored.Rounded.List) { onOpenBelajar("Materi") },
            QuickMenuAction("Kuis", Icons.Rounded.PlayArrow) { onOpenBelajar("Kuis") },
            QuickMenuAction("Hafalan", Icons.Rounded.Star, onOpenHafalan),
            QuickMenuAction("Presensi", Icons.Rounded.DateRange) { attendanceOpen = true },
            QuickMenuAction("Nilai", Icons.Rounded.CheckCircle, onOpenNilai),
        ),
    )

    Spacer(Modifier.height(14.dp))
    QCard {
        CardHeader(Icons.Rounded.DateRange, "Jadwal bimbingan") {
            GenderBadge(Sample.myGender ?: p.student.gender)
            if (bookedSlot != null) {
                Spacer(Modifier.width(6.dp))
                StatusPill("Terkunci", Tone.POSITIVE)
            }
        }
        if (bookedSlot != null) {
            Spacer(Modifier.height(10.dp))
            Text("${bookedSlot.day}, ${bookedSlot.date}", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
            Spacer(Modifier.height(2.dp))
            Text("${bookedSlot.time} · ${bookedSlot.mentor}", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            if (bookedSlot.subuh) {
                Spacer(Modifier.height(8.dp))
                StatusPill("Sesi subuh", Tone.DATA)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Dipesan PJ ${myGroup.ifBlank { "kelompok" }} lewat War Booking. Batalkan lewat PJ bila berhalangan.",
                style = MaterialTheme.typography.labelSmall,
                color = cs.onSurfaceVariant,
            )
        } else {
            Spacer(Modifier.height(8.dp))
            Text("Belum ada slot terkunci pekan ini. Hubungi PJ kelompok.", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
    }

    Spacer(Modifier.height(14.dp))
    if (nextTask != null) {
        QCard {
            CardHeader(Icons.AutoMirrored.Rounded.List, "Tugas terdekat") {
                StatusPill(nextTask.dueNote, Tone.WARNING)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                nextTask.title,
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Pertemuan ${nextTask.meeting} · tenggat ${nextTask.due}",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            ProgressTrack(
                ratio = if (p.tugasTotal == 0) 0f else p.tugasDone.toFloat() / p.tugasTotal,
                left = "Terkumpul",
                right = "${p.tugasDone} dari ${p.tugasTotal} tugas",
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Kumpulkan tugas", onClick = { onOpenBelajar("Tugas") })
        }
    }

    Spacer(Modifier.height(14.dp))
    HeroScoreCard(
        label = if (approved != null) "Nilai akhir disahkan" else "Nilai",
        score = fmt1(score),
        letter = letter,
        note = if (approved != null) {
            "Disahkan Dosen Pengampu · ${approved.approvedAt}"
        } else {
            "Dihitung dari 5 komponen · belum disahkan Dosen"
        },
        ratio = (score / 100.0).toFloat(),
        left = "Batas A 85,0",
        right = "${fmt1(score)} dari 100",
        pill = if (approved != null) "Disahkan" else null,
        trailing = "Rincian",
        onClick = onOpenNilai,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        "Kontribusi ${Sample.weightSiakad}% ke nilai Agama di SIAKAD: ${fmt1(siakadScore)}.",
        style = MaterialTheme.typography.labelSmall,
        color = cs.onSurfaceVariant,
    )

    SectionHead("Kehadiran", action = "Riwayat", onAction = { attendanceOpen = true })
    QCard(onClick = { attendanceOpen = true }) {
        val hadir = p.attendance.count { it == AttendanceKind.HADIR }
        val izin = p.attendance.count { it == AttendanceKind.IZIN }
        val sakit = p.attendance.count { it == AttendanceKind.SAKIT }
        val alpa = p.attendance.count { it == AttendanceKind.ALPA }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${p.hadir}",
                        fontFamily = GeistMono,
                        fontSize = 32.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                    )
                    Text(
                        "  / ${p.meetingsHeld}",
                        fontFamily = GeistMono,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text("pertemuan dihadiri", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            ProgressRing(
                ratio = (p.attendancePct / 100.0).toFloat(),
                label = "${fmtScore(p.attendancePct)}%",
                sublabel = "hadir",
                size = 68,
            )
        }
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AttendanceMiniStat("Hadir", hadir, ext.presensiHadir, Modifier.weight(1f))
            AttendanceMiniStat("Izin", izin, ext.groupIkhwan, Modifier.weight(1f))
            AttendanceMiniStat("Sakit", sakit, ext.presensiIzin, Modifier.weight(1f))
            AttendanceMiniStat("Alpa", alpa, ext.presensiAlpa, Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        AttendanceStrip(p.attendance)
        Spacer(Modifier.height(10.dp))
        Text(
            "Ketuk untuk melihat riwayat presensi per pertemuan.",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
        )
    }

    SectionHead("Hafalan wajib", action = "Lihat semua", onAction = onOpenHafalan)
    QCard(onClick = onOpenHafalan) {
        val targetMet = p.surahPassed >= Sample.weightMinSurah
        val badgePair = if (targetMet) ext.hafalanLulus else ext.gradeAHighlight
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Capaian hafalan",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = cs.tertiary,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${p.surahPassed}",
                        fontFamily = GeistMono,
                        fontSize = 32.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                    )
                    Text(
                        "  / 25 surah",
                        fontFamily = GeistMono,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(badgePair.container)
                        .border(1.dp, badgePair.onContainer.copy(alpha = 0.2f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = badgePair.onContainer,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (targetMet) "Target nilai A tercapai"
                        else "${Sample.weightMinSurah - p.surahPassed} surah lagi menuju A",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = badgePair.onContainer,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            ProgressRing(
                ratio = p.surahPassed / 25f,
                label = "${fmtScore(p.hafalanPct)}%",
                sublabel = "lulus",
                size = 72,
                accentColor = cs.tertiary,
            )
        }
        Spacer(Modifier.height(16.dp))
        SurahDotGrid(passed = p.surahPassed, total = 25, milestone = Sample.weightMinSurah)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HafalanLegendDot(cs.tertiary, "Lulus", cs.tertiary)
            HafalanLegendDot(
                ext.gradeAHighlight.container,
                "Target A (${Sample.weightMinSurah})",
                ext.gradeAHighlight.onContainer,
                border = ext.gradeAHighlight.onContainer,
            )
            HafalanLegendDot(cs.surfaceVariant, "Belum", cs.onSurfaceVariant)
        }
        Spacer(Modifier.height(14.dp))
        if (nextSurah != null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(ext.slotAvailable.container)
                    .border(1.dp, cs.tertiary.copy(alpha = 0.25f), MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(cs.tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = cs.onTertiary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Setoran berikutnya",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = ext.slotAvailable.onContainer.copy(alpha = 0.8f),
                    )
                    Spacer(Modifier.height(1.dp))
                    Text(
                        "${nextSurah.latin} · ${nextSurah.ayah} ayat",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ext.slotAvailable.onContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    nextSurah.arabic,
                    style = QuranTextStyles.arabicSurahTitle,
                    color = ext.slotAvailable.onContainer,
                    maxLines = 1,
                )
            }
        } else {
            Text(
                "Seluruh 25 surah wajib sudah lulus.",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = ext.hafalanLulus.onContainer,
            )
        }
    }

    SectionHead("Kuis latihan", action = "Kerjakan", onAction = { onOpenBelajar("Kuis") })
    QCard {
        if (Sample.quizzes.isEmpty()) {
            Text(
                "Belum ada kuis latihan dari Pementor.",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
        Sample.quizzes.forEachIndexed { index, quiz ->
            if (index > 0) {
                Spacer(Modifier.height(10.dp))
                DividerLine()
                Spacer(Modifier.height(10.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        quiz.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "${quiz.window} · ${quiz.durationMin} menit · satu kali",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.width(10.dp))
                if (quiz.done) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(fmtScore(quiz.score ?: 0.0), fontFamily = GeistMono, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = cs.onSurface)
                        Text("nilai", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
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

private data class QuickMenuAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

@Composable
private fun AttendanceMiniStat(
    label: String,
    count: Int,
    pair: SemanticColorPair,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.small)
            .background(pair.container)
            .border(1.dp, pair.onContainer.copy(alpha = 0.18f), MaterialTheme.shapes.small)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "$count",
            fontFamily = GeistMono,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = pair.onContainer,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = pair.onContainer.copy(alpha = 0.9f),
            maxLines = 1,
        )
    }
}

@Composable
private fun HafalanLegendDot(
    fill: androidx.compose.ui.graphics.Color,
    label: String,
    textColor: androidx.compose.ui.graphics.Color,
    border: androidx.compose.ui.graphics.Color? = null,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(9.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(fill)
                .then(if (border != null) Modifier.border(1.dp, border, RoundedCornerShape(3.dp)) else Modifier),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = textColor,
            maxLines = 1,
        )
    }
}

/** Grid titik 25 surah: lulus = emerald, milestone = penanda emas target nilai A. */
@Composable
private fun SurahDotGrid(passed: Int, total: Int, milestone: Int) {
    val cs = MaterialTheme.colorScheme
    val ext = LocalExtendedColors.current
    val perRow = 13
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (0 until total).chunked(perRow).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { index ->
                    val done = index < passed
                    val isMilestone = index == milestone - 1
                    val cellBg = when {
                        done -> cs.tertiary
                        isMilestone -> ext.gradeAHighlight.container
                        else -> cs.surfaceVariant
                    }
                    val cellBorder = when {
                        done -> null
                        isMilestone -> ext.gradeAHighlight.onContainer.copy(alpha = 0.7f)
                        else -> cs.outlineVariant.copy(alpha = 0.65f)
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .height(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(cellBg)
                            .then(
                                if (cellBorder != null) {
                                    Modifier.border(1.dp, cellBorder, RoundedCornerShape(5.dp))
                                } else Modifier,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isMilestone && !done) {
                            Text(
                                "A",
                                fontFamily = GeistMono,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = ext.gradeAHighlight.onContainer,
                            )
                        }
                    }
                }
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun MahasiswaQuickMenuGrid(items: List<QuickMenuAction>) {
    val cs = MaterialTheme.colorScheme
    val rows = items.chunked(3)
    QCard(padding = 16) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { item ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = item.onClick)
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary)
                                    .border(1.dp, cs.outlineVariant.copy(alpha = 0.25f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = cs.onPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceHistoryDialog(sessions: List<AttendanceSession>, onClose: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(Modifier.fillMaxSize(), color = cs.background) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Riwayat presensi", style = MaterialTheme.typography.titleSmall, color = cs.onSurfaceVariant, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = cs.primary, modifier = Modifier.size(24.dp))
                    }
                }
                Text("Kehadiran", style = MaterialTheme.typography.headlineSmall, color = cs.onSurface)
                Spacer(Modifier.height(4.dp))
                val hadir = sessions.count { it.status == AttendanceKind.HADIR }
                val izin = sessions.count { it.status == AttendanceKind.IZIN }
                Text(
                    "${sessions.size} pertemuan tercatat · $hadir hadir · $izin izin",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.height(14.dp))
                QCard(padding = 0) {
                    Column {
                        sessions.forEachIndexed { index, session ->
                            if (index > 0) Box(Modifier.padding(horizontal = 16.dp)) { DividerLine() }
                            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "Pertemuan ${session.meeting} · ${session.date}",
                                            fontFamily = GeistMono,
                                            fontSize = 11.sp,
                                            color = cs.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(session.topic, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    StatusPill(session.status.label, toneFor(session.status))
                                }
                                if (session.note != null) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        session.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "Presensi diisi Pementor setiap pertemuan. Izin dan sakit perlu keterangan.",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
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
    val cs = MaterialTheme.colorScheme
    val ext = LocalExtendedColors.current
    val p = Sample.myProgress()
    val w = Sample.weights ?: Weights()
    val approved = Sample.myApprovedGrade()
    val recScore = p.recommended(w)
    val displayScore = approved?.score ?: recScore
    val displayLetter = approved?.letter ?: p.letter(w)
    val siakadScore = approved?.siakadContribution ?: (displayScore * Sample.weightSiakad / 100.0)
    val minSurah = Sample.weightMinSurah

    PageHead(
        "Nilai saya",
        if (approved != null) {
            "Nilai akhir ${Sample.classInfo.code} · disahkan ${approved.approvedAt}"
        } else {
            "Rekomendasi sistem untuk ${Sample.classInfo.code} · belum disahkan"
        },
    )

    HeroScoreCard(
        label = if (approved != null) "Nilai akhir disahkan" else "Rekomendasi sistem",
        score = fmt1(displayScore),
        letter = displayLetter,
        note = when {
            approved != null -> "Disahkan oleh ${approved.approvedBy.ifBlank { "Dosen Pengampu" }} · bobot v${approved.weightVersion}"
            p.blockedFromA(w) -> "Nilai A tertahan: ${p.surahPassed}/$minSurah surah dan mentoring ${fmt1(p.mentorScore)}/60."
            else -> "Rekomendasi sementara · pengesahan oleh Dosen Pengampu setelah pertemuan 16."
        },
        ratio = (displayScore / 100.0).toFloat(),
        left = "Batas A 85,0",
        right = "${fmt1(displayScore)} dari 100",
        pill = if (approved != null) "Disahkan" else "Draf",
    )
    Spacer(Modifier.height(10.dp))
    GradeAMilestoneBanner(surahPassed = p.surahPassed, mentorScore = p.mentorScore)
    Spacer(Modifier.height(8.dp))
    Text(
        "Kontribusi ${Sample.weightSiakad}% ke nilai mata kuliah Agama: ${fmt1(siakadScore)} dari ${fmt1(displayScore)}.",
        style = MaterialTheme.typography.labelSmall,
        color = cs.onSurfaceVariant,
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
                Text(
                    if (approved != null) "Nilai akhir disahkan" else "Nilai rekomendasi",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface,
                )
                Text("Total bobot ${w.total}%", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
            }
            Text(fmt1(displayScore), fontFamily = GeistMono, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = cs.onSurface)
        }
    }

    SectionHead("Syarat nilai A")
    QCard {
        RequirementRow("Surah wajib lulus", "$minSurah surah", "${p.surahPassed} surah", p.surahPassed >= minSurah)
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
        RequirementRow("Nilai rekomendasi", "85,0", fmt1(recScore), recScore >= 85)
        Spacer(Modifier.height(12.dp))
        Text(
            "Syarat A ditetapkan Admin pada konfigurasi bobot. Bila salah satu syarat belum terpenuhi, huruf A diturunkan ke A-.",
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurfaceVariant,
        )
    }

    SectionHead("Pengesahan")
    QCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (approved != null) ext.statusVerified.onContainer else cs.primary),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (approved != null) "Disahkan Dosen Pengampu" else "Menunggu Dosen Pengampu",
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (approved != null) {
                        val who = approved.approvedBy.ifBlank { Sample.classInfo.dosen.ifBlank { "Dosen Pengampu" } }
                        "$who · ${approved.approvedAt}"
                    } else {
                        Sample.classInfo.dosen.ifBlank { "Pengesahan akhir dilakukan oleh Dosen Pengampu kelas" }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }
            if (approved != null) {
                Spacer(Modifier.width(8.dp))
                StatusPill("Disahkan", Tone.POSITIVE)
            }
        }
        if (approved != null && (!approved.preNotes.isNullOrBlank() || !approved.postNotes.isNullOrBlank())) {
            Spacer(Modifier.height(12.dp))
            DividerLine()
            Spacer(Modifier.height(10.dp))
            if (!approved.preNotes.isNullOrBlank()) {
                Text("Catatan tes tahsin awal", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text(approved.preNotes, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
                Spacer(Modifier.height(8.dp))
            }
            if (!approved.postNotes.isNullOrBlank()) {
                Text("Catatan tes tahsin akhir", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text(approved.postNotes, style = MaterialTheme.typography.bodySmall, color = cs.onSurface)
            }
        }
    }
}

@Composable
private fun RequirementRow(label: String, target: String, actual: String, met: Boolean) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = cs.onSurface)
            Spacer(Modifier.height(2.dp))
            Text("Target $target", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
        }
        Text(actual, fontFamily = GeistMono, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = cs.onSurface)
        Spacer(Modifier.width(10.dp))
        StatusPill(if (met) "Terpenuhi" else "Belum", if (met) Tone.POSITIVE else Tone.NEGATIVE)
    }
}

@Composable
fun GradeSummaryRow(name: String, meta: String, score: Double, letter: String, trailing: @Composable (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall, color = cs.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(meta, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(fmt1(score), fontFamily = GeistMono, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = cs.onSurface, textAlign = TextAlign.End)
        Spacer(Modifier.width(8.dp))
        Text(letter, style = MaterialTheme.typography.titleSmall, color = cs.primary, modifier = Modifier.width(26.dp), textAlign = TextAlign.End)
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun FillBar(ratio: Float, modifier: Modifier = Modifier, height: Int = 8) {
    val cs = MaterialTheme.colorScheme
    val ext = LocalExtendedColors.current
    Box(
        modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(cs.surfaceVariant),
    ) {
        if (ratio > 0f) {
            Box(
                Modifier
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(ext.progressFill.container),
            )
        }
    }
}

@Composable
fun MiniStats(items: List<Pair<String, String>>) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        items.forEach { (label, value) ->
            Column(
                Modifier
                    .weight(1f)
                    .background(cs.surface)
                    .padding(vertical = 12.dp, horizontal = 12.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(value, fontFamily = GeistMono, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = cs.onSurface)
            }
        }
    }
}
