package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

/** The counts of the user's own slips: not from secret fields, not in backups; the green is a choice. */
@RunWith(RobolectricTestRunner.class)
public class HabitPrivacyTest {
    @Rule public TemporaryFolder dir = new TemporaryFolder();

    private static EditorInfo field(int type, int options) {
        EditorInfo ei = new EditorInfo();
        ei.inputType = type;
        ei.imeOptions = options;
        return ei;
    }

    @Test public void secretFields() {
        int text = InputType.TYPE_CLASS_TEXT;
        assertTrue(SoftCommit.mayCountSlips(field(text, 0)));
        assertTrue(SoftCommit.mayCountSlips(field(text | InputType.TYPE_TEXT_FLAG_MULTI_LINE, EditorInfo.IME_ACTION_SEND)));
        for (int v : new int[] {InputType.TYPE_TEXT_VARIATION_PASSWORD, InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD}) {
            assertFalse(SoftCommit.mayCountSlips(field(text | v, 0)));
        }
        assertFalse(SoftCommit.mayCountSlips(
            field(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0)));
        assertFalse(SoftCommit.mayCountSlips(field(text, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING)));
        assertFalse("a field not known", SoftCommit.mayCountSlips(null));
    }

    private void write(File f, String s) throws Exception {
        Files.write(f.toPath(), s.getBytes(StandardCharsets.UTF_8));
    }

    private String read(File f) throws Exception {
        return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
    }

    @Test public void movedOutOfTheBackups() throws Exception {
        File old = new File(dir.getRoot(), "typo_habit.txt"), rest = new File(dir.getRoot(), "typo_habit.txt.new");
        File now = new File(new File(dir.getRoot(), "away"), "typo_habit.txt");
        MozkeyBridge.moveHabit(old, now);  // nothing there yet
        assertFalse(now.exists());
        write(old, "one");
        write(rest, "half");
        MozkeyBridge.moveHabit(old, now);
        assertEquals("one", read(now));
        assertFalse(old.exists() || rest.exists());
        write(old, "older");  // the newer one stays
        MozkeyBridge.moveHabit(old, now);
        assertEquals("one", read(now));
        assertFalse(old.exists());
        File at = MozkeyBridge.habitFile(RuntimeEnvironment.getApplication());
        assertTrue(at.getPath().startsWith(RuntimeEnvironment.getApplication().getNoBackupFilesDir().getPath()));
    }

    @Test public void theGreenIsAChoice() {
        int found = 0;
        for (Settings.Section s : Settings.SECTIONS) {
            for (Settings.Item i : s.items) {
                if (!Settings.TYPO_MARK.equals(i.key)) continue;
                ++found;
                assertEquals("true", i.def);
            }
        }
        assertEquals(1, found);
    }
}
