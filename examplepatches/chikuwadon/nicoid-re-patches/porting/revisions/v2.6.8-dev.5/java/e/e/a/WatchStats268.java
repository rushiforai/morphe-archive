package e.e.a;

import android.app.Activity;
import android.content.*;
import android.os.*;
import android.preference.*;
import org.json.*;
import java.util.*;

/** Device-only measured playback time. Queue ownership determines the logical session. */
final class WatchStats268 {
    static final String KEY="nicoid_watch_stats_268", ENABLED="nicoid_watch_stats_enabled_268";
    static final String EMPTY="{\"schema\":1,\"hours\":[]}";
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static SharedPreferences prefs;
    private static WatchTime268 time;
    private static Object owner,logical;
    private static String video,session,creator="",genre="",title="",thumb="",avatar="",lastStored=EMPTY;
    private static long epoch;
    private static boolean live;
    private static final Map<String,Entry> records=new LinkedHashMap<>();
    private static boolean dirty;
    static final class Entry {
        String session,video,day,mode,creator,genre,title="",thumb="",avatar="";int hour;long ms;boolean live;
        Entry(String session,String video,String day,int hour,String mode,boolean live,String creator,String genre,long ms){this.session=session;this.video=video;this.day=day;this.hour=hour;this.mode=mode;this.live=live;this.creator=creator;this.genre=genre;this.ms=ms;}
        String key(){return session+"|"+day+"|"+hour+"|"+mode;}
    }
    private static final Runnable TICK=new Runnable(){public void run(){if(owner!=null){sample();flush();MAIN.postDelayed(this,30000);}}};
    private static long now(){return SystemClock.elapsedRealtime();}
    private static long wall(){return System.currentTimeMillis();}
    private static void init(Context c){
        if(prefs!=null||c==null)return;prefs=LocalNgStore268.prefs(c.getApplicationContext());load(prefs.getString(KEY,EMPTY));time=new WatchTime268(WatchStats268::record,prefs.getBoolean(ENABLED,true));
        prefs.registerOnSharedPreferenceChangeListener(CHANGE);
    }
    private static final SharedPreferences.OnSharedPreferenceChangeListener CHANGE=(p,k)->{
        if(k==null||KEY.equals(k)){String value=p.getString(KEY,EMPTY);if(!value.equals(lastStored))load(value);}
        if(time!=null&&(k==null||ENABLED.equals(k)))time.enabled(p.getBoolean(ENABLED,true),now(),wall());
    };
    private static void load(String raw){try{Map<String,Entry> next=parse(raw);records.clear();records.putAll(next);lastStored=raw;dirty=false;}catch(Exception ignored){}}
    static Map<String,Entry> parse(String raw) throws JSONException{
        JSONObject doc=new JSONObject(raw);if(doc.getInt("schema")!=1)throw new JSONException("schema");JSONArray arr=doc.getJSONArray("hours");Map<String,Entry> map=new LinkedHashMap<>();
        for(int i=0;i<arr.length();i++){JSONObject r=arr.getJSONObject(i);Entry e=new Entry(r.getString("session"),r.getString("video"),r.getString("day"),r.getInt("hour"),r.getString("mode"),r.getBoolean("live"),r.getString("creator"),r.getString("genre"),r.getLong("ms"));if(e.session.isEmpty()||e.video.isEmpty()||!e.day.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")||e.hour<0||e.hour>23||e.ms<=0||map.put(e.key(),e)!=null)throw new JSONException("invalid entry");e.title=r.optString("title","");e.thumb=r.optString("thumb","");e.avatar=r.optString("avatar","");WatchTime268.Mode.valueOf(e.mode);}
        return map;
    }
    static void validateBackup(String key,Object v) throws java.io.IOException{if(!KEY.equals(key))return;try{parse((String)v);}catch(Exception e){throw new java.io.IOException("Invalid viewing statistics",e);}}
    private static String encode(){try{JSONArray a=new JSONArray();for(Entry e:records.values())a.put(new JSONObject().put("session",e.session).put("video",e.video).put("day",e.day).put("hour",e.hour).put("mode",e.mode).put("live",e.live).put("creator",e.creator).put("genre",e.genre).put("title",e.title).put("thumb",e.thumb).put("avatar",e.avatar).put("ms",e.ms));return new JSONObject().put("schema",1).put("hours",a).toString();}catch(JSONException e){throw new IllegalStateException(e);}}
    private static void flush(){if(dirty&&prefs!=null){lastStored=encode();dirty=false;prefs.edit().putString(KEY,lastStored).apply();}}
    private static String day(Calendar c){return String.format(Locale.ROOT,"%04d-%02d-%02d",c.get(Calendar.YEAR),c.get(Calendar.MONTH)+1,c.get(Calendar.DAY_OF_MONTH));}
    private static void record(WatchTime268.Slice s){
        long start=s.wallStart,remaining=s.duration;
        while(remaining>0){Calendar c=Calendar.getInstance();c.setTimeInMillis(start);int hour=c.get(Calendar.HOUR_OF_DAY);long offset=c.get(Calendar.MINUTE)*60000L+c.get(Calendar.SECOND)*1000L+c.get(Calendar.MILLISECOND);long ms=Math.min(remaining,3600000-offset);
            Entry e=new Entry(s.session,s.video,day(c),hour,s.mode.name(),s.live,creator,genre,ms);e.title=title;e.thumb=thumb;e.avatar=avatar;Entry previous=records.get(e.key());if(previous==null)records.put(e.key(),e);else {previous.ms+=ms;if(previous.creator.isEmpty())previous.creator=creator;if(previous.genre.isEmpty())previous.genre=genre;if(previous.thumb.isEmpty())previous.thumb=thumb;if(previous.avatar.isEmpty())previous.avatar=avatar;if(previous.title.isEmpty())previous.title=title;}
            start+=ms;remaining-=ms;dirty=true;
        }
    }
    private static void metadata(Object identity,boolean isLive,String v){
        creator="";genre="";title="";thumb="";avatar="";if(isLive&&identity instanceof NicoliveService){NicoliveData.Program p=((NicoliveService)identity).program;if(p!=null&&Objects.equals(v,p.id)){if(p.owner!=null)creator=p.owner;if(p.title!=null)title=p.title;}return;}
        if(identity instanceof QueueSession265.State){Object f=((QueueSession265.State)identity).owner.get();Object m=QueueSession265.field(f,"h1");if(m instanceof d0&&Objects.equals(v,((d0)m).d)){JSONObject watch=((d0)m).modernWatch;if(watch!=null){JSONObject vi=watch.optJSONObject("video");if(vi!=null){title=vi.optString("title","");JSONObject image=vi.optJSONObject("thumbnail");if(image!=null)thumb=image.optString("url","");}JSONObject o=watch.optJSONObject("owner");if(o!=null){creator=o.optString("nickname","");avatar=o.optString("iconUrl","");}JSONObject g=watch.optJSONObject("genre");if(g!=null)genre=g.optString("label","");}}}
    }
    private static Activity activity(Object fragment){Object a=QueueSession265.field(fragment,"A1");return a instanceof Activity?(Activity)a:null;}
    private static WatchTime268.Mode mode(QueueSession265.State q){
        if(CastQueue265.active(q))return WatchTime268.Mode.CAST;
        Object f=q.owner.get();if(DirectBackground235.owns(f))return WatchTime268.Mode.BACKGROUND;if(MiniSession225.owns(f))return WatchTime268.Mode.MINI;if(q.popup)return WatchTime268.Mode.POPUP;
        Activity a=activity(f);return a!=null&&VideoTabInlineController248.inlineFullscreen(a)?WatchTime268.Mode.FULL_SCREEN:WatchTime268.Mode.NORMAL;
    }
    private static void transition(Object token,Object id,long generation,String v,boolean isLive,WatchTime268.Mode mode,boolean playing){
        if(time==null||token==null||v==null||v.isEmpty())return;
        long n=now(),w=wall();
        if(logical==id&&epoch==generation&&Objects.equals(video,v)&&live==isLive){if(owner!=token){time.state(owner,false,mode,n,w);time.handoff(owner,token,mode,n,w);owner=token;}}
        else{if(owner!=null)time.end(owner,n,w);owner=token;logical=id;epoch=generation;video=v;live=isLive;metadata(id,isLive,v);session=UUID.randomUUID().toString();time.begin(token,session,v,isLive,mode,n,w);}
        time.state(token,playing,mode,n,w);if(creator.isEmpty()&&genre.isEmpty()||title.isEmpty())metadata(id,isLive,v);MAIN.removeCallbacks(TICK);MAIN.postDelayed(TICK,30000);
    }
    static void bound(QueueSession265.State q){
        if(q==null)return;Object f=q.owner.get(),engine=q.engine.get();Activity a=activity(f);if(a!=null)init(a);else if(f instanceof Context)init((Context)f);else {Object c=QueueSession265.field(engine,"context");if(c instanceof Context)init((Context)c);}
        if(engine instanceof Media3VideoPlayer&&!CastQueue265.active(q))transition(engine,q,q.ownerEpoch,q.order.currentVideo(),false,mode(q),((Media3VideoPlayer)engine).commentPlaying9()&&!((Media3VideoPlayer)engine).isScrubbing());
    }
    static void state(Object token,boolean playing,int playerState){
        if(token!=owner||time==null||live)return;
        QueueSession265.State q=QueueSession265.displayed();if(q!=logical||q.engine.get()!=token||CastQueue265.active(q))return;
        time.state(token,playing&&playerState==3&&!((Media3VideoPlayer)token).isScrubbing(),mode(q),now(),wall());
    }
    static void cast(QueueSession265.State q,boolean playing){if(q==null||!CastQueue265.active(q))return;Object token=CastQueue265.service();if(token!=null)transition(token,q,q.ownerEpoch,q.order.currentVideo(),false,WatchTime268.Mode.CAST,playing);}
    static void live(NicoliveService s,boolean playing){if(s!=NicoliveService.active||s.stopped)return;init(s);if(!playing&&owner!=s)return;transition(s,s,s.serial,s.id,true,liveMode(s),playing);}
    private static WatchTime268.Mode liveMode(NicoliveService s){return s.popup!=null?WatchTime268.Mode.POPUP:s.frame==null?WatchTime268.Mode.BACKGROUND:WatchTime268.Mode.NORMAL;}
    static void scrub(Object token,boolean start){if(token==owner&&token instanceof Media3VideoPlayer&&time!=null&&!live){QueueSession265.State q=QueueSession265.displayed();if(q==logical)time.state(owner,!start&&((Media3VideoPlayer)token).commentPlaying9(),mode(q),now(),wall());}}
    static void released(Object token){if(token==owner&&time!=null){time.state(token,false,live&&token instanceof NicoliveService?liveMode((NicoliveService)token):WatchTime268.Mode.NORMAL,now(),wall());flush();MAIN.removeCallbacks(TICK);}}
    private static void sample(){
        if(time==null||owner==null)return;
        if(creator.isEmpty()&&genre.isEmpty()||title.isEmpty())metadata(logical,live,video);
        if(owner instanceof NicoliveService){NicoliveService s=(NicoliveService)owner;time.state(owner,s==NicoliveService.active&&!s.stopped&&s.playing(),liveMode(s),now(),wall());}
        else if(owner instanceof Media3VideoPlayer){QueueSession265.State q=QueueSession265.displayed();Media3VideoPlayer p=(Media3VideoPlayer)owner;time.state(owner,q==logical&&q.engine.get()==p&&!p.releasedD7()&&p.commentPlaying9()&&!p.isScrubbing(),q==logical?mode(q):WatchTime268.Mode.NORMAL,now(),wall());}
        else time.checkpoint(owner,now(),wall());
    }
    static void clear(Context c){init(c);if(time==null)return;sample();records.clear();dirty=true;flush();}
    static List<Entry> entries(Context c){init(c);sample();flush();return new ArrayList<>(records.values());}
    static void enable(Context c,boolean enabled){init(c);if(time!=null){sample();time.enabled(enabled,now(),wall());prefs.edit().putBoolean(ENABLED,enabled).apply();flush();}}
    static void install(PreferenceActivity a,PreferenceGroup group){if(group==null||a.findPreference(KEY)!=null)return;Preference p=new Preference(a);p.setKey(KEY);p.setTitle(LocalNgUi268.tr(a,"視聴統計","Viewing statistics","觀看統計"));p.setSummary(LocalNgUi268.tr(a,"本体で計測した再生時間と視聴傾向","Playback time and viewing trends measured on this device","在此裝置測量的播放時間和觀看趨勢"));p.setOnPreferenceClickListener(x->{WatchStatsUi268.show(a);return true;});group.addPreference(p);}
}
