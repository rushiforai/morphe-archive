package qe;

import android.view.View;

/**
 * What lets a video be pinched larger and moved about: Sync's own fork of PhotoView's attacher,
 * applying a matrix to the texture the video is drawn on.
 *
 * <p>It is the touch listener already on the player, which is the one our gestures sit in front
 * of, so it is also what a touch is handed to when it is not ours.
 *
 * <p>Compile only, and named as the app names it. Only the member used is declared.
 */
public class b implements View.OnTouchListener {
    /**
     * @return How much larger than the view the video is being drawn, one meaning not at all.
     *         Worked out from the matrix exactly as PhotoView does, which is how it was told
     *         apart from the three beside it that only answer with its limits.
     */
    public float w() {
        throw new UnsupportedOperationException("Stub");
    }

    @Override
    public boolean onTouch(View view, android.view.MotionEvent event) {
        throw new UnsupportedOperationException("Stub");
    }
}
