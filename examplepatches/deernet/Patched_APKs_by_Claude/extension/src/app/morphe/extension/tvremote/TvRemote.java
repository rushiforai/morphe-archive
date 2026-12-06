package app.morphe.extension.tvremote;

import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Makes a touch-first app usable with a TV remote (D-pad):
 * - every tappable view becomes focusable, including list items as they are added,
 *   while parts inside a tappable card (title strips) and tiny views do not;
 * - layout containers hand focus to their items instead of taking it;
 * - the focused view gets a visible outline;
 * - focus starts on the first content item instead of the mini-player;
 * - while the full-screen player is open, the screen behind it cannot take focus,
 *   OK on the video shows the player controls and selects play/pause, and closing the
 *   player returns focus to where it was.
 *
 * Only active on devices without a touchscreen or with Android TV (leanback).
 */
@SuppressWarnings("unused")
public final class TvRemote implements
        ViewTreeObserver.OnGlobalLayoutListener,
        ViewTreeObserver.OnGlobalFocusChangeListener,
        ViewTreeObserver.OnPreDrawListener,
        ViewTreeObserver.OnWindowFocusChangeListener,
        ViewGroup.OnHierarchyChangeListener,
        Runnable {

    private static final String TAG = "MorpheTvRemote";
    private static final WeakHashMap<Activity, TvRemote> ATTACHED = new WeakHashMap<>();

    /** Called from the start of the app's main activity onCreate. */
    public static void onActivityCreated(final Activity activity) {
        try {
            if (!isTv(activity)) return;
            // Wait until onCreate has finished and the content view exists.
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (ATTACHED.containsKey(activity)) return;
                        ATTACHED.put(activity, new TvRemote(activity));
                    } catch (Throwable t) {
                        Log.e(TAG, "attach failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "onActivityCreated failed", t);
        }
    }

    private static boolean isTv(Activity activity) {
        PackageManager pm = activity.getPackageManager();
        return pm.hasSystemFeature("android.software.leanback")
                || !pm.hasSystemFeature("android.hardware.touchscreen");
    }

    private final Activity activity;
    private final View decor;
    private final GradientDrawable outline;
    private final int pad;
    private final float density;
    private final int playerPageId;
    private final int videoId;
    private final int[] loc = new int[2];

    private final WeakHashMap<ViewGroup, Boolean> watchedLists = new WeakHashMap<>();
    /** Views this class made focusable, so they can be undone if they turn out to be card parts. */
    private final WeakHashMap<View, Boolean> madeFocusable = new WeakHashMap<>();
    /** Containers blocked from focus while the full-screen player is open, with their old setting. */
    private final WeakHashMap<ViewGroup, Integer> blockedForPlayer = new WeakHashMap<>();

    private View focused;
    private WeakReference<View> lastContentFocus;
    private boolean playerOpen;
    private boolean pageWasFocusable;
    private OnBackInvokedCallback backCallback;
    private boolean backRegistered;
    private boolean backUnsupported;
    private int miniPlayerId;
    /** Until this time after the player opens, keep trying to select play/pause as the controls appear. */
    private long selectOnOpenUntil;
    private boolean outlineShown;
    /** The window root whose overlay currently holds the outline. */
    private WeakReference<View> outlineHost;
    private int lastL, lastT, lastR, lastB;
    /** Layout passes during which a start outside the content is still corrected. */
    private int startupPasses = 40;

    private final Runnable focusControls = new Runnable() {
        @Override
        public void run() {
            selectPlayerControl();
        }
    };

    private TvRemote(Activity activity) {
        this.activity = activity;
        this.decor = activity.getWindow().getDecorView();
        this.density = activity.getResources().getDisplayMetrics().density;
        this.pad = Math.round(3 * density);
        String pkg = activity.getPackageName();
        this.playerPageId = activity.getResources().getIdentifier("player_page", "id", pkg);
        this.videoId = activity.getResources().getIdentifier("watch_fragment", "id", pkg);
        this.miniPlayerId = activity.getResources().getIdentifier("mini_player_metadata", "id", pkg);

        outline = new GradientDrawable();
        outline.setShape(GradientDrawable.RECTANGLE);
        outline.setCornerRadius(10 * density);
        outline.setStroke(Math.round(4 * density), 0xFFFFFFFF);
        outline.setColor(0x26FFFFFF);

        ViewTreeObserver vto = decor.getViewTreeObserver();
        vto.addOnGlobalLayoutListener(this);
        vto.addOnGlobalFocusChangeListener(this);
        vto.addOnPreDrawListener(this);
        // Menus and sheets (an artist's "..." menu) are dialogs: windows of their own that this
        // activity's listeners never see. They take window focus from the activity when they open.
        vto.addOnWindowFocusChangeListener(this);

        installKeyHook();
        run();
        Log.i(TAG, "attached to " + activity.getClass().getName());
    }

    // ---- passes -----------------------------------------------------------------

    @Override
    public void onGlobalLayout() {
        decor.removeCallbacks(this);
        decor.postDelayed(this, 100);
    }

    // ---- dialogs ----------------------------------------------------------------

    /** Root views of this activity's dialog windows that get the same treatment as the activity. */
    private final WeakHashMap<View, Boolean> dialogRoots = new WeakHashMap<>();

    private final Runnable findDialogs = new Runnable() {
        @Override
        public void run() {
            try {
                for (View root : rootViews()) {
                    if (root == decor || dialogRoots.containsKey(root) || !belongsToActivity(root)) continue;
                    dialogRoots.put(root, Boolean.TRUE);
                    ViewTreeObserver vto = root.getViewTreeObserver();
                    vto.addOnGlobalLayoutListener(TvRemote.this);
                    vto.addOnGlobalFocusChangeListener(TvRemote.this);
                    vto.addOnPreDrawListener(TvRemote.this);
                    fixTree(root);
                    if (DEBUG) Log.i(TAG, "dialog attached: " + describe(root));
                    View f = root.findFocus();
                    if (f != null) onGlobalFocusChanged(null, f);
                }
            } catch (Throwable t) {
                Log.e(TAG, "dialog scan failed", t);
            }
        }
    };

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        if (!hasFocus) {
            // A dialog may be opening; its views appear over the next few frames.
            decor.removeCallbacks(findDialogs);
            decor.postDelayed(findDialogs, 50);
            decor.postDelayed(findDialogs, 400);
        } else {
            // Back from a dialog: the outline belongs on the activity's selection again.
            focused = decor.findFocus();
            updateOutline();
        }
    }

    /** Every window root in this process (hidden API, read-only use). */
    private static java.util.List<View> rootViews() {
        java.util.List<View> out = new java.util.ArrayList<>();
        try {
            Class<?> g = Class.forName("android.view.WindowManagerGlobal");
            Object wmg = g.getMethod("getInstance").invoke(null);
            try {
                String[] names = (String[]) g.getMethod("getViewRootNames").invoke(wmg);
                Method get = g.getMethod("getRootView", String.class);
                for (String n : names) {
                    Object v = get.invoke(wmg, n);
                    if (v instanceof View) out.add((View) v);
                }
            } catch (NoSuchMethodException e) {
                java.lang.reflect.Field f = g.getDeclaredField("mViews");
                f.setAccessible(true);
                for (Object v : (java.util.List<?>) f.get(wmg)) if (v instanceof View) out.add((View) v);
            }
        } catch (Throwable t) {
            Log.e(TAG, "can't list windows", t);
        }
        return out;
    }

    private boolean belongsToActivity(View root) {
        android.content.Context c = root.getContext();
        for (int i = 0; c != null && i < 10; i++) {
            if (c == activity) return true;
            if (!(c instanceof android.content.ContextWrapper)) return false;
            c = ((android.content.ContextWrapper) c).getBaseContext();
        }
        return false;
    }

    /** Debounced pass over the whole view tree after layout changes. */
    @Override
    public void run() {
        try {
            for (View root : new java.util.ArrayList<>(dialogRoots.keySet())) {
                if (root.isAttachedToWindow()) fixTree(root);
                else dialogRoots.remove(root);
            }
            fixTree(decor);
            updatePlayerMode();
            View f = decor.findFocus();
            if (playerOpen) {
                View page = playerPage();
                if (page != null && (f == null || !isDescendant(f, page))) selectPlayerControl();
                return;
            }
            if (startupPasses > 0) {
                startupPasses--;
                if (f == null || isInPlayerBar(f) || isContainer(f)) {
                    View target = firstContentFocusable();
                    if (target != null && target.requestFocus()) startupPasses = 0;
                }
            } else if (f == null) {
                View target = firstContentFocusable();
                if (target != null) target.requestFocus();
            } else if (isContainer(f)) {
                // A new page's scroll view took focus before its items were ready.
                View target = topLeftFocusable((ViewGroup) f);
                if (target != null) target.requestFocus();
            }
        } catch (Throwable t) {
            Log.e(TAG, "pass failed", t);
        }
    }

    // ---- making things focusable -------------------------------------------------

    private void fixTree(View v) {
        fixTree(v, hasCardAncestor(v));
    }

    /**
     * @param insideCard whether an ancestor is a tappable card, so this view is a part of
     *                   it (title strip, overlay) and must not be a stop of its own
     * @return whether this view or a descendant can take focus
     */
    private boolean fixTree(View v, boolean insideCard) {
        if (v.getVisibility() != View.VISIBLE) return false;
        if (insideCard) {
            if (madeFocusable.remove(v) != null) v.setFocusable(false);
        } else {
            fixView(v);
        }
        boolean childFocusable = false;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            if (isList(g) && !watchedLists.containsKey(g)) {
                watchedLists.put(g, Boolean.TRUE);
                // Catch list items as soon as they are added, before the next key press.
                g.setOnHierarchyChangeListener(this);
            }
            boolean childInsideCard = insideCard || isCard(v);
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                if (fixTree(g.getChildAt(i), childInsideCard)) childFocusable = true;
            }
            // A plain layout container must hand focus to its children instead of taking it.
            if (childFocusable && !v.isClickable()
                    && g.getDescendantFocusability() == ViewGroup.FOCUS_BEFORE_DESCENDANTS) {
                g.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS);
            }
            // The app marks some layout cells focusable (the tiles in a menu sheet: Shuffle play,
            // Start mix, Share). D-pad moves still stop on the cell itself, where OK does nothing
            // and nothing is outlined, so it must not be a stop of its own. Lists and scroll views
            // keep their focusability: they scroll toward focused items.
            if (childFocusable && v.isFocusable() && !v.isClickable() && !v.isLongClickable()
                    && !isList(v) && !isScroller(v)) {
                v.setFocusable(false);
            }
        }
        return childFocusable || v.isFocusable();
    }

    private void fixView(View v) {
        if (v.isFocusable() && v.isClickable() && isScrim(v) && v.getId() != View.NO_ID) {
            // A screen-sized tappable sheet (the player's "Up next" sheet): selecting it hides
            // everything else and OK opens it by surprise.
            v.setFocusable(false);
            return;
        }
        if (v.isFocusable() && v.isClickable() && isTiny(v)) {
            // Page dots: the app makes them focusable, but they only trap the selection.
            v.setFocusable(false);
            return;
        }
        if (v.isFocusable() && !v.isClickable() && !v.isLongClickable()
                && !(v instanceof ViewGroup) && v.getClass().getName().endsWith("TextView")) {
            // A focusable label (scrolling title) does nothing when selected.
            v.setFocusable(false);
            return;
        }
        if (v.isFocusable() || !v.isEnabled()) return;
        if (!(v.isClickable() || v.isLongClickable())) return;
        if (isScrim(v) || isTiny(v)) return;
        v.setFocusable(true);
        madeFocusable.put(v, Boolean.TRUE);
    }

    @Override
    public void onChildViewAdded(View parent, View child) {
        try {
            fixTree(child);
        } catch (Throwable t) {
            Log.e(TAG, "child fix failed", t);
        }
    }

    @Override
    public void onChildViewRemoved(View parent, View child) {
    }

    /** A clickable view that covers most of the screen is a backdrop, not a control. */
    private boolean isScrim(View v) {
        int w = decor.getWidth(), h = decor.getHeight();
        return w > 0 && h > 0 && v.getWidth() >= w * 0.9f && v.getHeight() >= h * 0.6f;
    }

    /** A tappable view that is not screen-sized: an item the remote should stop on. */
    private boolean isCard(View v) {
        if (!v.isClickable() || isScrim(v)) return false;
        int w = decor.getWidth(), h = decor.getHeight();
        return w > 0 && h > 0 && (float) v.getWidth() * v.getHeight() < 0.4f * w * h;
    }

    private boolean hasCardAncestor(View v) {
        Object p = v.getParent();
        while (p instanceof View) {
            if (isCard((View) p)) return true;
            p = ((View) p).getParent();
        }
        return false;
    }

    /** Page dots and other specks are not worth a stop. */
    private boolean isTiny(View v) {
        int min = Math.round(24 * density);
        return v.getWidth() > 0 && v.getWidth() < min && v.getHeight() < min;
    }

    /** A focusable view that is only a layout around other focusable views. */
    private static boolean isContainer(View v) {
        if (!(v instanceof ViewGroup) || v.isClickable()) return false;
        if (isList(v)) return true;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0, n = g.getChildCount(); i < n; i++) {
            if (hasFocusable(g.getChildAt(i))) return true;
        }
        return false;
    }

    private static boolean hasFocusable(View v) {
        if (v.getVisibility() != View.VISIBLE) return false;
        if (v.isFocusable()) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                if (hasFocusable(g.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static boolean isScroller(Object v) {
        for (Class<?> c = v.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            String n = c.getName();
            if (n.endsWith("ScrollView") || n.endsWith("ViewPager") || n.endsWith("ViewPager2")) return true;
        }
        return false;
    }

    private static boolean isList(Object v) {
        if (v == null) return false;
        Class<?> c = v.getClass();
        while (c != null && c != Object.class) {
            if (c.getName().endsWith("RecyclerView")) return true;
            c = c.getSuperclass();
        }
        return false;
    }

    // ---- focus ------------------------------------------------------------------

    @Override
    public void onGlobalFocusChanged(View oldFocus, View newFocus) {
        focused = newFocus;
        if (DEBUG) Log.i(TAG, "focus -> " + describe(newFocus));
        View page = playerOpen ? playerPage() : null;
        if (newFocus != null && page != null && isDescendant(newFocus, page) && isContainer(newFocus)) {
            // The video area with its controls showing: start on play/pause, not the title.
            selectPlayerControl();
        } else if (newFocus != null && isContainer(newFocus)) {
            // A container took focus instead of its items: fix and hand over to the first item.
            fixTree(newFocus);
            View first = topLeftFocusable((ViewGroup) newFocus);
            if (first != null) first.requestFocus();
        }
        if (newFocus == null || isContainer(newFocus)) {
            // handled above
        } else if (!playerOpen && !isInPlayerBar(newFocus) && newFocus.getRootView() == decor) {
            lastContentFocus = new WeakReference<>(newFocus);
        }
        updateBackCallback();
        updateOutline();
    }

    /** The top-left item of the main content: the largest visible list outside the player. */
    private View firstContentFocusable() {
        ViewGroup[] best = new ViewGroup[1];
        long[] bestArea = new long[1];
        findLargestList(decor, best, bestArea);
        if (best[0] != null) {
            View first = topLeftFocusable(best[0]);
            if (first != null) return first;
        }
        return decor instanceof ViewGroup ? topLeftFocusable((ViewGroup) decor) : null;
    }

    private void findLargestList(View v, ViewGroup[] best, long[] bestArea) {
        if (v.getVisibility() != View.VISIBLE || isInPlayerBar(v)) return;
        if (isList(v)) {
            long area = (long) v.getWidth() * v.getHeight();
            if (area > bestArea[0]) {
                bestArea[0] = area;
                best[0] = (ViewGroup) v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) findLargestList(g.getChildAt(i), best, bestArea);
        }
    }

    /** The focusable item nearest the top-left corner, by position on screen. */
    private View topLeftFocusable(ViewGroup root) {
        View[] best = new View[1];
        long[] bestKey = {Long.MAX_VALUE};
        collectTopLeft(root, best, bestKey);
        return best[0];
    }

    private void collectTopLeft(View v, View[] best, long[] bestKey) {
        if (v.getVisibility() != View.VISIBLE || v.getWidth() == 0) return;
        if (v.isFocusable() && !isContainer(v) && v.isShown()) {
            v.getLocationInWindow(loc);
            if (loc[1] >= 0) {
                long key = (long) loc[1] * 100000L + loc[0];
                if (key < bestKey[0]) {
                    bestKey[0] = key;
                    best[0] = v;
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) collectTopLeft(g.getChildAt(i), best, bestKey);
        }
    }

    private boolean isInPlayerBar(View v) {
        Object p = v;
        while (p instanceof View) {
            View view = (View) p;
            int id = view.getId();
            if (id != View.NO_ID) {
                if (id == playerPageId) return true;
                try {
                    if (activity.getResources().getResourceEntryName(id).startsWith("mini_player")) return true;
                } catch (Throwable ignored) {
                }
            }
            p = view.getParent();
        }
        return false;
    }

    private static final boolean DEBUG = false;

    private String describe(View v) {
        if (v == null) return "null";
        StringBuilder sb = new StringBuilder(v.getClass().getName());
        if (v.getId() != View.NO_ID) {
            try {
                sb.append(" id/").append(activity.getResources().getResourceEntryName(v.getId()));
            } catch (Throwable ignored) {
            }
        }
        v.getLocationInWindow(loc);
        sb.append(" [").append(loc[0]).append(',').append(loc[1]).append(' ')
                .append(v.getWidth()).append('x').append(v.getHeight()).append(']');
        Object p = v.getParent();
        for (int i = 0; i < 6 && p instanceof View; i++) {
            View pv = (View) p;
            if (pv.getId() != View.NO_ID) {
                try {
                    sb.append(" < ").append(activity.getResources().getResourceEntryName(pv.getId()));
                } catch (Throwable ignored) {
                }
            }
            p = pv.getParent();
        }
        return sb.toString();
    }

    private static boolean isDescendant(View v, View ancestor) {
        Object p = v;
        while (p instanceof View) {
            if (p == ancestor) return true;
            p = ((View) p).getParent();
        }
        return false;
    }

    // ---- full-screen player -------------------------------------------------------

    private View playerPage() {
        return playerPageId == 0 ? null : decor.findViewById(playerPageId);
    }

    private View video() {
        return videoId == 0 ? null : decor.findViewById(videoId);
    }

    private void updatePlayerMode() {
        View page = playerPage();
        boolean open = false;
        if (page != null && page.isShown() && decor.getHeight() > 0) {
            // The player sheet is always full height; collapsed, it is slid down off screen.
            page.getLocationInWindow(loc);
            open = page.getHeight() >= decor.getHeight() * 0.9f && loc[1] < decor.getHeight() * 0.1f;
        }
        View v = video();
        if (v != null) {
            // Collapsed, the video is a hidden thumbnail in the mini-player: not a stop.
            if (!open && v.isFocusable()) v.setFocusable(false);
        }
        if (open == playerOpen) return;
        playerOpen = open;
        if (open) {
            // The page itself is one big tappable surface: it would swallow every key.
            if (page.isFocusable()) {
                page.setFocusable(false);
                pageWasFocusable = true;
            }
            blockOutside(page);
            // The screen behind keeps its focus unless it is taken away.
            View f = decor.findFocus();
            if (f != null && !isDescendant(f, page)) f.clearFocus();
            selectOnOpenUntil = SystemClock.uptimeMillis() + 3000;
            Log.i(TAG, "player opened");
        } else {
            unblock();
            unblockFaded();
            if (pageWasFocusable && page != null) page.setFocusable(true);
            pageWasFocusable = false;
            View last = lastContentFocus == null ? null : lastContentFocus.get();
            if (last == null || !last.isShown() || !last.requestFocus()) {
                View target = firstContentFocusable();
                if (target != null) target.requestFocus();
            }
            Log.i(TAG, "player closed");
        }
        updateOutline();
    }

    /** Stops everything outside the player page, such as the screen behind it, from taking focus. */
    private void blockOutside(View page) {
        View child = page;
        Object parent = page.getParent();
        while (parent instanceof ViewGroup && child != decor) {
            ViewGroup g = (ViewGroup) parent;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                View sibling = g.getChildAt(i);
                if (sibling == child || !(sibling instanceof ViewGroup)) continue;
                ViewGroup s = (ViewGroup) sibling;
                if (!blockedForPlayer.containsKey(s)) {
                    blockedForPlayer.put(s, s.getDescendantFocusability());
                    s.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
                }
            }
            child = g;
            parent = g.getParent();
        }
    }

    private void unblock() {
        for (Map.Entry<ViewGroup, Integer> e : blockedForPlayer.entrySet()) {
            e.getKey().setDescendantFocusability(e.getValue());
        }
        blockedForPlayer.clear();
    }

    /** Puts a wrapper around the window callback so keys can be handled before any view sees them. */
    private void installKeyHook() {
        final Window window = activity.getWindow();
        final Window.Callback original = window.getCallback();
        if (original == null) return;
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                if (args != null && args.length == 1 && args[0] instanceof KeyEvent
                        && "dispatchKeyEvent".equals(method.getName())) {
                    try {
                        if (handleKey((KeyEvent) args[0])) return Boolean.TRUE;
                    } catch (Throwable t) {
                        Log.e(TAG, "key handling failed", t);
                    }
                }
                try {
                    return method.invoke(original, args);
                } catch (InvocationTargetException e) {
                    throw e.getCause();
                }
            }
        };
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
                TvRemote.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, handler));
    }

    private static boolean isOk(int code) {
        return code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER;
    }

    private static boolean isDpad(int code) {
        return code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_DPAD_DOWN
                || code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_DPAD_RIGHT;
    }

    /** @return true if the key was used here and must not reach the app. */
    private boolean handleKey(KeyEvent e) {
        int code = e.getKeyCode();
        boolean up = e.getAction() == KeyEvent.ACTION_UP;
        if (DEBUG && up) Log.i(TAG, "key " + code + " player=" + playerOpen + " focus=" + describe(decor.findFocus()));
        if (!playerOpen) return handleBrowseKey(code, up);
        View page = playerPage();
        if (page == null) return false;
        if (code == KeyEvent.KEYCODE_BACK) {
            // Back closes the player, as swiping it down would.
            if (up) {
                View collapse = byIdName("player_collapse_button");
                if (collapse == null) return false;
                collapse.performClick();
            }
            return true;
        }
        if (!isOk(code) && !isDpad(code)) return false;
        blockFaded(page);
        View f = decor.findFocus();
        boolean usable = f != null && f != video() && isDescendant(f, page) && f.isShown() && visibleAlpha(f)
                && !isScrim(f);
        if (usable) {
            // In the queue / lyrics sheet the controls stay hidden; elsewhere a hidden set of
            // controls means the first press should bring them back.
            View sheet = byIdName("player_bottom_sheet");
            boolean inSheet = false;
            if (sheet != null && isDescendant(f, sheet)) {
                sheet.getLocationInWindow(loc);
                inSheet = loc[1] < decor.getHeight() / 2; // pulled up, not just its tab strip
            }
            if (inSheet || controlsVisible()) return false;
        }
        // The controls are hidden (or nothing in the player is selected): the first press
        // only brings them back and selects play/pause, like the first tap on a phone.
        if (up) {
            if (!controlsVisible()) showControls();
            decor.removeCallbacks(focusControls);
            decor.postDelayed(focusControls, controlsVisible() ? 0 : 350);
        }
        return true;
    }

    /**
     * Outside the player: Back first selects the mini-player when something is playing,
     * so the player can always be reached from an endless feed; Back again does what it normally does.
     */
    private boolean handleBrowseKey(int code, boolean up) {
        if (code != KeyEvent.KEYCODE_BACK) return false;
        View mini = byIdName("mini_player_metadata");
        if (mini == null || !mini.isShown()) return false;
        View f = decor.findFocus();
        if (f != null && isInPlayerBar(f)) return false;
        if (up) selectMiniPlayer(mini);
        return true;
    }

    private void selectMiniPlayer(View mini) {
        if (!mini.isFocusable()) mini.setFocusable(true);
        mini.requestFocus();
    }

    // ---- Back on Android 13+ ----------------------------------------------------
    // The app handles Back through OnBackInvokedDispatcher, which takes the key before any
    // view or window callback sees it, so a callback above the app's own is registered
    // whenever Back should do something else.

    private boolean wantsBack() {
        if (playerOpen) return true;
        View mini = miniPlayerId == 0 ? null : decor.findViewById(miniPlayerId);
        if (mini == null || !mini.isShown()) return false;
        View f = decor.findFocus();
        return f == null || !isInPlayerBar(f);
    }

    private void updateBackCallback() {
        if (backUnsupported) return;
        boolean want = wantsBack();
        if (want == backRegistered) return;
        try {
            OnBackInvokedDispatcher d = activity.getOnBackInvokedDispatcher();
            if (backCallback == null) {
                backCallback = new OnBackInvokedCallback() {
                    @Override
                    public void onBackInvoked() {
                        onBack();
                    }
                };
            }
            if (want) {
                d.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, backCallback);
            } else {
                d.unregisterOnBackInvokedCallback(backCallback);
            }
            backRegistered = want;
        } catch (Throwable t) {
            backUnsupported = true; // older Android: the key reaches the window callback instead
        }
    }

    private void onBack() {
        try {
            if (DEBUG) Log.i(TAG, "back player=" + playerOpen);
            if (playerOpen) {
                View collapse = byIdName("player_collapse_button");
                if (collapse != null) collapse.performClick();
            } else {
                View mini = miniPlayerId == 0 ? null : decor.findViewById(miniPlayerId);
                if (mini != null && mini.isShown()) selectMiniPlayer(mini);
            }
            updateBackCallback();
        } catch (Throwable t) {
            Log.e(TAG, "back failed", t);
        }
    }

    private boolean controlsVisible() {
        View pp = byIdName("player_control_play_pause_replay_button");
        return pp != null && pp.isShown() && visibleAlpha(pp);
    }

    /** Whether a view and all its parents are drawn, not faded out. */
    private static boolean visibleAlpha(View v) {
        float a = 1f;
        Object p = v;
        while (p instanceof View) {
            a *= ((View) p).getAlpha();
            p = ((View) p).getParent();
        }
        return a > 0.1f;
    }

    /** Taps the cover art, which shows the player controls. */
    private void showControls() {
        long t = SystemClock.uptimeMillis();
        float x = decor.getWidth() / 2f, y = decor.getHeight() * 0.3f;
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0);
        decor.dispatchTouchEvent(down);
        down.recycle();
        MotionEvent upEv = MotionEvent.obtain(t, t + 60, MotionEvent.ACTION_UP, x, y, 0);
        decor.dispatchTouchEvent(upEv);
        upEv.recycle();
    }

    /** The view with this id name, preferring one that is actually visible (some ids are used twice). */
    private View byIdName(String name) {
        int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
        if (id == 0) return null;
        View[] found = new View[2];
        collectById(decor, id, found);
        return found[0] != null ? found[0] : found[1];
    }

    private static void collectById(View v, int id, View[] found) {
        if (found[0] != null) return;
        if (v.getId() == id) {
            if (found[1] == null) found[1] = v;
            if (v.isShown() && visibleAlpha(v)) {
                found[0] = v;
                return;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n && found[0] == null; i++) collectById(g.getChildAt(i), id, found);
        }
    }

    /** Groups inside the player that are faded out, blocked from focus while invisible. */
    private final WeakHashMap<ViewGroup, Integer> fadedBlocked = new WeakHashMap<>();

    /** Faded-out controls stay in the layout; keep the D-pad from moving onto them. */
    private void blockFaded(View v) {
        if (v.getVisibility() != View.VISIBLE || !(v instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) v;
        Integer old = fadedBlocked.get(g);
        if (g.getAlpha() < 0.05f) {
            if (old == null) {
                fadedBlocked.put(g, g.getDescendantFocusability());
                g.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
            }
            return;
        }
        if (old != null) {
            g.setDescendantFocusability(old);
            fadedBlocked.remove(g);
        }
        for (int i = 0, n = g.getChildCount(); i < n; i++) blockFaded(g.getChildAt(i));
    }

    private void unblockFaded() {
        for (Map.Entry<ViewGroup, Integer> e : fadedBlocked.entrySet()) {
            e.getKey().setDescendantFocusability(e.getValue());
        }
        fadedBlocked.clear();
    }

    /** Selects play/pause if the player controls are showing. */
    private boolean selectPlayerControl() {
        try {
            View page = playerPage();
            if (page == null) return false;
            fixTree(page);
            blockFaded(page);
            View playPause = byIdName("player_control_play_pause_replay_button");
            if (playPause == null || !playPause.isShown() || !visibleAlpha(playPause)) return false;
            if (!playPause.isFocusable()) playPause.setFocusable(true);
            return playPause.hasFocus() || playPause.requestFocus();
        } catch (Throwable t) {
            Log.e(TAG, "select control failed", t);
            return false;
        }
    }

    private View findByIdName(View v, String part) {
        if (v.getVisibility() != View.VISIBLE) return null;
        int id = v.getId();
        if (id != View.NO_ID && v.isFocusable() && v.isShown()) {
            try {
                if (activity.getResources().getResourceEntryName(id).contains(part)) return v;
            } catch (Throwable ignored) {
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                View found = findByIdName(g.getChildAt(i), part);
                if (found != null) return found;
            }
        }
        return null;
    }

    /** A control inside the video area: a focusable view smaller than the video itself. */
    private View topLeftControl(View page, View video) {
        if (video instanceof ViewGroup) {
            View c = topLeftFocusable((ViewGroup) video);
            if (c != null && c != video) return c;
        }
        return page instanceof ViewGroup ? topLeftFocusable((ViewGroup) page) : null;
    }

    // ---- outline ----------------------------------------------------------------

    @Override
    public boolean onPreDraw() {
        try {
            updatePlayerMode();
            updateBackCallback();
            if (playerOpen && selectOnOpenUntil != 0) {
                if (SystemClock.uptimeMillis() > selectOnOpenUntil || selectPlayerControl()) selectOnOpenUntil = 0;
            }
        } catch (Throwable t) {
            Log.e(TAG, "player check failed", t);
        }
        updateOutline();
        return true;
    }

    private long controlsCheckedAt;
    private boolean controlsShownCached = true;

    /** Whether the outline belongs on screen: not on a stray stop while the player controls are hidden. */
    private boolean playerAllowsOutline(View f) {
        if (!playerOpen) return true;
        long now = SystemClock.uptimeMillis();
        if (now - controlsCheckedAt > 250) {
            controlsCheckedAt = now;
            controlsShownCached = controlsVisible();
        }
        if (controlsShownCached) return true;
        View sheet = byIdName("player_bottom_sheet");
        if (sheet == null || !isDescendant(f, sheet)) return false;
        sheet.getLocationInWindow(loc);
        return loc[1] < decor.getHeight() / 2;
    }

    private void updateOutline() {
        try {
            View f = focused;
            boolean show = f != null && f.isAttachedToWindow() && f.isShown() && !isContainer(f)
                    && visibleAlpha(f) && playerAllowsOutline(f)
                    && f.getWidth() < decor.getWidth() * 0.95f
                    && !(playerOpen && f == video());
            // Draw in the focused view's own window: the activity, or a dialog over it.
            View host = show ? f.getRootView() : null;
            View old = outlineHost == null ? null : outlineHost.get();
            if (outlineShown && old != host) {
                if (old != null) old.getOverlay().remove(outline);
                outlineShown = false;
            }
            if (!show) return;
            f.getLocationInWindow(loc);
            int l = loc[0] - pad, t = loc[1] - pad;
            int r = loc[0] + f.getWidth() + pad, b = loc[1] + f.getHeight() + pad;
            if (!outlineShown) {
                host.getOverlay().add(outline);
                outlineHost = new WeakReference<>(host);
                outlineShown = true;
                lastL = Integer.MIN_VALUE; // force new bounds in the new window
            }
            if (l != lastL || t != lastT || r != lastR || b != lastB) {
                lastL = l; lastT = t; lastR = r; lastB = b;
                outline.setBounds(l, t, r, b);
                outline.invalidateSelf();
            }
        } catch (Throwable t) {
            Log.e(TAG, "outline failed", t);
        }
    }
}
