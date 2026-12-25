package dev.wristroulette

import kotlin.math.floor
import kotlin.random.Random

object Wheel {
    // Degrees clockwise, with sector 1 starting at twelve o'clock.
    fun sector(angle: Double, count: Int) = floor(-angle * count / 360).toInt().mod(count) + 1

    fun travel(start: Double, count: Int, rng: Random = Random.Default): Double {
        val index = rng.nextInt(count)
        val landing = -(index + rng.nextDouble(.22, .78)) * 360 / count
        return 360 * rng.nextInt(4, 7) + (landing - start).mod(360.0)
    }

    // Constant angular deceleration to zero velocity.
    fun progress(t: Double): Double = t.coerceIn(0.0, 1.0).let { it * (2 - it) }
}
