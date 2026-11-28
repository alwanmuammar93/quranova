package id.quranova.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.quranova.app.ui.theme.Geist
import id.quranova.app.ui.theme.GeistMono
import id.quranova.app.ui.theme.Q
import id.quranova.app.ui.theme.QBrush
import java.util.Locale

fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v).replace('.', ',')
fun fmtScore(v: Double): String = String.format(Locale.US, "%.0f", v)

@Composable
fun QCard(
    modifier: Modifier = Modifier,
    padding: Int = 16,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val base = modifier
        .fillMaxWidth()
        .background(Q.surface, RoundedCornerShape(8.dp))
        .border(1.dp, Q.border, RoundedCornerShape(8.dp))
    Box(if (onClick != null) base.clickable { onClick() } else base) {
        Column(Modifier.padding(padding.dp)) { content() }
    }
}

enum class Tone { POSITIVE, NEGATIVE, WARNING, NEUTRAL, DATA }

@Composable
fun StatusPill(text: String, tone: Tone) {
    val (bg, ink) = when (tone) {
        Tone.POSITIVE -> Q.posBg to Q.posInk
        Tone.NEGATIVE -> Q.negBg to Q.negInk
        Tone.WARNING -> Q.warnBg to Q.warnInk
        Tone.NEUTRAL -> Q.neutralBg to Q.neutralInk
        Tone.DATA -> Q.dataBg to Q.dataInk
    }
    Box(
        Modifier
            .background(bg, RoundedCornerShape(4.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(text, fontSize = 11.sp, lineHeight = 14.sp, color = ink, maxLines = 1)
    }
}

data class QStat(val label: String, val value: String, val unit: String? = null)

@Composable
fun StatStrip(stats: List<QStat>, columns: Int = stats.size) {
    QCard(padding = 0) {
        Column {
            stats.chunked(columns).forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth().heightIn(min = 68.dp)) {
                    row.forEachIndexed { index, stat ->
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(stat.label, fontSize = 12.sp, lineHeight = 16.sp, color = Q.muted)
                            Spacer(Modifier.height(3.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    stat.value,
                                    fontFamily = GeistMono,
                                    fontSize = 24.sp,
                                    lineHeight = 28.sp,
                                    color = Q.text,
                                )
                                if (stat.unit != null) {
                                    Text(
                                        " ${stat.unit}",
                                        fontSize = 12.sp,
                                        color = Q.muted,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }
                            }
                        }
                        if (index < row.size - 1) {
                            Box(Modifier.width(1.dp).height(40.dp).background(Q.rule))
                        }
                    }
                }
                if (rowIndex < stats.chunked(columns).lastIndex) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Q.rule))
                }
            }
        }
    }
}

/** The one hue goes here: the main data element of a screen. */
@Composable
fun ProgressTrack(
    ratio: Float,
    left: String? = null,
    right: String? = null,
    markerRatio: Float? = null,
) {
    val animated by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "progress-track",
    )
    Column(Modifier.fillMaxWidth()) {
        if (left != null || right != null) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (left != null) Text(left, fontSize = 12.sp, color = Q.muted, modifier = Modifier.weight(1f))
                if (right != null) Text(right, fontFamily = GeistMono, fontSize = 12.sp, color = Q.text)
            }
            Spacer(Modifier.height(6.dp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Q.raised, RoundedCornerShape(3.dp))
                .then(
                    if (markerRatio != null) Modifier.drawBehind {
                        val x = size.width * markerRatio.coerceIn(0f, 1f)
                        drawLine(
                            color = Q.ink,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    } else Modifier,
                ),
        ) {
            if (animated > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(animated)
                        .fillMaxHeight()
                        .background(QBrush.bar, RoundedCornerShape(3.dp)),
                )
            }
        }
    }
}

@Composable
fun QRow(
    title: String,
    subline: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    showChevron: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, lineHeight = 20.sp, color = Q.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subline != null) {
                Spacer(Modifier.height(2.dp))
                Text(subline, fontSize = 12.sp, lineHeight = 16.sp, color = Q.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
        if (showChevron) {
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null, tint = Q.muted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(6.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .then(if (enabled) Modifier.background(QBrush.button, shape) else Modifier),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentColor = Q.white,
            disabledContainerColor = Q.raised,
            disabledContentColor = Q.faint,
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Text(text, fontSize = 14.sp)
    }
}

/** The screen's main figure: palette gradient, white type, one data bar. */
@Composable
fun HeroScoreCard(
    label: String,
    score: String,
    letter: String,
    note: String,
    ratio: Float,
    left: String,
    right: String,
    trailing: String? = null,
    pill: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val animated by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750),
        label = "hero-score",
    )
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(QBrush.hero, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 12.sp, lineHeight = 16.sp, color = Q.raised, modifier = Modifier.weight(1f))
            if (pill != null) HeroChip(pill)
            if (trailing != null) HeroChip(trailing)
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(score, fontFamily = GeistMono, fontSize = 40.sp, lineHeight = 44.sp, color = Q.white)
            Text("  $letter", fontSize = 20.sp, lineHeight = 26.sp, color = Q.white, modifier = Modifier.padding(bottom = 6.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(note, fontSize = 12.sp, lineHeight = 17.sp, color = Q.raised)
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Q.heroTrack, RoundedCornerShape(3.dp)),
        ) {
            if (animated > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth(animated)
                        .fillMaxHeight()
                        .background(QBrush.heroBar, RoundedCornerShape(3.dp)),
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Row {
            Text(left, fontSize = 11.sp, lineHeight = 15.sp, color = Q.raised, modifier = Modifier.weight(1f))
            Text(right, fontFamily = GeistMono, fontSize = 11.sp, lineHeight = 15.sp, color = Q.white)
        }
    }
}

@Composable
private fun HeroChip(text: String) {
    Box(
        Modifier
            .background(Q.heroChip, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, fontSize = 11.sp, lineHeight = 14.sp, color = Q.white, maxLines = 1)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(44.dp),
        shape = RoundedCornerShape(6.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Q.raised, contentColor = Q.text),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Text(text, fontSize = 14.sp)
    }
}

@Composable
fun TextAction(text: String, onClick: () -> Unit, color: androidx.compose.ui.graphics.Color = Q.ink) {
    Text(
        text,
        fontSize = 13.sp,
        color = color,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 8.dp),
    )
}

@Composable
fun QField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null,
    helper: String? = null,
) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, fontSize = 12.sp, color = Q.muted)
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(Q.surface, RoundedCornerShape(6.dp))
                .border(1.dp, if (error != null) Q.negative else Q.control, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = Geist, fontSize = 14.sp, color = Q.text),
                cursorBrush = SolidColor(Q.ink),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(placeholder, fontSize = 14.sp, color = Q.faint)
                    }
                    inner()
                },
            )
        }
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(error, fontSize = 12.sp, color = Q.negative)
        } else if (helper != null) {
            Spacer(Modifier.height(4.dp))
            Text(helper, fontSize = 12.sp, color = Q.muted)
        }
    }
}

@Composable
fun EmptyFrame(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .drawBehind {
                drawRoundRect(
                    color = Q.control,
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
                    ),
                    cornerRadius = CornerRadius(8.dp.toPx()),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 13.sp, color = Q.muted)
    }
}

@Composable
fun UnderlineTabs(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            options.forEach { option ->
                val active = option == selected
                Column(
                    Modifier
                        .clickable { onSelect(option) }
                        .padding(horizontal = 14.dp),
                ) {
                    Text(
                        option,
                        fontSize = 13.sp,
                        color = if (active) Q.ink else Q.muted,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(if (active) Q.ink else Q.ground),
                    )
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Q.rule))
    }
}

/** Horizontal filter chips. Avoids the full-width dropdown with dead space. */
@Composable
fun FilterChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { option ->
            val active = option == selected
            Box(
                Modifier
                    .height(34.dp)
                    .background(if (active) Q.ink else Q.surface, RoundedCornerShape(17.dp))
                    .border(1.dp, if (active) Q.ink else Q.control, RoundedCornerShape(17.dp))
                    .clickable { onSelect(option) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    option,
                    fontSize = 12.sp,
                    color = if (active) Q.white else Q.text,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun KeyValueRow(label: String, value: String, mono: Boolean = true) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 13.sp, color = Q.muted, modifier = Modifier.weight(1f))
        Text(
            value,
            fontSize = 13.sp,
            color = Q.text,
            fontFamily = if (mono) GeistMono else FontFamily.Default,
        )
    }
}

@Composable
fun QConfirmDialog(
    title: String,
    body: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Q.surface,
        shape = RoundedCornerShape(12.dp),
        title = { Text(title, fontSize = 16.sp, color = Q.text) },
        text = { Text(body, fontSize = 14.sp, lineHeight = 20.sp, color = Q.muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, fontSize = 14.sp, color = if (danger) Q.negative else Q.ink)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", fontSize = 14.sp, color = Q.muted)
            }
        },
    )
}

/** Search input shared by every list screen. */
@Composable
fun QSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Cari",
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .background(Q.surface, RoundedCornerShape(8.dp))
            .border(1.dp, Q.control, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 13.dp),
    ) {
        if (value.isEmpty()) Text(placeholder, fontSize = 14.sp, color = Q.faint)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = TextStyle(fontFamily = Geist, fontSize = 14.sp, color = Q.text),
            cursorBrush = SolidColor(Q.ink),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Radial progress for mastery-type data. Reads at a glance next to a linear track. */
@Composable
fun ProgressRing(
    ratio: Float,
    label: String,
    sublabel: String? = null,
    size: Int = 64,
    modifier: Modifier = Modifier,
) {
    val animated by animateFloatAsState(
        targetValue = ratio.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750),
        label = "progress-ring",
    )
    Box(modifier.size(size.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = this.size.minDimension * 0.10f
            val diameter = this.size.minDimension - stroke
            drawCircle(
                color = Q.raised,
                radius = diameter / 2,
                style = Stroke(stroke),
            )
            if (animated > 0f) {
                drawArc(
                    color = Q.data,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(diameter, diameter),
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontFamily = GeistMono, fontSize = (size * 0.24f).sp, color = Q.text)
            if (sublabel != null) {
                Text(sublabel, fontSize = (size * 0.15f).sp, color = Q.muted, maxLines = 1)
            }
        }
    }
}
