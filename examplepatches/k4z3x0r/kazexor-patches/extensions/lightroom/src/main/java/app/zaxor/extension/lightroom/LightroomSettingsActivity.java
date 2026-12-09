// extensions/lightroom/src/main/java/app/zaxor/extension/lightroom/LightroomSettingsActivity.java
package app.zaxor.extension.lightroom;

import android.app.Activity;
import android.os.Bundle;

public final class LightroomSettingsActivity extends Activity {
    private LightroomSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LightroomSettings.init(this);
        LightroomLogger.init(this);
        dialog = new LightroomSettingsDialog(this);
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
