package dev.wristroulette

import java.io.Serializable
import kotlin.random.Random

internal const val SPIN_MS = 3_600L
internal const val RESULT_AWAKE_MS = 5_000L
internal val playerRange = 2..8

internal fun previewCount(count: Int, step: Int) = (count + step).coerceIn(playerRange)

internal data class Spin(val start: Double, val distance: Double, val startedAt: Long) : Serializable {
    fun angleAt(now: Long) = start + distance * Wheel.progress((now - startedAt) / SPIN_MS.toDouble())
}

// Save the draw with the settled results. Frame-by-frame angles are derived, never persisted.
internal data class SpinState(
    val count: Int,
    val angle: Double = -180.0 / count,
    val winner: Int = 0,
    val history: List<Int> = emptyList(),
    val pending: Spin? = null,
    val resultAt: Long? = null
) : Serializable {
    fun confirmCount(preview: Int): SpinState {
        if (preview == count || preview !in playerRange) return this
        return SpinState(preview)
    }

    fun start(now: Long, rng: Random = Random.Default): SpinState {
        if (pending != null) return this
        return copy(pending = Spin(angle, Wheel.travel(angle, count, rng), now), winner = 0, resultAt = null)
    }

    fun finish(now: Long): SpinState {
        val spin = pending ?: return this
        if (now - spin.startedAt < SPIN_MS) return this
        val landing = spin.angleAt(now).mod(360.0)
        val player = Wheel.sector(landing, count)
        return copy(angle = landing, winner = player, history = recordSpin(history, player),
            pending = null, resultAt = now)
    }
}
