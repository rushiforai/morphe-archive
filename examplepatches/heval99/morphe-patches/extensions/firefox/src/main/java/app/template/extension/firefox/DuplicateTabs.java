package app.template.extension.firefox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Which tabs are duplicates. Plain Java; an address is only compared, never kept or logged. */
final class DuplicateTabs {
    static final class Tab {
        final String id;
        final String url;
        final long lastAccess;
        /** False for a tab that must stay: in a tab group, or playing. */
        final boolean closable;

        Tab(String id, String url, long lastAccess, boolean closable) {
            this.id = id;
            this.url = url;
            this.lastAccess = lastAccess;
            this.closable = closable;
        }
    }

    private DuplicateTabs() {
    }

    /**
     * The ids to close among tabs that are all normal or all private. Of the tabs with exactly the same address one stays:
     * the selected one, otherwise the one used last (never used: the last in the list). Tabs that are not closable stay as
     * well, and can be the one that stays.
     */
    static List<String> toClose(List<Tab> tabs, String selectedId) {
        Map<String, Tab> kept = new HashMap<>();
        for (Tab tab : tabs) {
            if (!hasPage(tab.url)) continue;
            Tab best = kept.get(tab.url);
            if (best == null || staysInsteadOf(tab, best, selectedId)) kept.put(tab.url, tab);
        }
        List<String> ids = new ArrayList<>();
        for (Tab tab : tabs) {
            if (tab.closable && hasPage(tab.url) && kept.get(tab.url) != tab) ids.add(tab.id);
        }
        return ids;
    }

    private static boolean staysInsteadOf(Tab tab, Tab best, String selectedId) {
        if (best.id.equals(selectedId)) return false;
        return tab.id.equals(selectedId) || tab.lastAccess >= best.lastAccess;
    }

    /** New tabs and empty pages share an address without being copies of one page. */
    private static boolean hasPage(String url) {
        return url != null && !url.trim().isEmpty() && !url.equalsIgnoreCase("about:home") && !url.equalsIgnoreCase("about:blank");
    }
}
