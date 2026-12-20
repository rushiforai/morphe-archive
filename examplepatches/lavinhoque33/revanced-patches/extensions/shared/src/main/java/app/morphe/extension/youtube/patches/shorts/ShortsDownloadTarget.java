/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-22.
 * Modified by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.shorts;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.shared.RootView.isShortsActive;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.components.ShortsCustomActionsFilter;
import app.morphe.extension.youtube.utils.VideoUtils;

/** Resolves a Shorts download tap against the reel currently selected by the native pager. */
public final class ShortsDownloadTarget {
    static final ShortsDownloadTarget INSTANCE = new ShortsDownloadTarget();

    public interface Source {
        @Nullable String patch_getActiveShortDownloadId();
    }

    private WeakReference<Source> source = new WeakReference<>(null);

    /** Injection point on resume of YouTube's Shorts watch fragment. */
    public static void onReelResumed(Source fragment) {
        INSTANCE.bind(fragment);
    }

    /** The modern patch enables this even if its native selector is unavailable; do not guess an ID. */
    static boolean usesNativeSource() {
        return false;
    }

    /**
     * Downloads the Short that is open, with the downloader the user chose, and tells the user if there is none.
     *
     * @param dismiss Closes the menu the download was chosen in, or null if there is none.
     */
    public static void downloadActiveShort(@Nullable Runnable dismiss) {
        INSTANCE.launch(
                isShortsActive(),
                usesNativeSource(),
                ShortsCustomActionsFilter::getShortsVideoId,
                dismiss,
                VideoUtils::launchVideoExternalDownloader,
                () -> Utils.showToastShort(str("revanced_offline_download_unavailable"))
        );
    }

    /**
     * @return The video id of the Short that is selected in the pager of the Shorts, or null if the app cannot
     * tell. Only the native source tells it, so nothing is guessed from other IDs.
     */
    @Nullable
    static String getActiveShortId() {
        if (!usesNativeSource()) return null;

        Source fragment = INSTANCE.source.get();
        String videoId = fragment == null ? null : fragment.patch_getActiveShortDownloadId();
        return isVideoId(videoId) ? videoId : null;
    }

    void bind(Source fragment) {
        if (source.get() != fragment) {
            source = new WeakReference<>(fragment);
        }
    }

    void launch(boolean shortsOpen, boolean nativeSource, Supplier<String> legacyVideoId,
                @Nullable Runnable dismiss, Consumer<String> launch, Runnable unavailable) {
        String videoId = null;
        if (shortsOpen) {
            if (nativeSource) {
                Source fragment = source.get();
                if (fragment != null) videoId = fragment.patch_getActiveShortDownloadId();
            } else {
                videoId = legacyVideoId.get();
            }
        }

        // Dismissal can change the view. Do not read the ID again when opening either backend.
        if (dismiss != null) dismiss.run();

        if (!isVideoId(videoId)) {
            unavailable.run();
            return;
        }
        launch.accept(videoId);
    }

    private static boolean isVideoId(@Nullable String videoId) {
        if (videoId == null || videoId.length() != 11) return false;

        for (int index = 0; index < 11; index++) {
            char character = videoId.charAt(index);
            if (!(character >= 'A' && character <= 'Z'
                    || character >= 'a' && character <= 'z'
                    || character >= '0' && character <= '9'
                    || character == '-' || character == '_')) return false;
        }
        return true;
    }
}
