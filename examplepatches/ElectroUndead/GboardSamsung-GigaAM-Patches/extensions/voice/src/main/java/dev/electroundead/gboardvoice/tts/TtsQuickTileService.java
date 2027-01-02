package dev.electroundead.gboardvoice.tts;

import android.app.PendingIntent;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

import dev.electroundead.gboardvoice.VoiceSettings;

/**
 * Quick Settings tile ("Озвучить буфер / Озвучить экран / Стоп") that reads the system clipboard
 * or active screen aloud without opening the keyboard, and stops playback on a second tap.
 */
public final class TtsQuickTileService extends TileService {
    private static final int REQ_CLIPBOARD_TRAMPOLINE = 49108;
    private static final int REQ_SCREEN_TRAMPOLINE = 49109;

    public static void requestAddTile(Context context) {
        if (context == null) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (Build.VERSION.SDK_INT < 33) {
            Toast.makeText(appCtx, TtsI18n.tr(
                    "Откройте шторку → Изменить → добавьте «Озвучить буфер»",
                    "Open Quick Settings → Edit → add «Read clipboard»"), Toast.LENGTH_LONG).show();
            return;
        }
        try {
            StatusBarManager sbm = (StatusBarManager) appCtx.getSystemService(Context.STATUS_BAR_SERVICE);
            if (sbm == null) return;
            ComponentName cn = new ComponentName(appCtx, TtsQuickTileService.class);
            int iconRes = appCtx.getResources().getIdentifier(
                    "gboard_tts_tile_icon", "drawable", appCtx.getPackageName());
            Icon icon = Icon.createWithResource(appCtx,
                    iconRes != 0 ? iconRes : android.R.drawable.ic_lock_silent_mode_off);
            String label = TtsI18n.tr("Озвучить (Gboard)", "Read (Gboard)");
            sbm.requestAddTileService(cn, label, icon, appCtx.getMainExecutor(), resultCode -> {
                if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED) {
                    Toast.makeText(appCtx, TtsI18n.tr(
                            "Плитка «Озвучить буфер» добавлена в шторку",
                            "«Read clipboard» tile added to Quick Settings"), Toast.LENGTH_SHORT).show();
                } else if (resultCode == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                    Toast.makeText(appCtx, TtsI18n.tr(
                            "Плитка уже добавлена в шторку",
                            "Tile is already in Quick Settings"), Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Throwable ignored) {
            Toast.makeText(appCtx, TtsI18n.tr(
                    "Добавьте плитку «Озвучить буфер» в редакторе шторки",
                    "Add «Read clipboard» tile in Quick Settings editor"), Toast.LENGTH_LONG).show();
        }
    }

    public static void requestSync(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 24) return;
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        try {
            TileService.requestListeningState(appCtx, new ComponentName(appCtx, TtsQuickTileService.class));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        syncTile();
    }

    @Override
    public void onClick() {
        super.onClick();
        if (TtsBridge.isSpeaking()) {
            TtsBridge.stop();
            syncTile();
            return;
        }
        boolean preferScreen = TtsScreenReaderService.isConnected()
                && VoiceSettings.TTS_EXPAND_SCREEN.equals(VoiceSettings.getTtsSelectionExpand(this));
        if (preferScreen) {
            launchTrampoline(TtsProcessTextActivity.EXTRA_READ_SCREEN, REQ_SCREEN_TRAMPOLINE);
            syncTile();
            return;
        }
        String clip = TtsBridge.sanitizeText(TtsBridge.readClipboardText(this));
        if (!clip.isEmpty()) {
            TtsBridge.speakText(this, clip);
            syncTile();
            return;
        }
        if (TtsScreenReaderService.isConnected()) {
            launchTrampoline(TtsProcessTextActivity.EXTRA_READ_SCREEN, REQ_SCREEN_TRAMPOLINE);
            syncTile();
            return;
        }
        launchTrampoline(TtsProcessTextActivity.EXTRA_READ_CLIPBOARD, REQ_CLIPBOARD_TRAMPOLINE);
    }

    @SuppressWarnings("deprecation")
    private void launchTrampoline(String extraFlag, int requestCode) {
        try {
            Intent intent = new Intent(this, TtsProcessTextActivity.class);
            intent.putExtra(extraFlag, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            if (Build.VERSION.SDK_INT >= 34) {
                PendingIntent pi = PendingIntent.getActivity(
                        this,
                        requestCode,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                startActivityAndCollapse(pi);
            } else {
                startActivityAndCollapse(intent);
            }
        } catch (Throwable ignored) {
        }
    }

    private void syncTile() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean speaking = TtsBridge.isSpeaking();
        boolean preferScreen = TtsScreenReaderService.isConnected()
                && VoiceSettings.TTS_EXPAND_SCREEN.equals(VoiceSettings.getTtsSelectionExpand(this));
        tile.setState(speaking ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(speaking
                ? TtsI18n.tr("Стоп озвучка", "Stop reading")
                : (preferScreen
                        ? TtsI18n.tr("Озвучить экран", "Read screen")
                        : TtsI18n.tr("Озвучить буфер", "Read clipboard")));
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(speaking
                    ? TtsI18n.tr("Идёт чтение…", "Reading…")
                    : TtsBridge.activeEngineBadgeLabel(this));
        }
        tile.updateTile();
    }
}
