package app.morphe.extension.sabp.read;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.IBinder;

import app.morphe.extension.sabp.EppyDiag;
import app.morphe.extension.sabp.EppyRoute;

/**
 * Keeps a Filled passage playing with the screen off: a media service of eppy's own while a clip plays, with a
 * notification (also on the lock screen) saying "Narrating a skipped passage · 0:42 / 2:13" with Pause/Play and
 * Stop. Its media session is the newest that plays, so headset and Bluetooth buttons reach the clip, not SABP.
 */
public final class NarrationService extends Service {
    private static final String CHANNEL = "eppy_narration";
    private static final String ACTION_TOGGLE = "app.morphe.extension.sabp.NARRATION_TOGGLE";
    private static final String ACTION_STOP = "app.morphe.extension.sabp.NARRATION_STOP";
    /** The paused-at-a-skipped-passage notification's Play narration: extras first word and book folder. */
    public static final String ACTION_PLAY = "app.morphe.extension.sabp.NARRATION_PLAY";
    public static final String EXTRA_FIRST = "eppy_fill_first";
    private static final int ID = 0x7EA2;

    private static NarrationService running;
    private MediaSession session;

    static void show(Context c) {
        try {
            c.startForegroundService(new Intent(c, NarrationService.class));
        } catch (Throwable t) { // refused from the background: the clip still plays while the process lives
            EppyDiag.log("narration", "service: " + t.getClass().getSimpleName());
        }
    }

    static void hide(Context c) {
        c.stopService(new Intent(c, NarrationService.class));
    }

    static void update(Context c) {
        if (running != null) running.post();
    }

    /** The PendingIntent that plays a skipped passage's Filled passage (the paused notification's action). */
    public static PendingIntent playIntent(Context c, int firstWord) {
        Intent i = new Intent(c, NarrationService.class).setAction(ACTION_PLAY).putExtra(EXTRA_FIRST, firstWord);
        return PendingIntent.getForegroundService(c, 2, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        running = this;
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Narrating skipped passages", NotificationManager.IMPORTANCE_LOW));
        session = new MediaSession(this, "eppy narration");
        session.setCallback(new MediaSession.Callback() {
            @Override
            public void onPlay() {
                Narration n = Narration.get(NarrationService.this);
                if (!n.clipPlaying()) n.toggle();
            }

            @Override
            public void onPause() {
                Narration n = Narration.get(NarrationService.this);
                if (n.clipPlaying()) n.toggle();
            }

            @Override
            public void onStop() {
                Narration.get(NarrationService.this).finish(true);
            }
        });
        session.setActive(true);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notification n = notification();
        if (Build.VERSION.SDK_INT >= 34) startForeground(ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        else startForeground(ID, n);
        Narration nar = Narration.get(this);
        String a = intent != null ? intent.getAction() : null;
        if (ACTION_TOGGLE.equals(a)) nar.toggle();
        else if (ACTION_STOP.equals(a)) nar.finish(true);
        else if (ACTION_PLAY.equals(a)) {
            SkipPause.cancel(this);
            Narration.Clip c = nar.clipFor(app.morphe.extension.sabp.EppyPlayer.get(this).book(),
                    new int[]{intent.getIntExtra(EXTRA_FIRST, -1), -1});
            if (c != null) nar.play(c, 0);
        }
        if (!nar.active()) stopSelf();
        else post();
        return START_NOT_STICKY;
    }

    private void post() {
        Narration nar = Narration.get(this);
        if (!nar.active()) return;
        boolean playing = nar.clipPlaying();
        Narration.Clip c = nar.current();
        session.setMetadata(new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, "Narrating a skipped passage")
                .putLong(MediaMetadata.METADATA_KEY_DURATION, c != null ? c.fill.clipMs : 0).build());
        session.setPlaybackState(new PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_STOP)
                .setState(playing ? PlaybackState.STATE_PLAYING : PlaybackState.STATE_PAUSED, nar.clipPositionMs(), playing ? 1f : 0f).build());
        getSystemService(NotificationManager.class).notify(ID, notification());
    }

    private Notification notification() {
        Narration nar = Narration.get(this);
        boolean playing = nar.clipPlaying();
        PendingIntent toggle = PendingIntent.getService(this, 0, new Intent(this, NarrationService.class).setAction(ACTION_TOGGLE), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop = PendingIntent.getService(this, 1, new Intent(this, NarrationService.class).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE);
        Intent player = new Intent().setClassName(getPackageName(), "app.morphe.extension.sabp.EppyActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra(EppyRoute.EXTRA_FORCE_EPPY, true);
        PendingIntent open = PendingIntent.getActivity(this, 0, player, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setContentTitle("Narrating a skipped passage")
                .setContentText(nar.progressText())
                .setContentIntent(open)
                .setOngoing(playing)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .addAction(new Notification.Action.Builder(null, playing ? "Pause" : "Play", toggle).build())
                .addAction(new Notification.Action.Builder(null, "Stop", stop).build())
                .setStyle(new Notification.MediaStyle().setMediaSession(session != null ? session.getSessionToken() : null).setShowActionsInCompactView(0, 1))
                .build();
    }

    @Override
    public void onDestroy() {
        running = null;
        if (session != null) session.release();
        session = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
