/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.devFlags;

import java.util.Map;

/**
 * The "Local Instagram Plus" switch: forces the Aura / Instagram Plus gates on the device.
 * <p>
 * These are the master switches and the support/freemium gates from Meta's own catalog, plus
 * the entitlement boolean. Server-side entitlements can still refuse a benefit (the app asks
 * for data the account did not buy), so this only tests the client gates.
 * ponytail: flag ids are for IG 458; a new IG version may move or rename them.
 */
final class LocalPlus {
    private static final String[] ENABLED = {
            "123645::1", // ig_android_aura_stories_subscription_integration::has_access_to_ig_plus
            "107913::0", // story peeks: is_enabled
            "107913::12", "107913::22", "107913::25", "107913::26", "107913::27",
            "107913::28", "107913::29", "107913::30", "107913::31", // ...support per surface
            "117726::0", // message peek: enabled
            "117726::3", // message peek: nav logging suppression
            "136813::0", // aura read-only mode (message peek viewer): is_enabled
            "136688::19", // subs_entrypoint_experience_rollout::disable_ig_plus_orbit_android
            "107820::0", // story viewer search
            "106589::0", "106589::4", "106589::12", // unlimited audience lists
            "107371::24", "107371::37", // super like (and its freemium gate)
            "119699::0", "119701::0", // silent post to profile / highlights
            "122692::0", // Plus bio font
            "125004::1", "125004::2", // Plus story fonts (keep 125004::0 upsell off)
            "125481::2", "125481::3", // Plus chat fonts
            "117741::0" // custom app icon
    };

    /** Gates that must read false for the features above to open directly without an upsell. */
    private static final String[] DISABLED = {
            "117726::1", // message peek: upsell enabled
            "117726::2", // message peek: nux (the "try it with a tap" preview)
            "136813::2", // aura read-only mode: is_plus_benefit
            "136688::18", // subs_entrypoint_experience_rollout::direct_message_peek_use_orbit_android
            "136688::21", // subs_entrypoint_experience_rollout::custom_lists_inline_use_orbit_android
            "136688::22", // subs_entrypoint_experience_rollout::story_fonts_use_orbit_android
            "136688::47", // subs_entrypoint_experience_rollout::silent_post_to_profile_use_orbit_android
            "127659::0", // ig_consumer_subs_android_upsell_migration::is_enabled
            "127659::1", "127659::2", "127659::3", "127659::4", "127659::5", "127659::6",
            "127659::7", "127659::8", "127659::9", "127659::10", "127659::11", "127659::12",
            "127659::13", "127659::14", "127659::15", "127659::16", "127659::17", "127659::18",
            "127659::20", "127659::27", "127659::28", "127659::29", "127659::30", "127659::31",
            "127659::32", "127659::33", // migrated IG Plus upsell entrypoints (incl. direct_message_peek_context_menu_enabled)
            "158827::0", // freemium server quota: superheart (stay on local quota)
            "158827::1", // freemium server quota: story peek (stay on local quota)
            "107913::13", "107913::20", "107913::23", "107913::32", "107913::33", "107913::34",
            "107913::35", "107913::36", "107913::37", "107913::38", "107913::43", "107913::52", // story peek upsells
            "107913::7", // story peek: free education
            "107913::45", // story peek: freemium mode (its peeks fire on a plain tap, not a hold)
            "107913::46", // story peek: freemium nux
            "107913::49", // story peek: freemium nux one tap (previewed on a plain tap)
            "106589::6", // unlimited audience lists: upsell
            "107371::20", // super like: upsell
            "117741::3", "117741::5", // custom app icon: upsell & reset on revocation
            "119699::2", "119701::2", // silent post: upsells
            "122692::1", "122692::3", // bio font: upsells
            "125004::0", // story fonts: upsell
            "125481::0" // chat fonts: upsell
    };

    /** Pairs of config id and value: generous local quotas so the freemium limits never bite. */
    private static final String[] LONG_FLAGS = {
            "106589::2", "100", // max_number_of_lists
            "107371::35", "100", "107371::36", "604800" // super like quota / window
    };

    private LocalPlus() {
    }

    static void apply(Map<String, Boolean> booleans, Map<String, Long> longs) {
        for (String code : ENABLED) booleans.put(code, true);
        for (String code : DISABLED) booleans.put(code, false);
        for (int i = 0; i < LONG_FLAGS.length; i += 2) {
            longs.put(LONG_FLAGS[i], Long.parseLong(LONG_FLAGS[i + 1]));
        }
    }
}
