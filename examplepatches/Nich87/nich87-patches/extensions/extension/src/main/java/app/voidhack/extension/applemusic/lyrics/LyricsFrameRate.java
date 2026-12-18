package app.voidhack.extension.applemusic.lyrics;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Build;
import android.util.ArrayMap;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** One draw decision per player window, even while the landscape preview and full lyrics overlap. */
public final class LyricsFrameRate implements View.OnAttachStateChangeListener,
        ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnWindowFocusChangeListener {
    private static final String KEY = "frame_rate_limit";
    private static final WeakHashMap<Window, WeakReference<LyricsFrameRate>> windows = new WeakHashMap<>();

    public interface Host {
        int lyricsFrameRateLimit(int selected);
    }

    private final Window window;
    private final ArrayMap<Host, ViewGroup> views = new ArrayMap<>();
    private final Rect visibleBounds = new Rect();
    private final LyricsFrameRatePolicy policy = new LyricsFrameRatePolicy();
    private ViewTreeObserver observer;
    private int limit;
    private int activeLimit;
    private float previousRate;
    private float requestedRate;

    private LyricsFrameRate(Window window) {
        this.window = window;
        limit = getLimit(window.getContext());
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("voidhack_lyrics", Context.MODE_PRIVATE);
    }

    public static int getLimit(Context context) {
        return LyricsFrameRatePolicy.limit(prefs(context).getInt(KEY, 0));
    }

    public static void setLimit(Context context, int fps) {
        int limit = LyricsFrameRatePolicy.limit(fps);
        prefs(context).edit().putInt(KEY, limit).apply();
        for (WeakReference<LyricsFrameRate> ref : windows.values()) {
            LyricsFrameRate session = ref.get();
            if (session == null || session.limit == limit) continue;
            session.release();
            session.limit = limit;
            session.updateObserver(null);
        }
    }

    public static void start(Host host, Activity activity, ViewGroup lyrics) {
        if (activity == null || lyrics == null) return;
        Window window = activity.getWindow();
        WeakReference<LyricsFrameRate> ref = windows.get(window);
        LyricsFrameRate session = ref == null ? null : ref.get();
        if (session == null) {
            session = new LyricsFrameRate(window);
            windows.put(window, new WeakReference<>(session));
        }
        session.views.put(host, lyrics);
        lyrics.addOnAttachStateChangeListener(session);
        session.updateObserver(null);
    }

    public static void stop(Host host) {
        for (WeakReference<LyricsFrameRate> ref : windows.values()) {
            LyricsFrameRate session = ref.get();
            if (session == null) continue;
            ViewGroup lyrics = session.views.remove(host);
            if (lyrics == null) continue;
            lyrics.removeOnAttachStateChangeListener(session);
            session.updateObserver(null);
            if (session.views.isEmpty()) windows.remove(session.window);
            return;
        }
    }

    @Override public void onViewAttachedToWindow(View view) {
        updateObserver(null);
    }

    @Override public void onViewDetachedFromWindow(View view) {
        // Android still reports the detaching view as attached during this callback.
        updateObserver(view);
    }

    private void updateObserver(View detaching) {
        if (limit != 0) {
            for (int i = 0; i < views.size(); i++) {
                ViewGroup lyrics = views.valueAt(i);
                if (lyrics == detaching || !lyrics.isAttachedToWindow()) continue;
                ViewTreeObserver tree = lyrics.getViewTreeObserver();
                if (observer != tree) {
                    unobserve();
                    observer = tree;
                    tree.addOnWindowFocusChangeListener(this);
                    tree.addOnPreDrawListener(this);
                }
                lyrics.invalidate();
                return;
            }
        }
        unobserve();
    }

    private void unobserve() {
        if (observer != null && observer.isAlive()) {
            observer.removeOnPreDrawListener(this);
            observer.removeOnWindowFocusChangeListener(this);
        }
        observer = null;
        release();
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        if (focused) updateObserver(null);
        else release();
    }

    private int visibleLimit() {
        int fps = 0;
        for (int i = 0; i < views.size(); i++) {
            ViewGroup lyrics = views.valueAt(i);
            if (!lyrics.hasWindowFocus() || lyrics.getWindowVisibility() != View.VISIBLE
                    || lyrics.getChildCount() == 0) continue;
            int target = views.keyAt(i).lyricsFrameRateLimit(limit);
            if (target > fps && isVisible(lyrics)) fps = target;
        }
        return fps;
    }

    private boolean isVisible(View lyrics) {
        // Player transitions can keep an offscreen or fully faded pane attached.
        for (View view = lyrics; view != null; view = view.getParent() instanceof View parent ? parent : null) {
            if (view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0f) return false;
        }
        return lyrics.getGlobalVisibleRect(visibleBounds);
    }

    @Override public boolean onPreDraw() {
        int fps = limit == 0 ? 0 : visibleLimit();
        if (fps != activeLimit) {
            release();
            activeLimit = fps;
            if (fps != 0) requestRate();
        }
        // Deferring a draw leaves audio, native timing, and animator progress untouched.
        // Android reschedules the traversal, so the last frame is never discarded.
        return fps == 0 || policy.allowDraw(AnimationUtils.currentAnimationTimeMillis(), fps);
    }

    private void requestRate() {
        WindowManager.LayoutParams attrs = window.getAttributes();
        if (attrs.preferredDisplayModeId != 0) return;
        Display display = window.getDecorView().getDisplay();
        if (display == null) return;
        float rate = LyricsFrameRatePolicy.preferredRate(activeLimit, display.getSupportedRefreshRates(),
                Build.VERSION.SDK_INT >= 34);
        if (rate == 0f || (attrs.preferredRefreshRate > 0f && attrs.preferredRefreshRate <= rate)) return;
        previousRate = attrs.preferredRefreshRate;
        requestedRate = rate;
        attrs.preferredRefreshRate = rate;
        window.setAttributes(attrs);
    }

    private void release() {
        if (activeLimit == 0) return;
        activeLimit = 0;
        policy.reset();
        WindowManager.LayoutParams attrs = window.getAttributes();
        if (requestedRate != 0f && attrs.preferredRefreshRate == requestedRate) {
            attrs.preferredRefreshRate = previousRate;
            window.setAttributes(attrs);
        }
        requestedRate = 0f;
    }
}
