package cl.pose.michiando.ui

import android.graphics.BitmapShader
import android.graphics.Matrix
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cl.pose.michiando.R
import cl.pose.michiando.art.Sketch
import kotlin.math.max
import kotlin.math.min

/**
 * Hand-inked container shape: slightly asymmetric elliptical corners plus a barely-there wobble,
 * like `border-radius: 14px 12px 15px 11px / 12px 15px 11px 14px` drawn with a pen.
 * [radius] null = pill / circle.
 */
class InkShape(
    private val radius: Dp?,
    private val seed: Int = 0,
    private val wobble: Dp = 0.45.dp,
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val d = density.density
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Rectangle(androidx.compose.ui.geometry.Rect(0f, 0f, w, h))
        val cap = min(w, h) / 2f
        val radii = FloatArray(8)
        val shift = ((seed % 4) + 4) % 4
        if (radius == null) {
            for (i in 0 until 4) {
                val k = PILL_X[(i + shift) % 4]
                radii[i * 2] = cap * k
                radii[i * 2 + 1] = cap
            }
        } else {
            val r = radius.value * d
            for (i in 0 until 8) radii[i] = min(cap, r * CORNER[(i + shift * 2) % 8])
        }
        val base = android.graphics.Path().apply {
            addRoundRect(RectF(0f, 0f, w, h), radii, android.graphics.Path.Direction.CW)
        }
        val amp = wobble.value * d
        val path = if (amp > 0.05f) Sketch.wobble(base, seed * 7 + 3, step = max(3f, 5f * d), amp = amp, overshoot = 0f) else base
        return Outline.Generic(path.asComposePath())
    }

    private companion object {
        // x/y radius multipliers for tl, tr, br, bl
        val CORNER = floatArrayOf(1.0f, 0.86f, 0.86f, 1.07f, 1.07f, 0.8f, 0.8f, 1.0f)
        val PILL_X = floatArrayOf(0.92f, 1.0f, 0.86f, 0.97f)
    }
}

object Ink {
    val card = InkShape(14.dp, seed = 1)
    val pill = InkShape(null, seed = 2, wobble = 0.7.dp)
    val photo = InkShape(2.dp, seed = 3, wobble = 0.3.dp)

    /** Cards: 2dp 2dp hard shadow at 14%. */
    const val CARD_SHADOW = 0.14f

    /** Buttons & polaroids: 2dp 3dp hard shadow at 22%. */
    const val PRESS_SHADOW = 0.22f
}

private fun Outline.path(): Path = when (this) {
    is Outline.Generic -> path
    is Outline.Rectangle -> Path().apply { addRect(rect) }
    is Outline.Rounded -> Path().apply { addRoundRect(roundRect) }
}

/**
 * Fill + 1.5dp ink border + crisp offset ink shadow (no blur). The border is drawn on top of the
 * content so it stays crisp; set [clip] to keep children (photos, maps) inside the shape.
 */
fun Modifier.inkSurface(
    shape: InkShape = Ink.card,
    fill: Color = Pal.card,
    border: Color? = Pal.ink,
    borderWidth: Dp = 1.5.dp,
    shadowX: Dp = 2.dp,
    shadowY: Dp = 2.dp,
    shadowAlpha: Float = Ink.CARD_SHADOW,
    clip: Boolean = false,
): Modifier = drawWithCache {
    val path = shape.createOutline(size, layoutDirection, this).path()
    val sx = shadowX.toPx()
    val sy = shadowY.toPx()
    val stroke = Stroke(width = borderWidth.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val shadowColor = Pal.ink.copy(alpha = shadowAlpha)
    onDrawWithContent {
        if (shadowAlpha > 0f && (sx != 0f || sy != 0f)) {
            translate(sx, sy) { drawPath(path, shadowColor) }
        }
        if (fill.alpha > 0f) drawPath(path, fill)
        if (clip) {
            val c = drawContext.canvas
            c.save()
            c.clipPath(path)
            drawContent()
            c.restore()
        } else {
            drawContent()
        }
        if (border != null) drawPath(path, border, style = stroke)
    }
}

/**
 * A tactile ink button surface: pressing shifts it 1dp down-right and the offset shadow collapses,
 * like pushing a rubber stamp.
 */
@Composable
fun Modifier.tactile(
    onClick: () -> Unit,
    shape: InkShape,
    fill: Color = Pal.card,
    border: Color? = Pal.ink,
    enabled: Boolean = true,
    shadowX: Dp = 2.dp,
    shadowY: Dp = 3.dp,
    shadowAlpha: Float = Ink.PRESS_SHADOW,
): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val down = pressed && enabled
    val shift = if (down) 1.dp else 0.dp
    return this
        .offset(shift, shift)
        .inkSurface(
            shape = shape,
            fill = fill,
            border = border,
            shadowX = shadowX,
            shadowY = shadowY,
            shadowAlpha = if (down || !enabled) 0f else shadowAlpha,
        )
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

/** Subtle recycled-paper grain laid over everything (never intercepts touches). */
@Composable
fun Modifier.paperGrain(alpha: Float = 1f): Modifier {
    val img = ImageBitmap.imageResource(R.drawable.paper_grain)
    val d = LocalDensity.current.density
    val brush = remember(img, d) {
        val shader = BitmapShader(img.asAndroidBitmap(), Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        val k = max(1f, d / 2f)
        shader.setLocalMatrix(Matrix().apply { setScale(k, k) })
        ShaderBrush(shader)
    }
    return drawWithContent {
        drawContent()
        drawRect(brush, alpha = alpha)
    }
}

/** 1dp dotted hairline, for id-card rows. */
@Composable
fun DottedRule(modifier: Modifier = Modifier, color: Color = Pal.hairline) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        val y = size.height / 2f
        drawLine(
            color,
            Offset(0f, y),
            Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(0.1f, 3.dp.toPx())),
        )
    }
}
