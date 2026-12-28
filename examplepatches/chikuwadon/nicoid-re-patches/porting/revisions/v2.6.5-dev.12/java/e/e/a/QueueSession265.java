package e.e.a;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.WeakHashMap;

/** Main-thread adapter. A carrier serializes order for stock transport; the original playlist is never edited. */
final class QueueSession265 {
    static final int UNMANAGED=-3;
    static final class State {
        final SessionOrder265 order=new SessionOrder265();
        WeakReference<Object> owner=new WeakReference<Object>(null);
        WeakReference<Object> engine=new WeakReference<Object>(null);
        boolean popup,wrap,playing,enabled;
        long ownerEpoch,selected,deadline;
        ArrayList projection; long projectionVersion=-1,d5Version=-1;WeakReference<Object> d5Projection=new WeakReference<Object>(null);
        ArrayList<String> sourceIds;
        WeakReference<ArrayList> source=new WeakReference<ArrayList>(null);
        WeakReference<Object> page=new WeakReference<Object>(null);
    }
    static final class Trip {
        final State s;final SessionOrder265.Item item;final long epoch;
        Trip(State state,SessionOrder265.Item i){this(state,i,state.order.playEpoch());}Trip(State state,SessionOrder265.Item i,long ep){s=state;item=i;epoch=ep;}
    }
    private static final String TRIP="nicoid_session_265";
    private static final WeakHashMap<Object,Trip> incoming=new WeakHashMap<Object,Trip>();
    private static final Handler main=new Handler(Looper.getMainLooper());
    private static State current;
    private static final WeakHashMap<Object,State> owners=new WeakHashMap<Object,State>();
    private static final WeakHashMap<Object,Trip> tabs=new WeakHashMap<Object,Trip>(),plans=new WeakHashMap<Object,Trip>();
    private static final class Flight{
        final WeakReference<State> state;final WeakReference<SessionOrder265.Item> claim;final boolean claimed;final long epoch,occ;
        Flight(Trip t){state=new WeakReference<State>(t.s);claim=new WeakReference<SessionOrder265.Item>(t.item);claimed=t.item!=null;epoch=t.epoch;occ=t.item==null?0:t.item.occurrence;}
        Trip resolve(){State s=state.get();if(s==null)return null;SessionOrder265.Item i=claim.get();if(claimed&&i==null){if(s.order.current()!=occ||s.order.playEpoch()!=epoch+1)return null;return new Trip(s,null);}return new Trip(s,i,epoch);}
    }
    private static final LinkedHashMap<String,Flight> flights=new LinkedHashMap<String,Flight>();
    private static final int LIMIT=32;
    static State displayed(){return current;}
    static boolean editable(State s){return s!=null&&s==current&&s.order.pending()==null;}
    static boolean belongs(State s,Object o){return s!=null&&o!=null&&s.owner.get()==o;}
    static void remember(String key,Trip t){flights.put(key,new Flight(t));if(flights.size()>LIMIT)flights.remove(flights.keySet().iterator().next());}
    static Trip lookup(String key){Flight f=flights.get(key);return f==null?null:f.resolve();}
    static void castVisible(State s){current=s;publish(s,false);}
    static Object field(Object o,String f){try{return TabPlayback110.get(o,f);}catch(Exception e){return null;}}
    static void field(Object o,String f,Object v){try{TabPlayback110.set(o,f,v);}catch(Exception e){throw new IllegalStateException(f,e);}}
    static int number(Object v){return v instanceof Number?((Number)v).intValue():-1;}
    static String id(Object row){if(!(row instanceof x1)||Boolean.TRUE.equals(field(row,"j")))return null;String v=ManualQueue119.id(row);return VideoTabHistory248.isVideoId(v)?v:null;}
    static ArrayList<String> ids(ArrayList rows){ArrayList<String> ids=new ArrayList<String>(rows.size());for(Object r:rows)ids.add(id(r));return ids;}
    static String title(SessionOrder265.Item i){String t=ListActions.value(i.row,"title");return t==null||t.isEmpty()?i.video:t;}
    static Object tab(Object o,boolean pop){if(pop)return null; Object hold=TabKeepD7.owner(o);if(hold!=null)return hold;Object a=field(o,"A1");return a instanceof Activity?VideoTabInlineController248.ownerD5((Activity)a,o):null;}
    static ArrayList projection(State s){
        if(s.projectionVersion!=s.order.orderVersion()){ArrayList a=new ArrayList(s.order.size());for(int i=0;i<s.order.size();i++)a.add(s.order.item(i).row);s.projection=a;s.projectionVersion=s.order.orderVersion();}
        return s.projection;
    }
    static void carry(Object o,Intent intent){
        State s=owners.get(o);if(intent==null||!belongs(s,o)||s.order.pending()!=null)return;
        String dest=intent.getStringExtra("url");if(dest==null)dest=intent.getDataString();
        if(dest!=null&&!s.order.currentVideo().equals(HistoryRules.id(dest)))return;
        String k=java.util.UUID.randomUUID().toString();remember(k,new Trip(s,null));intent.putExtra(TRIP,k);
    }
    static void copy(Intent from,Bundle to){if(from!=null&&to!=null&&from.hasExtra(TRIP))to.putString(TRIP,from.getStringExtra(TRIP));}
    static void arriving(Object o,Bundle b){if(o!=null&&b!=null){Trip t=lookup(b.getString(TRIP));if(t!=null)incoming.put(o,t);else incoming.remove(o);}}
    static void arrivingService(Object o,Intent i){arriving(o,i==null?null:i.getExtras());}
    static void prepared(Object o,boolean pop){
        if(o==null || TabKeepD7.retired(o))return;
        String vid=HistoryRules.id(String.valueOf(field(o,pop?"f":"b0")));if(!VideoTabHistory248.isVideoId(vid))return;
        if(CastQueue265.active(current)&&vid.equals(current.order.currentVideo())&&!pop&&CastControls218.current(o)){owners.put(o,current);return;}
        State old=owners.get(o); Object tab=tab(o,pop);
        PlaylistQueueD6.Frame frame=(PlaylistQueueD6.Frame)PlaylistQueueD6.owners.get(o);
        Trip t=incoming.remove(o);if(t==null&&frame!=null)t=lookup(frame.key);
        if(t==null&&tab!=null)t=tabs.get(tab);
        State s=null;
        if(t!=null && t.item!=null && vid.equals(t.item.video) && t.s.order.pending()==t.item){
            if(t.s.order.accept(t.s.order.generation(),t.item))s=t.s;
        } else if(t!=null && vid.equals(t.s.order.currentVideo()) && ((t.item==null&&t.epoch==t.s.order.playEpoch())||(t.item!=null&&t.epoch+1==t.s.order.playEpoch()&&t.item.occurrence==t.s.order.current())))s=t.s;
        else if(t!=null&&t.item!=null&&vid.equals(t.item.video))return; // late completion of a replaced/rejected trip
        if(s==null && belongs(old,o) && vid.equals(old.order.currentVideo()))s=old;
        if(s==null && old!=null && !belongs(old,o))return;
        if(s==null){
            s=new State(); Object raw=field(o,pop?"O":"C1"); int at=number(field(o,pop?"P":"D1"));
            ArrayList rows=raw instanceof ArrayList?(ArrayList)raw:null;
            if(frame!=null){rows=frame.rows;at=frame.at;}
            PlaylistTabD5.Session p=(PlaylistTabD5.Session)PlaylistTabD5.pages.get(o);
            if(p!=null && p.more && p.at>=0 && p.at<p.ids.size() && vid.equals(p.ids.get(p.at))){
                rows=new ArrayList(p.ids.size()); for(int i=0;i<p.ids.size();i++)rows.add(PlaylistQueueD6.row("https://www.nicovideo.jp/watch/"+p.ids.get(i),(String)p.titles.get(i)));at=p.at;
            }
            s.enabled=Boolean.TRUE.equals(field(o,pop?"j0":"U0")) || (p!=null && p.more) || (frame!=null&&frame.rows!=null);
            if(rows==null || !s.enabled || at<0 || at>=rows.size() || !vid.equals(id(rows.get(at)))){
                rows=new ArrayList(1);rows.add(PlaylistQueueD6.row("https://www.nicovideo.jp/watch/"+vid,vid));at=0;
            }
            s.wrap=s.enabled && p==null && frame==null && rows.size()>1;
            ArrayList<String> captured=ids(rows);s.order.start(rows,captured,at,false);
            if(rows==raw && frame==null && p==null){s.source=new WeakReference<ArrayList>(rows);s.sourceIds=captured;}
            // Before the first player is attached manual items can be staged by the existing menu.
            if(!ManualQueue119.pending.isEmpty()){
                for(Object item:new ArrayList(ManualQueue119.pending))s.order.add(item,id(item),false);
                ManualQueue119.pending.clear();s.enabled|=s.order.size()>1;
            }
        }
        bind(s,o,pop,tab);
        if(s.enabled && !Boolean.TRUE.equals(field(o,pop?"j0":"U0")))enabled(s);
    }
    static void bind(State s,Object o,boolean pop,Object tab){
        if(o==null||TabKeepD7.retired(o))return;
        s.owner=new WeakReference<Object>(o);s.popup=pop;s.ownerEpoch=s.order.playEpoch();owners.put(o,s);
        s.page=new WeakReference<Object>(tab);
        if(tab!=null)tabs.put(tab,new Trip(s,null));
        Object engine=VideoTabInlineController248.engineD7(field(o,pop?"e":"a0"));
        s.engine=new WeakReference<Object>(engine);
        current=s;s.playing=engine!=null&&((Media3VideoPlayer)engine).isPlaying();
        publish(s,false);QueueDialog265.changed();
    }
    static void publish(State s,boolean stop){if(s==current)PlayingRows265.update(stop?null:s.order.currentVideo(),!stop&&s.playing);}
    static void state(Object e,boolean playing,int playback){
        State s=current;if(s==null||s.engine.get()!=e||CastQueue265.active(s))return;
        boolean p=playing&&playback==3;
        if(playback==1||playback==4){s.playing=false;publish(s,true);QueueDialog265.changed();return;}
        if(s.playing!=p){s.playing=p;publish(s,false);QueueDialog265.changed();}
    }
    static void released(Object e){State s=current;if(s!=null&&s.engine.get()==e&&!CastQueue265.active(s)){s.playing=false;s.engine.clear();publish(s,true);QueueDialog265.changed();}}
    /** Source is mutable: watermark alone cannot distinguish append from refresh/re-sort and growth. */
    static void refill(State s){
        ArrayList src=s.source.get();ArrayList<String> prefix=s.sourceIds;if(prefix==null)return;
        int seen=s.order.sourceRead(),n=src==null?-1:src.size();
        if(n==seen)return;
        if(n>seen && prefix.size()==seen){
            boolean same=true;
            for(int j=0;j<seen;j++){String a=prefix.get(j),b=id(src.get(j));if(!java.util.Objects.equals(a,b)){same=false;break;}}
            if(same){
                ArrayList tail=new ArrayList(src.subList(seen,n));ArrayList<String> suffix=ids(tail);
                if(s.order.appendSource(s.order.generation(),seen,tail,suffix)){prefix.addAll(suffix);return;}
            }
        }
        // Source no longer has the original ordered prefix; preserve all edits and stop this feed.
        s.source.clear();s.sourceIds=null;
    }
    static SessionOrder265.Item reserve(State s,boolean fwd){
        if(s.order.pending()!=null){if(android.os.SystemClock.uptimeMillis()<s.deadline)return null;s.order.reject(s.order.generation(),s.order.pending());}
        refill(s);
        SessionOrder265.Item i;
        if(s.selected!=0){long k=s.selected;s.selected=0;i=s.order.select(s.order.generation(),k);}
        else i=s.order.claim(s.order.generation(),s.ownerEpoch,s.order.current(),fwd,s.wrap);
        if(i!=null){s.deadline=android.os.SystemClock.uptimeMillis()+15000;
            final long gen=s.order.generation();final SessionOrder265.Item ticket=i;
            main.postDelayed(()->{if(s.order.pending()==ticket){s.order.reject(gen,ticket);QueueDialog265.changed();}},15000);
        }
        return i;
    }
    static int move(Object o,boolean fwd,boolean pop){
        State s=owners.get(o);if(s==null)return UNMANAGED;
        if(CastQueue265.active(s)||!belongs(s,o)||TabKeepD7.retired(o))return 0;
        SessionOrder265.Item i=reserve(s,fwd);if(i==null)return s.order.pending()!=null?1:0;
        int index=s.order.find(i.occurrence);Object tab=tab(o,pop);
        if(tab!=null&&!pop){
            Activity a=(Activity)field(o,"A1");Trip ticket=new Trip(s,i);tabs.put(tab,ticket);
            boolean ok=false;
            try {ok=VideoTabInlineController248.advanceD5(a,o,i.video,title(i));}
            finally {if(!ok){s.order.reject(s.order.generation(),i);if(tabs.get(tab)==ticket)tabs.put(tab,new Trip(s,null));}}
            return ok?1:0;
        }
        // The caller's -2 path already owns mode-specific stock Activity/Service handoff and flags.
        ArrayList a=projection(s); PlaylistQueueD6.Frame frame=PlaylistQueueD6.frame(a,index);
        remember(frame.key,new Trip(s,i));PlaylistQueueD6.owners.put(o,frame);
        field(o,pop?"O":"C1",a);field(o,pop?"P":"D1",Integer.valueOf(index+(fwd?-1:1)));
        field(o,pop?"j0":"U0",Boolean.TRUE);return -2;
    }
    static int choose(TabQueueD7.Plan p){
        State s=owners.get(p.old);if(s==null)return UNMANAGED;
        if(!belongs(s,p.old)||s.page.get()!=p.tab||(p.s!=null&&PlaylistTabD5.tabs.get(p.tab)!=p.s))return 0;
        SessionOrder265.Item i=reserve(s,p.forward);if(i==null)return 0;
        p.id=i.video;p.title=title(i);p.rows=projection(s);p.sourceAt=s.order.currentPosition();
        p.continuous=s.enabled;p.slot=s.order.find(i.occurrence);p.manualOwner=false;
        plans.put(p,new Trip(s,i));return 1;
    }
    static void commitProjection(TabQueueD7.Plan p){
        Trip t=plans.get(p);if(t==null||p.s==null||valid(p)!=1)return;
        State s=t.s;
        if(s.d5Version!=s.order.orderVersion()||s.d5Projection.get()!=p.s){p.s.ids.clear();p.s.titles.clear();for(int j=0;j<s.order.size();j++){SessionOrder265.Item e=s.order.item(j);p.s.ids.add(e.video);p.s.titles.add(title(e));}s.d5Version=s.order.orderVersion();s.d5Projection=new WeakReference<Object>(p.s);}
        p.s.at=p.sourceAt;p.s.more=s.enabled;
    }
    static int valid(TabQueueD7.Plan p){
        Trip t=plans.get(p);if(t==null)return UNMANAGED;
        return (p.s==null||PlaylistTabD5.tabs.get(p.tab)==p.s)&&belongs(t.s,p.old)&&t.s.order.pending()==t.item&&t.s.page.get()==p.tab&&t.s.order.find(t.item.occurrence)==p.slot?1:0;
    }
    static void success(TabQueueD7.Plan p){Trip t=plans.remove(p);if(t!=null&&t.s.order.accept(t.s.order.generation(),t.item))bind(t.s,p.fresh,false,p.tab);}
    static void finished(TabQueueD7.Plan p){Trip t=plans.remove(p);if(t!=null)t.s.order.reject(t.s.order.generation(),t.item);}
    static void enabled(State s){
        Object o=s.owner.get();s.enabled=true;if(CastQueue265.active(s)){field(CastQueue265.service(),"G",Boolean.TRUE);return;}if(o==null)return;field(o,s.popup?"j0":"U0",Boolean.TRUE);
    }
    static boolean add(Activity a,Object row,boolean next){
        State s=current;if(s==null||s.owner.get()==null)return false;
        String v=id(row);if(!VideoTabHistory248.isVideoId(v))return true;
        int manual=0,start=s.order.currentPosition();for(int j=Math.max(0,start+1);j<s.order.size();j++)if(s.order.item(j).manual)manual++;
        String msg;if(manual>=500)msg="再生キューは500件までです";
        else{s.order.add(row,v,next);enabled(s);msg="再生キューに追加しました";QueueDialog265.changed();}
        Toast.makeText(a,UiStrings.translate(msg),Toast.LENGTH_SHORT).show();return true;
    }
    static boolean play(State s,long key){
        if(!editable(s))return false;boolean cast=CastQueue265.active(s);Object o=cast?CastQueue265.service():s.owner.get();if(o==null||s.order.find(key)<0)return false;
        s.selected=key;
        try{return Boolean.TRUE.equals(o.getClass().getMethod(cast?"a":s.popup?"c":"k",boolean.class).invoke(o,Boolean.TRUE));}
        catch(ReflectiveOperationException ex){android.util.Log.w("nicoid-queue","Queue selection failed",ex);return false;}finally{s.selected=0;}
    }
    static boolean remove(State s,long key){if(!editable(s)||!s.order.remove(key))return false;QueueDialog265.changed();return true;}
    static boolean reorder(State s,long key,long dst){if(!editable(s)||!s.order.move(key,dst))return false;QueueDialog265.changed();return true;}
}
