// extensions/kinemaster/src/main/java/app/zaxor/extension/kinemaster/KineMasterSettingsActivity.java
package app.zaxor.extension.kinemaster;

import android.app.Activity;
import android.os.Bundle;

public final class KineMasterSettingsActivity extends Activity {
    private KineMasterSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        KineMasterSettings.init(this);
        KineMasterLogger.init(this);
        dialog = new KineMasterSettingsDialog(this);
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
