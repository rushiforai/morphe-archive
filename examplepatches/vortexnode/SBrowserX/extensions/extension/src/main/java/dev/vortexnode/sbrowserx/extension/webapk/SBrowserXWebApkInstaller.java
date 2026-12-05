package dev.vortexnode.sbrowserx.extension.webapk;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInstaller;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.webkit.CookieManager;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class SBrowserXWebApkInstaller {
    private static final String TAG = "SBrowserXWebApk";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile WeakReference<Object> sLastTabEventHandler = new WeakReference<>(null);

    private SBrowserXWebApkInstaller() {}

    public static void setActiveTabEventHandler(Object handler) {
        if (handler != null) {
            sLastTabEventHandler = new WeakReference<>(handler);
        }
    }

    public static void installFromTab(final Context appCtx, final Object terrace, final String pageUrl, final String pageTitle, final int source) {
        if (appCtx == null || terrace == null || TextUtils.isEmpty(pageUrl)) {
            notifyInstallResult(1);
            return;
        }
        if (!(pageUrl.startsWith("http://") || pageUrl.startsWith("https://"))) {
            notifyInstallResult(1);
            return;
        }

        final String js = "(function(){"
                + "var m=document.querySelector('link[rel=\"manifest\"]');"
                + "var tc=document.querySelector('meta[name=\"theme-color\"]');"
                + "var ic=[];"
                + "var ls=document.querySelectorAll('link[rel*=\"icon\"],link[rel=\"apple-touch-icon\"],link[rel=\"apple-touch-icon-precomposed\"]');"
                + "for(var i=0;i<ls.length;i++){if(ls[i].href)ic.push({src:ls[i].href,sizes:ls[i].getAttribute('sizes')||'',rel:ls[i].rel||''});}"
                + "return JSON.stringify({"
                + "manifestUrl:m?m.href:'',"
                + "themeColor:tc?tc.content:'',"
                + "title:document.title||'',"
                + "url:location.href,"
                + "icons:ic"
                + "});})()";

        try {
            Class<?> cbCls = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
            Object proxyCb = Proxy.newProxyInstance(
                    cbCls.getClassLoader(),
                    new Class<?>[]{cbCls},
                    (proxy, method, args) -> {
                        if ("handleJavaScriptResult".equals(method.getName())) {
                            String raw = args != null && args.length > 0 && args[0] != null ? String.valueOf(args[0]) : "";
                            EXECUTOR.execute(() -> buildAndInstall(appCtx, pageUrl, pageTitle, raw, source));
                        }
                        return null;
                    });
            Method eval = terrace.getClass().getMethod("evaluateJavaScript", String.class, cbCls);
            eval.invoke(terrace, js, proxyCb);
        } catch (Throwable t) {
            Log.e(TAG, "evaluateJavaScript failed, falling back", t);
            EXECUTOR.execute(() -> buildAndInstall(appCtx, pageUrl, pageTitle, "", source));
        }
    }

    private static void buildAndInstall(Context appCtx, String pageUrl, String pageTitle, String jsResultRaw, int source) {
        try {
            String domJsonStr = unquoteJsJson(jsResultRaw);
            JSONObject dom = !TextUtils.isEmpty(domJsonStr) ? new JSONObject(domJsonStr) : new JSONObject();

            String effectiveUrl = nonEmpty(dom.optString("url", ""), pageUrl);
            String manifestUrl = dom.optString("manifestUrl", "");
            String fallbackTitle = nonEmpty(dom.optString("title", ""), nonEmpty(pageTitle, extractHost(effectiveUrl)));

            SBrowserXWebApkManifestWriter.WebApkConfig cfg = new SBrowserXWebApkManifestWriter.WebApkConfig();
            cfg.runtimeHost = appCtx.getPackageName();
            cfg.name = fallbackTitle;
            cfg.shortName = fallbackTitle;
            cfg.startUrl = effectiveUrl;
            cfg.manifestUrl = !TextUtils.isEmpty(manifestUrl) ? manifestUrl : effectiveUrl;
            cfg.displayMode = "standalone";
            cfg.orientation = "natural";

            String domTheme = dom.optString("themeColor", "");
            if (!TextUtils.isEmpty(domTheme)) {
                cfg.themeColor = parseCssColor(domTheme);
            }

            List<String> iconCandidates = new ArrayList<>();

            // 1. Fetch and parse Web App Manifest if present
            if (!TextUtils.isEmpty(manifestUrl)) {
                String manifestBody = downloadText(manifestUrl);
                if (!TextUtils.isEmpty(manifestBody)) {
                    try {
                        JSONObject man = new JSONObject(manifestBody);
                        String mName = man.optString("name", "");
                        String mShort = man.optString("short_name", "");
                        if (!TextUtils.isEmpty(mName)) cfg.name = mName;
                        if (!TextUtils.isEmpty(mShort)) cfg.shortName = mShort;
                        else if (!TextUtils.isEmpty(mName)) cfg.shortName = mName;

                        String mStart = man.optString("start_url", "");
                        if (!TextUtils.isEmpty(mStart)) {
                            cfg.startUrl = resolveUrl(manifestUrl, mStart);
                        }
                        String mScope = man.optString("scope", "");
                        if (!TextUtils.isEmpty(mScope)) {
                            cfg.scope = resolveUrl(manifestUrl, mScope);
                        }
                        String mDisplay = man.optString("display", "");
                        if (isValidDisplay(mDisplay)) {
                            cfg.displayMode = mDisplay;
                        }
                        String mOrient = man.optString("orientation", "");
                        if (!TextUtils.isEmpty(mOrient)) {
                            cfg.orientation = mOrient;
                        }
                        String mTheme = man.optString("theme_color", "");
                        if (!TextUtils.isEmpty(mTheme)) {
                            long c = parseCssColor(mTheme);
                            if (c != 0L) cfg.themeColor = c;
                        }
                        String mBg = man.optString("background_color", "");
                        if (!TextUtils.isEmpty(mBg)) {
                            long c = parseCssColor(mBg);
                            if (c != 0L) cfg.backgroundColor = c;
                        }

                        JSONArray icons = man.optJSONArray("icons");
                        if (icons != null) {
                            collectSortedManifestIcons(manifestUrl, icons, iconCandidates);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "Manifest parse error: " + t.getMessage());
                    }
                }
            }

            // 2. Fallback scope from startUrl
            if (TextUtils.isEmpty(cfg.scope)) {
                cfg.scope = deriveDefaultScope(cfg.startUrl);
            }
            parseScopeParts(cfg);

            // 3. Add DOM icons as fallback candidates
            JSONArray domIcons = dom.optJSONArray("icons");
            if (domIcons != null) {
                for (int i = 0; i < domIcons.length(); i++) {
                    JSONObject ic = domIcons.optJSONObject(i);
                    if (ic != null) {
                        String src = ic.optString("src", "");
                        if (!TextUtils.isEmpty(src) && !src.toLowerCase(Locale.US).endsWith(".svg")) {
                            iconCandidates.add(src);
                        }
                    }
                }
            }
            // Also try /favicon.ico
            try {
                URI u = URI.create(cfg.startUrl);
                iconCandidates.add(u.getScheme() + "://" + u.getAuthority() + "/favicon.ico");
            } catch (Throwable ignored) {}

            // 4. Download & scale icon to 192x192 PNG
            Bitmap iconBmp = downloadBestIcon(iconCandidates);
            if (iconBmp == null) {
                iconBmp = createFallbackIcon(cfg.shortName, cfg.themeColor);
            }
            byte[] iconPng = bitmapToPngBytes(iconBmp, 192);

            // 5. Compute deterministic WebAPK package name
            String hash = sha256Hex12(cfg.manifestUrl + "|" + cfg.startUrl);
            cfg.packageName = appCtx.getPackageName() + ".webapk.w" + hash;

            // 6. Build and sign APK
            byte[] manifestBytes = SBrowserXWebApkManifestWriter.buildManifest(cfg);
            List<SBrowserXWebApkSigner.ZipEntryData> entries = new ArrayList<>();
            entries.add(new SBrowserXWebApkSigner.ZipEntryData("AndroidManifest.xml", manifestBytes, false));
            entries.add(new SBrowserXWebApkSigner.ZipEntryData("classes.dex", SBrowserXWebApkTemplate.getShellDex(), false));
            entries.add(new SBrowserXWebApkSigner.ZipEntryData("resources.arsc", SBrowserXWebApkTemplate.getResourcesArsc(), true));
            entries.add(new SBrowserXWebApkSigner.ZipEntryData("res/mipmap-xxxhdpi-v4/ic_launcher.png", iconPng, true));

            byte[] apkBytes = SBrowserXWebApkSigner.buildAndSignApk(entries);
            File outApk = new File(appCtx.getCacheDir(), cfg.packageName + ".apk");
            try (FileOutputStream fos = new FileOutputStream(outApk)) {
                fos.write(apkBytes);
            }

            // 7. Install via Android PackageInstaller
            installApkViaPackageInstaller(appCtx, cfg.packageName, cfg.shortName, outApk, iconPng, source);
        } catch (Throwable t) {
            Log.e(TAG, "Local WebAPK build/install failed", t);
            showToast(appCtx, isRu() ? "Не удалось создать веб-приложение." : "Failed to create web app.");
            notifyInstallResult(1);
        }
    }

    private static void installApkViaPackageInstaller(
            final Context appCtx,
            final String webApkPkg,
            final String appTitle,
            final File apkFile,
            final byte[] iconPng,
            final int source) throws Exception {

        final PackageInstaller pi = appCtx.getPackageManager().getPackageInstaller();
        PackageInstaller.SessionParams params = new PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        params.setAppPackageName(webApkPkg);
        params.setInstallLocation(1); // INTERNAL_ONLY

        final int sessionId = pi.createSession(params);
        try (PackageInstaller.Session session = pi.openSession(sessionId)) {
            long len = apkFile.length();
            try (OutputStream out = session.openWrite("base.apk", 0, len);
                 FileInputStream in = new FileInputStream(apkFile)) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
                session.fsync(out);
            }

            final String action = appCtx.getPackageName() + ".SBROWSERX_WEBAPK_INSTALL_" + sessionId;
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    int status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE);
                    String msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE);
                    Log.d(TAG, "PackageInstaller status=" + status + " msg=" + msg);

                    if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                        try {
                            Intent confirmIntent = intent.getParcelableExtra(Intent.EXTRA_INTENT);
                            if (confirmIntent != null) {
                                confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                appCtx.startActivity(confirmIntent);
                                return; // Wait for final broadcast after user confirms/cancels
                            }
                        } catch (Throwable t) {
                            Log.e(TAG, "Failed to start confirmIntent", t);
                        }
                        cleanup();
                        notifyInstallResult(1);
                        return;
                    }

                    cleanup();
                    if (status == PackageInstaller.STATUS_SUCCESS) {
                        registerWebappStorage(webApkPkg, source, iconPng);
                        showToast(appCtx, isRu()
                                ? "Приложение «" + appTitle + "» установлено"
                                : "App \"" + appTitle + "\" installed");
                        notifyInstallResult(0);
                    } else {
                        notifyInstallResult(1);
                    }
                }

                private void cleanup() {
                    try {
                        appCtx.unregisterReceiver(this);
                    } catch (Throwable ignored) {}
                    try {
                        if (apkFile.exists()) apkFile.delete();
                    } catch (Throwable ignored) {}
                }
            };

            IntentFilter filter = new IntentFilter(action);
            if (Build.VERSION.SDK_INT >= 33) {
                appCtx.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                appCtx.registerReceiver(receiver, filter);
            }

            Intent cbIntent = new Intent(action);
            cbIntent.setPackage(appCtx.getPackageName());
            int flags = PendingIntent.FLAG_UPDATE_CURRENT;
            if (Build.VERSION.SDK_INT >= 31) {
                flags |= PendingIntent.FLAG_MUTABLE;
            }
            PendingIntent piIntent = PendingIntent.getBroadcast(appCtx, sessionId, cbIntent, flags);
            session.commit(piIntent.getIntentSender());
        }
    }

    private static void registerWebappStorage(final String webApkPkg, final int source, final byte[] iconPng) {
        try {
            Class<?> regCls = Class.forName("com.sec.terrace.browser.webapps.TerraceWebappRegistry");
            Object reg = regCls.getMethod("getInstance").invoke(null);
            Class<?> cbCls = Class.forName("com.sec.terrace.browser.webapps.TerraceWebappRegistry$FetchWebappDataStorageCallback");
            final String splashB64 = (iconPng != null && iconPng.length > 0)
                    ? android.util.Base64.encodeToString(iconPng, android.util.Base64.NO_WRAP)
                    : null;
            Object cbProxy = Proxy.newProxyInstance(
                    cbCls.getClassLoader(),
                    new Class<?>[]{cbCls},
                    (proxy, method, args) -> {
                        if ("onWebappDataStorageRetrieved".equals(method.getName()) && args != null && args.length > 0 && args[0] != null) {
                            Object storage = args[0];
                            try {
                                storage.getClass().getMethod("updateSource", int.class).invoke(storage, source);
                                storage.getClass().getMethod("updateTimeOfLastCheckForUpdatedWebManifest").invoke(storage);
                                if (splashB64 != null) {
                                    storage.getClass().getMethod("updateSplashScreenImage", String.class).invoke(storage, splashB64);
                                }
                            } catch (Throwable ignored) {}
                        }
                        return null;
                    });
            regCls.getMethod("register", String.class, cbCls).invoke(reg, "webapk-" + webApkPkg, cbProxy);
        } catch (Throwable t) {
            Log.w(TAG, "registerWebappStorage failed: " + t.getMessage());
        }
    }

    private static void notifyInstallResult(final int result) {
        MAIN.post(() -> {
            Object handler = sLastTabEventHandler.get();
            if (handler == null) return;
            try {
                handler.getClass().getMethod("onWebApkFinishedInstalled", int.class).invoke(handler, result);
            } catch (Throwable t) {
                Log.w(TAG, "onWebApkFinishedInstalled failed: " + t.getMessage());
            }
        });
    }

    private static void showToast(final Context ctx, final String text) {
        MAIN.post(() -> {
            try {
                Toast.makeText(ctx, text, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {}
        });
    }

    private static boolean isRu() {
        String lang = Locale.getDefault().getLanguage();
        return "ru".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang) || "be".equalsIgnoreCase(lang);
    }

    private static String unquoteJsJson(String raw) {
        if (TextUtils.isEmpty(raw) || "null".equals(raw)) return "";
        String s = raw.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            try {
                return new org.json.JSONTokener(s).nextValue().toString();
            } catch (Throwable ignored) {}
        }
        return s;
    }

    private static String downloadText(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);
            conn.setInstanceFollowRedirects(true);
            conn.setRequestProperty("Accept", "application/manifest+json, application/json, */*");
            try {
                String cookie = CookieManager.getInstance().getCookie(urlStr);
                if (!TextUtils.isEmpty(cookie)) {
                    conn.setRequestProperty("Cookie", cookie);
                }
            } catch (Throwable ignored) {}
            if (conn.getResponseCode() >= 400) return null;
            try (InputStream is = conn.getInputStream();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                int total = 0;
                while ((n = is.read(buf)) != -1 && total < 512 * 1024) {
                    baos.write(buf, 0, n);
                    total += n;
                }
                return new String(baos.toByteArray(), StandardCharsets.UTF_8);
            }
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static byte[] downloadBytes(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);
            conn.setInstanceFollowRedirects(true);
            try {
                String cookie = CookieManager.getInstance().getCookie(urlStr);
                if (!TextUtils.isEmpty(cookie)) {
                    conn.setRequestProperty("Cookie", cookie);
                }
            } catch (Throwable ignored) {}
            if (conn.getResponseCode() >= 400) return null;
            try (InputStream is = conn.getInputStream();
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                int total = 0;
                while ((n = is.read(buf)) != -1 && total < 2 * 1024 * 1024) {
                    baos.write(buf, 0, n);
                    total += n;
                }
                return baos.toByteArray();
            }
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void collectSortedManifestIcons(String baseUrl, JSONArray icons, List<String> out) {
        List<String> best = new ArrayList<>();
        List<String> medium = new ArrayList<>();
        List<String> small = new ArrayList<>();
        for (int i = 0; i < icons.length(); i++) {
            JSONObject obj = icons.optJSONObject(i);
            if (obj == null) continue;
            String src = obj.optString("src", "");
            if (TextUtils.isEmpty(src)) continue;
            String resolved = resolveUrl(baseUrl, src);
            String type = obj.optString("type", "").toLowerCase(Locale.US);
            if (type.contains("svg") || resolved.toLowerCase(Locale.US).endsWith(".svg")) continue;
            int maxDim = parseMaxIconDim(obj.optString("sizes", ""));
            if (maxDim >= 192) best.add(resolved);
            else if (maxDim >= 96) medium.add(resolved);
            else small.add(resolved);
        }
        out.addAll(best);
        out.addAll(medium);
        out.addAll(small);
    }

    private static int parseMaxIconDim(String sizes) {
        if (TextUtils.isEmpty(sizes)) return 0;
        int max = 0;
        for (String token : sizes.split("\\s+")) {
            int x = token.toLowerCase(Locale.US).indexOf('x');
            if (x > 0) {
                try {
                    int w = Integer.parseInt(token.substring(0, x).trim());
                    if (w > max) max = w;
                } catch (NumberFormatException ignored) {}
            }
        }
        return max;
    }

    private static Bitmap downloadBestIcon(List<String> candidates) {
        for (String url : candidates) {
            byte[] data = downloadBytes(url);
            if (data != null && data.length > 0) {
                try {
                    Bitmap bmp = BitmapFactory.decodeByteArray(data, 0, data.length);
                    if (bmp != null && bmp.getWidth() >= 16 && bmp.getHeight() >= 16) {
                        return bmp;
                    }
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static Bitmap createFallbackIcon(String label, long themeColor) {
        int size = 192;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        int bg = (themeColor != 0L) ? (int) (themeColor | 0xFF000000L) : 0xFF0381FE;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(bg);
        c.drawRoundRect(new RectF(0, 0, size, size), 42, 42, p);

        String ch = (!TextUtils.isEmpty(label)) ? label.trim().substring(0, 1).toUpperCase(Locale.US) : "W";
        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(0xFFFFFFFF);
        tp.setTextSize(92f);
        tp.setTypeface(Typeface.DEFAULT_BOLD);
        tp.setTextAlign(Paint.Align.CENTER);
        Paint.FontMetrics fm = tp.getFontMetrics();
        float y = size / 2f - (fm.ascent + fm.descent) / 2f;
        c.drawText(ch, size / 2f, y, tp);
        return bmp;
    }

    private static byte[] bitmapToPngBytes(Bitmap src, int targetSize) {
        Bitmap scaled = (src.getWidth() == targetSize && src.getHeight() == targetSize)
                ? src
                : Bitmap.createScaledBitmap(src, targetSize, targetSize, true);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.PNG, 100, out);
        return out.toByteArray();
    }

    private static String resolveUrl(String baseUrl, String relative) {
        try {
            return new URL(new URL(baseUrl), relative).toString();
        } catch (Throwable t) {
            return relative;
        }
    }

    private static String deriveDefaultScope(String startUrl) {
        try {
            URI u = URI.create(startUrl);
            return u.getScheme() + "://" + u.getAuthority() + "/";
        } catch (Throwable t) {
            return startUrl;
        }
    }

    private static void parseScopeParts(SBrowserXWebApkManifestWriter.WebApkConfig cfg) {
        try {
            URI u = URI.create(cfg.scope);
            cfg.scopeScheme = u.getScheme();
            cfg.scopeHost = u.getHost();
            String path = u.getPath();
            cfg.scopePathPrefix = TextUtils.isEmpty(path) ? "/" : path;
        } catch (Throwable ignored) {}
    }

    private static boolean isValidDisplay(String d) {
        return "fullscreen".equals(d) || "standalone".equals(d) || "minimal-ui".equals(d) || "browser".equals(d);
    }

    private static long parseCssColor(String css) {
        if (TextUtils.isEmpty(css)) return 0L;
        String s = css.trim();
        try {
            if (s.startsWith("#")) {
                String hex = s.substring(1);
                if (hex.length() == 3) {
                    StringBuilder sb = new StringBuilder("FF");
                    for (int i = 0; i < 3; i++) {
                        char c = hex.charAt(i);
                        sb.append(c).append(c);
                    }
                    return Long.parseLong(sb.toString(), 16);
                } else if (hex.length() == 6) {
                    return Long.parseLong("FF" + hex, 16);
                } else if (hex.length() == 8) {
                    // CSS #RRGGBBAA -> Android ARGB
                    String argb = hex.substring(6, 8) + hex.substring(0, 6);
                    return Long.parseLong(argb, 16);
                }
            }
        } catch (Throwable ignored) {}
        return 0L;
    }

    private static String extractHost(String urlStr) {
        try {
            String h = URI.create(urlStr).getHost();
            return !TextUtils.isEmpty(h) ? h : "WebApp";
        } catch (Throwable t) {
            return "WebApp";
        }
    }

    private static String nonEmpty(String a, String b) {
        return !TextUtils.isEmpty(a) ? a : b;
    }

    private static String sha256Hex12(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(String.format(Locale.US, "%02x", digest[i] & 0xFF));
        }
        return sb.toString();
    }
}
