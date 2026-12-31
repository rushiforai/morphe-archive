package app.mapsvoice.extension.patchlog;

import android.app.Activity;
import android.os.Bundle;

/**
 * The log screen for when Maps itself doesn't open: Android's App info of Maps has it as the settings in the app. (In Maps,
 * the log is in BYD Settings.) It is see-through; only its dialogs show.
 */
public final class PatchLogActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PatchLog.start(this);
        PatchLog.showMenu(this, this::finish);
    }

    @Override
    protected void onDestroy() {
        PatchLog.closeDialog();
        super.onDestroy();
    }
}
