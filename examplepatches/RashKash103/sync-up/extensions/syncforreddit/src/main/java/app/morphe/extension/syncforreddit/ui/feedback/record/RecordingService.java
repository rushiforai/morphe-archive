package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import java.io.File;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Keeps a recording going, says so in a notification, and records the screen where asked.
 *
 * <p><b>Declared in the manifest by the patch</b>, as a foreground service of the
 * {@code mediaProjection} type, which is what Android requires of anything recording the screen.
 * It has to stay public with a public no-argument constructor, since the system builds it.
 *
 * <p>Android does two things here that cannot be turned off, and both are wanted: it asks the
 * reader before any screen is recorded, every time, and it shows that recording is going on —
 * the status bar chip on newer versions, and a notification of its own on all of them.
 *
 * @noinspection unused
 */
public class RecordingService extends Service {
    static final String START = "sync_up.record.START";

    static final String SCREEN = "sync_up.record.SCREEN";

    static final String STOP = "sync_up.record.STOP";

    static final String HAPPENED = "sync_up.record.HAPPENED";

    static final String CODE = "code";

    static final String DATA = "data";

    private static final String CHANNEL = "sync_up_recording";

    private static final int NOTIFICATION = 0x5C08;

    /**
     * What a video may come to, which is what GitHub accepts. From Android 8 it is what is kept
     * of the newest pieces; before that the recording stops there.
     */
    static final long MOST_VIDEO_BYTES = 10L * 1024 * 1024;

    /** About a minute at the size above, which is what the reader is told is kept. */
    private static final int BITS_PER_SECOND = 1_200_000;

    /** The longer side of the video, which is plenty to read a screen at. */
    private static final int LONGER_SIDE = 1280;

    private static final int FRAMES_PER_SECOND = 30;

    @Nullable
    private MediaProjection projection;

    @Nullable
    private MediaRecorder recorder;

    @Nullable
    private VirtualDisplay display;

    @Nullable
    private static volatile RecordingService running;

    /**
     * Whether the notification was posted while notifications were not allowed, which Android
     * drops rather than holding. The recording asks for the permission as it starts, after the
     * service has already posted, so an answer of yes would otherwise leave the recording with
     * no Stop button at all.
     */
    private volatile boolean unseen;

    /** What the notification says now, or null for the usual words. */
    @Nullable
    private volatile String saying;

    /** Required: the system builds a service with a public no-argument constructor. */
    public RecordingService() {}

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(@Nullable Intent intent, int flags, int startId) {
        running = this;
        String action = intent == null ? null : intent.getAction();
        try {
            if (STOP.equals(action)) {
                Recording.stop(this);
                return START_NOT_STICKY;
            }
            if (HAPPENED.equals(action)) {
                Logger.printInfo(() -> "record: saving, from the notification");
                Recording.happened(this);
                return START_NOT_STICKY;
            }
            if (SCREEN.equals(action)) {
                foreground(true, null);
                begin(intent.getIntExtra(CODE, 0), intent.getParcelableExtra(DATA));
                return START_NOT_STICKY;
            }
            foreground(false, null);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: the service could not do " + action + ": " + ex);
            if (SCREEN.equals(action)) {
                failed("Android would not let it start (" + ex.getClass().getSimpleName() + ")");
            }
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        endScreen();
        running = null;
        super.onDestroy();
    }

    /** Stops the screen recording, if one is going, and the service with it. */
    static void finish() {
        RecordingService service = running;
        if (service == null) {
            return;
        }
        service.endScreen();
        try {
            service.stopForeground(true);
        } catch (Throwable ignored) {
            // Already gone.
        }
        service.stopSelf();
    }

    // region The notification.

    private void foreground(boolean screen, @Nullable String said) {
        saying = said;
        unseen = !allowed(this);
        Notification shown = notification(this, said);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION, shown, screen
                    ? ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION : 0);
        } else {
            startForeground(NOTIFICATION, shown);
        }
    }

    /** Whether a notification posted now would be shown. */
    private static boolean allowed(Context context) {
        return Build.VERSION.SDK_INT < 33
                || context.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                        == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Posts the notification again where it was dropped and notifications are allowed now.
     * Called whenever a screen of the app comes to the front, which is what happens as the
     * permission prompt is answered.
     */
    static void showIfAllowedNow() {
        RecordingService service = running;
        if (service == null || !service.unseen || !allowed(service)) {
            return;
        }
        Logger.printInfo(() -> "record: notifications are allowed now, so the Done button is "
                + "shown");
        service.say(service.saying);
    }

    // Sync's own manifest declares POST_NOTIFICATIONS, and the recording asks for it as it
    // starts; lint reads only this library's manifest, which cannot say so.
    @android.annotation.SuppressLint("NotificationPermission")
    private void say(@Nullable String said) {
        saying = said;
        unseen = !allowed(this);
        try {
            NotificationManager notifications = getSystemService(NotificationManager.class);
            if (notifications != null) {
                notifications.notify(NOTIFICATION, notification(this, said));
            }
        } catch (Throwable ex) {
            Logger.printDebug(() -> "record: could not update the notification: " + ex);
        }
    }

    @SuppressWarnings("deprecation")
    private static Notification notification(Context context, @Nullable String said) {
        Notification.Builder built;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notifications =
                    context.getSystemService(NotificationManager.class);
            if (notifications != null && notifications.getNotificationChannel(CHANNEL) == null) {
                NotificationChannel channel = new NotificationChannel(CHANNEL,
                        "Recording a problem", NotificationManager.IMPORTANCE_LOW);
                channel.setDescription("Shown while Sync Up records what happens, so that a "
                        + "problem can be reported");
                notifications.createNotificationChannel(channel);
            }
            built = new Notification.Builder(context, CHANNEL);
        } else {
            built = new Notification.Builder(context).setPriority(Notification.PRIORITY_LOW);
        }

        Intent stopping = new Intent(context, RecordingService.class).setAction(STOP);
        PendingIntent stop = PendingIntent.getService(context, 1, stopping,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        Intent happening = new Intent(context, RecordingService.class).setAction(HAPPENED);
        PendingIntent happened = PendingIntent.getService(context, 3, happening,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        boolean finishing = Recording.finishing();

        Intent opening = context.getPackageManager()
                .getLaunchIntentForPackage(context.getPackageName());
        PendingIntent open = opening == null ? null : PendingIntent.getActivity(context, 2,
                opening, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        int icon = ResourceUtils.getIdentifier(ResourceType.DRAWABLE, "sync_up_recording");
        built.setSmallIcon(icon != 0 ? icon : android.R.drawable.presence_video_online)
                .setContentTitle(Recording.screenCut() != null
                        ? "Recording the log only" : "Recording what happens")
                .setContentText(finishing
                        ? "Recording " + Recording.AFTER_HAPPENED_MS / 1000
                                + " seconds more, then it saves by itself."
                        : said != null ? said
                        : Recording.rolling()
                        ? "Only the last minute or so of video is kept. Tap Done right after the "
                                + "problem happens."
                        : "Tap Done right after the problem happens. Only the last minute or so "
                                + "of video is kept.")
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setWhen(Recording.startedAt())
                // The same one button as the floating one: Done, then Stop now.
                .addAction(finishing
                        ? new Notification.Action.Builder(0, "Stop now", stop).build()
                        : new Notification.Action.Builder(0, "Done", happened).build());
        if (open != null) {
            built.setContentIntent(open);
        }
        return built.build();
    }

    // endregion

    // region The screen.

    private void begin(int code, @Nullable Intent data) {
        if (data == null) {
            Logger.printInfo(() -> "record: nothing came back to record the screen with");
            failed("Android gave nothing to record it with");
            return;
        }
        MediaProjectionManager projections = (MediaProjectionManager)
                getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        if (projections == null) {
            failed("Android gave nothing to record it with");
            return;
        }
        projection = projections.getMediaProjection(code, data);
        if (projection == null) {
            Logger.printInfo(() -> "record: Android gave nothing to record the screen with");
            failed("Android gave nothing to record it with");
            return;
        }
        // Registered before anything is drawn, which Android 14 requires, and called when the
        // reader stops it from the system's own chip or notification.
        projection.registerCallback(new MediaProjection.Callback() {
            @Override
            public void onStop() {
                // Also called when we stop it ourselves, by which time there is nothing left
                // to end, so only a stop that ended something is the reader's to hear about.
                if (endScreen()) {
                    Logger.printInfo(() -> "record: the screen recording was stopped by Android");
                    cutShort("when Android ended the screen recording");
                }
            }
        }, new Handler(Looper.getMainLooper()));

        File folder = Recording.screenFolder();
        if (folder == null) {
            failed("there was nowhere to keep the video");
            return;
        }
        // From Android 8 the video is written a piece at a time and only the newest are kept,
        // so it can run for as long as the problem takes. Before that it is one file, which
        // stops at the size a report can carry.
        boolean inPieces = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;
        int[] next = {0};
        int[] size = size();
        int dpi = getResources().getDisplayMetrics().densityDpi;
        try {
            @SuppressWarnings("deprecation")
            MediaRecorder recording = new MediaRecorder();
            recording.setVideoSource(MediaRecorder.VideoSource.SURFACE);
            recording.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            recording.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
            recording.setVideoSize(size[0], size[1]);
            recording.setVideoFrameRate(FRAMES_PER_SECOND);
            recording.setVideoEncodingBitRate(BITS_PER_SECOND);
            recording.setMaxFileSize(inPieces ? ScreenPieces.PIECE_BYTES : MOST_VIDEO_BYTES);
            recording.setOutputFile(ScreenPieces.piece(folder, 0).getPath());
            recording.setOnInfoListener((which, what, extra) -> {
                if (inPieces && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        && what == MediaRecorder.MEDIA_RECORDER_INFO_NEXT_OUTPUT_FILE_STARTED) {
                    Logger.printDebug(() -> "record: the video went on to piece " + next[0]);
                    ScreenPieces.keepNewest(folder);
                    handOnNext(which, folder, next);
                } else if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED) {
                    Logger.printInfo(() -> "record: the screen recording reached its size");
                    endScreen();
                    cutShort(inPieces ? "when it could not go on to its next part"
                            : "when it reached 10 MB");
                }
            });
            recording.prepare();
            display = projection.createVirtualDisplay("Sync Up", size[0], size[1], dpi,
                    DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, recording.getSurface(),
                    null, null);
            recording.start();
            recorder = recording;
            if (inPieces) {
                handOnNext(recording, folder, next);
            }
            Recording.screenStarted();
            Logger.printInfo(() -> "record: the screen is being recorded at " + size[0] + "x"
                    + size[1]);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not record the screen: " + ex);
            endScreen();
            failed("the phone would not record it (" + ex.getClass().getSimpleName() + ")");
        }
    }

    /**
     * Gives the recorder the piece it goes on to once the one it is writing fills. Handed over
     * as each piece begins rather than when Android warns the limit is near, because that
     * warning never came on an emulator: the recorder reached its size with no file to go on
     * to and stopped, five seconds in.
     */
    private static void handOnNext(MediaRecorder recording, File folder, int[] next) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        File piece = ScreenPieces.piece(folder, ++next[0]);
        try {
            recording.setNextOutputFile(piece);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not hand on the next piece: " + ex);
        }
    }

    /** The screen's own shape, scaled so its longer side is at most {@link #LONGER_SIDE}. */
    @SuppressWarnings("deprecation")
    private int[] size() {
        DisplayMetrics metrics = new DisplayMetrics();
        WindowManager windows = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        windows.getDefaultDisplay().getRealMetrics(metrics);
        int width = metrics.widthPixels;
        int height = metrics.heightPixels;
        float scale = Math.min(1f, LONGER_SIDE / (float) Math.max(width, height));
        // The encoder wants even sides.
        width = Math.round(width * scale) & ~1;
        height = Math.round(height * scale) & ~1;
        return new int[]{width, height};
    }

    /** Tells everything showing the recording that the screen never began to be recorded. */
    private void failed(String why) {
        Recording.screenFailed(why);
    }

    /** Tells everything showing the recording that the video has stopped and the log has not. */
    private void cutShort(String why) {
        Recording.screenCutShort(why);
    }

    /** Puts the notification up again as things stand, keeping what it was saying. */
    static void update() {
        RecordingService service = running;
        if (service != null) {
            service.say(service.saying);
        }
    }

    /** Says in the notification that only the log is being recorded now, and why. */
    static void logOnly(String said) {
        RecordingService service = running;
        if (service != null) {
            service.say(said + " The log goes on until you tap Done.");
        }
    }

    /** @return Whether a video was being recorded, and so has been ended here. */
    private synchronized boolean endScreen() {
        MediaRecorder recording = recorder;
        recorder = null;
        boolean ended = recording != null;
        if (recording != null) {
            try {
                recording.stop();
            } catch (Throwable ex) {
                // A recording stopped within a moment of starting has no frames, and says so by
                // throwing. What was written, if anything, is left as it is.
                Logger.printDebug(() -> "record: the screen recording ended early: " + ex);
            }
            recording.release();
            Recording.screenEnded();
        }
        if (display != null) {
            display.release();
            display = null;
        }
        if (projection != null) {
            MediaProjection ending = projection;
            projection = null;
            try {
                ending.stop();
            } catch (Throwable ignored) {
                // Already stopped, which is how it arrives from Android's own stop.
            }
        }
        return ended;
    }

    // endregion
}
