// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketQuickSnapTileService.java
// Java / Android API 26+ / Non-root Android Quick Settings 'Locket Snap' TileService
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Quick Settings TileService concept)

package io.github.ryuuseiakira.locket.extension;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Android Quick Settings tile ({@code "Locket Snap"}) registered in {@code AndroidManifest.xml}
 * by {@code QuickSettingsTileAndShortcutsPatch}. Tapping the tile opens Locket straight to the
 * Camera viewfinder.
 */
@SuppressWarnings("unused")
public final class LocketQuickSnapTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        LocketPatchesSettings.init(this);
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean active = !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.QUICK_TILE_SHORTCUTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.QUICK_TILE_SHORTCUTS);
        tile.setLabel("Locket Snap");
        tile.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onClick() {
        super.onClick();
        LocketPatchesSettings.init(this);
        boolean active = !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.QUICK_TILE_SHORTCUTS)
                && LocketPatchesSettings.isActive(LocketPatchFeature.QUICK_TILE_SHORTCUTS);
        if (!active) {
            Tile tile = getQsTile();
            if (tile != null) {
                tile.setState(Tile.STATE_INACTIVE);
                tile.updateTile();
            }
            return;
        }
        Intent launch = LocketShortcutsManager.buildShortcutIntent(this, LocketShortcutsManager.TARGET_CAMERA);
        if (launch == null) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                PendingIntent pi = PendingIntent.getActivity(
                        this,
                        0x4C51,
                        launch,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );
                startActivityAndCollapse(pi);
            } else {
                startActivityAndCollapse(launch);
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("QuickTile", "Tile launch failed: " + t.getMessage());
            try {
                startActivity(launch);
            } catch (Throwable ignored) {
            }
        }
    }
}
