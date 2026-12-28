package app.laftel.extension.player;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.SwitchDrawable;
import app.laftel.extension.shared.Utils;

/**
 * Auto brightness switch of the full screen player, on the top row of {@link PlayerOverlay}: a sun
 * with an "A" and a small switch (no label, the row is short of room). On: the screen follows the
 * device. Off: the full screen player keeps the brightness of that moment, or the one swiped to
 * ({@link PlayerBrightness}).
 */
@SuppressWarnings("unused")
public final class AutoBrightness {

    /** Must match PATCH_NAME in AutoBrightnessPatch.kt. */
    public static final String PATCH_NAME = "Auto brightness switch";

    private static final String LABEL = "자동 밝기";
    private static final String PREF_BUTTON = "player.auto_brightness_button";

    private static volatile Boolean available;
    /** The switches on screen, to show a change made elsewhere. Main thread. */
    private static final Map<TextView, SwitchDrawable> switches = new WeakHashMap<>();

    private AutoBrightness() {
    }

    /** Whether the Auto brightness switch patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    /** Whether the switch is on the player (its setting). */
    public static boolean isButtonOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_BUTTON, true);
    }

    public static boolean setButtonOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean previous = isButtonOn();
        if (!prefs.edit().putBoolean(PREF_BUTTON, on).commit()) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putBoolean(PREF_BUTTON, previous).apply();
            return false;
        }
        PlayerOverlay.refreshAll();
        return true;
    }

    /** Whether the player follows the device's brightness. */
    public static boolean isAuto() {
        return PlayerBrightness.isAuto();
    }

    public static boolean setAuto(boolean on) {
        Context context = Utils.getContext();
        return context != null && PlayerBrightness.setAuto(context, on);
    }

    static boolean isShown() {
        return isAvailable() && isButtonOn();
    }

    static View topSwitch(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView view = MenuButtons.button(context);
        SwitchDrawable track = new SwitchDrawable(density);
        // Absolute (left, right), not relative: see HoldSwitch (menu-3).
        view.setCompoundDrawablesWithIntrinsicBounds(
                new LevelIcon(LevelIcon.AUTO_BRIGHTNESS, Math.round(22 * density)), null, track, null);
        view.setCompoundDrawablePadding(Math.round(3 * density));
        SwitchDrawable.announceAsSwitch(view, PlayerBrightness::isAuto);
        switches.put(view, track);
        show(view, track);
        // Run when the row is placed (MenuButtons.refreshLabels).
        view.setTag((Runnable) () -> show(view, track));
        view.setOnClickListener(v -> {
            try {
                if (!MenuButtons.isVisible(v)) return;
                boolean on = !PlayerBrightness.isAuto();
                String message;
                if (!PlayerBrightness.setAuto(v.getContext(), on)) {
                    message = "설정을 저장하지 못했습니다.";
                } else if (on) {
                    message = "자동 밝기를 켰습니다.";
                } else {
                    message = "자동 밝기를 껐습니다. ("
                            + Math.round(PlayerBrightness.currentPercent(v.getContext())) + "% 고정)";
                }
                Toast.makeText(v.getContext(), message, Toast.LENGTH_SHORT).show();
            } catch (Throwable ex) {
                Utils.logException("Auto brightness switch failure", ex);
            }
        });
        return view;
    }

    /** Shows the state on the switches again: a swipe or the settings changed it. */
    static void refreshSwitches() {
        for (Map.Entry<TextView, SwitchDrawable> entry : new ArrayList<>(switches.entrySet())) {
            if (entry.getKey() != null) show(entry.getKey(), entry.getValue());
        }
    }

    private static void show(TextView view, SwitchDrawable track) {
        boolean on = PlayerBrightness.isAuto();
        track.setOn(on);
        // The icon is dimmed like the other switches' labels.
        view.getCompoundDrawables()[0].setAlpha(on ? 0xFF : 0xB3);
        view.setContentDescription(LABEL + (on ? ", 켜짐" : ", 꺼짐"));
    }
}
