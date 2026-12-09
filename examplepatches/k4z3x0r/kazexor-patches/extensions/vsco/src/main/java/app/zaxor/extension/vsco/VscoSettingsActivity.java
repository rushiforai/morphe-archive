// extensions/vsco/src/main/java/app/zaxor/extension/vsco/VscoSettingsActivity.java
package app.zaxor.extension.vsco;

import android.app.Activity;
import android.os.Bundle;

public final class VscoSettingsActivity extends Activity {
    private VscoSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        VscoSettings.init(this);
        VscoLogger.init(this);
        dialog = new VscoSettingsDialog(this);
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
