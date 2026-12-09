// extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLiteSettingsActivity.java
package app.zaxor.extension.tiktoklite;

import android.app.Activity;
import android.os.Bundle;

@SuppressWarnings("unused")
public final class TikTokLiteSettingsActivity extends Activity {
    private TikTokLiteSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TikTokLiteSettings.init(this);
        TikTokLiteWindowController.applyToActivity(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isFinishing() || isDestroyed()) return;
        if (dialog == null) {
            dialog = new TikTokLiteSettingsDialog(this);
            dialog.setOnDismissListener(d -> { if (!isFinishing()) finish(); });
        }
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            try { dialog.setOnDismissListener(null); if (dialog.isShowing()) dialog.dismiss(); } catch (Throwable ignored) {}
            dialog = null;
        }
        super.onDestroy();
    }
}
