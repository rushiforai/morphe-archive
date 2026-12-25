package app.stylus.extension.vlc.patches;

import android.view.Gravity;
import android.view.SurfaceView;
import android.view.View;
import android.widget.FrameLayout;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

@SuppressWarnings("unused")
public final class DecoupleSubtitleScalingPatch {

    private DecoupleSubtitleScalingPatch() {
    }

    /**
     * Injection point for both subtitle layout paths in VideoHelper.
     *
     * <p>Fits the original picture inside the frame using the sample aspect ratio,
     * independently of the selected video crop or stretch mode.
     */
    public static void fit(SurfaceView subtitles, int width, int height, int sarNum, int sarDen) {
        View frame = (View) subtitles.getParent();
        int w = MATCH_PARENT;
        int h = MATCH_PARENT;
        if (frame != null && frame.getWidth() > 0 && frame.getHeight() > 0 && width > 0 && height > 0) {
            double aspect = (double) width / height;
            if (sarNum > 0 && sarDen > 0) {
                aspect *= (double) sarNum / sarDen;
            }
            w = Math.max(1, (int) Math.round(Math.min(frame.getWidth(), frame.getHeight() * aspect)));
            h = Math.max(1, (int) Math.round(Math.min(frame.getHeight(), frame.getWidth() / aspect)));
        }
        // VideoHelper mutates the video's LayoutParams in place on every resize.
        subtitles.setLayoutParams(new FrameLayout.LayoutParams(w, h, Gravity.CENTER));
    }
}
