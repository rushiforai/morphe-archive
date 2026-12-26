package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;
import android.net.Uri;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** The dictionary put in place, tried and taken back, and the jobs that bring it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class DataFilesTest {
    private Context app;
    private File data;
    private int exits;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        data = DataAssets.mozcFile(app);
        DataJobs.exit = () -> exits++;
    }

    @After public void tearDown() {
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
        for (File f : DataAssets.dataDir(app).listFiles()) f.delete();
    }

    /** As mozc.data: its mark, what is in it, its checksum and its size. */
    static byte[] dictionary(int fill, int size) throws Exception {
        byte[] b = new byte[size];
        Arrays.fill(b, (byte) fill);
        byte[] mark = {(byte) 0xEF, 'M', 'O', 'Z', 'C', '\r', '\n'};
        System.arraycopy(mark, 0, b, 0, 7);
        MessageDigest sha = MessageDigest.getInstance("SHA-1");
        sha.update(b, 0, size - 28);
        System.arraycopy(sha.digest(), 0, b, size - 28, 20);
        ByteBuffer.wrap(b, size - 8, 8).putLong(size);
        return b;
    }

    private static final int SIZE = 1200000;

    private File beside(String end) {
        return new File(data.getPath() + end);
    }

    private void put(File f, byte[] b) throws Exception {
        Files.write(f.toPath(), b);
    }

    private int fill() throws Exception {
        return Files.readAllBytes(data.toPath())[100];
    }

    private void install(int fill) throws Exception {
        File tmp = beside(".import.tmp");
        put(tmp, dictionary(fill, SIZE));
        DataAssets.install(app, tmp, data);
    }

    private String refused(byte[] b) throws Exception {
        File f = beside(".x");
        put(f, b);
        try {
            DataAssets.checkDictionary(f);
            return null;
        } catch (IOException e) {
            return e.getMessage();
        }
    }

    @Test public void whatIsADictionary() throws Exception {
        assertNull(refused(dictionary(1, SIZE)));
        assertTrue(refused(new byte[SIZE]).contains("ではありません"));
        assertTrue(refused(new byte[10]).contains("ではありません"));
        assertTrue(refused(Arrays.copyOf(dictionary(1, SIZE), SIZE - 1000)).contains("壊れて"));
        byte[] one = dictionary(1, SIZE);
        one[5000]++;
        assertTrue(refused(one).contains("壊れて"));
        File real = new File("../../../native-build/bridge/mozc.data");
        if (real.isFile()) DataAssets.checkDictionary(real);
    }

    @Test public void aDictionaryThatWorks() throws Exception {
        put(data, dictionary(1, SIZE));
        install(2);
        assertEquals(2, fill());
        assertTrue(beside(".prev").isFile());
        DataAssets.settleTrial(data);  // the start it is tried in
        assertEquals(2, fill());
        assertTrue(beside(".trying").delete());  // as the engine does: it converted
        DataAssets.settleTrial(data);
        assertEquals(2, fill());
        assertFalse(beside(".prev").exists());
        assertFalse(DataAssets.rejected(data));
    }

    @Test public void aDictionaryThatEndsTheEngine() throws Exception {
        put(data, dictionary(1, SIZE));
        install(2);
        DataAssets.settleTrial(data);
        put(beside(".trying"), "started".getBytes());  // as the engine does, before it reads it
        assertTrue(DataAssets.rejected(data));
        DataAssets.settleTrial(data);
        assertEquals(1, fill());
        assertFalse(beside(".prev").exists());
        assertFalse(beside(".trying").exists());
        assertTrue(DataAssets.rejected(data));
        DataAssets.settleTrial(data);
        assertEquals(1, fill());
        install(3);
        assertFalse(DataAssets.rejected(data));
    }

    @Test public void twoInstalledBeforeAStart() throws Exception {
        put(data, dictionary(1, SIZE));
        install(2);
        install(3);
        put(beside(".trying"), "started".getBytes());
        DataAssets.settleTrial(data);
        assertEquals(1, fill());  // the one that worked, not the one never tried
    }

    @Test public void theFirstDictionaryDoesNotWork() throws Exception {
        install(2);
        put(beside(".trying"), "started".getBytes());
        DataAssets.settleTrial(data);
        assertFalse(data.exists());
        assertTrue(DataAssets.rejected(data));
    }

    /** The process ended between two steps of putting it in place. */
    @Test public void cutShort() throws Exception {
        put(beside(".prev"), dictionary(1, SIZE));
        DataAssets.settleTrial(data);
        assertEquals(1, fill());
        data.renameTo(beside(".prev"));
        put(beside(".trying"), "new".getBytes());
        DataAssets.settleTrial(data);
        assertEquals(1, fill());
        assertFalse(DataAssets.rejected(data));
    }

    @Test public void importedStaysForThisInstall() throws Exception {
        install(2);
        long installed = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).lastUpdateTime;
        assertEquals(Long.toString(installed), new String(Files.readAllBytes(beside(".stamp").toPath())));
        DataAssets.deleteFile(data);
        assertEquals(0, DataAssets.dataDir(app).listFiles().length);
    }

    // ---- the jobs

    /** A file that waits in the middle. */
    private static final class Slow extends InputStream {
        final CountDownLatch go = new CountDownLatch(1);
        final ByteArrayInputStream in;

        Slow(byte[] b) {
            in = new ByteArrayInputStream(b);
        }

        @Override public int read() {
            return in.read();
        }

        @Override public int read(byte[] b, int off, int len) throws IOException {
            if (in.available() < SIZE / 2) {
                try {
                    go.await();
                } catch (InterruptedException e) {
                    throw new IOException(e);
                }
            }
            return in.read(b, off, len);
        }
    }

    private Uri offer(String name, InputStream in) {
        Uri u = Uri.parse("content://test/" + name);
        Shadows.shadowOf(app.getContentResolver()).registerInputStream(u, in);
        return u;
    }

    private void until(boolean busy, boolean zenz) throws Exception {
        for (int i = 0; i < 400; i++) {
            ShadowLooper.idleMainLooper();
            if (busy ? DataJobs.text(zenz).contains("中... ") : DataJobs.text(zenz).contains("再起動") || !DataJobs.busy(zenz)) return;
            Thread.sleep(10);
        }
        fail("still " + DataJobs.text(zenz));
    }

    @Test public void theScreenIsTurnedMeanwhile() throws Exception {
        put(data, dictionary(1, SIZE));
        Slow file = new Slow(dictionary(2, SIZE));
        Uri uri = offer("dic", file);
        var screen = Robolectric.buildActivity(SettingsActivity.class).setup();
        DataJobs.importFrom(screen.get(), false, uri);
        until(true, false);
        String now = DataJobs.text(false);
        assertTrue(SettingsScreensTest.shows(screen.get().getWindow().getDecorView(), now));
        screen.recreate();
        assertTrue(SettingsScreensTest.shows(screen.get().getWindow().getDecorView(), now));
        DataJobs.importFrom(screen.get(), false, offer("other", new ByteArrayInputStream(dictionary(3, SIZE))));
        file.go.countDown();
        until(false, false);
        assertEquals(2, fill());  // the second one was not begun
        assertEquals(0, exits);
        ShadowLooper.idleMainLooper(DataJobs.RESTART_MS, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals(1, exits);
        assertTrue(screen.get().isFinishing());
    }

    @Test public void theTutorialShowsItToo() throws Exception {
        Slow file = new Slow(dictionary(2, SIZE));
        android.content.Intent in = new android.content.Intent(app, TutorialActivity.class)
            .putExtra(TutorialActivity.SCREEN, TutorialActivity.WELCOME);
        var screen = Robolectric.buildActivity(TutorialActivity.class, in).setup();
        DataJobs.importFrom(app, false, offer("dic", file));
        until(true, false);
        String now = DataJobs.text(false);
        assertTrue(SettingsScreensTest.shows(screen.get().getWindow().getDecorView(), now));
        screen.recreate();
        assertTrue(SettingsScreensTest.shows(screen.get().getWindow().getDecorView(), now));
        file.go.countDown();
        until(false, false);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
        assertEquals(1, exits);
        assertEquals(SettingsActivity.class.getName(),
            Shadows.shadowOf(screen.get()).getNextStartedActivity().getComponent().getClassName());
    }

    @Test public void aBrokenFileLeavesTheOneInUse() throws Exception {
        put(data, dictionary(1, SIZE));
        DataJobs.importFrom(app, false, offer("bad", new ByteArrayInputStream(new byte[SIZE])));
        until(false, false);
        assertEquals(1, fill());
        assertFalse(beside(".trying").exists());
        assertFalse(beside(".import.tmp").exists());
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
        assertEquals(0, exits);
    }

    @Test public void aRestartWaitsForTheOtherFile() throws Exception {
        Slow file = new Slow(dictionary(2, SIZE));
        DataJobs.importFrom(app, false, offer("dic", file));
        until(true, false);
        DataJobs.restart(app, "モデルを削除しました");
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
        assertEquals(0, exits);
        file.go.countDown();
        until(false, false);
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
        assertEquals(1, exits);
        assertEquals(2, fill());
    }
}
