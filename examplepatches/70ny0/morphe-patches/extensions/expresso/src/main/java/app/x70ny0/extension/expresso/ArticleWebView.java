package app.x70ny0.extension.expresso;

import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.Locale;

/** Injects the article unlock script and blocks ad and tracking requests in Expresso WebViews. */
@SuppressWarnings("unused")
public final class ArticleWebView {
    private static final String CSS =
        ".g-premium-blocker,.comments-blocker," +
        ".ad-container,.bloco-publicidade,.bloco-publicidade-first-billboard,.sas-outstream,.sas-wrapper," +
        ".artigos-recomendados,.artigos-recomendados--inline{display:none!important}";

    private static final String JS =
        "(function(){" +
        "var css=document.createElement('style');css.textContent='" + CSS + "';" +
        "(document.head||document.documentElement).appendChild(css);" +
        "if(window.__expUnlocked)return;" +
        "var body=document.body;if(!body)return;" +
        "if(!document.querySelector('.full-article-body')&&!document.querySelector('.article-body-wrapper'))return;" +
        "var blocked=document.querySelector('.article-body-wrapper .g-premium-blocker')||body.classList.contains('has-blocker')||body.classList.contains('logged-out');" +
        "if(!blocked)return;" +
        "window.__expUnlocked=true;" +
        "fetch(location.href,{cache:'no-store'}).then(function(r){return r.text();}).then(function(t){" +
        "var doc=new DOMParser().parseFromString(t,'text/html');var raw=doc.querySelector('#gs-init-info');if(!raw)return;" +
        "var sc=document.createElement('script');sc.textContent=raw.textContent;document.head.appendChild(sc);sc.remove();" +
        "var data=window.__INITIAL_DATA__;if(!data)return;" +
        "var art=null;(function walk(o){if(!o||typeof o!=='object')return;if(o.type==='Article'&&o.data&&o.data.content&&Array.isArray(o.data.content.contents))art=o;for(var k in o){if(o[k]&&typeof o[k]==='object')walk(o[k]);}})(data);" +
        "if(!art)return;" +
        "var items=art.data.content.contents||[];var html='';" +
        "for(var i=0;i<items.length;i++){var it=items[i];if(it&&typeof it.html==='string'&&it.html.length>0){html+='<div class=\"article-body-item\">'+it.html+'</div>';}}" +
        "if(!html)return;" +
        "var container=document.querySelector('.full-article-body')||document.querySelector('.article-body-wrapper');if(!container)return;" +
        "var bl=container.querySelectorAll('.g-premium-blocker');for(var j=0;j<bl.length;j++){bl[j].parentNode.removeChild(bl[j]);}" +
        "container.innerHTML=html;" +
        "body.classList.remove('has-blocker');" +
        "}).catch(function(){window.__expUnlocked=false;});" +
        "})();";

    private static final String[] BLOCKED_HOSTS = {
        "doubleclick.net", "googlesyndication.com", "googleadservices.com", "googletagservices.com",
        "googletagmanager.com", "google-analytics.com", "app-measurement.com",
        "firebaseinstallations.googleapis.com", "firebaselogging-pa.googleapis.com",
        "crashlytics.com", "firebase-settings.crashlytics.com",
        "appcenter.ms", "mobile.events.data.microsoft.com",
        "onesignal.com", "gemius.com", "gemius.pl", "hit.gemius.pl", "adocean.pl",
        "didomi.io", "privacy-center.org", "id5-sync.com",
        "connect.facebook.net", "graph.facebook.com", "an.facebook.com",
        "analytics.impresa.pt",
        "www.google.com", "www.gstatic.com"
    };

    private static final String[] BLOCKED_PATH_PARTS = {
        "/js/analytics/", "analytics-bundle", "/api/consumption/events", "/recaptcha/"
    };

    private ArticleWebView() {}

    public static void onPageFinished(WebView view, String url) {
        if (view == null || url == null) return;
        if (!url.startsWith("https://app.expresso.pt/") && !url.startsWith("https://expresso.pt/")) return;
        try {
            view.evaluateJavascript(JS, null);
        } catch (Throwable t) {
            Log.e("x70ny0", "inject failed", t);
        }
    }

    public static WebResourceResponse shouldInterceptRequest(WebView view, String url) {
        if (url == null) return null;
        String lower = url.toLowerCase(Locale.ROOT);
        String host = null;
        try { host = Uri.parse(url).getHost(); } catch (Throwable ignored) {}
        if (host != null) {
            host = host.toLowerCase(Locale.ROOT);
            for (String blocked : BLOCKED_HOSTS) {
                if (host.equals(blocked) || host.endsWith("." + blocked)) {
                    return emptyResponse();
                }
            }
        }
        for (String part : BLOCKED_PATH_PARTS) {
            if (lower.contains(part)) return emptyResponse();
        }
        return null;
    }

    private static WebResourceResponse emptyResponse() {
        try {
            return new WebResourceResponse("text/javascript", "utf-8", 204, "No Content",
                new HashMap<String, String>(), new ByteArrayInputStream(new byte[0]));
        } catch (Throwable t) {
            return new WebResourceResponse("text/javascript", "utf-8", new ByteArrayInputStream(new byte[0]));
        }
    }
}
