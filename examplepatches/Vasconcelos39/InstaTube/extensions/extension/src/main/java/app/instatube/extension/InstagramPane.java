package app.instatube.extension;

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

/**
 * Uma "tela" do Instagram dentro de um WebView (Reels ou Conversas).
 *
 * Roda dentro do processo do YouTube (extensão do patch). Só APIs do Android.
 * Veio do spike da Fase 0 (spike/.../web/InstagramPane.java).
 *
 * O que ela cuida:
 * - cookies persistentes (o login fica salvo pelo próprio CookieManager do Android);
 * - user-agent de celular sem a marca "; wv" de WebView;
 * - links de fora do Instagram abrem no navegador do sistema;
 * - injeta o script que esconde a barra/cabeçalho do próprio Instagram;
 * - pausa os vídeos quando a tela some (senão o som continua por trás).
 */
final class InstagramPane {

    public static final String URL_REELS = "https://www.instagram.com/reels/";
    public static final String URL_INBOX = "https://www.instagram.com/direct/inbox/";
    public static final String URL_FEED = "https://www.instagram.com/";
    /** Perfil do próprio usuário: abre o feed, descobre o nome de usuário e vai para o perfil. */
    public static final String URL_PROFILE = "https://www.instagram.com/?instatube=perfil";

    private static final String PREFS = "instatube";
    private static final String KEY_USERNAME = "instagram_username";

    /**
     * Acha o link do próprio perfil na barra do Instagram (que está escondida, mas no DOM).
     * Devolve "/usuario/" ou null.
     */
    private static final String FIND_PROFILE_JS = "(function(){"
            + "var nav=document.querySelector('[data-instatube-hide=\"bottom-nav\"]');"
            + "if(!nav)return null;"
            + "var as=nav.querySelectorAll('a[href]');"
            + "for(var i=0;i<as.length;i++){var h=as[i].getAttribute('href');"
            + "if(!/^\\/[A-Za-z0-9._]+\\/$/.test(h))continue;"
            + "if(/^\\/(explore|reels|direct|accounts)\\//.test(h))continue;"
            + "if(as[i].querySelector('img'))return h;}"
            + "return null;})()";

    private static final String TAG = "InstaTube";

    private final WebView webView;
    private final String homeUrl;
    private boolean loaded;
    private boolean hideInstagramChrome = true;
    private long lastRedirectAt;
    private int redirectsInARow;
    private boolean clearHistoryOnNextLoad;
    private final boolean isProfile;
    private int findAttempts;

    // Altura (px) da barra invisível do Instagram no Reels: o overlay estica o WebView
    // esse tanto para ela ficar fora da tela. 0 nas outras páginas.
    private int extraBottomPx;
    private Runnable onExtraBottomChanged;
    private static final String NAV_HEIGHT_PREFIX = "[InstaTube] navh=";

    public InstagramPane(Context context, String homeUrl) {
        this.homeUrl = homeUrl;
        this.isProfile = URL_PROFILE.equals(homeUrl);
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
            String user = isProfile ? savedUsername() : null;
            webView.loadUrl(user != null ? "https://www.instagram.com/" + user + "/" : homeUrl);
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

    /** Volta ao endereço inicial da aba, como se abrisse pela primeira vez. */
    void reloadFromStart() {
        loaded = false;
        clearHistoryOnNextLoad = true;
        showIfNeeded();
    }

    int getExtraBottomPx() {
        return extraBottomPx;
    }

    void setOnExtraBottomChanged(Runnable listener) {
        onExtraBottomChanged = listener;
    }

    /** O script avisa a altura da barra (em px de CSS = dp) quando está no Reels. */
    private void onNavHeight(String value) {
        int css;
        try {
            css = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return;
        }
        // Limite de sanidade: a barra do Instagram tem ~50 dp; nada absurdo passa.
        if (css < 0 || css > 150) return;
        int px = Math.round(css * webView.getResources().getDisplayMetrics().density);
        if (px == extraBottomPx) return;
        extraBottomPx = px;
        if (onExtraBottomChanged != null) onExtraBottomChanged.run();
    }

    /** O WebView em si (para tratar a tecla voltar). */
    WebView getWebView() {
        return webView;
    }

    public void destroy() {
        webView.destroy();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configure(Context context) {
        webView.setBackgroundColor(Color.BLACK);

        // Fluidez do scroll: nenhuma view de fora rouba o gesto no meio do arrasto,
        // e o WebView pré-desenha o que está logo fora da tela.
        webView.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN && v.getParent() != null) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
            }
            return false;
        });
        webView.getSettings().setOffscreenPreRaster(true);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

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

        final String chromeScript = InstagramScript.HIDE_CHROME;

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                String host = uri.getHost();

                if (("https".equals(scheme) || "http".equals(scheme))
                        && (isInstagramHost(host) || isFacebookLoginHost(host))) {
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

            /**
             * Depois do login (ou do "salvar login"), o Instagram manda para o feed (/).
             * Esta tela é só Reels ou só Conversas, então volta para o endereço dela.
             * Pega também trocas de página sem recarregar (o Instagram é uma SPA).
             */
            @Override
            public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
                if (homeUrl.equals(URL_FEED) || !isLandingPage(url)) return;
                if (isProfile) {
                    // Perfil: no feed, procura o link do próprio perfil e vai para ele.
                    findAttempts = 0;
                    findProfileAndGo(view);
                    return;
                }
                // Proteção: se o Instagram insistir em mandar para o feed, não fica em loop.
                long now = android.os.SystemClock.uptimeMillis();
                redirectsInARow = now - lastRedirectAt < 10_000 ? redirectsInARow + 1 : 1;
                lastRedirectAt = now;
                if (redirectsInARow > 3) {
                    Log.w(TAG, "Muitos redirecionamentos, deixando no feed");
                    return;
                }
                Log.i(TAG, "Feed/login concluído, voltando para " + homeUrl);
                // Depois de carregar, apaga o histórico: senão o Voltar cai de novo no feed
                // e entra em loop.
                clearHistoryOnNextLoad = true;
                view.post(() -> view.loadUrl(homeUrl));
            }

            /** Sem internet ou erro na página principal: tenta de novo na próxima vez que a aba abrir. */
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) {
                    Log.w(TAG, "Erro ao carregar " + request.getUrl() + ": " + error.getDescription());
                    loaded = false;
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (clearHistoryOnNextLoad && !isLandingPage(url)) {
                    clearHistoryOnNextLoad = false;
                    view.clearHistory();
                }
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
                if (text != null && text.startsWith(NAV_HEIGHT_PREFIX)) {
                    onNavHeight(text.substring(NAV_HEIGHT_PREFIX.length()));
                }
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

    private String savedUsername() {
        return webView.getContext().getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_USERNAME, null);
    }

    /** O Instagram monta a barra aos poucos: tenta algumas vezes, com intervalos crescentes. */
    private void findProfileAndGo(WebView view) {
        if (findAttempts >= 6) {
            Log.w(TAG, "Não achei o link do perfil");
            return;
        }
        long delay = 700L * (findAttempts + 1);
        findAttempts++;
        view.postDelayed(() -> view.evaluateJavascript(FIND_PROFILE_JS, result -> {
            String href = result == null ? null : result.replace("\"", "");
            if (href == null || href.equals("null") || !href.matches("/[A-Za-z0-9._]+/")) {
                findProfileAndGo(view);
                return;
            }
            String user = href.substring(1, href.length() - 1);
            Log.i(TAG, "Perfil encontrado: " + user);
            view.getContext().getApplicationContext()
                    .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(KEY_USERNAME, user).apply();
            clearHistoryOnNextLoad = true;
            view.loadUrl("https://www.instagram.com" + href);
        }), delay);
    }

    /** Feed inicial ou telas pós-login, que não fazem sentido nesta aba. */
    static boolean isLandingPage(String url) {
        if (url == null) return false;
        Uri uri = Uri.parse(url);
        if (!isInstagramHost(uri.getHost())) return false;
        String path = uri.getPath();
        return path == null || path.isEmpty() || path.equals("/")
                || path.startsWith("/accounts/onetap");
    }

    /** "Entrar com o Facebook" passa por estes endereços; precisa ficar dentro do WebView. */
    static boolean isFacebookLoginHost(String host) {
        if (host == null) return false;
        return host.equals("facebook.com") || host.endsWith(".facebook.com")
                || host.equals("accountscenter.meta.com") || host.endsWith(".meta.com");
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

}
