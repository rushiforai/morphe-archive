// extensions/deezer/src/main/java/app/zaxor/extension/deezer/DeezerSettingsActivity.java
package app.zaxor.extension.deezer;

import android.app.Activity;
import android.os.Bundle;

public final class DeezerSettingsActivity extends Activity {
    private DeezerSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DeezerSettings.init(this);
        DeezerLogger.init(this);
        dialog = new DeezerSettingsDialog(this);
        dialog.setOnDismissListener(d -> {
            if (!isFinishing()) finish();
        });
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        if (dialog != null && dialog.isShowing()) {
            try { dialog.dismiss(); } catch (Throwable ignored) {}
        }
        dialog = null;
        super.onDestroy();
    }
}
