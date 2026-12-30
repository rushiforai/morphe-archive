/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */


package app.morphe.extension.instagram.patches.devFlags;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;

import app.morphe.extension.crimera.PikoUtils;
import app.morphe.extension.instagram.entity.DeveloperOptions;
import app.morphe.extension.instagram.constants.Constants;
import app.morphe.extension.instagram.entity.DeveloperOptionsItem;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.settings.SettingsBackup;
import app.morphe.extension.instagram.settings.RestartPolicy;
import app.morphe.extension.instagram.settings.SettingsRestart;
import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

public class HookFlags {
    private static Map<String, Boolean> BOOL_FLAGS = new HashMap<>();
    private static Map<String, Long> LONG_FLAGS = new HashMap<>();
    private static volatile Map<String, Object> extendedFlags = java.util.Collections.emptyMap();
    private static DeveloperOptions developerOptions = new DeveloperOptions();

    private static final String PROFILE_SUGGESTIONS = "33903::2"; // ig_account_discovery_launcher::self_profile_chaining_enabled
    private static final String SEARCH_SUGGESTIONS = "130063::0"; // ig_su_in_search_null_state_fbid::is_enabled
    private static final String LEGACY_SEARCH_SUGGESTIONS = "63806::0"; // ig_su_in_search_null_state::is_enabled
    private static final String REMOVE_INBOX_SUGGESTIONS = "80010::0"; // ig4a_direct_remove_suggestions::should_remove_suggestions
    private static final String INBOX_SUGGESTIONS_DELAY = "75196::8"; // igd_inbox_fetch_optimizations::null_state_suggestions_queries_delay_ms
    private static volatile boolean hideSuggestedAccounts;

    // Older catalogs also grouped the search layout and styling flags with the visibility flag.
    private static final Set<String> SUGGESTED_ACCOUNT_KEYS = Set.of(
            PROFILE_SUGGESTIONS, LEGACY_SEARCH_SUGGESTIONS, SEARCH_SUGGESTIONS, INBOX_SUGGESTIONS_DELAY,
            REMOVE_INBOX_SUGGESTIONS,
            "130063::4", // ig_su_in_search_null_state_fbid::should_read_params_from_fbid_mc
            "130063::3", // ig_su_in_search_null_state_fbid::is_blue_follow_button_enabled
            "130063::2", // ig_su_in_search_null_state_fbid::new_see_all_label_enabled
            // 130063::0 = ig_su_in_search_null_state_fbid::is_enabled
            // 130063::4 = ig_su_in_search_null_state_fbid::should_read_params_from_fbid_mc
            // 130063::3 = ig_su_in_search_null_state_fbid::is_blue_follow_button_enabled
            // 130063::2 = ig_su_in_search_null_state_fbid::new_see_all_label_enabled
            "130063::0,130063::4,130063::3,130063::2");

    public enum ActionBarButton {
        BLENDS("show_chat_blends", "76757::0"), // ig_android_blends_fbid::enable_thread_header_entrypoint
        MUSE("show_profile_muse", "140592::0"), // ig_profile_hatch_nav_bar_upsell::is_hatch_icon_in_self_nav_bar_enabled
        THREADS("show_profile_threads", "58467::20"); // ig_spain_growth::is_ig_to_p92_app_switcher_enabled_android

        private final String settingKey;
        private final String catalogKey;

        ActionBarButton(String settingKey, String catalogKey) {
            this.settingKey = settingKey;
            this.catalogKey = catalogKey;
        }

        private Boolean savedChoice(SharedPreferences settings) {
            return settings.contains(settingKey) ? settings.getBoolean(settingKey, false) : null;
        }

        public Boolean override() {
            Context context = Utils.getContext();
            if (context == null) return null;
            Boolean choice = savedChoice(context.getSharedPreferences(Constants.PIKO_SETTINGS, Context.MODE_PRIVATE));
            if (choice != null) return choice;
            String state = context.getSharedPreferences(Constants.REC_FLAGS, Context.MODE_PRIVATE).getString(catalogKey, null);
            if ("enable".equals(state)) return true;
            if ("disable".equals(state)) return false;
            return null;
        }

        public void setShown(boolean shown) {
            Boolean previous = override();
            Utils.getContext().getSharedPreferences(Constants.PIKO_SETTINGS, Context.MODE_PRIVATE)
                    .edit().putBoolean(settingKey, shown).apply();
            SettingsRestart.markChanged(settingKey, RestartPolicy.REQUIRED, previous, shown);
        }
    }

    private static void simpleOverflowMenuFlags() {
        BOOL_FLAGS.put("104772", false); //ig_ini
        BOOL_FLAGS.put("100002", true); //ig_igds_android_prism_overflow_sheet
    }

    private static void adsFlags() {
//        BOOL_FLAGS.put("58206::0", false); // ig_android_search_grid_ads::is_acp_enabled
//        BOOL_FLAGS.put("72396::0", false); // ig_android_signal_loss_app_ad_invalidation::is_mae_exclusion_feed_enabled
//        BOOL_FLAGS.put("78046::0", false); // ig_android_signal_loss_app_ad_invalidation_v2::is_mae_exclusion_feed_enabled
//        BOOL_FLAGS.put("78046::9", false); // ig_android_signal_loss_app_ad_invalidation_v2::enable_no_invalidation_reason_for_mae_exclusion
//        BOOL_FLAGS.put("79181::0", false); //ig_reels_ads_1x2_explore_halc_android::is_enabled
        BOOL_FLAGS.put("110800::0", false); //ig_android_controller_migration::use_v2_controller Removed in version 435.0.0.0.2
        BOOL_FLAGS.put("114983", false); //ig_stories_restyle_midcard
        BOOL_FLAGS.put("95150", false); //ig_stories_music_midcard
        BOOL_FLAGS.put("84366::12", false); //ig_stories_ayt_midcard::enable_add_yours
        BOOL_FLAGS.put("120110", false); //ig_android_scroll_break
        BOOL_FLAGS.put("105778", false); //ig_android_restyle_post_cap_promo_dialog
    }

    // Thanks to @brosssh
    private static void suggestedContentFlags() {
        BOOL_FLAGS.put("82771::0", false); //igx_foundation_litho_stories_tray::is_litho_stories_tray_enabled
//        BOOL_FLAGS.put("109730", false); //ig_android_ai_discovery_menu
//        BOOL_FLAGS.put("80654", false); //ig_meta_ai_cdd_reels_viewer
    }

    private static void hideMetaAiFlags() {
        if (!Pref.hideMetaAi()) return;

        // Meta AI entry points, prompts, search integration, reels AI discovery & description pills,
        // DM composer/upsell shortcuts, and share sheet entry points verified present in IG 458.
        for (String flag : new String[]{
                "59918::2", "59918::39", "59918::46", "59918::59", "59918::61",
                "62449::45",
                "62485::0", "62485::4", "62485::5", "62485::11",
                "70108::0",
                "71155::6",
                "71628::0",
                "72519::10", "72519::11", "72519::18",
                "73643::0", "73643::1",
                "74933::17", "74933::36",
                "75278::0", "75278::9",
                "76479::0",
                "77059::11", "77059::14",
                "78149::0", "78149::1", "78149::2",
                "78970::1", "78970::37", "78970::38",
                "80654::1", "80654::37",
                "91489::6",
                "93548::1",
                "93786::0",
                "94598::84",
                "96235::1",
                "96543::0",
                "105426::21", "105426::27", "105426::41",
                "108911::19",
                "109730::0",
                "110316::0", "110316::1", "110316::11",
                "111509::3",
                "119736::6",
                "121836::0",
                "122162::3",
                "128853::13",
                "145349::1", "145349::3",
                "109730", "80654"
        }) {
            BOOL_FLAGS.put(flag, false);
        }

        // Killswitches and hide flags that must evaluate to true to suppress Meta AI prompts.
        for (String flag : new String[]{
                "75278::4", "75278::5",
                "92518::1", "92518::2", "92518::6",
                "94598::56", "94598::117",
                "122162::1",
                "136724::7"
        }) {
            BOOL_FLAGS.put(flag, true);
        }
    }

    private static void profileActionBarFlags() {
        Set<String> pref = Pref.userProfileActionBarButtons();
        if (!pref.equals(Set.of(Constants.AB_CREATE))) {
            BOOL_FLAGS.put("81826::0", true); //igx_action_bar_service_replacement::is_profile_replaced
            BOOL_FLAGS.put("89230::0", true); // ig_android_profile_overflow_menu_redesign_launcher::enabled
        }
    }

    private static void mainFeedActionBarFlags() {
        Set<String> pref = Pref.mainFeedActionBarButtons();
        if (!pref.equals(Set.of(Constants.AB_CREATE, Constants.AB_NOTIFICATIONS))) {
            BOOL_FLAGS.put("81826::1", true); //igx_action_bar_service_replacement::is_main_feed_replaced
            BOOL_FLAGS.put("81826::4", true); //igx_action_bar_service_replacement::is_main_feed_large_screen_replaced
        }
    }

    static boolean ownsCatalogEntry(String code) {
        if (SUGGESTED_ACCOUNT_KEYS.contains(code)) return true;
        for (ActionBarButton button : ActionBarButton.values()) {
            if (button.catalogKey.equals(code)) return true;
        }
        return false;
    }

    static void applyFeatureFlags(SharedPreferences settings, Map<String, Boolean> previous,
                                  Map<String, Boolean> overrides, boolean hideSuggestedAccounts) {
        previous.keySet().removeAll(SUGGESTED_ACCOUNT_KEYS);
        if (hideSuggestedAccounts) {
            overrides.put(PROFILE_SUGGESTIONS, false);
            overrides.put(SEARCH_SUGGESTIONS, false);
            overrides.put(LEGACY_SEARCH_SUGGESTIONS, false);
            overrides.put(REMOVE_INBOX_SUGGESTIONS, true);
        }
        for (ActionBarButton button : ActionBarButton.values()) {
            Boolean old = previous.remove(button.catalogKey);
            Boolean choice = button.savedChoice(settings);
            Boolean effective = choice != null ? choice : old;
            if (effective != null) overrides.put(button.catalogKey, effective);
        }
    }

    /**
     * Read by patches that force the Aura entrypoint gate. Deliberately a live read (not cached)
     * so the switch takes effect after Instagram's own restart, like the flags.
     */
    public static boolean localPlusEnabled() {
        return !plusFeatures().isEmpty();
    }

    /**
     * @return 1 to open the Aura entrypoint, -1 to close it, 0 to leave it to Instagram
     */
    public static int auraGate(Object entrypoint) {
        return LocalPlus.gate(plusFeatures(),
                entrypoint instanceof Enum ? ((Enum<?>) entrypoint).name() : null);
    }

    private static java.util.Set<LocalPlus.Feature> plusFeatures() {
        // Whoever had the single Local Plus switch on keeps everything it opened.
        if (SharedPref.getBooleanPref(Settings.LOCAL_PLUS)) {
            for (LocalPlus.Feature feature : LocalPlus.Feature.values()) {
                SharedPref.setBooleanPref(feature.setting.key, true);
            }
            SharedPref.setBooleanPref(Settings.LOCAL_PLUS.key, false);
        }
        java.util.Set<LocalPlus.Feature> features = java.util.EnumSet.noneOf(LocalPlus.Feature.class);
        for (LocalPlus.Feature feature : LocalPlus.Feature.values()) {
            if (SharedPref.getBooleanPref(feature.setting)) features.add(feature);
        }
        return features;
    }

    public static boolean hideInboxSuggestions(String category) {
        // The same response also carries pending follow requests.
        return hideSuggestedAccounts && ("message_suggestions".equals(category)
                || "people_who_follow_you".equals(category)
                || "suggested_accounts_to_follow".equals(category));
    }

    static Map<String, Long> loadLongFlags() {
        Map<String, Long> flags = SettingsStatus.recommendedFlags ? FlagsSharedPref.getAllLong() : new HashMap<>();
        // Ignore the removed inbox delay left in older backups.
        flags.remove(INBOX_SUGGESTIONS_DELAY);
        return flags;
    }

    public static void load() {
        Context context = Utils.getContext();
        if (context != null) {
            try {
                SettingsBackup.finishPendingFlagRestore(context);
            } catch (Exception e) {
                Logger.printException(() -> "Could not finish restoring recommended flags", e);
            }
            Map<String, Boolean> choices = FlagsSharedPref.getAll();
            hideSuggestedAccounts = (SettingsStatus.disableDiscoverPeople || SettingsStatus.recommendedFlags)
                    && Pref.disableDiscoverPeople();
            applyFeatureFlags(context.getSharedPreferences(Constants.PIKO_SETTINGS, Context.MODE_PRIVATE),
                    choices, BOOL_FLAGS, hideSuggestedAccounts);
            LONG_FLAGS = loadLongFlags();
            extendedFlags = SettingsStatus.recommendedFlags
                    ? FlagsSharedPref.extendedOverrides(context.getSharedPreferences(Constants.REC_FLAGS, Context.MODE_PRIVATE).getAll())
                    : java.util.Collections.emptyMap();
            if (SettingsStatus.recommendedFlags) {
                BOOL_FLAGS.putAll(choices);
            }
            LocalPlus.apply(plusFeatures(), BOOL_FLAGS, LONG_FLAGS);
        }
    }

    private static Object extendedOverride(long specifier) {
        Map<String, Object> overrides = extendedFlags;
        if (overrides.isEmpty()) return null;
        return overrides.get(new DeveloperOptionsItem(specifier).getConfigId());
    }

    public static Double handleDoubleFlags(long specifier) {
        Object value = extendedOverride(specifier);
        return value instanceof Double ? (Double) value : null;
    }

    public static String handleStringFlags(long specifier) {
        Object value = extendedOverride(specifier);
        return value instanceof String ? (String) value : null;
    }

    public static Boolean handleBoolFlags(long mobileConfigSpecifier) {
        try {
            DeveloperOptionsItem developerOptionsItem = new DeveloperOptionsItem(mobileConfigSpecifier);
            // Sometimes I want to block all the subflags inside a universal ID.
            // In which case I would only add the universal ID in the BOOL_MAP map.
            // If a boolean value is found then it will return else it will check for for the usual config ID
            String universalId = developerOptionsItem.getUniversalId();
            Boolean universalFlag = BOOL_FLAGS.getOrDefault(universalId, null);
            if(universalFlag!=null) return universalFlag;

            String configId = developerOptionsItem.getConfigId();
            return BOOL_FLAGS.getOrDefault(configId, null);
        } catch (Exception e) {
            PikoUtils.logger(e);
        }
        return null;
    }

    // mobileConfig has no dedicated int type, hence the integer-valued flags (counts, limits) are stored and returned.
    // as long instead of boolean
    public static Long handleLongFlags(long mobileConfigSpecifier) {
        try {
            DeveloperOptionsItem developerOptionsItem = new DeveloperOptionsItem(mobileConfigSpecifier);
            String universalId = developerOptionsItem.getUniversalId();
            Long universalFlag = LONG_FLAGS.getOrDefault(universalId, null);
            if(universalFlag!=null) return universalFlag;

            String configId = developerOptionsItem.getConfigId();
            return LONG_FLAGS.getOrDefault(configId, null);
        } catch (Exception e) {
            PikoUtils.logger(e);
        }
        return null;
    }

}
