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

object Pal {
    val paper = Color(0xFFF4EFE4)
    val card = Color(0xFFFBF8F1)
    val ink = Color(0xFF1D1C1A)
    val muted = Color(0xFF8C8577)
    val line = Color(0xFFDDD5C5)
    val lime = Color(0xFFCFDD6B)
    val pink = Color(0xFFE0475E)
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
    val big = TextStyle(fontFamily = Mono, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Pal.ink)
    val hand = TextStyle(fontFamily = Hand, fontSize = 30.sp, color = Pal.ink, lineHeight = 34.sp)
    val handBig = TextStyle(fontFamily = Hand, fontSize = 42.sp, color = Pal.ink, lineHeight = 46.sp)
    val handSmall = TextStyle(fontFamily = Hand, fontSize = 22.sp, color = Pal.ink, lineHeight = 26.sp)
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
