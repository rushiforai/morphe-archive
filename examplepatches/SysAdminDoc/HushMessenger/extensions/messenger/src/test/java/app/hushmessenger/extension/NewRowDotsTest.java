package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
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
}
