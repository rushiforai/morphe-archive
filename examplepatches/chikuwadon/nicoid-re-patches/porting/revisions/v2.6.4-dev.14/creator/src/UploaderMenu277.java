package e.e.a;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import java.lang.ref.WeakReference;
import java.util.UUID;
import org.json.JSONObject;

final class UploaderMenu277 implements Runnable {
    private static final String INFO="com.sauzask.nicoid.NicoidVideoInfoActivity";
    private static final String TOKEN="nicoid_re_open_uploader";
    private static long expires;
    private static String pendingToken,pendingVideo;
    private static long legacyEpoch314,serial314;
    private final WeakReference<Activity> host=null;
    private final String videoId=null;
    static boolean usable(Activity a){return false;}
    static String watchUrl(String id){return null;}
    static Object readField(Object o,String key){return null;}
    static boolean openBundle(Activity a,Bundle b){return false;}
    static boolean openUser(Activity a,String id){return false;}
    static boolean openChannel(Activity a,String id,JSONObject metadata){return false;}
    static String label(android.content.Context c){return null;}
    static void unavailable(Activity a){}
    @Override public void run(){
        Activity a=host.get();
        if(usable(a))UploaderResolve314.start(a,videoId);
    }
    static void invalidateLegacy314(){
        serial314++;pendingToken=null;pendingVideo=null;expires=0;
    }
    static boolean openResolved314(Activity a,String route) {
        if(!usable(a)||route==null)return false;
        if(route.startsWith("u:"))return openUser(a,route.substring(2));
        if(route.matches("ch[0-9]{1,20}"))return openChannel(a,route,null);
        return false;
    }
    static void legacyOpen314(Activity a,String id,long epoch){
        if(!usable(a)||TabRoutes228.foreground.get()!=a||SessionCookies194.generation314(a)!=epoch)return;
        if(!SessionCookies194.hasSession257(a)){unavailable(a);return;}
        invalidateLegacy314();
        legacyEpoch314=epoch;
        pendingToken=UUID.randomUUID().toString();pendingVideo=id;
        expires=SystemClock.elapsedRealtime()+120000L;
        Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse(watchUrl(id)));
        intent.setClassName(a,INFO).putExtra(TOKEN,pendingToken);
        try{a.startActivity(intent);}
        catch(RuntimeException e){invalidateLegacy314();unavailable(a);}
    }
    private static boolean legacyValid314(Activity a,long serial,long epoch){
        return usable(a) && serial314==serial && SystemClock.elapsedRealtime()<=expires
                && SessionCookies194.generation314(a)==epoch;
    }
    static void onDetails(Object fragment,View root){
        if(root==null||fragment==null||pendingToken==null)return;
        if(SystemClock.elapsedRealtime()>expires){invalidateLegacy314();return;}
        Object candidate=readField(fragment,"b0");
        if(!(candidate instanceof Activity))return;
        Activity a=(Activity)candidate;
        if(!INFO.equals(a.getClass().getName()))return;
        Intent i=a.getIntent();
        if(i==null||!watchUrl(pendingVideo).equals(i.getDataString())||
            !pendingToken.equals(i.getStringExtra(TOKEN)))return;
        if(!legacyValid314(a,serial314,legacyEpoch314))return;
        Object value=readField(fragment,"i0");
        if(!(value instanceof Bundle))return;
        Bundle b=(Bundle)value;
        // The existing source route/intent alone is not proof of the decoded response.
        // Never auto-open an unrelated uploader; the native information page remains usable.
        if(!pendingVideo.equals(b.getString("videoId"))){
            invalidateLegacy314();i.removeExtra(TOKEN);return;
        }
        pendingToken=null;pendingVideo=null;
        i.removeExtra(TOKEN);
        root.post(new Deliver(a,b,serial314,legacyEpoch314));
    }
    private static final class Deliver implements Runnable{
        private final WeakReference<Activity> host;
        private final Bundle data;
        private final long serial,epoch;
        Deliver(Activity a,Bundle b,long serial,long epoch){host=new WeakReference<>(a);data=b;this.serial=serial;this.epoch=epoch;}
        @Override public void run(){
            Activity a=host.get();
            if(!legacyValid314(a,serial,epoch)||TabRoutes228.foreground.get()!=a)return;
            if(openBundle(a,data))a.finish();else unavailable(a);
        }
    }
}
