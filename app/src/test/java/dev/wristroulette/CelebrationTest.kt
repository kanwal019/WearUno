package dev.wristroulette

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CelebrationTest {
    @Test
    fun winnerPulsesTwiceThenStaysStill() {
        for (t in listOf(0f, .25f, .5f, .625f, .875f, 1f)) {
            assertEquals(0f, Celebration.pulse(t), .0001f)
        }
        for (t in listOf(.125f, .375f)) {
            assertEquals(1f, Celebration.pulse(t), .0001f)
        }
    }

    @Test
    fun labelSettlesWithoutOvershootingAndLastStarFinishesOnTime() {
        val sizes = (0..120).map { Celebration.labelScale(it / 120f) }
        assertTrue(sizes.first() in 0.7f..0.8f)
        assertTrue(sizes.zipWithNext().all { (a, b) -> a <= b && b <= 1f })
        assertEquals(1f, sizes[36], 0f)
        assertEquals(0f, Celebration.starProgress(.2f, .25f), 0f)
        assertEquals(1f, Celebration.starProgress(1f, .25f), 0f)
    }
}
