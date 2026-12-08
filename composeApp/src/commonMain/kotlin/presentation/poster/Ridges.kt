package presentation.poster

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * A mountain range drawn the litho way: a flat silhouette, and a band of a second ink
 * under the crest wherever the crest rises above the snow line.
 *
 * Points are (x, y) in 0..1 of the band the range is drawn into.
 */
class Range(private val points: List<Pair<Float, Float>>) {

    fun yAt(x: Float): Float {
        val i = points.indexOfLast { it.first <= x }.coerceIn(0, points.size - 2)
        val (x0, y0) = points[i]
        val (x1, y1) = points[i + 1]
        val t = if (x1 == x0) 0f else ((x - x0) / (x1 - x0)).coerceIn(0f, 1f)
        return y0 + (y1 - y0) * t
    }

    fun silhouette(left: Float, top: Float, width: Float, height: Float, bottom: Float): Path = Path().apply {
        moveTo(left, bottom)
        points.forEach { (x, y) -> lineTo(left + x * width, top + y * height) }
        lineTo(left + width, bottom)
        close()
    }

    /** The band under the crest, deepest at the summits, gone below [snowLine]. */
    fun crestBand(left: Float, top: Float, width: Float, height: Float, snowLine: Float, depth: Float): Path {
        val samples = 160
        val upper = (0..samples).map { i ->
            val x = i / samples.toFloat()
            Offset(left + x * width, top + yAt(x) * height)
        }
        val lower = (0..samples).map { i ->
            val x = i / samples.toFloat()
            val y = yAt(x)
            val above = max(0f, snowLine - y)
            // A jagged lower edge, like snow lying in gullies.
            val jag = if (above > 0f) (sin(x * 97f) * 0.5f + sin(x * 211f) * 0.5f) * 0.012f else 0f
            Offset(left + x * width, top + (y + above * depth + jag.coerceAtLeast(-above * depth)) * height)
        }
        return Path().apply {
            moveTo(upper.first().x, upper.first().y)
            upper.forEach { lineTo(it.x, it.y) }
            lower.asReversed().forEach { lineTo(it.x, it.y) }
            close()
        }
    }
}

/** The Val di Sole as the poster draws it: a far range, a nearer shoulder, and the slope we stand on. */
object ValDiSole {
    val far = Range(
        listOf(
            0f to 0.42f, 0.06f to 0.30f, 0.11f to 0.36f, 0.19f to 0.10f, 0.25f to 0.22f, 0.31f to 0.16f,
            0.38f to 0.34f, 0.46f to 0.20f, 0.52f to 0.26f, 0.60f to 0.04f, 0.67f to 0.20f, 0.73f to 0.14f,
            0.80f to 0.30f, 0.88f to 0.12f, 0.94f to 0.24f, 1f to 0.18f,
        )
    )
    val shoulder = Range(
        listOf(
            0f to 0.52f, 0.10f to 0.45f, 0.22f to 0.55f, 0.34f to 0.47f, 0.47f to 0.58f, 0.58f to 0.53f,
            0.70f to 0.62f, 0.82f to 0.50f, 0.92f to 0.56f, 1f to 0.49f,
        )
    )
    val slope = Range(
        listOf(0f to 0.70f, 0.16f to 0.66f, 0.38f to 0.76f, 0.60f to 0.71f, 0.82f to 0.80f, 1f to 0.74f)
    )

    /** Smaller, gentler profiles for the section edges, so the page walks down the valley. */
    fun edge(seed: Int): Range {
        val r = Random(seed)
        val n = 9
        return Range((0..n).map { i -> (i / n.toFloat()) to (0.25f + r.nextFloat() * 0.6f) })
    }
}

/** Spatter grain on a printed sky: two inks, scattered, deterministic. */
fun DrawScope.spatter(colorA: Color, colorB: Color, top: Float, bottom: Float, seed: Int = 7) {
    val r = Random(seed)
    val area = size.width * (bottom - top)
    val count = (area / 90f).toInt().coerceIn(600, 16000)
    // Spatter falls in drifts: dense patches and open sky, dots of three sizes.
    val drifts = List(6) { Offset(r.nextFloat() * size.width, top + r.nextFloat() * (bottom - top)) }
    val fine = ArrayList<Offset>(count)
    val mid = ArrayList<Offset>(count / 3)
    val coarse = ArrayList<Offset>(count / 12)
    repeat(count) {
        val p = if (r.nextFloat() < 0.55f) {
            val d = drifts[r.nextInt(drifts.size)]
            val radius = size.width * 0.22f * kotlin.math.sqrt(r.nextFloat())
            val a = r.nextFloat() * 6.2832f
            Offset(d.x + radius * kotlin.math.cos(a), d.y + radius * 0.6f * kotlin.math.sin(a))
        } else {
            Offset(r.nextFloat() * size.width, top + r.nextFloat() * (bottom - top))
        }
        if (p.y < top || p.y > bottom) return@repeat
        when {
            it % 12 == 0 -> coarse.add(p)
            it % 3 == 0 -> mid.add(p)
            else -> fine.add(p)
        }
    }
    drawPoints(fine, PointMode.Points, colorA, strokeWidth = 1.1f, cap = StrokeCap.Round)
    drawPoints(mid, PointMode.Points, colorB, strokeWidth = 1.9f, cap = StrokeCap.Round)
    drawPoints(coarse, PointMode.Points, colorA, strokeWidth = 3.0f, cap = StrokeCap.Round)
}

/** A stand of firs: stacked triangles on the near slope, in overprint. */
fun DrawScope.firs(color: Color, baseY: (Float) -> Float, xs: List<Float>, height: Float) {
    xs.forEachIndexed { i, fx ->
        val x = fx * size.width
        val h = height * (0.75f + (i % 3) * 0.15f)
        val w = h * 0.42f
        val base = baseY(fx) + h * 0.95f
        val path = Path().apply {
            for (tier in 0 until 3) {
                val tb = base - tier * h * 0.28f
                val tw = w * (1f - tier * 0.22f)
                moveTo(x - tw / 2, tb)
                lineTo(x, tb - h * 0.52f)
                lineTo(x + tw / 2, tb)
                close()
            }
        }
        drawPath(path, color)
    }
}
