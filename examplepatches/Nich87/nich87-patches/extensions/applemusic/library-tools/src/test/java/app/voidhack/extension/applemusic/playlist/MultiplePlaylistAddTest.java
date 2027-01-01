package app.voidhack.extension.applemusic.playlist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MultiplePlaylistAddTest {
    @Test public void retriesOnlyUnfinishedPlaylistsAndIgnoresDoubleSubmit() {
        Picker picker = new Picker();
        MultiplePlaylistAdd.onViewCreated(picker);
        MultiplePlaylistAdd.onPlaylistClicked(picker, new Playlist(1));
        MultiplePlaylistAdd.onPlaylistClicked(picker, new Playlist(2));
        MultiplePlaylistAdd.confirmSelection(picker);
        MultiplePlaylistAdd.confirmSelection(picker);
        assertFalse(MultiplePlaylistAdd.onNativeAddResult(picker, true));
        assertFalse(MultiplePlaylistAdd.onNativeAddResult(picker, false));
        MultiplePlaylistAdd.onPlaylistClicked(picker, new Playlist(1));
        MultiplePlaylistAdd.confirmSelection(picker);
        assertTrue(MultiplePlaylistAdd.onNativeAddResult(picker, true));
        assertEquals(Arrays.asList(1L, 2L, 2L), picker.submitted);
        MultiplePlaylistAdd.onDestroyView(picker);
    }

    @Test public void recreatedViewAcceptsFirstResultAfterCancelledSave() {
        Picker picker = new Picker();
        MultiplePlaylistAdd.onViewCreated(picker);
        MultiplePlaylistAdd.onPlaylistClicked(picker, new Playlist(1));
        MultiplePlaylistAdd.confirmSelection(picker);
        MultiplePlaylistAdd.onDestroyView(picker);

        MultiplePlaylistAdd.onViewCreated(picker);
        MultiplePlaylistAdd.onPlaylistClicked(picker, new Playlist(2));
        MultiplePlaylistAdd.confirmSelection(picker);
        assertTrue(MultiplePlaylistAdd.onNativeAddResult(picker, true));
        assertEquals(Arrays.asList(1L, 2L), picker.submitted);
        MultiplePlaylistAdd.onDestroyView(picker);
    }

    private static final class Picker {
        final List<Long> submitted = new ArrayList<>();

        SelectPlaylistViewModel model() { return new SelectPlaylistViewModel(); }
        void voidhackNativeSelectPlaylist(Playlist playlist) { submitted.add(playlist.id); }
    }

    private static final class SelectPlaylistViewModel {
        boolean getIsAddingMultipleItems() { return true; }
    }

    private static final class Playlist {
        final long id;
        Playlist(long id) { this.id = id; }
        long getPersistentId() { return id; }
    }
}
