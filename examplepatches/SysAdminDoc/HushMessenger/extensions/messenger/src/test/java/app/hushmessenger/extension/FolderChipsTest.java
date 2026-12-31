package app.hushmessenger.extension;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import com.google.common.collect.ImmutableList;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Folders in the inbox tabs (#447): a chip per folder after Messenger's own, a tap on one, and the chip lit for it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class FolderChipsTest {
    /** Messenger's chip, LX/6h2 on 591's 500: its badge style, then its label. */
    static final class Chip {
        final Badge A00;
        final Label A01;

        Chip(Badge A00, Label A01) {
            this.A00 = A00;
            this.A01 = A01;
        }
    }

    /** The chip's label, LX/6h1: its icon, then its words. */
    static final class Label {
        final Icon A00;
        final CharSequence A01;

        Label(Icon A00, CharSequence A01) {
            this.A00 = A00;
            this.A01 = A01;
        }
    }

    /** LX/7ql, the chip's badge style. */
    static final class Badge {}

    /** LX/1pt, the label's icon. */
    static final class Icon {}

    /** LX/24n, Messenger's filter behind each of its chips; its names are Messenger's own. */
    enum Filter { ALL, UNREAD, GROUPS }

    private Context context;

    @Before public void reset() throws Exception {
        context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().putBoolean(ChatFolders.KEY, true).putBoolean(FolderChips.KEY, true).commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
        folder.mkdirs();
        for (File old : folder.listFiles()) old.delete();
        assertTrue(new File(folder, "msys_database_100").createNewFile());
        restore();
        ChatHiding.route = ChatHiding.Route.of(ChatHidingTest.ROUTE, ChatHidingTest.class.getClassLoader());
    }

    @After public void restore() {
        ChatFolders.resetForTests();
        ChatHiding.resetForTests();
        FolderChips.resetForTests();
    }

    private static Chip chip(String name) {
        return new Chip(new Badge(), new Label(new Icon(), name));
    }

    private static List<String> labels(Object row) {
        List<String> labels = new ArrayList<>();
        for (Object chip : (List<?>) row) labels.add(((Chip) chip).A01.A01.toString());
        return labels;
    }

    private static String made(String name) {
        String id = ChatFolders.create(name);
        assertTrue(id, ChatFolders.isId(id));
        return id;
    }

    @Test public void eachFolderGetsAChipAfterMessengersOwnAndTheShownFolderKeepsItsChipLit() {
        String family = made("Family"), work = made("Work");
        Chip all = chip("All"), unread = chip("Unread"), groups = chip("Groups");
        List<Filter> filters = Arrays.asList(Filter.ALL, Filter.UNREAD, Filter.GROUPS);
        assertTrue(ChatFolders.show(work));
        assertEquals("After a start Messenger asks before the row's first build", 4, FolderChips.selected(filters, Filter.ALL));
        assertTrue(ChatFolders.show(null));

        Object row = FolderChips.chips(ImmutableList.of(all, unread, groups));
        assertTrue("Still Messenger's own kind of list", row instanceof ImmutableList);
        assertEquals(Arrays.asList("All", "Unread", "Groups", "Family", "Work"), labels(row));
        assertSame(all, ((List<?>) row).get(0));
        assertSame(groups, ((List<?>) row).get(2));
        // A folder's chip is Messenger's plain chip: no badge and no icon, so the row draws it like its own.
        Chip workChip = (Chip) ((List<?>) row).get(4);
        assertNull(workChip.A00);
        assertNull(workChip.A01.A00);

        assertEquals("Nothing shown, so Messenger lights its own chip", -1, FolderChips.selected(filters, Filter.ALL));
        FolderChips.picked(filters, 4);
        assertEquals(work, ChatFolders.shown());
        assertEquals("Messenger shows All under the folder, and every redraw lights Work", 4, FolderChips.selected(filters, Filter.ALL));
        assertEquals(-1, FolderChips.selected(filters, Filter.UNREAD));

        FolderChips.picked(filters, 1);
        assertNull("One of Messenger's own chips shows every chat again", ChatFolders.shown());
        assertEquals(-1, FolderChips.selected(filters, Filter.ALL));

        assertTrue(ChatFolders.show(family));
        assertEquals("A folder the logo's long press picked lights its chip too", 3, FolderChips.selected(filters, Filter.ALL));
        assertTrue(Settings.hookErrors.isEmpty());
        assertTrue(Settings.activeAt.containsKey(ChatFolders.KEY));
    }

    @Test public void offWithoutFoldersOrOnARowItCantReadTheRowAndItsTapsStayMessengers() {
        ImmutableList<Object> stock = ImmutableList.of(chip("All"), chip("Unread"));
        List<Filter> filters = Arrays.asList(Filter.ALL, Filter.UNREAD);
        assertSame("No folders yet", stock, FolderChips.chips(stock));
        String family = made("Family");

        Settings.preferences.edit().putBoolean(FolderChips.KEY, false).commit();
        assertSame("Off", stock, FolderChips.chips(stock));
        FolderChips.picked(filters, 2);
        assertNull(ChatFolders.shown());

        Settings.preferences.edit().putBoolean(FolderChips.KEY, true).commit();
        assertEquals(Arrays.asList("All", "Unread", "Family"), labels(FolderChips.chips(stock)));
        // Messenger's filters no longer match its chips one for one, so the chip past them isn't taken for a folder.
        FolderChips.picked(Arrays.asList(Filter.ALL, Filter.UNREAD, Filter.GROUPS), 2);
        assertNull(ChatFolders.shown());
        assertEquals(-1, FolderChips.selected(Arrays.asList(Filter.ALL, Filter.UNREAD, Filter.GROUPS), Filter.ALL));
        FolderChips.picked(filters, 2);
        assertEquals(family, ChatFolders.shown());

        Settings.preferences.edit().putBoolean(ChatFolders.KEY, false).commit();
        assertSame("Chat folders off takes its choice with it", stock, FolderChips.chips(stock));
        assertEquals(-1, FolderChips.selected(filters, Filter.ALL));

        Settings.preferences.edit().putBoolean(ChatFolders.KEY, true).commit();
        ImmutableList<Object> strange = ImmutableList.of(new Object());
        assertSame("A chip with no label to copy leaves the row as it was", strange, FolderChips.chips(strange));
        assertTrue(Settings.hookErrors.containsKey(ChatFolders.KEY));
        assertEquals("and no folder chip is lit, since the row has none", -1, FolderChips.selected(filters, Filter.ALL));
    }

    @Test public void theChoiceSitsUnderChatFoldersAndStartsOff() {
        assertEquals(ChatFolders.KEY, Settings.SUB_SWITCHES.get(FolderChips.KEY));
        assertTrue(SettingsActivity.EXPERIMENTAL.contains(FolderChips.KEY));
        Settings.preferences.edit().clear().putBoolean(ChatFolders.KEY, true).commit();
        assertFalse(FolderChips.on());
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            View title = root.findViewWithTag("title_line_" + FolderChips.KEY);
            assertNotNull("Its row is in settings", title);
            View owner = root.findViewWithTag("title_line_" + ChatFolders.KEY);
            assertNotNull(owner);
            ViewGroup meet = (ViewGroup) owner.getParent();
            while (!holds(meet, title)) meet = (ViewGroup) meet.getParent();
            assertFalse("in the block Chat folders heads, not just the same page",
                holds(meet, root.findViewWithTag("title_line_" + ChatHiding.KEY)));
        }
    }

    private static boolean holds(ViewGroup group, View view) {
        for (View at = view; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null) {
            if (at == group) return true;
        }
        return false;
    }
}
