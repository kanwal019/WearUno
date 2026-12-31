package dev.wristroulette

import kotlin.random.Random
import java.io.Serializable

internal data class ChallengeTurn(
    val player: Int,
    val challenge: Challenge,
    val categoryId: String?
) : Serializable

internal data class ChallengeSession(
    val shown: Set<String> = emptySet(),
    val current: ChallengeTurn? = null
) : Serializable

// One selector per session. A null category means Surprise Me across the entire level.
internal class ChallengeSelector(
    private val pack: ChallengePack,
    private val rng: Random = Random.Default,
    session: ChallengeSession = ChallengeSession()
) {
    private val shown = session.shown.toMutableSet()
    private var current = session.current

    fun snapshot() = ChallengeSession(shown.toSet(), current)

    fun draw(player: Int, level: ChallengeLevel, categoryId: String? = null): ChallengeTurn {
        val eligible = pack.challenges.filter {
            it.level == level && (categoryId == null || it.categoryId == categoryId)
        }
        require(eligible.isNotEmpty()) { "No challenges for $level / $categoryId" }

        var unseen = eligible.filterNot { it.id in shown }
        if (unseen.isEmpty()) {
            // Keep the history of all other categories and levels intact.
            eligible.forEach { shown.remove(it.id) }
            unseen = if (eligible.size == 1) eligible else eligible.filterNot {
                it.id == current?.challenge?.id
            }
        }
        val challenge = unseen.random(rng)
        shown.add(challenge.id)
        return ChallengeTurn(player, challenge, categoryId).also { current = it }
    }

    fun skip(): ChallengeTurn {
        val turn = checkNotNull(current) { "Draw a challenge before skipping" }
        return draw(turn.player, turn.challenge.level, turn.categoryId)
    }
}
