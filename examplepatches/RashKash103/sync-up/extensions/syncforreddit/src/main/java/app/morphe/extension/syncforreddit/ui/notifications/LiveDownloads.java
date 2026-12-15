package app.morphe.extension.syncforreddit.ui.notifications;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Shows a download's progress as a Live Update, from Android 16 on.
 *
 * <p>Sync posts a plain progress bar while it saves a picture, a video, or an album. Android 16
 * draws an ongoing notification that asks to be promoted, and whose style is
 * {@link Notification.ProgressStyle}, as a Live Update: at the top of the shade, on the lock
 * screen, and as a chip in the status bar. Sync's notification is rebuilt that way each time it is
 * posted; everything else about it, the title and the words, is kept. Sync cancels a download when
 * its notification is swiped away, and a Live Update cannot be, so that is a button instead.
 * Sync takes it away itself however the download ends, so nothing is left on the screen.
 *
 * @noinspection unused
 */
public final class LiveDownloads {
    private static final String REQUEST_PROMOTED = "android.requestPromotedOngoing";

    private LiveDownloads() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    /**
     * In place of {@link NotificationManager#notify(int, Notification)} for a download.
     *
     * <p>Lint asks about the notification permission here; this is Sync's own post, handed on,
     * and Sync asks for the permission itself.
     */
    @SuppressLint("NotificationPermission")
    public static void notify(NotificationManager manager, int id, Notification notification) {
        Notification posted = notification;
        if (isPatchIncluded() && Build.VERSION.SDK_INT >= 36) {
            try {
                posted = live(notification);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "live downloads: posting Sync's own instead: " + ex);
            }
        }
        manager.notify(id, posted);
    }

    /** @return The percentage to show beside the chip, out of whatever Sync counts in. */
    static int percent(int progress, int max) {
        if (max <= 0) return 0;
        return Math.max(0, Math.min(100, (int) ((long) progress * 100 / max)));
    }

    /**
     * Whether Sync is counting pictures rather than hundredths. A single picture or a video is
     * always counted out of 100; an album is counted out of how many pictures it holds, and one
     * of exactly a hundred would only be drawn as a plain bar, which is no loss.
     */
    static boolean album(int max) {
        return max > 1 && max != 100 && max <= 100;
    }

    /** Notification.SEMANTIC_STYLE_INFO, Android 17: blue, for something neutral under way. */
    private static final int INFO = 1;

    /** Android 17 colors a Live Update by what it means; a download is information. */
    @SuppressLint("NewApi")
    private static Notification.ProgressStyle.Segment informative(
            Notification.ProgressStyle.Segment segment) {
        if (Build.VERSION.SDK_INT >= 37) {
            try {
                // Not in the SDK this is built against.
                segment.getClass().getMethod("setSemanticStyle", int.class).invoke(segment, INFO);
            } catch (Throwable ignored) {
                // The segment keeps the notification's own color.
            }
        }
        return segment;
    }

    @SuppressLint("NewApi")
    private static Notification live(Notification notification) {
        Context context = Utils.getContext();
        if (context == null) return notification;

        Bundle extras = notification.extras;
        int max = extras.getInt(Notification.EXTRA_PROGRESS_MAX, 0);
        int progress = extras.getInt(Notification.EXTRA_PROGRESS, 0);
        boolean unknown = extras.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)
                || max <= 0;

        Notification.ProgressStyle style = new Notification.ProgressStyle()
                .setStyledByProgress(true)
                .setProgressIndeterminate(unknown);
        if (!unknown) {
            if (album(max)) {
                // One segment a picture, so an album reads as how many of how many, with a gap
                // between each, rather than as a bar that jumps a picture at a time.
                List<Notification.ProgressStyle.Segment> pictures = new ArrayList<>();
                for (int i = 0; i < max; i++) {
                    pictures.add(informative(new Notification.ProgressStyle.Segment(1)));
                }
                style.setProgressSegments(pictures);
                style.setProgress(Math.max(0, Math.min(max, progress)));
            } else {
                // Counted in hundredths, so a download counted in bytes and one counted in
                // pictures draw alike.
                style.setProgressSegments(Collections.singletonList(
                        informative(new Notification.ProgressStyle.Segment(100))));
                style.setProgress(percent(progress, max));
            }
        }

        Notification.Builder builder = Notification.Builder.recoverBuilder(context, notification)
                .setStyle(style)
                .setOngoing(true)
                .setAutoCancel(false)
                .setOnlyAlertOnce(true);
        // Notification.Builder.setRequestPromotedOngoing, which the SDK this is built against
        // does not have yet. It writes nothing but this.
        builder.getExtras().putBoolean(REQUEST_PROMOTED, true);
        // Sync cancels a download when its notification is swiped away, which an ongoing one
        // cannot be, so the same cancel is offered as a button.
        if (notification.deleteIntent != null) {
            builder.addAction(new Notification.Action.Builder(
                    null, "Cancel", notification.deleteIntent).build());
        }
        if (!unknown) {
            builder.setShortCriticalText(album(max)
                    ? Math.max(0, Math.min(max, progress)) + "/" + max
                    : percent(progress, max) + "%");
        }
        return builder.build();
    }
}
