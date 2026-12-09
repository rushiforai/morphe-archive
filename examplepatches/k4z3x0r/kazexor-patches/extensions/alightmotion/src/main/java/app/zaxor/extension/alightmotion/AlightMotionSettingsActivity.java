// extensions/alightmotion/src/main/java/app/zaxor/extension/alightmotion/AlightMotionSettingsActivity.java
package app.zaxor.extension.alightmotion;

import android.app.Activity;
import android.os.Bundle;

public final class AlightMotionSettingsActivity extends Activity {
    private AlightMotionSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AlightMotionSettings.init(this);
        AlightMotionLogger.init(this);
        dialog = new AlightMotionSettingsDialog(this);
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
