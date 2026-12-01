package app.template.extension.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.media.AudioManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Toast;

import java.lang.reflect.Method;

/**
 * Adds TubeBeam to the Cast button of YouTube.
 *
 * TubeBeam (https://github.com/jagjordi/tubebeam) is a phone app that plays a YouTube link in
 * SmartTube on an Android TV. It takes the link through its two share activities, so this class
 * only has to know which video is open and start one of them. Tapping the Cast button while a
 * video is open shows a short list: send the video to the TV, add it to the queue of the TV, or
 * open the Cast dialog of the app. Without TubeBeam installed, or with no video open, the Cast
 * button behaves as it does in the unpatched app.
 */
@SuppressWarnings("unused")
public final class TubeBeamCast {
    private static final String TAG = "TubeBeamCast";

    private static final String TUBEBEAM_PACKAGE = "dev.tubebeam";
    private static final String SEND_ACTIVITY = "dev.tubebeam.share.ShareReceiverActivity";
    private static final String QUEUE_ACTIVITY = "dev.tubebeam.share.QueueShareActivity";

    /**
     * Class of the Morphe YouTube patches that tracks the video of the player. It is only in the
     * app if those patches were applied as well, in any order relative to this patch.
     */
    private static final String MORPHE_VIDEO_INFORMATION =
            "app.morphe.extension.youtube.patches.VideoInformation";

    /** Video id from the hook of this patch. Used when the Morphe patches are not in the app. */
    private static volatile String hookedVideoId = "";

    /** Set while the Cast entry of the list clicks the Cast button, so the click passes through. */
    private static boolean openingCastDialog;

    private static boolean morpheLookupDone;
    private static Method morpheGetVideoId;
    private static Method morpheGetVideoTime;

    private TubeBeamCast() {
    }

    /**
     * Injection point. Called with the id of the video whose playback starts.
     */
    public static void setVideoId(String videoId) {
        hookedVideoId = videoId == null ? "" : videoId;
    }

    /**
     * Injection point.
     *
     * @param isAvailable whether Cast devices are available.
     * @return whether the Cast buttons are shown. With TubeBeam installed they always are, as
     *         the TV does not have to be a Cast device.
     */
    public static boolean isCastButtonAvailable(boolean isAvailable) {
        if (isAvailable) {
            return true;
        }
        try {
            Context context = currentApplication();
            return context != null && isTubeBeamInstalled(context);
        } catch (Throwable t) {
            Log.w(TAG, "isCastButtonAvailable failed", t);
            return false;
        }
    }

    /**
     * Injection point. Called at the start of the click of the Cast button.
     *
     * @return true if the click was handled and the Cast dialog of the app must not open.
     */
    public static boolean onCastButtonClick(View castButton) {
        if (openingCastDialog) {
            return false;
        }
        return showSendDialog(castButton, () -> {
            openingCastDialog = true;
            try {
                castButton.performClick();
            } finally {
                openingCastDialog = false;
            }
        });
    }

    /**
     * Injection point. Wraps the click listener of the newer Cast button, which is an image
     * view with a listener instead of a media route button.
     */
    public static View.OnClickListener wrapClickListener(View castButton,
                                                         View.OnClickListener original) {
        if (original == null) {
            return null;
        }
        return view -> {
            if (!showSendDialog(view, () -> original.onClick(view))) {
                original.onClick(view);
            }
        };
    }

    /**
     * @param openCastDialog opens the Cast dialog of the app.
     * @return true if the list was shown.
     */
    private static boolean showSendDialog(View castButton, Runnable openCastDialog) {
        try {
            Activity activity = findActivity(castButton.getContext());
            if (activity == null || activity.isFinishing()) {
                return false;
            }
            String videoId = currentVideoId();
            if (videoId.isEmpty() || !isTubeBeamInstalled(activity)) {
                return false;
            }

            CharSequence[] entries = {"Send to TV", "Queue on TV", "Cast to a device"};
            new AlertDialog.Builder(activity)
                    .setTitle("TubeBeam")
                    .setItems(entries, (dialog, which) -> {
                        if (which == 0) {
                            sendToTv(activity, videoId, false);
                        } else if (which == 1) {
                            sendToTv(activity, videoId, true);
                        } else {
                            openCastDialog.run();
                        }
                    })
                    .show();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not show the TubeBeam list", t);
            return false;
        }
    }

    private static void sendToTv(Activity activity, String videoId, boolean enqueue) {
        try {
            StringBuilder url = new StringBuilder("https://www.youtube.com/watch?v=").append(videoId);
            // A queued video starts from the beginning when its turn comes.
            if (!enqueue) {
                long seconds = currentVideoTimeMillis() / 1000;
                if (seconds > 0) {
                    url.append("&t=").append(seconds);
                }
            }

            activity.startActivity(buildIntent(url.toString(), enqueue));

            if (!enqueue) {
                pausePlayback(activity);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Could not start TubeBeam", t);
            Toast.makeText(activity, "Could not open TubeBeam", Toast.LENGTH_SHORT).show();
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
    private static boolean isTubeBeamInstalled(Context context) {
        return context.getPackageManager().resolveActivity(buildIntent("", false), 0) != null;
    }

    /**
     * The video keeps playing on the TV, so the phone stops like it does when a Cast starts.
     * A media key goes to the media session of the app that is playing, which is YouTube.
     */
    private static void pausePlayback(Context context) {
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null || !audioManager.isMusicActive()) {
            return;
        }
        long now = SystemClock.uptimeMillis();
        audioManager.dispatchMediaKeyEvent(
                new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
        audioManager.dispatchMediaKeyEvent(
                new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
    }

    /**
     * @return the id of the open video, or an empty string if no video is open.
     */
    private static String currentVideoId() {
        lookUpMorphe();
        if (morpheGetVideoId != null) {
            try {
                // Empty when the player is closed, which the hook of this patch cannot tell.
                Object videoId = morpheGetVideoId.invoke(null);
                return videoId == null ? "" : (String) videoId;
            } catch (Throwable t) {
                Log.w(TAG, "Could not read the Morphe video id", t);
            }
        }
        return hookedVideoId;
    }

    /**
     * @return the playback position, or 0 if unknown. Only the Morphe patches provide it.
     */
    private static long currentVideoTimeMillis() {
        lookUpMorphe();
        if (morpheGetVideoTime != null) {
            try {
                Object time = morpheGetVideoTime.invoke(null);
                return time == null ? 0 : (Long) time;
            } catch (Throwable t) {
                Log.w(TAG, "Could not read the Morphe video time", t);
            }
        }
        return 0;
    }

    private static synchronized void lookUpMorphe() {
        if (morpheLookupDone) {
            return;
        }
        morpheLookupDone = true;
        try {
            Class<?> videoInformation = Class.forName(MORPHE_VIDEO_INFORMATION);
            morpheGetVideoId = videoInformation.getMethod("getVideoId");
            morpheGetVideoTime = videoInformation.getMethod("getVideoTime");
        } catch (Throwable t) {
            Log.i(TAG, "Morphe video information is not in the app, using the video id hook");
        }
    }

    private static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static Context currentApplication() throws Exception {
        return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null);
    }
}
