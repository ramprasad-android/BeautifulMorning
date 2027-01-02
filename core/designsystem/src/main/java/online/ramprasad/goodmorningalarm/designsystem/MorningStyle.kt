package online.ramprasad.goodmorningalarm.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import online.ramprasad.goodmorningalarm.core.designsystem.R
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Cream = Color(0xFFFFF8ED)
private val Ink = Color(0xFF243B35)
private val Muted = Color(0xFF6F766C)
private val White = Color(0xFFFFFDF8)
private val Gold = Color(0xFFE7AC62)
val clockFormat = DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())
val periodFormat = DateTimeFormatter.ofPattern("a", Locale.getDefault())
val dateFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())

data class MorningTheme(
    val name: Int,
    val quote: Int,
    val top: Color,
    val horizon: Color,
    val back: Color,
    val mid: Color,
    val front: Color,
    val sun: Color,
)

val themes =
    listOf(
        MorningTheme(
            R.string.mood_0,
            R.string.mood_1,
            Color(0xFF35495A),
            Color(0xFFF0B679),
            Color(0xFFB97E76),
            Color(0xFF6D786C),
            Color(0xFF304B45),
            Color(0xFFFFE8B8),
        ),
        MorningTheme(
            R.string.mood_2,
            R.string.mood_3,
            Color(0xFF263D51),
            Color(0xFF9AB9B2),
            Color(0xFF6B8E8F),
            Color(0xFF466B70),
            Color(0xFF203F48),
            Color(0xFFF2EED3),
        ),
        MorningTheme(
            R.string.mood_4,
            R.string.mood_5,
            Color(0xFF69534F),
            Color(0xFFF0BE6B),
            Color(0xFFCA9463),
            Color(0xFF8B8050),
            Color(0xFF46583A),
            Color(0xFFFFE6AE),
        ),
        MorningTheme(
            R.string.mood_name_3,
            R.string.mood_quote_3,
            Color(0xFF612D54),
            Color(0xFFF4A5A0),
            Color(0xFFC56B89),
            Color(0xFF934668),
            Color(0xFF522942),
            Color(0xFFFFE7C6),
        ),
        MorningTheme(
            R.string.mood_name_4,
            R.string.mood_quote_4,
            Color(0xFF14395F),
            Color(0xFF87CDFA),
            Color(0xFF588AC2),
            Color(0xFF345D98),
            Color(0xFF172E54),
            Color(0xFFF9FCFF),
        ),
        MorningTheme(
            R.string.mood_name_5,
            R.string.mood_quote_5,
            Color(0xFF47386C),
            Color(0xFFD4B7F6),
            Color(0xFFA287CC),
            Color(0xFF705699),
            Color(0xFF362F5B),
            Color(0xFFFFF0CF),
        ),
        MorningTheme(
            R.string.mood_name_6,
            R.string.mood_quote_6,
            Color(0xFF075369),
            Color(0xFF72DAD3),
            Color(0xFF449BA4),
            Color(0xFF23717F),
            Color(0xFF103F56),
            Color(0xFFFFE19C),
        ),
        MorningTheme(
            R.string.mood_name_7,
            R.string.mood_quote_7,
            Color(0xFF531C31),
            Color(0xFFF78244),
            Color(0xFFCF5039),
            Color(0xFF852C35),
            Color(0xFF421E28),
            Color(0xFFFFD36A),
        ),
        MorningTheme(
            R.string.mood_name_8,
            R.string.mood_quote_8,
            Color(0xFF414B28),
            Color(0xFFE3D18D),
            Color(0xFFA7A159),
            Color(0xFF6C7738),
            Color(0xFF313F20),
            Color(0xFFFFF6BE),
        ),
        MorningTheme(
            R.string.mood_name_9,
            R.string.mood_quote_9,
            Color(0xFF101938),
            Color(0xFF656FB4),
            Color(0xFF424D90),
            Color(0xFF2A3666),
            Color(0xFF101C38),
            Color(0xFFDCE9FF),
        ),
        MorningTheme(
            R.string.mood_name_10,
            R.string.mood_quote_10,
            Color(0xFF153B31),
            Color(0xFF91BDA4),
            Color(0xFF548C77),
            Color(0xFF306453),
            Color(0xFF123D36),
            Color(0xFFFFF2CC),
        ),
        MorningTheme(
            R.string.mood_name_11,
            R.string.mood_quote_11,
            Color(0xFF803F46),
            Color(0xFFFFC49A),
            Color(0xFFD5876D),
            Color(0xFFA55B50),
            Color(0xFF5B3437),
            Color(0xFFFFF4CA),
        ),
        MorningTheme(
            R.string.mood_name_12,
            R.string.mood_quote_12,
            Color(0xFF794629),
            Color(0xFFFED18B),
            Color(0xFFE18E48),
            Color(0xFFA95932),
            Color(0xFF603326),
            Color(0xFFFFF2BC),
        ),
        MorningTheme(
            R.string.mood_name_13,
            R.string.mood_quote_13,
            Color(0xFF28465E),
            Color(0xFFB5E1EA),
            Color(0xFF78AABC),
            Color(0xFF46748B),
            Color(0xFF233C51),
            Color(0xFFF8FFFF),
        ),
        MorningTheme(
            R.string.mood_name_14,
            R.string.mood_quote_14,
            Color(0xFF462948),
            Color(0xFFE7A3C6),
            Color(0xFFB674AB),
            Color(0xFF86457C),
            Color(0xFF462340),
            Color(0xFFFFEDDC),
        ),
        MorningTheme(
            R.string.mood_name_15,
            R.string.mood_quote_15,
            Color(0xFF246361),
            Color(0xFFB3F1CE),
            Color(0xFF75B596),
            Color(0xFF3D866D),
            Color(0xFF17493E),
            Color(0xFFFFF9CA),
        ),
        MorningTheme(
            R.string.mood_name_16,
            R.string.mood_quote_16,
            Color(0xFF301E34),
            Color(0xFFE85842),
            Color(0xFF903F41),
            Color(0xFF562D39),
            Color(0xFF271D2B),
            Color(0xFFFFB253),
        ),
        MorningTheme(
            R.string.mood_name_17,
            R.string.mood_quote_17,
            Color(0xFF65421D),
            Color(0xFFFFC246),
            Color(0xFFCC842C),
            Color(0xFF905526),
            Color(0xFF482F1B),
            Color(0xFFFFF5B1),
        ),
        MorningTheme(
            R.string.mood_name_18,
            R.string.mood_quote_18,
            Color(0xFF161832),
            Color(0xFF686295),
            Color(0xFF46426D),
            Color(0xFF2B2B53),
            Color(0xFF12152F),
            Color(0xFFE2DEFF),
        ),
        MorningTheme(
            R.string.mood_name_19,
            R.string.mood_quote_19,
            Color(0xFF132846),
            Color(0xFF3CDBAC),
            Color(0xFF40889B),
            Color(0xFF295775),
            Color(0xFF112944),
            Color(0xFFD0FFEE),
        ),
    )

object MyCarBookSpacing {
    val tiny = 4.dp
    val small = 8.dp
    val medium = 12.dp
    val normal = 16.dp
    val large = 20.dp
    val extraLarge = 24.dp
    val huge = 32.dp
    val header = 36.dp
}

private val morningColors =
    lightColorScheme(
        primary = Ink,
        onPrimary = White,
        secondary = Gold,
        background = Cream,
        surface = White,
        onSurface = Ink,
        onBackground = Ink,
        onSurfaceVariant = Muted,
        secondaryContainer = Color(0xFFF5E5C9),
        tertiaryContainer = Color(0xFFFFE9CE),
        outlineVariant = Color(0xFFF0E9DC),
        surfaceVariant = Color(0xFFF0E9DB),
    )
private val morningShapes =
    Shapes(
        extraSmall = RoundedCornerShape(50),
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(20.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )
private val morningType =
    Typography().run {
        copy(
            displayLarge =
                displayLarge.copy(fontSize = 80.sp, lineHeight = 88.sp, letterSpacing = (-4).sp),
            displayMedium =
                displayMedium.copy(fontSize = 60.sp, lineHeight = 64.sp, letterSpacing = (-3).sp),
            displaySmall =
                displaySmall.copy(fontSize = 44.sp, lineHeight = 48.sp, letterSpacing = (-2).sp),
            headlineLarge = headlineLarge.copy(fontFamily = FontFamily.Serif),
            headlineSmall = headlineSmall.copy(fontFamily = FontFamily.Serif),
        )
    }

@Composable
fun MorningStyle(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = morningColors,
        shapes = morningShapes,
        typography = morningType,
        content = content,
    )
}

private val treeColor = Color(0xFF17333A)
private val shade = Color.Black
private val clear = Color.Transparent

@Composable
fun Landscape(theme: MorningTheme, index: Int, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(theme.top, theme.horizon), endY = h * .76f))
        val sun = Offset(w * (if (index < 3) .73f else .54f + (index % 5) * .07f), h * .46f)
        drawCircle(
            Brush.radialGradient(
                listOf(theme.sun.copy(alpha = .35f), clear),
                center = sun,
                radius = w * .43f,
            ),
            radius = w * .43f,
            center = sun,
        )
        drawCircle(theme.sun, radius = w * .15f, center = sun)
        // Original curved, layered silhouettes scaled to every screen.
        if (index % 3 == 1) {
            ridge(
                theme.back,
                listOf(
                    0f to .69f,
                    .14f to .49f,
                    .25f to .63f,
                    .43f to .34f,
                    .62f to .64f,
                    .8f to .43f,
                    1f to .65f,
                ),
            )
            ridge(
                theme.mid,
                listOf(
                    0f to .72f,
                    .18f to .58f,
                    .38f to .74f,
                    .61f to .52f,
                    .82f to .75f,
                    1f to .6f,
                ),
            )
        } else {
            hill(theme.back, .72f, .47f, .86f, .62f)
            hill(theme.mid, .79f, .69f, .52f, .76f)
        }
        hill(theme.front, .84f, .96f, .7f, .79f)
        if (index % 3 == 2) {
            for (i in 0..13) {
                val x = w * (i / 13f)
                val y = h * (.87f + (i % 4) * .03f)
                drawLine(
                    theme.sun.copy(alpha = .2f),
                    Offset(x, y),
                    Offset(x - w * .04f, y + h * .11f),
                    strokeWidth = w * .003f,
                )
            }
        }
        if (index % 3 == 1) {
            for (i in 0..9) {
                val x = w * (.04f + i * .055f)
                val base = h * (.92f + (i % 3) * .018f)
                val th = h * (.07f + (i % 4) * .015f)
                val tree =
                    Path().apply {
                        moveTo(x, base - th)
                        lineTo(x - th * .26f, base)
                        lineTo(x + th * .26f, base)
                        close()
                    }
                drawPath(tree, treeColor)
            }
        }
        drawRect(
            Brush.verticalGradient(
                listOf(shade.copy(alpha = .20f), clear, shade.copy(alpha = .45f)),
                endY = h,
            )
        )
    }
}

private fun DrawScope.ridge(color: Color, points: List<Pair<Float, Float>>) {
    val p =
        Path().apply {
            moveTo(0f, size.height)
            points.forEach { (x, y) -> lineTo(x * size.width, y * size.height) }
            lineTo(size.width, size.height)
            close()
        }
    drawPath(p, color)
}

private fun DrawScope.hill(color: Color, left: Float, c1: Float, c2: Float, right: Float) {
    val w = size.width
    val h = size.height
    drawPath(
        Path().apply {
            moveTo(0f, h * left)
            cubicTo(w * .33f, h * c1, w * .66f, h * c2, w, h * right)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        },
        color,
    )
}

@Preview
@Composable
private fun LandscapePreview() {
    MorningStyle { Landscape(themes.first(), 0, Modifier.size(320.dp, 240.dp)) }
}
