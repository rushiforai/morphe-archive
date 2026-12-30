package app.southstar21.extension.youtubemusic.player;

import android.app.Activity;
import android.graphics.Paint;
import android.util.Log;
import android.view.View;

import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/** Player tweaks: the times under the seek bar bigger or bold, and the seek bar thicker. */
final class SeekBarAndTimes {
    /** How much each time size scales YouTube Music's 12sp. */
    private static final float[] TIME_SCALES = {1f, 1.3f, 1.6f};
    /** How much thicker the seek bar is at rest; dragged, it grows by half as much again. */
    private static final float[] PROGRESS_BAR_SCALES = {1f, 1.6f, 2.2f};
    /** The time bar's text paints, with the size YouTube Music gave each. */
    private static final Map<Paint, Float> timePaints = new WeakHashMap<>();
    /** The typeface YouTube Music gave each of the time bar's text paints, to go back to. */
    private static final Map<Paint, android.graphics.Typeface> timeFaces = new WeakHashMap<>();

    private SeekBarAndTimes() {
    }

    /**
     * Called by the patch each time YouTube Music sets up one of the time bar's text paints
     * (elapsed and total time): scales the size it gave to the chosen one.
     */
    static void timeTextPaint(Paint paint) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || paint == null) return;
            float base = paint.getTextSize();
            timePaints.put(paint, base);
            timeFaces.put(paint, paint.getTypeface());
            paint.setTextSize(base * timeScale());
            setTimeWeight(paint, paint.getTypeface());
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player times", t);
        }
    }

    /** Gives a time paint YouTube Music's own typeface, or its bold, as chosen. */
    private static void setTimeWeight(Paint paint, android.graphics.Typeface own) {
        if (!Settings.timeBold()) {
            paint.setTypeface(own);
            paint.setFakeBoldText(false);
            return;
        }
        android.graphics.Typeface bold = android.graphics.Typeface.create(own, android.graphics.Typeface.BOLD);
        paint.setTypeface(bold);
        // A typeface with no bold of its own is thickened instead.
        paint.setFakeBoldText(bold == null || !bold.isBold());
    }

    private static float seekBarScale() {
        int size = Settings.progressBar();
        return PlayerTweaksPatch.isIncluded() && size > 0 && size < PROGRESS_BAR_SCALES.length ? PROGRESS_BAR_SCALES[size] : 1f;
    }

    /** The seek bar's heights as YouTube Music gave them, in pixels; 0 until it has. */
    private static int ownResting, ownDragging;
    /** How long the seek bar takes to grow, in milliseconds, for the versions that ask for it; 0 otherwise. */
    private static int ownDuration;

    /** Called by the patch with the seek bar's height at rest, in pixels: gives back the chosen one. */
    static int seekBarResting(int height) {
        ownResting = height;
        try {
            shownSeekScale = seekBarScale();
            return restingHeight();
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
            return height;
        }
    }

    /** Called by the patch with the seek bar's height while dragged, in pixels: gives back the chosen one. */
    static int seekBarDragging(int height) {
        ownDragging = height;
        try {
            return draggingHeight();
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
            return height;
        }
    }

    /**
     * The same for the time bar of YouTube Music 9.35.54, which has two styles. The plain one's
     * heights here are its round handle's: they stay, and its bar goes through {@link #seekBarPlain}.
     */
    static int seekBarResting(View bar, int height) {
        if (PlayerTweaksPatch.seekBarGrows(bar)) return seekBarResting(height);
        ownResting = 0;
        return height;
    }

    static int seekBarDragging(View bar, int height) {
        if (PlayerTweaksPatch.seekBarGrows(bar)) return seekBarDragging(height);
        ownDragging = 0;
        return height;
    }

    static void seekBarDuration(int duration) {
        ownDuration = duration;
    }

    /** Called by the patch as the plain seek bar is laid out, with its height in pixels: gives back the chosen one. */
    static int seekBarPlain(int height) {
        try {
            return Math.max(1, Math.round(height * seekBarScale()));
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
            return height;
        }
    }

    private static int restingHeight() {
        return Math.round(ownResting * seekBarScale());
    }

    private static int draggingHeight() {
        return Math.round(ownDragging * (1f + (seekBarScale() - 1f) / 2f));
    }

    private static float timeScale() {
        int size = Settings.timeSize();
        return size >= 0 && size < TIME_SCALES.length ? TIME_SCALES[size] : 1f;
    }

    /** The seek bar thickness the time bar was last set up with here. */
    private static float shownSeekScale = 1f;

    static void refreshTimes(Activity activity) {
        float scale = timeScale();
        for (Map.Entry<Paint, Float> entry : timePaints.entrySet()) {
            Paint paint = entry.getKey();
            if (paint == null) continue;
            paint.setTextSize(entry.getValue() * scale);
            if (timeFaces.containsKey(paint)) setTimeWeight(paint, timeFaces.get(paint));
        }
        View bar = AlbumArt.find(activity.getWindow().getDecorView(), PlayerTweaksPatch.timeBarId);
        if (bar != null) {
            float seek = seekBarScale();
            if (seek != shownSeekScale && ownResting > 0 && ownDragging > 0) {
                shownSeekScale = seek;
                try {
                    // Its heights are taken when it's set up, so it's given new ones.
                    if (ownDuration > 0) {
                        PlayerTweaksPatch.seekBarSetUp(bar, restingHeight(), draggingHeight(), ownDuration, null);
                    } else {
                        PlayerTweaksPatch.seekBarSetUp(bar, restingHeight(), draggingHeight(), null);
                    }
                } catch (Throwable t) {
                    Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
                }
            }
            bar.requestLayout();
            bar.invalidate();
        }
    }
}
