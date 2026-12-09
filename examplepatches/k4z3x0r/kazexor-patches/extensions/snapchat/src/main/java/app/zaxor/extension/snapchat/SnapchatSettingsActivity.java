// extensions/snapchat/src/main/java/app/zaxor/extension/snapchat/SnapchatSettingsActivity.java
package app.zaxor.extension.snapchat;

import android.app.Activity;
import android.os.Bundle;

public final class SnapchatSettingsActivity extends Activity {
    private SnapchatSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SnapchatSettings.init(this);
        SnapchatLogger.init(this);
        dialog = new SnapchatSettingsDialog(this);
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
