package presentation.poster

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The poster's few drawn marks, all in one 2dp square-ended stroke. */
enum class Mark { ArrowRight, ChevronLeft, ChevronRight, Minus, Plus, Star, Close, Snowflake, Sun }

@Composable
fun MarkIcon(mark: Mark, color: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val w = 2.dp.toPx().coerceAtLeast(s * 0.1f)
        val stroke = Stroke(width = w, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        fun p(x: Float, y: Float) = Offset(x * s, y * s)
        when (mark) {
            Mark.ArrowRight -> {
                drawLine(color, p(0.08f, 0.5f), p(0.86f, 0.5f), w, StrokeCap.Square)
                drawPath(Path().apply { moveTo(0.56f * s, 0.2f * s); lineTo(0.88f * s, 0.5f * s); lineTo(0.56f * s, 0.8f * s) }, color, style = stroke)
            }
            Mark.ChevronLeft -> drawPath(Path().apply { moveTo(0.64f * s, 0.16f * s); lineTo(0.3f * s, 0.5f * s); lineTo(0.64f * s, 0.84f * s) }, color, style = stroke)
            Mark.ChevronRight -> drawPath(Path().apply { moveTo(0.36f * s, 0.16f * s); lineTo(0.7f * s, 0.5f * s); lineTo(0.36f * s, 0.84f * s) }, color, style = stroke)
            Mark.Minus -> drawLine(color, p(0.2f, 0.5f), p(0.8f, 0.5f), w, StrokeCap.Square)
            Mark.Plus -> {
                drawLine(color, p(0.2f, 0.5f), p(0.8f, 0.5f), w, StrokeCap.Square)
                drawLine(color, p(0.5f, 0.2f), p(0.5f, 0.8f), w, StrokeCap.Square)
            }
            Mark.Close -> {
                drawLine(color, p(0.22f, 0.22f), p(0.78f, 0.78f), w, StrokeCap.Square)
                drawLine(color, p(0.78f, 0.22f), p(0.22f, 0.78f), w, StrokeCap.Square)
            }
            Mark.Snowflake -> {
                // Three strokes through the centre make six arms; each arm ends in a small fork.
                for (i in 0 until 6) {
                    val a = i * PI / 3 - PI / 2
                    fun at(r: Float, da: Double = 0.0) = Offset(
                        (0.5f + r * cos(a + da).toFloat()) * s,
                        (0.5f + r * sin(a + da).toFloat()) * s,
                    )
                    drawLine(color, at(0f), at(0.46f), w, StrokeCap.Square)
                    drawLine(color, at(0.3f), at(0.44f, 0.42), w * 0.8f, StrokeCap.Square)
                    drawLine(color, at(0.3f), at(0.44f, -0.42), w * 0.8f, StrokeCap.Square)
                }
            }
            Mark.Sun -> {
                drawCircle(color, radius = 0.19f * s, center = p(0.5f, 0.5f), style = stroke)
                for (i in 0 until 8) {
                    val a = i * PI / 4
                    val c = cos(a).toFloat()
                    val n = sin(a).toFloat()
                    drawLine(color, p(0.5f + 0.33f * c, 0.5f + 0.33f * n), p(0.5f + 0.46f * c, 0.5f + 0.46f * n), w, StrokeCap.Square)
                }
            }
            Mark.Star -> {
                val path = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) 0.5f else 0.21f
                    val a = -PI / 2 + i * PI / 5
                    val x = (0.5f + r * cos(a).toFloat()) * s
                    val y = (0.53f + r * sin(a).toFloat()) * s
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color)
            }
        }
    }
}
