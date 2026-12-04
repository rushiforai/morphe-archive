package e.e.a;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.DecelerateInterpolator;
import android.widget.HorizontalScrollView;

/** One bounded overlay per reconstructed main tab strip, with detach cleanup. */
public final class TabMotion241 implements ViewTreeObserver.OnPreDrawListener,
        ViewTreeObserver.OnScrollChangedListener, View.OnAttachStateChangeListener,
        ValueAnimator.AnimatorUpdateListener, Animator.AnimatorListener {
    private static final int SNAPSHOT=0x7e023345, MOTION=0x7e023344, COLOR=0x7e023336;
    private final ViewGroup bar;
    private final Object[] snapshot;
    private View line;
    private Drawable target;
    private GradientDrawable floating;
    private Rect from,to;
    private ValueAnimator animator;
    private ViewTreeObserver observer;
    private boolean finished;
    private TabMotion241(ViewGroup bar,Object[] snapshot){this.bar=bar;this.snapshot=snapshot;}
    private static View selected(View view){
        if(view.getVisibility()!=View.VISIBLE)return null;
        Object color=view.getTag(COLOR);
        if("tab-underline".equals(view.getTag())&&color instanceof Integer
                &&Color.alpha((Integer)color)!=0)return view;
        if(view instanceof ViewGroup){
            ViewGroup g=(ViewGroup)view;
            for(int i=0;i<g.getChildCount();i++){View found=selected(g.getChildAt(i));if(found!=null)return found;}
        }
        return null;
    }
    private static String id(View line){
        if(!(line.getParent() instanceof View))return null;
        Object tag=((View)line.getParent()).getTag();
        return tag instanceof String?(String)tag:null;
    }
    private static Rect rect(View view){
        int[] xy=new int[2];view.getLocationInWindow(xy);
        return new Rect(xy[0],xy[1],xy[0]+view.getWidth(),xy[1]+view.getHeight());
    }
    private static Rect underline(View line){
        Rect r=rect(line);int inset=Math.max(1,Math.round(6*line.getResources().getDisplayMetrics().density));
        r.left+=inset;r.right-=inset;return r;
    }
    private static boolean insideViewport(View line,Rect bounds){
        android.view.ViewParent p=line.getParent();
        while(p instanceof View){
            if(p instanceof HorizontalScrollView)return rect((View)p).contains(bounds);
            p=p.getParent();
        }
        return false;
    }
    private static boolean enabled(){
        return ValueAnimator.areAnimatorsEnabled();
    }
    public static void capture(View oldBar){
        if(oldBar==null)return;
        try{
            View root=oldBar.getRootView();root.setTag(SNAPSHOT,null);
            Object running=oldBar.getTag(MOTION);
            TabMotion241 motion=running instanceof TabMotion241?(TabMotion241)running:null;
            try{
                if(!enabled()||!oldBar.isAttachedToWindow()||!oldBar.isShown())return;
                View line=selected(oldBar);if(line==null)return;
                String key=id(line);if(key==null)return;
                Rect bounds=underline(line);
                if(motion!=null&&motion.floating!=null){
                    bounds=new Rect(motion.floating.getBounds());Rect parent=rect(oldBar);
                    bounds.offset(parent.left,parent.top);
                }
                if(bounds.isEmpty()||!insideViewport(line,bounds))return;
                root.setTag(SNAPSHOT,new Object[]{key,bounds,line.getTag(COLOR),Long.valueOf(SystemClock.uptimeMillis())});
            }finally{if(motion!=null)motion.finish();}
        }catch(RuntimeException ignored){}
    }
    public static void schedule(View newBar){
        if(!(newBar instanceof ViewGroup))return;
        try{
            View root=newBar.getRootView();Object saved=root.getTag(SNAPSHOT);root.setTag(SNAPSHOT,null);
            if(!(saved instanceof Object[])||!enabled()||!newBar.isAttachedToWindow())return;
            Object[] data=(Object[])saved;
            if(SystemClock.uptimeMillis()-(Long)data[3]>500)return;
            TabMotion241 motion=new TabMotion241((ViewGroup)newBar,data);
            newBar.setTag(MOTION,motion);
            try{
                motion.observer=newBar.getViewTreeObserver();
                motion.observer.addOnPreDrawListener(motion);
                newBar.addOnAttachStateChangeListener(motion);
            }catch(RuntimeException ignored){motion.finish();}
        }catch(RuntimeException ignored){}
    }
    @Override public boolean onPreDraw(){
        try{
            if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(this);
            line=selected(bar);
            if(finished||!enabled()||line==null||!line.isShown()||id(line)==null
                    ||id(line).equals(snapshot[0])||!snapshot[2].equals(line.getTag(COLOR))
                    ||SystemClock.uptimeMillis()-(Long)snapshot[3]>500){finish();return true;}
            Rect old=new Rect((Rect)snapshot[1]),next=underline(line);
            if(old.isEmpty()||next.isEmpty()||old.equals(next)||!insideViewport(line,old)
                    ||!insideViewport(line,next)||Math.abs(old.top-next.top)>next.height()){
                finish();return true;
            }
            Rect parent=rect(bar);old.offset(-parent.left,-parent.top);next.offset(-parent.left,-parent.top);
            from=old;to=next;target=line.getBackground();
            if(target==null){finish();return true;}
            floating=new GradientDrawable();floating.setColor((Integer)snapshot[2]);
            floating.setCornerRadius(Math.max(1,Math.round(line.getResources().getDisplayMetrics().density)));
            floating.setBounds(from);
            bar.getOverlay().add(floating);
            target.setAlpha(0);
            animator=ValueAnimator.ofFloat(0f,1f);
            animator.setDuration(180);animator.setInterpolator(new DecelerateInterpolator(1.5f));
            animator.addUpdateListener(this);animator.addListener(this);
            if(observer!=null&&observer.isAlive())observer.addOnScrollChangedListener(this);
            animator.start();
        }catch(RuntimeException ignored){finish();}
        return true;
    }
    @Override public void onAnimationUpdate(ValueAnimator animation){
        if(finished||floating==null)return;
        float f=(Float)animation.getAnimatedValue();
        floating.setBounds(Math.round(from.left+(to.left-from.left)*f),
                Math.round(from.top+(to.top-from.top)*f),
                Math.round(from.right+(to.right-from.right)*f),
                Math.round(from.bottom+(to.bottom-from.bottom)*f));
        bar.invalidate();
    }
    private void finish(){
        if(finished)return;finished=true;
        if(observer!=null&&observer.isAlive()){
            observer.removeOnPreDrawListener(this);observer.removeOnScrollChangedListener(this);
        }
        bar.removeOnAttachStateChangeListener(this);
        if(animator!=null){animator.removeAllUpdateListeners();animator.removeAllListeners();animator.cancel();}
        if(target!=null)target.setAlpha(255);
        if(floating!=null)bar.getOverlay().remove(floating);
        if(bar.getTag(MOTION)==this)bar.setTag(MOTION,null);
    }
    @Override public void onScrollChanged(){finish();}
    @Override public void onViewAttachedToWindow(View v){}
    @Override public void onViewDetachedFromWindow(View v){finish();}
    @Override public void onAnimationStart(Animator animation){}
    @Override public void onAnimationEnd(Animator animation){finish();}
    @Override public void onAnimationCancel(Animator animation){finish();}
    @Override public void onAnimationRepeat(Animator animation){}
    // Separate keyed tag for the initial settings Activity creation only.
    private static final int SETTINGS_ENTRY=0x7e023346;
    static int settingsDuration242(float scale) {
        if(!(scale>0f)||Float.isInfinite(scale))return 0;
        return Math.max(1,Math.round(160f*Math.min(scale,10f)));
    }
    public static void prepareSettings242(android.app.Activity activity,android.os.Bundle saved) {
        if(saved!=null||activity==null)return;
        try {
            if(activity.getWindow()!=null)
                activity.getWindow().getDecorView().setTag(SETTINGS_ENTRY,Boolean.TRUE);
        } catch(RuntimeException ignored){}
    }
    public static void enterSettings242(android.app.Activity activity) {
        if(activity==null)return;
        try {
            if(activity.getWindow()==null)return;
            View decor=activity.getWindow().getDecorView();
            Object fresh=decor.getTag(SETTINGS_ENTRY);
            decor.setTag(SETTINGS_ENTRY,null);
            if(fresh!=Boolean.TRUE||activity.isFinishing()||activity.isDestroyed()||!enabled())return;
            View list=activity.findViewById(android.R.id.list);
            if(!(list instanceof android.widget.ListView)||list.getVisibility()!=View.VISIBLE)return;
            android.view.animation.Animation current=list.getAnimation();
            if(current!=null&&!current.hasEnded())return;
            float scale=Math.min(
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.TRANSITION_ANIMATION_SCALE,1f),
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1f));
            int time=settingsDuration242(scale);if(time==0)return;
            android.view.animation.AlphaAnimation fade=new android.view.animation.AlphaAnimation(.85f,1f);
            fade.setDuration(time);fade.setInterpolator(new DecelerateInterpolator(1.5f));fade.setFillAfter(false);
            list.startAnimation(fade);
        }catch(RuntimeException ignored){}
    }
    /** Scan only the fresh content tree. Never animate a whole activity or a media surface. */
    private static View browseList243(View root) {
        if(root==null)return null;
        java.util.ArrayDeque<View> pending=new java.util.ArrayDeque<>();
        pending.add(root);
        View found=null;
        int visited=0;
        while(!pending.isEmpty()){
            if(++visited>128)return null;
            View v=pending.removeFirst();
            if(v.getVisibility()!=View.VISIBLE)continue;
            if(v instanceof android.widget.ListView){
                if(found!=null)return null;
                found=v;
                continue; // Do not walk adapter rows or their children.
            }
            if(v instanceof ViewGroup){
                ViewGroup group=(ViewGroup)v;
                if(group.getChildCount()+pending.size()+visited>128)return null;
                for(int i=0;i<group.getChildCount();i++){
                    View child=group.getChildAt(i);
                    if(child!=null)pending.addLast(child);
                }
            }
        }
        return found;
    }
    public static void enterBrowse243(android.app.Activity activity,View root) {
        if(activity==null)return;
        try {
            if(activity.getWindow()==null)return;
            View decor=activity.getWindow().getDecorView();
            Object fresh=decor.getTag(SETTINGS_ENTRY);
            decor.setTag(SETTINGS_ENTRY,null);
            if(fresh!=Boolean.TRUE||activity.isFinishing()||activity.isDestroyed()||!enabled())return;
            if(root==null||root.getRootView()!=decor)return;
            View list=browseList243(root);
            if(list==null)return;
            android.view.animation.Animation current=list.getAnimation();
            if(current!=null&&!current.hasEnded())return;
            float scale=Math.min(
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.TRANSITION_ANIMATION_SCALE,1f),
                android.provider.Settings.Global.getFloat(activity.getContentResolver(),android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,1f));
            int time=settingsDuration242(scale);if(time==0)return;
            android.view.animation.AlphaAnimation fade=new android.view.animation.AlphaAnimation(.85f,1f);
            fade.setDuration(time);fade.setInterpolator(new DecelerateInterpolator(1.5f));fade.setFillAfter(false);
            list.startAnimation(fade);
        }catch(RuntimeException ignored){}
    }
    // Only these two screens use the common Activity hook; existing direct hooks are untouched.
    static boolean commonBrowse245(String name) {
        return "com.sauzask.nicoid.NicoidRankingActivity".equals(name)
            || "com.sauzask.nicoid.NicoidUserVideoListActivity".equals(name);
    }
    public static void prepareCommon245(android.app.Activity activity,android.os.Bundle saved) {
        if(activity!=null&&commonBrowse245(activity.getClass().getName()))
            prepareSettings242(activity,saved);
    }
    public static void enterCommon245(android.app.Activity activity,View root) {
        if(activity!=null&&commonBrowse245(activity.getClass().getName()))
            enterBrowse243(activity,root);
    }
    /** Missing URL is not a valid row identity; preserve positional fallback. */
    public static boolean sameRefreshAnchor(String anchor,Object candidate){
        return anchor!=null&&!anchor.isEmpty()&&anchor.equals(candidate);
    }
}
