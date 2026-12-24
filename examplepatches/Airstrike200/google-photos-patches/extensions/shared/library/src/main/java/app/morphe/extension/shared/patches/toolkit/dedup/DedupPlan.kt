package app.morphe.extension.shared.patches.toolkit.dedup

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import app.morphe.extension.shared.patches.toolkit.similarity.Cluster
import app.morphe.extension.shared.patches.toolkit.similarity.Clustered
import app.morphe.extension.shared.patches.toolkit.similarity.ImageSimilarityEngine

/** One group of alike photos: the copy that stays, and the rest. */
internal data class DedupGroup(val kept: MediaItem, val duplicates: List<MediaItem>)

/** What a similarity scan found, and which of it may go to the trash. */
internal data class DedupPlan(val groups: List<DedupGroup>) {
    val duplicates: List<MediaItem>
        get() = groups.flatMap { it.duplicates }

    /** The storage the duplicates use; photos that use none free nothing. */
    val reclaimableBytes: Long
        get() = duplicates.sumOf { maxOf(0L, it.quotaBytes) }

    /**
     * The duplicates to trash: those still in the library, of groups whose kept copy is too, so no
     * group is left without one. [present] holds the dedup keys of items still in the library.
     */
    fun toTrash(present: Set<String>): List<MediaItem> =
        groups
            .filter { it.kept.dedupKey in present }
            .flatMap { group -> group.duplicates.filter { it.dedupKey in present } }

    companion object {
        /** The plan for similarity [groups], keeping each group's first copy by [keep]. */
        @JvmStatic
        fun from(groups: List<List<MediaItem>>, keep: KeepRule): DedupPlan =
            from(ImageSimilarityEngine.clustersOf(groups.map { it.sortedWith(keep.order) }))

        @JvmStatic
        fun from(clustered: List<Clustered>): DedupPlan =
            DedupPlan(
                clustered
                    .groupBy { it.cluster.id }
                    .values
                    .map { members ->
                        val kept = members.filter { it.cluster.role == Cluster.Role.KEPT }
                        check(kept.size == 1) { "A group keeps exactly one copy: $members" }
                        DedupGroup(
                            kept.single().item,
                            members
                                .filter { it.cluster.role == Cluster.Role.DUPLICATE }
                                .map { it.item }
                                .filter { it.dedupKey != kept.single().item.dedupKey },
                        )
                    }
                    .filter { it.duplicates.isNotEmpty() }
            )
    }
}
