package io.github.sabopura.violatv.playback;

import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D21. While the switch is on, the player's settings get two rows:
 *  - Mute: presses Twitch's own mute button of the player on screen (shown or not), so Twitch's icon, its
 *    spoken label and its sound always agree with the row, which reads its state from that button.
 *  - Lock the screen: a clear layer over the whole screen takes every touch and the back key, so a pocket or
 *    a child can't change anything while the video plays; holding its lock button unlocks, and it goes when
 *    the player leaves.
 */
final class TouchLock {
    private static final int FEATURE = Features.PLAYBACK_MUTE_LOCK;
    static final long HOLD_MILLIS = 800;
    /** Android 13 (API 33) and later take the back gesture past views; tests set this. */
    static int sdk = Build.VERSION.SDK_INT;
    private static WeakReference<View> layer = new WeakReference<>(null);

    private TouchLock() {
    }

    /**
     * Twitch's mute for the player on screen, read from its button: true muted, false with sound, null when it
     * can't be told (no button, or a label that is neither of Twitch's two).
     */
    static Boolean muted() {
        View button = muteButton();
        return button == null ? null : muted(button);
    }

    /**
     * Twitch's button tells its state by its spoken label: "Mute" while muted, "Unmute" while not (Twitch's
     * naming). Any other label, or none yet, is not taken for either.
     */
    static Boolean muted(View button) {
        CharSequence label = button.getContentDescription();
        if (label == null) return null;
        Context context = button.getContext();
        String said = label.toString();
        if (said.equals(text(context, "mute_button_text"))) return Boolean.TRUE;
        if (said.equals(text(context, "unmute_button_text"))) return Boolean.FALSE;
        return null;
    }

    /** Twitch's string [name], or null for a name the app doesn't have. */
    private static String text(Context context, String name) {
        int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
        return id == 0 ? null : context.getString(id);
    }

    /** The Mute row's text: what a tap does, or both when Twitch's button can't tell its state. */
    static String muteLabel() {
        try {
            Boolean muted = muted();
            if (muted != null) return muted ? Notice.text("Unmute", "消音をやめる") : Notice.text("Mute", "消音する");
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return Notice.text("Mute or unmute", "消音を切り替える");
    }

    /** Whether the Mute row shows: the feature is working and the player on screen has Twitch's button. */
    static boolean muteShown() {
        try {
            return on() && muteButton() != null;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /**
     * Twitch's mute button of the player on screen, or null when the player has none. Only the stream screen's
     * video container (its video and its controls) is looked in, nearest the video first: the home feed's
     * preview keeps a mute button of its own in the screen under it, which must never be pressed.
     */
    static View muteButton() {
        return Tools.control("mute_button");
    }

    /**
     * The row's tap: presses Twitch's mute button, which works while the controls are hidden too. Twitch's
     * controls built again (a turn of the phone) forget the mute their button still shows, and their first
     * press then repeats it: a press that left a known state as it was is pressed again. A state that can't be
     * told before or after is pressed once only, so a label ViolaTV doesn't know can't undo each tap.
     */
    static void toggleMute() {
        try {
            if (!on()) return;
            View button = muteButton();
            if (button == null) return;
            Boolean before = muted(button);
            button.performClick();
            if (before != null && before.equals(muted(button))) button.performClick();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean locked() {
        View shown = layer.get();
        return shown != null && shown.isAttachedToWindow();
    }

    /** The row's tap: lays the layer over the screen the player is on. A lock that fails turns this feature off alone. */
    static void lock() {
        try {
            layOver();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private static void layOver() {
        View player = OnScreen.view();
        Activity activity = player == null ? null : Landscape.activityOf(player.getContext());
        if (activity == null || locked()) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        FrameLayout cover = new FrameLayout(activity);
        cover.setClickable(true);
        cover.setFocusable(true);
        cover.setFocusableInTouchMode(true);
        cover.setOnTouchListener((view, event) -> true);
        cover.setOnKeyListener((view, key, event) -> key == KeyEvent.KEYCODE_BACK);
        float density = activity.getResources().getDisplayMetrics().density;
        TextView unlock = new TextView(activity);
        unlock.setText(Notice.text("Locked. Hold to unlock", "ロック中。長押しで解除"));
        unlock.setTextColor(Color.WHITE);
        unlock.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        int pad = Math.round(14 * density);
        unlock.setPadding(pad, Math.round(10 * density), pad, Math.round(10 * density));
        GradientDrawable back = new GradientDrawable();
        back.setColor(0xD9121118);
        back.setStroke(Math.max(1, Math.round(density)), 0x40FFFFFF);
        back.setCornerRadius(20 * density);
        unlock.setBackground(back);
        unlock.setAlpha(0.88f);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        place.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        place.topMargin = topMargin(activity, density);
        Runnable[] release = new Runnable[1];
        unlock.setOnTouchListener(new View.OnTouchListener() {
            private final Runnable held = () -> release[0].run();

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    view.setAlpha(1f);
                    view.postDelayed(held, HOLD_MILLIS);
                } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                        || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                    view.setAlpha(0.88f);
                    view.removeCallbacks(held);
                }
                return true;
            }
        });
        cover.addView(unlock, place);
        Object backCallback = sdk >= 33 ? catchBack(activity) : null;
        View.OnAttachStateChangeListener playerGone = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View view) {
            }

            @Override
            public void onViewDetachedFromWindow(View view) {
                release[0].run();
            }
        };
        release[0] = () -> {
            try {
                player.removeOnAttachStateChangeListener(playerGone);
                decor.removeView(cover);
                if (backCallback != null) dropBack(activity, backCallback);
                layer = new WeakReference<>(null);
            } catch (Throwable error) {
                Guard.failed(FEATURE, error);
            }
        };
        player.addOnAttachStateChangeListener(playerGone);
        decor.addView(cover, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        cover.requestFocus();
        layer = new WeakReference<>(cover);
        Notice.show(activity, "Screen locked", "画面をロックしました");
    }

    /** Top margin for the unlock pill so it clears the status bar and avoids bottom chat/banner overlaps (QA 1.1.0, Q20-3). */
    static int topMargin(Activity activity, float density) {
        Resources resources = activity.getResources();
        int id = resources.getIdentifier("status_bar_height", "dimen", "android");
        int bar = id == 0 ? 0 : resources.getDimensionPixelSize(id);
        return Math.max(bar, Math.round(28 * density)) + Math.round(12 * density);
    }

    /** On Android 13 and later the back gesture skips views: a callback above Twitch's takes it while locked. */
    @TargetApi(33)
    static Object catchBack(Activity activity) {
        OnBackInvokedCallback swallow = () -> {
        };
        activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, swallow);
        return swallow;
    }

    @TargetApi(33)
    static void dropBack(Activity activity, Object callback) {
        activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((OnBackInvokedCallback) callback);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }
}
