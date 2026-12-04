package app.axandel.extension.discord;

import android.util.Log;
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

/**
 * "Pause GIFs in the GIF picker" for Discord.
 *
 * Discord draws the GIF picker tiles with its own image view (FastImage, a React Native view
 * backed by Fresco). The JavaScript side never passes any playback property for the tiles, so
 * every tile starts playing as soon as it loads. The native view already knows how to pause:
 * {@code FastImagePlayback.setPaused(true)} stops the animation and keeps the frame on screen.
 *
 * This class pauses every FastImage that sits in a grid of other FastImages (GIF results,
 * categories, favorites), and leaves a GIF that is on its own alone, such as the big preview
 * that opens on a long press. Discord's own assets (emoji, stickers, avatars, badges...) are
 * never touched: Discord has its own animation settings for them.
 *
 * Every method runs on the UI thread, like every React Native view update, and never throws.
 */
@SuppressWarnings("unused")
public final class GifGridPause {
    private static final String TAG = "GifGridPause";

    /** How far up the view tree to look for the other tiles of a grid. */
    private static final int MAX_LEVELS = 5;
    /** Upper bound on the views visited per ancestor, so huge screens stay cheap. */
    private static final int MAX_VISITS = 400;
    /** Delay before checking again a GIF that looked alone (lists bind their rows one by one). */
    private static final long RECHECK_DELAY_MS = 300;

    /** Discord CDN paths that are Discord's own assets, never GIF picker content. */
    private static final String[] DISCORD_HOSTS = {"discordapp.com/", "discordapp.net/", "discord.com/"};
    private static final String[] DISCORD_MEDIA_PATHS = {"/attachments/", "/external/", "/ephemeral-attachments/"};

    private static final Map<View, Tile> tiles = new WeakHashMap<>();
    private static final Map<Class<?>, Method> playbackGetters = new HashMap<>();
    private static final Map<Class<?>, Method[]> pauseAccessors = new HashMap<>();
    private static boolean announced;

    private GifGridPause() {
    }

    /** Patch option, replaced at build time: keep a GIF that is on its own animated. */
    public static boolean keepSingleGifsAnimated() {
        return true;
    }

    // region Hooks.

    /** Injected at the start of FastImageViewManager.setSource(view, sources). */
    public static void onSetSource(View view, Object sources) {
        try {
            if (view == null) return;
            String uri = firstUri(sources);
            Tile tile = tiles.get(view);
            if (!isCandidate(uri)) {
                if (tile != null) {
                    tile.release();
                    tiles.remove(view);
                }
                return;
            }
            if (tile == null) {
                tile = new Tile(view);
                tiles.put(view, tile);
            }
            tile.uri = uri;
        } catch (Throwable t) {
            Log.e(TAG, "onSetSource", t);
        }
    }

    /** Injected at the start of FastImageViewManager.onAfterUpdateTransaction(view). */
    public static void onTransaction(Object manager, View view) {
        try {
            if (view == null) return;
            Tile tile = tiles.get(view);
            if (tile == null) return;
            if (tile.playback == null) tile.playback = playbackOf(manager, view);
            if (tile.playback == null) return;
            tile.syncWithApp();
            tile.evaluate();
        } catch (Throwable t) {
            Log.e(TAG, "onTransaction", t);
        }
    }

    // endregion

    /** A FastImage showing remote media that may be a GIF. */
    private static final class Tile implements View.OnLayoutChangeListener,
            View.OnAttachStateChangeListener, Runnable {
        private final WeakReference<View> view;
        Object playback;
        String uri;
        /** True while this class keeps the image paused. */
        private boolean frozen;
        /** The paused value the app had set before this class paused the image. */
        private boolean appPaused;
        private boolean recheckPosted;

        Tile(View view) {
            this.view = new WeakReference<>(view);
            view.addOnLayoutChangeListener(this);
            view.addOnAttachStateChangeListener(this);
        }

        /** The app may have changed the paused property in the transaction that just ended. */
        void syncWithApp() {
            if (frozen && !getPaused(playback)) {
                frozen = false;
                appPaused = false;
            }
        }

        void evaluate() {
            View v = view.get();
            if (v == null || playback == null) return;
            boolean freeze;
            if (!keepSingleGifsAnimated()) {
                freeze = true;
            } else if (v.isAttachedToWindow() && v.getWidth() > 0) {
                freeze = isInGrid(v);
                if (!freeze) scheduleRecheck(v);
            } else {
                freeze = true; // Until it is laid out, so a tile never starts playing.
            }
            if (freeze && !frozen) {
                appPaused = getPaused(playback);
                if (!appPaused) setPaused(playback, true);
                frozen = true;
                if (!announced) {
                    announced = true;
                    Log.i(TAG, "Pausing GIFs shown in grids");
                }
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
                if (v != null && v.isAttachedToWindow() && keepSingleGifsAnimated() && isInGrid(v)) evaluate();
            } catch (Throwable t) {
                Log.e(TAG, "recheck", t);
            }
        }

        @Override
        public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            try {
                evaluate();
            } catch (Throwable t) {
                Log.e(TAG, "layout", t);
            }
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            try {
                evaluate();
            } catch (Throwable t) {
                Log.e(TAG, "attach", t);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            v.removeCallbacks(this);
            recheckPosted = false;
        }
    }

    // region Grid detection.

    /** True when another media FastImage shares one of the view's close ancestors. */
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
            if (v != self && v.getVisibility() == View.VISIBLE && tiles.containsKey(v)) return true;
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

    // endregion

    // region Sources.

    /** Remote media that is not one of Discord's own assets. */
    static boolean isCandidate(String uri) {
        if (uri == null) return false;
        String lower = uri.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false;
        for (String host : DISCORD_HOSTS) {
            if (lower.contains(host)) {
                for (String path : DISCORD_MEDIA_PATHS) {
                    if (lower.contains(path)) return true;
                }
                return false; // emojis, stickers, avatars, icons, banners, badges...
            }
        }
        return true; // Klipy, Tenor, Giphy... directly or through any other host.
    }

    /** The first "uri" of a React Native ReadableArray of {uri: ...} maps. */
    private static String firstUri(Object sources) {
        if (sources == null) return null;
        try {
            Object size = sources.getClass().getMethod("size").invoke(sources);
            if (!(size instanceof Integer) || (Integer) size == 0) return null;
            Object map = sources.getClass().getMethod("getMap", int.class).invoke(sources, 0);
            if (map == null) return null;
            Object uri = map.getClass().getMethod("getString", String.class).invoke(map, "uri");
            return uri instanceof String ? (String) uri : null;
        } catch (Throwable t) {
            return null;
        }
    }

    // endregion

    // region Reflection on Discord's classes (names are not obfuscated).

    private static Object playbackOf(Object manager, View view) {
        if (manager == null) return null;
        try {
            Class<?> type = manager.getClass();
            Method getter = playbackGetters.get(type);
            if (getter == null && !playbackGetters.containsKey(type)) {
                for (Class<?> c = type; c != null && getter == null; c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        if (m.getName().equals("getPlayback") && m.getParameterTypes().length == 1
                                && m.getParameterTypes()[0].isInstance(view)) {
                            m.setAccessible(true);
                            getter = m;
                            break;
                        }
                    }
                }
                playbackGetters.put(type, getter);
            }
            return getter == null ? null : getter.invoke(manager, view);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Method[] accessors(Object playback) {
        Class<?> type = playback.getClass();
        Method[] pair = pauseAccessors.get(type);
        if (pair == null) {
            try {
                pair = new Method[]{type.getMethod("getPaused"), type.getMethod("setPaused", boolean.class)};
            } catch (Throwable t) {
                pair = new Method[0];
            }
            pauseAccessors.put(type, pair);
        }
        return pair;
    }

    private static boolean getPaused(Object playback) {
        try {
            Method[] pair = accessors(playback);
            return pair.length == 2 && Boolean.TRUE.equals(pair[0].invoke(playback));
        } catch (Throwable t) {
            return false;
        }
    }

    private static void setPaused(Object playback, boolean paused) {
        try {
            Method[] pair = accessors(playback);
            if (pair.length == 2) pair[1].invoke(playback, paused);
        } catch (Throwable t) {
            Log.e(TAG, "setPaused", t);
        }
    }

    // endregion
}
