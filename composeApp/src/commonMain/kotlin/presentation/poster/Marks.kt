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
enum class Mark { ArrowRight, ChevronLeft, ChevronRight, Minus, Plus, Star, Close }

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
