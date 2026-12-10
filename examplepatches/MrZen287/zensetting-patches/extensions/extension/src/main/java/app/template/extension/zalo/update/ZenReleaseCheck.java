package app.template.extension.zalo.update;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import app.template.extension.zalo.buglog.ZenLog;
import app.template.extension.zalo.settings.ZenPrefs;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.function.BiConsumer;

/** Release discovery shared by the dock, toolbar bell, and the update page. */
public final class ZenReleaseCheck {
    public static final String EARLY_BETA = "zen_receive_beta";
    static final String REPO = "MrZen287/zensetting-patches";
    static final String GUIDE_URL = "https://github.com/" + REPO + "#readme";
    private static final String SOURCE = "https://api.github.com/repos/" + REPO + "/releases?per_page=30";
    private static final String DOWNLOAD_PREFIX = "https://github.com/" + REPO + "/releases/download/";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ArrayList<BiConsumer<Release, Boolean>> pending = new ArrayList<>();
    private static boolean running;
    private static long retryAfter;

    public static final class Release {
        private final String version;
        private final String notes;
        private final String url;
        private final String sha256;
        private final long size;
        private final String cloneUrl;
        private final String cloneSha256;
        private final long cloneSize;
        private final String mppUrl;
        private final String mppName;
        private final String mppSha256;
        private final long mppSize;
        private final String releasePageUrl;

        Release(String version, String notes, String url, String sha256, long size) {
            this(version, notes, url, sha256, size, "", "", 0L, "", "", "", 0L,
                "https://github.com/" + REPO + "/releases/tag/" + version);
        }

        Release(String version, String notes,
                String url, String sha256, long size,
                String cloneUrl, String cloneSha256, long cloneSize,
                String mppUrl, String mppName, String mppSha256, long mppSize,
                String releasePageUrl) {
            this.version = version;
            this.notes = notes == null ? "" : notes;
            this.url = url == null ? "" : url;
            this.sha256 = sha256 == null ? "" : sha256;
            this.size = Math.max(0L, size);
            this.cloneUrl = cloneUrl == null ? "" : cloneUrl;
            this.cloneSha256 = cloneSha256 == null ? "" : cloneSha256;
            this.cloneSize = Math.max(0L, cloneSize);
            this.mppUrl = mppUrl == null ? "" : mppUrl;
            this.mppName = mppName == null ? "" : mppName;
            this.mppSha256 = mppSha256 == null ? "" : mppSha256;
            this.mppSize = Math.max(0L, mppSize);
            this.releasePageUrl = releasePageUrl == null || releasePageUrl.isEmpty()
                ? "https://github.com/" + REPO + "/releases/tag/" + version : releasePageUrl;
        }

        public String version() { return version; }
        public String notes() { return notes; }
        public String url() { return url; }
        public String sha256() { return sha256; }
        public long size() { return size; }
        public boolean hasMainApk() { return !url.isEmpty() && size > 0; }

        public String cloneUrl() { return cloneUrl; }
        public String cloneSha256() { return cloneSha256; }
        public long cloneSize() { return cloneSize; }
        public boolean hasCloneApk() { return !cloneUrl.isEmpty() && cloneSize > 0; }

        public String mppUrl() { return mppUrl; }
        public String mppName() { return mppName; }
        public String mppSha256() { return mppSha256; }
        public long mppSize() { return mppSize; }
        public boolean hasMpp() { return !mppUrl.isEmpty() && mppSize > 0; }

        public String releasePageUrl() { return releasePageUrl; }
    }

    private static final String UPDATE_DOT_DISMISSED_DAY = "zen_update_dot_dismissed_day";

    private ZenReleaseCheck() {}

    public static void dismissUpdateDotToday(Context context) {
        if (context == null) return;
        ZenPrefs.of(context).edit().putString(UPDATE_DOT_DISMISSED_DAY, todayKey()).apply();
    }

    public static boolean isUpdateDotDismissedToday(Context context) {
        if (context == null) return false;
        return todayKey().equals(ZenPrefs.of(context).getString(UPDATE_DOT_DISMISSED_DAY, ""));
    }

    private static String todayKey() {
        Calendar now = Calendar.getInstance();
        return now.get(Calendar.YEAR) + ":" + now.get(Calendar.DAY_OF_YEAR);
    }

    public static void check(Context context, boolean manual, BiConsumer<Release, Boolean> callback) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            Context app = context.getApplicationContext();
            MAIN.post(() -> check(app, manual, callback));
            return;
        }
        Context app = context.getApplicationContext();
        var prefs = ZenPrefs.of(app);
        boolean beta = prefs.getBoolean(EARLY_BETA, false);
        Calendar now = Calendar.getInstance();
        String slot = now.get(Calendar.YEAR) + ":" + now.get(Calendar.DAY_OF_YEAR)
            + ":" + (now.get(Calendar.HOUR_OF_DAY) / 8) + ":" + beta;
        if (!manual && !running && (slot.equals(prefs.getString("zen_update_slot_v2", ""))
                || android.os.SystemClock.elapsedRealtime() < retryAfter)) {
            callback.accept(cached(app), true);
            return;
        }
        pending.add(callback);
        if (running) return;
        running = true;
        new Thread(() -> {
            Release result = null;
            boolean success = false;
            try {
                result = fetch(beta, app.getPackageName(), signingDigest(app));
                success = true;
            } catch (Exception ignored) {
                // Keep previous verified result on failure.
            }
            Release found = result;
            boolean checked = success;
            MAIN.post(() -> {
                running = false;
                var callbacks = new ArrayList<>(pending);
                pending.clear();
                if (prefs.getBoolean(EARLY_BETA, false) != beta) {
                    for (var listener : callbacks) check(app, true, listener);
                    return;
                }
                if (checked) {
                    var edit = prefs.edit().putString("zen_update_slot_v2", slot);
                    if (found == null) edit.remove("zen_update_candidate_v2");
                    else edit.putString("zen_update_candidate_v2", serialize(found, beta));
                    edit.apply();
                } else {
                    retryAfter = android.os.SystemClock.elapsedRealtime() + 300_000;
                }
                for (var listener : callbacks) listener.accept(checked ? found : cached(app), checked);
            });
        }, "Zen releases").start();
    }

    public static Release cached(Context context) {
        var prefs = ZenPrefs.of(context);
        try {
            JSONObject data = new JSONObject(prefs.getString("zen_update_candidate_v2", ""));
            if (data.getBoolean("beta") != prefs.getBoolean(EARLY_BETA, false)) return null;
            Version installed = Version.parse(ZenLog.bundleVersion());
            Version candidate = Version.parse(data.getString("version"));
            if (installed == null || candidate == null || installed.compareTo(candidate) >= 0) return null;
            return new Release(
                data.getString("version"),
                data.optString("notes", ""),
                data.optString("url", ""),
                data.optString("sha256", ""),
                data.optLong("size", 0L),
                data.optString("cloneUrl", ""),
                data.optString("cloneSha256", ""),
                data.optLong("cloneSize", 0L),
                data.optString("mppUrl", ""),
                data.optString("mppName", ""),
                data.optString("mppSha256", ""),
                data.optLong("mppSize", 0L),
                data.optString("releasePageUrl", "")
            );
        } catch (org.json.JSONException ignored) {
            return null;
        }
    }

    private static String serialize(Release r, boolean beta) {
        try {
            return new JSONObject()
                .put("version", r.version())
                .put("notes", r.notes())
                .put("url", r.url())
                .put("sha256", r.sha256())
                .put("size", r.size())
                .put("cloneUrl", r.cloneUrl())
                .put("cloneSha256", r.cloneSha256())
                .put("cloneSize", r.cloneSize())
                .put("mppUrl", r.mppUrl())
                .put("mppName", r.mppName())
                .put("mppSha256", r.mppSha256())
                .put("mppSize", r.mppSize())
                .put("releasePageUrl", r.releasePageUrl())
                .put("beta", beta)
                .toString();
        } catch (org.json.JSONException invalid) {
            throw new IllegalArgumentException(invalid);
        }
    }

    @SuppressWarnings("deprecation")
    private static String signingDigest(Context context) throws Exception {
        int flags = android.os.Build.VERSION.SDK_INT >= 28
            ? android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES
            : android.content.pm.PackageManager.GET_SIGNATURES;
        var info = context.getPackageManager().getPackageInfo(context.getPackageName(), flags);
        var signers = android.os.Build.VERSION.SDK_INT >= 28
            ? (info.signingInfo == null ? null : info.signingInfo.getApkContentsSigners())
            : info.signatures;
        if (signers == null || signers.length == 0) return "";
        var digest = java.security.MessageDigest.getInstance("SHA-256");
        var hashes = new ArrayList<String>();
        for (var signer : signers) {
            var hash = new StringBuilder(64);
            for (byte value : digest.digest(signer.toByteArray())) {
                hash.append(String.format(Locale.ROOT, "%02x", value & 255));
            }
            hashes.add(hash.toString());
        }
        hashes.sort(String::compareTo);
        return String.join(",", hashes);
    }

    private static final class AssetEntry {
        final String name;
        final String label;
        final String url;
        final String sha256;
        final long size;

        AssetEntry(String name, String label, String url, String sha256, long size) {
            this.name = name;
            this.label = label;
            this.url = url;
            this.sha256 = sha256;
            this.size = size;
        }
    }

    private static Release fetch(boolean beta, String packageName, String signers) throws Exception {
        Version newest = Version.parse(ZenLog.bundleVersion());
        if (newest == null) throw new IllegalStateException("Unknown installed Zen version");
        HttpURLConnection connection = (HttpURLConnection) new URL(SOURCE).openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        int code = connection.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK) {
            connection.disconnect();
            throw new java.io.IOException("GitHub releases HTTP " + code);
        }
        JSONArray releases;
        try (InputStream input = connection.getInputStream(); var output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            for (int n; (n = input.read(buffer)) != -1;) {
                if (output.size() + n > 2_000_000) throw new java.io.IOException("Release list too large");
                output.write(buffer, 0, n);
            }
            releases = new JSONArray(new String(output.toByteArray(), StandardCharsets.UTF_8));
        } finally {
            connection.disconnect();
        }

        Release result = null;
        for (int i = 0; i < releases.length(); i++) {
            JSONObject release = releases.getJSONObject(i);
            String tag = release.optString("tag_name");
            Version version = Version.parse(tag);
            if (version == null || version.compareTo(newest) <= 0 || release.optBoolean("draft")) continue;
            if (!beta && (release.optBoolean("prerelease") || version.isPrerelease())) continue;
            JSONArray assets = release.optJSONArray("assets");
            if (assets == null) continue;

            var mainApks = new ArrayList<AssetEntry>();
            var mainLabels = new ArrayList<String>();
            AssetEntry cloneApk = null;
            AssetEntry mppAsset = null;

            for (int j = 0; j < assets.length(); j++) {
                JSONObject asset = assets.getJSONObject(j);
                String name = asset.optString("name");
                String lower = name.toLowerCase(Locale.ROOT);
                String url = asset.optString("browser_download_url");
                String rawDigest = asset.optString("digest").toLowerCase(Locale.ROOT);
                String sha256 = rawDigest.matches("sha256:[a-f0-9]{64}") ? rawDigest.substring(7) : "";
                long size = asset.optLong("size");
                if (size <= 0 || !url.startsWith(DOWNLOAD_PREFIX)) continue;

                if (lower.endsWith(".mpp")) {
                    if (mppAsset == null) {
                        mppAsset = new AssetEntry(name, asset.optString("label"), url, sha256, size);
                    }
                } else if (lower.endsWith(".apk")) {
                    AssetEntry entry = new AssetEntry(name, asset.optString("label"), url, sha256, size);
                    if (lower.contains("clone") || entry.label.toLowerCase(Locale.ROOT).contains("clone")) {
                        if (cloneApk == null) cloneApk = entry;
                    } else {
                        mainApks.add(entry);
                        mainLabels.add(entry.label);
                    }
                }
            }

            AssetEntry chosenMain = null;
            if (!mainApks.isEmpty()) {
                int matched = ZenApkAsset.select(mainLabels, packageName, signers);
                chosenMain = matched >= 0 ? mainApks.get(matched) : mainApks.get(0);
            }
            if (chosenMain == null && cloneApk == null && mppAsset == null) continue;

            newest = version;
            String htmlUrl = release.optString("html_url", "https://github.com/" + REPO + "/releases/tag/" + tag);
            result = new Release(
                tag,
                release.optString("body", ""),
                chosenMain != null ? chosenMain.url : "",
                chosenMain != null ? chosenMain.sha256 : "",
                chosenMain != null ? chosenMain.size : 0L,
                cloneApk != null ? cloneApk.url : "",
                cloneApk != null ? cloneApk.sha256 : "",
                cloneApk != null ? cloneApk.size : 0L,
                mppAsset != null ? mppAsset.url : "",
                mppAsset != null ? mppAsset.name : "",
                mppAsset != null ? mppAsset.sha256 : "",
                mppAsset != null ? mppAsset.size : 0L,
                htmlUrl
            );
        }
        return result;
    }
}
