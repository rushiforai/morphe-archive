// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudSquareWidget.java
// Java / Android API 26+ / Compact 2x2 dark square home-screen player widget synced with live playback
// Inspired by Allvoid/arsound SquarePlayerWidgetPatch (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.widget.RemoteViews;

import app.zaxor.extension.soundcloud.SoundCloudI18n;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudSquareWidget extends AppWidgetProvider {

    public static final String ACTION_PREV = "app.zaxor.soundcloud.WIDGET_PREV";
    public static final String ACTION_TOGGLE = "app.zaxor.soundcloud.WIDGET_TOGGLE";
    public static final String ACTION_NEXT = "app.zaxor.soundcloud.WIDGET_NEXT";

    private static volatile String lastTitle = "";
    private static volatile String lastArtist = "";
    private static volatile Bitmap lastArtwork;
    private static volatile boolean lastPlaying;

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] appWidgetIds) {
        if (context == null || manager == null || appWidgetIds == null) return;
        for (int id : appWidgetIds) {
            try {
                RemoteViews rv = buildViews(context);
                if (rv != null) manager.updateAppWidget(id, rv);
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (context == null || intent == null || intent.getAction() == null) return;
        String act = intent.getAction();
        if (ACTION_PREV.equals(act)) {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS);
        } else if (ACTION_TOGGLE.equals(act)) {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            lastPlaying = !lastPlaying;
            pushUpdate(context);
        } else if (ACTION_NEXT.equals(act)) {
            dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT);
        }
    }

    /** Hooked at entry of {@code PlayerWidgetPresenter.b(RemoteViews)} to mirror stock widget refreshes. */
    public static void onPlayerWidget(Object presenter, RemoteViews stockViews) {
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx != null && SoundCloudSettings.isActive("square_player_widget")) {
            pushUpdate(ctx);
        }
    }

    public static void onMetadataUpdate(String title, String artist, Bitmap artwork) {
        if (title != null && !title.isEmpty()) lastTitle = title;
        if (artist != null) lastArtist = artist;
        if (artwork != null && !artwork.isRecycled()) lastArtwork = artwork;
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx != null && SoundCloudSettings.isActive("square_player_widget")) {
            pushUpdate(ctx);
        }
    }

    public static void onPlayingStateChanged(boolean playing) {
        if (lastPlaying == playing) return;
        lastPlaying = playing;
        Context ctx = SoundCloudSettings.getAppContext();
        if (ctx != null && SoundCloudSettings.isActive("square_player_widget")) {
            pushUpdate(ctx);
        }
    }

    public static void pushUpdate(Context context) {
        if (context == null) return;
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            if (mgr == null) return;
            ComponentName cn = new ComponentName(context, SoundCloudSquareWidget.class);
            int[] ids = mgr.getAppWidgetIds(cn);
            if (ids == null || ids.length == 0) return;
            RemoteViews rv = buildViews(context);
            if (rv != null) {
                mgr.updateAppWidget(ids, rv);
            }
        } catch (Throwable ignored) {
        }
    }

    private static RemoteViews buildViews(Context context) {
        String pkg = context.getPackageName();
        int layoutId = context.getResources().getIdentifier("zaxor_sc_widget_square", "layout", pkg);
        if (layoutId == 0) return null;

        RemoteViews rv = new RemoteViews(pkg, layoutId);
        int coverId = resId(context, "zaxor_sw_cover", "id");
        int titleId = resId(context, "zaxor_sw_title", "id");
        int artistId = resId(context, "zaxor_sw_artist", "id");
        int prevId = resId(context, "zaxor_sw_prev", "id");
        int playId = resId(context, "zaxor_sw_play", "id");
        int nextId = resId(context, "zaxor_sw_next", "id");

        String title = (lastTitle != null && !lastTitle.isEmpty()) ? lastTitle : "SoundCloud X0R";
        String artist = (lastArtist != null && !lastArtist.isEmpty()) ? lastArtist : SoundCloudI18n.t("Tap to open", "Chạm để mở");
        if (titleId != 0) rv.setTextViewText(titleId, title);
        if (artistId != 0) rv.setTextViewText(artistId, artist);

        Bitmap art = lastArtwork;
        if (coverId != 0 && art != null && !art.isRecycled()) {
            rv.setImageViewBitmap(coverId, art);
        }

        if (playId != 0) {
            int iconRes = resId(context, lastPlaying ? "zaxor_sc_widget_pause" : "zaxor_sc_widget_play", "drawable");
            if (iconRes != 0) rv.setImageViewResource(playId, iconRes);
        }

        Intent launch = context.getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch != null && coverId != 0) {
            PendingIntent openPi = PendingIntent.getActivity(
                    context, 100, launch, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            rv.setOnClickPendingIntent(coverId, openPi);
            if (titleId != 0) rv.setOnClickPendingIntent(titleId, openPi);
        }

        if (prevId != 0) rv.setOnClickPendingIntent(prevId, actionPi(context, ACTION_PREV, 101));
        if (playId != 0) rv.setOnClickPendingIntent(playId, actionPi(context, ACTION_TOGGLE, 102));
        if (nextId != 0) rv.setOnClickPendingIntent(nextId, actionPi(context, ACTION_NEXT, 103));
        return rv;
    }

    private static PendingIntent actionPi(Context context, String action, int reqCode) {
        Intent intent = new Intent(context, SoundCloudSquareWidget.class);
        intent.setAction(action);
        return PendingIntent.getBroadcast(
                context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void dispatchMediaKey(Context context, int keyCode) {
        try {
            AudioManager am = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
        } catch (Throwable ignored) {
        }
    }

    private static int resId(Context ctx, String name, String type) {
        return ctx.getResources().getIdentifier(name, type, ctx.getPackageName());
    }
}
