package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind

/** A filter pill above the queue list, with the item states it shows. */
internal enum class Pill(val label: String, private val shows: Set<Kind>) {
    ALL("All", Kind.entries.toSet()),
    ACTIVE(
        "Active",
        setOf(
            Kind.ACTIVE,
            Kind.VERIFYING,
            Kind.CONFIRMED,
            Kind.CARRYING,
            Kind.CLEARED,
            Kind.TRASHING,
        ),
    ),
    PENDING("Pending", setOf(Kind.PENDING)),
    DONE(
        "Done",
        setOf(
            Kind.PUBLISHED,
            Kind.TRASHED,
            Kind.ORIGINAL_GONE,
            Kind.COPY_DELETED,
            Kind.BOTH_GONE,
            Kind.NOT_CARRIED,
        ),
    ),
    FAILED("Failed", setOf(Kind.FAILED));

    fun shows(row: ExportSessionLedger.EntrySnapshot): Boolean = row.kind in shows
}

internal object QueueFilter {
    @JvmStatic
    fun select(
        all: List<ExportSessionLedger.EntrySnapshot>,
        pill: Pill,
    ): List<ExportSessionLedger.EntrySnapshot> = all.filter(pill::shows)
}
