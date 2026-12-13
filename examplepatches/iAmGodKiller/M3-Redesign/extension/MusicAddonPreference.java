package app.morphe.extension.music.patches.miniplayer;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.Preference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceGroup;
import android.preference.PreferenceManager;
import android.preference.PreferenceScreen;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Locale;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;
import app.morphe.extension.shared.settings.preference.SeekBarPreference;
import app.morphe.extension.shared.ui.CustomDialog;

/**
 * Native Morphe preference lifecycle bridge and confirmation Reset preference for all
 * YouTube Music add-on patches (M3 Redesign addon, Transparent status bar, Audio stream info,
 * and Playlist song like button).
 */
@SuppressWarnings({"unused", "deprecation"})
public class MusicAddonPreference extends Preference {

    public static final String RESET_KEY_M3 = "morphe_music_m3_navigation_reset";
    public static final String RESET_KEY_TSB = "morphe_music_tsb_reset";
    public static final String RESET_KEY_AUDIO_INFO = "morphe_music_audio_info_reset";
    public static final String RESET_KEY_PLAYLIST_LIKE = "morphe_music_playlist_like_reset";

    private static final int SEEK_BAR_STEP = 1;

    private static final int MINI_ART_RADIUS_MIN_DP = 0;
    private static final int MINI_ART_RADIUS_MAX_DP = 28;
    private static final int AMBIENT_INTENSITY_MIN_PCT = 0;
    private static final int AMBIENT_INTENSITY_MAX_PCT = 100;
    private static final int BAR_HEIGHT_MIN_DP = 44;
    private static final int BAR_HEIGHT_MAX_DP = 72;
    private static final int MAX_WIDE_WIDTH_MIN_DP = 280;
    private static final int MAX_WIDE_WIDTH_MAX_DP = 640;
    private static final int SEARCH_SCALE_MIN_PCT = 90;
    private static final int SEARCH_SCALE_MAX_PCT = 165;
    private static final int SEARCH_LOBE_MIN_PERMILLE = 0;
    private static final int SEARCH_LOBE_MAX_PERMILLE = 80;
    private static final int SEARCH_ROTATION_MIN_SEC = 10;
    private static final int SEARCH_ROTATION_MAX_SEC = 120;

    private static final int TSB_EXTRA_TOP_PADDING_MIN_DP = 0;
    private static final int TSB_EXTRA_TOP_PADDING_MAX_DP = 24;

    private static final int AUDIO_TEXT_SIZE_MIN_SP = 9;
    private static final int AUDIO_TEXT_SIZE_MAX_SP = 18;
    private static final int AUDIO_OPACITY_MIN_PCT = 35;
    private static final int AUDIO_OPACITY_MAX_PCT = 100;
    private static final int AUDIO_TOP_MARGIN_MIN_DP = 0;
    private static final int AUDIO_TOP_MARGIN_MAX_DP = 12;

    private static final int PLAYLIST_ICON_SIZE_MIN_DP = 16;
    private static final int PLAYLIST_ICON_SIZE_MAX_DP = 28;

    private static boolean seekBarsRegistered;
    private static WeakReference<PreferenceFragment> activeFragmentRef = new WeakReference<>(null);

    private static final SharedPreferences.OnSharedPreferenceChangeListener PREF_CHANGE_LISTENER =
            (sharedPreferences, key) -> {
                if (key == null || !key.startsWith("morphe_music_")) {
                    return;
                }
                try {
                    dispatchLiveRefresh(key);
                } catch (Exception ex) {
                    Logger.printException(() -> "MusicAddonPreference live refresh failure for " + key, ex);
                }
            };

    public MusicAddonPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public MusicAddonPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public MusicAddonPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MusicAddonPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setPersistent(false);
        setSelectable(true);
    }

    /**
     * Hooked at index 0 of MusicPreferenceFragment.initialize() before XML inflation.
     * Ensures all 4 YouTube Music add-on Setting classes are loaded, registers every
     * SeekBarPreference config, syncs M3 official harmony when enabled, and attaches the
     * live refresh SharedPreferences listener.
     */
    public static void onPreferenceFragmentInitialize(@Nullable PreferenceFragment fragment) {
        try {
            if (fragment != null) {
                activeFragmentRef = new WeakReference<>(fragment);
            }
            registerSeekBarsIfNeeded();

            Activity activity = fragment != null ? fragment.getActivity() : null;
            M3NavigationFilter.initSettings(activity);

            if (fragment == null) {
                return;
            }
            PreferenceManager pm = fragment.getPreferenceManager();
            if (pm != null) {
                SharedPreferences prefs = pm.getSharedPreferences();
                if (prefs != null) {
                    prefs.unregisterOnSharedPreferenceChangeListener(PREF_CHANGE_LISTENER);
                    prefs.registerOnSharedPreferenceChangeListener(PREF_CHANGE_LISTENER);
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onPreferenceFragmentInitialize failure", ex);
        }
    }

    /**
     * Hooked right after super.initialize() and before sortPreferenceGroups / setPreferenceScreenToolbar.
     * Moves any add-on PreferenceScreen that fell back to root into the best existing official
     * Morphe screen, and synchronizes conflicting official preference UI if M3 Redesign is ON.
     */
    public static void onPreferenceFragmentInflated(@Nullable PreferenceFragment fragment) {
        try {
            if (fragment == null) {
                return;
            }
            activeFragmentRef = new WeakReference<>(fragment);
            PreferenceScreen root = fragment.getPreferenceScreen();
            if (root == null) {
                return;
            }
            for (int i = root.getPreferenceCount() - 1; i >= 0; i--) {
                Preference child = root.getPreference(i);
                String key = child.getKey();
                if (key == null || !key.startsWith("morphe_music_")) {
                    continue;
                }
                String[] fallbackTargets = getFallbackScreenKeys(key);
                if (fallbackTargets == null) {
                    continue;
                }
                PreferenceGroup target = findFirstExistingGroup(root, fallbackTargets);
                if (target != null && target != root) {
                    root.removePreference(child);
                    target.addPreference(child);
                }
            }
            if (M3NavigationFilter.ENABLED.get()) {
                M3NavigationFilter.syncOfficialPreferencesUi(root);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onPreferenceFragmentInflated failure", ex);
        }
    }

    private static void registerSeekBarsIfNeeded() {
        if (seekBarsRegistered) {
            return;
        }
        seekBarsRegistered = true;

        // Touch all 4 filter classes so their static Setting fields register before XML inflation.
        Setting<?> ignoredM3 = M3NavigationFilter.ENABLED;
        Setting<?> ignoredTsb = TransparentStatusBarFilter.ENABLED;
        Setting<?> ignoredAudio = AudioStreamInfoFilter.ENABLED;
        Setting<?> ignoredPlaylist = PlaylistLikeButtonFilter.ENABLED;

        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                M3NavigationFilter.MINI_ART_RADIUS_DP,
                MINI_ART_RADIUS_MIN_DP,
                MINI_ART_RADIUS_MAX_DP,
                SEEK_BAR_STEP,
                " dp"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                M3NavigationFilter.AMBIENT_INTENSITY_PCT,
                AMBIENT_INTENSITY_MIN_PCT,
                AMBIENT_INTENSITY_MAX_PCT,
                SEEK_BAR_STEP,
                "%"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                M3NavigationFilter.BAR_HEIGHT_DP,
                BAR_HEIGHT_MIN_DP,
                BAR_HEIGHT_MAX_DP,
                SEEK_BAR_STEP,
                " dp"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                M3NavigationFilter.MAX_WIDE_WIDTH_DP,
                MAX_WIDE_WIDTH_MIN_DP,
                MAX_WIDE_WIDTH_MAX_DP,
                SEEK_BAR_STEP,
                " dp"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                M3NavigationFilter.SEARCH_SCALE_PCT,
                SEARCH_SCALE_MIN_PCT,
                SEARCH_SCALE_MAX_PCT,
                SEEK_BAR_STEP,
                "%"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                M3NavigationFilter.SEARCH_LOBE_PERMILLE,
                SEARCH_LOBE_MIN_PERMILLE,
                SEARCH_LOBE_MAX_PERMILLE,
                SEEK_BAR_STEP,
                " / 1000"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                M3NavigationFilter.SEARCH_ROTATION_SEC,
                SEARCH_ROTATION_MIN_SEC,
                SEARCH_ROTATION_MAX_SEC,
                SEEK_BAR_STEP,
                " s"
        ));

        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                TransparentStatusBarFilter.EXTRA_TOP_PADDING_DP,
                TSB_EXTRA_TOP_PADDING_MIN_DP,
                TSB_EXTRA_TOP_PADDING_MAX_DP,
                SEEK_BAR_STEP,
                " dp"
        ));

        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                AudioStreamInfoFilter.TEXT_SIZE_SP,
                AUDIO_TEXT_SIZE_MIN_SP,
                AUDIO_TEXT_SIZE_MAX_SP,
                SEEK_BAR_STEP,
                " sp"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                AudioStreamInfoFilter.TEXT_OPACITY_PCT,
                AUDIO_OPACITY_MIN_PCT,
                AUDIO_OPACITY_MAX_PCT,
                SEEK_BAR_STEP,
                "%"
        ));
        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                AudioStreamInfoFilter.TOP_MARGIN_DP,
                AUDIO_TOP_MARGIN_MIN_DP,
                AUDIO_TOP_MARGIN_MAX_DP,
                SEEK_BAR_STEP,
                " dp"
        ));

        SeekBarPreference.register(new SeekBarPreference.SeekBarConfig(
                PlaylistLikeButtonFilter.ICON_SIZE_DP,
                PLAYLIST_ICON_SIZE_MIN_DP,
                PLAYLIST_ICON_SIZE_MAX_DP,
                SEEK_BAR_STEP,
                " dp"
        ));
    }

    @Override
    protected void onClick() {
        try {
            Context context = getContext();
            if (context == null) {
                return;
            }
            CharSequence title = getTitle();
            CharSequence summary = getSummary();
            String dialogTitle = title != null ? title.toString() : "Reset settings";
            String dialogMessage = summary != null
                    ? summary + "?"
                    : "Restore these settings to their defaults?";

            new CustomDialog.Builder(context)
                    .setTitle(dialogTitle)
                    .setMessage(dialogMessage)
                    .setOkButton("Reset", () -> {
                        try {
                            if (resetFeature(getKey(), context)) {
                                AbstractPreferenceFragment.setRestartNeeded();
                            }
                        } catch (Exception ex) {
                            Logger.printException(() -> "MusicAddonPreference reset failure", ex);
                        }
                    })
                    .setCancelButton()
                    .show();
        } catch (Exception ex) {
            Logger.printException(() -> "MusicAddonPreference.onClick failure", ex);
        }
    }

    private static boolean resetFeature(@Nullable String resetKey, @Nullable Context context) {
        if (resetKey == null) {
            return false;
        }
        switch (resetKey) {
            case RESET_KEY_M3: {
                final boolean restartNeeded = hasAnyNonDefaultM3RebootSetting();
                M3NavigationFilter.resetAllSettingsToDefaults(context);
                syncOfficialUiOnActiveFragment();
                refreshDualSliderPreference(M3NavigationFilter.BAR_OUTER_ROUNDNESS_PCT.key);
                refreshDualSliderPreference(M3NavigationFilter.BAR_OPACITY_PCT.key);
                refreshDualSliderPreference(M3NavigationFilter.SEARCH_OPACITY_PCT.key);
                return restartNeeded;
            }
            case RESET_KEY_TSB: {
                final boolean restartNeeded = isNonDefault(TransparentStatusBarFilter.ENABLED);
                TransparentStatusBarFilter.resetSettings();
                return restartNeeded;
            }
            case RESET_KEY_AUDIO_INFO:
                AudioStreamInfoFilter.resetSettings();
                return false;
            case RESET_KEY_PLAYLIST_LIKE:
                PlaylistLikeButtonFilter.resetSettings();
                return false;
            default:
                return false;
        }
    }

    private static boolean hasAnyNonDefaultM3RebootSetting() {
        return isNonDefault(M3NavigationFilter.ENABLED)
                || isNonDefault(M3NavigationFilter.SHOW_ALBUM_ART)
                || isNonDefault(M3NavigationFilter.SHOW_WAVE_SEEKBAR)
                || isNonDefault(M3NavigationFilter.DYNAMIC_COLOR)
                || isNonDefault(M3NavigationFilter.ROTATE_SEARCH)
                || isNonDefault(M3NavigationFilter.INVERT_SEARCH)
                || isNonDefault(M3NavigationFilter.REPLACE_LIB_ACTION)
                || isNonDefault(M3NavigationFilter.HIDE_PLAYLIST_FAB)
                || isNonDefault(M3NavigationFilter.WIDE_SPLIT_LAYOUT)
                || isNonDefault(M3NavigationFilter.AUTO_HIDE_MODE)
                || isNonDefault(M3NavigationFilter.BAR_HEIGHT_DP)
                || isNonDefault(M3NavigationFilter.MAX_WIDE_WIDTH_DP)
                || isNonDefault(M3NavigationFilter.SEARCH_SCALE_PCT)
                || isNonDefault(M3NavigationFilter.SEARCH_LOBE_PERMILLE)
                || isNonDefault(M3NavigationFilter.SEARCH_ROTATION_SEC);
    }

    private static <T> boolean isNonDefault(Setting<T> setting) {
        T current = setting.get();
        T def = setting.defaultValue;
        return (current == null) ? (def != null) : !current.equals(def);
    }

    private static void dispatchLiveRefresh(String key) {
        PreferenceFragment fragment = activeFragmentRef.get();
        Context context = fragment != null ? fragment.getActivity() : null;

        if (M3NavigationFilter.ENABLED.key.equals(key)) {
            M3NavigationFilter.onMasterSettingChanged(context);
            syncOfficialUiOnActiveFragment();
        } else if (M3NavigationFilter.DYNAMIC_COLOR.key.equals(key)) {
            M3NavigationFilter.onDynamicColorSettingChanged(context);
            syncOfficialUiOnActiveFragment();
        } else if (key.startsWith("morphe_music_m3_navigation_")) {
            M3NavigationFilter.syncFromSettings(context);
            if (M3NavigationFilter.BAR_INNER_ROUNDNESS_PCT.key.equals(key)) {
                refreshDualSliderPreference(M3NavigationFilter.BAR_OUTER_ROUNDNESS_PCT.key);
            } else if (M3NavigationFilter.BLUR_RADIUS_DP.key.equals(key)) {
                refreshDualSliderPreference(M3NavigationFilter.BAR_OPACITY_PCT.key);
            } else if (M3NavigationFilter.SEARCH_BLUR_RADIUS_DP.key.equals(key)) {
                refreshDualSliderPreference(M3NavigationFilter.SEARCH_OPACITY_PCT.key);
            }
        } else if (key.startsWith("morphe_music_transparent_status_bar_")
                || key.startsWith("morphe_music_tsb_")) {
            TransparentStatusBarFilter.refreshFromSettings();
        } else if (key.startsWith("morphe_music_audio_")) {
            AudioStreamInfoFilter.refreshFromSettings();
        } else if (key.startsWith("morphe_music_playlist_like_")) {
            PlaylistLikeButtonFilter.refreshFromSettings();
        }
    }

    private static void syncOfficialUiOnActiveFragment() {
        PreferenceFragment fragment = activeFragmentRef.get();
        if (fragment == null) {
            return;
        }
        PreferenceScreen root = fragment.getPreferenceScreen();
        if (root != null) {
            M3NavigationFilter.syncOfficialPreferencesUi(root);
        }
    }

    private static void refreshDualSliderPreference(String primaryKey) {
        PreferenceFragment fragment = activeFragmentRef.get();
        if (fragment == null) {
            return;
        }
        Preference pref = fragment.findPreference(primaryKey);
        if (pref instanceof M3NavigationPreference dualPref) {
            dualPref.updateFromSetting();
        }
    }

    @Nullable
    private static String[] getFallbackScreenKeys(String key) {
        if (key.startsWith("morphe_music_m3_navigation_")) {
            return new String[]{
                    "morphe_appearance_screen",
                    "morphe_music_miniplayer_screen",
                    "morphe_player_screen",
                    "morphe_general_screen"
            };
        }
        if (key.startsWith("morphe_music_transparent_status_bar_")) {
            return new String[]{
                    "morphe_appearance_screen",
                    "morphe_general_screen"
            };
        }
        if (key.startsWith("morphe_music_audio_stream_info_")) {
            return new String[]{
                    "morphe_player_screen",
                    "morphe_general_screen"
            };
        }
        if (key.startsWith("morphe_music_playlist_like_")) {
            return new String[]{
                    "morphe_feed_screen",
                    "morphe_general_screen"
            };
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup findFirstExistingGroup(PreferenceGroup root, String[] candidateKeys) {
        for (String candidate : candidateKeys) {
            PreferenceGroup found = findGroupByKeyPrefix(root, candidate);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Nullable
    private static PreferenceGroup findGroupByKeyPrefix(PreferenceGroup group, String keyPrefix) {
        String lowerPrefix = keyPrefix.toLowerCase(Locale.US);
        for (int i = 0, n = group.getPreferenceCount(); i < n; i++) {
            Preference child = group.getPreference(i);
            if (!(child instanceof PreferenceGroup childGroup)) {
                continue;
            }
            String key = childGroup.getKey();
            if (key != null) {
                String lowerKey = key.toLowerCase(Locale.US);
                if (lowerKey.equals(lowerPrefix) || lowerKey.startsWith(lowerPrefix + "_sort_by")) {
                    return childGroup;
                }
            }
            PreferenceGroup deeper = findGroupByKeyPrefix(childGroup, keyPrefix);
            if (deeper != null) {
                return deeper;
            }
        }
        return null;
    }
}
