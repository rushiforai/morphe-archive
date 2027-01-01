package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.net.Uri;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Installs and removes extensions straight from the Chrome Web Store site, the way Chrome
 * does: the store's own button installs, and flips to "Remove from Chrome" for an
 * extension this browser already has.
 *
 * Both pieces ride hooks that already exist for the extensions page (no new smali
 * injections):
 *
 * <ul>
 * <li><b>Button takeover:</b> when a store page finishes loading,
 * {@link SbxExtensionsPage#onPageFinished} injects script via
 * {@code Terrace.evaluateJavaScript} - main-world JS found by reflection, the same call
 * the DevTools menu uses to tag a tab. The store is a Wiz/jsaction app whose click
 * dispatcher beats any injected listener, so the store's install button - worded by the
 * store's own localized bundle ("Add to Chrome" on desktop Chrome, "Add to Desktop"
 * elsewhere, "Thêm vào màn hình" on a Vietnamese page) - is swapped for a pixel-identical
 * clone without the jsaction attributes; a capture-phase click listener routes clicks on
 * such clones to the synthetic URL below, labelled with the page's own remove wording when
 * the page's extension id is in the installed set Java passed in. The button is found by
 * its container markup, never by English text, and Java learns the page locale's wording
 * from the store's own script bundle ({@link #learnStoreLabels}). A MutationObserver
 * re-swaps and
 * re-labels across the site's SPA re-renders; the id is re-read from the path at click
 * time.</li>
 * <li><b>Install / remove:</b> the synthetic URL
 * {@code https://chromewebstore.google.com/sbx-install?id=<id>&a=add|rm&n=<page title>}
 * is consumed by both navigation funnels ({@link SbxExtensionsPage#handleLoadUrl} for
 * typed/intent URLs, {@link SbxExtensionsPage#shouldIgnoreNavigation} for the
 * renderer-initiated click), which show a native confirm dialog; confirming runs
 * {@link SbxInstaller#installFromWebStore} or
 * {@link SbxManager#uninstall} - the paths the extensions page has used all along. Both
 * install and remove stay on the store page and surface progress and completion via
 * toast notifications.</li>
 * </ul>
 *
 * Everything the page controls ({@code n} title, the {@code a} action hint) is validated
 * in Java: the id must match the CRX id pattern, {@link SbxInstaller#download} re-checks
 * the downloaded CRX3's real key against it, and the remove path re-checks real install
 * state instead of trusting the {@code a} hint.
 */
final class SbxWebStore {
    private static final String HOST = "chromewebstore.google.com";
    private static final String INSTALL_PREFIX = "https://" + HOST + "/sbx-install";
    /** Title suffix CWS pages carry; stripped before the name is shown. */
    private static final String TITLE_SUFFIX = " - Chrome Web Store";
    private static final java.util.regex.Pattern EXT_ID_PATTERN =
            java.util.regex.Pattern.compile("[a-p]{32}");
    private static final java.util.regex.Pattern MULTI_SPACE_PATTERN =
            java.util.regex.Pattern.compile("\\s+");
    private static final android.os.Handler MAIN_HANDLER =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private static final String SESSION_NONCE = generateSessionNonce();
    /** Last install URL consumed, and when: the double-delivery guard. */
    private static String lastConsumeUrl;
    private static long lastConsumeAt;
    private static boolean stagingInFlight;
    private static volatile Boolean cachedNativeRouting;

    private static String generateSessionNonce() {
        byte[] b = new byte[16];
        new java.security.SecureRandom().nextBytes(b);
        StringBuilder sb = new StringBuilder(32);
        for (byte x : b) {
            sb.append(Character.forDigit((x >> 4) & 0xF, 16));
            sb.append(Character.forDigit(x & 0xF, 16));
        }
        return sb.toString();
    }
    /**
     * The ids the native runtime currently has, with when it was read. Read on a
     * background thread (the native probe marshals to the UI thread and would deadlock
     * from a load callback) and pushed into armed store pages; refreshed after every
     * install and remove so the store button's label stays true.
     */
    private static final Set<String> INSTALLED = new HashSet<>();
    private static volatile long installedAt;

    private SbxWebStore() { }

    /**
     * Whether the store page's install-button click routing (the clone-swap + capture-phase
     * listener that produces the synthetic {@code sbx-install} URL) is enabled. Default
     * {@code shim}: the routing is armed as shipped. {@code native} skips ONLY the routing
     * — the desktop UA switch, label learning, banner/popup hiding and the installed-set
     * push all stay — so the store's own button drives the browser's native
     * webstorePrivate flow (see the "Native Web Store install" patch).
     *
     * Stored as a one-line file under the sbx store dir (same pattern as page.json):
     * {@code sbxStoreInstallRouting=native} enables native routing, anything else (or no
     * file) keeps the shim.
     */
    static void invalidateNativeRoutingCache() {
        cachedNativeRouting = null;
    }

    static boolean nativeInstallRouting(android.content.Context context) {
        Boolean cached = cachedNativeRouting;
        if (cached != null) return cached;
        boolean res = false;
        try {
            java.io.File f = new java.io.File(SbxStore.dir(context), "webstore.json");
            if (f.isFile()) {
                byte[] raw = java.nio.file.Files.readAllBytes(f.toPath());
                res = new org.json.JSONObject(new String(raw, java.nio.charset.StandardCharsets.UTF_8))
                        .optString("installRouting", "shim").equals("native");
            }
        } catch (Throwable ignored) {
        }
        cachedNativeRouting = res;
        return res;
    }

    /** True for this browser's own synthetic install URLs, and nothing else. */
    static boolean isInstallUrl(String url) {
        if (url == null) return false;
        if (!url.startsWith(INSTALL_PREFIX)) return false;
        String rest = url.substring(INSTALL_PREFIX.length());
        return rest.isEmpty() || rest.charAt(0) == '/' || rest.charAt(0) == '?'
                || rest.charAt(0) == '#';
    }

    /** True for any page on the Chrome Web Store site (host match only). */
    static boolean isStoreUrl(String url) {
        if (url == null) return false;
        String prefix = "https://" + HOST;
        if (!url.regionMatches(true, 0, prefix, 0, prefix.length())) return false;
        if (url.length() == prefix.length()) return true;
        char c = url.charAt(prefix.length());
        return c == '/' || c == '?' || c == '#';
    }

    /**
     * Terraces this class switched to the desktop user agent (weak: tabs come and go).
     * Only Terraces on this map are ever switched back, so a tab the user set to desktop
     * themselves in the Tools menu keeps it.
     */
    private static final java.util.Map<Object, Boolean> DESKTOP_UA =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static volatile boolean anyDesktopUa;
    private static volatile Method mAppStatusGetAppContext;
    private static volatile Method mTerraceEvalJs;
    private static volatile Method mTerraceGetUrl;
    private static volatile Class<?> mTerraceEvalCallbackClass;
    private static final java.util.regex.Pattern HOST_SCHEME_PATTERN =
            java.util.regex.Pattern.compile("^[^:]+://([^/]*)");

    /**
     * Switches the current tab's user agent to desktop while it shows a Chrome Web Store
     * page, and back to mobile for the first navigation elsewhere.
     *
     * The store refuses a mobile user agent outright ("The Chrome Web Store is only
     * available on desktop"), and its desktop layout is the page the install button was
     * written against, so this is the one place the browser presents itself as a desktop.
     *
     * This must drive the TAB's UserAgentOverrideManager, not the Terrace: every load
     * goes through {@code SBrowserTabBase.createLoadUrlParams}, which sets
     * {@code loadUrlParams.setOverrideUserAgent(mUserAgentOverrideManager
     * .getOverrideUserAgentOption())} - so a Terrace-level flag is silently replaced by
     * UA_OVERRIDE_INHERIT (verified in logcat) and the request goes out mobile. Setting
     * the tab's option to 2 (UA_OVERRIDE_TRUE) makes every subsequent load on that tab
     * carry the desktop UA, and 1 (UA_OVERRIDE_FALSE) restores mobile.
     *
     * No reload here: {@code createLoadUrlParams()} has already baked the old option
     * into the navigation in flight, but the NEXT load on this tab (a reload the user
     * triggers, a store link, back/forward) picks up the new option. Reloading from a
     * navigation callback is fatal anyway - it SIGTRAPs inside libterrace.so
     * ({@code NavigationControllerImpl.reload} while a navigation is in flight).
     */
    static void applyUserAgent(Object terrace, String url) {
        if (terrace == null) return;
        try {
            boolean store = isStoreUrl(url);
            if (!store && !anyDesktopUa) return;
            boolean switched = DESKTOP_UA.containsKey(terrace);
            if (store == switched) return;
            if (store) {
                DESKTOP_UA.put(terrace, Boolean.TRUE);
                anyDesktopUa = true;
                SbxManager.log("webstore: desktop UA on");
            } else {
                DESKTOP_UA.remove(terrace);
                clearStoreTerraceIfMatches(terrace);
                SbxManager.log("webstore: desktop UA off");
            }
            if (!setTabDesktopUserAgent(store)) {
                SbxManager.log("webstore: no tab user agent manager");
            }
            if (store) reissueAsDesktop(terrace, url);
        } catch (Throwable t) {
            SbxManager.log("webstore: user agent failed: " + t);
        }
    }

    /**
     * Re-issues the navigation in flight with the desktop UA.
     *
     * The tab builds its LoadUrlParams - and bakes the tab's UA option into them - before
     * {@link SbxExtensionsPage#handleLoadUrl} runs, so the very first store navigation of a
     * fresh tab still goes out mobile and the store answers "only available on desktop".
     * {@code Terrace.loadUrl(TerraceLoadUrlParams)} passes the params' own
     * {@code userAgentOverrideOption} straight to native, so loading the same URL again
     * with option 2 makes the real request desktop. This is a fresh load, not a reload, so
     * it does not hit the {@code NavigationControllerImpl.reload} SIGTRAP; and because the
     * tab's option is already 2, the re-issued load also reaches this method as
     * "already switched" and stops there.
     */
    private static void reissueAsDesktop(Object terrace, String url) {
        try {
            if (url == null || !url.startsWith("https://" + HOST + "/")) return;
            Class<?> paramsClass = Class.forName("com.sec.android.app.sbrowser.tab.LoadUrlParams");
            final Object params = paramsClass.getConstructor(String.class, int.class)
                    .newInstance(url, 0);
            paramsClass.getMethod("setOverrideUserAgent", int.class).invoke(params, 2);
            // Terrace.loadUrl takes the base class (com.sec.terrace.browser
            // .TerraceLoadUrlParams), not this subclass, so the method is looked up on the
            // superclass chain with that exact parameter type.
            Class<?> baseClass = Class.forName("com.sec.terrace.browser.TerraceLoadUrlParams");
            final Method load = findLoadUrl(terrace.getClass(), baseClass);
            if (load == null) {
                SbxManager.log("webstore: no Terrace.loadUrl(TerraceLoadUrlParams)");
                return;
            }
            // Posted: the load being replaced is still in flight on this thread.
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                try {
                    load.invoke(terrace, params);
                    SbxManager.log("webstore: re-issued as desktop " + url);
                } catch (Throwable t) {
                    SbxManager.log("webstore: re-issue failed: " + t);
                }
            });
        } catch (Throwable t) {
            SbxManager.log("webstore: re-issue setup failed: " + t);
        }
    }

    private static Method findLoadUrl(Class<?> from, Class<?> paramsType) {
        for (Class<?> c = from; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredMethod("loadUrl", paramsType);
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    /**
     * Sets the current tab's UA option through its UserAgentOverrideManager (a protected
     * field of SBrowserTabBase, so reached by reflection). Returns false when the tab or
     * the manager is not reachable.
     */
    private static boolean setTabDesktopUserAgent(boolean desktop) {
        try {
            Activity browser = SbxExtensionsPage.currentBrowser();
            if (browser == null) return false;
            Object tab = browser.getClass().getMethod("getCurrentTab").invoke(browser);
            if (tab == null) return false;
            Object manager = null;
            for (Class<?> c = tab.getClass(); c != null && c != Object.class;
                    c = c.getSuperclass()) {
                try {
                    java.lang.reflect.Field f = c.getDeclaredField("mUserAgentOverrideManager");
                    f.setAccessible(true);
                    manager = f.get(tab);
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (manager == null) return false;
            // UserAgentOverrideManager.setUseDesktopUserAgent(desktop, reloadNow). The
            // reload flag is false: this runs from a navigation hook, and reloading from
            // inside a load callback would cancel the very navigation being set up.
            manager.getClass().getMethod("setUseDesktopUserAgent", boolean.class, boolean.class)
                    .invoke(manager, desktop, false);
            // Read back so a silent no-op (wrong slot, wrong tab) is visible in logcat.
            Object opt = manager.getClass().getMethod("getOverrideUserAgentOption")
                    .invoke(manager);
            SbxManager.log("webstore: tab UA option now " + opt
                    + " (want " + (desktop ? 2 : 1) + ")");
            return true;
        } catch (Throwable t) {
            SbxManager.log("webstore: tab UA failed: " + t);
            return false;
        }
    }

    /**
     * Renderer-initiated navigations (a link on another site) bypass the loadUrl hook.
     * Switches the tab's UA for the NEXT load; it deliberately does not reload - doing
     * so from this callback SIGTRAPs inside libterrace.so (verified on device), and the
     * document committing right now already used the previous UA regardless.
     */
    static void onNavigationStarted(Object terrace, String url) {
        if (terrace == null || url == null) return;
        try {
            boolean store = isStoreUrl(url);
            if (!store) {
                clearStoreTerraceIfMatches(terrace);
            }
            if (!store && !anyDesktopUa) return;
            boolean switched = DESKTOP_UA.containsKey(terrace);
            if (store == switched) return;
            if (store) {
                DESKTOP_UA.put(terrace, Boolean.TRUE);
                anyDesktopUa = true;
                SbxManager.log("webstore: desktop UA on (navigation)");
            } else {
                DESKTOP_UA.remove(terrace);
                SbxManager.log("webstore: desktop UA off (navigation)");
            }
            setTabDesktopUserAgent(store);
        } catch (Throwable t) {
            SbxManager.log("webstore: ua navigation failed: " + t);
        }
    }

    /**
     * Consumes an install/remove URL: validates it and shows the confirm dialog. Called
     * from both navigation funnels, which then return true so the dead URL is never
     * loaded. The renderer-initiated click arrives twice within milliseconds (cancelled
     * by shouldIgnoreNavigation and re-issued through the client, as with the extensions
     * page), so the same URL is only consumed once within a second.
     */
    static void consume(String url) {
        try {
            long now = android.os.SystemClock.uptimeMillis();
            synchronized (SbxWebStore.class) {
                if (url.equals(lastConsumeUrl) && now - lastConsumeAt < 400) return;
                lastConsumeUrl = url;
                lastConsumeAt = now;
            }
            Uri u = Uri.parse(url);
            String token = u.getQueryParameter("t");
            if (token == null || !java.security.MessageDigest.isEqual(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    SESSION_NONCE.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
                SbxManager.log("webstore: rejected /sbx-install without valid session token");
                return;
            }
            String id = u.getQueryParameter("id");
            if (id == null || !EXT_ID_PATTERN.matcher(id).matches()) {
                toastInBrowser("That link does not name a Chrome Web Store extension");
                return;
            }
            // A second tap (or a late duplicate) while the first dialog is still being
            // prepared would stack a second dialog on top.
            synchronized (SbxWebStore.class) {
                if (stagingInFlight || (id.equals(pendingId) && now - pendingAt < 15000)) return;
                stagingInFlight = true;
                pendingId = id;
                pendingAt = now;
            }
            Activity browser = SbxExtensionsPage.currentBrowser();
            if (browser == null) {
                synchronized (SbxWebStore.class) {
                    stagingInFlight = false;
                }
                SbxManager.log("webstore: no browser window for " + id);
                return;
            }
            // The a= hint only picks the wording; real native state decides the action.
            boolean remove = "rm".equals(u.getQueryParameter("a"))
                    && SbxManager.helperReady() && SbxManager.runtimeReady()
                    && SbxManager.isInstalled(id);
            boolean installed = !remove && SbxManager.helperReady()
                    && SbxManager.runtimeReady() && SbxManager.isInstalled(id);
            String action = remove ? "remove" : installed ? "update" : "add";
            if (remove) {
                final Activity b = browser;
                new Thread(() -> {
                    try {
                        String own = storedName(appContext(b), id);
                        String dialogName = own != null ? cleanName(own, id) : ("extension " + id.substring(0, 5));
                        b.runOnUiThread(() -> confirm(b, id, dialogName, action, null));
                    } finally {
                        synchronized (SbxWebStore.class) {
                            stagingInFlight = false;
                        }
                    }
                }, "sbx-webstore-name").start();
                return;
            }
            // Like Chrome's own prompt, list the permissions the extension would grant.
            // The CRX is fetched now and staged, so confirming does not download it twice
            // and the listed permissions are the installed ones.
            final Activity b = browser;
            new Thread(() -> {
                try {
                    List<String> perms = null;
                    try {
                        perms = permissionLines(stage(appContext(b), id));
                    } catch (Throwable t) {
                        SbxManager.log("webstore: permission preview failed: " + t);
                    }
                    final List<String> lines = perms;
                    String own = storedName(appContext(b), id);
                    final String dialogName = own != null ? cleanName(own, id) : ("extension " + id.substring(0, 5));
                    b.runOnUiThread(() -> confirm(b, id, dialogName, action, lines));
                } finally {
                    synchronized (SbxWebStore.class) {
                        stagingInFlight = false;
                    }
                }
            }, "sbx-webstore-perms").start();
        } catch (Throwable t) {
            SbxManager.log("webstore: consume failed: " + t);
        }
    }

    private static Context appContext(Activity a) {
        return a.getApplicationContext();
    }

    /** The id a dialog is currently being prepared for, and since when (double-tap guard). */
    private static String pendingId;
    private static long pendingAt;

    /** The store CRX staged while the consent dialog is up, with its parsed manifest. */
    private static String stagedId;
    private static File stagedCrx;
    private static JSONObject stagedManifest;
    private static long stagedAt;

    /**
     * Downloads the store's current CRX for {@code id} and parses its manifest, reusing a
     * staged copy from a recent dialog. The staged file is consumed by
     * {@link #startInstall} via {@link SbxInstaller#installStaged}, so the permissions
     * shown in the dialog are exactly the ones the installed archive carries.
     */
    private static synchronized JSONObject stage(Context app, String id) throws Exception {
        if (id.equals(stagedId) && stagedManifest != null && stagedCrx != null
                && stagedCrx.isFile() && System.currentTimeMillis() - stagedAt < 300000) {
            return stagedManifest;
        }
        clearStaged();
        File tmp = new File(SbxStore.crxDir(app), id + ".stage");
        //noinspection ResultOfMethodCallIgnored
        SbxStore.crxDir(app).mkdirs();
        try {
            JSONObject manifest = SbxInstaller.downloadManifest(app, id, tmp);
            stagedId = id;
            stagedCrx = tmp;
            stagedManifest = manifest;
            stagedAt = System.currentTimeMillis();
            return manifest;
        } catch (Throwable t) {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
            throw t;
        }
    }

    /** The staged CRX for {@code id}, removing it from the slot; null when there is none. */
    private static synchronized File takeStaged(String id) {
        if (id.equals(stagedId) && stagedCrx != null && stagedCrx.isFile()) {
            File f = stagedCrx;
            stagedId = null;
            stagedCrx = null;
            stagedManifest = null;
            return f;
        }
        return null;
    }

    private static synchronized void clearStaged() {
        stagedId = null;
        stagedManifest = null;
        if (stagedCrx != null) {
            //noinspection ResultOfMethodCallIgnored
            stagedCrx.delete();
            stagedCrx = null;
        }
    }

    /**
     * The consent lines for a manifest, worded like the extensions page's details view:
     * a host warning first, then each API permission in friendly form. Unrecognized API
     * names are shown as-is, never dropped.
     */
    private static List<String> permissionLines(JSONObject manifest) {
        Set<String> apis = new LinkedHashSet<>();
        Set<String> hosts = new LinkedHashSet<>();
        if (manifest != null) {
            splitPermissions(manifest.optJSONArray("permissions"), apis, hosts);
            splitPermissions(manifest.optJSONArray("host_permissions"), apis, hosts);
            JSONArray scripts = manifest.optJSONArray("content_scripts");
            if (scripts != null) {
                for (int i = 0; i < scripts.length(); i++) {
                    JSONObject s = scripts.optJSONObject(i);
                    if (s != null) splitPermissions(s.optJSONArray("matches"), null, hosts);
                }
            }
        }
        List<String> lines = new ArrayList<>();
        String hostLine = hosts.isEmpty() ? null : hostWarning(hosts);
        if (hostLine != null) lines.add(hostLine);
        for (String api : apis) {
            // Chrome shows no install warning for these at all: storage needs no consent,
            // and scripting / declarativeNetRequest / webRequest only exercise the host
            // access the host line above already covers (uBO Lite's dialog in Chrome is
            // just that one host line). The unrecognized-API fallback below keeps any
            // other name visible instead of dropping it.
            if (NO_WARNING_PERMISSIONS.contains(api)) continue;
            String friendly = FRIENDLY_PERMISSIONS.get(api);
            String line = friendly != null ? friendly : api;
            // Chrome coalesces identical warnings; e.g. proxy and pageCapture share one.
            if (!lines.contains(line)) lines.add(line);
        }
        if (lines.isEmpty()) lines.add("No special permissions");
        return lines;
    }

    /** Splits a manifest permission list into API names and host match patterns. */
    private static void splitPermissions(JSONArray list, Set<String> apis, Set<String> hosts) {
        if (list == null) return;
        for (int i = 0; i < list.length(); i++) {
            Object p = list.opt(i);
            if (!(p instanceof String)) continue;
            String s = (String) p;
            if (s.equals("<all_urls>") || s.contains("://")) {
                if (hosts != null) hosts.add(s);
            } else if (apis != null) {
                apis.add(s);
            }
        }
    }

    /** The host warning line for a set of match patterns, as on the extensions page. */
    private static String hostWarning(Set<String> hosts) {
        boolean all = false;
        Set<String> sites = new LinkedHashSet<>();
        for (String h : hosts) {
            java.util.regex.Matcher m = HOST_SCHEME_PATTERN.matcher(h);
            String host = m.find() ? m.group(1) : h;
            if (h.equals("<all_urls>") || host.equals("*")) all = true;
            else if (!host.isEmpty()) sites.add(host);
        }
        if (all) return "Read and change all your data on all websites";
        if (sites.isEmpty()) return null;
        if (sites.size() <= 3) {
            StringBuilder sb = new StringBuilder("Read and change your data on ");
            String[] s = sites.toArray(new String[0]);
            for (int i = 0; i < s.length; i++) {
                if (i > 0) sb.append(i == s.length - 1 ? " and " : ", ");
                sb.append(s[i]);
            }
            return sb.toString();
        }
        return "Read and change your data on " + sites.size() + " websites";
    }

    /**
     * API permissions Chrome shows no install warning for: they need no consent
     * (storage), are covered by the host-access line (scripting, webRequest,
     * declarativeNetRequest), or have no Chromium install message (alarms,
     * contextMenus, idle). Kept out of the dialog so it reads like Chrome's own.
     */
    private static final Set<String> NO_WARNING_PERMISSIONS = new java.util.HashSet<>(
            java.util.Arrays.asList("storage", "unlimitedStorage", "scripting", "activeTab",
                    "userScripts", "webRequest", "webRequestAuthProvider",
                    "declarativeNetRequest", "declarativeNetRequestWithHostAccess",
                    "declarativeNetRequestFeedback", "alarms", "contextMenus", "idle",
                    "offscreen"));

    /**
     * Friendly wording for the API permissions a dialog is likely to meet, the same
     * lines the extensions page's details view shows (Chromium's own messages).
     */
    private static final java.util.Map<String, String> FRIENDLY_PERMISSIONS;
    static {
        java.util.Map<String, String> m = new java.util.HashMap<>();
        m.put("tabs", "Read your browsing history");
        m.put("webNavigation", "Read your browsing history");
        m.put("history", "Read and change your browsing history");
        m.put("bookmarks", "Read and change your bookmarks");
        m.put("downloads", "Manage your downloads");
        m.put("downloads.open", "Open downloaded files");
        m.put("notifications", "Display notifications");
        m.put("clipboardRead", "Read data you copy and paste");
        m.put("clipboardWrite", "Modify data you copy and paste");
        m.put("geolocation", "Detect your physical location");
        m.put("management", "Manage your apps, extensions, and themes");
        m.put("privacy", "Change your privacy-related settings");
        m.put("proxy", "Read and change all your data on all websites");
        m.put("debugger", "Access the page debugger backend");
        m.put("declarativeNetRequest", "Block content on any page");
        m.put("declarativeNetRequestWithHostAccess", "Block content on pages you allow");
        m.put("topSites", "Read a list of your most frequently visited websites");
        m.put("nativeMessaging", "Communicate with cooperating native applications");
        m.put("contentSettings", "Change your settings that control websites' access to "
                + "features such as cookies, JavaScript, camera and microphone");
        m.put("pageCapture", "Read and change all your data on all websites");
        m.put("tabCapture", "Capture page content");
        m.put("desktopCapture", "Capture content of your screen");
        m.put("sessions", "Read your recently closed tabs");
        m.put("readingList", "Read and change entries in the reading list");
        m.put("cookies", "Read and change cookies on sites you allow");
        m.put("webRequestBlocking", "Block network requests on sites you allow");
        m.put("userScripts", "Run user scripts on websites");
        m.put("tts", "Read all text spoken using synthesized speech");
        m.put("ttsEngine", "Read all text spoken using synthesized speech");
        m.put("system", "Read information about your device");
        m.put("idle", "Detect when you are idle");
        m.put("power", "Keep your device awake");
        m.put("favicon", "Read the icons of the websites you visit");
        m.put("search", "Change your search settings");
        FRIENDLY_PERMISSIONS = m;
    }

    /**
     * The confirm dialog, with the permission lines the staged CRX's manifest asked for
     * (Chrome's own prompt shows the same). Chrome's wording for the host case is the
     * first line; the bullets are what this extension can do once installed.
     */
    private static void confirm(Activity browser, String id, String name, String action,
                                List<String> permissions) {
        try {
            // The dialog is up: a further tap on the store button is a new decision.
            synchronized (SbxWebStore.class) {
                pendingId = null;
            }
            String title;
            String message;
            String positive;
            if ("remove".equals(action)) {
                title = "Remove extension";
                message = "Remove " + name + " from Samsung Browser?";
                positive = "Remove";
            } else if ("update".equals(action)) {
                title = "Update extension";
                message = "Update " + name
                        + " to the latest version from the Chrome Web Store?";
                positive = "Update";
            } else {
                title = "Add to Samsung Browser";
                message = "Install " + name + " from the Chrome Web Store?";
                positive = "Install";
            }
            StringBuilder msg = new StringBuilder(message);
            if (permissions != null && !permissions.isEmpty()
                    && !"remove".equals(action)) {
                msg.append("\n\nIt can:");
                for (String p : permissions) msg.append("\n• ").append(p);
            }
            final boolean isUpdate = "update".equals(action);
            new AlertDialog.Builder(browser)
                    .setTitle(title)
                    .setMessage(msg.toString())
                    .setPositiveButton(positive,
                            (d, w) -> {
                                if ("remove".equals(action)) startRemove(browser, id, name);
                                else startInstall(browser, id, name, isUpdate);
                            })
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } catch (Throwable t) {
            // A dying activity cannot host the dialog; acting without showing it would
            // skip the consent the dialog is for.
            SbxManager.log("webstore: dialog failed: " + t);
        }
    }

    private static Toast activeToast;

    /**
     * Posts a Toast onto the main looper using the application context, cancelling any
     * in-flight extension status toast so completion ("Installed …" / "Removed …")
     * immediately replaces the starting ("Installing …" / "Removing …") toast without
     * queueing lag or depending on a live Activity.
     */
    static void showToast(Context context, String message, int duration) {
        if (context == null || message == null || message.isEmpty()) return;
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
            try {
                if (activeToast != null) activeToast.cancel();
                activeToast = Toast.makeText(app, message, duration);
                activeToast.show();
            } catch (Throwable t) {
                SbxManager.log("toast failed: " + t);
            }
        });
    }

    /** Resolves an extension's best known display name from the store registry or CRX. */
    static String resolveDisplayName(Context app, String id, String fallback) {
        try {
            JSONObject entry = SbxStore.entry(app, id);
            if (entry != null) {
                String n = entry.optString("name", "").trim();
                if (!n.isEmpty()) return n;
            }
        } catch (Throwable ignored) {
        }
        String fromCrx = storedName(app, id);
        return (fromCrx != null && !fromCrx.isEmpty()) ? fromCrx : fallback;
    }

    private static void startInstall(Activity browser, String id, String name, boolean update) {
        Context app = browser.getApplicationContext();
        // The CRX staged while the dialog was up, so the permissions shown are the ones
        // this archive carries and confirm does not re-download it. Null when the stage
        // expired or the preview failed; installFromWebStore then downloads fresh.
        final File staged = takeStaged(id);
        clearStaged();
        showToast(app, (update ? "Updating " : "Installing ") + name + "…", Toast.LENGTH_SHORT);
        SbxInstaller.start("webstore", (update ? "Updating " : "Installing ") + name, () -> {
            try {
                String result = staged != null
                        ? SbxInstaller.installStaged(app, id, staged)
                        : SbxInstaller.installFromWebStore(app, id);
                // The native enable runs in finalizeInstall's own thread, after the installer
                // has returned; hold the task open until the state is real, bounded, so the
                // completion toast and relabel land once the extension is enabled.
                for (int i = 0; i < 60; i++) {
                    if (SbxManager.isInstalled(id) && SbxManager.isEnabled(id)) break;
                    //noinspection BusyWait
                    Thread.sleep(500);
                }
                refreshInstalled();
                String finalName = resolveDisplayName(app, id, name);
                showToast(app, (update ? "Updated " : "Installed ") + finalName,
                        Toast.LENGTH_SHORT);
                return result;
            } catch (Throwable t) {
                String err = t.getMessage() != null ? t.getMessage() : t.toString();
                showToast(app, (update ? "Update failed: " : "Install failed: ") + err,
                        Toast.LENGTH_LONG);
                if (t instanceof Exception) throw (Exception) t;
                throw new RuntimeException(t);
            }
        });
    }

    private static void startRemove(Activity browser, String id, String name) {
        Context app = browser.getApplicationContext();
        showToast(app, "Removing " + name + "…", Toast.LENGTH_SHORT);
        SbxInstaller.start("webstore-rm", "Removing " + name, () -> {
            try {
                boolean removed = SbxManager.uninstall(id);
                if (!removed) throw new IllegalStateException("the browser refused the removal");
                // The same cleanup the extensions page's uninstall does, so no ghost entry
                // survives in the page's registry.
                SbxUserScripts.forget(app, id);
                SbxExtSettings.forget(app, id);
                SbxDevTools.Errors.forget(app, id);
                SbxShortcuts.invalidate();
                SbxStore.remove(app, id);
                SbxExtensionInfo.invalidate(id);
                // The native uninstall is asynchronous; give it a moment, then read the set
                // again so the store's button flips back to Add.
                for (int i = 0; i < 20 && SbxManager.isInstalled(id); i++) {
                    //noinspection BusyWait
                    Thread.sleep(250);
                }
                refreshInstalled();
                showToast(app, "Removed " + name, Toast.LENGTH_SHORT);
                return "Removed";
            } catch (Throwable t) {
                String err = t.getMessage() != null ? t.getMessage() : t.toString();
                showToast(app, "Remove failed: " + err, Toast.LENGTH_LONG);
                if (t instanceof Exception) throw (Exception) t;
                throw new RuntimeException(t);
            }
        });
    }

    /**
     * The page-title fallback for a dialog name: suffix stripped, one line, capped.
     * Only used when no CRX manifest yields a name (see {@link #storedName}); the title
     * carries a suffix the page locale decides.
     */
    private static String cleanName(String raw, String id) {
        String n = raw == null ? "" : raw.trim();
        if (n.endsWith(TITLE_SUFFIX)) n = n.substring(0, n.length() - TITLE_SUFFIX.length());
        n = MULTI_SPACE_PATTERN.matcher(n).replaceAll(" ").trim();
        if (n.length() > 60) n = n.substring(0, 60).trim();
        if (n.isEmpty()) n = "extension " + id.substring(0, Math.min(5, id.length()));
        return n;
    }

    /**
     * The extension's own name, from a CRX already on disk - the staged store download
     * (this dialog's own, or the copy kept at install time) - rather than the store page
     * title, which carries a localized suffix the page locale decides ("uBlock Origin
     * Lite - Cửa hàng Chrome trực tuyến" on a Vietnamese page). Null when no CRX parses;
     * the caller then falls back to the title.
     */
    private static String storedName(Context app, String id) {
        File[] candidates = {new File(SbxStore.crxDir(app), id + ".stage"),
                SbxStore.crxFile(app, id)};
        for (File f : candidates) {
            if (!f.isFile()) continue;
            JSONObject m = CrxBuilder.manifest(f);
            String n = m == null ? "" : m.optString("name", "").trim();
            if (!n.isEmpty()) return n;
        }
        return null;
    }

    private static void toastInBrowser(String message) {
        Activity browser = SbxExtensionsPage.currentBrowser();
        if (browser == null) return;
        browser.runOnUiThread(() -> Toast.makeText(browser, message, Toast.LENGTH_SHORT).show());
    }

    /**
     * Re-reads the installed-id set on a background thread (the native probe marshals to
     * the UI thread and must not run from a load callback) and pushes it into any armed
     * store page via {@link #pushInstalled(Object)}. Best effort: an empty set only
     * means the button keeps the store's Add wording.
     */
    static void refreshInstalled() {
        new Thread(() -> {
            try {
                JSONArray natives = SbxManager.nativeExtensions();
                Set<String> ids = new HashSet<>();
                if (natives != null) {
                    for (int i = 0; i < natives.length(); i++) {
                        String extId = natives.optJSONObject(i) != null
                                ? natives.optJSONObject(i).optString("id") : "";
                        if (extId.matches("[a-p]{32}")) ids.add(extId);
                    }
                }
                synchronized (INSTALLED) {
                    INSTALLED.clear();
                    INSTALLED.addAll(ids);
                    installedAt = System.currentTimeMillis();
                }
                // Post onto the main looper, no Activity needed: the completer finishes
                // installs off any activity, and Terrace.evaluateJavaScript CHECKs thread
                // affinity. pushInstalled() uses the last store Terrace, not the caller's.
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .post(() -> pushInstalled());
                SbxManager.log("webstore: installed set refreshed (" + ids.size() + ")");
            } catch (Throwable t) {
                SbxManager.log("webstore: refresh failed: " + t);
            }
        }, "sbx-webstore-ids").start();
    }

    /** The current installed set as a JSON array literal, for the page script. */
    private static String installedJson() {
        synchronized (INSTALLED) {
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (String id : INSTALLED) {
                if (!first) sb.append(',');
                sb.append('"').append(id).append('"');
                first = false;
            }
            return sb.append(']').toString();
        }
    }

    /** Bump when {@link #ARM_SCRIPT} changes shape: an armed page re-applies on a new number. */
    private static final int ARM_VERSION = 3;

    /**
     * The page-locale wordings, learned from the store's own script bundle by
     * {@link #learnStoreLabels}. Everything here is what the store itself renders on a
     * page of this language - never a hard-coded English string. Until the learn task
     * finishes (one fetch, cached) the script leaves the store's own label alone and
     * still routes clicks: Java re-checks the real install state, so the action never
     * depends on the label.
     */
    private static volatile String labelAddDesktop = "";
    private static volatile String labelAddStore = "";
    private static volatile String labelRemove = "";
    private static volatile String labelBanner = "";
    private static volatile String labelBannerButton = "";
    /** The script bundle URL the labels were learned from, so a new page language refetches. */
    private static volatile String labelsFromUrl = "";

    /**
     * Learns the page locale's wording from the store's own script bundle. The bundle is
     * per-locale (its {@code k=} URL names the language) and holds the labels keyed by
     * Google's own render anchors, stable across locales: {@code wQO0od} marks the add
     * state of the desktop-Chrome button, {@code ajZLRd} the remove state,
     * {@code SCbCoc} the rendered add button of this browser's UA, {@code GTIrXc} the
     * "Switch to Chrome" banner. The label is the localized string argument of the same
     * call that carries the anchor - verified for en_US and vi (extracted
     * "Remove from Chrome" / "Xóa khỏi Chrome") - so nothing here is hard-coded English.
     *
     * The bundle carrying the labels is the lazy interactive one ({@code ck=} in its
     * URL); the base bundle named in the static HTML does not have them, and the lazy
     * URL exists only in the page's performance entries. The page cannot fetch the bundle
     * itself (gstatic sends no CORS headers on it), but it can read the URL, and Java has
     * no origin. Best effort: on any miss the script keeps the store's own add wording
     * and still routes clicks.
     */
    private static void learnStoreLabels(Object terrace) {
        // Ask the page for the interactive bundle's URL; it may not be loaded yet on a
        // fresh page, so retry a few times before giving up for this load.
        requestLabelUrl(terrace, 0);
    }

    private static void requestLabelUrl(Object terrace, final int attempt) {
        if (!isStoreUrl(terraceUrl(terrace))) return;
        evaluate(terrace, "(function(){try{"
                + "var u=performance.getEntriesByType('resource')"
                + ".map(function(e){return e.name;})"
                + ".filter(function(u){return u.indexOf('boq-chrome-webstore')>=0"
                + "&&u.indexOf('/js/')>=0&&u.indexOf('k=')>=0;});"
                + "for(var i=0;i<u.length;i++)if(u[i].indexOf('ck=')>=0)return u[i];"
                + "return '';"
                + "}catch(e){return ''}})()", result -> {
            String url = jsResultString(result);
            if (url.isEmpty() || !url.startsWith("https://www.gstatic.com/")) {
                if (attempt < 5) {
                    MAIN_HANDLER.postDelayed(() -> requestLabelUrl(terrace, attempt + 1), 2000);
                } else {
                    SbxManager.log("webstore: no store bundle URL after "
                            + attempt + " tries");
                }
                return;
            }
            fetchLabels(url);
        });
    }

    /** Fetches the store bundle and extracts the page-locale labels (own thread). */
    private static void fetchLabels(String scriptUrl) {
        if (scriptUrl.equals(labelsFromUrl) && !labelRemove.isEmpty()) return;
        new Thread(() -> {
            try {
                String js = httpGet(scriptUrl);
                // The bundle's add/remove call shape changed between store versions: Closure
                // compiler renames the helper functions across releases (G6 -> c7 -> a7,
                // F6 -> _.b7 -> _.$6), while the render anchor token ("wQO0od", "ajZLRd",
                // "SCbCoc") passed inside the same helper call remains stable.
                String add = callLabelByAnchor(js, "\"wQO0od\"");
                String addStore = callLabelByAnchor(js, "\"SCbCoc\"");
                if (add == null) add = addStore;
                String rm = callLabelByAnchor(js, "\"ajZLRd\"");
                String banner = labelAfter(js, "\"GTIrXc\");", 0);
                String bannerBtn = labelAfter(js, "\"GTIrXc\");", 1);
                if (rm == null || add == null) {
                    SbxManager.log("webstore: label learn missed (add=" + add + " rm=" + rm + ")");
                    return;
                }
                labelAddDesktop = add;
                // Reset on miss: a locale without the SCbCoc call must not inherit the
                // previous language's wording.
                labelAddStore = addStore == null ? "" : addStore;
                labelRemove = rm;
                labelBanner = banner == null ? "" : banner;
                // The banner button label is only used by hideSwitch; keep it even though
                // the popup is now found by the banner stem.
                labelBannerButton = bannerBtn == null ? "" : bannerBtn;
                labelsFromUrl = scriptUrl;
                SbxManager.log("webstore: labels learned (add=" + add + ", rm=" + rm + ")");
                // Already-armed pages get the new wording on the next relabel; push it
                // now so the flip does not wait for a navigation.
                Activity browser = SbxExtensionsPage.currentBrowser();
                if (browser != null) {
                    browser.runOnUiThread(() -> pushInstalled(browser));
                }
            } catch (Throwable t) {
                SbxManager.log("webstore: label learn failed: " + t);
            }
        }, "sbx-webstore-labels").start();
    }

    private static String httpGet(String url) throws Exception {
        javax.net.ssl.HttpsURLConnection c =
                (javax.net.ssl.HttpsURLConnection) new java.net.URL(url).openConnection();
        c.setInstanceFollowRedirects(true);
        c.setConnectTimeout(10000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", DESKTOP_UA_VALUE);
        try {
            int code = c.getResponseCode();
            java.net.URL finalUrl = c.getURL();
            String finalHost = finalUrl != null && finalUrl.getHost() != null
                    ? finalUrl.getHost().toLowerCase(java.util.Locale.US) : "";
            if (finalUrl == null || !"https".equalsIgnoreCase(finalUrl.getProtocol())
                    || !(finalHost.equals("gstatic.com") || finalHost.endsWith(".gstatic.com")
                    || finalHost.endsWith(".google.com"))) {
                throw new SecurityException("unexpected label bundle host");
            }
            if (code != 200) {
                throw new java.io.IOException("HTTP " + code);
            }
            try (java.io.InputStream in = c.getInputStream()) {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int total = 0;
                for (int n; (n = in.read(buf)) > 0; ) {
                    total += n;
                    if (total > 8 * 1024 * 1024) {
                        throw new java.io.IOException("response exceeds 8 MB cap");
                    }
                    out.write(buf, 0, n);
                }
                return out.toString("UTF-8");
            }
        } finally {
            c.disconnect();
        }
    }

    /** Normalizes the JSON-quoted result returned by Chromium's evaluate callback. */
    private static String jsResultString(Object result) {
        if (result == null) return "";
        String value = result.toString().trim();
        if (value.length() >= 2 && value.charAt(0) == '"'
                && value.charAt(value.length() - 1) == '"') {
            try {
                Object decoded = new org.json.JSONTokener(value).nextValue();
                if (decoded instanceof String) return ((String) decoded).trim();
            } catch (Throwable ignored) {
                // Keep the callback text and let URL validation reject malformed values.
            }
        }
        return value;
    }

    /** The user agent the store must see; same value the tab override sends. */
    private static final String DESKTOP_UA_VALUE =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko)"
                    + " Chrome/140.0.0.0 Safari/537.36";

    /** One quoted string, possibly with backslash escapes, inside a small window. */
    private static final java.util.regex.Pattern ANCHORED_LABEL = java.util.regex.Pattern
            .compile("\"((?:[^\"\\\\]|\\\\.)*)\"");

    /** Matches {@code <helper>(<a1>,<a2>,"<label>"} immediately preceding a render anchor. */
    private static final java.util.regex.Pattern CALL_LABEL_BEFORE_ANCHOR = java.util.regex.Pattern
            .compile("(?:_\\.)?[A-Za-z0-9_$]+\\([a-z],[a-z],\"((?:[^\"\\\\]|\\\\.)*)\"");

    /** Finds the localized string argument in the Closure helper call carrying {@code quotedAnchor}. */
    private static String callLabelByAnchor(String js, String quotedAnchor) {
        int anchorPos = 0;
        while ((anchorPos = js.indexOf(quotedAnchor, anchorPos)) >= 0) {
            int searchFrom = Math.max(0, anchorPos - 240);
            String window = js.substring(searchFrom, anchorPos);
            java.util.regex.Matcher m = CALL_LABEL_BEFORE_ANCHOR.matcher(window);
            String candidate = null;
            int candidateEnd = -1;
            while (m.find()) {
                candidate = m.group(1);
                candidateEnd = m.end();
            }
            if (candidate != null && candidateEnd >= 0
                    && window.substring(candidateEnd).indexOf(");") < 0) {
                String label = decodeLabel(candidate, false);
                if (label != null) return label;
            }
            anchorPos += quotedAnchor.length();
        }
        return null;
    }

    /** The {@code ordinal}th plausible label after an anchor (zero based). */
    private static String labelAfter(String js, String anchor, int ordinal) {
        int a = js.indexOf(anchor);
        if (a < 0) return null;
        String window = js.substring(a, Math.min(js.length(), a + 700));
        java.util.regex.Matcher m = ANCHORED_LABEL.matcher(window);
        for (int i = 0; m.find(); ) {
            String s = decodeLabel(m.group(1), true);
            if (s != null && i++ == ordinal) return s;
        }
        return null;
    }

    /**
     * Decodes one quoted bundle literal; null when it does not read as a label. Bidi
     * control marks are dropped first - Arabic labels open with U+200F and a leading
     * control would fail the letter check. Relaxed (positional: the scanned window holds
     * only the label argument, so any lettered string is accepted - French "Ajouter" has
     * neither a space nor a non-ASCII char). Strict (scanning a window with several
     * literals, e.g. the banner call's severity words "info"/"warning"): also require a
     * space or a non-ASCII char, which no state id or severity word has.
     */
    private static String decodeLabel(String raw, boolean strict) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '\\' && i + 6 <= raw.length() && raw.charAt(i + 1) == 'u') {
                try {
                    sb.append((char) Integer.parseInt(raw.substring(i + 2, i + 6), 16));
                    i += 5;
                    continue;
                } catch (NumberFormatException ignored) {
                    // not a unicode escape; keep the backslash
                }
            }
            if (ch == '\\' && i + 1 < raw.length()
                    && (raw.charAt(i + 1) == '\'' || raw.charAt(i + 1) == '"'
                    || raw.charAt(i + 1) == '\\')) {
                sb.append(raw.charAt(++i));
            } else if (Character.getType(ch) != Character.FORMAT) {
                sb.append(ch);
            }
        }
        String s = sb.toString().trim();
        boolean hasLetter = false;
        for (int i = 0; i < s.length() && !hasLetter; i++) {
            hasLetter = Character.isLetter(s.charAt(i));
        }
        if (s.length() < 2 || s.length() > 80 || !hasLetter) return null;
        if (strict && s.matches("\\p{ASCII}*") && !s.contains(" ")) return null;
        return s;
    }

    /** The learned labels as a JSON object literal for the page script. */
    private static String labelsJson() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("add:").append(jsString(labelAddDesktop));
        sb.append(",addStore:").append(jsString(labelAddStore));
        sb.append(",rm:").append(jsString(labelRemove));
        sb.append(",banner:").append(jsString(labelBanner));
        sb.append(",bannerBtn:").append(jsString(labelBannerButton));
        return sb.append('}').toString();
    }

    private static String jsString(String s) {
        if (s == null || s.isEmpty()) return "''";
        StringBuilder sb = new StringBuilder("'");
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\'' || ch == '\\') {
                sb.append('\\').append(ch);
            } else if (ch == '\n') {
                sb.append("\\n");
            } else if (ch == '\r') {
                sb.append("\\r");
            } else if (ch == '\t') {
                sb.append("\\t");
            } else if (ch < 0x20 || ch == 0x2028 || ch == 0x2029) {
                sb.append(String.format(java.util.Locale.ROOT, "\\u%04x", (int) ch));
            } else {
                sb.append(ch);
            }
        }
        return sb.append('\'').toString();
    }

    /**
     * The store page script. It adds install/remove to Google's own listing and changes
     * nothing else about it: the page the user sees is the store's own.
     *
     * The store is a Wiz/jsaction app: click handling is delegated at the document root and
     * dispatched by jsaction attributes registered long before any injected script runs, so
     * a plain click listener loses the race (observed: the store's "sign in to Chrome"
     * sheet still appeared). The install button is therefore swapped for a clone with those
     * attributes removed - pixel-identical (same classes) but invisible to the store's own
     * dispatcher - and the capture-phase listener routes a click on such a clone to the
     * synthetic install URL, with a=add; when the clone reads "Remove from Chrome" (the
     * page's extension is installed) the URL carries a=rm.
     *
     * The label is ours to keep true: the store does not know about this browser's install
     * state, so the script relabels the button from the id set Java pushes in and re-applies
     * itself after the store's own SPA re-renders. Armed on every store page, not just
     * detail pages: an in-site navigation never re-runs didFinishLoad, so the id is re-read
     * from the path at click time.
     *
     * A click that does nothing is the failure mode to design against, and it had three
     * causes on device, all fixed here:
     *
     * <ul>
     * <li><b>The tap lands while the button still carries jsaction.</b> The swap runs on
     * the observer's 200 ms debounce (1.5 s worst case) after the store renders the button,
     * and a store-rendered button's own click opens Google's "sign in to Chrome" sheet, so
     * the tap is swallowed and nothing happens. The routing listener is therefore armed
     * from the moment the script runs, it is idempotent, and it reads the state from the
     * button at click time instead of relying on the swap having happened.</li>
     * <li><b>Google's "Switch to Chrome?" popup covers the button.</b> It is anchored to
     * the same corner, so on the desktop layout the tap hits the popup instead of the
     * button. Its card is identified by the page's own banner wording and hidden at arm
     * time and on every re-render (the "No thanks" click of earlier builds matched
     * English text and its wording is not in the bundle Java can read).</li>
     * <li><b>The label was still stale when the tap happened</b> - a click during the
     * window between the store re-rendering and the relabel ran the wrong action. The
     * listener now takes the id from the URL and asks Java, which re-checks the real native
     * state anyway.</li>
     * </ul>
     *
     * Text block: no backslashes, so javac escapes nothing. {@code %IDS%} is replaced with
     * the installed-id JSON array, {@code %LABELS%} with the learned page-locale wordings
     * and {@code %VER%} with {@link #ARM_VERSION}.
     */
    private static final String ARM_SCRIPT = """
(function () {
 try {
  if (window.__sbxArm === %VER%) { if (window.__sbxRelabel) window.__sbxRelabel(); return 'armed'; }
  window.__sbxArm = %VER%;
  window.__sbxIds = %IDS%;
  window.__sbxLabels = %LABELS%;
  function norm(s) { return (s || '').replace(/\\s+/g, ' ').trim(); }
  var cachedIdsRef = null, cachedIdsSet = null;
  function hasInstalledId(id) {
   var arr = window.__sbxIds;
   if (!id || !arr) return false;
   if (arr !== cachedIdsRef) {
    cachedIdsRef = arr;
    cachedIdsSet = Object.create(null);
    for (var i = 0; i < arr.length; i++) cachedIdsSet[arr[i]] = true;
   }
   return !!cachedIdsSet[id];
  }
  var cachedPath = '', cachedId = '';
  function idOf() {
   if (location.pathname === cachedPath) return cachedId;
   cachedPath = location.pathname;
   cachedId = '';
   var p = cachedPath.split('/');
   for (var i = 0; i < p.length; i++) {
    var seg = p[i].split('?')[0].split('#')[0];
    if (/^[a-p]{32}$/.test(seg)) { cachedId = seg; break; }
   }
   return cachedId;
  }
  // The store's own localized wordings, learned by Java from the page-language bundle.
  // Until that fetch completes, leave the page's own button label intact and route it
  // by the install button's structure rather than by text.
  function labels() { return window.__sbxLabels || {}; }
  // The store's own add label, learned whenever the store renders one. It must never be
  // learned from a label this script wrote: the store reuses its button node across SPA
  // navigations, so a remove wording of ours can survive into a later re-render and
  // would then stick forever once the extension is removed.
  var baseLabel = '';
  // The install button by markup, not by text: it is the button inside the store's own
  // install container - jscontroller OIBBme (the variant this browser's UA renders,
  // observed on device) or ri2s0b (the desktop-Chrome variant in the served HTML).
  // Falls back to the learned localized labels if Google changes the containers.
  function installButton() {
   var b = document.querySelector('div[jscontroller="OIBBme"] button,'
    + 'div[jscontroller="ri2s0b"] button');
   if (b) return b;
   var bs = document.querySelectorAll('button');
   var lbl = labels();
   for (var i = 0; i < bs.length; i++) {
    var t = norm(bs[i].textContent);
    if (bs[i].getAttribute('data-sbx-swapped') === '1') return bs[i];
    if ((lbl.add && t === lbl.add) || (lbl.addStore && t === lbl.addStore)) return bs[i];
   }
   return null;
  }
  function isInstallButton(b) {
   return !!b && (b.getAttribute('data-sbx-swapped') === '1'
    || b === installButton());
  }
  window.__sbxIsInstallButton = isInstallButton;
  // Only on a real change: reassigning textContent replaces the text node, which would
  // retrigger the observer below forever and spin the renderer.
  function relabel(b) {
   var t = norm(b.textContent);
   var lbl = labels();
   if ((lbl.add && t === lbl.add) || (lbl.addStore && t === lbl.addStore)) baseLabel = t;
   if (!baseLabel) baseLabel = lbl.addStore || lbl.add || t;
   var id = idOf();
   var installed = hasInstalledId(id);
   var want = installed ? (lbl.rm || t) : baseLabel;
   if (t !== want) b.textContent = want;
  }
  // A clone without jsaction/jscontroller: the store's dispatcher only reacts to elements
  // carrying jsaction, so the clone is inert to it and the capture listener owns the click.
  function swap() {
   var b = installButton();
   if (!b) return;
   if (b.getAttribute('data-sbx-swapped') === '1' || !b.getAttribute('jsaction')) {
    relabel(b);
    return;
   }
   var c = b.cloneNode(true);
   c.removeAttribute('jsaction');
   c.removeAttribute('jscontroller');
   c.removeAttribute('disabled');
   c.removeAttribute('aria-disabled');
   c.setAttribute('data-sbx-swapped', '1');
   // The clone keeps the store's own add label; relabel() reads it as the base.
   b.parentNode.replaceChild(c, b);
   relabel(c);
  }
  var cachedBannerRef = null, cachedStem = '';
  function bannerStem() {
   var lbl = labels();
   if (lbl !== cachedBannerRef) {
    cachedBannerRef = lbl;
    var b = lbl.banner || '';
    var k = b.indexOf('Chrome');
    cachedStem = k > 0 ? b.slice(0, k + 6) : '';
   }
   return cachedStem;
  }
  function isBannerText(t) {
   var stem = bannerStem();
   return !!stem && t.indexOf(stem) === 0;
  }
  function hideSwitch() {
   var btn = labels().bannerBtn || '';
   var stem = bannerStem();
   if (!btn || !stem) return;
   var bs = document.querySelectorAll('button,a');
   for (var i = 0; i < bs.length; i++) {
    var bt = norm(bs[i].textContent);
    if (bt !== btn) continue;
    var c = bs[i];
    for (var n = 0; n < 5 && c.parentElement; n++) {
     c = c.parentElement;
     var raw = c.textContent || '';
     if (raw.length > 220) break;
     var t = norm(raw);
     if (t.length > 0 && t.length <= 140 && t.indexOf(stem) === 0) {
      c.style.setProperty('display', 'none', 'important');
      break;
     }
    }
   }
  }
  function dismissPopup() {
   var stem = bannerStem();
   if (!stem) return;
   var bs = document.querySelectorAll('aside,div,section');
   for (var i = 0; i < bs.length; i++) {
    var el = bs[i];
    if (el.hasAttribute('data-sbx-nothanks')) continue;
    if (el.style.display === 'none' || el.children.length > 16) continue;
    var raw = el.textContent || '';
    if (!raw || raw.length > 350) continue;
    var t = norm(raw);
    if (!t || t.length > 260 || t.indexOf(stem) !== 0) continue;
    if (!el.querySelector('button,a')) continue;
    el.setAttribute('data-sbx-nothanks', '1');
    el.style.setProperty('display', 'none', 'important');
   }
  }
  var domDirty = true;
  function apply(force) {
   if (domDirty || force) {
    domDirty = false;
    dismissPopup();
    hideSwitch();
   }
   swap();
  }
  window.__sbxRelabel = function() { apply(true); };
  apply(true);
  var timer = 0;
  function later() {
   domDirty = true;
   clearTimeout(timer);
   timer = setTimeout(function() { apply(false); }, 100);
  }
  new MutationObserver(later).observe(document.documentElement, { childList: true, subtree: true });
  window.addEventListener('popstate', later);
  window.addEventListener('hashchange', later);
  setInterval(function() { if (document.visibilityState === 'visible') apply(false); }, 3000);
  return 'armed';
 } catch (e) { return 'ERR:' + e; }
})()
""";

    /**
     * Bump when {@link #NATIVE_RELABEL_SCRIPT} changes shape: an armed page re-applies on a
     * new number.
     */
    private static final int NATIVE_RELABEL_VERSION = 1;

    /**
     * Native install routing: relabels the store's own install button to the learned
     * remove wording when this page's extension is installed, and back when it is not -
     * WITHOUT the clone-swap or click routing, which would take the click away from the
     * browser's native webstorePrivate flow that drives the install in this mode.
     *
     * Same rules as the clone path's relabel, minus the swap and the routing:
     *
     * <ul>
     * <li>The button is found by its container markup (jscontroller OIBBme/ri2s0b), never
     * by text.</li>
     * <li>The add label is only ever learned from the store's own render - never from a
     * label this script wrote, or a remove wording would stick forever after the
     * extension is removed (verified on device 2026-10-31).</li>
     * <li>textContent is only assigned on a real change: the MutationObserver below
     * re-fires on any reassignment and would spin the renderer (froze a CDP target on
     * device).</li>
     * <li>Re-applied after the store's SPA re-renders (observer + 1 s tick); the store
     * reuses its button node across navigations, so a relabel must survive them.</li>
     * </ul>
     *
     * {@code pushInstalled} calls {@code window.__sbxRelabel()} after every install or
     * remove, so the button flips as soon as the completer or the remove path finishes -
     * on this page or any later store page (the last-loaded store Terrace is remembered).
     */
    private static final String NATIVE_RELABEL_SCRIPT = """
(function () {
 try {
  if (window.__sbxNative === %VER%) { if (window.__sbxRelabel) window.__sbxRelabel(); return 'armed'; }
  window.__sbxNative = %VER%;
  window.__sbxIds = %IDS%;
  window.__sbxLabels = %LABELS%;
  function norm(s) { return (s || '').replace(/\\s+/g, ' ').trim(); }
  function idOf() {
   var p = location.pathname.split('/');
   for (var i = 0; i < p.length; i++) {
    var seg = p[i].split('?')[0].split('#')[0];
    if (/^[a-p]{32}$/.test(seg)) return seg;
   }
   return '';
  }
  function labels() { return window.__sbxLabels || {}; }
  // The store's own add label, learned only from the store's render (see the clone path
  // for why it must never be learned from a label this script wrote).
  var baseLabel = '';
  function installButton() {
   var b = document.querySelector('div[jscontroller="OIBBme"] button,'
    + 'div[jscontroller="ri2s0b"] button');
   return b;
  }
  function relabel(b) {
   var t = norm(b.textContent);
   var lbl = labels();
   if ((lbl.add && t === lbl.add) || (lbl.addStore && t === lbl.addStore)) baseLabel = t;
   if (!baseLabel) baseLabel = lbl.addStore || lbl.add || t;
   var id = idOf();
   var installed = id && (window.__sbxIds || []).indexOf(id) >= 0;
   var want = installed ? (lbl.rm || t) : baseLabel;
   if (t !== want) b.textContent = want;
  }
  function apply() {
   var b = installButton();
   if (b) relabel(b);
  }
  window.__sbxRelabel = apply;
  apply();
  var timer = 0;
  function later() {
   clearTimeout(timer);
   timer = setTimeout(apply, 100);
  }
  new MutationObserver(later).observe(document.documentElement, { childList: true, subtree: true });
  window.addEventListener('popstate', later);
  window.addEventListener('hashchange', later);
  setInterval(function () { if (document.visibilityState === 'visible') apply(); }, 1000);
  return 'armed';
 } catch (e) { return 'ERR:' + e; }
})()
""";

    /**
     * Arms the store page: routes the store's own install button into this browser's
     * install flow and keeps its label true to the native install state. Everything else
     * on the page stays Google's own - this browser only adds install and remove.
     *
     * The routing listener must serve the FIRST tap, whatever state the button is in, or a
     * tap does nothing and reads as broken:
     *
     * <ul>
     * <li>It is installed once per document ({@code window.__sbxClick}), so re-arming
     * after a reload or a re-inject cannot stack duplicate listeners - the synthetic URL
     * would otherwise be produced twice and the second one lands after the first was
     * consumed.</li>
     * <li>It accepts the button with or without the clone's {@code jsaction}. The clone is
     * what makes the store's own dispatcher ignore the click, but requiring it meant a tap
     * landing in the window before the swap fell through to the store, which answered with
     * its "sign in to Chrome" sheet. Such a click is cancelled here instead, and the action
     * is taken from the id in the URL rather than from the label, which can be one render
     * behind; Java re-checks the real native state before acting anyway.</li>
     * </ul>
     *
     * The second listener swallows "Switch to Chrome" controls (the banner's button, the
     * popup's): they would open a store page for a browser this device does not have.
     */
    static void armStoreButton(Object terrace, String url) {
        try {
            if (url == null || !url.startsWith("https://" + HOST + "/")) return;
            rememberStoreTerrace(terrace);
            // The store bundle's wording for this page's language: fetched once per
            // language and cached; the script falls back to the store's own rendered
            // label until it lands.
            learnStoreLabels(terrace);
            // Native install routing (webstore.json installRouting=native): the store's
            // own button drives the browser's native webstorePrivate flow, so the
            // clone-swap and click routing are skipped. Label learning and the
            // installed set for pushInstalled stay armed via NATIVE_RELABEL_SCRIPT; the
            // banner/popup hiding below belongs to the clone path only and does NOT run
            // in native mode.
            android.content.Context appCtx = null;
            try {
                Method m = mAppStatusGetAppContext;
                if (m == null) {
                    m = Class.forName("com.sec.terrace.TerraceApplicationStatus")
                            .getMethod("getApplicationContext");
                    mAppStatusGetAppContext = m;
                }
                Object app = m.invoke(null);
                if (app instanceof android.content.Context) appCtx = (android.content.Context) app;
            } catch (Throwable ignored) {
            }
            if (appCtx != null && nativeInstallRouting(appCtx)) {
                if (INSTALLED.isEmpty() || System.currentTimeMillis() - installedAt > 30000) {
                    refreshInstalled();
                }
                evaluate(terrace, NATIVE_RELABEL_SCRIPT
                        .replace("%IDS%", installedJson())
                        .replace("%LABELS%", labelsJson())
                        .replace("%VER%", String.valueOf(NATIVE_RELABEL_VERSION)));
                // The native webstorePrivate flow downloads the CRX but its own install
                // step is amputated (crx_file stripped from libterrace.so); the completer
                // picks up the staged download and finishes the install through the
                // working Java path.
                SbxNativeCompleter.startOnce(appCtx);
                SbxNativeCompleter.notifyStoreActivity();
                SbxManager.log("webstore: native install routing, click routing skipped");
                return;
            }
            String js = "(function(){try{"
                    + "if(window.__sbxClick)return 'armed';window.__sbxClick=1;"
                    + "window.addEventListener('click',function(e){"
                    + "var b=e.target;"
                    + "while(b&&b!==document.body&&b.tagName!=='BUTTON')b=b.parentElement;"
                    + "if(!b||b.tagName!=='BUTTON')return;"
                    + "var owns=window.__sbxIsInstallButton;"
                    + "if(!owns||!owns(b))return;"
                    + "var p=location.pathname.split('/');var id='';"
                    + "for(var i=0;i<p.length;i++)if(/^[a-p]{32}$/.test(p[i])){id=p[i];break}"
                    + "if(!id)return;"
                    + "var rm=(window.__sbxIds||[]).indexOf(id)>=0;"
                    + "e.preventDefault();e.stopPropagation();"
                    // rm is only a hint - Java re-reads the native install state, so stale
                    // page state cannot remove an uninstalled extension.
                    + "location.href='https://" + HOST + "/sbx-install?id='+id"
                    + "+'&a='+(rm?'rm':'add')+'&n='+encodeURIComponent(document.title)"
                    + "+'&t=" + SESSION_NONCE + "'"
                    + "},true);"
                    + "window.addEventListener('click',function(e){"
                    + "var b=e.target;"
                    + "while(b&&b!==document.body&&b.tagName!=='BUTTON'"
                    + "&&b.tagName!=='A')b=b.parentElement;"
                    + "if(!b||b===document.body)return;"
                    + "var t=(b.textContent||'').replace(/[\\s]+/g,' ').trim();"
                    + "var lbl=window.__sbxLabels||{};"
                    + "var stem='',k=(lbl.banner||'').indexOf('Chrome');"
                    + "if(k>0)stem=lbl.banner.slice(0,k+6);"
                    + "if((lbl.bannerBtn&&t===lbl.bannerBtn)||(stem&&t.indexOf(stem)===0)){"
                    + "e.preventDefault();e.stopPropagation()}},true)"
                    + "}catch(e){return 'ERR:'+e}})();"
                    + ARM_SCRIPT.replace("%IDS%", installedJson())
                    .replace("%LABELS%", labelsJson())
                    .replace("%VER%", String.valueOf(ARM_VERSION));
            evaluate(terrace, js);
            SbxManager.log("webstore: store button armed (v" + ARM_VERSION + ")");
            // The set may be stale or empty (the first read happens off the UI thread);
            // refresh and push the fresh one into this page.
            if (INSTALLED.isEmpty() || System.currentTimeMillis() - installedAt > 30000) {
                refreshInstalled();
            }
        } catch (Throwable t) {
            SbxManager.log("webstore: arm failed: " + t);
        }
    }

    /**
     * Pushes the current installed set into an already-armed store page (called after a
     * background refresh, from the UI thread). Uses the last Terrace that finished
     * loading a store page - remembered by {@link #rememberStoreTerrace} from the
     * didFinishLoad hook - rather than the activity's current tab: {@code
     * tab.getTerrace()} is a delegate default returning null on this build, and the tab's
     * evaluateJavaScript runs in an isolated world while the arm script went through
     * Terrace.evaluateJavaScript, so the two would not share {@code window}.
     */
    /**
     * Pushes the fresh installed set to the last store page without needing an Activity:
     * the completer finishes installs on its own worker thread, off any activity.
     */
    static void pushInstalled() {
        pushInstalled(null);
    }

    static void pushInstalled(Activity browser) {
        Object terrace = lastStoreTerrace != null ? lastStoreTerrace.get() : null;
        if (terrace == null || !isStoreUrl(terraceUrl(terrace))) return;
        evaluate(terrace, "window.__sbxIds=" + installedJson()
                + ";window.__sbxLabels=" + labelsJson()
                + ";window.__sbxRelabel&&window.__sbxRelabel()");
    }

    /** The Terrace (weak, tabs come and go) that last loaded a store page. */
    private static java.lang.ref.WeakReference<Object> lastStoreTerrace;

    /** Called from the didFinishLoad hook for every store page main-frame load. */
    static void rememberStoreTerrace(Object terrace) {
        lastStoreTerrace = new java.lang.ref.WeakReference<>(terrace);
    }

    private static void clearStoreTerraceIfMatches(Object terrace) {
        java.lang.ref.WeakReference<Object> ref = lastStoreTerrace;
        if (ref != null && ref.get() == terrace) {
            lastStoreTerrace = null;
        }
    }

    private static String terraceUrl(Object terrace) {
        if (terrace == null) return null;
        try {
            Method m = mTerraceGetUrl;
            if (m == null) {
                m = terrace.getClass().getMethod("getUrl");
                mTerraceGetUrl = m;
            }
            Object u = m.invoke(terrace);
            return u != null ? u.toString() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Terrace.evaluateJavaScript(String, TerraceJavaScriptCallback), main world. */
    private static void evaluate(Object terrace, String js) {
        evaluate(terrace, js, null);
    }

    /**
     * Terrace.evaluateJavaScript(String, TerraceJavaScriptCallback), main world, with the
     * result handed to {@code consumer} on whatever thread the callback arrives on
     * (null result when the callback carries none).
     */
    private static void evaluate(Object terrace, String js,
            java.util.function.Consumer<Object> consumer) {
        Method eval = mTerraceEvalJs;
        Class<?> callbackClass = mTerraceEvalCallbackClass;
        if (eval == null) {
            for (Class<?> c = terrace.getClass(); c != null && c != Object.class;
                    c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    Class<?>[] types = m.getParameterTypes();
                    if (!m.getName().equals("evaluateJavaScript") || types.length != 2
                            || types[0] != String.class) {
                        continue;
                    }
                    m.setAccessible(true);
                    eval = m;
                    callbackClass = types[1];
                    mTerraceEvalJs = eval;
                    mTerraceEvalCallbackClass = callbackClass;
                    break;
                }
                if (eval != null) break;
            }
        }
        if (eval == null) {
            SbxManager.log("webstore: no evaluateJavaScript on " + terrace.getClass().getName());
            return;
        }
        Object callback = (consumer != null && callbackClass != null && callbackClass.isInterface())
                ? Proxy.newProxyInstance(terrace.getClass().getClassLoader(),
                        new Class<?>[]{callbackClass}, (proxy, method, args) -> {
                            Object first = args != null && args.length > 0 ? args[0] : null;
                            SbxManager.log("webstore: eval -> " + first);
                            if (method.getName().equals("handleJavaScriptResult")) {
                                consumer.accept(first);
                            }
                            return null;
                        })
                : null;
        try {
            eval.invoke(terrace, js, callback);
        } catch (IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
            SbxManager.log("webstore: evaluate denied: " + e);
        }
    }
}
