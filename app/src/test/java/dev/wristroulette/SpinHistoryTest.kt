package dev.wristroulette

import org.junit.Assert.assertEquals
import org.junit.Test

class SpinHistoryTest {
    @Test
    fun newestFirstIncludingConsecutiveWins() {
        val history = listOf(4, 2, 6).fold(emptyList<Int>(), ::recordSpin)
        assertEquals(listOf(6, 6, 2, 4), recordSpin(history, 6))
        assertEquals(listOf(6, 2, 4), history)
    }

    @Test
    fun eleventhSpinDropsOnlyTheOldestResult() {
        val spins = listOf(1, 2, 3, 4, 5, 6, 7, 8, 1, 2, 3)
        assertEquals(listOf(3, 2, 1, 8, 7, 6, 5, 4, 3, 2),
            spins.fold(emptyList<Int>(), ::recordSpin))
    }
}
