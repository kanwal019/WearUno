package dev.wristroulette

import java.io.Serializable
import kotlin.random.Random

internal enum class SpinDuration(val milliseconds: Long) {
    QUICK(2_000L), STANDARD(3_600L), LONG(6_000L)
}

internal val SPIN_MS = SpinDuration.STANDARD.milliseconds
internal const val RESULT_AWAKE_MS = 5_000L
internal val playerRange = 2..8

internal fun previewCount(count: Int, step: Int) = (count + step).coerceIn(playerRange)

internal data class Spin(
    val start: Double, val distance: Double, val startedAt: Long, val duration: SpinDuration
) : Serializable {
    fun angleAt(now: Long) = start + distance * Wheel.progress((now - startedAt) / duration.milliseconds.toDouble())
}

// Keep the last draw's player numbers until the next spin starts.
internal data class SpinState(
    val count: Int,
    val angle: Double = -180.0 / count,
    val winner: Int = 0,
    val history: List<Int> = emptyList(),
    val pending: Spin? = null,
    val resultAt: Long? = null,
    val rule: RoundRule = RoundRule.INDEPENDENT,
    val players: List<Int> = (1..count).toList(),
    val selections: List<Int> = List(count) { 0 }
) : Serializable {
    val completedSpins: Int get() = selections.sum()

    val round: Int?
        get() = when (rule) {
            RoundRule.INDEPENDENT -> null
            RoundRule.ELIMINATION -> (completedSpins + 1).coerceAtMost(count - 1)
            RoundRule.NO_REPEAT -> completedSpins / count + 1
        }

    val remaining: List<Int>
        get() = when {
            rule == RoundRule.INDEPENDENT || winner == 0 -> players
            rule == RoundRule.NO_REPEAT && players.size == 1 -> (1..count).toList()
            else -> players - winner
        }

    val finalWinner: Int?
        get() = if (rule == RoundRule.ELIMINATION) remaining.singleOrNull() else null

    fun restart(rule: RoundRule = this.rule) = SpinState(count, rule = rule)

    fun confirmCount(preview: Int): SpinState {
        if (preview == count || preview !in playerRange) return this
        return SpinState(preview, rule = rule)
    }

    fun start(now: Long, rng: Random = Random.Default, duration: SpinDuration = SpinDuration.STANDARD): SpinState {
        if (pending != null || finalWinner != null) return this
        val pool = remaining
        return copy(players = pool, pending = Spin(angle, Wheel.travel(angle, pool.size, rng), now, duration),
            winner = 0, resultAt = null)
    }

    fun finish(now: Long): SpinState {
        val spin = pending ?: return this
        if (now - spin.startedAt < spin.duration.milliseconds) return this
        val landing = spin.angleAt(now).mod(360.0)
        val player = players[Wheel.sector(landing, players.size) - 1]
        val counts = selections.toMutableList()
        counts[player - 1]++
        return copy(angle = landing, winner = player, history = recordSpin(history, player),
            selections = counts,
            pending = null, resultAt = now)
    }
}

internal enum class RoundRule { INDEPENDENT, ELIMINATION, NO_REPEAT }
