package app.dabrogost.extension.twitch.emotes;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * Persistent user settings and compile-time patch flag for third-party chat emotes
 * (7TV, BTTV, FFZ).
 */
public final class ThirdPartyEmoteConfig {
    public static final String TAG = "MorpheTwitchEmotes";

    private static final String PREFS_NAME = "morphe_twitch_third_party_emotes";
    private static final String KEY_MASTER_ENABLED = "master_enabled";
    private static final String KEY_SEVENTV_ENABLED = "seventv_enabled";
    private static final String KEY_BTTV_ENABLED = "bttv_enabled";
    private static final String KEY_FFZ_ENABLED = "ffz_enabled";
    private static final String KEY_ANIMATED_ENABLED = "animated_enabled";
    private static final String KEY_PICKER_ENABLED = "picker_enabled";
    private static final String KEY_AUTOCOMPLETE_ENABLED = "autocomplete_enabled";
    private static final String KEY_ZERO_WIDTH_ENABLED = "zero_width_enabled";
    private static final String KEY_PREVIEW_ENABLED = "preview_enabled";

    private static volatile Context appContext;
    private static volatile boolean masterEnabled = true;
    private static volatile boolean sevenTvEnabled = true;
    private static volatile boolean bttvEnabled = true;
    private static volatile boolean ffzEnabled = true;
    private static volatile boolean animatedEnabled = true;
    private static volatile boolean pickerEnabled = true;
    private static volatile boolean autocompleteEnabled = true;
    private static volatile boolean zeroWidthEnabled = true;
    private static volatile boolean previewEnabled = true;

    private ThirdPartyEmoteConfig() {
    }

    /**
     * Compile-time patch flag replaced with {@code return true} when ThirdPartyEmotesPatch is applied.
     */
    public static boolean isPatchEnabled() {
        return false;
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        try {
            SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            masterEnabled = prefs.getBoolean(KEY_MASTER_ENABLED, true);
            sevenTvEnabled = prefs.getBoolean(KEY_SEVENTV_ENABLED, true);
            bttvEnabled = prefs.getBoolean(KEY_BTTV_ENABLED, true);
            ffzEnabled = prefs.getBoolean(KEY_FFZ_ENABLED, true);
            animatedEnabled = prefs.getBoolean(KEY_ANIMATED_ENABLED, true);
            pickerEnabled = prefs.getBoolean(KEY_PICKER_ENABLED, true);
            autocompleteEnabled = prefs.getBoolean(KEY_AUTOCOMPLETE_ENABLED, true);
            zeroWidthEnabled = prefs.getBoolean(KEY_ZERO_WIDTH_ENABLED, true);
            previewEnabled = prefs.getBoolean(KEY_PREVIEW_ENABLED, true);
        } catch (Throwable t) {
            Log.w(TAG, "Failed loading third-party emote preferences; using defaults", t);
        }
        if (isEffectiveEnabled()) {
            ThirdPartyEmoteStore.prefetchGlobalsAsync();
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static boolean isMasterEnabled() {
        return masterEnabled;
    }

    public static boolean isSevenTvEnabled() {
        return sevenTvEnabled;
    }

    public static boolean isBttvEnabled() {
        return bttvEnabled;
    }

    public static boolean isFfzEnabled() {
        return ffzEnabled;
    }

    public static boolean isAnimatedEnabled() {
        return animatedEnabled;
    }

    public static boolean isPickerEnabled() {
        return pickerEnabled;
    }

    public static boolean isAutocompleteEnabled() {
        return autocompleteEnabled;
    }

    public static boolean isZeroWidthEnabled() {
        return zeroWidthEnabled;
    }

    public static boolean isPreviewEnabled() {
        return previewEnabled;
    }

    public static boolean isEffectiveEnabled() {
        return isPatchEnabled() && masterEnabled && (sevenTvEnabled || bttvEnabled || ffzEnabled);
    }

    public static boolean isEffectiveProviderEnabled(ThirdPartyEmote.Provider provider) {
        if (!isEffectiveEnabled() || provider == null) {
            return false;
        }
        switch (provider) {
            case SEVENTV:
                return sevenTvEnabled;
            case BTTV:
                return bttvEnabled;
            case FFZ:
                return ffzEnabled;
            default:
                return false;
        }
    }

    public static boolean isEffectiveAnimatedEnabled() {
        return isEffectiveEnabled() && animatedEnabled;
    }

    public static boolean isEffectivePickerOrAutocompleteEnabled() {
        return isEffectiveEnabled() && (pickerEnabled || autocompleteEnabled);
    }

    public static boolean isEffectiveZeroWidthEnabled() {
        return isEffectiveEnabled() && zeroWidthEnabled;
    }

    public static boolean isEffectivePreviewEnabled() {
        return isEffectiveEnabled() && previewEnabled;
    }

    public static void saveSettings(
            boolean master,
            boolean sevenTv,
            boolean bttv,
            boolean ffz,
            boolean animated,
            boolean picker,
            boolean autocomplete,
            boolean zeroWidth,
            boolean preview
    ) {
        masterEnabled = master;
        sevenTvEnabled = sevenTv;
        bttvEnabled = bttv;
        ffzEnabled = ffz;
        animatedEnabled = animated;
        pickerEnabled = picker;
        autocompleteEnabled = autocomplete;
        zeroWidthEnabled = zeroWidth;
        previewEnabled = preview;

        Context ctx = appContext;
        if (ctx != null) {
            try {
                ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_MASTER_ENABLED, master)
                        .putBoolean(KEY_SEVENTV_ENABLED, sevenTv)
                        .putBoolean(KEY_BTTV_ENABLED, bttv)
                        .putBoolean(KEY_FFZ_ENABLED, ffz)
                        .putBoolean(KEY_ANIMATED_ENABLED, animated)
                        .putBoolean(KEY_PICKER_ENABLED, picker)
                        .putBoolean(KEY_AUTOCOMPLETE_ENABLED, autocomplete)
                        .putBoolean(KEY_ZERO_WIDTH_ENABLED, zeroWidth)
                        .putBoolean(KEY_PREVIEW_ENABLED, preview)
                        .apply();
            } catch (Throwable t) {
                Log.w(TAG, "Failed saving third-party emote preferences", t);
            }
        }
        if (master && (sevenTv || bttv || ffz)) {
            ThirdPartyEmoteStore.prefetchGlobalsAsync();
        }
    }

    /** Immutable snapshot for pure unit tests and consistent per-request evaluation. */
    public static final class Snapshot {
        public final boolean enabled;
        public final boolean sevenTv;
        public final boolean bttv;
        public final boolean ffz;
        public final boolean animated;
        public final boolean picker;
        public final boolean autocomplete;
        public final boolean zeroWidth;
        public final boolean preview;

        public Snapshot(
                boolean enabled,
                boolean sevenTv,
                boolean bttv,
                boolean ffz,
                boolean animated,
                boolean picker,
                boolean autocomplete,
                boolean zeroWidth,
                boolean preview
        ) {
            this.enabled = enabled;
            this.sevenTv = sevenTv;
            this.bttv = bttv;
            this.ffz = ffz;
            this.animated = animated;
            this.picker = picker;
            this.autocomplete = autocomplete;
            this.zeroWidth = zeroWidth;
            this.preview = preview;
        }

        public static Snapshot live() {
            return new Snapshot(
                    isEffectiveEnabled(),
                    sevenTvEnabled,
                    bttvEnabled,
                    ffzEnabled,
                    animatedEnabled,
                    pickerEnabled,
                    autocompleteEnabled,
                    zeroWidthEnabled,
                    previewEnabled
            );
        }

        public boolean isProviderEnabled(ThirdPartyEmote.Provider provider) {
            if (!enabled || provider == null) {
                return false;
            }
            switch (provider) {
                case SEVENTV:
                    return sevenTv;
                case BTTV:
                    return bttv;
                case FFZ:
                    return ffz;
                default:
                    return false;
            }
        }
    }
}
