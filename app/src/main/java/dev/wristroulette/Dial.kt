package dev.wristroulette

import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin

internal val wheelColors = listOf(
    Color(0xff61f7a4), Color(0xffff7817), Color(0xffb989fa), Color(0xffffdc10),
    Color(0xff51baf8), Color(0xffff6479), Color(0xffbfea66), Color(0xff809aff)
)

// Inset the two arcs by the same pixel distance to keep the gaps parallel.
// A rounded stroke expands this inset shape to the final segment outline.
private fun segment(radius: Float, sweep: Float, corner: Float): Path {
    val outer = radius - corner
    val inner = radius * .577f + corner
    val inset = corner + radius * .016f
    fun trim(r: Float) = Math.toDegrees(asin((inset / r).toDouble())).toFloat()
    val a = trim(outer)
    val b = trim(inner)
    return Path().apply {
        arcTo(-outer, -outer, outer, outer, a, sweep - 2 * a, true)
        arcTo(-inner, -inner, inner, inner, sweep - b, 2 * b - sweep, false)
        close()
    }
}

@Composable
internal fun Dial(
    players: List<Int>,
    labels: List<String>,
    colors: List<Color>,
    winner: Int,
    spinning: Boolean,
    celebration: State<Float>?,
    rotation: () -> Double
) {
    Spacer(Modifier.fillMaxSize().drawWithCache {
        val radius = size.minDimension * .48f
        val sweep = 360f / players.size
        val corner = radius * .045f
        val wedge = segment(radius, sweep, corner)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL_AND_STROKE
            strokeWidth = corner * 2
            strokeJoin = Paint.Join.ROUND
        }
        val number = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
            textSize = radius * .285f
        }
        val baseSize = number.textSize
        val widths = labels.map { number.measureText(it) }
        val pointer = Path().apply {
            moveTo(-radius * .075f, -radius * 1.01f)
            lineTo(radius * .075f, -radius * 1.01f)
            lineTo(0f, -radius * .903f)
            close()
        }
        val accent = Paint(Paint.ANTI_ALIAS_FLAG)
        val sparkle = Path().apply {
            moveTo(0f, -1f)
            quadTo(.12f, -.12f, 1f, 0f)
            quadTo(.12f, .12f, 0f, 1f)
            quadTo(-.12f, .12f, -1f, 0f)
            quadTo(-.12f, -.12f, 0f, -1f)
        }

        onDrawBehind {
            val offset = rotation().toFloat() - 90f
            val time = celebration?.value ?: 1f
            val pulse = Celebration.pulse(time)
            val canvas = drawContext.canvas.nativeCanvas
            canvas.save()
            canvas.translate(size.width / 2, size.height / 2)
            players.forEachIndexed { i, player ->
                val start = offset + i * sweep
                val selected = winner == player
                val color = colors[player - 1]
                fill.color = when {
                    selected && pulse > 0f -> lerp(color, Color.White, .44f * pulse).toArgb()
                    else -> color.toArgb()
                }
                if (winner != 0 && !selected) fill.alpha = 145
                canvas.save()
                canvas.rotate(start)
                if (selected) {
                    val scale = 1f + .022f * pulse
                    canvas.scale(scale, scale)
                }
                canvas.drawPath(wedge, fill)
                canvas.restore()

                val angle = Math.toRadians((start + sweep / 2).toDouble())
                val distance = radius * .75f
                val label = labels[player - 1]
                val x = cos(angle).toFloat()
                val y = sin(angle).toFloat()
                // Limit the projected width of two letters along the radius at the sides.
                val width = widths[player - 1]
                val radialWidth = width * kotlin.math.abs(x) + baseSize * .75f * kotlin.math.abs(y)
                val scale = if (label.length == 1) 1f else minOf(
                    1f, radius * .43f / width, radius * .32f / radialWidth
                )
                number.textSize = baseSize * scale
                val baseline = -(number.ascent() + number.descent()) / 2
                canvas.drawText(label, distance * x, distance * y + baseline, number)
            }
            if (spinning) {
                accent.color = colors.first().toArgb()
                accent.style = Paint.Style.STROKE
                accent.strokeCap = Paint.Cap.ROUND
                accent.strokeWidth = radius * .015f
                val edge = radius * 1.02f
                repeat(3) {
                    canvas.drawArc(-edge, -edge, edge, edge, offset + it * 120, 32f, false, accent)
                }
            } else if (winner > 0 && celebration != null) {
                accent.color = colors[winner - 1].toArgb()
                fun star(x: Float, y: Float, size: Float, delay: Float) {
                    val progress = Celebration.starProgress(time, delay)
                    if (progress == 0f) return
                    val burst = sin(PI * progress).toFloat()
                    val scale = radius * size * (progress + .92f * burst)
                    canvas.save()
                    canvas.translate(x * radius * (.7f + .3f * progress), y * radius)
                    canvas.rotate((1f - progress) * (if (x < 0) -70f else 70f))
                    canvas.scale(scale, scale)
                    canvas.drawPath(sparkle, accent)
                    canvas.restore()
                }
                star(-.15f, -.44f, .055f, 0f)
                star(.16f, -.42f, .039f, .16f)
                star(-.32f, .16f, .036f, .25f)
                star(.32f, .16f, .045f, .08f)
            }
            accent.color = android.graphics.Color.BLACK
            accent.style = Paint.Style.FILL_AND_STROKE
            accent.strokeJoin = Paint.Join.ROUND
            accent.strokeWidth = radius * .038f
            canvas.drawPath(pointer, accent)
            accent.style = Paint.Style.FILL
            accent.color = android.graphics.Color.WHITE
            canvas.drawPath(pointer, accent)
            canvas.restore()
        }
    })
}
