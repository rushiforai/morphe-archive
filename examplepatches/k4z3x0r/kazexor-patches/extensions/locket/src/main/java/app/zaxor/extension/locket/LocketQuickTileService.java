/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketQuickTileService.java
// Java / Android API 26+ / Quick Settings Tile launching Locket Aurora Control Hub

package app.zaxor.extension.locket;

import android.annotation.TargetApi;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class LocketQuickTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        Tile tile = getQsTile();
        if (tile != null) {
            tile.setLabel("Locket X0R");
            tile.setState(LocketSettings.isMasterPaused() ? Tile.STATE_INACTIVE : Tile.STATE_ACTIVE);
            tile.updateTile();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onClick() {
        super.onClick();
        Intent intent = new Intent(this, LocketSettingsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                Api34.open(this, intent);
            } else {
                startActivityAndCollapse(intent);
            }
        } catch (RuntimeException unavailable) {
            android.util.Log.w("LocketQuickTile", "Unable to open Locket settings");
        }
    }

    @TargetApi(34)
    private static final class Api34 {
        static void open(TileService service, Intent intent) {
            PendingIntent launch = PendingIntent.getActivity(service, 0, intent, PendingIntent.FLAG_IMMUTABLE);
            service.startActivityAndCollapse(launch);
        }
    }
}
