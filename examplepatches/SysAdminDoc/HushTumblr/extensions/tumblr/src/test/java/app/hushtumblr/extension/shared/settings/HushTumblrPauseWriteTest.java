package app.hushtumblr.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.File;

/**
 * The start record and the crash streak are replaced whole or not at all. Written in place, a
 * process that died in the middle left a cut record, and the crash handler writes while dying.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public class HushTumblrPauseWriteTest {
    @Rule public final TemporaryFolder folder = new TemporaryFolder();

    @Test public void aRecordIsReplacedWithNothingLeftBeside() throws Exception {
        File record = new File(folder.getRoot(), HushTumblrPause.START_RECORD_NAME);
        HushTumblrPause.write(record, "123 1700000000000");
        HushTumblrPause.write(record, "456 1700000000001 crashed");
        assertEquals("456 1700000000001 crashed", HushTumblrPause.read(record));
        String[] left = folder.getRoot().list();
        assertEquals(1, left == null ? 0 : left.length);
    }

    @Test public void aWriteThatCannotFinishLeavesTheLastRecordWhole() throws Exception {
        File streak = new File(folder.getRoot(), HushTumblrPause.CRASH_STREAK_NAME);
        HushTumblrPause.write(streak, "2");
        // Nothing can be written where the replacement goes first.
        assertTrue(new File(streak.getPath() + ".tmp").mkdir());
        HushTumblrPause.write(streak, "0");
        assertEquals("2", HushTumblrPause.read(streak));
        assertFalse(new File(streak.getPath() + ".tmp").isFile());
    }
}
