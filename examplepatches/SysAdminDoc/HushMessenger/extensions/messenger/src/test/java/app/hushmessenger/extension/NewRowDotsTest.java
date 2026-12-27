package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

/** #149: a dot on a switch added since settings were last opened, on its category's row and on its name in the long list. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class NewRowDotsTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        store().edit().clear().commit();
        OpenSections.only();
        NewRowDots.nowForTests = 0;
    }

    @After public void clock() {
        NewRowDots.nowForTests = 0;
    }

    private static SharedPreferences store() {
        return RuntimeEnvironment.getApplication().getSharedPreferences(NewRowDots.FILE, Context.MODE_PRIVATE);
    }

    private static List<View> dotted(View view) {
        List<View> found = new ArrayList<>();
        if (NewRowDots.dotted(view)) found.add(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) found.addAll(dotted(group.getChildAt(i)));
        }
        return found;
    }

    private static View title(View root, String key) {
        return ((ViewGroup) root.findViewWithTag("title_line_" + key)).getChildAt(0);
    }

    private static View heading(View root, String section) {
        return ((ViewGroup) root.findViewWithTag("section_" + section)).getChildAt(0);
    }

    /** Stores what a first open built, less [key], as if this build had just added that switch. */
    private static void addedSince(String key) {
        Robolectric.buildActivity(SettingsActivity.class).setup().pause().stop().destroy();
        Set<String> seen = new HashSet<>(store().getStringSet(NewRowDots.SEEN, Set.of()));
        assertTrue(seen.remove(key));
        store().edit().putStringSet(NewRowDots.SEEN, seen).commit();
    }

    @Test public void freshInstallShowsNoDotAndCountsEverySwitchSeen() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertNotNull(root.findViewWithTag("typing"));
            assertEquals(List.of(), dotted(root));
        }
        Set<String> seen = store().getStringSet(NewRowDots.SEEN, null);
        assertNotNull(seen);
        assertTrue(seen.containsAll(List.of("typing", "light", "paused")));
        // A chat's own switch comes and goes as chats call, so it never reads as new.
        assertFalse(NewRowDots.counts(QuietCalls.CHAT_PREFIX + "42"));
        // The next open is no first one: nothing is new, and nothing gets a dot.
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertEquals(List.of(), dotted(screen.get().getWindow().getDecorView()));
        }
    }

    @Test public void newSwitchDotsItsTitleItsCategoryRowAndItsNameInTheList() {
        addedSince("typing");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            android.widget.LinearLayout row = root.findViewWithTag("category_conversations");
            // The grid's tile carries the dot too, so it shows whichever way the categories are laid out (#373).
            android.widget.LinearLayout tile = root.findViewWithTag(CategoryGrid.TILE + "conversations");
            assertEquals(List.of(heading(root, "conversations"), title(root, "typing"), CategoryGrid.title(tile), CategoryRows.title(row)),
                dotted(root));
            SettingsText text = new SettingsText(screen.get());
            // The row keeps its words: the dot says it on the side.
            assertEquals(text.get("conversations"), CategoryRows.title(row).getText().toString());
            assertEquals(text.get("conversations") + ". " + text.get("new_setting"), row.getContentDescription().toString());
            assertEquals(text.get("inbox"), root.findViewWithTag("category_inbox").getContentDescription().toString());
            // A switch reads its title, then "New", then its summary.
            String isNew = ". " + text.get("new_setting") + ". ";
            assertTrue(root.findViewWithTag("typing").getContentDescription().toString().contains(isNew));
            assertFalse(root.findViewWithTag("people").getContentDescription().toString().contains(isNew));
            // The name over its card in the long list says it in the table's case, not letter by letter in capitals.
            AccessibilityNodeInfo info = heading(root, "conversations").createAccessibilityNodeInfo();
            assertEquals(text.get("conversations") + ". " + text.get("new_setting"), info.getContentDescription().toString());
            assertNull(heading(root, "inbox").getContentDescription());
        }
    }

    @Test public void dotLastsTheVisitThatShowsIt() {
        addedSince("typing");
        // Left on the main page, settings never showed it: still new next time.
        Robolectric.buildActivity(SettingsActivity.class).setup().pause().stop().destroy();
        assertFalse(store().getStringSet(NewRowDots.SEEN, Set.of()).contains("typing"));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(NewRowDots.dotted(title(root, "typing")));
            root.findViewWithTag("category_conversations").performClick();
            assertTrue(root.findViewWithTag("typing").isShown());
            screen.get().onBackPressed();
            assertFalse(root.findViewWithTag("typing").isShown());
            // Seen once its page has been on show, and the dot stays until settings open again.
            screen.pause();
            assertTrue(store().getStringSet(NewRowDots.SEEN, Set.of()).contains("typing"));
            assertTrue(NewRowDots.dotted(title(root, "typing")));
            screen.stop();
        }
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertEquals(List.of(), dotted(screen.get().getWindow().getDecorView()));
        }
    }

    /** Opens settings, opens Conversations so Typing indicator is on show, goes back and closes them. */
    private static void visitConversations() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_conversations").performClick();
            assertTrue(root.findViewWithTag("typing").isShown());
            screen.get().onBackPressed();
            screen.pause().stop();
        }
    }

    private static boolean typingDotted() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            return NewRowDots.dotted(title(screen.get().getWindow().getDecorView(), "typing"));
        }
    }

    @Test public void markNewSettingsOffShowsNoDotAndCountsTheSwitchSeen() {
        addedSince("typing");
        NewRowDots.pick(RuntimeEnvironment.getApplication(), NewRowDots.OFF);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertEquals(List.of(), dotted(screen.get().getWindow().getDecorView()));
            screen.pause();
        }
        assertTrue(store().getStringSet(NewRowDots.SEEN, Set.of()).contains("typing"));
        // Turned back on, what came while it was off isn't new all at once.
        NewRowDots.pick(RuntimeEnvironment.getApplication(), NewRowDots.VISIT);
        assertFalse(typingDotted());
    }

    @Test public void someDaysKeepTheDotPastTheVisitUntilTheyHavePassed() {
        addedSince("typing");
        NewRowDots.pick(RuntimeEnvironment.getApplication(), NewRowDots.THREE_DAYS);
        long start = 1_800_000_000_000L;
        NewRowDots.nowForTests = start;
        visitConversations();
        // On show and left, but its three days have only started.
        assertFalse(store().getStringSet(NewRowDots.SEEN, Set.of()).contains("typing"));
        assertEquals(start, store().getLong(NewRowDots.FOUND + "typing", 0));
        NewRowDots.nowForTests = start + 2 * NewRowDots.DAY;
        assertTrue("Two days on, still new", typingDotted());
        visitConversations();
        assertEquals("Another visit doesn't start them again", start, store().getLong(NewRowDots.FOUND + "typing", 0));
        NewRowDots.nowForTests = start + 3 * NewRowDots.DAY;
        assertFalse("Three days on, no dot", typingDotted());
        assertTrue(store().getStringSet(NewRowDots.SEEN, Set.of()).contains("typing"));
        assertFalse("Its time goes once it's seen", store().contains(NewRowDots.FOUND + "typing"));
    }

    @Test public void aClockThatWentBackStartsTheDaysAgain() {
        addedSince("typing");
        NewRowDots.pick(RuntimeEnvironment.getApplication(), NewRowDots.SEVEN_DAYS);
        long start = 1_800_000_000_000L;
        NewRowDots.nowForTests = start;
        visitConversations();
        NewRowDots.nowForTests = start - NewRowDots.DAY;
        assertTrue(typingDotted());
        visitConversations();
        assertEquals(start - NewRowDots.DAY, store().getLong(NewRowDots.FOUND + "typing", 0));
    }

    @Test public void theMainPageRowPicksHowLongAndSearchFindsIt() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            SettingsText text = new SettingsText(screen.get());
            View row = root.findViewWithTag(NewRowMarkRow.ROW);
            TextView line = root.findViewWithTag(NewRowMarkRow.ROW + "_summary");
            assertEquals(text.get("new_setting_mark_help_visit"), line.getText().toString());
            assertEquals(text.get("new_setting_mark") + ". " + text.get("new_setting_mark_help_visit"), row.getContentDescription().toString());
            row.performClick();
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            View sheet = ShadowDialog.getLatestDialog().getWindow().getDecorView();
            for (String mark : NewRowDots.MARKS) {
                RadioButton choice = sheet.findViewWithTag(NewRowMarkRow.ROW + "_" + mark);
                assertEquals(text.get("new_setting_mark_" + mark), choice.getText().toString());
                assertEquals(NewRowDots.VISIT.equals(mark), choice.isChecked());
            }
            ((RadioButton) sheet.findViewWithTag(NewRowMarkRow.ROW + "_" + NewRowDots.SEVEN_DAYS)).performClick();
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(NewRowDots.SEVEN_DAYS, store().getString(NewRowDots.MARK, null));
            assertNull(screen.get().newRowMark.openSheet());
            assertFalse(ShadowDialog.getLatestDialog().isShowing());
            String days = text.get("new_setting_mark_help_days", text.get("new_setting_mark_7d"));
            assertEquals(days, line.getText().toString());
            assertEquals(text.get("new_setting_mark") + ". " + days, row.getContentDescription().toString());
            assertEquals(text.get("new_setting_mark_picked", text.get("new_setting_mark_7d")), ShadowToast.getTextOfLatestToast());
            // Not a choice to carry to another phone.
            assertNull(Settings.preferences.getAll().get(NewRowDots.MARK));

            EditText search = root.findViewWithTag("find_control");
            search.setText("mark new");
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertTrue(row.isShown());
            assertFalse(root.findViewWithTag("view_toggle").isShown());
        }
        assertEquals(NewRowDots.SEVEN_DAYS, NewRowDots.mark(RuntimeEnvironment.getApplication()));
    }

    @Test public void aMarkThisBuildDoesntKnowReadsAsTheDefault() {
        store().edit().putString(NewRowDots.MARK, "fortnight").commit();
        assertEquals(NewRowDots.VISIT, NewRowDots.mark(RuntimeEnvironment.getApplication()));
        store().edit().putInt(NewRowDots.MARK, 3).commit();
        assertEquals(NewRowDots.VISIT, NewRowDots.mark(RuntimeEnvironment.getApplication()));
    }
}
