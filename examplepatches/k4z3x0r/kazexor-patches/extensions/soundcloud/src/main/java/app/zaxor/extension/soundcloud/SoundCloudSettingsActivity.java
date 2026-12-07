// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudSettingsActivity.java
// Java / Android API 26+ / Standalone deep-link host Activity (zaxor-soundcloud://settings)

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.os.Bundle;

public final class SoundCloudSettingsActivity extends Activity {

    private SoundCloudSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoundCloudSettings.init(this);
        SoundCloudAppLock.ensureUnlocked(this, () -> {
            if (isFinishing() || isDestroyed()) return;
            dialog = new SoundCloudSettingsDialog(this);
            dialog.setOnDismissListener(d -> {
                if (!isFinishing()) finish();
            });
            dialog.show();
        });
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            try {
                dialog.setOnDismissListener(null);
                dialog.dismiss();
            } catch (Throwable ignored) {
            }
        }
        dialog = null;
        super.onDestroy();
    }
}
