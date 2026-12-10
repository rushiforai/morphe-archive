/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWidgetPrivacyTileService.java
// Java / Android API 26+ / Non-Root Quick Settings Tile toggling live Home Widget Privacy Blur

package app.zaxor.extension.locket;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * 100% Non-Root Android Quick Settings tile ("Locket Blur") toggling live Home-Screen Widget
 * Privacy Blur on/off with a single shade tap before handing your phone to someone else.
 */
@SuppressWarnings("unused")
public final class LocketWidgetPrivacyTileService extends TileService {

    private boolean isFeatureReady() {
        LocketPatchesSettings.init(this);
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP)
                && LocketPatchesSettings.isActive(LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP);
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTileState();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (!isFeatureReady()) {
            updateTileState();
            return;
        }
        final boolean next = !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_PRIVACY_BLUR);
        Runnable applyToggle = () -> {
            LocketPatchesSettings.setOptionBoolean(this, LocketPatchOption.WIDGET_PRIVACY_BLUR, next);
            LocketCleanWidget.requestWidgetRefresh(this);
            updateTileState();
            LocketPatchesLogger.info("WidgetBlurTile", "Quick Settings Widget Privacy Blur=" + next);
        };
        // Permit enabling privacy blur while locked, but require device unlock before unblurring private photos.
        if (!next && isLocked()) {
            unlockAndRun(applyToggle);
        } else {
            applyToggle.run();
        }
    }

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        if (!isFeatureReady()) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            tile.setLabel(LocketI18n.tr("Mờ Widget (Tắt)", "Widget Blur (Off)"));
            tile.updateTile();
            return;
        }
        boolean blurred = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_PRIVACY_BLUR);
        tile.setState(blurred ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(blurred
                ? LocketI18n.tr("Widget Đang Mờ", "Widget Blurred")
                : LocketI18n.tr("Làm Mờ Widget", "Blur Widget"));
        tile.updateTile();
    }
}
