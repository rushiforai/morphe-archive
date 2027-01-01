package app.laftel.extension.player;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.Utils;
import app.laftel.extension.shared.WindowTheme;

/**
 * Seek buttons: 1 second and 1 frame back and forward, at the bottom left of the full screen
 * player and, as a separate setting, below the episode list of the portrait player page (see
 * {@link PlayerOverlay}). They call the player's own seek, the one JS uses, so the app's controls
 * follow through their usual progress events.
 *
 * A frame step moves the position by 1/24 s (about 42 ms): anime is 24 (23.976) fps, and the
 * frame rate of the stream is not readable without obfuscated Media3 calls. The step starts from
 * the playback position, not from the timestamp of the frame on screen, so it is usually one
 * frame but may now and then show the same or skip one.
 *
 * After the buttons an optional readout shows the playback position with milliseconds
 * ({@code 05:27.720}) or with the frame within the second at 24 fps ({@code 05:27 · 17f},
 * 0f to 23f). It reads the position about 20 times a second while the buttons are shown.
 */
@SuppressWarnings("unused")
public final class SeekButtons {

    /** Name the patch registers on the patch settings screen (Seek buttons patch). */
    public static final String PATCH_NAME = "Seek buttons";

    private static final String PREF = "player.seek_buttons";
    private static final String PREF_READOUT = "player.seek_readout";
    private static final String PREF_PORTRAIT = "player.seek_buttons_portrait";

    /** Position readout after the buttons. */
    public static final int READOUT_OFF = 0;
    public static final int READOUT_MS = 1;
    public static final int READOUT_FRAME = 2;

    private static final long READOUT_INTERVAL_MS = 50;

    static final double SECOND_MS = 1000;
    static final double FRAME_MS = 1000.0 / 24.0;

    /** Holding a button repeats the step after this delay, at these intervals. */
    private static final long REPEAT_DELAY_MS = 400;
    private static final long REPEAT_SECOND_MS = 250;
    private static final long REPEAT_FRAME_MS = 100;

    private static volatile Boolean available;

    interface PlayerSupplier {
        PlayerAccess get();
    }

    private SeekButtons() {
    }

    /** Whether the Seek buttons patch was applied to this app. */
    public static boolean isAvailable() {
        Boolean value = available;
        if (value == null) {
            value = PatchSettings.getAppliedPatchList().contains(PATCH_NAME);
            available = value;
        }
        return value;
    }

    /** The setting on the patch settings screen. On by default. */
    public static boolean isOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF, true);
    }

    /** Saves the setting and updates open players right away. */
    public static boolean setOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        boolean saved = prefs.edit().putBoolean(PREF, on).commit();
        if (!saved) {
            // commit() changes the in-memory value even when the write fails; keep the old one.
            prefs.edit().putBoolean(PREF, !on).apply();
            return false;
        }
        PlayerOverlay.refreshAll();
        return true;
    }

    /** The portrait player setting (below the episode list). On by default. */
    public static boolean isPortraitOn() {
        SharedPreferences prefs = PatchSettings.prefs();
        return prefs == null || prefs.getBoolean(PREF_PORTRAIT, true);
    }

    /** Saves the portrait setting and updates open players right away. */
    public static boolean setPortraitOn(boolean on) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        if (!prefs.edit().putBoolean(PREF_PORTRAIT, on).commit()) {
            prefs.edit().putBoolean(PREF_PORTRAIT, !on).apply();
            return false;
        }
        PlayerOverlay.refreshAll();
        return true;
    }

    /** The position readout setting. Milliseconds by default. */
    public static int getReadout() {
        SharedPreferences prefs = PatchSettings.prefs();
        int value = prefs == null ? READOUT_MS : prefs.getInt(PREF_READOUT, READOUT_MS);
        return value == READOUT_OFF || value == READOUT_FRAME ? value : READOUT_MS;
    }

    /** Saves the readout setting and updates open players right away. */
    public static boolean setReadout(int value) {
        SharedPreferences prefs = PatchSettings.prefs();
        if (prefs == null) return false;
        int previous = getReadout();
        if (!prefs.edit().putInt(PREF_READOUT, value).commit()) {
            prefs.edit().putInt(PREF_READOUT, previous).apply();
            return false;
        }
        PlayerOverlay.refreshAll();
        return true;
    }

    public static String describeReadout(int value) {
        switch (value) {
            case READOUT_OFF:
                return "끄기";
            case READOUT_FRAME:
                return "프레임";
            default:
                return "밀리초";
        }
    }

    /** What the buttons row is built from; the overlay rebuilds the row when this changes. */
    static int layoutKey() {
        return ((isOn() ? 1 : 0) + (isPortraitOn() ? 2 : 0)) * 4 + getReadout();
    }

    /**
     * Adds the buttons and the readout to the row. On the full screen player they are plain
     * white text over the video; on the portrait page ({@code onPage}) they are pills in the colors
     * of the app's theme ({@link PageTheme}).
     */
    static void addButtons(LinearLayout row, PlayerSupplier supplier, boolean onPage) {
        addStepButtons(row, supplier, onPage);
        int readout = getReadout();
        if (readout != READOUT_OFF) row.addView(readout(row.getContext(), supplier, readout, onPage));
    }

    /** Only the four buttons (also on the {@link CommentTimestamps} panel). */
    static void addStepButtons(LinearLayout row, PlayerSupplier supplier, boolean onPage) {
        Context context = row.getContext();
        row.addView(button(context, "-1s", "1초 뒤로", supplier, -SECOND_MS, REPEAT_SECOND_MS, onPage));
        row.addView(button(context, "-1f", "1프레임 뒤로", supplier, -FRAME_MS, REPEAT_FRAME_MS, onPage));
        row.addView(button(context, "+1f", "1프레임 앞으로", supplier, FRAME_MS, REPEAT_FRAME_MS, onPage));
        row.addView(button(context, "+1s", "1초 앞으로", supplier, SECOND_MS, REPEAT_SECOND_MS, onPage));
    }

    /** Pill background and spacing for a view on the portrait page. */
    private static void stylePill(TextView view, boolean onPage, boolean clickable) {
        if (!onPage) return;
        float density = view.getResources().getDisplayMetrics().density;
        paintPill(view, clickable, PageTheme.isDark(view.getContext()));
        view.setShadowLayer(0, 0, 0, 0);
        LinearLayout.LayoutParams params = view.getLayoutParams() instanceof LinearLayout.LayoutParams
                ? (LinearLayout.LayoutParams) view.getLayoutParams()
                : new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
        params.rightMargin = Math.round(6 * density);
        view.setLayoutParams(params);
    }

    private static void paintPill(TextView view, boolean clickable, boolean dark) {
        float density = view.getResources().getDisplayMetrics().density;
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(PageTheme.pill(dark));
        pill.setCornerRadius(20 * density);
        view.setBackground(clickable
                ? new RippleDrawable(ColorStateList.valueOf(PageTheme.ripple(dark)), pill, null)
                : pill);
        view.setTextColor(PageTheme.text(dark));
    }

    /** Re-colors the portrait page's row (made by {@link #addButtons}) for the app's theme. */
    static void restylePage(LinearLayout row, boolean dark) {
        for (int i = 0; i < row.getChildCount(); i++) {
            View child = row.getChildAt(i);
            if (child instanceof TextView) paintPill((TextView) child, child.isClickable(), dark);
        }
    }

    /** Re-colors buttons that are not on the page ({@link #addStepButtons}) for a patch window. */
    static void restyleSteps(LinearLayout row, boolean dark) {
        float density = row.getResources().getDisplayMetrics().density;
        for (int i = 0; i < row.getChildCount(); i++) {
            if (!(row.getChildAt(i) instanceof TextView)) continue;
            TextView view = (TextView) row.getChildAt(i);
            view.setTextColor(WindowTheme.text(dark));
            view.setShadowLayer(dark ? 4 * density : 0, 0, 0, dark ? 0x99000000 : 0);
            view.setBackground(new RippleDrawable(ColorStateList.valueOf(WindowTheme.ripple(dark)), null, null));
        }
    }

    /** The position readout. Its width is fixed so a changing value does not relayout the window. */
    private static View readout(Context context, PlayerSupplier supplier, int mode, boolean onPage) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView view = new TextView(context);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setFontFeatureSettings("tnum");
        view.setShadowLayer(4 * density, 0, 0, 0x99000000);
        view.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        view.setSingleLine(true);
        int horizontal = Math.round(10 * density);
        view.setPadding(horizontal, 0, horizontal, 0);
        Paint paint = view.getPaint();
        float widest = paint.measureText(format(mode, 9L * 3600_000 + 59 * 60_000 + 59_000 + 999));
        view.setLayoutParams(new LinearLayout.LayoutParams(
                (int) Math.ceil(widest) + 2 * horizontal, Math.round(40 * density)));
        view.setText(format(mode, -1));
        stylePill(view, onPage, false);

        Handler handler = new Handler(Looper.getMainLooper());
        Runnable tick = new Runnable() {
            @Override
            public void run() {
                try {
                    if (view.isShown()) {
                        PlayerAccess player = supplier.get();
                        long position = -1;
                        if (player != null && player.patch_getDurationMs() > 0) {
                            position = player.patch_getPositionMs();
                        }
                        String text = format(mode, position);
                        if (!text.contentEquals(view.getText())) view.setText(text);
                    }
                } catch (Throwable ex) {
                    Utils.logException("Seek readout failure", ex);
                    return;
                }
                handler.postDelayed(this, READOUT_INTERVAL_MS);
            }
        };
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                handler.removeCallbacks(tick);
                handler.post(tick);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                handler.removeCallbacks(tick);
            }
        });
        return view;
    }

    /** {@code 05:27.720} or {@code 05:27 · 17f}; hours only when there are any. Unknown: dashes. */
    static String format(int mode, long positionMs) {
        if (positionMs < 0) return mode == READOUT_FRAME ? "--:-- · --f" : "--:--.---";
        long seconds = positionMs / 1000;
        long hours = seconds / 3600;
        String time = hours > 0
                ? String.format(Locale.US, "%d:%02d:%02d", hours, (seconds / 60) % 60, seconds % 60)
                : String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60);
        long withinSecond = positionMs % 1000;
        if (mode == READOUT_FRAME) {
            return time + String.format(Locale.US, " · %02df", (long) (withinSecond / FRAME_MS));
        }
        return time + String.format(Locale.US, ".%03d", withinSecond);
    }

    @SuppressLint("ClickableViewAccessibility")
    private static View button(Context context, String label, String description,
                               PlayerSupplier supplier, double deltaMs, long repeatMs, boolean onPage) {
        float density = context.getResources().getDisplayMetrics().density;
        TextView view = new TextView(context);
        view.setText(label);
        view.setContentDescription(description);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setShadowLayer(4 * density, 0, 0, 0x99000000);
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        int horizontal = Math.round(10 * density);
        view.setPadding(horizontal, 0, horizontal, 0);
        view.setMinHeight(Math.round(40 * density));
        view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF), null, null));
        stylePill(view, onPage, true);
        view.setClickable(true);

        view.setOnClickListener(v -> step(supplier, deltaMs, description));

        // Hold to repeat. A short tap goes through performClick so accessibility clicks work alike.
        Handler handler = new Handler(Looper.getMainLooper());
        boolean[] repeated = new boolean[1];
        Runnable repeat = new Runnable() {
            @Override
            public void run() {
                // The controller may hide or fade out while the button is held; no UP event comes then.
                if (!isVisible(view)) {
                    view.setPressed(false);
                    return;
                }
                repeated[0] = true;
                step(supplier, deltaMs, description);
                handler.postDelayed(this, repeatMs);
            }
        };
        boolean[] cancelled = new boolean[1];
        int slop = android.view.ViewConfiguration.get(context).getScaledTouchSlop();
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    repeated[0] = false;
                    cancelled[0] = false;
                    v.setPressed(true);
                    handler.postDelayed(repeat, REPEAT_DELAY_MS);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    // Sliding off the button stops it, like a normal button.
                    if (!cancelled[0] && (event.getX() < -slop || event.getY() < -slop
                            || event.getX() > v.getWidth() + slop || event.getY() > v.getHeight() + slop)) {
                        cancelled[0] = true;
                        handler.removeCallbacks(repeat);
                        v.setPressed(false);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    handler.removeCallbacks(repeat);
                    v.setPressed(false);
                    if (!repeated[0] && !cancelled[0] && isVisible(v)) v.performClick();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(repeat);
                    v.setPressed(false);
                    return true;
                default:
                    return true;
            }
        });
        return view;
    }

    /** Shown and not faded out with the controller. */
    private static boolean isVisible(View view) {
        if (!view.isShown()) return false;
        float alpha = 1f;
        for (View current = view; current != null; ) {
            alpha *= current.getAlpha();
            current = current.getParent() instanceof View ? (View) current.getParent() : null;
        }
        return alpha > 0.5f;
    }

    private static void step(PlayerSupplier supplier, double deltaMs, String description) {
        try {
            PlayerAccess player = supplier.get();
            if (player == null) return;
            long position = player.patch_getPositionMs();
            long duration = player.patch_getDurationMs();
            // Nothing loaded yet (episode change, loading): do not seek.
            if (duration <= 0 || position < 0) return;
            double target = Math.min(Math.max(0, position + deltaMs), duration - 1);
            player.patch_seekToMs(target);
            Utils.logDebug("Seek button " + description + ": " + position + " -> " + (long) target + " ms");
        } catch (Throwable ex) {
            Utils.logException("Seek button failure", ex);
        }
    }
}
