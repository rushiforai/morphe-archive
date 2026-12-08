// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSettingsActivity.java
// Java / Android API 26+ / Internal non-exported Activity hosting the Facebook X0R Aurora X0R v2 Hub

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.os.Bundle;

import app.zaxor.aurora.AuroraComponents;

public final class FacebookSettingsActivity extends Activity {

    private FacebookSettingsDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FacebookSettings.init(this);
        FacebookWindowController.applyRecentsShield(this);
        if (FacebookAppLock.isCurrentlyLocked()) {
            finish();
            return;
        }
        dialog = new FacebookSettingsDialog(this);
        dialog.setOnDismissListener(d -> {
            if (!isFinishing()) finish();
        });
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (FacebookAppLock.isCurrentlyLocked()) {
            dismissHubAndFinish();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (!isChangingConfigurations() && FacebookAppLock.isLockRequired()) {
            AuroraComponents.dismissAllForActivity(this);
            dismissHubAndFinish();
        }
    }

    @Override
    protected void onDestroy() {
        if (dialog != null && dialog.isShowing()) {
            try { dialog.dismiss(); } catch (Throwable ignored) {}
        }
        super.onDestroy();
    }

    private void dismissHubAndFinish() {
        if (dialog != null && dialog.isShowing()) {
            try { dialog.dismiss(); } catch (Throwable ignored) {}
        }
        if (!isFinishing()) finish();
    }
}
