package app.mcpengu.extension.sbrextensions;

import android.content.Context;

/**
 * Serves Samsung Internet's internal extensions page URL as a real in-browser page.
 *
 * Samsung Internet has no chrome://extensions WebUI (verified: no extensions-manager
 * resources in the pak or libterrace.so), and this build rewrites a typed
 * {@code chrome://} URL to {@code http://} before the renderer ever sees it. The page
 * therefore lives on the browser's own {@code internet://} scheme, whose hosts are
 * whitelisted by {@code TerraceConstants.WEB_UI_URLS}; the patch adds {@code extensions}
 * to that map (which also makes the omnibox suggest it) and intercepts the URL before
 * the rewrite turns it into a dead end.
 *
 * Instead of redirecting to the Java manager activity, the page is rendered in the very
 * tab that navigated to it by {@link SbxPageBridge}: HTML committed under the
 * {@code internet://extensions} URL itself, talking to Java through a token-guarded
 * Java bridge object - the closest equivalent to chrome://extensions this runtime can
 * render, and what the URL promises: a page with the extension list, enable toggles,
 * details links and remove buttons.
 *
 * Failure design: an exact string compare against fixed literals - no reflection on the
 * hot path, and any Throwable falls through to normal navigation. A previous version of
 * this idea hooked the shared Tab.loadUrl funnel with a URL parser that could mis-detect,
 * and one false positive aborted every navigation (browsing broke). This hook only ever
 * consumes the two page literals below; every other URL passes through untouched.
 *
 * Both host methods keep their parameters in high registers (.locals 15), so the patch
 * moves the URL and the receiver into low registers before calling the hooks.
 */
public final class SbxExtensionsPage {
    static final String EXTRA_FOCUS_ID = "app.mcpengu.sbx.FOCUS_ID";
    private static final String PAGE_PREFIX = "internet://extensions";
    private static final String CHROME_PAGE_PREFIX = "chrome://extensions";
    private static final String EXT_NAV_PREFIX = "https://chromewebstore.google.com/sbx-extensions";
    private static final java.util.regex.Pattern EXT_ID_PATTERN =
            java.util.regex.Pattern.compile("[a-p]{32}");
    private static final android.os.Handler MAIN_HANDLER =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private static volatile java.lang.reflect.Method terraceEvalJs;
    private static volatile Class<?> terraceEvalCbClass;
    private static String lastExtNavUrl;
    private static long lastExtNavAt;

    /**
     * Intercepts clicks on {@code chrome://extensions} / {@code internet://extensions} links
     * inside extension pages before Blink's {@code SecurityOrigin::CanDisplay} rejects the
     * cross-scheme link with {@code Not allowed to load local resource}. Text block: no
     * backslashes.
     */
    private static final String EXT_LINKS_SCRIPT = """
(function(){
 if(window.__sbxExtLinks)return;
 window.__sbxExtLinks=1;
 function matchExt(h){
  if(!h)return false;
  var l=h.trim().toLowerCase();
  var p=l.startsWith('chrome://extensions')?19:l.startsWith('internet://extensions')?21:0;
  if(!p)return false;
  var c=l.charAt(p);
  return c===''||c==='/'||c==='?'||c==='#';
 }
 document.addEventListener('click',function(ev){
  var path=ev.composedPath?ev.composedPath():[];
  var a=null;
  for(var i=0;i<path.length;i++){
   var n=path[i];
   if(n&&n.tagName==='A'&&n.getAttribute&&n.getAttribute('href')){a=n;break}
  }
  if(!a&&ev.target&&ev.target.closest)a=ev.target.closest('a[href]');
  if(!a)return;
  var href=a.getAttribute('href')||'';
  if(!matchExt(href))return;
  ev.preventDefault();
  ev.stopImmediatePropagation();
  var nt=a.target==='_blank'?'&nt=1':'';
  location.href='https://chromewebstore.google.com/sbx-extensions?to='+encodeURIComponent(href.trim())+nt;
 },true);
})();
""";

    private SbxExtensionsPage() { }

    /**
     * True when the URL is the extensions page, on either scheme: internet://extensions
     * (this browser's own WebUI scheme) or chrome://extensions (what MV3 extensions such
     * as Violentmonkey link to from their "Allow user scripts" notice). Accepts the
     * trailing-slash, ?id= and /shortcuts forms, and the page's own #/ view routes; a longer host or path
     * ("internet://extensions-evil", "chrome://extensionsfoo") is not ours and must fall
     * through.
     */
    static boolean isExtensionsPage(String url) {
        return isPage(url, PAGE_PREFIX) || isPage(url, CHROME_PAGE_PREFIX);
    }

    private static boolean isPage(String url, String prefix) {
        if (url == null || !url.startsWith(prefix)) return false;
        String rest = url.substring(prefix.length());
        return rest.isEmpty() || rest.charAt(0) == '/' || rest.charAt(0) == '?'
                || rest.charAt(0) == '#';
    }

    static boolean isExtensionNavUrl(String url) {
        return isPage(url, EXT_NAV_PREFIX);
    }

    private static String normalizeExtensionsUrl(String url) {
        if (url != null && url.startsWith(CHROME_PAGE_PREFIX)) {
            return PAGE_PREFIX + url.substring(CHROME_PAGE_PREFIX.length());
        }
        return url;
    }

    /**
     * True when Browsing Assist's summarize controller should skip injecting and calling
     * {@code SiTextIsRobotsIndexBlocked()} on internal/extension pages.
     */
    private static volatile java.lang.reflect.Method delegateGetUrl;

    public static boolean shouldSkipSummaryScript(Object delegate) {
        if (delegate == null) return false;
        try {
            java.lang.reflect.Method getUrl = delegateGetUrl;
            if (getUrl == null) {
                getUrl = delegate.getClass().getMethod("getUrl");
                delegateGetUrl = getUrl;
            }
            Object u = getUrl.invoke(delegate);
            if (!(u instanceof String)) return false;
            String url = (String) u;
            return url.startsWith("chrome-extension://") || url.startsWith("internet://")
                    || url.startsWith("chrome://") || url.startsWith("devtools://")
                    || url.startsWith("data:text/html");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * The page's initial view for a chrome://extensions deep link: {@code ?id=<id>} opens
     * that extension's details, {@code /shortcuts} the keyboard shortcuts, anything else
     * the list. Only fixed shapes are returned; the route is baked into the page script.
     */
    static String route(String url) {
        String id = extensionId(url);
        if (id != null) return "details/" + id;
        String rest = url.substring(url.indexOf("extensions") + "extensions".length());
        if (rest.startsWith("/shortcuts")) return "shortcuts";
        return "";
    }

    /** The {@code id} query parameter, when it is a valid 32-letter extension id. */
    static String extensionId(String url) {
        if (url == null) return null;
        int hash = url.indexOf('#');
        if (hash >= 0) url = url.substring(0, hash);
        int q = url.indexOf('?');
        if (q < 0) return null;
        String[] pairs = url.substring(q + 1).split("&");
        for (String pair : pairs) {
            int eq = pair.indexOf('=');
            if (eq < 0 || !"id".equals(pair.substring(0, eq))) continue;
            String id = pair.substring(eq + 1);
            return EXT_ID_PATTERN.matcher(id).matches() ? id : null;
        }
        return null;
    }

    /**
     * Hook for Terrace.loadUrl: every Java-initiated navigation (omnibox, links,
     * chrome.tabs.create) funnels here. Consuming the URL returns true so the original
     * body - including the internet:// -> chrome://urls fallback - never runs; the page
     * is rendered into this Terrace instead.
     */
    public static boolean handleLoadUrl(String url, Object terrace) {
        try {
            if (SbxWebStore.isInstallUrl(url)) {
                SbxManager.log("page: install link " + url);
                SbxWebStore.consume(url);
                return true;
            }
            if (isExtensionNavUrl(url)) {
                return consumeExtensionNav(url, terrace, null);
            }
            // Desktop UA for the store, mobile again elsewhere. Runs before the load
            // commits, so the request itself carries the right user agent.
            SbxWebStore.applyUserAgent(terrace, url);
            if (!isExtensionsPage(url) || terrace == null) return false;
            Context context = applicationContext();
            if (context == null) {
                SbxManager.log("page: no application context");
                return false;
            }
            SbxManager.log("page: " + url);
            useOwnColors(terrace, true);
            return SbxPageBridge.load(terrace, context, PAGE_PREFIX, route(url));
        } catch (Throwable t) {
            SbxManager.log("handleLoadUrl failed: " + t);
            return false;
        }
    }

    /**
     * Hook for InterceptNavigationDelegateImpl.shouldIgnoreNavigation: renderer-initiated
     * navigations (a link on a page, an extension's "Allow user scripts" link) bypass
     * Terrace.loadUrl and arrive here instead. Returning true cancels the renderer
     * navigation; the URL is re-issued through the delegate's own client
     * ({@code loadUrlIfPossible}, the call Samsung uses to clobber the main frame), which
     * reaches {@link #handleLoadUrl} with the tab's Terrace. Posted, because the
     * navigation being intercepted is still in flight.
     */
    public static boolean shouldIgnoreNavigation(String url, Object delegate) {
        try {
            // The store page's own Install banner navigates here from the renderer.
            if (SbxWebStore.isInstallUrl(url)) {
                SbxManager.log("page(nav): install link " + url);
                SbxWebStore.consume(url);
                return true;
            }
            if (isExtensionNavUrl(url)) {
                return consumeExtensionNav(url, null, delegate);
            }
            if (!isExtensionsPage(url) || delegate == null) return false;
            return reissueViaDelegate(url, delegate);
        } catch (Throwable t) {
            SbxManager.log("shouldIgnoreNavigation failed: " + t);
            return false;
        }
    }

    private static boolean reissueViaDelegate(String url, Object delegate) throws Exception {
        java.lang.reflect.Field f = delegate.getClass().getDeclaredField("mClient");
        f.setAccessible(true);
        final Object client = f.get(delegate);
        if (client == null) return false;
        Class<?> paramsClass = Class.forName("com.sec.android.app.sbrowser.tab.LoadUrlParams");
        final Object params = paramsClass.getConstructor(String.class, int.class)
                .newInstance(url, 0);
        final java.lang.reflect.Method load = client.getClass()
                .getMethod("loadUrlIfPossible", paramsClass);
        SbxManager.log("page(nav)");
        MAIN_HANDLER.post(() -> {
            try {
                load.invoke(client, params);
            } catch (Throwable t) {
                SbxManager.log("page(nav) load failed: " + t);
            }
        });
        return true;
    }

    private static boolean isTrustedExtensionNavSource(Object terrace, Object delegate) {
        try {
            if (terrace != null) {
                java.lang.reflect.Method getUrl = terraceGetUrl;
                if (getUrl == null) {
                    getUrl = terrace.getClass().getMethod("getUrl");
                    terraceGetUrl = getUrl;
                }
                Object u = getUrl.invoke(terrace);
                if (u instanceof String) {
                    String s = (String) u;
                    return s.startsWith("chrome-extension://") || isExtensionsPage(s)
                            || s.startsWith("data:text/html");
                }
            }
            if (delegate != null) {
                java.lang.reflect.Method getUrl = delegateGetUrl;
                if (getUrl == null) {
                    getUrl = delegate.getClass().getMethod("getUrl");
                    delegateGetUrl = getUrl;
                }
                Object u = getUrl.invoke(delegate);
                if (u instanceof String) {
                    String s = (String) u;
                    return s.startsWith("chrome-extension://") || isExtensionsPage(s)
                            || s.startsWith("data:text/html");
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static boolean consumeExtensionNav(String url, Object terrace, Object delegate) {
        try {
            if (!isTrustedExtensionNavSource(terrace, delegate)) {
                SbxManager.log("consumeExtensionNav rejected untrusted origin");
                return true;
            }
            android.net.Uri u = android.net.Uri.parse(url);
            String to = u.getQueryParameter("to");
            if (!isExtensionsPage(to)) return true;
            long now = android.os.SystemClock.uptimeMillis();
            synchronized (SbxExtensionsPage.class) {
                if (url.equals(lastExtNavUrl) && now - lastExtNavAt < 400) return true;
                lastExtNavUrl = url;
                lastExtNavAt = now;
            }
            String normalized = normalizeExtensionsUrl(to);
            boolean newTab = "1".equals(u.getQueryParameter("nt"));
            if (newTab) {
                android.app.Activity browser = currentBrowser();
                if (browser != null && SbxManager.openInTab(browser, normalized, true)) {
                    return true;
                }
            }
            if (terrace != null) {
                Context context = applicationContext();
                if (context != null) {
                    useOwnColors(terrace, true);
                    SbxPageBridge.load(terrace, context, PAGE_PREFIX, route(normalized));
                    return true;
                }
            }
            if (delegate != null) {
                return reissueViaDelegate(normalized, delegate);
            }
            return true;
        } catch (Throwable t) {
            SbxManager.log("consumeExtensionNav failed: " + t);
            return true;
        }
    }

    private static void armExtensionLinks(Object terrace) {
        try {
            Class<?> cbClass = terraceEvalCbClass;
            if (cbClass == null) {
                cbClass = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
                terraceEvalCbClass = cbClass;
            }
            java.lang.reflect.Method eval = terraceEvalJs;
            if (eval == null) {
                eval = terrace.getClass().getMethod("evaluateJavaScript", String.class, cbClass);
                terraceEvalJs = eval;
            }
            eval.invoke(terrace, EXT_LINKS_SCRIPT, null);
        } catch (Throwable t) {
            SbxManager.log("armExtensionLinks failed: " + t);
        }
    }

    /**
     * Hook for Terrace.didFinishLoad: a tab restored from the session replays the stored
     * page without Terrace.loadUrl, so it has no bridge; this repairs it. Web pages are
     * rejected on the reported URL first, so ordinary loads only pay a startsWith.
     */
    public static void onPageFinished(Object terrace, String url, boolean mainFrame) {
        try {
            if (!mainFrame || terrace == null || url == null) return;
            // The Chrome Web Store's own install button is armed on its pages (a capture
            // click listener that reroutes the click to the install flow); it must be
            // offered before the http guard below, which would otherwise skip it.
            if (url.startsWith("https://chromewebstore.google.com/")) {
                SbxWebStore.armStoreButton(terrace, url);
                return;
            }
            if (url.startsWith("http")) return;
            if (url.startsWith("chrome-extension://")) {
                armExtensionLinks(terrace);
                return;
            }
            Context context = applicationContext();
            if (context == null) return;
            // Samsung's session restore can bring a page that was re-entered through
            // back/forward back as its raw data: URL (address bar "data:text/html...",
            // insecure icon). It is recognised by the install's page token, which no
            // other document has, and rendered again under its own URL - once per tab;
            // returning to that entry afterwards only needs the bridge.
            if (url.startsWith("data:text/html") && SbxPageBridge.isOwnDataUrl(context, url)) {
                SbxPageBridge.rerender(terrace, context, PAGE_PREFIX);
                return;
            }
            java.lang.reflect.Method getUrl = terraceGetUrl;
            if (getUrl == null) {
                getUrl = terrace.getClass().getMethod("getUrl");
                terraceGetUrl = getUrl;
            }
            Object visible = getUrl.invoke(terrace);
            if (!(visible instanceof String) || !isExtensionsPage((String) visible)) return;
            SbxPageBridge.repair(terrace, context);
        } catch (Throwable t) {
            SbxManager.log("onPageFinished failed: " + t);
        }
    }

    /** Terraces this page switched to their own colours (weak: tabs come and go). */
    private static final java.util.Map<Object, Boolean> OWN_COLORS =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static volatile boolean anyOwnColors;
    private static volatile java.lang.reflect.Method navIsSameDocument;
    private static volatile java.lang.reflect.Method navGetUrl;
    private static volatile java.lang.reflect.Method gurlGetSpec;
    private static volatile java.lang.reflect.Method terraceSetShouldApplyPCS;
    private static volatile java.lang.reflect.Method appStatusGetFocusedActivity;
    private static volatile java.lang.reflect.Method appStatusGetAppContext;

    public static void onNavigationStarted(Object terrace, Object handle) {
        if (terrace == null || handle == null) return;
        try {
            java.lang.reflect.Method sameDoc = navIsSameDocument;
            java.lang.reflect.Method getUrl = navGetUrl;
            if (sameDoc == null || getUrl == null) {
                Class<?> c = handle.getClass();
                sameDoc = c.getMethod("isSameDocument");
                getUrl = c.getMethod("getUrl");
                navIsSameDocument = sameDoc;
                navGetUrl = getUrl;
            }
            if ((Boolean) sameDoc.invoke(handle)) return;
            Object gurl = getUrl.invoke(handle);
            if (gurl == null) return;
            java.lang.reflect.Method getSpec = gurlGetSpec;
            if (getSpec == null) {
                getSpec = gurl.getClass().getMethod("getSpec");
                gurlGetSpec = getSpec;
            }
            Object spec = getSpec.invoke(gurl);
            if (!(spec instanceof String)) return;
            String url = (String) spec;
            // Renderer-initiated navigations never reach the loadUrl hook, so the store's
            // desktop user agent is switched here as well.
            SbxWebStore.onNavigationStarted(terrace, url);
            boolean ownDoc = isPageDocument(url);
            useOwnColors(terrace, ownDoc);
            if (!ownDoc) SbxPageBridge.detachIfBridged(terrace);
        } catch (Throwable t) {
            SbxManager.log("onNavigationStarted failed: " + t);
        }
    }

    /**
     * The page's own navigations: its URL (session restore) or the data: URL
     * loadDataWithBaseURL and back/forward commit, recognised by the page token.
     */
    private static boolean isPageDocument(String url) {
        if (isExtensionsPage(url)) return true;
        if (!url.startsWith("data:text/html")) return false;
        Context context = applicationContext();
        return context != null && SbxPageBridge.isOwnDataUrl(context, url);
    }

    /**
     * Sets the Terrace's should_apply_pcs flag. Only Terraces this class turned on are
     * ever turned off, so a tab Samsung itself created with the flag keeps it.
     */
    private static void useOwnColors(Object terrace, boolean on) {
        if (!on && !anyOwnColors) return;
        if (on == OWN_COLORS.containsKey(terrace)) return;
        try {
            java.lang.reflect.Method setPcs = terraceSetShouldApplyPCS;
            if (setPcs == null) {
                setPcs = terrace.getClass().getMethod("setShouldApplyPCS", boolean.class);
                terraceSetShouldApplyPCS = setPcs;
            }
            setPcs.invoke(terrace, on);
            if (on) {
                OWN_COLORS.put(terrace, Boolean.TRUE);
                anyOwnColors = true;
            } else {
                OWN_COLORS.remove(terrace);
            }
            SbxManager.log("page: own colours " + (on ? "on" : "off"));
        } catch (Throwable t) {
            SbxManager.log("page: setShouldApplyPCS failed: " + t);
        }
    }

    private static volatile java.lang.reflect.Method terraceGetUrl;

    /**
     * Hook for TerraceSecurityStateModel.getSecurityLevelForWebContents: true when the
     * Terrace shows the extensions page. The page is committed from inline HTML, which
     * Chromium rates WARNING (6) - the "Unsecure connection" icon and Privacy info sheet.
     * The hook reports NONE (0) instead, the level Samsung's own internal pages have, so
     * the security icon is hidden as it is for them. Called on every toolbar refresh, so
     * the getter is cached and any failure answers false (the original level stands).
     */
    public static boolean isPageTerrace(Object terrace) {
        if (terrace == null) return false;
        try {
            java.lang.reflect.Method getUrl = terraceGetUrl;
            if (getUrl == null) {
                getUrl = terrace.getClass().getMethod("getUrl");
                terraceGetUrl = getUrl;
            }
            Object url = getUrl.invoke(terrace);
            return url instanceof String && isExtensionsPage((String) url);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * The foreground browser window, or null. The hooks run inside Terrace and the
     * navigation delegate, which have no Activity of their own; whenever a navigation is
     * happening, the last tracked focused activity is the window it happens in.
     */
    static android.app.Activity currentBrowser() {
        try {
            java.lang.reflect.Method m = appStatusGetFocusedActivity;
            if (m == null) {
                m = Class.forName("com.sec.terrace.TerraceApplicationStatus")
                        .getMethod("getLastTrackedFocusedActivity");
                appStatusGetFocusedActivity = m;
            }
            Object main = m.invoke(null);
            if (main instanceof android.app.Activity) return (android.app.Activity) main;
        } catch (Throwable ignored) {
        }
        return null;
    }

    static String currentBrowserPackage() {
        Context app = applicationContext();
        return app != null ? app.getPackageName() : "";
    }

    private static Context applicationContext() {
        try {
            java.lang.reflect.Method m = appStatusGetAppContext;
            if (m == null) {
                m = Class.forName("com.sec.terrace.TerraceApplicationStatus")
                        .getMethod("getApplicationContext");
                appStatusGetAppContext = m;
            }
            Object app = m.invoke(null);
            if (app instanceof Context) return (Context) app;
        } catch (Throwable ignored) {
        }
        return null;
    }
}
