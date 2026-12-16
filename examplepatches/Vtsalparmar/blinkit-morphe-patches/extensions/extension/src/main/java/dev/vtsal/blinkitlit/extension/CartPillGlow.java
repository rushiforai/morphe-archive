package dev.vtsal.blinkitlit.extension;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;

/** Border-only decoration of the exact stock cart pill. Never redraw its content. */
public final class CartPillGlow {
    private static final String PREFIX="com.blinkit.commons.ui.ui.snippets.cartStrip.";
    private static final WeakHashMap<View,Legacy> legacy=new WeakHashMap<>();
    private static final long PULSE_MS=520;
    private static final float HALO_DP=18f;
    private static final long FLOW_MS=6400L;
    private static final int FLOW_FRAMES=16;
    private static final long FRAME_DELAY_MS=24L;
    private static WeakReference<android.app.Activity> foreground=new WeakReference<>(null);
    static void resumed(android.app.Activity a){
        foreground=new WeakReference<>(a);
        for(Legacy l:new ArrayList<>(legacy.values()))if(l!=null&&l.visible())l.bloom.invalidateSelf();
        if(frameState!=null)try{stateSet.invoke(frameState,SystemClock.uptimeMillis());}catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    static void paused(android.app.Activity a){
        if(foreground.get()!=a)return;
        foreground=new WeakReference<>(null);
        for(Legacy l:new ArrayList<>(legacy.values()))if(l!=null)l.bloom.stopFrames();
    }
    private static boolean flowEnabled(){return foreground.get()!=null&&LiveCartValue.glowEnabled()&&ValueAnimator.areAnimatorsEnabled();}
    private static final android.util.LruCache<String,Bitmap> BLOOMS=new android.util.LruCache<String,Bitmap>(4*1024*1024){
        @Override protected int sizeOf(String key,Bitmap value){return value.getAllocationByteCount();}
    };
    private static final Paint BLOOM_PAINT=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private static WeakReference<android.content.Context> appContext=new WeakReference<>(null);
    private static final int[] LIGHT_HALO={0xff00c68c,0xff39c959,0xffc7cf24};
    private static final int[] DARK_HALO={0xff62ffcf,0xffa0fa8b,0xffffe563};
    static void install(android.content.Context c){appContext=new WeakReference<>(c.getApplicationContext());}
    private static boolean dark(){android.content.Context c=appContext.get();return c==null||SettingsStyle.dark(c);}
    // Original cart_strip_v3.xml and cart_strip_3d.xml share this exact inner container.
    private static final int NATIVE_PILL_ID=0x7f0b05a9;
    private static String composeStage="Not bound",legacyStage="Not bound";
    static String diagnostic(){return "Compose: "+composeStage+" · Views: "+legacyStage;}
    private static void composeReport(String stage){if(!stage.equals(composeStage)){composeStage=stage;android.util.Log.i("BlinkitCartGlow","Compose: "+stage);}}
    private static void legacyReport(String stage){if(!stage.equals(legacyStage)){legacyStage=stage;android.util.Log.i("BlinkitCartGlow","Views: "+stage);}}
    private static long changedAt,lastComposeDraw;
    private static Object frameState,outerCallback,unit;
    private static Method modifierFactory,drawContent,scopeSize,density,drawContext,canvasGetter,nativeCanvas,stateGet,stateSet;
    private static boolean framePending;
    private CartPillGlow(){}
    static void valueChanged(){
        changedAt=SystemClock.uptimeMillis();
        // Wake only an existing draw observer, not a screen or window overlay.
        if(frameState!=null&&lastComposeDraw>0&&changedAt-lastComposeDraw<150)
            try{stateSet.invoke(frameState,changedAt);}catch(ReflectiveOperationException|RuntimeException ignored){}
    }
    private static boolean animating(long now){return changedAt>0&&now>=changedAt&&now-changedAt<PULSE_MS&&flowEnabled();}
    private static float pulse(long now){return animating(now)?(float)Math.sin(Math.PI*(now-changedAt)/PULSE_MS):0f;}
    private static boolean dimensions(float w,float h,float d){
        return d>0&&Float.isFinite(w)&&Float.isFinite(h)&&h>=24*d&&h<=104*d&&w>=h*1.65f;
    }
    /** Actual continuous exterior light, not stacked outlines. Generate a
     * transparent bitmap at density-independent resolution, with Gaussian
     * alpha based on signed distance from the exact capsule. Cache it and
     * use ordinary GPU bitmap drawing, independent of mask-filter support. */
    // Arc-length coordinate around the capsule, clockwise from top-left.
    // Unlike a diagonal gradient, the moving highlight travels along both
    // long edges and rounded ends at a nearly constant apparent speed.
    private static double perimeter(float x,float y,float w,float h){
        double r=h/2.0,straight=w-h,length=2*straight+2*Math.PI*r,s;
        if(x>w-r){s=straight+r*(Math.atan2(y-r,x-(w-r))+Math.PI/2);}
        else if(x<r){double a=Math.atan2(y-r,x-r);if(a<0)a+=2*Math.PI;s=2*straight+Math.PI*r+r*(a-Math.PI/2);}
        else if(y<r){s=x-r;}else{s=straight+Math.PI*r+w-r-x;}
        return s/length;
    }
    private static double wrap(double x){return x-Math.floor(x);}
    private static double wave(double x,int power){return Math.pow(.5+.5*Math.cos(2*Math.PI*x),power);}
    private static double flowWeight(double s,double phase){
        // Unequal lobes, with deliberately different width and intensity.
        return Math.min(1.0,wave(s-phase,5)+.38*wave(s-phase-.43,9));
    }
    private static Bitmap bloomBitmap(int w,int h,boolean dark,int frame){
        String key=w+"x"+h+":"+dark+":"+frame;
        Bitmap cached=BLOOMS.get(key);if(cached!=null)return cached;
        int pad=(int)HALO_DP,bw=w+2*pad,bh=h+2*pad;
        if(w<1||h<1||bw>1024||bh>256)return null;
        int[] pixels=new int[bw*bh],colors=dark?DARK_HALO:LIGHT_HALO;
        float radius=h/2f,left=radius,right=w-radius;
        double phase=frame/(double)FLOW_FRAMES;
        for(int y=0;y<bh;y++)for(int x=0;x<bw;x++){
            float px=x+.5f-pad,py=y+.5f-pad;
            double dx=px-Math.max(left,Math.min(right,px)),dy=py-radius;
            double dist=Math.hypot(dx,dy)-radius;
            // A sub-dp feather overlaps only the antialiased edge. No dark
            // gap between the stock capsule and the exterior light.
            if(dist<=-1.0||dist>=pad)continue;
            double falloff=Math.exp(-.5*dist*dist/49.0);
            double taper=Math.min(1.0,(pad-dist)/4.0);
            double s=perimeter(px,py,w,h);
            double weight=frame<0?1.0:flowWeight(s,phase);
            // Fade reaches full intensity AT the edge, not 1.6dp outside.
            // No stroke is drawn; only the Gaussian light texture.
            double edge=Math.min(1.0,dist+1.0);edge=edge*edge*(3-2*edge);
            int alpha=(int)Math.round((dark?192:163)*falloff*taper*weight*edge);
            float u=Math.max(0f,Math.min(1f,(px/w*.78f+py/h*.22f)));
            // The stable ambient texture uses the original palette. Moving
            // lobes carry a seamless mint/green/gold gradient around the rim.
            double colorPos=frame<0?u*2:wrap(s-phase+.22)*3;
            int i=Math.min(2,(int)colorPos);float q=(float)(colorPos-i);
            int a=colors[i],b=colors[(i+1)%3];
            int red=Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*q);
            int green=Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*q);
            int blue=Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*q);
            pixels[y*bw+x]=Color.argb(alpha,red,green,blue);
        }
        Bitmap bitmap=Bitmap.createBitmap(pixels,bw,bh,Bitmap.Config.ARGB_8888);
        BLOOMS.put(key,bitmap);return bitmap;
    }
    private static void outer(Canvas c,float w,float h,float d,float pulse,float opacity,boolean dark){
        if(!dimensions(w,h,d)||opacity<=0f)return;
        int bw=Math.round(w/d),bh=Math.round(h/d);
        Bitmap bitmap=bloomBitmap(bw,bh,dark,-1);
        if(bitmap==null)return;
        long now=SystemClock.uptimeMillis();
        double phase=flowEnabled()?(now%FLOW_MS)/(double)FLOW_MS:.18;
        double framePosition=phase*FLOW_FRAMES;
        int first=(int)framePosition,next=(first+1)%FLOW_FRAMES;
        float fraction=(float)(framePosition-first);
        Bitmap movingA=bloomBitmap(bw,bh,dark,first),movingB=bloomBitmap(bw,bh,dark,next);
        float breathing=(float)(.94+.06*Math.sin(2*Math.PI*phase));
        float reach=HALO_DP*d;
        int save=c.save();
        try{
            c.clipRect(-reach,-reach,w+reach,h+reach);
            Path interior=new Path();
            float feather=.65f*d;
            interior.addRoundRect(new RectF(feather,feather,w-feather,h-feather),h/2-feather,h/2-feather,Path.Direction.CW);
            c.clipOutPath(interior);
            RectF area=new RectF(-reach,-reach,w+reach,h+reach);
            // A faint steady base plus cross-faded moving light textures.
            // No per-frame bitmap allocation once the size/theme cache warms.
            float boost=opacity*(1f+.15f*pulse);
            BLOOM_PAINT.setAlpha(Math.min(255,Math.round(70*boost)));
            c.drawBitmap(bitmap,null,area,BLOOM_PAINT);
            if(movingA!=null&&movingB!=null){
                float strength=220*boost*breathing;
                BLOOM_PAINT.setAlpha(Math.min(255,Math.round(strength*(1-fraction))));
                c.drawBitmap(movingA,null,area,BLOOM_PAINT);
                BLOOM_PAINT.setAlpha(Math.min(255,Math.round(strength*fraction)));
                c.drawBitmap(movingB,null,area,BLOOM_PAINT);
            }
        }finally{c.restoreToCount(save);}
    }
    private static void prepareCompose()throws ReflectiveOperationException{
        if(outerCallback!=null)return;
        Class<?> modifier=Class.forName("androidx.compose.ui.n"),fn=Class.forName("kotlin.jvm.functions.Function1");
        Class<?> scope=Class.forName("androidx.compose.ui.node.d0");
        modifierFactory=Class.forName("androidx.compose.ui.draw.h").getMethod("f",modifier,fn);
        drawContent=scope.getMethod("a");scopeSize=scope.getMethod("h");density=scope.getMethod("getDensity");
        drawContext=scope.getMethod("s0");canvasGetter=drawContext.getReturnType().getMethod("w");
        nativeCanvas=Class.forName("androidx.compose.ui.graphics.c").getMethod("b",canvasGetter.getReturnType());
        // Obfuscated original APK uses Unit.a, not Unit.INSTANCE.
        unit=Class.forName("kotlin.Unit").getField("a").get(null);
        frameState=Class.forName("androidx.compose.runtime.g").getMethod("v",Object.class).invoke(null,0L);
        stateGet=Class.forName("androidx.compose.runtime.q2").getMethod("getValue");
        stateSet=Class.forName("androidx.compose.runtime.c1").getMethod("setValue",Object.class);
        // Separate parent draw pass outside the native shadow and graphics
        // layers. No new layout node, padding, click target or global overlay.
        outerCallback=Proxy.newProxyInstance(fn.getClassLoader(),new Class<?>[]{fn},(proxy,method,args)->{
            switch(method.getName()){
                case "invoke":
                    Object draw=args[0];
                    drawContent.invoke(draw);
                    try{
                        if(!LiveCartValue.glowEnabled()||InsightsNavigation.coveringStockCart())return unit;
                        stateGet.invoke(frameState);
                        long packed=((Number)scopeSize.invoke(draw)).longValue();
                        float w=Float.intBitsToFloat((int)(packed>>>32)),h=Float.intBitsToFloat((int)packed);
                        float d=((Number)density.invoke(draw)).floatValue();
                        if(!dimensions(w,h,d))return unit;
                        Canvas c=(Canvas)nativeCanvas.invoke(null,canvasGetter.invoke(drawContext.invoke(draw)));
                        long now=SystemClock.uptimeMillis();lastComposeDraw=now;
                        outer(c,w,h,d,pulse(now),1f,dark());
                        composeReport("External halo drawn");
                        if(flowEnabled())requestFrame();
                    }catch(ReflectiveOperationException|RuntimeException|LinkageError e){composeReport("Outer draw failed: "+e.getClass().getSimpleName());}
                    return unit;
                case "hashCode":return System.identityHashCode(proxy);
                case "equals":return args!=null&&args.length==1&&proxy==args[0];
                case "toString":return "CartPillOuterGlow";
                default:return null;
            }
        });
    }
    public static Object composeOuterModifier(Object stock){
        if(stock==null)return stock;
        try{prepareCompose();return modifierFactory.invoke(null,stock,outerCallback);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError e){composeReport("Outer modifier failed: "+e.getClass().getSimpleName());return stock;}
    }
    private static void requestFrame(){
        if(framePending||!flowEnabled())return;framePending=true;
        android.view.Choreographer.getInstance().postFrameCallbackDelayed(t->{
            framePending=false;
            long now=SystemClock.uptimeMillis();
            if(now-lastComposeDraw>90||!flowEnabled())return;
            try{stateSet.invoke(frameState,now);}catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        },FRAME_DELAY_MS);
    }
    private static Object field(Object o,String name)throws ReflectiveOperationException{
        Field f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);
    }
    static void bindLegacy(View label){
        if(label==null)return;
        try{
            View owner=label;
            for(int i=0;i<12&&owner!=null;i++){
                String name=owner.getClass().getName();
                boolean v2=name.equals(PREFIX+"cartStripV2.CartStripV2");
                boolean v3=name.equals(PREFIX+"cartStripV3.CartStripV3");
                boolean threeD=name.equals(PREFIX+"cartStrip3D.CartStrip3D");
                if(v2||v3||threeD){
                    // V3 j.d is the arrow view; 3D h.r is also the arrow.
                    // Use the verified XML container ID, not recycled binding fields.
                    Object candidate=v2?field(field(owner,"a"),"d"):owner.findViewById(NATIVE_PILL_ID);
                    if(!(candidate instanceof android.view.ViewGroup)){legacyReport("Pill container unavailable");return;}
                    View target=(View)candidate;
                    View walk=label;
                    while(walk!=null&&walk!=target)walk=walk.getParent() instanceof View?(View)walk.getParent():null;
                    if(walk!=target){legacyReport("Label outside verified pill");return;}
                    Legacy watch=legacy.get(target);
                    if(watch==null){watch=new Legacy(target,label);legacy.put(target,watch);target.addOnAttachStateChangeListener(watch);legacyReport(v2?"V2 pill bound":v3?"V3 pill bound":"3D pill bound");}
                    else watch.label=new WeakReference<>(label);
                    if(target.isAttachedToWindow())watch.attach(target);
                    watch.update();return;
                }
                owner=owner.getParent() instanceof View?(View)owner.getParent():null;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    static void refreshLegacy(){for(Legacy w:new ArrayList<>(legacy.values()))if(w!=null)w.update();}
    private static final class Legacy implements View.OnAttachStateChangeListener,ViewTreeObserver.OnPreDrawListener{
        final WeakReference<View> pill;
        WeakReference<View> label;
        ViewTreeObserver tree;
        final OuterHalo bloom;
        final Rect visibleRect=new Rect();
        final int[] pillPos=new int[2],hostPos=new int[2];
        WeakReference<View> haloHost=new WeakReference<>(null);
        Legacy(View v,View l){pill=new WeakReference<>(v);label=new WeakReference<>(l);bloom=new OuterHalo(this);}
        void attach(View v){if(tree!=null&&tree.isAlive())return;tree=v.getViewTreeObserver();tree.addOnPreDrawListener(this);}
        boolean visible(){
            View v=pill.get(),l=label.get();
            if(v==null||l==null||!LiveCartValue.glowEnabled()||InsightsNavigation.coveringStockCart()||!v.isAttachedToWindow()||!l.isShown()||!v.isShown()||v.getWindowVisibility()!=View.VISIBLE||!v.getGlobalVisibleRect(visibleRect))return false;
            if(!dimensions(v.getWidth(),v.getHeight(),v.getResources().getDisplayMetrics().density))return false;
            for(View a=v;a!=null;a=a.getParent() instanceof View?(View)a.getParent():null)if(a.getAlpha()<.03f)return false;
            try{Object text=l.getClass().getMethod("getText").invoke(l);return text instanceof CharSequence&&CartValuePolicy.count(text.toString())>0;}
            catch(ReflectiveOperationException|RuntimeException e){return false;}
        }
        // Find the nearest local ancestor with room for the halo. Never
        // alter clipChildren, layout, or use the window/decor content root.
        View hostFor(View v){
            int pad=(int)Math.ceil(HALO_DP*v.getResources().getDisplayMetrics().density);
            v.getLocationInWindow(pillPos);
            View best=null;
            View full=null;
            Rect visible=new Rect();
            for(View a=v.getParent() instanceof View?(View)v.getParent():null;
                a!=null&&a!=v.getRootView()&&a.getId()!=android.R.id.content;
                a=a.getParent() instanceof View?(View)a.getParent():null){
                if(!a.isAttachedToWindow()||!a.isShown())break;
                a.getLocationInWindow(hostPos);
                int x=pillPos[0]-hostPos[0],y=pillPos[1]-hostPos[1];
                if(x>=0&&y>=0&&x+v.getWidth()<=a.getWidth()&&y+v.getHeight()<=a.getHeight()){
                    best=a;
                    if(a.getGlobalVisibleRect(visible)&&x>=pad&&y>=pad&&x+v.getWidth()+pad<=a.getWidth()&&y+v.getHeight()+pad<=a.getHeight()){
                        // Verify available on-screen area too; an ancestor may
                        // have a large measured box but be clipped by its parent.
                        int[] screen=new int[2];v.getLocationOnScreen(screen);
                        if(visible.left<=screen[0]-pad&&visible.top<=screen[1]-pad&&visible.right>=screen[0]+v.getWidth()+pad&&visible.bottom>=screen[1]+v.getHeight()+pad)full=a;
                    }
                }
                // Do not traverse into unrelated windows or global overlays.
                if(a.getParent()==v.getRootView())break;
            }
            return full!=null?full:best;
        }
        void removeBloom(){
            bloom.stopFrames();
            View h=haloHost.get();if(h!=null)h.getOverlay().remove(bloom);
            haloHost=new WeakReference<>(null);
        }
        void updateBloom(View v){
            View h=hostFor(v),previous=haloHost.get();
            if(h!=previous){
                removeBloom();
                if(h!=null){h.getOverlay().add(bloom);haloHost=new WeakReference<>(h);}
            }
            if(h==null)return;
            v.getLocationInWindow(pillPos);h.getLocationInWindow(hostPos);
            int pad=(int)Math.ceil(HALO_DP*v.getResources().getDisplayMetrics().density);
            int x=pillPos[0]-hostPos[0],y=pillPos[1]-hostPos[1];
            Rect b=bloom.getBounds();
            if(b.left!=x-pad||b.top!=y-pad||b.right!=x+v.getWidth()+pad||b.bottom!=y+v.getHeight()+pad)
                bloom.setBounds(x-pad,y-pad,x+v.getWidth()+pad,y+v.getHeight()+pad);
            if(animating(SystemClock.uptimeMillis()))bloom.invalidateSelf();
        }
        void update(){
            View v=pill.get();if(v==null){removeBloom();return;}
            try{
                boolean show=visible();
                if(!show){if(haloHost.get()!=null){removeBloom();legacyReport("Pill hidden");}}
                else updateBloom(v);
            }catch(RuntimeException ignored){}
        }
        @Override public boolean onPreDraw(){update();return true;}
        @Override public void onViewAttachedToWindow(View v){attach(v);update();}
        @Override public void onViewDetachedFromWindow(View v){
            if(tree!=null&&tree.isAlive())tree.removeOnPreDrawListener(this);
            tree=null;removeBloom();
        }
    }
    private static final class OuterHalo extends Drawable{
        final Legacy watch;
        private final Runnable tick=()->{
            if(flowEnabled()&&watchVisible())invalidateSelf();
        };
        OuterHalo(Legacy watch){this.watch=watch;}
        private boolean watchVisible(){View h=watch.haloHost.get();return h!=null&&h.isAttachedToWindow()&&watch.visible();}
        void stopFrames(){unscheduleSelf(tick);}
        @Override public void draw(Canvas c){
            View v=watch.pill.get(),h=watch.haloHost.get();
            if(v==null||h==null||!h.isAttachedToWindow()||!watch.visible())return;
            // Revalidate ancestry and propagate alpha from any intervening
            // native animation. No glow can survive a detached/hidden pill.
            float alpha=1f;View a=v;
            while(a!=null&&a!=h){alpha*=a.getAlpha();a=a.getParent() instanceof View?(View)a.getParent():null;}
            if(a!=h||alpha<.03f)return;
            v.getLocationInWindow(watch.pillPos);h.getLocationInWindow(watch.hostPos);
            int x=watch.pillPos[0]-watch.hostPos[0],y=watch.pillPos[1]-watch.hostPos[1];
            float d=v.getResources().getDisplayMetrics().density;
            long now=SystemClock.uptimeMillis();
            int save=c.save();
            try{c.translate(x,y);outer(c,v.getWidth(),v.getHeight(),d,pulse(now),alpha,SettingsStyle.dark(v.getContext()));}
            finally{c.restoreToCount(save);}
            legacyReport("Outer halo drawn");
            stopFrames();
            if(flowEnabled()&&watchVisible())scheduleSelf(tick,now+FRAME_DELAY_MS);
        }
        @Override public void setAlpha(int a){}
        @Override public void setColorFilter(ColorFilter f){}
        @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
    // The two local tab instances share exactly the same exterior renderer.
    static void drawLocal(Canvas c,View pill){
        if(pill==null||!pill.isShown()||!LiveCartValue.glowEnabled())return;
        outer(c,pill.getWidth(),pill.getHeight(),pill.getResources().getDisplayMetrics().density,
            pulse(SystemClock.uptimeMillis()),1f,SettingsStyle.dark(pill.getContext()));
    }
    static boolean localMotion(android.app.Activity a){return foreground.get()==a&&flowEnabled();}
}
