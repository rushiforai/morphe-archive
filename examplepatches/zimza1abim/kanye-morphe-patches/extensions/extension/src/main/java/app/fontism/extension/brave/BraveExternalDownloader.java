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
 * Context menu downloads ("save link as", "save image", "save video") and the Android
 * DownloadManager entry point are intercepted before Brave starts a download: with a chosen
 * downloader app they go straight to that app and Brave's own download never starts. Every other
 * download is observed in DownloadManagerService.onDownloadItemCreated, where a chosen app gets
 * the download directly and the Brave item is cancelled. In "always ask" mode the picker is shown
 * first and Brave's item is paused while it is open: choosing another app or closing the picker
 * cancels it, and "Download in Brave" resumes it in place. Private (incognito) downloads are never
 * handed off. Obfuscated field and method names come from {@link #symbols()}, which the patch fills
 * in.
 */
public final class BraveExternalDownloader {
    static final String PREFS = "brave_external_downloader";
    static final String KEY_ENABLED = "enabled";
    static final String KEY_PACKAGE = "package";
    static final String KEY_MIN_SIZE = "min_size";
    static final long DEFAULT_MIN_SIZE = 1024L * 1024L;

    private static final String DOWNLOAD_INFO =
            "org.chromium.chrome.browser.download.DownloadInfo";
    private static final String DOWNLOAD_CONTROLLER =
            "org.chromium.chrome.browser.download.DownloadController";
    private static final String CONTEXT_MENU_PARAMS =
            "org.chromium.components.embedder_support.contextmenu.ContextMenuParams";
    private static final int STATE_IN_PROGRESS = 0;
    private static final String PREFERENCE = "androidx.preference.Preference";

    private static final String KIND_CREATED = "created";
    private static final String KIND_ENQUEUE = "enqueue";
    private static final String LOG_TAG = "BraveExtDl";

    /** Picker entries waiting for the user, keyed by token. */
    private static final Map<String, Pending> PENDING = new LinkedHashMap<>();
    private static long pendingSequence;

    private static final long LOOP_WINDOW_MS = 10_000L;
    private static String lastUrl;
    private static long lastHandOff;
    /** Brave opens its downloads screen right after a download starts from another app. */
    private static final long DOWNLOADS_PAGE_WINDOW_MS = 5_000L;
    /** A download given back to Brave from the picker, which the next enqueue must not intercept. */
    private static String resumeUrl;
    private static long resumeAt;
    private static final long RESUME_WINDOW_MS = 60_000L;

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
            Context context = BraveStrings.application();
            if (context == null) return false;
            String spec = gurl(url);
            if (resuming(spec)) {
                resumeUrl = null;
                return false;
            }
            String referer = gurl(referrer);
            // This entry point is Chromium's Android DownloadManager GET path.
            // Chromium has not reported a length on this path yet.
            if (!eligible(context, spec, mime, -1L)) return false;
            String name = fileName(spec, mime, filename);
            String pkg = chosenPackage(context);
            if (!pkg.isEmpty()) {
                if (!launchDirect(context, pkg, spec, mime, name, cookie, referer, userAgent)) return false;
                remember(spec);
                android.util.Log.i(LOG_TAG, "handoff via enqueue entry to " + pkg);
                return true;
            }
            // "Always ask": Brave's enqueue stays skipped while the picker is open. Backing out of
            // the picker calls this entry point again so Brave downloads the file itself.
            Pending pending = new Pending(
                    KIND_ENQUEUE, spec, mime, name, cookie, referer, userAgent, null,
                    new Object[] {url, userAgent, filename, mime, cookie, referrer});
            if (!startPicker(context, pending)) return false;
            remember(spec);
            android.util.Log.i(LOG_TAG, "picker opened for enqueue entry");
            return true;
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
            // Private tabs keep their downloads in Brave: an external app would get the URL and
            // store the file outside private mode.
            if (objectField(info, symbol("infoOtr")) != null) return false;
            // History entries are also reported here; only a download that just started is handed off.
            if (intField(info, symbol("infoState")) != STATE_IN_PROGRESS) return false;
            if (booleanField(info, symbol("infoTransient"))) return false;
            Object contentId = objectField(info, symbol("infoContentId"));
            if (contentId == null) return false;
            String url = gurl(objectField(info, symbol("infoUrl")));
            // The user chose "Download in Brave" in the picker; this is that download.
            if (resuming(url)) {
                resumeUrl = null;
                return false;
            }
            String mime = stringField(info, symbol("infoMime"));
            String filename = stringField(info, symbol("infoFileName"));
            long size = longField(info, symbol("infoTotalBytes"));
            String referer = gurl(objectField(info, symbol("infoReferrer")));
            Context context = BraveStrings.application();
            if (context == null || !eligible(context, url, mime, size)) return false;
            String name = fileName(url, mime, filename);
            String pkg = chosenPackage(context);
            if (!pkg.isEmpty()) {
                if (!launchDirect(context, pkg, url, mime, name, null, referer, null)) return false;
                remember(url);
                // Native code is still inside its creation callback; cancel on the next loop.
                new Handler(Looper.getMainLooper()).post(() -> cancel(contentId));
                android.util.Log.i(LOG_TAG, "handoff after create to " + pkg);
                return true;
            }
            // "Always ask": Brave's item is paused while the picker is open. "Brave" in the picker
            // resumes it as Brave started it; another app or closing the picker cancels it.
            Pending pending = new Pending(
                    KIND_CREATED, url, mime, name, null, referer, null, contentId, null);
            if (!startPicker(context, pending)) return false;
            remember(url);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (!itemAction("pauseMethod", contentId)) cancel(contentId);
            });
            android.util.Log.i(LOG_TAG, "picker opened for created download");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Context menu populator click. True means the click was handled and Brave must not start its
     * download. Only a chosen downloader app is handled here; "always ask" lets Brave start the
     * download and lets onCreated show the picker with the complete download information.
     */
    public static boolean onContextMenu(Object populator, int itemId) {
        try {
            if (populator == null || !enabled()) return false;
            Context context = BraveStrings.application();
            if (context == null) return false;
            String pkg = chosenPackage(context);
            if (pkg.isEmpty()) return false;
            if (isPrivatePopulator(populator)) return false;
            Object params = fieldOfType(populator, CONTEXT_MENU_PARAMS);
            if (params == null) return false;
            String url;
            if (itemId == resourceId(context, "contextmenu_save_link_as")) {
                url = gurl(objectField(params, symbol("cmUnfiltered")));
                if (url.isEmpty()) url = gurl(objectField(params, symbol("cmLink")));
            } else if (itemId == resourceId(context, "contextmenu_save_image")
                    || itemId == resourceId(context, "contextmenu_save_video")) {
                url = gurl(objectField(params, symbol("cmSrc")));
                if (url.isEmpty()) url = gurl(objectField(params, symbol("cmLink")));
            } else {
                return false;
            }
            if (!eligible(context, url, null, -1L)) return false;
            String referer = gurl(objectField(params, symbol("cmPage")));
            String name = fileName(url, null, null);
            if (!launchDirect(context, pkg, url, null, name, null, referer, null)) return false;
            remember(url);
            android.util.Log.i(LOG_TAG, "context-menu handoff item=" + itemId + " to " + pkg);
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
        collect(pm, found, typedViewIntent("https://example.com/file.bin", OCTET_STREAM));
        collectSend(pm, found, "https://example.com/file.bin");
        found.remove(context.getPackageName());
        return new ArrayList<>(found.values());
    }

    /**
     * Apps for the "Download with" picker. The query always carries a MIME type: a bare web URL
     * also matches every browser, which are not downloaders.
     */
    static List<AppChoice> pickerApps(Context context, String token) {
        Pending pending = token == null ? null : PENDING.get(token);
        if (pending == null) return downloaders(context);
        Map<String, AppChoice> found = new LinkedHashMap<>();
        PackageManager pm = context.getPackageManager();
        if (pending.mime != null && !pending.mime.isEmpty()) {
            collect(pm, found, typedViewIntent(pending.url, pending.mime));
        }
        collect(pm, found, typedViewIntent(pending.url, OCTET_STREAM));
        collectSend(pm, found, pending.url);
        found.remove(context.getPackageName());
        return new ArrayList<>(found.values());
    }

    private static final String OCTET_STREAM = "application/octet-stream";

    private static Intent typedViewIntent(String url, String mime) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(Uri.parse(url), mime);
        return intent;
    }

    /** Share targets are listed only for downloaders that take a URL through ACTION_SEND. */
    private static void collectSend(PackageManager pm, Map<String, AppChoice> found, String url) {
        Map<String, AppChoice> send = new LinkedHashMap<>();
        collect(pm, send, sendIntent(url));
        for (Map.Entry<String, AppChoice> entry : send.entrySet()) {
            if (prefersSend(entry.getKey()) && !found.containsKey(entry.getKey())) {
                found.put(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * The activity of a downloader app that takes this download. Apps such as 1DM also ship a
     * browser that accepts the same web URLs; given only the package, Android can open that
     * browser instead of the download dialog. A component that also answers ACTION_WEB_SEARCH is
     * a browser, so the first matching component that does not is the downloader.
     */
    private static ComponentName downloaderComponent(PackageManager pm, String pkg, String url, String mime) {
        try {
            java.util.Set<String> browsers = new java.util.HashSet<>();
            Intent search = new Intent(Intent.ACTION_WEB_SEARCH);
            search.setPackage(pkg);
            for (ResolveInfo info : pm.queryIntentActivities(search, 0)) {
                if (info.activityInfo != null) browsers.add(info.activityInfo.name);
            }
            List<Intent> queries = new ArrayList<>();
            if (mime != null && !mime.isEmpty()) queries.add(typedViewIntent(url, mime));
            queries.add(typedViewIntent(url, OCTET_STREAM));
            for (Intent query : queries) {
                query.setPackage(pkg);
                for (ResolveInfo info : pm.queryIntentActivities(query, PackageManager.MATCH_DEFAULT_ONLY)) {
                    if (info.activityInfo == null || browsers.contains(info.activityInfo.name)) continue;
                    return new ComponentName(info.activityInfo.packageName, info.activityInfo.name);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * DuplicateDownloadDialogBridge.showDialog, before Brave asks "Download again?" for a file it
     * already has. True answers yes for Brave, so the download goes on to onCreated and the picker
     * (or the chosen app) asks instead. Brave keeps its own prompt in private tabs, for a download
     * the user sent back to Brave from the picker, for PDFs and for files under the minimum size.
     */
    public static boolean acceptDuplicate(Object otrProfileId, long size) {
        try {
            if (otrProfileId != null || resumeUrl != null && resumeActive()) return false;
            if (!enabled() || !cancelAvailable()) return false;
            Context context = BraveStrings.application();
            if (context == null || !sizeAllowed(context, size)) return false;
            // The chosen-app mode lets a URL that just came back from the app stay in Brave.
            if (!chosenPackage(context).isEmpty() && lastHandOff != 0L
                    && SystemClock.elapsedRealtime() - lastHandOff < LOOP_WINDOW_MS) {
                return false;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean resumeActive() {
        return SystemClock.elapsedRealtime() - resumeAt < RESUME_WINDOW_MS;
    }

    private static boolean resuming(String url) {
        return url != null && url.equals(resumeUrl) && resumeActive();
    }

    /**
     * Whether Brave currently draws its UI dark. Brave applies its theme setting to its own
     * activities only, so this reads the configuration of a running Brave activity, listed by
     * Chromium's ApplicationStatus (its only static no-argument method that returns a list).
     * Falls back to Brave's "ui_theme_setting" preference (1 light, 2 dark). Null when unknown.
     */
    static Boolean braveNight(Context context) {
        try {
            Class<?> status = Class.forName("org.chromium.base.ApplicationStatus");
            Method running = null;
            for (Method method : status.getDeclaredMethods()) {
                if (!Modifier.isStatic(method.getModifiers()) || method.getParameterTypes().length != 0) continue;
                if (!List.class.isAssignableFrom(method.getReturnType())) continue;
                if (running != null) {
                    running = null;
                    break;
                }
                running = method;
            }
            if (running != null) {
                running.setAccessible(true);
                Object list = running.invoke(null);
                if (list instanceof List) {
                    for (Object item : (List<?>) list) {
                        if (!(item instanceof Activity) || item instanceof BraveExternalDownloaderActivity) continue;
                        Activity activity = (Activity) item;
                        if (activity.isFinishing()) continue;
                        int mode = activity.getResources().getConfiguration().uiMode
                                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
                        return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int setting = context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                    .getInt("ui_theme_setting", 0);
            if (setting == 2) return Boolean.TRUE;
            if (setting == 1) return Boolean.FALSE;
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Native code is about to open Brave's downloads screen; skip it right after a handoff or picker. */
    public static boolean skipDownloadsPage() {
        try {
            return lastHandOff != 0L
                    && SystemClock.elapsedRealtime() - lastHandOff < DOWNLOADS_PAGE_WINDOW_MS
                    && enabled();
        } catch (Throwable ignored) {
            return false;
        }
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

    /** A download Brave is willing to hand off and that is not a loop back from a recent handoff. */
    private static boolean eligible(Context context, String url, String mime, long size) {
        if (!isHttp(url)) return false;
        // Leave PDFs to Brave so inline viewing still works.
        if (mime != null && "application/pdf".equalsIgnoreCase(mime)) return false;
        if (!sizeAllowed(context, size)) return false;
        return !recentlyHandedOff(url);
    }

    /** Brave names the file only after the download is created; downloaders that get no name
     * cut one out of the query string, so derive it from the URL like Chromium does. */
    private static String fileName(String url, String mime, String filename) {
        if (filename != null && !filename.isEmpty()) return filename;
        // A URL without a file name (GitHub release assets end in a UUID) gives only a made-up
        // name such as "<uuid>.bin"; send none so the downloader reads the server's name.
        String segment = Uri.parse(url).getLastPathSegment();
        if (segment == null || segment.indexOf('.') <= 0) return null;
        return URLUtil.guessFileName(url, null, mime);
    }

    private static void remember(String url) {
        lastUrl = url;
        lastHandOff = SystemClock.elapsedRealtime();
    }

    /** A URL handed off moments ago that comes back to Brave would loop; keep it here instead. */
    private static boolean recentlyHandedOff(String url) {
        if (url == null || !url.equals(lastUrl)
                || SystemClock.elapsedRealtime() - lastHandOff >= LOOP_WINDOW_MS) {
            return false;
        }
        // "Always ask" shows the picker again, which cannot loop on its own; tapping the same
        // link again right after closing the picker must open it again.
        Context context = BraveStrings.application();
        return context == null || !chosenPackage(context).isEmpty();
    }

    private static boolean sizeAllowed(Context context, long size) {
        long min = minSize(context);
        if (min <= 0) return true;
        // Brave reports 0 or -1 when the server sends no length; hand those off too.
        if (size <= 0) return true;
        return size >= min;
    }

    private static boolean launchDirect(
            Context context,
            String pkg,
            String url,
            String mime,
            String filename,
            String cookie,
            String referer,
            String userAgent) {
        if (pkg == null || pkg.isEmpty()) return false;
        Intent intent = prefersSend(pkg) ? sendIntent(url) : viewIntent(url, mime);
        intent.setPackage(pkg);
        if (!prefersSend(pkg)) {
            ComponentName target = downloaderComponent(context.getPackageManager(), pkg, url, mime);
            if (target != null) intent.setComponent(target);
        }
        putDownloadExtras(intent, filename, cookie, referer, userAgent);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException missing) {
            if (!prefersSend(pkg)) return false;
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
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── "Always ask" picker ─────────────────────────────────────────────────────────────────────

    private static boolean startPicker(Context context, Pending pending) {
        pending.token = "extdl-" + (++pendingSequence);
        PENDING.put(pending.token, pending);
        Intent intent = new Intent();
        intent.setClassName(context.getPackageName(), BraveExternalDownloaderActivity.class.getName());
        intent.putExtra(BraveExternalDownloaderActivity.EXTRA_MODE, BraveExternalDownloaderActivity.MODE_PICK);
        intent.putExtra(BraveExternalDownloaderActivity.EXTRA_TOKEN, pending.token);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
            return true;
        } catch (Throwable ignored) {
            PENDING.remove(pending.token);
            return false;
        }
    }

    /** The user picked an app in the picker: launch it and cancel Brave's paused item. */
    static void choosePending(String token, String packageName) {
        if (token == null) return;
        Pending pending = PENDING.remove(token);
        if (pending == null) return;
        Context context = BraveStrings.application();
        boolean launched = context != null && launchDirect(context, packageName, pending.url, pending.mime,
                pending.filename, pending.cookie, pending.referer, pending.userAgent);
        if (!launched) {
            keepInBrave(pending);
            return;
        }
        if (pending.contentId != null) cancel(pending.contentId);
    }

    /** The user closed the picker without a choice: the download is dropped. */
    static void dismissPending(String token) {
        Pending pending = token == null ? null : PENDING.remove(token);
        if (pending != null && pending.contentId != null) cancel(pending.contentId);
    }

    /** "Download in Brave": Brave downloads the file itself. */
    static void keepInBrave(String token) {
        if (token == null) return;
        Pending pending = PENDING.remove(token);
        if (pending != null) keepInBrave(pending);
    }

    private static void keepInBrave(Pending pending) {
        lastHandOff = 0L;
        lastUrl = null;
        // A paused Brave item goes on where it stopped, the same as Brave's own download.
        if (pending.contentId != null && itemAction("resumeMethod", pending.contentId)) return;
        // Otherwise start it again and let it through the hooks and Brave's own prompts.
        resumeUrl = pending.url;
        resumeAt = SystemClock.elapsedRealtime();
        lastHandOff = 0L;
        lastUrl = null;
        if (KIND_CREATED.equals(pending.kind)) {
            Context context = BraveStrings.application();
            if (context == null) return;
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(pending.url));
                intent.setPackage(context.getPackageName());
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            } catch (Throwable ignored) {
            }
            return;
        }
        if (pending.enqueueArgs == null) return;
        try {
            Class<?> controller = Class.forName(DOWNLOAD_CONTROLLER);
            for (Method method : controller.getDeclaredMethods()) {
                if (!"enqueueAndroidDownloadManagerRequest".equals(method.getName())) continue;
                if (method.getParameterTypes().length != 6) continue;
                method.setAccessible(true);
                method.invoke(null, pending.enqueueArgs);
                return;
            }
        } catch (Throwable ignored) {
        }
    }

    static final class Pending {
        final String kind;
        final String url;
        final String mime;
        final String filename;
        final String cookie;
        final String referer;
        final String userAgent;
        final Object contentId;
        final Object[] enqueueArgs;
        String token;

        Pending(
                String kind,
                String url,
                String mime,
                String filename,
                String cookie,
                String referer,
                String userAgent,
                Object contentId,
                Object[] enqueueArgs) {
            this.kind = kind;
            this.url = url;
            this.mime = mime;
            this.filename = filename;
            this.cookie = cookie;
            this.referer = referer;
            this.userAgent = userAgent;
            this.contentId = contentId;
            this.enqueueArgs = enqueueArgs;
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

    /** Pause or resume one Brave download through the aggregator; false when it cannot. */
    private static boolean itemAction(String key, Object contentId) {
        try {
            Object aggregator = aggregator();
            if (aggregator == null) return false;
            Class<?> type = Class.forName(symbol("contentIdClass"));
            Method method = aggregator.getClass().getDeclaredMethod(symbol(key), type);
            method.setAccessible(true);
            method.invoke(aggregator, contentId);
            return true;
        } catch (Throwable ignored) {
            return false;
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

    private static Object fieldOfType(Object target, String className) throws Exception {
        for (Class<?> type = target.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getType().getName().equals(className)) continue;
                field.setAccessible(true);
                return field.get(target);
            }
        }
        return null;
    }

    /** The context menu belongs to a private tab: the populator's tab reports isIncognito(). */
    private static boolean isPrivatePopulator(Object populator) {
        for (Class<?> type = populator.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                Class<?> fieldType = field.getType();
                if (fieldType.isPrimitive() || fieldType.isArray()) continue;
                Method isIncognito;
                try {
                    isIncognito = fieldType.getMethod("isIncognito");
                } catch (Throwable ignored) {
                    continue;
                }
                if (isIncognito.getParameterTypes().length != 0 || isIncognito.getReturnType() != boolean.class) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(populator);
                    if (value != null && Boolean.TRUE.equals(isIncognito.invoke(value))) return true;
                } catch (Throwable ignored) {
                }
            }
        }
        return false;
    }

    private static int resourceId(Context context, String name) {
        try {
            return context.getResources().getIdentifier(name, "id", context.getPackageName());
        } catch (Throwable ignored) {
            return 0;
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
