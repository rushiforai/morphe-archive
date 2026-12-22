package me.toidicakhia.extension.tdtu;

import android.annotation.TargetApi;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Quick Settings tile (API 24+) that opens TDTU Student directly into the native TDTU Patches sheet.
 */
@TargetApi(Build.VERSION_CODES.N)
@SuppressWarnings("unused")
public class TdtuSettingsTile extends TileService {

    private static final String MAIN_ACTIVITY_CLASS = "tdtu.edu.vn.apptdtsinhvien.MainActivity";

    @Override
    public void onStartListening() {
        super.onStartListening();
        try {
            Tile tile = getQsTile();
            if (tile != null) {
                tile.setLabel("TDTU Patches");
                tile.setState(Tile.STATE_INACTIVE);
                tile.updateTile();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        final Intent intent = buildLaunchIntent();
        if (intent == null) {
            return;
        }
        Runnable launch = new Runnable() {
            @Override
            public void run() {
                launchActivity(intent);
            }
        };
        try {
            if (isLocked()) {
                unlockAndRun(launch);
                return;
            }
        } catch (Throwable ignored) {
        }
        launch.run();
    }

    @SuppressWarnings("deprecation")
    private void launchActivity(Intent intent) {
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                Api34TileHelper.startActivityAndCollapse(this, intent);
            } else {
                startActivityAndCollapse(intent);
            }
        } catch (Throwable ignored) {
        }
    }

    private Intent buildLaunchIntent() {
        Intent intent = null;
        try {
            intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
        } catch (Throwable ignored) {
        }
        if (intent == null) {
            intent = new Intent();
            intent.setClassName(getPackageName(), MAIN_ACTIVITY_CLASS);
        }
        intent.setAction(TdtuExtraEntry.ACTION_OPEN_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return intent;
    }

    @TargetApi(34)
    private static final class Api34TileHelper {
        static void startActivityAndCollapse(TileService service, Intent intent) {
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    service,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            service.startActivityAndCollapse(pendingIntent);
        }
    }
}
