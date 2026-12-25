package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Event
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.State
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

class RetryNotCarriedTest {
    private val missing = LibraryState(false, false, setOf(AlbumKey("album")))

    private fun export(copy: PublishedCopy) =
        Export(copy, CopyFile.At("/p/a.jpg"), Progress(1L, 1L), null)

    @Test
    fun retryTriesOnlyWhatTheCopyLacksFromTheFirstTry() {
        val export = export(PublishedCopy.Original("copy"))
        val next = ItemStateMachine.next(State.NotCarried(export, missing), Event.RetryFailed)
        assertEquals(State.CarryingOver(Reupload(export, "copy"), missing, 0), next)
    }

    @Test
    fun aCopyWithNoKeyOfItsOwnCannotBeRetried() {
        assertThrows(IllegalStateException::class.java) {
            ItemStateMachine.next(
                State.NotCarried(export(PublishedCopy.Untagged), missing),
                Event.RetryFailed,
            )
        }
    }

    @Test
    fun clearingFinishedItemsKeepsWhatCanBeRetried() {
        assertFalse(QueueClearing.isFinished(ItemStateMachine.Kind.NOT_CARRIED, false))
    }
}
