package app.tweakbox.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

/** Device-wide choices for chat search. Set in Tweakbox settings only. */
final class ChatPreferences {
    /** Ordinals are stored. Append only. */
    enum Keep {
        /** Save downloaded history and the chat list on this device. */
        SAVED,
        /** Download, but keep everything in memory until Reddit closes. */
        SESSION,
        /** Search only what Reddit already has. Request and save nothing. */
        OFF
    }

    private static final String FILE = "tweakbox_chat_search_prefs";
    private static final String KEEP = "keep_history";

    static final String MEDIA_QUALITY = "media_quality";
    /** {@link ChatMediaRows#LABEL_NONE} to {@link ChatMediaRows#LABEL_BOTH}. */
    static final String MEDIA_LABELS = "media_labels";
    /** {@link ChatMediaRows#IDENTITY_CHAT} (default) or {@link ChatMediaRows#IDENTITY_SENDER}. */
    static final String MEDIA_IDENTITY = "media_identity";
    /** {@link ChatMediaRows#PLACE_BELOW} (default) to {@link ChatMediaRows#PLACE_ABOVE}. */
    static final String MEDIA_PLACE = "media_place";
    /** Earlier choice: 0 date only, 1 sender and message above, 2 below. Read once to carry the choice over. */
    private static final String MEDIA_DETAILS = "media_details";

    static int media(Context context, String key) {
        SharedPreferences preferences = preferences(context);
        if (MEDIA_LABELS.equals(key)) {
            int fallback = !preferences.contains(MEDIA_DETAILS) ? ChatMediaRows.LABEL_BOTH
                    : preferences.getInt(MEDIA_DETAILS, 0) == 0 ? ChatMediaRows.LABEL_NONE : ChatMediaRows.LABEL_BOTH;
            int value = preferences.getInt(key, fallback);
            return value >= ChatMediaRows.LABEL_NONE && value <= ChatMediaRows.LABEL_BOTH ? value : fallback;
        }
        if (MEDIA_IDENTITY.equals(key)) {
            int value = preferences.getInt(key, ChatMediaRows.IDENTITY_CHAT);
            return value == ChatMediaRows.IDENTITY_CHAT || value == ChatMediaRows.IDENTITY_SENDER
                    ? value : ChatMediaRows.IDENTITY_CHAT;
        }
        int value = preferences.getInt(key, 0);
        return value >= 0 && value <= 2 ? value : 0;
    }

    static void media(Context context, String key, int value) {
        preferences(context).edit().putInt(key, value).apply();
    }

    private static final String MEGABYTES = "saved_megabytes";
    private static final String DAYS = "saved_days";
    private static final String COPIES = "save_cached";
    /** Offered limits. Zero means no limit and is the default. */
    static final int[] SIZES = {0, 50, 100, 250, 500, 1000};
    static final int[] AGES = {0, 30, 90, 180, 365, 730};

    private ChatPreferences() {}

    static int megabytes(Context context) { return Math.max(0, preferences(context).getInt(MEGABYTES, 0)); }
    static int days(Context context) { return Math.max(0, preferences(context).getInt(DAYS, 0)); }
    static void megabytes(Context context, int value) { preferences(context).edit().putInt(MEGABYTES, value).apply(); }
    static void days(Context context, int value) { preferences(context).edit().putInt(DAYS, value).apply(); }

    /** Also save messages that Reddit has cached now and may remove later. The default. */
    static boolean copies(Context context) { return preferences(context).getBoolean(COPIES, true); }
    static void copies(Context context, boolean value) { preferences(context).edit().putBoolean(COPIES, value).apply(); }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static Keep keep(Context context) {
        int value = preferences(context).getInt(KEEP, 0);
        return value >= 0 && value < Keep.values().length ? Keep.values()[value] : Keep.SAVED;
    }

    static void keep(Context context, Keep value) {
        preferences(context).edit().putInt(KEEP, value.ordinal()).apply();
    }
}
