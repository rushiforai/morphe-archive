#!/usr/bin/env python3
"""Run Kick's production OkHttp interceptor (KickHttp) on the JVM with OkHttp and Android doubles.

Usage: python3 tests/kick/test_http.py
Requires the configured JDK; no APK, Android SDK or device. bin/test-kick-chat runs the same class against the
app's real OkHttp on ART; this check covers what that probe can't see, the toast.

Guest chat: with the switch on, a POST to Kick's message, reply and celebration endpoints fails as an I/O
error without reaching the network, and a toast on the main thread says why (issue 110: Kick's own answer to the
failure is "We encountered an issue sending your message. Please retry."). Refusals within two seconds share one
toast; everything else passes through without one; no context, no main looper or a toast that throws change
nothing about the refusal. With every switch off no interceptor is added; with 7TV emotes on, channel responses
are read and sends pass. Debug logging: the sign-in and account requests are logged by path and status only, or by the
kind of failure when no answer came, and the answer or the failure reaches Kick as it was.
"""
import sys
from pathlib import Path

sys.dont_write_bytecode = True
sys.path.insert(0, str(Path(__file__).resolve().parents[1] / 'shared'))
from host_java import run  # noqa: E402
from json_double import JSON_DOUBLE  # noqa: E402

# The interceptor and what it asks: Hide streams' lists and rules (tests/kick/test_streams.py).
HELPERS = ['kick/KickHttp.java', 'kick/KickStreams.java', 'StreamFilter.java', 'ChatFilter.java']

DOUBLES = {
    'okhttp3/HttpUrl.java': '''package okhttp3; public class HttpUrl { final java.net.URI uri;
        public HttpUrl(String url){uri=java.net.URI.create(url);}
        public String host(){return uri.getHost();} public String encodedPath(){return uri.getRawPath();}
        public String queryParameter(String name){if(uri.getRawQuery()==null)return null;
            for(String pair:uri.getRawQuery().split("&")){String[] kv=pair.split("=",2);if(kv[0].equals(name))return kv.length>1?kv[1]:"";}
            return null;} }''',
    'okhttp3/MediaType.java': 'package okhttp3; public class MediaType {}',
    'okhttp3/Request.java': '''package okhttp3; public class Request { final HttpUrl url; final String method;
        public Request(String method,String url){this.method=method;this.url=new HttpUrl(url);}
        public HttpUrl url(){return url;} public String method(){return method;} }''',
    'okhttp3/ResponseBody.java': '''package okhttp3; public class ResponseBody { final String text; final MediaType type; public boolean closed;
        public ResponseBody(String text){this(null,text);} ResponseBody(MediaType type,String text){this.type=type;this.text=text;}
        public static ResponseBody create(MediaType type,String text){return new ResponseBody(type,text);}
        public MediaType contentType(){return type;} public void close(){closed=true;}
        public String string() throws java.io.IOException {return text;} }''',
    'okhttp3/Response.java': '''package okhttp3; public class Response { public final String body; public final ResponseBody source; final boolean ok; public int code=200;
        public Response(String body){this(new ResponseBody(new MediaType(),body),true);}
        public Response(ResponseBody source,boolean ok){this.source=source;this.body=source.text;this.ok=ok;}
        public boolean isSuccessful(){return ok;} public int code(){return code;} public ResponseBody body(){return source;}
        public ResponseBody peekBody(long limit){return new ResponseBody(body.length()>limit?body.substring(0,(int)limit):body);}
        public Builder newBuilder(){Builder b=new Builder();b.body=source;b.ok=ok;return b;}
        public static class Builder {ResponseBody body;boolean ok; public Builder body(ResponseBody b){body=b;return this;}
            public Response build(){return new Response(body,ok);} } }''',
    'okhttp3/Interceptor.java': '''package okhttp3; public interface Interceptor {
        Response intercept(Chain chain) throws java.io.IOException;
        interface Chain {Request request(); Response proceed(Request request) throws java.io.IOException;} }''',
    'okhttp3/OkHttpClient.java': '''package okhttp3; public class OkHttpClient {
        public static class Builder { public final java.util.List<Interceptor> interceptors=new java.util.ArrayList<>();
            public Builder addInterceptor(Interceptor i){interceptors.add(i);return this;} } }''',
    # KickChat reads the switches and takes channel responses; the page side of it has its own checks.
    'io/github/jordanwoodson/extension/shared/kick/KickChat.java': '''package io.github.jordanwoodson.extension.shared.kick;
        import io.github.jordanwoodson.extension.shared.settings.Settings;
        public class KickChat { static final String SEVEN_TV="emotes_7tv", SEVEN_TV_BADGES="badges_7tv";
            public static final java.util.List<String> channels=new java.util.ArrayList<>();
            static boolean on(String key){return Settings.isEnabled(key);}
            static void onChannel(String json){channels.add(json);} }''',
    'io/github/jordanwoodson/extension/shared/settings/Settings.java': '''package io.github.jordanwoodson.extension.shared.settings;
        public class Settings { public static final java.util.Map<String,String> values=new java.util.HashMap<>();
            public static android.content.Context context=new android.content.Context();
            public static boolean isRegistered(String k){return values.containsKey(k);}
            public static boolean isEnabled(String k){return Boolean.parseBoolean(values.getOrDefault(k,"false"));}
            public static String getText(String k){return values.getOrDefault(k,"");} public static long changes(){return -1;}
            public static android.content.Context appContext(){return context;} }''',
    'io/github/jordanwoodson/extension/shared/Logger.java': '''package io.github.jordanwoodson.extension.shared; public class Logger {
        public static boolean debug; public static final java.util.List<String> lines=new java.util.ArrayList<>();
        public static void d(String s){if(debug)lines.add(s);} public static void i(String s){} public static void w(String s){}
        public static void w(String s,Throwable t){} public static void blocked(String s){} public static void refresh(){}
        public static boolean debug(){return debug;} }''',
    'android/os/Looper.java': '''package android.os; public class Looper { public static Looper main=new Looper();
        public static Looper getMainLooper(){return main;} }''',
    'android/os/SystemClock.java': '''package android.os; public class SystemClock { public static long now=1000;
        public static long elapsedRealtime(){return now;} public static long uptimeMillis(){return now;} }''',
    'android/widget/Toast.java': '''package android.widget; public class Toast { public static final int LENGTH_SHORT=0;
        public static final java.util.List<String> shown=new java.util.ArrayList<>(); public static boolean broken;
        final String text; Toast(String text){this.text=text;}
        public static Toast makeText(android.content.Context c,CharSequence s,int length){
            if(c==null)throw new NullPointerException("context"); return new Toast(s.toString());}
        public void show(){if(broken)throw new IllegalStateException("no window");shown.add(text);} }''',
}

PROBE = r'''
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.kick.KickChat;
import io.github.jordanwoodson.extension.shared.kick.KickHttp;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import java.io.IOException;
import okhttp3.*;

public class KickHttpProbe {
    static final String NOTICE = "Guest chat is on: sending is disabled";
    static int proceeds;
    static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    static Interceptor interceptor() {
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        check(KickHttp.withInterceptor(builder) == builder, "the builder is returned");
        check(builder.interceptors.size() <= 1, "at most one interceptor");
        return builder.interceptors.isEmpty() ? null : builder.interceptors.get(0);
    }

    /** "sent" or "blocked", after running whatever was posted to the main thread. */
    static String request(Interceptor interceptor, String method, String url, String answer) {
        Request request = new Request(method, url);
        int before = proceeds;
        String outcome;
        try {
            Response response = interceptor.intercept(new Interceptor.Chain() {
                public Request request() { return request; }
                public Response proceed(Request r) { check(r == request, "the request is passed on unchanged"); proceeds++; return new Response(answer); }
            });
            check(response.body.equals(answer), "the response is passed back");
            outcome = "sent";
        } catch (IOException e) {
            outcome = "blocked";
        }
        check(proceeds - before == (outcome.equals("sent") ? 1 : 0), method + " " + url + ": " + outcome + " but proceeds changed by " + (proceeds - before));
        Handler.advance(0);
        return outcome;
    }

    /** What Debug logging says about one request; status 0 is a request that got no answer. */
    static java.util.List<String> account(Interceptor interceptor, String method, String url, int status) {
        Request request = new Request(method, url);
        Response answer = new Response("{\"token\":\"secret\"}");
        answer.code = status;
        IOException failure = new java.net.UnknownHostException("kick.com");
        Logger.lines.clear();
        try {
            Response response = interceptor.intercept(new Interceptor.Chain() {
                public Request request() { return request; }
                public Response proceed(Request r) throws IOException { if (status == 0) throw failure; return answer; }
            });
            check(status != 0 && response == answer, "the answer is passed back as it came");
        } catch (IOException e) {
            check(status == 0 && e == failure, "the failure is passed back as it came");
        }
        return Logger.lines;
    }

    public static void main(String[] args) {
        check(interceptor() == null, "no interceptor while every switch is off");

        Settings.values.put("chat_anonymous", "true");
        Interceptor anonymous = interceptor();
        check(anonymous != null, "Guest chat adds the interceptor");
        String send = "https://kick.com/api/v2/messages/send/123";
        check(request(anonymous, "POST", send, "{}").equals("blocked"), "a message is refused");
        check(Toast.shown.equals(java.util.List.of(NOTICE)), "the refusal says why: " + Toast.shown);
        SystemClock.now += 500;
        check(request(anonymous, "POST", "https://web.kick.com/api/v2/messages/send/123", "{}").equals("blocked"), "a subdomain's send is refused");
        check(request(anonymous, "POST", "https://kick.com/api/v2/chatrooms/5/celebrations/abc/action", "{}").equals("blocked"), "a celebration is refused");
        check(Toast.shown.size() == 1, "refusals within two seconds share one toast: " + Toast.shown);
        SystemClock.now += 1500;
        check(request(anonymous, "POST", send, "{}").equals("blocked") && Toast.shown.size() == 2, "a later refusal says it again");

        SystemClock.now += 10000;
        for (String[] each : new String[][] {{"GET", send}, {"POST", "https://kick.com/api/v2/channels/xqc/follow"},
                {"POST", "https://example.com/api/v2/messages/send/123"}, {"POST", "https://mobile.kick.com/api/v1/stream/1/playback"}}) {
            check(request(anonymous, each[0], each[1], "{}").equals("sent"), each[0] + " " + each[1] + " passes");
        }
        check(Toast.shown.size() == 2 && KickChat.channels.isEmpty(), "what passes gets no toast and isn't read");

        android.content.Context context = Settings.context;
        Settings.context = null;
        check(request(anonymous, "POST", send, "{}").equals("blocked") && Toast.shown.size() == 2, "refused without a context, no toast");
        Settings.context = context;
        check(request(anonymous, "POST", send, "{}").equals("blocked") && Toast.shown.size() == 3, "a refusal that showed nothing doesn't count as said");
        SystemClock.now += 10000;
        Looper main = Looper.main;
        Looper.main = null;
        check(request(anonymous, "POST", send, "{}").equals("blocked") && Toast.shown.size() == 3, "refused without a main looper, no toast");
        Looper.main = main;
        Toast.broken = true;
        check(request(anonymous, "POST", send, "{}").equals("blocked") && Toast.shown.size() == 3, "a toast that can't show changes nothing");
        Toast.broken = false;

        Settings.values.put("chat_anonymous", "false");
        Settings.values.put("emotes_7tv", "true");
        Interceptor sevenTv = interceptor();
        check(sevenTv != null, "7TV emotes adds the interceptor");
        check(request(sevenTv, "POST", send, "{}").equals("sent"), "sends pass while Guest chat is off");
        check(request(sevenTv, "GET", "https://kick.com/api/v2/channels/xqc", "{\"id\":668}").equals("sent"), "a channel response passes");
        check(KickChat.channels.equals(java.util.List.of("{\"id\":668}")), "only the channel response is read: " + KickChat.channels);
        check(Toast.shown.size() == 3, "no toast without Guest chat");

        Settings.values.put("emotes_7tv", "false");
        check(interceptor() == null, "no interceptor for Debug logging while it is off");
        Logger.debug = true;
        Interceptor logs = interceptor();
        check(logs != null, "Debug logging adds the interceptor");
        for (String path : new String[] {"/mobile/login", "/api/v1/google-mobile-login", "/api/v1/apple-mobile-login"}) {
            check(account(logs, "POST", "https://kick.com" + path + "?email=someone", 403).equals(
                    java.util.List.of("account: POST " + path + ": status 403")), "path and status only: " + Logger.lines);
        }
        check(account(logs, "GET", "https://kick.com/api/v1/user", 0).equals(
                java.util.List.of("account: GET /api/v1/user: no answer, UnknownHostException")), "no answer: " + Logger.lines);
        for (String url : new String[] {"https://kick.com/api/v1/user/livestreams", "https://example.com/api/v1/user",
                "https://kick.com/api/v2/channels/xqc"}) {
            check(account(logs, "GET", url, 200).isEmpty(), url + " isn't logged: " + Logger.lines);
        }
        Logger.debug = false;
        check(account(logs, "GET", "https://kick.com/api/v1/user", 401).isEmpty(), "nothing is logged once it is off");
        System.out.println("PASS: KickHttp logs the status of account requests, refuses chat sends for Guest chat with one toast saying why, and passes the rest");
    }
}
'''

if __name__ == '__main__':
    run('KickHttpProbe', HELPERS, PROBE, extra=JSON_DOUBLE | DOUBLES)
