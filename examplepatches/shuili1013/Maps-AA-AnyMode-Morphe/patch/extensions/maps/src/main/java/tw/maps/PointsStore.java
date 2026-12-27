package tw.maps;

import android.content.ContentProviderClient;
import android.content.Context;
import android.database.ContentObserver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * The enforcement points in use. Pamogug holds them and can replace them, so that new ones need no new patching; Maps
 * keeps a copy of the last good file, and one was patched in for when there is neither.
 *
 * What is on this phone is read first, the copy or the patched in, whichever was made later. Only then is Pamogug asked
 * whether it has another, which takes a moment when it has to be started and may never be answered: nobody waits for
 * that. All of it runs on a thread of its own, and the main thread never waits for any of it.
 *
 * Points never change under way. What arrives during guidance is kept and put in use once that has been over for a
 * while: so the zone being driven stays the one it is, and nothing is announced twice or not at all.
 *
 * The names repeat tw.pamogug.core.PointsContract, a fixed wire format like that of ManagerSettings.
 */
final class PointsStore {
    private static final String TAG = SpeedCameraAlerts.TAG;
    static final String ASSET = "tw_points/official.points";
    static final Uri URI = ManagerSettings.URI.buildUpon().appendPath("points").build();
    /** The layer read here. There may be others one day, the user's own and those of others. */
    static final String LAYER = "official";
    private static final int VERSION = 1;
    private static final long WAIT_MS = 5000, ASK_AGAIN_MS = 60 * 60_000L, DAY = 24 * 60 * 60_000L;
    /** A new route ends guidance and begins it again at once. */
    static long settledMs = 60_000;

    private static volatile Points now;
    private static volatile Handler handler;
    private static CountDownLatch loaded = new CountDownLatch(1);
    private static volatile long asked;
    // Those below are of the thread alone.
    /** As in the file, without what a later national list changes. */
    private static volatile Points base;
    private static Points waiting;
    private static long endedAt;

    private PointsStore() {}

    // ---- for everyone --------------------------------------------------------------------

    /** Begins to read, once. */
    static synchronized void start(Context context) {
        if (handler != null) return;
        Context app = context.getApplicationContext() == null ? context : context.getApplicationContext();
        HandlerThread thread = new HandlerThread("PamogugPoints");
        thread.start();
        handler = new Handler(thread.getLooper());
        handler.post(() -> {
            try {
                load(app);
            } finally {
                loaded.countDown();
            }
        });
        ask(app);
        handler.post(() -> {
            try {
                app.getContentResolver().registerContentObserver(URI, true, new ContentObserver(handler) {
                    @Override public void onChange(boolean self) { fetch(app); }
                });
            } catch (RuntimeException e) {
                Log.i(TAG, "points: Pamogug is not installed");
            }
        });
    }

    /** Null while they are being read, for the main thread, or if there are none at all, which should never be. */
    static Points get(Context context) {
        Points points = now;
        if (points != null) return points;
        start(context);
        if (Looper.myLooper() != Looper.getMainLooper()) {
            try {
                loaded.await(WAIT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } else if (loaded.getCount() > 0) {
            Log.i(TAG, "points: not read yet, the main thread goes on without");
        }
        return now;
    }

    /** Asks Pamogug whether there are other points, and takes them if so. */
    static void ask(Context app) {
        asked = SystemClock.elapsedRealtime();
        handler.post(() -> fetch(app));
    }

    /** A screen of Maps is opened, and one may be for a route. */
    static void opened(Context context) {
        start(context);
        if (SystemClock.elapsedRealtime() - asked > ASK_AGAIN_MS) ask(context.getApplicationContext());
    }

    /** Guidance is over, perhaps only until the next route. */
    static void ended() {
        Handler h = handler;
        if (h == null) return;
        h.post(() -> {
            endedAt = SystemClock.elapsedRealtime();
            if (waiting != null) h.postDelayed(PointsStore::apply, settledMs);
        });
    }

    // ---- what is on this phone -----------------------------------------------------------

    private static File saved(Context app) { return new File(app.getFilesDir(), "tw_points.bin"); }

    /** A national list downloaded by Maps itself, see {@link #list}. */
    static File listFile(Context app) { return new File(app.getFilesDir(), "tw_speed_cameras.csv"); }

    private static void load(Context app) {
        long start = SystemClock.elapsedRealtime();
        byte[] saved = read(() -> new FileInputStream(saved(app))), bundled = read(() -> app.getAssets().open(ASSET));
        boolean own = saved != null && (bundled == null || Points.made(saved).compareTo(Points.made(bundled)) >= 0);
        Points points = own ? parse(saved, "own copy") : parse(bundled, "patched in");
        if (points == null) points = own ? parse(bundled, "patched in") : parse(saved, "own copy");
        if (points == null) {
            Log.e(TAG, "points: none can be read, no alerts");
            return;
        }
        base = points;
        now = withList(app, points);
        Log.i(TAG, "points: " + now + ", read in " + (SystemClock.elapsedRealtime() - start) + " ms");
    }

    private interface Source {
        InputStream open() throws IOException;
    }

    private static byte[] read(Source from) {
        try (InputStream in = from.open()) {
            return Points.bytes(in, Points.MAX_BYTES);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    private static Points parse(byte[] file, String from) {
        if (file == null) return null;
        try {
            return Points.read(file, from);
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "points: " + from + " not usable: " + e.getMessage());
            return null;
        }
    }

    // ---- Pamogug -------------------------------------------------------------------------

    private static void fetch(Context app) {
        // A day may have come since they were read.
        Points today = base == null ? null : base.on(System.currentTimeMillis());
        if (today != base) {
            base = today;
            take(withList(app, today));
        }
        // Unstable: the end of Pamogug must not be that of Maps, as it is for whoever holds a provider that dies.
        try (ContentProviderClient pamogug = app.getContentResolver().acquireUnstableContentProviderClient(URI)) {
            if (pamogug == null) {
                Log.i(TAG, "points: Pamogug does not answer, going on with " + (base == null ? "none" : base.from));
                return;
            }
            String[] offer = offer(pamogug);
            if (offer == null) return;
            byte[] file;
            ParcelFileDescriptor open = pamogug.openFile(URI.buildUpon().appendPath(LAYER).build(), "r");
            if (open == null) throw new IOException("not opened");
            try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(open)) {
                file = Points.bytes(in, Points.MAX_BYTES);
            }
            if (!Points.hash(file).equals(offer[0])) throw new IOException("cut off or damaged, " + file.length + " bytes");
            Points fresh = Points.read(file, "Pamogug");
            write(saved(app), file);
            base = fresh;
            take(withList(app, fresh));
            // So that Pamogug can say that they have arrived.
            offer(pamogug);
        } catch (IOException | RemoteException | RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "points: not taken from Pamogug: " + e);
        }
    }

    /** The hash of the file Pamogug has if it is to be taken, or null. Tells it the hash of the one here. */
    private static String[] offer(ContentProviderClient pamogug) throws RemoteException {
        Points have = base;
        Uri uri = URI.buildUpon().appendQueryParameter("have", have == null ? "" : have.hash).build();
        try (Cursor c = pamogug.query(uri, null, null, null, null)) {
            // An older Pamogug has none.
            if (c == null) return null;
            int layer = c.getColumnIndexOrThrow("layer"), version = c.getColumnIndexOrThrow("version"),
                    hash = c.getColumnIndexOrThrow("hash"), made = c.getColumnIndexOrThrow("made");
            while (c.moveToNext()) {
                if (!LAYER.equals(c.getString(layer)) || c.getInt(version) != VERSION || c.getString(hash) == null) continue;
                if (have == null) return new String[] {c.getString(hash)};
                if (c.getString(hash).equals(have.hash)) return null;
                if (c.getString(made) != null && c.getString(made).compareTo(have.made) >= 0) return new String[] {c.getString(hash)};
                Log.i(TAG, "points: those of Pamogug are older, made " + c.getString(made));
            }
        }
        return null;
    }

    private static void take(Points fresh) {
        waiting = fresh;
        long since = endedAt == 0 ? Long.MAX_VALUE : SystemClock.elapsedRealtime() - endedAt;
        if (now == null || !SpeedCameraAlerts.running() && since >= settledMs) apply();
        else if (SpeedCameraAlerts.running()) Log.i(TAG, "points: new ones are here, for after this drive: " + fresh);
        else handler.postDelayed(PointsStore::apply, settledMs - since);
    }

    private static void apply() {
        // Under way again: its end comes back here.
        if (waiting == null || now != null && SpeedCameraAlerts.running()) return;
        now = waiting;
        waiting = null;
        Log.i(TAG, "points: now " + now);
    }

    // ---- the national list, which Maps downloads itself while nobody else does -------------

    /** When the list in use was downloaded, by Pamogug's data alone; 0 if unknown. */
    static long listAt() {
        Points points = base;
        return points == null ? 0 : points.listAt;
    }

    /** Puts a list just downloaded in use and keeps it, if it looks right; otherwise changes nothing. */
    static boolean list(Context app, byte[] csv) throws IOException {
        Points points = get(app), from = base;
        if (points == null || from == null) return false;
        SpeedCameraData fresh = SpeedCameraData.parse(csv);
        if (!fresh.plausible(points.cameras.cameras.size())) {
            Log.w(TAG, "downloaded list looks wrong, keeping the old: " + csv.length + " bytes, " + fresh.rows + " rows, " + fresh.bad + " bad");
            return false;
        }
        write(listFile(app), csv);
        handler.post(() -> take(withList(app, base)));
        return true;
    }

    private static Points withList(Context app, Points points) {
        File own = listFile(app);
        // That day is over: those points may be as new as this list.
        if (own.lastModified() <= points.listAt + DAY) return points;
        try (InputStream in = new FileInputStream(own)) {
            byte[] csv = Points.bytes(in, Points.MAX_BYTES);
            if (SpeedCameraData.parse(csv).plausible(0)) return NationalList.on(points, csv);
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "points: downloaded list left out: " + e);
        }
        return points;
    }

    /** All or nothing, whenever this is interrupted. */
    static void write(File to, byte[] content) throws IOException {
        File part = new File(to.getPath() + ".part");
        try (FileOutputStream out = new FileOutputStream(part)) {
            out.write(content);
            out.getFD().sync();
        }
        Files.move(part.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /** For tests: as in a new process. */
    static synchronized void forget() {
        Handler h = handler;
        if (h != null) h.getLooper().quit();
        handler = null;
        now = base = waiting = null;
        endedAt = asked = 0;
        loaded = new CountDownLatch(1);
    }
}
