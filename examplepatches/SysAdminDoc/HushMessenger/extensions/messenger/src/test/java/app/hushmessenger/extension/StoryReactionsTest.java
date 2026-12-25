package app.hushmessenger.extension;

import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.facebook.auth.usersession.FbUserSession;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class StoryReactionsTest {
    private static final String LIKE = new String(Character.toChars(0x1F44D));
    private static final String HEART = new String(Character.toChars(0x2764));
    private static final String UNICORN = new String(Character.toChars(0x1F984));
    private static final String CACTUS = new String(Character.toChars(0x1F335));

    /** 591's emoji list holder (LX/Sm6): the list the row is built from and a set beside it. */
    static final class Holder {
        final List<String> A00 = new LinkedList<>();
        final Set<String> A01 = new HashSet<>();
    }

    /**
     * MontageViewerReactionsComposerScrollView cut down: its strip, list holder and emoji-to-view map, and a static fill
     * that asks the extension first the way the patched one does, reuses each emoji's view, and drops the strip's views
     * it didn't build, the + included.
     */
    public static final class Row extends HorizontalScrollView {
        public ViewGroup A01;
        public final Holder A0K = new Holder();
        public final Map<String, View> A0N = new HashMap<>();
        static int fills;
        static final List<String> sent = new ArrayList<>();

        public Row(Context context) {
            super(context);
            A01 = new LinearLayout(context);
            addView(A01);
        }

        static void A04(FbUserSession session, Row row) {
            StoryReactions.populating(session, row);
            fills++;
            Set<View> built = new HashSet<>();
            for (String emoji : row.A0K.A00) {
                View view = row.A0N.get(emoji);
                if (view == null) {
                    TextView made = new TextView(row.getContext());
                    made.setText(emoji);
                    made.setLayoutParams(new LinearLayout.LayoutParams(40, 40));
                    made.setOnClickListener(tapped -> sent.add(emoji));
                    row.A01.addView(made);
                    row.A0N.put(emoji, made);
                    view = made;
                }
                built.add(view);
            }
            for (int i = row.A01.getChildCount() - 1; i >= 0; i--) {
                if (!built.contains(row.A01.getChildAt(i))) row.A01.removeViewAt(i);
            }
        }
    }

    private final FbUserSession session = new FbUserSession("1");

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
        StoryReactions.resetForTests();
        Row.fills = 0;
        Row.sent.clear();
    }

    @After public void forget() {
        StoryReactions.resetForTests();
    }

    private Row row() {
        Row row = new Row(RuntimeEnvironment.getApplication());
        row.A0K.A00.addAll(Arrays.asList(LIKE, HEART));
        return row;
    }

    private static int pluses(Row row) {
        int count = 0;
        for (int i = 0; i < row.A01.getChildCount(); i++) if (StoryReactions.PLUS_TAG.equals(row.A01.getChildAt(i).getTag())) count++;
        return count;
    }

    @Test public void theRowGetsTheKeptPicksAndOnePlusAtTheEndOnlyWhileTheSwitchIsOn() {
        Settings.preferences.edit().putString(StoryReactions.PICKS, UNICORN + "\n" + CACTUS).commit();
        Row off = row();
        Row.A04(session, off);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("Off leaves Messenger's row alone", Arrays.asList(LIKE, HEART), off.A0K.A00);
        assertEquals(0, pluses(off));

        Settings.preferences.edit().putBoolean(StoryReactions.KEY, true).commit();
        Row row = row();
        Row.A04(session, row);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Arrays.asList(LIKE, HEART, UNICORN, CACTUS), row.A0K.A00);
        assertEquals(1, pluses(row));
        assertEquals(StoryReactions.PLUS_TAG, row.A01.getChildAt(row.A01.getChildCount() - 1).getTag());
        // Messenger's next fill drops the + with the other views it didn't build; it comes back once, still last.
        Row.A04(session, row);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Arrays.asList(LIKE, HEART, UNICORN, CACTUS), row.A0K.A00);
        assertEquals(1, pluses(row));
        assertEquals(StoryReactions.PLUS_TAG, row.A01.getChildAt(row.A01.getChildCount() - 1).getTag());
        assertTrue(Settings.lastActive(StoryReactions.KEY) > 0);
    }

    @Test public void aPickJoinsTheRowIsTappedThroughMessengersOwnViewAndIsKeptNewestFirst() {
        Settings.preferences.edit().putBoolean(StoryReactions.KEY, true).commit();
        Row row = row();
        Row.A04(session, row);
        shadowOf(Looper.getMainLooper()).idle();
        StoryReactions.react(row, UNICORN);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("The row was filled again for the pick", 2, Row.fills);
        assertEquals(Arrays.asList(UNICORN), Row.sent);
        assertEquals(Arrays.asList(LIKE, HEART, UNICORN), row.A0K.A00);
        assertEquals(Arrays.asList(UNICORN), StoryReactions.picks());

        for (String word : new String[] {"", "hi", "a b", "1", UNICORN + " " + CACTUS, "############"}) {
            assertFalse(word, StoryReactions.usable(word));
        }
        StoryReactions.react(row, "hello");
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals("Words aren't sent", 1, Row.sent.size());

        for (int i = 0; i < 7; i++) StoryReactions.keep(new String(Character.toChars(0x1F600 + i)));
        StoryReactions.keep(UNICORN);
        List<String> picks = StoryReactions.picks();
        assertEquals(StoryReactions.MAX_PICKS, picks.size());
        assertEquals(UNICORN, picks.get(0));
        assertEquals(new String(Character.toChars(0x1F606)), picks.get(1));
    }

    @Test public void theSwitchSitsUnderNavigationStartsOffAndIsExperimental() {
        assertTrue(Settings.installed.contains(StoryReactions.KEY));
        String[] row = Arrays.stream(SettingsActivity.CONTROLS).filter(c -> c[0].equals(StoryReactions.KEY)).findFirst().orElseThrow();
        assertEquals("navigation", row[3]);
        assertTrue(SettingsActivity.EXPERIMENTAL.contains(StoryReactions.KEY));
        assertFalse(Settings.preferences.contains(StoryReactions.KEY));
        assertFalse(Settings.wouldUse(StoryReactions.KEY));
    }
}
