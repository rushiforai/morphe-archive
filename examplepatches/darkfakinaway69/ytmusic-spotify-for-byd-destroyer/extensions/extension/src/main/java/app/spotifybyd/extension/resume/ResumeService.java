package app.spotifybyd.extension.resume;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

/**
 * "Resume playback after restart": BYD's head unit (its Media Auto Play app) starts the service that answers to
 * {@value #RESTORE} in the app that had the sound last, once it is awake again. {@link Resume} then plays on.
 * <p>
 * The idea and the way into BYD's Media Auto Play are from BYD Multi Patcher by AR-D-R (MIT, see NOTICE).
 * <p>
 * Logcat tag: {@code BydResume}.
 */
public final class ResumeService extends Service {
    static final String RESTORE = "byd.intent.action.RESTORE_PLAYBACK";
    private static final String CHANNEL = "byd_resume";
    private static final int NOTIFICATION = 0xB1D5;
    private static final String CONNECT_AS = "com.waze";

    private static volatile boolean running;
    private Resume resume;

    // ---- What the patch calls from Spotify's own code ----

    /**
     * Injection point: the start of Spotify's onGetRoot (package, user id). Spotify gives no player to itself, so this
     * service asks as Waze, an app on its list.
     */
    public static String callerName(String name, int uid) {
        return uid == Process.myUid() ? CONNECT_AS : name;
    }

    /** Injection point: the start of Spotify's player caller check (user id, package). True for Spotify itself. */
    public static boolean trusted(int uid, String name) {
        return uid == Process.myUid();
    }

    /** Injection point (Spotify 8.9): the same, asked after Spotify's caller check said no. */
    public static boolean trustedCaller(String name, int uid) {
        return trusted(uid, name);
    }

    /** The name Spotify sends commands under (SpotifyCommandCaller): as connected, while this service runs. */
    public static String commandName(String name, int uid) {
        return running && uid == Process.myUid() ? CONNECT_AS : name;
    }

    /** {@link #commandName(String, int)} for a package name Android reported (no user id to check). */
    public static String commandName(String name) {
        return running && name != null && name.equals(ownName) ? CONNECT_AS : name;
    }

    private static volatile String ownName;

    // ---- The service (main thread) ----

    @Override
    public void onCreate() {
        super.onCreate();
        ownName = getPackageName();
        foreground();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        foreground();   // asked again for each start
        if (resume != null) return START_NOT_STICKY;
        if (intent == null || !RESTORE.equals(intent.getAction())) {
            stopSelf();
        } else if (!WasPlaying.saved(this)) {
            Log.i(WasPlaying.TAG, "Nothing was playing when the head unit went off");
            stopSelf();
        } else {
            running = true;
            resume = new Resume(this, this::stopSelf);
            resume.start();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (resume != null) resume.stop();
        resume = null;
        running = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /** Android ends an app whose service was started this way and shows no notification within a few seconds. */
    private void foreground() {
        try {
            CharSequence name = getApplicationInfo().loadLabel(getPackageManager());
            Notification.Builder builder;
            if (Build.VERSION.SDK_INT >= 26) {
                ((NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE)).createNotificationChannel(
                        new NotificationChannel(CHANNEL, name, NotificationManager.IMPORTANCE_LOW));
                builder = new Notification.Builder(this, CHANNEL);
            } else {
                builder = new Notification.Builder(this);
            }
            startForeground(NOTIFICATION, builder.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle(name).build());
        } catch (RuntimeException e) {
            Log.w(WasPlaying.TAG, "No notification", e);
        }
    }
}
