package app.hushmessenger.extension;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

/**
 * The media projection service the screen of a recorded call is captured under (#411). Android 14 and newer hand out
 * the screen only to a service like this that is already in the foreground, so it goes there first, with its own
 * notification on the recording's channel, and only then lets {@link CallVideo} start the picture. It stops with the
 * picture: when the recording ends, when the answer turns out to be too late, or when the picture breaks.
 */
public final class CallVideoService extends Service {
    static final int NOTIFICATION = 411;
    private static final String RESULT = "app.hushmessenger.call_video.RESULT";
    private static final String CONSENT = "app.hushmessenger.call_video.CONSENT";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** The one running. Main thread. */
    private static CallVideoService running;

    /** Starts the service with Android's yes. False when Android refuses it. Main thread. */
    static boolean start(Context context, int result, Intent consent) {
        try {
            Intent intent = new Intent(context, CallVideoService.class).putExtra(RESULT, result).putExtra(CONSENT, consent);
            context.startForegroundService(intent);
            return true;
        } catch (RuntimeException refused) {
            android.util.Log.w("HushMessenger", "call_recording: Android didn't start the screen capture service", refused);
            return false;
        }
    }

    /** Stops the service once the picture is over. Any thread. */
    static void stop() {
        MAIN.post(() -> {
            CallVideoService service = running;
            if (service != null) service.finish();
        });
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        running = this;
        // A service started for the foreground has to get there before anything else, even one about to stop.
        try {
            show();
        } catch (RuntimeException refused) {
            CallVideo.unstarted("Android didn't let the screen be recorded", refused);
            finish();
            return START_NOT_STICKY;
        }
        Intent consent = intent == null ? null : consentOf(intent);
        int result = intent == null ? 0 : intent.getIntExtra(RESULT, 0);
        if (consent == null || !CallVideo.consented(this, result, consent)) finish();
        return START_NOT_STICKY;
    }

    @SuppressWarnings("deprecation")
    private static Intent consentOf(Intent intent) {
        return Build.VERSION.SDK_INT >= 33 ? intent.getParcelableExtra(CONSENT, Intent.class) : intent.getParcelableExtra(CONSENT);
    }

    private void show() {
        SettingsText text = new SettingsText(this);
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null)
            manager.createNotificationChannel(new NotificationChannel(CallRecording.CHANNEL, text.get("call_recording_channel"), NotificationManager.IMPORTANCE_LOW));
        Notification notification = new Notification.Builder(this, CallRecording.CHANNEL)
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setContentTitle(text.get("call_recording_video_on"))
            .setOngoing(true).setShowWhen(false).setLocalOnly(true).build();
        if (Build.VERSION.SDK_INT >= 29) startForeground(NOTIFICATION, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        else startForeground(NOTIFICATION, notification);
    }

    private void finish() {
        if (running == this) running = null;
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override public void onDestroy() {
        if (running == this) running = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
