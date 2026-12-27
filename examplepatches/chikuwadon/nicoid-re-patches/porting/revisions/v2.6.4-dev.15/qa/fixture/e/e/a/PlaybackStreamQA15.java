package e.e.a;
import java.io.IOException;
import org.apache.http.client.CookieStore;
import nicoid.network238.ReadOnlyConnection239;

public class PlaybackStreamQA15 {
    static final String WATCH="https://www.nicovideo.jp/api/watch/v3/sm1", MEDIA="https://nvapi.nicovideo.jp/v1/threads";
    static int checks;
    public static class Worker { public CookieStore I; Worker(CookieStore i){I=i;} }
    static void ok(boolean condition,String message){++checks;if(!condition)throw new AssertionError(message);}
    static Worker setup(){SessionRuntimeQA14.setup(SessionRuntimeQA14.A,false,null);var c=SessionRuntimeQA14.ctx;ModernPlayback.captures=0;ReadOnlyConnection239.reset();return new Worker(SessionCookies194.local314(c));}
    static String call(Worker w,String url)throws Throwable{return PlaybackRequest217.request(w,url,null,null);}
    static void expect(Worker w,String url,String message)throws Throwable {
        try{call(w,url);throw new AssertionError("expected "+message);}catch(IOException ex){ok(ex.getMessage().contains(message),"unexpected failure");}
    }
    static void switchAtEof(){var ctx=SessionRuntimeQA14.ctx;ReadOnlyConnection239.beforeEof=()->SessionCookies194.saveExplicit314(ctx,SessionRuntimeQA14.B);}
    static void closed(int connections){ok(ReadOnlyConnection239.exchanges.size()==connections && ReadOnlyConnection239.exchanges.stream().allMatch(x->x.disconnected),"connections closed");}
    public static void main(String[] args)throws Throwable{
        var w=setup();ok(call(w,WATCH).equals(ReadOnlyConnection239.payload),"multi-chunk exact body");ok(ReadOnlyConnection239.reads>=4 && ReadOnlyConnection239.exchanges.get(0).streamClosed,"full body/EOF/close");closed(1);
        w=setup();switchAtEof();expect(w,WATCH,"Session changed");closed(1);ok(SessionRuntimeQA14.read().equals(SessionRuntimeQA14.B),"current account preserved");
        w=setup();ReadOnlyConnection239.redirect=WATCH;switchAtEof();expect(w,MEDIA,"Session changed");closed(2);ok(ReadOnlyConnection239.exchanges.get(1).streamClosed,"redirect Watch body closed");
        w=setup();ReadOnlyConnection239.redirect=MEDIA;switchAtEof();ok(call(w,WATCH).equals(ReadOnlyConnection239.payload),"redirect to non-Watch preserves completion policy");closed(2);
        w=setup();ReadOnlyConnection239.redirect="/api/watch/v3/sm2";ok(call(w,WATCH).equals(ReadOnlyConnection239.payload),"relative redirect body");closed(2);
        w=setup();ReadOnlyConnection239.redirect="https://example.invalid/api/watch/v3/sm1";expect(w,WATCH,"Unsupported playback API URL");closed(1);
        w=setup();ReadOnlyConnection239.length=33L*1024*1024;expect(w,WATCH,"response too large");closed(1);ok(ReadOnlyConnection239.reads==0,"limit before body read");
        System.out.println("PlaybackStreamQA15 "+checks+" actual request DEX checks (scripted transport)");
    }
}
