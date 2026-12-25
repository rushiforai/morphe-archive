package app.hushmessenger.extension;

import android.content.Context;
import com.facebook.messaging.model.threadkey.ThreadKey;
import com.facebook.xapp.messaging.composer.theme.customization.model.ThemeCustomizationPickerParams;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Recent themes first (#282): a chat's theme changes are kept per account and only reorder the themes the server sent. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class ThemeHistoryTest {
    /** Stands in for Messenger's ThreadThemeInfo, whose toString() labels its fields the way 591's does. */
    static final class FakeTheme {
        final String A0f;
        final String A0l;
        private final long id;
        private final boolean deprecated;

        FakeTheme(String name, long id, boolean deprecated) {
            A0f = name;
            A0l = "hash" + id;
            this.id = id;
            this.deprecated = deprecated;
        }

        @Override public String toString() {
            String ids = id == 0 ? "" : ", normalThemeId=" + id + ", previewAssetUri=null, themeId=" + id;
            return "ThreadThemeInfo{accessibilityLabel=" + A0f + ", aiGeneratedBackgroundUri=null, isDeprecated=" + deprecated + ids +
                ", type=null, variantHash=" + A0l + "}";
        }
    }

    /** Stands in for Messenger's theme picker fragment, which holds its parameters. */
    static final class FakePicker {
        final ThemeCustomizationPickerParams params;

        FakePicker(ThreadKey thread) {
            params = new ThemeCustomizationPickerParams(thread);
        }
    }

    private Context context;
    private final ThreadKey sam = new ThreadKey(TimeUnit.SECONDS, 100);
    private final ThreadKey alex = new ThreadKey(TimeUnit.SECONDS, 200);

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        ThemeHistory.resetForTests();
        File folder = context.getDatabasePath(ThemeHistory.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        assertTrue(new File(folder, "msys_database_100").createNewFile());
        Settings.preferences.edit().clear().commit();
    }

    @After public void restore() {
        ThemeHistory.resetForTests();
    }

    @Test public void aChatsRecentThemesMoveToTheFrontOnlyWhenTheServerStillSendsThem() throws Exception {
        FakeTheme defaults = new FakeTheme("Default", 1, false);
        FakeTheme lofi = new FakeTheme("Lo-Fi", 11, false);
        FakeTheme love = new FakeTheme("Love", 22, false);
        FakeTheme ocean = new FakeTheme("Ocean", 33, false);
        FakeTheme berry = new FakeTheme("Berry", 44, false);
        FakeTheme retired = new FakeTheme("Retired", 55, false);

        // Off: nothing is kept and the picker gets its own list back.
        ThemeHistory.changed(sam, lofi);
        assertEquals("", Settings.preferences.getString(ThemeHistory.SAVED + "100", ""));
        assertEquals(0, Settings.lastActive(ThemeHistory.KEY));

        Settings.preferences.edit().putBoolean(ThemeHistory.KEY, true).commit();
        for (FakeTheme theme : new FakeTheme[] {retired, lofi, love, ocean}) ThemeHistory.changed(sam, theme);
        ThemeHistory.changed(alex, berry);
        ThemeHistory.changed(sam, ocean);
        assertTrue("Counted as in use", Settings.lastActive(ThemeHistory.KEY) > 0);
        List<ThemeHistory.Theme> recent = ThemeHistory.recent(String.valueOf(sam));
        assertEquals(Arrays.asList("Ocean", "Love", "Lo-Fi", "Retired"), names(recent));
        assertEquals(33, recent.get(0).id);
        assertEquals(Arrays.asList("Berry"), names(ThemeHistory.recent(String.valueOf(alex))));

        // The server's list no longer has Retired: Sam's other recent themes come first, Ocean (the chat's own) stays put.
        List<Object> server = Arrays.asList(defaults, lofi, berry, ocean, love);
        assertEquals(Arrays.asList(love, lofi, defaults, berry, ocean), ThemeHistory.reorder(server, recent, ThemeHistory.Theme.of(ocean)));
        // A theme the server marks as going away isn't moved, and a theme with no ids is matched by its name.
        FakeTheme leaving = new FakeTheme("Love", 22, true);
        FakeTheme unnamedIds = new FakeTheme("Lo-Fi", 0, false);
        assertEquals(Arrays.asList(unnamedIds, defaults, leaving),
            ThemeHistory.reorder(Arrays.asList(defaults, leaving, unnamedIds), recent, ThemeHistory.Theme.of(ocean)));
        assertNull("Nothing to move", ThemeHistory.reorder(Arrays.asList(defaults, berry), recent, null));

        // The picker finds its chat through its parameters and counts the chat's current theme; a list that isn't
        // Messenger's own ImmutableList can't be rebuilt, so it comes back as it was.
        FakePicker picker = new FakePicker(alex);
        assertEquals(String.valueOf(alex), ThemeHistory.chatOf(picker));
        List<Object> plain = new ArrayList<>(server);
        assertSame(plain, ThemeHistory.picking(picker, lofi, plain));
        assertEquals(Arrays.asList("Lo-Fi", "Berry"), names(ThemeHistory.recent(String.valueOf(alex))));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    private static List<String> names(List<ThemeHistory.Theme> themes) {
        List<String> names = new ArrayList<>();
        for (ThemeHistory.Theme theme : themes) names.add(theme.name);
        return names;
    }
}
