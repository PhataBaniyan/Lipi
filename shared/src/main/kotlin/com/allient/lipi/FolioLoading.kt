package com.allient.lipi

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The Lipi mark painted by a pen while the library opens: the nib runs along the script L and leaves it behind, then the
 * dot of the i lands with a ripple and breathes until the library is ready. About 1.3 s end to end; [onFinished] runs when
 * the sequence has played (at once when not [animated]), so the host can keep it on screen until then. With [animated]
 * false (the app coming back after being in the background) the finished mark is shown at once.
 */
@Composable
fun FolioLoading(message: String, modifier: Modifier = Modifier, animated: Boolean = true, onFinished: () -> Unit = {}) {
    val finished by rememberUpdatedState(onFinished)
    val stroke = remember { PathParser().parsePathString(LIPI_MARK_STROKE).toPath() }
    val measure = remember { PathMeasure().apply { setPath(stroke, false) } }
    val length = remember { measure.length }
    val piece = remember { Path() }
    val clock = remember { Animatable(if (animated) 0f else 1f) }
    LaunchedEffect(animated) {
        if (animated) clock.animateTo(1f, tween(DURATION_MS, easing = LinearEasing))
        finished()
    }
    val breathe by rememberInfiniteTransition().animateFloat(
        1f, 1.16f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
    )
    val t = clock.value
    fun span(from: Float, to: Float, easing: Easing = FastOutSlowInEasing) = easing.transform(((t - from) / (to - from)).coerceIn(0f, 1f))
    val textAlpha = span(.62f, .86f, LinearEasing)
    Column(modifier.fillMaxSize().background(FolioBrand.Paper).semantics { contentDescription = message },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Canvas(Modifier.size(168.dp)) {
            val scale = size.width / LIPI_MARK_VIEWPORT
            withTransform({ scale(scale, scale, Offset.Zero) }) {
                // The pen writes the stroke.
                val drawn = span(.03f, .68f)
                if (drawn > 0f) {
                    piece.reset()
                    measure.getSegment(0f, length * drawn, piece, true)
                    drawPath(piece, FolioBrand.Sage, style = Stroke(STROKE_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    if (drawn < 1f) {
                        val head = measure.getPosition(length * drawn)
                        drawCircle(FolioBrand.Sage.copy(alpha = .22f), 26f, head)
                        drawCircle(FolioBrand.Ink, 10f, head)
                        drawCircle(Color.White.copy(alpha = .7f), 3f, head + Offset(-2.5f, -2.5f))
                    }
                }
                // The dot of the i lands: ripple, drops and a small overshoot.
                val land = span(.68f, .86f, LinearEasing)
                if (land > 0f && t < 1f) {
                    val grow = FastOutSlowInEasing.transform(land)
                    val overshoot = if (land < .6f) grow / .6f * 1.25f else 1.25f - (land - .6f) / .4f * .25f
                    withTransform({ scale(overshoot, overshoot, Offset(LIPI_MARK_DOT_X, LIPI_MARK_DOT_Y)) }) { drawCircle(FolioBrand.Sage, LIPI_MARK_DOT_R, Offset(LIPI_MARK_DOT_X, LIPI_MARK_DOT_Y)) }
                    ripple(land)
                }
                if (t >= 1f) withTransform({ scale(breathe, breathe, Offset(LIPI_MARK_DOT_X, LIPI_MARK_DOT_Y)) }) { drawCircle(FolioBrand.Sage, LIPI_MARK_DOT_R, Offset(LIPI_MARK_DOT_X, LIPI_MARK_DOT_Y)) }
            }
        }
        Text(message, Modifier.padding(top = 26.dp).alpha(textAlpha), fontSize = 14.sp, color = FolioBrand.Muted)
    }
}

/** The ring and the ink drops thrown when the dot lands; [p] runs 0..1. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.ripple(p: Float) {
    val center = Offset(LIPI_MARK_DOT_X, LIPI_MARK_DOT_Y)
    drawCircle(FolioBrand.Sage.copy(alpha = (1f - p) * .45f), 19f + 72f * p, center, style = Stroke(3.2f))
    repeat(8) { i ->
        val angle = i * PI.toFloat() / 4f + .3f
        val distance = 34f + 62f * FastOutSlowInEasing.transform(p) * (if (i % 2 == 0) 1f else .7f)
        drawCircle(FolioBrand.Sage.copy(alpha = (1f - p)), 5.5f * (1f - p) + .8f, center + Offset(cos(angle) * distance, sin(angle) * distance))
    }
}

private const val DURATION_MS = 1300
private const val STROKE_WIDTH = 64f

// The Lipi mark, shared with the library's empty-state art (HomeSections.kt): one viewport, one path.
internal const val LIPI_MARK_VIEWPORT = 512f
internal const val LIPI_MARK_DOT_X = 382f
internal const val LIPI_MARK_DOT_Y = 188f
internal const val LIPI_MARK_DOT_R = 22f
internal const val LIPI_MARK_STROKE = "M180,150 C230,105 320,120 320,175 C320,215 260,235 240,290 C225,330 235,370 280,380 C320,390 355,370 380,340"
