package app.voidhack.extension.applemusic.lyrics;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class LyricsBlur {
    private static final String PREFS_NAME = "voidhack_lyrics_blur";
    private static final String ENABLED = "enabled";
    private static final int SCROLL_IDLE = 0;
    private static final int SCROLL_DRAGGING = 1;
    private static final int NO_ANCHOR = LyricsBlurPolicy.NO_ANCHOR;
    private static final float[] RADII_DP = {2.5f, 4f, 6f};

    private static Boolean maskEnabled;
    private static final Map<Adapter, WeakReference<BlurSession>> sessions = new WeakHashMap<>();

    public interface Adapter {
        int lyricsBlurLineIndex(View row);
        int lyricsBlurFirstAnchor();
        int lyricsBlurAnchor();
        boolean lyricsBlurIsBrowsing();
    }

    private LyricsBlur() {}

    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    public static boolean isEnabled(Context context) {
        boolean enabled = prefs(context).getBoolean(ENABLED, true);
        maskEnabled = enabled;
        return enabled;
    }

    static boolean useHighlightMask(Context context) {
        return isSupported() && (maskEnabled != null ? maskEnabled : isEnabled(context));
    }

    public static void setEnabled(Context context, boolean enabled) {
        maskEnabled = enabled;
        prefs(context).edit().putBoolean(ENABLED, enabled).apply();
        for (WeakReference<BlurSession> reference : sessions.values()) {
            BlurSession session = reference.get();
            if (session != null) session.setEnabled(enabled);
        }
    }

    public static void attach(Adapter adapter, ViewGroup recycler) {
        if (!isSupported()) return;
        detach(adapter);
        BlurSession session = new BlurSession(adapter, recycler);
        sessions.put(adapter, new WeakReference<>(session));
        recycler.addOnAttachStateChangeListener(session);
        session.requestRefresh();
    }

    public static void detach(Adapter adapter) {
        WeakReference<BlurSession> reference = sessions.remove(adapter);
        BlurSession session = reference == null ? null : reference.get();
        if (session != null) session.dispose();
    }

    public static void resetSong(Adapter adapter) {
        BlurSession session = session(adapter);
        if (session != null) {
            session.clearRows();
            session.requestRefresh();
        }
    }

    public static void onRowsChanged(Adapter adapter) {
        BlurSession session = session(adapter);
        if (session != null) session.scheduleRefresh(true);
    }

    public static void onLinesUpdated(Adapter adapter) {
        BlurSession session = session(adapter);
        if (session != null) session.scheduleRefresh(false);
    }

    public static void onBrowsingChanged(Adapter adapter, boolean browsing) {
        BlurSession session = session(adapter);
        if (session != null && adapter.lyricsBlurIsBrowsing() != browsing) session.requestRefresh();
    }

    public static void recycle(Adapter adapter, View row) {
        BlurSession session = session(adapter);
        if (session != null) session.clearRow(row);
    }

    public static void onScrollState(ViewGroup recycler, int state) {
        for (WeakReference<BlurSession> reference : sessions.values()) {
            BlurSession session = reference.get();
            if (session != null && session.recycler == recycler) {
                session.onScrollState(state);
                return;
            }
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static BlurSession session(Adapter adapter) {
        WeakReference<BlurSession> reference = sessions.get(adapter);
        return reference == null ? null : reference.get();
    }

    private static final class BlurSession
            implements View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener {
        private final Adapter adapter;
        private final ViewGroup recycler;
        private final Map<View, Integer> blurredRows = new IdentityHashMap<>();
        private final RenderEffect[] effects = new RenderEffect[RADII_DP.length];
        private ViewTreeObserver pendingObserver;
        private boolean enabled;
        private boolean manualScroll;
        private boolean rowsChanged;
        private int lastFirstAnchor = NO_ANCHOR;
        private int lastAnchor = NO_ANCHOR;

        BlurSession(Adapter adapter, ViewGroup recycler) {
            this.adapter = adapter;
            this.recycler = recycler;
            enabled = isEnabled(recycler.getContext());
        }

        void setEnabled(boolean value) {
            enabled = value;
            if (enabled) {
                requestRefresh();
            } else {
                cancelRefresh();
                clearRows();
            }
        }

        void onScrollState(int state) {
            if (state == SCROLL_DRAGGING) {
                manualScroll = true;
                cancelRefresh();
                clearRows();
            } else if (state == SCROLL_IDLE) {
                manualScroll = false;
                requestRefresh();
            }
        }

        void requestRefresh() {
            scheduleRefresh(true);
            if (pendingObserver != null) recycler.invalidate();
        }

        void scheduleRefresh(boolean rowsNeedRefresh) {
            if (!enabled || manualScroll || !recycler.isAttachedToWindow()
                    || !recycler.isHardwareAccelerated()) return;
            rowsChanged |= rowsNeedRefresh;
            if (pendingObserver != null) return;
            // Native playback and layout already drive drawing. Read the final state on that frame.
            pendingObserver = recycler.getViewTreeObserver();
            pendingObserver.addOnPreDrawListener(this);
        }

        @Override
        public boolean onPreDraw() {
            boolean refreshRows = rowsChanged;
            cancelRefresh();
            if (!enabled || manualScroll || adapter.lyricsBlurIsBrowsing()) {
                clearRows();
                return true;
            }
            int firstAnchor = adapter.lyricsBlurFirstAnchor();
            int anchor = adapter.lyricsBlurAnchor();
            if (firstAnchor == NO_ANCHOR || anchor == NO_ANCHOR) {
                clearRows();
                return true;
            }
            if (!refreshRows && firstAnchor == lastFirstAnchor && anchor == lastAnchor) return true;
            lastFirstAnchor = firstAnchor;
            lastAnchor = anchor;

            var rows = blurredRows.keySet().iterator();
            while (rows.hasNext()) {
                View row = rows.next();
                if (row.getParent() != recycler) {
                    row.setRenderEffect(null);
                    rows.remove();
                }
            }
            for (int i = 0; i < recycler.getChildCount(); i++) {
                View row = recycler.getChildAt(i);
                int index = adapter.lyricsBlurLineIndex(row);
                int level = LyricsBlurPolicy.blurLevel(index, firstAnchor, anchor, effects.length);
                if (level == 0) {
                    clearRow(row);
                } else {
                    Integer previous = blurredRows.get(row);
                    if (previous == null || previous != level) {
                        row.setRenderEffect(effect(level - 1));
                        blurredRows.put(row, level);
                    }
                }
            }
            return true;
        }

        private RenderEffect effect(int index) {
            if (effects[index] == null) {
                float radius = RADII_DP[index] * recycler.getResources().getDisplayMetrics().density;
                effects[index] = RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.DECAL);
            }
            return effects[index];
        }

        void clearRow(View row) {
            if (blurredRows.remove(row) != null) row.setRenderEffect(null);
        }

        void clearRows() {
            lastFirstAnchor = NO_ANCHOR;
            lastAnchor = NO_ANCHOR;
            if (blurredRows.isEmpty()) return;
            for (View row : blurredRows.keySet()) row.setRenderEffect(null);
            blurredRows.clear();
        }

        private void cancelRefresh() {
            rowsChanged = false;
            if (pendingObserver == null) return;
            if (pendingObserver.isAlive()) pendingObserver.removeOnPreDrawListener(this);
            pendingObserver = null;
        }

        void dispose() {
            recycler.removeOnAttachStateChangeListener(this);
            onViewDetachedFromWindow(recycler);
        }

        @Override
        public void onViewAttachedToWindow(View view) {
            requestRefresh();
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            cancelRefresh();
            clearRows();
            manualScroll = false;
        }
    }
}
