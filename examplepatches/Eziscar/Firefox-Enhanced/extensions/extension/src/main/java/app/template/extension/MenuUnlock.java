package app.template.extension;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/** Widens the lists that limit what Firefox's own "Customize menu" screen can change. */
public final class MenuUnlock {
    private MenuUnlock() {}

    /** Called with each set Firefox's menu configuration stores; told apart by content. */
    public static Set<Object> adjust(Set<Object> ids) {
        if (ids == null) return null;
        // "Cannot be removed" lists: the settings section, and the Settings item.
        if (ids.size() == 1 && (ids.contains("accounts_and_settings") || ids.contains("settings"))) {
            return new HashSet<>();
        }
        // "Items can be edited" list: give every section with several items the pencil.
        if (ids.contains("tools")) {
            Set<Object> all = new LinkedHashSet<>(ids);
            all.add("library");
            all.add("page_controls");
            all.add("accounts_and_settings");
            all.add("tabs_controls");
            return all;
        }
        return ids;
    }
}
