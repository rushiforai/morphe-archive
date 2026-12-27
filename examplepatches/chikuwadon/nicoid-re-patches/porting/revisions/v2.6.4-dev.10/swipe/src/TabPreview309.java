package e.e.a;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

/** Static swipe preview only. Never starts a load, measures a hidden page or retains an Activity. */
final class TabPreview309 {
    private static final int COUNT=12;
    private static final long TTL=120000;
    private static final LinkedHashMap<String,Entry> records=new LinkedHashMap<>(16,.75f,true);
    private static SharedPreferences prefs;
    private static long accountEpoch;
    private static final WeakHashMap<Activity,Long> ownerEpoch=new WeakHashMap<>();
    private static final SharedPreferences.OnSharedPreferenceChangeListener auth=new SharedPreferences.OnSharedPreferenceChangeListener(){public void onSharedPreferenceChanged(SharedPreferences p,String k){
        if(k==null||"login_mail".equals(k)||"login_pass".equals(k)||"nologin".equals(k)||"save_cookie".equals(k)||"single_cookie".equals(k)||"user_id".equals(k)||"user_session".equals(k)||"user_session_secure".equals(k)||"nicoid_clear_web_login".equals(k)||"accountType".equals(k)){
            accountEpoch++; clear();
        }
    }};
    static long epoch(Activity a){
        if(prefs==null){
            prefs=PreferenceManager.getDefaultSharedPreferences(a.getApplicationContext());
            prefs.registerOnSharedPreferenceChangeListener(auth);
        }
        return accountEpoch;
    }
    static void observe(Activity a){try{ownerEpoch.put(a,epoch(a));}catch(RuntimeException ex){ownerEpoch.remove(a);}}
    static boolean sameAuth(Activity a){try{Long prior=ownerEpoch.get(a);return prior!=null && prior==epoch(a);}catch(RuntimeException ex){return false;}}
    static final class Entry {
        final WeakReference<Activity> owner;
        final WeakReference<View> view;
        final WeakReference<SavedTabs227.Tab> model;
        final VideoTabHistory248.Entry entry310;
        final String url,item,screen;
        final int type,folder,width,height,first,top,count;
        final long created,epoch,networkEpoch;
        Entry(Activity a,View v,SavedTabs227.Tab t,long now,long authEpoch,long net){
            owner=new WeakReference<>(a);view=new WeakReference<>(v);model=new WeakReference<>(t);
            entry310=TabSwipe310.route(t);
            url=t.url;item=t.item;screen=t.screen;type=t.type;folder=t.folder;
            width=v.getWidth();height=v.getHeight();created=now;epoch=authEpoch;networkEpoch=net;
            ListView list=findList(v,0);
            first=list==null?0:list.getFirstVisiblePosition();
            View child=list==null?null:list.getChildAt(0);
            top=child!=null?child.getTop():v.getScrollY();
            count=list==null?0:list.getCount();
        }
        boolean route(SavedTabs227.Tab t){
            return TabSwipe310.sameRoute(entry310,TabSwipe310.route(t)) && model.get()==t && Objects.equals(url,t.url)&&Objects.equals(item,t.item)&&
                Objects.equals(screen,t.screen)&&type==t.type&&folder==t.folder;
        }
        boolean live(Activity a,View viewport,SavedTabs227.Tab t,long now,long auth,long net){
            Activity source=owner.get();
            return source!=null&&!source.isDestroyed()&&!source.isFinishing()&&!secure(source)&&
                view.get()!=null && source.getTaskId()==a.getTaskId()&&
                viewport!=null && viewport.getWidth()==width&&viewport.getHeight()==height &&
                route(t)&&epoch==auth&&networkEpoch==net&&now>=created&&now-created<TTL;
        }
        boolean unchanged(Activity a,View v,SavedTabs227.Tab t,long now,long auth,long net){
            if(owner.get()!=a || view.get()!=v || !live(a,v,t,now,auth,net)||now-created>16)return false;
            ListView list=findList(v,0);
            View child=list==null?null:list.getChildAt(0);
            return first==(list==null?0:list.getFirstVisiblePosition())&&
              top==(child==null?v.getScrollY():child.getTop())&&count==(list==null?0:list.getCount());
        }
    }
    static void clear(){records.clear();TabPreview235.CACHE.evictAll();}
    static void forget(String id){records.remove(id);TabPreview235.CACHE.remove(id);}
    static void destroy(MultiTabs227.Host host){
        ownerEpoch.remove(host.a);
        Iterator<Map.Entry<String,Entry>> it=records.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<String,Entry> e=it.next(); Activity owner=e.getValue().owner.get();
            if(owner==null||owner==host.a){TabPreview235.CACHE.remove(e.getKey());it.remove();}
        }
    }
    private static boolean enabled(Activity a){
        return a!=null && !a.isDestroyed()&&!a.isFinishing()&&MultiTabs227.enabled()&&
               PreferenceManager.getDefaultSharedPreferences(a).getBoolean("tab_swipe_animation",true);
    }
    private static boolean secure(Activity a){
        Window w=a.getWindow();return w==null||(w.getAttributes().flags&WindowManager.LayoutParams.FLAG_SECURE)!=0;
    }
    private static ListView findList(View v,int depth){
        if(v instanceof ListView)return (ListView)v;
        if(depth>=12||!(v instanceof ViewGroup))return null;
        ViewGroup group=(ViewGroup)v;
        for(int i=0,n=Math.min(group.getChildCount(),48);i<n;i++){
            ListView l=findList(group.getChildAt(i),depth+1);if(l!=null&&l.isShown())return l;
        }return null;
    }
    private static boolean safeTree(View v,int depth,int[] budget){
        if(v==null)return false;
        if(!v.isShown())return true;
        if(--budget[0]<0||depth>16||v instanceof SurfaceView||v instanceof TextureView||v instanceof android.webkit.WebView)return false;
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)if(!safeTree(g.getChildAt(i),depth+1,budget))return false;
        }return true;
    }
    private static boolean validHost(MultiTabs227.Host h,SavedTabs227.Tab tab,View v){
        return h!=null&&enabled(h.a)&&!secure(h.a)&&sameAuth(h.a)&&tab!=null&&tab.id!=null&&
               v!=null&&
               v.isAttachedToWindow() && v.isShown()&&v.getWidth()>0&&v.getHeight()>0&&
               !v.isLayoutRequested()&&v.getWindowVisibility()==View.VISIBLE;
    }
    private static View current(MultiTabs227.Host h){
        if(h.current==null)return h.body;
        try {return (View)MultiTabs227.invoke(h.current,"V",new Class<?>[0],new Object[0]);}
        catch(Exception e){return null;}
    }
    /** Tap away from visible content; no delayed bitmap on each bar update. */
    static void departure(MultiTabs227.Host h){
        if(h==null||!enabled(h.a)||TabPager233.states.containsKey(h.a))return;
        try { capture(h,current(h)); } catch(RuntimeException ignored){}
    }
    static Bitmap capture(MultiTabs227.Host h,View v){
        if(h==null)return null;
        try{
            SavedTabs227.Tab tab=MultiTabs227.data().find(h.currentId);
            if(TabSwipe310.video(tab))return null;
            return captureChecked(h,tab,v);
        }catch(RuntimeException ignored){return null;}
    }
    static void park(MultiTabs227.Host h){
        if(h!=null&&!TabPager233.states.containsKey(h.a))VideoTabInlineController248.rememberInfo310(h);
    }
    // An outgoing information column can own parked children. Reject media/WebView anywhere,
    // even behind a GONE ancestor, rather than sampling a transitioning/disappearing child.
    static boolean staticColumn(View v,int depth,int[] budget){
        if(v==null||--budget[0]<0||depth>16||v instanceof SurfaceView||v instanceof TextureView||
           v instanceof android.webkit.WebView||v.getAnimation()!=null)return false;
        if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++)if(!staticColumn(g.getChildAt(i),depth+1,budget))return false;
        }
        return true;
    }
    /** Called only for an actually mounted ready INFO tab, never from an arbitrary player subtree. */
    static void rememberInfo(MultiTabs227.Host h,SavedTabs227.Tab tab,View v){
        if(h==null||!TabSwipe310.info(tab)||MultiTabs227.data().find(h.currentId)!=tab)return;
        if(!validHost(h,tab,v)||!staticColumn(v,0,new int[]{1024})){forget(tab.id);return;}
        captureChecked(h,tab,v);
    }
    private static Bitmap captureChecked(MultiTabs227.Host h,SavedTabs227.Tab tab,View v){
        try{
            if(!validHost(h,tab,v)||!ExpressiveMotion264.startEnabled(v))return null;
            long auth=epoch(h.a),now=SystemClock.uptimeMillis(),net=PageCache.epoch251();
            Entry e=records.get(tab.id);
            Bitmap bitmap=TabPreview235.CACHE.get(tab.id);
            if(!safeTree(v,0,new int[]{1024})){forget(tab.id);return null;}
            if(bitmap!=null&&!bitmap.isRecycled()&&e!=null&&e.unchanged(h.a,v,tab,now,auth,net))return bitmap;
            forget(tab.id);
            bitmap=TabFrame220.snapshot(v);
            if(bitmap==null)return null;
            records.put(tab.id,new Entry(h.a,v,tab,now,auth,net));
            TabPreview235.CACHE.put(tab.id,bitmap);
            while(records.size()>COUNT)forget(records.keySet().iterator().next());
            return bitmap;
        }catch(RuntimeException ignored){return null;}
    }
    static Bitmap get(MultiTabs227.Host h,SavedTabs227.Tab t,View viewport){
        if(h==null||t==null||!enabled(h.a)||secure(h.a)||!sameAuth(h.a))return null;
        try{
            Entry e=records.get(t.id);Bitmap b=TabPreview235.CACHE.get(t.id);
            if(e==null||b==null||b.isRecycled()||!e.live(h.a,viewport,t,SystemClock.uptimeMillis(),epoch(h.a),PageCache.epoch251())){
                forget(t.id);return null;
            }
            return b;
        }catch(RuntimeException ignored){return null;}
    }
}
