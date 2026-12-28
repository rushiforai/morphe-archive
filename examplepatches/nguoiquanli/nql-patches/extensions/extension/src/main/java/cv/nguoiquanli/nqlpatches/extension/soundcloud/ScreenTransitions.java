package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.graphics.Rect;
import android.os.Build;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.*;
import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

/** Runs only at navigation boundaries. Never changes layout or gesture coordinates. */
public final class ScreenTransitions {
    private ScreenTransitions() {}
    private static final WeakHashMap<Activity, History> screens = new WeakHashMap<>();
    private static final WeakHashMap<View, Pending> pending = new WeakHashMap<>();
    private static final WeakHashMap<View,Boolean> watched = new WeakHashMap<>();
    private static final PathInterpolator ease = new PathInterpolator(.2f,0f,0f,1f);

    private static final class History {
        WeakReference<Object> current = new WeakReference<>(null);
        final WeakHashMap<Object,Long> order = new WeakHashMap<>();
        long sequence, position;
        int tab;
    }

    private static int tab(String name) {
        if (name.endsWith(".MainHomeFragment") || name.endsWith(".SDUIHomeFragment")) return 0;
        if (name.endsWith(".FeedFragment")) return 1;
        if (name.endsWith(".SearchFragment") || name.endsWith(".SDUISearchFragment")) return 2;
        if (name.endsWith(".LibraryFragment")) return 3;
        return -1;
    }

    public static void hidden(Object fragment, boolean hidden) {
        if (!hidden) resume(fragment);
    }

    public static void resume(Object fragment) {
        if (fragment == null || Looper.myLooper()!=Looper.getMainLooper()) return;
        try {
            if (Build.VERSION.SDK_INT>=26 && !ValueAnimator.areAnimatorsEnabled()) return;
            Class<?> type=fragment.getClass();
            String name=type.getName();
            if (!name.startsWith("com.soundcloud.android.") || name.contains("Player")
                    || name.contains(".playback.") || name.contains("Dialog") || name.contains("Sheet")
                    || name.contains(".bottomsheet.") || name.contains(".automotive.")
                    || name.contains("Overlay") || name.contains("Pager")) return;
            View root=(View)type.getMethod("getView").invoke(fragment);
            if (root==null || pending.containsKey(root)) return;
            int index=tab(name);
            if (index<0) {
                Object parent=type.getMethod("getParentFragment").invoke(fragment);
                if (parent!=null) {
                    String parentName=parent.getClass().getName();
                    if (!parentName.contains("NavHost") && !parentName.contains("NavigationHost")) return;
                }
            }
            Activity host=MorpheSettingsMenu.findActivity(root.getContext());
            if (host==null || host.isFinishing() || host.isDestroyed()) return;
            History history=screens.get(host);
            if (history==null) {history=new History(); screens.put(host,history);}
            // Some tab hosts keep the fragment resumed and only toggle its container.
            if (index>=0 && watched.put(root,Boolean.TRUE)==null)
                new TabVisibility(root,fragment);
            if (history.current.get()==fragment) return;
            Pending p=new Pending(root,fragment,history,index);
            pending.put(root,p);
            root.addOnAttachStateChangeListener(p);
            if (root.isAttachedToWindow()) p.onViewAttachedToWindow(root);
        } catch (ReflectiveOperationException | RuntimeException ignored) {}
    }

    private static final class TabVisibility implements ViewTreeObserver.OnGlobalLayoutListener,
            View.OnAttachStateChangeListener {
        final View root;
        final WeakReference<Object> fragment;
        boolean visible;
        TabVisibility(View v,Object f) {
            root=v; fragment=new WeakReference<>(f);
            v.addOnAttachStateChangeListener(this);
            if(v.isAttachedToWindow()) onViewAttachedToWindow(v);
        }
        public void onViewAttachedToWindow(View v) {
            visible=v.isShown();
            v.getViewTreeObserver().addOnGlobalLayoutListener(this);
        }
        public void onViewDetachedFromWindow(View v) {
            ViewTreeObserver tree=v.getViewTreeObserver();
            if(tree.isAlive()) tree.removeOnGlobalLayoutListener(this);
            visible=false;
        }
        public void onGlobalLayout() {
            boolean shown=root.isShown();
            if (shown==visible) return;
            visible=shown;
            if (shown) resume(fragment.get());
        }
    }

    private static final class Pending implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        final WeakReference<View> view;
        final WeakReference<Object> fragment;
        final History history;
        final int index;
        Pending(View v,Object f,History h,int i) {
            view=new WeakReference<>(v); fragment=new WeakReference<>(f); history=h; index=i;
        }
        public void onViewAttachedToWindow(View v) {v.getViewTreeObserver().addOnPreDrawListener(this);}
        public void onViewDetachedFromWindow(View v) {
            pending.remove(v);
            v.removeOnAttachStateChangeListener(this);
            ViewTreeObserver tree=v.getViewTreeObserver();
            if (tree.isAlive()) tree.removeOnPreDrawListener(this);
        }
        public boolean onPreDraw() {
            View v=view.get();
            if (v==null) return true;
            onViewDetachedFromWindow(v);
            Object f=fragment.get();
            if (f==null || !v.isShown() || history.current.get()==f) return true;
            View window=v.getRootView();
            Rect visible=new Rect();
            if (!v.getGlobalVisibleRect(visible) || visible.width()<window.getWidth()*.72f
                    || visible.height()<window.getHeight()*.44f) return true;
            boolean initial=history.sequence==0;
            int last=history.tab;
            Long position=history.order.get(f);
            if (position==null) {position=++history.sequence;history.order.put(f,position);}
            boolean back=position<history.position;
            history.current=new WeakReference<>(f);
            history.position=position;
            history.tab=index;
            if (initial || v.getAnimation()!=null || v.hasTransientState() || v.getAlpha()<.99f
                    || v.getTranslationX()!=0 || v.getTranslationY()!=0 || (index>=0 && index==last)) return true;
            for (android.view.ViewParent p=v.getParent();p instanceof View;p=p.getParent()) {
                View parent=(View)p;
                if (parent.getAnimation()!=null || parent.getClass().getName().contains("ViewPager")) return true;
            }
            boolean switching=index>=0 && last>=0;
            int sign=(switching ? index<last : back) ? -1 : 1;
            if (v.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL) sign=-sign;
            float distance=Math.min(v.getWidth()*.09f,(switching?24f:32f)*v.getResources().getDisplayMetrics().density);
            AnimationSet motion=new AnimationSet(true);
            motion.addAnimation(new TranslateAnimation(sign*distance,0f,0f,0f));
            motion.addAnimation(new AlphaAnimation(switching?.72f:.60f,1f));
            motion.setInterpolator(ease);
            motion.setDuration(switching?185:back?175:220);
            motion.setFillAfter(false);
            v.startAnimation(motion);
            return true;
        }
    }
}
