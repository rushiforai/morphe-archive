#!/usr/bin/env python3
"""Fix startup hangs (TwitchStartup) against a start screen double that routes as Twitch's does (no APK).

Twitch's route method opens nothing while the intent holds a Branch link, and its Branch callback clears or
replaces that link before it routes. Pins: a normal start without an answer opens after 5 s, once; a Branch link
opens its page when Branch answers after 5 s but within its own limit, opens Home when Branch fails or never
answers, and never both; a late answer routes nothing twice; the switch off leaves everything to Twitch.
"""
import sys
from pathlib import Path
sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run

ANDROID = {
    'android/net/Uri.java': '''package android.net; public class Uri {
        private final java.net.URI uri; private Uri(java.net.URI u){uri=u;}
        public static Uri parse(String s){return new Uri(java.net.URI.create(s));}
        public boolean isHierarchical(){return !uri.isOpaque();}
        public String getHost(){return uri.getHost();}
        public String getQueryParameter(String name){
            if(uri.isOpaque())throw new UnsupportedOperationException("This isn't a hierarchical URI.");
            if(uri.getQuery()!=null)for(String pair:uri.getQuery().split("&"))
                if(pair.startsWith(name+"="))return pair.substring(name.length()+1);
            return null;}
        public String toString(){return uri.toString();} }''',
    'android/content/Intent.java': '''package android.content; public class Intent {
        private android.net.Uri data;
        public android.net.Uri getData(){return data;}
        public Intent setData(android.net.Uri d){data=d;return this;} }''',
    'android/app/Activity.java': '''package android.app; public class Activity extends android.content.ContextWrapper {
        public android.content.Intent intent; public boolean finishing, destroyed;
        public android.content.Intent getIntent(){return intent;}
        public boolean isFinishing(){return finishing;} public boolean isDestroyed(){return destroyed;}
        public android.view.Window getWindow(){return null;} }''',
}

PROBE = r'''
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import io.github.jordanwoodson.extension.shared.twitch.TwitchStartup;
import java.util.*;

public class TwitchStartupProbe {
    static final String LINK = "https://twitch.app.link/abc123";

    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static boolean branchLink(Uri uri) {
        return uri != null && (List.of("twitch.app.link", "twitch.test-app.link").contains(uri.getHost())
                || uri.getQueryParameter("link_click_id") != null);
    }

    /** Twitch's start screen: what route() (LandingActivity.p) opened, in order. */
    public static class Landing extends android.app.Activity {
        final List<String> opened = new ArrayList<>();
        Landing(String link) {
            intent = new Intent().setData(link == null ? null : Uri.parse(link));
            TwitchStartup.watchStart(this, "route");
        }
        private void route() {
            if (!TwitchStartup.firstRoute(this)) return;
            if (branchLink(intent.getData())) return;
            opened.add(intent.getData() == null ? "home" : intent.getData().toString());
            finishing = true;
        }
        /** Branch found the page, or (null) failed: the intent changes first, then the screen routes. */
        void branch(String page) {
            if (page != null) intent.setData(Uri.parse(page));
            else if (branchLink(intent.getData())) intent.setData(null);
            route();
        }
        void after(long millis, List<String> expected, String what) {
            Handler.advance(millis);
            check(opened.equals(expected), what + ": " + opened);
        }
    }

    public static void main(String[] args) {
        Settings.values.put("fix_stuck_start", "true");
        List<String> none = List.of(), home = List.of("home"), page = List.of("https://www.twitch.tv/twitch");

        Landing start = new Landing(null);
        start.after(4999, none, "normal start before 5 s");
        start.after(1, home, "normal start at 5 s");
        start.finishing = false;
        start.branch(null);
        start.after(60000, home, "an answer after the fallback opens nothing again");

        Landing direct = new Landing("https://www.twitch.tv/twitch");
        direct.after(5000, page, "a plain Twitch link keeps its 5 s and its page");

        for (String link : List.of(LINK, "https://twitch.test-app.link/x", "https://www.twitch.tv/?link_click_id=1")) {
            Landing never = new Landing(link);
            never.after(15999, none, link + " waits for Branch's own limit");
            never.after(1, home, link + " opens Home when Branch never answers");
            Landing late = new Landing(link);
            late.after(9000, none, link + " still waiting at 9 s");
            late.branch(page.get(0));
            late.after(60000, page, link + " answered at 9 s opens its page, once");
            Landing failed = new Landing(link);
            failed.after(9000, none, link + " still waiting at 9 s");
            failed.branch(null);
            failed.after(60000, home, link + " failed at 9 s opens Home, once");
            Landing quick = new Landing(link);
            quick.after(500, none, link + " waiting");
            quick.branch(page.get(0));
            quick.after(60000, page, link + " answered at once");
        }

        Landing ignored = new Landing(LINK);
        ignored.route();
        ignored.branch(page.get(0));
        ignored.after(60000, page, "a route call Twitch ignores doesn't use up the one that counts");

        Landing left = new Landing(LINK);
        left.after(6000, none, "waiting");
        left.destroyed = true;
        left.after(60000, none, "a start screen that is gone routes nothing");
        Landing opaque = new Landing("mailto:a@b.c");
        check(TwitchStartup.firstRoute(opaque) && !TwitchStartup.firstRoute(opaque), "a link without a host is no Branch link");
        Landing bare = new Landing(null);
        bare.intent = null;
        check(TwitchStartup.firstRoute(bare), "no intent");

        Settings.values.put("fix_stuck_start", "false");
        Landing off = new Landing(LINK);
        off.after(60000, none, "switch off: Twitch waits");
        check(TwitchStartup.firstRoute(off) && TwitchStartup.firstRoute(off), "switch off: every route goes through");
        System.out.println("PASS: a start without an answer opens after 5 s, a Branch link gets 16 s and then Home, "
                + "answers in between open the link's page, nothing opens twice, switch off untouched");
    }
}
'''

if __name__ == '__main__':
    run('TwitchStartupProbe', ['twitch/TwitchStartup.java'], PROBE, extra=ANDROID)
