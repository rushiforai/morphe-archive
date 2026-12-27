package app.darkbyte.samsungcapture;

import android.content.Context;
import android.graphics.Rect;
import android.graphics.Region;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewManager;
import android.view.WindowManager;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Samsung capture's floating windows (the recorder's controls, countdown, drawing layer and sound question) use window
 * types only the system may add (TYPE_SCREENSHOT, Samsung's own), which it looks up by name. A regular app has one
 * window type over other apps: TYPE_APPLICATION_OVERLAY, with "Display over other apps" allowed.
 * <p>
 * Android 12+ Untrusted Touch Filter drops touch events and displays a warning toast ("Screen touches may be
 * delayed or not recognized") if an overlay window has opacity > 0.8f. Capping overlay window alpha at 0.79f
 * exempts overlay windows from untrusted touch blocking, allowing full rendering of views like the selfie camera
 * while keeping screen touch interactions smooth and error-free.
 */
public final class Windows {
    private Windows() {
    }

    /** DeviceUtils.getWindowType(name). */
    public static int type(String name) {
        return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
    }

    /** SepWrapper.Context.createWindowContext(context, type, options): system types become the overlay type. */
    public static Context createWindowContext(Context context, int type, Bundle options) {
        if (type >= WindowManager.LayoutParams.FIRST_SYSTEM_WINDOW) type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        return context.createWindowContext(type, options);
    }

    /**
     * Window.setType: dialogs Samsung capture raises as system windows (the editor's "All files access" question, the
     * recorder's warnings). Over one of its own screens a dialog keeps its normal type; elsewhere it becomes an app
     * overlay.
     */
    public static void setType(android.view.Window window, int type) {
        if (type >= WindowManager.LayoutParams.FIRST_SYSTEM_WINDOW && type != WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY) {
            Context context = window.getContext();
            while (context instanceof android.content.ContextWrapper && !(context instanceof android.app.Activity)) {
                Context base = ((android.content.ContextWrapper) context).getBaseContext();
                if (base == null || base == context) break;
                context = base;
            }
            if (context instanceof android.app.Activity) return;
            type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }
        window.setType(type);
    }

    private static final int TOUCHABLE_INSETS_CONTENT = 1;
    private static final Map<Object, Object> LISTENERS = new WeakHashMap<>();
    private static final Map<Object, Region> REGIONS = new WeakHashMap<>();
    private static boolean warned;

    /** onComputeInternalInsets, first: which listener (and so which window) these insets are for. */
    public static void beginInsets(Object listener, Object info) {
        synchronized (LISTENERS) {
            LISTENERS.put(info, listener);
            REGIONS.remove(info);
        }
    }

    /** InternalInsetsInfo.touchableRegion: a region of our own that the listener fills in. */
    public static Region touchableRegionOf(Object reflection, Object info) {
        Region region = new Region();
        synchronized (LISTENERS) {
            REGIONS.put(info, region);
        }
        return region;
    }

    /** InternalInsetsInfo.setTouchableInsets(TOUCHABLE_INSETS_REGION): the filled-in region's box becomes the insets. */
    public static void setTouchableInsets(Object reflection, Object info, int mode) {
        Region region;
        Object listener;
        synchronized (LISTENERS) {
            region = REGIONS.remove(info);
            listener = LISTENERS.get(info);
        }
        if (region == null || listener == null) return;
        View root = root(listener);
        if (root == null) return;
        if (root instanceof Fit) {
            ((Fit) root).insets(region, info);
            return;
        }
        PassThrough pass = PASS.get(root);
        if (pass != null) {
            pass.insets(region, info);
            return;
        }
        contentInsets(info, root.getWidth(), root.getHeight(), region.getBounds());
    }

    /** The touchable area as the box inside a window of this size (empty: none of it). */
    private static void contentInsets(Object info, int width, int height, Rect box) {
        try {
            Rect insets = (Rect) info.getClass().getField("contentInsets").get(info);
            if (box.isEmpty()) {
                insets.set(width, 0, 0, 0);
            } else {
                insets.set(Math.max(0, box.left), Math.max(0, box.top),
                        Math.max(0, width - box.right), Math.max(0, height - box.bottom));
            }
            touchableInsets(info, TOUCHABLE_INSETS_CONTENT);
        } catch (ReflectiveOperationException | RuntimeException e) {
            if (!warned) Log.w(Projection.TAG, "touchable area not set", e);
            warned = true;
        }
    }

    private static void touchableInsets(Object info, int mode) throws ReflectiveOperationException {
        info.getClass().getMethod("setTouchableInsets", int.class).invoke(info, mode);
    }

    /** The object a listener belongs to (its outer instance). */
    private static Object owner(Object listener) throws IllegalAccessException {
        for (Class<?> c = listener.getClass(); c != null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getName().startsWith("this$")) {
                    f.setAccessible(true);
                    return f.get(listener);
                }
            }
        }
        return null;
    }

    /**
     * AnnotationView.show, after its drawing layer's window is added: One UI puts that layer under app overlays, below
     * the recorder's toolbar; here both are app overlays and the newer one is on top, so the layer covered the toolbar
     * (no stop or pen button while drawing). The toolbar's window is added again, on top, with its touchable area.
     */
    public static void raiseRecorderToolbar() {
        Object toolbarOwner = null;
        try {
            synchronized (LISTENERS) {
                for (Object listener : LISTENERS.values()) {
                    Object owner = owner(listener);
                    if (owner != null && owner.getClass().getName().endsWith(".screenrecorder.view.FloatingButtonView")) {
                        toolbarOwner = owner;
                        break;
                    }
                }
            }
            if (toolbarOwner == null) return;
            Class<?> c = toolbarOwner.getClass();
            Field toolbarField = c.getDeclaredField("mToolbarLayout");
            Field managerField = c.getDeclaredField("mWindowManager");
            toolbarField.setAccessible(true);
            managerField.setAccessible(true);
            View toolbar = (View) toolbarField.get(toolbarOwner);
            WindowManager manager = (WindowManager) managerField.get(toolbarOwner);
            if (toolbar == null || manager == null || !toolbar.isAttachedToWindow()) return;
            View window = toolbar.getParent() instanceof Fit ? (View) toolbar.getParent() : toolbar;
            ViewGroup.LayoutParams params = window.getLayoutParams();
            manager.removeViewImmediate(window);
            manager.addView(window, params);
            java.lang.reflect.Method insets = c.getDeclaredMethod("initComputeInternalInsetsListener");
            insets.setAccessible(true);
            insets.invoke(toolbarOwner);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(Projection.TAG, "recorder toolbar not raised", e);
        }
    }

    /** The root of the window the listener's owner draws in: the root most of its attached views share. */
    private static View root(Object listener) {
        try {
            Object owner = owner(listener);
            if (owner == null) return null;
            Map<View, Integer> votes = new HashMap<>();
            for (Field f : owner.getClass().getDeclaredFields()) {
                if (!View.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                View view = (View) f.get(owner);
                if (view == null || !view.isAttachedToWindow()) continue;
                View root = view.getRootView();
                Integer n = votes.get(root);
                votes.put(root, n == null ? 1 : n + 1);
            }
            View best = null;
            int most = 0;
            for (Map.Entry<View, Integer> e : votes.entrySet()) {
                if (e.getValue() > most) {
                    most = e.getValue();
                    best = e.getKey();
                }
            }
            return best;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static final Map<View, PassThrough> PASS = new WeakHashMap<>();

    /** ViewManager.addView for the toolbar and the selfie view: the window becomes the size of its controls. */
    public static void addFittedView(ViewManager manager, View view, ViewGroup.LayoutParams params) {
        if (!isOverlay(manager, params)) {
            manager.addView(view, params);
            return;
        }
        WindowManager.LayoutParams app = (WindowManager.LayoutParams) params;
        app.alpha = Math.min(app.alpha, 0.79f);

        if ((app.flags & WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) != 0) {
            manager.addView(view, untouchable(app, app.alpha));
        } else if (app.width == ViewGroup.LayoutParams.WRAP_CONTENT || app.height == ViewGroup.LayoutParams.WRAP_CONTENT) {
            manager.addView(view, app);
        } else {
            new Fit((WindowManager) manager, view, app).add();
        }
    }

    /** ViewManager.addView for the countdown and the partial-screen frame: its controls' touches come from above. */
    public static void addPassThroughView(ViewManager manager, View view, ViewGroup.LayoutParams params) {
        if (!isOverlay(manager, params)) {
            manager.addView(view, params);
            return;
        }
        WindowManager.LayoutParams app = (WindowManager.LayoutParams) params;
        app.alpha = Math.min(app.alpha, 0.79f);
        PassThrough pass = new PassThrough((WindowManager) manager, view, app);
        PASS.put(view, pass);
        pass.add();
    }

    public static void updateViewLayout(ViewManager manager, View view, ViewGroup.LayoutParams params) {
        if (isOverlay(manager, params)) {
            WindowManager.LayoutParams app = (WindowManager.LayoutParams) params;
            app.alpha = Math.min(app.alpha, 0.79f);
            if ((app.flags & WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE) != 0) {
                params = untouchable(app, app.alpha);
            }
        }
        View window = view.getParent() instanceof Fit ? (View) view.getParent() : view;
        manager.updateViewLayout(window, params);
    }

    public static void removeView(ViewManager manager, View view) {
        View window = view.getParent() instanceof Fit ? (View) view.getParent() : view;
        manager.removeView(window);
        PASS.remove(view);
    }

    public static void removeViewImmediate(WindowManager manager, View view) {
        View window = view.getParent() instanceof Fit ? (View) view.getParent() : view;
        manager.removeViewImmediate(window);
        PASS.remove(view);
    }

    private static boolean isOverlay(ViewManager manager, ViewGroup.LayoutParams params) {
        return manager instanceof WindowManager && params instanceof WindowManager.LayoutParams &&
                ((WindowManager.LayoutParams) params).type == WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
    }

    private static WindowManager.LayoutParams untouchable(WindowManager.LayoutParams app, float alpha) {
        WindowManager.LayoutParams copy = new WindowManager.LayoutParams();
        copy.copyFrom(app);
        copy.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        copy.alpha = Math.min(alpha, 0.79f);
        return copy;
    }

    /** The fitted window that holds the recorder's controls. */
    private static final class Fit extends ViewGroup {
        private final WindowManager manager;
        private final WindowManager.LayoutParams app;

        Fit(WindowManager manager, View view, WindowManager.LayoutParams app) {
            super(view.getContext());
            this.manager = manager;
            this.app = app;
            addView(view);
        }

        void add() {
            WindowManager.LayoutParams frame = new WindowManager.LayoutParams();
            frame.copyFrom(app);
            frame.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            frame.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            frame.alpha = Math.min(app.alpha, 0.79f);
            manager.addView(this, frame);
        }

        void insets(Region region, Object info) {
            try {
                Rect bounds = region.getBounds();
                int width = getWidth();
                int height = getHeight();
                Rect insets = (Rect) info.getClass().getField("contentInsets").get(info);
                if (bounds.isEmpty()) {
                    insets.set(width, 0, 0, 0);
                } else {
                    insets.set(Math.max(0, bounds.left), Math.max(0, bounds.top),
                            Math.max(0, width - bounds.right), Math.max(0, height - bounds.bottom));
                }
                touchableInsets(info, TOUCHABLE_INSETS_CONTENT);
            } catch (ReflectiveOperationException | RuntimeException e) {
                if (!warned) Log.w(Projection.TAG, "fit insets failed", e);
                warned = true;
            }
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            View child = getChildAt(0);
            if (child != null) child.layout(0, 0, r - l, b - t);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            View child = getChildAt(0);
            if (child != null) {
                child.measure(widthMeasureSpec, heightMeasureSpec);
                setMeasuredDimension(child.getMeasuredWidth(), child.getMeasuredHeight());
            } else {
                setMeasuredDimension(0, 0);
            }
        }
    }

    /** The pass-through window that forwards touches to controls in a transparent overlay. */
    private static final class PassThrough {
        private final WindowManager manager;
        private final View root;
        private final WindowManager.LayoutParams app;

        PassThrough(WindowManager manager, View root, WindowManager.LayoutParams app) {
            this.manager = manager;
            this.root = root;
            this.app = app;
        }

        void add() {
            WindowManager.LayoutParams frame = new WindowManager.LayoutParams();
            frame.copyFrom(app);
            frame.width = ViewGroup.LayoutParams.WRAP_CONTENT;
            frame.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            frame.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            frame.alpha = Math.min(app.alpha, 0.79f);
            manager.addView(root, frame);
        }

        void insets(Region region, Object info) {
            try {
                Rect bounds = region.getBounds();
                int width = root.getWidth();
                int height = root.getHeight();
                Rect insets = (Rect) info.getClass().getField("contentInsets").get(info);
                if (bounds.isEmpty()) {
                    insets.set(width, 0, 0, 0);
                } else {
                    insets.set(Math.max(0, bounds.left), Math.max(0, bounds.top),
                            Math.max(0, width - bounds.right), Math.max(0, height - bounds.bottom));
                }
                touchableInsets(info, TOUCHABLE_INSETS_CONTENT);
            } catch (ReflectiveOperationException | RuntimeException e) {
                if (!warned) Log.w(Projection.TAG, "pass through insets failed", e);
                warned = true;
            }
        }
    }
}
