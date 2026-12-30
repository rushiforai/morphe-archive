package app.template.extension.chromiumdownloads;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Browser;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Offers to hand a new download to another app (a download manager) in Chromium-based browsers.
 *
 * <p>Chromium tells Java about a download only after its own transfer has started: native builds the item with
 * {@code DownloadInfo.createDownloadInfo(...)} and then calls {@code DownloadManagerService.onDownloadItemCreated} or
 * {@code onDownloadItemUpdated}, both synchronously on the UI thread. {@link #capture} records the last built info;
 * the item hooks take it. A new item is offered once it has a target path, so the browser's own prompts ("Download
 * file again?", the location dialog) are answered first. When an app other than a browser can open the link, a
 * chooser lists this browser first and those apps;
 * picking an app opens the link there and cancels the browser's download with the same intent its notification's
 * Cancel button sends. Cookies and the request method never reach Java, so the first entry keeps downloads that need a
 * login, or come from a form, in the browser. Incognito, blob: and data: downloads and finished items are left alone.
 */
@SuppressWarnings("unused")
public final class ExternalDownloads {
    private static final String TAG = "HevalDownloads";
    private static final int STATE_IN_PROGRESS = 0;
    private static final int STATE_COMPLETE = 1;
    private static final int STATE_CANCELLED = 2;
    private static final String DOWNLOAD = "org.chromium.chrome.browser.download.";
    private static final int MATCH_ALL = 0x20000;

    private static volatile WeakReference<Activity> resumed;
    private static volatile Context appContext;

    // The info native built last (UI thread only).
    private static String lastGuid;
    private static String lastFileName;
    private static String lastFilePath;
    private static Object lastUrl;
    private static String lastMime;
    private static Object lastOtrProfile;
    private static int lastState = -1;
    private static Object lastReferrer;

    private static final Set<String> seen = new LinkedHashSet<>();
    // New downloads whose target the browser is still settling (its own "Download file again?" or location prompt).
    private static final Set<String> waiting = new LinkedHashSet<>();

    // The chooser on screen (main thread only). Starting a download can bring another screen of the browser to the
    // front (Brave opens its Downloads page), which would hide it; a screen resumed shortly after gets it instead.
    private static final long FOLLOW_MS = 5000;
    private static final long OFFER_DELAY_MS = 400;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static AlertDialog shownDialog;
    private static Pending shownPending;
    private static long shownAt;
    private static Method specMethod;
    // Downloads a chooser is (about to be) shown for, and those the browser finished before the user chose.
    private static final Set<String> offered = new LinkedHashSet<>();
    private static final Set<String> closed = new LinkedHashSet<>();

    private ExternalDownloads() {
    }

    /** The name of GURL's spec getter in this build. Rewritten at patch time to {@code return "<name>"}. */
    public static String specGetter() {
        return "";
    }

    /** SplitChromeApplication.onCreate: track the resumed activity, which shows the chooser. */
    public static void onApplicationCreate(Application application) {
        try {
            appContext = application.getApplicationContext();
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity activity) {
                    resumed = new WeakReference<>(activity);
                    follow(activity);
                }
                @Override public void onActivityPaused(Activity activity) {
                    WeakReference<Activity> current = resumed;
                    if (current != null && current.get() == activity) resumed = null;
                    AlertDialog dialog = shownDialog;
                    if (dialog != null && dialog.getOwnerActivity() == activity) {
                        MAIN.postDelayed(() -> {
                            WeakReference<Activity> now = resumed;
                            Activity next = now == null ? null : now.get();
                            if (next != null) follow(next);
                        }, 300);
                    }
                }
                @Override public void onActivityCreated(Activity activity, Bundle state) { }
                @Override public void onActivityStarted(Activity activity) { }
                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                @Override public void onActivityDestroyed(Activity activity) {
                    AlertDialog dialog = shownDialog;
                    if (dialog != null && dialog.getOwnerActivity() == activity) {
                        shownDialog = null;
                        shownPending = null;
                        try {
                            dialog.dismiss();
                        } catch (Throwable ignored) {
                            // Its window may already be gone with the activity.
                        }
                    }
                }
            });
        } catch (Throwable failure) {
            Log.e(TAG, "onApplicationCreate", failure);
        }
    }

    /**
     * Start of DownloadInfo.createDownloadInfo, with all its arguments (Chromium types as Object). Called for every
     * created item and every progress update, so it only stores references.
     */
    public static void capture(String guid, String fileName, String filePath, Object url, String mimeType,
                               long bytesReceived, long bytesTotal, Object otrProfileId, int state, int percent,
                               boolean isPaused, boolean hasUserGesture, boolean isResumable, boolean isParallel,
                               Object originalUrl, Object referrerUrl, long timeRemaining, long lastAccessTime,
                               int dangerType, boolean flag1, int int2, boolean flag2, boolean flag3) {
        lastGuid = guid;
        lastFileName = fileName;
        lastFilePath = filePath;
        lastUrl = url;
        lastMime = mimeType;
        lastOtrProfile = otrProfileId;
        lastState = state;
        lastReferrer = referrerUrl;
    }

    /** Start of DownloadManagerService.onDownloadItemCreated: the info captured last belongs to this item. */
    public static void onItemCreated() {
        try {
            String guid = lastGuid;
            Log.d(TAG, "item created: state=" + lastState + " otr=" + (lastOtrProfile != null) + " target="
                    + !isEmpty(lastFilePath));
            if (guid == null || lastState != STATE_IN_PROGRESS || lastOtrProfile != null) return;
            if (!remember(seen, guid)) return;
            if (!isHttp(spec(lastUrl))) {
                Log.d(TAG, "skipped: not an http(s) link");
                return;
            }
            if (isEmpty(lastFilePath)) {
                // The browser may still ask the user something about this download; offer once it has a target.
                remember(waiting, guid);
                return;
            }
            offerLast(guid);
        } catch (Throwable failure) {
            Log.e(TAG, "onItemCreated", failure);
        }
    }

    /** Start of DownloadManagerService.onDownloadItemUpdated: offer a waiting download once its target is set. */
    public static void onItemUpdated() {
        try {
            String guid = lastGuid;
            if (guid == null) return;
            if ((lastState == STATE_COMPLETE || lastState == STATE_CANCELLED) && offered.remove(guid)) {
                // The browser finished (or the user cancelled) first: the chooser has nothing left to hand off.
                remember(closed, guid);
                MAIN.post(() -> close(guid));
                return;
            }
            if (waiting.isEmpty() || !waiting.contains(guid)) return;
            if (lastState != STATE_IN_PROGRESS) {
                waiting.remove(guid);
                return;
            }
            if (isEmpty(lastFilePath)) return;
            waiting.remove(guid);
            offerLast(guid);
        } catch (Throwable failure) {
            Log.e(TAG, "onItemUpdated", failure);
        }
    }

    private static void offerLast(String guid) {
        String url = spec(lastUrl);
        if (!isHttp(url)) return;
        final Pending pending = new Pending(guid, url, emptyToNull(lastMime), emptyToNull(lastFileName), spec(lastReferrer));
        remember(offered, guid);
        MAIN.postDelayed(() -> offer(pending), OFFER_DELAY_MS);
    }

    private static void close(String guid) {
        try {
            AlertDialog dialog = shownDialog;
            Pending pending = shownPending;
            if (dialog == null || pending == null || !guid.equals(pending.guid)) return;
            shownDialog = null;
            shownPending = null;
            Activity owner = dialog.getOwnerActivity();
            if (owner != null && (owner.isFinishing() || owner.isDestroyed())) return;
            dialog.dismiss();
            Log.d(TAG, "chooser closed: the browser finished the download first");
        } catch (Throwable failure) {
            Log.e(TAG, "close", failure);
        }
    }

    /** Adds a guid to a bounded set; false when it was already there. */
    private static boolean remember(Set<String> set, String guid) {
        if (!set.add(guid)) return false;
        if (set.size() > 200) {
            Iterator<String> oldest = set.iterator();
            oldest.next();
            oldest.remove();
        }
        return true;
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private static final class Pending {
        final String guid;
        final String url;
        final String mime;
        final String fileName;
        final String referrer;

        Pending(String guid, String url, String mime, String fileName, String referrer) {
            this.guid = guid;
            this.url = url;
            this.mime = mime;
            this.fileName = fileName;
            this.referrer = referrer;
        }
    }

    private static void offer(Pending pending) {
        if (closed.contains(pending.guid)) return;
        WeakReference<Activity> current = resumed;
        Activity activity = current == null ? null : current.get();
        if (activity == null || activity.isFinishing()) {
            Log.d(TAG, "skipped: no resumed activity");
            return;
        }
        try {
            List<ResolveInfo> apps = downloaders(activity, pending);
            Log.d(TAG, "apps that open the download: " + apps.size());
            if (apps.isEmpty()) return;
            PackageManager pm = activity.getPackageManager();
            CharSequence[] labels = new CharSequence[apps.size() + 1];
            Drawable[] icons = new Drawable[apps.size() + 1];
            labels[0] = activity.getApplicationInfo().loadLabel(pm);
            icons[0] = activity.getApplicationInfo().loadIcon(pm);
            for (int i = 0; i < apps.size(); i++) {
                labels[i + 1] = apps.get(i).loadLabel(pm);
                icons[i + 1] = apps.get(i).loadIcon(pm);
            }
            String title = pending.fileName != null ? "Download " + pending.fileName + " with" : "Download with";
            AlertDialog.Builder builder = new AlertDialog.Builder(activity);
            AlertDialog dialog = builder
                    .setTitle(title)
                    .setAdapter(rows(builder.getContext(), labels, icons), (d, which) -> {
                        if (which > 0) handOff(activity, apps.get(which - 1), pending);
                    })
                    .create();
            dialog.setOnDismissListener(d -> {
                if (shownDialog == d) {
                    shownDialog = null;
                    shownPending = null;
                }
            });
            dialog.setOwnerActivity(activity);
            dialog.show();
            shownDialog = dialog;
            shownPending = pending;
            shownAt = android.os.SystemClock.uptimeMillis();
        } catch (Throwable failure) {
            Log.e(TAG, "offer", failure);
        }
    }

    /**
     * The chooser rows: each app's icon and name at the size of Android's own app chooser. The browser theme's list
     * text is much smaller than that (#288), so the size is set here instead of taken from the theme.
     */
    private static ArrayAdapter<CharSequence> rows(Context context, CharSequence[] labels, Drawable[] icons) {
        final float density = context.getResources().getDisplayMetrics().density;
        final int iconSize = Math.round(32 * density);
        final int gap = Math.round(16 * density);
        final int minHeight = Math.round(56 * density);
        return new ArrayAdapter<CharSequence>(context, android.R.layout.select_dialog_item, android.R.id.text1, labels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                try {
                    TextView text = (TextView) row.findViewById(android.R.id.text1);
                    text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                    text.setMinHeight(minHeight);
                    Drawable icon = icons[position];
                    if (icon != null) {
                        icon = icon.mutate();
                        icon.setBounds(0, 0, iconSize, iconSize);
                    }
                    text.setCompoundDrawablesRelative(icon, null, null, null);
                    text.setCompoundDrawablePadding(gap);
                } catch (Throwable failure) {
                    Log.e(TAG, "chooser row", failure);
                }
                return row;
            }
        };
    }

    /** A screen resumed while the chooser just shown sits on another one: move the chooser to it. */
    private static void follow(Activity activity) {
        try {
            AlertDialog dialog = shownDialog;
            Pending pending = shownPending;
            if (dialog == null || pending == null || dialog.getOwnerActivity() == activity) return;
            if (android.os.SystemClock.uptimeMillis() - shownAt > FOLLOW_MS) return;
            shownDialog = null;
            shownPending = null;
            dialog.dismiss();
            offer(pending);
        } catch (Throwable failure) {
            Log.e(TAG, "follow", failure);
        }
    }

    /**
     * Activities that open the download's link and type, without browser activities (they also open a plain web page)
     * or this app. Compared per activity, like Android Components' downloads chooser: 1DM, for one, ships a built-in
     * browser activity next to its download handler.
     */
    static List<ResolveInfo> downloaders(Context context, Pending pending) {
        PackageManager pm = context.getPackageManager();
        Set<String> browsers = new HashSet<>();
        for (String page : new String[]{"http://www.mozilla.org/index.html", "https://www.mozilla.org/index.html"}) {
            for (ResolveInfo info : pm.queryIntentActivities(new Intent(Intent.ACTION_VIEW, Uri.parse(page)), MATCH_ALL)) {
                browsers.add(info.activityInfo.packageName + "/" + info.activityInfo.name);
            }
        }
        List<ResolveInfo> result = new ArrayList<>();
        Set<String> listed = new HashSet<>();
        for (ResolveInfo info : pm.queryIntentActivities(viewIntent(pending), MATCH_ALL)) {
            String pkg = info.activityInfo.packageName;
            String component = pkg + "/" + info.activityInfo.name;
            if (!info.activityInfo.exported || pkg.equals(context.getPackageName()) || browsers.contains(component)) continue;
            if (listed.add(component)) result.add(info);
        }
        return result;
    }

    private static Intent viewIntent(Pending pending) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri uri = Uri.parse(pending.url);
        if (pending.mime != null) intent.setDataAndTypeAndNormalize(uri, pending.mime);
        else intent.setData(uri);
        return intent;
    }

    private static void handOff(Activity activity, ResolveInfo app, Pending pending) {
        Intent intent = viewIntent(pending);
        intent.setClassName(app.activityInfo.packageName, app.activityInfo.name);
        intent.addCategory(Intent.CATEGORY_BROWSABLE);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (pending.referrer != null && isHttp(pending.referrer)) {
            Bundle headers = new Bundle();
            headers.putString("Referer", pending.referrer);
            intent.putExtra(Browser.EXTRA_HEADERS, headers);
        }
        if (pending.fileName != null) intent.putExtra(Intent.EXTRA_TITLE, pending.fileName);
        try {
            activity.startActivity(intent);
        } catch (Throwable failure) {
            Log.e(TAG, "handOff", failure);
            Toast.makeText(activity, "Could not open " + app.loadLabel(activity.getPackageManager()), Toast.LENGTH_SHORT).show();
            return; // keep the browser's download
        }
        cancel(activity, pending.guid);
    }

    /** The intent the download notification's Cancel button sends (regular profile). */
    private static void cancel(Context context, String guid) {
        try {
            Intent cancel = new Intent(DOWNLOAD + "DOWNLOAD_CANCEL");
            cancel.setComponent(new ComponentName(context.getPackageName(), DOWNLOAD + "DownloadBroadcastManager"));
            cancel.putExtra(DOWNLOAD + "DownloadContentId_Id", guid);
            cancel.putExtra(DOWNLOAD + "DownloadContentId_Namespace", "LEGACY_DOWNLOAD");
            cancel.putExtra(DOWNLOAD + "IS_OFF_THE_RECORD", false);
            context.startService(cancel);
        } catch (Throwable failure) {
            Log.e(TAG, "cancel", failure);
        }
    }

    private static String spec(Object gurl) {
        if (gurl == null) return null;
        try {
            Method method = specMethod;
            if (method == null || method.getDeclaringClass() != gurl.getClass()) {
                String name = specGetter();
                if (name == null || name.isEmpty()) return null;
                try {
                    method = gurl.getClass().getMethod(name);
                } catch (NoSuchMethodException notPublic) {
                    method = gurl.getClass().getDeclaredMethod(name);
                    method.setAccessible(true);
                }
                specMethod = method;
            }
            Object value = method.invoke(gurl);
            return value instanceof String ? (String) value : null;
        } catch (Throwable failure) {
            Log.e(TAG, "spec", failure);
            return null;
        }
    }

    static boolean isHttp(String url) {
        if (url == null) return false;
        String lower = url.toLowerCase(java.util.Locale.ROOT);
        return lower.startsWith("https://") || lower.startsWith("http://");
    }

    private static String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
