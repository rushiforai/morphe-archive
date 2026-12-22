package dev.vtsal.blinkitlit.extension;

import android.app.Activity;
import android.app.Application;
import android.os.Handler;
import android.os.SystemClock;
import android.os.Looper;
import android.view.View;
import android.view.ViewTreeObserver;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/** Read-only cart subtotal and exact native cart-label hooks. No new requests or checkout writes. */
public final class LiveCartValue {
    private static final String CART = "com.blinkit.quickdelivery.base.cart.f";
    private static final String ITEM = "com.blinkit.commons.core.cart.models.CartItemData";
    private static final String DB = "com.blinkit.quickdelivery.service.database.cart.a0";
    private static final String COMPOSE_TEXT = "com.blinkit.blink.elements.compose.elements.text.models.e";
    private static final WeakHashMap<View,LabelWatch> LABELS=new WeakHashMap<>();
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static final Runnable REFRESH=LiveCartValue::refresh;
    private static final java.util.concurrent.atomic.AtomicBoolean QUEUED=new java.util.concurrent.atomic.AtomicBoolean();
    private static final Runnable REQUEST=()->{QUEUED.set(false);schedule();};
    private static long lastBurst, lastComposeRead, lastMissing;
    private static int lastComposeCount=-1;
    private static boolean installed;
    // Only exact cart strip bind sites register views. Track stock resets and
    // visibility changes, including a same-activity checkout return. No global
    // text hook, no polling of the whole view hierarchy, no saved money value.
    private static final class LabelWatch implements View.OnAttachStateChangeListener,ViewTreeObserver.OnPreDrawListener {
        final WeakReference<View> view;
        final Method getter,setter;
        private ViewTreeObserver tree;
        private String seen;
        private boolean visible;
        LabelWatch(View v) throws ReflectiveOperationException {
            view=new WeakReference<>(v);
            getter=v.getClass().getMethod("getText");
            setter=v.getClass().getMethod("setText",CharSequence.class);
        }
        String text(View v) throws ReflectiveOperationException {
            Object o=getter.invoke(v);return o instanceof CharSequence?o.toString():null;
        }
        void attach(View v){
            if(tree!=null&&tree.isAlive())return;
            tree=v.getViewTreeObserver();tree.addOnPreDrawListener(this);
            visible=false;seen=null;
        }
        void detach(){
            if(tree!=null&&tree.isAlive())tree.removeOnPreDrawListener(this);
            tree=null;visible=false;seen=null;
        }
        @Override public void onViewAttachedToWindow(View v){attach(v);if(enabled())changed();}
        @Override public void onViewDetachedFromWindow(View v){detach();}
        @Override public boolean onPreDraw(){
            View v=view.get();
            if(v==null){detach();return true;}
            if(!enabled()){visible=false;return true;}
            try{
                boolean showing=v.isShown()&&v.getWindowVisibility()==View.VISIBLE;
                if(!showing){visible=false;return true;}
                String current=text(v);
                boolean rebound=!visible||!java.util.Objects.equals(current,seen);
                visible=true;seen=current;
                int count=CartValuePolicy.count(current);
                if(count>0){if(rebound)changed();else retryMissing(count);}
            }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            return true;
        }
        void apply(View v,Snapshot snapshot) throws ReflectiveOperationException {
            String old=text(v);
            if(old==null)return;
            String next=CartValuePolicy.label(old,snapshot.forCount(CartValuePolicy.count(old)));
            if(!old.equals(next))setter.invoke(v,next);
            seen=next;
        }
    }
    private static volatile String diagnostic="Waiting for cart";
    private static Object liveData, observer, composeState;
    private static Method getState, setState;
    private static Snapshot latest=Snapshot.EMPTY;
    private static Reader reader;
    private LiveCartValue(){}
    public static void install(Application app){
        RuntimePreferences.install(app);
        CartPillGlow.install(app);
        if(installed)return;
        installed=true;
        app.registerActivityLifecycleCallbacks(new ResumeCallback(){
            @Override public void onActivityResumed(Activity a){
                CartPillGlow.resumed(a);
                if(!enabled())return;
                lastComposeRead=0;
                changed();
            }
            @Override public void onActivityPaused(Activity a){lastComposeRead=0;lastComposeCount=-1;CartPillGlow.paused(a);LocalCartStrip.paused(a);}
        });
    }
    static boolean glowEnabled(){return enabled();}
    static long localQuantity(){return latest.quantity;}
    static String localLabel(){Snapshot s=latest;return enabled()&&s.amount!=null&&s.quantity>0?CartValuePolicy.label(s.quantity+(s.quantity==1?" item":" items"),s.amount):null;}
    static List<String> localImages(){return enabled()?latest.images:java.util.Collections.emptyList();}
    private static boolean enabled(){return RuntimePreferences.enabled("cart_value");}
    private static void report(String next){
        if(!next.equals(diagnostic)){diagnostic=next;android.util.Log.i("BlinkitCartValue",next);}
    }
    public static String status(){return enabled()?diagnostic:"Disabled";}
    private static final class Snapshot {
        static final Snapshot EMPTY=new Snapshot(null,0,0);
        final BigDecimal amount;
        final long quantity, distinct;
        final List<String> images;
        Snapshot(BigDecimal amount,long quantity,long distinct){this(amount,quantity,distinct,java.util.Collections.emptyList());}
        Snapshot(BigDecimal amount,long quantity,long distinct,List<String> images){this.amount=amount;this.quantity=quantity;this.distinct=distinct;this.images=java.util.Collections.unmodifiableList(new ArrayList<>(images));}
        BigDecimal forCount(int count){return CartValuePolicy.matches(count,quantity,distinct)?amount:null;}
        @Override public boolean equals(Object o){
            if(!(o instanceof Snapshot))return false;
            Snapshot x=(Snapshot)o;
            return quantity==x.quantity&&distinct==x.distinct&&java.util.Objects.equals(amount,x.amount);
        }
        @Override public int hashCode(){return java.util.Objects.hash(amount,quantity,distinct);}
    }
    private static boolean validPrice(Object value){
        if(!(value instanceof Number))return false;
        double d=((Number)value).doubleValue();
        return !Double.isNaN(d)&&!Double.isInfinite(d)&&d>=0;
    }
    private static final class Reader {
        final Class<?> item,db;
        final Method active,items,ui,amount,paid,quantity,unavailable,fullPriceCount,price,mrp,rawQuantity,convert;
        Reader() throws ReflectiveOperationException {
            active=Class.forName(CART).getMethod("p");
            items=active.getReturnType().getMethod("b");
            item=Class.forName(ITEM);db=Class.forName(DB);
            ui=item.getMethod("d");amount=item.getMethod("r");paid=item.getMethod("e");
            quantity=item.getMethod("g");unavailable=item.getMethod("s");convert=db.getMethod("b");
            Class<?> t=ui.getReturnType();
            fullPriceCount=t.getMethod("C");price=t.getMethod("U");mrp=t.getMethod("T");rawQuantity=t.getMethod("Y");
        }
        Snapshot sum(Object rows,boolean local) throws ReflectiveOperationException {
            if(!(rows instanceof List))return Snapshot.EMPTY;
            BigDecimal total=BigDecimal.ZERO;long count=0,distinct=0;
            List<String> images=new ArrayList<>();
            for(Object raw:new ArrayList<>((List<?>)rows)){
                Object line=local&&db.isInstance(raw)?convert.invoke(raw):raw;
                if(!item.isInstance(line))return Snapshot.EMPTY;
                Object row=ui.invoke(line);
                if(row==null||rawQuantity.invoke(row)==null)return Snapshot.EMPTY;
                int n=(Integer)quantity.invoke(line);
                if(n==0)continue;
                int regular=(Integer)paid.invoke(line),
                    full=(Integer)fullPriceCount.invoke(row),missing=(Integer)unavailable.invoke(line);
                if(n<0||regular<0||full<0||missing!=0||(long)regular+full>n)return Snapshot.EMPTY;
                if((regular>0&&!validPrice(price.invoke(row)))||(full>0&&!validPrice(mrp.invoke(row))))return Snapshot.EMPTY;
                Object value=amount.invoke(line);
                if(!(value instanceof Number))return Snapshot.EMPTY;
                total=CartValuePolicy.line(total,((Number)value).doubleValue());
                if(total==null)return Snapshot.EMPTY;
                count+=n;distinct++;
                // APK CartItemUiData.v() returns the native imageUrl field.
                if(images.size()<4)try{
                    Object image=row.getClass().getMethod("v").invoke(row);
                    if(image instanceof String&&((String)image).startsWith("https://")&&!images.contains(image))images.add((String)image);
                }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
            }
            return count>0?new Snapshot(total,count,distinct,images):Snapshot.EMPTY;
        }
        Snapshot active() throws ReflectiveOperationException {
            Object c=active.invoke(null);
            return c==null?Snapshot.EMPTY:sum(items.invoke(c),false);
        }
        Snapshot local() throws ReflectiveOperationException {
            Object data=liveData;
            if(data==null)return Snapshot.EMPTY;
            return sum(Class.forName("androidx.lifecycle.f0").getMethod("d").invoke(data),true);
        }
    }
    // The app's own cart repository publishes its cached rows as LiveData. Observe
    // that existing publisher (no database query of our own). Detach when disabled.
    private static void watch(){
        if(!enabled())return;
        try{
            Object repository=Class.forName("com.blinkit.quickdelivery.init.a").getMethod("b1").invoke(null);
            if(repository==null){unwatch();return;}
            Field field=repository.getClass().getDeclaredField("c");field.setAccessible(true);
            Object source=field.get(repository);
            // Checkout can replace the repository/source. Always resolve it again
            // on a fresh read instead of treating a registered observer as proof
            // that the source is still current.
            if(source==liveData&&observer!=null)return;
            unwatch();
            if(source==null)return;
            Class<?> obs=Class.forName("androidx.lifecycle.k0");
            Object callback=Proxy.newProxyInstance(obs.getClassLoader(),new Class<?>[]{obs},(proxy,method,args)->{
                switch(method.getName()){
                    case "b": changed();return null;
                    case "hashCode": return System.identityHashCode(proxy);
                    case "equals": return args!=null&&args.length==1&&proxy==args[0];
                    case "toString": return "LiveCartValueObserver";
                    default:return null;
                }
            });
            liveData=source;observer=callback;
            Class.forName("androidx.lifecycle.f0").getMethod("f",obs).invoke(source,callback);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){unwatch();}
    }
    private static void unwatch(){
        if(observer!=null&&liveData!=null)try{
            Class.forName("androidx.lifecycle.f0").getMethod("j",Class.forName("androidx.lifecycle.k0")).invoke(liveData,observer);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        observer=null;liveData=null;
    }
    private static Snapshot read(int expectedCount){
        if(!enabled())return Snapshot.EMPTY;
        watch();
        try{
            if(reader==null)reader=new Reader();
            Snapshot active;
            try{active=reader.active();}catch(ReflectiveOperationException|RuntimeException e){active=Snapshot.EMPTY;}
            Snapshot local;
            try{local=reader.local();}catch(ReflectiveOperationException|RuntimeException e){local=Snapshot.EMPTY;}
            // The checkout store can be absent or lag behind browsing. Native
            // local rows are the same source used for stock cart_value tracking.
            // Prefer the richer active model when quantity agrees; otherwise use
            // the current local native rows and verify against the displayed count.
            int source=CartValuePolicy.source(expectedCount,active.amount!=null,active.quantity,active.distinct,
                local.amount!=null,local.quantity,local.distinct);
            if(source==1){report("Native cart ready");return active;}
            if(source==2){report("Live cart repository ready");return local;}
            report("Waiting for cart data");
        }catch(ReflectiveOperationException|RuntimeException|LinkageError e){report("Cart model unavailable");}
        return Snapshot.EMPTY;
    }
    private static Object state(){
        if(composeState==null)try{
            Class<?> g=Class.forName("androidx.compose.runtime.g");
            composeState=g.getMethod("v",Object.class).invoke(null,latest);
            getState=Class.forName("androidx.compose.runtime.q2").getMethod("getValue");
            setState=Class.forName("androidx.compose.runtime.c1").getMethod("setValue",Object.class);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){
            composeState=null;getState=null;setState=null;
        }
        return composeState;
    }
    private static Snapshot observed(){
        try{
            Object st=state();
            if(st!=null){Object v=getState.invoke(st);if(v instanceof Snapshot)return (Snapshot)v;}
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        return latest;
    }
    public static void bind(View view){
        if(view==null)return;
        try{
            if(Looper.myLooper()!=Looper.getMainLooper()){view.post(()->bind(view));return;}
            Object value=view.getClass().getMethod("getText").invoke(view);
            if(!(value instanceof CharSequence)||CartValuePolicy.count(value.toString())<0)return;
            LabelWatch watch=LABELS.get(view);
            if(watch==null){
                watch=new LabelWatch(view);LABELS.put(view,watch);
                view.addOnAttachStateChangeListener(watch);
            }
            if(view.isAttachedToWindow())watch.attach(view);
            CartPillGlow.bindLegacy(view);
            update(view,enabled()?read(CartValuePolicy.count(value.toString())):Snapshot.EMPTY);
            if(enabled())changed();
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    private static void update(View view,Snapshot snapshot){
        try{
            LabelWatch watch=LABELS.get(view);
            if(watch!=null)watch.apply(view,snapshot);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
    }
    private static int expectedCount(){
        if(lastComposeCount>=0&&SystemClock.uptimeMillis()-lastComposeRead<12000)return lastComposeCount;
        for(View v:new ArrayList<>(LABELS.keySet()))if(v!=null&&v.isShown()&&v.isAttachedToWindow())try{
            int count=CartValuePolicy.count(LABELS.get(v).text(v));if(count>0)return count;
        }catch(ReflectiveOperationException|RuntimeException ignored){}
        return -1;
    }
    private static void retryMissing(int count){
        long now=SystemClock.uptimeMillis();
        if(count>0&&latest.forCount(count)==null&&now-lastMissing>=1500){lastMissing=now;changed();}
    }
    static void composePillDrawn(){
        if(lastComposeCount>0){lastComposeRead=SystemClock.uptimeMillis();retryMissing(lastComposeCount);}
    }
    private static void refresh(){
        if(!enabled())unwatch();
        Snapshot snapshot=read(expectedCount());
        Snapshot old=latest;
        latest=snapshot;
        // Include the first item added to an empty cart; repeated refreshes of
        // the same snapshot do not restart the pulse.
        if(snapshot.amount!=null&&snapshot.quantity>0&&!old.equals(snapshot))CartPillGlow.valueChanged();
        CartPillGlow.refreshLegacy();
        LocalCartStrip.refresh();
        try{
            if(composeState!=null)setState.invoke(composeState,snapshot);
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        for(View label:new ArrayList<>(LABELS.keySet()))
            if(label!=null&&label.isAttachedToWindow())update(label,snapshot);
    }
    public static void changed(){
        // The reducer, repository observer, lifecycle and view rebind may all
        // report the same change. Do not let rapid notifications postpone every
        // refresh indefinitely; coalesce requests on the main thread.
        try{
            if(QUEUED.compareAndSet(false,true)&&!MAIN.post(REQUEST))QUEUED.set(false);
        }catch(RuntimeException|LinkageError ignored){QUEUED.set(false);}
    }
    private static void schedule(){
        if(!enabled()){
            MAIN.removeCallbacks(REFRESH);
            refresh();
            return;
        }
        long now=SystemClock.uptimeMillis();
        if(now-lastBurst<120){
            // Keep the already-scheduled refresh and retry sequence alive.
            return;
        }
        lastBurst=now;
        MAIN.removeCallbacks(REFRESH);
        MAIN.post(REFRESH);
        MAIN.postDelayed(REFRESH,120);
        MAIN.postDelayed(REFRESH,400);
        MAIN.postDelayed(REFRESH,1000);
        MAIN.postDelayed(REFRESH,2200);
        MAIN.postDelayed(REFRESH,5000);
        MAIN.postDelayed(REFRESH,8000);
    }
    public static Object composeSubtitle(Object stock){
        if(stock==null||!COMPOSE_TEXT.equals(stock.getClass().getName()))return stock;
        try{
            Class<?> type=stock.getClass();
            Field field=type.getDeclaredField("a");field.setAccessible(true);
            Object value=field.get(stock);
            if(!(value instanceof String))return stock;
            String old=(String)value;
            int count=CartValuePolicy.count(old);
            if(count<0)return stock;
            Snapshot snapshot=observed(); // retain native snapshot observation
            if(enabled()){
                long now=SystemClock.uptimeMillis();
                // Returning to browsing can render the same count without a new
                // cart mutation. A fresh read on re-entry recovers even when the
                // earlier observer was already installed. Never reuse a previous
                // nonempty amount as fallback when the fresh source is invalid.
                boolean newCount=count!=lastComposeCount;
                boolean reentry=lastComposeRead==0||now-lastComposeRead>=750;
                if(newCount||reentry){
                    lastComposeCount=count;lastComposeRead=now;
                    snapshot=read(count);
                    changed(); // publish outside composition; bounded retries
                }
            }
            if(enabled()&&snapshot.forCount(count)==null)retryMissing(count);
            String next=CartValuePolicy.label(old,enabled()?snapshot.forCount(count):null);
            if(old.equals(next))return stock;
            for(Method m:type.getDeclaredMethods()){
                Class<?>[] p=m.getParameterTypes();
                if("a".equals(m.getName())&&java.lang.reflect.Modifier.isStatic(m.getModifiers())&&
                    p.length==12&&p[0]==type&&p[1]==String.class&&p[11]==int.class&&m.getReturnType()==type)
                    return m.invoke(null,stock,next,null,null,0,null,null,null,null,null,null,0x3fffe);
            }
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        return stock;
    }
}
