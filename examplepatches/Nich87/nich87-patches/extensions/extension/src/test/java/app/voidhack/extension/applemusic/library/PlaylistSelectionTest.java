package app.voidhack.extension.applemusic.library;

import org.junit.Test;

import static org.junit.Assert.*;

public class PlaylistSelectionTest {
    @Test public void recentAndAllRowsToggleTheSamePersistentId() {
        PlaylistSelection selection = new PlaylistSelection();
        assertFalse(selection.canConfirm());
        selection.toggle(1000, "recent");
        assertTrue(selection.contains(1000));
        assertTrue(selection.canConfirm());
        selection.toggle(1000, "all");
        assertFalse(selection.contains(1000));
        assertFalse(selection.canConfirm());
    }

    @Test public void foldersAndBackShareSelectionButFreshDialogsDoNot() {
        PlaylistSelection.Dialogs dialogs = new PlaylistSelection.Dialogs();
        Object root = new Object();
        Object folder = new Object();
        PlaylistSelection selection = dialogs.open(root, false);
        selection.toggle(1, "one");
        dialogs.enterFolder(selection);
        PlaylistSelection child = dialogs.open(folder, true);
        assertTrue(child.canConfirm());
        child.toggle(2, "two");
        dialogs.enterFolder(child);
        assertSame(selection, dialogs.open(new Object(), true));
        assertSame(selection, dialogs.open(folder, true));
        assertTrue(dialogs.open(root, false).contains(2));
        assertFalse(dialogs.open(new Object(), false).canConfirm());
    }

    @Test public void clearPendingFolderOnlyClearsTheMatchingSession() {
        PlaylistSelection.Dialogs dialogs = new PlaylistSelection.Dialogs();
        PlaylistSelection matching = dialogs.open(new Object(), false);
        PlaylistSelection unrelated = dialogs.open(new Object(), false);
        Object folder = new Object();

        dialogs.enterFolder(matching);
        dialogs.clearPendingFolder(unrelated);
        assertSame(matching, dialogs.open(folder, true));

        dialogs.enterFolder(matching);
        dialogs.clearPendingFolder(matching);
        assertNotSame(matching, dialogs.open(new Object(), true));
    }

    @Test public void retryOnlySavesUnfinishedPlaylistsInSelectionOrder() {
        PlaylistSelection selection = new PlaylistSelection();
        selection.toggle(3, "first");
        selection.toggle(1, "second");
        selection.toggle(2, "third");
        selection.begin();
        assertFalse(selection.canConfirm());
        selection.toggle(1, "ignored while processing");
        assertEquals("first", selection.current());
        assertFalse(selection.complete(true));
        assertEquals("second", selection.current());
        assertFalse(selection.complete(false));
        assertFalse(selection.processing());
        assertTrue(selection.canConfirm());
        assertTrue(selection.wasAdded(3));
        assertFalse(selection.wasAdded(1));
        assertFalse(selection.contains(3));
        assertTrue(selection.contains(1));
        assertTrue(selection.contains(2));
        selection.begin();
        assertEquals("second", selection.current());
        assertFalse(selection.complete(true));
        assertEquals("third", selection.current());
        assertTrue(selection.complete(true));
        assertFalse(selection.canConfirm());
        assertFalse(selection.processing());
    }

    @Test public void cancelledSaveCannotDismissOrAdvanceThePicker() {
        PlaylistSelection selection = new PlaylistSelection();
        selection.toggle(1, "one");
        selection.toggle(2, "two");
        selection.begin();
        selection.cancel();
        assertFalse(selection.complete(true));
        assertFalse(selection.processing());
        assertFalse(selection.canConfirm());
        assertFalse(selection.contains(2));
    }

    @Test public void successfulDestinationIsRememberedAsAlreadyAdded() {
        PlaylistSelection selection = new PlaylistSelection();
        selection.toggle(42, "playlist");
        selection.begin();
        assertTrue(selection.complete(true));
        assertTrue(selection.wasAdded(42));
        assertFalse(selection.canConfirm());
    }
}
