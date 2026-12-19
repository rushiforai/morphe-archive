package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.webkit.CookieManager;
import java.util.ArrayList;
import java.util.List;

/** Explicit browser session for Edge reading; never shares posting identity cookies. */
public final class ReadingAuth {
    private static final String PREFS="haiagaru_reading_auth";
    private static final java.util.Map<android.webkit.WebView,android.webkit.WebViewClient> CLIENTS=new java.util.WeakHashMap<>();
    public static void setChallengeClient(android.webkit.WebView web,android.webkit.WebViewClient client){
        CLIENTS.put(web,client);web.setWebViewClient(client);
    }
    static boolean eligible(String url){
        return ReadingAuthRules.isPage(url) || ReadingAuthRules.isReadingRequest(url,"GET");
    }
    static void open(Activity a,String url){
        if(!eligible(url))return;
        a.startActivity(new Intent(a,ExternalBoardAuthActivity.class).putExtra("board",url).putExtra("auth",ReadingAuthRules.page(url)).putExtra("reading",true));
    }
    /** Called only at ChMate's native Cloudflare dialog boundary. Other sites retain the original call. */
    public static void loadChallenge(android.webkit.WebView web,String url){
        android.webkit.WebViewClient client=CLIENTS.remove(web);
        if(eligible(url)){
            // ChMate sets the User-Agent from the challenge request before calling
            // loadUrl. Keep that identity so Cloudflare evaluates the same client
            // that made the blocked request; challengeFinished stores it for reads.
            if(web.getSettings().getUserAgentString()==null||web.getSettings().getUserAgentString().isEmpty())
                web.getSettings().setUserAgentString(android.webkit.WebSettings.getDefaultUserAgent(web.getContext()));
            web.getSettings().setJavaScriptEnabled(true);
            web.getSettings().setDomStorageEnabled(true);
            CookieManager cookies=CookieManager.getInstance();
            cookies.setAcceptCookie(true);
            // Cloudflare may complete its browser check in a challenges.cloudflare.com
            // iframe. Keep this permission scoped to ChMate's Edge reading dialog.
            if(android.os.Build.VERSION.SDK_INT>=21)cookies.setAcceptThirdPartyCookies(web,true);
            url=ReadingAuthRules.page(url);
            if(client!=null)web.setWebViewClient(new ReadingChallengeClient(web,client,legacyChallengeNeedsVerification(web.getContext())));
        }
        web.loadUrl(url);
    }
    private static boolean legacyChallengeNeedsVerification(Context context){
        try{
            String version=context.getPackageManager().getPackageInfo(context.getPackageName(),0).versionName;
            return version!=null&&(version.startsWith("0.8.10.191")||version.startsWith("0.8.10.226"));
        }catch(Exception unavailable){
            String packageName=context.getPackageName();
            return packageName.endsWith("191")||packageName.endsWith("226");
        }
    }
    /** Save the browser identity before the native callback imports clearance and closes the dialog. */
    public static void challengeFinished(android.webkit.WebView web,String url){
        if(web!=null&&ReadingAuthRules.isPage(url)&&hasClearance(url)){
            CookieManager.getInstance().flush();
            complete(web.getContext(),web.getSettings().getUserAgentString());
        }
    }
    static void complete(Context c,String ua){
        if(ViewingUserAgentRules.valid(ua))c.getSharedPreferences(PREFS,0).edit().putString("agent",ua).apply();
    }
    static void clear(Context c){c.getSharedPreferences(PREFS,0).edit().clear().apply();}
    static boolean hasClearance(String url){
        return findClearance(url) != null;
    }
    static String agent(String url,String method){
        if (!ReadingAuthRules.isReadingRequest(url, method)) return null;
        String ua = savedAgent();
        return ua != null && hasClearance(url) ? ua : null;
    }
    private static String savedAgent() {
        Context c=Haiagaru.applicationContextForExtension();
        if(c==null)return null;
        String ua=c.getSharedPreferences(PREFS,0).getString("agent",null);
        return ViewingUserAgentRules.valid(ua)?ua:null;
    }
    static String clearance(String url){
        if(!ReadingAuthRules.isReadingRequest(url,"GET")||savedAgent()==null)return null;
        return findClearance(url);
    }
    private static String findClearance(String url) {
        String header=CookieManager.getInstance().getCookie(url);if(header==null)return null;
        java.util.regex.Matcher cookie = CLEARANCE.matcher(header);
        if (cookie.find()) return cookie.group(1);
        return null;
    }
    private static final java.util.regex.Pattern CLEARANCE =
            java.util.regex.Pattern.compile("(?:^|;\\s*)(cf_clearance=[^;\\s]+)");
    static List<?> cookies(List<?> original,Object url){
        if(url==null)return original;
        try{
            String pair=clearance(url.toString());if(pair==null)return original;
            Object parsed=ExternalBoardAuth.parseCookie(url,pair+"; Path=/; Secure");if(parsed==null)return original;
            ArrayList<Object> result=new ArrayList<>();
            for(Object cookie:original)if(!cookie.toString().startsWith("cf_clearance="))result.add(cookie);
            result.add(parsed);return result;
        }catch(RuntimeException error){return original;}
    }
    private ReadingAuth(){}
}
