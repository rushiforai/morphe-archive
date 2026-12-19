package app.template.extension;

import org.json.JSONObject;
import java.io.IOException;
import java.net.URLEncoder;
import android.os.SystemClock;
import android.util.LruCache;

/** Stage70b shared metadata cache. Images and native downloads remain local/CDN. */
final class TmdbRemote70 {
    private static final String ENDPOINT = "https://cinemana-tmdb-cache.cinemana.workers.dev";
    // Failures are isolated to the exact request. Even a quota response must
    // not prevent other titles from reading already-cached server data.
    private static final LruCache<String,Failure> FAILURES = new LruCache<>(128);
    static final class Failure extends IOException {
        final int status;
        final long until;
        Failure(int status,long until) { super("remote cache HTTP "+status); this.status=status; this.until=until; }
    }
    private TmdbRemote70() {}
    static boolean enabled() { return ENDPOINT.startsWith("https://") && ENDPOINT.endsWith(".workers.dev"); }
    private static String encode(String value) throws Exception { return URLEncoder.encode(value, "UTF-8"); }
    static JSONObject bundle(TmdbImages.Media m) throws Exception { return bundle(m,false); }
    static JSONObject bundle(TmdbImages.Media m,boolean heroFirst) throws Exception {
        JSONObject q=new JSONObject().put("type",m.tv?"tv":"movie")
            .put("title",m.title).put("year",m.year).put("season",m.tv&&!heroFirst?Math.max(0,m.season):0)
            .put("aliases",new org.json.JSONArray(m.aliases)).put("imdb",new org.json.JSONArray(m.imdbIds));
        return get("/v1/bundle?q="+encode(q.toString()), 10000);
    }
    static JSONObject lookup(String route) throws Exception { return get("/v1/lookup?route="+encode(route), 6500); }
    private static JSONObject get(String path, int readTimeout) throws Exception {
        if(!enabled()) throw new IOException("remote cache unavailable");
        Failure recent=FAILURES.get(path);
        if(recent!=null && SystemClock.elapsedRealtime()<recent.until)
            throw new Failure(recent.status,recent.until);
        long start=SystemClock.elapsedRealtime();
        try {
            JSONObject data=new JSONObject(new String(TmdbImages.bytes(ENDPOINT+path, 2*1024*1024, 1800, readTimeout),"UTF-8"));
            FAILURES.remove(path);
            return data;
        } catch(Exception e) {
            int status=e instanceof TmdbImages.HttpStatus ? ((TmdbImages.HttpStatus)e).status : 0;
            long now=SystemClock.elapsedRealtime();
            Failure failure=new Failure(status,now+(status==429?60000L:2000L));
            FAILURES.put(path,failure);
            CrashLog.note("Stage73 "+(path.startsWith("/v1/bundle")?"bundle":"lookup")
                    +" failure "+(status==0?e.getClass().getSimpleName():"HTTP "+status)+" "+(now-start)+"ms");
            throw failure;
        }
    }
}
