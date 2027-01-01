package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * Renders the {@code internet://extensions} page inside the tab that navigated to it.
 *
 * This build ships no extensions WebUI (no extensions-manager resources in the pak or
 * libterrace.so), so the browser cannot render the URL itself. Instead the page HTML is
 * committed with {@code Terrace.loadDataWithBaseURL(base, html, historyUrl)} - the same
 * call Reader mode uses to show its HTML under the article's URL - with both URLs set to
 * the extensions page, so the address bar and history keep {@code internet://extensions}.
 * No HTTP server and no loopback origin are involved.
 *
 * The page talks to Java through a Chromium Java bridge object ({@link Bridge}) added to
 * the tab's WebContents before the load, so the new document gets it as
 * {@code window.sbxExtensions}. Bridge objects outlive the document - any later page in
 * the same tab can see the name - so every method requires a random token baked into the
 * page HTML; other documents cannot read it and get {@code {"error":"token"}}. The token
 * is generated once per install and persisted, because session restore and back/forward
 * replay stored copies of the page HTML: a per-load token would orphan them.
 *
 * Session restore also replays the page without Terrace.loadUrl, so no bridge exists in a
 * restored tab. {@link SbxExtensionsPage#onPageFinished} (hooked into
 * Terrace.didFinishLoad) adds it and reloads the document once; the restored page cannot
 * recover itself, because the renderer blocks a data document from navigating to an
 * internet:// URL.
 *
 * The bridge is registered without a required annotation: methods must otherwise carry
 * Samsung's {@code com.sec.terrace.browser.JavascriptInterface}, which the extension
 * cannot reference at compile time. Chromium still blocks {@code getClass()}, and the
 * only public methods are the token-checked ones below.
 */
final class SbxPageBridge {
    static final String JS_NAME = "sbxExtensions";
    private static final SecureRandom RANDOM = new SecureRandom();
    /** Terraces whose WebContents already carry the bridge (weak: tabs come and go). */
    private static final java.util.Map<Object, Boolean> BRIDGED =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private static volatile boolean anyBridged;
    private static volatile String token;
    private static volatile Boolean cachedDevMode;
    private static volatile Method mTerraceGetWebContents;
    private static volatile Method mInjectorFromWebContents;
    private static volatile Method mInjectorAddInterface;
    private static volatile Method mInjectorRemoveInterface;
    /** Last render per Terrace: {uptime ms, route}. */
    private static final java.util.Map<Object, Object[]> LAST_LOAD =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private SbxPageBridge() { }

    /**
     * Loads the extensions page into the given Terrace. Must run on the UI thread (it is
     * called from inside Terrace.loadUrl). Returns false when the Terrace cannot take it,
     * letting the original navigation proceed.
     */
    static boolean load(Object terrace, Context context, String pageUrl, String route) {
        try {
            // An outside VIEW intent reaches the tab twice within milliseconds (Terrace.loadUrl
            // and the navigation re-issued by shouldIgnoreNavigation). Two back-to-back
            // loadDataWithBaseURL calls left two history entries, which on a recreated
            // activity committed as bare data: URLs (address bar "data:text/html...").
            long now = android.os.SystemClock.uptimeMillis();
            Object[] last = LAST_LOAD.get(terrace);
            if (last != null && route.equals(last[1]) && now - (Long) last[0] < 1000) {
                SbxManager.log("page: duplicate load of " + pageUrl + " skipped");
                return true;
            }
            LAST_LOAD.put(terrace, new Object[]{now, route});
            String token = token(context);
            if (!addBridge(terrace, context, token)) return false;
            terrace.getClass()
                    .getMethod("loadDataWithBaseURL", String.class, String.class, String.class)
                    .invoke(terrace, pageUrl, page(token, route), pageUrl);
            SbxManager.log("page: rendered " + pageUrl);
            return true;
        } catch (Throwable t) {
            SbxManager.log("page: render failed: " + t);
            return false;
        }
    }

    /**
     * Repairs a page committed without the bridge (session restore): adds the bridge and
     * reloads, so the stored document runs again with {@code window.sbxExtensions}. A
     * Terrace that already has the bridge is left alone, which also ends the reload.
     */
    static void repair(Object terrace, Context context) {
        if (BRIDGED.containsKey(terrace)) return;
        try {
            if (!addBridge(terrace, context, token(context))) return;
            terrace.getClass().getMethod("reload").invoke(terrace);
            SbxManager.log("page: restored tab repaired");
        } catch (Throwable t) {
            SbxManager.log("page: repair failed: " + t);
        }
    }

    /** Terraces whose restored data: copy of the page was already rendered again. */
    private static final java.util.Map<Object, Boolean> RERENDERED =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /**
     * True when a data: URL is a copy of this page: it embeds the install's random
     * 32-hex-digit token, which hex never needs percent-encoding for.
     */
    static boolean isOwnDataUrl(Context context, String url) {
        if (url == null || !url.startsWith("data:text/html")) return false;
        String tok = token(context);
        return tok.length() == 32 && url.contains(tok);
    }

    /**
     * Renders the page again under its own URL in a Terrace that restored a data: copy of
     * it. Done once per Terrace: a later return to the data: entry (back) keeps the
     * existing bridge rather than pushing yet another entry.
     */
    static void rerender(Object terrace, Context context, String pageUrl) {
        if (RERENDERED.put(terrace, Boolean.TRUE) != null) {
            repair(terrace, context);
            return;
        }
        SbxManager.log("page: restored data: copy, rendering again");
        if (!load(terrace, context, pageUrl, "")) repair(terrace, context);
    }

    private static boolean addBridge(Object terrace, Context context, String token)
            throws Exception {
        Object injector = injectorFor(terrace);
        if (injector == null) {
            SbxManager.log("page: no web contents");
            return false;
        }
        Method add = mInjectorAddInterface;
        if (add == null) {
            add = injector.getClass().getMethod("addPossiblyUnsafeInterface",
                    Object.class, String.class, Class.class);
            mInjectorAddInterface = add;
        }
        add.invoke(injector, new Bridge(context.getApplicationContext(), token), JS_NAME,
                android.webkit.JavascriptInterface.class);
        BRIDGED.put(terrace, Boolean.TRUE);
        anyBridged = true;
        return true;
    }

    /**
     * Removes {@code window.sbxExtensions} when a bridged tab navigates away from the
     * extensions page so untrusted websites never see the bridge object.
     */
    static void detachIfBridged(Object terrace) {
        if (!anyBridged || terrace == null) return;
        if (BRIDGED.remove(terrace) == null) return;
        try {
            Object injector = injectorFor(terrace);
            if (injector == null) return;
            Method remove = mInjectorRemoveInterface;
            if (remove == null) {
                remove = injector.getClass().getMethod("removeInterface", String.class);
                mInjectorRemoveInterface = remove;
            }
            remove.invoke(injector, JS_NAME);
        } catch (Throwable ignored) {
        }
    }

    private static Object injectorFor(Object terrace) throws Exception {
        Method getWc = mTerraceGetWebContents;
        if (getWc == null) {
            getWc = terrace.getClass().getMethod("getWebContents");
            mTerraceGetWebContents = getWc;
        }
        Object webContents = getWc.invoke(terrace);
        if (webContents == null) return null;
        Method fromWc = mInjectorFromWebContents;
        if (fromWc == null) {
            Class<?> wcClass = Class.forName("org.chromium.content_public.browser.WebContents");
            Class<?> injectorClass =
                    Class.forName("org.chromium.content_public.browser.JavascriptInjector");
            fromWc = injectorClass.getMethod("fromWebContents", wcClass);
            mInjectorFromWebContents = fromWc;
        }
        return fromWc.invoke(null, webContents);
    }

    /** The install's page token, created on first use and kept in the extension store. */
    private static String token(Context context) {
        String t = token;
        if (t != null) return t;
        synchronized (SbxPageBridge.class) {
            if (token != null) return token;
            java.io.File f = new java.io.File(SbxStore.dir(context), "page.token");
            try {
                if (f.isFile()) {
                    byte[] raw = java.nio.file.Files.readAllBytes(f.toPath());
                    String stored = new String(raw, StandardCharsets.US_ASCII).trim();
                    if (stored.matches("[0-9a-f]{32}")) return token = stored;
                }
            } catch (Throwable ignored) {
            }
            byte[] bytes = new byte[16];
            RANDOM.nextBytes(bytes);
            StringBuilder sb = new StringBuilder(32);
            for (byte b : bytes) sb.append(String.format("%02x", b & 0xff));
            token = sb.toString();
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                out.write(token.getBytes(StandardCharsets.US_ASCII));
            } catch (Throwable tErr) {
                SbxManager.log("page: token not persisted: " + tErr);
            }
            return token;
        }
    }

    /** The install's developer-mode switch on the page (page state only, see setDevMode). */
    private static File pageState(Context context) {
        return new File(SbxStore.dir(context), "page.json");
    }

    static synchronized boolean devMode(Context context) {
        Boolean cached = cachedDevMode;
        if (cached != null) return cached;
        try {
            File f = pageState(context);
            if (!f.isFile()) {
                cachedDevMode = Boolean.TRUE;
                return true;
            }
            byte[] raw = java.nio.file.Files.readAllBytes(f.toPath());
            boolean on = new JSONObject(new String(raw, StandardCharsets.UTF_8))
                    .optBoolean("devMode", true);
            cachedDevMode = on;
            return on;
        } catch (Throwable t) {
            return false;
        }
    }

    // This page setting is separate from Chromium's userScripts grant.
    private static synchronized boolean setDevMode(Context context, boolean on) {
        try {
            File f = pageState(context);
            File tmp = new File(f.getParentFile(), "page.json.tmp");
            byte[] data = new JSONObject().put("devMode", on).toString()
                    .getBytes(StandardCharsets.UTF_8);
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(tmp)) {
                out.write(data);
            }
            if (!tmp.renameTo(f)) {
                try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                    out.write(data);
                }
                tmp.delete();
            }
            cachedDevMode = on;
            if (on) SbxDevTools.Errors.watch(context);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * The object exposed to the page. Chromium calls these on its Java bridge thread;
     * mutations go through {@link SbxManager}, which marshals native work onto the UI
     * thread, and long work (downloads, builds, updates) runs as {@link SbxInstaller}
     * tasks the page polls. Every method returns a JSON string.
     */
    static final class Bridge {
        private final Context context;
        private final byte[] tokenBytes;

        Bridge(Context context, String token) {
            this.context = context;
            this.tokenBytes = token.getBytes(StandardCharsets.US_ASCII);
        }

        private boolean validToken(String t) {
            return t != null && MessageDigest.isEqual(this.tokenBytes, t.getBytes(StandardCharsets.US_ASCII));
        }

        /**
         * Everything the list view needs: our registry extensions (sideloaded, Web Store,
         * unpacked) followed by the ones Samsung installed itself, as the runtime reports
         * them.
         */
        @android.webkit.JavascriptInterface
        public String state(String token) {
            if (!validToken(token)) return denied();
            try {
                boolean ready = SbxManager.helperReady() && SbxManager.runtimeReady();
                JSONArray list = new JSONArray();
                java.util.Set<String> listed = new java.util.HashSet<>();
                JSONArray ids = SbxStore.ids(context);
                for (int i = 0; i < ids.length(); i++) {
                    String id = ids.optString(i);
                    JSONObject entry = SbxStore.entry(context, id);
                    if (entry == null || !entry.has("name")) continue;
                    JSONObject info = SbxExtensionInfo.get(context, id);
                    JSONObject item = item(id, info != null ? info.optString("name")
                            : entry.optString("name", id), ready);
                    String version = ready ? SbxManager.installedVersion(id) : null;
                    item.put("version", version != null && !version.isEmpty() ? version
                            : entry.optString("version", ""));
                    item.put("description", info != null ? info.optString("description") : "");
                    item.put("icon", info != null ? info.optString("icon") : "");
                    String source = entry.optString("source", SbxInstaller.SOURCE_FILE);
                    item.put("source", source);
                    item.put("removable", true);
                    if (!ready) item.put("enabled", entry.optBoolean("enabled", true));
                    list.put(item);
                    listed.add(id);
                }
                // Extensions the runtime has that our registry does not: Samsung's
                // bundled components (install source default_ext*, hidden from Samsung's
                // own Add-ons screen the way Chromium hides component extensions, so
                // only shown in developer mode and read-only), and anything installed
                // outside this page.
                boolean devMode = devMode(context);
                if (devMode) SbxDevTools.Errors.watch(context);
                JSONArray natives = ready ? SbxManager.nativeExtensions() : null;
                if (natives != null) {
                    for (int i = 0; i < natives.length(); i++) {
                        JSONObject n = natives.optJSONObject(i);
                        String id = n != null ? n.optString("id") : "";
                        if (id.isEmpty() || listed.contains(id)) continue;
                        boolean builtIn = isBuiltIn(id);
                        if (builtIn && !devMode) continue;
                        listed.add(id);
                        JSONObject item = item(id, n.optString("name", id), true);
                        item.put("version", n.optString("version"));
                        item.put("description", n.optString("description"));
                        item.put("icon", "");
                        item.put("source", builtIn ? "samsung" : "other");
                        item.put("removable", !builtIn);
                        item.put("locked", builtIn);
                        list.put(item);
                    }
                }
                boolean pending = false;
                for (int i = 0; i < list.length(); i++) {
                    JSONObject item = list.getJSONObject(i);
                    String id = item.getString("id");
                    item.put("errors", SbxDevTools.Errors.count(context, id));
                    pending |= SbxExtSettings.pendingRestart(context, id)
                            || SbxUserScripts.isAllowed(context, id) != SbxPrefs.readGrant(context, id);
                }
                return new JSONObject()
                        .put("ready", ready)
                        .put("devMode", devMode)
                        .put("restartNeeded", pending)
                        .put("extensions", list)
                        .put("tasks", SbxInstaller.tasks(Integer.MAX_VALUE))
                        .put("taskSeq", lastSeq())
                        .toString();
            } catch (Throwable t) {
                SbxManager.log("page state: " + t);
                return "{\"error\":\"state\"}";
            }
        }

        /** Samsung's bundled component extensions, which Samsung's own UI never lists. */
        private static boolean isBuiltIn(String id) {
            String source = SbxManager.installSource(id);
            return source != null && source.startsWith("default_ext");
        }

        private JSONObject item(String id, String name, boolean ready) throws Exception {
            JSONObject item = new JSONObject();
            item.put("id", id);
            item.put("name", name == null || name.isEmpty() ? id : name);
            boolean installed = ready && SbxManager.isInstalled(id);
            item.put("installed", installed);
            item.put("enabled", installed && SbxManager.isEnabled(id));
            String options = installed ? SbxManager.optionPage(id) : null;
            item.put("hasOptions", options != null && !options.isEmpty());
            item.put("incognitoAvailable", installed && SbxManager.canRunInSecretMode(id));
            item.put("incognito", installed && SbxManager.secretModeAllowed(id));
            item.put("userScripts", SbxUserScripts.isAllowed(context, id));
            item.put("userScriptsSupported", SbxUserScripts.supported(context, id));
            return item;
        }

        /** Manifest-derived details (permissions, hosts, commands, size, homepage). */
        @android.webkit.JavascriptInterface
        public String details(String token, String id) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            try {
                JSONObject info = SbxExtensionInfo.get(context, id);
                JSONObject out = info != null ? new JSONObject(info.toString()) : new JSONObject();
                out.remove("icon");
                out.put("id", id);
                // The runtime's permission messages: Chromium's own, already localized
                // warning lines ("Read your browsing history"), for installed extensions.
                java.util.List<String> warnings = SbxManager.isInstalled(id)
                        ? SbxManager.permissions(id) : null;
                if (warnings != null) out.put("warnings", new JSONArray(warnings));
                JSONObject entry = SbxStore.entry(context, id);
                String unpacked = entry != null ? entry.optString("unpackedUri", "") : "";
                if (!unpacked.isEmpty()) out.put("unpackedPath", treeLabel(unpacked));
                putAccess(out, id);
                String update = out.optString("updateUrl", "");
                out.put("fromStore", isCwsUpdateUrl(update));
                return out.toString();
            } catch (Throwable t) {
                SbxManager.log("page details: " + t);
                return "{\"error\":\"details\"}";
            }
        }

        @android.webkit.JavascriptInterface
        public String setEnabled(String token, String id, boolean on) {
            if (!validToken(token)) return denied();
            if (!validId(id) || isBuiltIn(id)) return badId();
            boolean done = SbxManager.setEnabled(id, on);
            JSONObject entry = SbxStore.entry(context, id);
            if (done && entry != null) {
                // The boot reconcile re-applies this, so the choice survives a restart.
                try {
                    entry.put("enabled", on);
                    SbxStore.put(context, id, entry);
                } catch (Exception ignored) {
                }
            }
            return ok(done);
        }

        @android.webkit.JavascriptInterface
        public String uninstall(String token, String id) {
            if (!validToken(token)) return denied();
            if (!validId(id) || isBuiltIn(id)) return badId();
            // An extension the runtime no longer has (failed install) is removed from the
            // registry anyway, or it would stay listed forever. Before the runtime is up
            // "not installed" means nothing, so nothing is removed then.
            if (!SbxManager.helperReady() || !SbxManager.runtimeReady()) return ok(false);
            if (!known(id) && !SbxManager.isInstalled(id)) return badId();
            boolean removed = !SbxManager.isInstalled(id) || SbxManager.uninstall(id);
            if (removed) {
                SbxUserScripts.forget(context, id);
                SbxExtSettings.forget(context, id);
                SbxDevTools.Errors.forget(context, id);
                SbxShortcuts.invalidate();
                SbxStore.remove(context, id);
                SbxExtensionInfo.invalidate(id);
                // The native uninstall is asynchronous; re-read the set once it has really
                // gone and push it, so a store page's button flips back to the add wording
                // without a reload (same as the store-page remove flow's post-wait
                // refreshInstalled - this route runs off any activity).
                new Thread(() -> {
                    for (int i = 0; i < 20 && SbxManager.isInstalled(id); i++) {
                        try { Thread.sleep(250); } catch (InterruptedException ignored) { return; }
                    }
                    SbxWebStore.refreshInstalled();
                }, "sbx-uninstall-push").start();
            }
            return ok(removed);
        }

        @android.webkit.JavascriptInterface
        public String setUserScripts(String token, String id, boolean on) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            // The grant is a pre-boot preference: it always applies at the next start.
            return SbxUserScripts.setAllowed(context, id, on)
                    ? "{\"ok\":true,\"restartNeeded\":true}" : ok(false);
        }

        @android.webkit.JavascriptInterface
        public String setIncognito(String token, String id, boolean on) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            if (!SbxManager.canRunInSecretMode(id)) return ok(false);
            return ok(SbxManager.setSecretModeAllowed(id, on)
                    && SbxManager.secretModeAllowed(id) == on);
        }

        /**
         * chrome://extensions "Reload": an unpacked extension is rebuilt from its folder
         * (picking up edits, like Chromium's load-unpacked reload); anything else is
         * reloaded by the runtime.
         */
        @android.webkit.JavascriptInterface
        public String reload(String token, String id) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            JSONObject entry = SbxStore.entry(context, id);
            if (entry != null && !entry.optString("unpackedUri", "").isEmpty()) {
                SbxInstaller.start("unpacked", "Reloading " + entry.optString("name"),
                        () -> SbxInstaller.reloadUnpacked(context, id));
                return ok(true);
            }
            return ok(SbxManager.reload(id));
        }

        /**
         * Developer-mode "Update": Web Store extensions are downloaded again and installed
         * when the store has a newer version, unpacked ones are rebuilt from their folders.
         */
        @android.webkit.JavascriptInterface
        public String updateAll(String token) {
            if (!validToken(token)) return denied();
            SbxInstaller.start("update", "Updating extensions", () -> {
                JSONArray ids = SbxStore.ids(context);
                int updated = 0;
                StringBuilder failed = new StringBuilder();
                for (int i = 0; i < ids.length(); i++) {
                    String id = ids.optString(i);
                    JSONObject entry = SbxStore.entry(context, id);
                    if (entry == null) continue;
                    try {
                        String source = entry.optString("source");
                        if (SbxInstaller.SOURCE_WEB_STORE.equals(source)) {
                            if (SbxInstaller.updateFromWebStore(context, id)) updated++;
                        } else if (SbxInstaller.SOURCE_UNPACKED.equals(source)) {
                            SbxInstaller.reloadUnpacked(context, id);
                            updated++;
                        }
                    } catch (Throwable t) {
                        failed.append(failed.length() == 0 ? "" : ", ")
                                .append(entry.optString("name", id));
                    }
                }
                if (failed.length() > 0) {
                    throw new IllegalStateException("could not update " + failed);
                }
                return updated == 0 ? "Extensions are up to date"
                        : updated + " extension(s) updated";
            });
            return ok(true);
        }

        @android.webkit.JavascriptInterface
        public String installWebStore(String token, String value) {
            if (!validToken(token)) return denied();
            final String id = SbxInstaller.extractCwsId(value);
            if (id == null) return badId();
            SbxInstaller.start("webstore", "Installing from Chrome Web Store",
                    () -> SbxInstaller.installFromWebStore(context, id));
            return ok(true);
        }

        /** Opens a system picker (install file, load unpacked, pack) over the browser. */
        @android.webkit.JavascriptInterface
        public String pick(String token, String mode) {
            if (!validToken(token)) return denied();
            if (!SbxPickerActivity.MODE_FILE.equals(mode)
                    && !SbxPickerActivity.MODE_FOLDER.equals(mode)
                    && !SbxPickerActivity.MODE_PACK.equals(mode)) {
                return "{\"error\":\"mode\"}";
            }
            Activity browser = SbxExtensionsPage.currentBrowser();
            if (browser == null) return ok(false);
            browser.runOnUiThread(() -> {
                try {
                    browser.startActivity(new Intent(browser, SbxPickerActivity.class)
                            .putExtra(SbxPickerActivity.EXTRA_MODE, mode));
                } catch (Throwable t) {
                    SbxManager.log("page pick: " + t);
                }
            });
            return ok(true);
        }

        @android.webkit.JavascriptInterface
        public String tasks(String token, int since) {
            if (!validToken(token)) return denied();
            try {
                return new JSONObject().put("tasks", SbxInstaller.tasks(since)).toString();
            } catch (Exception e) {
                return "{\"error\":\"tasks\"}";
            }
        }

        @android.webkit.JavascriptInterface
        public String theme(String token) {
            if (!validToken(token)) return denied();
            return "{\"dark\":" + darkTheme() + "}";
        }

        @android.webkit.JavascriptInterface
        public String setDevMode(String token, boolean on) {
            if (!validToken(token)) return denied();
            return ok(SbxPageBridge.setDevMode(context, on));
        }

        /**
         * Store install routing: shim (Java installer, default) vs native webstorePrivate
         * downloads. Native routing still completes the install in Java ({@link SbxNativeCompleter})
         * because the browser's own webstore install step is amputated; this only controls
         * which path the store page's button drives. Writing webstore.json is the only
         * way to flip it — there is no UI for it.
         */
        private static boolean isCwsUpdateUrl(String updateUrl) {
            if (updateUrl == null || updateUrl.isEmpty()) return false;
            try {
                android.net.Uri u = android.net.Uri.parse(updateUrl);
                if (!"https".equalsIgnoreCase(u.getScheme())) return false;
                String host = u.getHost();
                String path = u.getPath();
                return "clients2.google.com".equalsIgnoreCase(host)
                        && path != null && path.startsWith("/service/update");
            } catch (Throwable ignored) {
                return false;
            }
        }

        @android.webkit.JavascriptInterface
        public String setInstallRouting(String token, String routing) {
            if (!validToken(token)) return denied();
            boolean native_ = "native".equals(routing);
            java.io.File target = new java.io.File(SbxStore.dir(context), "webstore.json");
            java.io.File tmp = new java.io.File(target.getParentFile(), "webstore.json.tmp");
            byte[] data;
            try {
                data = new JSONObject().put("installRouting",
                        native_ ? "native" : "shim").toString().getBytes(StandardCharsets.UTF_8);
            } catch (Throwable t) {
                return ok(false);
            }
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(tmp)) {
                out.write(data);
                out.getFD().sync();
            } catch (Throwable t) {
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
                return ok(false);
            }
            if (!tmp.renameTo(target)) {
                try (java.io.FileOutputStream out = new java.io.FileOutputStream(target)) {
                    out.write(data);
                    out.getFD().sync();
                } catch (Throwable t) {
                    //noinspection ResultOfMethodCallIgnored
                    tmp.delete();
                    return ok(false);
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
            SbxWebStore.invalidateNativeRoutingCache();
            if (native_) SbxNativeCompleter.startOnce(context.getApplicationContext());
            return ok(true);
        }

        private static void collectHistoryKeys(JSONObject obj, String prefix, JSONObject out) {
            try {
                java.util.Iterator<String> it = obj.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    Object v = obj.opt(k);
                    String path = prefix.isEmpty() ? k : prefix + "." + k;
                    String lk = k.toLowerCase(java.util.Locale.ROOT);
                    if (lk.contains("history") || lk.contains("saving") || lk.contains("visit")) {
                        out.put(path, v == null ? JSONObject.NULL : v);
                    }
                    if (v instanceof JSONObject) {
                        collectHistoryKeys((JSONObject) v, path, out);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        /**
         * Diagnostics for the browser's own history / sync stores (token-checked).
         * Dumps to logcat (tag app.mcpengu.sbx.DBG) and returns the same JSON.
         */
        @android.webkit.JavascriptInterface
        public String debugHistoryDump(String token) {
            if (!validToken(token)) return denied();
            final String tag = "app.mcpengu.sbx.DBG";
            JSONObject out = new JSONObject();
            try {
                Context app = context.getApplicationContext();
                String dataDir = app.getApplicationInfo().dataDir;
                out.put("dataDir", dataDir);
                JSONArray dirs = new JSONArray();
                File[] top = new File(dataDir).listFiles();
                if (top != null) for (File f : top) dirs.put((f.isDirectory() ? "d " : "f ") + f.getName());
                out.put("dataDirEntries", dirs);
                File prof = new File(dataDir, "app_sbrowser");
                JSONArray profEntries = new JSONArray();
                File[] pe = prof.listFiles();
                if (pe != null) for (File f : pe) profEntries.put((f.isDirectory() ? "d " : "f ") + f.getName());
                out.put("profileEntries", profEntries);
                File def = new File(prof, "Default");
                JSONArray defEntries = new JSONArray();
                File[] de = def.listFiles();
                if (de != null) for (File f : de) defEntries.put((f.isDirectory() ? "d " : "f ") + f.getName());
                out.put("defaultEntries", defEntries);

                // 1) Chromium history DB (if it is a plain SQLite file we can read)
                JSONArray dbs = new JSONArray();
                String[] candidates = {
                        "app_sbrowser/Default/History",
                        "app_sbrowser/History",
                        "app_sbrowser/Default/History.db",
                        "app_sbrowser/History.db"
                };
                for (String rel : candidates) {
                    File f = new File(dataDir, rel);
                    if (!f.exists()) continue;
                    JSONObject d = new JSONObject();
                    d.put("path", rel);
                    d.put("size", f.length());
                    try {
                        android.database.sqlite.SQLiteDatabase db =
                                android.database.sqlite.SQLiteDatabase.openDatabase(
                                        f.getAbsolutePath(), null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
                        try {
                            android.database.Cursor c = db.rawQuery("SELECT COUNT(*) FROM urls", null);
                            if (c.moveToFirst()) d.put("urls", c.getLong(0));
                            c.close();
                            c = db.rawQuery("SELECT COUNT(*) FROM visits", null);
                            if (c.moveToFirst()) d.put("visits", c.getLong(0));
                            c.close();
                            c = db.rawQuery("SELECT url, title, last_visit_time FROM urls ORDER BY last_visit_time DESC LIMIT 5", null);
                            JSONArray last = new JSONArray();
                            while (c.moveToNext()) {
                                JSONObject row = new JSONObject();
                                row.put("url", c.getString(0));
                                row.put("title", c.getString(1));
                                row.put("lastVisit", c.getLong(2));
                                last.put(row);
                            }
                            c.close();
                            d.put("lastUrls", last);
                            c = db.rawQuery("SELECT u.url, v.visit_time, v.transition FROM visits v JOIN urls u ON u.id = v.url ORDER BY v.visit_time DESC LIMIT 8", null);
                            JSONArray lv = new JSONArray();
                            while (c.moveToNext()) {
                                JSONObject row = new JSONObject();
                                row.put("url", c.getString(0));
                                row.put("visitTime", c.getLong(1));
                                row.put("transition", c.getInt(2));
                                lv.put(row);
                            }
                            c.close();
                            d.put("lastVisits", lv);
                        } finally {
                            db.close();
                        }
                    } catch (Throwable t) {
                        d.put("openError", String.valueOf(t));
                    }
                    dbs.put(d);
                }
                out.put("historyDbs", dbs);

                // 2) Sync DB (SyncMetaInfoDbHelper.HISTORY table)
                try {
                    Class<?> h = Class.forName("com.sec.android.app.sbrowser.sites.model.SyncMetaInfoDbHelper",
                            false, SbxPageBridge.class.getClassLoader());
                    Object inst = h.getMethod("getInstance").invoke(null);
                    android.database.sqlite.SQLiteDatabase db =
                            (android.database.sqlite.SQLiteDatabase) h.getMethod("getReadableDatabase").invoke(inst);
                    JSONObject sync = new JSONObject();
                    android.database.Cursor c = db.rawQuery("SELECT COUNT(*) FROM HISTORY", null);
                    if (c.moveToFirst()) sync.put("rows", c.getLong(0));
                    c.close();
                    c = db.rawQuery("SELECT DIRTY, COUNT(*) FROM HISTORY GROUP BY DIRTY", null);
                    JSONObject dirty = new JSONObject();
                    while (c.moveToNext()) dirty.put(String.valueOf(c.getInt(0)), c.getLong(1));
                    c.close();
                    sync.put("byDirty", dirty);
                    c = db.rawQuery("SELECT ACCOUNT_TYPE, COUNT(*) FROM HISTORY GROUP BY ACCOUNT_TYPE", null);
                    JSONObject types = new JSONObject();
                    while (c.moveToNext()) types.put(String.valueOf(c.getString(0)), c.getLong(1));
                    c.close();
                    sync.put("byAccountType", types);
                    c = db.rawQuery("SELECT URL, TITLE, VISIT_TIME, DIRTY, ACCOUNT_TYPE FROM HISTORY ORDER BY VISIT_TIME DESC LIMIT 5", null);
                    JSONArray lastRows = new JSONArray();
                    while (c.moveToNext()) {
                        JSONObject row = new JSONObject();
                        row.put("url", c.getString(0));
                        row.put("title", c.getString(1));
                        row.put("visitTime", c.getLong(2));
                        row.put("dirty", c.getInt(3));
                        row.put("accountType", c.getString(4));
                        lastRows.put(row);
                    }
                    c.close();
                    sync.put("lastRows", lastRows);
                    out.put("syncDb", sync);
                } catch (Throwable t) {
                    out.put("syncDbError", String.valueOf(t));
                }

                // 2b) Chromium profile Preferences / Local State (history-related keys)
                try {
                    JSONObject prefsInfo = new JSONObject();
                    java.util.Map<String, String> files = new java.util.LinkedHashMap<>();
                    files.put("profile", "app_sbrowser/Default/Preferences");
                    files.put("localState", "app_sbrowser/Local State");
                    for (java.util.Map.Entry<String, String> e : files.entrySet()) {
                        File pf = new File(dataDir, e.getValue());
                        if (!pf.exists()) continue;
                        String raw = new String(java.nio.file.Files.readAllBytes(pf.toPath()), StandardCharsets.UTF_8);
                        JSONObject root = new JSONObject(raw);
                        JSONObject hit = new JSONObject();
                        collectHistoryKeys(root, "", hit);
                        prefsInfo.put(e.getKey(), hit);
                    }
                    out.put("chromiumPrefs", prefsInfo);
                } catch (Throwable t) {
                    out.put("chromiumPrefsError", String.valueOf(t));
                }

                // 3) account_preferences
                try {
                    android.content.SharedPreferences sp =
                            app.getSharedPreferences("account_preferences", Context.MODE_PRIVATE);
                    out.put("accountPreferences", new JSONObject(sp.getAll()));
                } catch (Throwable t) {
                    out.put("accountPrefsError", String.valueOf(t));
                }
                // 4) misc browser prefs for history flags
                try {
                    android.content.SharedPreferences sp =
                            app.getSharedPreferences("com.sec.android.app.sbrowser_preferences", Context.MODE_PRIVATE);
                    JSONObject all = new JSONObject(sp.getAll());
                    JSONObject filtered = new JSONObject();
                    java.util.Iterator<String> it = all.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        if (k.toLowerCase().contains("history") || k.contains("migrate")) {
                            filtered.put(k, all.opt(k));
                        }
                    }
                    out.put("browserPrefsFiltered", filtered);
                } catch (Throwable t) {
                    out.put("browserPrefsError", String.valueOf(t));
                }
            } catch (Throwable t) {
                try { out.put("error", String.valueOf(t)); } catch (Throwable ignored) {}
            }
            String json = out.toString();
            android.util.Log.i(tag, "dump=" + json);
            return json;
        }

        /**
         * Opens the extension's options page in a new tab through the browser's tab API.
         * Navigating the data document to chrome-extension:// directly would be a
         * renderer-initiated load, which this runtime blocks (ERR_BLOCKED_BY_CLIENT).
         */
        @android.webkit.JavascriptInterface
        public String openOptions(String token, String id) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            String url = SbxManager.optionPage(id);
            if (url == null || !url.startsWith("chrome-extension://" + id + "/")) return ok(false);
            SbxManager.revive(id);
            Activity browser = SbxExtensionsPage.currentBrowser();
            return ok(browser != null && SbxManager.openInTab(browser, url, true));
        }

        /** Opens an https:// link (extension website, Chrome Web Store) in a new tab. */
        @android.webkit.JavascriptInterface
        public String openUrl(String token, String url) {
            if (!validToken(token)) return denied();
            if (!isSafeHttpsUrl(url)) return "{\"error\":\"url\"}";
            Activity browser = SbxExtensionsPage.currentBrowser();
            return ok(browser != null && SbxManager.openInTab(browser, url, true));
        }

        private static boolean isSafeHttpsUrl(String url) {
            if (url == null || url.length() > 4096) return false;
            for (int i = 0; i < url.length(); i++) {
                char ch = url.charAt(i);
                if (ch < 0x20 || ch == 0x7f) return false;
            }
            try {
                android.net.Uri uri = android.net.Uri.parse(url);
                return "https".equalsIgnoreCase(uri.getScheme())
                        && uri.getHost() != null && !uri.getHost().isEmpty();
            } catch (Throwable t) {
                return false;
            }
        }

        /**
         * The details view's access section: file URL access, and site access as
         * chrome://extensions shows it - the stored choice, else what the profile says
         * (withheld hosts mean "On click"/"On specific sites").
         */
        private void putAccess(JSONObject out, String id) throws Exception {
            JSONObject want = SbxExtSettings.get(context, id);
            JSONObject now = SbxPrefs.readSettings(context, id);
            boolean withholding = now != null && now.optBoolean("withholding");
            JSONArray nowSites = now != null ? now.optJSONArray("sites") : null;
            String access = want.optString("siteAccess", "");
            if (access.isEmpty()) {
                access = !withholding ? SbxExtSettings.ACCESS_ALL
                        : nowSites != null && nowSites.length() > 0
                        ? SbxExtSettings.ACCESS_SPECIFIC : SbxExtSettings.ACCESS_CLICK;
            }
            JSONArray sites = want.has("sites") ? want.optJSONArray("sites") : nowSites;
            out.put("siteAccess", access);
            out.put("sites", sites != null ? sites : new JSONArray());
            out.put("fileAccess", want.has("fileAccess") ? want.optBoolean("fileAccess")
                    : now != null && now.optBoolean("fileAccess"));
            out.put("wantsFileAccess", wantsFileAccess(out.optJSONArray("hosts")));
            out.put("collectErrors", SbxExtSettings.collectErrors(context, id));
            // Pending covers a stored site/file choice the running profile lacks and a
            // userScripts grant not yet written into it (applyGrants runs only at boot).
            out.put("restartNeeded", SbxExtSettings.pendingRestart(context, id)
                    || SbxUserScripts.isAllowed(context, id) != SbxPrefs.readGrant(context, id));
        }

        /** Chromium's Extension::wants_file_access(): a host or script pattern covers file://. */
        private static boolean wantsFileAccess(JSONArray hosts) {
            if (hosts == null) return false;
            for (int i = 0; i < hosts.length(); i++) {
                String h = hosts.optString(i);
                if (h.equals("<all_urls>") || h.startsWith("file:") || h.startsWith("*:")) {
                    return true;
                }
            }
            return false;
        }

        @android.webkit.JavascriptInterface
        public String setFileAccess(String token, String id, boolean on) {
            if (!validToken(token)) return denied();
            if (!validId(id) || isBuiltIn(id)) return badId();
            return restartResult(SbxExtSettings.put(context, id, "fileAccess", on), id);
        }

        /** Site access: "all", "click", or "specific" with a JSON array of sites. */
        @android.webkit.JavascriptInterface
        public String setSiteAccess(String token, String id, String mode, String sitesJson) {
            if (!validToken(token)) return denied();
            if (!validId(id) || isBuiltIn(id)) return badId();
            if (!SbxExtSettings.ACCESS_ALL.equals(mode) && !SbxExtSettings.ACCESS_CLICK.equals(mode)
                    && !SbxExtSettings.ACCESS_SPECIFIC.equals(mode)) {
                return "{\"error\":\"mode\"}";
            }
            JSONArray sites = new JSONArray();
            try {
                JSONArray in = new JSONArray(sitesJson == null ? "[]" : sitesJson);
                java.util.Set<String> seen = new java.util.LinkedHashSet<>();
                for (int i = 0; i < in.length() && i < 200; i++) {
                    String pattern = SbxExtSettings.sitePattern(in.optString(i));
                    if (pattern == null) return "{\"error\":\"site\",\"site\":"
                            + JSONObject.quote(in.optString(i)) + "}";
                    if (seen.add(pattern)) sites.put(pattern);
                }
            } catch (Exception e) {
                return "{\"error\":\"site\"}";
            }
            boolean ok = SbxExtSettings.put(context, id, "siteAccess", mode)
                    && SbxExtSettings.put(context, id, "sites", sites);
            return restartResult(ok, id);
        }

        private String restartResult(boolean ok, String id) {
            try {
                return new JSONObject().put("ok", ok)
                        .put("restartNeeded", SbxExtSettings.pendingRestart(context, id))
                        .toString();
            } catch (Exception e) {
                return ok(ok);
            }
        }

        /** Restarts the browser so profile settings apply. */
        @android.webkit.JavascriptInterface
        public String restart(String token) {
            if (!validToken(token)) return denied();
            Activity browser = SbxExtensionsPage.currentBrowser();
            if (browser == null) return ok(false);
            SbxManager.restartBrowser(browser);
            return ok(true);
        }

        // ---- inspect views / errors (SbxDevTools) ----

        /**
         * The extension's inspectable views: live targets, plus an inactive service worker
         * entry when the manifest declares one that is not running.
         */
        @android.webkit.JavascriptInterface
        public String views(String token, String id) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            try {
                JSONArray views = new JSONArray();
                boolean available = true;
                boolean workerRunning = false;
                try {
                    JSONArray targets = SbxDevTools.targets(id);
                    for (int i = 0; i < targets.length(); i++) {
                        JSONObject t = targets.getJSONObject(i);
                        String type = t.optString("type");
                        workerRunning |= "service_worker".equals(type);
                        views.put(new JSONObject().put("target", t.optString("id"))
                                .put("type", type).put("url", t.optString("url"))
                                .put("title", t.optString("title")));
                    }
                } catch (java.io.IOException e) {
                    available = false;
                }
                JSONObject info = SbxExtensionInfo.get(context, id);
                boolean declaresWorker = info != null && info.optBoolean("serviceWorker");
                if (available && declaresWorker && !workerRunning) {
                    views.put(new JSONObject().put("target", "worker").put("type", "service_worker")
                            .put("url", "").put("title", "").put("inactive", true));
                }
                return new JSONObject().put("available", available).put("views", views).toString();
            } catch (Exception e) {
                return "{\"error\":\"views\"}";
            }
        }

        @android.webkit.JavascriptInterface
        public String inspectOpen(String token, String id, String target) {
            if (!validToken(token)) return denied();
            if (!validId(id) || target == null || !target.matches("worker|[0-9A-Fa-f-]{1,64}")) {
                return badId();
            }
            return "{\"sid\":" + SbxDevTools.open(context, id, target) + "}";
        }

        @android.webkit.JavascriptInterface
        public String inspectPoll(String token, int sid, int since) {
            if (!validToken(token)) return denied();
            JSONObject r = SbxDevTools.poll(sid, since);
            return r == null ? "{\"error\":\"session\"}" : r.toString();
        }

        @android.webkit.JavascriptInterface
        public String inspectEval(String token, int sid, String expression) {
            if (!validToken(token)) return denied();
            return ok(SbxDevTools.evaluate(sid, expression));
        }

        @android.webkit.JavascriptInterface
        public String inspectClear(String token, int sid) {
            if (!validToken(token)) return denied();
            return ok(SbxDevTools.clear(sid));
        }

        @android.webkit.JavascriptInterface
        public String inspectClose(String token, int sid) {
            if (!validToken(token)) return denied();
            SbxDevTools.close(sid);
            return ok(true);
        }

        /** Collected errors (newest last); also starts a fresh sweep of the extension. */
        @android.webkit.JavascriptInterface
        public String errors(String token, String id) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            SbxDevTools.Errors.sweepSoon(context, id);
            try {
                return new JSONObject().put("errors", SbxDevTools.Errors.get(context, id))
                        .put("collect", SbxExtSettings.collectErrors(context, id)).toString();
            } catch (Exception e) {
                return "{\"error\":\"errors\"}";
            }
        }

        /** Clears one error ({@code key}) or, with an empty key, all of them. */
        @android.webkit.JavascriptInterface
        public String clearErrors(String token, String id, String key) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            SbxDevTools.Errors.clear(context, id, key == null || key.isEmpty() ? null : key);
            return ok(true);
        }

        @android.webkit.JavascriptInterface
        public String setCollectErrors(String token, String id, boolean on) {
            if (!validToken(token)) return denied();
            if (!validId(id)) return badId();
            return ok(SbxExtSettings.put(context, id, "collectErrors", on));
        }

        // ---- keyboard shortcuts (SbxShortcuts) ----

        @android.webkit.JavascriptInterface
        public String shortcuts(String token) {
            if (!validToken(token)) return denied();
            Activity browser = SbxExtensionsPage.currentBrowser();
            if (browser != null) browser.runOnUiThread(() -> SbxShortcuts.attach(browser));
            try {
                return new JSONObject().put("commands", SbxShortcuts.commands(context)).toString();
            } catch (Exception e) {
                return "{\"error\":\"shortcuts\"}";
            }
        }

        /**
         * Sets (or with "" removes) a command's shortcut. Rejects shortcuts Chromium would
         * reject and ones another command already uses, naming it, as chrome://extensions
         * does.
         */
        @android.webkit.JavascriptInterface
        public String setShortcut(String token, String id, String command, String shortcut) {
            if (!validToken(token)) return denied();
            if (!validId(id) || command == null || command.length() > 100) return badId();
            String value = shortcut == null ? "" : shortcut.trim();
            try {
                if (!value.isEmpty()) {
                    value = SbxShortcuts.normalize(value);
                    if (value == null) return "{\"error\":\"invalid\"}";
                    String[] owner = SbxShortcuts.owner(context, value);
                    if (owner != null && !(owner[0].equals(id) && owner[1].equals(command))) {
                        JSONObject info = SbxExtensionInfo.get(context, owner[0]);
                        return new JSONObject().put("error", "conflict")
                                .put("with", info != null ? info.optString("name") : owner[0])
                                .toString();
                    }
                }
                boolean done = SbxExtSettings.setShortcut(context, id, command, value);
                SbxShortcuts.invalidate();
                return new JSONObject().put("ok", done).put("shortcut", value).toString();
            } catch (Exception e) {
                return "{\"error\":\"shortcut\"}";
            }
        }

        /** Pauses shortcut handling while the page records a new shortcut. */
        @android.webkit.JavascriptInterface
        public String suspendShortcuts(String token, boolean on) {
            if (!validToken(token)) return denied();
            SbxShortcuts.setSuspended(on);
            return ok(true);
        }

        /** Runs a command now, as its shortcut would (the shortcuts view's run button). */
        @android.webkit.JavascriptInterface
        public String runCommand(String token, String id, String command) {
            if (!validToken(token)) return denied();
            if (!validId(id) || !isSafeCommand(command)) return badId();
            SbxShortcuts.run(id, command);
            return ok(true);
        }

        private static boolean isSafeCommand(String command) {
            if (command == null || command.isEmpty() || command.length() > 100) return false;
            for (int i = 0; i < command.length(); i++) {
                if (command.charAt(i) < 0x20) return false;
            }
            return true;
        }

        private boolean known(String id) {
            if (!validId(id)) return false;
            JSONObject entry = SbxStore.entry(context, id);
            return entry != null && entry.has("name");
        }

        private static boolean validId(String id) {
            return id != null && id.matches("[a-p]{32}");
        }

        private static int lastSeq() {
            JSONArray all = SbxInstaller.tasks(0);
            int seq = 0;
            for (int i = 0; i < all.length(); i++) {
                seq = Math.max(seq, all.optJSONObject(i).optInt("seq"));
            }
            return seq;
        }

        /** "Download/myext" from a SAF tree URI, for the details Source row. */
        private static String treeLabel(String uri) {
            try {
                String id = android.provider.DocumentsContract
                        .getTreeDocumentId(android.net.Uri.parse(uri));
                int colon = id.indexOf(':');
                return colon >= 0 ? id.substring(colon + 1) : id;
            } catch (Throwable t) {
                return "";
            }
        }

        private static String denied() {
            return "{\"error\":\"token\"}";
        }

        private static String badId() {
            return "{\"error\":\"bad id\"}";
        }

        private static String ok(boolean success) {
            return "{\"ok\":" + success + "}";
        }
    }

    /**
     * The page markup with the token and the initial route ({@code details/<id>},
     * {@code shortcuts}, or empty for the list).
     */
    private static String page(String token, String route) {
        return SbxPageHtml.page(token, route == null ? "" : route, darkTheme());
    }

    /** True when Samsung Internet's own Dark mode (or "match phone" in dark) is on. */
    static boolean darkTheme() {
        try {
            Activity browser = SbxExtensionsPage.currentBrowser();
            if (browser == null) return false;
            int night = browser.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return night == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable t) {
            return false;
        }
    }
}
