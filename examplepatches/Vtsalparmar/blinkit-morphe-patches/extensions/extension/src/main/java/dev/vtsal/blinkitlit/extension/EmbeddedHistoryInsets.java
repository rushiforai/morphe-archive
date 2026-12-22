package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

/** Correct only the native history fragment embedded in Home's tab container. */
public final class EmbeddedHistoryInsets {
    private static final String KEY="dev.vtsal.blinkitlit.local.embedded_history";
    private static final String HOME="com.blinkit.home.HomeActivity";
    private static final String CW="com.blinkit.commonwidgetized.ui.ui.view.fragment.CwFragment";
    private static final String COMPOSE="com.blinkit.commonwidgetized.compose.screens.fragment.ComposeCwFragment";
    private static final WeakHashMap<Object,Boolean> marked=new WeakHashMap<>();
    private static final WeakHashMap<View,Boolean> attached=new WeakHashMap<>();
    private EmbeddedHistoryInsets(){}
    private static Bundle args(Object fragment)throws ReflectiveOperationException {
        // Verified Fragment.g is the arguments Bundle written by y3(Bundle).
        Field field=Class.forName("androidx.fragment.app.Fragment").getDeclaredField("g");
        field.setAccessible(true);
        Object value=field.get(fragment);
        return value instanceof Bundle?(Bundle)value:null;
    }
    static void mark(Object fragment){
        marked.put(fragment,Boolean.TRUE);
        try {
            Bundle bundle=args(fragment);
            if(bundle!=null)bundle.putBoolean(KEY,true);
        }catch(ReflectiveOperationException | RuntimeException | LinkageError ignored){}
    }
    private static boolean isMarked(Object fragment){
        if(Boolean.TRUE.equals(marked.get(fragment)))return true;
        try {
            Bundle bundle=args(fragment);
            return bundle!=null&&bundle.getBoolean(KEY,false);
        }catch(ReflectiveOperationException | RuntimeException | LinkageError ignored){return false;}
    }
    private static Activity activity(Context context){
        for(int i=0;i<8 && context!=null;i++){
            if(context instanceof Activity)return (Activity)context;
            if(!(context instanceof ContextWrapper))break;
            Context next=((ContextWrapper)context).getBaseContext();
            if(next==context)break;
            context=next;
        }
        return null;
    }
    public static void attach(Object fragment,View view){
        if(fragment==null||view==null)return;
        String name=fragment.getClass().getName();
        if(!CW.equals(name)&&!COMPOSE.equals(name))return;
        if(!isMarked(fragment)||Boolean.TRUE.equals(attached.get(view)))return;
        Activity host=activity(view.getContext());
        if(host==null||!HOME.equals(host.getClass().getName()))return;
        attached.put(view,Boolean.TRUE);
        LocalCartStrip.attachHistory(host,view);
        OrderHistoryAppearance.attach(view);
        InsetLayout layout=new InsetLayout(view);
        view.addOnAttachStateChangeListener(layout);
        if(view.isAttachedToWindow())layout.onViewAttachedToWindow(view);
    }
    private static final class InsetLayout implements View.OnAttachStateChangeListener,ViewTreeObserver.OnGlobalLayoutListener {
        private final View view;
        private ViewTreeObserver observer;
        private int extra;
        private int lastMargin=Integer.MIN_VALUE;
        private final int[] location=new int[2];
        InsetLayout(View v){view=v;}
        @Override public void onViewAttachedToWindow(View v){
            observer=v.getViewTreeObserver();
            if(observer.isAlive())observer.addOnGlobalLayoutListener(this);
            v.requestApplyInsets();
            v.post(this::onGlobalLayout);
        }
        @Override public void onViewDetachedFromWindow(View v){
            if(observer!=null&&observer.isAlive())observer.removeOnGlobalLayoutListener(this);
            observer=null;
        }
        @Override public void onGlobalLayout(){
            if(!view.isAttachedToWindow()||!view.isShown()||!view.isLaidOut()||!(view.getParent() instanceof FrameLayout))return;
            WindowInsets insets=view.getRootWindowInsets();
            ViewGroup.LayoutParams params=view.getLayoutParams();
            if(insets==null||!(params instanceof ViewGroup.MarginLayoutParams))return;
            ViewGroup.MarginLayoutParams margins=(ViewGroup.MarginLayoutParams)params;
            int top=Build.VERSION.SDK_INT>=30
                ?insets.getInsets(WindowInsets.Type.statusBars()|WindowInsets.Type.displayCutout()).top
                :insets.getSystemWindowInsetTop();
            // Retain original margins and only compensate for the uncovered part
            // of the safe area. Do not accumulate insets across layout passes.
            if(margins.topMargin!=lastMargin)extra=0;
            view.getLocationInWindow(location);
            int base=margins.topMargin-extra;
            int unadjustedY=location[1]-extra;
            int needed=Math.max(0,top-unadjustedY);
            int target=base+needed;
            lastMargin=target;
            extra=needed;
            if(margins.topMargin!=target){
                margins.topMargin=target;
                view.setLayoutParams(margins);
            }
        }
    }
}
