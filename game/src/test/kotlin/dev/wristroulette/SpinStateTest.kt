package dev.wristroulette

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class SpinStateTest {
    @Test fun restoredSpinUsesItsOriginalDurationAndRecordsOneMatchingResult() {
        for (duration in SpinDuration.entries) {
            val started = SpinState(8).start(100, Random(42), duration)
            val deadline = 100 + duration.milliseconds
            val restored = recreate(started.finish(100 + duration.milliseconds / 2))
            assertSame(restored, restored.start(200, duration = SpinDuration.STANDARD))
            assertSame(restored, restored.finish(deadline - 1))
            val result = restored.finish(deadline)
            assertEquals(started.finish(deadline), result)
            assertEquals(Wheel.sector(result.angle, 8), result.winner)
            assertEquals(listOf(result.winner), result.history)
            assertEquals(1, result.completedSpins)
            assertSame(result, result.finish(deadline + 1))
        }
    }

    @Test fun statisticsOutlastHistoryAndCountEachLandingOnce() {
        val initial = SpinState(2, rule = RoundRule.NO_REPEAT)
        var game = initial
        repeat(14) {
            val pending = recreate(game.start(0))
            assertEquals(it, pending.completedSpins)
            game = recreate(pending.finish(SPIN_MS)).finish(SPIN_MS + 1)
            assertEquals(it + 1, game.completedSpins)
        }
        assertEquals(10, game.history.size)
        assertEquals(listOf(7, 7), game.selections)
        assertEquals(8, game.round)
        assertEquals(initial, game.restart())
        assertEquals(listOf(0, 0, 0), game.confirmCount(3).selections)
        assertNull(SpinState(2).round)
    }

    @Test fun noRepeatRefillsOnlyAfterEveryPlayerHasHadATurn() {
        for (count in listOf(2, 8)) {
            val initial = SpinState(count, rule = RoundRule.NO_REPEAT)
            val rng = Random(33)
            var game = initial
            repeat(3) {
                val drawn = mutableSetOf<Int>()
                repeat(count) {
                    game = recreate(game.start(0, rng)).finish(SPIN_MS)
                    assertTrue(drawn.add(game.winner))
                    assertNull(game.finalWinner)
                }
                assertEquals((1..count).toSet(), drawn)
                assertEquals(initial.players, game.remaining)
            }
            val partial = game.start(0, rng).finish(SPIN_MS)
            assertEquals(initial, partial.restart())
            assertEquals(SpinState(4, rule = RoundRule.NO_REPEAT), partial.confirmCount(4))
            assertEquals(SpinState(count), partial.restart(RoundRule.INDEPENDENT))
        }
    }

    @Test fun eliminationKeepsPlayerNumbersAndEndsWithOneSurvivor() {
        for (count in listOf(2, 8)) {
            val initial = SpinState(count, rule = RoundRule.ELIMINATION)
            var game = initial
            val rng = Random(42)
            repeat(count - 1) { round ->
                val pool = game.remaining
                val spin = recreate(game.start(0, rng))
                assertEquals(pool, spin.players)
                game = spin.finish(SPIN_MS)
                assertEquals(pool[Wheel.sector(game.angle, pool.size) - 1], game.winner)
                assertEquals(count - round - 1, game.remaining.size)
                assertFalse(game.winner in game.remaining)
            }
            assertEquals((1..count).toSet(), (game.history + game.finalWinner!!).toSet())
            assertSame(game, game.start(0))
            assertEquals(initial, game.restart())
            assertEquals(SpinState(4, rule = RoundRule.ELIMINATION), game.confirmCount(4))
        }
    }

    @Test fun previewStopsAtBothPlayerLimits() {
        assertEquals(2, previewCount(2, -1))
        assertEquals(8, previewCount(8, 1))
        assertEquals(3, previewCount(2, 1))
        assertEquals(7, previewCount(8, -1))
    }

    @Test fun cancelledPreviewAndUnchangedConfirmationKeepResults() {
        val game = SpinState(6, history = listOf(4, 2)).start(0L, Random(42)).finish(SPIN_MS)
        val preview = previewCount(game.count, 1)
        assertEquals(7, preview)
        assertEquals(6, game.count)
        assertEquals(listOf(game.winner, 4, 2), game.history)
        assertSame(game, game.confirmCount(previewCount(preview, -1)))
    }

    @Test fun changedConfirmationResetsResultsOnce() {
        val game = SpinState(6).start(0L, Random(42)).finish(SPIN_MS)
        val updated = game.confirmCount(7)
        assertEquals(SpinState(7), updated)
        assertSame(updated, updated.confirmCount(7))
    }

    private fun recreate(state: SpinState): SpinState {
        val bytes = ByteArrayOutputStream()
        ObjectOutputStream(bytes).use { it.writeObject(state) }
        return ObjectInputStream(ByteArrayInputStream(bytes.toByteArray())).use {
            it.readObject() as SpinState
        }
    }

    @Test fun recreationMidSpinKeepsOriginalDrawAndDeadline() {
        val original = SpinState(6, history = listOf(4)).start(100L, Random(42))
        val landing = original.pending!!.angleAt(100L + SPIN_MS).mod(360.0)
        val restored = recreate(original.finish(1100L))
        assertEquals(original, restored)
        assertSame(restored, restored.start(1200L))
        assertSame(restored, restored.finish(99L + SPIN_MS))

        val result = restored.finish(100L + SPIN_MS)
        assertNull(result.pending)
        assertEquals(landing, result.angle, 0.0)
        assertEquals(Wheel.sector(landing, 6), result.winner)
        assertEquals(listOf(result.winner, 4), result.history)
    }

    @Test fun recreationAfterFinishDoesNotRecordAgainOrExtendWakeWindow() {
        val spin = SpinState(8).start(0L)
        val result = recreate(spin).finish(SPIN_MS + 500)
        val restored = recreate(result)
        assertSame(restored, restored.finish(SPIN_MS + 900))
        assertEquals(SPIN_MS + 500, restored.resultAt!!)
        assertEquals(listOf(result.winner), restored.history)
        val replay = restored.start(SPIN_MS + 1000)
        assertNotNull(replay.pending)
        assertNull(replay.resultAt)
        assertEquals(result.angle, replay.pending!!.start, 0.0)
    }
}
