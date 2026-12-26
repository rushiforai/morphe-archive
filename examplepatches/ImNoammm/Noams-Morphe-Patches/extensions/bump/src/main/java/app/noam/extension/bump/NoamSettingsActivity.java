package app.noam.extension.bump;

import android.app.Activity;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowInsetsController;

/** Noam's Patches as its own screen, for installs where Android knows this activity. */
public final class NoamSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        Utils.setContext(this);
        setTitle("Noam's Patches");
        setContentView(PatchesMenu.build(this, this::finish));
        lightBars(getWindow());
    }

    /** Bump's screens are always light, so the bar icons are always dark. */
    static void lightBars(Window window) {
        int dark = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        window.getInsetsController().setSystemBarsAppearance(dark, dark);
    }
}
