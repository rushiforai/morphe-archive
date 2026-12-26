package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;

/**
 * The see-through screen Record the screen too asks Android from (#411). Android's own question needs an activity to
 * answer to, and Messenger's call screen has none of ours, so this one opens over it, asks, hands the answer to
 * {@link CallVideo} and goes. Leaving it unanswered is a no.
 */
public final class CallVideoConsent extends Activity {
    private static final int REQUEST = 411;
    /** The one on screen, so a recording that ends first can take the question away. Main thread. */
    private static CallVideoConsent showing;
    private boolean answered;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        // Back from a change Android made to the screen: the question is still up, and its answer comes here.
        if (state != null) {
            showing = this;
            return;
        }
        if (!CallVideo.waiting()) {
            answered = true;
            finish();
            return;
        }
        showing = this;
        try {
            MediaProjectionManager projections = getSystemService(MediaProjectionManager.class);
            if (projections == null) throw new IllegalStateException("no screen capture on this phone");
            startActivityForResult(projections.createScreenCaptureIntent(), REQUEST);
        } catch (RuntimeException refused) {
            answer(RESULT_CANCELED, null, refused);
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == REQUEST) answer(result, data, null);
    }

    private void answer(int result, Intent consent, Throwable error) {
        if (answered) return;
        answered = true;
        if (showing == this) showing = null;
        try {
            CallVideo.answered(this, result, consent, error);
        } finally {
            finish();
        }
    }

    @Override protected void onDestroy() {
        if (showing == this) showing = null;
        // Closed without an answer, which leaves the call as sound.
        if (!answered && !isChangingConfigurations()) {
            answered = true;
            CallVideo.answered(getApplicationContext(), RESULT_CANCELED, null, null);
        }
        super.onDestroy();
    }

    /** Takes the question away once nothing waits on it any more. Main thread. */
    static void withdraw() {
        CallVideoConsent screen = showing;
        showing = null;
        if (screen == null || screen.isFinishing()) return;
        screen.answered = true;
        try {
            screen.finishActivity(REQUEST);
        } catch (RuntimeException alreadyGone) {
            // Android's question went by itself.
        }
        screen.finish();
    }
}
