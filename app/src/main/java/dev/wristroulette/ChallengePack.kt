package dev.wristroulette

import java.io.InputStream
import java.io.Serializable
import org.json.JSONObject

internal enum class ChallengeLevel { CASUAL, PARTY }

internal data class PartySelection(
    val level: ChallengeLevel = ChallengeLevel.CASUAL,
    val categoryId: String? = null
) : Serializable

internal data class Challenge(
    val id: String,
    val categoryId: String,
    val level: ChallengeLevel,
    val text: String
) : Serializable

internal data class ChallengePack(
    val categories: Map<String, String>,
    val challenges: List<Challenge>
) {
    companion object {
        const val ASSET = "packs/party-essentials.en.json"

        // Gradle validates the bundled asset before packaging. Keep the reader independent of Android.
        fun read(input: InputStream): ChallengePack {
            val json = JSONObject(input.bufferedReader().use { it.readText() })
            require(json.getInt("schemaVersion") == 1) { "Unsupported challenge pack schema" }
            val categories = json.getJSONArray("categories")
            val names = buildMap {
                repeat(categories.length()) { index ->
                    val category = categories.getJSONObject(index)
                    put(category.getString("id"), category.getString("name"))
                }
            }
            val entries = json.getJSONArray("challenges")
            val challenges = List(entries.length()) { index ->
                val entry = entries.getJSONObject(index)
                Challenge(
                    id = entry.getString("id"),
                    categoryId = entry.getString("categoryId"),
                    level = ChallengeLevel.valueOf(entry.getString("level").uppercase()),
                    text = entry.getString("text")
                )
            }
            return ChallengePack(names, challenges)
        }
    }
}
