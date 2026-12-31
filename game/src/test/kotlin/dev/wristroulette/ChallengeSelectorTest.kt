package dev.wristroulette

import dev.wristroulette.ChallengeLevel.CASUAL
import dev.wristroulette.ChallengeLevel.PARTY
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class ChallengeSelectorTest {
    @Test fun skippedChallengesDoNotConsumePlayerTurns() {
        var game = SpinState(8, rule = RoundRule.NO_REPEAT)
        repeat(8) {
            game = game.start(0).finish(SPIN_MS)
            selector.draw(game.winner, PARTY)
            repeat(3) { assertEquals(game.winner, selector.skip().player) }
        }
        assertEquals((1..8).toSet(), game.history.toSet())
        assertEquals(8, game.remaining.size)
    }

    private val pack = ChallengePack.read(
        checkNotNull(javaClass.getResourceAsStream("/party-essentials.en.json"))
    )
    private val selector = ChallengeSelector(pack, Random(42))

    @Test fun eachCategoryHasTenDistinctPromptsPerLevel() {
        assertEquals(7, pack.categories.size)
        assertEquals(140, pack.challenges.map { it.text }.distinct().size)
        for (category in pack.categories.keys) {
            for (level in ChallengeLevel.entries) {
                val prompts = List(10) { selector.draw(3, level, category).challenge }
                assertEquals(10, prompts.map { it.id }.distinct().size)
                assertTrue(prompts.all { it.categoryId == category && it.level == level })
            }
        }
    }

    @Test fun surpriseMeDrawsAcrossAllCategoriesAtTheChosenLevel() {
        for (level in ChallengeLevel.entries) {
            val expected = pack.challenges.filter { it.level == level }.toSet()
            val drawn = List(70) { selector.draw(2, level).challenge }
            assertEquals(expected, drawn.toSet())
            assertEquals(70, drawn.size)
            assertEquals(pack.categories.keys, drawn.map { it.categoryId }.toSet())
            assertNotEquals(drawn.last(), selector.draw(2, level).challenge)
        }
    }

    @Test fun skipKeepsPlayerAndFilterAndRemembersEveryPrompt() {
        val first = selector.draw(5, PARTY, "cheers")
        val skipped = List(3) { selector.skip() }
        assertTrue(skipped.all {
            it.player == 5 && it.challenge.categoryId == "cheers" && it.challenge.level == PARTY
        })
        val shown = (listOf(first) + skipped).map { it.challenge }.toSet()
        assertEquals(4, shown.size)
        selector.draw(1, PARTY, "spotlight")
        val remaining = List(6) { selector.draw(2, PARTY, "cheers").challenge }
        assertEquals(10, (shown + remaining).size)
    }

    @Test fun surpriseMeAndSpecificCategoriesShareHistoryInBothDirections() {
        val first = selector.draw(4, CASUAL, "cheers").challenge
        val surprise = selector.draw(3, CASUAL)
        assertNull(surprise.categoryId)
        val skipped = selector.skip()
        assertEquals(3, skipped.player)
        assertNull(skipped.categoryId)
        val shown = setOf(first, surprise.challenge, skipped.challenge)
        assertEquals(3, shown.size)
        val category = surprise.challenge.categoryId
        val remaining = 10 - shown.count { it.categoryId == category }
        val draws = List(remaining) { selector.draw(1, CASUAL, category).challenge }
        assertTrue(draws.none { it in shown })
        assertEquals(remaining, draws.distinct().size)
        val rest = List(70 - shown.size - remaining) { selector.draw(1, CASUAL).challenge }
        assertEquals(70, (shown + draws + rest).size)
    }

    @Test fun exhaustionResetsOnlyTheEligiblePoolAndAvoidsImmediateRepeat() {
        val otherCategory = selector.draw(1, CASUAL, "spotlight").challenge
        val otherLevel = selector.draw(1, PARTY, "cheers").challenge
        val pool = List(10) { selector.draw(1, CASUAL, "cheers").challenge }
        val next = selector.skip().challenge
        assertNotEquals(pool.last(), next)
        assertEquals(pool.toSet(), (listOf(next) + List(9) { selector.skip().challenge }).toSet())
        assertFalse(List(9) { selector.draw(1, CASUAL, "spotlight").challenge }.contains(otherCategory))
        assertFalse(List(9) { selector.draw(1, PARTY, "cheers").challenge }.contains(otherLevel))
    }

    @Test fun promptsDoNotChangeWheelResultsOrPreventRepeatWinners() {
        val wheelRandom = Random(12)
        val expectedRandom = Random(12)
        var game = SpinState(2)
        var expected = SpinState(2)
        repeat(20) { round ->
            val now = round * SPIN_MS
            game = game.start(now, wheelRandom).finish(now + SPIN_MS)
            expected = expected.start(now, expectedRandom).finish(now + SPIN_MS)
            assertEquals(game.winner, selector.draw(game.winner, PARTY).player)
            assertEquals(game.winner, selector.skip().player)
            assertEquals(expected, game)
        }
        assertTrue(game.history.zipWithNext().any { it.first == it.second })
    }

    @Test fun invalidSelectionDoesNotConsumeHistory() {
        assertThrows(IllegalStateException::class.java) { selector.skip() }
        assertThrows(IllegalArgumentException::class.java) { selector.draw(1, PARTY, "missing") }
        val fresh = ChallengeSelector(pack, Random(42))
        assertEquals(fresh.draw(1, PARTY), selector.draw(1, PARTY))
    }

    @Test fun restoredSessionCanSkipWithoutRepeatingSeenPrompts() {
        val first = selector.draw(4, PARTY, "cheers")
        val second = selector.skip()
        val state = selector.snapshot()
        assertEquals(second, state.current)
        val restored = ChallengeSelector(pack, Random(42), state)
        val remaining = List(8) { restored.skip() }
        assertTrue(remaining.all { it.player == 4 && it.categoryId == "cheers" && it.challenge.level == PARTY })
        assertEquals(10, (listOf(first, second) + remaining).map { it.challenge.id }.distinct().size)
    }
}
