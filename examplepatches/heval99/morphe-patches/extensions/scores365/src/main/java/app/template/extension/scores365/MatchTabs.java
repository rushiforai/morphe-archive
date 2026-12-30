package app.template.extension.scores365;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.template.extension.hevalcontrols.HevalSettings;

/**
 * The tabs of 365Scores' match page, by the app's tab enum names. The page groups them (match, news and
 * social, insights): each group is a pager page with its tabs in a strip.
 *
 * <ul>
 *   <li>"Hide match tabs" ({@link #HIDE_PREFIX} plus a key): {@link #hide} drops tabs from the groups before
 *       the pages are built, as if the match had no such tab; an empty group gets no page. A card on the
 *       Details tab that links to a dropped tab does nothing ({@link #isHidden}).</li>
 *   <li>"Default match tab" ({@link #START_PREFIX} plus a key, one choice): {@link #start} picks the tab a
 *       match opens on when the match has it.</li>
 * </ul>
 *
 * Details has no switch, and the odds and player prop tabs belong to the app's own betting setting. Any
 * failure leaves the page as the app builds it.
 */
@SuppressWarnings("unused")
public final class MatchTabs {
    static final String HIDE_PREFIX = "scores365.hide_match_tab_";
    static final String START_PREFIX = "scores365.match_tab_";

    /** The tab every match page starts on. */
    static final String DETAILS = "DETAILS";

    /** The enum names with a switch; a switch id is its prefix plus the name in lower case. */
    static final String[] TABS = {
        "LINEUPS", "PLAYER_STATISTICS", "STATISTICS", "STANDINGS", "PLAY_BY_PLAY", "POINT_BY_POINT",
        "HEAD_2_HEAD", "HIGHLIGHTS", "NEWS", "BUZZ", "SENDBIRD", "TRENDS",
    };

    private MatchTabs() {
    }

    /** A yes/no question about a feature id. */
    interface Check {
        boolean on(String id);
    }

    /** Reads something of the app's own classes. */
    interface Reader<T> {
        T of(Object owner);
    }

    static String id(String prefix, String name) {
        return prefix + name.toLowerCase(Locale.ROOT);
    }

    private static boolean known(String name) {
        for (String tab : TABS) {
            if (tab.equals(name)) return true;
        }
        return false;
    }

    static boolean hides(Object tab, Check check) {
        if (!(tab instanceof Enum)) return false;
        String name = ((Enum<?>) tab).name();
        return known(name) && check.on(id(HIDE_PREFIX, name));
    }

    /** Removes the hidden tabs from every group in place. */
    static void hide(Map<?, ?> groups, Reader<Enum<?>> tabOf, Check check) {
        for (Object group : groups.values()) {
            if (!(group instanceof Collection)) continue;
            for (Iterator<?> tabs = ((Collection<?>) group).iterator(); tabs.hasNext(); ) {
                if (hides(tabOf.of(tabs.next()), check)) tabs.remove();
            }
        }
    }

    /** The chosen start tab: the first option that is on, or null for Details (stock). */
    static String chosen(Check check) {
        for (String name : TABS) {
            if (check.on(id(START_PREFIX, name))) return name;
        }
        return null;
    }

    /** The tab called {@code name} on one of {@code pages}, or null when no page has it. */
    static Enum<?> find(List<?> pages, String name, Reader<Map<?, ?>> tabsOf) {
        for (Object page : pages) {
            Map<?, ?> tabs = tabsOf.of(page);
            if (tabs == null) continue;
            for (Object tab : tabs.keySet()) {
                if (tab instanceof Enum && ((Enum<?>) tab).name().equals(name)) return (Enum<?>) tab;
            }
        }
        return null;
    }

    private static final Check SETTINGS = new Check() {
        @Override
        public boolean on(String id) {
            return HevalSettings.isEnabled(id);
        }
    };

    /** Patched into the match page's tab list builder, once every group is filled. */
    public static void hide(Map<?, ?> groups) {
        try {
            hide(groups, new Reader<Enum<?>>() {
                @Override
                public Enum<?> of(Object owner) {
                    return tabOf(owner);
                }
            }, SETTINGS);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(id(HIDE_PREFIX, TABS[0]), failure);
        }
    }

    /** Patched into the method that moves the page to a tab another card links to. */
    public static boolean isHidden(Enum<?> tab) {
        try {
            return hides(tab, SETTINGS);
        } catch (Throwable failure) {
            HevalSettings.reportFailure(id(HIDE_PREFIX, TABS[0]), failure);
            return false;
        }
    }

    /**
     * Patched into the first build of the match page, after its {@code pages} are made and before one is
     * selected. {@code current} is the tab the page was asked for: anything but Details came from a link and
     * stays. A match Spoiler-free hides also opens on Details, since the other tabs can show how it went.
     */
    public static Enum<?> start(Enum<?> current, List<?> pages, Object game) {
        try {
            if (current == null || !DETAILS.equals(current.name()) || pages == null) return current;
            String name = chosen(SETTINGS);
            if (name == null || SpoilerTabs.hides(game)) return current;
            Enum<?> tab = find(pages, name, new Reader<Map<?, ?>>() {
                @Override
                public Map<?, ?> of(Object owner) {
                    try {
                        return tabsOf(owner);
                    } catch (ClassCastException otherPage) {
                        return null;
                    }
                }
            });
            return tab == null ? current : tab;
        } catch (Throwable failure) {
            HevalSettings.reportFailure(id(START_PREFIX, TABS[0]), failure);
            return current;
        }
    }

    /** The tab of a group's entry. Empty here; the patch writes the field read (R8 renames both). */
    static Enum<?> tabOf(Object entry) {
        return null;
    }

    /** The tabs of a pager page, by tab. Empty here; the patch writes the field read (R8 renames both). */
    static Map<?, ?> tabsOf(Object page) {
        return null;
    }
}
