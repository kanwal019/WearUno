package dev.wristroulette

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WheelTest {
    @Test
    fun clockwiseRotationMovesPreviousPlayerUnderPointer() {
        for (count in 2..8) {
            val sweep = 360.0 / count
            for (turn in -3..3) {
                val origin = turn * 360.0
                assertEquals(1, Wheel.sector(origin, count))
                for (index in 0 until count) {
                    val boundary = origin - index * sweep
                    assertEquals(index + 1, Wheel.sector(boundary - 0.001, count))
                    assertEquals((index - 1).mod(count) + 1, Wheel.sector(boundary + 0.001, count))
                    assertEquals(index + 1, Wheel.sector(boundary - sweep / 2, count))
                }
            }
        }
    }

    @Test
    fun repeatedSpinsLandInsideTheRandomlySelectedWedge() {
        for (count in 2..8) {
            var start = -180.0 / count
            val seen = mutableSetOf<Int>()
            repeat(200) { seed ->
                val selected = Random(seed).nextInt(count)
                seen.add(selected)
                val distance = Wheel.travel(start, count, Random(seed))
                assertTrue(distance >= 4 * 360 && distance < 7 * 360)
                val end = start + distance
                val position = (-end).mod(360.0) * count / 360
                assertTrue(position - selected in 0.22..0.78)
                start = end.mod(360.0)
                assertEquals(selected + 1, Wheel.sector(start, count))
            }
            assertEquals(count, seen.size)
        }
    }

    @Test
    fun progressSlowsEveryFrameAndStopsAtTheTarget() {
        assertEquals(0.0, Wheel.progress(-0.1), 0.0)
        assertEquals(0.0, Wheel.progress(0.0), 0.0)
        var previousStep = Double.POSITIVE_INFINITY
        for (frame in 1..216) {
            val step = Wheel.progress(frame / 216.0) - Wheel.progress((frame - 1) / 216.0)
            assertTrue(step > 0 && step < previousStep)
            previousStep = step
        }
        assertEquals(1.0, Wheel.progress(1.0), 0.0)
        assertEquals(1.0, Wheel.progress(1.1), 0.0)
    }
}
