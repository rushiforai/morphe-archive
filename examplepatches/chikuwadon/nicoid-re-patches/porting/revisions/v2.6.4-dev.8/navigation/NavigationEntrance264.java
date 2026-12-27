package e.e.a;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ListView;
import android.widget.TextView;

/** Incoming content only: never own a window, tab host, surface, command, timer or capture. */
public final class NavigationEntrance264 extends AnimatorListenerAdapter implements
        View.OnAttachStateChangeListener, ViewTreeObserver.OnPreDrawListener, ValueAnimator.AnimatorUpdateListener {
    private static final int OWNER=0x7e026478;
    final View target;
    final int scaledMs;
    final int direction;
    ViewTreeObserver observer;
    ValueAnimator animator;
    float distance, lastAlpha=1f, lastX;
    boolean driven;
    NavigationEntrance264(View v,int ms,int direction) {target=v;scaledMs=ms;this.direction=direction;}

    /** A one-shot initial-entry marker was consumed by the caller. Ignore restored Activities. */
    public static void list(View v,int ms,boolean axis) {
        if(v instanceof ListView)queue(v,ms,axis?1:0);
    }
    /** Actual user commits only, after render; read only the visible list, not playback/queue state. */
    public static void playlist(LocalPlaylists.Page page,boolean back){
        if(page==null || page.root==null || !ExpressiveMotion264.systemEnabled())return;
        View v=page.folder!=null ? page.videoList : page.catalog98==null?null:page.catalog98.scroll;
        if(v==null)return;
        View at=v;int hops=0;
        while(at!=page.root && at.getParent() instanceof View && ++hops<=12)at=(View)at.getParent();
        if(at!=page.root)return;
        try{
            float transition=android.provider.Settings.Global.getFloat(v.getContext().getContentResolver(),
                  android.provider.Settings.Global.TRANSITION_ANIMATION_SCALE,1f);
            if(!(transition>0)||Float.isInfinite(transition))return;
            queue(v,Math.max(1,Math.round(160*Math.min(10f,transition))),back?-1:1);
        }catch(RuntimeException unavailable){/* Navigation is already complete. */}
    }
    private static void queue(View v,int ms,int direction){
        if(ms<=0 || !ExpressiveMotion264.systemEnabled()
            || v.getTag(OWNER)!=null || v.getVisibility()!=View.VISIBLE)return;
        NavigationEntrance264 n=new NavigationEntrance264(v,ms,direction);
        v.setTag(OWNER,n);
        v.addOnAttachStateChangeListener(n);
        if(v.getWindowToken()!=null)n.onViewAttachedToWindow(v);
    }
    public void onViewAttachedToWindow(View v) {
        if(v.getTag(OWNER)!=this || observer!=null)return;
        observer=v.getViewTreeObserver();
        if(observer.isAlive())observer.addOnPreDrawListener(this); else finish();
    }
    private void unwatch(){
        if(observer!=null && observer.isAlive())observer.removeOnPreDrawListener(this);
        observer=null;
    }
    public boolean onPreDraw(){
        unwatch();
        View v=target;
        Animation active=v.getAnimation();
        if(v.getTag(OWNER)!=this || v.getAlpha()!=1f
           || v.getTranslationX()!=0f || v.hasTransientState() || (active!=null&&!active.hasEnded())
           || v.getWidth()<=0 || Build.VERSION.SDK_INT<26
           || (UiDialogs.glassPref27(v.getContext(),"nicoid_glass_main_bars") && UiDialogs.glassMaySample24(v.getContext()))) {finish();return true;}
        float scale=ExpressiveMotion264.duration(v,1000L)/1000f;
        if(!(scale>0) || Float.isInfinite(scale)){finish();return true;}
        // ValueAnimator applies platform duration scale once. The caller already honored the smaller
        // of the transition and animator settings; recover the base duration, do not scale twice.
        long duration=Math.min(160, Math.max(1, Math.round(scaledMs/scale)));
        distance=direction!=0 ? direction* Math.min(v.getWidth()/32f,6f*v.getResources().getDisplayMetrics().density)
                              *(v.getLayoutDirection()==View.LAYOUT_DIRECTION_RTL ? -1f:1f) : 0f;
        lastAlpha=.86f;lastX=distance;driven=true;
        v.setAlpha(lastAlpha);
        if(direction!=0)v.setTranslationX(lastX);
        animator=ValueAnimator.ofFloat(0f,1f);
        animator.setDuration(duration);
        animator.setInterpolator(null);  // independent fixed curves sampled at elapsed time
        animator.addUpdateListener(this);animator.addListener(this);animator.start();
        return true;
    }
    public void onAnimationUpdate(ValueAnimator a){
        if(a!=animator)return;
        View v=target;
        if(v.getTag(OWNER)!=this || !ExpressiveMotion264.enabled(v) ||
            v.getAlpha()!=lastAlpha || (direction!=0&&v.getTranslationX()!=lastX)){finish();return;}
        float f=a.getAnimatedFraction();
        lastAlpha=.86f+.14f*ExpressiveMotion264.fastEffects().getInterpolation(f);
        v.setAlpha(lastAlpha);
        if(direction!=0){
            lastX=distance*(1f-ExpressiveMotion264.indicator().getInterpolation(f));
            v.setTranslationX(lastX);
        }
    }
    public void onViewDetachedFromWindow(View v){finish();}
    public void onAnimationEnd(Animator a){if(a==animator)finish();}
    private void finish(){
        View v=target;
        unwatch();v.removeOnAttachStateChangeListener(this);
        ValueAnimator old=animator;animator=null;
        if(old!=null){old.removeUpdateListener(this);old.removeListener(this);if(old.isRunning())old.cancel();}
        if(v.getTag(OWNER)!=this)return;
        v.setTag(OWNER,null);
        if(driven){
            // If a gesture/another owner has changed the property, do not reset its value.
            if(v.getAlpha()==lastAlpha)v.setAlpha(1f);
            if(direction!=0&&v.getTranslationX()==lastX)v.setTranslationX(0f);
            driven=false;
        }
    }

    /** Never animate the anchored Glass backing or an action's state/gesture-owned properties.
     * Per-child draw-only effects keep click regions, disabled alpha, swipe offset and capture fixed. */
    public static void controls(View container){
        if(!(container instanceof ViewGroup) || Build.VERSION.SDK_INT<26)return;
        ViewGroup g=(ViewGroup)container;
        int n=g.getChildCount();if(n>8)return;
        long duration=ExpressiveMotion264.duration(container,150L);
        if(duration<=0)return;
        for(int i=0;i<n;i++){
            View v=g.getChildAt(i);
            if(!(v instanceof TextView)||v.getVisibility()!=View.VISIBLE)continue;
            Animation old=v.getAnimation();
            if(old!=null&&!old.hasEnded())continue;
            AlphaAnimation fx=new AlphaAnimation(.78f,1f);
            fx.setDuration(duration);fx.setInterpolator(ExpressiveMotion264.fastEffects());
            fx.setFillAfter(false);v.startAnimation(fx);
        }
    }
}
