package app.morphe.extension.newx.misc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.newx.settings.NewXLogger;

public final class NavBarFilter {
    private NavBarFilter() {
    }

    /** Reorders and removes editor-configured enum tabs while preserving map values. */
    public static Map<Object, Object> filter(Map<Object, Object> tabData) {
        return filter(tabData, NavBarConfig.shared(), NavBarCatalog.tabIds(), true);
    }

    /** Package-private so pure-JVM tests can drive filtering with an isolated config. */
    static Map<Object, Object> filter(
            Map<Object, Object> tabData,
            NavBarConfig config,
            List<String> registeredTabIds,
            boolean recordLiveTabs
    ) {
        if (tabData == null || tabData.isEmpty()) return tabData;

        try {
            Set<String> hidden = config.hiddenTabs();
            List<Object> availableKeys = new ArrayList<>(tabData.size());
            List<String> availableTabIds = new ArrayList<>(tabData.size());
            for (Object key : tabData.keySet()) {
                if (key == null) continue;
                if (registeredTabIds != null && !registeredTabIds.isEmpty()
                        && !registeredTabIds.contains(key.toString())) {
                    continue;
                }
                availableKeys.add(key);
                availableTabIds.add(key.toString());
            }
            if (recordLiveTabs) {
                NavBarCatalog.updateLiveTabIds(availableTabIds);
            }

            List<String> orderedTabIds = config.shownTabs(availableTabIds);
            Map<String, Object> keysByTabId = new LinkedHashMap<>(availableKeys.size());
            Map<String, Object> valuesByTabId = new LinkedHashMap<>(availableKeys.size());
            for (Map.Entry<Object, Object> entry : tabData.entrySet()) {
                Object key = entry.getKey();
                if (key == null) continue;
                keysByTabId.put(key.toString(), key);
                valuesByTabId.put(key.toString(), entry.getValue());
            }

            Map<Object, Object> filtered = new LinkedHashMap<>(tabData.size());
            for (String tabId : orderedTabIds) {
                Object key = keysByTabId.get(tabId);
                if (key == null || hidden.contains(tabId)) continue;
                filtered.put(key, valuesByTabId.get(tabId));
            }

            if (filtered.isEmpty()) {
                // Hiding every tab would crash or blank the navigation bar; keep the first tab.
                for (Map.Entry<Object, Object> entry : tabData.entrySet()) {
                    if (entry.getKey() != null) {
                        filtered.put(entry.getKey(), entry.getValue());
                        break;
                    }
                }
                if (filtered.isEmpty()) return tabData;
            }

            List<Object> before = new ArrayList<>(tabData.keySet());
            List<Object> after = new ArrayList<>(filtered.keySet());
            return before.equals(after) ? tabData : filtered;
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to customize NewX navigation bar", exception);
            return tabData;
        }
    }
}
