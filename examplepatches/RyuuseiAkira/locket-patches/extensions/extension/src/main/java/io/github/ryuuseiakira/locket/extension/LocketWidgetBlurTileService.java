// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketWidgetBlurTileService.java
// Java / Android API 26+ / Non-Root Quick Settings Tile toggling live Home Widget Privacy Blur
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Quick Settings Widget Privacy Blur TileService with unlockAndRun unblur guard)

package io.github.ryuuseiakira.locket.extension;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * Non-root Android Quick Settings tile ({@code "Locket Blur"}) registered in
 * {@code AndroidManifest.xml} by {@code CleanMinimalWidgetPatch}. Toggles live Home-Screen Widget
 * Privacy Blur with one shade tap; permits blurring immediately while locked, but requires device
 * unlock via {@link #unlockAndRun(Runnable)} before unblurring private photos.
 */
@SuppressWarnings("unused")
public final class LocketWidgetBlurTileService extends TileService {

    private boolean isFeatureReady() {
        LocketPatchesSettings.init(this);
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.CLEAN_MINIMAL_WIDGET);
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
        final boolean nextBlur = !LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_PRIVACY_BLUR);
        Runnable applyToggle = new Runnable() {
            @Override
            public void run() {
                LocketPatchesSettings.setOptionBoolean(
                        LocketWidgetBlurTileService.this,
                        LocketPatchOption.WIDGET_PRIVACY_BLUR,
                        nextBlur
                );
                LocketCleanWidget.requestWidgetRefresh(LocketWidgetBlurTileService.this);
                updateTileState();
                LocketPatchesLogger.info("WidgetBlurTile", "Quick Settings Widget Privacy Blur=" + nextBlur);
            }
        };
        if (!nextBlur && isLocked()) {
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
            tile.setLabel("Locket Blur");
            tile.updateTile();
            return;
        }
        boolean blurred = LocketPatchesSettings.getOptionBoolean(LocketPatchOption.WIDGET_PRIVACY_BLUR);
        tile.setState(blurred ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(blurred ? "Widget Blurred" : "Blur Widget");
        tile.updateTile();
    }
}
