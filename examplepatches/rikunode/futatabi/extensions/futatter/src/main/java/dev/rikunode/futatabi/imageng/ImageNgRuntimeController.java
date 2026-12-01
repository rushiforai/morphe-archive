package dev.rikunode.futatabi.imageng;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import java.io.File;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Foreground-only controller for the exact AOT catalog observation channel. */
final class ImageNgRuntimeController implements Application.ActivityLifecycleCallbacks {
    private static final byte[] EMPTY=new byte[0];
    private final Application app;
    private final SharedPreferences prefs;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final ExecutorService io=Executors.newSingleThreadExecutor();
    private Activity activity;
    private ImageNgInlineRows inlineRows;
    private int ruleCount=-1;
    private long generation,nextScan,lastLedger=-1,lastSize=-1,lastObservation,ignoreThrough;
    private int lastNetworkMode=-1;
    private int variant=2;
    private String board;
    private boolean busy,dirty=true;
    private final LinkedHashSet<ImageNgCatalogIndex.Key> keys=new LinkedHashSet<>();
    private ImageNgCatalogIndex index=new ImageNgCatalogIndex();
    private final SharedPreferences.OnSharedPreferenceChangeListener prefListener=(p,k)->{
        if("flutter.catalogHighRes".equals(k)){
            generation++;variant=2;ignoreThrough=lastObservation;keys.clear();board=null;clear();dirty=true;
        }
    };
    ImageNgRuntimeController(Application app){
        this.app=app;
        prefs=app.getSharedPreferences("FlutterSharedPreferences",Context.MODE_PRIVATE);
    }
    void start(){
        app.registerActivityLifecycleCallbacks(this);
        prefs.registerOnSharedPreferenceChangeListener(prefListener);
    }
    private boolean active(){return activity!=null&&!activity.isDestroyed()&&!activity.isFinishing();}
    // InitApp.init reads catalogHighRes with getInt, default 1:
    // HighRes values 0=low, 1=WiFi high, 2=high. Unknown values fail open.
    private int desiredVariant(){
        try{
            long mode=prefs.getLong("flutter.catalogHighRes",1L);
            if(mode==0)return 1;
            if(mode==2)return 0;
            if(mode!=1)return 2;
            ConnectivityManager cm=(ConnectivityManager)app.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network network=cm==null?null:cm.getActiveNetwork();
            NetworkCapabilities caps=network==null?null:cm.getNetworkCapabilities(network);
            if(caps==null)return 2;
            return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?0:1;
        }catch(RuntimeException ignored){return 2;}
    }
    private void clear(){
        ImageNgNative.publish(2,EMPTY);
        index=new ImageNgCatalogIndex();
    }
    private void refreshCount(){
        io.execute(()->{
            int count=-1;
            try{count=ImageNgStore.open(app).list().size();}catch(Exception ignored){}
            final int value=count;
            main.post(()->ruleCount=value);
        });
    }
    private void registerCurrent(){
        if(!active())return;
        ImageNgNative.Observation selection=ImageNgNative.selection();
        if(selection==null){
            Toast.makeText(activity,"画像を識別できませんでした。カタログを更新して再試行してください。",Toast.LENGTH_LONG).show();
            return;
        }
        register(activity,selection);
    }
    private void manageCurrent(){
        if(active())ImageNgDialogs.showManagement(activity,this::rulesChanged);
    }
    private final Runnable tick=new Runnable(){
        @Override public void run(){
            if(!active())return;
            try{poll();}catch(RuntimeException|LinkageError ignored){
                try{clear();}catch(RuntimeException|LinkageError ignoredAgain){}
            }
            if(active())main.postDelayed(this,250);
        }
    };
    private void poll(){
        int networkMode=desiredVariant();
        if(networkMode!=lastNetworkMode){
            if(lastNetworkMode!=-1){generation++;variant=2;ignoreThrough=lastObservation;keys.clear();board=null;clear();dirty=true;}
            lastNetworkMode=networkMode;
        }
        if(inlineRows!=null)inlineRows.update(ruleCount);
        long now=SystemClock.uptimeMillis();
        if(now<nextScan)return;
        nextScan=now+2000;
        List<ImageNgNative.Observation> seen=ImageNgNative.observations();
        ImageNgNative.Observation latest=null;
        for(ImageNgNative.Observation o:seen)if(latest==null||o.sequence>latest.sequence)latest=o;
        if(latest==null||latest.sequence<=ignoreThrough)return;
        lastObservation=Math.max(lastObservation,latest.sequence);
        // The actual Dart render branch is authoritative, not a guess from Android network state.
        if(!latest.key.board.equals(board)||latest.key.variant.ordinal()!=variant){
            generation++;board=latest.key.board;variant=latest.key.variant.ordinal();keys.clear();clear();dirty=true;
        }
        for(ImageNgNative.Observation o:seen){
            if(o.sequence>ignoreThrough&&o.key.board.equals(board)&&o.key.variant.ordinal()==variant&&keys.add(o.key))dirty=true;
        }
        while(keys.size()>2048){Iterator<ImageNgCatalogIndex.Key> it=keys.iterator();it.next();it.remove();dirty=true;}
        File ledger=new File(app.getFilesDir(),"MyJsonCacheManager.json");
        long stamp=ledger.lastModified(),size=ledger.length();
        if(stamp!=lastLedger||size!=lastSize){lastLedger=stamp;lastSize=size;dirty=true;}
        if(dirty&&!busy)recompute();
    }
    private void recompute(){
        if(!active()||board==null||variant>1||busy)return;
        final long epoch=generation;
        final int mode=variant;
        final String scope=board;
        final List<ImageNgCatalogIndex.Key> snapshot=new ArrayList<>(keys);
        busy=true;dirty=false;
        io.execute(()->{
            ImageNgCatalogIndex candidate=new ImageNgCatalogIndex();
            byte[] rows=EMPTY;
            try{
                List<ImageNgStore.Rule> rules=ImageNgStore.open(app).list();
                boolean enabled=false;
                for(ImageNgStore.Rule rule:rules)
                    if(rule.enabled&&("all".equals(rule.scope)||scope.equals(rule.scope))){enabled=true;break;}
                if(enabled){
                    long e=candidate.begin(scope);
                    for(Map.Entry<ImageNgCatalogIndex.Key,ImageNgFeatures> entry:ImageNgCacheLookup.extractBatch(app,snapshot).entrySet())
                        candidate.observe(e,entry.getKey(),entry.getValue());
                    rows=candidate.decisionRows(rules);
                }
            }catch(Exception|OutOfMemoryError ignored){}
            final byte[] decisions=rows;
            main.post(()->{
                busy=false;
                if(!active()||epoch!=generation||mode!=variant||!scope.equals(board)){dirty=true;return;}
                index=candidate;
                if(ImageNgNative.publish(mode,decisions)<=0){clear();dirty=true;}
                if(dirty)recompute();
            });
        });
    }
    private void register(Activity a,ImageNgNative.Observation selected){
        if(a!=activity||!active())return;
        ImageNgNative.Observation current=ImageNgNative.selection();
        if(current==null||current.sequence!=selected.sequence||!current.key.equals(selected.key))return;
        final long epoch=generation;
        final List<ImageNgCatalogIndex.Key> snapshot=new ArrayList<>(keys);
        if(!snapshot.contains(selected.key))snapshot.add(selected.key);
        io.execute(()->{
            Map<ImageNgCatalogIndex.Key,ImageNgFeatures> result=ImageNgCacheLookup.extractBatch(app,snapshot);
            ImageNgFeatures f=result.get(selected.key);
            List<ImageNgFeatures> candidates=new ArrayList<>();
            for(Map.Entry<ImageNgCatalogIndex.Key,ImageNgFeatures> e:result.entrySet())
                if(e.getKey().board.equals(selected.key.board)&&e.getKey().variant==selected.key.variant)candidates.add(e.getValue());
            main.post(()->{
                if(a!=activity||!active()||epoch!=generation)return;
                ImageNgDialogs.showRegistration(a,selected.key.board,f,candidates,this::rulesChanged);
            });
        });
    }
    private void rulesChanged(){
        refreshCount();
        generation++;clear();dirty=true;
        if(active()){
            recompute();
            Toast.makeText(activity,"画像NGを更新しました。表示が変わらない場合はカタログを更新してください。",Toast.LENGTH_LONG).show();
        }
    }
    private boolean mainActivity(Activity a){return "com.Nanasaki.ftutter.MainActivity".equals(a.getClass().getName());}
    @Override public void onActivityResumed(Activity a){
        if(!mainActivity(a))return;
        android.util.Log.i("FutatabiImageNg","Main activity resumed");
        activity=a;generation++;variant=2;board=null;keys.clear();dirty=true;nextScan=0;lastNetworkMode=-1;ignoreThrough=lastObservation;
        if(inlineRows!=null)inlineRows.close();
        inlineRows=new ImageNgInlineRows(a,this::registerCurrent,this::manageCurrent);
        refreshCount();
        main.removeCallbacks(tick);main.post(tick);
    }
    @Override public void onActivityPaused(Activity a){
        if(a!=activity)return;
        main.removeCallbacks(tick);generation++;if(inlineRows!=null){inlineRows.close();inlineRows=null;}activity=null;board=null;keys.clear();clear();
    }
    @Override public void onActivityCreated(Activity a,Bundle b){}
    @Override public void onActivityStarted(Activity a){}
    @Override public void onActivityStopped(Activity a){}
    @Override public void onActivitySaveInstanceState(Activity a,Bundle b){}
    @Override public void onActivityDestroyed(Activity a){if(a==activity)onActivityPaused(a);}
}
