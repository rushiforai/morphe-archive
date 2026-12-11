package dev.vtsal.blinkit.extension;

import android.app.Activity;
import android.content.Context;
import android.app.Application;
import android.content.ContextWrapper;
import android.os.Bundle;
import android.os.Build;
import android.graphics.Rect;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import java.util.IdentityHashMap;
import java.util.Map;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;

/** Native bar child only; no fake tab model, analytics, deeplink or fragment identity. */
public final class InsightsNavigation {
    private static final String BAR="com.blinkit.consumerapp.ui.bottomnavbar.BottomNavBar";
    private static final String TAB="com.blinkit.consumerapp.ui.bottomnavbar.tabs.BottomNavTabView";
    private static final String TAG="community_local_insights";
    private static final String[] TITLES={"Home","Order Again","Categories","Print"};
    private static WeakReference<ViewGroup> host=new WeakReference<>(null);
    private static Session active,exiting;
    private static WeakReference<Activity> boundActivity=new WeakReference<>(null);
    private static String lastOpen="Not opened";
    static String diagnostic(){Session s=active;return lastOpen+(s==null?"":s.indicatorView==null?" · Indicator view missing":s.nativePath==null?" · Indicator path missing":s.indicatorDrawn?" · Indicator rendered":" · Indicator waiting");}
    private InsightsNavigation(){}
    static boolean coveringStockCart(){return active!=null||exiting!=null;}
    private static Object field(Object obj,String name)throws ReflectiveOperationException{
        Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);
    }
    private static boolean expected(View v,int i)throws ReflectiveOperationException{
        if(!TAB.equals(v.getClass().getName()))return false;
        Object model=field(v,"c");
        if(model==null)return false;
        for(String method:new String[]{"u2","w2"}){
            Object state=model.getClass().getMethod(method).invoke(model);
            if(state==null)continue;
            Object text=state.getClass().getMethod("getTitle").invoke(state);
            if(text!=null&&TITLES[i].equalsIgnoreCase(String.valueOf(text.getClass().getMethod("d3").invoke(text)).trim()))return true;
        }
        return false;
    }
    public static void bind(ViewGroup bar,Activity activity){
        if(!RuntimePreferences.showDashboard()||bar==null||!BAR.equals(bar.getClass().getName()))return;
        try{
            if(!(bar instanceof LinearLayout)||bar.findViewWithTag(TAG)!=null||bar.getChildCount()!=4)return;
            // Match the exact four native tabs instead of shifting unknown configs.
            for(int i=0;i<4;i++)if(!expected(bar.getChildAt(i),i))return;
            Context c=bar.getContext();
            LocalTab tab=new LocalTab(c,bar);
            tab.setTag(TAG);tab.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
            View original=bar.getChildAt(3);
            ViewGroup.LayoutParams p=original.getLayoutParams();
            if(p instanceof LinearLayout.LayoutParams){
                LinearLayout.LayoutParams copy=new LinearLayout.LayoutParams((LinearLayout.LayoutParams)p);
                tab.setLayoutParams(copy);
            }
            tab.setPadding(original.getPaddingLeft(),original.getPaddingTop(),original.getPaddingRight(),original.getPaddingBottom());
            tab.setOnClickListener(v->open(bar));
            bar.addView(tab);host=new WeakReference<>(bar);boundActivity=new WeakReference<>(activity);
            collapse(bar);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    public static void collapse(ViewGroup bar){
        if(bar==null||!RuntimePreferences.showDashboard())return;
        try{
            View local=bar.findViewWithTag(TAG);if(local==null)return;
            float progress=((Number)field(bar,"V0")).floatValue();
            if(active!=null&&active.bar==bar&&progress>=.99f)close();
            float alpha=Math.max(0f,Math.min(1f,1f-progress));
            local.setAlpha(alpha);local.setClickable(progress<.99f);
            local.setImportantForAccessibility(progress<.99f?View.IMPORTANT_FOR_ACCESSIBILITY_YES:View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    /** Handle only the fifth tab before stock dispatchTouchEvent's shape gate.
     * Other gestures continue through the unmodified native dispatcher. */
    public static boolean dispatchLocal(ViewGroup bar,MotionEvent e){
        if(!RuntimePreferences.showDashboard()||bar==null||e==null)return false;
        View local=bar.findViewWithTag(TAG);if(!(local instanceof LocalTab))return false;
        LocalTab t=(LocalTab)local;
        int action=e.getActionMasked();
        boolean inside=e.getX()>=t.getX()&&e.getX()<t.getX()+t.getWidth()&&e.getY()>=t.getY()&&e.getY()<t.getY()+t.getHeight();
        if(action==MotionEvent.ACTION_DOWN){
            t.localGesture=inside&&t.isShown()&&t.isEnabled()&&t.getAlpha()>.01f;
            t.setPressed(t.localGesture);return t.localGesture;
        }
        if(!t.localGesture)return false;
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
            t.localGesture=false;t.setPressed(false);
            if(action==MotionEvent.ACTION_UP&&inside){lastOpen="Tap received";t.performClick();}
        }else if(action==MotionEvent.ACTION_MOVE)t.setPressed(inside);
        else if(action==MotionEvent.ACTION_POINTER_DOWN)t.setPressed(false);
        return true;
    }
    private static Activity owner(Context c){
        for(int i=0;i<12&&c!=null;i++){
            if(c instanceof Activity)return (Activity)c;
            if(!(c instanceof ContextWrapper))return null;
            Context next=((ContextWrapper)c).getBaseContext();if(next==c)return null;c=next;
        }return null;
    }
    private static boolean descendant(View v,ViewGroup root){
        for(int i=0;i<64&&v!=null;i++){if(v==root)return true;v=v.getParent() instanceof View?(View)v.getParent():null;}
        return false;
    }
    private static void open(ViewGroup bar){
        if(!RuntimePreferences.showDashboard())return;
        if(active!=null){if(active.bar==bar)return;close();}
        finishExit();
        Activity activity=host.get()==bar?boundActivity.get():null;
        if(activity==null)activity=owner(bar.getContext());
        if(activity==null||activity.isFinishing()||activity.isDestroyed()){lastOpen="Activity unavailable";return;}
        View decor=activity.getWindow().getDecorView();
        View content=activity.findViewById(android.R.id.content);
        FrameLayout parent=null;
        if(content instanceof FrameLayout&&descendant(bar,(FrameLayout)content))parent=(FrameLayout)content;
        else if(decor instanceof FrameLayout&&descendant(bar,(FrameLayout)decor))parent=(FrameLayout)decor;
        if(parent==null||!bar.isShown()||bar.getChildCount()<5){failOpen(activity,"Host layout unavailable");return;}
        Session session=new Session(activity,parent,bar);
        active=session;
        try{
            if(!session.attach()){String failure=lastOpen;close();failOpen(activity,failure);}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){close();failOpen(activity,"Dashboard render: "+e.getClass().getSimpleName());}
    }
    private static void failOpen(Activity a,String stage){
        lastOpen=stage;Toast.makeText(a,"Insights: "+stage,Toast.LENGTH_SHORT).show();
    }
    /** Restore stock tab visuals before the real native click handler. */
    public static void beforeNativeTab(ViewGroup bar){
        if(active!=null&&active.bar==bar)animateClose();
    }
    public static void beforeBind(ViewGroup bar){
        if(active!=null&&active.bar==bar)close();
        if(exiting!=null&&exiting.bar==bar)finishExit();
    }
    /** Legacy navigation-event dispatch hook. Ignore all other windows. */
    public static boolean consumeBack(){
        Session s=active;
        if(s==null||!s.activity.hasWindowFocus())return false;
        animateClose();return true;
    }
    private static void close(){
        Session s=active;if(s==null)return;active=null;s.detach();
    }
    private static void finishExit(){Session s=exiting;if(s==null)return;exiting=null;s.detach();}
    private static void animateClose(){
        Session s=active;if(s==null)return;
        finishExit();active=null;exiting=s;s.exit();
    }
    /** The actual indicator is a separate native view. Preserve its path,
     * paint, original tab index and own animation state. Translate only
     * this active session's native draw, not other bottom navigation views. */
    public static void drawNativeIndicator(android.graphics.Canvas canvas,android.graphics.Path path,android.graphics.Paint paint){
        Session s=active!=null?active:exiting;
        if(s==null||s.indicatorProgress<=0f||s.indicatorView==null||path!=s.nativePath||s.local==null){
            canvas.drawPath(path,paint);return;
        }
        float dx=0f;
        try{
            path.computeBounds(s.indicatorBounds,true);
            s.indicatorView.getLocationInWindow(s.indicatorPosition);
            s.local.getLocationInWindow(s.localPosition);
            float target=s.localPosition[0]-s.indicatorPosition[0]+s.local.getWidth()/2f;
            if(!s.indicatorBounds.isEmpty()&&s.local.getWidth()>0){
                dx=(target-s.indicatorBounds.centerX())*s.indicatorProgress;
                s.indicatorDrawn=true;
            }
        }catch(RuntimeException ignored){dx=0f;}
        int save=canvas.save();
        try{canvas.translate(dx,0f);canvas.drawPath(path,paint);}
        finally{canvas.restoreToCount(save);}
    }
    private static View findIndicator(ViewGroup bar){
        if(!(bar.getParent() instanceof ViewGroup))return null;
        ViewGroup parent=(ViewGroup)bar.getParent();
        for(int i=0;i<parent.getChildCount();i++){
            View v=parent.getChildAt(i);
            if(!"com.blinkit.consumerapp.ui.bottomnavbar.indicators.BottomNavBarIndicator".equals(v.getClass().getName()))continue;
            try{if(((Number)field(v,"a")).intValue()==bar.getId())return v;}
            catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        }
        return null;
    }
    static boolean returnTo(Activity activity,int index){
        ViewGroup bar=host.get();
        if(bar==null||boundActivity.get()!=activity||!bar.isAttachedToWindow()||index<0||index>=4||bar.getChildCount()<4)return false;
        View v=bar.getChildAt(index);
        try{if(!expected(v,index))return false;}catch(ReflectiveOperationException|RuntimeException|LinkageError e){return false;}
        animateClose();
        return v.isAttachedToWindow()&&v.isEnabled()&&v.performClick();
    }
    private static final class Session implements ViewTreeObserver.OnPreDrawListener,Application.ActivityLifecycleCallbacks{
        final Activity activity;final FrameLayout content,mount;final ViewGroup bar;
        final View[] original=new View[4];
        final Map<View,Object> visualStates=new IdentityHashMap<>();
        final Map<View,Integer> accessibility=new IdentityHashMap<>();
        SpendingDashboardActivity dashboard;View local;Object backCallback;
        LocalCartStrip.Binding localCart;
        boolean lifecycleRegistered,drawRegistered,detached,visualsRestored;
        int statusTop,oldStatus;
        boolean statusChanged;
        float indicatorProgress=0f;
        android.animation.ValueAnimator transition;
        View indicatorView;
        android.graphics.Path nativePath;
        final android.graphics.RectF indicatorBounds=new android.graphics.RectF();
        final int[] indicatorPosition=new int[2],localPosition=new int[2];
        boolean indicatorDrawn;
        void captureIndicator(){
            indicatorView=findIndicator(bar);nativePath=null;
            if(indicatorView==null)return;
            try{
                java.lang.reflect.Method getter=indicatorView.getClass().getDeclaredMethod("getIndicator");getter.setAccessible(true);
                Object state=getter.invoke(indicatorView);
                if(state==null)return;
                Field pathField=state.getClass().getSuperclass().getDeclaredField("a");pathField.setAccessible(true);
                Object path=pathField.get(state);if(path instanceof android.graphics.Path)nativePath=(android.graphics.Path)path;
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        }
        void invalidateIndicator(){if(indicatorView!=null)indicatorView.invalidate();}
        View selectedStock;
        int nativeSelectedText;
        int nativeSelectedWeight=600;
        String nativeSelectedFamily;
        Session(Activity activity,FrameLayout content,ViewGroup bar){
            this.activity=activity;this.content=content;this.bar=bar;mount=new FrameLayout(activity);
            mount.setClickable(true);mount.setFocusable(true);
        }
        boolean attach()throws ReflectiveOperationException{
            lastOpen="Check native tabs";
            local=bar.findViewWithTag(TAG);if(!(local instanceof LocalTab))return false;
            for(int i=0;i<4;i++){original[i]=bar.getChildAt(i);if(!TAB.equals(original[i].getClass().getName()))return false;}
            captureIndicator();
            lastOpen="Check dashboard bounds";
            FrameLayout.LayoutParams lp=geometry();if(lp==null)return false;
            // Keep the original native bar in its original hierarchy. Only
            // the content region above it is covered by a local view.
            float z=0;for(int i=0;i<content.getChildCount();i++)z=Math.max(z,content.getChildAt(i).getZ());
            mount.setElevation(z+1f);
            hideUnderlying();
            content.addView(mount,lp);
            // setData DEX: u2 is selected, w2 is unselected. Use the
            // stock private visual binder only; never change model selection.
            for(View v:original)try{
                Object model=field(v,"c");
                if(model!=null&&(v.isSelected()||Boolean.TRUE.equals(model.getClass().getMethod("l").invoke(model)))){
                    selectedStock=v;
                    Object title=field(field(v,"b"),"b");
                    if(title instanceof View){nativeSelectedText=titleColor((View)title);nativeSelectedWeight=titleWeight((View)title);nativeSelectedFamily=titleFamily((View)title);}
                    Object previous=field(v,"f"),normal=model.getClass().getMethod("w2").invoke(model);
                    if(previous!=null&&normal!=null){visualStates.put(v,previous);visual(v,normal);}
                }
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            LocalTab tab=(LocalTab)local;tab.activeText=nativeSelectedText;tab.activeWeight=nativeSelectedWeight;tab.activeFamily=nativeSelectedFamily;
            styleLocal(tab,true);
            oldStatus=activity.getWindow().getStatusBarColor();
            // Use the existing opaque status colour if available; otherwise
            // edge-to-edge header draws behind the system status area.
            int topColor=InsightsHeader.topColor(activity,oldStatus);
            mount.setBackground(new InsightsHeader(activity,topColor));
            if(statusTop==0&&android.graphics.Color.alpha(oldStatus)==255){activity.getWindow().setStatusBarColor(topColor);statusChanged=true;}
            mount.setPadding(0,statusTop,0,0);
            lastOpen="Render dashboard";
            dashboard=new SpendingDashboardActivity(activity,mount,InsightsNavigation::animateClose);dashboard.attach();
            localCart=LocalCartStrip.attachInsights(activity,mount,bar,()->active==this);
            animate(true);
            content.getViewTreeObserver().addOnPreDrawListener(this);drawRegistered=true;
            activity.getApplication().registerActivityLifecycleCallbacks(this);lifecycleRegistered=true;
            if(Build.VERSION.SDK_INT>=33)try{backCallback=Back33.register(activity);}catch(RuntimeException|LinkageError ignored){}
            lastOpen="Dashboard mounted";return true;
        }
        FrameLayout.LayoutParams geometry(){
            if(!bar.isAttachedToWindow()||!bar.isShown()||!content.isAttachedToWindow()||!descendant(bar,content))return null;
            if(content.getWidth()<=0||content.getHeight()<=0||bar.getHeight()<=0)return null;
            int[] root=new int[2],bottom=new int[2];content.getLocationInWindow(root);bar.getLocationInWindow(bottom);
            int top=0;
            if(Build.VERSION.SDK_INT>=30&&content.getRootWindowInsets()!=null){
                int inset=content.getRootWindowInsets().getInsets(android.view.WindowInsets.Type.statusBars()|android.view.WindowInsets.Type.displayCutout()).top;
                int[] decor=new int[2];activity.getWindow().getDecorView().getLocationInWindow(decor);
                top=Math.max(0,decor[1]+inset-root[1]);
            }else{
                Rect visible=new Rect();content.getWindowVisibleDisplayFrame(visible);
                int[] screen=new int[2];content.getLocationOnScreen(screen);top=Math.max(0,visible.top-screen[1]);
            }
            int end=bottom[1]-root[1];
            end=Math.min(end,content.getHeight());
            if(end<=top+SettingsStyle.dp(activity,80))return null;
            statusTop=top;
            FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-1);
            lp.topMargin=0;lp.bottomMargin=content.getHeight()-end;return lp;
        }
        void hideUnderlying(){
            // Hide sibling content from accessibility without hiding the
            // ancestor path that contains the real navigation bar.
            View child=bar;
            while(child!=content&&child.getParent() instanceof ViewGroup){
                ViewGroup parent=(ViewGroup)child.getParent();
                for(int i=0;i<parent.getChildCount();i++){View sibling=parent.getChildAt(i);if(sibling==child||sibling==mount)continue;
                    accessibility.put(sibling,sibling.getImportantForAccessibility());
                    sibling.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}
                child=parent;
            }
        }
        @Override public boolean onPreDraw(){
            if(active!=this&&exiting!=this)return true;
            try{
                if(!RuntimePreferences.showDashboard()||bar.findViewWithTag(TAG)!=local||activity.isFinishing()||activity.isDestroyed()){abort();return true;}
                FrameLayout.LayoutParams next=geometry();if(next==null){abort();return true;}
                for(int i=0;i<4;i++)if(bar.getChildAt(i)!=original[i]){abort();return true;}
                FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)mount.getLayoutParams();
                if(mount.getPaddingTop()!=statusTop)mount.setPadding(0,statusTop,0,0);
                if(lp.topMargin!=next.topMargin||lp.bottomMargin!=next.bottomMargin){mount.setLayoutParams(next);return false;}
            }catch(RuntimeException|LinkageError e){abort();}
            return true;
        }
        void abort(){if(active==this)close();else if(exiting==this)finishExit();}
        void restoreVisuals(){
            if(visualsRestored)return;visualsRestored=true;
            for(Map.Entry<View,Object> entry:visualStates.entrySet())if(entry.getKey().getParent()==bar)try{visual(entry.getKey(),entry.getValue());}catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            if(local instanceof LocalTab)styleLocal((LocalTab)local,false);
        }
        void animate(boolean entering){
            if(transition!=null){transition.removeAllListeners();transition.cancel();transition=null;}
            if(!android.animation.ValueAnimator.areAnimatorsEnabled()){
                indicatorProgress=entering?1f:0f;mount.setAlpha(indicatorProgress);mount.setTranslationX(0);invalidateIndicator();bar.invalidate();if(!entering)finishExit();return;
            }
            final float start=entering?0f:indicatorProgress,end=entering?1f:0f;
            mount.setAlpha(entering?0f:mount.getAlpha());
            transition=android.animation.ValueAnimator.ofFloat(start,end);
            transition.setDuration(entering?240:190);
            transition.setInterpolator(new android.view.animation.PathInterpolator(.2f,0f,0f,1f));
            transition.addUpdateListener(anim->{
                indicatorProgress=(Float)anim.getAnimatedValue();
                mount.setAlpha(indicatorProgress);
                if(mount.getChildCount()>0)mount.getChildAt(0).setTranslationX(SettingsStyle.dp(activity,14)*(1f-indicatorProgress));
                invalidateIndicator();bar.invalidate();
            });
            transition.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator animation){if(!entering&&exiting==Session.this)finishExit();}});
            transition.start();
        }
        void exit(){if(localCart!=null){localCart.dispose();localCart=null;}restoreVisuals();animate(false);}
        void detach(){
            if(detached)return;detached=true;
            if(transition!=null){transition.removeAllListeners();transition.cancel();transition=null;}
            restoreVisuals();invalidateIndicator();bar.invalidate();
            if(statusChanged&&activity.getWindow().getStatusBarColor()==InsightsHeader.topColor(activity,oldStatus))activity.getWindow().setStatusBarColor(oldStatus);
            if(drawRegistered&&content.getViewTreeObserver().isAlive())content.getViewTreeObserver().removeOnPreDrawListener(this);
            if(lifecycleRegistered)activity.getApplication().unregisterActivityLifecycleCallbacks(this);
            if(Build.VERSION.SDK_INT>=33&&backCallback!=null)try{Back33.unregister(activity,backCallback);}catch(RuntimeException ignored){}
            if(localCart!=null){localCart.dispose();localCart=null;}
            if(dashboard!=null)dashboard.dispose();
            if(mount.getParent()==content)content.removeView(mount);
            for(Map.Entry<View,Integer> entry:accessibility.entrySet())entry.getKey().setImportantForAccessibility(entry.getValue());
        }
        @Override public void onActivityPaused(Activity a){if(a==activity)abort();}
        @Override public void onActivityDestroyed(Activity a){if(a==activity)abort();}
        @Override public void onActivityCreated(Activity a,Bundle b){}
        @Override public void onActivityStarted(Activity a){}
        @Override public void onActivityResumed(Activity a){}
        @Override public void onActivityStopped(Activity a){}
        @Override public void onActivitySaveInstanceState(Activity a,Bundle b){}
    }
    private static final class Back33{
        static Object register(Activity activity){
            OnBackInvokedCallback callback=InsightsNavigation::animateClose;
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY,callback);
            return callback;
        }
        static void unregister(Activity activity,Object callback){activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((OnBackInvokedCallback)callback);}
    }
    private static void visual(View v,Object state)throws ReflectiveOperationException{
        java.lang.reflect.Method m=v.getClass().getDeclaredMethod("setTabState",state.getClass());
        m.setAccessible(true);m.invoke(v,state);
    }
    private static void styleLocal(LocalTab tab,boolean selected){tab.activeVisual=selected;tab.setSelected(selected);tab.refresh();}
    private static Object get(View v,String method)throws ReflectiveOperationException{return v.getClass().getMethod(method).invoke(v);}
    private static int titleColor(View v){try{return v instanceof TextView?((TextView)v).getCurrentTextColor():((Number)get(v,"getTextColor")).intValue();}catch(ReflectiveOperationException|RuntimeException e){return SettingsStyle.secondary(v.getContext());}}
    private static int titleWeight(View v){try{return v instanceof TextView?((TextView)v).getTypeface().getWeight():((Number)get(v,"getFontWeight")).intValue();}catch(ReflectiveOperationException|RuntimeException e){return 400;}}
    private static String titleFamily(View v){try{return v instanceof TextView?null:(String)get(v,"getFontFamily");}catch(ReflectiveOperationException|RuntimeException e){return null;}}
    /** Align to the measured native label and artwork, not fixed dp guesses.
     * Original DEX binding b.b is the title, b.d is the image view. */
    static final class LocalTab extends FrameLayout implements ViewTreeObserver.OnPreDrawListener{
        boolean localGesture;
        final ViewGroup bar;
        final TextView label;
        InsightsTabGlyph icon;
        int iconW,iconH,iconY,labelH,labelY,inkColor,activeText;
        int activeWeight=600;
        String activeFamily;
        boolean activeVisual;
        float textPx;
        android.graphics.Typeface face;
        boolean fontPadding=true,initialized,wasSelected;
        int lastWeight;
        String lastFamily;
        LocalTab(Context c,ViewGroup bar){
            super(c);this.bar=bar;
            int color=SettingsStyle.secondary(c);
            icon=new InsightsTabGlyph(c,color,false);
            label=SettingsStyle.text(c,"Insights",12,color,false);
            label.setGravity(Gravity.CENTER);label.setSingleLine(true);
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(icon,new FrameLayout.LayoutParams(SettingsStyle.dp(c,26),SettingsStyle.dp(c,26)));
            addView(label,new FrameLayout.LayoutParams(-1,-2));
            setContentDescription("Insights");setFocusable(true);setClickable(true);
            setBackground(new RippleDrawable(ColorStateList.valueOf(0x18000000),null,SettingsStyle.rounded(c,Color.WHITE,10)));
        }
        @Override protected void onAttachedToWindow(){super.onAttachedToWindow();getViewTreeObserver().addOnPreDrawListener(this);}
        @Override protected void onDetachedFromWindow(){if(getViewTreeObserver().isAlive())getViewTreeObserver().removeOnPreDrawListener(this);super.onDetachedFromWindow();}
        @Override public boolean onPreDraw(){refresh();return true;}
        void refresh(){
            // Immediate visual feedback even before native measurements arrive.
            int fallback=activeVisual?(activeText!=0?activeText:SettingsStyle.ink(getContext())):SettingsStyle.secondary(getContext());
            if(!initialized||wasSelected!=activeVisual){icon.setStyle(SettingsStyle.secondary(getContext()),activeVisual);label.setTextColor(fallback);label.setTypeface(SettingsStyle.font(getContext(),activeVisual));}
            try{
                View ref=bar.getChildAt(3);if(ref==null||ref==this)return;
                Object binding=field(ref,"b");Object title=field(binding,"b"),art=field(binding,"d");
                if(!(title instanceof View)||!(art instanceof View))return;
                // BlinkitTextView extends View, NOT Android TextView.
                View nativeTitle=(View)title,nativeIcon=(View)art;
                if(nativeTitle.getHeight()<=0||nativeIcon.getHeight()<=0||nativeIcon.getWidth()<=0)return;
                int[] base=new int[2],pos=new int[2];getLocationInWindow(base);
                nativeIcon.getLocationInWindow(pos);int iy=pos[1]-base[1];
                nativeTitle.getLocationInWindow(pos);int ly=pos[1]-base[1];
                int iw=nativeIcon.getWidth(),ih=nativeIcon.getHeight(),lh=nativeTitle.getHeight();
                int color=activeVisual?(activeText!=0?activeText:SettingsStyle.ink(getContext())):titleColor(nativeTitle);
                int weight=activeVisual?Math.max(600,activeWeight):titleWeight(nativeTitle);
                String family=activeVisual?activeFamily:titleFamily(nativeTitle);
                float size=nativeTitle instanceof TextView?((TextView)nativeTitle).getTextSize():((Number)get(nativeTitle,"getTextSize")).floatValue();
                boolean fp=nativeTitle instanceof TextView?((TextView)nativeTitle).getIncludeFontPadding():Boolean.TRUE.equals(get(nativeTitle,"getIncludeFontPadding"));
                android.graphics.Typeface tf=SettingsStyle.font(getContext(),weight>=600);
                if(nativeTitle instanceof TextView&&!activeVisual&&((TextView)nativeTitle).getTypeface()!=null)tf=((TextView)nativeTitle).getTypeface();
                if(initialized&&wasSelected==activeVisual&&iw==iconW&&ih==iconH&&iy==iconY&&lh==labelH&&ly==labelY&&color==inkColor&&size==textPx&&fp==fontPadding&&lastWeight==weight&&java.util.Objects.equals(lastFamily,family))return;
                initialized=true;wasSelected=activeVisual;iconW=iw;iconH=ih;iconY=iy;labelH=lh;labelY=ly;inkColor=color;face=tf;textPx=size;fontPadding=fp;lastWeight=weight;lastFamily=family;
                icon.setStyle(titleColor(nativeTitle),activeVisual);
                label.setTextColor(color);label.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,size);label.setTypeface(tf);label.setIncludeFontPadding(fp);
                label.setPadding(0,nativeTitle.getPaddingTop(),0,nativeTitle.getPaddingBottom());
                try{float spacing=((Number)get(nativeTitle,"getLetterSpacing")).floatValue();label.setLetterSpacing(spacing);}catch(ReflectiveOperationException|RuntimeException ignored){}
                FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,lh);label.setLayoutParams(lp);requestLayout();
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        }
        @Override protected void onMeasure(int width,int height){
            super.onMeasure(width,height);
            int h=getMeasuredHeight(),w=getMeasuredWidth();
            int refHeight=bar.getChildAt(3)==null?0:bar.getChildAt(3).getMeasuredHeight();
            if(refHeight>0&&MeasureSpec.getMode(height)!=MeasureSpec.EXACTLY)h=resolveSize(refHeight,height);
            if(h<=0)h=resolveSize(SettingsStyle.dp(getContext(),48),height);
            setMeasuredDimension(w,h);
            int iw=initialized?iconW:SettingsStyle.dp(getContext(),26),ih=initialized?iconH:iw;
            icon.measure(MeasureSpec.makeMeasureSpec(Math.min(w,iw),MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(ih,MeasureSpec.EXACTLY));
            label.measure(MeasureSpec.makeMeasureSpec(w,MeasureSpec.EXACTLY),initialized?MeasureSpec.makeMeasureSpec(labelH,MeasureSpec.EXACTLY):MeasureSpec.makeMeasureSpec(h,MeasureSpec.AT_MOST));
        }
        @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
            int w=r-l,h=b-t,iw=icon.getMeasuredWidth(),ih=icon.getMeasuredHeight(),lh=label.getMeasuredHeight();
            int iy=initialized?iconY:Math.max(0,(h-ih-lh)/2);
            int ly=initialized?labelY:iy+ih;
            iy=Math.max(0,Math.min(h-ih,iy));ly=Math.max(0,Math.min(h-lh,ly));
            icon.layout((w-iw)/2,iy,(w+iw)/2,iy+ih);
            label.layout(0,ly,w,ly+lh);
        }
    }
}
