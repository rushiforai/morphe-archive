package app.voidhack.extension.applemusic.predictiveback;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.window.BackEvent;
import android.window.OnBackAnimationCallback;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.shared.DialogBack;

/** Only the selected patch injects init into AppleMusicApplication. */
public final class PredictiveBack implements Application.ActivityLifecycleCallbacks {
    private static volatile boolean initialized;
    private static final WeakHashMap<Dialog, WeakReference<PredictiveDialogBack>> dialogs = new WeakHashMap<>();
    private static final WeakHashMap<Window, WeakReference<ActivityBack>> windows = new WeakHashMap<>();
    private static final WeakHashMap<Window, History> histories = new WeakHashMap<>();

    public static void init(Application application) {
        if (initialized) return;
        initialized = true;
        DialogBack.register(new DialogBack.Hooks() {
            @Override public boolean enabled() { return PredictiveBack.enabled(); }
            @Override public void prepare(Dialog dialog) { PredictiveBack.prepare(dialog); }
            @Override public void attach(Dialog dialog, View content) { PredictiveBack.attach(dialog, content); }
            @Override public void attach(Dialog dialog, View content, BooleanSupplier canClose) { PredictiveBack.attach(dialog, content, canClose); }
            @Override public void attachSheet(Dialog dialog, View sheet) { PredictiveBack.attachSheet(dialog, sheet); }
            @Override public void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose) { PredictiveBack.attachSheet(dialog, sheet, canClose); }
            @Override public void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose, Runnable dismiss) {
                PredictiveBack.attachSheet(dialog, sheet, canClose, dismiss);
            }
            @Override public void cancel(Dialog dialog) { PredictiveBack.cancel(dialog); }
            @Override public void onBack(Dialog dialog, Runnable action) { PredictiveBack.onBack(dialog, action); }
            @Override public void close(Dialog dialog, Runnable action) { PredictiveBack.close(dialog, action); }
        });
        if (enabled()) application.registerActivityLifecycleCallbacks(new PredictiveBack());
    }

    public static boolean enabled() {
        return BackPolicy.enabled(initialized, Build.VERSION.SDK_INT);
    }

    // Bind to the same BottomSheetBehavior state as Now Playing swipe gestures.
    private static int sheetState(View sheet) { return 4; }

    /** Configure translucency before show so the moving content reveals the window below. */
    public static void prepare(Dialog dialog) {
        if (!enabled()) return;
        Window window = dialog.getWindow();
        if (window == null) return;
        window.setFormat(PixelFormat.TRANSLUCENT);
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    public static void attach(Dialog dialog, View content) {
        if (enabled()) attach(dialog, content, () -> true);
    }

    public static void attach(Dialog dialog, View content, BooleanSupplier canClose) {
        if (!enabled() || dialog.getWindow() == null) return;
        new PredictiveDialogBack(dialog, content, canClose, null).register();
    }

    public static void attachSheet(Dialog dialog, View sheet) {
        attachSheet(dialog, sheet, () -> true);
    }

    public static void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose) {
        if (enabled()) attachSheet(dialog, sheet, canClose, dialog::cancel);
    }

    public static void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose, Runnable dismiss) {
        if (!initialized) return;
        if (enabled()) new PredictiveDialogBack(dialog, sheet, canClose, dismiss).register();
        else onBack(dialog, () -> {
            if (canClose.getAsBoolean()) dismiss.run();
        });
    }

    /** Hand off the current translation to the sheet's own exit animator. */
    public static void cancel(Dialog dialog) {
        if (!enabled()) return;
        WeakReference<PredictiveDialogBack> ref = dialogs.get(dialog);
        PredictiveDialogBack back = ref == null ? null : ref.get();
        if (back != null) {
            back.tracking = false;
            back.stop();
        }
    }

    // Android 13 also dispatches back without a key event. Preserve unsaved-edit prompts.
    public static void onBack(Dialog dialog, Runnable action) {
        if (!initialized || Build.VERSION.SDK_INT < 33) return;
        OnBackInvokedCallback callback = action::run;
        OnBackInvokedDispatcher dispatcher = dialog.getOnBackInvokedDispatcher();
        dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
        dialog.getWindow().getDecorView().addOnAttachStateChangeListener(new DetachListener() {
            @Override public void onViewDetachedFromWindow(View view) {
                dispatcher.unregisterOnBackInvokedCallback(callback);
                view.removeOnAttachStateChangeListener(this);
            }
        });
    }

    public static void close(Dialog dialog, Runnable action) {
        if (!enabled()) {
            action.run();
            return;
        }
        WeakReference<PredictiveDialogBack> ref = dialogs.get(dialog);
        PredictiveDialogBack back = ref == null ? null : ref.get();
        // Busy repair pages use their toolbar action to request a stop.
        if (back == null || !back.canClose.getAsBoolean()) action.run();
        else back.close(action, direction(back.view, BackPolicy.EDGE_NONE));
    }

    private static int direction(View view, int swipeEdge) {
        return BackPolicy.direction(swipeEdge, view.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
    }

    private abstract static class DetachListener implements View.OnAttachStateChangeListener {
        @Override public void onViewAttachedToWindow(View view) {}
    }

    private abstract static class Motion extends DetachListener implements OnBackAnimationCallback {
        private ValueAnimator animator;
        float progress;

        abstract void apply(float value);

        void stop() {
            if (animator != null) {
                animator.removeAllListeners();
                animator.cancel();
                animator = null;
            }
        }

        void animate(float target, Runnable end) {
            animate(progress, target, Math.round(220 * Math.abs(target - progress)),
                    a -> apply((float) a.getAnimatedValue()), end);
        }

        void animate(float from, float target, long duration, ValueAnimator.AnimatorUpdateListener update, Runnable end) {
            stop();
            animator = ValueAnimator.ofFloat(from, target);
            animator.setDuration(duration);
            animator.setInterpolator(new PathInterpolator(0.25f, 0.1f, 0.2f, 1f));
            animator.addUpdateListener(update);
            animator.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator animation) {
                    animator = null;
                    end.run();
                }
            });
            animator.start();
        }
    }

    private static final class PredictiveDialogBack extends Motion {
        private final Dialog dialog;
        private final View view;
        private final BooleanSupplier canClose;
        private final Runnable dismissSheet;
        private final ColorDrawable scrim = new ColorDrawable(Color.TRANSPARENT);
        private boolean closing;
        private boolean tracking;
        private int direction;

        PredictiveDialogBack(Dialog dialog, View view, BooleanSupplier canClose, Runnable dismissSheet) {
            this.dialog = dialog;
            this.view = view;
            this.canClose = canClose;
            this.dismissSheet = dismissSheet;
        }

        void register() {
            if (dialogs.containsKey(dialog)) return;
            dialogs.put(dialog, new WeakReference<>(this));
            if (dismissSheet == null) dialog.getWindow().setBackgroundDrawable(scrim);
            view.addOnAttachStateChangeListener(this);
            dialog.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
        }

        @Override public void onViewDetachedFromWindow(View v) {
            dialogs.remove(dialog);
            dialog.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(this);
            view.removeOnAttachStateChangeListener(this);
            stop();
            tracking = false;
            if (dismissSheet == null) apply(0f);
        }

        @Override public void onBackStarted(BackEvent event) {
            if (closing || !canClose.getAsBoolean()) return;
            stop();
            tracking = true;
            direction = direction(view, event.getSwipeEdge());
            if (dismissSheet != null) {
                // Finish any entrance animation before following the user's finger.
                view.animate().cancel();
                view.setAlpha(1f);
            }
            apply(0f);
        }

        @Override public void onBackProgressed(BackEvent event) {
            if (tracking && canClose.getAsBoolean()) apply(BackPolicy.progress(event.getProgress()));
        }

        @Override public void onBackCancelled() {
            if (!tracking) return;
            tracking = false;
            if (progress != 0f) animate(0f, () -> {});
        }

        @Override public void onBackInvoked() {
            if (closing) return;
            if (!canClose.getAsBoolean()) {
                onBackCancelled();
            } else if (dismissSheet != null) {
                tracking = false;
                closing = true;
                stop();
                dismissSheet.run();
            } else {
                close(dialog::cancel, tracking ? direction : direction(view, BackPolicy.EDGE_NONE));
            }
        }

        void close(Runnable action, int direction) {
            if (closing) return;
            tracking = false;
            closing = true;
            this.direction = direction;
            animate(1f, () -> {
                if (dialog.isShowing() && canClose.getAsBoolean()) action.run();
                closing = false;
                if (dialog.isShowing()) apply(0f);
            });
        }

        @Override void apply(float value) {
            progress = value;
            if (dismissSheet != null) {
                view.setTranslationY(view.getHeight() * 0.2f * value);
            } else {
                view.setTranslationX(BackPolicy.slide(view.getWidth(), direction, value));
                scrim.setColor(Color.argb(value == 0f ? 0 : BackPolicy.scrim(value), 0, 0, 0));
            }
        }
    }

    private static Window windowOf(View view) {
        Context context = view.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) {
            context = ((ContextWrapper) context).getBaseContext();
        }
        return context instanceof Activity activity && !activity.isDestroyed() ? activity.getWindow() : null;
    }

    public static void opened(Object fragment, View page) {
        if (!enabled() || fragment == null || page == null) return;
        Window window = windowOf(page);
        if (window != null) histories.computeIfAbsent(window, ignored -> new History()).opened(window, fragment, page);
    }

    public static boolean toolbarUp(View view, View.OnClickListener click) {
        if (!enabled()) return false;
        WeakReference<ActivityBack> ref = windows.get(windowOf(view));
        ActivityBack back = ref == null ? null : ref.get();
        // Bypass only while synchronously replaying the deferred toolbar click.
        return back != null && !back.replaying && view.getRootView() == back.decor
                && back.button(() -> click.onClick(view));
    }

    public static void composeUp(View view, Object controller) {
        if (!toolbarUp(view, ignored -> navigateUp(controller))) navigateUp(controller);
    }

    // Bound to the same NavController.navigateUp() call as the Compose arrow.
    private static void navigateUp(Object controller) {}

    // Each fragment needs a distinct preview key, even for consecutive playlists.
    private static final class Page {
        final String type;

        Page(String type) {
            this.type = type;
        }
    }

    private static final class Preview {
        final Bitmap bitmap;
        final int x, y, hostWidth, hostHeight;

        Preview(ViewGroup host, int x, int y) {
            this.x = x;
            this.y = y;
            hostWidth = host.getWidth();
            hostHeight = host.getHeight();
            float scale = Math.min(0.5f, 1440f / Math.max(hostWidth, hostHeight));
            bitmap = Bitmap.createBitmap(Math.max(1, Math.round(hostWidth * scale)),
                    Math.max(1, Math.round(hostHeight * scale)), Bitmap.Config.ARGB_8888);
        }

        boolean matches(ViewGroup host, int[] location) {
            host.getLocationInWindow(location);
            return location[0] == x && location[1] == y && !bitmap.isRecycled()
                    && BackPolicy.matchesHost(hostWidth, hostHeight, host.getWidth(), host.getHeight());
        }
    }

    // No value in the history references the window, a fragment or a view. The same
    // fragment can recreate its view while returning from a child page.
    private static final class History {
        final WeakHashMap<View, Page> pages = new WeakHashMap<>();
        final WeakHashMap<View, Page> predecessors = new WeakHashMap<>();
        final WeakHashMap<Object, Page> fragments = new WeakHashMap<>();
        final BackPolicy.Previews<Preview> previews = new BackPolicy.Previews<>(p -> p.bitmap.getAllocationByteCount());
        private Object pendingFrame;
        int generation;

        // PixelCopy reads the last submitted buffer, even after overlay removal.
        void overlayRemoved(View decor) {
            if (!decor.isAttachedToWindow() || !decor.isHardwareAccelerated()) return;
            Object frame = new Object();
            pendingFrame = frame;
            decor.getViewTreeObserver().registerFrameCommitCallback(() -> {
                if (pendingFrame == frame) pendingFrame = null;
            });
            decor.invalidate();
        }

        void opened(Window window, Object fragment, View page) {
            if (pages.containsKey(page)) return;
            // A new editor can replace the target even though it never gets a preview.
            generation++;
            Page token = fragments.get(fragment);
            boolean returning = token != null;
            if (!returning) {
                WeakReference<ActivityBack> ref = windows.get(window);
                ActivityBack back = ref == null ? null : ref.get();
                if (back != null) back.onForwardNavigation();
                token = new Page(fragment.getClass().getName());
                fragments.put(fragment, token);
            }
            if (!BackPolicy.supportsPage(token.type)) return;
            pages.put(page, token);
            if (!(page.getParent() instanceof ViewGroup host)) return;
            int index = host.indexOfChild(page);
            Page previous = index > 0 ? pages.get(host.getChildAt(index - 1)) : null;
            if (previous != null) predecessors.put(page, previous);
            if (returning || pendingFrame != null) return;

            // Request the last presented frame before the new view draws. Never
            // intercept touches or render a second view hierarchy on the UI thread.
            View decor = window.peekDecorView();
            // PopupWindow and bottom-sheet overlays can own focus while MainActivity stays resumed.
            // PixelCopy targets the activity window surface, so focus is not a capture prerequisite.
            if (!windows.containsKey(window) || decor == null || !decor.isAttachedToWindow()
                    || !decor.isHardwareAccelerated() || host.getRootView() != decor
                    || !host.isAttachedToWindow() || host.getWidth() <= 0 || host.getHeight() <= 0
                    || (window.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) return;
            int[] location = new int[2];
            host.getLocationInWindow(location);
            Rect source = new Rect(location[0], location[1],
                    location[0] + host.getWidth(), location[1] + host.getHeight());
            if (source.left < 0 || source.top < 0 || source.right > decor.getWidth()
                    || source.bottom > decor.getHeight() || !previews.beginCapture()) return;
            try {
                Preview frame = new Preview(host, source.left, source.top);
                Page key = token;
                PixelCopy.request(window, source, frame.bitmap, result ->
                        previews.finishCapture(key, result == PixelCopy.SUCCESS ? frame : null),
                        new Handler(Looper.getMainLooper()));
            } catch (OutOfMemoryError ignored) {
                previews.allocationFailed();
            } catch (IllegalArgumentException ignored) {
                // The source surface can disappear during a configuration change.
                previews.finishCapture(token, null);
            }
        }
    }

    /** The outgoing page can outlive its gesture while the fragment transaction completes. */
    private static final class PageSlide {
        private final View page;
        private final float origin;
        private final float alpha;
        private final Drawable original;
        private final Drawable temporary;

        PageSlide(Activity owner, View page) {
            this.page = page;
            origin = page.getTranslationX();
            alpha = page.getAlpha();
            original = page.getBackground();
            // Keep text legible when a transparent page slides over its predecessor.
            if (original != null && original.getOpacity() == PixelFormat.OPAQUE) {
                temporary = null;
                return;
            }
            int fallback = page.getResources().getConfiguration().isNightModeActive() ? Color.BLACK : Color.WHITE;
            int color = SettingsPage.resolveColor(owner, "background_color", fallback);
            Drawable fill = new ColorDrawable(color | 0xff000000);
            temporary = original == null ? fill : new LayerDrawable(new Drawable[]{fill, original});
            setBackground(temporary);
            if (temporary instanceof LayerDrawable layers) original.setCallback(layers);
        }

        private void setBackground(Drawable background) {
            boolean relative = page.isPaddingRelative();
            int left = relative ? page.getPaddingStart() : page.getPaddingLeft();
            int right = relative ? page.getPaddingEnd() : page.getPaddingRight();
            int top = page.getPaddingTop(), bottom = page.getPaddingBottom();
            page.setBackground(background);
            if (relative) page.setPaddingRelative(left, top, right, bottom);
            else page.setPadding(left, top, right, bottom);
        }

        void restore() {
            page.setTranslationX(origin);
            if (temporary != null && page.getBackground() == temporary) setBackground(original);
        }
    }

    /** One dispatcher callback per resumed window. Never modify the native touch stream. */
    private static final class ActivityBack extends Motion implements ViewTreeObserver.OnPreDrawListener {
        private final Activity owner;
        private final View decor;
        private final History history;
        private final BackPolicy.Gesture gesture = new BackPolicy.Gesture();
        private final int sheetId;
        private final int[] location = new int[2];
        private final Rect area = new Rect();
        private final Rect bounds = new Rect();
        private WeakReference<View> playerRef = new WeakReference<>(null);
        private View moving;
        private boolean registered;
        private boolean replaying;
        private boolean disposed;
        private boolean vertical;
        private int direction;
        private float origin;
        private BitmapDrawable preview;
        private ViewGroup host;
        private final ColorDrawable shade = new ColorDrawable(Color.BLACK);
        private PageSlide slide;
        private Preview snapshot;
        private Handoff handoff;
        private Runnable pendingDrop;

        ActivityBack(Activity owner) {
            this.owner = owner;
            decor = owner.getWindow().getDecorView();
            history = histories.computeIfAbsent(owner.getWindow(), ignored -> new History());
            sheetId = owner.getResources().getIdentifier("player_sheet_container", "id", owner.getPackageName());
            decor.addOnAttachStateChangeListener(this);
            decor.getViewTreeObserver().addOnPreDrawListener(this);
        }

        @Override public void onViewDetachedFromWindow(View v) {
            windows.remove(owner.getWindow());
            histories.remove(owner.getWindow());
            dispose();
        }

        void dispose() {
            disposed = true;
            decor.removeOnAttachStateChangeListener(this);
            ViewTreeObserver observer = decor.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnPreDrawListener(this);
            cancelHandoff();
            register(false);
            reset();
            playerRef.clear();
        }

        private void register(boolean needed) {
            if (registered == needed) return;
            registered = needed;
            OnBackInvokedDispatcher dispatcher = owner.getOnBackInvokedDispatcher();
            if (needed) dispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
            else dispatcher.unregisterOnBackInvokedCallback(this);
        }

        @Override public boolean onPreDraw() {
            if ((moving == null || pendingDrop != null) && gesture.idle()) register(target(false) != null);
            if (host != null && !backdropReady()) clearPreview();
            return true;
        }

        private int playerState() {
            View player = playerRef.get();
            if (sheetId != 0 && (player == null || !player.isAttachedToWindow())) {
                player = decor.findViewById(sheetId);
                if (player != null) playerRef = new WeakReference<>(player);
            }
            if (player != null && player.isShown()) {
                try {
                    return sheetState(player);
                } catch (IllegalArgumentException ignored) {
                    // A layout without BottomSheetBehavior owns its own navigation.
                    return -1;
                }
            }
            return 5;
        }

        private View target(boolean starting) {
            if (!decor.hasWindowFocus() || owner.isFinishing() || owner.isDestroyed()) return null;
            int state = playerState();
            // Both collapsed and hidden sheets leave the page underneath active.
            if (state != 4 && state != 5) {
                return BackPolicy.previewPlayer(state, decor.getWidth(), decor.getHeight()) ? playerRef.get() : null;
            }
            for (View page : history.pages.keySet()) {
                // Only inspect sibling overlays when a gesture actually starts.
                if (page.isShown() && page.getAlpha() > 0f && page.getGlobalVisibleRect(area)
                        && (!starting || !covered(page))) {
                    if (starting && !canPreview(page)) return null;
                    return page;
                }
            }
            return null;
        }

        private boolean canPreview(View page) {
            String type = history.pages.get(page).type;
            // Each playlist header includes the same search layout. Only the real
            // input becomes visible in search mode, even after the IME loses focus.
            boolean searching = BackPolicy.PLAYLIST.equals(type)
                    && (searchShown(page, "uber_search_filter") || searchShown(page, "non_uber_search_filter"));
            return BackPolicy.supportsPage(type, searching);
        }

        private boolean searchShown(View page, String filter) {
            int filterId = owner.getResources().getIdentifier(filter, "id", owner.getPackageName());
            View container = filterId == 0 ? null : page.findViewById(filterId);
            if (container == null || !container.isShown()) return false;
            int inputId = owner.getResources().getIdentifier("search_view", "id", owner.getPackageName());
            View input = inputId == 0 ? null : container.findViewById(inputId);
            return input != null && input.isShown();
        }

        // Nested pager items and views behind another page must never own back.
        private boolean covered(View page) {
            for (View child = page; child.getParent() instanceof ViewGroup parent; child = parent) {
                if (history.pages.containsKey(parent)) return true;
                for (int i = parent.indexOfChild(child) + 1; i < parent.getChildCount(); i++) {
                    if (blocks(parent.getChildAt(i), area)) return true;
                }
            }
            return false;
        }

        private boolean coversArea(View view, Rect reference) {
            return view.getVisibility() == View.VISIBLE && view.getAlpha() >= 0.5f
                    && view.getGlobalVisibleRect(bounds) && bounds.intersect(reference)
                    && BackPolicy.coversHost(bounds.width(), bounds.height(), reference.width(), reference.height());
        }

        private boolean blocks(View view, Rect reference) {
            if (!coversArea(view, reference)) return false;
            Drawable background = view.getBackground();
            if (history.pages.containsKey(view) || view.isClickable() || (background != null && background.getAlpha() > 127
                    && background.getOpacity() != PixelFormat.TRANSPARENT)) return true;
            if (view instanceof ViewGroup group) {
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (blocks(group.getChildAt(i), reference)) return true;
                }
            }
            return false;
        }

        @Override public void onBackStarted(BackEvent event) {
            if (!registered || !gesture.start(history.generation)) return;
            prepareSlide(event.getSwipeEdge());
        }

        private void prepareSlide(int edge) {
            cancelHandoff();
            clearMotion();
            View target = target(true);
            // Button presses leave Now Playing's native sheet collapse untouched.
            if (target == null || (edge == BackPolicy.EDGE_NONE && target == playerRef.get())) return;
            moving = target;
            moving.addOnAttachStateChangeListener(detached);
            vertical = moving == playerRef.get();
            origin = vertical ? moving.getTranslationY() : moving.getTranslationX();
            if (vertical || !(moving.getParent() instanceof ViewGroup parent)) return;
            direction = direction(moving, edge);
            host = parent;
            Preview frame = history.previews.get(history.pages.get(moving));
            if (frame != null && canSlide(frame)) {
                // Clip only during the slide. The same drawable covers the whole host after dispatch.
                snapshot = frame;
                preview = new BitmapDrawable(moving.getResources(), frame.bitmap) {
                    @Override public void draw(Canvas canvas) {
                        int save = canvas.save();
                        if (this != preview || canvas.clipRect(shade.getBounds())) super.draw(canvas);
                        canvas.restoreToCount(save);
                    }
                };
                host.getOverlay().add(preview);
            } else if (!canSlide(null)) {
                host = null;
                return;
            }
            slide = new PageSlide(owner, moving);
            host.getOverlay().add(shade);
            apply(0f);
        }

        private boolean canSlide(Preview frame) {
            if (frame != null && !frame.matches(host, location)) return false;
            return BackPolicy.canSlide(frame == null ? 0 : frame.bitmap.getWidth(),
                    frame == null ? 0 : frame.bitmap.getHeight(),
                    host.getWidth(), host.getHeight(), frame == null && hasLivePredecessor());
        }

        // Only the page directly beneath this one when it opened can stand in for a snapshot.
        private boolean hasLivePredecessor() {
            Object previous = history.predecessors.get(moving);
            int index = host.indexOfChild(moving);
            if (previous == null || index <= 0) return false;
            View below = host.getChildAt(index - 1);
            return previous == history.pages.get(below) && below.isAttachedToWindow() && below.isShown()
                    && below.isOpaque() && below.getAlpha() == 1f && below.getZ() <= moving.getZ()
                    && below.getGlobalVisibleRect(bounds) && bounds.contains(area);
        }

        private boolean backdropReady() {
            return canSlide(snapshot);
        }

        private boolean validTarget() {
            return sameTarget() && (moving == null || vertical || canPreview(moving));
        }

        private boolean sameTarget() {
            if (moving == null) return true;
            if (!decor.hasWindowFocus() || owner.isFinishing() || owner.isDestroyed()
                    || !moving.isAttachedToWindow() || !moving.isShown() || moving.getAlpha() <= 0f) return false;
            int state = playerState();
            if (vertical) return moving == playerRef.get() && BackPolicy.previewPlayer(state,
                    decor.getWidth(), decor.getHeight());
            // A completed slide is offscreen. Check overlays against the original visible area.
            return (state == 4 || state == 5) && (host == null || moving.getParent() == host) && !covered(moving);
        }

        private final DetachListener detached = new DetachListener() {
            @Override public void onViewDetachedFromWindow(View v) {
                gesture.invalidate();
                clearMotion();
            }
        };

        @Override public void onBackProgressed(BackEvent event) {
            if (moving != null && gesture.tracking()) apply(BackPolicy.progress(event.getProgress()));
        }

        @Override void apply(float value) {
            if (vertical) {
                progress = value;
                moving.setTranslationY(origin + BackPolicy.playerOffset(moving.getHeight(), value));
                return;
            }
            if (host == null) return;
            if (!backdropReady()) {
                clearPreview();
                return;
            }
            progress = value;
            float shift = BackPolicy.slide(moving.getWidth(), direction, value);
            moving.setTranslationX(origin + shift);
            int left = moving.getLeft() + Math.round(origin);
            int right = left + moving.getWidth();
            int edge = (direction < 0 ? right : left) + Math.round(shift);
            bounds.set(direction < 0 ? edge : left, moving.getTop(), direction < 0 ? right : edge, moving.getBottom());
            shade.setBounds(bounds);
            shade.setAlpha(BackPolicy.scrim(value));
            if (preview != null) {
                int x = Math.round(BackPolicy.parallax(moving.getWidth(), direction, value));
                preview.setBounds(x, 0, x + host.getWidth(), host.getHeight());
            }
        }

        @Override public void onBackCancelled() {
            if (gesture.closing()) return;
            gesture.reset();
            if (moving != null && progress != 0f) animate(0f, this::reset);
            else clearMotion();
        }

        private boolean button(Runnable action) {
            if (gesture.closing()) return true;
            if (!gesture.idle()) return false;
            prepareSlide(BackPolicy.EDGE_NONE);
            if (!gesture.beginButton(history.generation, host != null && validTarget())) {
                clearMotion();
                return false;
            }
            animate(1f, () -> dispatch(action));
            return true;
        }

        @Override public void onBackInvoked() {
            if (!registered || gesture.closing()) return;
            if (gesture.idle() && button(null)) return;
            if (!gesture.beginClose(history.generation)) {
                reset();
                return;
            }
            if (host != null && !backdropReady()) clearPreview();
            if (host == null || !validTarget()) dispatch(null);
            else animate(1f, () -> dispatch(null));
        }

        @SuppressWarnings("deprecation")
        private void dispatch(Runnable action) {
            // Search may have opened during the gesture or its completion animation.
            // Only the original page may fall back to native Back.
            boolean valid = validTarget();
            if (!valid && moving != null && !vertical && !canPreview(moving)) {
                valid = sameTarget();
                clearMotion();
            }
            if (!gesture.claimDispatch(history.generation, valid)) {
                reset();
                return;
            }
            View sheet = vertical ? moving : null;
            float offset = sheet == null ? 0f : sheet.getTranslationY() - origin;
            int startTop = sheet == null ? 0 : sheet.getTop();
            if (host != null && !backdropReady()) clearPreview();
            if (host != null) finishSlide();
            boolean systemBack = action == null;
            if (systemBack) register(false);
            replaying = true;
            try {
                if (systemBack) owner.onBackPressed();
                else action.run();
            } finally {
                replaying = false;
                if (handoff != null) {
                    // Absorb repeated Back button/arrow input until the cover handoff finishes.
                    gesture.beginHandoff();
                    if (!disposed && decor.isAttachedToWindow() && !owner.isFinishing() && !owner.isDestroyed()) {
                        register(true);
                    }
                } else {
                    gesture.reset();
                }
            }
            if (offset > 0f && moving == sheet && sheet.isAttachedToWindow()) {
                followSheet(sheet, startTop, offset);
            } else clearMotion();
        }

        private void finishSlide() {
            host.getOverlay().remove(shade);
            if (preview != null) preview.setBounds(0, 0, host.getWidth(), host.getHeight());
            moving.removeOnAttachStateChangeListener(detached);
            // Own the handoff before native Back can synchronously replace the page.
            handoff = new Handoff();
            preview = null;
            snapshot = null;
            slide = null;
            host = null;
            moving = null;
        }

        private void onForwardNavigation() {
            cancelHandoff();
            if (moving != null) {
                gesture.invalidate();
                clearMotion();
            }
        }

        private void cancelHandoff() {
            if (handoff != null) handoff.finish();
            if (pendingDrop != null) clearMotion();
        }

        private final class Handoff extends DetachListener implements ViewTreeObserver.OnPreDrawListener {
            private final ViewGroup parent = host;
            private final PageSlide outgoing = slide;
            private final Preview frame = snapshot;
            private final BitmapDrawable cover = preview;
            private final ViewTreeObserver observer = parent.getViewTreeObserver();
            private final BackPolicy.PageHandoff policy = new BackPolicy.PageHandoff();
            private final Rect hostArea = new Rect();
            private final Runnable timeout = () -> check(true);
            private ValueAnimator fade;

            Handoff() {
                parent.addOnAttachStateChangeListener(this);
                observer.addOnPreDrawListener(this);
                parent.postDelayed(timeout, 220);
                parent.invalidate();
            }

            @Override public void onViewDetachedFromWindow(View v) {
                finish();
            }

            @Override public boolean onPreDraw() {
                check(false);
                return true;
            }

            private View topPage(boolean outgoingActive, int outgoingIndex, boolean hasHostArea) {
                // Require page-sized siblings matching covered() so small overlays cannot trigger fade.
                View top = null;
                float outgoingZ = outgoingActive ? outgoing.page.getZ() : 0f;
                for (int i = parent.getChildCount() - 1; i >= 0; i--) {
                    View child = parent.getChildAt(i);
                    if (child == outgoing.page || !child.isAttachedToWindow() || !child.isShown()
                            || !hasHostArea) continue;
                    if (outgoingActive) {
                        if (child.getZ() < outgoingZ || (child.getZ() == outgoingZ && i < outgoingIndex)) continue;
                        if (!blocks(child, hostArea)) continue;
                    } else if (!coversArea(child, hostArea)) {
                        continue;
                    }
                    if (top == null || child.getZ() > top.getZ()) top = child;
                }
                return top != null ? top : (outgoingActive ? outgoing.page : null);
            }

            private void check(boolean timedOut) {
                if (handoff != this) return;
                if (frame != null && !frame.matches(parent, location)) {
                    finish();
                    return;
                }
                int outgoingIndex = parent.indexOfChild(outgoing.page);
                boolean outgoingActive = outgoingIndex >= 0 && outgoing.page.isAttachedToWindow()
                        && outgoing.page.isShown() && outgoing.page.getAlpha() >= 0.5f;
                View top = topPage(outgoingActive, outgoingIndex, parent.getGlobalVisibleRect(hostArea));
                boolean onTop = outgoingActive && top == outgoing.page;
                if (fade != null) {
                    if (onTop) restoreConsumed();
                    return;
                }
                boolean ready = !onTop && top != null && top.isLaidOut() && !top.isLayoutRequested()
                        && top.getWidth() > 0 && top.getHeight() > 0;
                switch (policy.step(onTop, ready ? top : null, timedOut)) {
                    case WAIT -> parent.postInvalidateOnAnimation();
                    case RESTORE -> restoreConsumed();
                    case FADE -> fadeCover();
                }
            }

            private void restoreConsumed() {
                // Only a still-visible page can consume Back. Never unhide a popped fragment.
                outgoing.page.setAlpha(outgoing.alpha);
                finish();
            }

            private void fadeCover() {
                parent.removeCallbacks(timeout);
                if (cover == null) {
                    finish();
                    return;
                }
                fade = ValueAnimator.ofInt(255, 0);
                fade.setDuration(90);
                fade.addUpdateListener(a -> cover.setAlpha((int) a.getAnimatedValue()));
                fade.addListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(Animator animation) {
                        finish();
                    }
                });
                fade.start();
            }

            private void finish() {
                if (handoff != this) return;
                handoff = null;
                gesture.endHandoff();
                parent.removeCallbacks(timeout);
                parent.removeOnAttachStateChangeListener(this);
                if (observer.isAlive()) observer.removeOnPreDrawListener(this);
                if (fade != null) {
                    fade.removeAllListeners();
                    fade.cancel();
                }
                // Restore first if native Back consumed the event without popping.
                outgoing.restore();
                if (cover != null) parent.getOverlay().remove(cover);
                history.overlayRemoved(decor);
                if (!disposed && decor.isAttachedToWindow() && !owner.isFinishing() && !owner.isDestroyed()
                        && gesture.idle()) {
                    register(target(false) != null);
                }
            }
        }

        private void followSheet(View sheet, int startTop, float offset) {
            long start = SystemClock.uptimeMillis();
            BackPolicy.PlayerHandoff policy = new BackPolicy.PlayerHandoff(offset, startTop);
            pendingDrop = new Runnable() {
                @Override public void run() {
                    if (pendingDrop != this || moving != sheet) return;
                    float left = sheet.isAttachedToWindow() && sheet == playerRef.get()
                            ? policy.step(playerState(), sheet.getTop(), SystemClock.uptimeMillis() - start) : 0f;
                    if (left == 0f) {
                        clearMotion();
                        return;
                    }
                    sheet.setTranslationY(origin + left);
                    sheet.postOnAnimation(this);
                }
            };
            // Native Back can move the sheet synchronously before the next frame.
            pendingDrop.run();
        }

        private void reset() {
            gesture.reset();
            clearMotion();
        }

        private void clearMotion() {
            stop();
            if (moving != null) {
                if (pendingDrop != null) {
                    moving.removeCallbacks(pendingDrop);
                    pendingDrop = null;
                }
                moving.removeOnAttachStateChangeListener(detached);
                if (vertical) moving.setTranslationY(origin);
                else clearPreview();
                moving = null;
            }
            vertical = false;
            progress = 0f;
        }

        private void clearPreview() {
            if (host != null) {
                slide.restore();
                slide = null;
                host.getOverlay().remove(shade);
                if (preview != null) host.getOverlay().remove(preview);
                history.overlayRemoved(decor);
                host = null;
                preview = null;
                snapshot = null;
            }
            progress = 0f;
        }
    }

    @Override public void onActivityResumed(Activity activity) {
        if (activity.getClass().getName().equals("com.apple.android.music.common.MainActivity")) {
            Window window = activity.getWindow();
            if (!windows.containsKey(window)) windows.put(window, new WeakReference<>(new ActivityBack(activity)));
        }
    }

    @Override public void onActivityPaused(Activity activity) {
        WeakReference<ActivityBack> reference = windows.remove(activity.getWindow());
        ActivityBack back = reference == null ? null : reference.get();
        if (back != null) back.dispose();
    }

    @Override public void onActivityDestroyed(Activity activity) {
        onActivityPaused(activity);
        histories.remove(activity.getWindow());
    }

    @Override public void onActivityCreated(Activity activity, Bundle state) {}
    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) {}
}
