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

/** The tabs along the bottom, which vary by account. Home and Profile can't be turned off. */
public final class BottomNavigationTabOptions {
    public static final String HOME = "HOME";
    public static final String DISCOVER = "DISCOVER";
    public static final String REWARDS = "REWARDS";
    public static final String MY_LIST = "MY_LIST";
    public static final String INBOX = "INBOX";
    public static final String PUBLISH = "PUBLISH";
    public static final String PROFILE = "PROFILE";

    public static final TabOption[] OPTIONS = {
            new TabOption(HOME, "Home"),
            new TabOption(DISCOVER, "Discover"),
            new TabOption(REWARDS, "Rewards"),
            new TabOption(MY_LIST, "My list"),
            new TabOption(INBOX, "Inbox"),
            new TabOption(PUBLISH, "Create"),
            new TabOption(PROFILE, "Profile"),
    };

    private static final TabKeys KEYS = new TabKeys(OPTIONS, aliases(), HOME, PROFILE);

    private BottomNavigationTabOptions() {
    }

    private static Map<String, String> aliases() {
        Map<String, String> aliases = new HashMap<>();
        TabKeys.alias(aliases, HOME, "home");
        TabKeys.alias(aliases, DISCOVER, "series_discover", "discover");
        TabKeys.alias(aliases, REWARDS, "incentive_coin");
        TabKeys.alias(aliases, MY_LIST, "my_list");
        TabKeys.alias(aliases, INBOX, "notification", "inbox");
        TabKeys.alias(aliases, PUBLISH, "publish");
        TabKeys.alias(aliases, PROFILE, "user", "profile");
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

    public static boolean isRequiredKey(String key) {
        return KEYS.isRequiredKey(key);
    }
}
