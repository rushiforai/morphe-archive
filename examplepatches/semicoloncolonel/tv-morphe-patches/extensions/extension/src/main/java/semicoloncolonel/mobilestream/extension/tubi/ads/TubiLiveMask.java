package semicoloncolonel.mobilestream.extension.tubi.ads;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import semicoloncolonel.mobilestream.extension.shared.misc.AdBreakText;

/**
 * Tubi Android TV: masks live ad breaks with a black screen and muted audio.
 *
 * Live ads are stitched into the stream server-side, so they cannot be cut
 * out. Tubi plays live channels two ways, and each reports its ad events here:
 *
 * - Third-party channels (Dateline 24/7 and most others) play in the web app,
 *   in its own hls.js player. TubiLiveWeb relays that player's ad events.
 * - Channels the web app marks as Fox content play through Fox's native player
 *   SDK (TubiFoxPlayerTVFragment). Every ad event that SDK raises, from Yospace
 *   or IMA alike, goes through FoxPlayer.dispatchAdEvent(FoxAdEvent), and the
 *   patch hands each one to onFoxAdEvent.
 *
 * Fox path:
 * AD_BREAK_STARTED, AD_STARTED, and the roughly once-a-second AD_PROGRESS are
 * ticks: the first raises the mask, later ones keep it up. AD_BREAK_ENDED
 * lifts it, and so does a gap in the ticks, in case the end event is lost.
 * On-demand streams are ignored: Skip ads handles those.
 *
 * Tubi has a single activity (MainActivity) that hosts the web UI and the
 * player fragments, so the cover goes over it. On the Fox path, muting uses
 * Fox's own setMute(boolean), and the media stream is muted only if that
 * fails. On the web path, the web app's video element is muted.
 *
 * Pluto TV's PlutoLiveMask (ported from ajstrick81's design) is the model.
 */
@SuppressWarnings("unused")
public final class TubiLiveMask {
    private static final String TAG = "MSP-TUBI-LIVE";
    // AD_PROGRESS arrives about once a second while an ad plays.
    private static final long HIDE_DELAY_MS = 8_000L;
    // After AD_COMPLETED the next ad's AD_STARTED follows almost at once.
    private static final long AD_END_GRACE_MS = 3_000L;
    private static final long FAILSAFE_MS = 15L * 60L * 1000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);
    private static boolean callbacksRegistered;
    private static volatile Object foxPlayer;

    private static FrameLayout cover;
    private static boolean shown;
    private static boolean webSource;     // the break came from the web player
    private static boolean webMuted;      // true only if WE muted the web video
    private static boolean playerMuted;   // true only if WE muted the Fox player
    private static boolean streamMuted;
    private static int savedStreamVolume = -1;

    // Named classes, not lambdas: see the -repackageclasses note in
    // proguard-rules.pro.
    private static final class Lift implements Runnable {
        private final String reason;

        Lift(String reason) {
            this.reason = reason;
        }

        @Override
        public void run() {
            lift(reason);
        }
    }

    private static final class Show implements Runnable {
        private final long hideAfterMs;
        private final boolean web;

        Show(long hideAfterMs, boolean web) {
            this.hideAfterMs = hideAfterMs;
            this.web = web;
        }

        @Override
        public void run() {
            showOrKeep(hideAfterMs, web);
        }
    }

    /** After one ad ends, hold the mask only briefly; the next ad's events re-arm it. */
    private static final class Shorten implements Runnable {
        @Override
        public void run() {
            if (!shown) return;
            MAIN.removeCallbacks(HIDE);
            MAIN.postDelayed(HIDE, AD_END_GRACE_MS);
        }
    }

    private static final Runnable HIDE = new Lift("no ad events, break ended");
    private static final Runnable SHORTEN = new Shorten();
    private static final Runnable FAILSAFE = new Lift("failsafe");

    private TubiLiveMask() {
    }

    /** MainActivity onResume: the activity the cover goes over. */
    public static void registerActivity(Activity activity) {
        if (activity == null) return;
        activityRef = new WeakReference<>(activity);
        if (!callbacksRegistered) {
            try {
                activity.getApplication().registerActivityLifecycleCallbacks(new Tracker());
                callbacksRegistered = true;
            } catch (Throwable t) {
                Log.w(TAG, "could not track activities: " + t);
            }
        }
    }

    /** Follows the resumed activity, so a host the hooks do not cover still works. */
    private static final class Tracker implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            activityRef = new WeakReference<>(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (activityRef.get() == activity) MAIN.post(new Lift("activity paused"));
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
            if (activityRef.get() == activity) activityRef = new WeakReference<>(null);
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }
    }

    /** MainActivity onPause: lift at once, so the audio is never left muted in another app. */
    public static void onPlayerPause(Activity activity) {
        MAIN.post(new Lift("player paused"));
    }

    /** MainActivity onDestroy. */
    public static void unregisterActivity(Activity activity) {
        if (activityRef.get() == activity) {
            MAIN.post(new Lift("player closed"));
            activityRef = new WeakReference<>(null);
        }
    }

    /** Called first thing in FoxPlayer.dispatchAdEvent(FoxAdEvent). */
    public static void onFoxAdEvent(Object player, Object adEvent) {
        try {
            if (player == null || adEvent == null) return;
            if (isVod(player)) return;
            String type = adType(adEvent);
            if (type == null) return;
            switch (type) {
                case "AD_BREAK_STARTED":
                case "AD_STARTED":
                case "AD_PROGRESS":
                case "AD_BUFFERING":
                    foxPlayer = player;
                    MAIN.post(new Show(HIDE_DELAY_MS, false));
                    break;
                case "AD_COMPLETED":
                    MAIN.post(SHORTEN);
                    break;
                case "AD_BREAK_ENDED":
                case "ALL_ADS_COMPLETED":
                case "AD_BREAK_FETCH_ERROR":
                    MAIN.post(new Lift(type));
                    break;
                default:
                    break;
            }
        } catch (Throwable t) {
            Log.w(TAG, "could not read ad event: " + t);
        }
    }

    // Web path: TubiLiveWeb relays the web player's events through these.

    /** tb_adStart or tb_adTime: an ad is playing. */
    static void onWebAdTick() {
        MAIN.post(new Show(HIDE_DELAY_MS, true));
    }

    /** tb_adComplete: one ad ended; the next one re-arms the mask. */
    static void onWebAdComplete() {
        MAIN.post(SHORTEN);
    }

    /** tb_adPodComplete: the break is over. */
    static void onWebAdPodComplete() {
        MAIN.post(new Lift("tb_adPodComplete"));
    }

    private static boolean isVod(Object player) {
        try {
            return Boolean.TRUE.equals(player.getClass().getMethod("isVod").invoke(player));
        } catch (Throwable t) {
            return false;
        }
    }

    private static String adType(Object adEvent) {
        try {
            Object type = adEvent.getClass().getMethod("getAdType").invoke(adEvent);
            if (type instanceof Enum) return ((Enum<?>) type).name();
            return type == null ? null : String.valueOf(type);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void showOrKeep(long hideAfterMs, boolean web) {
        MAIN.removeCallbacks(HIDE);
        MAIN.postDelayed(HIDE, hideAfterMs);
        if (shown) return;
        webSource = web;
        MAIN.removeCallbacks(FAILSAFE);
        MAIN.postDelayed(FAILSAFE, FAILSAFE_MS);
        mute();
        showCover();
        shown = true;
        Log.i(TAG, "live ad break: mask on (" + (web ? "web player" : "Fox player") + ")");
    }

    private static void lift(String reason) {
        MAIN.removeCallbacks(HIDE);
        MAIN.removeCallbacks(FAILSAFE);
        if (!shown) return;
        removeCover();
        unmute();
        shown = false;
        Log.i(TAG, "live ad break: mask off (" + reason + ")");
    }

    private static void showCover() {
        if (cover != null) return;
        Activity activity = activityRef.get();
        if (activity == null) {
            Log.w(TAG, "no activity for the cover");
            return;
        }
        try {
            ViewGroup root = activity.findViewById(android.R.id.content);
            if (root == null) return;
            FrameLayout view = new FrameLayout(activity);
            view.setBackgroundColor(Color.BLACK);
            view.setClickable(false); // let key presses reach the player
            view.setFocusable(false);
            view.setElevation(1_000_000f);
            view.setTranslationZ(1_000_000f);
            TextView label = new TextView(activity);
            label.setText(AdBreakText.untimed());
            label.setTextColor(Color.LTGRAY);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            label.setGravity(Gravity.CENTER);
            int padding = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP, 32, activity.getResources().getDisplayMetrics());
            label.setPadding(padding, padding, padding, padding);
            view.addView(label, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(view, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            view.bringToFront();
            cover = view;
        } catch (Throwable t) {
            Log.w(TAG, "cover failed: " + t);
        }
    }

    private static void removeCover() {
        if (cover != null && cover.getParent() instanceof ViewGroup) {
            ((ViewGroup) cover.getParent()).removeView(cover);
        }
        cover = null;
    }

    private static void mute() {
        if (webSource) {
            if (!webMuted) webMuted = TubiLiveWeb.setVideoMuted(true);
            return;
        }
        if (playerMuted || streamMuted) return;
        // Leave the audio alone if the user had already muted the player.
        if (isPlayerMuted()) return;
        if (setPlayerMute(true)) {
            playerMuted = true;
            return;
        }
        AudioManager am = audioManager();
        if (am == null) return;
        try {
            savedStreamVolume = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
            streamMuted = true;
        } catch (Throwable t) {
            Log.w(TAG, "stream mute failed: " + t);
        }
    }

    private static void unmute() {
        if (webMuted) {
            TubiLiveWeb.setVideoMuted(false);
            webMuted = false;
        }
        if (playerMuted) {
            setPlayerMute(false);
            playerMuted = false;
        }
        if (streamMuted) {
            AudioManager am = audioManager();
            if (am != null && savedStreamVolume >= 0) {
                try {
                    // Only restore if it is still where we left it: if the
                    // user changed the volume during the break, keep theirs.
                    if (am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
                        am.setStreamVolume(AudioManager.STREAM_MUSIC, savedStreamVolume, 0);
                    }
                } catch (Throwable ignored) {
                }
            }
            streamMuted = false;
            savedStreamVolume = -1;
        }
    }

    /** FoxPlayer.getMuted(): the player's own mute state, not the device volume. */
    private static boolean isPlayerMuted() {
        Object player = foxPlayer;
        if (player == null) return false;
        try {
            return Boolean.TRUE.equals(player.getClass().getMethod("getMuted").invoke(player));
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean setPlayerMute(boolean mute) {
        Object player = foxPlayer;
        if (player == null) return false;
        try {
            player.getClass().getMethod("setMute", boolean.class).invoke(player, mute);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "Fox setMute(" + mute + ") failed: " + t);
            return false;
        }
    }

    private static AudioManager audioManager() {
        Activity activity = activityRef.get();
        if (activity == null) return null;
        try {
            return (AudioManager) activity.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
        } catch (Throwable t) {
            return null;
        }
    }
}
