package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.ContextWrapper;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class PointsStoreTest {
    private enum Mode { GUIDED_NAV }
    private enum Travel { DRIVE }

    private final Application app = RuntimeEnvironment.getApplication();
    private final Context service = new ContextWrapper(app);
    private final File saved = new File(app.getFilesDir(), "tw_points.bin"), reported = new File(app.getFilesDir(), "tw_points_community.bin");

    /** Pamogug, as far as the points go. */
    public static class Provider extends ContentProvider {
        static volatile byte[] file;
        static volatile String hash, made;
        static volatile int version;
        static volatile boolean dies;
        static final List<String> have = new CopyOnWriteArrayList<>();

        static byte[] reports;
        static String reportsMade;

        static void has(byte[] f, String m) { file = f; hash = Points.hash(f); made = m; version = 1; }

        @Override public boolean onCreate() { return true; }
        @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
            if (dies) throw new IllegalStateException("gone");
            if (file == null || !u.getPath().equals("/v1/points")) return null;
            have.add(u.getQueryParameter("have"));
            MatrixCursor c = new MatrixCursor(new String[] {"layer", "version", "made", "hash", "bytes", "count", "added"});
            c.addRow(new Object[] {"mine", 1, "2099-01-01T00:00:00Z", "00", 1, 1, 1});
            if (reports != null) c.addRow(new Object[] {"community", 1, reportsMade, Points.hash(reports), reports.length, 1, 1});
            c.addRow(new Object[] {"official", version, made, hash, file.length, 1, 1});
            return c;
        }
        @Override public ParcelFileDescriptor openFile(Uri u, String mode) throws FileNotFoundException {
            boolean official = u.getPath().equals("/v1/points/official");
            if (!official) assertEquals("/v1/points/community", u.getPath());
            try {
                File f = File.createTempFile("points", null);
                Files.write(f.toPath(), official ? file : reports);
                return ParcelFileDescriptor.open(f, ParcelFileDescriptor.MODE_READ_ONLY);
            } catch (java.io.IOException e) {
                throw new FileNotFoundException();
            }
        }
        @Override public String getType(Uri u) { return null; }
        @Override public Uri insert(Uri u, ContentValues v) { return null; }
        @Override public int delete(Uri u, String s, String[] a) { return 0; }
        @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
    }

    /** As from a thread that may wait. */
    static <T> T off(Callable<T> what) throws Exception {
        ExecutorService thread = Executors.newSingleThreadExecutor();
        try {
            return thread.submit(what).get();
        } finally {
            thread.shutdown();
        }
    }

    private interface Check { boolean ok() throws Exception; }

    private static void becomes(Check check) throws Exception {
        for (int i = 0; i < 300 && !check.ok(); i++) Thread.sleep(20);
        assertTrue(check.ok());
    }

    private Points get() throws Exception { return off(() -> PointsStore.get(app)); }

    private byte[] first, later;

    @Before public void setUp() throws Exception {
        PointsStore.forget();
        PointsStore.settledMs = 0;
        first = PointsTest.bundled();
        later = PointsTest.packed(PointsTest.json().put("made", "2030-01-01T00:00:00Z").toString());
        Provider.file = null;
        Provider.reports = null;
        Provider.dies = false;
        Provider.have.clear();
        Files.deleteIfExists(saved.toPath());
        Files.deleteIfExists(reported.toPath());
    }

    @After public void tearDown() {
        SpeedCameraAlerts.sessionStopped();
        SpeedCameraAlerts.serviceDestroyed(service);
        PointsStore.forget();
        PointsStore.settledMs = 60_000;
    }

    private void pamogug() { Robolectric.setupContentProvider(Provider.class, "tw.pamogug.manager.settings"); }

    @Test public void takesThoseOfPamogugKeepsThemAndSaysSo() throws Exception {
        Files.write(saved.toPath(), first);
        pamogug();
        Provider.has(later, "2030-01-01T00:00:00Z");
        assertEquals("nobody waits for Pamogug", "own copy", get().from);
        becomes(() -> get().from.equals("Pamogug"));
        assertTrue(Arrays.equals(later, Files.readAllBytes(saved.toPath())));
        becomes(() -> Provider.have.size() == 2);
        assertEquals(Arrays.asList(Points.hash(first), Points.hash(later)), Provider.have);

        // As after a restart, with Pamogug gone.
        PointsStore.forget();
        Provider.dies = true;
        assertEquals("own copy", get().from);
        assertEquals("2030-01-01T00:00:00Z", get().made);
    }

    @Test public void whatUsersReportedIsALayerOfItsOwn() throws Exception {
        Files.write(saved.toPath(), first);
        Files.write(reported.toPath(), PointsTest.reported());
        int all = get().points.size();
        assertEquals(1, all - Points.read(first, "test").points.size());

        // Newer ones with one more, beside official ones that are damaged.
        org.json.JSONObject o = new org.json.JSONObject(new String(Points.bytes(new java.util.zip.GZIPInputStream(
                new java.io.ByteArrayInputStream(PointsTest.reported())), 100_000), "UTF-8"));
        o.getJSONArray("points").put(new org.json.JSONObject(o.getJSONArray("points").getJSONObject(0).toString()).put("id", "c-00000000"));
        byte[] two = PointsTest.packed(o.put("made", "2030-01-01T00:00:00Z").toString());
        pamogug();
        Provider.has(Arrays.copyOf(later, 5000), "2030-01-01T00:00:00Z");
        Provider.reports = two;
        Provider.reportsMade = "2030-01-01T00:00:00Z";
        PointsStore.ask(app);
        becomes(() -> get().points.size() == all + 1);
        assertTrue(Arrays.equals(two, Files.readAllBytes(reported.toPath())));
        assertTrue(Arrays.equals(first, Files.readAllBytes(saved.toPath())));

        // The other way round: the official ones never wait for the reports.
        PointsStore.forget();
        Files.write(reported.toPath(), new byte[10]);
        Provider.has(later, "2030-01-01T00:00:00Z");
        Provider.reports = new byte[20];
        get();
        becomes(() -> get().made.startsWith("2030"));
        assertEquals(all - 1, get().points.size());
    }

    @Test public void withNothingButPamogug() throws Exception {
        pamogug();
        Provider.has(first, "2026-12-27T00:00:00Z");
        PointsStore.start(app);
        becomes(() -> get() != null && get().from.equals("Pamogug"));
    }

    @Test public void keepsWhatItHasWhateverPamogugSends() throws Exception {
        Files.write(saved.toPath(), first);
        pamogug();
        byte[] cut = Arrays.copyOf(later, later.length / 2), hostile = PointsTest.packed("{\"format\":\"tw-enforcement-points\",\"version\":1,\"points\":[]}");
        Object[][] cases = {
                {cut, Points.hash(later), "2030-01-01T00:00:00Z", 1}, {hostile, Points.hash(hostile), "2030-01-01T00:00:00Z", 1},
                {later, Points.hash(later), "2030-01-01T00:00:00Z", 2}, {later, Points.hash(later), "2020-01-01T00:00:00Z", 1},
                {later, null, "2030-01-01T00:00:00Z", 1}, {new byte[5_000_000], "00", "2030-01-01T00:00:00Z", 1},
        };
        for (Object[] c : cases) {
            PointsStore.forget();
            Provider.have.clear();
            Provider.file = (byte[]) c[0]; Provider.hash = (String) c[1]; Provider.made = (String) c[2]; Provider.version = (int) c[3];
            get();
            becomes(() -> Provider.have.size() == 1);
            Thread.sleep(200);
            assertEquals("own copy", get().from);
            assertTrue(Arrays.equals(first, Files.readAllBytes(saved.toPath())));
        }
    }

    @Test public void aDamagedCopyIsReplaced() throws Exception {
        Files.write(saved.toPath(), Arrays.copyOf(first, 5000));
        pamogug();
        Provider.has(first, "2026-12-27T00:00:00Z");
        PointsStore.start(app);
        becomes(() -> get() != null);
        becomes(() -> Files.size(saved.toPath()) == first.length);
    }

    @Test public void theMainThreadDoesNotWait() throws Exception {
        Files.write(saved.toPath(), first);
        // The first call is of the main thread, as here.
        assertEquals(null, PointsStore.get(app));
        becomes(() -> PointsStore.get(app) != null);
    }

    @Test public void nothingChangesDuringADrive() throws Exception {
        Files.write(saved.toPath(), first);
        pamogug();
        Points before = get();
        SpeedCameraAlerts.serviceCreated(service);
        SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.DRIVE);
        assertTrue(SpeedCameraAlerts.running());
        PointsStore.settledMs = 700;
        Provider.has(later, "2030-01-01T00:00:00Z");
        PointsStore.ask(app);
        becomes(() -> Files.size(saved.toPath()) == later.length);
        assertSame(before, get());
        // Another route: over, and begun again at once.
        SpeedCameraAlerts.sessionStopped();
        SpeedCameraAlerts.sessionStarted(Mode.GUIDED_NAV, Travel.DRIVE);
        ShadowSystemClock.advanceBy(Duration.ofMillis(1200));
        Thread.sleep(300);
        assertSame(before, get());
        SpeedCameraAlerts.sessionStopped();
        assertFalse(SpeedCameraAlerts.running());
        Thread.sleep(300);
        assertSame(before, get());
        ShadowSystemClock.advanceBy(Duration.ofMillis(1200));
        becomes(() -> get().made.startsWith("2030"));
        assertNotEquals(before.hash, get().hash);
    }

    @Test public void aNewerNationalListIsLaidOverTheseToo() throws Exception {
        Files.write(saved.toPath(), first);
        String list = new String(SpeedCameraDataTest.bundled(), java.nio.charset.StandardCharsets.UTF_8), kinmen = SpeedCameraDataTest.KINMEN;
        int before = get().cameras.cameras.size();
        assertTrue(off(() -> SpeedCameraAlerts.accept(app, list.replace(kinmen, "").getBytes(java.nio.charset.StandardCharsets.UTF_8))));
        becomes(() -> get().cameras.cameras.size() == before - 1);
        PointsStore.forget();
        assertEquals("kept", before - 1, get().cameras.cameras.size());
        // Older than the list within the points: of no use any more.
        assertTrue(PointsStore.listFile(app).setLastModified(get().listAt - 1000));
        PointsStore.forget();
        assertEquals(before, get().cameras.cameras.size());
    }
}
