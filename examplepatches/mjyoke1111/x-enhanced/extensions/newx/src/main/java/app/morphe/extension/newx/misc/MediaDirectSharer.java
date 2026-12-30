package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.net.Uri;

import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.utils.NewXUtils;

/**
 * Fetches (and if needed converts/remuxes) selected media into {@code cacheDir/public/piko_share}
 * and shares it via {@link Intent#ACTION_SEND} / {@link Intent#ACTION_SEND_MULTIPLE} backed by the
 * host app's {@link FileProvider}, without saving to the user's Gallery or SAF folders.
 */
final class MediaDirectSharer {
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 25_000;
    private static final long STALE_SHARE_AGE_MS = 30L * 60L * 1_000L;
    private static final ExecutorService SHARE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "piko-media-share");
        thread.setDaemon(true);
        return thread;
    });

    private MediaDirectSharer() {
    }

    static void shareItems(
            Context context,
            List<InlineDownloadButton.DownloadItem> items,
            DownloadFileName.PostContext postContext,
            String username
    ) {
        if (context == null || items == null || items.isEmpty()) return;
        Context appContext = context.getApplicationContext();
        Context safeContext = appContext != null ? appContext : context;
        List<InlineDownloadButton.DownloadItem> copy = new ArrayList<>(items);

        NewXUtils.runOnUiThread(() ->
                NewXInAppNotification.showForUser(
                        copy.size() == 1 ? "Preparing media to share\u2026"
                                : "Preparing " + copy.size() + " items to share\u2026",
                        username
                ));
        SHARE_EXECUTOR.execute(() -> performShare(safeContext, copy, postContext, username));
    }

    private static void performShare(
            Context context,
            List<InlineDownloadButton.DownloadItem> items,
            DownloadFileName.PostContext postContext,
            String username
    ) {
        try {
            File shareDir = shareDirectory(context);
            if (!shareDir.exists() && !shareDir.mkdirs() && !shareDir.isDirectory()) {
                throw new IOException("Could not create temporary share directory");
            }
            pruneStaleFiles(shareDir);

            ArrayList<Uri> uris = new ArrayList<>(items.size());
            Set<String> mimeTypes = new LinkedHashSet<>();

            for (int i = 0; i < items.size(); i++) {
                InlineDownloadButton.DownloadItem item = items.get(i);
                File prepared = prepareShareFile(shareDir, item, postContext, i, items.size());
                Uri contentUri = resolveShareUri(context, prepared);
                if (contentUri == null) {
                    throw new IOException("No FileProvider authority accepted " + prepared.getName());
                }
                uris.add(contentUri);
                if (item.mimeType != null && !item.mimeType.isEmpty()) {
                    mimeTypes.add(item.mimeType);
                }
            }

            if (uris.isEmpty()) {
                NewXUtils.runOnUiThread(() ->
                        NewXInAppNotification.showForUser("Could not prepare media to share", username));
                return;
            }

            String resolvedMime = resolveSharedMimeType(mimeTypes);
            NewXUtils.runOnUiThread(() -> launchShareSheet(context, uris, resolvedMime, username));
        } catch (IOException | RuntimeException | OutOfMemoryError throwable) {
            NewXLogger.printException(() -> "Direct media share failed", throwable);
            NewXUtils.runOnUiThread(() ->
                    NewXInAppNotification.showForUser("Could not share media", username));
        }
    }

    private static File prepareShareFile(
            File shareDir,
            InlineDownloadButton.DownloadItem item,
            DownloadFileName.PostContext postContext,
            int index,
            int count
    ) throws IOException {
        String fileName = DownloadFileName.render(
                DownloadSettings.filenameTemplate(),
                postContext,
                index,
                count,
                item.extension,
                item.resolution
        );
        File target = uniqueFile(shareDir, fileName);

        boolean convertGif = DownloadRemuxer.isGifConversionTarget(item.url, fileName, item.mimeType);
        boolean convertWebp = !convertGif && DownloadRemuxer.isWebpConversionTarget(item.url, fileName, item.mimeType);
        boolean remuxGifMp4 = !convertGif && !convertWebp && DownloadRemuxer.isGifMp4(item.url, fileName, item.mimeType);

        if (!convertGif && !convertWebp && !remuxGifMp4) {
            downloadWithFallback(item.url, target);
            return target;
        }

        File rawMp4 = File.createTempFile("piko-share-raw-", ".mp4", shareDir);
        try {
            downloadWithFallback(item.url, rawMp4);
            if (convertGif) {
                Mp4ToGifConverter.convert(rawMp4, target, null, () -> false);
            } else if (convertWebp) {
                int tier = AnimatedWebpEncoder.configuredQualityTierSafe();
                try (FileOutputStream out = new FileOutputStream(target)) {
                    AnimatedWebpEncoder.encodeFromMp4(rawMp4, out, tier, () -> false);
                }
            } else {
                try {
                    Media3GifRemuxer.remux(rawMp4, target, null, () -> false);
                } catch (IOException | RuntimeException remuxFailure) {
                    NewXLogger.printException(() -> "Share GIF MP4 remux failed; sharing original", remuxFailure);
                    if (!rawMp4.renameTo(target)) {
                        copyFile(rawMp4, target);
                    }
                }
            }
            return target;
        } finally {
            if (rawMp4.exists()) rawMp4.delete();
        }
    }

    private static void downloadWithFallback(String url, File target) throws IOException {
        try {
            downloadToFile(url, target);
        } catch (IOException firstError) {
            String fallback = NewXDownloader.largerVariantUrl(url);
            if (fallback == null) throw firstError;
            downloadToFile(fallback, target);
        }
    }

    private static void downloadToFile(String url, File target) throws IOException {
        if (!NewXUtils.isHttpUrl(url)) {
            throw new IOException("Invalid media URL");
        }
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            int code = connection.getResponseCode();
            if (code < HttpURLConnection.HTTP_OK || code >= HttpURLConnection.HTTP_MULT_CHOICE) {
                throw new IOException("HTTP " + code + " for " + url);
            }

            try (InputStream in = connection.getInputStream();
                 FileOutputStream out = new FileOutputStream(target)) {
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                out.flush();
            }
            if (target.length() <= 0L) {
                throw new IOException("Downloaded empty file for share");
            }
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static void copyFile(File source, File dest) throws IOException {
        try (InputStream in = new java.io.FileInputStream(source);
             FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    /**
     * Stores shared files under {@code cacheDir/public/piko_share}, which is covered by both X's
     * {@code ExternalFileProvider} ({@code cache-path="public"}) and {@code androidx.core.content.FileProvider}
     * ({@code cache-path="."}).
     */
    private static File shareDirectory(Context context) {
        return new File(new File(context.getCacheDir(), "public"), "piko_share");
    }

    private static File uniqueFile(File dir, String fileName) {
        File candidate = new File(dir, fileName);
        if (!candidate.exists()) return candidate;
        int dot = fileName.lastIndexOf('.');
        String stem = dot > 0 ? fileName.substring(0, dot) : fileName;
        String ext = dot > 0 ? fileName.substring(dot) : "";
        return new File(dir, stem + "_" + System.currentTimeMillis() + ext);
    }

    private static void pruneStaleFiles(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        long cutoff = System.currentTimeMillis() - STALE_SHARE_AGE_MS;
        for (File file : files) {
            if (file != null && file.isFile() && file.lastModified() < cutoff) {
                file.delete();
            }
        }
    }

    @Nullable
    private static Uri resolveShareUri(Context context, File file) {
        String pkg = context.getPackageName();
        List<String> candidates = new ArrayList<>();
        candidates.add(pkg + ".xexternalfileprovider");
        candidates.add(pkg + ".provider");

        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(pkg, PackageManager.GET_PROVIDERS);
            if (info != null && info.providers != null) {
                for (ProviderInfo provider : info.providers) {
                    if (provider == null || !provider.grantUriPermissions || provider.authority == null) {
                        continue;
                    }
                    String authority = provider.authority;
                    if (!candidates.contains(authority)) {
                        candidates.add(authority);
                    }
                }
            }
        } catch (PackageManager.NameNotFoundException | RuntimeException ignored) {
        }

        for (String authority : candidates) {
            try {
                Uri uri = FileProvider.getUriForFile(context, authority, file);
                if (uri != null) return uri;
            } catch (RuntimeException ignored) {
            }
        }
        return null;
    }

    private static String resolveSharedMimeType(Set<String> mimeTypes) {
        if (mimeTypes.size() == 1) {
            return mimeTypes.iterator().next();
        }
        boolean allImages = !mimeTypes.isEmpty();
        boolean allVideos = !mimeTypes.isEmpty();
        for (String mime : mimeTypes) {
            if (!mime.startsWith("image/")) allImages = false;
            if (!mime.startsWith("video/")) allVideos = false;
        }
        if (allImages) return "image/*";
        if (allVideos) return "video/*";
        return "*/*";
    }

    private static void launchShareSheet(
            Context context,
            ArrayList<Uri> uris,
            String mimeType,
            String username
    ) {
        Intent share = new Intent(uris.size() == 1 ? Intent.ACTION_SEND : Intent.ACTION_SEND_MULTIPLE);
        share.setType(mimeType);
        if (uris.size() == 1) {
            Uri single = uris.get(0);
            share.putExtra(Intent.EXTRA_STREAM, single);
            share.setClipData(ClipData.newRawUri(null, single));
        } else {
            share.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            ClipData clipData = ClipData.newRawUri(null, uris.get(0));
            for (int i = 1; i < uris.size(); i++) {
                clipData.addItem(new ClipData.Item(uris.get(i)));
            }
            share.setClipData(clipData);
        }
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        Activity activity = NewXUtils.findUsableActivity(context);
        Context launchContext = activity != null ? activity : context;
        Intent chooser = Intent.createChooser(share, "Share media");
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        if (!(launchContext instanceof Activity)) {
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        try {
            launchContext.startActivity(chooser);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to launch media share sheet", exception);
            NewXInAppNotification.showForUser("Could not open share sheet", username);
        }
    }
}
