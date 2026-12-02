package app.template.extension.extension;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import java.util.List;

/**
 * TubeBeam entries of the Cast button list.
 *
 * TubeBeam (https://github.com/jagjordi/tubebeam) is a phone app that plays a YouTube link in
 * SmartTube on an Android TV. It takes the link through its two share activities, so this class
 * only has to start one of them with the link of the open video.
 */
@SuppressWarnings("unused")
public final class TubeBeamCast {
    private static final String TAG = "TubeBeamCast";

    private static final String TUBEBEAM_PACKAGE = "dev.tubebeam";
    private static final String SEND_ACTIVITY = "dev.tubebeam.share.ShareReceiverActivity";
    private static final String QUEUE_ACTIVITY = "dev.tubebeam.share.QueueShareActivity";

    private TubeBeamCast() {
    }

    /**
     * Replaced by the TubeBeam Cast patch to return true.
     */
    public static boolean isEnabled() {
        return false;
    }

    /**
     * @return whether the entries are offered: the patch is applied and TubeBeam is installed.
     */
    static boolean isAvailable(Context context) {
        return isEnabled() && isInstalled(context);
    }

    static void addEntries(Context context, String videoId, boolean fromPlayer,
                           List<CastButton.Entry> entries) {
        if (!isAvailable(context)) {
            return;
        }
        entries.add(new CastButton.Entry("tubebeam", "Play on TV", CastVideoMenu.ICON_TV,
                () -> sendToTv(context, videoId, false, fromPlayer),
                () -> sendToTv(context, videoId, true, fromPlayer)));
    }

    private static void sendToTv(Context context, String videoId, boolean enqueue, boolean fromPlayer) {
        try {
            StringBuilder url = new StringBuilder("https://www.youtube.com/watch?v=").append(videoId);
            // A queued video starts from the beginning when its turn comes.
            if (fromPlayer && !enqueue) {
                long seconds = CastButton.currentVideoTimeMillis() / 1000;
                if (seconds > 0) {
                    url.append("&t=").append(seconds);
                }
            }

            Intent intent = buildIntent(url.toString(), enqueue);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);

            if (fromPlayer && !enqueue) {
                CastButton.pausePlayback(context);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not start TubeBeam", t);
            Toast.makeText(context, "Could not open TubeBeam", Toast.LENGTH_SHORT).show();
        }
    }

    private static Intent buildIntent(String url, boolean enqueue) {
        return new Intent(Intent.ACTION_SEND)
                .setComponent(new ComponentName(TUBEBEAM_PACKAGE, enqueue ? QUEUE_ACTIVITY : SEND_ACTIVITY))
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, url);
    }

    /**
     * YouTube declares the plain text share intent in the queries of its manifest, which makes
     * the share activities of TubeBeam visible to it on Android 11 and newer.
     */
    private static boolean isInstalled(Context context) {
        return context.getPackageManager().resolveActivity(buildIntent("", false), 0) != null;
    }
}
