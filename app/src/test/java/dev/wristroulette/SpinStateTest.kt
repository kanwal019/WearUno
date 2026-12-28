package dev.wristroulette

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class SpinStateTest {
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
