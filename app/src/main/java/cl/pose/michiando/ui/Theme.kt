package cl.pose.michiando.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import cl.pose.michiando.R

/** Tokens from design-handoff/DESIGN.md. */
object Pal {
    val paper = Color(0xFFF3EFE4) // --bg-paper
    val card = Color(0xFFFAF7F0) // --surface-card
    val ink = Color(0xFF1A1A18) // --ink-primary
    val muted = Color(0xFF6E6A60) // --ink-muted
    val hairline = Color(0xFFD8D1C2) // --ink-hairline
    val line = Color(0xFFE4DDCF) // photo placeholder
    val lime = Color(0xFFD9E88C) // --accent-lime
    val pink = Color(0xFFD85A6A) // --riso-pink
    val blue = Color(0xFF2E4A9E) // --riso-blue
    val teal = Color(0xFF1E6B66)
    val peach = Color(0xFFF4B997)
    val yellow = Color(0xFFF6C930)
}

val Mono = FontFamily(
    Font(R.font.courier_prime_regular, FontWeight.Normal),
    Font(R.font.courier_prime_bold, FontWeight.Bold),
)

val Hand = FontFamily(Font(R.font.covered_by_your_grace, FontWeight.Normal))

object Type {
    val mono = TextStyle(fontFamily = Mono, fontSize = 15.sp, color = Pal.ink, letterSpacing = 0.2.sp)
    val monoSmall = TextStyle(fontFamily = Mono, fontSize = 12.sp, color = Pal.muted, letterSpacing = 0.3.sp)
    val monoBold = TextStyle(fontFamily = Mono, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Pal.ink)
    /** Card titles: bold mono 13–14sp. */
    val cardTitle = TextStyle(fontFamily = Mono, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = Pal.ink)
    /** Key-value rows: 13sp, line-height 1.45. */
    val row = TextStyle(fontFamily = Mono, fontSize = 13.sp, lineHeight = 18.8.sp, color = Pal.ink)
    val rowKey = row.copy(color = Pal.muted)
    val big = TextStyle(fontFamily = Mono, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Pal.ink)
    val hand = TextStyle(fontFamily = Hand, fontSize = 30.sp, color = Pal.ink, lineHeight = 33.sp)
    val handBig = TextStyle(fontFamily = Hand, fontSize = 42.sp, color = Pal.ink, lineHeight = 44.sp)
    val handSmall = TextStyle(fontFamily = Hand, fontSize = 22.sp, color = Pal.ink, lineHeight = 25.sp)
    /** Cat names in album & profile: 24–28sp script, line-height 1.1. */
    val catName = TextStyle(fontFamily = Hand, fontSize = 26.sp, color = Pal.ink, lineHeight = 28.6.sp)
}

@Composable
fun MichiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Pal.ink,
            onPrimary = Pal.card,
            background = Pal.paper,
            onBackground = Pal.ink,
            surface = Pal.card,
            onSurface = Pal.ink,
        ),
        content = content,
    )
}
