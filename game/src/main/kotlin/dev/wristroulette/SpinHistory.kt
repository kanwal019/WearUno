package dev.wristroulette

const val HISTORY_LIMIT = 10

fun recordSpin(history: List<Int>, winner: Int): List<Int> =
    listOf(winner) + history.take(HISTORY_LIMIT - 1)
