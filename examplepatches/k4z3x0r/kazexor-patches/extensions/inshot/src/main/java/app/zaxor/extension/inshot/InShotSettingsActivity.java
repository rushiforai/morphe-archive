// extensions/inshot/src/main/java/app/zaxor/extension/inshot/InShotSettingsActivity.java
package app.zaxor.extension.inshot;

import android.app.Activity;
import android.os.Bundle;

public final class InShotSettingsActivity extends Activity {
    private InShotSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InShotSettings.init(this);
        InShotLogger.init(this);
        dialog = new InShotSettingsDialog(this);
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
