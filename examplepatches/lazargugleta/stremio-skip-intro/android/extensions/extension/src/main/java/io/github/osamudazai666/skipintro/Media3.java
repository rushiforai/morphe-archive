package io.github.osamudazai666.skipintro;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

/** Stremio 2.3.2. Bind our own button to the built-in Media3 view for its lifetime. */
public final class Media3 {
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static WeakReference<FrameLayout> active = new WeakReference<>(null);
    private static WeakReference<Overlay.Button> button = new WeakReference<>(null);
    private static PlayerInfo info;
    private static SegmentActions actions = new SegmentActions();
    private static final long UNDO = -2;

    private static final Runnable tick = () -> {
        FrameLayout view = active.get();
        if (view == null || !view.isAttachedToWindow() || info == null || info.streamUrl == null) return;
        if (!view.isShown()) {
            inactive();
            hide();
        } else if (!update(view, -1)) hide();
        main.postDelayed(Media3.tick, 350);
    };
    private static final View.OnAttachStateChangeListener lifecycle = new View.OnAttachStateChangeListener() {
        public void onViewAttachedToWindow(View view) {
            schedule();
        }

        public void onViewDetachedFromWindow(View view) {
            main.removeCallbacks(tick);
            inactive();
            hide();
        }
    };

    private Media3() {}

    public static void onPlayer(Object state) {
        main.post(() -> {
            PlayerInfo next = PlayerInfo.read(state);
            if (next != null && info != null && next.key().equals(info.key())) return;
            AudioScan.playing(null, true);
            hide();
            info = next;
            actions = new SegmentActions();
            schedule();
        });
    }

    public static void clear() {
        onPlayer(null);
    }

    public static void attach(FrameLayout view, Object player) {
        // setPlayer has not finished yet. Read the current player after it returns.
        main.post(() -> {
            FrameLayout old = active.get();
            if (player == null && old != view) return;
            if (old != null) old.removeOnAttachStateChangeListener(lifecycle);
            if (old != view || player == null) inactive();
            hide();
            active = new WeakReference<>(player == null ? null : view);
            if (player != null) view.addOnAttachStateChangeListener(lifecycle);
            schedule();
        });
    }

    private static void schedule() {
        main.removeCallbacks(tick);
        FrameLayout view = active.get();
        if (view != null && info != null && !SegmentActions.allOff()) main.post(tick);
    }

    /** Recheck the item, ad state and time on the actual tap before issuing a seek. */
    private static boolean update(FrameLayout view, long tapped) {
        try {
            Object player = Models.call(view, "getPlayer");
            if (player == null || info == null || info.streamUrl == null) return inactive();
            Class<?> api = Class.forName("androidx.media3.common.Player");
            if (api.getMethod("getApplicationLooper").invoke(player) != Looper.getMainLooper()
                || (boolean) api.getMethod("isPlayingAd").invoke(player)) return inactive();
            Object item = api.getMethod("getCurrentMediaItem").invoke(player);
            if (item == null) return inactive();
            Object config = item.getClass().getField("localConfiguration").get(item);
            if (config == null || !info.streamUrl.equals(String.valueOf(config.getClass().getField("uri").get(config))))
                return inactive();
            int state = (int) api.getMethod("getPlaybackState").invoke(player);
            if (state != 3) return state == 2 ? false : inactive(); // Keep one job while buffering.
            long duration = (long) api.getMethod("getDuration").invoke(player);
            if (duration <= 0) return inactive();
            info.durationMs = duration;
            AudioScan.playing(info.key(), true);
            Lookup.request(info);
            Lookup.Times times = Lookup.get(info.key());
            if (times == null) {
                actions.clearUndo();
                return false;
            }
            long position = (long) api.getMethod("getCurrentPosition").invoke(player);
            int type = times.typeAt(position, duration);
            long now = SystemClock.elapsedRealtime();
            long restore = actions.undoAt(position, now);
            // A preview can start exactly where the matched credits end. Give Undo priority.
            if ((type < 0 || type == SegmentActions.PREVIEW && times.matchedCredits)
                && restore >= 0 && Math.abs(times.durationMs - duration) <= Lookup.SAME_DURATION_MS) {
                if (tapped == UNDO) {
                    actions.clearUndo();
                    api.getMethod("seekTo", long.class).invoke(player, restore);
                    return false;
                }
                if (tapped == -1) {
                    show(view, "Undo skip", UNDO);
                    return true;
                }
            }
            actions.clearUndo();
            if (tapped == UNDO) return false;
            if (type < 0 || !SegmentActions.enabled(type)) return false;
            long target = times.target(type);
            if (tapped >= 0 && target != tapped) return false;
            if (tapped >= 0 || actions.automatic(type, times, duration) && !AudioScan.checkingPause(times, type, target)
                && (boolean) api.getMethod("isPlaying").invoke(player)) {
                api.getMethod("seekTo", long.class).invoke(player, target);
                actions.skipped(type, position, target, duration, now);
                return false;
            }
            show(view, SegmentActions.label(type), target);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return inactive();
        }
    }

    private static boolean inactive() {
        actions.clearUndo();
        AudioScan.playing(null, true);
        return false;
    }

    private static void show(FrameLayout view, String label, long target) {
        Overlay.Button existing = button.get();
        if (existing != null && label.equals(existing.getContentDescription())
            && Long.valueOf(target).equals(existing.getTag())) return;
        hide();
        Overlay.Button b = new Overlay.Button(view.getContext());
        b.configure(label, false);
        b.setTag(target);
        b.setOnClickListener(v -> {
            if (view == active.get() && v == button.get()) {
                update(view, target);
                hide();
            }
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        lp.setMarginEnd(Overlay.dp(view.getContext(), 28));
        lp.bottomMargin = Overlay.dp(view.getContext(), 96);
        view.addView(b, lp);
        button = new WeakReference<>(b);
        Overlay.enter(b);
    }

    private static void hide() {
        Overlay.Button b = button.get();
        if (b != null && b.getParent() instanceof FrameLayout) ((FrameLayout) b.getParent()).removeView(b);
        button.clear();
    }
}
