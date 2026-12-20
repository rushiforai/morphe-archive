package dev.jason.gboardpatches.extension.webclipboard;

import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsActivity;

public final class WebClipboardTileService extends TileService {
    private static final String TAG = "GboardWebClipboard";

    @Override
    public void onStartListening() {
        try { super.onStartListening(); syncTileState(); }
        catch (Throwable t) { Log.w(TAG, "Failed to start listening Web Clipboard tile", t); }
    }

    @Override
    public void onTileAdded() {
        try { super.onTileAdded(); syncTileState(); }
        catch (Throwable t) { Log.w(TAG, "Failed to add Web Clipboard tile", t); }
    }

    @Override
    public void onClick() {
        try {
            super.onClick();
            if (isLocked()) unlockAndRun(this::toggleTile);
            else toggleTile();
        } catch (Throwable t) { Log.w(TAG, "Failed to handle Web Clipboard tile click", t); }
    }

    @SuppressWarnings("deprecation")
    private void toggleTile() {
        if (!WebClipboardPreferences.isEnabled(WebClipboardPreferences.preferences(this))
                && !WebClipboardLocalNetworkPermission.isGranted(this)) {
            Intent settings = new Intent(this, GboardPatchesSettingsActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putStringArrayListExtra(GboardPatchesSettingsActivity.EXTRA_NAVIGATION_PATH, new ArrayList<>(Arrays.asList(
                            "dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettingsFeature",
                            "dev.jason.gboardpatches.extension.clipboard.GboardWebClipboardSettingsFeature")));
            if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(PendingIntent.getActivity(this, 0x5743, settings, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
            else startActivityAndCollapse(settings);
            Toast.makeText(this, "Grant local network permission, then enable Web Clipboard", Toast.LENGTH_LONG).show();
            updateTile(false);
            return;
        }
        updateTile(WebClipboardTileController.toggle(this));
    }

    private void syncTileState() {
        SharedPreferences prefs = WebClipboardPreferences.preferences(this);
        boolean running = WebClipboardTileController.isServiceRunning(this);
        if (WebClipboardTileController.shouldRestoreService(prefs, running)) ClipboardSyncService.startOrUpdate(this);
        updateTile(WebClipboardTileController.isTileActive(prefs, running));
    }

    private void updateTile(boolean enabled) {
        Tile tile = getQsTile();
        if (tile == null) return;
        List<String> urls = WebClipboardEndpointResolver.resolveUrls(WebClipboardPreferences.getPort(WebClipboardPreferences.preferences(this)));
        tile.setLabel("Web Clipboard");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) tile.setSubtitle(WebClipboardTileController.buildStatusSubtitle(urls));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) tile.setStateDescription(WebClipboardTileController.buildStateDescription(enabled, urls));
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
}
