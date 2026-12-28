package xyz.urro.motioncues;

import android.Manifest;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Parcel;
import android.os.RemoteException;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.util.Log;
import java.util.List;

/**
 * Motion Cues waits for Play services to announce a ride. Play services goes through its subscribers in
 * an arbitrary order and gives up at the first one it may no longer notify, such as an uninstalled app,
 * so everyone behind that one hears nothing. This subscribes to the plain activity readings from several
 * places in that order, and keeps the first that gets through.
 */
public final class AutoStart {
    private static final String TAG = "MotionCuesAutoStart";
    private static final String APP = "com.motion.cues.sickness.service.";
    private static final String OVERLAY = APP + "MotionForegroundService", BOOT = APP + "vehicle.BootReceiver";
    /** The app's own settings: the Auto-Start switch, and whether detection opened the overlay. */
    private static final String ENABLED = "auto_start_in_vehicle", AUTOMATIC = "overlay_auto_started";

    private static final String PLAY_SERVICES = "com.google.android.gms.location.internal.IGoogleLocationManagerService";
    private static final int REQUEST_SAMPLES = 70, REMOVE_SAMPLES = 6;
    private static final String RESULT = "com.google.android.location.internal.EXTRA_ACTIVITY_RESULT";
    private static final String CALLBACK = "callback", FIRST = "first_callback", KEPT = "kept_callback", UNANSWERED = "unanswered";
    private static final int CALLBACKS = 8;
    private static final long INTERVAL = 30_000, STALE = 3 * 60_000;
    private static final long RENEWAL = 60 * 60_000, FIRST_RETRY = 60_000, AFTER_UPDATE = 30_000, AFTER_RESTART = 15_000, BROADCAST = 8_000;
    private static final int MAX_RETRIES = 6;
    /** Separate alarms, so that settling one matter never cancels another. */
    private static final int HOURLY = 0, RETRY = 1, UPDATED = 2, RESTARTED = 3;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Runnable expiry = AutoStart::expire, finish = AutoStart::finish;
    private static Context app;
    /** Play services' side of the app's last connection, which outlives the connection itself. */
    private static volatile IBinder service;
    private static BroadcastReceiver.PendingResult pending;
    private static int retries;

    private AutoStart() {}

    /** Whenever the app's process starts, for any reason. */
    public static void start(Context context) {
        app = context;
        main.post(AutoStart::renew);
    }

    /** Play services drops an updated app's subscriptions around the time the app starts again. */
    static void updated() { renewIn(AFTER_UPDATE, UPDATED); }

    /** Android freezes a background app moments after its last broadcast, so hold on to this one. */
    static void renew(BroadcastReceiver.PendingResult broadcast) {
        finish();
        synchronized (AutoStart.class) { pending = broadcast; }
        main.postDelayed(finish, BROADCAST);
        renew();
    }
    private static synchronized void finish() {
        main.removeCallbacks(finish);
        if (pending != null) pending.finish();
        pending = null;
    }

    /**
     * The app itself only subscribes when the switch is flipped or the phone boots. Its boot receiver
     * already does exactly what's needed, including checking the switch.
     */
    private static void renew() {
        try {
            if (!enabled() || !permitted()) { finish(); return; }
            // Doesn't wake the phone. An app uninstalled in the meantime may have ended up in front.
            app.getSystemService(AlarmManager.class).setInexactRepeating(AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + RENEWAL, RENEWAL, alarm(HOURLY));
            ((BroadcastReceiver) Class.forName(BOOT).getDeclaredConstructor().newInstance())
                .onReceive(app, new Intent(Intent.ACTION_BOOT_COMPLETED));
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Couldn't renew the subscription", e);
            finish();
        }
    }

    /**
     * Replaces the app switching Auto-Start off by itself. When someone just flipped the switch, the
     * app still resets it right after this, and the retry finds it off.
     */
    public static void failed(SharedPreferences preferences, String key, Object value) {
        if (retries >= MAX_RETRIES) return;
        long delay = FIRST_RETRY << retries++;
        Log.w(TAG, "Play services refused the subscription, retrying in " + delay / 1000 + " s");
        renewIn(delay, RETRY);
        finish();
    }
    /** An alarm rather than a timer, because timers stand still while the app is frozen. */
    private static void renewIn(long delay, int reason) {
        app.getSystemService(AlarmManager.class).set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + delay, alarm(reason));
    }

    /** The app has just subscribed to rides over this connection, and is told about those as before. */
    public static synchronized void subscribed(IInterface connection) {
        watch(connection.asBinder());
        try {
            int previous = store().getInt(FIRST, 0), first = previous + CALLBACKS & 0xffff;
            store().edit().putInt(FIRST, first).remove(KEPT).apply();
            for (int i = 0; i < CALLBACKS; i++) request(first + i);
            // New callbacks get new places; the old ones would keep theirs.
            for (int i = 0; i < CALLBACKS; i++) remove(previous + i);
            // A new callback is told the latest reading right away. If none was, they were all out of luck.
            int unanswered = store().getInt(UNANSWERED, 0);
            if (!store().contains(KEPT) && unanswered < MAX_RETRIES) {
                store().edit().putInt(UNANSWERED, unanswered + 1).apply();
                renewIn(FIRST_RETRY << unanswered, RETRY);
            }
        } catch (RemoteException | RuntimeException e) {
            Log.w(TAG, "Couldn't ask for activity readings", e);
        }
        finish();
    }

    /** Play services may forget everyone, or reorder them, when it restarts. */
    private static void watch(IBinder current) {
        if (current.equals(service)) return;
        service = current;
        try {
            current.linkToDeath(() -> renewIn(AFTER_RESTART, RESTARTED), 0);
        } catch (RemoteException e) {
            renewIn(AFTER_RESTART, RESTARTED);
        }
    }

    /** The switch was turned off. */
    public static synchronized void unsubscribed(IInterface connection) {
        service = connection.asBinder();
        main.removeCallbacks(expiry);
        for (int reason : new int[] {HOURLY, RETRY, UPDATED, RESTARTED}) app.getSystemService(AlarmManager.class).cancel(alarm(reason));
        int first = store().getInt(FIRST, 0);
        store().edit().clear().putInt(FIRST, first).apply();
        try {
            for (int i = 0; i < CALLBACKS; i++) remove(first + i);
        } catch (RemoteException | RuntimeException e) {
            Log.w(TAG, "Couldn't stop activity readings", e);
        }
    }

    /** One callback is enough, so let go of the others once one has proven itself. */
    private static synchronized void keep(int callback) {
        SharedPreferences saved = store();
        int first = saved.getInt(FIRST, 0);
        if (saved.contains(KEPT) || service == null || callback < first || callback >= first + CALLBACKS) return;
        saved.edit().putInt(KEPT, callback).remove(UNANSWERED).apply();
        app.getSystemService(AlarmManager.class).cancel(alarm(RETRY));
        try {
            for (int i = first; i < first + CALLBACKS; i++) if (i != callback) remove(i);
            Log.i(TAG, "Receiving activity readings on callback " + (callback - first + 1) + " of " + CALLBACKS);
        } catch (RemoteException | RuntimeException e) {
            Log.w(TAG, "Couldn't let go of spare callbacks", e);
        }
    }

    private static void request(int callback) throws RemoteException {
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(PLAY_SERVICES);
            data.writeInt(1);
            int start = open(data);
            data.writeInt(1 | 8 << 16); data.writeLong(INTERVAL);
            data.writeInt(2 | 4 << 16); data.writeInt(1);
            data.writeInt(6 | 4 << 16); data.writeInt(0);
            data.writeInt(8 | 8 << 16); data.writeLong(0);
            close(data, start);
            data.writeInt(1);
            callback(callback, PendingIntent.FLAG_UPDATE_CURRENT).writeToParcel(data, 0);
            data.writeStrongBinder(new Status());
            send(service, REQUEST_SAMPLES, data);
        } finally {
            data.recycle();
        }
    }

    private static void remove(int callback) throws RemoteException {
        PendingIntent existing = callback(callback, PendingIntent.FLAG_NO_CREATE);
        if (existing == null) return;
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(PLAY_SERVICES);
            data.writeInt(1);
            existing.writeToParcel(data, 0);
            send(service, REMOVE_SAMPLES, data);
        } finally {
            data.recycle();
        }
        existing.cancel();
    }

    private static void send(IBinder target, int code, Parcel data) throws RemoteException {
        Parcel reply = Parcel.obtain();
        try {
            target.transact(code, data, reply, 0);
            reply.readException();
        } finally {
            reply.recycle();
        }
    }
    private static int open(Parcel out) { out.writeInt(0xffff4f45); out.writeInt(0); return out.dataPosition(); }
    private static void close(Parcel out, int start) {
        int end = out.dataPosition();
        out.setDataPosition(start - 4); out.writeInt(end - start); out.setDataPosition(end);
    }

    /** Play services reports here whether it accepted the request. */
    private static final class Status extends Binder {
        @Override protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
            if (code != 1) return super.onTransact(code, data, reply, flags);
            data.enforceInterface("com.google.android.gms.common.api.internal.IStatusCallback");
            int status = data.readInt() == 0 ? 0 : status(data);
            if (reply != null) reply.writeNoException();
            if (status > 0) failed(null, null, null);
            else retries = 0;
            return true;
        }
        /** Zero and below mean success; the code is the object's first field. */
        private static int status(Parcel in) {
            int size = in.readInt() >>> 16;
            if (size == 0xffff) in.readInt();
            return (in.readInt() & 0xffff) == 1 ? in.readInt() : 0;
        }
    }

    /** Has to be mutable, because Play services adds the reading to it. */
    private static PendingIntent callback(int number, int flags) {
        return PendingIntent.getBroadcast(app, number, new Intent(app, SampleReceiver.class).putExtra(CALLBACK, number),
            flags | PendingIntent.FLAG_MUTABLE);
    }
    private static PendingIntent alarm(int number) {
        return PendingIntent.getBroadcast(app, number, new Intent(SampleReceiver.RENEW, null, app, SampleReceiver.class),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void received(Intent intent) {
        Sample sample = Sample.decode(payload(intent));
        if (sample == null || !enabled()) return;
        keep(intent.getIntExtra(CALLBACK, -1));
        // A new subscription can start with an old reading, and spare callbacks repeat the latest one.
        long age = SystemClock.elapsedRealtime() - sample.elapsedMillis;
        if (age > STALE || age < 0 || store().getLong("latest", 0) == sample.elapsedMillis) return;
        store().edit().putLong("latest", sample.elapsedMillis).apply();
        Ride ride = load();
        Ride.Change change = ride.accept(sample, System.currentTimeMillis());
        if (change != Ride.Change.NONE) Log.i(TAG, "Ride " + change + ": vehicle " + sample.vehicle + "%, moving " + sample.moving + "%");
        act(ride, change, sample.vehicle >= Ride.LIKELY);
    }

    private static byte[] payload(Intent intent) {
        byte[] single = intent.getByteArrayExtra(RESULT);
        if (single != null) return single;
        Object batch = intent.getSerializableExtra(RESULT + "_LIST");
        if (!(batch instanceof List) || ((List<?>) batch).isEmpty()) return null;
        Object latest = ((List<?>) batch).get(((List<?>) batch).size() - 1);
        return latest instanceof byte[] ? (byte[]) latest : null;
    }

    private static void expire() {
        Ride ride = load();
        act(ride, ride.expire(System.currentTimeMillis()), false);
    }

    private static void act(Ride ride, Ride.Change change, boolean inVehicle) {
        main.removeCallbacks(expiry);
        SharedPreferences settings = settings();
        boolean automatic = settings.getBoolean(AUTOMATIC, false), running = running();
        // The app marks an overlay that detection opened, and leaves the mark when someone closes it.
        boolean open = ride.shouldOpen(change, inVehicle, running, automatic);
        save(ride);
        if (change == Ride.Change.ENDED) {
            // An overlay someone opened by hand is theirs to close.
            if (automatic && running) command("STOP");
            settings.edit().putBoolean(AUTOMATIC, false).apply();
            return;
        }
        if (!ride.riding) return;
        main.postDelayed(expiry, Math.max(1_000, ride.lastVehicle + Ride.END_AFTER - System.currentTimeMillis()));
        if (open && Settings.canDrawOverlays(app)) {
            settings.edit().putBoolean(AUTOMATIC, true).apply();
            if (!command("START")) settings.edit().putBoolean(AUTOMATIC, false).apply();
        }
    }

    private static boolean command(String action) {
        Intent intent = new Intent(action).setClassName(app, OVERLAY);
        try {
            if (action.equals("START")) app.startForegroundService(intent); else app.startService(intent);
            return true;
        } catch (RuntimeException e) {
            // Android only allows this in the background for apps with unrestricted battery use.
            Log.w(TAG, "Android refused to " + action + " the overlay", e);
            return false;
        }
    }

    /** Deprecated for looking at other apps; an app may still ask about its own services. */
    @SuppressWarnings("deprecation")
    private static boolean running() {
        for (ActivityManager.RunningServiceInfo service : app.getSystemService(ActivityManager.class).getRunningServices(50))
            if (service.service.equals(new ComponentName(app, OVERLAY)) && service.started) return true;
        return false;
    }

    private static boolean enabled() { return settings().getBoolean(ENABLED, false); }
    private static boolean permitted() {
        return app.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED;
    }
    @SuppressWarnings("deprecation")
    private static SharedPreferences settings() { return PreferenceManager.getDefaultSharedPreferences(app); }
    private static SharedPreferences store() { return app.getSharedPreferences("xyz.urro.motioncues", 0); }

    /** Android may stop the process between two readings. */
    private static Ride load() {
        SharedPreferences saved = store();
        Ride ride = new Ride();
        ride.riding = saved.getBoolean("riding", false);
        ride.lastVehicle = saved.getLong("last_vehicle", 0);
        ride.likelySince = saved.getLong("likely_since", 0);
        ride.steps = saved.getInt("steps", 0);
        ride.byHand = saved.getBoolean("by_hand", false);
        return ride;
    }
    private static void save(Ride ride) {
        store().edit().putBoolean("riding", ride.riding).putLong("last_vehicle", ride.lastVehicle)
            .putLong("likely_since", ride.likelySince).putInt("steps", ride.steps).putBoolean("by_hand", ride.byHand).apply();
    }
}
