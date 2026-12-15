package app.mapsvoice.extension.patchlog;

import android.app.Activity;
import android.os.Bundle;

/**
 * The log screen, opened from the "... log" icon that the "Patch log" patch adds to the app list (and from Maps'
 * Voice engine settings). It is see-through; only its dialogs show.
 */
public final class PatchLogActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PatchLog.start(this);
        PatchLog.showMenu(this, this::finish);
    }
}
