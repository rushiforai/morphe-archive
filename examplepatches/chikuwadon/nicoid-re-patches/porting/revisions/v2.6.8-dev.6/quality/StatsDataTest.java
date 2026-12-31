package e.e.a;
import java.lang.reflect.*;import java.time.*;import java.util.*;import android.net.Uri;import org.json.*;
/** Android org.json + actual recorder classes; no Android process, media simulation or real-device claims. */
public final class StatsDataTest {
    static void req(boolean ok,String m){if(!ok)throw new AssertionError(m);}
    static Object call(String n,Class<?>[] t,Object...a)throws Exception{Method m=WatchStats268.class.getDeclaredMethod(n,t);m.setAccessible(true);return m.invoke(null,a);}
    static void set(String n,Object v)throws Exception{Field f=WatchStats268.class.getDeclaredField(n);f.setAccessible(true);f.set(null,v);}
    static List<WatchStats268.Entry> snapshot()throws Exception{return (List<WatchStats268.Entry>)call("snapshot",new Class[]{});}
    static String encode(List<WatchStats268.Entry> e)throws Exception{return (String)call("encode",new Class[]{List.class,long.class},e,0L);}
    static void reject(String raw)throws Exception{try{WatchStats268.validateBackup(WatchStats268.KEY,raw);throw new AssertionError("accepted invalid backup");}catch(java.io.IOException good){}}
    static final String ROW="{\"session\":\"s\",\"video\":\"sm1\",\"day\":\"2026-01-31\",\"hour\":23,\"mode\":\"NORMAL\",\"live\":false,\"creator\":\"\",\"genre\":\"\",\"ms\":3000}";
    static void checkSource(String url,String expected)throws Exception{req(expected.equals(call("classify",new Class[]{Uri.class},Uri.parse(url))),"source "+expected);}
    public static void main(String[] args)throws Exception{
        String old="{\"schema\":1,\"hours\":["+ROW+"]}";Map<String,WatchStats268.Entry> m=WatchStats268.parse(old);
        WatchStats268.Entry e=m.values().iterator().next();req(e.run.isEmpty()&&e.durationMs<0&&e.playedRanges.length==0&&e.speedMilli==0&&e.height==0,"legacy must be unknown");
        WatchStats268.validateBackup(WatchStats268.KEY,old);String raw=encode(new ArrayList<>(m.values()));req(WatchStats268.parse(raw).values().iterator().next().ms==3000,"old roundtrip");
        reject(old.replace("2026-01-31","2026-02-31"));reject(old.replace(ROW,ROW+","+ROW));reject(raw.replace("\"ms\":3000","\"ms\":3000,\"ranges\":[100,50]"));reject(raw.replace("\"ms\":3000","\"ms\":3000,\"ranges\":[0,1,1,2]"));
        req("".equals(call("image",new Class[]{String.class},"https://unknown.example/img/1?st=foo")),"foreign image host");
        req("https://secure-dcdn.cdn.nimg.jp/thumb/1".equals(call("image",new Class[]{String.class},"https://secure-dcdn.cdn.nimg.jp/thumb/1?k=private#other")),"strip query/fragment");
        checkSource("http://127.0.0.1:4567/11111111-1111-1111-1111-111111111111/22222222-2222-2222-2222-222222222222/sm1.m3u8","cache");
        checkSource("http://127.0.0.1:4567/other","");
        checkSource("https://delivery.domand.nicovideo.jp/hls","online");checkSource("file:///x/nicoid/nicoid_cache/sm1.mp4","cache");checkSource("file:///x/random.mp4","");
        call("read",new Class[]{String.class},"{\"schema\":2,\"hours\":[]}");set("run","r1");set("source","online");set("speedMilli",2000);set("height",1080);set("position",0L);set("endPosition",8000L);set("contentLength",10000L);
        ZoneId jst=ZoneId.of("Asia/Tokyo");set("zone",jst);long midnight=LocalDate.of(2026,2,1).atStartOfDay(jst).toInstant().toEpochMilli();
        call("record",new Class[]{WatchTime268.Slice.class},new WatchTime268.Slice("s1","sm1",WatchTime268.Mode.NORMAL,false,true,midnight-2000,4000));
        List<WatchStats268.Entry> rows=snapshot();req(rows.size()==2&&rows.get(0).hour==23&&rows.get(1).hour==0,"local date boundary");
        req(rows.get(0).ms==2000&&rows.get(1).ms==2000&&Arrays.equals(rows.get(0).playedRanges,new int[]{0,4000})&&Arrays.equals(rows.get(1).playedRanges,new int[]{4000,8000}),"wall time distinct from media coverage split by local hour");
        set("endPosition",100000L);set("height",720);call("record",new Class[]{WatchTime268.Slice.class},new WatchTime268.Slice("s1","sm1",WatchTime268.Mode.NORMAL,false,false,midnight+2000,300));rows=snapshot();req(rows.size()==3&&rows.get(2).playedRanges.length==0&&rows.get(2).ms==300,"quality segmented; seek not credited");
        set("zone",ZoneId.of("Australia/Lord_Howe"));long dst=Instant.parse("2026-04-04T15:00:00Z").toEpochMilli();call("record",new Class[]{WatchTime268.Slice.class},new WatchTime268.Slice("dst","lv1",WatchTime268.Mode.POPUP,true,true,dst-1000,2000));
        long sum=0;for(WatchStats268.Entry x:snapshot())if(x.session.equals("dst")){sum+=x.ms;req(x.playedRanges.length==0&&x.durationMs==-1,"Live has no completion");}req(sum==2000,"DST no double count");
        String restored=encode(snapshot());WatchStats268.validateBackup(WatchStats268.KEY,restored);req(WatchStats268.parse(restored).size()==snapshot().size(),"v2 backup roundtrip");
        Object decoded=call("decode",new Class[]{String.class},old);Field rev=WatchStats268.class.getDeclaredField("revision");rev.setAccessible(true);int generation=rev.getInt(null);
        int count=snapshot().size();call("finishRead",new Class[]{int.class,decoded.getClass()},generation-1,decoded);req(snapshot().size()==count,"stale read ignored");
        call("finishRead",new Class[]{int.class,decoded.getClass()},generation,decoded);req(snapshot().size()==count+1,"async import plus concurrent measured overlay merged");
        String exported=WatchStats268.exportRows(snapshot(),17);req(new JSONObject(exported).getLong("retainedAfter")==17,"export retains trim boundaries");
        long start=System.nanoTime();List<WatchStats268.Entry> large=new ArrayList<>();for(int i=0;i<4096;i++){WatchStats268.Entry copy=e.copy();copy.session="s"+i;large.add(copy);}String encoded=encode(large);long mid=System.nanoTime();req(WatchStats268.parse(encoded).size()==4096,"stress");long end=System.nanoTime();
        System.out.println("PASS schema 1/2, privacy, positive cache classification, actual hour split, speed/quality/seek/Live, DST, 4096 rows. Host encode ms="+(mid-start)/1e6+" parse ms="+(end-mid)/1e6+" bytes="+encoded.length());
    }
}
