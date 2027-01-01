package app.laftel.extension.player;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.WeakHashMap;

import app.laftel.extension.moment.MomentTrim;
import app.laftel.extension.settings.PatchSettings;
import app.laftel.extension.shared.RoundIcon;
import app.laftel.extension.shared.Utils;

/**
 * The floating bookmark button (Playback bookmarks patch): over the episode player, full screen or
 * on the player page (phone portrait page or tablet side-by-side page), whenever it is switched on. It can be dragged anywhere within the player;
 * the place is kept per orientation, relative to the player. A tap adds the playback position
 * (whole seconds) to the episode's bookmarks; a long press removes the bookmark added last.
 *
 * <p>Unlike the controller rows of {@link PlayerOverlay} it does not follow the controller: it has
 * its own layer over the activity content, shown while a player is on screen and hidden while the
 * app's settings drawer is open, in picture-in-picture and on the moment editor.
 *
 * <p>Against burn-in it fades to {@link Bookmarks#getIdleTransparency} after
 * {@link Bookmarks#getIdleDelay} without input, and is opaque again at the first input anywhere in
 * the window. The app's views keep most touches to themselves, so a proxy on the activity's
 * {@link Window.Callback} (as in SwipeControls) watches the input; it passes everything on.
 */
public final class BookmarkFloat {

    private static final String PREF_X = "bookmark.float_x_";
    private static final String PREF_Y = "bookmark.float_y_";
    private static final float DEFAULT_X = 0.94f;
    private static final float DEFAULT_Y = 0.62f;
    private static final float SIZE_DP = 44;
    private static final long RECHECK_MS = 500;
    private static final long FADE_MS = 400;
    /** Below this the button cannot be seen, and touches go to what is under it. */
    private static final float UNSEEN_ALPHA = 0.05f;

    /** Windows that already have the input watcher; weak values as in SwipeControls. */
    private static final Map<Window, WeakReference<InputWatcher>> watchers = new WeakHashMap<>();

    private BookmarkFloat() {
    }

    /** Sets up the layer of the player's window (once per window) and places the button. */
    static void install(View player) {
        try {
            if (!Bookmarks.isAvailable()) return;
            View root = player.getRootView();
            View content = root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            Host host = Host.find(root);
            if (host == null) host = new Host((ViewGroup) content, root);
            host.update();
        } catch (Throwable ex) {
            Utils.logException("Bookmark button: install failure", ex);
        }
    }

    /** Places the button of root's window again (setting changed, player detached). */
    static void update(View root) {
        try {
            Host host = Host.find(root);
            if (host != null) {
                host.update();
            } else if (Bookmarks.isAvailable() && Bookmarks.isButtonOn()) {
                View player = playerIn(root);
                if (player != null) install(player);
            }
        } catch (Throwable ex) {
            Utils.logException("Bookmark button: update failure", ex);
        }
    }

    /** Places the buttons of all windows with a player again (the setting changed). */
    static void updateAll() {
        java.util.Set<View> roots = new java.util.HashSet<>();
        for (View player : PlayerOverlay.attachedPlayers()) roots.add(player.getRootView());
        for (View root : roots) update(root);
    }

    /** Shows the buttons opaque and counts the idle time again (an idle setting changed). */
    static void wakeAll() {
        for (View player : PlayerOverlay.attachedPlayers()) {
            Host host = Host.find(player.getRootView());
            if (host != null) host.wake();
        }
    }

    /** Called by ActivityTracker on every activity resume. */
    public static void onActivityResumed(Activity activity) {
        try {
            if (!Bookmarks.isAvailable()) return;
            Window window = activity.getWindow();
            if (window == null) return;
            WeakReference<InputWatcher> installed = watchers.get(window);
            if (installed != null && installed.get() != null) {
                Host host = Host.find(window.peekDecorView());
                if (host != null) host.wake();
                return;
            }
            Window.Callback current = window.getCallback();
            if (current == null) return;
            InputWatcher watcher = new InputWatcher(current, window);
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, watcher));
            // Installed once per window; Sentry's later wrapper keeps it in the chain (TextCopy).
            watchers.put(window, new WeakReference<>(watcher));
            Utils.logDebug("Bookmark button: watching input of " + activity.getClass().getSimpleName());
        } catch (Throwable ex) {
            Utils.logException("Bookmark button: input watcher install failure", ex);
        }
    }

    /** Window.Callback proxy: tells the window's button about input, forwards everything. */
    private static final class InputWatcher implements InvocationHandler {
        final Window.Callback delegate;
        final WeakReference<Window> window;

        InputWatcher(Window.Callback delegate, Window window) {
            this.delegate = delegate;
            this.window = new WeakReference<>(window);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            String name = method.getName();
            if ("dispatchTouchEvent".equals(name) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent) {
                MotionEvent event = (MotionEvent) args[0];
                try {
                    // A finger that is down holds the button opaque; its moves say nothing new.
                    if (event.getActionMasked() != MotionEvent.ACTION_MOVE) {
                        Host host = host();
                        if (host != null) host.onTouch(event);
                    }
                } catch (Throwable ex) {
                    Utils.logException("Bookmark button: touch watcher failure", ex);
                }
                return delegate.dispatchTouchEvent(event);
            }
            if ("dispatchKeyEvent".equals(name) || "dispatchGenericMotionEvent".equals(name)) {
                try {
                    Host host = host();
                    if (host != null) host.wake();
                } catch (Throwable ex) {
                    Utils.logException("Bookmark button: input watcher failure", ex);
                }
            }
            if (method.getDeclaringClass() == Object.class) {
                if ("equals".equals(name)) return proxy == args[0];
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("toString".equals(name)) return "BookmarkFloat.InputWatcher(" + delegate + ")";
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException ex) {
                throw ex.getCause() != null ? ex.getCause() : ex;
            }
        }

        private Host host() {
            Window w = window.get();
            return w == null ? null : Host.find(w.peekDecorView());
        }
    }

    /** Whether the shown button covers window point (x, y) and takes the touches there. */
    static boolean contains(View root, float x, float y) {
        Host host = Host.find(root);
        if (host == null || host.layer.getVisibility() != View.VISIBLE || host.letsTouchesThrough()) return false;
        int[] at = new int[2];
        host.button.getLocationInWindow(at);
        return x >= at[0] && y >= at[1] && x < at[0] + host.button.getWidth() && y < at[1] + host.button.getHeight();
    }

    private static View playerIn(View root) {
        View player = PlayerOverlay.Host.findFullScreenPlayer(root);
        return player != null ? player : PlayerOverlay.Host.findPortraitPlayer(root);
    }

    static final class Host implements ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener {

        private final View root;
        private final ViewGroup content;
        final FrameLayout layer;
        final View button;
        private final float density;

        private View player;
        private int geometry;
        private long checkedAt;
        /** {@link #recheck} is posted. */
        private boolean recheckPosted;
        private final Runnable recheck = () -> {
            recheckPosted = false;
            update();
        };
        private boolean dragging;
        private boolean loggedShown;
        /** A finger is down in the window. */
        private boolean touching;
        /** The gesture began on a button that could not be seen: it is not for the button. */
        private boolean passing;
        /** Until then a new gesture may be the second tap of a double tap that began that way. */
        private long passUntil;
        private final Runnable fade = this::fade;

        static Host find(View root) {
            View content = root == null ? null : root.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return null;
            ViewGroup group = (ViewGroup) content;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                Object tag = group.getChildAt(i).getTag();
                if (tag instanceof Host) return (Host) tag;
            }
            return null;
        }

        Host(ViewGroup content, View root) {
            this.root = root;
            this.content = content;
            Context context = content.getContext();
            density = context.getResources().getDisplayMetrics().density;

            layer = new FrameLayout(context);
            layer.setTag(this);
            layer.setClickable(false);
            layer.setFocusable(false);
            layer.setVisibility(View.GONE);

            button = new View(context) {
                @Override
                public boolean dispatchTouchEvent(MotionEvent event) {
                    if (event.getActionMasked() == MotionEvent.ACTION_DOWN && letsTouchesThrough()) return false;
                    return super.dispatchTouchEvent(event);
                }
            };
            button.setBackground(new BookmarkIcon(density));
            button.setContentDescription("북마크 추가. 길게 누르면 마지막 북마크 삭제");
            button.setClickable(true);
            button.setLongClickable(true);
            setUpTouch();
            int size = Math.round(SIZE_DP * density);
            layer.addView(button, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.START));

            content.addView(layer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnPreDrawListener(this);
            Utils.logInfo("Bookmark button installed");
        }

        private void dispose() {
            layer.setVisibility(View.GONE);
            layer.removeCallbacks(recheck);
            recheckPosted = false;
            stopIdle();
            ViewTreeObserver observer = root.getViewTreeObserver();
            observer.removeOnGlobalLayoutListener(this);
            observer.removeOnPreDrawListener(this);
            ViewParent parent = layer.getParent();
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(layer);
        }

        @Override
        public void onGlobalLayout() {
            update();
        }

        @Override
        public boolean onPreDraw() {
            try {
                if (dragging) return true;
                // Players move and the drawer slides without a layout pass.
                if (layer.getVisibility() == View.VISIBLE || Bookmarks.isButtonOn()) {
                    long now = SystemClock.uptimeMillis();
                    if (playerGeometry() != geometry || now - checkedAt >= RECHECK_MS
                            || (layer.getVisibility() == View.VISIBLE && AppMenu.isKnownDrawerOpen(root))) {
                        update();
                    } else if (player != null && !recheckPosted) {
                        // This may be the last frame of a closing sheet (see PlayerOverlay).
                        recheckPosted = true;
                        layer.postDelayed(recheck, RECHECK_MS - (now - checkedAt));
                    }
                }
            } catch (Throwable ex) {
                Utils.logException("Bookmark button: pre-draw failure", ex);
            }
            return true;
        }

        private int playerGeometry() {
            View p = player;
            if (p == null || !p.isAttachedToWindow()) return 0;
            int[] at = new int[2];
            p.getLocationInWindow(at);
            return java.util.Arrays.hashCode(new int[]{at[0], at[1], p.getWidth(), p.getHeight(),
                    root.getWidth(), root.getHeight()});
        }

        void update() {
            try {
                checkedAt = SystemClock.uptimeMillis();
                if (layer.getParent() != content || content.getParent() == null) {
                    dispose();
                    return;
                }
                if (dragging) return;
                View found = Bookmarks.isAvailable() && Bookmarks.isButtonOn() && !isInPictureInPicture()
                        ? playerIn(root) : null;
                player = found;
                geometry = playerGeometry();
                if (found == null || Bookmarks.episodeOf(found) == null
                        || ((PlayerAccess) found).patch_getDurationMs() <= 0
                        || AppMenu.isDrawerOpen(root) || MomentTrim.hasEditorPreview(root)
                        || (!isFullScreen(found) && isPageCovered(found))) {
                    hide();
                    return;
                }
                if (PlayerOverlay.needsFront(content, layer)) layer.bringToFront();
                place(found);
                if (layer.getVisibility() != View.VISIBLE) {
                    layer.setVisibility(View.VISIBLE);
                    wake();
                    if (!loggedShown) {
                        loggedShown = true;
                        Utils.logDebug("Bookmark button shown");
                    }
                }
            } catch (Throwable ex) {
                Utils.logException("Bookmark button: update failure", ex);
                hide();
            }
        }

        /** Portrait: a sheet or its dim is over the page (the ⋮ sheet, comments); see PlayerOverlay. */
        private boolean isPageCovered(View p) {
            PlayerOverlay.Host overlay = PlayerOverlay.Host.find(root);
            return overlay != null && overlay.isPageBelowCovered(p);
        }

        private void hide() {
            if (layer.getVisibility() == View.GONE) return;
            layer.setVisibility(View.GONE);
            stopIdle();
        }

        // ---- idle ----

        /** A touch event of the window other than a move, before any view gets it. */
        void onTouch(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    passing = isUnseen() || event.getEventTime() < passUntil;
                    touching = true;
                    wake();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    passUntil = passing ? event.getEventTime() + ViewConfiguration.getDoubleTapTimeout() : 0;
                    passing = false;
                    touching = false;
                    wake();
                    break;
                default:
                    break;
            }
        }

        /** Input: opaque at once, and the idle time starts again (not while a finger is down). */
        void wake() {
            stopIdle();
            if (touching || layer.getVisibility() != View.VISIBLE) return;
            int delay = Bookmarks.getIdleDelay();
            if (delay != Bookmarks.IDLE_NEVER) layer.postDelayed(fade, delay);
        }

        private void stopIdle() {
            layer.removeCallbacks(fade);
            button.animate().cancel();
            button.setAlpha(1f);
        }

        private void fade() {
            try {
                if (touching || layer.getVisibility() != View.VISIBLE) return;
                int transparency = Bookmarks.getIdleTransparency();
                button.animate().alpha(1f - transparency / 100f).setDuration(FADE_MS).start();
                Utils.logDebug("Bookmark button: idle, " + transparency + "% transparent");
            } catch (Throwable ex) {
                Utils.logException("Bookmark button: fade failure", ex);
            }
        }

        private boolean isUnseen() {
            return button.getAlpha() < UNSEEN_ALPHA;
        }

        boolean letsTouchesThrough() {
            return passing || isUnseen();
        }

        /** Whether p fills the window (full screen), not the player page's player. */
        private boolean isFullScreen(View p) {
            return PlayerOverlay.Host.findFullScreenPlayer(root) == p;
        }

        /**
         * The saved place's key: full screen ("land"), the phone page ("port") or the tablet
         * side-by-side page ("side", a landscape window with a smaller player).
         */
        private String placeKey(View p) {
            if (isFullScreen(p)) return "land";
            return root.getWidth() > root.getHeight() ? "side" : "port";
        }

        /** At the saved place (fractions of the room the player leaves for the button). */
        private void place(View p) {
            String key = placeKey(p);
            SharedPreferences prefs = PatchSettings.prefs();
            float fx = prefs == null ? DEFAULT_X : prefs.getFloat(PREF_X + key, DEFAULT_X);
            float fy = prefs == null ? DEFAULT_Y : prefs.getFloat(PREF_Y + key, DEFAULT_Y);
            int[] room = room(p);
            button.setTranslationX(room[0] + clamp(fx) * (room[2] - room[0]));
            button.setTranslationY(room[1] + clamp(fy) * (room[3] - room[1]));
        }

        /** Layer coordinates the button's top left corner may take: {minX, minY, maxX, maxY}. */
        private int[] room(View p) {
            int[] layerAt = new int[2];
            layer.getLocationInWindow(layerAt);
            int[] at = new int[2];
            p.getLocationInWindow(at);
            int size = button.getLayoutParams().width;
            int left = at[0] - layerAt[0];
            int top = at[1] - layerAt[1];
            return new int[]{left, top, Math.max(left, left + p.getWidth() - size),
                    Math.max(top, top + p.getHeight() - size)};
        }

        private static float clamp(float value) {
            return Math.max(0f, Math.min(1f, value));
        }

        private void savePlace() {
            View p = player;
            SharedPreferences prefs = PatchSettings.prefs();
            if (p == null || prefs == null) return;
            int[] room = room(p);
            float fx = room[2] > room[0] ? (button.getTranslationX() - room[0]) / (room[2] - room[0]) : 0f;
            float fy = room[3] > room[1] ? (button.getTranslationY() - room[1]) / (room[3] - room[1]) : 0f;
            String key = placeKey(p);
            prefs.edit().putFloat(PREF_X + key, clamp(fx)).putFloat(PREF_Y + key, clamp(fy)).apply();
        }

        // ---- touch ----

        @SuppressLint("ClickableViewAccessibility")
        private void setUpTouch() {
            int slop = ViewConfiguration.get(button.getContext()).getScaledTouchSlop();
            long longPress = ViewConfiguration.getLongPressTimeout();
            Handler handler = new Handler(Looper.getMainLooper());
            float[] start = new float[4]; // raw x, raw y, translation x, translation y
            boolean[] longPressed = new boolean[1];
            Runnable onLongPress = () -> {
                if (dragging || !button.isShown()) return;
                longPressed[0] = true;
                button.setPressed(false);
                button.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                try {
                    removeLast();
                } catch (Throwable ex) {
                    Utils.logException("Bookmark button: remove failure", ex);
                }
            };
            button.setOnTouchListener((v, event) -> {
                try {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            start[0] = event.getRawX();
                            start[1] = event.getRawY();
                            start[2] = v.getTranslationX();
                            start[3] = v.getTranslationY();
                            longPressed[0] = false;
                            dragging = false;
                            v.setPressed(true);
                            handler.postDelayed(onLongPress, longPress);
                            return true;
                        case MotionEvent.ACTION_MOVE: {
                            float dx = event.getRawX() - start[0];
                            float dy = event.getRawY() - start[1];
                            if (!dragging && !longPressed[0] && Math.hypot(dx, dy) > slop) {
                                dragging = true;
                                handler.removeCallbacks(onLongPress);
                                v.setPressed(false);
                                ViewParent parent = layer.getParent();
                                if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                            }
                            if (dragging && player != null) {
                                int[] room = room(player);
                                v.setTranslationX(Math.max(room[0], Math.min(room[2], start[2] + dx)));
                                v.setTranslationY(Math.max(room[1], Math.min(room[3], start[3] + dy)));
                            }
                            return true;
                        }
                        case MotionEvent.ACTION_UP:
                            handler.removeCallbacks(onLongPress);
                            v.setPressed(false);
                            if (dragging) {
                                dragging = false;
                                savePlace();
                            } else if (!longPressed[0]) {
                                v.performClick();
                            }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            handler.removeCallbacks(onLongPress);
                            v.setPressed(false);
                            if (dragging) {
                                dragging = false;
                                savePlace();
                            }
                            return true;
                        default:
                            return true;
                    }
                } catch (Throwable ex) {
                    dragging = false;
                    Utils.logException("Bookmark button: touch failure", ex);
                    return true;
                }
            });
            // Touch goes through the listener above; these also serve accessibility actions.
            button.setOnClickListener(v -> {
                try {
                    wake();
                    add();
                } catch (Throwable ex) {
                    Utils.logException("Bookmark button: add failure", ex);
                }
            });
            button.setOnLongClickListener(v -> {
                try {
                    wake();
                    removeLast();
                } catch (Throwable ex) {
                    Utils.logException("Bookmark button: remove failure", ex);
                }
                return true;
            });
        }

        private void add() {
            View p = player;
            String episode = p == null ? null : Bookmarks.episodeOf(p);
            if (episode == null) return;
            PlayerAccess access = (PlayerAccess) p;
            long duration = access.patch_getDurationMs();
            long position = access.patch_getPositionMs();
            if (duration <= 0 || position < 0) return;
            int second = (int) (position / 1000);
            String label = Bookmarks.format(second);
            if (Bookmarks.add(episode, second, null)) {
                Utils.logDebug("Bookmarks: added " + second + " s to " + episode);
                toast("북마크 추가: " + label);
            } else {
                toast("이미 있는 북마크입니다: " + label);
            }
        }

        private void removeLast() {
            View p = player;
            String episode = p == null ? null : Bookmarks.episodeOf(p);
            if (episode == null) return;
            Integer removed = Bookmarks.removeLast(episode);
            if (removed == null) {
                toast("삭제할 북마크가 없습니다");
            } else {
                Utils.logDebug("Bookmarks: removed last " + removed + " s from " + episode);
                toast("북마크 삭제: " + Bookmarks.format(removed));
            }
        }

        private void toast(String text) {
            Toast.makeText(button.getContext(), text, Toast.LENGTH_SHORT).show();
        }

        private boolean isInPictureInPicture() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false;
            android.app.Activity activity = PlayerOverlay.activityOf(content.getContext());
            return activity != null && activity.isInPictureInPictureMode();
        }
    }

    /** A white bookmark ribbon with a plus. */
    private static final class BookmarkIcon extends RoundIcon {
        private final Path path = new Path();

        BookmarkIcon(float density) {
            super(density);
        }

        @Override
        protected void drawGlyph(Canvas canvas, float cx, float cy) {
            // Ribbon: 14 x 18dp, notch at the bottom.
            float w = 7 * density;
            float h = 9 * density;
            path.reset();
            path.moveTo(cx - w, cy - h);
            path.lineTo(cx + w, cy - h);
            path.lineTo(cx + w, cy + h);
            path.lineTo(cx, cy + h - 5 * density);
            path.lineTo(cx - w, cy + h);
            path.close();
            color(0xFFFFFFFF);
            canvas.drawPath(path, paint);

            // Plus, cut out in the ribbon's color of the background.
            color(0xFF333333);
            paint.setStrokeWidth(2 * density);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            float py = cy - 2 * density;
            float arm = 3.5f * density;
            canvas.drawLine(cx - arm, py, cx + arm, py, paint);
            canvas.drawLine(cx, py - arm, cx, py + arm, paint);
        }
    }
}
