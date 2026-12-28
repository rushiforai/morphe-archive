package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/** Only the two community-modified tab surfaces lack a native cart slot.
 * Render a matching local pill using the existing, validated cart snapshot
 * and dispatch the native cart action. No extra cart requests, no checkout
 * changes, no floating window, no duplicate pill on stock shopping tabs. */
final class LocalCartStrip {
    private static final String HOME="com.blinkit.home.HomeActivity";
    private static final String BAR="com.blinkit.consumerapp.ui.bottomnavbar.BottomNavBar";
    private static final int BAR_ID=0x7f0b0379;
    private static final int PILL_ID=0x7f0b05af;
    private static final String ACTION="com.blinkit.commons.ui.base.action.blinkitaction.models.BlinkitDeeplinkActionData";
    private static final WeakHashMap<View,Binding> bindings=new WeakHashMap<>();
    private static final WeakHashMap<Activity,WeakReference<Binding>> historyBindings=new WeakHashMap<>();
    private static String historyStage="Not attached";
    static String diagnostic(){return historyStage;}
    private static void reportHistory(String stage){if(!stage.equals(historyStage)){historyStage=stage;android.util.Log.i("BlinkitLocalCart","Order Again: "+stage);}}
    private static Binding historyBinding(Activity a){WeakReference<Binding> ref=historyBindings.get(a);return ref==null?null:ref.get();}
    private static Object field(Object o,String name)throws ReflectiveOperationException{Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private LocalCartStrip(){}
    // The existing Order Again replacement already receives the actual native
    // controller. Its original DEX fields b and d are the tab content
    // FrameLayout and BottomNavBar. This path does not depend on fragment
    // onViewCreated reaching our inset hook.
    static void attachHistoryController(Activity a,Object controller){
        if(!HOME.equals(a.getClass().getName())||controller==null||
            !"com.blinkit.consumerapp.ui.bottomnavbar.i".equals(controller.getClass().getName()))return;
        try{
            Object root=field(controller,"b"),bar=field(controller,"d");
            if(!(root instanceof FrameLayout)||!(bar instanceof View)||!BAR.equals(bar.getClass().getName())){reportHistory("Native controller views unavailable");return;}
            Binding existing=historyBinding(a);
            if(existing!=null&&!existing.disposed&&existing.anchor.get()==root&&existing.barRef.get()==bar)return;
            if(existing!=null)existing.dispose();
            Binding b=attach(a,(View)root,(View)bar,()->!InsightsNavigation.coveringStockCart(),true);
            if(b!=null){historyBindings.put(a,new WeakReference<>(b));reportHistory("Controller attached");}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){reportHistory("Controller attachment failed: "+e.getClass().getSimpleName());}
    }
    static void attachHistory(Activity a,View root){
        if(!HOME.equals(a.getClass().getName())||bindings.containsKey(root))return;
        // Restored marked fragments may arrive without a new controller
        // factory call. Keep the old exact-fragment route as a fallback.
        Binding existing=historyBinding(a);
        if(existing!=null&&!existing.disposed&&existing.anchor.get()!=null&&existing.anchor.get().isAttachedToWindow())return;
        if(existing!=null)existing.dispose();
        Binding b=attach(a,root,null,()->!InsightsNavigation.coveringStockCart(),true);
        if(b!=null){historyBindings.put(a,new WeakReference<>(b));reportHistory("Restored history attached");}
    }
    static Binding attachInsights(Activity a,View root,View bar,BooleanSupplier active){
        return attach(a,root,bar,active,false);
    }
    private static Binding attach(Activity a,View root,View bar,BooleanSupplier active,boolean history){
        if(!HOME.equals(a.getClass().getName())||root==null)return null;
        try{
            View content=a.findViewById(android.R.id.content);
            if(!(content instanceof FrameLayout))return null;
            Binding b=new Binding(a,root,(FrameLayout)content,bar,active,history);
            bindings.put(root,b);root.addOnAttachStateChangeListener(b);
            if(root.isAttachedToWindow())b.onViewAttachedToWindow(root);
            return b;
        }catch(RuntimeException|LinkageError e){return null;}
    }
    static void refresh(){
        for(Binding b:new ArrayList<>(bindings.values()))if(b!=null)b.update();
    }
    static void paused(Activity a){
        for(Binding b:new ArrayList<>(bindings.values()))if(b!=null&&b.activity.get()==a)b.hide();
    }
    private static String title(Object model)throws ReflectiveOperationException{
        if(model==null)return null;
        for(String method:new String[]{"B2","E2"}){
            Object state=model.getClass().getMethod(method).invoke(model);
            if(state==null)continue;
            Object text=state.getClass().getMethod("getTitle").invoke(state);
            if(text==null)continue;
            Object name=text.getClass().getMethod("i3").invoke(text);
            if(name instanceof String&&!((String)name).trim().isEmpty())return ((String)name).trim();
        }
        return null;
    }
    private static boolean stockOrderSelected(View bar){
        if(!(bar instanceof ViewGroup)||!BAR.equals(bar.getClass().getName())||((ViewGroup)bar).getChildCount()<2)return false;
        // Native bar owns the current selection. Child model.l() is a
        // configuration flag and can remain unchanged after navigation.
        try{
            Object current=bar.getClass().getMethod("getCurrentSelectedTab").invoke(bar);
            String name=title(current);
            if(name!=null)return "Order Again".equalsIgnoreCase(name);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        View tab=((ViewGroup)bar).getChildAt(1);
        try{
            Object model=field(tab,"c");
            if(!"Order Again".equalsIgnoreCase(title(model)))return false;
            Object selected=model.getClass().getMethod("B2").invoke(model);
            Object visual=field(tab,"f");
            return tab.isSelected()||(selected!=null&&selected.equals(visual));
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){return false;}
    }
    private static boolean visible(View v){
        if(v==null||!v.isAttachedToWindow()||!v.isShown()||v.getWindowVisibility()!=View.VISIBLE||v.getWidth()<=0||v.getHeight()<=0)return false;
        android.graphics.Rect r=new android.graphics.Rect();
        if(!v.getGlobalVisibleRect(r))return false;
        for(View x=v;x!=null;x=x.getParent() instanceof View?(View)x.getParent():null)if(x.getAlpha()<.03f)return false;
        return true;
    }
    static final class Binding implements View.OnAttachStateChangeListener,ViewTreeObserver.OnPreDrawListener{
        final WeakReference<Activity> activity;
        final WeakReference<View> anchor,barRef;
        final WeakReference<FrameLayout> host;
        final BooleanSupplier active;
        final boolean history;
        ViewTreeObserver tree;
        GlowFrame frame;
        boolean disposed,wasActive;
        Binding(Activity a,View root,FrameLayout content,View bar,BooleanSupplier active,boolean history){
            activity=new WeakReference<>(a);anchor=new WeakReference<>(root);host=new WeakReference<>(content);
            barRef=new WeakReference<>(bar);this.active=active;this.history=history;
        }
        @Override public void onViewAttachedToWindow(View v){
            if(disposed)return;
            if(tree==null||!tree.isAlive()){tree=v.getViewTreeObserver();tree.addOnPreDrawListener(this);}
            v.post(this::update);
        }
        @Override public void onViewDetachedFromWindow(View v){
            if(tree!=null&&tree.isAlive())tree.removeOnPreDrawListener(this);tree=null;
            wasActive=false;hide();
        }
        void dispose(){
            if(disposed)return;disposed=true;
            Activity a=activity.get();if(history&&a!=null&&historyBinding(a)==this)historyBindings.remove(a);
            View root=anchor.get();if(root!=null){root.removeOnAttachStateChangeListener(this);bindings.remove(root);}
            if(tree!=null&&tree.isAlive())tree.removeOnPreDrawListener(this);tree=null;hide();
        }
        void hide(){
            GlowFrame old=frame;frame=null;wasActive=false;
            if(old!=null){
                old.clearImages();
                if(old.getParent() instanceof ViewGroup)((ViewGroup)old.getParent()).removeView(old);
            }
        }
        @Override public boolean onPreDraw(){update();return true;}
        void update(){
            if(disposed)return;
            Activity a=activity.get();View root=anchor.get();FrameLayout content=host.get();
            if(a==null||root==null||content==null||a.isDestroyed()||a.isFinishing()){dispose();return;}
            View bar=barRef.get();if(bar==null)bar=content.findViewById(BAR_ID);
            try{
                boolean allowed=LiveCartValue.glowEnabled()&&a.hasWindowFocus()&&active.getAsBoolean()&&visible(root)&&visible(bar)&&BAR.equals(bar.getClass().getName());
                if(allowed&&history){
                    allowed=stockOrderSelected(bar);
                    // Never add a second pill if a native history variant gains one.
                    View stock=root.findViewById(PILL_ID);if(visible(stock))allowed=false;
                }
                if(!allowed){if(history)reportHistory("Waiting for visible selected history tab");hide();return;}
                if(!wasActive){wasActive=true;LiveCartValue.changed();}
                String label=LiveCartValue.localLabel();
                if(label==null){if(history)reportHistory("Waiting for nonempty valid cart");if(frame!=null){hide();wasActive=true;}return;}
                int[] hp=new int[2],bp=new int[2];content.getLocationInWindow(hp);bar.getLocationInWindow(bp);
                int bottom=content.getHeight()-(bp[1]-hp[1]);
                if(bottom<0||bottom>=content.getHeight()-SettingsStyle.dp(a,90)){if(history)reportHistory("Bottom bar geometry unavailable");hide();return;}
                if(frame==null){
                    frame=new GlowFrame(a,()->{
                        if(disposed||!active.getAsBoolean()||LiveCartValue.localLabel()==null||!a.hasWindowFocus())return;
                        openCart(a);
                    });
                    FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
                    lp.bottomMargin=bottom;
                    float z=0;for(int k=0;k<content.getChildCount();k++)z=Math.max(z,content.getChildAt(k).getZ());
                    frame.setElevation(z+1f);
                    content.addView(frame,lp);
                }else{
                    FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)frame.getLayoutParams();
                    if(lp.bottomMargin!=bottom){lp.bottomMargin=bottom;frame.setLayoutParams(lp);}
                }
                frame.bind(label,LiveCartValue.localImages());
                if(history)reportHistory("Cart pill mounted");
            }catch(RuntimeException|LinkageError e){if(history)reportHistory("Render failed: "+e.getClass().getSimpleName());hide();}
        }
    }
    private static void openCart(Activity a){
        try{
            // The original APK quickdelivery/common/deeplink/g.b matches
            // authority "cart" and selects CartDataModel or CartCwModel.
            // Use the same native dispatcher as other Blinkit deeplinks.
            Class<?> action=Class.forName(ACTION);
            Class<?> transition=Class.forName("com.blinkit.commons.core.models.ScreenTransitionData");
            Object data=action.getConstructor(String.class,transition,List.class).newInstance("grofers://cart",null,Collections.emptyList());
            Class.forName("com.blinkit.quickdelivery.base.action.h").getMethod("e",Context.class,action).invoke(null,a,data);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){
            Toast.makeText(a,"Unable to open cart",Toast.LENGTH_SHORT).show();
        }
    }
    /** A transparent, bounded parent supplies room for the external bloom.
     * Only the green capsule is clickable, not its glow margin. */
    private static final class GlowFrame extends FrameLayout {
        final Activity activity;final LinearLayout pill;final FrameLayout pictures;
        final TextView subtitle;
        final int pad;
        final List<ImageView> images=new ArrayList<>();
        List<String> shown=Collections.emptyList();
        String lastLabel;
        GlowFrame(Activity a,Runnable click){
            super(a);activity=a;pad=SettingsStyle.dp(a,18);
            setWillNotDraw(false);setPadding(pad,pad,pad,pad);setClickable(false);
            pill=new LinearLayout(a);pill.setOrientation(LinearLayout.HORIZONTAL);pill.setGravity(Gravity.CENTER_VERTICAL);
            pill.setPadding(dp(7),0,dp(8),0);
            boolean night=SettingsStyle.dark(a);
            int ink=night?Color.WHITE:0xff15221d;
            pill.setBackground(new RippleDrawable(ColorStateList.valueOf(night?0x24ffffff:0x18000000),SettingsStyle.rounded(a,night?0xff09100e:0xfffafffc,28),null));
            pill.setClickable(true);pill.setFocusable(true);pill.setOnClickListener(v->click.run());
            pictures=new FrameLayout(a);pill.addView(pictures,new LinearLayout.LayoutParams(dp(36),dp(36)));
            LinearLayout labels=new LinearLayout(a);labels.setOrientation(LinearLayout.VERTICAL);labels.setGravity(Gravity.CENTER_VERTICAL);
            TextView title=SettingsStyle.text(a,"View cart",14,ink,true);
            title.setIncludeFontPadding(false);title.setSingleLine(true);
            subtitle=SettingsStyle.text(a,"",12,night?0xffc6d1cc:0xff45594f,false);
            subtitle.setIncludeFontPadding(false);subtitle.setSingleLine(true);
            subtitle.setMaxWidth(dp(160));subtitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
            labels.addView(title);labels.addView(subtitle);
            LinearLayout.LayoutParams words=new LinearLayout.LayoutParams(-2,-2);words.leftMargin=dp(8);words.rightMargin=dp(8);pill.addView(labels,words);
            View arrow=new View(a){
                final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override protected void onDraw(Canvas c){
                    float x=getWidth()/2f,y=getHeight()/2f,r=dp(5);
                    p.setColor(ink);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(dp(1.5f));
                    Path path=new Path();path.moveTo(x-r/2,y-r);path.lineTo(x+r/2,y);path.lineTo(x-r/2,y+r);c.drawPath(path,p);
                }
            };
            arrow.setBackground(SettingsStyle.rounded(a,night?0xff14231e:0xffe5f5ec,22));
            pill.addView(arrow,new LinearLayout.LayoutParams(dp(36),dp(36)));
            addView(pill,new FrameLayout.LayoutParams(-2,dp(52),Gravity.CENTER));
        }
        int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
        void bind(String label,List<String> urls){
            if(!label.equals(lastLabel)){lastLabel=label;subtitle.setText(label);pill.setContentDescription("View cart, "+label);invalidate();}
            if(shown.equals(urls)&&pictures.getChildCount()>0)return;
            clearImages();shown=new ArrayList<>(urls);
            int count=Math.min(3,urls.size()),width=36+Math.max(0,count-1)*17;
            ViewGroup.LayoutParams p=pictures.getLayoutParams();if(p.width!=dp(width)){p.width=dp(width);pictures.setLayoutParams(p);}
            if(count==0){
                DashboardGlyph bag=new DashboardGlyph(activity,8,SettingsStyle.dark(activity)?Color.WHITE:0xff15221d);
                pictures.addView(bag,new FrameLayout.LayoutParams(dp(36),dp(36)));return;
            }
            for(int k=0;k<count;k++){
                ImageView image=new ImageView(activity);image.setBackground(SettingsStyle.rounded(activity,Color.WHITE,18));
                image.setClipToOutline(true);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
                image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                FrameLayout.LayoutParams ip=new FrameLayout.LayoutParams(dp(36),dp(36));ip.leftMargin=dp(k*17);
                pictures.addView(image,ip);images.add(image);
                try{
                    // Verified native Glide manager: c.d(Context), q.o(String), m.I(ImageView).
                    Object manager=Class.forName("com.bumptech.glide.c").getMethod("d",Context.class).invoke(null,activity);
                    Object request=manager.getClass().getMethod("o",String.class).invoke(manager,urls.get(k));
                    request.getClass().getMethod("I",ImageView.class).invoke(request,image);
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            }
        }
        void clearImages(){
            for(ImageView image:images)try{
                Object manager=Class.forName("com.bumptech.glide.c").getMethod("d",Context.class).invoke(null,activity);
                manager.getClass().getMethod("k",View.class).invoke(manager,image);
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            images.clear();pictures.removeAllViews();shown=Collections.emptyList();
        }
        @Override protected void dispatchDraw(Canvas c){
            super.dispatchDraw(c);
            if(!isAttachedToWindow()||!isShown()||!activity.hasWindowFocus()||!LiveCartValue.glowEnabled())return;
            int save=c.save();
            try{c.translate(pill.getLeft(),pill.getTop());CartPillGlow.drawLocal(c,pill);}
            finally{c.restoreToCount(save);}
            if(CartPillGlow.localMotion(activity))postInvalidateDelayed(24);
        }
    }
}
