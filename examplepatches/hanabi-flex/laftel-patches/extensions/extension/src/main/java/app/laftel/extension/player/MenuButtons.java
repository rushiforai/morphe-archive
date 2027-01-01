package app.laftel.extension.player;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewParent;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.util.Locale;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;

/**
 * Quality and playback speed buttons on the bottom-right row of {@link PlayerOverlay}.
 *
 * They show the values JS last gave the player ({@code PlaybackConfig}) and open the app's own
 * menu at the quality or speed list ({@link AppMenu}), so the app keeps its checks and state. A long
 * press on the speed button picks "x 1.0" in that list and closes the menu. The quality button is
 * hidden for a downloaded episode, whose quality is fixed: the drawer's closed "화질 설정" row then
 * reads "<quality> · 다운로드됨".
 *
 * Live TV has only the quality button, without the value ({@link #addLiveQuality}): its drawer has no speed row.
 */
public final class MenuButtons {

    /** Must match PATCH_NAME in MenuButtonsPatch.kt. */
    public static final String PATCH_NAME = "Quality and speed buttons";

    private static final String PREF_QUALITY = "player.quality_button";
    private static final String PREF_SPEED = "player.speed_button";

    private static final long REFRESH_MS = 300;

    private static volatile Boolean available;

    private MenuButtons() {
    }

    /** Whether the Quality and speed buttons patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    public static boolean isQualityOn() {
        return isOn(PREF_QUALITY);
    }

    public static boolean setQualityOn(boolean on) {
        return setOn(PREF_QUALITY, on);
    }

    public static boolean isSpeedOn() {
        return isOn(PREF_SPEED);
    }

    public static boolean setSpeedOn(boolean on) {
        return setOn(PREF_SPEED, on);
    }

    private static boolean isOn(String key) {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(key, true);
    }

    private static boolean setOn(String key, boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean previous = prefs.getBoolean(key, true);
        if (!prefs.edit().putBoolean(key, on).commit()) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putBoolean(key, previous).apply();
            return false;
        }
        PlayerOverlay.refreshAll();
        return true;
    }

    /** What the buttons are built from; 0 when none are shown. */
    static int layoutKey() {
        if (!isAvailable()) return 0;
        return (isQualityOn() ? 1 : 0) | (isSpeedOn() ? 2 : 0);
    }

    static void addButtons(LinearLayout row, SeekButtons.PlayerSupplier supplier) {
        if (!isAvailable()) return;
        Context context = row.getContext();
        if (isQualityOn()) {
            TextView quality = button(context);
            quality.setOnClickListener(v -> {
                if (isVisible(v)) AppMenu.openRow(v, playerView(supplier), AppMenu.ROW_QUALITY);
            });
            String[] seenValue = new String[1];
            refreshing(quality, () -> {
                PlayerAccess player = supplier.get();
                // Only while a full screen player is active (as for the subtitle button): the
                // drawer is read then, and the overlay refreshes the labels before placing the row.
                // While the drawer's main list is not mounted the value is unknown: keep the state.
                if (player != null && AppMenu.isMainListMounted(quality.getRootView())) {
                    String drawerValue = AppMenu.mountedRowValue(quality.getRootView(), AppMenu.ROW_QUALITY);
                    boolean downloaded = drawerValue != null && drawerValue.endsWith(AppMenu.QUALITY_DOWNLOADED);
                    if (!String.valueOf(drawerValue).equals(seenValue[0])) {
                        seenValue[0] = String.valueOf(drawerValue);
                        Utils.logDebug("Quality button: drawer value " + drawerValue + (downloaded ? " (hidden)" : "")
                                + "; " + AppMenu.describeMountedRows(quality.getRootView()));
                    }
                    int visibility = downloaded ? View.GONE : View.VISIBLE;
                    if (quality.getVisibility() != visibility) {
                        quality.setVisibility(visibility);
                        PlayerOverlay.requestUpdate(quality);
                    }
                }
                String label = player == null ? "-" : qualityLabel(player.patch_getQuality());
                set(quality, "화질 " + label, "화질 설정, " + label);
            });
            row.addView(quality);
        }
        if (isSpeedOn()) {
            TextView speed = button(context);
            speed.setOnClickListener(v -> {
                if (isVisible(v)) AppMenu.openRow(v, playerView(supplier), AppMenu.ROW_SPEED);
            });
            // The reset runs after the finger is lifted, so the drawer does not open under a finger still down.
            boolean[] resetPending = new boolean[1];
            speed.setOnLongClickListener(v -> {
                try {
                    if (!isVisible(v)) return false;
                    PlayerAccess player = supplier.get();
                    if (player != null && player.patch_getPlaybackRate() == 1.0) return true;
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    resetPending[0] = true;
                } catch (Throwable ex) {
                    Utils.logException("Speed button long press failure", ex);
                }
                return true;
            });
            speed.setOnTouchListener((v, event) -> {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    resetPending[0] = false;
                } else if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) && resetPending[0]) {
                    resetPending[0] = false;
                    // After this event has been handled.
                    v.post(() -> {
                        try {
                            if (isVisible(v)) {
                                AppMenu.choose(v, playerView(supplier), AppMenu.ROW_SPEED,
                                        AppMenu::isNormalSpeedOption, "normal speed");
                            }
                        } catch (Throwable ex) {
                            Utils.logException("Speed button reset failure", ex);
                        }
                    });
                }
                return false;
            });
            // Accessibility long click (no touch stream) runs at once.
            speed.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public boolean performAccessibilityAction(View host, int action, android.os.Bundle args) {
                    if (action == android.view.accessibility.AccessibilityNodeInfo.ACTION_LONG_CLICK) {
                        PlayerAccess player = supplier.get();
                        if (player == null || player.patch_getPlaybackRate() != 1.0) {
                            AppMenu.choose(host, playerView(supplier), AppMenu.ROW_SPEED,
                                    AppMenu::isNormalSpeedOption, "normal speed");
                        }
                        return true;
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
            refreshing(speed, () -> {
                PlayerAccess player = supplier.get();
                String label = player == null ? "-" : speedLabel(player.patch_getPlaybackRate());
                set(speed, "속도 " + label, "재생 속도, " + label + ". 길게 누르면 1배속");
            });
            row.addView(speed);
        }
    }

    /** Whether the live TV player gets the quality button. */
    static boolean isLiveQualityShown() {
        return isAvailable() && isQualityOn();
    }

    /**
     * The quality button for live TV, with a fixed label: no view holds the current value. JS switches
     * the live stream itself and never sets {@code PlaybackConfig.quality} there, and the live drawer
     * gets its "화질 설정" row only when ⋮ is pressed (none before the first press, and the value from
     * before the choice afterwards).
     */
    static void addLiveQuality(LinearLayout row, SeekButtons.PlayerSupplier supplier) {
        if (!isLiveQualityShown()) return;
        TextView quality = button(row.getContext());
        quality.setOnClickListener(v -> {
            if (isVisible(v)) AppMenu.openRow(v, playerView(supplier), AppMenu.ROW_QUALITY);
        });
        set(quality, "화질", "화질 설정");
        row.addView(quality);
    }

    static View playerView(SeekButtons.PlayerSupplier supplier) {
        PlayerAccess player = supplier.get();
        return player instanceof View ? (View) player : null;
    }

    /** "자동" for auto; otherwise the app's label in upper case ("1080p" → "1080P"). */
    static String qualityLabel(String quality) {
        if (quality == null || quality.trim().isEmpty() || "auto".equalsIgnoreCase(quality.trim())) return "자동";
        String label = quality.trim().toUpperCase(Locale.ROOT);
        if (label.matches("\\d+")) label += "P";
        return label;
    }

    /** Like the app's menu: "x 1.0", "x 1.25". */
    static String speedLabel(double rate) {
        if (!(rate > 0) || Double.isInfinite(rate)) return "-";
        BigDecimal value = BigDecimal.valueOf(rate).stripTrailingZeros();
        if (value.scale() < 1) value = value.setScale(1);
        return "x " + value.toPlainString();
    }

    /** Updates the labels of this row's buttons now. */
    static void refreshLabels(android.view.ViewGroup row) {
        for (int i = 0; i < row.getChildCount(); i++) {
            Object update = row.getChildAt(i).getTag();
            if (update instanceof Runnable) {
                try {
                    ((Runnable) update).run();
                } catch (Throwable ex) {
                    Utils.logException("Menu button label failure", ex);
                }
            }
        }
    }

    static void set(TextView view, String text, String description) {
        if (!text.contentEquals(view.getText())) view.setText(text);
        if (!description.contentEquals(String.valueOf(view.getContentDescription()))) {
            view.setContentDescription(description);
        }
    }

    /**
     * Runs the update now and every {@link #REFRESH_MS} while the view is attached and shown;
     * while the row is hidden it only checks again every second.
     */
    static void refreshing(View view, Runnable update) {
        Handler handler = new Handler(Looper.getMainLooper());
        boolean[] logged = new boolean[1];
        Runnable loop = new Runnable() {
            @Override
            public void run() {
                if (!view.isAttachedToWindow()) return;
                boolean shown = view.isShown();
                // Also while hidden (once a second): the overlay checks the fit with the current label.
                try {
                    update.run();
                } catch (Throwable ex) {
                    if (!logged[0]) {
                        logged[0] = true;
                        Utils.logException("Menu button refresh failure", ex);
                    }
                }
                handler.postDelayed(this, shown ? REFRESH_MS : 1000);
            }
        };
        view.setTag(update);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                handler.removeCallbacks(loop);
                loop.run();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                handler.removeCallbacks(loop);
            }
        });
        update.run();
    }

    static TextView button(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView view = new TextView(context);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setShadowLayer(4 * density, 0, 0, 0x99000000);
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        int horizontal = Math.round(8 * density);
        view.setPadding(horizontal, 0, horizontal, 0);
        view.setMinHeight(Math.round(40 * density));
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), null, null));
        view.setClickable(true);
        return view;
    }

    /** Shown and not faded out with the controller. */
    static boolean isVisible(View view) {
        if (!view.isShown()) return false;
        float alpha = 1f;
        for (View current = view; current != null; ) {
            alpha *= current.getAlpha();
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return alpha > 0.5f;
    }
}
