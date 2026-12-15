// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.savemedia;

import static app.morphe.extension.shared.StringRef.str;

import android.content.Context;
import android.net.Uri;

import com.onelouder.baconreader.imageutils.ImageHelper;
import com.onelouder.baconreader.media.gfycat.RedgifHandler;
import com.onelouder.baconreader.reddit.Link;

import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import io.github.joancomasfdz.extension.baconreader.errors.ErrorDialog;

/**
 * BaconReader saves only the Gfycat videos it once knew: every check of "Save to device" matches
 * gfycat.com, so a RedGIFs post offers no "Save to Device" and its video is never downloaded. The
 * checks also take a RedGIFs video's page, the app looks its video up with the RedGIFs API as when
 * it plays it, and the HD video is saved under RedGIFs' own name.
 */
@SuppressWarnings("unused")
public final class SaveRedgifsVideosPatch {
    private static final long LOOKUP_SECONDS = 60;

    private SaveRedgifsVideosPatch() {
    }

    /**
     * Whether the URL is a RedGIFs video's page, redgifs.com/watch/&lt;name&gt;: not an image's file.
     * Injected at the start of ImageHelper.canSaveToDevice(url), which then returns true: "Save" in the
     * browser's menu, which plays the video, and in the post's bar.
     */
    public static boolean isVideoPage(String url) {
        if (url == null || !RedgifHandler.isRedgif(url)) return false;
        String name = Uri.parse(url).getLastPathSegment();
        return name != null && !name.contains(".");
    }

    /**
     * Whether the post links a RedGIFs video. Injected at the start of SaveImage.canSaveOnDevice(),
     * which then asks "Where do you want to save?", and of SaveImageService.isVideo(link), which then
     * saves it as a video: it looks it up, then downloads it.
     */
    public static boolean isVideoLink(Link link) {
        return link != null && !Boolean.TRUE.equals(link.is_self) && isVideoPage(link.url);
    }

    /**
     * RedGIFs' own name of the post's video, such as "pinkresponsiblegodwit.mp4", or null for others.
     * Injected at the start of SaveImage.getFileName(), while it has no name yet.
     */
    public static String fileName(Link link) {
        if (!isVideoLink(link)) return null;
        return Uri.parse(link.url).getLastPathSegment().toLowerCase(Locale.ROOT) + ".mp4";
    }

    /**
     * Looks the RedGIFs video up before the save service does, on its thread, and waits for the
     * answer. Injected at the start of SaveImageService.getLink(url, folder, name). The app answers on
     * the main thread, where the service would then download it and Android refuses it; the answer
     * it keeps makes the service's own lookup answer at once, on its thread. True when the URL isn't a
     * RedGIFs video or it was found. Otherwise the empty file is removed, the reason shown, and false
     * returned: the service then reports that the content can't be downloaded.
     */
    public static boolean lookUp(Context context, String url, Object file) {
        if (context == null || !isVideoPage(url)) return true;
        String failure;
        try {
            failure = lookUpFailure(context, url);
        } catch (Exception ex) {
            ErrorDialog.printException(() -> "Could not look the RedGIFs video up to save it", ex);
            failure = str("revanced_save_redgifs_videos_failed");
        }
        if (failure == null) return true;

        String reason = failure;
        Logger.printInfo(() -> "Not saved: " + reason);
        try {
            if (file != null) file.getClass().getMethod("delete").invoke(file);
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not remove the empty file", ex);
        }
        Utils.showToastLong(failure);
        return false;
    }

    /** Null when the app's lookup found the video, or why it didn't. */
    private static String lookUpFailure(Context context, String url) throws InterruptedException {
        CountDownLatch answered = new CountDownLatch(1);
        String[] failure = {str("revanced_save_redgifs_videos_failed")};
        ImageHelper.ImageHelperListener listener = new ImageHelper.ImageHelperListener() {
            @Override
            public void onCancel(String message) {
                // "Improve post media loading" cancels with why: the video was deleted or not found.
                if (str("revanced_post_media_redgifs_deleted").equals(message)
                        || str("revanced_post_media_redgifs_not_found").equals(message)) {
                    failure[0] = message;
                }
                answered.countDown();
            }

            @Override
            public void onResolved(ImageHelper.ResolvedUrl resolved) {
                // Without the video, the app falls back to RedGIFs' web page.
                if (resolved != null && resolved.type == ImageHelper.ContentType.VIDEO && resolved.url != null) {
                    failure[0] = null;
                }
                answered.countDown();
            }
        };
        if (!ImageHelper.resolve(context, url, null, listener)) return failure[0];
        if (!answered.await(LOOKUP_SECONDS, TimeUnit.SECONDS)) {
            Logger.printInfo(() -> "RedGIFs didn't answer within " + LOOKUP_SECONDS + " s");
        }
        return failure[0];
    }
}
