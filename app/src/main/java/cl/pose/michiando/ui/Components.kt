package cl.pose.michiando.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.asAndroidPath
import cl.pose.michiando.art.Sketch

enum class Ic { CLOSE, BACK, PIN, CAMERA, GALLERY, DICE, PENCIL, TRASH, PLUS, TARGET, MORE, CHECK }

private fun circle(cx: Float, cy: Float, r: Float) =
    "M${cx - r} $cy a$r $r 0 1 0 ${2 * r} 0 a$r $r 0 1 0 ${-2 * r} 0 "

private fun iconData(kind: Ic): String = when (kind) {
    Ic.CLOSE -> "M5 5 L19 19 M19 5 L5 19"
    Ic.BACK -> "M20 12 L5 12 M11 6 L5 12 L11 18"
    Ic.PIN -> "M12 21 C8 15 5 12 5 9 C5 5 8 3 12 3 C16 3 19 5 19 9 C19 12 16 15 12 21 Z " + circle(12f, 9f, 2.5f)
    Ic.CAMERA -> "M3 8 L7 8 L9 5 L15 5 L17 8 L21 8 L21 19 L3 19 Z " + circle(12f, 13f, 3.5f)
    Ic.GALLERY -> "M3 4 L21 4 L21 20 L3 20 Z M3 17 L9 11 L13 15 L16 12 L21 17 " + circle(16f, 8f, 1.5f)
    Ic.DICE -> "M4 4 L20 4 L20 20 L4 20 Z " + circle(8f, 8f, 0.8f) + circle(16f, 16f, 0.8f) + circle(12f, 12f, 0.8f) + circle(16f, 8f, 0.8f) + circle(8f, 16f, 0.8f)
    Ic.PENCIL -> "M4 20 L5 15 L16 4 L20 8 L9 19 Z M14 6 L18 10"
    Ic.TRASH -> "M5 7 L19 7 M10 7 L10 4 L14 4 L14 7 M7 7 L8 20 L16 20 L17 7 M10 11 L10 17 M14 11 L14 17"
    Ic.PLUS -> "M12 5 L12 19 M5 12 L19 12"
    Ic.TARGET -> circle(12f, 12f, 6f) + "M12 2 L12 6 M12 18 L12 22 M2 12 L6 12 M18 12 L22 12"
    Ic.MORE -> circle(6f, 12f, 1f) + circle(12f, 12f, 1f) + circle(18f, 12f, 1f)
    Ic.CHECK -> "M4 13 L9 18 L20 6"
}

private val iconCache = HashMap<Ic, android.graphics.Path>()

private fun iconPath(kind: Ic): android.graphics.Path = synchronized(iconCache) {
    iconCache.getOrPut(kind) {
        val raw = PathParser().parsePathString(iconData(kind)).toPath().asAndroidPath()
        Sketch.wobble(raw, kind.ordinal * 13 + 5, step = 1.2f, amp = 0.3f, overshoot = 0f)
    }
}

@Composable
fun InkIcon(kind: Ic, modifier: Modifier = Modifier, color: Color = Pal.ink, size: Dp = 24.dp, stroke: Float = 2f) {
    Canvas(modifier.size(size)) {
        val m = android.graphics.Matrix().apply { setScale(this@Canvas.size.width / 24f, this@Canvas.size.height / 24f) }
        val p = android.graphics.Path()
        iconPath(kind).transform(m, p)
        drawIntoCanvas { it.nativeCanvas.drawPath(p, Sketch.ink(color.toArgb(), stroke * density)) }
    }
}

/** Clickable without ripple; shrinks a little while pressed. */
@Composable
fun Modifier.press(onClick: () -> Unit, enabled: Boolean = true): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.94f else 1f, spring(stiffness = 900f), label = "press")
    return this
        .scale(s)
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = true,
    icon: Ic? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
) {
    val bg = if (filled) Pal.ink else Pal.card
    val fg = if (filled) Pal.card else Pal.ink
    Row(
        modifier = modifier
            .height(height)
            .tactile(onClick, Ink.pill, fill = if (enabled) bg else bg.copy(alpha = 0.4f), border = if (enabled) Pal.ink else Pal.muted, enabled = enabled)
            .padding(horizontal = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            InkIcon(icon, color = fg, size = 22.dp)
            Spacer(Modifier.width(10.dp))
        }
        Text(text, style = Type.monoBold.copy(fontSize = 18.sp, color = fg))
    }
}

/** Round hand-inked action button (back, trash, edit, gallery, camera). */
@Composable
fun RoundIconButton(kind: Ic, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 46.dp, filled: Boolean = false) {
    val shape = remember(kind) { InkShape(null, seed = kind.ordinal + 5, wobble = 0.5.dp) }
    Box(
        modifier
            .size(size)
            .tactile(onClick, shape, fill = if (filled) Pal.ink else Pal.card, shadowX = 1.5.dp, shadowY = 1.5.dp),
        contentAlignment = Alignment.Center,
    ) {
        InkIcon(kind, color = if (filled) Pal.card else Pal.ink, size = size * 0.48f)
    }
}

/** Text with a lime marker swipe behind it (like the callejear stats). */
@Composable
fun Highlight(text: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = Pal.lime) {
    Text(
        text,
        style = style,
        modifier = modifier.drawBehind {
            val h = size.height
            drawRect(color, topLeft = Offset(-4.dp.toPx(), h * 0.42f), size = Size(size.width + 8.dp.toPx(), h * 0.46f))
        },
    )
}

@Composable
fun SegmentedTabs(items: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        items.forEachIndexed { i, label ->
            val on = i == selected
            val shape = remember(i) { InkShape(null, seed = 11 + i * 3, wobble = 0.8.dp) }
            Box(
                Modifier
                    .tactile(
                        { onSelect(i) },
                        shape,
                        fill = if (on) Pal.ink else Color.Transparent,
                        border = if (on) Pal.ink else null,
                        shadowAlpha = 0f,
                    )
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = Type.mono.copy(fontSize = 16.sp, color = if (on) Pal.card else Pal.muted))
            }
        }
    }
}

/** Paper card: 1.5dp organic ink border, crisp 2dp offset shadow, no blur. */
@Composable
fun Card(modifier: Modifier = Modifier, radius: Dp = 14.dp, content: @Composable () -> Unit) {
    val shape = remember(radius) { if (radius == 14.dp) Ink.card else InkShape(radius, seed = radius.value.toInt()) }
    Box(modifier.inkSurface(shape, clip = true)) { content() }
}

/** A little polaroid print: thin ink frame, inner photo window, hard offset shadow. */
@Composable
fun Polaroid(
    image: ImageBitmap?,
    modifier: Modifier = Modifier,
    caption: String? = null,
    tilt: Float = 0f,
    captionStyle: TextStyle = Type.handSmall.copy(fontSize = 16.sp),
    pad: Dp = 6.dp,
) {
    Column(
        modifier
            .rotate(tilt)
            .inkSurface(Ink.photo, borderWidth = 1.dp, shadowX = 2.dp, shadowY = 3.dp, shadowAlpha = Ink.PRESS_SHADOW)
            .padding(start = pad, end = pad, top = pad, bottom = if (caption != null) 2.dp else pad * 2.6f),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.8f)
                .background(Pal.line)
                .border(0.75.dp, Pal.ink.copy(alpha = 0.7f)),
        ) {
            if (image != null) {
                Image(image, null, Modifier.fillMaxSize().padding(0.75.dp), contentScale = ContentScale.Crop)
            }
        }
        if (caption != null) {
            Text(
                caption,
                style = captionStyle,
                maxLines = 1,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            )
        }
    }
}
