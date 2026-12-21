package app.template.extension.hevalcontrols;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The home-screen categories of Patch settings (2026-12-19). A feature names its group
 * ({@link Feature#group}); without one the group is inferred from its category and name. The
 * feature's category is the section inside the group's page. Plain Java, so it runs in JVM tests.
 */
public final class Groups {
    /** One home-screen category. */
    public static final class Group {
        public final String key;
        public final String title;
        /** Icon key for {@code ui.Icons}. */
        public final String icon;

        Group(String key, String title, String icon) {
            this.key = key;
            this.title = title;
            this.icon = icon;
        }
    }

    public static final String SPOILERS = "spoilers", CONTENT = "content", CALLS = "calls", MESSAGES = "messages",
            TYPING = "typing", NAVIGATION = "navigation", APPEARANCE = "appearance",
            NOTIFICATIONS = "notifications", PROMOTIONS = "promotions", PRIVACY = "privacy",
            PERFORMANCE = "performance", GENERAL = "general";

    /** Home order: what users open the screen for first, then look and behaviour, then the rest. */
    public static final List<Group> ALL = Collections.unmodifiableList(Arrays.asList(
            new Group(SPOILERS, "Scores and spoilers", "eye_off"),
            new Group(CONTENT, "Screens and content", "list"),
            new Group(CALLS, "Calls and contacts", "phone"),
            new Group(MESSAGES, "Messages", "chat"),
            new Group(TYPING, "Typing", "keyboard"),
            new Group(NAVIGATION, "Navigation and behaviour", "compass"),
            new Group(APPEARANCE, "Appearance", "palette"),
            new Group(NOTIFICATIONS, "Notifications", "bell"),
            new Group(PROMOTIONS, "Pop-ups and promotions", "tag"),
            new Group(PRIVACY, "Privacy", "shield"),
            new Group(PERFORMANCE, "Performance", "gauge"),
            new Group(GENERAL, "Other", "sliders")));

    private Groups() { }

    /** Whether {@code key} names a group of {@link #ALL}. */
    public static boolean isValidKey(String key) {
        return byKey(key) != null;
    }

    /** The group with {@code key}, or null. */
    public static Group byKey(String key) {
        if (key == null || key.isEmpty()) return null;
        for (Group group : ALL) if (group.key.equals(key)) return group;
        return null;
    }

    /** Position in {@link #ALL}; unknown keys sort last. */
    public static int order(String key) {
        for (int i = 0; i < ALL.size(); i++) if (ALL.get(i).key.equals(key)) return i;
        return ALL.size();
    }

    /** The feature's group: its own when it names a known one, else inferred from its category and name. */
    public static Group of(Feature feature) {
        Group own = byKey(feature.group);
        return own != null ? own : byKey(infer(feature.category, feature.name));
    }

    /**
     * Group key for a feature that names none (bundles from before 2026-12-19, or a patch that relies
     * on its category). The category decides when it says something; the name only breaks ties.
     */
    public static String infer(String category, String name) {
        String key = inferFrom(category);
        if (key.equals(GENERAL)) key = inferFrom(name);
        return key;
    }

    /**
     * Word rules, first match wins. A word matches whole ("tab" is not "tabular", "call" is not "recall"); one ending in
     * '*' matches as a word start ("notification*" takes "notifications"). "rating" and "track" are left out on purpose:
     * player ratings and the Ticket Tracker are neither promotions nor privacy. Bundles since 2026-12-19 store every
     * row's group (the patch files it from HevalGroup.BY_CATEGORY), so this guess only serves older registries and may
     * differ from that table (it leaves "Sign-in" under Other).
     */
    private static final String[][] RULES = {
            {SPOILERS, "spoiler*"},
            {NOTIFICATIONS, "notification*", "alert*"},
            {PRIVACY, "privacy", "tracking", "telemetry", "analytics"},
            {PROMOTIONS, "promo*", "pop", "popup*", "banner*", "nag", "nags", "betting", "gambling", "odds", "offer*",
                    "marketing"},
            {PERFORMANCE, "performance", "animation*", "battery", "refresh*"},
            {APPEARANCE, "theme*", "look", "display", "appearance", "font*", "colour*", "color*", "glass", "amoled"},
            {TYPING, "typing", "keyboard*", "clipboard", "toolbar*", "gesture*", "gif*"},
            {CALLS, "call", "calls", "contact*"},
            {MESSAGES, "message*", "inbox", "sms"},
            {NAVIGATION, "tab", "tabs", "bar", "navigation", "menu*", "start", "behaviour", "browser", "link", "links"},
            {CONTENT, "match", "matches", "league*", "competition*", "countr*", "sport*", "news", "page*", "list", "lists",
                    "content"},
    };

    private static String inferFrom(String text) {
        String[] words = (text == null ? "" : text.toLowerCase(Locale.ROOT)).split("[^a-z0-9]+");
        for (String[] rule : RULES) {
            for (int i = 1; i < rule.length; i++) {
                String pattern = rule[i];
                boolean prefix = pattern.endsWith("*");
                String stem = prefix ? pattern.substring(0, pattern.length() - 1) : pattern;
                for (String word : words) {
                    if (prefix ? word.startsWith(stem) : word.equals(stem)) return rule[0];
                }
            }
        }
        return GENERAL;
    }
}
