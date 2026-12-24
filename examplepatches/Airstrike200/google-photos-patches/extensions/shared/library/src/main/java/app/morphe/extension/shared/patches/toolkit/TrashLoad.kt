package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem

/** What Photos' loader returned for a collection: its media objects, or why there are none. */
internal sealed interface Loaded {
    data class Media(val media: List<Any>) : Loaded

    data class Failed(val reason: String) : Loaded
}

/** What Photos could load of a trash chunk. */
internal sealed interface TrashLoad {
    data class Unloaded(val reason: String) : TrashLoad

    /**
     * Photos returned [media] for exactly [items], whose server keys are [serverKeys]; [missed] are
     * the requested items it did not load.
     */
    data class Some(
        val items: List<MediaItem>,
        val media: List<Any>,
        val serverKeys: List<String>,
        val missed: Missed?,
    ) : TrashLoad
}

/**
 * Which requested items Photos loaded for a trash chunk. A collection counts only when Photos
 * returned all of it, since its media objects cannot be matched back to single items.
 */
internal object TrashLoads {
    /** Requested items, their server keys (none for local rows), and whether Photos loaded them. */
    data class Group(
        val items: List<MediaItem>,
        val serverKeys: List<String>,
        val verdict: Verdict,
    )

    sealed interface Verdict {
        data class Accepted(val media: List<Any>) : Verdict

        data class Rejected(val reason: String) : Verdict
    }

    fun group(items: List<MediaItem>, serverKeys: List<String>, loaded: Loaded): Group {
        val requested = if (serverKeys.isEmpty()) items.size else serverKeys.size
        val verdict =
            when (loaded) {
                is Loaded.Failed -> Verdict.Rejected(loaded.reason)
                is Loaded.Media ->
                    if (loaded.media.size < requested) {
                        Verdict.Rejected("Photos returned ${loaded.media.size} of $requested")
                    } else {
                        Verdict.Accepted(loaded.media)
                    }
            }
        return Group(items, serverKeys, verdict)
    }

    /**
     * Loads [entries] as one collection, and splits a collection Photos rejects in halves down to
     * single entries, so a key Photos cannot find fails alone instead of failing its whole chunk.
     * Each split halves the list, so a chunk of n entries loads at most 2n - 1 times.
     */
    fun <T> splitting(
        entries: List<T>,
        load: (List<T>) -> Loaded,
        group: (List<T>, Loaded) -> Group,
    ): List<Group> {
        val whole = group(entries, load(entries))
        if (whole.verdict is Verdict.Accepted || entries.size < 2) {
            return listOf(whole)
        }
        val half = entries.size / 2
        return splitting(entries.subList(0, half), load, group) +
            splitting(entries.subList(half, entries.size), load, group)
    }

    fun combine(groups: List<Group>, unknown: Int): TrashLoad {
        val accepted = groups.mapNotNull { g -> (g.verdict as? Verdict.Accepted)?.let { g to it } }
        val rejected = groups.mapNotNull { g -> (g.verdict as? Verdict.Rejected)?.let { g to it } }
        val reasons =
            rejected.map { (_, verdict) -> verdict.reason } +
                listOfNotNull("$unknown have no server key or local row".takeIf { unknown > 0 })
        val missedCount = rejected.sumOf { (g, _) -> g.items.size } + unknown
        val missed =
            Missed(missedCount, reasons.distinct().joinToString("; ")).takeIf { missedCount > 0 }
        return if (accepted.isEmpty()) {
            TrashLoad.Unloaded(missed?.reason ?: "nothing was requested")
        } else {
            TrashLoad.Some(
                accepted.flatMap { (g, _) -> g.items },
                accepted.flatMap { (_, verdict) -> verdict.media },
                accepted.flatMap { (g, _) -> g.serverKeys },
                missed,
            )
        }
    }

    fun describe(load: TrashLoad): String =
        when (load) {
            is TrashLoad.Unloaded -> "none loaded: ${load.reason}"
            is TrashLoad.Some ->
                "${load.items.size} loaded" +
                    (load.missed?.let { ", ${it.items} missed: ${it.reason}" } ?: "")
        }
}
