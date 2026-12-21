package app.fontism.extension.brave;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.webkit.URLUtil;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Hands Brave 1.102.72 downloads to an external manager.
 *
 * Ordinary downloads are observed in DownloadManagerService.onDownloadItemCreated and, after a
 * successful handoff, cancelled through the offline content aggregator's cancelDownload(ContentId).
 * The Android DownloadManager path is intercepted earlier in
 * DownloadController.enqueueAndroidDownloadManagerRequest so Brave never enqueues it. Obfuscated
 * field and method names come from {@link #symbols()}, which the patch fills in.
 */
public final class BraveExternalDownloader {
    static final String PREFS = "brave_external_downloader";
    static final String KEY_ENABLED = "enabled";
    static final String KEY_PACKAGE = "package";
    static final String KEY_MIN_SIZE = "min_size";
    static final long DEFAULT_MIN_SIZE = 1024L * 1024L;

    private static final String DOWNLOAD_INFO =
            "org.chromium.chrome.browser.download.DownloadInfo";
    private static final int STATE_IN_PROGRESS = 0;
    private static final String PREFERENCE = "androidx.preference.Preference";

    private BraveExternalDownloader() {}

    /** DownloadController.enqueueAndroidDownloadManagerRequest. True skips Brave's enqueue. */
    public static boolean onAndroidDownload(
            Object url,
            String userAgent,
            String filename,
            String mime,
            String cookie,
            Object referrer) {
        try {
            if (!enabled()) return false;
            String spec = gurl(url);
            String referer = gurl(referrer);
            // This entry point is Chromium's Android DownloadManager GET path.
            // Chromium has not reported a length on this path yet.
            return handOff(spec, mime, filename, -1L, cookie, referer, userAgent);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** DownloadManagerService.onDownloadItemCreated. True means Brave's item is being cancelled. */
    public static boolean onCreated(Object item) {
        try {
            if (item == null || !enabled() || !cancelAvailable()) return false;
            // Android DownloadManager items are handled in onAndroidDownload.
            if (booleanField(item, symbol("itemAndroid"))) return false;
            Object info = objectField(item, symbol("itemInfo"));
            if (info == null || !DOWNLOAD_INFO.equals(info.getClass().getName())) return false;
            // History entries are also reported here; only a download that just started is handed off.
            if (intField(info, symbol("infoState")) != STATE_IN_PROGRESS) return false;
            if (booleanField(info, symbol("infoTransient"))) return false;
            Object contentId = objectField(info, symbol("infoContentId"));
            if (contentId == null) return false;
            String url = gurl(objectField(info, symbol("infoUrl")));
            String mime = stringField(info, symbol("infoMime"));
            String filename = stringField(info, symbol("infoFileName"));
            long size = longField(info, symbol("infoTotalBytes"));
            String referer = gurl(objectField(info, symbol("infoReferrer")));
            if (!handOff(url, mime, filename, size, null, referer, null)) return false;
            // Native code is still inside its creation callback; cancel on the next loop.
            new Handler(Looper.getMainLooper()).post(() -> cancel(contentId));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Called when Brave's download settings open. */
    public static void bindSettings(Object fragment) {
        try {
            Context context = fragmentContext(fragment);
            if (context == null) return;
            Object enabled = findPreference(fragment, "brave_external_downloader");
            Object app = findPreference(fragment, "brave_external_downloader_app");
            Object size = findPreference(fragment, "brave_external_downloader_size");
            if (enabled != null) {
                setChecked(enabled, enabled());
                setChangeListener(enabled, (preference, value) -> {
                    prefs(context).edit().putBoolean(KEY_ENABLED, Boolean.TRUE.equals(value)).apply();
                    refreshSummaries(context, app, size);
                    return true;
                });
            }
            if (app != null) {
                setClickListener(app, preference -> {
                    openPicker(context);
                    return true;
                });
            }
            if (size != null) {
                setClickListener(size, preference -> {
                    BraveExternalDownloaderActivity.openSize(context);
                    return true;
                });
            }
            refreshSummaries(context, app, size);
        } catch (Throwable ignored) {
        }
    }

    static boolean enabled() {
        Context context = BraveStrings.application();
        return context != null && prefs(context).getBoolean(KEY_ENABLED, false);
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static long minSize(Context context) {
        return prefs(context).getLong(KEY_MIN_SIZE, DEFAULT_MIN_SIZE);
    }

    static String chosenPackage(Context context) {
        String value = prefs(context).getString(KEY_PACKAGE, "");
        return value == null ? "" : value;
    }

    static void refreshSummaries(Context context, Object app, Object size) {
        if (app != null) setSummary(app, appSummary(context));
        if (size != null) setSummary(size, sizeSummary(context));
    }

    static String appSummary(Context context) {
        String pkg = chosenPackage(context);
        if (pkg.isEmpty()) return BraveStrings.get(context, "brave_external_downloader_ask", "Always ask");
        try {
            PackageManager pm = context.getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
        } catch (Throwable ignored) {
            return pkg;
        }
    }

    static String sizeSummary(Context context) {
        long size = minSize(context);
        if (size <= 0) return BraveStrings.get(context, "brave_external_downloader_size_all", "All files");
        if (size % (1024L * 1024L) == 0) return (size / (1024L * 1024L)) + " MiB";
        if (size % 1024L == 0) return (size / 1024L) + " KiB";
        return size + " B";
    }

    static List<AppChoice> downloaders(Context context) {
        Map<String, AppChoice> found = new LinkedHashMap<>();
        PackageManager pm = context.getPackageManager();
        collect(pm, found, viewIntent("https://example.com/file.bin", "application/octet-stream"));
        collect(pm, found, sendIntent("https://example.com/file.bin"));
        found.remove(context.getPackageName());
        return new ArrayList<>(found.values());
    }

    private static void collect(PackageManager pm, Map<String, AppChoice> found, Intent intent) {
        List<ResolveInfo> matches;
        try {
            matches = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY);
        } catch (Throwable ignored) {
            return;
        }
        for (ResolveInfo info : matches) {
            if (info.activityInfo == null) continue;
            String pkg = info.activityInfo.packageName;
            if (pkg == null || found.containsKey(pkg)) continue;
            CharSequence label = info.loadLabel(pm);
            found.put(pkg, new AppChoice(pkg, label == null ? pkg : label.toString()));
        }
    }

    private static boolean handOff(
            String url,
            String mime,
            String filename,
            long size,
            String cookie,
            String referer,
            String userAgent) {
        Context context = BraveStrings.application();
        if (context == null || !isHttp(url)) return false;
        // Leave PDFs to Brave so inline viewing still works.
        if (mime != null && "application/pdf".equalsIgnoreCase(mime)) return false;
        if (!sizeAllowed(context, size)) return false;
        // A URL handed off moments ago that comes back to Brave would loop; keep it here instead.
        long now = SystemClock.elapsedRealtime();
        if (url.equals(lastUrl) && now - lastHandOff < LOOP_WINDOW_MS) return false;
        // Brave names the file only after the download is created; downloaders that get no
        // name cut one out of the query string, so derive it from the URL like Chromium does.
        if (filename == null || filename.isEmpty()) filename = URLUtil.guessFileName(url, null, mime);
        // Never use CookieManager or WebSettings: loading the system WebView inside Brave
        // kills the process. URLUtil is plain string handling.
        if (!launch(context, url, mime, filename, cookie, referer, userAgent)) return false;
        lastUrl = url;
        lastHandOff = now;
        return true;
    }

    private static final long LOOP_WINDOW_MS = 10_000L;
    private static String lastUrl;
    private static long lastHandOff;

    private static boolean sizeAllowed(Context context, long size) {
        long min = minSize(context);
        if (min <= 0) return true;
        // Brave reports 0 or -1 when the server sends no length; hand those off too.
        if (size <= 0) return true;
        return size >= min;
    }

    private static boolean launch(
            Context context,
            String url,
            String mime,
            String filename,
            String cookie,
            String referer,
            String userAgent) {
        String pkg = chosenPackage(context);
        Intent intent = prefersSend(pkg) ? sendIntent(url) : viewIntent(url, mime);
        if (!pkg.isEmpty()) intent.setPackage(pkg);
        putDownloadExtras(intent, filename, cookie, referer, userAgent);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            if (pkg.isEmpty()) {
                // Brave handles VIEW of web URLs itself; without this it can pick itself and loop.
                ArrayList<ComponentName> own = new ArrayList<>();
                for (ResolveInfo info : context.getPackageManager().queryIntentActivities(intent, 0)) {
                    if (info.activityInfo != null && context.getPackageName().equals(info.activityInfo.packageName)) {
                        own.add(new ComponentName(info.activityInfo.packageName, info.activityInfo.name));
                    }
                }
                Intent chooser = Intent.createChooser(
                        intent,
                        BraveStrings.get(context, "brave_external_downloader_chooser", "Download with"));
                if (!own.isEmpty()) {
                    chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, own.toArray(new ComponentName[0]));
                }
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(chooser);
            } else {
                context.startActivity(intent);
            }
            return true;
        } catch (ActivityNotFoundException missing) {
            if (!pkg.isEmpty() && prefersSend(pkg)) {
                try {
                    Intent fallback = viewIntent(url, mime);
                    fallback.setPackage(pkg);
                    putDownloadExtras(fallback, filename, cookie, referer, userAgent);
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(fallback);
                    return true;
                } catch (Throwable ignored) {
                    return false;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Names the patch resolved from Brave's bytecode structure, as key=value pairs separated by
     * ';'. The patch replaces this body; unpatched it is empty and the handoff stays off.
     */
    static String symbols() {
        return "";
    }

    private static Map<String, String> symbolMap;

    static String symbol(String key) {
        Map<String, String> map = symbolMap;
        if (map == null) {
            map = new LinkedHashMap<>();
            for (String pair : symbols().split(";")) {
                int split = pair.indexOf('=');
                if (split > 0) map.put(pair.substring(0, split), pair.substring(split + 1));
            }
            symbolMap = map;
        }
        String value = map.get(key);
        if (value == null || value.isEmpty()) throw new IllegalStateException("Missing symbol " + key);
        return value;
    }

    /** OfflineContentAggregatorFactory.get(): the bridge that owns cancelDownload(ContentId). */
    private static Object aggregator() throws Exception {
        Method getter = Class.forName(symbol("factoryClass")).getDeclaredMethod(symbol("factoryMethod"));
        getter.setAccessible(true);
        return getter.invoke(null);
    }

    private static Method cancelMethod(Object aggregator) throws Exception {
        Class<?> contentId = Class.forName(symbol("contentIdClass"));
        Method cancel = aggregator.getClass().getDeclaredMethod(symbol("cancelMethod"), contentId);
        cancel.setAccessible(true);
        return cancel;
    }

    private static boolean cancelAvailable() {
        try {
            Object aggregator = aggregator();
            return aggregator != null && cancelMethod(aggregator) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void cancel(Object contentId) {
        try {
            Object aggregator = aggregator();
            if (aggregator != null) cancelMethod(aggregator).invoke(aggregator, contentId);
        } catch (Throwable ignored) {
        }
    }

    private static Intent viewIntent(String url, String mime) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        if (mime != null && !mime.isEmpty() && !"application/octet-stream".equalsIgnoreCase(mime)) {
            intent.setDataAndType(Uri.parse(url), mime);
        }
        return intent;
    }

    private static Intent sendIntent(String url) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, url);
        return intent;
    }

    private static void putDownloadExtras(
            Intent intent, String filename, String cookie, String referer, String userAgent) {
        if (filename != null && !filename.isEmpty()) {
            intent.putExtra(Intent.EXTRA_TITLE, filename);
            intent.putExtra("com.android.extra.filename", filename);
            intent.putExtra("filename", filename);
        }
        if (cookie != null && !cookie.isEmpty()) {
            intent.putExtra("cookie", cookie);
            intent.putExtra("Cookie", cookie);
        }
        if (referer != null && !referer.isEmpty()) {
            intent.putExtra("referer", referer);
            intent.putExtra("Referer", referer);
        }
        if (userAgent != null && !userAgent.isEmpty()) {
            intent.putExtra("User-Agent", userAgent);
            intent.putExtra("userAgent", userAgent);
        }
    }

    private static boolean prefersSend(String pkg) {
        if (pkg == null || pkg.isEmpty()) return false;
        String lower = pkg.toLowerCase(Locale.US);
        return lower.contains("abdownloadmanager") || lower.contains("abdm") || lower.contains("seal");
    }

    private static boolean isHttp(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(Locale.US);
        return lower.startsWith("https://") || lower.startsWith("http://");
    }

    private static String gurl(Object gurl) {
        if (gurl == null) return "";
        try {
            Method getter = gurl.getClass().getDeclaredMethod(symbol("gurlSpec"));
            getter.setAccessible(true);
            Object spec = getter.invoke(gurl);
            return spec instanceof String ? (String) spec : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static Object objectField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static String stringField(Object target, String name) throws Exception {
        Object value = objectField(target, name);
        return value instanceof String ? (String) value : "";
    }

    private static boolean booleanField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.getBoolean(target);
    }

    private static int intField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(target);
    }

    private static long longField(Object target, String name) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.getLong(target);
    }

    private static Context fragmentContext(Object fragment) {
        try {
            Object context = fragment.getClass().getMethod("getContext").invoke(fragment);
            if (context instanceof Context) return (Context) context;
        } catch (Throwable ignored) {
        }
        try {
            Object activity = fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (activity instanceof Activity) return (Activity) activity;
        } catch (Throwable ignored) {
        }
        return BraveStrings.application();
    }

    private static Object findPreference(Object fragment, String key) {
        for (Method method : fragment.getClass().getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length != 1 || params[0] != CharSequence.class) continue;
            if (!method.getReturnType().getName().contains("Preference")) continue;
            try {
                Object preference = method.invoke(fragment, key);
                if (preference != null) return preference;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static void setChecked(Object preference, boolean checked) {
        try {
            preference.getClass().getMethod("setChecked", boolean.class).invoke(preference, checked);
            return;
        } catch (Throwable ignored) {
        }
        // Brave obfuscates TwoStatePreference: its only public (boolean) setter is setChecked.
        try {
            for (Class<?> type = preference.getClass(); type != null; type = type.getSuperclass()) {
                Class<?> parent = type.getSuperclass();
                if (parent == null || !PREFERENCE.equals(parent.getName())) continue;
                Method setter = null;
                for (Method method : type.getDeclaredMethods()) {
                    if (!Modifier.isPublic(method.getModifiers()) || Modifier.isStatic(method.getModifiers())) continue;
                    if (method.getReturnType() != void.class) continue;
                    Class<?>[] params = method.getParameterTypes();
                    if (params.length != 1 || params[0] != boolean.class) continue;
                    if (setter != null) return;
                    setter = method;
                }
                if (setter != null) setter.invoke(preference, checked);
                return;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void setSummary(Object preference, String summary) {
        try {
            summaryBridge(preference, summary);
        } catch (Throwable ignored) {
        }
    }

    /** The patch replaces this body with a call to Brave's obfuscated Preference.setSummary. */
    static void summaryBridge(Object preference, CharSequence summary) {
        try {
            preference.getClass().getMethod("setSummary", CharSequence.class).invoke(preference, summary);
        } catch (Throwable ignored) {
        }
    }

    private static void setClickListener(Object preference, Click click) {
        setListener(preference, click, 1);
    }

    private static void setChangeListener(Object preference, Change change) {
        setListener(preference, change, 2);
    }

    /**
     * Brave obfuscates the listener setters and interfaces, so this sets the Preference field
     * whose interface has one method taking (Preference) for clicks or (Preference, Object)
     * for changes, both returning boolean.
     */
    private static void setListener(Object preference, Object handler, int arity) {
        try {
            Class<?> base = preference.getClass();
            while (base != null && !PREFERENCE.equals(base.getName())) base = base.getSuperclass();
            if (base == null) return;
            for (Field field : base.getDeclaredFields()) {
                Class<?> type = field.getType();
                if (!type.isInterface() || Modifier.isStatic(field.getModifiers())) continue;
                Method[] methods = type.getMethods();
                if (methods.length != 1 || methods[0].getReturnType() != boolean.class) continue;
                Class<?>[] params = methods[0].getParameterTypes();
                if (params.length != arity || params[0] != base) continue;
                if (arity == 2 && params[1] != Object.class) continue;
                Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                        type.getClassLoader(),
                        new Class<?>[] {type},
                        (proxyObject, method, args) -> {
                            if (method.getDeclaringClass() == Object.class) {
                                switch (method.getName()) {
                                    case "equals": return proxyObject == args[0];
                                    case "hashCode": return System.identityHashCode(proxyObject);
                                    default: return "BraveExternalDownloaderListener";
                                }
                            }
                            if (handler instanceof Click && args != null && args.length == 1) {
                                return ((Click) handler).onClick(args[0]);
                            }
                            if (handler instanceof Change && args != null && args.length == 2) {
                                return ((Change) handler).onChange(args[0], args[1]);
                            }
                            return false;
                        });
                field.setAccessible(true);
                field.set(preference, proxy);
                return;
            }
        } catch (Throwable ignored) {
        }
    }

    private static void openPicker(Context context) {
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), BraveExternalDownloaderActivity.class.getName());
        intent.putExtra(BraveExternalDownloaderActivity.EXTRA_MODE, BraveExternalDownloaderActivity.MODE_APP);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    interface Click {
        boolean onClick(Object preference);
    }

    interface Change {
        boolean onChange(Object preference, Object value);
    }

    static final class AppChoice {
        final String packageName;
        final String label;

        AppChoice(String packageName, String label) {
            this.packageName = packageName;
            this.label = label;
        }
    }
}
