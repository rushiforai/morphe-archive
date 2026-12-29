package app.aapam.extension.hotstarmobile;

import java.util.ArrayList;
import java.util.List;

/**
 * Filters sponsored/partner WebView tabs (such as "Order Food" / Swiggy) out of
 * {@code BffAdaptiveTabContainerWidget} without relying on obfuscated field names.
 */
public final class LiveAdTabFilter {

    private static final String TAG = "HotstarTabs";

    private static final String[] BLOCKED_MARKERS = new String[] {
        "webviewnavigationaction",
        "webviewpagenavigationaction",
        "externalnavigationaction",
        "preloadwebviewaction",
        "pill_first_swiggy",
        "pill_second_swiggy",
        "swiggy",
        "order food",
    };

    private LiveAdTabFilter() {
    }

    public static List<?> filterTabs(List<?> tabs) {
        if (tabs == null || tabs.isEmpty()) {
            return tabs;
        }
        List<Object> out = new ArrayList<Object>(tabs.size());
        for (int i = 0; i < tabs.size(); i++) {
            Object tab = tabs.get(i);
            if (isBlockedTab(tab)) {
                continue;
            }
            out.add(tab);
        }
        return out;
    }

    public static ArrayList<?> filterTabsArrayList(ArrayList<?> tabs) {
        if (tabs == null || tabs.isEmpty()) {
            return tabs;
        }
        ArrayList<Object> out = new ArrayList<Object>(tabs.size());
        for (int i = 0; i < tabs.size(); i++) {
            Object tab = tabs.get(i);
            if (isBlockedTab(tab)) {
                continue;
            }
            out.add(tab);
        }
        return out;
    }

    private static boolean isBlockedTab(Object tab) {
        if (tab == null) {
            return false;
        }
        try {
            String desc = tab.toString();
            if (desc == null) {
                return false;
            }
            String lower = desc.toLowerCase();
            String matched = null;
            for (int i = 0; i < BLOCKED_MARKERS.length; i++) {
                if (lower.contains(BLOCKED_MARKERS[i])) {
                    matched = BLOCKED_MARKERS[i];
                    break;
                }
            }
            String preview = extractTitle(desc);
            if (matched != null) {
                MobileLog.d(TAG, "DROP title=\"" + preview + "\" marker=" + matched);
                return true;
            }
            MobileLog.d(TAG, "KEEP title=\"" + preview + "\"");
        } catch (Throwable t) {
            MobileLog.d(TAG, "filter error: " + t.getMessage());
        }
        return false;
    }

    private static String extractTitle(String desc) {
        int start = desc.indexOf("title=");
        if (start < 0) {
            return desc.length() > 80 ? desc.substring(0, 80) : desc;
        }
        start += 6;
        int end = desc.indexOf(',', start);
        if (end < 0) {
            end = desc.length();
        }
        return desc.substring(start, Math.min(end, start + 60));
    }
}
