package com.waze.gw;

import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Proxy;
import java.util.List;

/** Waze 5.30.5.0. Observe only a live drive the user has joined in Waze. */
public final class DrivePin {
    static final String PREF="share_drive_pin";
    private static final String NS="com.waze.sharedrive.";
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> phone=new WeakReference<>(null);
    private static WeakReference<Object> sheet=new WeakReference<>(null);
    private static final HashMap<String,Bitmap> pins=new HashMap<>();
    private static WeakReference<Object> observed=new WeakReference<>(null);
    private static volatile WeakReference<Object> scope=new WeakReference<>(null);
    private static final HashMap<String,DrivePinView> markers=new HashMap<>();
    private static volatile DrivePinView[] visible=new DrivePinView[0];
    private static Object controller,avatarJob;
    private static String driveId,ended;
    private static long requestedAt;
    private static boolean ours;
    private static long lastUpdate;
    private static final Runnable CHECK=DrivePin::check;
    private static volatile Object renderer;
    private static volatile String mapId;
    private static volatile Object viewport;

    private static Object get(Object obj,String method) throws ReflectiveOperationException {
        return obj.getClass().getMethod(method).invoke(obj);
    }

    private static boolean type(Object obj,String suffix) {
        return obj!=null && obj.getClass().getName().equals(NS+suffix);
    }

    public static void scope(Object dependencies) {
        scope=new WeakReference<>(dependencies);
    }

    // The controller exists even when the user never opens the participants sheet.
    public static void watch(Object source) {
        MAIN.post(()->{
            if (observed.get()!=source) {
                stop();
                sheet.clear();
                ended=null;
                observed=new WeakReference<>(source);
            }
            check();
        });
    }

    private static Object current(Object source) throws ReflectiveOperationException {
        Object state=get(get(source,"d"),"d");
        if (!type(state,"f.j")) return null;
        Object wrapper=get(state,"a");
        return type(wrapper,"data.a.o")?get(wrapper,"b"):null;
    }

    // null = not a member. An empty map is a valid session awaiting the first driver.
    static Map<String,Object> participants(Object drive) throws ReflectiveOperationException {
        if (drive==null) return null;
        Map<String,Object> result=new HashMap<>();
        boolean member=false;
        for (Object person:(List<?>)get(drive,"e")) {
            Object role=get(person,"c");
            if (!type(role,"data.a.o")) continue;
            Object value=get(role,"b");
            if ((Boolean)get(person,"f")) {
                member=type(value,"data.a.j") || type(value,"data.a.f");
            } else if (type(value,"data.a.f") ||
                    (type(value,"data.a.j") && (Boolean)get(value,"a"))) {
                // Waze only exposes a viewer on the map when sharingLocation is true.
                String id=(String)get(person,"d");
                if (id!=null && !id.isEmpty()) result.put(id,person);
            }
        }
        return member?result:null;
    }

    public static void opened(Object model,Object source) {
        // Waze has already started polling. Hand ownership to the sheet without stopping it.
        if (source==controller) ours=false;
        MAIN.removeCallbacks(CHECK);
        stop();
        observed=new WeakReference<>(source);
        sheet=new WeakReference<>(model);
    }

    public static void image(String id,Bitmap bitmap) {
        if (id==null || bitmap==null) return;
        Object model=sheet.get();
        if (model!=null) MAIN.post(()->{
            if (model==sheet.get() && !bitmap.isRecycled() && (pins.containsKey(id) || pins.size()<32))
                pins.put(id,bitmap);
        });
    }

    public static void closed(Object model,Object source) {
        if (sheet.get()!=model || observed.get()!=source) return;
        sheet.clear();
        MAIN.post(CHECK);
    }

    // Use Waze's own participant renderer, which handles both photos and moods.
    // No download URL, token, or profile information is persisted by the mod.
    private static void avatars(Map<String,Object> people) {
        Object dependencies=scope.get();
        long now=SystemClock.elapsedRealtime();
        if (dependencies==null || (avatarJob!=null && now-requestedAt<20000)) return;
        ArrayList<Object> missing=new ArrayList<>();
        for (String id:people.keySet()) {
            if (!pins.containsKey(id)) missing.add(people.get(id));
        }
        if (missing.isEmpty()) return;
        Object job=new Object();
        avatarJob=job;
        requestedAt=now;
        try {
            Object key=Class.forName("g.h.b.m").getConstructor(Class.class).newInstance(Class.forName(NS+"j.y"));
            Object service=dependencies.getClass().getMethod("a",Class.forName("g.m.c"),
                    Class.forName("org.a.d.i.a"),Class.forName("g.h.a.a")).invoke(dependencies,key,null,null);
            Class<?> continuation=Class.forName("g.d.e");
            Object context=Class.forName("g.d.k").getField("a").get(null);
            Object callback=Proxy.newProxyInstance(continuation.getClassLoader(),new Class<?>[]{continuation},(p,m,args)->{
                switch (m.getName()) {
                    case "getContext": return context;
                    case "resumeWith": MAIN.post(()->applyImages(job,args[0])); return null;
                    case "equals": return p==args[0];
                    case "hashCode": return System.identityHashCode(p);
                    default: return "DrivePinImages";
                }
            });
            Object result=service.getClass().getMethod("b",List.class,continuation).invoke(service,missing,callback);
            if (result instanceof Map) applyImages(job,result);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            avatarJob=null;
        }
    }

    private static void applyImages(Object job,Object result) {
        if (avatarJob!=job) return;
        avatarJob=null;
        if (!(result instanceof Map)) return;
        for (Map.Entry<String,DrivePinView> entry:markers.entrySet()) {
            Object image=((Map<?,?>)result).get(entry.getKey());
            if (!(image instanceof Bitmap)) continue;
            Bitmap pin=(Bitmap)image;
            if (pin.isRecycled() || pin.getWidth()<2) continue;
            pins.put(entry.getKey(),pin);
            entry.getValue().setPin(pin);
        }
    }

    // Use the same split as Waze's Share Drive map. Keep just a short forward section.
    static double[] roadAhead(Object driver,Object position) {
        try {
            Object live=get(get(driver,"c"),"b");
            List<?> path=(List<?>)get(live,"b");
            if (path==null || path.size()<2 || path.size()>30000) return null;
            Object split=Class.forName("com.waze.shared_infra.h.c")
                    .getMethod("a",List.class,position.getClass()).invoke(null,path,position);
            List<?> tail=(List<?>)get(split,"b");
            int count=Math.min(DrivePinMotion.MAX_POINTS,tail.size());
            double[] points=new double[2*count];
            for (int i=0;i<count;i++) {
                Object point=tail.get(i);
                double y=(Double)get(point,"a"),x=(Double)get(point,"b");
                if (!(Math.abs(y)<=85.05112878 && Math.abs(x)<=180)) return null;
                points[2*i]=y;
                points[2*i+1]=x;
            }
            return points;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { return null; }
    }

    public static void event(Object source,Object event) {
        MAIN.post(()->{
            if (controller!=source || driveId==null || sheet.get()!=null) return;
            try {
                if (!type(event,"data.b")) {
                    if (type(event,"data.a") || event==null) {
                        ended=driveId;
                        stop();
                    } else hide();
                    return;
                }
                Object drive=get(event,"i");
                if (!driveId.equals(get(drive,"b"))) return;
                Map<String,Object> people=participants(drive);
                if (people==null) { stop(); return; }
                lastUpdate=SystemClock.elapsedRealtime();
                render(people,lastUpdate);
            } catch (ReflectiveOperationException | RuntimeException ignored) { stop(); }
        });
    }

    private static void render(Map<String,Object> people,long now) throws ReflectiveOperationException {
        Activity a=phone.get();
        if (a==null || a.getWindow()==null) return;
        FrameLayout layer=Gateway.mapOverlayRoot(a.getWindow().getDecorView());
        if (layer==null || !"gw_map_overlay_layer".equals(layer.getTag())) { hide(); return; }
        renderOn(layer,people,now);
    }

    static void renderOn(FrameLayout layer,Map<String,Object> people,long now) throws ReflectiveOperationException {
        pins.keySet().retainAll(people.keySet());
        for (String id:new ArrayList<>(markers.keySet())) {
            if (!people.containsKey(id) || markers.get(id).getParent()!=layer) remove(id);
        }
        for (Map.Entry<String,Object> entry:people.entrySet()) {
            String id=entry.getKey();
            Object driver=entry.getValue(),position=get(driver,"a");
            if (position==null || (Boolean)get(position,"g")) { remove(id); continue; }
            double lat=(Double)get(position,"a"),lon=(Double)get(position,"b");
            if (!(Math.abs(lat)<=85.05112878 && Math.abs(lon)<=180)) { remove(id); continue; }
            DrivePinView view=markers.get(id);
            if (view==null) {
                view=new DrivePinView(layer.getContext(),pins.get(id));
                markers.put(id,view);
                layer.addView(view,new FrameLayout.LayoutParams(-1,-1));
            }
            view.position(lat,lon,now,roadAhead(driver,position));
        }
        visible=markers.values().toArray(new DrivePinView[0]);
        avatars(people);
    }

    // Check the local controller only. The existing Waze service owns network timing.
    private static void check() {
        MAIN.removeCallbacks(CHECK);
        Activity a=phone.get();
        Object source=observed.get();
        if (sheet.get()!=null) return;
        if (a==null || a.isFinishing() || a.isDestroyed() || source==null) { stop(); return; }
        try {
            if (!a.getSharedPreferences(ModSettingsActivity.PREFS,0).getBoolean(PREF,true)) {
                stop();
                return;
            }
            Object drive=current(source);
            String id=drive==null?null:(String)get(drive,"b");
            if (id==null || id.isEmpty() || id.equals(ended) || participants(drive)==null) {
                stop();
                return;
            }
            if (controller!=source || !id.equals(driveId)) {
                if (controller!=null) stop();
                controller=source;
                driveId=id;
                ended=null;
                lastUpdate=SystemClock.elapsedRealtime();
                Object state=get(get(source,"d"),"d");
                if (!(Boolean)get(state,"b")) {
                    get(source,"h");
                    ours=true;
                }
            }
            if (SystemClock.elapsedRealtime()-lastUpdate>30000 && !markers.isEmpty()) hide();
        } catch (ReflectiveOperationException | RuntimeException ignored) { stop(); }
        finally { MAIN.postDelayed(CHECK,controller==null?2000:500); }
    }

    private static void remove(String id) {
        DrivePinView view=markers.remove(id);
        if (view!=null && view.getParent() instanceof FrameLayout) ((FrameLayout)view.getParent()).removeView(view);
    }

    private static void hide() {
        avatarJob=null;
        for (String id:new ArrayList<>(markers.keySet())) remove(id);
        visible=new DrivePinView[0];
    }

    private static void stop() {
        if (!markers.isEmpty() || avatarJob!=null) hide();
        if (ours) {
            ours=false;
            try { get(controller,"i"); } catch (ReflectiveOperationException | RuntimeException ignored) {}
        }
        pins.clear();
        controller=null;
        driveId=null;
    }

    static void resume(Activity a) {
        phone=new WeakReference<>(a);
        check();
    }

    static void pause(Activity a) {
        if (phone.get()==a) {
            phone.clear();
            MAIN.removeCallbacks(CHECK);
            stop();
        }
    }

    static void open(Object owner) {
        renderer=owner;
        mapId=null;
        viewport=null;
    }
    static void attach(Object owner,String id) {
        if (owner==renderer) mapId=id;
    }
    static void release(Object owner) {
        if (owner==renderer) {
            open(null);
            MAIN.post(()->{ for (DrivePinView pin:visible) pin.invalidate(); });
        }
    }
    static void viewport(Object event,String id) {
        if (id==null || !id.equals(mapId)) return;
        viewport=event;
        for (DrivePinView pin:visible) pin.postInvalidateOnAnimation();
    }
    static Object cameraEvent() { return viewport; }
}
