package app.yair.extension.mysudo;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.IBinder;
import android.os.SystemClock;

/**
 * The "Waiting for your account" notification. Without it, Android can close the app while the original MySudo is on
 * the screen, and the account never arrives.
 */
public final class WaitingService extends Service {
    static final int GETTING_CODE = 0;
    static final int WAITING = 1;
    static final int SHARED_CODE_EXPIRED = 2;
    static final int RECEIVING = 3;
    static final int FAILED = 4;

    private static final String ACTION_CANCEL = "app.yair.extension.mysudo.CANCEL";
    private static final String CHANNEL_WAITING = "move_account";
    private static final String CHANNEL_ARRIVED = "move_account_done";
    private static final int WAITING_ID = 415001;
    private static final int ARRIVED_ID = 415002;

    private static boolean running;
    private static int state;
    private static long sharedCodeEnds;

    static void start(Context context, int newState, long newSharedCodeEnds) {
        state = newState;
        sharedCodeEnds = newSharedCodeEnds;
        manager(context).cancel(ARRIVED_ID);
        try {
            context.startForegroundService(new Intent(context, WaitingService.class));
        } catch (IllegalStateException notAllowed) {
            // Android refuses this when the app just left the screen. The code still works, without the notification.
        }
    }

    static void update(Context context, int newState, long newSharedCodeEnds) {
        state = newState;
        sharedCodeEnds = newSharedCodeEnds;
        if (running) manager(context).notify(WAITING_ID, waiting(context));
    }

    static boolean isGettingCode() {
        return state == GETTING_CODE;
    }

    static void stop(Context context) {
        // The app can close the screen before Android has started the service. Android then expects a notification
        // before the service stops, so a start that is still on its way stops itself in onStartCommand.
        state = -1;
        if (running) context.stopService(new Intent(context, WaitingService.class));
    }

    static void accountArrived(Context context) {
        manager(context).createNotificationChannel(new NotificationChannel(
                CHANNEL_ARRIVED, "Account moved", NotificationManager.IMPORTANCE_DEFAULT));
        manager(context).notify(ARRIVED_ID, new Notification.Builder(context, CHANNEL_ARRIVED)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("Your account is here")
                .setContentText("Tap to open " + App.name(context))
                .setContentIntent(PendingIntent.getActivity(
                        context, 2, App.launchIntent(context), PendingIntent.FLAG_IMMUTABLE))
                .setAutoCancel(true)
                .setTimeoutAfter(30 * 60_000)
                .build());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        running = true;
        startForeground(WAITING_ID, waiting(this));
        boolean cancelled = intent != null && ACTION_CANCEL.equals(intent.getAction());
        if (cancelled) QrScreen.cancel();
        if (cancelled || state < 0) stopSelf();
        return START_NOT_STICKY;
    }

    /** Android 15 and newer end this kind of service after a few hours. */
    public void onTimeout(int startId, int type) {
        stopSelf();
    }

    @Override
    public void onDestroy() {
        running = false;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private static Notification waiting(Context context) {
        manager(context).createNotificationChannel(new NotificationChannel(
                CHANNEL_WAITING, "Moving your account", NotificationManager.IMPORTANCE_LOW));

        String title = "Waiting for your account";
        String text;
        switch (state) {
            case WAITING:
                text = "Scan the code with the original MySudo";
                break;
            case SHARED_CODE_EXPIRED:
                text = "The code you sent no longer works. Open " + App.name(context) + " and share a new one.";
                break;
            case RECEIVING:
                title = "Receiving your account";
                text = "Keep both apps open until it's done";
                break;
            case FAILED:
                title = "Moving your account didn't work";
                text = "Open " + App.name(context) + " to try again";
                break;
            default:
                text = "Getting a code…";
        }

        Notification.Builder builder = new Notification.Builder(context, CHANNEL_WAITING)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(PendingIntent.getActivity(
                        context, 1, ReturnActivity.intent(context), PendingIntent.FLAG_IMMUTABLE))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false);
        if (state == WAITING && sharedCodeEnds != 0) {
            // Counts down the time left on the code that was sent.
            builder.setShowWhen(true)
                    .setWhen(System.currentTimeMillis() + sharedCodeEnds - SystemClock.elapsedRealtime())
                    .setUsesChronometer(true)
                    .setChronometerCountDown(true);
        }
        if (state != RECEIVING) {
            Intent cancel = new Intent(context, WaitingService.class).setAction(ACTION_CANCEL);
            builder.addAction(new Notification.Action.Builder((Icon) null, "Cancel",
                    PendingIntent.getService(context, 0, cancel, PendingIntent.FLAG_IMMUTABLE)).build());
        }
        return builder.build();
    }

    private static NotificationManager manager(Context context) {
        return context.getSystemService(NotificationManager.class);
    }
}
