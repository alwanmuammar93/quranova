package id.quranova.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.quranova.app.R

// Six-colour palette, mapped to roles: off-white ground, sage paper cards, deep
// green ink, emerald as the single data hue. Gradients are built only from the
// palette stops and sit on accent surfaces (hero, primary button, bars).
object Q {
    val ground = Color(0xFFFAFAFF)
    val surface = Color(0xFFF2F8EE)
    val raised = Color(0xFFDBEEE2)
    val border = Color(0xFFD7E5D6)
    val rule = Color(0xFFE4EFE2)
    val control = Color(0xFFBFD5C3)
    val text = Color(0xFF094C2C)
    val muted = Color(0xFF4E6E5B)
    val faint = Color(0xFF57715F)
    val ink = Color(0xFF094C2C)

    // The one hue: only on the main data element of a screen.
    val data = Color(0xFF0E9C66)
    val soft = Color(0xFF35AB7C)

    val positive = Color(0xFF094C2C)
    val negative = Color(0xFF8A1F1B)
    val warning = Color(0xFF7A5310)

    val posBg = Color(0xFFDBEEE2)
    val posInk = Color(0xFF094C2C)
    val negBg = Color(0xFFFBEAE9)
    val negInk = Color(0xFF8A1F1B)
    val warnBg = Color(0xFFFAF1DC)
    val warnInk = Color(0xFF7A5310)
    val neutralBg = Color(0xFFE4EFE2)
    val neutralInk = Color(0xFF3E5A4A)
    val dataBg = Color(0xFFDBEEE2)
    val dataInk = Color(0xFF094C2C)

    val white = Color(0xFFFAFAFF)
    val heroChip = Color(0x24FAFAFF)
    val heroTrack = Color(0x38FAFAFF)

    // Gradient ends, interpolated between deep green and emerald.
    val heroEnd = Color(0xFF0B7A4E)
    val buttonEnd = Color(0xFF0B6B45)
}

object QBrush {
    val hero = Brush.linearGradient(listOf(Q.ink, Q.heroEnd))
    val button = Brush.verticalGradient(listOf(Q.ink, Q.buttonEnd))
    val bar = Brush.horizontalGradient(listOf(Q.soft, Q.data, Q.ink))
    val heroBar = Brush.horizontalGradient(listOf(Q.raised, Q.soft))
    val cover = Brush.linearGradient(listOf(Q.ink, Q.data))
}

val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_bold, FontWeight.Bold),
)

val GeistMono = FontFamily(
    Font(R.font.geist_mono_regular, FontWeight.Normal),
    Font(R.font.geist_mono_medium, FontWeight.Medium),
)

// App type: 12 / 14 / 16 / 22 / 28. Sentence case, tracking 0.
val QTypography = Typography(
    displayLarge = TextStyle(fontFamily = GeistMono, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Normal),
    displayMedium = TextStyle(fontFamily = GeistMono, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Normal),
    headlineMedium = TextStyle(fontFamily = Geist, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium),
    headlineSmall = TextStyle(fontFamily = Geist, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium),
    titleMedium = TextStyle(fontFamily = Geist, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    titleSmall = TextStyle(fontFamily = Geist, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontFamily = Geist, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontFamily = Geist, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = Geist, fontSize = 12.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontFamily = Geist, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontFamily = Geist, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = Geist, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium),
)

val QShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

private val QScheme = lightColorScheme(
    primary = Q.ink,
    onPrimary = Q.white,
    secondary = Q.raised,
    onSecondary = Q.text,
    background = Q.ground,
    onBackground = Q.text,
    surface = Q.surface,
    onSurface = Q.text,
    surfaceVariant = Q.raised,
    onSurfaceVariant = Q.muted,
    outline = Q.control,
    outlineVariant = Q.border,
    error = Q.negative,
    onError = Q.white,
    scrim = Color(0x66000000),
)

@Composable
fun QTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QScheme,
        typography = QTypography,
        shapes = QShapes,
        content = content,
    )
}
