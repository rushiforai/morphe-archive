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

    /** Called by the patch with the newer seek bar's height at rest, in pixels: gives back the chosen one. */
    static int seekBarResting(View bar, int height) {
        try {
            if (!PlayerTweaksPatch.seekBarGrows(bar)) return height;
            return Math.round(height * seekBarScale());
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
            return height;
        }
    }

    /** Called by the patch with the newer seek bar's height while dragged, in pixels: gives back the chosen one. */
    static int seekBarDragging(View bar, int height) {
        try {
            if (!PlayerTweaksPatch.seekBarGrows(bar)) return height;
            return Math.round(height * (1f + (seekBarScale() - 1f) / 2f));
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
            return height;
        }
    }

    /** Called by the patch with the plain seek bar's height, in pixels: gives back the chosen one. */
    static int seekBarPlain(View bar, int height) {
        return Math.max(1, Math.round(height * seekBarScale()));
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
            if (seek != shownSeekScale) {
                shownSeekScale = seek;
                try {
                    // Its heights are taken when it's set up, so it's set up again with the new ones.
                    PlayerTweaksPatch.seekBarSetUp(bar);
                } catch (Throwable t) {
                    Log.e(YouTubeMusicHooks.TAG, "Seek bar", t);
                }
            }
            bar.requestLayout();
            bar.invalidate();
        }
    }
}
