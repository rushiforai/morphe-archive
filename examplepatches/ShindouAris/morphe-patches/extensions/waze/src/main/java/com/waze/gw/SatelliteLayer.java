package com.waze.gw;

import android.app.ActivityManager;
import android.graphics.Bitmap;
import android.os.*;
import android.util.Log;
import android.view.Surface;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import com.waze.gw.ViewportTiles.Tile;

/** Owns the GL surface and its bounded, visible-tile-only download queue. */
final class SatelliteLayer {
    private final HandlerThread thread=new HandlerThread("SatelliteComposite");
    private final Handler handler;
    private final SatelliteGL gl=new SatelliteGL();
    private final ExecutorService workers=Executors.newFixedThreadPool(3);
    private final Set<Tile> active=new HashSet<>();
    private final SatelliteAtlas atlas=new SatelliteAtlas();
    private Bitmap clear;
    private boolean firstTile=true;
    private volatile boolean closed;
    private volatile SatelliteSource source;
    private volatile Surface input;
    private volatile Object latest;
    private final Runnable camera=this::applyViewport;
    private final Runnable load=this::request;
    private final Runnable expire=this::request;
    private final Runnable hideInvalid=()->{
        grid=null;
        visible=false;
        atlas.discardTransient(null,slot->gl.put(slot,clear));
        gl.project(null);
        frame(false);
    };
    private final Runnable redraw=()->frame(false);
    private boolean visible, rejected;
    private volatile boolean foreground;
    private long retry;
    private int failures;
    volatile SatelliteGrid grid;
    volatile String credits="";
    final Object owner;
    private final boolean inCar;
    volatile String id;

    SatelliteLayer(Object owner,SatelliteSource source,boolean inCar) {
        this.inCar=inCar;
        this.owner=owner;
        this.source=source;
        if (inCar) thread.setName("SatelliteAuto");
        thread.start();
        handler=new Handler(thread.getLooper());
    }

    private static boolean memoryConstrained() {
        ActivityManager manager=Gateway.ctx().getSystemService(ActivityManager.class);
        if (manager==null || manager.isLowRamDevice()) return true;
        ActivityManager.MemoryInfo memory=new ActivityManager.MemoryInfo();
        manager.getMemoryInfo(memory);
        // A 4096px RGBA atlas costs 64 MiB, 48 MiB more than the standard atlas.
        return memory.lowMemory || memory.availMem<memory.threshold+128L*1024*1024;
    }

    Surface connect(Surface output) {
        CountDownLatch done=new CountDownLatch(1);
        handler.post(()->{
            try {
                if (closed) return;
                Surface surface=gl.open(output,handler,()->frame(true),memoryConstrained());
                clear=Bitmap.createBitmap(gl.tilePixels(),gl.tilePixels(),Bitmap.Config.ARGB_8888);
                input=surface;
            }
            catch (RuntimeException ex) { Log.w("WazeSatellite","Surface unavailable",ex); }
            finally { done.countDown(); }
        });
        try { if (done.await(900,TimeUnit.MILLISECONDS)) return input; }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        return null;
    }

    void resize(int width,int height) {
        handler.post(()->{ if (!closed) gl.resize(width,height); });
    }

    void viewport(Object event) {
        latest=event;
        if (!handler.hasCallbacks(camera)) handler.post(camera);
    }

    void foreground(boolean value) {
        foreground=value;
        handler.post(()->{
            if (closed) return;
            if (value) { applyViewport(); frame(false); }
            else {
                handler.removeCallbacks(load);
                handler.removeCallbacks(expire);
                handler.removeCallbacks(hideInvalid);
                atlas.discardTransient(null,slot->gl.put(slot,clear));
                frame(false);
            }
        });
    }

    void change(SatelliteSource next) {
        handler.post(()->{
            if (closed) return;
            if (next==source && !rejected) return;
            source=next;
            failures=0; retry=0; rejected=false;
            resetAtlas();
            applyViewport();
            frame(false);
        });
    }

    private void resetAtlas() {
        handler.removeCallbacks(hideInvalid);
        handler.removeCallbacks(load);
        handler.removeCallbacks(expire);
        grid=null;
        visible=false;
        credits="";
        firstTile=true;
        atlas.clear(slot->gl.put(slot,clear));
    }

    private static double coord(Object point,String name) throws ReflectiveOperationException {
        return ((Number)point.getClass().getMethod(name).invoke(point)).doubleValue()/1e6;
    }

    private void applyViewport() {
        Object event=latest;
        if (closed || !foreground || event==null || source==null || rejected) return;
        SatelliteGrid next=null;
        try {
            Object area=event.getClass().getMethod("getNewArea").invoke(event);
            Object shape=area.getClass().getMethod("getViewportCornersPolygon").invoke(area);
            String[] names={"getTopLeft","getTopRight","getBottomRight","getBottomLeft"};
            double[] ll=new double[8];
            for (int i=0;i<4;i++) {
                Object point=shape.getClass().getMethod(names[i]).invoke(shape);
                ll[2*i]=coord(point,"getLatitude");
                ll[2*i+1]=coord(point,"getLongitude");
            }
            next=SatelliteGrid.project(ll,source.maxZoom(),grid);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        // Waze can emit a degenerate quad mid-rotation. Keep the last good frame
        // briefly, then fall back to the base map if no valid camera follows.
        if (next==null) {
            if (grid!=null && !handler.hasCallbacks(hideInvalid)) handler.postDelayed(hideInvalid,150);
            return;
        }
        handler.removeCallbacks(hideInvalid);
        grid=next;
        int ready=atlas.prepare(next,SystemClock.elapsedRealtime(),slot->gl.put(slot,clear));
        visible=ready>0;
        if (source instanceof GoogleSatellite) credits=atlas.credits(grid);
        gl.project(next);
        // Always process the latest camera at the deadline, even during a continuous gesture.
        if (ready<next.tiles.size()) {
            if (!handler.hasCallbacks(load)) handler.postDelayed(load,100);
        } else if (!handler.hasCallbacks(expire)) handler.postDelayed(expire,60000);
        scheduleDraw();
    }

    private void scheduleDraw() {
        if (!handler.hasCallbacks(redraw)) handler.postDelayed(redraw,24);
    }

    private void request() {
        SatelliteSource provider=source;
        if (closed || rejected || provider==null || !foreground || grid==null) return;
        long now=SystemClock.elapsedRealtime();
        handler.removeCallbacks(load);
        handler.removeCallbacks(expire);
        if (retry>now) { handler.postDelayed(load,retry-now); return; }
        int ready=atlas.prepare(grid,now,slot->gl.put(slot,clear));
        visible=ready>0;
        if (source instanceof GoogleSatellite) credits=atlas.credits(grid);
        if (ready<grid.tiles.size()) scheduleDraw();
        for (Tile tile:grid.tiles) {
            if (active.size()>=3) break;
            if (atlas.contains(tile) || !active.add(tile)) continue;
            SatelliteGrid viewport=grid;
            workers.execute(()->fetch(provider,tile,viewport));
        }
        if (active.isEmpty()) handler.postDelayed(expire,60000);
    }

    private void fetch(SatelliteSource provider,Tile tile,SatelliteGrid viewport) {
        SatelliteSource.Image image=null;
        int error=0;
        try {
            if (!closed && foreground && provider==source) image=provider.fetch(tile,gl.tilePixels(),viewport);
        } catch (SatelliteSource.Rejected e) { error=e.limited?2:1; }
        catch (IOException | RuntimeException ignored) { error=3; }
        SatelliteSource.Image loaded=image;
        Bitmap result=image==null?null:image.bitmap;
        int status=error;
        handler.post(()->{
            active.remove(tile);
            if (!closed && foreground && source==provider && !rejected) {
                if (status==1 || status==2) {
                    rejected=true;
                    resetAtlas();
                    SatelliteMap.failed(this,provider,status==2);
                    frame(false);
                } else if (status==3) {
                    failures=Math.min(failures+1,6);
                    retry=SystemClock.elapsedRealtime()+(1000L<<failures);
                } else if (result!=null && grid!=null && grid.tiles.contains(tile)) {
                    int slot=SatelliteGrid.slot(tile);
                    gl.put(slot,result);
                    if (firstTile) {
                        Log.i("WazeSatellite",(inCar?"Android Auto ":"Phone ")+"First tile "+result.getWidth()+"x"+result.getHeight());
                        firstTile=false;
                    }
                    atlas.put(tile,SystemClock.elapsedRealtime(),loaded.lifetime,loaded.credits);
                    if (loaded.credits!=null) credits=atlas.credits(grid);
                    visible=true;
                    failures=0;
                    scheduleDraw();
                }
            }
            if (result!=null) result.recycle();
            request();
        });
    }

    private void frame(boolean fresh) {
        if (closed) return;
        if (fresh) handler.removeCallbacks(redraw);
        boolean show=foreground && visible && !rejected && source!=null;
        try {
            if (inCar && show) gl.carAttribution(source instanceof GoogleSatellite,credits);
            gl.draw(fresh,show);
            SatelliteMap.visibility(this,show?source:null);
        } catch (RuntimeException ignored) {
            SatelliteMap.visibility(this,null);
        }
    }

    void close() {
        closed=true;
        handler.removeCallbacksAndMessages(null);
        handler.post(()->{
            workers.shutdownNow();
            try { gl.close(); } finally { thread.quitSafely(); }
        });
    }
}
