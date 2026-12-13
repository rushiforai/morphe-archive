/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketQuickSnapTileService.java
// Java / Android API 26+ / 100% Non-Root Android Quick Settings Tile launching Locket Camera in 1 tap

package app.zaxor.extension.locket;

import android.app.PendingIntent;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Standard Android Quick Settings {@link TileService} (100% non-root, zero privileged APIs)
 * allowing users to add a "Locket Snap" tile to the notification shade / Control Center and
 * launch straight into Locket's Camera tab from any screen.
 */
@SuppressWarnings("unused")
public final class LocketQuickSnapTileService extends TileService {

    public static final String QUICK_CAMERA_URI = "com.locket.locket://x/tab/camera";

    private boolean isQuickTileEnabled() {
        LocketPatchesSettings.init(this);
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.QUICK_TILE_SHORTCUTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.QUICK_TILE_SHORTCUTS);
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        try {
            boolean enabled = isQuickTileEnabled();
            Tile tile = getQsTile();
            if (tile != null) {
                tile.setLabel("Locket Snap");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    tile.setSubtitle(enabled
                            ? LocketI18n.tr("Chụp nhanh", "Quick Camera")
                            : LocketI18n.tr("Đã tắt trong Locket Aurora", "Disabled in Locket Aurora"));
                }
                tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_UNAVAILABLE);
                tile.updateTile();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!isQuickTileEnabled()) {
            return;
        }
        try {
            Intent launch = new Intent(Intent.ACTION_VIEW, Uri.parse(QUICK_CAMERA_URI));
            launch.setPackage(getPackageName());
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                PendingIntent pi = PendingIntent.getActivity(
                        this,
                        4101,
                        launch,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                startActivityAndCollapse(pi);
            } else {
                startActivityAndCollapseLegacy(launch);
            }
            LocketPatchesLogger.info("QuickTile", "Launched Locket Quick Camera from Quick Settings tile");
        } catch (Throwable t) {
            LocketPatchesLogger.warn("QuickTile", "Failed to launch from QS tile: " + t.getMessage());
        }
    }

    @SuppressWarnings("deprecation")
    private void startActivityAndCollapseLegacy(Intent intent) {
        startActivityAndCollapse(intent);
    }
}
