package app.dualscreen.extension;

import android.app.Activity;
import android.os.Bundle;
import android.view.WindowManager;

/**
 * Fallback window for the video on the other display, used only if the device
 * refuses to show a Presentation window there. Declared in the manifest by the patch.
 */
public final class VideoHostActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Nothing to restore: the video view belongs to the YouTube activity.
        super.onCreate(null);
        VideoHostLayout layout = new VideoHostLayout(this);
        setContentView(layout);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        DualScreenController.hideSystemBars(getWindow());
        DualScreenController.onHostActivityCreated(this, layout);
    }

    @Override
    protected void onDestroy() {
        DualScreenController.onHostActivityDestroyed(this);
        super.onDestroy();
    }
}
