package app.jumpjump.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@SuppressWarnings("unused")
public final class PatchUpdateChecker {

    public static final String PATCH_VERSION = BuildConfig.PATCH_VERSION;
    private static final String MORPHE_MANAGER_PKG = "app.morphe.manager";
    private static final String RELEASES_API =
            "https://api.github.com/repos/NaxonM/morphe-jumpjump-patches/releases/latest";
    private static final String RELEASES_PAGE =
            "https://github.com/NaxonM/morphe-jumpjump-patches/releases";

    private static final String PREFS_NAME = "morphe_mod_splash";
    private static final String KEY_LAST_CHECK = "update_last_check_ms";
    private static final String KEY_LATEST_TAG = "update_latest_tag";
    private static final String KEY_LATEST_URL = "update_latest_url";
    private static final long CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L;
    private static volatile boolean launchPromptShown = false;

    public interface Callback {
        void onResult(boolean hasUpdate, String latestVersion, String releaseUrl, String statusKey);
    }

    private PatchUpdateChecker() {
    }

    public static void checkAndPromptOnLaunch(final Activity activity) {
        if (activity == null || launchPromptShown) {
            return;
        }
        checkInBackground(activity, false, new Callback() {
            @Override
            public void onResult(boolean hasUpdate, final String latestVersion, final String releaseUrl, String statusKey) {
                if (!hasUpdate || launchPromptShown) {
                    return;
                }
                launchPromptShown = true;
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    showUpdateDialog(activity, latestVersion, releaseUrl);
                } catch (Throwable t) {
                    Log.e("JJ_UPD", "Failed to show update dialog", t);
                }
            }
        });
    }

    public static void checkInBackground(final Activity activity, final boolean force, final Callback callback) {
        if (activity == null) {
            return;
        }
        final Context appCtx = activity.getApplicationContext();
        final SharedPreferences prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        long last = prefs.getLong(KEY_LAST_CHECK, 0L);

        if (!force && last > 0L && (now - last) < CHECK_INTERVAL_MS) {
            final String cachedTag = prefs.getString(KEY_LATEST_TAG, "");
            final String cachedUrl = prefs.getString(KEY_LATEST_URL, RELEASES_PAGE);
            final boolean hasUpdate = isNewer(cachedTag, PATCH_VERSION);
            final String statusKey = cachedTag.isEmpty() ? "no_release" : (hasUpdate ? "available" : "up_to_date");
            Log.i("JJ_UPD", "Using cached result: tag=" + cachedTag + " hasUpdate=" + hasUpdate);
            postResult(activity, callback, hasUpdate, cachedTag, cachedUrl, statusKey);
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection conn = null;
                try {
                    URL url = new URL(RELEASES_API);
                    conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(6000);
                    conn.setReadTimeout(6000);
                    conn.setUseCaches(false);
                    conn.setRequestProperty("Accept", "application/vnd.github+json");
                    conn.setRequestProperty("User-Agent", "jumpjump-morphe-patches/" + PATCH_VERSION);

                    int code = conn.getResponseCode();
                    long ts = System.currentTimeMillis();
                    if (code == 404) {
                        prefs.edit()
                                .putLong(KEY_LAST_CHECK, ts)
                                .putString(KEY_LATEST_TAG, "")
                                .putString(KEY_LATEST_URL, RELEASES_PAGE)
                                .apply();
                        Log.i("JJ_UPD", "No published GitHub release yet (HTTP 404)");
                        postResult(activity, callback, false, "", RELEASES_PAGE, "no_release");
                        return;
                    }
                    if (code < 200 || code >= 300) {
                        Log.w("JJ_UPD", "GitHub release check returned HTTP " + code);
                        postResult(activity, callback, false, "", RELEASES_PAGE, "error");
                        return;
                    }

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();

                    JSONObject obj = new JSONObject(sb.toString());
                    String tag = normalizeVersion(obj.optString("tag_name", ""));
                    String htmlUrl = obj.optString("html_url", RELEASES_PAGE);
                    if (htmlUrl == null || htmlUrl.isEmpty()) {
                        htmlUrl = RELEASES_PAGE;
                    }

                    prefs.edit()
                            .putLong(KEY_LAST_CHECK, ts)
                            .putString(KEY_LATEST_TAG, tag)
                            .putString(KEY_LATEST_URL, htmlUrl)
                            .apply();

                    boolean hasUpdate = isNewer(tag, PATCH_VERSION);
                    String statusKey = tag.isEmpty() ? "no_release" : (hasUpdate ? "available" : "up_to_date");
                    Log.i("JJ_UPD", "Checked latest release: remote=" + tag + " local=" + PATCH_VERSION + " hasUpdate=" + hasUpdate);
                    postResult(activity, callback, hasUpdate, tag, htmlUrl, statusKey);
                } catch (Throwable t) {
                    Log.w("JJ_UPD", "Update check failed: " + t.getClass().getSimpleName());
                    postResult(activity, callback, false, "", RELEASES_PAGE, "error");
                } finally {
                    if (conn != null) {
                        conn.disconnect();
                    }
                }
            }
        }, "jj-patch-update-check").start();
    }

    private static void postResult(
            final Activity activity,
            final Callback callback,
            final boolean hasUpdate,
            final String latestVersion,
            final String releaseUrl,
            final String statusKey
    ) {
        if (callback == null) {
            return;
        }
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (activity.isFinishing() || activity.isDestroyed()) {
                        return;
                    }
                    callback.onResult(hasUpdate, latestVersion, releaseUrl, statusKey);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public static void openMorpheOrReleases(Context context, String releaseUrl) {
        try {
            Intent morpheIntent = context.getPackageManager().getLaunchIntentForPackage(MORPHE_MANAGER_PKG);
            if (morpheIntent != null) {
                morpheIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(morpheIntent);
                return;
            }
        } catch (Throwable ignored) {
        }
        try {
            String target = (releaseUrl != null && !releaseUrl.isEmpty()) ? releaseUrl : RELEASES_PAGE;
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
            web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(web);
        } catch (Throwable t) {
            Log.e("JJ_UPD", "Failed to open Morphe Manager or release URL", t);
        }
    }

    private static void showUpdateDialog(final Activity activity, String latestVersion, final String releaseUrl) {
        String lang = currentLang(activity);
        String title;
        String message;
        String updateBtn;
        String laterBtn;
        if ("fa".equals(lang)) {
            title = "نسخه‌ی جدید پچ در دسترس است";
            message = "نسخه‌ی فعلی: v" + PATCH_VERSION + "\nنسخه‌ی جدید: v" + latestVersion
                    + "\n\nبرای آپدیت، برنامه‌ی Morphe Manager را باز کنید و پچ را دوباره اعمال نمایید.";
            updateBtn = "باز کردن Morphe";
            laterBtn = "بعداً";
        } else if ("ar".equals(lang)) {
            title = "يتوفر تحديث جديد للباتش";
            message = "الإصدار الحالي: v" + PATCH_VERSION + "\nالإصدار الجديد: v" + latestVersion
                    + "\n\nافتح Morphe Manager لإعادة تطبيق التحديث.";
            updateBtn = "فتح Morphe";
            laterBtn = "لاحقاً";
        } else {
            title = "Patch Update Available";
            message = "Current: v" + PATCH_VERSION + "\nLatest: v" + latestVersion
                    + "\n\nOpen Morphe Manager to update and re-patch the app.";
            updateBtn = "Open Morphe";
            laterBtn = "Later";
        }

        new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(updateBtn, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        openMorpheOrReleases(activity, releaseUrl);
                    }
                })
                .setNegativeButton(laterBtn, null)
                .show();
    }

    static String normalizeVersion(String raw) {
        if (raw == null) {
            return "";
        }
        String v = raw.trim();
        if (v.startsWith("v") || v.startsWith("V")) {
            v = v.substring(1);
        }
        int dash = v.indexOf('-');
        if (dash > 0) {
            v = v.substring(0, dash);
        }
        return v.trim();
    }

    static boolean isNewer(String remoteRaw, String localRaw) {
        String remote = normalizeVersion(remoteRaw);
        String local = normalizeVersion(localRaw);
        if (remote.isEmpty() || local.isEmpty()) {
            return false;
        }
        String[] rp = remote.split("\\.");
        String[] lp = local.split("\\.");
        int len = Math.max(rp.length, lp.length);
        for (int i = 0; i < len; i++) {
            int rv = parsePart(rp, i);
            int lv = parsePart(lp, i);
            if (rv != lv) {
                return rv > lv;
            }
        }
        return false;
    }

    private static int parsePart(String[] parts, int idx) {
        if (idx >= parts.length) {
            return 0;
        }
        try {
            return Integer.parseInt(parts[idx].replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static String currentLang(Context ctx) {
        try {
            if (ctx != null && android.os.Build.VERSION.SDK_INT >= 33) {
                String appLang = Api33LocaleHelper.getAppLanguage(ctx);
                if (appLang != null) {
                    return appLang;
                }
            }
            if (ctx != null) {
                Locale loc = ctx.getResources().getConfiguration().getLocales().get(0);
                if (loc != null && loc.getLanguage() != null) {
                    return loc.getLanguage().toLowerCase(Locale.US);
                }
            }
        } catch (Throwable ignored) {
        }
        String lang = Locale.getDefault().getLanguage();
        return lang == null ? "en" : lang.toLowerCase(Locale.US);
    }

    private static final class Api33LocaleHelper {
        private Api33LocaleHelper() {
        }

        static String getAppLanguage(Context ctx) {
            android.app.LocaleManager lm = ctx.getSystemService(android.app.LocaleManager.class);
            if (lm != null && !lm.getApplicationLocales().isEmpty()) {
                Locale loc = lm.getApplicationLocales().get(0);
                if (loc != null && loc.getLanguage() != null) {
                    return loc.getLanguage().toLowerCase(Locale.US);
                }
            }
            return null;
        }
    }
}
