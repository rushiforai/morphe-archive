package app.laftel.extension.player;

import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.SwitchDrawable;
import app.laftel.extension.shared.Utils;

/**
 * Subtitle switch ("자막" and a small on/off switch) on the top row of {@link PlayerOverlay}, left of the top bar's icons (the
 * lock, or the cast icon when it is shown, streaming).
 *
 * <p>Whether the episode has subtitles and the current choice come from the app's own settings
 * drawer: its "자막" row is drawn only when the episode has subtitles (JS {@code hasSubtitle}) and
 * shows the chosen track name or "끄기". The drawer keeps that row mounted while closed, so it is
 * read without opening the drawer ({@link AppMenu#mountedRowValue}). Nothing else is read: no
 * network response, no player internals.
 *
 * <p>A tap opens the drawer's subtitle list and picks "끄기", or the track that was on before
 * (the first track when none was seen), then closes the drawer. The app saves the choice as usual
 * (for all episodes).
 */
public final class SubtitleButton {

    /** Must match PATCH_NAME in SubtitleButtonPatch.kt. */
    public static final String PATCH_NAME = "Subtitle button";

    private static final String LABEL = "자막";
    private static final String PREF_BUTTON = "player.subtitle_button";
    /** The last track name seen chosen, used when turning subtitles back on. */
    private static final String PREF_LAST_TRACK = "player.subtitle_last_track";

    private static volatile Boolean available;
    /** Per button: the drawer row value ({@code null}: no subtitles). Main thread. */
    private static final Map<View, String> values = new WeakHashMap<>();

    private SubtitleButton() {
    }

    /** Whether the Subtitle button patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    public static boolean isOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_BUTTON, true);
    }

    public static boolean setOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean previous = prefs.getBoolean(PREF_BUTTON, true);
        if (!prefs.edit().putBoolean(PREF_BUTTON, on).commit()) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putBoolean(PREF_BUTTON, previous).apply();
            return false;
        }
        PlayerOverlay.refreshAll();
        return true;
    }

    /** Whether the button is part of the row (it hides itself for episodes without subtitles). */
    static boolean isShown() {
        return isAvailable() && isOn();
    }

    private static void applyVisibility(View button) {
        int visibility = values.get(button) != null ? View.VISIBLE : View.GONE;
        if (button.getVisibility() != visibility) {
            button.setVisibility(visibility);
            PlayerOverlay.requestUpdate(button);
        }
    }

    private static String lastTrack() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null ? null : prefs.getString(PREF_LAST_TRACK, null);
    }

    private static void rememberTrack(String track) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs != null && !track.equals(prefs.getString(PREF_LAST_TRACK, null))) {
            prefs.edit().putString(PREF_LAST_TRACK, track).apply();
        }
    }

    static void addButton(LinearLayout row, SeekButtons.PlayerSupplier supplier) {
        if (!isShown()) return;
        TextView button = MenuButtons.button(row.getContext());
        button.setText(LABEL);
        SwitchDrawable track = new SwitchDrawable(row.getContext().getResources().getDisplayMetrics().density);
        // Absolute (right), not relative: see HoldSwitch (menu-3).
        button.setCompoundDrawablesWithIntrinsicBounds(null, null, track, null);
        button.setCompoundDrawablePadding(Math.round(6 * row.getContext().getResources().getDisplayMetrics().density));
        SwitchDrawable.announceAsSwitch(button, () -> {
            String value = values.get(button);
            return value != null && !AppMenu.SUBTITLE_OFF.equals(value);
        });
        values.put(button, null);
        button.setVisibility(View.GONE); // Until the drawer row is read.
        button.setOnClickListener(v -> {
            try {
                String value = values.get(v);
                if (!MenuButtons.isVisible(v) || value == null) return;
                // Right after a choice the closing drawer still shows the option list and the label
                // is not updated yet: a second tap would undo the first one.
                if (!AppMenu.isMainListMounted(v.getRootView())) {
                    Utils.logDebug("Subtitle button: tap ignored, the drawer is still closing");
                    return;
                }
                boolean off = AppMenu.SUBTITLE_OFF.equals(value);
                String what = off ? "subtitle on" : "subtitle off";
                String preferred = lastTrack();
                AppMenu.chooseFrom(v, MenuButtons.playerView(supplier), AppMenu.ROW_SUBTITLE, rowTexts -> {
                    List<AppMenu.RowMatcher> options = new ArrayList<>();
                    // Decided from the drawer's own row at the time it opens.
                    String current = rowTexts.size() == 2 ? rowTexts.get(1) : null;
                    if (current != null && !AppMenu.SUBTITLE_OFF.equals(current)) {
                        options.add(AppMenu.option(AppMenu.SUBTITLE_OFF));
                    } else {
                        if (preferred != null) options.add(AppMenu.option(preferred));
                        // Otherwise the first track: any option but "끄기".
                        options.add(texts -> texts.size() == 1 && !texts.get(0).equals(AppMenu.SUBTITLE_OFF));
                    }
                    return options;
                }, what);
            } catch (Throwable ex) {
                Utils.logException("Subtitle button failure", ex);
            }
        });
        MenuButtons.refreshing(button, () -> {
            // Only while a full screen player is active (the overlay sets it before placing the
            // row and refreshes the labels then): elsewhere the window has no drawer to read and
            // the search would walk the whole window every second.
            if (MenuButtons.playerView(supplier) == null) return;
            // Right after a choice the drawer still shows the option list: keep the state.
            if (!AppMenu.isMainListMounted(button.getRootView())) return;
            String current = AppMenu.mountedRowValue(button.getRootView(), AppMenu.ROW_SUBTITLE);
            if (!String.valueOf(current).equals(String.valueOf(values.get(button)))) {
                Utils.logDebug("Subtitle button: drawer value " + current);
            }
            values.put(button, current);
            applyVisibility(button);
            if (current == null) return;
            boolean off = AppMenu.SUBTITLE_OFF.equals(current);
            if (!off) rememberTrack(current);
            track.setOn(!off);
            // (The state is announced with the switch role: announceAsSwitch.)
            MenuButtons.set(button, LABEL, off ? LABEL : LABEL + ", " + current);
            button.setTextColor(off ? 0xB3FFFFFF : 0xFFFFFFFF);
        });
        row.addView(button);
    }
}
