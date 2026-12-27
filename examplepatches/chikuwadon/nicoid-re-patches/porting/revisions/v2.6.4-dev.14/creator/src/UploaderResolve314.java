package e.e.a;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.util.LruCache;
import java.io.IOException;
import java.lang.ref.WeakReference;
import org.json.JSONObject;

/** Only public, verified creator IDs are retained; no cookie, watch response or media. */
final class UploaderResolve314 implements Runnable, DialogInterface.OnDismissListener,
        Application.ActivityLifecycleCallbacks {
    private static final LruCache<String,String> CREATOR = new LruCache<>(12);
    private static long cacheEpoch = Long.MIN_VALUE, cacheExpires;
    private static UploaderResolve314 active;
    private final WeakReference<Activity> owner;
    private final WeakReference<MultiTabs227.Host> pageOwner;
    private final int pageGeneration;
    private final String tabId, videoId;
    private final boolean tabbed;
    private final long epoch;
    private final NetworkTask task = new NetworkTask();
    private AlertDialog loading;
    private Application app;
    private volatile String result;
    private volatile boolean fallback;

    private UploaderResolve314(Activity a,String id,long gen) {
        owner=new WeakReference<>(a);
        MultiTabs227.Host host=MultiTabs227.HOSTS.get(a);
        pageOwner=new WeakReference<>(host);
        tabbed=host!=null;
        pageGeneration=host==null?0:host.generation;
        tabId=host==null?null:host.currentId;
        epoch=gen;videoId=id;
    }
    private static boolean validId(String id){
        return id!=null && id.length()<=32 && id.matches("(?:sm|nm|so|ss)?[0-9]+");
    }
    private static boolean foreground(Activity a){
        return a!=null && !a.isFinishing() && !a.isDestroyed() && TabRoutes228.foreground.get()==a;
    }
    private boolean current(Activity a) {
        if(active!=this || !foreground(a) || owner.get()!=a || task.cancelled()
                || SessionCookies194.generation314(a)!=epoch)return false;
        MultiTabs227.Host h=MultiTabs227.HOSTS.get(a);
        if(!tabbed)return h==null;
        if(h==null || pageOwner.get()!=h || h.generation!=pageGeneration)return false;
        return tabId==null?h.currentId==null:tabId.equals(h.currentId);
    }
    private static void prune(long epoch,long now) {
        if(cacheEpoch!=epoch || now>=cacheExpires){
            CREATOR.evictAll();cacheEpoch=epoch;cacheExpires=now+30000L;
        }
    }
    static void start(Activity a,String id) {
        if(!foreground(a)||!validId(id))return;
        try{
            long epoch=SessionCookies194.generation314(a);
            if(active!=null){
                if(id.equals(active.videoId)&&active.current(a))return;
                active.finish();
            }
            UploaderMenu277.invalidateLegacy314();
            prune(epoch,SystemClock.elapsedRealtime());
            String cached=CREATOR.get(id);
            if(cached!=null){
                if(!foreground(a)||SessionCookies194.generation314(a)!=epoch)return;
                if(!UploaderMenu277.openResolved314(a,cached))UploaderMenu277.unavailable(a);
                return;
            }
            UploaderResolve314 q=new UploaderResolve314(a,id,epoch);
            active=q;
            try{
                q.app=a.getApplication();
                q.app.registerActivityLifecycleCallbacks(q);
                FrameLayout frame=new FrameLayout(a);
                int gap=PanelUi.dp(a,24);
                frame.setPadding(gap,gap,gap,gap);
                ProgressBar indicator=LoadingMotion314.create(a);
                indicator.setContentDescription(UploaderMenu277.label(a));
                int size=PanelUi.dp(a,40);
                frame.addView(indicator,new FrameLayout.LayoutParams(size,size,Gravity.CENTER));
                q.loading=UiDialogs.builder(a).setTitle(UploaderMenu277.label(a))
                        .setView(frame).setNegativeButton(android.R.string.cancel,(DialogInterface.OnClickListener)null)
                        .create();
                q.loading.setCancelable(true);
                q.loading.setOnDismissListener(q);
                UiDialogs.show(q.loading);
                q.task.start(VideoDetails.access$4(),q);
            }catch(RuntimeException|LinkageError ex) {
                q.finish();
                if(foreground(a))UploaderMenu277.unavailable(a);
            }
        }catch(RuntimeException|LinkageError ex) {
            if(foreground(a))UploaderMenu277.unavailable(a);
        }
    }
    /** Preserve documented numeric user/channel identity; never trust a URL supplied by JSON. */
    static String creator(String id,JSONObject data) {
        if(!validId(id)||data==null)return null;
        if(!DetailData.matchesWatch(data,id))return null;
        JSONObject video=data.optJSONObject("video");
        if(video==null||!validId(video.optString("id")))return null;
        // Existing payment contract and server-provided restriction reason.
        if(restricted(data))return null;
        JSONObject channel=data.optJSONObject("channel");
        if(channel!=null){
            String cid=channel.optString("id");
            if(cid.matches("(?:ch)?[1-9][0-9]{0,19}"))
                return cid.startsWith("ch")?cid:"ch"+cid;
            // A declared but malformed channel must not be turned into a different user route.
            return null;
        }
        if(data.has("channel")&&!data.isNull("channel"))return null;
        JSONObject user=data.optJSONObject("owner");
        if(user==null)return null;
        String uid=user.optString("id");
        return uid.matches("[1-9][0-9]{0,19}")?"u:"+uid:null;
    }
    private static boolean restricted(JSONObject data){
        if(data==null)return true;
        JSONObject video=data.optJSONObject("video");
        return video==null || PaidVideos.watchRequired(data)
                || (!data.isNull("reasonCode") && !data.optString("reasonCode","").isEmpty())
                || video.optBoolean("isPrivate") || video.optBoolean("isDeleted")
                || video.optBoolean("isAuthenticationRequired") || video.optBoolean("isHarmful");
    }
    @Override public void run() {
        if(Looper.myLooper()==Looper.getMainLooper()){ deliver(); return; }
        if(task.cancelled())return;
        try{
            // The existing public guest GET (not an authenticated playback request).
            JSONObject data=VideoMetadata192.watch(videoId,task);
            JSONObject video=data==null?null:data.optJSONObject("video");
            if(video!=null && validId(video.optString("id")) && DetailData.matchesWatch(data,videoId)){
                result=creator(videoId,data);
                // Missing creator metadata is distinct from a malformed creator identifier.
                fallback=result==null&&(restricted(data)||(data.isNull("owner")&&data.isNull("channel")));
            }
        }catch(Exception e){
            // Guest access denial may require the existing native authenticated route.
            // A timeout, rate limit or bad/mismatched payload must not start another query.
            if(e instanceof IOException){
                String message=e.getMessage();
                fallback="HTTP 401".equals(message)||"HTTP 403".equals(message);
            }
        }catch(LinkageError ignored){}
        if(!task.cancelled())MultiTabs227.MAIN.post(this);
    }
    private void deliver(){
        Activity a=owner.get();
        boolean accepted=false;
        try{
            accepted=current(a);
            if(!accepted){finish();return;}
            String route=result;
            boolean nativeRoute=fallback && route==null && SessionCookies194.hasSession257(a);
            // Remove the loading UI and lifecycle listener before dispatching navigation.
            finish();
            if(!foreground(a)||SessionCookies194.generation314(a)!=epoch)return;
            if(route!=null){
                prune(epoch,SystemClock.elapsedRealtime());
                CREATOR.put(videoId,route);
                if(!UploaderMenu277.openResolved314(a,route))UploaderMenu277.unavailable(a);
            }else if(nativeRoute)UploaderMenu277.legacyOpen314(a,videoId,epoch);
            else UploaderMenu277.unavailable(a);
        }catch(RuntimeException|LinkageError ex){
            finish();
            if(accepted&&foreground(a))UploaderMenu277.unavailable(a);
        }
    }
    private void finish(){
        if(active==this)active=null;
        task.cancel();
        Application registration=app;
        app=null;
        if(registration!=null){
            try{registration.unregisterActivityLifecycleCallbacks(this);}
            catch(RuntimeException ignored){}
        }
        AlertDialog d=loading;loading=null;
        if(d!=null){
            try{d.setOnDismissListener(null);d.dismiss();}
            catch(RuntimeException ignored){}
        }
    }
    @Override public void onDismiss(DialogInterface d){finish();}
    @Override public void onActivityPaused(Activity a){if(a==owner.get())finish();}
    @Override public void onActivityStopped(Activity a){if(a==owner.get())finish();}
    @Override public void onActivityDestroyed(Activity a){if(a==owner.get())finish();}
    @Override public void onActivityCreated(Activity a,Bundle state){}
    @Override public void onActivityStarted(Activity a){}
    @Override public void onActivityResumed(Activity a){}
    @Override public void onActivitySaveInstanceState(Activity a,Bundle state){}
}
