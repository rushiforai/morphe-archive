package app.morphe.extension.newx.misc;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.annotation.Nullable;

import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.utils.NewXUtils;

/**
 * Hands off a post or media URL to a configured external downloader app (such as Seal, YTDLnis,
 * 1DM, or ADM) or falls back to the Android {@link Intent#ACTION_SEND} chooser.
 */
final class ExternalDownloaderRouter {
    static final String[][] KNOWN_PRESETS = {
            {"Seal", "com.junkfood.seal"},
            {"YTDLnis", "com.deniscerri.ytdl"},
            {"1DM", "idm.internet.download.manager"},
            {"1DM+", "idm.internet.download.manager.plus"},
            {"ADM", "com.dv.adm"},
    };

    private ExternalDownloaderRouter() {
    }

    @Nullable
    static String displayNameForPackage(@Nullable String packageName) {
        if (packageName == null || packageName.isEmpty()) return null;
        for (String[] preset : KNOWN_PRESETS) {
            if (preset[1].equals(packageName)) return preset[0];
        }
        return null;
    }

    @Nullable
    static String buildPostUrl(
            @Nullable DownloadFileName.PostContext postContext,
            @Nullable String fallbackUrl
    ) {
        if (postContext != null && postContext.id != null && !postContext.id.trim().isEmpty()) {
            String cleanId = postContext.id.trim();
            String screenName = postContext.screenName;
            if (screenName != null && !screenName.trim().isEmpty()) {
                String handle = screenName.trim().replaceFirst("^@", "");
                if (!handle.isEmpty()) {
                    return "https://x.com/" + handle + "/status/" + cleanId;
                }
            }
            return "https://x.com/i/status/" + cleanId;
        }
        return fallbackUrl;
    }

    /**
     * Picks the best URL for the target downloader: yt-dlp frontends (Seal, YTDLnis) work best
     * with the canonical post URL, whereas direct download managers (1DM, ADM) work best with a
     * direct media URL when one is selected.
     */
    @Nullable
    static String resolveTargetUrl(
            @Nullable String packageName,
            @Nullable String postUrl,
            @Nullable String mediaUrl
    ) {
        boolean prefersPostUrl = "com.junkfood.seal".equals(packageName)
                || "com.deniscerri.ytdl".equals(packageName)
                || "com.yausername.dvd".equals(packageName)
                || mediaUrl == null
                || mediaUrl.trim().isEmpty();
        if (prefersPostUrl) {
            return (postUrl != null && !postUrl.trim().isEmpty()) ? postUrl : mediaUrl;
        }
        return mediaUrl;
    }

    static void open(
            Context context,
            @Nullable DownloadFileName.PostContext postContext,
            @Nullable String mediaUrl,
            @Nullable String username
    ) {
        if (context == null) return;
        String configuredPackage = "";
        try {
            configuredPackage = DownloadSettings.externalDownloaderPackage().trim();
        } catch (RuntimeException ignored) {
        }

        String postUrl = buildPostUrl(postContext, mediaUrl);
        String targetUrl = resolveTargetUrl(configuredPackage, postUrl, mediaUrl);
        if (targetUrl == null || !NewXUtils.isHttpUrl(targetUrl)) {
            NewXUtils.runOnUiThread(() ->
                    NewXInAppNotification.showForUser("No URL available for external downloader", username));
            return;
        }

        Activity activity = NewXUtils.findUsableActivity(context);
        Context launchContext = activity != null ? activity : context;
        boolean needsNewTask = !(launchContext instanceof Activity);

        if (!configuredPackage.isEmpty()) {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, targetUrl);
            sendIntent.setPackage(configuredPackage);
            if (needsNewTask) sendIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                launchContext.startActivity(sendIntent);
                return;
            } catch (ActivityNotFoundException ignored) {
                // Some download managers (e.g. 1DM/ADM) register ACTION_VIEW instead of ACTION_SEND.
            } catch (RuntimeException exception) {
                NewXLogger.printException(() -> "External downloader ACTION_SEND failed", exception);
            }

            Intent viewIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl));
            viewIntent.setPackage(configuredPackage);
            if (needsNewTask) viewIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                launchContext.startActivity(viewIntent);
                return;
            } catch (ActivityNotFoundException notInstalled) {
                final String missingPkg = configuredPackage;
                NewXUtils.runOnUiThread(() ->
                        NewXInAppNotification.show("External downloader not found: " + missingPkg));
            } catch (RuntimeException exception) {
                NewXLogger.printException(() -> "External downloader ACTION_VIEW failed", exception);
            }
        }

        // Default or fallback: open the Android system share chooser.
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, targetUrl);
        Intent chooser = Intent.createChooser(send, "Open with external downloader");
        if (needsNewTask) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            launchContext.startActivity(chooser);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to open external downloader chooser", exception);
            NewXUtils.runOnUiThread(() ->
                    NewXInAppNotification.showForUser("Could not open external app", username));
        }
    }
}
