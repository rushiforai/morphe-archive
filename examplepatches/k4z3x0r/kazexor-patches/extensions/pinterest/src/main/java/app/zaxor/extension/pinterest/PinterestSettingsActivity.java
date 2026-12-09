// extensions/pinterest/src/main/java/app/zaxor/extension/pinterest/PinterestSettingsActivity.java
package app.zaxor.extension.pinterest;

import android.app.Activity;
import android.os.Bundle;

public final class PinterestSettingsActivity extends Activity {
    private PinterestSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PinterestSettings.init(this);
        PinterestLogger.init(this);
        dialog = new PinterestSettingsDialog(this);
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
