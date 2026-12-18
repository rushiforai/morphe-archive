package app.laftel.extension.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.laftel.extension.bundle.RuntimeBundle;
import app.laftel.extension.player.PlaybackSpeeds;
import app.laftel.extension.player.SpeedBoost;
import app.laftel.extension.shared.ActivityTracker;
import app.laftel.extension.shared.Utils;

/**
 * Patch settings: toggle storage, patch metadata and the entry point from Laftel's settings screen.
 *
 * The "패치 설정" row in Laftel's settings (a Hermes bundle edit of the former open-source license
 * row) calls the TurboModule {@code IntentAndroid.openURL("NOTICE")}. The patched
 * {@code IntentModule.openURL} hands that URL to {@link #isEntryUrl} and, on a match, opens
 * {@link PatchSettingsScreen} instead of launching an intent.
 */
@SuppressWarnings("unused")
public final class PatchSettings {

    /** Marker URL sent by the patched settings row. Not a real URL, so nothing else sends it. */
    public static final String ENTRY_URL = "NOTICE";

    private static final String PREFS_NAME = "laftel_patches";
    private static final String TOGGLE_PREFIX = "toggle.";

    /** Toggle keys (runtime bundle groups) of the Hide Loop and Library tab patches. */
    public static final String HIDE_LOOP = "hide_loop";
    public static final String LIBRARY_TAB = "library_tab";

    /** A feature that a patch applies at runtime and that the user can switch on or off. */
    public static final class Toggle {
        public final String key;
        public final String title;
        public final String summary;
        public final boolean defaultValue;
        /** Key of a toggle that must also be on for this one to take effect, or null. */
        public final String requires;

        Toggle(String key, String title, String summary, boolean defaultValue, String requires) {
            this.key = key;
            this.title = title;
            this.summary = summary;
            this.defaultValue = defaultValue;
            this.requires = requires;
        }
    }

    /**
     * Every toggle the extension knows. A toggle is shown only when its patch was applied,
     * which is when the runtime bundle spec contains its key (see RuntimeBundle).
     */
    private static final List<Toggle> KNOWN_TOGGLES = Collections.unmodifiableList(Arrays.asList(
            new Toggle(
                    HIDE_LOOP,
                    "루프 숨기기",
                    "하단 탭, 홈·검색 화면, 내 보관함, 작품 상세에서 루프를 숨기고 루프 링크를 열지 않습니다. 신작톡 클립은 그대로 둡니다.",
                    true,
                    null
            ),
            new Toggle(
                    LIBRARY_TAB,
                    "보관함 탭",
                    "루프 탭 자리에 보관함 탭을 두고 시청 기록을 보여 줍니다. 루프 숨기기가 켜져 있을 때만 적용됩니다.",
                    true,
                    HIDE_LOOP
            )
    ));

    private PatchSettings() {
    }

    /**
     * Patch-time stub. Patch settings replaces the body with the names of the applied
     * user-facing patches, one per line.
     */
    public static String getAppliedPatches() {
        return "";
    }

    public static List<String> getAppliedPatchList() {
        List<String> names = new ArrayList<>();
        String raw = getAppliedPatches();
        if (raw == null) return names;
        for (String line : raw.split("\n")) {
            String name = line.trim();
            if (!name.isEmpty()) names.add(name);
        }
        return names;
    }

    /**
     * Injection point: start of {@code IntentModule.openURL(String, Promise)}.
     *
     * @return true when the URL is the patch settings entry marker.
     */
    public static boolean isEntryUrl(String url) {
        return ENTRY_URL.equals(url);
    }

    /**
     * Injection point: called on the native modules thread right after {@link #isEntryUrl}
     * returned true. The caller resolves the JS promise.
     *
     * @param activity current React activity, or null.
     */
    public static void open(Activity activity) {
        try {
            Activity host = activity;
            if (host == null || host.isFinishing()) {
                host = ActivityTracker.getResumedActivity();
            }
            if (host == null) {
                Utils.logException("Cannot open patch settings: no activity", new IllegalStateException());
                return;
            }
            final Activity target = host;
            Utils.runOnMainThread(() -> PatchSettingsScreen.show(target));
        } catch (Throwable ex) {
            Utils.logException("open patch settings failure", ex);
        }
    }

    /** Whether the activity's current screen uses Laftel's dark theme (for extension dialogs). */
    public static boolean isDarkTheme(Activity activity) {
        return PatchSettingsScreen.isDarkTheme(activity);
    }

    // ---- toggles ----

    public static Toggle findToggle(String key) {
        for (Toggle toggle : KNOWN_TOGGLES) {
            if (toggle.key.equals(key)) return toggle;
        }
        return null;
    }

    /**
     * Whether the edits of runtime bundle group {@code key} are applied: the toggle is on and so is
     * the toggle it requires. Groups with their own settings (tab order, playback speeds, long press
     * speed) are on while their saved setting differs from the app's own.
     */
    public static boolean isEnabled(String key) {
        if (TabOrder.GROUP.equals(key)) return TabOrder.isCustom();
        if (PlaybackSpeeds.GROUP.equals(key)) return PlaybackSpeeds.isEnabled();
        if (SpeedBoost.GROUP.equals(key)) return SpeedBoost.isEnabled();
        if (!isSwitchOn(key)) return false;
        Toggle toggle = findToggle(key);
        return toggle == null || toggle.requires == null || isEnabled(toggle.requires);
    }

    /** The stored switch value, without the toggle it requires. */
    static boolean isSwitchOn(String key) {
        Toggle toggle = findToggle(key);
        boolean defaultValue = toggle == null || toggle.defaultValue;
        SharedPreferences prefs = prefs();
        return prefs == null ? defaultValue : prefs.getBoolean(TOGGLE_PREFIX + key, defaultValue);
    }

    /**
     * Settings of an enabled group besides its on/off state that change its bytes (tab order,
     * speed list, long press speed).
     * RuntimeBundle reads it once per start and passes it to {@link #customize} and
     * {@link #markActive}; it is also part of the patched bundle's cache key.
     */
    public static String variant(String group) {
        if (TabOrder.GROUP.equals(group)) return TabOrder.variantKey();
        if (PlaybackSpeeds.GROUP.equals(group)) return PlaybackSpeeds.variantKey();
        if (SpeedBoost.GROUP.equals(group)) return SpeedBoost.variantKey();
        return "";
    }

    /** Returns the edit to apply for {@code variant} (see {@link #variant}). */
    public static RuntimeBundle.Edit customize(RuntimeBundle.Edit edit, String variant) {
        if (TabOrder.GROUP.equals(edit.group)) return TabOrder.apply(edit, variant);
        if (PlaybackSpeeds.GROUP.equals(edit.group)) return PlaybackSpeeds.apply(edit, variant);
        if (SpeedBoost.GROUP.equals(edit.group)) return SpeedBoost.apply(edit, variant);
        return edit;
    }

    /** Called by RuntimeBundle when a patched bundle with this group is going to load. */
    public static void markActive(String group, String variant) {
        if (TabOrder.GROUP.equals(group)) TabOrder.markActive(variant);
        if (PlaybackSpeeds.GROUP.equals(group)) PlaybackSpeeds.markActive(variant);
        if (SpeedBoost.GROUP.equals(group)) SpeedBoost.markActive(variant);
    }

    static void setEnabled(String key, boolean enabled) {
        SharedPreferences prefs = prefs();
        if (prefs == null) return;
        // commit, not apply: the user may restart the process right after this.
        prefs.edit().putBoolean(TOGGLE_PREFIX + key, enabled).commit();
    }

    public static SharedPreferences prefs() {
        Context context = Utils.getContext();
        return context == null ? null : context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
