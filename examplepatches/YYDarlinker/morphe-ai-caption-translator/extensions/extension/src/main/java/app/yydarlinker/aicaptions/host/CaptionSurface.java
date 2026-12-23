package app.yydarlinker.aicaptions.host;

import android.app.Activity;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

/** Verified player geometry only. No Activity-wide surface search and no unrelated previews. */
public final class CaptionSurface {
    /** The containers of the regular player, from the outer overlay layout to the player itself. */
    static final String[] PLAYER_IDS = {
        "inset_overlay_view_layout", "player_overlays", "player_overlay", "watch_player"
    };

    private static final String[] SHORTS_IDS = {
        "reel_player_overlay_root",
        "reel_watch_player",
        "shorts_player_view_container",
        "reel_player_page_container",
        "reel_watch_fragment_root"
    };
    private static final long SHORTS_PROBE_MS = 250;
    private static final int MAX_SHORTS_VIEWS = 1800, MAX_SURFACE_VIEWS = 900;

    private static final WeakHashMap<View, WeakReference<View>> renderedSurfaces =
            new WeakHashMap<>();
    private static WeakReference<View> renderedSurfaceView = new WeakReference<>(null);

    /** Any change of the player's layout makes the cached geometry stale. */
    private static final View.OnLayoutChangeListener GEOMETRY_LAYOUT =
            (v, l, t, r, b, ol, ot, or, ob) -> {
                if (l != ol || t != ot || r != or || b != ob) invalidateGeometry();
            };

    private static WeakReference<Activity> activity = new WeakReference<>(null);
    private static WeakReference<View> shorts = new WeakReference<>(null);
    private static WeakReference<View> player = new WeakReference<>(null);
    private static WeakReference<View> observedRoot = new WeakReference<>(null);
    private static WeakReference<FrameLayout> stableHostCache = new WeakReference<>(null);
    private static WeakReference<FrameLayout> touchHostCache = new WeakReference<>(null);
    private static boolean geometryInvalid = true;
    private static long shortsProbeAt;

    /** Counters of the tree searches, so tests and diagnostics can see that caching works. */
    public static long refreshSearchCount, renderedSearchCount;

    private CaptionSurface() {}

    public static void invalidateGeometry() {
        geometryInvalid = true;
        renderedSurfaces.clear();
    }

    public static void activity(Activity value) {
        stopObserving();
        invalidateGeometry();
        renderedSurfaceView.clear();
        stableHostCache.clear();
        touchHostCache.clear();
        activity = new WeakReference<>(value);
        shorts = new WeakReference<>(null);
        player = new WeakReference<>(null);
    }

    private static void stopObserving() {
        View old = observedRoot.get();
        if (old != null) old.removeOnLayoutChangeListener(GEOMETRY_LAYOUT);
        observedRoot.clear();
    }

    /** Is [view] on screen, opaque enough and big enough to be a player or a caption host? */
    static boolean visible(View view) {
        if (view == null || !view.isAttachedToWindow() || !view.isShown() || view.getAlpha() <= .01)
            return false;
        Rect rect = new Rect();
        return view.getGlobalVisibleRect(rect) && rect.width() > 40 && rect.height() > 40;
    }

    public static boolean isShorts() {
        return CaptionPlayer.shortsSurfaceAllowed() && visible(shorts.get());
    }

    static void shortsStateChanged() {
        CaptionOverlay.controlHostChanged();
        View old = shorts.get();
        if (player.get() == old) player.clear();
        shorts.clear();
        shortsProbeAt = 0;
        clearHostCaches();
        invalidateGeometry();
    }

    /**
     * Shorts reports the inner player type NONE, which looks like a closed miniplayer, so the
     * surface decides. The cached Short view goes stale when the Short loops or is entered again,
     * so look for the visible Shorts container once more (at most every 250 ms, a bounded walk).
     */
    static boolean shortsSurfaceNow() {
        if (!CaptionPlayer.shortsSurfaceAllowed()) return false;
        if (isShorts()) return true;
        long now = SystemClock.uptimeMillis();
        if (now - shortsProbeAt < SHORTS_PROBE_MS) return false;
        shortsProbeAt = now;
        Activity current = activity.get();
        if (current == null || current.getWindow() == null) return false;
        Set<Integer> ids = shortsIds(current);
        return !ids.isEmpty() && discover(current.getWindow().peekDecorView(), ids) != null;
    }

    /** A new readiness event supersedes an earlier negative probe, without adding a probe loop. */
    static void allowShortsReadyProbe() {
        shortsProbeAt = SystemClock.uptimeMillis() - SHORTS_PROBE_MS;
    }

    private static Set<Integer> shortsIds(Activity current) {
        Set<Integer> ids = new HashSet<>();
        for (String name : SHORTS_IDS) {
            int id = current.getResources().getIdentifier(name, "id", current.getPackageName());
            if (id != 0) ids.add(id);
        }
        return ids;
    }

    /** Finds the player view again: a visible Shorts container, else the best regular container. */
    public static View refresh() {
        Activity current = activity.get();
        if (current == null || current.getWindow() == null) return null;
        View root = current.getWindow().peekDecorView();
        if (root == null) return null;
        if (observedRoot.get() != root) {
            stopObserving();
            observedRoot = new WeakReference<>(root);
            root.addOnLayoutChangeListener(GEOMETRY_LAYOUT);
            invalidateGeometry();
        }
        if (!geometryInvalid && visible(player.get())) return player.get();
        geometryInvalid = false;
        refreshSearchCount++;
        View previousPlayer = player.get();

        View shortView = CaptionPlayer.shortsSurfaceAllowed()
                ? discover(root, shortsIds(current)) : null;
        if (shortView != null) {
            if (shortView != previousPlayer) clearHostCaches();
            player = new WeakReference<>(shortView);
            return shortView;
        }
        // The regular player: prefer a container with a rendered video surface, then the smallest.
        View best = null, bestSurface = null;
        long area = 0;
        boolean proven = false;
        for (String name : PLAYER_IDS) {
            int id = current.getResources().getIdentifier(name, "id", current.getPackageName());
            View candidate = id == 0 ? null : root.findViewById(id);
            if (!visible(candidate)) continue;
            Rect rect = new Rect();
            candidate.getGlobalVisibleRect(rect);
            boolean hasSurface = renderedBounds(candidate, root) != null;
            long size = area(rect);
            if (best == null || (hasSurface && !proven) || (hasSurface == proven && size < area)) {
                best = candidate;
                bestSurface = hasSurface ? renderedSurface(candidate) : null;
                area = size;
                proven = hasSurface;
            }
        }
        if (best != previousPlayer) clearHostCaches();
        player = new WeakReference<>(best);
        renderedSurfaceView = new WeakReference<>(bestSurface);
        return best;
    }

    private static void clearHostCaches() {
        stableHostCache.clear();
        touchHostCache.clear();
    }

    static View player() {
        View view = player.get();
        return !geometryInvalid && visible(view) ? view : refresh();
    }

    /** The largest visible view with one of [ids]; it becomes the cached Shorts view. */
    static View discover(View root, Set<Integer> ids) {
        if (!CaptionPlayer.shortsSurfaceAllowed()) return null;
        View best = null;
        long largest = 0;
        ArrayDeque<View> pending = new ArrayDeque<>();
        if (root != null) pending.add(root);
        for (int visited = 0; !pending.isEmpty() && visited < MAX_SHORTS_VIEWS; visited++) {
            View view = pending.remove();
            Object tag = view.getTag();
            if (tag != null && tag.toString().startsWith("yydarlinker.ai.caption")) continue;
            if (ids.contains(view.getId()) && visible(view)) {
                Rect rect = new Rect();
                view.getGlobalVisibleRect(rect);
                if (area(rect) > largest) {
                    largest = area(rect);
                    best = view;
                }
            }
            if (view instanceof ViewGroup && view.getVisibility() == View.VISIBLE)
                addChildren((ViewGroup) view, pending);
        }
        shorts = new WeakReference<>(best);
        return best;
    }

    private static void addChildren(ViewGroup group, ArrayDeque<View> pending) {
        for (int i = 0; i < group.getChildCount(); i++) pending.add(group.getChildAt(i));
    }

    private static long area(Rect rect) {
        return (long) rect.width() * rect.height();
    }

    /** The bounds of the Shorts view inside [host]. */
    static Rect bounds(View host) {
        return relative(shorts.get(), host);
    }

    private static final Projection RELATIVE = new Projection();
    private static final RectF RELATIVE_BOUNDS = new RectF();

    /** One window-to-parent transform shared by the video and controls during pre-draw. */
    public static final class Projection {
        private WeakReference<View> window = new WeakReference<>(null);
        private final Matrix matrix = new Matrix(), toParent = new Matrix();
        private final Rect clip = new Rect();
        private final RectF limits = new RectF();

        public boolean prepare(View parent) {
            if (parent == null || !parent.isAttachedToWindow()
                    || parent.getWidth() <= 0 || parent.getHeight() <= 0) return false;
            View root = parent.getRootView();
            if (window.get() != root) window = new WeakReference<>(root);
            matrix.reset();
            parent.transformMatrixToGlobal(matrix);
            return matrix.invert(toParent);
        }

        /** Measures the drawing and its ancestor clips in the anchor parent's local space. */
        public boolean bounds(View view, Rect drawing, RectF result, float maxDrawingHeight) {
            View root = window.get();
            if (root == null || !view.isAttachedToWindow() || !view.isShown()
                    || view.getRootView() != root || view.getWidth() <= 0 || view.getHeight() <= 0)
                return false;
            if (drawing == null) result.set(0, 0, view.getWidth(), view.getHeight());
            else result.set(drawing);
            if (view.getClipBounds(clip)
                    && !result.intersect(clip.left, clip.top, clip.right, clip.bottom)) return false;
            map(view, result);
            if (result.height() > maxDrawingHeight) return false;
            for (View item = parent(view); item != null; item = parent(item)) {
                if (item.getClipBounds(clip)) {
                    limits.set(clip);
                    map(item, limits);
                    if (!result.intersect(limits)) return false;
                }
                if (item instanceof ViewGroup group && group.getClipToPadding()) {
                    limits.set(item.getPaddingLeft(), item.getPaddingTop(),
                            item.getWidth() - item.getPaddingRight(),
                            item.getHeight() - item.getPaddingBottom());
                } else if (item == root || item instanceof ViewGroup group && group.getClipChildren()) {
                    limits.set(0, 0, item.getWidth(), item.getHeight());
                } else continue;
                map(item, limits);
                if (!result.intersect(limits)) return false;
            }
            return !result.isEmpty();
        }

        private void map(View view, RectF bounds) {
            matrix.reset();
            view.transformMatrixToGlobal(matrix);
            matrix.postConcat(toParent);
            matrix.mapRect(bounds);
        }
    }

    /** The visible part of [view] in the coordinates of [host], or null. */
    private static Rect relative(View view, View host) {
        return RELATIVE.prepare(host) ? projected(view, RELATIVE) : null;
    }

    private static Rect projected(View view, Projection frame) {
        return view != null && view.getAlpha() > .01f && frame.bounds(view, null, RELATIVE_BOUNDS, Float.POSITIVE_INFINITY)
                ? round(RELATIVE_BOUNDS) : null;
    }

    private static Rect round(RectF value) {
        return new Rect(
                Math.round(value.left),
                Math.round(value.top),
                Math.round(value.right),
                Math.round(value.bottom));
    }

    /**
     * The largest rendered video surface under [root], cached per player root. This is the view the
     * caption is layered with; it is never the activity's content view.
     */
    static View renderedSurface(View root) {
        if (root == null) return null;
        WeakReference<View> cached = renderedSurfaces.get(root);
        if (cached != null && visible(cached.get())) return cached.get();

        renderedSearchCount++;
        View selected = null;
        long selectedArea = 0;
        ArrayDeque<View> pending = new ArrayDeque<>();
        pending.add(root);
        for (int visited = 0; !pending.isEmpty() && visited < MAX_SURFACE_VIEWS; visited++) {
            View view = pending.remove();
            if (!view.isShown() || view.getAlpha() <= .01f) continue;
            if (view instanceof SurfaceView || view instanceof TextureView) {
                Rect rect = new Rect();
                if (visible(view) && view.getGlobalVisibleRect(rect)) {
                    long area = area(rect);
                    if (selected == null || area > selectedArea) {
                        selected = view;
                        selectedArea = area;
                    }
                }
            }
            if (view instanceof ViewGroup) addChildren((ViewGroup) view, pending);
        }
        if (selected != null) {
            renderedSurfaces.put(root, new WeakReference<>(selected));
            renderedSurfaceView = new WeakReference<>(selected);
            selected.removeOnLayoutChangeListener(GEOMETRY_LAYOUT);
            selected.addOnLayoutChangeListener(GEOMETRY_LAYOUT);
        }
        return selected;
    }

    /** The bounds, inside [host], of the largest video surface under [root]. */
    static Rect renderedBounds(View root, View host) {
        View surface = renderedSurface(root);
        return surface == null ? null : relative(surface, host);
    }

    /**
     * The view that owns the video plane. The caption is a layer of this view, never of the
     * activity: everything the app draws above the video (player controls, a comment sheet, a
     * panel) then covers the caption, and a player transition that moves the video moves it too.
     *
     * <p>Preference order: the first FrameLayout from the video surface upwards, then the player
     * itself, then nothing (the caller falls back to the activity content for a first frame). A
     * player view that is not a FrameLayout cannot hold the overlay's layout params.
     */
    static FrameLayout captionHost(View player) {
        if (player == null) return null;
        for (View view = renderedSurface(player); view != null; view = parent(view)) {
            if (view instanceof FrameLayout) return (FrameLayout) view;
            if (view == player) break;
        }
        return player instanceof FrameLayout ? (FrameLayout) player : null;
    }

    public static FrameLayout captionHost() {
        FrameLayout stable = stableCaptionHost();
        return stable != null ? stable : captionHost(player());
    }

    /**
     * The stable caption host: the topmost player-overlay container. It is above the rendered
     * video and above the player controls, below the engagement panel, and it is not the video
     * Surface ancestor that YouTube rebuilds/reparents during fullscreen and comment transitions.
     * Captions deliberately sit above the controls now: being below them let the progress bar and
     * time labels cover the text. For Shorts the reel overlay root plays the same role. Returns
     * null when neither exists, so the caller can use the legacy surface-ancestor fallback for the
     * first frame.
     */
    public static FrameLayout stableCaptionHost() {
        FrameLayout cached = stableHostCache.get();
        if (usableHost(cached)) return cached;
        Activity current = activity.get();
        if (current == null || current.getWindow() == null) return null;
        View root = searchRoot(current);
        View decor = current.getWindow().peekDecorView();
        FrameLayout host = overlayHost(current, root);
        // The custom-views container is usually a sibling of the selected player container (and
        // may be found only on the decor), never a child of it. The old key-first lookup missed
        // it and left the caption on the controls layer.
        if (!usableHost(host)) host = frame(root, current, "inset_overlay_view_layout");
        if (!usableHost(host)) host = frame(decor, current, "inset_overlay_view_layout");
        if (usableHost(host)) stableHostCache = new WeakReference<>(host);
        return usableHost(host) ? host : null;
    }

    /** YouTube's topmost player-overlay container, searched under the player and then the decor. */
    private static FrameLayout overlayHost(Activity current, View root) {
        View decor = current.getWindow().peekDecorView();
        FrameLayout host = null;
        if (isShorts() || shorts.get() != null) {
            host = frame(root, current, "reel_player_overlay_root");
            if (!usableHost(host)) host = frame(decor, current, "reel_player_overlay_root");
        }
        if (!usableHost(host))
            host = frame(root, current, "player_overlays_custom_views_container");
        if (!usableHost(host))
            host = frame(decor, current, "player_overlays_custom_views_container");
        return usableHost(host) ? host : null;
    }

    /** Search the active player first; duplicate ids exist when a miniplayer is still alive. */
    private static View searchRoot(Activity current) {
        View active = player();
        return active != null && active.isAttachedToWindow()
                ? active
                : current.getWindow().peekDecorView();
    }

    /** True when [host] is one of the pinned overlay hosts (children belong under the controls). */
    public static boolean pinnedHost(FrameLayout host) {
        if (host == null) return false;
        Activity current = activity.get();
        if (current == null) return false;
        int id = host.getId();
        return id != 0
                && (id == viewId(current, "inset_overlay_view_layout")
                        || id == viewId(current, "reel_player_overlay_root")
                        || id == viewId(current, "player_overlays_custom_views_container"));
    }

    /**
     * True when [host] is YouTube's topmost player-overlay container. A caption there is above the
     * controls, so it is appended last (not index 0) and receives its own touch events.
     */
    public static boolean topmostOverlayHost(FrameLayout host) {
        if (host == null) return false;
        Activity current = activity.get();
        if (current == null) return false;
        int id = host.getId();
        return id != 0
                && (id == viewId(current, "player_overlays_custom_views_container")
                        || id == viewId(current, "reel_player_overlay_root"));
    }

    /**
     * The topmost transparent host used by the touch proxy. YouTube brings
     * {@code player_overlays_custom_views_container} to the front of the player overlays; putting
     * the proxy there means a DOWN inside the caption reaches us before the player's controls,
     * while a DOWN outside it falls through to YouTube. Comments remain above the whole player.
     */
    public static FrameLayout touchHost() {
        FrameLayout cached = touchHostCache.get();
        if (usableHost(cached)) return cached;
        Activity current = activity.get();
        if (current == null || current.getWindow() == null) return null;
        View root = searchRoot(current);
        FrameLayout host = overlayHost(current, root);
        if (usableHost(host)) touchHostCache = new WeakReference<>(host);
        return usableHost(host) ? host : null;
    }

    private static boolean usableHost(FrameLayout host) {
        return host != null
                && host.isAttachedToWindow()
                && host.isShown()
                && host.getWidth() > 0
                && host.getHeight() > 0;
    }

    private static FrameLayout frame(View root, Activity current, String name) {
        if (root == null) return null;
        int id = viewId(current, name);
        if (id == 0) return null;
        View view = root.findViewById(id);
        return view instanceof FrameLayout ? (FrameLayout) view : null;
    }

    private static WeakReference<Activity> idOwner = new WeakReference<>(null);
    private static int insetId, customId, reelId, watchId;

    private static int viewId(Activity current, String name) {
        if (idOwner.get() != current) {
            idOwner = new WeakReference<>(current);
            insetId = current.getResources().getIdentifier("inset_overlay_view_layout", "id", current.getPackageName());
            customId = current.getResources().getIdentifier("player_overlays_custom_views_container", "id", current.getPackageName());
            reelId = current.getResources().getIdentifier("reel_player_overlay_root", "id", current.getPackageName());
            watchId = current.getResources().getIdentifier("watch_player", "id", current.getPackageName());
        }
        if ("inset_overlay_view_layout".equals(name)) return insetId;
        if ("player_overlays_custom_views_container".equals(name)) return customId;
        if ("reel_player_overlay_root".equals(name)) return reelId;
        if ("watch_player".equals(name)) return watchId;
        return 0;
    }

    private static View parent(View view) {
        ViewParent parent = view.getParent();
        return parent instanceof View ? (View) parent : null;
    }

    public static boolean stableSurface() {
        return !geometryInvalid && visible(player.get()) && visible(renderedSurfaceView.get());
    }

    /**
     * The cached rendered surface view. The size law reads its global matrix and local size; no
     * search and no geometry mutation happens here. A detached view is not evidence of a current
     * video plane, so it returns null and the caller keeps the previous scale.
     */
    public static View currentSurfaceView() {
        View surface = renderedSurfaceView.get();
        return surface != null && surface.isAttachedToWindow() ? surface : null;
    }

    /**
     * The cached geometry of the one rendered surface. A surface that is momentarily hidden returns
     * null so the caller keeps the last rectangle; substituting the player container here made the
     * caption jump to the letterboxed player bounds for a frame whenever the surface was rebuilt.
     */
    public static Rect currentVideoBounds(View host) {
        View surface = renderedSurfaceView.get();
        return surface == null ? null : relative(surface, host);
    }

    static boolean miniplayerSurfaceVisible(boolean discover) {
        if (discover || geometryInvalid) {
            invalidateGeometry();
            View surface = renderedSurface(player());
            renderedSurfaceView = new WeakReference<>(surface);
        }
        View surface = currentSurfaceView();
        View root = player.get();
        for (View view = surface; view != null; view = parent(view)) {
            if (view == root) return visible(surface);
        }
        return false;
    }

    public static Rect projectedVideoBounds(Projection frame) {
        return projected(renderedSurfaceView.get(), frame);
    }

    /**
     * Discovers the rendered surface again and returns its real bounds, or null when there is no
     * surface. Never substitutes the player container, so a rebuild cannot move the caption onto a
     * different rectangle for one frame.
     */
    public static Rect refreshedVideoBounds(View host) {
        return renderedBounds(player(), host);
    }

    /** Controls can be siblings of the rendered Surface inside the active player. */
    public static View bottomControlsHost() {
        if (!AiCaptionHook.enabled() || isShorts()) return null;
        Activity current = activity.get();
        if (current == null) return null;
        View active = player(), surface = currentSurfaceView();
        if (active == null || surface == null) return null;
        int watch = viewId(current, "watch_player");
        boolean containsActive = false;
        for (View view = surface; view != null; view = parent(view)) {
            containsActive |= view == active;
            if (containsActive && view.getId() == watch) return view;
        }
        return containsActive ? active : null;
    }
}
