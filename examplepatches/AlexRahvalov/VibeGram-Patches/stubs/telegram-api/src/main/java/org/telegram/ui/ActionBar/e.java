package org.telegram.ui.ActionBar;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

/**
 * Compile-time-only shape of Telegram's obfuscated BaseFragment (org.telegram.ui.ActionBar.e)
 * verified in Telegram Android 13.4.6 (build 74211). Never packaged into the extension DEX.
 */
public abstract class e {
    public View fragmentView;

    public e(Bundle arguments) {
    }

    public View createView(Context context) {
        return null;
    }

    public Context getContext() {
        return null;
    }

    public Activity getParentActivity() {
        return null;
    }

    public boolean presentFragment(e fragment) {
        return false;
    }

    public void setHasOwnBackground(boolean value) {
    }

    public boolean useSimpleActionBar() {
        return false;
    }

    public boolean isSupportEdgeToEdge() {
        return false;
    }

    public void onResume() {
    }

    public int getThemedColor(int key) {
        return 0;
    }

    public void startActivityForResult(Intent intent, int requestCode) {
    }

    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
    }
}
