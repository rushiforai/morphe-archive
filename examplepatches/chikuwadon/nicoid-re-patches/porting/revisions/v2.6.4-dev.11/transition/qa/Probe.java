package e.e.a;

import android.view.View;
import java.util.LinkedHashMap;

public class Probe {
    static String events;
    static int mode, count;
    static void prune() { events += "prune "; }
    static void install() { events += "install "; }
    static void discard() { events += "discard "; }
    static void failed() { events += "failed "; }
    static View show() { events += "show "; return new View(); }
    static boolean current(VideoTabInlineController248 host, VideoTabInlineController248$Request req) {
        return req == host.pending;
    }
    static void dispatch(VideoTabInlineController248 host) {
        events += "fetch ";
        if (mode == 1) throw new IllegalStateException("rejected");
        if (mode == 2) host.pending = null;
        if (mode == 3) host.pending = new VideoTabInlineController248$Request();
    }
    static void test(boolean create, int page, boolean select, int scenario, String expected) {
        events = "";
        mode = scenario;
        VideoTabInlineController248 host = new VideoTabInlineController248();
        VideoTabInlineController248$Request req = new VideoTabInlineController248$Request();
        req.tab = new SavedTabs227$Tab(); req.tab.id = "slot";
        req.create = create; req.page = page; req.selectionOnly = select; req.id = "sm123";
        host.pending = scenario == 4 ? null : req;
        host.parked = new LinkedHashMap();
        if (!create) {
            VideoTabInlineController248$Parked cached = new VideoTabInlineController248$Parked();
            cached.tab = req.tab;
            cached.entry = new VideoTabHistory248$Entry();
            cached.entry.videoId = scenario == 5 ? "sm456" : req.id;
            cached.entry.page = scenario == 6 ? 0 : page;
            host.parked.put(req.tab.id, cached);
        }
        if (scenario == 7) host.infoLoading266 = new View();
        new VideoTabInlineController248$3(host, req).run();
        if (!events.trim().equals(expected)) throw new AssertionError(expected + " got " + events);
        count++;
    }
    public static void main(String[] args) {
        test(true,1,false,0,"fetch prune show");
        test(true,1,false,1,"fetch prune failed");
        test(true,1,false,2,"fetch prune discard");
        test(true,1,false,3,"fetch prune discard");
        test(true,1,false,4,"discard");
        test(true,1,false,7,"fetch prune");
        test(false,1,true,5,"prune fetch show");
        test(false,1,true,6,"prune fetch show");
        test(false,1,false,0,"prune fetch show");
        test(false,1,false,1,"prune fetch failed");
        for (int page = 0; page < 3; page++) {
            test(false,page,true,0,"prune install");
            if (page != 1) test(true,page,false,0,"prune install");
        }
        System.out.println("Info request paths passed " + count + " host cases");
    }
}
