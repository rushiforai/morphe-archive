package app.morphe.extension.newx.misc;

import android.content.Context;
import android.net.Uri;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import app.morphe.extension.crimera.downloader.DownloadEngine;
import app.morphe.extension.crimera.downloader.EnqueueResult;
import app.morphe.extension.crimera.downloader.model.ConflictPolicy;
import app.morphe.extension.crimera.downloader.model.DownloadRequest;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.shared.Utils;

/**
 * Routes NewX's own download buttons into the SAF download pipeline.
 *
 * <p>The stock buttons resolve a media URL and MIME type, then hand them to DownloadManager
 * (or to the in-app watermarked-video writer) after discarding the post context. The patch
 * calls this router while that context is still live. When the user has picked a folder for
 * the media type, the router reserves the document, starts the transfer under the configured
 * filename template, and reports the download as handled. When no folder is configured, the
 * feature is disabled, or the media cannot be routed, it returns false and the stock flow
 * runs unchanged.
 */
public final class NativeDownloadRouter {
    static final String REDIRECT_SETTING = DownloadSettings.REDIRECT_NATIVE_DOWNLOADS;

    // Enqueue runs off the UI thread because document creation does provider IPC.
    private static final Executor ENQUEUE_EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "native-download-enqueue");
        thread.setDaemon(true);
        return thread;
    });

    private NativeDownloadRouter() {
    }

    /**
     * Attempts to take over a native download.
     *
     * @param post the NewX post model the media belongs to, or null when the caller has none
     * @param url the resolved media URL
     * @param mimeType the content type the app resolved for the URL
     * @return true when the SAF pipeline accepted the download; false to keep the native flow
     */
    public static boolean route(Object post, String url, String mimeType) {
        return route(post, url, mimeType, false);
    }

    public static boolean routeContextualPost(Object post, String url, String mimeType) {
        return route(post, url, mimeType, true);
    }

    private static boolean route(Object post, String url, String mimeType, boolean contextual) {
        try {
            return routeOrFallback(post, url, mimeType, contextual);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to route the NewX native download", exception);
            return false;
        }
    }

    private static boolean routeOrFallback(
            Object post,
            String url,
            String mimeType,
            boolean contextual
    ) {
        if (!DownloadSettings.redirectNativeDownloads()) return false;
        if (!NewXUtils.isHttpUrl(url)) return false;

        Context context = Utils.getContext();
        if (context == null) return false;

        boolean isGifSource = DownloadRemuxer.isGifSourceUrl(url);
        boolean exportAsGif = DownloadSettings.exportGifAsAnimatedGif() && isGifSource;
        boolean exportAsWebp = !exportAsGif && DownloadSettings.isAnimatedWebpMode() && isGifSource;
        String effectiveMime = exportAsGif ? "image/gif" : (exportAsWebp ? "image/webp" : mimeType);

        final NewXDownloadFolders.MediaKind kind;
        try {
            kind = NewXDownloadFolders.mediaKindFor(effectiveMime);
        } catch (IllegalArgumentException exception) {
            return false;
        }

        // Fast non-IPC check: if no folder URI is configured at all, let NewX's stock flow handle
        // it. Full SAF permission checks and post.toString() run off the UI thread below.
        if (NewXDownloadFolders.treeUri(kind) == null) return false;

        Context applicationContext = context.getApplicationContext();
        Context safeContext = applicationContext != null ? applicationContext : context;
        ENQUEUE_EXECUTOR.execute(() ->
                resolveAndEnqueue(safeContext, post, kind, url, effectiveMime, exportAsGif, exportAsWebp, contextual));
        return true;
    }

    private static void resolveAndEnqueue(
            Context context,
            Object post,
            NewXDownloadFolders.MediaKind kind,
            String url,
            String mimeType,
            boolean exportAsGif,
            boolean exportAsWebp,
            boolean contextual
    ) {
        String postText = null;
        try {
            postText = post == null ? null : post.toString();
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to serialize post for native download", exception);
        }
        String username = NewXUtils.sourceUsername(postText);

        if (!NewXDownloadFolders.isConfigured(context, kind)) {
            NewXDownloadFolders.captureDestination(context, kind, "native-route/unusable");
            NewXDownloadFolders.invalidate(kind);
            postStatus(InlineDownloadButton.FOLDER_LOST_MESSAGE, username);
            return;
        }

        String template = DownloadSettings.filenameTemplate();
        DownloadFileName.PostContext postContext = DownloadFileName.PostContext.fromText(postText);
        int index = 0;
        int mediaCount = 1;
        try {
            int[] position = contextual
                    ? InlineDownloadButton.contextualMediaPosition(post, url)
                    : InlineDownloadButton.mediaPosition(post, url);
            if (position != null) {
                index = position[0];
                mediaCount = position[1];
            }
        } catch (RuntimeException exception) {
            NewXLogger.printException(
                    () -> "Failed to resolve the NewX native download media position", exception);
        }
        String extension = exportAsGif ? "gif" : (exportAsWebp ? "webp" : extensionFor(mimeType, url));
        String fileName = DownloadFileName.render(
                template,
                postContext,
                index,
                mediaCount,
                extension
        );
        List<String> subpath = NewXDownloadFolders.authorSubpath(postContext.screenName);
        enqueue(context, kind, subpath, fileName, url, mimeType, username);
    }

    private static void enqueue(
            Context context,
            NewXDownloadFolders.MediaKind kind,
            List<String> subpath,
            String fileName,
            String url,
            String mimeType,
            String username
    ) {
        DownloadEngine engine = NewXDownloader.get();
        if (engine == null) {
            postStatus("Could not start download", username);
            return;
        }

        final ConflictPolicy policy;
        try {
            policy = NewXDownloadFolders.conflictPolicy();
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Unsupported NewX download conflict policy", exception);
            postStatus("Could not start download", username);
            return;
        }

        final Uri destinationTree = NewXDownloadFolders.treeUri(kind);
        String larger = NewXDownloader.largerVariantUrl(url);
        List<String> fallbacks = larger != null ? Collections.singletonList(larger) : Collections.emptyList();

        final DownloadRequest request;
        try {
            request = new DownloadRequest(
                    url,
                    fallbacks,
                    destinationTree,
                    subpath,
                    fileName,
                    mimeType,
                    policy,
                    username
            );
        } catch (IllegalArgumentException exception) {
            NewXLogger.printException(() -> "Invalid NewX download request: " + fileName, exception);
            postStatus("Could not start download", username);
            return;
        }

        EnqueueResult result = engine.enqueue(request);
        switch (result.state()) {
            case QUEUED -> postStatus("Download started", username);
            case SKIPPED -> postStatus("Already downloaded", username);
            case DESTINATION_LOST -> {
                NewXDownloadFolders.invalidate(kind);
                postStatus(InlineDownloadButton.FOLDER_LOST_MESSAGE, username);
            }
            case FAILED -> postStatus("Could not start download", username);
        }
    }

    private static void postStatus(String message, String username) {
        // The in-app host only: a status Toast on top of the app's own banner is redundant.
        NewXUtils.runOnUiThread(() -> NewXInAppNotification.tryShowForUser(message, username));
    }

    /**
     * Filename extension for the download. The URL is authoritative (twimg serves the same
     * path with several formats); the MIME type covers URLs without a usable suffix.
     */
    static String extensionFor(String mimeType, String url) {
        if ("image/gif".equalsIgnoreCase(mimeType) && DownloadRemuxer.isGifSourceUrl(url)) {
            return "gif";
        }
        String fromUrl = extensionFromUrl(url);
        if (fromUrl != null) return fromUrl;
        if (mimeType == null) return "bin";

        switch (mimeType.toLowerCase(Locale.ROOT)) {
            case "image/jpeg":
                return "jpg";
            case "image/png":
                return "png";
            case "image/gif":
                return "gif";
            case "image/webp":
                return "webp";
            case "image/bmp":
                return "bmp";
            case "video/mp4":
                return "mp4";
            case "video/webm":
                return "webm";
            case "video/quicktime":
                return "mov";
            default:
                break;
        }
        int slash = mimeType.indexOf('/');
        String subtype = slash >= 0 ? mimeType.substring(slash + 1) : mimeType;
        return DownloadFileName.sanitizeSegment(subtype, "bin");
    }

    static String extensionFromUrl(String url) {
        if (url == null) return null;

        String formatParam = queryFormatParam(url);
        if (formatParam != null) {
            return "jpeg".equals(formatParam) ? "jpg" : formatParam;
        }

        int end = url.length();
        int query = url.indexOf('?');
        if (query >= 0) end = query;
        int fragment = url.indexOf('#');
        if (fragment >= 0 && fragment < end) end = fragment;
        int lastSlash = url.lastIndexOf('/', end - 1);
        int dot = url.lastIndexOf('.', end - 1);
        if (dot <= lastSlash || dot >= end - 1) return null;

        String candidate = url.substring(dot + 1, end);
        if (candidate.length() > 5) return null;
        for (int index = 0; index < candidate.length(); index++) {
            if (!Character.isLetterOrDigit(candidate.charAt(index))) return null;
        }
        String lower = candidate.toLowerCase(Locale.ROOT);
        return "jpeg".equals(lower) ? "jpg" : lower;
    }

    private static String queryFormatParam(String url) {
        int queryStart = url.indexOf('?');
        if (queryStart < 0) return null;
        int fragmentStart = url.indexOf('#', queryStart + 1);
        int queryEnd = fragmentStart >= 0 ? fragmentStart : url.length();
        int cursor = queryStart + 1;
        while (cursor < queryEnd) {
            int amp = url.indexOf('&', cursor);
            int partEnd = (amp >= 0 && amp < queryEnd) ? amp : queryEnd;
            if (partEnd - cursor > 7 && url.regionMatches(true, cursor, "format=", 0, 7)) {
                String value = url.substring(cursor + 7, partEnd).trim();
                if (!value.isEmpty() && value.length() <= 5) {
                    boolean valid = true;
                    for (int i = 0; i < value.length(); i++) {
                        if (!Character.isLetterOrDigit(value.charAt(i))) {
                            valid = false;
                            break;
                        }
                    }
                    if (valid) return value.toLowerCase(Locale.ROOT);
                }
            }
            cursor = partEnd + 1;
        }
        return null;
    }
}
