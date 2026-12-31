package dev.wristroulette

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerLabelsTest {
    @Test fun duplicatesAndBlanksFallBackToTheirOwnPlayerNumbers() {
        val initials = listOf(" ab ", "CD", "Ab", "", "  ", "ef", "WW", "ww")
        assertEquals(listOf("1", "CD", "3", "4", "5", "EF", "7", "8"), playerLabels(8, initials))
        assertEquals(listOf("AB", "CD"), playerLabels(2, initials))
    }

    @Test fun missingInitialsKeepTheOriginalNumbers() {
        assertEquals(listOf("1", "2"), playerLabels(2, emptyList()))
    }
}
