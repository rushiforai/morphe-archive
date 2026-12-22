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

/** Visual replacement on the exact cart pill. Native gestures and semantics remain attached. */
public final class CartPillGlow {
    private static final String PREFIX="com.blinkit.commons.ui.ui.snippets.cartStrip.";
    private static final WeakHashMap<View,Legacy> legacy=new WeakHashMap<>();
    private static final long PULSE_MS=1800;
    private static final float HALO_DP=48f;
    private static final long seed=new Random().nextLong();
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
    private static WeakReference<android.content.Context> appContext=new WeakReference<>(null);
    private static final int[] LIGHT_HALO={0xff00c696,0xff00b531,0xfff0a700};
    private static final int[] DARK_HALO={0xff19ffcf,0xff3eff43,0xffffdd26};
    static void install(android.content.Context c){appContext=new WeakReference<>(c.getApplicationContext());}
    private static boolean dark(){android.content.Context c=appContext.get();return c==null||SettingsStyle.dark(c);}
    // Original cart_strip_v3.xml and cart_strip_3d.xml share this exact inner container.
    private static final int NATIVE_PILL_ID=0x7f0b05aa;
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
    private static float pulse(long now){return animating(now)?Math.min(1f,(float)(1.5*(1-Math.exp(-.015*(now-changedAt)))*Math.exp(-.0013*(now-changedAt)))):0f;}
    private static boolean dimensions(float w,float h,float d){
        return d>0&&Float.isFinite(w)&&Float.isFinite(h)&&h>=24*d&&h<=104*d&&w>=h*1.65f;
    }
    // Main-thread renderer shared by Compose, native strips and local tab pills.
    // Shader coordinates use the measured pill, never a fixed screenshot size.
    // A bounded, reusable alpha texture in normalized pill coordinates.
    private static final int W=384,H=160,N=512;
    private static final Paint rim=new Paint(Paint.FILTER_BITMAP_FLAG|Paint.DITHER_FLAG);
    private static final RectF dest=new RectF();
    private static final int[] pixels=new int[W*H],phase=new int[W*H],rgb=new int[2*N];
    private static final float[] distance=new float[W*H],power=new float[2*N],spread=new float[2*N],fall=new float[1025];
    private static Bitmap texture;
    private static float lastRatio;
    private static final float[] hues=new float[8],levels=new float[8],widths=new float[8];
    private static float blend(float[] values,int index){
        float u=index*(8f/N);
        int a=(int)u;
        u-=a;
        u=u*u*(3-2*u);
        return values[a]+(values[(a+1)&7]-values[a])*u;
    }
    private static void geometry(float ratio){
        if(texture==null){
            texture=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);
            for(int i=0;i<fall.length;i++){
                double z=i/320.;
                fall[i]=(float)(.75*Math.exp(-z*z)+.25*Math.exp(-4.8*z*z));
            }
        }
        if(lastRatio==ratio)return;
        lastRatio=ratio;
        for(int j=0,k=0;j<H;j++)for(int i=0;i<W;i++,k++){
            double x=((i+.5)/W-.5)*(ratio+1.5),y=((j+.5)/H-.5)*2.5;
            distance[k]=(float)(Math.hypot(Math.max(0,Math.abs(x)-(ratio-1)*.5),y)-.5);
            // Arc length along the nearest straight or curved section.
            double half=(ratio-1)*.5;
            double along=x>half?2*half+.5*(Math.PI*.5+Math.atan2(y,x-half)):
                x< -half?4*half+Math.PI*.5+.5*(Math.PI*.5+Math.atan2(-y,-x-half)):
                y<0?x+half:3*half+Math.PI*.5-x;
            phase[k]=(int)Math.round(along*N/(4*half+Math.PI))&(N-1);
        }
    }
    // Color.rgb includes opaque alpha. Replace it with the glow's falloff.
    private static int glowPixel(int color,int alpha){
        return (alpha<<24)|(color&0x00ffffff);
    }
    private static int tone(int[] palette,float value){
        float t=Math.max(0,Math.min(2,value*2));
        int i=t<1?0:1;
        t-=i;t=t*t*(3-2*t);
        int a=palette[i],b=palette[i+1];
        return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),
            (int)(Color.green(a)*(1-t)+Color.green(b)*t),(int)(Color.blue(a)*(1-t)+Color.blue(b)*t));
    }
    private static float sample(long key){
        long x=(key^seed)*0x9e3779b97f4a7c15L;
        x=(x^(x>>>30))*0xbf58476d1ce4e5b9L;
        x=(x^(x>>>27))*0x94d049bb133111ebL;
        return ((x^(x>>>31))>>>40)/16777216f;
    }
    private static float drift(long time,int channel,int period){
        long key=time/period+channel*1000000007L;
        float u=(time%period)/(float)period;
        u=u*u*(3-2*u);
        return sample(key)*(1-u)+sample(key+1)*u;
    }
    private static final Paint facePaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Typeface bold=Typeface.create("sans-serif-medium",Typeface.BOLD);
    private static final Path thumbClip=new Path();
    private static final android.widget.ImageView[] thumbs=new android.widget.ImageView[4];
    private static List<String> boundImages=Collections.emptyList();
    private static String previousLabel="";
    private static long lastValidAt;
    private static void bindPictures(List<String> images){
        if(boundImages.equals(images))return;
        List<String> prior=boundImages;
        android.widget.ImageView[] cached=thumbs.clone();
        boundImages=images;
        android.content.Context context=appContext.get();
        Arrays.fill(thumbs,null);
        if(context==null||images.isEmpty())return;
        try{
            Object manager=Class.forName("com.bumptech.glide.c").getMethod("d",android.content.Context.class).invoke(null,context);
            for(int i=0;i<Math.min(4,images.size());i++){
                int index=prior.indexOf(images.get(i));
                if(index>=0&&index<cached.length&&cached[index]!=null&&cached[index].getDrawable()!=null){
                    thumbs[i]=cached[index];continue;
                }
                android.widget.ImageView image=new android.widget.ImageView(context);
                image.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
                image.layout(0,0,112,112);
                Object request=manager.getClass().getMethod("o",String.class).invoke(manager,images.get(i));
                request.getClass().getMethod("I",android.widget.ImageView.class).invoke(request,image);
                thumbs[i]=image;
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    private static final android.widget.ImageView[] oldThumbs=new android.widget.ImageView[4];
    private static long lastQuantity,removedAt;
    private static String outgoingLabel="";
    private static float pictures(Canvas c,float w,float h,android.widget.ImageView[] group){
            int n=0;
            for(android.widget.ImageView t:group)if(t!=null&&t.getDrawable()!=null)n++;
            int cols=n==4?2:n,rows=n==4?2:1;
            float left=h*(rows==2?.27f:.17f),gap=.035f*h;
            float side=Math.min(h*(n==4?.34f:n==3?.39f:n==2?.48f:.62f),w*.31f/Math.max(1,cols)-gap);
            float offset=side+gap;
            int slot=0;
            for(android.widget.ImageView img:group){
                if(img==null||img.getDrawable()==null)continue;
                int i=slot++;
                int layer=c.save();
                try{
                    c.translate(left+(i%cols)*offset,(h-side-(rows-1)*offset)/2+(i/cols)*offset);
                    thumbClip.rewind();thumbClip.addRoundRect(0,0,side,side,side*.22f,side*.22f,Path.Direction.CW);
                    c.clipPath(thumbClip);c.drawColor(Color.WHITE);c.scale(side/112f,side/112f);img.draw(c);
                }finally{c.restoreToCount(layer);}
            }
            return n>0?left+side+(cols-1)*offset+.13f*h:.29f*h;
    }
    private static void face(Canvas c,float w,float h,float opacity,boolean night){
        String label=LiveCartValue.localLabel();
        long now=SystemClock.uptimeMillis();
        if(label!=null){
            long quantity=LiveCartValue.localQuantity();
            if(quantity!=lastQuantity){
                if(quantity>0&&quantity<lastQuantity&&now-lastValidAt<750&&flowEnabled()){
                    removedAt=now;
                    outgoingLabel=previousLabel;
                    System.arraycopy(thumbs,0,oldThumbs,0,thumbs.length);
                }else{removedAt=0;Arrays.fill(oldThumbs,null);}
                lastQuantity=quantity;
            }
            previousLabel=label;
            lastValidAt=now;
            if(!boundImages.equals(LiveCartValue.localImages())) bindPictures(LiveCartValue.localImages());
        }else if(now-lastValidAt>750){
            previousLabel="";lastQuantity=0;
            bindPictures(Collections.emptyList());
        }
        Paint ink=facePaint;
        int save=c.save();
        try{
            if(opacity<.999f)c.saveLayerAlpha(0,0,w,h,Math.round(255*opacity));
            float r=h/2;
            ink.setStyle(Paint.Style.FILL);ink.setColor(night?0xff08110c:0xff008700);
            c.drawRoundRect(0,0,w,h,r,r,ink);
            float progress=removedAt==0?1f:Math.min(1f,(now-removedAt)/340f);
            if(!flowEnabled())progress=1f;
            progress=progress*progress*(3-2*progress);
            float start;
            if(progress<1f){
                int outgoing=c.saveLayerAlpha(0,0,w,h,Math.round(255*(1-progress)));
                float from;
                try{
                    c.translate(0,-.14f*h*progress);
                    from=pictures(c,w,h,oldThumbs);
                }finally{c.restoreToCount(outgoing);}
                int incoming=c.saveLayerAlpha(0,0,w,h,Math.round(255*progress));
                float to;
                try{
                    c.translate(0,.14f*h*(1-progress));
                    to=pictures(c,w,h,thumbs);
                }finally{c.restoreToCount(incoming);}
                start=from+(to-from)*progress;
            }else{
                if(removedAt!=0){removedAt=0;Arrays.fill(oldThumbs,null);}
                start=pictures(c,w,h,thumbs);
            }
            float space=Math.max(1,w-start-.61f*h);
            ink.setColor(Color.WHITE);
            ink.setTypeface(bold);
            ink.setTextSize(.30f*h);
            ink.setTextSize(ink.getTextSize()*Math.min(1f,space/ink.measureText("View cart")));
            c.drawText("View cart",start,previousLabel.isEmpty()?r-(ink.ascent()+ink.descent())*.5f:.465f*h,ink);
            ink.setTypeface(Typeface.DEFAULT);
            ink.setTextSize(.215f*h);
            ink.setTextSize(ink.getTextSize()*Math.min(1f,space/Math.max(1,ink.measureText(previousLabel))));
            if(progress<1f){
                int clip=c.save();
                try{
                    c.clipRect(start,.505f*h,start+space,.87f*h);
                    ink.setAlpha(Math.round(255*(1-progress)));
                    c.drawText(outgoingLabel,start,(.755f-.24f*progress)*h,ink);
                    ink.setAlpha(Math.round(255*progress));
                    c.drawText(previousLabel,start,(.755f+.24f*(1-progress))*h,ink);
                }finally{ink.setAlpha(255);c.restoreToCount(clip);}
            }else c.drawText(previousLabel,start,.755f*h,ink);
            float arrow=w-.36f*h;
            ink.setStrokeWidth(h*.024f);ink.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(arrow,r-.052f*h,arrow+.045f*h,r,ink);
            c.drawLine(arrow,r+.052f*h,arrow+.045f*h,r,ink);
        }finally{c.restoreToCount(save);}
    }
    private static void outer(Canvas c,float w,float h,float d,float pulse,float opacity,boolean dark){
        if(!dimensions(w,h,d)||opacity<=0)return;
        face(c,w,h,opacity,dark);
        border(c,w,h,d,pulse,opacity,dark);
    }
    private static void border(Canvas c,float w,float h,float d,float pulse,float opacity,boolean dark){
        if(w<=0||h<=0)return;
        float ratio=Math.max(1,w/h);
        geometry(ratio);
        long time=flowEnabled()?SystemClock.uptimeMillis():0L;
        int[] palette=dark?DARK_HALO:LIGHT_HALO;
        // Each region evolves locally. No common rotation or synchronized reset.
        for(int j=0;j<8;j++){
            float hue=.76f*drift(time,j,2057+167*j)+.24f*drift(time,32+j,4171-163*j);
            hues[j]=Math.max(0,Math.min(1,.5f+1.55f*(hue-.5f)));
            levels[j]=drift(time,8+j,1433+157*j);
            widths[j]=drift(time,16+j,2707-113*j);
        }
        for(int i=0;i<N;i++){
            float level=blend(levels,i),width=blend(widths,i);
            rgb[i]=rgb[i+N]=tone(palette,blend(hues,i));
            spread[i]=320*64/(12+12*width+5*pulse);
            spread[N+i]=320*64/(6+2.5f*level);
            // Identical colour and opacity at distance zero on both sides.
            power[i]=power[N+i]=255*Math.min(.97f,(.56f+.38f*level+.14f*pulse)*(dark?1:.90f));
        }
        for(int k=0;k<pixels.length;k++){
            float x=distance[k];
            int i=phase[k]+(x<0?N:0);
            int f=Math.min(1024,(int)(Math.abs(x)*spread[i]));
            float fade=power[i]*fall[f];
            if(x>.5f){
                float u=Math.min(1,(x-.5f)*4.5f);
                fade*=1-u*u*(3-2*u);
            }
            pixels[k]=glowPixel(rgb[i],(int)fade);
        }
        texture.setPixels(pixels,0,W,0,0,W,H);
        float pad=.75f*h;
        dest.set(-pad,-pad,w+pad,h+pad);
        rim.setAlpha(Math.round(255*opacity));
        c.drawBitmap(texture,null,dest,rim);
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
                    boolean painted=false;
                    try{
                        if(!LiveCartValue.glowEnabled()||InsightsNavigation.coveringStockCart())return unit;
                        stateGet.invoke(frameState);
                        long packed=((Number)scopeSize.invoke(draw)).longValue();
                        float w=Float.intBitsToFloat((int)(packed>>>32)),h=Float.intBitsToFloat((int)packed);
                        float d=((Number)density.invoke(draw)).floatValue();
                        if(!(w>0&&h>0&&d>0)||h>104*d)return unit;
                        
                        Canvas c=(Canvas)nativeCanvas.invoke(null,canvasGetter.invoke(drawContext.invoke(draw)));
                        long now=SystemClock.uptimeMillis();lastComposeDraw=now;LiveCartValue.composePillDrawn();
                        if(dimensions(w,h,d))outer(c,w,h,d,pulse(now),1f,dark());
                        else {
                            float fullH=Math.max(h,42*d),fullW=Math.max(w,fullH*3.3f);
                            int save=c.save();
                            try{
                                c.scale(w/fullW,h/fullH);
                                outer(c,fullW,fullH,d,pulse(now),1f,dark());
                            }finally{c.restoreToCount(save);}
                        }
                        painted=true;
                        composeReport("External halo drawn");
                        if(flowEnabled())requestFrame();
                    }catch(ReflectiveOperationException|RuntimeException|LinkageError e){composeReport("Outer draw failed: "+e.getClass().getSimpleName());}finally{if(!painted)drawContent.invoke(draw);}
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
            if(now-lastComposeDraw>1000||!flowEnabled())return;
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
            if(v==null||!LiveCartValue.glowEnabled()||InsightsNavigation.coveringStockCart()||!v.isAttachedToWindow()||!v.isShown()||v.getWindowVisibility()!=View.VISIBLE||!v.getGlobalVisibleRect(visibleRect))return false;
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
        final Drawable skin=new Drawable(){
            @Override public void draw(Canvas c){
                View v=pill.get();
                if(v!=null&&LiveCartValue.glowEnabled()&&v.getHeight()>0&&v.getWidth()>0)
                    face(c,v.getWidth(),v.getHeight(),1f,SettingsStyle.dark(v.getContext()));
            }
            @Override public void setAlpha(int a){}
            @Override public void setColorFilter(ColorFilter f){}
            @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
        };
        boolean mounted;
        void update(){
            View v=pill.get();if(v==null){removeBloom();return;}
            try{
                boolean show=visible();
                boolean want=LiveCartValue.glowEnabled()&&v.isAttachedToWindow();
                if(want!=mounted){
                    if(want)v.getOverlay().add(skin);else v.getOverlay().remove(skin);
                    mounted=want;
                }
                if(mounted)skin.setBounds(0,0,v.getWidth(),v.getHeight());
                if(!show){if(haloHost.get()!=null){removeBloom();legacyReport("Pill hidden");}}
                else updateBloom(v);
            }catch(RuntimeException ignored){}
        }
        @Override public boolean onPreDraw(){update();return true;}
        @Override public void onViewAttachedToWindow(View v){attach(v);update();}
        @Override public void onViewDetachedFromWindow(View v){
            if(tree!=null&&tree.isAlive())tree.removeOnPreDrawListener(this);
            tree=null;removeBloom();v.getOverlay().remove(skin);mounted=false;
        }
    }
    private static final class OuterHalo extends Drawable{
        final Legacy watch;
        private final Runnable tick=()->{
            if(flowEnabled()&&watchVisible()){invalidateSelf();refreshSkin();}
        };
        OuterHalo(Legacy watch){this.watch=watch;}
        private void refreshSkin(){watch.skin.invalidateSelf();}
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
            try{c.translate(x,y);border(c,v.getWidth(),v.getHeight(),d,pulse(now),alpha,SettingsStyle.dark(v.getContext()));}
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
