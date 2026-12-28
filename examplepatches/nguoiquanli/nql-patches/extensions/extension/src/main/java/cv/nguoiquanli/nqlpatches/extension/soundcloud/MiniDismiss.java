package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.app.Activity;
import android.graphics.Rect;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.WeakHashMap;

/** Dismiss the footer through the app-owned playback session. */
final class MiniDismiss {
    private static final WeakHashMap<View,Boolean> hidden = new WeakHashMap<>();
    private final Rect bounds = new Rect();
    private float x, y;
    private View target;
    private boolean captured;
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static volatile WeakReference<MediaSession> current = new WeakReference<>(null);
    private static volatile boolean dismissed;
    private static android.content.SharedPreferences storage;
    static void initialize(android.content.Context context) {
        if (storage!=null) return;
        storage=context.getSharedPreferences("nql_soundcloud",0);
        dismissed=storage.getBoolean("dismissMini",true) && storage.getBoolean("miniClosed",false);
        acknowledged=dismissed;
    }
    static boolean closed(){return dismissed;}
    static void clear(){if(dismissed) restoreAll();}
    private static volatile int generation;
    private static boolean acknowledged;
    private static long requestedAt;
    private static Watch watch;

    // Rebinding the footer or switching tabs can reset visibility after onStop.
    private static final class Watch implements android.view.ViewTreeObserver.OnGlobalLayoutListener,
            View.OnAttachStateChangeListener {
        final View bar;
        final int id;
        final android.view.ViewTreeObserver tree;
        Watch(View bar) {
            this.bar = bar;
            id = bar.getResources().getIdentifier("footer_controls","id",bar.getContext().getPackageName());
            tree = bar.getViewTreeObserver();
            tree.addOnGlobalLayoutListener(this);
            bar.addOnAttachStateChangeListener(this);
        }
        public void onGlobalLayout() {
            if (watch != this || !dismissed) return;
            for (View view : hidden.keySet()) {
                if (view != null && view.isAttachedToWindow() && view.getVisibility()==View.VISIBLE)
                    view.setVisibility(View.INVISIBLE);
            }
            // A pager may keep the previous song attached while replacing the visible one.
            if (id != 0 && bar.isShown()) {
                View next = visibleFooter(bar,id);
                if (next != null) conceal(bar,next);
            }
        }
        public void onViewAttachedToWindow(View v) {}
        public void onViewDetachedFromWindow(View v) { if (watch == this) { close(); watch=null; } }
        void close() {
            if (tree.isAlive()) tree.removeOnGlobalLayoutListener(this);
            bar.removeOnAttachStateChangeListener(this);
        }
    }

    static void observe(MediaSession session) {
        if (current.get() != session) current = new WeakReference<>(session);
        if (!dismissed) return;
        int ticket = generation;
        main.post(() -> {
            if (generation != ticket || current.get() != session || !dismissed) return;
            PlaybackState state = session.getController().getPlaybackState();
            if (state == null || state.getState() == PlaybackState.STATE_NONE ||
                    state.getState() == PlaybackState.STATE_STOPPED ||
                    state.getState() == PlaybackState.STATE_PAUSED) {
                acknowledged = true;
            } else if (state.getState() == PlaybackState.STATE_PLAYING && session.isActive()
                    && (acknowledged || state.getLastPositionUpdateTime() > requestedAt + 350)) {
                restoreAll();
            }
        });
    }

    private static void restoreAll() {
        generation++;
        if (watch != null) watch.close();
        watch = null;
        dismissed = false;
        if(storage!=null) storage.edit().putBoolean("miniClosed",false).apply();
        DynamicCoverThemeManager.resumeCover();
        for (View v : new java.util.ArrayList<>(hidden.keySet())) {
            if (v != null && v.getVisibility()==View.INVISIBLE) v.setVisibility(View.VISIBLE);
        }
        hidden.clear();
    }

    static void hide(View bar, View footer) {
        if (footer == null || !footer.isShown() || footer == bar) return;
        MediaSession session = current.get();
        if (session == null) return;
        if (dismissed) restoreAll();
        int ticket = ++generation;
        requestedAt = android.os.SystemClock.elapsedRealtime();
        acknowledged = false;
        dismissed = true;
        try {
            session.getController().getTransportControls().stop();
        } catch (RuntimeException unavailable) {
            restoreAll();
            return;
        }
        initialize(bar.getContext());
        dismissed=true;
        storage.edit().putBoolean("miniClosed",true).apply();
        DynamicCoverThemeManager.fadeToBase();
        conceal(bar,footer);
        watch = new Watch(bar);
        main.postDelayed(() -> {
            if (ticket != generation || !dismissed || current.get() != session) return;
            PlaybackState state = session.getController().getPlaybackState();
            if (!session.isActive() || state == null ||
                    state.getState() == PlaybackState.STATE_STOPPED ||
                    state.getState() == PlaybackState.STATE_NONE) {
                acknowledged = true;
                return;
            }
            if (state.getState() == PlaybackState.STATE_PAUSED) {
                acknowledged = true;
                try { session.getController().getTransportControls().stop(); }
                catch (RuntimeException ignored) {}
            } else if (state.getState() == PlaybackState.STATE_PLAYING) {
                // Never leave ongoing playback without controls.
                restoreAll();
            }
        }, 850);
    }

    private static void conceal(View bar, View footer) {
        float dp = bar.getResources().getDisplayMetrics().density;
        // Hide the shared pager, never just the first cached item from findViewById.
        for (android.view.ViewParent p=footer.getParent();p instanceof View;p=p.getParent()) {
            View host=(View)p;
            if (host.getHeight()>120*dp || host==bar) break;
            if (host.getClass().getName().contains("ViewPager")) {
                footer=host;
                break;
            }
        }
        while (footer.getParent() instanceof View) {
            View parent = (View) footer.getParent();
            if (parent == bar || parent.getHeight() > 110 * dp ||
                    parent.getHeight() < footer.getHeight() || parent.getWidth() < footer.getWidth()
                    || parent.findViewById(bar.getId()) == bar) break;
            footer = parent;
        }
        hidden.put(footer, Boolean.TRUE);
        footer.setVisibility(View.INVISIBLE);
    }

    private static View visibleFooter(View bar,int id) {
        Rect rect = new Rect();
        if (!bar.getGlobalVisibleRect(rect)) return null;
        int top = rect.top;
        float density = bar.getResources().getDisplayMetrics().density;
        return findFooter(bar.getRootView(),id,top,density,rect);
    }

    private static View findFooter(View v,int id,int top,float density,Rect rect) {
        if (v.getVisibility()!=View.VISIBLE || v.getAlpha()<.1f) return null;
        if (v.getId()==id && v.getHeight()<=110*density && v.getGlobalVisibleRect(rect)
                && rect.width()>=180*density && rect.bottom>=top-140*density
                && rect.top<=top+12*density) return v;
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g=(android.view.ViewGroup)v;
            for (int i=0;i<g.getChildCount();i++) {
                View child=findFooter(g.getChildAt(i),id,top,density,rect);
                if (child!=null) return child;
            }
        }
        return null;
    }

    static void install(View bar) {
        initialize(bar.getContext());
        if (dismissed) {
            if(watch!=null) watch.close();
            watch=new Watch(bar);
            watch.onGlobalLayout();
            MediaSession session=current.get();
            if(session!=null) observe(session);
        }
        if (LiquidGlassTabBar.isActive()) return;
        Activity activity = MorpheSettingsMenu.findActivity(bar.getContext());
        if (activity == null) return;
        Window window = activity.getWindow();
        Window.Callback original = window.getCallback();
        if (original == null) return;
        MiniDismiss gesture = new MiniDismiss();
        Window.Callback callback = (Window.Callback) Proxy.newProxyInstance(
                MiniDismiss.class.getClassLoader(), new Class<?>[]{Window.Callback.class},
                (proxy, method, args) -> {
                    if ("dispatchTouchEvent".equals(method.getName()) && bar.isShown()
                            && PatchMenu.dismissEnabled() && !LiquidGlassTabBar.isActive()
                            && gesture.touch(bar, (MotionEvent) args[0], original)) return true;
                    try { return method.invoke(original, args); }
                    catch (InvocationTargetException e) { throw e.getCause(); }
                });
        window.setCallback(callback);
        bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            public void onViewAttachedToWindow(View v) {
                if (window.getCallback() == original) window.setCallback(callback);
            }
            public void onViewDetachedFromWindow(View v) {
                if (watch!=null && watch.bar==v) restoreAll();
                gesture.target = null;
                if (window.getCallback() == callback) window.setCallback(original);
            }
        });
    }

    private boolean hit(View view) {
        return view != null && view.isShown() && view.getAlpha() > .1f &&
                view.getGlobalVisibleRect(bounds) && bounds.contains((int)x,(int)y);
    }

    private boolean touch(View bar, MotionEvent event, Window.Callback delegate) {
        int action = event.getActionMasked();
        float dp = bar.getResources().getDisplayMetrics().density;
        if (action == MotionEvent.ACTION_DOWN) {
            captured = false;
            target = null;
            x = event.getX();
            y = event.getY();
            if (bar.getGlobalVisibleRect(bounds) && y <= bounds.top && y >= bounds.top - 140 * dp) {
                int id = bar.getResources().getIdentifier("footer_controls","id",bar.getContext().getPackageName());
                View footer = id == 0 ? null : visibleFooter(bar,id);
                if (hit(footer) && footer.getHeight() <= dp * 110 && footer.getWidth() >= dp * 180)
                    target = footer;
            }
            return false;
        }
        if (captured) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (action == MotionEvent.ACTION_UP && target != null && event.getY()-y >= 28*dp)
                    hide(bar,target);
                target = null;
                captured = false;
            } else if (event.getPointerCount() != 1) target = null;
            return true;
        }
        if (target == null) return false;
        if (event.getPointerCount() != 1 || action == MotionEvent.ACTION_CANCEL) {
            target = null;
            return false;
        }
        float dx = Math.abs(event.getX()-x), dy = event.getY()-y;
        if (dy < -8*dp || (dx > 10*dp && dx > dy) || action == MotionEvent.ACTION_UP) {
            target = null;
            return false;
        }
        if (action != MotionEvent.ACTION_MOVE || dy < 28*dp || dy < dx*1.3f) return false;
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        try { delegate.dispatchTouchEvent(cancel); } finally { cancel.recycle(); }
        captured = true;
        return true;
    }
}
