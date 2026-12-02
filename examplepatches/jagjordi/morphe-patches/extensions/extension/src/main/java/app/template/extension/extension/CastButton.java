package app.template.extension.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.media.AudioManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Hooks of the Cast button of YouTube, shared by the patches that add their own targets to it.
 *
 * Tapping the Cast button while a video is open shows a short list with one entry for every
 * target that is patched in and set up ({@link TubeBeamCast}, {@link HomeAudioCast}), followed
 * by an entry for the Cast dialog of the app. With no such target, or with no video open, the
 * Cast button behaves as it does in the unpatched app.
 */
@SuppressWarnings("unused")
public final class CastButton {
    private static final String TAG = "CastButton";

    /**
     * Class of the Morphe YouTube patches that tracks the video of the player. It is only in the
     * app if those patches were applied as well, in any order relative to these patches.
     */
    private static final String MORPHE_VIDEO_INFORMATION =
            "app.morphe.extension.youtube.patches.VideoInformation";

    /** An entry of the Cast button list or of the video menu: one per target. */
    static final class Entry {
        /** Stable name of the target, which the video menu items carry. */
        final String key;
        final String label;
        /** Value of the icon enum of the app, for the video menu. */
        final int icon;
        /** Plays the video on the target. Run by a tap. */
        final Runnable action;
        /** Adds the video to the queue of the target. Run by a long press. Can be null. */
        final Runnable longPressAction;

        Entry(String key, String label, int icon, Runnable action, Runnable longPressAction) {
            this.key = key;
            this.label = label;
            this.icon = icon;
            this.action = action;
            this.longPressAction = longPressAction;
        }
    }

    /**
     * @param context    an activity where one is at hand, the application otherwise.
     * @param fromPlayer true for the open video, which continues at its position and stops
     *                   on the phone, false for a video picked from a list.
     * @return the entries of every target that is patched in and set up.
     */
    static List<Entry> targetEntries(Context context, String videoId, boolean fromPlayer) {
        List<Entry> entries = new ArrayList<>();
        TubeBeamCast.addEntries(context, videoId, fromPlayer, entries);
        HomeAudioCast.addEntries(context, videoId, fromPlayer, entries);
        return entries;
    }

    /** Video id from the hook of this patch. Used when the Morphe patches are not in the app. */
    private static volatile String hookedVideoId = "";

    /** Set while the Cast entry of the list clicks the Cast button, so the click passes through. */
    private static boolean openingCastDialog;

    private static boolean morpheLookupDone;
    private static Method morpheGetVideoId;
    private static Method morpheGetVideoTime;

    private CastButton() {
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
     * @return whether the Cast buttons are shown. With a target set up they always are, as the
     *         targets do not have to be Cast devices.
     */
    public static boolean isCastButtonAvailable(boolean isAvailable) {
        if (isAvailable) {
            return true;
        }
        try {
            Context context = currentApplication();
            return context != null
                    && (TubeBeamCast.isAvailable(context) || HomeAudioCast.isAvailable(context));
        } catch (Throwable t) {
            Log.w(TAG, "isCastButtonAvailable failed", t);
            return false;
        }
    }

    /**
     * Injection point. Called at the end of the constructors of the Cast button.
     */
    public static void onCastButtonCreated(View castButton) {
        try {
            if (HomeAudioCast.isEnabled()) {
                castButton.setOnLongClickListener(HomeAudioCast::showServerDialog);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onCastButtonCreated failed", t);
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
        return showList(castButton, () -> {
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
        onCastButtonCreated(castButton);
        return view -> {
            if (!showList(view, () -> original.onClick(view))) {
                original.onClick(view);
            }
        };
    }

    /**
     * @param openCastDialog opens the Cast dialog of the app.
     * @return true if the list was shown.
     */
    private static boolean showList(View castButton, Runnable openCastDialog) {
        try {
            Activity activity = findActivity(castButton.getContext());
            if (activity == null || activity.isFinishing()) {
                return false;
            }
            String videoId = currentVideoId();
            if (videoId.isEmpty()) {
                return false;
            }

            List<Entry> entries = targetEntries(activity, videoId, true);
            if (entries.isEmpty()) {
                return false;
            }
            entries.add(new Entry("cast", "Cast to a device", 0, openCastDialog, null));

            CharSequence[] labels = new CharSequence[entries.size()];
            for (int i = 0; i < labels.length; i++) {
                labels[i] = entries.get(i).label;
            }
            AlertDialog dialog = new AlertDialog.Builder(activity)
                    .setItems(labels, (clicked, which) -> run(entries.get(which).action, labels[which]))
                    .create();
            // A long press on a target adds the video to its queue instead of playing it.
            dialog.getListView().setOnItemLongClickListener((parent, view, position, id) -> {
                Runnable longPressAction = entries.get(position).longPressAction;
                if (longPressAction == null) {
                    return false;
                }
                dialog.dismiss();
                run(longPressAction, labels[position]);
                return true;
            });
            dialog.show();
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Could not show the list", t);
            return false;
        }
    }

    private static void run(Runnable action, CharSequence label) {
        try {
            action.run();
        } catch (Throwable t) {
            Log.w(TAG, "Entry failed: " + label, t);
        }
    }

    /**
     * The video keeps playing elsewhere, so the phone stops like it does when a Cast starts.
     * A media key goes to the media session of the app that is playing, which is YouTube.
     */
    static void pausePlayback(Context context) {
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
    static long currentVideoTimeMillis() {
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

    static Activity findActivity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    static Context currentApplication() throws Exception {
        return (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null);
    }
}
