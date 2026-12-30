package app.template.extension.firefox;

import org.mozilla.fenix.tabstray.controller.DefaultTabManagerController;
import org.mozilla.fenix.tabstray.data.TabsTrayItem;
import org.mozilla.fenix.tabstray.redux.state.Page;
import org.mozilla.fenix.tabstray.redux.state.TabsTrayState;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/** The entry "Close N duplicate tabs" in the menu of the tab manager. All calls come from the main thread. */
public final class CloseDuplicateTabs {
    private CloseDuplicateTabs() {
    }

    /** The text of the entry, or null when the open page has no duplicates. */
    public static String label(TabsTrayState state) {
        int count = tabsToClose(state).size();
        if (count == 0) return null;
        return count == 1 ? "Close 1 duplicate tab" : "Close " + count + " duplicate tabs";
    }

    /** The menu with the entry in front of the last one ("Close all tabs", when there is one). */
    public static List<Object> withEntry(List<?> items, Object entry) {
        List<Object> all = new ArrayList<>(items);
        all.add(Math.max(0, all.size() - 1), entry);
        return all;
    }

    /** The ids of the duplicates on the open page: normal tabs or private tabs, never both. */
    public static List<String> tabsToClose(TabsTrayState state) {
        try {
            return duplicates(state);
        } catch (RuntimeException | LinkageError e) {
            // The menu then has no entry, instead of the tab manager not opening.
            Log.w("CloseDuplicateTabs", "The open tabs could not be read", e);
            return new ArrayList<>();
        }
    }

    private static List<String> duplicates(TabsTrayState state) {
        List<DuplicateTabs.Tab> tabs = new ArrayList<>();
        Page page = state.getSelectedPage();
        if (page == Page.NormalTabs) {
            // Undo puts the tabs back in the order of this list, each at its old place. The app keeps no common order
            // here; inactive tabs are the older ones and mostly come first in the browser.
            add(state.getInactiveTabs().getTabs(), true, tabs);
            add(state.getNormalTabsState().getItems(), true, tabs);
        } else if (page == Page.PrivateTabs && !state.getPrivateBrowsing().isLocked()) {
            add(state.getPrivateBrowsing().getTabs(), true, tabs);
        }
        return DuplicateTabs.toClose(tabs, state.getSelectedTabId());
    }

    public static boolean onPrivatePage(TabsTrayState state) {
        return state.getSelectedPage() == Page.PrivateTabs;
    }

    private static void add(List<?> items, boolean closable, List<DuplicateTabs.Tab> tabs) {
        for (Object item : items) {
            if (item instanceof TabsTrayItem.Tab) {
                TabsTrayItem.Tab tab = (TabsTrayItem.Tab) item;
                tabs.add(new DuplicateTabs.Tab(tab.getId(), tab.getUrl(), tab.getLastAccess(), closable && !tab.isMediaActive()));
            } else if (item instanceof TabsTrayItem.TabGroup) {
                add(((TabsTrayItem.TabGroup) item).getTabs(), false, tabs);
            }
        }
    }

    /** The tap on the entry. The patch makes it one of the app's own click functions, whose type is renamed per version. */
    public static final class Click {
        /** One for all menus: Compose redraws an open menu whose entries are not equal to the last ones. */
        public static final Click INSTANCE = new Click();

        private Click() {
        }

        public Object invoke() {
            DefaultTabManagerController open = TabManager.controller();
            if (open != null) open.morpheCloseDuplicateTabs();
            return null;
        }
    }
}
