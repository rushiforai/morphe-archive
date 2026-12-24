import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import com.sun.net.httpserver.HttpServer;
import io.github.jordanwoodson.extension.shared.twitch.TwitchBackupStream;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.LurkHttp;

@SuppressWarnings("unchecked")
public class TwitchAsyncProbe {
    static final Class<?> TYPE=TwitchBackupStream.class;
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    static Object call(Object obj,String name,Object... args)throws Exception {
        Class<?> type=obj instanceof Class?(Class<?>)obj:obj.getClass();
        for(Method m:type.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length){m.setAccessible(true);try{return m.invoke(obj instanceof Class?null:obj,args);}catch(InvocationTargetException e){throw new RuntimeException(e.getCause());}}
        throw new NoSuchMethodException(name);
    }
    static Object get(Object obj,String name)throws Exception{Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(obj);}
    static void set(Object obj,String name,Object value)throws Exception{Field f=obj.getClass().getDeclaredField(name);f.setAccessible(true);f.set(obj,value);}
    static Object make(String name,Object... args)throws Exception{Class<?> c=Class.forName(TYPE.getName()+"$"+name);for(Constructor<?> ctor:c.getDeclaredConstructors())if(ctor.getParameterCount()==args.length){ctor.setAccessible(true);return ctor.newInstance(args);}throw new AssertionError(name);}
    static String playlist(long first,String prefix){return "#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXT-X-MEDIA-SEQUENCE:"+first+"\n#EXTINF:2,live\n"+prefix+"1.ts\n#EXTINF:2,live\n"+prefix+"2.ts\n";}
    static long now(){return System.nanoTime()/1000000;}
    static void http(String scenario)throws Exception{
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.setExecutor(Executors.newCachedThreadPool(r->{Thread t=new Thread(r);t.setDaemon(true);return t;}));
        server.createContext("/",exchange->{try{
            if(scenario.equals("headers"))Thread.sleep(180);
            if(scenario.equals("cancel-http"))Thread.sleep(700);
            exchange.sendResponseHeaders(200,0);
            try(OutputStream out=exchange.getResponseBody()){
                if(scenario.equals("oversize")){out.write(new byte[2*1024*1024]);}
                else for(int i=0;i<12;i++){out.write('x');out.flush();Thread.sleep(60);}
            }
        }catch(Exception ignored){}finally{exchange.close();}});server.start();
        try {
            if(scenario.equals("cancel-http")){Thread cancel=new Thread(()->{try{Thread.sleep(100);}catch(Exception ignored){}Settings.values.put("avoid_stitched_ads","false");});cancel.start();}
            long start=now();long deadline=now()+300;
            Object result=call(TYPE,"http","http://127.0.0.1:"+server.getAddress().getPort()+"/",null,deadline);
            long took=now()-start;
            check(result==null,"unbounded "+scenario+" response accepted after "+took+" ms");
            check(took<(scenario.equals("cancel-http")?350:650),"absolute deadline overrun "+scenario+": "+took+" ms");
        } finally{server.stop(0);}
    }
    static void stale(String scenario)throws Exception{
        Object rendition=make("Rendition","v","http://127.0.0.1:1/current.m3u8",720,1000L);
        Map<String,Object> variants=new HashMap<>();variants.put("v",rendition);
        Object stream=make("Stream","https://usher.ttvnw.net/api/channel/hls/a.m3u8","a",variants);
        Object own=get(stream,"own"),known=make("Media",stream,rendition);
        call(TYPE,"onMedia",known,own,playlist(100,"own"));
        if (scenario.equals("timeline")) {
            Class<?> type = Class.forName(TYPE.getName() + "$Playlist");
            String sequence = "#EXT-X-DISCONTINUITY-SEQUENCE:";
            String marker = "#EXT-X-DISCONTINUITY\n";
            String original = playlist(100, "main").replace("#EXT-X-TARGET", sequence + "7\n#EXT-X-TARGET")
                    .replace("main1.ts\n", "main1.ts\n" + marker);
            call(TYPE, "serve", known, call(type, "parse", original), own);
            Object trimmed = call(call(type, "parse", original), "trimmedBelow", 102L);
            check(((String) call(trimmed, "text")).contains(sequence + "8\n"), "trim lost a native boundary");
            Object backup = make("Source", variants, 0L, null, true, "backup");
            String overlap = playlist(101, "backup").replace("#EXT-X-TARGET", sequence + "38\n#EXT-X-TARGET")
                    .replace("backup1.ts\n", "backup1.ts\n" + marker);
            String switched = (String) call(TYPE, "serve", known, call(type, "parse", overlap), backup);
            check(switched.contains(sequence + "7\n") && switched.split(marker).length == 3,
                    "switch lost the old boundary or doubled the new one");
            String next = (String) call(TYPE, "serve", known, call(type, "parse", playlist(102, "backup")), backup);
            check(next.contains(sequence + "8\n") && next.contains(marker), "overlapping boundary lost");
            String moved = (String) call(TYPE, "serve", known, call(type, "parse", playlist(103, "backup")), backup);
            check(moved.contains(sequence + "9\n") && !moved.contains(marker), "sliding past switch reset the clock");
            check(moved.equals(call(TYPE, "serve", known, call(type, "parse", playlist(102, "old")), backup)),
                    "a late reload moved the live edge backwards");
            String back = (String) call(TYPE, "serve", known, call(type, "parse", playlist(104, "main")), own);
            check(back.contains(sequence + "9\n") && back.contains(marker), "return lost the backup clock");
            String later = (String) call(TYPE, "serve", known, call(type, "parse", playlist(106, "main")), own);
            check(later.contains(sequence + "10\n") && !later.contains(marker), "return boundary lost");
            return;
        }
        if (scenario.equals("midroll")) {
            Class<?> type = Class.forName(TYPE.getName() + "$Playlist");
            String live = playlist(100, "live");
            String cue = "#EXT-X-DATERANGE:ID=\"next\",CLASS=\"twitch-stitched-ad\",START-DATE=\"2026-01-01T00:00:00Z\"\n";
            String prefetch = "#EXT-X-TWITCH-PREFETCH:next.ts\n";
            Object upcoming = call(type, "parse", live + cue + prefetch);
            check((Boolean) call(upcoming, "hasAdAfter", 101L), "a break announced before its first EXTINF was missed");
            check(!(Boolean) call(upcoming, "hasAdAfter", 105L), "a stale response restarted a break");
            for (String tail : List.of(prefetch, cue.replace("stitched-ad", "ad-quartile"),
                    cue.replace("stitched-ad", "session"), cue.replace("CLASS=", "X-CLASS="))) {
                Object clean = call(type, "parse", live + tail);
                check(!(Boolean) call(clean, "hasAdAfter", 101L), "spurious break on " + tail);
            }
            Object lost = call(type, "parse", "#EXTM3U\n");
            check(call(TYPE, "resume", variants, "m", upcoming, lost, 101L) == null,
                "returned to the main playlist while an ad was pending");
            String past = playlist(100, "ad").replace(",live", ",Amazon|123") + "#EXTINF:2,live\nresumed.ts\n";
            Object resumed = call(TYPE, "resume", variants, "m", call(type, "parse", past), lost, 101L);
            check(resumed != null, "could not resume after the break");
            String result = (String) call(get(resumed, "first"), "text");
            check(result.contains("resumed.ts") && !result.contains("Amazon") && !result.contains("ad1.ts"),
                "resumed playlist retained media from the old break");
            // A later break that has to play still needs its cues for Mute live ads.
            set(stream, "current", resumed);
            set(stream, "main", resumed);
            Settings.values.put("avoid_stitched_ads", "false");
            String fallback = (String) call(TYPE, "onMedia", known, resumed, live + cue + prefetch);
            check(fallback.contains(cue), "lost the next break's mute cue after switching off");
            return;
        }
        if(scenario.equals("partial-stale")){String result=(String)call(TYPE,"onMedia",known,own,playlist(99,"late"));check(result!=null&&result.contains("#EXT-X-MEDIA-SEQUENCE:100\n"),"overlapping late playlist regressed sequence");return;}
        if(scenario.equals("same-stale")){String result=(String)call(TYPE,"onMedia",known,own,playlist(90,"late"));check(result!=null&&!result.contains("late1.ts"),"same-source stale response regressed the playlist");return;}
        if(scenario.equals("all-stale")){
            Object parsed=call(Class.forName(TYPE.getName()+"$Playlist"),"parse",playlist(10,"old"));
            Object trimmed=call(parsed,"trimmedBelow",100L);
            check(((String)call(trimmed,"text")).contains("#EXT-X-MEDIA-SEQUENCE:100\n"),"entirely stale playlist regressed sequence");
            check(!((String)call(trimmed,"text")).contains("old1.ts"),"entirely stale segments retained");return;
        }
        Object current=make("Source",variants,0L,null,true,"backup");set(stream,"current",current);set(get(stream,"timeline"),"source",current);
        if(scenario.equals("first-stale")) {set(get(stream,"timeline"),"last",-1L);set(known,"servedFirst",-1L);set(known,"servedLast",-1L);try{set(known,"lastPlaylist",null);}catch(NoSuchFieldException ignored){}}
        if(scenario.equals("disabled")){
            Field f=TYPE.getDeclaredField("media");f.setAccessible(true);((Map)f.get(null)).put("http://own/a.m3u8",known);
            Settings.values.put("avoid_stitched_ads","false");
            // Mid-break: the player keeps the picture-by-picture session, numbered as served, until the break
            // is over. Its own playlist now would move the media sequence back.
            check(TwitchBackupStream.requestUrl(new Object(),"http://own/a.m3u8").equals("http://127.0.0.1:1/current.m3u8"),
                "switching off mid-break sent the player to its own, differently numbered playlist");
            String during=(String)call(TYPE,"onMedia",known,current,playlist(500,"backup"));
            check(during!=null&&during.contains("backup1.ts")&&get(stream,"current")==current,"switching off mid-break dropped the served backup");
            // A stream this never changed is left alone, and no new break starts while off.
            set(stream,"current",own);
            check(TwitchBackupStream.requestUrl(new Object(),"http://own/a.m3u8").equals("http://own/a.m3u8"),"disabled patch still redirects an unchanged stream");
            String ads=playlist(102,"own").replace(",live",",Advertisement");
            check(call(TYPE,"onMedia",known,own,ads)==null&&get(stream,"current")==own,"a break started while switched off");
            return;
        }
        if(scenario.equals("proxy")){
            // Playlist proxy: masters come from the proxy's host (including channel-only URLs), so no
            // stream is tracked and every playlist passes unchanged.
            for(String url:new String[]{"https://proxy.example/api/channel/hls/a.m3u8?token=t",
                    "https://proxy.example/live/a",
                    "https://proxy.example/playlist?url="+URLEncoder.encode("https://usher.ttvnw.net/api/channel/hls/a.m3u8","UTF-8")}){
                check(!(Boolean)call(TYPE,"isUsherMaster",url),"proxied master taken for usher: "+url);
                Request req=new Request(){public String getUrl(){return url;}};
                check(!TwitchBackupStream.consume(null,req,null),"proxied master consumed");
            }
            check((Boolean)call(TYPE,"isUsherMaster","https://usher.ttvnw.net/api/channel/hls/a.m3u8"),"usher master not recognized");
            return;
        }
        if(scenario.equals("first-stale")) {
            try {call(TYPE,"onMedia",known,own,playlist(90,"late"));throw new AssertionError("first retired response synthesized a playlist instead of failing");}
            catch(RuntimeException expected) {check(expected.getCause()!=null&&expected.getCause().getClass().getSimpleName().equals("UnavailablePlaylist"),"unexpected first-response failure: "+expected);}
            return;
        }
        String result=(String)call(TYPE,"onMedia",known,own,playlist(90,"late"));
        check(get(get(stream,"timeline"),"source")==current,"delayed clean old-source response changed served source");
        check(result!=null&&!result.contains("late1.ts"),"delayed old-source body leaked after source transition");
    }
    public interface Provider {int writeTo(ByteBuffer buffer)throws IOException;}
    public static class Consumer {private final Provider provider;Consumer(Provider p){provider=p;}}
    public static class Request {volatile boolean cancelled;public String getUrl(){return "https://usher.ttvnw.net/api/channel/hls/a.m3u8";} public boolean isCancelled(){return cancelled;}public Object lock(){return this;}}
    public interface Callback {void onData(ByteBuffer b,boolean last);void onError(Exception e);}
    static void provider(String scenario)throws Exception{
        CountDownLatch entered=new CountDownLatch(1),release=new CountDownLatch(1);Request req=new Request();int[] calls={0};
        Consumer consumer=new Consumer(b->{entered.countDown();while(true)try{release.await();break;}catch(InterruptedException ignored){}return -1;});
        Callback cb=new Callback(){public void onData(ByteBuffer b,boolean last){calls[0]++;}public void onError(Exception e){calls[0]++;}};
        ExecutorService executor=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r);t.setDaemon(true);return t;});
        Future<?> done=executor.submit(()->TwitchBackupStream.consume(consumer,req,cb));
        try{check(entered.await(2,TimeUnit.SECONDS),"provider not entered");
            if(scenario.equals("cancel-provider")){req.cancelled=true;try{done.get(600,TimeUnit.MILLISECONDS);}catch(TimeoutException e){throw new AssertionError("cancelled consumer stuck in provider read");}check(calls[0]==0,"cancelled request delivered");}
            else{try{done.get(7,TimeUnit.SECONDS);}catch(TimeoutException e){throw new AssertionError("consumer deadline did not bound blocked provider");}}
        }finally{release.countDown();executor.shutdownNow();}
    }
    static void saturatedProviders()throws Exception {
        CountDownLatch entered=new CountDownLatch(3),release=new CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger reads=new java.util.concurrent.atomic.AtomicInteger();
        List<Request> requests=new ArrayList<>();List<Future<?>> futures=new ArrayList<>();
        ExecutorService callers=Executors.newFixedThreadPool(20,r->{Thread t=new Thread(r);t.setDaemon(true);return t;});
        Callback cb=new Callback(){public void onData(ByteBuffer b,boolean last){}public void onError(Exception e){}};
        try {
            for(int i=0;i<20;i++){Request req=new Request();requests.add(req);
                Consumer consumer=new Consumer(b->{reads.incrementAndGet();entered.countDown();while(true)try{release.await();break;}catch(InterruptedException ignored){}return -1;});
                futures.add(callers.submit(()->TwitchBackupStream.consume(consumer,req,cb)));}
            check(entered.await(2,TimeUnit.SECONDS),"provider workers did not start");Thread.sleep(100);
            check(reads.get()==3,"unbounded blocked provider workers: "+reads.get());
            for(Request req:requests)req.cancelled=true;
            for(Future<?> future:futures)future.get(600,TimeUnit.MILLISECONDS);
            release.countDown();Thread.sleep(100);
            check(reads.get()==3,"cancelled queued provider work started after release");
        } finally {release.countDown();callers.shutdownNow();}
    }
    static void adTimeout(String scenario)throws Exception {
        CountDownLatch started=new CountDownLatch(1),release=new CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger requests=new java.util.concurrent.atomic.AtomicInteger();
        LurkHttp.exchange=request->{requests.incrementAndGet();started.countDown();
            while(true)try{release.await();break;}catch(InterruptedException ignored){}
            return new LurkHttp.Response(503,new ByteArrayInputStream(new byte[0]));};
        Object rendition=make("Rendition","v","http://own/a.m3u8",720,1000L);
        Map<String,Object> variants=new HashMap<>();variants.put("v",rendition);
        Object stream=make("Stream","https://usher.ttvnw.net/api/channel/hls/a.m3u8","a",variants);
        Object known=make("Media",stream,rendition);Field media=TYPE.getDeclaredField("media");media.setAccessible(true);((Map)media.get(null)).put("http://own/a.m3u8",known);
        String ad=playlist(100,"own").replace(",live",",Advertisement");byte[] bytes=ad.getBytes(StandardCharsets.UTF_8);int[] at={0};
        Consumer consumer=new Consumer(b->{if(at[0]>0)return -1;b.put(bytes);at[0]++;return bytes.length;});
        Request req=new Request(){public String getUrl(){return "http://own/a.m3u8";}};
        ByteArrayOutputStream delivered=new ByteArrayOutputStream();int[] errors={0};
        Callback cb=new Callback(){public void onData(ByteBuffer b,boolean last){while(b.hasRemaining())delivered.write(b.get());}public void onError(Exception e){errors[0]++;}};
        ExecutorService executor=Executors.newSingleThreadExecutor();Future<?> done=executor.submit(()->TwitchBackupStream.consume(consumer,req,cb));
        try{check(started.await(2,TimeUnit.SECONDS),"backup discovery did not start");
            if(scenario.equals("cancel-chain")){req.cancelled=true;done.get(600,TimeUnit.MILLISECONDS);release.countDown();Thread.sleep(100);
                check(requests.get()==1&&delivered.size()==0&&errors[0]==0,"cancelled discovery chained or delivered");}
            else{done.get(7,TimeUnit.SECONDS);check(errors[0]==0&&delivered.toString("UTF-8").equals(ad),"expired discovery lost existing ad fallback");}
        }finally{release.countDown();executor.shutdownNow();}
    }

    static void subsequentHook(String scenario) throws Exception {
        CountDownLatch entered = new CountDownLatch(1), release = new CountDownLatch(1);
        LurkHttp.exchange = request -> {
            entered.countDown();
            while (true) try { release.await(); break; } catch (InterruptedException ignored) {}
            return new LurkHttp.Response(200, new ByteArrayInputStream(playlist(100,"main").getBytes(StandardCharsets.UTF_8)));
        };
        Object rendition = make("Rendition", "v", "https://own/a.m3u8", 720, 1000L);
        Map<String,Object> variants = new HashMap<>(); variants.put("v", rendition);
        Object stream = make("Stream", "https://usher.ttvnw.net/api/channel/hls/a.m3u8", "a", variants);
        Object backup = make("Source", variants, 0L, null, true, "backup");
        set(stream, "current", backup);
        Object known = make("Media", stream, rendition);
        Field media = TYPE.getDeclaredField("media"); media.setAccessible(true);
        ((Map)media.get(null)).put("https://own/a.m3u8", known);
        Request req = new Request() { public String getUrl() { return "https://own/a.m3u8"; } };
        TwitchBackupStream.requestUrl(req, req.getUrl());
        byte[] bytes = playlist(100,"backup").getBytes(StandardCharsets.UTF_8); int[] at = {0};
        Consumer consumer = new Consumer(b -> { if (at[0]++ > 0) return -1; b.put(bytes); return bytes.length; });
        ByteArrayOutputStream delivered=new ByteArrayOutputStream();int[] failures={0};
        Callback cb = new Callback() { public void onData(ByteBuffer b, boolean last) {while(b.hasRemaining())delivered.write(b.get());} public void onError(Exception e) {failures[0]++;} };
        ExecutorService callers = Executors.newFixedThreadPool(2, r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
        try {
            Future<?> consume = callers.submit(() -> TwitchBackupStream.consume(consumer, req, cb));
            check(entered.await(2,TimeUnit.SECONDS), "main fetch not started");
            if(scenario.equals("stream-lock")){req.cancelled = true;consume.get(600,TimeUnit.MILLISECONDS);}
            set(known, "unanswered", 3);
            // Mute live ads has to hear of the return at once: a cue for the break that now plays must not be
            // taken for one read before the switch.
            Class<?> state = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchBackupState");
            Method changed = state.getDeclaredMethod("changed", String.class, boolean.class); changed.setAccessible(true);
            Method serving = state.getDeclaredMethod("serving", String.class); serving.setAccessible(true);
            changed.invoke(null, "a", true);
            check((Boolean) serving.invoke(null, "a"), "a stream on its backup did not count as serving it");
            Future<?> request = callers.submit(() -> TwitchBackupStream.requestUrl(new Object(), "https://own/a.m3u8"));
            try { request.get(600,TimeUnit.MILLISECONDS); }
            catch (TimeoutException e) { throw new AssertionError("HTTP retained stream monitor and blocked requestUrl"); }
            Object expected=get(stream,"main");check(get(stream,"current")==expected,"unanswered backup did not return to main");
            check(!(Boolean) serving.invoke(null, "a"), "the return from an unanswered backup was not told to Mute live ads");
            release.countDown();consume.get(1,TimeUnit.SECONDS);Thread.sleep(80);
            check(get(stream,"current")==expected,"late HTTP overwrote the newer source generation");
            check((Integer)get(stream,"mainFailures")==0&&(Long)get(stream,"freshAfter")==0L,
                    "late HTTP mutated retry state after its generation retired");
            check(!delivered.toString("UTF-8").contains("backup1.ts"),"late generation delivered retired backup segments");
            if(scenario.equals("stream-generation"))check(delivered.size()==0&&failures[0]==1,"first retired response delivered a manufactured empty instead of onError");
        } finally { release.countDown(); callers.shutdownNow(); }
    }
    // Shapes of Twitch's mid-rolls ----------------------------------------------------------------

    static String time(long segment) { return String.format("2026-01-01T00:%02d:%02d.000Z", segment * 2 / 60 % 60, segment * 2 % 60); }
    static String adCue(long at) {
        return "#EXT-X-DATERANGE:ID=\"stitched-ad-1\",CLASS=\"twitch-stitched-ad\",START-DATE=\"" + time(at) + "\",DURATION=4.0\n";
    }

    /** Segments from [first] on, two seconds each: "l" one of the stream, "a" an ad. The time of number n is n's in every session. */
    static String window(long first, String kinds, String prefix, long shift) {
        StringBuilder out = new StringBuilder("#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXT-X-MEDIA-SEQUENCE:" + (first + shift) + "\n");
        out.append("#EXT-X-MAP:URI=\"").append(prefix).append(".mp4\"\n");
        for (int i = 0; i < kinds.length(); i++) {
            boolean ad = kinds.charAt(i) == 'a';
            if (i > 0 && kinds.charAt(i) != kinds.charAt(i - 1)) out.append(ad ? adCue(first + i) : "").append("#EXT-X-DISCONTINUITY\n");
            out.append("#EXT-X-PROGRAM-DATE-TIME:").append(time(first + i)).append("\n#EXTINF:2.000,").append(ad ? "Amazon|1" : "live")
                    .append('\n').append(prefix).append(first + i).append(".mp4s\n");
        }
        return out.toString();
    }

    static String tagsOf(String playlist, String uri) {
        String before = playlist.substring(0, playlist.indexOf(uri + "\n"));
        return before.substring(before.lastIndexOf(".mp4s\n") + 1);
    }

    static final String LIVE = "X-TV-TWITCH-STREAM-SOURCE=\"live\"";

    static void midrolls(String scenario) throws Exception {
        Map<String, Object> variants = new HashMap<>();
        Object high = make("Rendition", "v", "http://own/a.m3u8", 720, 1000L), low = make("Rendition", "w", "http://own/b.m3u8", 160, 100L);
        Object sound = make("Rendition", "s", "http://own/s.m3u8", 0, 10L);
        variants.put("v", high);
        variants.put("w", low);
        Map<String, Object> pictures = new HashMap<>();
        pictures.put("p", make("Rendition", "p", "http://backup/p.m3u8", 360, 300L));
        Object stream = make("Stream", "https://usher.ttvnw.net/api/channel/hls/a.m3u8", "a", variants), own = get(stream, "own");
        Object known = make("Media", stream, high), other = make("Media", stream, low), audio = make("Media", stream, sound);
        Field field = TYPE.getDeclaredField("media");
        field.setAccessible(true);
        Map<Object, Object> media = (Map<Object, Object>) field.get(null);
        media.put("http://own/a.m3u8", known);
        media.put("http://own/b.m3u8", other);
        media.put("http://own/s.m3u8", audio);
        Object backup = make("Source", pictures, -4900L, null, true, "backup");
        java.util.concurrent.atomic.AtomicInteger asked = new java.util.concurrent.atomic.AtomicInteger();
        LurkHttp.exchange = request -> {
            asked.incrementAndGet();
            return new LurkHttp.Response(503, new ByteArrayInputStream(new byte[0]));
        };
        Class<?> type = Class.forName(TYPE.getName() + "$Playlist");
        if (scenario.equals("init-section")) {
            String kept = (String) call(call(call(type, "parse", window(100, "llll", "own", 0)), "trimmedBelow", 102L), "text");
            check(tagsOf(kept, "own102.mp4s").contains("#EXT-X-MAP:URI=\"own.mp4\"") && kept.split("#EXT-X-MAP").length == 2,
                    "the segments kept lost their initialization section:\n" + kept);
        } else if (scenario.equals("announced")) {
            String live = window(100, "lll", "own", 0);
            String mark = "#EXT-X-PROGRAM-DATE-TIME:" + time(101);
            check((Boolean) call(call(type, "parse", live.replace(mark, adCue(103) + mark)), "hasAdAfter", 102L),
                    "a break announced before one of the stream's segments was missed");
            check(!(Boolean) call(call(type, "parse", live.replace(mark, adCue(90) + mark)), "hasAdAfter", 102L),
                    "the cue of a break long over started another one");
        } else if (scenario.equals("quality")) {
            // The break played, and the player changes its quality while the ads are still listed.
            set(stream, "retryAfter", Long.MAX_VALUE);
            call(TYPE, "onMedia", known, own, window(100, "ll", "own", 0));
            call(TYPE, "onMedia", known, own, window(100, "llaa", "own", 0));
            call(TYPE, "onMedia", known, own, window(100, "llaall", "own", 0));
            set(stream, "retryAfter", 0L);
            check(call(TYPE, "onMedia", other, own, window(100, "llaall", "low", 0)) == null && asked.get() == 0,
                    "ads the player got past in one quality started a break in the next");
        } else if (scenario.equals("ad-mode")) {
            // Ads played first, then a session without them takes over: only a cue of its own ends the app's ad mode.
            set(stream, "retryAfter", Long.MAX_VALUE);
            call(TYPE, "onMedia", known, own, window(100, "lla", "own", 0));
            String served = (String) call(TYPE, "serve", known, call(type, "parse", window(100, "llllll", "backup", 4900)), backup);
            check(tagsOf(served, "backup103.mp4s").contains(LIVE), "nothing tells the app that the ad is over:\n" + served);
            check(tagsOf(served, "backup105.mp4s").contains(LIVE), "a segment loaded ahead hides that the ad is over");
            check(!tagsOf(served, "backup102.mp4s").contains(LIVE), "a segment the player has was changed");
            String next = (String) call(TYPE, "serve", known, call(type, "parse", window(102, "lllll", "backup", 4900)), backup);
            check(tagsOf(next, "backup103.mp4s").contains(LIVE), "the cue was gone at the next refresh");
            // The usual case: the new session's next segments are only announced, and the player loads them from there.
            Object back = make("Source", variants, 0L, null, false, "main");
            String announced = (String) call(TYPE, "serve", known, call(type, "parse", window(103, "llll", "main", 0)
                    + "#EXT-X-TWITCH-PREFETCH:main107\n#EXT-X-TWITCH-PREFETCH:main108\n"), back);
            String[] ahead = announced.substring(announced.indexOf("main106.mp4s\n") + 13).split("#EXT-X-TWITCH-PREFETCH:");
            check(ahead[0].startsWith("#EXT-X-DISCONTINUITY\n") && ahead[0].contains(LIVE) && ahead[0].contains(time(107))
                    && !ahead[1].contains(LIVE) && !ahead[1].contains("DISCONTINUITY"), "announced segments lack what they get later:\n" + announced);
            String listed = (String) call(TYPE, "serve", known, call(type, "parse", window(103, "llllll", "main", 0)
                    + "#EXT-X-TWITCH-PREFETCH:main109\n"), back);
            String same = tagsOf(listed, "main107.mp4s");
            check(same.contains("#EXT-X-DISCONTINUITY\n") && same.contains(ahead[0].substring(ahead[0].indexOf("#EXT-X-DATERANGE"))),
                    "an announced segment changed when it was listed:\n" + listed);
            check(listed.substring(listed.indexOf("main108.mp4s")).contains(LIVE), "the second cue was not announced");
        } else if (scenario.equals("backup-cues")) {
            call(TYPE, "onMedia", known, own, window(100, "ll", "own", 0));
            String text = window(100, "lll", "backup", 4900).replace("#EXT-X-PROGRAM-DATE-TIME:" + time(102),
                    adCue(102) + "#EXT-X-PROGRAM-DATE-TIME:" + time(102));
            check(!((String) call(TYPE, "serve", known, call(type, "parse", text), backup)).contains("twitch-stitched-ad"),
                    "a cue without ads put the app in its ad mode");
        } else if (scenario.equals("backup-ads")) {
            // The picture-by-picture session was clean when Lurk took it, and gets the break's ads too.
            Class<?> state = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchBackupState");
            LurkHttp.exchange = request -> new LurkHttp.Response(200, new ByteArrayInputStream(
                    window(100, "lllaaaaa", "own", 0).getBytes(StandardCharsets.UTF_8)));
            List<String> told = new ArrayList<>();
            Class<?> listener = Class.forName(state.getName() + "$Listener");
            call(state, "listen", java.lang.reflect.Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[]{listener}, (proxy, method, values) -> {
                told.add((String) values[0]);
                return null;
            }));
            call(TYPE, "onMedia", known, own, window(100, "lll", "own", 0));
            set(stream, "current", backup);
            set(stream, "breakStart", now());
            call(state, "changed", "a", true);
            call(TYPE, "onMedia", known, backup, window(101, "lll", "backup", 4900));
            check((Boolean) call(state, "serving", "a"), "a clean picture-by-picture stream was not taken for one");
            String cueOnly = window(102, "lll", "backup", 4900) + adCue(105) + "#EXT-X-TWITCH-PREFETCH:next.mp4s\n";
            call(TYPE, "onMedia", known, backup, cueOnly);
            check((Boolean) call(state, "serving", "a"), "the cue of a break that the session doesn't have counted as an ad");
            String announced = cueOnly.replace("#EXT-X-TWITCH-PREFETCH", "#EXT-X-DISCONTINUITY\n#EXT-X-TWITCH-PREFETCH");
            String served = (String) call(TYPE, "onMedia", known, backup, announced);
            check(!(Boolean) call(state, "serving", "a"), "an ad announced in the picture-by-picture stream was missed");
            check(served.contains("twitch-stitched-ad"), "Mute live ads lost its cue:\n" + served);
            call(state, "changed", "a", true);
            set(stream, "backupAds", false);
            served = (String) call(TYPE, "onMedia", known, backup, window(103, "llaa", "backup", 4900));
            check(!(Boolean) call(state, "serving", "a") && !(Boolean) call(state, "serving", (Object) null), "Mute live ads was told that no ad plays");
            check(tagsOf(served, "backup105.mp4s").contains("twitch-stitched-ad"), "Mute live ads lost its cue:\n" + served);
            check(get(stream, "current") == backup, "the player was moved in the middle of an ad");
            // The mute that its cue starts must last: nothing may tell Mute live ads that the break is over yet.
            told.clear();
            call(TYPE, "onMedia", known, backup, window(104, "laaa", "backup", 4900));
            check(told.isEmpty() && !(Boolean) call(state, "serving", "a"), "the break was called over during its ads");
            LurkHttp.exchange = request -> new LurkHttp.Response(200, new ByteArrayInputStream(
                    window(103, "aaaaall", "own", 0).getBytes(StandardCharsets.UTF_8)));
            call(TYPE, "onMedia", known, backup, window(105, "aaaaa", "backup", 4900));
            check(!(Boolean) get(get(stream, "current"), "backup") && !(Boolean) call(state, "serving", "a"), "the player did not get its stream back");
            check(told.isEmpty(), "the sound came back before the last of the ads was over");
            // The next picture-by-picture session starts clean, and leaving that one ends what a stale cue started.
            check(!(Boolean) get(stream, "backupAds"), "the next session counts as one with ads");
            set(stream, "current", backup);
            call(TYPE, "leftBackup", stream);
            check(told.equals(List.of("a")), "a mute for a cue read before the switch would last");
        } else if (scenario.equals("sound-only")) {
            set(stream, "current", backup);
            set(stream, "main", own);
            Request request = new Request();
            check(TwitchBackupStream.requestUrl(request, "http://own/s.m3u8").equals("http://own/s.m3u8") && get(stream, "current") == own,
                    "sound only kept waiting for a session that has none");
            String sounds = window(100, "llaa", "sound", 0);
            check(call(TYPE, "onMedia", audio, own, sounds) == null, "sound only did not get its own playlist");
        } else if (scenario.equals("expired-return")) {
            // Back from a break on other numbers, the next switch takes too long: Twitch's numbers would be a jump.
            Object back = make("Source", variants, -50L, null, false, "main");
            set(stream, "current", back);
            set(stream, "main", back);
            String served = (String) call(TYPE, "serve", known, call(type, "parse", window(100, "lll", "own", 50)), back);
            LurkHttp.exchange = request -> { while (true) try { Thread.sleep(60000); } catch (InterruptedException ignored) { } };
            Request request = new Request() { public String getUrl() { return "http://own/a.m3u8"; } };
            check(TwitchBackupStream.requestUrl(request, "http://own/a.m3u8") != null, "no address");
            byte[] bytes = window(100, "lllaa", "own", 50).getBytes(StandardCharsets.UTF_8);
            int[] at = {0};
            ByteArrayOutputStream delivered = new ByteArrayOutputStream();
            Callback callback = new Callback() {
                public void onData(ByteBuffer b, boolean last) { while (b.hasRemaining()) delivered.write(b.get()); }
                public void onError(Exception e) { throw new AssertionError(e); }
            };
            check(TwitchBackupStream.consume(new Consumer(b -> { if (at[0]++ > 0) return -1; b.put(bytes); return bytes.length; }),
                    request, callback), "not consumed");
            check(delivered.toString("UTF-8").equals(served), "an expired switch served another session's numbers:\n" + delivered);
        } else if (scenario.equals("no-worker")) {
            CountDownLatch entered = new CountDownLatch(3), release = new CountDownLatch(1);
            ExecutorService callers = Executors.newFixedThreadPool(11, r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
            int[] errors = {0};
            Callback callback = new Callback() {
                public void onData(ByteBuffer b, boolean last) { }
                public void onError(Exception e) { errors[0]++; }
            };
            try {
                for (int i = 0; i < 11; i++) callers.submit(() -> TwitchBackupStream.consume(new Consumer(b -> {
                    entered.countDown();
                    while (true) try { release.await(); break; } catch (InterruptedException ignored) { }
                    return -1;
                }), new Request(), new Callback() { public void onData(ByteBuffer b, boolean last) { } public void onError(Exception e) { } }));
                check(entered.await(2, TimeUnit.SECONDS), "workers did not start");
                Thread.sleep(200);
                Consumer untouched = new Consumer(b -> { throw new AssertionError("read twice"); });
                Request request = new Request() { public String getUrl() { return "http://own/a.m3u8"; } };
                check(!TwitchBackupStream.consume(untouched, request, callback) && errors[0] == 0,
                        "with every worker busy the stream's own playlist failed instead of passing");
                check(!TwitchBackupStream.consume(untouched, new Request(), callback) && errors[0] == 0,
                        "with every worker busy a stream could not start");
                // Not once its numbers are Lurk's.
                set(stream, "current", backup);
                check(TwitchBackupStream.consume(untouched, request, callback) && errors[0] == 1,
                        "with every worker busy the player got another session's numbers");
            } finally {
                release.countDown();
                callers.shutdownNow();
            }
        }
    }
    static final List<String> MIDROLLS = List.of("init-section", "announced", "quality", "ad-mode", "backup-cues", "backup-ads", "sound-only",
            "expired-return", "no-worker");

    public static void main(String[] args)throws Exception{
        Settings.values.put("avoid_stitched_ads","true");String s=args[0];
        if(s.equals("stream-lock")||s.equals("stream-generation"))subsequentHook(s);
        else if(Arrays.asList("headers","trickle","oversize","cancel-http").contains(s))http(s);
        else if(s.equals("saturation"))saturatedProviders();
        else if(s.equals("ad-timeout")||s.equals("cancel-chain"))adTimeout(s);
        else if(Arrays.asList("blocked-provider","cancel-provider").contains(s))provider(s);
        else if(Arrays.asList("stale-source","first-stale","same-stale","timeline","midroll","partial-stale","all-stale","disabled","proxy").contains(s))stale(s);
        else if(MIDROLLS.contains(s))midrolls(s);
        else throw new AssertionError("unknown scenario "+s);
        System.out.println("PASS: Twitch async "+s);
    }
}
