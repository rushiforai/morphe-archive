package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Reflection bridge to Samsung's SIX extension runtime (com.sec.terrace.browser.extensions).
 *
 * The native loader installs CRX3 files from any app-readable path and persists them itself;
 * this bridge only adds/removes/toggles and reads state. Everything is best-effort: when the
 * runtime is not initialized (older builds, feature off) calls return false/null instead of
 * throwing.
 */
public final class SbxManager {
    static final String TAG = "app.mcpengu.sbx.EXT";
    private static final String LOADER = "com.sec.terrace.browser.extensions.TerraceExtensionsLoader";
    private static final String UTIL = "com.sec.terrace.browser.extensions.TerraceExtensionUtil";
    private static final android.os.Handler MAIN_HANDLER =
            new android.os.Handler(android.os.Looper.getMainLooper());
    private static volatile Method mHelperGetInstance;
    private static volatile Method mHelperIsInitialized;
    private static volatile Method mLoaderInitialized;

    private SbxManager() { }

    public static void log(String msg) {
        Log.i(TAG, msg);
    }

    /**
     * True when the native extension loader is initialized in this process.
     *
     * TerraceExtensionsLoader is a lazy singleton whose constructor captures the native
     * pointer only when the browser process is already started (TerraceHelper.isInitialized()
     * is true). Touching getInstance() earlier permanently poisons it with a null native
     * pointer, so this must ONLY be called after helperReady() turns true.
     */
    public static boolean runtimeReady() {
        if (!helperReady()) return false;
        try {
            Object loader = loader();
            if (loader == null) return false;
            Method m = mLoaderInitialized;
            if (m == null) {
                m = loader.getClass().getMethod("initialized");
                mLoaderInitialized = m;
            }
            return (boolean) m.invoke(loader);
        } catch (Throwable t) {
            log("runtimeReady: " + t);
            return false;
        }
    }

    /**
     * Safe liveness probe: reads TerraceHelper's plain Java flag without constructing any
     * SIX bridge singleton. Call freely at any process stage.
     */
    public static boolean helperReady() {
        try {
            Method getInst = mHelperGetInstance;
            Method isInit = mHelperIsInitialized;
            if (getInst == null || isInit == null) {
                Class<?> helper = Class.forName("com.sec.terrace.TerraceHelper");
                getInst = helper.getMethod("getInstance");
                isInit = helper.getMethod("isInitialized");
                mHelperGetInstance = getInst;
                mHelperIsInitialized = isInit;
            }
            Object instance = getInst.invoke(null);
            return instance != null && (boolean) isInit.invoke(instance);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Rewrites the install source in Samsung's own persisted SixAppData list.
     *
     * The native tag alone is not enough: the Add-ons screen reads its list from
     * SharedPreferences ("six_data"/"six_app_data"), and while that copy still says
     * "3rd_party" the row is rendered with a greyed-out, forced-off switch. Refreshing the
     * stored entry makes the row behave like a normal Web Store extension.
     */
    private static void syncStoredSource(String extId) {
        try {
            Class<?> appStatus = Class.forName("com.sec.terrace.TerraceApplicationStatus");
            Object context = appStatus.getMethod("getApplicationContext").invoke(null);
            if (!(context instanceof Context)) return;
            Class<?> dataClass = Class.forName(
                    "com.sec.android.app.sbrowser.common.extensions.SixAppData");
            Object list = dataClass.getMethod("getSixAppDataList", Context.class)
                    .invoke(null, context);
            if (!(list instanceof List)) return;
            boolean changed = false;
            for (Object entry : (List<?>) list) {
                if (entry == null) continue;
                Object id = entry.getClass().getMethod("getExtensionId").invoke(entry);
                if (!extId.equals(id)) continue;
                Object src = entry.getClass().getMethod("getInstallSource").invoke(entry);
                if ("web_store".equals(src) || "web_store_from_six".equals(src)) continue;
                entry.getClass().getMethod("setInstallSource", String.class)
                        .invoke(entry, "web_store");
                changed = true;
                log("syncStoredSource " + extId.substring(0, Math.min(5, extId.length())) + " (was " + src + ")");
            }
            if (!changed) return;
            dataClass.getMethod("setSixAppData", Context.class, java.util.ArrayList.class)
                    .invoke(null, context, list);
        } catch (Throwable t) {
            log("syncStoredSource failed: " + t);
        }
    }

    /**
     * Runs a native-touching action on the UI thread.
     *
     * Samsung's SIX bridges are JNI calls into Chromium, which CHECKs thread affinity for
     * the operations that mutate browser state (install, uninstall, enable/disable,
     * install-source). Calling them from our own threads trips that check and kills the
     * browser with SIGTRAP, so every mutating call is marshalled here. Reads stay direct.
     */
    private static boolean onMain(java.util.concurrent.Callable<Boolean> action) {
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            try {
                return Boolean.TRUE.equals(action.call());
            } catch (Throwable t) {
                log("onMain: " + t);
                return false;
            }
        }
        final java.util.concurrent.FutureTask<Boolean> task =
                new java.util.concurrent.FutureTask<>(action);
        MAIN_HANDLER.post(task);
        try {
            return Boolean.TRUE.equals(task.get(15, java.util.concurrent.TimeUnit.SECONDS));
        } catch (Throwable t) {
            log("onMain wait failed: " + t);
            return false;
        }
    }

    /**
     * Installs a CRX3 file under the given extension id.
     *
     * The native installer reads (and later moves) the source CRX asynchronously, so the
     * caller's master copy is installed from a temporary duplicate that is left in place:
     * the runtime consumes the staging file itself; stale ones are swept on the next launch.
     */
    public static boolean install(String extId, String crxPath) {
        if (!helperReady()) return false;
        final File master = new File(crxPath);
        final File staging = new File(master.getParentFile(),
                master.getName() + ".install-" + System.currentTimeMillis());
        try {
            copyFile(master, staging);
        } catch (Throwable t) {
            log("install staging failed: " + t);
            return false;
        }
        return onMain(() -> {
            try {
                Object loader = loader();
                if (loader == null) return false;
                Method m = loader.getClass().getMethod("launchInstallCrx", String.class, String.class);
                Object r = m.invoke(loader, extId, staging.getAbsolutePath());
                log("install " + extId + " -> " + r);
                return r instanceof Boolean && (Boolean) r;
            } catch (Throwable t) {
                log("install failed: " + t);
                return false;
            }
        });
    }

    /** Deletes staging copies the runtime already consumed (or that were left behind). */
    public static void sweepStaging(Context context) {
        File dir = SbxStore.crxDir(context);
        File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - 60_000L;
        for (File f : files) {
            if (f.getName().contains(".install-") && f.lastModified() < cutoff) {
                //noinspection ResultOfMethodCallIgnored
                f.delete();
            }
        }
    }

    private static void copyFile(File from, File to) throws Exception {
        try (java.io.FileInputStream in = new java.io.FileInputStream(from);
             java.io.FileOutputStream out = new java.io.FileOutputStream(to)) {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
        }
    }

    public static boolean uninstall(String extId) {
        if (!helperReady()) return false;
        return onMain(() -> {
            try {
                Object loader = loader();
                if (loader == null) return false;
                Method m = loader.getClass().getMethod("launchUninstallCrx", String.class);
                Object r = m.invoke(loader, extId);
                log("uninstall " + extId + " -> " + r);
                return r instanceof Boolean && (Boolean) r;
            } catch (Throwable t) {
                log("uninstall failed: " + t);
                return false;
            }
        });
    }

    public static boolean setEnabled(String extId, boolean enabled) {
        if (!helperReady()) return false;
        return onMain(() -> {
            try {
                Object loader = loader();
                if (loader == null) return false;
                Method m = loader.getClass().getMethod("changeExtensionStatus", String.class, boolean.class);
                m.invoke(loader, extId, enabled);
                log("setEnabled " + extId + " " + enabled);
                return true;
            } catch (Throwable t) {
                log("setEnabled failed: " + t);
                return false;
            }
        });
    }

    public static boolean isEnabled(String extId) {
        return utilBool("isEnabledInNative", extId);
    }

    public static boolean isInstalled(String extId) {
        return utilBool("isInstalledInNative", extId);
    }

    public static String installedVersion(String extId) {
        return utilString("getInstalledExtVersion", extId);
    }

    public static String installSource(String extId) {
        return utilString("getInstallSource", extId);
    }

    /**
     * The extension's options/dashboard page URL (chrome-extension://...), or "" when the
     * extension declares none. Uses the same native bridge Samsung's Add-ons details UI uses.
     */
    public static String optionPage(String extId) {
        return utilString("getExtensionOptionPage", extId);
    }

    /**
     * Reloads an installed extension, the chrome://extensions "Reload" action. The native
     * call schedules the reload itself (reloadExtensionInDelayedTime).
     */
    public static boolean reload(String extId) {
        if (!helperReady() || !runtimeReady()) return false;
        return onMain(() -> {
            Object loader = loader();
            if (loader == null) return false;
            loader.getClass().getMethod("reloadExtension", String.class).invoke(loader, extId);
            log("reload " + extId.substring(0, 5));
            return true;
        });
    }

    /** Whether the extension may be allowed in Secret mode (Samsung's incognito). */
    public static boolean canRunInSecretMode(String extId) {
        return utilBool("canBeSecretModeEnabled", extId);
    }

    /** Whether the extension currently runs in Secret mode. */
    public static boolean secretModeAllowed(String extId) {
        return utilBool("getSecretModeState", extId);
    }

    /**
     * The chrome://extensions "Allow in Incognito" toggle. The native setter notifies
     * Samsung's own observers and asserts the UI thread, so it is marshalled there.
     */
    public static boolean setSecretModeAllowed(String extId, boolean allowed) {
        if (!helperReady()) return false;
        return onMain(() -> {
            Object util = util();
            if (util == null) return false;
            util.getClass().getMethod("updateSecretModeState", String.class, boolean.class)
                    .invoke(util, extId, allowed);
            log("secretMode " + extId.substring(0, 5) + " " + allowed);
            return true;
        });
    }

    /**
     * Every extension the native runtime has, as {id, name, version, description,
     * sixPackage}, or null when the runtime is not ready. Includes the extensions Samsung
     * installed itself (Add-ons / Galaxy Store), which have no entry in our registry.
     *
     * getInstalledExtensionsProperties refills one shared list owned by the loader, so it
     * runs on the UI thread like Samsung's own callers.
     */
    public static org.json.JSONArray nativeExtensions() {
        if (!helperReady() || !runtimeReady()) return null;
        final org.json.JSONArray out = new org.json.JSONArray();
        boolean ok = onMain(() -> {
            Object loader = loader();
            if (loader == null) return false;
            Object list = loader.getClass().getMethod("getInstalledExtensionsProperties")
                    .invoke(loader);
            if (!(list instanceof List)) return true;
            for (Object p : (List<?>) list) {
                if (p == null) continue;
                Class<?> c = p.getClass();
                JSONObject item = new JSONObject();
                item.put("id", c.getMethod("getExtId").invoke(p));
                item.put("name", c.getMethod("getExtName").invoke(p));
                item.put("version", c.getMethod("getExtVer").invoke(p));
                item.put("description", c.getMethod("getExtDesc").invoke(p));
                item.put("sixPackage", c.getMethod("isInstalledThruSixPkg").invoke(p));
                out.put(item);
            }
            return true;
        });
        return ok ? out : null;
    }

    /** Reads a manifest permission list; returns null when unavailable. */
    @SuppressWarnings("unchecked")
    public static List<String> permissions(String extId) {
        if (!helperReady()) return null;
        try {
            Object util = util();
            if (util == null) return null;
            Method m = util.getClass().getMethod("getExtensionPermissions", String.class);
            Object r = m.invoke(util, extId);
            if (r instanceof List) return (List<String>) r;
        } catch (Throwable t) {
            log("permissions failed: " + t);
        }
        return null;
    }

    /**
     * Re-tags registry extensions as fast as possible after startup.
     *
     * Samsung's SixPkgUpdater runs its own pass at browser start and uninstalls anything it
     * classifies as a broken third-party package, which is what our installs look like until
     * {@link #tagAsCrxOnly} rewrites their install source. That pass wins if the tag is not
     * applied first, and the extension is gone for the whole session (its options page then
     * fails to load and reports ERR_BLOCKED_BY_CLIENT). This runs independently of the main
     * reconcile so the tag lands as early as the native runtime allows.
     */
    private static void tagEarly(final Context context) {
        new Thread(() -> {
            try {
                for (int i = 0; i < 400 && !helperReady(); i++) {
                    //noinspection BusyWait
                    Thread.sleep(150);
                }
                if (!helperReady()) return;
                org.json.JSONArray ids = SbxStore.ids(context);
                int cleanRounds = 0;
                for (int round = 0; round < 240; round++) {
                    if (!runtimeReady()) {
                        //noinspection BusyWait
                        Thread.sleep(150);
                        continue;
                    }
                    boolean allTagged = true;
                    for (int i = 0; i < ids.length(); i++) {
                        String id = ids.optString(i);
                        if (id.isEmpty() || !isInstalled(id)) continue;
                        String source = installSource(id);
                        if ("web_store".equals(source) || "web_store_from_six".equals(source)
                                || "default_ext".equals(source) || "default_ext_from_six".equals(source)) {
                            continue;
                        }
                        allTagged = false;
                        tagAsCrxOnly(id);
                    }
                    if (allTagged) {
                        if (++cleanRounds >= 5) return;
                    } else {
                        cleanRounds = 0;
                    }
                    //noinspection BusyWait
                    Thread.sleep(250);
                }
            } catch (Throwable t) {
                log("tagEarly failed: " + t);
            }
        }, "sbx-tag-early").start();
    }

    /**
     * Loads a terminated extension service back into the runtime.
     *
     * SIX terminates idle extension services and, while one is terminated, Chromium refuses
     * top-level navigation to its chrome-extension:// pages with ERR_BLOCKED_BY_CLIENT
     * ("... is blocked / This page has been blocked by Chromium"). Samsung only revives as
     * part of handling such a navigation, which happens after the check that rejects it, so
     * the page never loads. Reviving ahead of the navigation is what makes options pages
     * open reliably - including Samsung's own bundled extensions, which fail the same way.
     */
    public static boolean revive(String extId) {
        if (!helperReady() || !runtimeReady()) return false;
        return onMain(() -> {
            try {
                Object loader = loader();
                if (loader == null) return false;
                Method m = loader.getClass().getMethod(
                        "reviveTerminatedExtIfExist", String.class);
                Object r = m.invoke(loader, extId);
                log("revive " + extId.substring(0, 5) + " -> " + r);
                return r instanceof Boolean && (Boolean) r;
            } catch (Throwable t) {
                log("revive failed: " + t);
                return false;
            }
        });
    }

    /**
     * Opens a URL in a new tab of an already-running browser window, without an Intent.
     *
     * Navigating to a chrome-extension:// page through an explicit-activity Intent is
     * rejected by this runtime: the renderer commits ERR_BLOCKED_BY_CLIENT and Chromium
     * shows "This page has been blocked by Chromium". The same URL loaded from the browser's
     * own tab API works, so the options page has to be opened in-process.
     *
     * Returns true when the URL was handed to a live tab.
     */
    public static boolean openInApp(Activity activity, String url) {
        return openInTab(activity, url, false);
    }

    /**
     * Opens a URL in a new tab of the browser window owning the given activity.
     *
     * Settings pages belong in their own tab so the page the user came from stays loaded;
     * with {@code newTab} false the current tab is reused instead.
     */
    public static boolean openInTab(Activity activity, String url, boolean newTab) {
        if (activity == null || url == null || url.isEmpty()) return false;
        return onMain(() -> {
            try {
                if (newTab) {
                    Object tab = createTab(activity);
                    if (tab == null) {
                        log("openInTab: could not create tab");
                        return false;
                    }
                    // Creating a tab does not select it, so the details screen would keep the
                    // foreground; select it before loading so the page is actually shown.
                    selectTab(activity, tab);
                    Method loadUrl = tab.getClass().getMethod("loadUrl", String.class, int.class);
                    loadUrl.invoke(tab, url, 0);
                    log("openInTab(new) " + url);
                    return true;
                }
                Method getTab = activity.getClass().getMethod("getCurrentTab");
                Object tab = getTab.invoke(activity);
                if (tab == null) {
                    log("openInTab: no current tab");
                    return false;
                }
                Method loadUrl = tab.getClass().getMethod("loadUrl", String.class, int.class);
                loadUrl.invoke(tab, url, 0);
                log("openInTab " + url);
                return true;
            } catch (Throwable t) {
                log("openInTab failed: " + t);
                return false;
            }
        });
    }

    /**
 * Brings a freshly created tab to the foreground.
 *
 * TabManager.createNewTab only inserts the tab; the UI keeps showing whatever was current
 * until the tab model selects it. setCurrentTab(tab) is what Samsung's own new-tab flow
 * calls; the index lookup below is only a fallback - its index did not match the tab model
 * on device (the options tab stayed in the background). Failures are ignored - the tab is
 * already open and the caller can still load into it.
 */
    static boolean isSecretMode(Activity activity) {
        if (activity == null) return false;
        try {
            Class<?> smm = Class.forName(
                    "com.sec.android.app.sbrowser.secret_mode.SecretModeManager");
            Object res = smm.getMethod("isSecretModeEnabled", Activity.class)
                    .invoke(null, activity);
            return Boolean.TRUE.equals(res);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void selectTab(Activity activity, Object tab) {
        boolean secret = isSecretMode(activity);
        try {
            Object manager = activity.getClass().getMethod("getTabManager").invoke(activity);
            if (manager == null) return;
            for (Method m : manager.getClass().getMethods()) {
                if (!"setCurrentTab".equals(m.getName()) || m.getParameterTypes().length != 1
                        || !m.getParameterTypes()[0].isInstance(tab)) continue;
                m.invoke(manager, tab);
                log("selectTab via setCurrentTab");
                return;
            }
            Method getTabList = manager.getClass().getMethod("getTabList", boolean.class);
            Object list = getTabList.invoke(manager, secret);
            if (!(list instanceof List)) return;
            Object tabId = tab.getClass().getMethod("getTabId").invoke(tab);
            int index = -1;
            List<?> tabs = (List<?>) list;
            for (int i = 0; i < tabs.size(); i++) {
                Object candidate = tabs.get(i);
                if (candidate == null) continue;
                Object candidateId = candidate.getClass().getMethod("getTabId").invoke(candidate);
                if (candidateId instanceof Integer && tabId instanceof Integer
                        && (Integer) candidateId == (Integer) tabId) {
                    index = i;
                    break;
                }
            }
            if (index < 0) return;
            manager.getClass()
                    .getMethod("setCurrentIndex", boolean.class, int.class)
                    .invoke(manager, secret, index);
            log("selectTab index " + index);
        } catch (Throwable t) {
            log("selectTab failed: " + t);
        }
    }

    /**
     * Creates a tab through the browser's own tab manager, or null when unavailable.
     *
     * TabLaunchType is an enum the runtime only constructs through its own factory, so the
     * constant is resolved reflectively and its single-argument createNewTab() is used.
     */
    private static Object createTab(Activity activity) {
        try {
            Object manager = activity.getClass().getMethod("getTabManager").invoke(activity);
            if (manager == null) return null;
            Class<?> launchType = Class.forName(
                    "com.sec.android.app.sbrowser.common.model.sbrowser_tab.TabLaunchType");
            Object fromLink = null;
            for (Object constant : launchType.getEnumConstants()) {
                if ("FROM_LINK".equals(constant.toString())) {
                    fromLink = constant;
                    break;
                }
            }
            if (fromLink == null) return null;
            Method create = manager.getClass().getMethod(
                    "createNewTab", launchType, boolean.class);
            return create.invoke(manager, fromLink, isSecretMode(activity));
        } catch (Throwable t) {
            log("createTab failed: " + t);
            return null;
        }
    }

    private static final Set<Object> RETRIED_OPTIONS = Collections.newSetFromMap(new WeakHashMap<>());

    // A restored options tab can commit ERR_BLOCKED_BY_CLIENT before SIX finishes loading.
    public static void retryRestoredOptions(Object tab, boolean mainFrame, int error, String url) {
        if (!mainFrame || error != -20 || url == null || !url.startsWith("chrome-extension://")) return;
        MAIN_HANDLER.post(() -> {
            try {
                Class<?> type = tab.getClass();
                String launch = String.valueOf(type.getMethod("getTabLaunchType").invoke(tab));
                if (!launch.startsWith("FROM_RESTORE_") || RETRIED_OPTIONS.contains(tab)
                        || (boolean) type.getMethod("isClosed").invoke(tab)
                        || (boolean) type.getMethod("isIncognito").invoke(tab)
                        || !(boolean) type.getMethod("isErrorPage").invoke(tab)
                        || !url.equals(type.getMethod("getUrl").invoke(tab))) return;

                Uri page = Uri.parse(url);
                String id = page.getHost();
                if (id == null || !id.matches("[a-p]{32}") || !isEnabled(id)
                        || !page.buildUpon().fragment(null).build().toString().equals(optionPage(id))) return;

                RETRIED_OPTIONS.add(tab);
                revive(id);
                type.getMethod("reload").invoke(tab);
                log("Retried restored extension options");
            } catch (ReflectiveOperationException e) {
                log("Restored options reload failed: " + e);
            }
        });
    }

    /**
     * Opens an extension's settings page from the "Add-on settings" row, in-process.
     *
     * The row's click handler builds an explicit-activity Intent carrying the options URL and
     * starts the browser with it. This runtime rejects that navigation - the renderer commits
     * ERR_BLOCKED_BY_CLIENT and Chromium shows "This page has been blocked by Chromium" - while
     * the identical URL loaded through the browser's own tab API works. The extension id is read
     * from the fragment the handler is bound to, so no scratch registers are needed at the call
     * site.
     *
     * Returns false when the page could not be opened, letting the caller run its original code.
     */
    public static boolean openOptionsPage(Object listener) {
        if (listener == null) return false;
        try {
            Object fragment = field(listener, "this$0");
            if (fragment == null) return false;
            Object extId = field(fragment, "mExtId");
            if (!(extId instanceof String) || ((String) extId).isEmpty()) return false;
            Object activity = fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (!(activity instanceof Activity)) return false;
            Activity host = (Activity) activity;
            // The row lives in Samsung's own ExtensionsActivity, not in the browser; the tab API
            // exists on the browser window that owns it.
            Activity browser = browserWindow(host);
            if (browser == null) return false;
            // While the extension's service is terminated Chromium refuses top-level
            // chrome-extension:// navigations (ERR_BLOCKED_BY_CLIENT); the extensions page's
            // own openOptions revives first for the same reason.
            revive((String) extId);
            boolean opened = openInTab(browser, optionPage((String) extId), true);
            // The new tab is created in the browser window, which sits in the SAME task behind
            // ExtensionsActivity: finishing the details screen only reveals the Add-ons list,
            // never the browser (verified on device — the tab existed with the dashboard loaded
            // while the screen still showed the list). Samsung's original handler got the
            // browser to the front for free from startActivity(); with the in-process tab API we
            // have to move the task's browser activity forward ourselves. Finishing first is not
            // enough, and REORDER_TO_FRONT on the browser stacks it above the (finishing)
            // details activity, so the options page is what the user sees.
            if (opened) {
                bringToFront(browser);
                if (!host.isFinishing()) host.finish();
            }
            return opened;
        } catch (Throwable t) {
            log("openOptionsPage failed: " + t);
            return false;
        }
    }

    /** Reads a declared field from an instance or any of its superclasses. */
    private static Object field(Object target, String name) {
        Class<?> type = target.getClass();
        while (type != null) {
            try {
                java.lang.reflect.Field f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            } catch (Throwable t) {
                log("field " + name + " failed: " + t);
                return null;
            }
        }
        return null;
    }

    /**
     * The browser window that owns the given activity, or null when none is reachable.
     *
     * Multi-instance windows keep their own activity instance, so the caller is not the
     * browser itself; Samsung resolves the owner through MultiInstanceUtil, which we call
     * directly with the activity's own window id.
     */
    public static Activity browserWindow(Activity activity) {
        if (activity == null) return null;
        try {
            Class<?> util = Class.forName(
                    "com.sec.android.app.sbrowser.multi_instance.MultiInstanceUtil");
            Method m = util.getMethod("getOwnerMainActivity", Activity.class, String.class);
            Object owner = m.invoke(null, activity, activityId(activity));
            if (owner instanceof Activity) return (Activity) owner;
        } catch (Throwable t) {
            log("browserWindow failed: " + t);
        }
        return null;
    }

    /**
     * Brings a browser window's activity to the front of its task.
     *
     * Sub-screens (Add-ons details) launch into the browser's task and stack on top of it,
     * so a tab created through the browser's own API opens out of sight until the task's
     * browser activity is moved forward. An intent with FLAG_ACTIVITY_REORDER_TO_FRONT does
     * exactly that for an activity already in the task: the instance is brought to the
     * front without being recreated (singleTop/default launchMode both route it to
     * onNewIntent, and an empty intent is a no-op there — verified against
     * SBrowserMainActivity.onNewIntent, which only forwards to MainView). The finished
     * details activity above is torn down and the browser becomes the visible screen.
     */
    public static void bringToFront(Activity activity) {
        if (activity == null) return;
        try {
            Intent intent = new Intent();
            intent.setClassName(activity, activity.getClass().getName());
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            activity.startActivity(intent);
            log("bringToFront " + activity.getClass().getSimpleName());
        } catch (Throwable t) {
            log("bringToFront failed: " + t);
        }
    }

    /** Starts a browser window on the given URL; used when no window exists yet. */
    public static boolean launchBrowserWindow(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setClassName(context, "com.sec.android.app.sbrowser.SBrowserMainActivity");
            intent.putExtra("create_new_tab", true);
            intent.putExtra("com.android.browser.application_id",
                    context.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Throwable t) {
            log("launchBrowserWindow failed: " + t);
            return false;
        }
    }

    /** The multi-instance window id of an activity, or null when it has none. */
    private static String activityId(Activity activity) {
        try {
            Method m = activity.getClass().getMethod("getMainActivityId");
            Object id = m.invoke(activity);
            if (id instanceof String) return (String) id;
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Fragment-friendly wrapper for {@link #revive(String)}.
     *
     * Reads the extension id from the caller's own field, so the injected call site needs no
     * scratch registers (clobbering one would corrupt the surrounding code).
     */
    public static void reviveFor(Object holder) {
        if (holder == null) return;
        try {
            java.lang.reflect.Field f = null;
            for (Class<?> c = holder.getClass(); c != null && f == null; c = c.getSuperclass()) {
                try {
                    f = c.getDeclaredField("mExtId");
                } catch (NoSuchFieldException ignored) {
                }
            }
            if (f == null) return;
            f.setAccessible(true);
            Object id = f.get(holder);
            if (id instanceof String) revive((String) id);
        } catch (Throwable t) {
            log("reviveFor failed: " + t);
        }
    }

    /**
     * Restarts Samsung Internet so settings that only apply at startup (profile prefs:
     * user scripts, file and site access) take effect. {@link SbxRestartActivity}, in its
     * own process, waits for this process to exit and launches the browser again; the
     * new process's boot provider writes the prefs before the profile loads. Tabs come
     * back through the browser's normal session restore.
     */
    public static void restartBrowser(Activity activity) {
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            try {
                log("restarting the browser");
                activity.startActivity(new Intent(activity, SbxRestartActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .putExtra(SbxRestartActivity.EXTRA_PID, android.os.Process.myPid()));
                activity.finishAffinity();
                MAIN_HANDLER.postDelayed(() -> {
                    android.os.Process.killProcess(android.os.Process.myPid());
                    System.exit(0);
                }, 400);
            } catch (Throwable t) {
                log("restart failed: " + t);
            }
        });
    }

    /**
     * Boot reconcile. CRX extensions are not persisted by the native runtime across launches
     * (Samsung's own bundled CRXs are re-installed on every start the same way), so each
     * registry entry is revived if the runtime still knows it, installed if not, then enabled.
     */
    public static void reconcile(final Context context) {
        tagEarly(context);
        new Thread(() -> {
            try {
                // Wait on the safe helper flag first; runtimeReady() constructs the loader
                // singleton, which must not happen before the browser process is up. Slow
                // devices can take minutes to finish browser startup, and giving up early
                // means the extension is missing for the whole session. The process can also
                // start with no window at all (provider, broadcast, install) and only get its
                // first browser activity much later, so keep waiting, just less often.
                for (int i = 0; !helperReady(); i++) {
                    if (i == 480) log("reconcile: helper not ready yet, still waiting");
                    //noinspection BusyWait
                    Thread.sleep(i < 480 ? 500 : 5000);
                }
                for (int i = 0; i < 120 && !runtimeReady(); i++) {
                    //noinspection BusyWait
                    Thread.sleep(500);
                }
                if (!runtimeReady()) {
                    log("reconcile: runtime not ready, giving up");
                    return;
                }
                sweepStaging(context);
                // The native registry can come up empty on a cold start ("No extensions
                // were retrieved") and fill in later. Built-in default_ext entries are
                // always registered, so an empty list means "not loaded yet"; reinstalling
                // then reset every sideloaded extension's prefs (the userScripts grant).
                // Wait for the registry to fill, and give extensions the profile still
                // records as installed a longer grace period before reinstalling them.
                java.util.Set<String> persisted = SbxPrefs.persistedExtensions(context);
                for (int i = 0; i < 120 && registryEmpty(); i++) {
                    if (i == 0) log("reconcile: native registry empty, waiting");
                    //noinspection BusyWait
                    Thread.sleep(500);
                }
                org.json.JSONArray ids = SbxStore.ids(context);
                for (int i = 0; i < ids.length(); i++) {
                    String id = ids.optString(i);
                    JSONObject entry = SbxStore.entry(context, id);
                    if (entry == null) continue;
                    boolean wantEnabled = entry.optBoolean("enabled", true);

                    // Already known to the runtime - just sync state. The native profile is
                    // read asynchronously at startup, so an extension that IS installed can
                    // briefly look absent; probe before concluding it is gone, otherwise
                    // every launch reinstalls it.
                    if (awaitInstalled(id, persisted.contains(id) ? 120 : 20)) {
                        tagAsCrxOnly(id);
                        if (wantEnabled && !isEnabled(id)) {
                            enableWithRetry(id);
                        }
                        continue;
                    }

                    File crx = SbxStore.crxFile(context, id);
                    if (!crx.isFile()) {
                        File parent = crx.getParentFile();
                        String[] siblings = parent != null ? parent.list() : null;
                        log("reconcile: missing crx for " + id.substring(0, 5)
                                + " path=" + crx.getAbsolutePath()
                                + " parentDir=" + (parent != null && parent.isDirectory())
                                + " siblings=" + (siblings == null ? -1 : siblings.length));
                        continue;
                    }
                    log("reconcile: installing " + id.substring(0, 5)
                            + (persisted.contains(id) ? " (in profile, never loaded)" : ""));
                    if (install(id, crx.getAbsolutePath())) {
                        finalizeInstall(id, wantEnabled);
                    }
                }
            } catch (Throwable t) {
                log("reconcile failed: " + t);
            }
        }, "sbx-reconcile").start();
    }

    /**
     * True when the runtime already has the extension, waiting briefly for the native
     * profile to finish loading first.
     *
     * At process start the extension list is populated asynchronously, so a single probe
     * can report a persisted extension as absent and trigger a pointless reinstall.
     */
    private static boolean awaitInstalled(String extId, int probes) {
        for (int i = 0; i < probes; i++) {
            if (isInstalled(extId)) return true;
            try {
                //noinspection BusyWait
                Thread.sleep(500);
            } catch (InterruptedException e) {
                return isInstalled(extId);
            }
        }
        return false;
    }

    /** True while the native registry lists no extension at all (not even built-ins). */
    private static boolean registryEmpty() {
        org.json.JSONArray list = nativeExtensions();
        return list == null || list.length() == 0;
    }

    /**
     * Completes an asynchronous install: waits for the native runtime to register the
     * extension, tags it as a package-less CRX, then enables it.
     *
     * Runs on its own thread because the native install finishes after {@link #install}
     * returns, and the tag is what keeps Samsung from uninstalling the extension at the
     * next launch (and keeps the Add-ons switch usable). Never blocks the caller.
     */
    /**
     * Enables an extension and retries until the state reads back enabled.
     *
     * A freshly registered extension is not loadable yet, and a changeExtensionStatus
     * issued in that window is silently ignored (observed: setEnabled logged with no
     * exception, the page toggle stayed OFF; the same call a minute later worked). Used
     * by finalizeInstall and reconcile, which both enable right after a native install.
     */
    private static void enableWithRetry(String extId) {
        log("finalize: enabling " + extId.substring(0, 5));
        int confirmed = 0;
        for (int i = 0; i < 30 && confirmed < 2; i++) {
            setEnabled(extId, true);
            //noinspection BusyWait
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                return;
            }
            // The enable cycles the extension through unload→reload, so a single
            // enabled read can land in the transient window; require two in a row.
            confirmed = isEnabled(extId) ? confirmed + 1 : 0;
        }
        if (confirmed < 2) {
            log("finalize: " + extId.substring(0, 5) + " did not enable in 30 s");
        }
    }

    /**
     * The tag+enable half of {@link #finalizeInstall}, on the calling thread.
     *
     * The installer task thread calls this so its task only reports "done" after the
     * extension is tagged and enabled; the page's poll then re-renders with the real
     * toggle state instead of the transient OFF it reads while the enable is still in
     * flight (the enable itself cycles the extension through unload→reload, so any
     * earlier read can catch the unloaded window). Must NOT run on the UI thread.
     */
    static boolean finalizeNow(String extId, boolean enable) {
        try {
            // A reinstall over an existing extension leaves the OLD registration
            // visible while the new CRX is still being installed natively, so a plain
            // "is it installed" probe returns immediately and the tag/enable lands
            // before the runtime resets the state (observed as the extension reverting
            // to 3rd_party and OFF). Wait for the reported version to stay unchanged
            // across consecutive probes, which means the install has settled.
            String stable = null;
            int steady = 0;
            for (int i = 0; i < 80 && steady < 3; i++) {
                String version = installedVersion(extId);
                if (version != null && version.equals(stable)) {
                    steady++;
                } else {
                    stable = version;
                    steady = 0;
                }
                //noinspection BusyWait
                Thread.sleep(250);
            }
            if (!isInstalled(extId)) {
                log("finalize: " + extId.substring(0, 5) + " never registered");
                return false;
            }
            tagAsCrxOnly(extId);
            if (enable && !isEnabled(extId)) {
                enableWithRetry(extId);
            }
            return true;
        } catch (Throwable t) {
            log("finalize failed: " + t);
            return false;
        }
    }

    public static void finalizeInstall(final String extId, final boolean enable) {
        new Thread(() -> {
            if (!finalizeNow(extId, enable)) {
                // The originating task already reported done (the native install call
                // itself succeeded); surface the async refusal so the page's poll
                // shows it instead of a stale "Extension installed" toast.
                SbxInstaller.reportFailure("install", "The extension was installed but "
                        + "the browser could not load it. Check the manifest and try "
                        + "restarting Samsung Browser.");
            }
        }, "sbx-finalize").start();
    }

    /**
     * Marks the extension as a CRX-only (package-less) extension in Samsung's SIX store.
     *
     * Without this the Add-ons screen treats it as a broken third-party package: the row's
     * switch is greyed out and flipped off, and the updater schedules it for removal at boot.
     * "web_store" is the source Samsung itself assigns to sideloaded CRX extensions.
     */
    public static void tagAsCrxOnly(String extId) {
        if (!helperReady()) return;
        onMain(() -> {
            try {
                Object util = util();
                if (util == null) return false;
                String current = installSource(extId);
                if ("web_store".equals(current) || "web_store_from_six".equals(current)
                        || "default_ext".equals(current) || "default_ext_from_six".equals(current)) {
                    return false;
                }
                Method m = UTIL_METHOD_CACHE.get("setInstallSource");
                if (m == null) {
                    m = util.getClass().getMethod("setInstallSource", String.class, String.class);
                    UTIL_METHOD_CACHE.putIfAbsent("setInstallSource", m);
                }
                m.invoke(util, extId, "web_store");
                log("tagAsCrxOnly " + extId.substring(0, Math.min(5, extId.length())) + " (was " + current + ")");
                SbxInitProvider.BOOT_EXECUTOR.execute(() -> syncStoredSource(extId));
                return true;
            } catch (Throwable t) {
                log("tagAsCrxOnly failed: " + t);
                return false;
            }
        });
    }

    private static volatile Object loader;
    private static volatile Object util;

    private static Object loader() {
        Object o = loader;
        if (o == null) loader = o = singleton(LOADER);
        return o;
    }

    private static Object util() {
        Object o = util;
        if (o == null) util = o = singleton(UTIL);
        return o;
    }

    /**
     * A SIX bridge's getInstance(), always called on the UI thread: the first call
     * constructs the singleton, whose native init CHECKs thread affinity, so a background
     * caller winning the race against the browser's own first call killed it with SIGTRAP.
     */
    private static Object singleton(String className) {
        java.util.concurrent.Callable<Object> get =
                () -> Class.forName(className).getMethod("getInstance").invoke(null);
        try {
            if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
                return get.call();
            }
            java.util.concurrent.FutureTask<Object> task = new java.util.concurrent.FutureTask<>(get);
            MAIN_HANDLER.post(task);
            return task.get(15, java.util.concurrent.TimeUnit.SECONDS);
        } catch (Throwable t) {
            return null;
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, Method> UTIL_METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean utilBool(String method, String extId) {
        if (!helperReady()) return false;
        try {
            Object util = util();
            if (util == null) return false;
            Method m = UTIL_METHOD_CACHE.get(method);
            if (m == null) {
                m = util.getClass().getMethod(method, String.class);
                UTIL_METHOD_CACHE.putIfAbsent(method, m);
            }
            Object r = m.invoke(util, extId);
            return r instanceof Boolean && (Boolean) r;
        } catch (Throwable t) {
            return false;
        }
    }

    private static String utilString(String method, String extId) {
        if (!helperReady()) return null;
        try {
            Object util = util();
            if (util == null) return null;
            Method m = UTIL_METHOD_CACHE.get(method);
            if (m == null) {
                m = util.getClass().getMethod(method, String.class);
                UTIL_METHOD_CACHE.putIfAbsent(method, m);
            }
            Object r = m.invoke(util, extId);
            return r instanceof String ? (String) r : null;
        } catch (Throwable t) {
            return null;
        }
    }
}
