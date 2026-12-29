package com.waze.gw;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.*;
import android.util.Log;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import java.lang.ref.WeakReference;

/** Separate map IDs, EGL threads and lifetimes for the phone and Android Auto. */
public final class SatelliteMap {
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static volatile SatelliteLayer phone, car;
    private static volatile WeakReference<Activity> host=new WeakReference<>(null);
    private static volatile SatelliteSource displayed;
    private static View badge;

    private static SatelliteSource source(Context context,boolean inCar) {
        if (context==null) return null;
        SharedPreferences prefs=context.getSharedPreferences(ModSettingsActivity.PREFS,0);
        if (!SatelliteSwitches.enabled(prefs,inCar)) {
            if (!SatelliteSwitches.enabled(prefs,!inCar)) for (SatelliteProvider p:SatelliteProvider.values()) p.forget();
            return null;
        }
        SatelliteProvider selected=SatelliteProvider.selected(prefs);
        for (SatelliteProvider p:SatelliteProvider.values()) if (p!=selected) p.forget();
        return selected.forMap(context,inCar);
    }

    private static SatelliteLayer ownedBy(Object owner) {
        SatelliteLayer p=phone, c=car;
        if (p!=null && p.owner==owner) return p;
        return c!=null && c.owner==owner?c:null;
    }

    public static synchronized Surface open(Object owner,Surface surface,int width,int height,Object usage) {
        if (!(usage instanceof Enum) || Build.VERSION.SDK_INT<29) return surface;
        String kind=((Enum<?>)usage).name();
        boolean inCar="PrimaryForIncarApp".equals(kind);
        if (!inCar && !"PrimaryForMobileApp".equals(kind)) return surface;
        Surface target=chooseSurface(owner,surface,width,height,inCar);
        // Register the exact window passed to nativeSurfaceCreated, including the stock
        // window when satellite imagery is disabled or the compositor cannot start.
        if (inCar && target!=null && target.isValid()) AaSpeedo.markSurface(target);
        return target;
    }

    private static Surface chooseSurface(Object owner,Surface surface,int width,int height,boolean inCar) {
        SatelliteLayer next=null;
        try {
            SatelliteLayer previous=inCar?car:phone;
            if (previous!=null) release(previous.owner);
            if (!inCar) DrivePin.open(owner);
            SatelliteSource provider=source(Gateway.ctx(),inCar);
            if (provider==null || surface==null || !surface.isValid()) return surface;
            next=new SatelliteLayer(owner,provider,inCar);
            Surface input=next.connect(surface);
            if (input!=null) {
                if (inCar) car=next;
                else phone=next;
                next.foreground(inCar || host.get()!=null);
                Log.i("WazeSatellite",(inCar?"Android Auto":"Phone")+" compositor ready "+width+"x"+height);
                return input;
            }
        } catch (RuntimeException ignored) { Log.w("WazeSatellite","Using original map surface"); }
        if (next!=null) next.close();
        return surface;
    }

    public static void attach(Object owner,String id) {
        DrivePin.attach(owner,id);
        SatelliteLayer layer=ownedBy(owner);
        if (layer!=null) layer.id=id;
    }

    public static void resize(Object owner,int width,int height) {
        SatelliteLayer layer=ownedBy(owner);
        if (layer!=null) layer.resize(width,height);
    }

    public static synchronized void release(Object owner) {
        DrivePin.release(owner);
        SatelliteLayer layer=ownedBy(owner);
        if (layer==null) return;
        if (layer==car) car=null;
        else {
            phone=null;
            displayed=null;
            MAIN.post(SatelliteMap::updateBadge);
        }
        layer.close();
    }

    public static void viewport(Object event,String id) {
        DrivePin.viewport(event,id);
        if (id==null) return;
        SatelliteLayer p=phone, c=car;
        if (p!=null && id.equals(p.id)) p.viewport(event);
        if (c!=null && id.equals(c.id)) c.viewport(event);
    }

    static void resume(Activity activity) {
        host=new WeakReference<>(activity);
        SatelliteLayer layer=phone;
        if (layer!=null) layer.foreground(true);
        updateBadge();
    }

    static void pause(Activity activity) {
        if (host.get()!=activity) return;
        host.clear();
        SatelliteLayer layer=phone;
        if (layer!=null) layer.foreground(false);
        updateBadge();
    }

    static synchronized void refreshDisplay(Context context,boolean inCar) {
        SatelliteLayer layer=inCar?car:phone;
        SatelliteSource next=source(context,inCar);
        if (layer!=null) layer.change(next);
        else if (next!=null && (!inCar || AaSpeedo.isSurfaceActive()))
            Toast.makeText(context,I18n.tr(inCar?"settings.satellite_reconnect":"settings.satellite_reopen"),
                    Toast.LENGTH_LONG).show();
    }

    static synchronized void refresh(Context context) {
        refreshDisplay(context,false);
        refreshDisplay(context,true);
    }

    static void failed(SatelliteLayer layer,SatelliteSource source,boolean limited) {
        boolean google=source instanceof GoogleSatellite;
        if (layer!=phone && layer!=car) return;
        (google?SatelliteProvider.GOOGLE:SatelliteProvider.MAPBOX).forget();
        MAIN.post(()->{
            Activity a=host.get();
            if ((layer==phone || layer==car) && a!=null) Toast.makeText(a,I18n.tr("settings.satellite_"+
                    (google?"google_":"")+(limited?"limit":"denied")),Toast.LENGTH_LONG).show();
        });
    }

    static void visibility(SatelliteLayer layer,SatelliteSource provider) {
        if (phone!=layer || displayed==provider) return;
        displayed=provider;
        MAIN.post(SatelliteMap::updateBadge);
    }

    private static void updateBadge() {
        if (badge!=null && badge.getParent() instanceof ViewGroup)
            ((ViewGroup)badge.getParent()).removeView(badge);
        badge=null;
        Activity activity=host.get();
        SatelliteSource provider=displayed;
        SatelliteLayer layer=phone;
        if (activity==null || provider==null || layer==null || activity.isFinishing() || activity.isDestroyed()) return;
        badge=SatelliteSettings.badge(activity,provider instanceof GoogleSatellite,()->{
            if (provider instanceof GoogleSatellite) {
                new SettingsDialog(activity).setTitle("Google Maps").setMessage(layer.credits)
                        .setNegativeButton(I18n.tr("report.close"),null).show();
            } else SatelliteSettings.credits(activity,layer.grid);
        });
    }
}
