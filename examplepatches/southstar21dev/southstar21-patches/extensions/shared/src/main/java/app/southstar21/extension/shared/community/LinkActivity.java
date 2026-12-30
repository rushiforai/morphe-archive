package app.southstar21.extension.shared.community;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

/** Takes a theme's link from the browser and hands it to the app ({@link ThemeLinks}). Shows nothing itself. */
public final class LinkActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            ThemeLinks.take(this, getIntent());
        } catch (Throwable t) {
            // An app that opens without the theme, at worst.
            Log.e("southstar21", "A theme's link failed", t);
        }
        finish();
    }
}
