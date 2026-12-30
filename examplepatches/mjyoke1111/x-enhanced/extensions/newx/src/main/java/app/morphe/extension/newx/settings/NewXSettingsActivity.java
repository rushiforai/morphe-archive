package app.morphe.extension.newx.settings;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;

import app.morphe.extension.crimera.settings.PikoSettingsActivity;
import app.morphe.extension.newx.featureswitches.FeatureSwitchImportExport;
import app.morphe.extension.newx.misc.RtlOverrideHelper;
import app.morphe.extension.newx.misc.UpdateFont;
import app.morphe.extension.newx.updates.AppUpdatesFragment;

/**
 * The activity the patch declares in the manifest. Layout, navigation and theming live in the shared
 * {@link PikoSettingsActivity}; NewX supplies its configuration through {@link NewXSettingsHost} and
 * only handles the results of the NewX features launched from its screens.
 */
public final class NewXSettingsActivity extends PikoSettingsActivity {
    public static final String EXTRA_OPEN_APP_UPDATES = "app.morphe.extension.newx.OPEN_APP_UPDATES";
    private static final int RESTORE_BACKUP_REQUEST_CODE = 0x5052;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        RtlOverrideHelper.applyConfigurationLtr(this);
        NewXSettingsSearchEnhancer.install();
        super.onCreate(savedInstanceState);
        NewXSettingsSearchEnhancer.install();
        RtlOverrideHelper.applyToActivity(this);
        if (savedInstanceState == null && shouldOpenAppUpdates(getIntent())) {
            openAppUpdatesScreen();
        }
    }

    private static boolean shouldOpenAppUpdates(@Nullable Intent intent) {
        return intent != null && intent.getBooleanExtra(EXTRA_OPEN_APP_UPDATES, false);
    }

    @SuppressWarnings("deprecation")
    private void openAppUpdatesScreen() {
        try {
            Field field = PikoSettingsActivity.class.getDeclaredField("SETTINGS_CONTAINER_ID");
            field.setAccessible(true);
            int containerId = field.getInt(null);
            if (findViewById(containerId) == null) return;
            getFragmentManager()
                    .beginTransaction()
                    .replace(containerId, new AppUpdatesFragment())
                    .addToBackStack(null)
                    .commit();
        } catch (Throwable throwable) {
            NewXLogger.printException(() -> "Failed to open App updates screen", throwable);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        RtlOverrideHelper.applyToActivity(this);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RESTORE_BACKUP_REQUEST_CODE
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {
            NewXSettingsHost.showPostRestoreNoticeIfNeeded(this);
        }
    }

    @Override
    protected void onUnhandledActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (FeatureSwitchImportExport.handleActivityResult(this, requestCode, resultCode, data)) {
            return;
        }
        UpdateFont.handleActivityResult(this, requestCode, resultCode, data);
    }
}
