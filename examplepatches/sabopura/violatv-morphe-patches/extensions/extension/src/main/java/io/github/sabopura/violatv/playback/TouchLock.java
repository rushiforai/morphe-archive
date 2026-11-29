package io.github.sabopura.violatv.playback;

import android.annotation.TargetApi;
import android.app.Activity;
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
 *  - Mute: mutes the IVS player itself. Twitch's own mute and its volume per channel only set the volume, so
 *    neither undoes it; it ends when that player loads something else (a raid, another channel).
 *  - Lock the screen: a clear layer over the whole screen takes every touch and the back key, so a pocket or
 *    a child can't change anything while the video plays; holding its lock button unlocks, and it goes when
 *    the player leaves.
 */
final class TouchLock {
    private static final int FEATURE = Features.PLAYBACK_MUTE_LOCK;
    static final long HOLD_MILLIS = 800;
    /** Android 13 (API 33) and later take the back gesture past views; tests set this. */
    static int sdk = Build.VERSION.SDK_INT;
    private static WeakReference<Object> mutedMedia = new WeakReference<>(null);
    private static WeakReference<View> layer = new WeakReference<>(null);

    private TouchLock() {
    }

    static boolean muted() {
        Object media = OnScreen.media(OnScreen.presenter());
        return media != null && PlayerEvents.mutedOf(media);
    }

    static String muteLabel() {
        return muted() ? Notice.text("Unmute", "消音をやめる") : Notice.text("Mute", "消音する");
    }

    static void toggleMute() {
        Object media = OnScreen.media(OnScreen.presenter());
        if (media == null) return;
        boolean mute = !PlayerEvents.mutedOf(media);
        PlayerEvents.setMuted(media, mute);
        mutedMedia = new WeakReference<>(mute ? media : null);
    }

    /** A native player is about to load: the player ViolaTV muted plays something else, so it plays with sound. */
    static void loading(Object player) {
        try {
            Object muted = mutedMedia.get();
            if (muted == null) return;
            Object media = PlayerEvents.mediaOf(player);
            if (media != muted) return;
            PlayerEvents.setMuted(media, false);
            mutedMedia = new WeakReference<>(null);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    static boolean locked() {
        View shown = layer.get();
        return shown != null && shown.isAttachedToWindow();
    }

    /** The row's tap: lays the layer over the screen the player is on. */
    static void lock() {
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
        back.setColor(0x99000000);
        back.setCornerRadius(20 * density);
        unlock.setBackground(back);
        unlock.setAlpha(0.6f);
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        place.bottomMargin = Math.round(48 * density);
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
                    view.setAlpha(0.6f);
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
