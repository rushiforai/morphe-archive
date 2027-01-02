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
import java.util.LinkedHashMap;
import java.util.Map;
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
 * There are two layers, each a file of its own: the points the agencies published, and those users reported. What is
 * wrong with one changes nothing about the other, but without the first there are no points at all.
 *
 * The names repeat tw.pamogug.core.PointsContract, a fixed wire format like that of ManagerSettings.
 */
final class PointsStore {
    private static final String TAG = SpeedCameraAlerts.TAG;
    static final Uri URI = ManagerSettings.URI.buildUpon().appendPath("points").build();
    /** What Pamogug is told: the hash of the file held here, for each layer. */
    private static final String HAVE = "have", HAVE_COMMUNITY = "have_community";
    private static final int VERSION = 1;
    private static final long WAIT_MS = 5000, ASK_AGAIN_MS = 60 * 60_000L, DAY = 24 * 60 * 60_000L;
    /** A new route ends guidance and begins it again at once. */
    static long settledMs = 60_000;

    private static volatile Points now;
    private static volatile Handler handler;
    private static CountDownLatch loaded = new CountDownLatch(1);
    private static volatile long asked;
    private static final class Layer {
        final String name, asset, copy;
        /** As in the file, without what a later national list changes. Only the thread changes it. */
        volatile Points base;

        Layer(String name, String copy) { this.name = name; this.asset = "tw_points/" + name + ".points"; this.copy = copy; }
    }

    /** Any other that Pamogug may have is passed over. */
    private static final Layer OFFICIAL = new Layer(Points.OFFICIAL, "tw_points.bin"), COMMUNITY = new Layer(Points.COMMUNITY, "tw_points_community.bin");
    private static final Layer[] LAYERS = {OFFICIAL, COMMUNITY};

    // Those below are of the thread alone.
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
                // First, as it says which points are two places though close together.
                RoadLevels.get(app);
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

    private static File saved(Context app, Layer layer) { return new File(app.getFilesDir(), layer.copy); }

    /** A national list downloaded by Maps itself, see {@link #list}. */
    static File listFile(Context app) { return new File(app.getFilesDir(), "tw_speed_cameras.csv"); }

    private static void load(Context app) {
        long start = SystemClock.elapsedRealtime();
        for (Layer layer : LAYERS) layer.base = read(app, layer);
        now = all(app);
        if (now == null) Log.e(TAG, "points: none can be read, no alerts");
        else Log.i(TAG, "points: " + now + ", read in " + (SystemClock.elapsedRealtime() - start) + " ms");
    }

    private static Points read(Context app, Layer layer) {
        byte[] saved = read(() -> new FileInputStream(saved(app, layer))), bundled = read(() -> app.getAssets().open(layer.asset));
        boolean own = saved != null && (bundled == null || Points.made(saved).compareTo(Points.made(bundled)) >= 0);
        Points points = own ? parse(saved, "own copy", layer) : parse(bundled, "patched in", layer);
        return points != null ? points : own ? parse(bundled, "patched in", layer) : parse(saved, "own copy", layer);
    }

    /** What is to be used of all that was read, or null without the official ones. */
    private static Points all(Context app) {
        Points official = OFFICIAL.base;
        return official == null ? null : withList(app, official).with(COMMUNITY.base);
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

    private static Points parse(byte[] file, String from, Layer layer) {
        if (file == null) return null;
        try {
            return Points.read(file, from, layer.name, System.currentTimeMillis());
        } catch (IOException | RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "points: " + layer.name + ", " + from + ", not usable: " + e.getMessage());
            return null;
        }
    }

    // ---- Pamogug -------------------------------------------------------------------------

    private static void fetch(Context app) {
        // A day may have come since they were read.
        boolean other = false;
        for (Layer layer : LAYERS) {
            Points today = layer.base == null ? null : layer.base.on(System.currentTimeMillis());
            other |= today != layer.base;
            layer.base = today;
        }
        if (other) take(all(app));
        // Unstable: the end of Pamogug must not be that of Maps, as it is for whoever holds a provider that dies.
        try (ContentProviderClient pamogug = app.getContentResolver().acquireUnstableContentProviderClient(URI)) {
            if (pamogug == null) {
                Log.i(TAG, "points: Pamogug does not answer, going on with " + (OFFICIAL.base == null ? "none" : OFFICIAL.base.from));
                return;
            }
            boolean fresh = false;
            for (Map.Entry<Layer, String> offer : offers(pamogug).entrySet()) {
                try {
                    fetch(app, pamogug, offer.getKey(), offer.getValue());
                    fresh = true;
                } catch (IOException | RemoteException | RuntimeException | OutOfMemoryError e) {
                    Log.w(TAG, "points: " + offer.getKey().name + " not taken from Pamogug: " + e);
                }
            }
            if (!fresh) return;
            take(all(app));
            // So that Pamogug can say that they have arrived.
            offers(pamogug);
        } catch (RemoteException | RuntimeException | OutOfMemoryError e) {
            Log.w(TAG, "points: not taken from Pamogug: " + e);
        }
    }

    private static void fetch(Context app, ContentProviderClient pamogug, Layer layer, String hash) throws IOException, RemoteException {
        byte[] file;
        ParcelFileDescriptor open = pamogug.openFile(URI.buildUpon().appendPath(layer.name).build(), "r");
        if (open == null) throw new IOException("not opened");
        try (InputStream in = new ParcelFileDescriptor.AutoCloseInputStream(open)) {
            file = Points.bytes(in, Points.MAX_BYTES);
        }
        if (!Points.hash(file).equals(hash)) throw new IOException("cut off or damaged, " + file.length + " bytes");
        Points fresh = Points.read(file, "Pamogug", layer.name, System.currentTimeMillis());
        write(saved(app, layer), file);
        layer.base = fresh;
    }

    /** The hash of each file Pamogug has that is to be taken. Tells it those of the ones here. */
    private static Map<Layer, String> offers(ContentProviderClient pamogug) throws RemoteException {
        Map<Layer, String> out = new LinkedHashMap<>();
        Uri uri = URI.buildUpon().appendQueryParameter(HAVE, hash(OFFICIAL)).appendQueryParameter(HAVE_COMMUNITY, hash(COMMUNITY)).build();
        try (Cursor c = pamogug.query(uri, null, null, null, null)) {
            // An older Pamogug has none.
            if (c == null) return out;
            int layerAt = c.getColumnIndexOrThrow("layer"), version = c.getColumnIndexOrThrow("version"),
                    hash = c.getColumnIndexOrThrow("hash"), made = c.getColumnIndexOrThrow("made");
            while (c.moveToNext()) {
                for (Layer layer : LAYERS) {
                    if (!layer.name.equals(c.getString(layerAt)) || c.getInt(version) != VERSION || c.getString(hash) == null) continue;
                    Points have = layer.base;
                    if (have != null && c.getString(hash).equals(have.hash)) continue;
                    if (have == null || c.getString(made) != null && c.getString(made).compareTo(have.made) >= 0) out.put(layer, c.getString(hash));
                    else Log.i(TAG, "points: " + layer.name + " of Pamogug older, made " + c.getString(made));
                }
            }
        }
        return out;
    }

    private static String hash(Layer layer) { return layer.base == null ? "" : layer.base.hash; }

    private static void take(Points fresh) {
        if (fresh == null) return;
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
        Points points = OFFICIAL.base;
        return points == null ? 0 : points.listAt;
    }

    /** Puts a list just downloaded in use and keeps it, if it looks right; otherwise changes nothing. */
    static boolean list(Context app, byte[] csv) throws IOException {
        Points points = get(app);
        if (points == null || OFFICIAL.base == null) return false;
        SpeedCameraData fresh = SpeedCameraData.parse(csv);
        if (!fresh.plausible(points.cameras.cameras.size())) {
            Log.w(TAG, "downloaded list looks wrong, keeping the old: " + csv.length + " bytes, " + fresh.rows + " rows, " + fresh.bad + " bad");
            return false;
        }
        write(listFile(app), csv);
        handler.post(() -> take(all(app)));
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
        for (Layer layer : LAYERS) layer.base = null;
        now = waiting = null;
        endedAt = asked = 0;
        loaded = new CountDownLatch(1);
    }
}
