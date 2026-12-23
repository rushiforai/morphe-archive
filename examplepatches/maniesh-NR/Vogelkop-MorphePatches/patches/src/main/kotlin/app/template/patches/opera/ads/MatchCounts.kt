package app.template.patches.opera.ads

/** A duplicate must never compensate for a missing target. */
internal fun invalidMatchCounts(expected: Collection<String>, counts: Map<String, Int>) =
    expected.associateWith { counts[it] ?: 0 }.filterValues { it != 1 }
