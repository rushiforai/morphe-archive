package e.e.a;

import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.preference.*;
import org.json.*;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.Executor;

/** Private on-device ledger. Only actual playing time counts. No token, media URL or remote lookup is stored. */
final class WatchStats268 {
    static final String KEY="nicoid_watch_stats_268",ENABLED="nicoid_watch_stats_enabled_268";
    static final String EMPTY="{\"schema\":2,\"hours\":[]}";
    private static Handler MAIN;
    private static final Executor WRITER=Executors.newSingleThreadExecutor();
    private static final int MAX_ROWS=4096, MAX_JSON=24*1024*1024;
    private static SharedPreferences prefs;
    private static WatchTime268 time;
    private static Object owner,logical;
    private static java.lang.ref.WeakReference<Object> retired=new java.lang.ref.WeakReference<>(null),meta=new java.lang.ref.WeakReference<>(null);
    private static String video,session,creator="",genre="",title="",thumb="",avatar="",creatorId="",channel="",channelId="",source="",run="",lastStored=EMPTY;
    private static long epoch,contentLength=-1,position=-1,endPosition=-1,trimmed;
    private static int speedMilli,height,revision;
    private static boolean live,playing,dirty,scheduled,writing,waiting,reading,unreadable,rowChecked;
    private static long contentVersion;
    private static final ArrayList<Runnable> ready=new ArrayList<>();
    static long contentVersion(){return contentVersion;}
    static String exportRows(List<Entry> rows,long retainedAfter)throws JSONException{return encode(rows,retainedAfter);}
    static boolean loading(){return reading;}
    static boolean unreadable(){return unreadable;}
    static void whenReady(Context c,Runnable r){init(c);if(!reading)r.run();else if(!ready.contains(r))ready.add(r);}
    private static void notifyReady(){ArrayList<Runnable> callbacks=new ArrayList<>(ready);ready.clear();for(Runnable r:callbacks)r.run();}
    private static final LinkedHashMap<String,Entry> records=new LinkedHashMap<>();
    static final class Entry {
        String session,video,day,mode,creator,genre,title="",thumb="",avatar="",creatorId="",channel="",channelId="",source="",run="";
        int hour,speedMilli,height;long ms,durationMs=-1,firstMs,lastMs;boolean live,coverageLimited;
        int[] playedRanges=WatchTime268.NO_RANGES;
        Entry(String ss,String v,String day,int h,String m,boolean l,String cr,String g,long t){
            session=ss;video=v;this.day=day;hour=h;mode=m;live=l;creator=cr;genre=g;ms=t;
        }
        // Complete playback-context tuple. Unit separator never appears in accepted session/run IDs.
        String key(){return session+'\u001f'+day+'\u001f'+hour+'\u001f'+mode+'\u001f'+run+'\u001f'+source+'\u001f'+speedMilli+'\u001f'+height;}
        Entry copy(){Entry n=new Entry(session,video,day,hour,mode,live,creator,genre,ms);n.title=title;n.thumb=thumb;n.avatar=avatar;n.creatorId=creatorId;n.channel=channel;n.channelId=channelId;n.source=source;n.run=run;n.speedMilli=speedMilli;n.height=height;n.durationMs=durationMs;n.firstMs=firstMs;n.lastMs=lastMs;n.coverageLimited=coverageLimited;n.playedRanges=playedRanges;return n;}
    }
    private static long now(){return SystemClock.elapsedRealtime();}
    private static long wall(){return System.currentTimeMillis();}
    private static final Runnable TICK=()->{scheduled=false;if(owner!=null){sample();flush();schedule();}};
    private static void schedule(){if(playing&&lastEnabled&&!scheduled){scheduled=true;MAIN.postDelayed(TICK,30000);}else if((!playing||!lastEnabled)&&scheduled){MAIN.removeCallbacks(TICK);scheduled=false;}}
    private static void init(Context c){
        if(prefs!=null||c==null)return;MAIN=new Handler(Looper.getMainLooper());prefs=LocalNgStore268.prefs(c.getApplicationContext());read(prefs.getString(KEY,EMPTY));lastEnabled=prefs.getBoolean(ENABLED,true);time=new WatchTime268(WatchStats268::record,lastEnabled);prefs.registerOnSharedPreferenceChangeListener(CHANGE);
    }
    private static final SharedPreferences.OnSharedPreferenceChangeListener CHANGE=(p,k)->{
        if(k==null||KEY.equals(k)){String v=p.getString(KEY,EMPTY);if(!Objects.equals(v,lastStored)){if(time!=null){long n=now();time.checkpoint(owner,n,wall());position=-1;run=playing?UUID.randomUUID().toString():"";}read(v);}}
        if(time!=null&&(k==null||ENABLED.equals(k))){setEnabled(p.getBoolean(ENABLED,true));}
    };
    static long retainedAfter(){return trimmed;}
    private static final class Decoded {final Map<String,Entry> rows;final long cut;Decoded(Map<String,Entry> r,long c){rows=r;cut=c;}}
    // Decode substantial histories out of the player callback. New measured rows form an overlay;
    // never publish it without the old ledger or resurrect a snapshot superseded by clear/restore.
    private static void read(String raw){
        int id=++revision;waiting=false;dirty=false;records.clear();trimmed=0;reading=true;unreadable=false;lastStored=raw;contentVersion++;
        if(raw!=null&&raw.length()<=32768){Decoded d=null;try{d=decode(raw);}catch(Exception ignored){}finishRead(id,d);return;}
        WRITER.execute(()->{Decoded d=null;try{d=decode(raw);}catch(Exception ignored){}final Decoded result=d;MAIN.post(()->finishRead(id,result));});
    }
    private static void finishRead(int id,Decoded d){
        if(id!=revision)return;reading=false;unreadable=d==null;
        if(d!=null){Map<String,Entry> overlay=new LinkedHashMap<>(records);records.clear();records.putAll(d.rows);
            // A restore starts a fresh run; a process restart creates a new session, hence independent keys.
            records.putAll(overlay);trimmed=d.cut;prune();contentVersion++;if(dirty)flush();}
        notifyReady();
    }
    // Synchronous decode used by backup validation. It never mutates live store.
    static Map<String,Entry> parse(String raw)throws JSONException{return decode(raw).rows;}
    private static String text(String s,int limit){if(s==null||s.equals("null"))return "";return s.length()<=limit?s:s.substring(0,limit);}
    // Only persist public image hosts, without query, fragment, credentials, or port. Old private URLs are discarded on read.
    private static String image(String value){try{if(value==null||value.isEmpty()||value.length()>4096)return "";java.net.URI u=new java.net.URI(value);
        String h=u.getHost();if(!"https".equalsIgnoreCase(u.getScheme())||h==null||u.getRawUserInfo()!=null||u.getPort()!=-1)return "";
        h=h.toLowerCase(Locale.ROOT);if(!(h.endsWith(".nimg.jp")||h.equals("nimg.jp")||h.endsWith(".nicovideo.jp")||h.equals("nicovideo.jp")))return "";
        String p=u.getRawPath();return p==null||p.length()>512?"":"https://"+h+p;}catch(Exception e){return "";}}
    private static String numeric(String id){return id!=null&&id.matches("[1-9][0-9]{0,18}")?id:"";}
    private static String channelId(String id){return id!=null&&id.matches("(?:ch)?[1-9][0-9]{0,18}")?(id.startsWith("ch")?id:"ch"+id):"";}
    private static boolean keyOk(String id){return id!=null&&!id.isEmpty()&&id.length()<=96&&id.indexOf('\u001f')<0;}
    private static Decoded decode(String raw)throws JSONException{
        if(raw==null||raw.length()>MAX_JSON)throw new JSONException("size");
        JSONObject doc=new JSONObject(raw);int version=doc.getInt("schema");if(version!=1&&version!=2)throw new JSONException("schema");
        JSONArray a=doc.getJSONArray("hours");if(a.length()>65536||doc.optLong("retainedAfter",0)<0)throw new JSONException("limit");
        Map<String,Entry> out=new LinkedHashMap<>();
        for(int i=0;i<a.length();i++){
            JSONObject r=a.getJSONObject(i);Entry e=new Entry(r.getString("session"),r.getString("video"),r.getString("day"),r.getInt("hour"),r.getString("mode"),r.getBoolean("live"),text(r.optString("creator"),160),text(r.optString("genre"),96),r.getLong("ms"));
            if(!keyOk(e.session)||!keyOk(e.video)||e.day.length()!=10||e.hour<0||e.hour>=24||e.ms<=0||e.ms>366L*86400000)throw new JSONException("entry");
            try{java.time.LocalDate.parse(e.day);WatchTime268.Mode.valueOf(e.mode);}catch(RuntimeException x){throw new JSONException("date/mode");}
            e.title=text(r.optString("title"),256);e.thumb=image(r.optString("thumb"));e.avatar=image(r.optString("avatar"));
            if(version==2){
                e.creatorId=numeric(r.optString("creatorId"));e.channel=text(r.optString("channel"),160);e.channelId=channelId(r.optString("channelId"));
                e.run=r.optString("run");e.speedMilli=r.optInt("speedMilli",0);e.height=r.optInt("height",0);e.source=r.optString("source");e.durationMs=r.optLong("durationMs",-1);e.firstMs=r.optLong("firstMs",0);e.lastMs=r.optLong("lastMs",0);
                if((!e.run.isEmpty()&&!keyOk(e.run))||e.speedMilli<0||e.speedMilli>64000||e.height<0||e.height>32768||(!e.source.isEmpty()&&!e.source.equals("cache")&&!e.source.equals("online"))||e.durationMs==0||e.durationMs< -1||e.firstMs<0||e.lastMs<e.firstMs)throw new JSONException("dimensions");
                e.coverageLimited=r.optBoolean("partial",false);JSONArray ranges=r.optJSONArray("ranges");
                if(ranges!=null){if((ranges.length()&1)!=0||ranges.length()>WatchTime268.MAX_ENDS||e.live)throw new JSONException("bad coverage");int[] v=new int[ranges.length()];int prev=-1;for(int j=0;j<v.length;j++){long p=ranges.getLong(j);if(p<=prev||p>Integer.MAX_VALUE)throw new JSONException("bad range");v[j]=prev=(int)p;}e.playedRanges=v;}
            }
            if(out.put(e.key(),e)!=null)throw new JSONException("duplicate");
        }return new Decoded(out,doc.optLong("retainedAfter",0));
    }
    static void validateBackup(String key,Object v)throws java.io.IOException{if(KEY.equals(key))try{parse((String)v);}catch(Exception e){throw new java.io.IOException("Invalid viewing statistics",e);}}
    private static void put(JSONObject j,String k,String s)throws JSONException{if(!s.isEmpty())j.put(k,s);}
    private static String encode(List<Entry> rows,long truncated)throws JSONException{
        JSONArray a=new JSONArray();for(Entry e:rows){
            JSONObject j=new JSONObject().put("session",e.session).put("video",e.video).put("day",e.day).put("hour",e.hour).put("mode",e.mode).put("live",e.live).put("ms",e.ms);
            put(j,"run",e.run);put(j,"creator",e.creator);put(j,"genre",e.genre);put(j,"creatorId",e.creatorId);put(j,"channel",e.channel);put(j,"channelId",e.channelId);put(j,"title",e.title);put(j,"thumb",e.thumb);put(j,"avatar",e.avatar);put(j,"source",e.source);
            if(e.speedMilli!=0)j.put("speedMilli",e.speedMilli);if(e.height!=0)j.put("height",e.height);if(e.durationMs>0)j.put("durationMs",e.durationMs);if(e.firstMs>0)j.put("firstMs",e.firstMs);if(e.lastMs>0)j.put("lastMs",e.lastMs);if(e.coverageLimited)j.put("partial",true);if(e.playedRanges.length>0){JSONArray b=new JSONArray();for(int v:e.playedRanges)b.put(v);j.put("ranges",b);}a.put(j);
        }return new JSONObject().put("schema",2).put("retainedAfter",truncated).put("hours",a).toString();
    }
    private static void prune(){while(records.size()>MAX_ROWS){Iterator<Entry> i=records.values().iterator();Entry e=i.next();i.remove();trimmed=Math.max(trimmed,e.lastMs>0?e.lastMs:1);dirty=true;}}
    private static List<Entry> snapshot(){ArrayList<Entry> copy=new ArrayList<>(records.size());for(Entry e:records.values())copy.add(e.copy());return copy;}
    private static void flush(){
        if(!dirty||prefs==null||reading||unreadable)return;if(writing){waiting=true;return;}final int generation=revision;final long trunc=trimmed;final List<Entry> rows=snapshot();dirty=false;writing=true;
        WRITER.execute(()->{String out=null;try{out=encode(rows,trunc);}catch(JSONException ignored){}final String val=out;MAIN.post(()->{
            writing=false;if(generation==revision){if(val==null)dirty=true;else if(Objects.equals(prefs.getString(KEY,EMPTY),lastStored)){lastStored=val;prefs.edit().putString(KEY,val).apply();}}
            if(waiting){waiting=false;flush();}
        });});
    }
    private static java.time.ZoneId zone=java.time.ZoneId.systemDefault();
    private static void record(WatchTime268.Slice s){
        contentVersion++;long start=s.wallStart,remaining=s.duration;
        boolean witnessed=!s.live&&WatchTime268.plausible(position,endPosition,s.duration,speedMilli);
        while(remaining>0){
            java.time.Instant instant=java.time.Instant.ofEpochMilli(start);java.time.ZonedDateTime local=instant.atZone(zone);int hour=local.getHour();
            long offset=local.getMinute()*60000L+local.getSecond()*1000L+local.getNano()/1000000;
            long ms=Math.min(remaining,3600000-offset);
            if(ms>1&&!zone.getRules().isFixedOffset()){java.time.zone.ZoneOffsetTransition shift=zone.getRules().nextTransition(instant);if(shift!=null)ms=Math.min(ms,shift.getInstant().toEpochMilli()-start);}
            Entry fresh=new Entry(s.session,s.video,local.toLocalDate().toString(),hour,s.mode.name(),s.live,creator,genre,0);
            fresh.run=run;fresh.source=source;fresh.speedMilli=speedMilli;fresh.height=height;
            String key=fresh.key();Entry e=records.get(key);if(e==null){e=fresh;records.put(key,e);prune();}
            e.ms+=ms;if(e.firstMs==0||e.firstMs>start)e.firstMs=start;e.lastMs=Math.max(e.lastMs,start+ms);
            if(!title.isEmpty())e.title=title;if(!thumb.isEmpty())e.thumb=thumb;if(!avatar.isEmpty())e.avatar=avatar;
            if(!creator.isEmpty())e.creator=creator;if(!genre.isEmpty())e.genre=genre;if(!creatorId.isEmpty())e.creatorId=creatorId;if(!channel.isEmpty())e.channel=channel;if(!channelId.isEmpty())e.channelId=channelId;if(!s.live&&contentLength>0)e.durationMs=contentLength;
            if(!witnessed&&!s.live&&ms>=250)e.coverageLimited=true;
            if(witnessed){long span=endPosition-position;long from=position+(long)(span*((s.duration-remaining)/(double)s.duration)),to=position+(long)(span*((s.duration-remaining+ms)/(double)s.duration));
                if(to>from){int[] before=e.playedRanges;e.playedRanges=WatchTime268.union(before,(int)from,(int)to);
                    if(before.length==WatchTime268.MAX_ENDS&&e.playedRanges==before){boolean found=false;for(int i=0;i<before.length;i+=2)if(before[i]<=from&&before[i+1]>=to){found=true;break;}if(!found)e.coverageLimited=true;}
                }
            }
            start+=ms;remaining-=ms;dirty=true;
        }
    }

    private static void resetMedia(){
        creator=genre=title=thumb=avatar=creatorId=channel=channelId=source="";rowChecked=false;height=speedMilli=0;position=endPosition=contentLength=-1;meta.clear();
    }
    private static void metadata(Object id,boolean isLive,String v){
        if(isLive&&id instanceof NicoliveService){
            NicoliveData.Program p=((NicoliveService)id).program;
            if(p==null||p==meta.get()||!Objects.equals(v,p.id))return;
            meta=new java.lang.ref.WeakReference<Object>(p);creator=text(p.owner,160);title=text(p.title,256);thumb=image(p.thumbnail);
            JSONObject prog=p.source==null?null:p.source.optJSONObject("program"),supplier=prog==null?null:prog.optJSONObject("supplier");
            if(supplier!=null){String type=supplier.optString("supplierType").toLowerCase(Locale.ROOT),sid=supplier.optString("id");
                if("channel".equals(type)){channelId=channelId(sid);channel=creator;}else if("user".equals(type))creatorId=numeric(sid);}
            return;
        }
        if(!(id instanceof QueueSession265.State))return;QueueSession265.State q=(QueueSession265.State)id;
        if(!rowChecked){int i=q.order.currentPosition();if(i>=0&&i<q.order.size()){
            SessionOrder265.Item item=q.order.item(i);if(item!=null&&v.equals(item.video)&&item.row!=null){
                rowChecked=true;String t=text(ListActions.value(item.row,"title"),256);if(!t.isEmpty()&&!v.equals(t))title=t;
                QueueMetadata265.Meta cached=QueueMetadata265.fromRow(item.row);
                // Pure local row/TTL cache reads only. Do not start the queue's remote metadata loader.
                Object hit=QueueMetadata265.cached(v);Object raw=hit==null?null:QueueSession265.field(hit,"meta");
                if(raw instanceof QueueMetadata265.Meta)cached=QueueMetadata265.merge(cached,(QueueMetadata265.Meta)raw);
                creator=text(cached.owner,160);thumb=image(cached.thumb);if(cached.seconds>0&&cached.seconds<=Long.MAX_VALUE/1000)contentLength=cached.seconds*1000;
            }
        }}
        Object f=q.owner.get(),m=QueueSession265.field(f,"h1");
        if(!(m instanceof d0)||!Objects.equals(v,((d0)m).d))return;JSONObject watch=((d0)m).modernWatch;if(watch==null||watch==meta.get())return;
        meta=new java.lang.ref.WeakReference<Object>(watch);JSONObject vi=watch.optJSONObject("video"),o=watch.optJSONObject("owner"),g=watch.optJSONObject("genre"),ch=watch.optJSONObject("channel");
        if(vi!=null){String t=text(vi.optString("title"),256);if(!t.isEmpty())title=t;long sec=vi.optLong("duration",-1);if(sec>0&&sec<=Long.MAX_VALUE/1000)contentLength=sec*1000;JSONObject im=vi.optJSONObject("thumbnail");if(im!=null){String tUrl=image(im.optString("url"));if(!tUrl.isEmpty())thumb=tUrl;}}
        if(o!=null){String name=text(o.optString("nickname"),160);if(!name.isEmpty())creator=name;creatorId=numeric(o.optString("id"));avatar=image(o.optString("iconUrl"));}
        if(ch!=null){channel=text(ch.optString("name"),160);channelId=channelId(ch.optString("id"));}
        if(g!=null)genre=text(g.optString("label"),96);
    }
    private static Activity activity(Object f){Object a=QueueSession265.field(f,"A1");return a instanceof Activity?(Activity)a:null;}
    private static WatchTime268.Mode mode(QueueSession265.State q){
        if(CastQueue265.active(q))return WatchTime268.Mode.CAST;Object f=q.owner.get();if(DirectBackground235.owns(f))return WatchTime268.Mode.BACKGROUND;
        if(MiniSession225.owns(f))return WatchTime268.Mode.MINI;if(q.popup)return WatchTime268.Mode.POPUP;
        Activity a=activity(f);return a!=null&&VideoTabInlineController248.inlineFullscreen(a)?WatchTime268.Mode.FULL_SCREEN:WatchTime268.Mode.NORMAL;
    }
    private static WatchTime268.Mode currentMode=WatchTime268.Mode.NORMAL;
    private static String classify(Uri u){
        if(u==null)return "";String s=u.getScheme(),h=u.getHost();
        if("http".equalsIgnoreCase(s)&&"127.0.0.1".equals(h)){
            // CachePlayback.url(): loopback with ephemeral port, two UUID path segments, then filename.
            List<String> p=u.getPathSegments();return u.getPort()>0&&p.size()==3&&uuid(p.get(0))&&uuid(p.get(1))?"cache":"";
        }
        if(s==null||"file".equalsIgnoreCase(s)){String p=u.getPath();return p!=null&&(p.startsWith("/@nicoid-cache/")||p.contains("/nicoid/nicoid_cache/"))?"cache":"";}
        if(h==null||h.equalsIgnoreCase("localhost")||h.equals("::1")||h.equals("[::1]")||h.startsWith("127."))return "";
        return "https".equalsIgnoreCase(s)||"http".equalsIgnoreCase(s)?"online":"";
    }
    private static boolean uuid(String id){if(id==null||id.length()!=36)return false;try{return UUID.fromString(id).toString().equalsIgnoreCase(id);}catch(IllegalArgumentException ex){return false;}}
    private static long pos(){return owner instanceof Media3VideoPlayer&&!((Media3VideoPlayer)owner).releasedD7()?((Media3VideoPlayer)owner).getCurrentPosition():-1;}
    private static Uri lastUri;private static String mediaSource(){
        if(live&&owner instanceof NicoliveService){String uri=((NicoliveService)owner).activeStreamUri;return uri!=null&&(uri.startsWith("https://")||uri.startsWith("http://"))?"online":"";}
        if(!(owner instanceof Media3VideoPlayer)||((Media3VideoPlayer)owner).releasedD7())return "";
        Uri u=((Media3VideoPlayer)owner).currentUri();if(u==lastUri&&u!=null)return source;lastUri=u;return classify(u);
    }
    // Flush using previous context, then start the following interval with the new context.
    private static void point(boolean next,WatchTime268.Mode m,boolean discontinuity,long n,long w){
        if(owner==null||time==null)return;
        long p=lastEnabled?pos():-1;String nextSource=lastEnabled?mediaSource():"";endPosition=discontinuity||!nextSource.equals(source)?-1:p;
        time.state(owner,next,m,n,w);
        if(next&&(!playing||discontinuity||run.isEmpty()))run=UUID.randomUUID().toString();else if(!next)run="";
        currentMode=m;zone=java.time.ZoneId.systemDefault();position=p;endPosition=-1;source=nextSource;boolean stopped=playing&&!next;playing=next;
        if(lastEnabled&&owner instanceof Media3VideoPlayer&&!((Media3VideoPlayer)owner).releasedD7()){Media3VideoPlayer engine=(Media3VideoPlayer)owner;long d=engine.getDuration();if(d>0)contentLength=d;speedMilli=speed(engine.getPlaybackSpeed());}
        schedule();if(stopped)flush();
    }
    private static int speed(float v){return v>0&&v<=64f?Math.round(v*1000f):0;}
    // Called from actual Media3 Player.onEvents on the application looper, not requested settings.
    static void properties(Object token,int h,float speed,boolean discontinuity){
        if(owner!=token||time==null||!lastEnabled)return;
        h=h>0&&h<=32768?h:0;int nextSpeed=speed(speed);if(!discontinuity&&height==h&&speedMilli==nextSpeed)return;
        point(playing,currentMode,discontinuity,now(),wall());height=h;speedMilli=nextSpeed;
    }
    private static void transition(Object token,Object id,long gen,String v,boolean isLive,WatchTime268.Mode m,boolean next){
        if(time==null||token==null||v==null||v.isEmpty())return;long n=now(),w=wall();
        Object prior=owner==null?retired.get():logical;boolean same=prior==id&&epoch==gen&&Objects.equals(video,v)&&live==isLive;
        boolean changed=owner!=token||!same;
        if(changed){
            if(owner!=null){point(false,currentMode,true,n,w);time.end(owner,n,w);}
            resetMedia();lastUri=null;owner=token;logical=id;epoch=gen;video=v;live=isLive;
            if(!same||session==null)session=UUID.randomUUID().toString();
            if(lastEnabled)metadata(id,isLive,v);time.begin(token,session,v,isLive,m,n,w);
        }
        if(changed||next!=playing||m!=currentMode)point(next,m,false,n,w);
    }
    static void bound(QueueSession265.State q){
        if(q==null)return;Object f=q.owner.get(),engine=q.engine.get();if(prefs==null){Activity a=activity(f);if(a!=null)init(a);else if(f instanceof Context)init((Context)f);else {Object c=QueueSession265.field(engine,"context");if(c instanceof Context)init((Context)c);}}
        if(engine instanceof Media3VideoPlayer&&!CastQueue265.active(q)){Media3VideoPlayer p=(Media3VideoPlayer)engine;if(!p.releasedD7())transition(p,q,q.ownerEpoch,q.order.currentVideo(),false,mode(q),p.commentPlaying9()&&!p.isScrubbing());}
    }
    static void state(Object token,boolean active,int state){
        if(token!=owner||time==null||live)return;QueueSession265.State q=QueueSession265.displayed();if(q==null||q!=logical||q.engine.get()!=token||CastQueue265.active(q))return;
        boolean next=active&&state==3&&!((Media3VideoPlayer)token).isScrubbing();WatchTime268.Mode m=mode(q);if(next!=playing||m!=currentMode)point(next,m,false,now(),wall());
    }
    static void cast(QueueSession265.State q,boolean playing){if(q==null||!CastQueue265.active(q))return;Object token=CastQueue265.service();if(token!=null)transition(token,q,q.ownerEpoch,q.order.currentVideo(),false,WatchTime268.Mode.CAST,playing);}
    static void live(NicoliveService s,boolean playing){if(s!=NicoliveService.active||s.stopped)return;init(s);if(!playing&&owner!=s)return;transition(s,s,s.serial,s.id,true,liveMode(s),playing);}
    private static WatchTime268.Mode liveMode(NicoliveService s){return s.popup!=null?WatchTime268.Mode.POPUP:s.frame==null?WatchTime268.Mode.BACKGROUND:WatchTime268.Mode.NORMAL;}
    // Media3 MEDIA_ITEM_TRANSITION_REASON_REPEAT (0), not a seek-to-start:
    // an actual automatic repetition is a new play of the same content.
    static void repeated(Object token){
        if(token!=owner||time==null||live||!lastEnabled||!(token instanceof Media3VideoPlayer))return;
        long n=now(),w=wall();boolean next=((Media3VideoPlayer)token).commentPlaying9();WatchTime268.Mode mode=currentMode;
        point(false,mode,true,n,w);time.end(token,n,w);session=UUID.randomUUID().toString();
        time.begin(token,session,video,false,mode,n,w);point(next,mode,true,n,w);
    }
    static void scrub(Object token,boolean start){if(token==owner&&token instanceof Media3VideoPlayer&&time!=null&&!live){QueueSession265.State q=QueueSession265.displayed();if(q!=null&&q==logical)point(!start&&((Media3VideoPlayer)token).commentPlaying9(),mode(q),true,now(),wall());}}
    static void released(Object token){if(token!=owner||time==null)return;long n=now(),w=wall();point(false,currentMode,true,n,w);time.end(owner,n,w);owner=null;lastUri=null;meta.clear();retired=new java.lang.ref.WeakReference<Object>(live?null:logical);logical=null;if(live)session=null;flush();}
    private static void sample(){
        if(time==null||owner==null)return;if(lastEnabled)metadata(logical,live,video);
        if(owner instanceof NicoliveService){NicoliveService s=(NicoliveService)owner;point(s==NicoliveService.active&&!s.stopped&&s.playing(),liveMode(s),false,now(),wall());}
        else if(owner instanceof Media3VideoPlayer){QueueSession265.State q=QueueSession265.displayed();Media3VideoPlayer p=(Media3VideoPlayer)owner;boolean matched=q!=null&&q==logical&&q.engine.get()==p;point(matched&&!p.releasedD7()&&p.commentPlaying9()&&!p.isScrubbing(),matched?mode(q):currentMode,false,now(),wall());}
        else point(playing,currentMode,false,now(),wall());
    }
    private static boolean lastEnabled=true;
    private static void setEnabled(boolean on){if(time==null||on==lastEnabled)return;sample();time.enabled(on,now(),wall());lastEnabled=on;position=-1;if(playing)run=UUID.randomUUID().toString();if(on&&owner!=null){metadata(logical,live,video);point(playing,currentMode,true,now(),wall());}schedule();flush();}
    static void clear(Context c){init(c);if(time==null)return;sample();records.clear();trimmed=0;dirty=false;waiting=false;reading=false;unreadable=false;revision++;contentVersion++;lastStored=EMPTY;prefs.edit().putString(KEY,EMPTY).apply();position=-1;if(playing)run=UUID.randomUUID().toString();notifyReady();}
    static List<Entry> entries(Context c){init(c);sample();return snapshot();}
    static void enable(Context c,boolean on){init(c);if(time!=null){setEnabled(on);prefs.edit().putBoolean(ENABLED,on).apply();}}
    static void install(PreferenceActivity a,PreferenceGroup group){if(group==null||a.findPreference(KEY)!=null)return;Preference p=new Preference(a);p.setKey(KEY);p.setTitle(LocalNgUi268.tr(a,"視聴統計","Viewing statistics","觀看統計"));p.setSummary(LocalNgUi268.tr(a,"視聴時間・傾向の分析","Viewing time and trends","觀看時間與趨勢分析"));p.setOnPreferenceClickListener(x->{WatchStatsUi268.show(a);return true;});group.addPreference(p);}
}

