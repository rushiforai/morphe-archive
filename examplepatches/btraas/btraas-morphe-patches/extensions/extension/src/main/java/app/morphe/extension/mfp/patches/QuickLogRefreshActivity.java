package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.os.Bundle;

/**
 * An invisible screen that closes at once. Opening it pauses and resumes the screen below,
 * which makes screens that reload on resume (such as Today) show the diary after Undo.
 * Declared in the manifest by the Undo quick log patch.
 */
public class QuickLogRefreshActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        finish();
        overridePendingTransition(0, 0);
    }
}
