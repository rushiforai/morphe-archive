package com.leverageinventions.gboardtweaks.extension;

import android.app.ActionBar;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;

/**
 * Standalone native Activity hosting the Tweaks settings screen inside Gboard.
 */
public final class CustomSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);

        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.hide();
        }

        CustomSettingsHelper.restoreCrashRecoveryFlagIfPending(this);
        CustomSettingsHelper.attachCustomSettingsPage(this);
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        CustomSettingsHelper.refreshSystemBarsAppearance(this);
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (!CustomSettingsHelper.onActivityResult(this, requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    protected void onDestroy() {
        CustomSettingsHelper.clearPendingActivityState();
        super.onDestroy();
    }
}
