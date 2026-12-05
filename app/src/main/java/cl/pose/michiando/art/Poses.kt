package cl.pose.michiando.art

import android.graphics.Matrix
import android.graphics.Path
import android.graphics.RectF
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.PathParser

/**
 * A cat silhouette used as camera viewfinder, sticker mask and garden sprite shape.
 * Paths are authored in a 200x200 box (SVG path syntax).
 */
class Pose(
    val id: String,
    val label: String,
    private val bodyData: String,
    private val detailData: List<String>,
) {
    /** Union of every sub-shape of the silhouette. */
    val body: Path by lazy {
        val pieces = bodyData.split(Regex("(?=M)")).map { it.trim() }.filter { it.isNotEmpty() }
        val out = Path()
        pieces.forEachIndexed { i, d ->
            val p = parse(d)
            if (i == 0) out.set(p) else out.op(p, Path.Op.UNION)
        }
        out
    }

    val details: Path by lazy {
        val out = Path()
        detailData.forEach { out.addPath(parse(it)) }
        out
    }

    private val sketches = HashMap<Int, Triple<Path, Path, Path>>()

    /** (fill, stroke, details) hand-drawn variants, in the 200x200 box. */
    fun sketch(variant: Int): Triple<Path, Path, Path> = synchronized(sketches) {
        sketches.getOrPut(variant) {
            val seed = id.hashCode() * 31 + variant * 7919
            Triple(
                Sketch.wobble(body, seed, step = 4f, amp = 1.4f, overshoot = 0f),
                Sketch.wobble(body, seed, step = 4f, amp = 1.4f, overshoot = 0.05f),
                Sketch.wobble(details, seed + 1, step = 4f, amp = 1.1f, overshoot = 0f),
            )
        }
    }

    companion object {
        const val BOX = 200f
        private fun parse(d: String): Path = PathParser().parsePathString(d).toPath().asAndroidPath()

        fun matrixFor(dst: RectF): Matrix = Matrix().apply {
            setRectToRect(RectF(0f, 0f, BOX, BOX), dst, Matrix.ScaleToFit.FILL)
        }

        fun transformed(src: Path, dst: RectF): Path = Path().also { src.transform(matrixFor(dst), it) }
    }
}

object Poses {
    val all: List<Pose> = listOf(
        Pose(
            "cabeza", "carita",
            "M34 116 C30 94 36 76 48 64 L46 20 L84 44 C94 41 106 41 116 44 L154 20 L152 64 C164 76 170 94 166 116 C160 150 132 168 100 168 C68 168 40 150 34 116 Z",
            emptyList(),
        ),
        Pose(
            "sentado", "sentado",
            "M74 86 C62 78 58 62 62 48 L66 14 L90 32 C96 30 104 30 110 32 L134 14 L138 48 C142 62 138 78 126 86 C140 98 150 124 150 154 C160 168 170 166 174 156 C177 148 186 148 188 158 C190 178 170 192 140 190 L62 190 C50 186 46 170 48 150 C50 124 60 100 74 86 Z",
            listOf("M88 188 C86 176 88 166 92 158", "M112 188 C114 176 112 166 108 158"),
        ),
        Pose(
            "pan", "pancito",
            "M30 104 C26 92 28 80 36 72 L34 44 L56 60 C64 58 72 58 80 60 L100 46 L100 72 C108 70 116 70 124 70 C150 70 172 84 178 106 C182 122 176 140 160 146 L52 146 C38 144 30 132 30 120 Z",
            listOf(
                "M60 146 C58 138 60 132 66 130",
                "M84 146 C84 140 86 134 92 132",
                "M160 146 C170 150 172 158 160 160 L110 160 C102 160 100 154 108 152",
            ),
        ),
        Pose(
            "caminando", "paseando",
            "M146 60 L150 26 L166 44 C172 42 180 42 186 44 L198 26 L198 60 C202 74 196 88 182 92 C172 96 160 94 152 88 C146 100 136 108 124 110 C100 116 80 116 60 110 C46 108 36 98 34 84 C32 70 36 58 48 54 C80 46 110 46 130 52 C138 52 142 56 146 60 Z " +
                "M40 66 C30 60 22 48 18 34 C16 26 24 22 28 30 C32 42 38 52 48 58 Z " +
                "M50 100 L44 160 L60 160 L68 104 Z M76 104 L80 160 L96 160 L94 104 Z " +
                "M118 104 L112 160 L128 160 L134 100 Z M140 96 L146 158 L162 158 L156 90 Z",
            emptyList(),
        ),
        Pose(
            "asomado", "asomado",
            "M50 104 C44 84 48 66 58 56 L56 18 L88 40 C96 38 104 38 112 40 L144 18 L142 56 C152 66 156 84 150 104 C148 118 142 130 134 140 L134 156 C140 158 146 164 146 172 C146 180 140 184 132 184 L68 184 C60 184 54 180 54 172 C54 164 60 158 66 156 L66 140 C58 130 52 118 50 104 Z",
            listOf("M30 186 L170 186", "M100 160 L100 184", "M76 174 L76 184", "M90 174 L90 184", "M110 174 L110 184", "M124 174 L124 184"),
        ),
        Pose(
            "espalda", "de espalda",
            "M72 84 C62 74 60 60 64 46 L62 12 L86 30 C95 27 105 27 114 30 L138 12 L136 46 C140 60 138 74 128 84 C144 98 154 126 152 156 C152 172 146 184 136 190 L64 190 C54 184 48 172 48 156 C46 126 56 98 72 84 Z " +
                "M136 190 C150 188 160 176 164 160 C168 140 168 120 176 108 C180 102 188 104 186 112 C180 124 178 142 176 160 C172 182 158 194 136 196 Z",
            listOf("M88 190 L88 172", "M112 190 L112 172"),
        ),
        Pose(
            "ovillo", "ovillo",
            "M100 52 L104 30 L122 50 C126 54 130 58 132 62 L150 46 L150 74 C164 88 170 108 166 128 C160 156 134 174 104 174 C70 174 40 154 36 124 C32 96 52 70 78 58 C84 54 92 52 100 52 Z",
            listOf("M44 138 C60 156 88 162 112 156 C128 152 140 144 146 132", "M120 96 C126 90 134 90 140 96", "M128 108 C132 104 138 104 142 108"),
        ),
    )

    fun byId(id: String?): Pose = all.firstOrNull { it.id == id } ?: all.first()
}
