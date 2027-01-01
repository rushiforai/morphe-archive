package app.mcpengu.extension.sbrdevtools;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Full Chrome DevTools for the current tab, opened in a tab of its own.
 *
 * Samsung Internet ships no DevTools frontend and has no loader for the devtools:// scheme
 * (its Chromium is built without the DevTools WebUI data source, so a navigation fails with
 * ERR_UNKNOWN_URL_SCHEME), but its DevTools server is live and reports its Chromium
 * revision. The frontend matching that revision is served from the patch's bundled copy by
 * {@link DevToolsProxy} on 127.0.0.1 and loaded as the tab's top-level document, while the
 * browser shows Chrome's own URL, {@code devtools://devtools/bundled/devtools_app.html?ws=...}.
 *
 * That pairing is Chromium's own: a navigation may carry a virtual URL to display instead of
 * the URL it loads (the mechanism behind loadDataWithBaseURL and Android's PDF viewer). It is
 * reachable from Java through NavigationController.loadUrl with LoadUrlParams - see
 * {@link #load} - so no part of the frontend lives in a frame or a data: URL, and the
 * frontend keeps the real http origin its module workers, storage and CSP need.
 *
 * The URL that is loaded names this process's proxy port, token and DevTools target, all of
 * which are gone after the browser restarts. {@link #onNavigationStarted} therefore re-points
 * a restored tab (and anything else that navigates to a stale frontend URL) at the live proxy
 * and, when the inspected page's target id no longer exists, at the page now showing the URL
 * the frontend URL recorded.
 *
 * The frontend is not hosted in an android.webkit.WebView: inside this app the system
 * WebView binds Terrace's identically named org.chromium sandboxed renderer services and
 * never renders. Terrace itself renders it fine.
 */
public final class DevTools {
    /**
     * The click's marker lives on the &lt;html&gt; element: Samsung's tab.evaluateJavaScript runs
     * in an isolated world, so a window property would be invisible to CDP's main-world
     * Runtime.evaluate, but the DOM is shared. Reading it removes it.
     */
    static final String MARK_ATTRIBUTE = "data-sbdt-mark";

    private static final String TAG = "app.mcpengu.sbdt";
    static final String DEVTOOLS_URL = "devtools://devtools/bundled/devtools_app.html";
    /** The frontend page of any DevTools URL, ours or Chrome's. */
    private static final String FRONTEND_PAGE = "/bundled/devtools_app.html";
    /** Query parameter holding the inspected page's URL, so a restored tab can find it again. */
    private static final String INSPECTED_PARAM = "sbdti";
    private static final String PAGE_PATH = "/devtools/page/";
    private static final Pattern LOOPBACK_FRONTEND_PATTERN = Pattern.compile(
            "^http://127\\.0\\.0\\.1:\\d{1,5}/[0-9a-f]{32}/bundled/devtools_app\\.html\\?ws=");
    private static final ConcurrentHashMap<String, Method> INVOKE_CACHE = new ConcurrentHashMap<>();
    private static volatile Method mCurrentApplication;
    private static volatile Method mGetTabList;
    private static volatile Method mCreateNewTab;
    private static volatile Method mSetCurrentTab;
    private static volatile Class<?> cLoadUrlParams;
    private static volatile Constructor<?> ctorLoadUrlParams;
    private static volatile Method mSetLoadType;
    private static volatile Field fVirtualUrl;
    private static volatile Method mLoadUrl;
    private static volatile Object eTabLaunchFromLink;

    /**
     * NavigationController.LOAD_TYPE_PDF_ANDROID: the Android-only load type that displays
     * LoadUrlParams' virtual URL in place of the URL being loaded, with no restriction on
     * either (LOAD_TYPE_DATA, the other one, requires a data: URL).
     */
    private static final int LOAD_TYPE_WITH_VIRTUAL_URL = 3;

    /**
     * How long a frontend's claim on its page holds before the claiming tab must also be
     * showing it: a load just issued has not updated the tab's visible URL yet.
     */
    private static final long CLAIM_GRACE_MS = 10_000;

    /** How long a repair waits for the page it inspects to reappear after a restore. */
    private static final int REPAIR_RETRIES = 10;
    private static final long REPAIR_RETRY_MS = 500;
    /** Waiting DevTools tabs kept at once; a browser cannot usefully have more than this. */
    private static final int MAX_PENDING = 32;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static DevToolsProxy proxy;

    /**
     * Target id -> the WebContents whose frontend was last loaded for it. Main thread only.
     * Keeps a restore from attaching a second frontend to a page that already has one.
     */
    private static final Map<String, Claim> CLAIMS = new HashMap<>();

    /**
     * Inspected URL -> a DevTools tab that wanted to attach to it while it was not loaded yet.
     * A restored DevTools tab can come back before (or without) the page it inspects, and a
     * background tab may not load until the user opens it; the repair is finished from
     * {@link #onNavigationStarted} when that page finally navigates. Main thread only.
     */
    private static final Map<String, PendingRepair> PENDING = new HashMap<>();

    private static final class PendingRepair {
        final WeakReference<Object> frontend;
        final String navigated;

        PendingRepair(Object frontend, String navigated) {
            this.frontend = new WeakReference<>(frontend);
            this.navigated = navigated;
        }
    }

    private static final class Claim {
        final WeakReference<Object> webContents;
        final long at = SystemClock.uptimeMillis();

        Claim(Object webContents) {
            this.webContents = new WeakReference<>(webContents);
        }
    }

    private DevTools() { }

    private static synchronized DevToolsProxy proxy(Context context, String revision)
            throws java.io.IOException {
        if (proxy == null) proxy = new DevToolsProxy(new DevToolsFrontend(context, revision));
        return proxy;
    }

    /** Resolves the tab's target off the UI thread, then opens DevTools for it. */
    static void open(Activity activity, String pageUrl, String mark) {
        new Thread(() -> {
            try {
                String revision = DevToolsSocket.revision();
                DevToolsProxy p = proxy(activity, revision);
                JSONObject target = null;
                // The marker is set asynchronously by the menu click; give it a moment.
                for (int attempt = 0; attempt < 4 && target == null; attempt++) {
                    if (attempt > 0) Thread.sleep(250);
                    target = pick(pages(), pageUrl, mark);
                }
                if (target == null) {
                    toast(activity, "No inspectable page found for this tab");
                    return;
                }
                String id = target.optString("id");
                String url = frontendUrl(p, id, target.optString("url"));
                String shown = devToolsUrl(p, id);
                Log.i(TAG, "open: target " + id + " rev " + revision);
                MAIN.post(() -> {
                    if (!showExisting(activity, id) && !openInNewTab(activity, url, shown)) {
                        toast(activity, "Could not open DevTools");
                    }
                });
            } catch (Throwable t) {
                Log.i(TAG, "open failed: " + t);
                toast(activity, "Browser DevTools server unavailable: " + t.getMessage());
            }
        }, "sbdt-open").start();
    }

    /** What is loaded: the served frontend, told which target to attach to and which page it is. */
    private static String frontendUrl(DevToolsProxy p, String targetId, String inspected) {
        if (!DevToolsSocket.isValidTargetId(targetId)) {
            throw new IllegalArgumentException("invalid DevTools target id");
        }
        return p.frontendBase() + "devtools_app.html?ws=" + p.endpoint() + PAGE_PATH + targetId
                + "&" + INSPECTED_PARAM + "=" + Uri.encode(inspected);
    }

    /** What the browser shows: the URL Chrome itself uses for this frontend. */
    private static String devToolsUrl(DevToolsProxy p, String targetId) {
        if (!DevToolsSocket.isValidTargetId(targetId)) {
            throw new IllegalArgumentException("invalid DevTools target id");
        }
        return DEVTOOLS_URL + "?ws=" + p.endpoint() + PAGE_PATH + targetId;
    }

    private static String redactUrlForLog(String url) {
        if (url == null) return "";
        int q = url.indexOf('?');
        return q >= 0 ? url.substring(0, q) + "?..." : url;
    }

    private static List<JSONObject> pages() throws java.io.IOException {
        List<JSONObject> pages = new ArrayList<>();
        JSONArray all = DevToolsSocket.list();
        for (int i = 0; i < all.length(); i++) {
            JSONObject t = all.optJSONObject(i);
            if (t != null && "page".equals(t.optString("type"))) pages.add(t);
        }
        return pages;
    }

    /** Same URL in several tabs: the one carrying the click's marker wins. */
    private static JSONObject pick(List<JSONObject> pages, String pageUrl, String mark) {
        List<JSONObject> sameUrl = new ArrayList<>();
        for (JSONObject t : pages) {
            if (!pageUrl.isEmpty() && pageUrl.equals(t.optString("url"))) sameUrl.add(t);
        }
        if (sameUrl.size() == 1 && mark == null) return sameUrl.get(0);
        if (mark != null) {
            for (JSONObject t : sameUrl.isEmpty() ? pages : sameUrl) {
                if (isFrontend(t.optString("url"))) continue;
                String value = DevToolsSocket.evaluate(t.optString("id"),
                        "(() => { const e = document.documentElement;"
                                + " const v = e.getAttribute('" + MARK_ATTRIBUTE + "');"
                                + " e.removeAttribute('" + MARK_ATTRIBUTE + "');"
                                + " return String(v); })()");
                if (mark.equals(value)) {
                    Log.i(TAG, "pick: matched by marker");
                    return t;
                }
            }
        }
        return sameUrl.isEmpty() ? null : sameUrl.get(0);
    }

    static boolean isFrontend(String url) {
        if (url == null) return false;
        return url.startsWith(DEVTOOLS_URL + "?ws=")
                || LOOPBACK_FRONTEND_PATTERN.matcher(url).find();
    }

    /**
     * A devtools://devtools/bundled/devtools_app.html URL naming a page target: what this
     * patch displays and what {@link #handleLoadUrl} can serve.
     *
     * Also the hook for UrlUtils.isWebUIUrl and UrlUtils.isForbiddenUri, the two filters
     * that keep such a URL from ever reaching Terrace.loadUrl: the omnibox replaces any text
     * that is not a WebUI URL with the native autocomplete's top match (a search for the
     * text, as devtools: is an unknown scheme there), and a VIEW intent whose scheme is not
     * in UrlUtils.ACCEPTED_SCHEMES is dropped as an invalid web address. Only this exact
     * form is admitted, so any other devtools: text still behaves as it did.
     */
    public static boolean isDevToolsUrl(String url) {
        try {
            if (url == null || !url.startsWith(DEVTOOLS_URL + "?")) return false;
            String ws = Uri.parse(url).getQueryParameter("ws");
            if (ws == null) return false;
            int idx = ws.indexOf(PAGE_PATH);
            if (idx < 0) return false;
            String targetId = ws.substring(idx + PAGE_PATH.length());
            return DevToolsSocket.isValidTargetId(targetId);
        } catch (Throwable t) {
            return false;
        }
    }

    /** UrlUtils.isForbiddenUri's Uri form of {@link #isDevToolsUrl}. */
    public static boolean isDevToolsUri(Uri uri) {
        return uri != null && isDevToolsUrl(uri.toString());
    }

    /**
     * Hook for Terrace.loadUrl, every Java-initiated navigation (the omnibox, a VIEW intent,
     * a bookmark, history): Samsung's Chromium cannot load the devtools: scheme at all, so
     * the URL this patch displays would fail with ERR_UNKNOWN_URL_SCHEME if it were navigated
     * to again. Returning true swallows that load; the frontend the URL names is loaded
     * instead, under the same URL. Renderer-initiated navigations are deliberately not
     * hooked: a web page may not open DevTools, in this browser as in Chrome.
     */
    public static boolean handleLoadUrl(String url, Object terrace) {
        try {
            if (terrace == null || !isDevToolsUrl(url)) return false;
            Log.i(TAG, "loadUrl: serving " + DEVTOOLS_URL);
            new Thread(() -> repair(terrace, url), "sbdt-open-url").start();
            return true;
        } catch (Throwable t) {
            Log.i(TAG, "loadUrl: " + t);
            return false;
        }
    }

    /**
     * Hook for Terrace.notifyDidStartNavigation: a navigation to a DevTools frontend URL that
     * this process cannot serve - a tab restored from a previous run, whose proxy port, token
     * and target id are all stale, or the displayed devtools:// URL itself, which no Chromium
     * in this browser can load - is re-issued against the live proxy.
     */
    private static volatile boolean hasPending;
    private static volatile Method mNavIsPrimaryMainFrame;
    private static volatile Method mNavGetUrl;
    private static volatile Method mGurlGetSpec;
    private static volatile Method mNavGetWebContents;

    public static void onNavigationStarted(Object navigationHandle) {
        try {
            if (navigationHandle == null) return;
            Method isPrimary = mNavIsPrimaryMainFrame;
            Method getUrl = mNavGetUrl;
            if (isPrimary == null || getUrl == null) {
                Class<?> c = navigationHandle.getClass();
                isPrimary = c.getMethod("isInPrimaryMainFrame");
                isPrimary.setAccessible(true);
                getUrl = c.getMethod("getUrl");
                getUrl.setAccessible(true);
                mNavIsPrimaryMainFrame = isPrimary;
                mNavGetUrl = getUrl;
            }
            if (!(Boolean) isPrimary.invoke(navigationHandle)) return;
            Object url = getUrl.invoke(navigationHandle);
            final String navigated;
            if (url != null) {
                Method getSpec = mGurlGetSpec;
                if (getSpec == null) {
                    getSpec = url.getClass().getMethod("getSpec");
                    getSpec.setAccessible(true);
                    mGurlGetSpec = getSpec;
                }
                navigated = (String) getSpec.invoke(url);
            } else {
                navigated = null;
            }
            if (!isFrontend(navigated)) {
                completePending(navigated);
                return;
            }
            Method getWc = mNavGetWebContents;
            if (getWc == null) {
                getWc = navigationHandle.getClass().getMethod("getWebContents");
                getWc.setAccessible(true);
                mNavGetWebContents = getWc;
            }
            Object webContents = getWc.invoke(navigationHandle);
            if (webContents == null) return;
            new Thread(() -> repair(webContents, navigated), "sbdt-repair").start();
        } catch (Throwable t) {
            Log.i(TAG, "navigation: " + t);
        }
    }

    /**
     * A page a waiting DevTools tab wanted is navigating: attach that tab to it now. Runs on
     * the navigation's thread, so the work is handed to {@link #repair}, which does the
     * target lookups off the main thread and the load on it.
     */
    private static void completePending(String loaded) {
        if (!hasPending || loaded == null) return;
        // PENDING is main-thread only; this runs on the navigation thread.
        MAIN.post(() -> {
            PendingRepair pending = PENDING.remove(loaded);
            if (PENDING.isEmpty()) hasPending = false;
            Object frontend = pending == null ? null : pending.frontend.get();
            if (frontend == null) return;
            Log.i(TAG, "navigation: " + redactUrlForLog(loaded) + " is loaded, attaching the waiting DevTools tab");
            new Thread(() -> repair(frontend, pending.navigated), "sbdt-repair").start();
        });
    }

    /** {@code target} is a Terrace or a WebContents. */
    private static void repair(Object target, String navigated) {
        try {
            if (!isFrontend(navigated)) return;
            Uri parsed = Uri.parse(navigated);
            String ws = parsed.getQueryParameter("ws");
            if (ws == null) return;
            int idx = ws.indexOf(PAGE_PATH);
            if (idx < 0) return;
            String pageId = ws.substring(idx + PAGE_PATH.length());
            if (!DevToolsSocket.isValidTargetId(pageId)) return;
            String inspected = parsed.getQueryParameter(INSPECTED_PARAM);
            Method curApp = mCurrentApplication;
            if (curApp == null) {
                curApp = Class.forName("android.app.ActivityThread").getMethod("currentApplication");
                mCurrentApplication = curApp;
            }
            Context context = (Context) curApp.invoke(null);
            DevToolsProxy p = proxy(context, DevToolsSocket.revision());
            List<String> candidates = inspectedPages(pageId, inspected);
            if (candidates.isEmpty() && inspected != null && !inspected.isEmpty()) {
                // A restored tab can come back before the page it inspects does: the session
                // restores the DevTools tab and the inspected one in whatever order the
                // browser likes, and only one of them is loaded eagerly. Binding now would
                // point the frontend at the dead id and leave it "disconnected", so wait for
                // the page to show up. Runs on a worker thread, so sleeping is free.
                for (int attempt = 1; attempt <= REPAIR_RETRIES; attempt++) {
                    Log.i(TAG, "navigation: " + redactUrlForLog(inspected) + " not in the target list yet,"
                            + " waiting (" + attempt + "/" + REPAIR_RETRIES + ")");
                    Thread.sleep(REPAIR_RETRY_MS);
                    candidates = inspectedPages(pageId, inspected);
                    if (!candidates.isEmpty()) break;
                }
            }
            if (candidates.isEmpty()) {
                // The page is not loaded (a background tab restored without being opened, or
                // one the browser has not got to yet). Remember the tab and attach when that
                // page navigates, instead of binding a frontend to a dead target now.
                Log.i(TAG, "navigation: " + redactUrlForLog(inspected) + " is not loaded yet, waiting for it");
                MAIN.post(() -> {
                    // Bounded: one entry per inspected URL, and a tab that never comes back
                    // is dropped rather than pinning memory for the rest of the session.
                    PENDING.entrySet().removeIf(e -> e.getValue().frontend.get() == null);
                    if (PENDING.size() >= MAX_PENDING) {
                        PENDING.remove(PENDING.keySet().iterator().next());
                    }
                    PENDING.put(inspected, new PendingRepair(target, navigated));
                    hasPending = true;
                });
                return;
            }
            List<String> found = candidates;
            MAIN.post(() -> {
                String id = unclaimed(target, pageId, found, inspected);
                String url = frontendUrl(p, id, inspected == null ? "" : inspected);
                if (url.equals(navigated)) return;
                String devTools = devToolsUrl(p, id);
                Log.i(TAG, "serving the DevTools frontend for target " + id);
                if (load(target, url, devTools)) {
                    MAIN.postDelayed(() -> reapply(target, url, devTools), 2000);
                }
            });
        } catch (Throwable t) {
            Log.i(TAG, "navigation: repair failed: " + t);
        }
    }

    /**
     * A repair races the navigation it replaces: when the one already under way wins the
     * commit, the tab keeps the frontend but shows the URL that was loaded instead of the
     * devtools:// one. Re-issue the load once in that case - the re-issue's own navigation
     * repairs to the same URL, so it is a no-op and nothing can loop.
     */
    private static void reapply(Object target, String url, String devTools) {
        try {
            Object visible = invoke(webContents(target), "getVisibleUrl");
            String shown = visible == null ? null : (String) invoke(visible, "getSpec");
            if (devTools.equals(shown) || !url.equals(shown)) return;
            Log.i(TAG, "navigation: the devtools:// URL did not stick, re-issuing");
            load(target, url, devTools);
        } catch (Throwable t) {
            Log.i(TAG, "navigation: re-apply failed: " + t);
        }
    }

    /**
     * The pages this frontend may inspect, best first: the one the frontend URL names, or -
     * after a browser restart gave every tab a new target id - every page now showing the
     * URL that URL recorded. Empty when none is left.
     *
     * Candidates are probed before being trusted: Samsung's session restore can leave a
     * tab LISTED in the target list that was never loaded (reproduced 2026-11-08: a restore
     * duplicated the inspected tab; the DevTools tab bound to a listed duplicate that did
     * not answer, showing empty Elements behind a stale "DevTools was disconnected" banner;
     * plain reload re-bound to the same dead id, so it did not fix itself). A target that
     * does not answer is skipped, and among the live ones the VISIBLE page - the one the
     * user is looking at - is preferred. Runs on a worker thread; the probes are CDP calls
     * (a second session next to the frontend's is fine, see {@link DevToolsSocket#evaluate}).
     */
    private static List<String> inspectedPages(String pageId, String inspected)
            throws java.io.IOException {
        List<JSONObject> pages = pages();
        boolean namedLive = isLiveTarget(pageId);
        if (!namedLive && hasMatchingUrl(pages, pageId, inspected)) {
            Log.i(TAG, "page " + pageId + " is listed but does not answer, looking for a live copy");
        }
        if (namedLive) {
            List<String> ids = new ArrayList<>();
            // A restore can duplicate the inspected tab: the frontend's named target may be
            // a hidden copy while the visible one is what the user expects DevTools to show.
            String visible = inspected == null || inspected.isEmpty() ? null
                    : visibleDuplicate(pages, pageId, inspected);
            if (visible != null) ids.add(visible);
            ids.add(pageId);
            return ids;
        }
        List<String> ids = new ArrayList<>();
        if (inspected == null || inspected.isEmpty()) return ids;
        String visible = null;
        for (JSONObject t : pages) {
            if (!inspected.equals(t.optString("url"))) continue;
            String id = t.optString("id");
            String vis = visibility(id);
            if (vis == null) continue;
            ids.add(id);
            if (visible == null && "visible".equals(vis)) {
                visible = id;
            }
        }
        // The visible copy first, then the rest in target-list order.
        if (visible != null) {
            ids.remove(visible);
            ids.add(0, visible);
        }
        return ids;
    }

    /** Any target at all showing {@code inspected} or named {@code pageId} (listing only). */
    private static boolean hasMatchingUrl(List<JSONObject> pages, String pageId, String inspected) {
        for (JSONObject t : pages) {
            if (pageId.equals(t.optString("id"))) return true;
        }
        return inspected != null && !inspected.isEmpty()
                && urlCount(pages, inspected) > 0;
    }

    /** A live target other than {@code pageId} showing {@code inspected}, visible to the user. */
    private static String visibleDuplicate(List<JSONObject> pages, String pageId, String inspected) {
        for (JSONObject t : pages) {
            String id = t.optString("id");
            if (pageId.equals(id) || !inspected.equals(t.optString("url"))) continue;
            if ("visible".equals(visibility(id))) {
                Log.i(TAG, "page " + id + " is the visible copy of " + redactUrlForLog(inspected) + ", preferring it");
                return id;
            }
        }
        return null;
    }

    /** True when the target is in the list and answers Runtime.evaluate (not a dead copy). */
    private static boolean isLiveTarget(String id) {
        return id != null && !id.isEmpty() && DevToolsSocket.evaluate(id, "1") != null;
    }

    /** {@code document.visibilityState} of a page target, or null when it cannot be read. */
    private static String visibility(String id) {
        String state = DevToolsSocket.evaluate(id, "document.visibilityState");
        return state == null || state.isEmpty() || "null".equals(state) ? null : state;
    }

    private static int urlCount(List<JSONObject> pages, String url) {
        int n = 0;
        for (JSONObject t : pages) {
            if (url.equals(t.optString("url"))) n++;
        }
        return n;
    }

    /**
     * The first candidate no other tab's frontend is attached to, else {@code pageId}.
     *
     * Two DevTools tabs restored for the same URL would otherwise both reattach to the one
     * page showing it, and Performance then hangs in "Loading trace..." on both. The tab
     * that repairs second keeps its stale target instead and shows "DevTools was
     * disconnected", as Chrome does for a frontend whose page is gone. Main thread.
     */
    private static String unclaimed(Object target, String pageId, List<String> candidates,
            String inspected) {
        Object self = null;
        try {
            self = webContents(target);
        } catch (Throwable ignored) {
        }
        for (String id : candidates) {
            if (claimedByOther(id, self)) {
                Log.i(TAG, "page " + id + " already has a DevTools frontend, not attaching");
                continue;
            }
            if (!id.equals(pageId)) {
                Log.i(TAG, "page " + pageId + " is gone, reconnecting to " + id + " (" + redactUrlForLog(inspected) + ")");
            }
            return id;
        }
        return pageId;
    }

    private static boolean claimedByOther(String id, Object self) {
        Claim claim = CLAIMS.get(id);
        Object owner = claim == null ? null : claim.webContents.get();
        if (owner == null || owner == self) return false;
        if (SystemClock.uptimeMillis() - claim.at < CLAIM_GRACE_MS) return true;
        try {
            if (Boolean.TRUE.equals(invoke(owner, "isDestroyed"))) return false;
        } catch (Throwable ignored) {
        }
        try {
            Object visible = invoke(owner, "getVisibleUrl");
            String shown = visible == null ? null : (String) invoke(visible, "getSpec");
            return shown != null && shown.contains(PAGE_PATH + id);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Navigates a tab to {@code url} while the browser displays {@code shownUrl}.
     * {@code target} is a Terrace or a WebContents. Main thread; the page {@code shownUrl}
     * names is recorded as this tab's (see {@link #unclaimed}).
     *
     * Terrace.loadUrl drops LoadUrlParams' virtual URL, so the navigation is issued on
     * Chromium's own NavigationController: LOAD_TYPE_PDF_ANDROID is the load type that keeps
     * the two apart, and mVirtualUrlForSpecialCases has no setter left in the shipped build.
     */
    static boolean load(Object target, String url, String shownUrl) {
        try {
            Object webContents = webContents(target);
            Object controller = invoke(webContents, "getNavigationController");
            if (controller == null) return false;
            Class<?> type = cLoadUrlParams;
            Constructor<?> ctor = ctorLoadUrlParams;
            Method setLoadType = mSetLoadType;
            Field shown = fVirtualUrl;
            if (type == null || ctor == null || setLoadType == null || shown == null) {
                type = Class.forName("org.chromium.content_public.browser.LoadUrlParams");
                ctor = type.getConstructor(String.class);
                setLoadType = type.getMethod("setLoadType", int.class);
                shown = type.getDeclaredField("mVirtualUrlForSpecialCases");
                shown.setAccessible(true);
                cLoadUrlParams = type;
                ctorLoadUrlParams = ctor;
                mSetLoadType = setLoadType;
                fVirtualUrl = shown;
            }
            Object params = ctor.newInstance(url);
            setLoadType.invoke(params, LOAD_TYPE_WITH_VIRTUAL_URL);
            shown.set(params, shownUrl);
            Method loadMethod = mLoadUrl;
            if (loadMethod == null || !loadMethod.getDeclaringClass().isInstance(controller)) {
                for (Method m : controller.getClass().getMethods()) {
                    if ("loadUrl".equals(m.getName()) && m.getParameterTypes().length == 1
                            && m.getParameterTypes()[0].isInstance(params)) {
                        loadMethod = m;
                        mLoadUrl = m;
                        break;
                    }
                }
            }
            if (loadMethod != null) {
                loadMethod.invoke(controller, params);
                int page = shownUrl.lastIndexOf(PAGE_PATH);
                if (page >= 0) {
                    CLAIMS.put(shownUrl.substring(page + PAGE_PATH.length()), new Claim(webContents));
                }
                return true;
            }
            Log.i(TAG, "load: NavigationController.loadUrl not found");
        } catch (Throwable t) {
            Log.i(TAG, "load failed: " + t);
        }
        return false;
    }

    /**
     * One DevTools per page, as in Chrome: a second frontend on the same target breaks
     * Performance recordings (the new one hangs in "Loading trace..."), so an open DevTools
     * tab for this page is brought to the front instead.
     */
    private static boolean showExisting(Activity activity, String targetId) {
        try {
            Object manager = invoke(activity, "getTabManager");
            if (manager == null) return false;
            Method getTabs = mGetTabList;
            if (getTabs == null || !getTabs.getDeclaringClass().isInstance(manager)) {
                getTabs = manager.getClass().getMethod("getTabList", boolean.class);
                mGetTabList = getTabs;
            }
            Object tabs = getTabs.invoke(manager, false);
            if (!(tabs instanceof List)) return false;
            for (Object tab : (List<?>) tabs) {
                Object tabUrl = tab == null ? null : invoke(tab, "getUrl");
                if (tabUrl == null || !tabUrl.toString().contains(PAGE_PATH + targetId)) continue;
                select(manager, tab);
                Log.i(TAG, "open: reusing the page's DevTools tab");
                return true;
            }
        } catch (Throwable t) {
            Log.i(TAG, "showExisting failed: " + t);
        }
        return false;
    }

    private static void select(Object manager, Object tab) throws Exception {
        Method m = mSetCurrentTab;
        if (m == null || !m.getDeclaringClass().isInstance(manager)
                || !m.getParameterTypes()[0].isInstance(tab)) {
            for (Method candidate : manager.getClass().getMethods()) {
                if ("setCurrentTab".equals(candidate.getName())
                        && candidate.getParameterTypes().length == 1
                        && candidate.getParameterTypes()[0].isInstance(tab)) {
                    m = candidate;
                    mSetCurrentTab = candidate;
                    break;
                }
            }
        }
        if (m != null) m.invoke(manager, tab);
    }

    /**
     * TabManager.createNewTab(FROM_LINK) + setCurrentTab, as Samsung's own flow, then the
     * frontend is loaded into the new tab's Terrace.
     */
    private static boolean openInNewTab(Activity activity, String url, String shownUrl) {
        try {
            Object manager = invoke(activity, "getTabManager");
            if (manager == null) return false;
            Object fromLink = eTabLaunchFromLink;
            Method createNewTab = mCreateNewTab;
            if (fromLink == null || createNewTab == null
                    || !createNewTab.getDeclaringClass().isInstance(manager)) {
                Class<?> launchType = Class.forName(
                        "com.sec.android.app.sbrowser.common.model.sbrowser_tab.TabLaunchType");
                for (Object constant : launchType.getEnumConstants()) {
                    if ("FROM_LINK".equals(constant.toString())) fromLink = constant;
                }
                if (fromLink == null) return false;
                createNewTab = manager.getClass().getMethod("createNewTab", launchType, boolean.class);
                eTabLaunchFromLink = fromLink;
                mCreateNewTab = createNewTab;
            }
            Object tab = createNewTab.invoke(manager, fromLink, false);
            if (tab == null) return false;
            select(manager, tab);
            return load(invoke(tab, "getTerrace"), url, shownUrl);
        } catch (Throwable t) {
            Log.i(TAG, "openInNewTab failed: " + t);
            return false;
        }
    }

    /** {@code target} is a Terrace or a WebContents; this is its WebContents. */
    private static Object webContents(Object target) throws Exception {
        if (target == null) return null;
        String key = target.getClass().getName() + "#getNavigationController";
        if (INVOKE_CACHE.containsKey(key)) return target;
        try {
            Method m = target.getClass().getMethod("getNavigationController");
            m.setAccessible(true);
            INVOKE_CACHE.putIfAbsent(key, m);
            return target;
        } catch (NoSuchMethodException notWebContents) {
            return invoke(target, "getWebContents");
        }
    }

    /** Calls a no-argument method, looking past the (hidden) declaring class. */
    private static Object invoke(Object target, String name) throws Exception {
        if (target == null) return null;
        String key = target.getClass().getName() + "#" + name;
        Method m = INVOKE_CACHE.get(key);
        if (m == null) {
            m = target.getClass().getMethod(name);
            m.setAccessible(true);
            INVOKE_CACHE.putIfAbsent(key, m);
        }
        return m.invoke(target);
    }

    private static void toast(Activity activity, String text) {
        MAIN.post(() -> Toast.makeText(activity, text, Toast.LENGTH_LONG).show());
    }
}
