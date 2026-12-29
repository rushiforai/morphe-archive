package e.e.a;
import java.io.IOException;
import java.lang.reflect.Field;
import org.json.JSONObject;
import org.json.JSONArray;

/** Actual candidate JVM projection. Public metadata fixture contains no auth tokens, account identifiers or external fetches. */
public final class SeriesCases {
    static int checks;
    static void check(boolean b,String why){checks++;if(!b)throw new AssertionError(why);}
    static JSONObject video(String id)throws Exception{return new JSONObject().put("id",id);}
    static JSONObject envelope(Object series)throws Exception {
        return new JSONObject().put("meta",new JSONObject().put("status",200))
            .put("data",new JSONObject().put("series",series));
    }
    static JSONObject payload(String id,Object series)throws Exception {
        return new JSONObject().put("video",video(id)).put("series",series);
    }
    static JSONObject series(Object id,Object prev,Object next)throws Exception {
        return new JSONObject().put("id",id).put("title","単発ホラゲ")
            .put("thumbnailUrl","https://fixture.invalid/series.jpg")
            .put("video",new JSONObject().put("prev",prev).put("next",next));
    }
    static void bad(JSONObject input)throws Exception{
        try{SeriesMetadata215.parseResponse267(input,"sm47230968");throw new AssertionError("invalid response accepted");}
        catch(Exception e){check(e instanceof IOException,"not authoritative absence");}
    }
    static void scopeBad(String id,String key,NetworkTask task)throws Exception{
        try {SeriesMetadata215.guardScope267(id,key,task);throw new AssertionError("stale/cancelled request accepted");}
        catch(Exception e){check(e instanceof IOException,"scope failure");}
    }
    public static void main(String[] args)throws Exception{
        String id="sm47230968";
        // Observed anonymous watchV4 base has no series; lazy value is a
        // numeric ID and nested prev/next. Thumbnail URL is synthetic.
        JSONObject last=series(316145,video("sm47198427"),JSONObject.NULL);
        JSONObject result=SeriesMetadata215.parseResponse267(envelope(last),id);
        JSONObject read=result.getJSONObject("series");
        check(read.getInt("id")==316145,"reported series");
        check(read.getString("title").equals("単発ホラゲ"),"reported title");
        check(read.getString("thumbnailUrl").startsWith("https://"),"thumbnail preserved");
        check(read.getJSONObject("video").getJSONObject("prev").getString("id").equals("sm47198427"),"previous video");
        check(read.getJSONObject("video").isNull("next"),"series end");
        for(JSONObject s:new JSONObject[]{series("316145",JSONObject.NULL,video("sm2")),
                series(316145,video("sm1"),video("sm2")),last}){
            JSONObject parsed=SeriesMetadata215.parseResponse267(envelope(s),id);
            check(parsed.getJSONObject("series")==s,"first/middle/last metadata preserved");
            check(SeriesMetadata215.seriesFor267(parsed,id)==s,"same video direct display");
        }
        check(SeriesMetadata215.parseResponse267(envelope(JSONObject.NULL),id).isNull("series"),"explicit successful V4 null");
        check(SeriesMetadata215.seriesFor267(payload(id,JSONObject.NULL),id)==null,"non-authoritative null requires lazy");
        check(SeriesMetadata215.seriesFor267(new JSONObject().put("video",video(id)),id)==null,"missing series requires lazy");
        check(SeriesMetadata215.seriesFor267(payload("sm1",last),id)==null,"wrong video requires lazy");
        check(SeriesMetadata215.seriesFor267(payload(id,true),id)==null,"wrong type requires lazy");
        bad(new JSONObject().put("meta",new JSONObject().put("status",200)).put("data",new JSONObject()));
        bad(envelope(true)); bad(envelope(series(-1,JSONObject.NULL,JSONObject.NULL)));
        JSONObject invalid=series(316145,JSONObject.NULL,JSONObject.NULL).put("title",JSONObject.NULL);
        bad(envelope(invalid));
        bad(envelope(last).put("meta",new JSONObject().put("status",403)));
        bad(envelope(last).put("meta",new JSONObject().put("status",503)));
        bad(new JSONObject());
        // Observed list endpoint uses items[].content and items[].watchId.
        JSONArray list=new JSONArray();
        for(String v:new String[]{"sm1","sm47198427",id})list.put(
            new JSONObject().put("watchId",v).put("content",
                    video(v).put("thumbnailUrl","https://fixture.invalid/"+v+".jpg")));
        for(int i=0;i<list.length();i++){
            JSONObject item=list.getJSONObject(i);
            JSONObject content=CreatorData.video(item);
            check(DetailData.target(content).endsWith("/watch/"+item.getString("watchId")),"list item canonical target "+i);
            check(DetailData.thumbnail(content).contains(".jpg"),"list row thumbnail");
        }
        // Exercise the actual cache methods and clock boundary. No network.
        Field generation=SessionCookies194.class.getDeclaredField("generation");generation.setAccessible(true);
        generation.setLong(null,12L);
        android.os.SystemClock.now=0;
        String key=SeriesMetadata215.cacheKey267(id);
        SeriesMetadata215.CACHE.put(key,new SeriesMetadata215$Entry(result));
        check(SeriesMetadata215.cached(key)==result,"warm current cache");
        android.os.SystemClock.now=59999;
        check(SeriesMetadata215.cached(key)==result,"last valid TTL millisecond");
        android.os.SystemClock.now=60000;
        check(SeriesMetadata215.cached(key)==null,"expired metadata not reused");
        android.os.SystemClock.now=60001;
        SeriesMetadata215.CACHE.put(key,new SeriesMetadata215$Entry(result));
        NetworkTask task=new NetworkTask();
        SeriesMetadata215.guardScope267(id,key,task);
        generation.setLong(null,13L);
        String newKey=SeriesMetadata215.cacheKey267(id);
        check(!newKey.equals(key)&&SeriesMetadata215.cached(newKey)==null,"session change cannot reuse old metadata");
        scopeBad(id,key,task);
        task.cancel();
        scopeBad(id,newKey,task);
        NetworkTask delivery=new NetworkTask();
        SeriesMetadata215.beginDelivery267(delivery);
        check(SeriesMetadata215.currentDelivery267(delivery,false),"current queued request");
        check(SeriesMetadata215.currentDelivery267(delivery,true),"current queued result");
        check(!SeriesMetadata215.currentDelivery267(delivery,true),"one-shot callback");
        delivery=new NetworkTask();
        SeriesMetadata215.beginDelivery267(delivery);
        generation.setLong(null,14L);
        check(!SeriesMetadata215.currentDelivery267(delivery,true),"session changed after worker post");
        delivery=new NetworkTask();
        SeriesMetadata215.beginDelivery267(delivery);delivery.cancel();
        check(!SeriesMetadata215.currentDelivery267(delivery,true),"detached or cancelled callback");
        delivery=new NetworkTask();
        SeriesMetadata215.beginDelivery267(delivery);
        SeriesMetadata215.clear267();
        check(!SeriesMetadata215.currentDelivery267(delivery,true),"explicit clear invalidates queued callback");
        check(SeriesMetadata215.CACHE.isEmpty(),"explicit cache clearing");
        System.out.println("PASS actual series JSON, first/middle/last, failure and cache scope: "+checks+" assertions");
    }
}
