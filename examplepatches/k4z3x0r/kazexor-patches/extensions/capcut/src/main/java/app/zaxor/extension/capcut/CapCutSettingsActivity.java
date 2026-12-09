// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSettingsActivity.java
// Java / Android API 26+ / Non-exported translucent host Activity launching CapCutSettingsDialog

package app.zaxor.extension.capcut;

import android.app.Activity;
import android.os.Bundle;

@SuppressWarnings("unused")
public final class CapCutSettingsActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        CapCutSettings.init(this);
        Runnable open = () -> {
            CapCutSettingsDialog dlg = new CapCutSettingsDialog(this);
            dlg.setOnDismissListener(d -> finish());
            dlg.show();
        };
        if (CapCutAppLock.isLockEnabled() && !CapCutAppLock.isSessionUnlocked()) {
            CapCutAppLock.confirmSensitiveChange(this, open, this::finish);
        } else {
            open.run();
        }
    }
}
