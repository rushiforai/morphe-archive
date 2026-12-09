package app.jofslash.extension.steam;

import android.net.Uri;
import android.util.Log;
import android.webkit.WebView;

import org.json.JSONObject;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Which web pages of the app the patches may change, and how they run scripts there. */
final class Pages {
    static final String TAG = "JoFSlashPatches";
    static final String STORE = "store.steampowered.com";
    static final String COMMUNITY = "steamcommunity.com";

    private static final Pattern GAME = Pattern.compile("^/app/(\\d+)(/.*)?$");

    /** Signing in, paying, trading, confirmations and account pages are never touched. */
    private static final Pattern OFF_LIMITS = Pattern.compile(
            "^/+(login|join|logout|checkout|cart|account|steamaccount|paypal|parental|twofactor|phone|"
                    + "mobileconf|mobilelogin|tradeoffer|trade|openid|oauth|qrlogin|dev|steamguard)(/|$)"
                    + "|/(tradeoffers|inventory|edit)(/|$)",
            Pattern.CASE_INSENSITIVE);

    private Pages() {
    }

    /** The page's address when the patches may change it, or null. */
    static Uri allowed(String url) {
        if (url == null) return null;
        Uri uri = Uri.parse(url);
        if (!"https".equals(uri.getScheme())) return null;
        // The authority, so that a user name or a port in the address doesn't match.
        String host = uri.getAuthority();
        if (!STORE.equals(host) && !COMMUNITY.equals(host)) return null;
        String path = uri.getPath();
        if (path == null || OFF_LIMITS.matcher(path).find()) return null;
        return uri;
    }

    /** The page's address when it is a store page the patches may change, or null. */
    static Uri store(String url) {
        Uri uri = allowed(url);
        return uri != null && STORE.equals(uri.getAuthority()) ? uri : null;
    }

    /** The app id of a game's store page, or null. */
    static String gameId(String url) {
        Uri uri = store(url);
        if (uri == null) return null;
        Matcher matcher = GAME.matcher(uri.getPath());
        return matcher.matches() ? matcher.group(1) : null;
    }

    /** The first part of the address's path, empty for the front page. */
    static String first(Uri uri) {
        List<String> segments = uri.getPathSegments();
        return segments.isEmpty() ? "" : segments.get(0);
    }

    static void run(WebView view, String script) {
        // When a page starts to load, the script may still land in the page before it, so check there too.
        view.evaluateJavascript("(function(){if(location.protocol!=='https:'||location.host!=='" + STORE
                + "'&&location.host!=='" + COMMUNITY + "')return;"
                + "if(/" + OFF_LIMITS.pattern().replace("/", "\\/") + "/i.test(location.pathname))return;"
                + "try{" + script + "}catch(e){console.warn('JoFSlash',e)}})()", null);
    }

    /** Adds a stylesheet once. */
    static void style(WebView view, String id, String css) {
        run(view, "var i='jofslash-" + id + "';if(document.getElementById(i))return;"
                + "var s=document.createElement('style');s.id=i;s.textContent=" + JSONObject.quote(css) + ";"
                + "(document.head||document.documentElement).appendChild(s);");
    }

    /**
     * Adds a row of links (text, address and optionally a color) to the box the patches show on a game's
     * page. Texts are set as text, never as HTML.
     */
    static void row(WebView view, String appId, String id, String label, String[][] links) {
        StringBuilder items = new StringBuilder();
        for (String[] link : links) {
            if (items.length() > 0) items.append(',');
            items.append('[').append(JSONObject.quote(link[0])).append(',')
                    .append(JSONObject.quote(link[1])).append(',')
                    .append(link.length > 2 ? JSONObject.quote(link[2]) : "''").append(']');
        }
        run(view, "if(location.pathname.split('/')[2]!=='" + appId + "')return;"
                + "var i='jofslash-" + id + "';if(document.getElementById(i))return;"
                + "var b=document.getElementById('jofslash-box');"
                + "if(!b){var a=document.getElementById('userReviews_responsive')"
                + "||document.getElementById('gameHeaderCtn');if(!a)return;"
                + "b=document.createElement('div');b.id='jofslash-box';"
                + "b.style.cssText='margin:12px 0;padding:8px 10px;background:rgba(103,193,245,.1);"
                + "border-radius:3px;font-size:14px;line-height:30px;color:#c6d4df;clear:both';"
                + "a.parentNode.insertBefore(b,a.nextSibling)}"
                + "var r=document.createElement('div');r.id=i;"
                + "var l=document.createElement('span');l.textContent=" + JSONObject.quote(label + ": ") + ";"
                + "l.style.color='#8f98a0';r.appendChild(l);"
                + "[" + items + "].forEach(function(x){var e=document.createElement('a');e.textContent=x[0];"
                + "e.href=x[1];e.style.cssText='margin-right:14px;color:'+(x[2]||'#67c1f5');r.appendChild(e)});"
                + "b.appendChild(r);");
    }

    static void error(String what, Throwable t) {
        // Not the address: it can hold account names.
        Log.e(TAG, what + " failed", t);
    }
}
