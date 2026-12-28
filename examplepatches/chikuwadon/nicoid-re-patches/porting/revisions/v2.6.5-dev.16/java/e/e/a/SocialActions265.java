package e.e.a;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import org.json.JSONObject;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.ExecutorService;

/** One committed mutation per account/target, with weak UI bindings and request-scoped epochs.
 * Existing endpoints, cookie policy, HTTP status checks, and statistics owner are reused. */
final class SocialActions265 {
    private static final int LIKE=25,FOLLOW=26;
    private static final Handler ui=new Handler(Looper.getMainLooper());
    private static final Map<Button,Binding> bound=new WeakHashMap<>();
    private static final Map<String,Operation> pending=new HashMap<>();
    // Only actual social requests are enrolled. Other VideoDetails/ModernPosting callers do
    // not read settings or change authorization as a consequence of this guard.
    private static final Map<NetworkTask,Long> taskEpoch=Collections.synchronizedMap(new WeakHashMap<NetworkTask,Long>());
    private SocialActions265(){}
    static final class Binding implements View.OnAttachStateChangeListener {
        final WeakReference<Button> view;final WeakReference<View> root;final WeakReference<Bundle> bundle;
        final long epoch;final String id,key;final boolean like,channel;
        boolean known,value,retry;NetworkTask check;WeakReference<TextView> stats;long[] counts;
        Binding(Button b,View root,Bundle data,String id,boolean like,boolean channel,long epoch){
            view=new WeakReference<>(b);this.root=new WeakReference<>(root);bundle=new WeakReference<>(data);
            this.id=id;this.epoch=epoch;this.like=like;this.channel=channel;key=epoch+":"+(like?"like:":channel?"channel:":"user:")+id;
        }
        @Override public void onViewDetachedFromWindow(View view) {
            // Preserve the original NetworkTask scope for follow. The executor always drains
            // the ticket even if cancellation happened before worker entry, so no pending key
            // can disappear early (or remain forever when a cancelled future never executes).
            if(check!=null){check.cancel();check=null;retry=true;}
            Operation op=pending.get(key);
            if(op!=null&&op.owner==this&&op.task!=null){op.task.cancel();retry=true;}
            IconMotion265.stop(view);
        }
        @Override public void onViewAttachedToWindow(View ignored) {
            Button b=view.get();if(b==null||!live(this))return;
            if(!valid(this)){stale(b);return;}
            if(like&&modelOwned(this)){
                IconMotion265.baseline(b,LIKE,value?1:0);
                updateStatistics(this);
            }else if(!like){
                IconMotion265.baseline(b,FOLLOW,value?1:0);
                if(retry&&check==null)showRetry(this);
            }
        }
    }
    static final class Operation {
        final Binding owner;final boolean target;final NetworkTask task;
        Operation(Binding a){owner=a;target=!a.value;task=a.like?null:new NetworkTask();}
    }
    private static boolean live(Binding a){
        Button b=a.view.get();return b!=null&&bound.get(b)==a;
    }
    private static boolean valid(Binding a){return live(a)&&SessionCookies194.same314(a.epoch);}
    private static boolean ownerVisible(Binding a){
        Button b=a.view.get();if(b==null||!b.isAttachedToWindow()||!b.isShown()||b.getWindowVisibility()!=View.VISIBLE)return false;
        if(!a.like)return true;
        View r=a.root.get();return r!=null&&r.isAttachedToWindow()&&r.findViewWithTag("nicoid_like")==b;
    }
    private static boolean modelOwned(Binding a) {
        if(!live(a))return false;
        if(!a.like)return true;
        View r=a.root.get();Button b=a.view.get();Bundle data=a.bundle.get();
        return r!=null&&b!=null&&data!=null&&r.findViewWithTag("nicoid_like")==b
            &&a.id.equals(VideoExtras.idFrom(data));
    }
    private static String tr(Context c,String ja,String en,String zh){return PanelUi.tr(c,ja,en,zh);}
    private static void message(Button b,String text,int longness){
        if(b!=null&&b.isAttachedToWindow()&&b.isShown()&&b.getWindowVisibility()==View.VISIBLE)FeedbackHud219.makeText(b.getContext(),text,longness).show();
    }
    private static void stale(Button b){
        if(b!=null){IconMotion265.stop(b);b.setEnabled(false);
            message(b,tr(b.getContext(),"ログイン状態が変更されました。画面を開き直してください","Sign-in changed. Reopen this page.","登入狀態已變更，請重新開啟頁面。"),0);}
    }
    private static void put(Button b,Binding a,Binding old){
        if(old!=null){
            if(old.check!=null)old.check.cancel();
            Operation op=pending.get(old.key);if(op!=null&&op.owner==old&&op.task!=null)op.task.cancel();
            b.removeOnAttachStateChangeListener(old);
        }
        bound.put(b,a);b.addOnAttachStateChangeListener(a);
    }
    private static void likeLabel(Button b,boolean value){
        String text=FeedbackFixes.tr("いいね");
        b.setContentDescription(value?text+" ✓":text);
    }
    private static void readLike(Binding a){
        Bundle b=a.bundle.get();
        if(b==null)return;
        a.value=LikeState219.readBoolean(b,"nicoid_liked",false);
        a.known=LikeState219.readBoolean(b,"nicoid_like_known",false);
    }
    static void bindLike(Button b,Bundle data,View root,String id) {
        if(b==null||data==null||root==null||id==null)return;
        long e=SessionCookies194.generation314(b.getContext());Binding old=bound.get(b);
        if(old!=null&&old.bundle.get()==data&&old.root.get()==root&&old.epoch==e&&old.id.equals(id)){
            boolean was=old.value;readLike(old);
            if(was!=old.value){IconMotion265.baseline(b,LIKE,old.value?1:0);VideoExtras.style(b,old.value);likeLabel(b,old.value);updateStatistics(old);}
            return;
        }
        Binding a=new Binding(b,root,data,id,true,false,e);readLike(a);
        put(b,a,old);
        if(old!=null)b.setEnabled(true);
        IconMotion265.baseline(b,LIKE,a.value?1:0);likeLabel(b,a.value);
    }
    static void like(Button b,Bundle data,View root,String id) {
        if(b==null||!b.isEnabled()||!b.isAttachedToWindow())return;
        Binding a=bound.get(b);
        if(a==null||!a.like||a.bundle.get()!=data||a.root.get()!=root||!a.id.equals(id)||!modelOwned(a))return;
        if(!valid(a)){stale(b);return;}
        readLike(a);
        String cookie;
        try{cookie=VideoExtras.cookie();}
        catch(Exception ex){FeedbackFixes.log(ex);fail(a);return;}
        if(cookie==null||!cookie.contains("user_session=")){
            message(b,FeedbackFixes.tr("いいねするにはログインしてください"),1);return;
        }
        if(!valid(a)){stale(b);return;}
        dispatch(a,cookie,VideoExtras.workers);
    }
    static void follow(Button b,String id,JSONObject data,boolean channel,ExecutorService worker) {
        if(b==null||id==null||data==null)return;
        long e=SessionCookies194.generation314(b.getContext());
        Binding old=bound.get(b);
        Binding a=new Binding(b,null,null,id,false,channel,e);
        JSONObject viewer=data.optJSONObject("viewer"), follow=viewer==null?null:viewer.optJSONObject("follow");
        a.value=channel?follow!=null&&follow.optBoolean("isBookmarked",false):data.optBoolean("isFollowing",false);
        boolean knownChannel=channel&&follow!=null&&follow.opt("isBookmarked") instanceof Boolean;
        a.known=knownChannel;
        put(b,a,old);renderFollow(a,false);b.setEnabled(knownChannel);
        b.setOnClickListener(v->{
            if(!b.isEnabled()||!b.isAttachedToWindow()||!live(a))return;
            if(!valid(a)){stale(b);return;}
            if(a.retry){a.retry=false;check(a,worker);return;}
            String cookie=VideoDetails.cookie();
            if(cookie==null||!cookie.contains("user_session=")){
                message(b,tr(b.getContext(),"ログインが必要です","Sign in required","請先登入"),0);return;
            }
            if(!valid(a)){stale(b);return;}
            dispatch(a,null,worker);
        });
        PressFeedback.apply(b);
        if(!knownChannel)check(a,worker);
    }
    private static String url(Binding a) {
        return a.channel?"https://public-api.ch.nicovideo.jp/v1/user/followees/channel/"+a.id:
                "https://user-follow-api.nicovideo.jp/v1/user/followees/niconico-users/"+a.id+".json";
    }
    private static void check(Binding a,ExecutorService worker) {
        Button b=a.view.get();if(b==null||!valid(a))return;
        NetworkTask t=new NetworkTask();a.check=t;b.setEnabled(false);taskEpoch.put(t,a.epoch);
        try {worker.execute(()->{
            boolean ok=false,value=false;
            try {
                requireEpoch(t);
                JSONObject response=VideoDetails.request(url(a),"GET",true,t).optJSONObject("data");
                if(response==null)throw new IOException();
                String field=response.has("following")?"following":a.channel&&response.has("isBookmarked")?"isBookmarked":a.channel&&response.has("isFollowing")?"isFollowing":null;
                if(field==null||!(response.opt(field) instanceof Boolean))throw new IOException();
                value=response.optBoolean(field);ok=true;
            } catch(Exception ignored){}
            final boolean done=ok,result=value;
            ui.post(()->finishCheck(a,t,done,result));
        });} catch(RuntimeException rejected){finishCheck(a,t,false,false);}
    }
    private static void finishCheck(Binding a,NetworkTask t,boolean ok,boolean result) {
        taskEpoch.remove(t);
        if(!live(a)||a.check!=t)return;a.check=null;Button b=a.view.get();if(b==null)return;
        if(!valid(a)){stale(b);return;}
        if(ok){a.known=true;a.value=result;renderFollow(a,false);}
        else {showRetry(a);return;}
        b.setEnabled(true);
    }
    private static void showRetry(Binding a){
        Button b=a.view.get();if(b==null)return;
        a.retry=true;String retry=tr(b.getContext(),"再試行","Retry","重試");
        b.setText(retry);b.setContentDescription(retry);
        b.setEnabled(!pending.containsKey(a.key));
    }
    static void requireEpoch(NetworkTask task) throws IOException {
        if(task==null)return;Long e=taskEpoch.get(task);
        if(e!=null&&(task.cancelled()||!SessionCookies194.same314(e)))throw new IOException("Session changed or cancelled");
    }
    private static void dispatch(Binding a,String cookie,ExecutorService worker){
        Button b=a.view.get();
        if(b==null||!valid(a)||!modelOwned(a)||pending.containsKey(a.key))return;
        Operation op=new Operation(a);pending.put(a.key,op);
        if(op.task!=null)taskEpoch.put(op.task,a.epoch);
        IconMotion265.pulse(b,a.like?LIKE:FOLLOW,0);
        b.setEnabled(false);
        try{worker.execute(()->work(op,cookie));}catch(RuntimeException rejected){finish(op,null,false);}
    }
    private static void work(Operation op,String cookie){
        Binding a=op.owner;JSONObject result=null;boolean ok=false;
        try{
            if(!SessionCookies194.same314(a.epoch))throw new IOException("Session changed");
            if(op.task!=null)requireEpoch(op.task);
            if(a.like)result=VideoExtras.request(a.id,op.target?"POST":"DELETE",cookie);
            else if(a.channel){
                JSONObject p=new JSONObject().put("channelId",Long.parseLong(a.id)).put("mode",op.target?"add":"delete");
                result=ModernPosting.jsonPost("https://public-api.ch.nicovideo.jp/v1/user/follow",p,op.task);
            } else result=VideoDetails.request(url(a),op.target?"POST":"DELETE",true,op.task);
            ok=true;
        }catch(Exception ignored){}
        final JSONObject receipt=result;final boolean done=ok;ui.post(()->finish(op,receipt,done));
    }
    private static void finish(Operation op,JSONObject response,boolean ok){
        Binding a=op.owner;if(pending.get(a.key)!=op)return;pending.remove(a.key);
        boolean cancelled=op.task!=null&&op.task.cancelled();
        if(op.task!=null)taskEpoch.remove(op.task);
        if(!SessionCookies194.same314(a.epoch)){if(live(a))stale(a.view.get());return;}
        // If another screen bound the same target before completion, publish the actual state
        // to it as well, but never touch a differently bound/recycled view or other epoch.
        ArrayList<Binding> list=new ArrayList<>();
        for(Binding b:bound.values())if(b!=null&&b.key.equals(a.key)&&valid(b)&&modelOwned(b))list.add(b);
        if(cancelled){
            // Cancellation may race a server-side commit: do not claim success, nor allow
            // a stale inverse action. Reuse the status check before a later mutation.
            for(Binding b:list){if(b.check!=null){b.check.cancel();b.check=null;}showRetry(b);}
            return;
        }
        IdentityHashMap<Bundle,Boolean> updated=new IdentityHashMap<>();
        if(ok)for(Binding b:list){
            if(b.like){Bundle data=b.bundle.get();if(data!=null&&updated.put(data,Boolean.TRUE)==null)updateLike(data,op.target);}
            b.known=true;b.value=op.target;
            // Make the validated source/duplicate actionable before the shared confirmed
            // motion starts. Callback runs on the main thread, so no intermediate click can occur.
            Button v=b.view.get();if(v!=null)v.setEnabled(true);
            if(b.like)renderLike(b,true);else{
                if(b.check!=null){b.check.cancel();b.check=null;}
                b.retry=false;renderFollow(b,true);
            }
        }
        Button source=a.view.get();
        if(live(a)&&source!=null&&modelOwned(a)){
            source.setEnabled(true);
            if(!ok)fail(a);
            else if(a.like&&op.target&&response!=null&&ownerVisible(a)){
                JSONObject d=response.optJSONObject("data");String thanks=d==null?"":d.optString("thanksMessage","");
                if(!thanks.isEmpty())message(source,thanks,1);
            }
        }
    }
    private static void updateLike(Bundle data,boolean value){
        // Read current bundle provenance, not a stale binding snapshot: a refreshed
        // watch or two bindings sharing a bundle may have updated it meanwhile.
        boolean known=LikeState219.readBoolean(data,"nicoid_like_known",false), old=LikeState219.readBoolean(data,"nicoid_liked",false);
        if(known&&old!=value&&data.containsKey("likeCount")){
            long n=count(data,"likeCount");
            if(n>=0){
                n=value?(n==Long.MAX_VALUE?n:n+1):Math.max(0,n-1);
                data.putString("likeCount",Long.toString(n));
            }
        }
        data.putBoolean("nicoid_liked",value);data.putBoolean("nicoid_like_known",true);
    }
    private static void renderLike(Binding a,boolean transition){
        Button b=a.view.get();if(b==null)return;Bundle data=a.bundle.get();View r=a.root.get();
        if(transition&&ownerVisible(a))IconMotion265.state(b,LIKE,a.value?1:0);
        else IconMotion265.baseline(b,LIKE,a.value?1:0);
        VideoExtras.style(b,a.value);likeLabel(b,a.value);
        updateStatistics(a);
    }
    /** Existing programmatic information page uses a sibling stats label, not the native ID. */
    static void attachStatistics(View parent,TextView text,long[] values) {
        View v=parent.findViewWithTag("nicoid_like");if(!(v instanceof Button))return;
        Binding a=bound.get((Button)v);View root=a==null?null:a.root.get();
        if(a==null||!a.like||root==null||root.getParent()!=parent||values.length!=4)return;
        a.stats=new WeakReference<>(text);a.counts=values.clone();
    }
    private static void updateStatistics(Binding a){
        View r=a.root.get();Bundle data=a.bundle.get();
        if(r==null||data==null||!r.isAttachedToWindow()||!modelOwned(a))return;
        // Do not re-enter the complete metadata loader (which can recapture an older JSON
        // snapshot or issue an unrelated owner request). Use the original statistic renderer.
        TextView inline=a.stats==null?null:a.stats.get();
        if(inline!=null&&a.counts!=null&&inline.getParent()==r.getParent()){
            try {
                long n=Long.parseLong(data.getString("likeCount"));if(n<0||a.counts[2]<0)return;
                a.counts[2]=n;VideoCounts.render(inline,a.counts);
            }catch(NumberFormatException ignored){}
            return;
        }
        View v=r.findViewById(0x7f080193);
        if(v instanceof TextView){
            // Same keys, grouping validator, unknown sentinel and nonnegative rule
            // as VideoInfoCounts.read; avoid a new reflection or whole-page load.
            long[] values=new long[]{count(data,"viewCount"),count(data,"commentCount"),count(data,"likeCount"),count(data,"mylistCount")};
            if(values[0]>=0&&values[1]>=0&&values[3]>=0)VideoCounts.render((TextView)v,values);
        }
    }
    private static long count(Bundle data,String key){
        try{String v=data.getString(key);if(v!=null&&VideoCountRules.validGrouping(v))return Math.max(-1,Long.parseLong(v.replace(",","")));}
        catch(NumberFormatException ignored){}
        return -1;
    }
    private static void renderFollow(Binding a,boolean transition) {
        Button b=a.view.get();if(b==null)return;
        if(transition&&ownerVisible(a))IconMotion265.state(b,FOLLOW,a.value?1:0);
        else IconMotion265.baseline(b,FOLLOW,a.value?1:0);
        Context c=b.getContext();String label=a.value?tr(c,"フォロー中","Following","追蹤中"):tr(c,"フォロー","Follow","追蹤");
        VideoDetails.label(b,label,a.value);
    }
    private static void fail(Binding a){
        Button b=a.view.get();if(b==null||!ownerVisible(a))return;
        String s=a.like?FeedbackFixes.tr("いいねの変更に失敗しました。ログインと通信状況を確認してください。"):
                tr(b.getContext(),"フォローの変更に失敗しました","Unable to change follow status","無法變更追蹤狀態");
        message(b,s,a.like?1:0);
    }
}
