package dev.wristroulette

internal fun playerLabels(count: Int, initials: List<String>): List<String> {
    val names = List(count) { initials.getOrNull(it).orEmpty().trim().uppercase() }
    val duplicates = names.groupingBy { it }.eachCount()
    return names.mapIndexed { index, name ->
        if (name.isBlank() || duplicates[name] != 1) (index + 1).toString() else name
    }
}
