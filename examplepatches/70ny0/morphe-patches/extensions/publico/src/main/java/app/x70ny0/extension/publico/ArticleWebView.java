package app.x70ny0.extension.publico;

import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

/** Hides ads, social widgets and paywalls and blocks trackers in Público WebViews. */
@SuppressWarnings("unused")
public final class ArticleWebView {
    private static volatile String injectedJs;
    private static volatile String earlyJs;
    private static final ConcurrentHashMap<String, String> articleCache = new ConcurrentHashMap<>();

    private static String loadInjectedJs(WebView view) {
        if (injectedJs != null) return injectedJs;
        injectedJs = Resources.modJs();
        return injectedJs;
    }

    private static String loadEarlyJs(WebView view) {
        if (earlyJs != null) return earlyJs;
        earlyJs = Resources.earlyJs();
        return earlyJs;
    }

    private static boolean isPublicoUrl(String url) {
        if (url == null) return false;
        Uri uri = Uri.parse(url);
        String host = uri.getHost();
        if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null) return false;
        host = host.toLowerCase(Locale.ROOT);
        return host.equals("publico.pt") || host.equals("www.publico.pt") || host.equals("apps.publico.pt");
    }

    private static final String[] BLOCKED_HOSTS = {
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "googletagservices.com", "googletagmanager.com", "google-analytics.com",
        "fundingchoicesmessages.google.com", "securepubads.g.doubleclick.net",
        "creativecdn.com", "hotjar.com", "static.hotjar.com", "sdk.mrf.io",
        "mrf.io", "marfeel", "marfeelexperimentsexperienceengine.mrf.io",
        "tagbundle.com", "npttech.com", "www.npttech.com",
        "scorecardresearch.com", "comscore.com", "gemius.com", "gemius.pl",
        "hit.gemius.pl", "adocean.pl", "didomi.io", "privacy-center.org",
        "id5-sync.com", "connect.facebook.net", "an.facebook.com",
        "platform.twitter.com", "accounts.google.com", "news.google.com",
        "www.google.com", "www.gstatic.com", "taboola.com", "outbrain.com",
        "criteo.com", "criteo.net", "adnxs.com", "adsrvr.org", "pubmatic.com",
        "rubiconproject.com", "smartadserver.com", "sascdn.com", "adform.net",
        "doubleverify.com", "quantserve.com", "clarity.ms", "matomo",
        "piwik", "segment.io", "mixpanel.com", "amplitude.com",
        "app-measurement.com", "firebaseinstallations.googleapis.com",
        "crashlytics.com", "onesignal.com", "amazon-adsystem.com"
    };

    private static final String[] BLOCKED_PATHS = {
        "/pub/ads", "/js/matomo.js", "/api/proxy/tagmanager", "/js/onboarding",
        "decider-sdk.js", "web-vitals", "libs-register-login-flow",
        "/recaptcha/", "facebook.com/sharer", "twitter.com/intent",
        "linkedin.com/share", "pinterest.com/pin", "bsky.app/intent",
        "wa.me/", "api.whatsapp.com", "x.com/intent"
    };

    private ArticleWebView() {}

    // The WebViews the app has shown pages in. Held weakly, so a closed screen is not kept alive.
    private static final java.util.Set<WebView> webViews =
        java.util.Collections.newSetFromMap(new java.util.WeakHashMap<WebView, Boolean>());

    private static void track(WebView view) {
        if (view == null) return;
        synchronized (webViews) { webViews.add(view); }
    }

    /**
     * Registers for the back button with the system. An app that targets Android 16 is no longer
     * told about a back press unless it registers, and the system closes it instead.
     */
    public static void attach(final android.app.Activity activity) {
        if (activity == null || android.os.Build.VERSION.SDK_INT < 33) return;
        try {
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_OVERLAY,
                new android.window.OnBackInvokedCallback() {
                    @Override
                    public void onBackInvoked() {
                        // The app's own handling runs first and falls back to goBack() below.
                        try {
                            activity.onBackPressed();
                        } catch (Throwable t) {
                            Log.e("x70ny0", "back press failed", t);
                        }
                    }
                });
        } catch (Throwable t) {
            Log.e("x70ny0", "back registration failed", t);
        }
    }

    /**
     * Called when the app is about to handle the back button by closing. Goes one page back in
     * the visible WebView when it shows anything other than a start page.
     *
     * @return True when a page was navigated back, so the app must stay open.
     */
    public static boolean goBack() {
        try {
            if (android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) return false;
            WebView[] views;
            synchronized (webViews) { views = webViews.toArray(new WebView[0]); }
            for (WebView view : views) {
                if (view == null || !view.isAttachedToWindow() || !view.isShown()) continue;
                if (!view.canGoBack()) continue;
                String url = view.getUrl();
                if (url == null || !isPublicoUrl(url)) continue;
                String path = Uri.parse(url).getPath();
                if (path == null) path = "/";
                if (path.length() > 1 && path.endsWith("/")) path = path.substring(0, path.length() - 1);
                if (path.isEmpty() || path.equals("/") || path.equals("/home") || path.equals("/jogos")) continue;
                Log.d("x70ny0", "back from " + path);
                view.goBack();
                return true;
            }
        } catch (Throwable t) {
            Log.e("x70ny0", "back failed", t);
        }
        return false;
    }

    public static void onPageStarted(WebView view, String url) {
        track(view);
        if (view == null || url == null || !isPublicoUrl(url)) return;
        try {
            view.evaluateJavascript(loadEarlyJs(view), null);
        } catch (Throwable t) {
            Log.e("x70ny0", "early inject failed", t);
        }
        final String articleId = extractArticleId(url);
        if (articleId != null && isArticlePath(url) && !articleCache.containsKey(articleId)) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        String html = SubscriberBridge.fetchArticleBody(articleId);
                        if (html != null && !html.isEmpty()) {
                            if (articleCache.size() > 40) articleCache.clear();
                            articleCache.put(articleId, html);
                        }
                    } catch (Throwable ignored) {}
                }
            }).start();
        }
    }

    public static void onPageFinished(WebView view, String url) {
        Log.d("x70ny0", "finished " + url);
        if (view == null || url == null || !isPublicoUrl(url)) return;
        try {
            String js = loadInjectedJs(view);
            view.evaluateJavascript(js, null);
        } catch (Throwable t) {
            Log.e("x70ny0", "inject failed", t);
        }
        final WebView webView = view;
        final String articleId = extractArticleId(url);
        if (articleId != null && isArticlePath(url)) {
            final String expectedPath = Uri.parse(url).getPath();
            String cached = articleCache.get(articleId);
            if (cached != null && !cached.isEmpty()) {
                injectArticle(webView, expectedPath, cached);
                return;
            }
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        final String articleHtml = SubscriberBridge.fetchArticleBody(articleId);
                        if (articleHtml == null || articleHtml.isEmpty()) return;
                        if (articleCache.size() > 40) articleCache.clear();
                        articleCache.put(articleId, articleHtml);
                        webView.post(new Runnable() {
                            @Override
                            public void run() {
                                injectArticle(webView, expectedPath, articleHtml);
                            }
                        });
                    } catch (Throwable t) {
                        Log.e("x70ny0", "article thread failed", t);
                    }
                }
            }).start();
        }
    }

    private static void injectArticle(WebView view, String expectedPath, String articleHtml) {
        try {
            view.evaluateJavascript(buildArticleJs(expectedPath, articleHtml), null);
        } catch (Throwable t) {
            Log.e("x70ny0", "article inject failed", t);
        }
    }

    private static String extractArticleId(String url) {
        try {
            String path = Uri.parse(url).getPath();
            if (path == null) return null;
            Matcher m = Pattern.compile("(\\d{5,})(?:\\.html?)?$").matcher(path);
            if (m.find()) return m.group(1);
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean isArticlePath(String url) {
        try {
            String path = Uri.parse(url).getPath();
            if (path == null) return false;
            if (path.contains("/noticia/") || path.contains("/opiniao/") || path.contains("/content/news/")) return true;
            if (Pattern.compile(".*/20\\d\\d/\\d\\d/\\d\\d/.*").matcher(path).matches()) return true;
            if (Pattern.compile(".*/n\\d{5,}$").matcher(path).matches()) return true;
            if (Pattern.compile(".*-\\d{5,}$").matcher(path).matches()) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private static String buildArticleJs(String path, String html) {
        String expected = path == null ? "" : path;
        return "(function(){try{" +
            "var exp=" + JSONObject.quote(expected) + ";" +
            "var html=" + JSONObject.quote(html) + ";" +
            "while(exp.length>1&&exp.charAt(exp.length-1)==='/')exp=exp.substring(0,exp.length-1);" +
            "var cur=location.pathname.replace(/\\/+$/,'');" +
            "if(exp.length>1)cur=cur.replace(/\\/+$/,'');" +
            "if(cur!==exp)return;" +
            "var body=document.querySelector('#story-body,.story__body');" +
            "if(body){body.innerHTML=html;}" +
            "else{var art=document.querySelector('article.story');if(art){var d=document.createElement('div');d.id='story-body';d.className='story__body';d.innerHTML=html;var f=art.querySelector('.story__footer');if(f&&f.parentNode)f.parentNode.insertBefore(d,f);else art.appendChild(d);}}" +
            "var pw=document.querySelector('.pw-container');if(pw&&pw.parentNode)pw.parentNode.removeChild(pw);" +
            "var els=document.querySelectorAll('#paywall-disclaimer,.pw-container,.pw-wrapper,.pw-section-pw-container,#piano--content-gate,#piano--content-gate-2,.cta-final-article-container');" +
            "for(var i=0;i<els.length;i++){els[i].style.setProperty('display','none','important');}" +
            "document.body.classList.remove('is-paywalled','is-paywalled--single','is-truncated');" +
            "document.documentElement.classList.remove('user--anonymous');document.documentElement.classList.add('user--subscriber');" +
            "if(window.__pubmodHide)window.__pubmodHide();" +
            "}catch(e){}})();";
    }

    public static WebResourceResponse shouldInterceptRequest(WebView view, String url) {
        if (url == null) return null;
        String lower = url.toLowerCase(Locale.ROOT);
        try {
            String host = Uri.parse(url).getHost();
            if (host != null) {
                host = host.toLowerCase(Locale.ROOT);
                for (String blocked : BLOCKED_HOSTS) {
                    if (host.equals(blocked) || host.endsWith("." + blocked) || host.contains(blocked)) {
                        return emptyResponse();
                    }
                }
            }
        } catch (Throwable ignored) {}
        for (String part : BLOCKED_PATHS) {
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
