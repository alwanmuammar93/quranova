package id.quranova.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.quranova.app.ui.theme.GeistMono
import id.quranova.app.ui.theme.Q
import id.quranova.app.ui.theme.QBrush

enum class AttendanceKind(val label: String) {
    HADIR("Hadir"), IZIN("Izin"), SAKIT("Sakit"), ALPA("Alpa"), BELUM("Belum")
}

@Composable
fun AttendanceStrip(kinds: List<AttendanceKind>, total: Int = 16) {
    val cells = (0 until total).map { kinds.getOrNull(it) ?: AttendanceKind.BELUM }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            cells.forEach { kind ->
                Box(
                    Modifier
                        .weight(1f)
                        .height(20.dp)
                        .background(
                            when (kind) {
                                AttendanceKind.HADIR -> Q.data
                                AttendanceKind.IZIN -> Q.dataBg
                                AttendanceKind.SAKIT -> Q.warnBg
                                AttendanceKind.ALPA -> Q.negBg
                                AttendanceKind.BELUM -> Q.rule
                            },
                            RoundedCornerShape(2.dp),
                        )
                        .then(
                            when (kind) {
                                AttendanceKind.IZIN -> Modifier.border(1.dp, Q.data, RoundedCornerShape(2.dp))
                                AttendanceKind.SAKIT -> Modifier.border(1.dp, Q.warning, RoundedCornerShape(2.dp))
                                AttendanceKind.ALPA -> Modifier.border(1.dp, Q.negative, RoundedCornerShape(2.dp))
                                else -> Modifier
                            },
                        ),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendItem(Q.data, "Hadir")
                LegendItem(Q.dataBg, "Izin", border = Q.data)
                LegendItem(Q.warnBg, "Sakit", border = Q.warning)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendItem(Q.negBg, "Alpa", border = Q.negative)
                LegendItem(Q.rule, "Belum")
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String, border: Color? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(10.dp)
                .height(10.dp)
                .background(color, RoundedCornerShape(2.dp))
                .then(if (border != null) Modifier.border(1.dp, border, RoundedCornerShape(2.dp)) else Modifier),
        )
        Spacer(Modifier.width(5.dp))
        Text(label, fontSize = 11.sp, color = Q.muted)
    }
}

data class SurahRowData(
    val number: Int,
    val latin: String,
    val arabic: String,
    val ayah: Int,
    val passed: Boolean,
    val score: Double?,
    val status: id.quranova.app.data.MemorizationStatus? = null,
    val note: String? = null,
)

@Composable
fun SurahRow(data: SurahRowData, onClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            data.number.toString().padStart(2, '0'),
            fontFamily = GeistMono,
            fontSize = 12.sp,
            color = Q.muted,
            modifier = Modifier.width(26.dp).padding(top = 3.dp),
        )
        Column(Modifier.weight(1f)) {
            Text(data.latin, fontSize = 14.sp, lineHeight = 20.sp, color = Q.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${data.ayah} ayat", fontSize = 12.sp, color = Q.muted)
                if (data.score != null) {
                    Text("  ·  ", fontSize = 12.sp, color = Q.faint)
                    Text(fmtScore(data.score), fontFamily = GeistMono, fontSize = 12.sp, color = Q.text)
                }
            }
            if (data.note != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    data.note,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = Q.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(data.arabic, fontSize = 17.sp, lineHeight = 24.sp, color = Q.text, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            val status = data.status
            if (status != null) {
                StatusPill(
                    text = status.label,
                    tone = when (status) {
                        id.quranova.app.data.MemorizationStatus.LULUS -> Tone.POSITIVE
                        id.quranova.app.data.MemorizationStatus.PERLU_PERBAIKAN -> Tone.WARNING
                        id.quranova.app.data.MemorizationStatus.MENUNGGU_REVIEW -> Tone.DATA
                        id.quranova.app.data.MemorizationStatus.BELUM_SETOR -> Tone.NEUTRAL
                    },
                )
            } else {
                StatusPill(
                    text = if (data.passed) "Lulus" else "Belum",
                    tone = if (data.passed) Tone.POSITIVE else Tone.NEUTRAL,
                )
            }
        }
    }
}

@Composable
fun ScoreBarRow(label: String, weight: Int, value: Double, note: String? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 7.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 13.sp, color = Q.muted, modifier = Modifier.weight(1f))
            Text("bobot $weight%", fontSize = 11.sp, color = Q.faint)
            Spacer(Modifier.width(10.dp))
            Text(fmt1(value), fontFamily = GeistMono, fontSize = 13.sp, color = Q.text)
        }
        if (note != null) {
            Spacer(Modifier.height(3.dp))
            Text(note, fontSize = 11.sp, color = Q.faint)
        }
        Spacer(Modifier.height(5.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Q.raised, RoundedCornerShape(2.dp)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth((value / 100.0).toFloat().coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(
                        if (value < 60) androidx.compose.ui.graphics.SolidColor(Q.negative) else QBrush.bar,
                        RoundedCornerShape(2.dp),
                    ),
            )
        }
    }
}

@Composable
fun DistributionBars(items: List<Pair<String, Int>>, labelWidth: Int = 64) {
    val max = items.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (label, count) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    label,
                    fontFamily = GeistMono,
                    fontSize = 12.sp,
                    color = Q.muted,
                    maxLines = 1,
                    modifier = Modifier.width(labelWidth.dp),
                )
                Box(
                    Modifier
                        .weight(1f)
                        .height(10.dp)
                        .background(Q.raised, RoundedCornerShape(2.dp)),
                ) {
                    if (count > 0) {
                        Box(
                            Modifier
                                .fillMaxWidth(count.toFloat() / max)
                                .fillMaxHeight()
                                .background(
                                    if (count == max) QBrush.bar else androidx.compose.ui.graphics.SolidColor(Q.ink),
                                    RoundedCornerShape(2.dp),
                                ),
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    count.toString(),
                    fontFamily = GeistMono,
                    fontSize = 12.sp,
                    color = Q.text,
                    modifier = Modifier.width(22.dp),
                )
            }
        }
    }
}
