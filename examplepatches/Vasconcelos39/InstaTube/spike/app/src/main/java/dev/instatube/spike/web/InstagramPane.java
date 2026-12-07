package dev.instatube.spike.web;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Uma "tela" do Instagram dentro de um WebView (Reels ou Conversas).
 *
 * Usa só APIs do Android (nada de AndroidX), para poder ir quase igual
 * para a extensão do patch, que roda dentro do processo do YouTube.
 *
 * O que ela cuida:
 * - cookies persistentes (o login fica salvo pelo próprio CookieManager do Android);
 * - user-agent de celular sem a marca "; wv" de WebView;
 * - links de fora do Instagram abrem no navegador do sistema;
 * - injeta o script que esconde a barra/cabeçalho do próprio Instagram;
 * - pausa os vídeos quando a tela some (senão o som continua por trás).
 */
public final class InstagramPane {

    public static final String URL_REELS = "https://www.instagram.com/reels/";
    public static final String URL_INBOX = "https://www.instagram.com/direct/inbox/";

    private static final String TAG = "InstaTube";
    private static final String CHROME_SCRIPT_ASSET = "instagram-chrome.js";

    private static String cachedChromeScript;

    private final WebView webView;
    private final String homeUrl;
    private boolean loaded;
    private boolean hideInstagramChrome = true;

    public InstagramPane(Context context, String homeUrl) {
        this.homeUrl = homeUrl;
        this.webView = new WebView(context);
        configure(context);
    }

    public View getView() {
        return webView;
    }

    /** Carrega a página só na primeira vez que a tela aparece. */
    public void showIfNeeded() {
        if (!loaded) {
            loaded = true;
            webView.loadUrl(homeUrl);
        }
    }

    /** A tela ficou visível: volta a rodar timers/JS do WebView. */
    public void resume() {
        webView.onResume();
        webView.resumeTimers();
    }

    /**
     * A tela saiu de vista: pausa todos os vídeos e o WebView.
     * O pause via JS é o que realmente corta o som; o onPause() sozinho não garante.
     */
    public void pause() {
        webView.evaluateJavascript(
                "document.querySelectorAll('video').forEach(function(v){try{v.pause();}catch(e){}});",
                null);
        webView.onPause();
        CookieManager.getInstance().flush();
    }

    public boolean goBack() {
        if (webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return false;
    }

    public void reload() {
        webView.reload();
    }

    /** Liga/desliga o esconder da interface do Instagram (para comparar no spike). */
    public void setHideInstagramChrome(boolean hide) {
        hideInstagramChrome = hide;
        webView.evaluateJavascript(
                "window.__instatube && window.__instatube.setHide(" + hide + ");", null);
    }

    /** Escreve no logcat os elementos fixos da página (para descobrir seletores). */
    public void dumpFixedElements() {
        webView.evaluateJavascript("window.__instatube && window.__instatube.report();", null);
    }

    public void destroy() {
        webView.destroy();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configure(Context context) {
        webView.setBackgroundColor(Color.BLACK);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setUserAgentString(cleanUserAgent(s.getUserAgentString()));

        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(webView, true);

        final String chromeScript = loadChromeScript(context);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                String host = uri.getHost();

                if (("https".equals(scheme) || "http".equals(scheme)) && isInstagramHost(host)) {
                    return false; // fica dentro do WebView
                }
                if ("intent".equals(scheme) || "instagram".equals(scheme)) {
                    // Links "abrir no app" do Instagram: ignorar, a ideia é ficar aqui.
                    Log.d(TAG, "Bloqueado link de app: " + uri);
                    return true;
                }
                openExternally(view.getContext(), uri);
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (chromeScript != null) {
                    view.evaluateJavascript(chromeScript, null);
                    if (!hideInstagramChrome) {
                        view.evaluateJavascript("window.__instatube.setHide(false);", null);
                    }
                }
                CookieManager.getInstance().flush();
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage message) {
                String text = message.message();
                if (text != null && text.startsWith("[InstaTube]")) {
                    Log.i(TAG, text);
                }
                return true;
            }
        });
    }

    /** Tira as marcas de WebView do user-agent, que alguns sites usam para bloquear login. */
    static String cleanUserAgent(String ua) {
        if (ua == null) return null;
        return ua.replace("; wv", "").replaceAll(" Version/\\d+(\\.\\d+)*", "");
    }

    static boolean isInstagramHost(String host) {
        if (host == null) return false;
        return host.equals("instagram.com") || host.endsWith(".instagram.com")
                || host.endsWith(".cdninstagram.com");
    }

    private static void openExternally(Context context, Uri uri) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Log.w(TAG, "Nenhum app abre " + uri);
        }
    }

    private static synchronized String loadChromeScript(Context context) {
        if (cachedChromeScript != null) return cachedChromeScript;
        try (InputStream in = context.getAssets().open(CHROME_SCRIPT_ASSET)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            cachedChromeScript = out.toString(StandardCharsets.UTF_8.name());
        } catch (IOException e) {
            Log.e(TAG, "Não achei " + CHROME_SCRIPT_ASSET, e);
        }
        return cachedChromeScript;
    }
}
