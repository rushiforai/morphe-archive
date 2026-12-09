// extensions/remini/src/main/java/app/zaxor/extension/remini/ReminiSettingsActivity.java
package app.zaxor.extension.remini;

import android.app.Activity;
import android.os.Bundle;

public final class ReminiSettingsActivity extends Activity {
    private ReminiSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ReminiSettings.init(this);
        ReminiLogger.init(this);
        dialog = new ReminiSettingsDialog(this);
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
