package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/** An original is only trashed on a reading of Photos' database made for that very request. */
class StaleClearanceTest {
    private val photos = FakePhotos()
    private val verifier = SafeOffloadVerifier(photos, settleMs = 0, pollMs = 0)

    private fun clearThenPause(vararg entries: Entry) {
        entries.forEach(verifier::enqueue)
        photos.onSecondReading = {
            photos.phase = SessionPhase.Paused(SessionPhase.DEFAULT_PAUSE_REASON)
        }
        verifier.tick()
        photos.phase = SessionPhase.Running
    }

    @Test
    fun originalOfDeletedCopyStays() {
        val entry = savedCopy(1)
        clearThenPause(entry)
        photos.copy = Presence.GONE
        photos.unreadable = setOf("original1")

        verifier.tick()

        assertEquals(emptyList<String>(), photos.trashed)
        assertEquals(Kind.CONFIRMED, entry.kind())
    }

    @Test
    fun unreadItemIsLeftOut() {
        val (first, second) = listOf(savedCopy(1), savedCopy(2))
        clearThenPause(first, second)
        photos.unreadable = setOf("original1")

        verifier.tick()

        assertEquals(listOf("original2"), photos.trashed)
        assertEquals(Kind.CONFIRMED, first.kind())
        assertEquals(Kind.TRASHED, second.kind())
    }

    @Test
    fun resumedItemIsTrashed() {
        val entry = savedCopy(1)
        clearThenPause(entry)

        verifier.tick()

        assertEquals(listOf("original1"), photos.trashed)
        assertEquals(Kind.TRASHED, entry.kind())
    }

    private fun savedCopy(number: Int): Entry {
        val item =
            StorageScanner.MediaItem(
                dedupKey = "original$number",
                mediaKey = "media$number",
                filename = "a.jpg",
                sizeBytes = 1,
                quotaBytes = 1,
                captureTimestamp = 0,
                remoteUrl = "",
                trashTimestamp = 0,
                width = 0,
                height = 0,
                duration = 0,
                isArchived = false,
                isFavorite = false,
                isMicroVideo = false,
                mimeType = "image/jpeg",
                latitude = 0.0,
                longitude = 0.0,
                caption = "",
            )
        return Entry(item, "original$number").apply {
            start()
            published(PublishedCopy.Original("copy$number"), 1, File("a.jpg"))
        }
    }
}

private class FakePhotos : OffloadGateway {
    var phase: SessionPhase = SessionPhase.Running
    var unreadable = emptySet<String>()
    var copy = Presence.PRESENT
    var onSecondReading: () -> Unit = {}
    val trashed = mutableListOf<String>()
    private var readings = 0

    private fun reading(target: OffloadTarget) =
        TargetObservation(
            if (target.original in trashed) OriginalPresence.TRASHED else OriginalPresence.PRESENT,
            copy,
            copy,
            LibraryReading(LibraryState.NONE, LibraryState.NONE),
        )

    override fun observe(
        targets: Collection<OffloadTarget>
    ): Map<OffloadTarget, TargetObservation> {
        readings++
        // The first reading confirms the upload; the second is the one a trash request is made on.
        if (readings == 2) onSecondReading()
        return targets.filter { it.original !in unreadable }.associateWith(::reading)
    }

    override fun trash(items: List<StorageScanner.MediaItem>): Map<String, OriginalRow> {
        trashed += items.map { it.dedupKey }
        return items.associate { it.dedupKey to OriginalRow.ByDedupKey }
    }

    override fun entries(): List<Entry> = emptyList()

    override fun uploadStates(keys: Collection<String>): Map<String, UploadState> = emptyMap()

    override fun verifiedWithoutQuota(keys: Collection<String>): Set<String> = keys.toSet()

    override fun phase(): SessionPhase = phase

    override fun stopRequested(): Boolean = false

    override fun syncNow() = Unit

    override fun carryOver(target: OffloadTarget, missing: LibraryState) = Unit

    override fun startUploads(keys: Collection<String>) = Unit

    override fun withdrawUploads(keys: Collection<String>) = Unit

    override fun rescanFolder() = Unit

    override fun ledgerChanged() = Unit
}
