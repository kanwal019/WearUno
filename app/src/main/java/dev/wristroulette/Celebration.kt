package dev.wristroulette

import kotlin.math.PI
import kotlin.math.sin

/** Normalized time from landing (0) to the resting winner screen (1). */
internal object Celebration {
    // Two soft pulses in the first half, then keep the winning colour steady.
    fun pulse(t: Float): Float {
        if (t >= .5f) return 0f
        val wave = sin(4 * PI * t).toFloat()
        return wave * wave
    }

    fun labelScale(t: Float): Float {
        val remaining = 1f - (t / .3f).coerceIn(0f, 1f)
        return 1f - .24f * remaining * remaining * remaining
    }

    fun starProgress(t: Float, delay: Float) = ((t - delay) / .75f).coerceIn(0f, 1f)
}
