package app.morphed.extension.twitch.adblock;

import app.morphed.extension.twitch.Playlists;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BackupStreamFinderTest {
    @Test
    public void aCopyThatAnnouncesAnAdIsNotClean() {
        assertTrue(BackupStreamFinder.isClean(Playlists.media("b", 100, "llll", false)));
        assertFalse("announced: its ad comes next", BackupStreamFinder.isClean(Playlists.media("b", 100, "llll", true)));
        assertFalse(BackupStreamFinder.isClean(Playlists.media("b", 100, "llaa", true)));
        assertFalse(BackupStreamFinder.isClean(null));
    }

    @Test
    public void theWebsitesPictureByPictureIsAskedToo() {
        assertTrue(BackupStreamFinder.PLAYER_TYPES.contains("picture-by-picture"));
    }
}
