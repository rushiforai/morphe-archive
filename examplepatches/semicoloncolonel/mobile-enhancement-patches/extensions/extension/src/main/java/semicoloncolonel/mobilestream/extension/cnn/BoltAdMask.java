package semicoloncolonel.mobilestream.extension.cnn;

import android.content.Context;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import semicoloncolonel.mobilestream.extension.shared.misc.AdBreakText;

/**
 * Covers and mutes the ads in CNN's on-demand clips.
 *
 * The clips play through the bolt (Discovery) player, which stitches its ads
 * into the stream on the server, so they cannot be removed, and the player
 * draws its own "Ad" overlay rather than the app's VideoAdState. The app's ad
 * analytics, however, mark the exact start and end of every break:
 * AdobeAnalyticsMediaAdStartedTracker runs with "adblockstart" when a break
 * begins and AdobeAnalyticsMediaAdEndedTracker with "adblockcomplete" when it
 * ends. Those drive a black cover over the player and mute the media volume for
 * the length of the break. The player's overlay reports itself through setState
 * on every playback, which is where the cover learns which view to sit on, so
 * it follows the clip whether it plays inline or full screen.
 */
@SuppressWarnings("unused")
public final class BoltAdMask {
    private static final String TAG = "MSP-CNN-ADS";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static WeakReference<View> anchor = new WeakReference<>(null);
    private static Context audioContext;
    private static View cover;
    private static boolean muted;

    private BoltAdMask() {
    }

    /** Injection point: UIVideoOverlay/BoltUIVideoOverlay.setState, to learn the player view. */
    public static void anchor(View overlay) {
        if (overlay == null) return;
        anchor = new WeakReference<>(overlay);
        audioContext = overlay.getContext().getApplicationContext();
    }

    /** Injection point: AdobeAnalyticsMediaAdStartedTracker, at the start of a break. */
    public static void onAdStart() {
        MAIN.post(BoltAdMask::show);
    }

    /** Injection point: AdobeAnalyticsMediaAdEndedTracker, at the end of a break. */
    public static void onAdEnd() {
        MAIN.post(BoltAdMask::hide);
    }

    private static void show() {
        try {
            View overlay = anchor.get();
            if (overlay == null) return;
            ViewGroup container = overlay.getParent() instanceof ViewGroup
                    ? (ViewGroup) overlay.getParent() : null;
            if (container == null) return;
            if (cover != null && cover.getParent() != container) removeCover();
            if (cover == null) {
                cover = buildCover(container.getContext());
                container.addView(cover, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            cover.bringToFront();
            if (!muted && audioContext != null) {
                AudioManager audio = (AudioManager) audioContext.getSystemService(Context.AUDIO_SERVICE);
                // Only mute, and only remember to unmute later, when the user had
                // not already muted the media stream themselves. Otherwise hide()
                // would turn their audio back on at the end of the break.
                if (!audio.isStreamMute(AudioManager.STREAM_MUSIC)) {
                    audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0);
                    muted = true;
                }
            }
            Log.i(TAG, "Video ad covered");
        } catch (Exception ex) {
            Log.e(TAG, "show failure", ex);
        }
    }

    private static void hide() {
        try {
            removeCover();
            if (muted && audioContext != null) {
                AudioManager audio = (AudioManager) audioContext.getSystemService(Context.AUDIO_SERVICE);
                audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0);
                muted = false;
                Log.i(TAG, "Video ad ended");
            }
        } catch (Exception ex) {
            Log.e(TAG, "hide failure", ex);
        }
    }

    private static void removeCover() {
        if (cover != null) {
            ViewGroup parent = (ViewGroup) cover.getParent();
            if (parent != null) parent.removeView(cover);
            cover = null;
        }
    }

    private static View buildCover(Context context) {
        FrameLayout layout = new FrameLayout(context);
        layout.setBackgroundColor(Color.BLACK);
        // Taps on the cover close nothing and open no ad.
        layout.setClickable(true);

        TextView label = new TextView(context);
        label.setText(AdBreakText.untimed());
        label.setTextColor(Color.LTGRAY);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setGravity(Gravity.CENTER);
        int padding = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 24, context.getResources().getDisplayMetrics());
        label.setPadding(padding, padding, padding, padding);
        layout.addView(label, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
        return layout;
    }
}
