package com.stsmorphe.extension;

import android.app.NativeActivity;

import java.io.File;

/**
 * Overrides {@link NativeActivity#getExternalFilesDir(String)} for {@code type == null} so native
 * code ({@code ANativeActivity::externalDataPath}) reads and writes saves in the user's custom directory,
 * and decodes any synced PC {@code .autosave} files before the game loads them.
 */
public class StsNativeActivity extends NativeActivity {
    @Override
    public File getExternalFilesDir(String type) {
        if (type == null) {
            File customDir = SaveLocationHelper.resolveWritableSaveDir(this);
            if (customDir != null) {
                SaveLocationHelper.decodePcSavesIfNeeded(this, customDir);
                return customDir;
            }
        }
        return super.getExternalFilesDir(type);
    }

    @Override
    protected void onResume() {
        SaveLocationHelper.decodePcSavesIfNeeded(this);
        super.onResume();
    }
}
