// extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordGifGridPause.java
// Java / Android API 26+ / Grid-aware GIF picker pauser (adapted from Axandel GPL-3.0 + live toggle & 356.11 reflection)

package app.zaxor.extension.discord;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class DiscordGifGridPause {

    private static final int MAX_LEVELS = 5;
    private static final int MAX_VISITS = 400;
    private static final long RECHECK_DELAY_MS = 300L;
    private static final String[] DISCORD_HOSTS = {"discordapp.com/", "discordapp.net/", "discord.com/"};
    private static final String[] DISCORD_MEDIA_PATHS = {"/attachments/", "/external/", "/ephemeral-attachments/"};

    private static final Map<View, Tile> TILES = java.util.Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Class<?>, Method> PLAYBACK_GETTERS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<Class<?>, Method[]> PAUSE_ACCESSORS = new java.util.concurrent.ConcurrentHashMap<>();

    private DiscordGifGridPause() {
    }

    public static void onSetSource(View view, Object sources) {
        if (view == null) return;
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.PAUSE_GIF_PICKER)) {
            Tile old = TILES.remove(view);
            if (old != null) old.release();
            return;
        }
        try {
            String uri = firstUri(sources);
            Tile tile = TILES.get(view);
            if (!isCandidate(uri)) {
                if (tile != null) {
                    tile.release();
                    TILES.remove(view);
                }
                return;
            }
            if (tile == null) {
                tile = new Tile(view);
                TILES.put(view, tile);
            }
            tile.uri = uri;
        } catch (Throwable ignored) {
        }
    }

    public static void onTransactionDeferred(Object manager, View view) {
        if (view == null) return;
        final WeakReference<Object> mgrRef = new WeakReference<>(manager);
        final WeakReference<View> viewRef = new WeakReference<>(view);
        view.post(() -> {
            View v = viewRef.get();
            if (v != null) onTransaction(mgrRef.get(), v);
        });
    }

    public static void onTransaction(Object manager, View view) {
        if (view == null) return;
        if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.PAUSE_GIF_PICKER)) {
            Tile old = TILES.remove(view);
            if (old != null) old.release();
            return;
        }
        try {
            Tile tile = TILES.get(view);
            if (tile == null) return;
            if (tile.playback == null) tile.playback = playbackOf(manager, view);
            if (tile.playback == null) return;
            tile.syncWithApp();
            tile.evaluate();
        } catch (Throwable ignored) {
        }
    }

    private static final class Tile implements View.OnLayoutChangeListener,
            View.OnAttachStateChangeListener, Runnable {
        private final WeakReference<View> view;
        Object playback;
        String uri;
        private boolean frozen;
        private boolean appPaused;
        private boolean recheckPosted;

        Tile(View view) {
            this.view = new WeakReference<>(view);
            view.addOnLayoutChangeListener(this);
            view.addOnAttachStateChangeListener(this);
        }

        void syncWithApp() {
            if (frozen && !getPaused(playback)) {
                frozen = false;
                appPaused = false;
            }
        }

        void evaluate() {
            View v = view.get();
            if (v == null || playback == null) return;
            if (!DiscordSettings.isFeatureActive(DiscordPatchFeature.PAUSE_GIF_PICKER)) {
                release();
                TILES.remove(v);
                return;
            }
            boolean freeze;
            if (v.isAttachedToWindow() && v.getWidth() > 0) {
                freeze = isInGrid(v);
                if (!freeze) scheduleRecheck(v);
            } else {
                freeze = true;
            }
            if (freeze && !frozen) {
                appPaused = getPaused(playback);
                if (!appPaused) setPaused(playback, true);
                frozen = true;
                DiscordLogger.recordHit("gif_picker_paused");
            } else if (!freeze && frozen) {
                frozen = false;
                if (!appPaused) setPaused(playback, false);
            }
        }

        void release() {
            View v = view.get();
            if (v != null) {
                v.removeOnLayoutChangeListener(this);
                v.removeOnAttachStateChangeListener(this);
                v.removeCallbacks(this);
            }
            if (frozen && playback != null && !appPaused) setPaused(playback, false);
            frozen = false;
        }

        private void scheduleRecheck(View v) {
            if (recheckPosted) return;
            recheckPosted = true;
            v.postDelayed(this, RECHECK_DELAY_MS);
        }

        @Override
        public void run() {
            recheckPosted = false;
            try {
                View v = view.get();
                if (v != null && v.isAttachedToWindow() && isInGrid(v)) evaluate();
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
            try {
                evaluate();
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            try {
                evaluate();
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            v.removeCallbacks(this);
            recheckPosted = false;
        }
    }

    private static boolean isInGrid(View view) {
        ViewParent parent = view.getParent();
        for (int level = 1; level <= MAX_LEVELS && parent instanceof ViewGroup; level++) {
            if (hasOtherTile((ViewGroup) parent, view)) return true;
            parent = parent.getParent();
        }
        return false;
    }

    private static boolean hasOtherTile(ViewGroup root, View self) {
        ArrayDeque<View> queue = new ArrayDeque<>();
        queue.add(root);
        int visits = 0;
        while (!queue.isEmpty() && visits++ < MAX_VISITS) {
            View v = queue.poll();
            if (v != self && v.getVisibility() == View.VISIBLE && TILES.containsKey(v)) return true;
            if (v instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) v;
                for (int i = 0, n = group.getChildCount(); i < n; i++) {
                    View child = group.getChildAt(i);
                    if (child != null && child != self) queue.add(child);
                }
            }
        }
        return false;
    }

    static boolean isCandidate(String uri) {
        if (uri == null) return false;
        String lower = uri.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
        boolean animExt = lower.contains(".gif") || lower.contains(".webp")
                || lower.contains("format=gif") || lower.contains("format=webp")
                || lower.contains("tenor.com") || lower.contains("giphy.com") || lower.contains("klipy.com");
        if (!animExt) return false;
        for (String host : DISCORD_HOSTS) {
            if (lower.contains(host)) {
                for (String path : DISCORD_MEDIA_PATHS) {
                    if (lower.contains(path)) return true;
                }
                return false;
            }
        }
        return true;
    }

    private static String firstUri(Object sources) {
        if (sources == null) return null;
        try {
            Method sizeM = sources.getClass().getMethod("size");
            Object sz = sizeM.invoke(sources);
            if (!(sz instanceof Integer) || (Integer) sz <= 0) return null;
            Method getMap = sources.getClass().getMethod("getMap", int.class);
            Object map = getMap.invoke(sources, 0);
            if (map == null) return null;
            Method getStr = map.getClass().getMethod("getString", String.class);
            Object uri = getStr.invoke(map, "uri");
            return uri instanceof String ? (String) uri : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object playbackOf(Object manager, View view) {
        if (manager == null || view == null) return null;
        Class<?> cls = manager.getClass();
        Method getter = PLAYBACK_GETTERS.get(cls);
        if (getter == null) {
            for (Method m : cls.getDeclaredMethods()) {
                if ("getPlayback".equals(m.getName()) && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0].isInstance(view)) {
                    m.setAccessible(true);
                    getter = m;
                    PLAYBACK_GETTERS.put(cls, m);
                    break;
                }
            }
        }
        if (getter == null) return null;
        try {
            return getter.invoke(manager, view);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method[] accessorsOf(Object playback) {
        Class<?> cls = playback.getClass();
        Method[] pair = PAUSE_ACCESSORS.get(cls);
        if (pair != null) return pair;
        Method getter = null;
        Method setter = null;
        for (Method m : cls.getMethods()) {
            if ("getPaused".equals(m.getName()) && m.getParameterTypes().length == 0) getter = m;
            else if ("setPaused".equals(m.getName()) && m.getParameterTypes().length == 1
                    && m.getParameterTypes()[0] == boolean.class) setter = m;
        }
        pair = new Method[]{getter, setter};
        PAUSE_ACCESSORS.put(cls, pair);
        return pair;
    }

    private static boolean getPaused(Object playback) {
        try {
            Method g = accessorsOf(playback)[0];
            Object r = g != null ? g.invoke(playback) : null;
            return Boolean.TRUE.equals(r);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void setPaused(Object playback, boolean paused) {
        try {
            Method s = accessorsOf(playback)[1];
            if (s != null) s.invoke(playback, paused);
        } catch (Throwable ignored) {
        }
    }
}
