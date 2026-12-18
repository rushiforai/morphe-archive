package app.streamiocast.extension;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;

import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;

/**
 * Keeps casting going with Stremio closed. Android freezes an app's processes soon after it leaves
 * the screen unless a foreground service runs; then the audio converter (which streams to the TV
 * through the phone) and the subtitle feed would stop. This service runs, with a "Casting to …"
 * notification, from the start of a cast to its end, in the app's main process, and holds the
 * converter ({@link Ffmpeg#startServer}).
 *
 * <p>It stops by itself when no Cast session has been connected for a while.
 */
public class CastService extends Service {
    private static final String CHANNEL = "streamiocast_casting";
    private static final int NOTIFICATION_ID = 11471;
    private static final String EXTRA_DEVICE = "app.streamiocast.DEVICE";
    private static final String ACTION_STOP = "app.streamiocast.STOP_CASTING";
    private static final long TICK_MS = 10_000;
    /**
     * How long it runs without a connected Cast session: before the first one (the device picker
     * still open), and after one ended (a receiver change connects again in that time).
     */
    private static final long IDLE_BEFORE_MS = 3 * 60_000, IDLE_AFTER_MS = 20_000;

    private final Handler main = new Handler(Looper.getMainLooper());
    /** The converter streams to the TV with the phone locked: the CPU and Wi-Fi stay awake for it. */
    private PowerManager.WakeLock wakeLock;
    private WifiManager.WifiLock wifiLock;
    private String device;
    private long idleSinceMs = -1;
    private boolean hadSession;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            SubtitleFeed.tick();
            long idleLimit = hadSession ? IDLE_AFTER_MS : IDLE_BEFORE_MS;
            if (connected()) {
                idleSinceMs = -1;
                hadSession = true;
            } else if (idleSinceMs < 0) {
                idleSinceMs = SystemClock.uptimeMillis();
            } else if (SystemClock.uptimeMillis() - idleSinceMs > idleLimit) {
                Log.i(CastHook.TAG, "No Cast session for " + idleLimit / 1000 + " s, stopping the cast service");
                stopSelf();
                return;
            }
            main.postDelayed(this, TICK_MS);
        }
    };

    /**
     * Starts the service, or updates its notification. Call it while the cast screen is open:
     * Android lets an app start a foreground service only from the foreground.
     *
     * @param device The TV's name for the notification, or null while none is connected.
     */
    static void start(Context context, String device) {
        Intent intent = new Intent(context, CastService.class);
        if (device != null) intent.putExtra(EXTRA_DEVICE, device);
        try {
            context.startForegroundService(intent);
        } catch (RuntimeException e) {
            // Not allowed from the background: casting goes on as long as Android lets the app run.
            Log.w(CastHook.TAG, "Could not start the cast service", e);
        }
    }

    static void stop(Context context) {
        context.stopService(new Intent(context, CastService.class));
    }

    @Override
    public void onCreate() {
        super.onCreate();
        goForeground();
        Ffmpeg.startServer(this);
        holdLocks();
        main.postDelayed(tick, TICK_MS);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            CastContext context = CastContext.getSharedInstance();
            if (context != null) context.getSessionManager().endCurrentSession(true);
            stopSelf();
            return START_NOT_STICKY;
        }
        String named = intent != null ? intent.getStringExtra(EXTRA_DEVICE) : null;
        if (named != null) device = named;
        // startForegroundService needs startForeground for every start, not only the first.
        goForeground();
        Ffmpeg.startServer(this);
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        main.removeCallbacks(tick);
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        if (wifiLock != null && wifiLock.isHeld()) wifiLock.release();
        Ffmpeg.stopServer();
        SubtitleFeed.stop();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @SuppressWarnings("deprecation")
    private void holdLocks() {
        try {
            PowerManager power = getSystemService(PowerManager.class);
            if (power != null) {
                wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "streamiocast:casting");
                wakeLock.setReferenceCounted(false);
                wakeLock.acquire();
            }
            WifiManager wifi = getApplicationContext().getSystemService(WifiManager.class);
            if (wifi != null) {
                // As ExoPlayer's wake mode for network streams.
                wifiLock = wifi.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "streamiocast:casting");
                wifiLock.setReferenceCounted(false);
                wifiLock.acquire();
            }
        } catch (RuntimeException e) {
            Log.w(CastHook.TAG, "Could not keep the phone awake for casting", e);
        }
    }

    private static boolean connected() {
        CastContext context = CastContext.getSharedInstance();
        if (context == null) return false;
        CastSession session = context.getSessionManager().getCurrentCastSession();
        // Suspended or resuming: the phone lost the connection for a moment, and the TV plays on.
        return session != null && (session.isConnected() || session.isConnecting()
                || session.isSuspended() || session.isResuming());
    }

    private void goForeground() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null && manager.getNotificationChannel(CHANNEL) == null) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Casting", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Shown while Stremio casts to a TV");
            manager.createNotificationChannel(channel);
        }
        int icon = CastUi.drawable(this, "streamiocast_cast");
        Notification.Builder builder = new Notification.Builder(this, CHANNEL)
                .setSmallIcon(icon != 0 ? icon : android.R.drawable.ic_media_play)
                .setContentTitle(device != null ? "Casting to " + device : "Casting")
                .setContentText("Keeps the stream and subtitles going with Stremio closed")
                .setOngoing(true)
                .setShowWhen(false)
                .setCategory(Notification.CATEGORY_TRANSPORT);
        Intent open = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (open != null) {
            builder.setContentIntent(PendingIntent.getActivity(this, 0, open,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        }
        Intent stop = new Intent(this, CastService.class).setAction(ACTION_STOP);
        builder.addAction(new Notification.Action.Builder(null, "Stop casting",
                PendingIntent.getService(this, 1, stop, PendingIntent.FLAG_IMMUTABLE)).build());
        startForeground(NOTIFICATION_ID, builder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
    }
}
