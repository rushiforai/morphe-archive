package app.template.extension.zalo.update;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Locale;

final class ZenApkUpdate {
    private ZenApkUpdate() {}

    interface ProgressCallback {
        void onProgress(int percent, long downloadedBytes, long totalBytes);
    }

    static void downloadMainApk(Activity activity, ZenReleaseCheck.Release release, boolean vi,
            java.util.function.BooleanSupplier current, ProgressCallback progress,
            java.util.function.Consumer<String> completion) {
        downloadApkInternal(activity, release.url(), release.sha256(), release.size(),
            false, vi, current, progress, completion);
    }

    static void downloadCloneApk(Activity activity, ZenReleaseCheck.Release release, boolean vi,
            java.util.function.BooleanSupplier current, ProgressCallback progress,
            java.util.function.Consumer<String> completion) {
        downloadApkInternal(activity, release.cloneUrl(), release.cloneSha256(), release.cloneSize(),
            true, vi, current, progress, completion);
    }

    private static final String MORPHE_DOWNLOAD_URL = "https://github.com/MorpheApp/morphe-manager/releases/latest";

    static void downloadMpp(Activity activity, ZenReleaseCheck.Release release, boolean vi,
            java.util.function.BooleanSupplier current, ProgressCallback progress,
            java.util.function.Consumer<String> completion) {
        new Thread(() -> {
            File temp = null;
            String error = null;
            String savedLocation = null;
            Uri shareUri = null;
            boolean cancelled = false;
            try {
                String fileName = release.mppName().isEmpty()
                    ? ("patches-" + release.version().replaceFirst("^[vV]", "") + ".mpp")
                    : release.mppName();
                cleanOldApks(activity.getCacheDir());
                temp = new File(activity.getCacheDir(), "zen-update-" + fileName.replaceAll("[^a-zA-Z0-9._-]", "_"));
                fetchFile(release.mppUrl(), release.mppSha256(), release.mppSize(), temp, vi, current,
                    (pct, dl, tot) -> activity.runOnUiThread(() -> progress.onProgress(pct, dl, tot)));
                if (!current.getAsBoolean()) {
                    cancelled = true;
                } else {
                    savedLocation = saveMppToDownloads(activity, temp, fileName);
                    if (savedLocation == null) {
                        error = vi ? "Không lưu được file Patch vào thư mục Tải xuống."
                            : "Could not save patch file to Downloads.";
                    } else {
                        shareUri = new Uri.Builder().scheme("content")
                            .authority(activity.getPackageName() + ".zen.update")
                            .appendPath(temp.getName()).build();
                    }
                }
            } catch (CancelledException aborted) {
                cancelled = true;
            } catch (SecurityException invalid) {
                error = invalid.getMessage();
            } catch (Exception failure) {
                error = vi ? "Không tải được file Patch .mpp. Hãy thử lại."
                    : "Could not download the .mpp patch file. Please try again.";
            }
            if ((error != null || cancelled) && temp != null) temp.delete();
            String err = error;
            String saved = savedLocation;
            Uri mppShareUri = shareUri;
            boolean wasCancelled = cancelled;
            activity.runOnUiThread(() -> {
                if (wasCancelled) {
                    completion.accept(vi ? "Đã hủy lượt tải." : "Download cancelled.");
                } else if (err != null) {
                    completion.accept(err);
                } else {
                    String msg = openMppInMorpheOrPrompt(activity, mppShareUri, saved, vi);
                    completion.accept(msg);
                }
            });
        }, "Zen MPP download").start();
    }

    private static String openMppInMorpheOrPrompt(Activity activity, Uri mppUri, String savedPath, boolean vi) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return vi ? "Đã tải xong Patch: " + savedPath : "Patch saved to: " + savedPath;
        }
        String morphePkg = findMorphePackage(activity.getPackageManager());
        if (morphePkg == null) {
            showInstallMorpheDialog(activity, savedPath, vi);
            return vi
                ? "Đã tải xong Patch (" + savedPath + "). Chưa thấy Morphe Manager trên máy."
                : "Patch saved (" + savedPath + "). Morphe Manager is not installed.";
        }

        // 1. Try opening the .mpp directly in Morphe Manager so it imports/adds the patch bundle immediately.
        if (mppUri != null) {
            String[] mimes = { "application/octet-stream", "*/*" };
            for (String mime : mimes) {
                try {
                    Intent viewIntent = new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(mppUri, mime)
                        .setPackage(morphePkg)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(viewIntent);
                    return vi
                        ? "Đã tải xong Patch và mở trực tiếp trong Morphe Manager."
                        : "Patch downloaded and opened in Morphe Manager.";
                } catch (RuntimeException ignored) { }
            }
        }

        // 2. Fallback: launch Morphe Manager main activity if it doesn't declare an ACTION_VIEW filter for .mpp.
        try {
            Intent launch = activity.getPackageManager().getLaunchIntentForPackage(morphePkg);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                activity.startActivity(launch);
                return vi
                    ? "Đã tải xong Patch (" + savedPath + ") và mở Morphe Manager."
                    : "Patch saved (" + savedPath + ") and opened Morphe Manager.";
            }
        } catch (RuntimeException ignored) { }

        return vi
            ? "Đã tải xong Patch: " + savedPath + "\nMở Morphe Manager để chọn file này và vá."
            : "Patch saved to: " + savedPath + "\nOpen Morphe Manager to patch.";
    }

    private static String findMorphePackage(PackageManager pm) {
        String[] known = { "app.morphe.manager", "app.morphe.manager.debug", "app.morphe.android" };
        for (String pkg : known) {
            try {
                pm.getPackageInfo(pkg, 0);
                return pkg;
            } catch (PackageManager.NameNotFoundException ignored) { }
        }
        try {
            Intent probe = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            for (android.content.pm.ResolveInfo ri : pm.queryIntentActivities(probe, 0)) {
                if (ri.activityInfo != null && ri.activityInfo.packageName != null
                        && ri.activityInfo.packageName.toLowerCase(Locale.ROOT).contains("morphe")) {
                    return ri.activityInfo.packageName;
                }
            }
        } catch (RuntimeException ignored) { }
        return null;
    }

    private static void showInstallMorpheDialog(Activity activity, String savedPath, boolean vi) {
        try {
            new android.app.AlertDialog.Builder(activity)
                .setTitle(vi ? "Chưa cài đặt Morphe Manager" : "Morphe Manager not installed")
                .setMessage(vi
                    ? "File Patch đã được lưu tại " + savedPath
                        + ", nhưng thiết bị chưa cài đặt Morphe Manager.\n\nBạn có muốn mở trang tải Morphe Manager không?"
                    : "The patch file was saved to " + savedPath
                        + ", but Morphe Manager is not installed.\n\nOpen the Morphe Manager download page?")
                .setPositiveButton(vi ? "Mở trang tải Morphe" : "Download Morphe", (d, w) -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MORPHE_DOWNLOAD_URL)));
                    } catch (RuntimeException ignored) { }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
        } catch (RuntimeException ignored) { }
    }

    private static void downloadApkInternal(Activity activity, String url, String sha256, long size,
            boolean isClone, boolean vi, java.util.function.BooleanSupplier current,
            ProgressCallback progress, java.util.function.Consumer<String> completion) {
        PackageManager manager = activity.getPackageManager();
        if (Build.VERSION.SDK_INT >= 26 && !manager.canRequestPackageInstalls()) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName())));
                completion.accept(vi
                    ? "Hãy bật quyền \"Cài đặt ứng dụng không xác định\" cho Zalo, rồi bấm tải lại."
                    : "Allow installs from this source, then tap download again.");
            } catch (RuntimeException unavailable) {
                completion.accept(vi
                    ? "Android chưa cấp quyền cài đặt ứng dụng."
                    : "Android has not granted install permission.");
            }
            return;
        }
        new Thread(() -> {
            File file = null;
            String error = null;
            boolean cancelled = false;
            try {
                cleanOldApks(activity.getCacheDir());
                file = File.createTempFile(isClone ? "zen-update-clone-" : "zen-update-", ".apk",
                    activity.getCacheDir());
                fetchFile(url, sha256, size, file, vi, current,
                    (pct, dl, tot) -> activity.runOnUiThread(() -> progress.onProgress(pct, dl, tot)));
                if (!current.getAsBoolean()) {
                    cancelled = true;
                } else {
                    verifyApk(activity, file, isClone, vi);
                }
            } catch (CancelledException aborted) {
                cancelled = true;
            } catch (SecurityException invalid) {
                error = invalid.getMessage();
            } catch (Exception failure) {
                error = vi ? "Không tải được bản cập nhật. Hãy kiểm tra mạng và thử lại."
                    : "Could not download the update. Please try again.";
            }
            File result = file;
            String message = error;
            boolean wasCancelled = cancelled;
            if ((message != null || wasCancelled) && result != null) result.delete();
            activity.runOnUiThread(() -> {
                if (wasCancelled) {
                    completion.accept(vi ? "Đã hủy lượt tải cũ." : "Cancelled previous download.");
                    return;
                }
                if (message != null) {
                    completion.accept(message);
                    return;
                }
                if (!current.getAsBoolean() || activity.isFinishing() || activity.isDestroyed()) {
                    result.delete();
                    completion.accept(vi ? "Đã hủy lượt tải cũ." : "Cancelled previous download.");
                    return;
                }
                Uri uri = new Uri.Builder().scheme("content")
                    .authority(activity.getPackageName() + ".zen.update")
                    .appendPath(result.getName()).build();
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    completion.accept(vi
                        ? (isClone
                            ? "Đã tải xong bản Clone. Xác nhận cài đặt Zalo thứ 2 trong Android."
                            : "Đã tải & xác minh APK. Xác nhận cài đặt đè trong Android.")
                        : "APK ready. Confirm installation in Android.");
                } catch (RuntimeException unavailable) {
                    result.delete();
                    completion.accept(vi
                        ? "Không mở được trình cài đặt Android."
                        : "Could not open the Android installer.");
                }
            });
        }, "Zen APK download").start();
    }

    private static final class CancelledException extends RuntimeException {}

    static void cleanOldApks(File cacheDir) {
        if (cacheDir == null || !cacheDir.isDirectory()) return;
        File[] stale = cacheDir.listFiles((dir, name) ->
            name.startsWith("zen-update-") && (name.endsWith(".apk") || name.endsWith(".mpp")));
        if (stale != null) {
            for (File old : stale) old.delete();
        }
    }

    private static void fetchFile(String url, String expectedSha256, long expectedSize, File file, boolean vi,
            java.util.function.BooleanSupplier current, ProgressCallback progress) throws Exception {
        if (url == null || url.isEmpty() || expectedSize <= 0) {
            throw new SecurityException(vi ? "Liên kết hoặc dung lượng tệp không hợp lệ." : "Invalid file URL or size.");
        }
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(25000);
        connection.setInstanceFollowRedirects(true);
        MessageDigest hash = MessageDigest.getInstance("SHA-256");
        long total = 0;
        int lastPercent = -1;
        long lastNotifyBytes = 0;
        try {
            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) throw new java.io.IOException("Download HTTP " + code);
            try (var input = connection.getInputStream(); var output = new FileOutputStream(file)) {
                byte[] buffer = new byte[65536];
                for (int count; (count = input.read(buffer)) != -1;) {
                    if (!current.getAsBoolean()) throw new CancelledException();
                    total += count;
                    if (total > expectedSize) {
                        throw new SecurityException(vi ? "Dung lượng tệp không khớp." : "File size mismatch.");
                    }
                    output.write(buffer, 0, count);
                    hash.update(buffer, 0, count);
                    int percent = (int) (100L * total / expectedSize);
                    if (percent != lastPercent || total - lastNotifyBytes >= 262_144L || total == expectedSize) {
                        lastPercent = percent;
                        lastNotifyBytes = total;
                        progress.onProgress(percent, total, expectedSize);
                    }
                }
            }
        } finally {
            connection.disconnect();
        }
        StringBuilder digest = new StringBuilder(64);
        for (byte value : hash.digest()) digest.append(String.format(Locale.ROOT, "%02x", value & 255));
        if (total != expectedSize) {
            throw new SecurityException(vi ? "Dung lượng tệp tải về không khớp." : "Downloaded size mismatch.");
        }
        if (expectedSha256 != null && !expectedSha256.isEmpty() && !digest.toString().equalsIgnoreCase(expectedSha256)) {
            throw new SecurityException(vi
                ? "Mã kiểm tra SHA-256 không khớp. Tệp có thể bị lỗi khi tải."
                : "SHA-256 verification failed.");
        }
    }

    @SuppressWarnings("deprecation")
    private static void verifyApk(Activity activity, File file, boolean isClone, boolean vi)
            throws PackageManager.NameNotFoundException {
        var pm = activity.getPackageManager();
        int flags = Build.VERSION.SDK_INT >= 28 ? PackageManager.GET_SIGNING_CERTIFICATES : PackageManager.GET_SIGNATURES;
        PackageInfo incoming = pm.getPackageArchiveInfo(file.getAbsolutePath(), flags);
        if (incoming == null) {
            throw new SecurityException(vi ? "Tệp APK bị lỗi, không đọc được gói cài đặt." : "Invalid APK package.");
        }
        if (isClone) return; // Clone APK intentionally uses a distinct package name & may use a separate signer

        PackageInfo installed = pm.getPackageInfo(activity.getPackageName(), flags);
        if (!installed.packageName.equals(incoming.packageName)) {
            throw new SecurityException(vi
                ? "APK không cùng tên gói nên không thể cài đè. Hãy dùng nút Tải Zalo (Clone) bên dưới."
                : "Package name mismatch. Use the Clone option below.");
        }
        long oldCode = Build.VERSION.SDK_INT >= 28 ? installed.getLongVersionCode() : installed.versionCode;
        long newCode = Build.VERSION.SDK_INT >= 28 ? incoming.getLongVersionCode() : incoming.versionCode;
        if (newCode < oldCode) {
            throw new SecurityException(vi
                ? "APK có mã phiên bản thấp hơn bản đang cài."
                : "APK version code is lower than installed.");
        }
        var oldSigners = Build.VERSION.SDK_INT >= 28
            ? installed.signingInfo == null ? null : installed.signingInfo.getApkContentsSigners() : installed.signatures;
        var newSigners = Build.VERSION.SDK_INT >= 28
            ? incoming.signingInfo == null ? null : incoming.signingInfo.getApkContentsSigners() : incoming.signatures;
        if (oldSigners == null || newSigners == null || oldSigners.length == 0
                || oldSigners.length != newSigners.length
                || !Arrays.asList(oldSigners).containsAll(Arrays.asList(newSigners))) {
            throw new SecurityException(vi
                ? "Không thể cài đè do khác chữ ký (keystore) với bản Zalo đang cài. Xem mục Q&A bên dưới hoặc dùng bản Clone."
                : "Cannot install over current app due to different signing certificate.");
        }
    }

    private static String saveMppToDownloads(Activity activity, File source, String fileName) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ZenZalo");
                Uri uri = activity.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return null;
                try (FileInputStream in = new FileInputStream(source);
                     OutputStream out = activity.getContentResolver().openOutputStream(uri)) {
                    if (out == null) return null;
                    byte[] buf = new byte[32768];
                    for (int n; (n = in.read(buf)) != -1;) out.write(buf, 0, n);
                }
                return "Download/ZenZalo/" + fileName;
            }
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ZenZalo");
            if (!dir.exists() && !dir.mkdirs()) return null;
            File dest = new File(dir, fileName);
            try (FileInputStream in = new FileInputStream(source);
                 FileOutputStream out = new FileOutputStream(dest)) {
                byte[] buf = new byte[32768];
                for (int n; (n = in.read(buf)) != -1;) out.write(buf, 0, n);
            }
            return "Download/ZenZalo/" + fileName;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
