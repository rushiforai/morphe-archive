/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.devFlags;

import java.util.Map;
import java.util.Set;

import app.morphe.extension.instagram.settings.BooleanSetting;
import app.morphe.extension.instagram.settings.Settings;

/**
 * The Instagram Plus switches: each forces the device's gates for one Aura / Instagram Plus
 * feature, as named in Meta's own flag catalog.
 * <p>
 * Server-side entitlements can still refuse a benefit (the app asks for data the account did
 * not buy), so these only open the client gates.
 * The flag ids are for Instagram 459, a new version may move or drop them. Several enable flags are
 * already gone there (story peek, viewer search, bio and chat fonts): only {@link #gate} opens those.
 */
public final class LocalPlus {
    public enum Feature {
        STORY_PEEK(Settings.PLUS_STORY_PEEK,
                new String[] {"107913::0", "107913::12", "107913::22", "107913::25", "107913::26", "107913::27", "107913::28", "107913::29", "107913::30", "107913::31"},
                new String[] {"158827::1", "107913::13", "107913::20", "107913::23", "107913::32", "107913::33", "107913::34", "107913::35", "107913::36", "107913::37", "107913::38", "107913::43", "107913::52", "107913::7", "107913::45", "107913::46", "107913::49"},
                new String[] {}),
        STORY_FONTS(Settings.PLUS_STORY_FONTS,
                new String[] {"125004::1", "125004::2"},
                new String[] {"125004::0", "136688::22"},
                new String[] {}),
        SILENT_HIGHLIGHT(Settings.PLUS_SILENT_HIGHLIGHT,
                new String[] {"119701::0"},
                new String[] {"119701::2"},
                new String[] {}),
        VIEWER_SEARCH(Settings.PLUS_VIEWER_SEARCH,
                new String[] {"107820::0"},
                new String[] {},
                new String[] {}),
        AUDIENCE_LISTS(Settings.PLUS_AUDIENCE_LISTS,
                new String[] {"106589::0", "106589::4", "106589::12"},
                new String[] {"106589::6", "136688::21"},
                new String[] {"106589::2", "100"}),
        SUPER_LIKE(Settings.PLUS_SUPER_LIKE,
                new String[] {"107371::24", "107371::37"},
                new String[] {"107371::20", "158827::0"},
                new String[] {"107371::35", "100", "107371::36", "604800"}),
        MESSAGE_PEEK(Settings.PLUS_MESSAGE_PEEK,
                new String[] {"117726::0", "117726::3", "136813::0"},
                new String[] {"117726::1", "117726::2", "136813::2", "136688::18"},
                new String[] {}),
        CHAT_FONTS(Settings.PLUS_CHAT_FONTS,
                new String[] {"125481::2", "125481::3"},
                new String[] {"125481::0"},
                new String[] {}),
        SILENT_PROFILE(Settings.PLUS_SILENT_PROFILE,
                new String[] {"119699::0"},
                new String[] {"119699::2", "136688::47"},
                new String[] {}),
        BIO_FONT(Settings.PLUS_BIO_FONT,
                new String[] {"122692::0"},
                new String[] {"122692::1", "122692::3"},
                new String[] {}),
        APP_ICONS(Settings.PLUS_APP_ICONS,
                new String[] {"117741::0"},
                new String[] {"117741::3", "117741::5"},
                new String[] {});

        public final BooleanSetting setting;
        private final String[] enabled, disabled;
        /** Pairs of config id and value: generous local quotas so the freemium limits never bite. */
        private final String[] longs;

        Feature(BooleanSetting setting, String[] enabled, String[] disabled, String[] longs) {
            this.setting = setting;
            this.enabled = enabled;
            this.disabled = disabled;
            this.longs = longs;
        }
    }

    /** What every feature needs: the subscription itself, and no upsell screens in the way. */
    private static final String[] SHARED_ENABLED = {
            "123645::1", // ig_android_aura_stories_subscription_integration::has_access_to_ig_plus
            "136688::19" // subs_entrypoint_experience_rollout::disable_ig_plus_orbit_android
    };

    /** ig_consumer_subs_android_upsell_migration: the migrated Plus upsell entry points. */
    private static final String[] SHARED_DISABLED = {
            "127659::0", "127659::1", "127659::2", "127659::3", "127659::4", "127659::5", "127659::6", "127659::7", "127659::8", "127659::9", "127659::10", "127659::11", "127659::12", "127659::13", "127659::14", "127659::15", "127659::16", "127659::17", "127659::18", "127659::20", "127659::27", "127659::28", "127659::29", "127659::30", "127659::31", "127659::32", "127659::33"
    };

    private LocalPlus() {
    }

    /**
     * Instagram also asks, by name, whether each Aura entrypoint is allowed.
     *
     * @return 1 to open it, -1 to close it, 0 to leave it to Instagram (every switch is off)
     */
    static int gate(Set<Feature> features, String entrypoint) {
        if (features.isEmpty()) return 0;
        Feature feature = entrypoint == null ? null : featureBehind(entrypoint);
        // Entrypoints without a switch of their own come with any of them.
        return feature == null || features.contains(feature) ? 1 : -1;
    }

    private static Feature featureBehind(String entrypoint) {
        switch (entrypoint) {
            case "STORY_PREVIEW": return Feature.STORY_PEEK;
            case "STORY_FONTS": return Feature.STORY_FONTS;
            case "STORY_CUSTOM_LISTS": return Feature.AUDIENCE_LISTS;
            case "STORY_SUPERLIKES": return Feature.SUPER_LIKE;
            case "SEARCH_STORY_VIEWERS": return Feature.VIEWER_SEARCH;
            case "DIRECT_MESSAGE_PEEK": return Feature.MESSAGE_PEEK;
            case "CHAT_FONTS": return Feature.CHAT_FONTS;
            case "CUSTOM_APP_ICON": return Feature.APP_ICONS;
            case "QUIET_POST_TO_HIGHLIGHTS": return Feature.SILENT_HIGHLIGHT;
            case "QUIET_POST_TO_PROFILE": return Feature.SILENT_PROFILE;
            case "CUSTOM_PROFILE_BIO_FONT": return Feature.BIO_FONT;
            default: return null;
        }
    }

    static void apply(Set<Feature> features, Map<String, Boolean> booleans, Map<String, Long> longs) {
        if (features.isEmpty()) return;
        for (String code : SHARED_ENABLED) booleans.put(code, true);
        for (String code : SHARED_DISABLED) booleans.put(code, false);
        // With the subscription claimed, Instagram opens a feature on its own unless its gates say
        // no: a switch that is off has to close them.
        for (Feature feature : Feature.values()) {
            if (features.contains(feature)) continue;
            for (String code : feature.enabled) booleans.put(code, false);
        }
        for (Feature feature : features) {
            for (String code : feature.enabled) booleans.put(code, true);
            for (String code : feature.disabled) booleans.put(code, false);
            for (int i = 0; i < feature.longs.length; i += 2) {
                longs.put(feature.longs[i], Long.parseLong(feature.longs[i + 1]));
            }
        }
    }
}
