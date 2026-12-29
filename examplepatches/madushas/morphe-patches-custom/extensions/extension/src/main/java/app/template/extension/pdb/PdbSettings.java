package app.template.extension.pdb;

import android.content.Context;
import android.content.SharedPreferences;

import app.template.extension.shared.settings.Setting;

/**
 * Typed Morphe settings for Pdb plus helpers for the app's own preference store.
 *
 * Runtime choices live in the shared {@code morphe_settings} store (backup,
 * restore, pause and diagnostics all use the same registry). {@link PdbStartup}
 * mirrors the effective values into Pdb's own preference file
 * {@code <packageName>_preferences}, which is what Pdb's code and its hidden
 * Tweaks screen read.
 */
public final class PdbSettings {

    public static final String PREFS_SUFFIX = "_preferences";

    /* Runtime switches shown on the Morphe settings screen. */
    public static final String PAUSE = "pdb_pause";
    public static final String IDS_EVERYWHERE = "pdb_ids_everywhere";
    public static final String SOUL_HISTORY = "pdb_soul_history";
    public static final String NO_VISITOR_LIMIT = "pdb_no_visitor_limit";
    public static final String PRIVACY_RECEIPTS = "pdb_privacy_receipts";
    public static final String PRIVACY_SEE_MORE = "pdb_privacy_see_more";
    public static final String REMEMBER_AUTH = "pdb_remember_auth";
    public static final String FORCE_OFFER = "pdb_force_offer";
    public static final String API_STAGING = "pdb_api_staging";
    public static final String SHOW_FULL_ERROR = "pdb_show_full_error";
    public static final String IM_CONNECT_TOAST = "pdb_im_connect_toast";
    public static final String FORCE_ENGLISH = "pdb_force_english";
    public static final String ADVANCED_LOGGING = "pdb_advanced_logging";

    /* Free-text overrides (empty = remove the app key). */
    public static final String GEO_COUNTRY = "pdb_geo_country";
    public static final String WHITELIST_HOST = "pdb_whitelist_host";
    public static final String BUBBLE_URL = "pdb_bubble_url";
    public static final String MOCK_LATLNG = "pdb_mock_latlng";
    public static final String INSTANT_CHAT_USER = "pdb_instant_chat_user";

    public static final String[] SWITCH_KEYS = {
        IDS_EVERYWHERE, SOUL_HISTORY, NO_VISITOR_LIMIT,
        PRIVACY_RECEIPTS, PRIVACY_SEE_MORE, REMEMBER_AUTH,
        FORCE_OFFER, API_STAGING, SHOW_FULL_ERROR, IM_CONNECT_TOAST,
        FORCE_ENGLISH, ADVANCED_LOGGING,
    };

    public static final String[] TEXT_KEYS = {
        GEO_COUNTRY, WHITELIST_HOST, BUBBLE_URL, MOCK_LATLNG, INSTANT_CHAT_USER,
    };

    public static final String[] ALL_KEYS = {
        PAUSE, IDS_EVERYWHERE, SOUL_HISTORY, NO_VISITOR_LIMIT,
        PRIVACY_RECEIPTS, PRIVACY_SEE_MORE, REMEMBER_AUTH,
        FORCE_OFFER, API_STAGING, SHOW_FULL_ERROR, IM_CONNECT_TOAST,
        FORCE_ENGLISH, ADVANCED_LOGGING,
        GEO_COUNTRY, WHITELIST_HOST, BUBBLE_URL, MOCK_LATLNG, INSTANT_CHAT_USER,
    };

    /* Pdb's own preference keys written by PdbStartup. */
    public static final String PDB_MOCK_PRO = "mockIsProUser";
    public static final String PDB_AD_OFF = "isADLibDisabled";
    public static final String PDB_NO_READ = "disableIRLMarkRead";
    public static final String PDB_IGNORE_SEE = "ignoreIRLMore";
    public static final String PDB_REMEMBER_AUTH = "rememberGoogleAuth";
    public static final String PDB_FORCE_OFFER = "forceShowOffer";
    public static final String PDB_API_STAGING = "apiIsStaging";
    public static final String PDB_SHOW_ERROR = "showFullError";
    public static final String PDB_IM_TOAST = "imConnectToast";
    public static final String PDB_FORCE_EN = "forceEnglish";
    public static final String PDB_LOG_LEVEL = "fileLogLevel";
    public static final String PDB_GEO_COUNTRY = "mockFeedCountryCode";
    public static final String PDB_WHITELIST = "whiteListHost";
    public static final String PDB_BUBBLE_URL = "mockBubbleEntranceURL";
    public static final String PDB_MOCK_LATLNG = "mockLatLng";
    public static final String PDB_IM_CHAT_USER = "debugInstantChatUserId";

    public static final String[] PDB_KEY_ORDER = {
        PDB_MOCK_PRO, PDB_AD_OFF, PDB_NO_READ, PDB_IGNORE_SEE, PDB_REMEMBER_AUTH,
        PDB_FORCE_OFFER, PDB_API_STAGING, PDB_SHOW_ERROR, PDB_IM_TOAST, PDB_FORCE_EN,
        PDB_LOG_LEVEL, PDB_GEO_COUNTRY, PDB_WHITELIST, PDB_BUBBLE_URL,
        PDB_MOCK_LATLNG, PDB_IM_CHAT_USER,
    };

    private PdbSettings() {}

    /** Single source of truth for the shared Morphe settings runtime and backup. */
    public static Setting<?>[] definitions() {
        return new Setting<?>[] {
                new Setting<>(PAUSE, Boolean.class, false, false, true),
                new Setting<>(IDS_EVERYWHERE, Boolean.class, true, false, true),
                new Setting<>(SOUL_HISTORY, Boolean.class, true, false, true),
                new Setting<>(NO_VISITOR_LIMIT, Boolean.class, false, false, true),
                new Setting<>(PRIVACY_RECEIPTS, Boolean.class, true, false, true),
                new Setting<>(PRIVACY_SEE_MORE, Boolean.class, true, false, true),
                new Setting<>(REMEMBER_AUTH, Boolean.class, true, true, true),
                new Setting<>(FORCE_OFFER, Boolean.class, false, false, true),
                new Setting<>(API_STAGING, Boolean.class, false, false, true),
                new Setting<>(SHOW_FULL_ERROR, Boolean.class, false, false, true),
                new Setting<>(IM_CONNECT_TOAST, Boolean.class, false, false, true),
                new Setting<>(FORCE_ENGLISH, Boolean.class, false, false, true),
                new Setting<>(ADVANCED_LOGGING, Boolean.class, false, false, true),
                new Setting<>(GEO_COUNTRY, String.class, "", "", true),
                new Setting<>(WHITELIST_HOST, String.class, "", "", true),
                new Setting<>(BUBBLE_URL, String.class, "", "", true),
                new Setting<>(MOCK_LATLNG, String.class, "", "", true),
                new Setting<>(INSTANT_CHAT_USER, String.class, "", "", true),
        };
    }

    public static boolean defaultBool(String key) {
        for (Setting<?> definition : definitions()) {
            if (definition.key().equals(key) && definition.type() == Boolean.class) {
                return Boolean.TRUE.equals(definition.defaultValue());
            }
        }
        return false;
    }

    public static String defaultString(String key) {
        for (Setting<?> definition : definitions()) {
            if (definition.key().equals(key) && definition.type() == String.class) {
                Object value = definition.defaultValue();
                return value == null ? "" : value.toString();
            }
        }
        return "";
    }

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(ctx.getPackageName() + PREFS_SUFFIX, Context.MODE_PRIVATE);
    }

    public static boolean getBool(SharedPreferences sp, String key, boolean def) {
        try {
            return sp.getBoolean(key, def);
        } catch (Throwable ignored) {
            return def;
        }
    }

    public static String getString(SharedPreferences sp, String key, String def) {
        try {
            String value = sp.getString(key, def);
            return value == null ? def : value;
        } catch (Throwable ignored) {
            return def;
        }
    }
}
