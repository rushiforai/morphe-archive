/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 *
 * Modified for HushPine (PineDrama), 2026: PineDrama's tabs.
 */
package app.morphe.extension.pinedrama.navigation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The tabs above the feed. The server picks which ones an account gets and swaps them without
 * notice (Short Video and AI fiction have taken turns in the same spot on one install), so none of
 * them is always there and none is held on. A tab with no option here is offered by its own tag.
 */
public final class NavigationTabOptions {
    /** PineDrama's For You feed, whose tab reads Short Video. */
    public static final String HOT = "HOT";
    public static final String SERIES = "SERIES";
    public static final String AI_SERIES = "AI_SERIES";
    public static final String FOLLOWING = "FOLLOWING";
    public static final String ACTIVITY = "ACTIVITY";

    public static final TabOption[] OPTIONS = {
            new TabOption(FOLLOWING, "Following"),
            new TabOption(HOT, "Short Video"),
            new TabOption(AI_SERIES, "AI fiction"),
            new TabOption(SERIES, "Drama"),
            new TabOption(ACTIVITY, "Activity"),
    };

    private static final TabKeys KEYS = new TabKeys(OPTIONS, aliases());

    private NavigationTabOptions() {
    }

    private static Map<String, String> aliases() {
        Map<String, String> aliases = new HashMap<>();
        TabKeys.alias(aliases, FOLLOWING, "following", "homepage_follow", "homepage_following");
        TabKeys.alias(aliases, HOT, "for you", "homepage_hot");
        TabKeys.alias(aliases, AI_SERIES, "homepage_ai_series");
        TabKeys.alias(aliases, SERIES, "drama", "homepage_series");
        TabKeys.alias(aliases, ACTIVITY, "activity", "homepage_activity");
        return aliases;
    }

    public static String defaultEnabledKeys() {
        return KEYS.defaultEnabledKeys();
    }

    public static Set<String> parseEnabledKeys(String keys) {
        return KEYS.parseEnabledKeys(keys);
    }

    public static Set<String> parseObservedKeys(String keys) {
        return KEYS.parseObservedKeys(keys);
    }

    public static String serializeEnabledKeys(Set<String> keys) {
        return KEYS.serializeEnabledKeys(keys);
    }

    public static List<TabOption> optionsForKeys(Set<String> keys) {
        return KEYS.optionsForKeys(keys);
    }

    public static String normalizeRuntimeTag(String tag) {
        return KEYS.normalizeRuntimeTag(tag);
    }

    public static TabOption findOption(String key) {
        return KEYS.findOption(key);
    }
}
