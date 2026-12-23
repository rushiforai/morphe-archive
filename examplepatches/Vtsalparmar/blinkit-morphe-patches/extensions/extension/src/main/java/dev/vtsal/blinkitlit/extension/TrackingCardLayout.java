package dev.vtsal.blinkitlit.extension;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.WeakHashMap;

/** Only the two Crystal map holders share crystal_map_snippet.xml. */
final class TrackingCardLayout implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
    private static final WeakHashMap<View,WeakReference<TrackingCardLayout>> active=new WeakHashMap<>();
    private final ViewGroup holder,motion;
    private final View map;
    private final Method progress;
    private ViewTreeObserver observer;
    private int applied=-1, width;
    private boolean retried, yielded;
    private TrackingCardLayout(ViewGroup h,ViewGroup m,View box,Method getter){
        holder=h;motion=m;map=box;progress=getter;
    }
    private static View child(View v,String name){
        int id=v.getResources().getIdentifier(name,"id",v.getContext().getPackageName());
        return id==0?null:v.findViewById(id);
    }
    static void watch(View source){
        try{
            View v=source;
            for(int i=0;v!=null&&i<18;i++){
                String type=v.getClass().getName();
                if(type.equals("com.blinkit.commons.ui.ui.snippets.crystalMapSnippetV2.CrystalMapSnippetV2VH")||
                   type.equals("com.blinkit.commons.ui.ui.snippets.crystalMapSnippet.CrystalMapSnippetVH")){
                    WeakReference<TrackingCardLayout> ref=active.get(v);
                    if(ref!=null&&ref.get()!=null)return;
                    View scene=child(v,"motion_layout");
                    if(!(scene instanceof ViewGroup)||!(v instanceof ViewGroup))return;
                    View box=child(scene,"container");
                    if(box==null||box.getParent()!=scene)return;
                    TrackingCardLayout listener=new TrackingCardLayout((ViewGroup)v,(ViewGroup)scene,box,
                        scene.getClass().getMethod("getProgress"));
                    active.put(v,new WeakReference<>(listener));
                    v.addOnAttachStateChangeListener(listener);
                    if(v.isAttachedToWindow())listener.onViewAttachedToWindow(v);
                    return;
                }
                v=v.getParent() instanceof View?(View)v.getParent():null;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    public void onViewAttachedToWindow(View v){
        if(observer!=null&&observer.isAlive())return;
        observer=v.getViewTreeObserver();observer.addOnPreDrawListener(this);
    }
    public void onViewDetachedFromWindow(View v){
        if(observer!=null&&observer.isAlive())observer.removeOnPreDrawListener(this);
        observer=null;restore();retried=yielded=false;
    }
    private void remeasure(){
        View v=motion;
        while(v!=null&&v!=holder){
            v.forceLayout();
            v=v.getParent() instanceof View?(View)v.getParent():null;
        }
        holder.requestLayout();
    }
    private boolean restore(){
        int old=applied;applied=-1;
        ViewGroup.LayoutParams lp=motion.getLayoutParams();
        if(old<0||lp==null||lp.height!=old)return true;
        lp.height=ViewGroup.LayoutParams.WRAP_CONTENT;
        motion.setLayoutParams(lp);remeasure();return false;
    }
    public boolean onPreDraw(){
        try{
            int w=motion.getWidth();
            if(width!=w){
                width=w;retried=yielded=false;
                if(applied>=0)return restore();
            }
            if(w<=0||map.getWidth()<=0||map.getHeight()<=0||!map.isShown()||
               map.getWidth()>.66f*w||map.getParent()!=motion){
                retried=yielded=false;
                return applied<0||restore();
            }
            if(yielded)return true;
            int pad=Math.max(0,map.getTop()-motion.getPaddingTop());
            int bottom=map.getBottom()+pad;
            // Use actual bounds, including large fonts and any visible action.
            for(int i=0;i<motion.getChildCount();i++){
                View c=motion.getChildAt(i);
                if(c.getVisibility()!=View.VISIBLE||c.getAlpha()<=0||c.getHeight()==0)continue;
                int margin=c.getLayoutParams() instanceof ViewGroup.MarginLayoutParams?
                    ((ViewGroup.MarginLayoutParams)c.getLayoutParams()).bottomMargin:0;
                bottom=Math.max(bottom,(int)Math.ceil(c.getY()+c.getHeight())+Math.max(0,margin));
            }
            bottom+=motion.getPaddingBottom();
            boolean excess=motion.getHeight()-bottom>map.getHeight()/3;
            if(!excess&&applied<0){
                // If only an ancestor retained the old size, remeasure once.
                if(holder.getHeight()-motion.getBottom()>map.getHeight()/2){
                    if(!retried){retried=true;remeasure();return false;}
                }else retried=false;
                return true;
            }
            float p=((Number)progress.invoke(motion)).floatValue();
            if(!(p>=.999f&&p<=1f)){retried=false;return restore();}
            ViewGroup.LayoutParams lp=motion.getLayoutParams();
            if(applied>=0){
                if(lp.height!=applied||bottom>applied+1){yielded=true;return restore();}
                return true;
            }
            if(lp.height!=ViewGroup.LayoutParams.WRAP_CONTENT)return true;
            // First give the stock scene a fresh measurement at its current endpoint.
            if(!retried){retried=true;remeasure();return false;}
            // Some MotionLayout versions retain the expanded wrap height. Only
            // constrain that scene, never its header, footer or RecyclerView.
            applied=bottom;lp.height=bottom;motion.setLayoutParams(lp);remeasure();
            return false;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){return restore();}
    }
}
