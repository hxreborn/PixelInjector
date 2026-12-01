package eu.hxreborn.pixelinjector.ui.dashboard

import java.util.Locale

internal data class SearchEntry(
    val sectionKey: String,
    val appLabel: String,
    val packages: List<String>,
    val tweakKey: String,
    val title: String,
    val description: String,
    val childTitles: List<String>,
)

internal data class SearchHit(
    val entry: SearchEntry,
    val titleRanges: List<IntRange>,
    val descriptionRanges: List<IntRange>,
)

private val Whitespace = Regex("[\\s\\p{Z}]+")

internal fun searchTweaks(
    query: String,
    entries: List<SearchEntry>,
): List<SearchHit> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return emptyList()
    val terms = trimmed.lowercase(Locale.ROOT).split(Whitespace).distinct()
    return entries
        .mapNotNull { entry ->
            val fields =
                listOf(
                    listOf(entry.title),
                    listOf(entry.tweakKey),
                    entry.childTitles,
                    listOf(entry.description),
                    listOf(entry.appLabel),
                    entry.packages,
                ).map { values -> values.map { it.lowercase(Locale.ROOT) } }
            val ranks = terms.map { term -> fields.indexOfFirst { field -> field.any { term in it } } }
            if (-1 in ranks) return@mapNotNull null
            RankedHit(
                SearchHit(
                    entry,
                    matchRanges(entry.title, terms),
                    matchRanges(entry.description, terms),
                ),
                ranks.sorted(),
            )
        }.sortedWith { first, second ->
            val difference = first.ranks.indices.firstOrNull { first.ranks[it] != second.ranks[it] }
            if (difference == null) 0 else first.ranks[difference].compareTo(second.ranks[difference])
        }.map { it.hit }
}

private data class RankedHit(
    val hit: SearchHit,
    val ranks: List<Int>,
)

private fun matchRanges(
    source: String,
    terms: List<String>,
): List<IntRange> =
    buildList {
        terms.forEach { term ->
            var start = source.indexOf(term, ignoreCase = true)
            while (start >= 0) {
                val end = start + term.length - 1
                add(start..end)
                start = source.indexOf(term, end + 1, ignoreCase = true)
            }
        }
    }.distinct().sortedBy { it.first }
