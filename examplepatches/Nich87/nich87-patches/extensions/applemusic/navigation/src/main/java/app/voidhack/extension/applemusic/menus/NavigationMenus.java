package app.voidhack.extension.applemusic.menus;

import app.voidhack.extension.applemusic.shared.NavigationTabHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class NavigationMenus {
    public interface Tab {
        Enum<?> navigationDestination();
    }

    public interface History {
        Object findNavigationFragment(String tag);
    }

    private static final String[] DESTINATIONS = {"HOME", "NEW", "RADIO", "LIBRARY", "SEARCH"};

    private NavigationMenus() {}

    private static boolean hidden(String name) {
        return NavigationTabHelper.hidden("nav_" + name.toLowerCase(Locale.ROOT));
    }

    public static List<Tab> visibleTabs(List<Tab> tabs) {
        if (tabs == null) return null;

        ArrayList<Tab> visible = null;
        Tab firstDestination = null;
        boolean hasVisibleDestination = false;
        for (int index = 0; index < tabs.size(); index++) {
            Tab tab = tabs.get(index);
            Enum<?> destination = tab.navigationDestination();
            if (firstDestination == null && destination != null) firstDestination = tab;
            if (destination != null && hidden(destination.name())) {
                if (visible == null) visible = new ArrayList<>(tabs.subList(0, index));
            } else {
                if (destination != null) hasVisibleDestination = true;
                if (visible != null) visible.add(tab);
            }
        }
        if (visible == null) return tabs;
        // The storefront may supply only a subset of the destinations enabled in Settings.
        return hasVisibleDestination ? visible : Collections.singletonList(firstDestination);
    }

    public static Enum<?> route(Enum<?> requested, List<Tab> tabs) {
        if (tabs == null || !hidden(requested.name())) return requested;
        Enum<?> fallback = null;
        for (Tab tab : visibleTabs(tabs)) {
            Enum<?> destination = tab.navigationDestination();
            if (destination == requested) return requested;
            if (destination != null && (fallback == null || "NEW".equals(destination.name()))) {
                fallback = destination;
            }
        }
        return fallback == null ? requested : fallback;
    }

    public static boolean hasHiddenHistory(History history, List<Tab> tabs) {
        List<Tab> visibleTabs = visibleTabs(tabs);
        if (visibleTabs == tabs) return false;
        for (String name : DESTINATIONS) {
            if (!hidden(name) || history.findNavigationFragment(name) == null) continue;
            boolean visible = false;
            for (Tab tab : visibleTabs) {
                Enum<?> destination = tab.navigationDestination();
                if (destination != null && name.equals(destination.name())) {
                    visible = true;
                    break;
                }
            }
            if (!visible) return true;
        }
        return false;
    }
}
