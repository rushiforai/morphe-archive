package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

public class AsrModelsTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private Consumer<Runnable> savedPost;
    private AsrModels.Opener savedOpener;
    private LongSupplier savedClock;
    private Predicate<Context> savedOnline;
    private Context ctx;
    private File noBackupDir;
    private File filesDir;

    @Before
    public void setUp() throws IOException {
        savedPost = AsrModels.post;
        savedOpener = AsrModels.opener;
        savedClock = AsrModels.clock;
        savedOnline = AsrModels.online;
        AsrModels.post = Runnable::run;
        AsrModels.vadDownload = null;
        AsrModels.vadFailures = 0;
        AsrModels.vadRetryAt = 0L;
        noBackupDir = temp.newFolder("no_backup");
        filesDir = temp.newFolder("files");
        ctx = mock(Context.class);
        when(ctx.getNoBackupFilesDir()).thenReturn(noBackupDir);
        when(ctx.getFilesDir()).thenReturn(filesDir);
        when(ctx.getApplicationContext()).thenReturn(ctx);
    }

    @After
    public void tearDown() {
        AsrModels.post = savedPost;
        AsrModels.opener = savedOpener;
        AsrModels.clock = savedClock;
        AsrModels.online = savedOnline;
        if (AsrModels.isDownloading()) AsrModels.cancelDownload();
        AsrModels.vadDownload = null;
        AsrModels.vadFailures = 0;
        AsrModels.vadRetryAt = 0L;
    }

    private static String sha256(byte[] data) throws Exception {
        return AsrModels.toHex(MessageDigest.getInstance("SHA-256").digest(data));
    }

    private static AsrModels.Spec tiny(byte[] payload, long size) throws Exception {
        return new AsrModels.Spec("tiny", "tiny.gguf", "Tiny",
                "https://huggingface.co/tiny.gguf", size, sha256(payload));
    }

    private static HttpURLConnection response(long declared, InputStream body) throws IOException {
        HttpURLConnection conn = mock(HttpURLConnection.class);
        when(conn.getResponseCode()).thenReturn(200);
        when(conn.getContentLengthLong()).thenReturn(declared);
        when(conn.getInputStream()).thenReturn(body);
        return conn;
    }

    private static HttpURLConnection redirect(String location) throws IOException {
        HttpURLConnection conn = mock(HttpURLConnection.class);
        when(conn.getResponseCode()).thenReturn(302);
        when(conn.getHeaderField("Location")).thenReturn(location);
        return conn;
    }

    private void runForeground(AsrModels.Spec spec) throws InterruptedException {
        CountDownLatch done = new CountDownLatch(1);
        Runnable listener = () -> {
            if (!AsrModels.isDownloading()) done.countDown();
        };
        AsrModels.addListener(listener);
        try {
            AsrModels.startDownload(ctx, spec);
            assertTrue(done.await(5, TimeUnit.SECONDS));
        } finally {
            AsrModels.removeListener(listener);
        }
    }

    @Test
    public void onlyContactsTheListedModelHostsWithoutCredentialsOrPort() throws Exception {
        for (String target : new String[]{"https://other.example/model", "https://huggingface.co.evil.test/x",
                "//user@huggingface.co/file", "https://huggingface.co:443/path",
                "https://us.aws.cdn.hf.co:8443/file", "https://@us.aws.cdn.hf.co/file",
                "https://hugg\u0131ngface.co/file", "https://huggingface.co:/file"}) {
            HttpURLConnection first = redirect(target);
            HttpURLConnection unexpected = response(0, null);
            AtomicInteger calls = new AtomicInteger();
            AsrModels.opener = url -> calls.incrementAndGet() == 1 ? first : unexpected;
            assertThrows(target, IOException.class, () -> AsrModels.openFollowingRedirects(AsrModels.VAD.url, new AsrModels.Download()));
            assertEquals(target, 1, calls.get());
            verify(first).disconnect();
        }
        HttpURLConnection first = redirect("/resolve/gguf");
        HttpURLConnection next = redirect("https://us.aws.cdn.hf.co/model?key=opaque");
        HttpURLConnection ok = response(0, null);
        AsrModels.opener = url -> url.getHost().equals("us.aws.cdn.hf.co") ? ok
                : url.getPath().equals("/resolve/gguf") ? next : first;
        assertEquals(ok, AsrModels.openFollowingRedirects(AsrModels.Q8.url, new AsrModels.Download()));
        verify(first).disconnect();
        verify(next).disconnect();
    }

    @Test
    public void responseFailureClosesTheConnectionAndKeepsPrivateUrlsOutOfErrors() throws Exception {
        HttpURLConnection failed = mock(HttpURLConnection.class);
        when(failed.getResponseCode()).thenThrow(new IOException("request failed for private-url"));
        AsrModels.opener = url -> failed;
        runForeground(AsrModels.Q4);
        assertFalse(AsrModels.lastError().isEmpty());
        assertFalse(AsrModels.lastError().contains("private-url"));
        verify(failed).disconnect();
    }

    @Test
    public void aPartialResponseIsNeverTreatedAsACompleteDownload() throws Exception {
        HttpURLConnection partial = mock(HttpURLConnection.class);
        when(partial.getResponseCode()).thenReturn(206);
        AsrModels.opener = url -> partial;
        runForeground(AsrModels.VAD);
        assertEquals("HTTP 206", AsrModels.lastError());
        verify(partial, never()).getInputStream();
        verify(partial).disconnect();
    }

    @Test
    public void cancellingAnInFlightRedirectPreventsTheNextRequest() throws Exception {
        HttpURLConnection conn = redirect("https://us.aws.cdn.hf.co/file");
        AtomicInteger requests = new AtomicInteger();
        AsrModels.opener = url -> {
            requests.incrementAndGet();
            return conn;
        };
        when(conn.getResponseCode()).thenAnswer(call -> {
            AsrModels.cancelDownload();
            return 302;
        });
        runForeground(AsrModels.Q8);
        assertEquals(1, requests.get());
        assertEquals("", AsrModels.lastError());
        verify(conn, org.mockito.Mockito.timeout(2000)).disconnect();
    }

    @Test
    public void cancelInterruptsAStalledReadWithoutWaitingForTheSocketOnTheUiThread() throws Exception {
        CountDownLatch reading = new CountDownLatch(1), stopped = new CountDownLatch(1);
        CountDownLatch unblock = new CountDownLatch(1), done = new CountDownLatch(1);
        Thread ui = Thread.currentThread();
        AtomicInteger notifications = new AtomicInteger();
        Runnable listener = () -> {
            notifications.incrementAndGet();
            if (!AsrModels.isDownloading()) done.countDown();
        };
        HttpURLConnection conn = response(1, new InputStream() {
            @Override public int read() throws IOException {
                reading.countDown();
                try {
                    unblock.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                throw new IOException("read stopped");
            }
        });
        org.mockito.Mockito.doAnswer(call -> {
            assertFalse(Thread.currentThread() == ui);
            stopped.countDown();
            throw new IllegalStateException("socket already closed");
        }).when(conn).disconnect();
        AsrModels.opener = url -> conn;
        AsrModels.addListener(listener);
        try {
            AsrModels.startDownload(ctx, tiny(new byte[]{7}, 1));
            assertTrue(reading.await(5, TimeUnit.SECONDS));
            int before = notifications.get();
            AsrModels.cancelDownload();
            assertTrue("disconnect while read is blocked", stopped.await(2, TimeUnit.SECONDS));
            assertTrue("the screen is informed immediately", notifications.get() > before);
            assertTrue(AsrModels.cancelling());
            AsrModels.cancelDownload();
            assertEquals("cancel is reported once", before + 1, notifications.get());
        } finally {
            unblock.countDown();
            assertTrue(done.await(5, TimeUnit.SECONDS));
            AsrModels.removeListener(listener);
        }
        verify(conn).disconnect();
        assertEquals("", AsrModels.lastError());
        assertFalse(new File(AsrModels.modelsDir(ctx), "tiny.gguf.part").exists());
    }

    @Test
    public void aSlowTrickleCannotKeepTheWorkerForever() throws Exception {
        byte[] bytes = {1, 2, 3};
        AsrModels.Spec spec = tiny(bytes, bytes.length);
        long[] now = {1_000L};
        AsrModels.clock = () -> now[0];
        AsrModels.opener = url -> response(-1, new ByteArrayInputStream(bytes) {
            @Override
            public int read(byte[] buf, int off, int len) {
                now[0] += TimeUnit.HOURS.toMillis(3);
                return super.read(buf, off, len);
            }
        });
        runForeground(spec);
        assertFalse(AsrModels.isInstalled(ctx, spec));
        assertFalse(AsrModels.lastError().isEmpty());
        assertFalse(new File(AsrModels.modelsDir(ctx), spec.fileName + ".part").exists());
    }

    @Test
    public void refusesToStartWhenTheModelCannotFit() throws Exception {
        AsrModels.Spec impossible = tiny(new byte[]{1}, Long.MAX_VALUE);
        AtomicInteger calls = new AtomicInteger();
        AsrModels.opener = url -> {
            calls.incrementAndGet();
            throw new IOException();
        };
        runForeground(impossible);
        assertFalse(AsrModels.lastError().isEmpty());
        assertEquals(0, calls.get());
    }

    @Test
    public void rejectsUnexpectedContentLengthBeforeOpeningTheBody() throws Exception {
        byte[] bytes = {1, 2};
        AsrModels.Spec spec = tiny(bytes, bytes.length);
        for (long declared : new long[]{0, 1, 3}) {
            HttpURLConnection conn = response(declared, new ByteArrayInputStream(bytes));
            AsrModels.opener = url -> conn;
            runForeground(spec);
            verify(conn, never()).getInputStream();
            verify(conn).disconnect();
            assertFalse(AsrModels.modelFile(ctx, spec).exists());
        }
    }

    @Test
    public void stopsOversizedResponsesBeforeWritingExcessBytes() throws Exception {
        byte[] bytes = new byte[256 * 1024];
        AsrModels.Spec spec = tiny(bytes, 4);
        ByteArrayInputStream body = new ByteArrayInputStream(bytes);
        AsrModels.opener = url -> response(-1, body);
        runForeground(spec);
        assertTrue(body.available() > 0);
        assertTrue(AsrModels.downloadedBytes() <= spec.sizeBytes);
        assertFalse(AsrModels.modelFile(ctx, spec).exists());
        assertFalse(new File(AsrModels.modelsDir(ctx), spec.fileName + ".part").exists());
    }

    @Test
    public void rejectsTruncationEvenWhenTheHashMatchesReceivedBytes() throws Exception {
        byte[] bytes = {1, 2};
        AsrModels.Spec spec = tiny(bytes, 3);
        AsrModels.opener = url -> response(-1, new ByteArrayInputStream(bytes));
        runForeground(spec);
        assertFalse(AsrModels.modelFile(ctx, spec).exists());
        assertFalse(AsrModels.lastError().isEmpty());
    }

    @Test
    public void failedMoveLeavesTheInstalledModelIntact() throws Exception {
        byte[] bytes = {1, 2, 3};
        AsrModels.Spec spec = tiny(bytes, bytes.length);
        File dest = AsrModels.modelFile(ctx, spec);
        Files.write(dest.toPath(), bytes);
        File part = new File(dest.getParentFile(), spec.fileName + ".part");
        AsrModels.opener = url -> response(-1, new ByteArrayInputStream(bytes));
        Runnable interrupt = () -> {
            if (AsrModels.isVerifying()) part.delete();
        };
        AsrModels.addListener(interrupt);
        try {
            runForeground(spec);
        } finally {
            AsrModels.removeListener(interrupt);
        }
        assertFalse(AsrModels.lastError().isEmpty());
        assertArrayEquals(bytes, Files.readAllBytes(dest.toPath()));
    }

    @Test
    public void cancellationBeforeWorkerStartupPreventsNetworkAndAllowsRetry() throws Exception {
        byte[] bytes = {1, 2};
        AsrModels.Spec spec = tiny(bytes, bytes.length);
        AtomicInteger calls = new AtomicInteger();
        AsrModels.opener = url -> {
            calls.incrementAndGet();
            return response(bytes.length, new ByteArrayInputStream(bytes));
        };
        Runnable cancel = () -> {
            if (AsrModels.isDownloading()) AsrModels.cancelDownload();
        };
        AsrModels.addListener(cancel);
        try {
            runForeground(spec);
        } finally {
            AsrModels.removeListener(cancel);
        }
        assertEquals(0, calls.get());
        assertFalse(AsrModels.isInstalled(ctx, spec));
        assertEquals("", AsrModels.lastError());
        runForeground(spec);
        assertEquals(1, calls.get());
        assertTrue(AsrModels.isInstalled(ctx, spec));
    }

    @Test
    public void cancellationDuringVerificationPreventsInstallation() throws Exception {
        byte[] bytes = {1, 2};
        AsrModels.Spec spec = tiny(bytes, bytes.length);
        AsrModels.opener = url -> response(-1, new ByteArrayInputStream(bytes));
        Runnable cancel = () -> {
            if (AsrModels.isVerifying()) AsrModels.cancelDownload();
        };
        AsrModels.addListener(cancel);
        try {
            runForeground(spec);
        } finally {
            AsrModels.removeListener(cancel);
        }
        assertFalse(AsrModels.isInstalled(ctx, spec));
        assertEquals("", AsrModels.lastError());
        assertFalse(new File(AsrModels.modelsDir(ctx), spec.fileName + ".part").exists());
    }

    private void markInstalled(AsrModels.Spec spec) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(AsrModels.modelFile(ctx, spec), "rw")) {
            raf.setLength(spec.sizeBytes);
        }
    }

    @Test
    public void oneRemainingSpeechModelStillNeedsTheSharedVad() throws Exception {
        markInstalled(AsrModels.Q4);
        markInstalled(AsrModels.Q8);
        markInstalled(AsrModels.VAD);
        assertTrue(AsrModels.deleteModel(ctx, AsrModels.Q4));
        assertTrue(AsrModels.isInstalled(ctx, AsrModels.VAD));
        assertTrue(AsrModels.deleteModel(ctx, AsrModels.Q8));
        assertFalse(AsrModels.isInstalled(ctx, AsrModels.VAD));
    }

    @Test
    public void deletingDuringTheRequestStopsThatDownloadWithoutRecreatingItsFiles() throws Exception {
        byte[] bytes = {3, 4};
        AsrModels.Spec spec = tiny(bytes, bytes.length);
        HttpURLConnection ok = response(bytes.length, new ByteArrayInputStream(bytes));
        AsrModels.opener = url -> {
            AsrModels.deleteModel(ctx, spec);
            return ok;
        };
        runForeground(spec);
        assertFalse(AsrModels.isInstalled(ctx, spec));
        assertFalse(new File(AsrModels.modelsDir(ctx), spec.fileName + ".part").exists());
        assertEquals("", AsrModels.lastError());
        verify(ok, never()).getInputStream();
        verify(ok).disconnect();
    }

    @Test
    public void deletingLastSpeechModelStopsADirectVadRequestToo() throws Exception {
        markInstalled(AsrModels.Q4);
        HttpURLConnection ok = response(AsrModels.VAD.sizeBytes, new ByteArrayInputStream(new byte[0]));
        AsrModels.opener = url -> {
            AsrModels.deleteModel(ctx, AsrModels.Q4);
            return ok;
        };
        runForeground(AsrModels.VAD);
        verify(ok, never()).getInputStream();
        verify(ok).disconnect();
        assertEquals("", AsrModels.lastError());
    }

    @Test
    public void deletingLastModelCancelsPendingVadAndItsRetry() throws Exception {
        markInstalled(AsrModels.Q4);
        AsrModels.clock = () -> 500;
        AsrModels.online = c -> true;
        CountDownLatch opened = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger requests = new AtomicInteger();
        AsrModels.opener = url -> {
            requests.incrementAndGet();
            opened.countDown();
            try {
                release.await(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                throw new IOException(e);
            }
            throw new IOException("offline");
        };
        AsrModels.ensureVadAsync(ctx);
        try {
            assertTrue(opened.await(5, TimeUnit.SECONDS));
            AsrModels.ensureVadAsync(ctx);
            AsrModels.startDownload(ctx, AsrModels.VAD);
            assertFalse(AsrModels.isDownloading());
            assertTrue(AsrModels.deleteModel(ctx, AsrModels.Q4));
        } finally {
            release.countDown();
        }
        awaitVad();
        assertEquals(0, AsrModels.vadFailures);
        assertEquals(0L, AsrModels.vadRetryAt);
        assertFalse(AsrModels.modelFile(ctx, AsrModels.VAD).exists());
        AsrModels.ensureVadAsync(ctx);
        awaitVad();
        assertEquals(1, requests.get());
    }

    private static byte[] fromHex(String hex) {
        byte[] out = new byte[hex.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    @Test
    public void specCatalogVadSpecFallbackDirAndDeleteWork() throws IOException {
        assertEquals(AsrModels.Q4, AsrModels.spec("q4"));
        assertEquals(AsrModels.Q4, AsrModels.spec("unknown"));
        assertEquals(AsrModels.Q8, AsrModels.spec("q8"));
        assertEquals(AsrModels.VAD, AsrModels.spec("vad"));
        assertEquals("silero-vad-v6.2-F32.gguf", AsrModels.VAD.fileName);
        assertEquals(1_241_056L, AsrModels.VAD.sizeBytes);
        assertEquals("0d871a800c420fdd5d1b17a3aea4296d1c39608f0ff4a9295eb76457eb1c88e6", AsrModels.VAD.sha256);
        assertEquals("319 MiB", AsrModels.formatMiB(AsrModels.Q4.sizeBytes));
        assertFalse(AsrModels.isInstalled(null, AsrModels.Q4));
        assertFalse(AsrModels.isInstalled(ctx, null));
        assertNull(AsrModels.resolveActive(null, "q4"));
        assertNull(AsrModels.resolveActive(ctx, "q4"));
        assertFalse(AsrModels.deleteModel(null, AsrModels.Q4));
        assertFalse(AsrModels.deleteModel(ctx, null));

        // Non-empty directory at model and .part paths makes delete() return false cleanly
        AsrModels.Spec unremovable = new AsrModels.Spec("u", "unrem.gguf", "U", "https://huggingface.co/u", 4, "00");
        File dirTarget = AsrModels.modelFile(ctx, unremovable);
        File dirPart = new File(dirTarget.getParentFile(), unremovable.fileName + ".part");
        assertTrue(new File(dirTarget, "child").mkdirs());
        assertTrue(new File(dirPart, "child").mkdirs());
        assertFalse(AsrModels.deleteModel(ctx, unremovable));
        new File(dirTarget, "child").delete();
        dirTarget.delete();
        new File(dirPart, "child").delete();
        dirPart.delete();

        // progressPercent returns 0 when totalBytes <= 0
        java.lang.reflect.Field tbField;
        try {
            tbField = AsrModels.class.getDeclaredField("totalBytes");
            tbField.setAccessible(true);
            tbField.setLong(null, 0L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        assertEquals(0, AsrModels.progressPercent());

        // Fallback to getFilesDir() when getNoBackupFilesDir() returns null
        Context fallbackCtx = mock(Context.class);
        when(fallbackCtx.getNoBackupFilesDir()).thenReturn(null);
        when(fallbackCtx.getFilesDir()).thenReturn(filesDir);
        File dir = AsrModels.modelsDir(fallbackCtx);
        assertTrue(dir.isDirectory());
        assertEquals(filesDir, dir.getParentFile());

        // Listener registration, throwing listener resilience, and removal
        AtomicInteger calls = new AtomicInteger();
        Runnable good = calls::incrementAndGet;
        Runnable bad = () -> {
            throw new RuntimeException("boom");
        };
        AsrModels.addListener(null);
        AsrModels.addListener(good);
        AsrModels.addListener(bad);
        assertTrue(AsrModels.deleteModel(ctx, AsrModels.Q4));
        assertTrue(calls.get() >= 1);
        AsrModels.removeListener(null);
        AsrModels.removeListener(good);
        AsrModels.removeListener(bad);
    }

    @Test
    public void openConnectionConfiguresTimeoutsWithoutConnecting() throws IOException {
        HttpURLConnection conn = AsrModels.openConnection(new URL("https://huggingface.co/test"));
        assertNotNull(conn);
        assertFalse(conn.getInstanceFollowRedirects());
        assertTrue(conn.getConnectTimeout() > 0);
        assertTrue(conn.getReadTimeout() > 0);
        conn.disconnect();
    }

    @Test
    public void downloadFollowsRedirectsVerifiesShaAndInstalls() throws Exception {
        byte[] payload = "tiny-gguf-payload-for-test".getBytes(StandardCharsets.UTF_8);
        AsrModels.Spec tiny = new AsrModels.Spec(
                "tiny", "tiny.gguf", "Tiny",
                "https://huggingface.co/tiny.gguf", payload.length, sha256(payload));

        HttpURLConnection redir = mock(HttpURLConnection.class);
        when(redir.getResponseCode()).thenReturn(HttpURLConnection.HTTP_MOVED_TEMP);
        when(redir.getHeaderField("Location")).thenReturn("https://huggingface.co/cdn/tiny.gguf");

        HttpURLConnection ok = mock(HttpURLConnection.class);
        when(ok.getResponseCode()).thenReturn(200);
        when(ok.getContentLengthLong()).thenReturn((long) payload.length);
        // Exercise zero-length read and multi-chunk read + >250ms progress notify
        when(ok.getInputStream()).thenReturn(new InputStream() {
            int pos = 0;
            boolean returnedZero = false;

            @Override
            public int read() {
                return pos < payload.length ? (payload[pos++] & 0xFF) : -1;
            }

            @Override
            public int read(byte[] b, int off, int len) {
                if (!returnedZero) {
                    returnedZero = true;
                    return 0;
                }
                if (pos >= payload.length) return -1;
                int take = Math.min(len, payload.length - pos);
                System.arraycopy(payload, pos, b, off, take);
                pos += take;
                return take;
            }
        });

        AtomicInteger seq = new AtomicInteger();
        AsrModels.opener = url -> seq.getAndIncrement() == 0 ? redir : ok;

        // Pre-create an existing target so overwrite branch also runs
        File existing = AsrModels.modelFile(ctx, tiny);
        try (FileOutputStream fos = new FileOutputStream(existing)) {
            fos.write(1);
        }

        CountDownLatch done = new CountDownLatch(1);
        Runnable listener = () -> {
            if (!AsrModels.isDownloading() && AsrModels.isInstalled(ctx, tiny)) done.countDown();
        };
        AsrModels.addListener(listener);
        try {
            AsrModels.startDownload(null, tiny);
            AsrModels.startDownload(ctx, null);
            AsrModels.startDownload(ctx, tiny);
            // Re-entrant startDownload while downloading is a no-op
            AsrModels.startDownload(ctx, tiny);
            assertTrue(done.await(5, TimeUnit.SECONDS));
        } finally {
            AsrModels.removeListener(listener);
        }
        assertTrue(AsrModels.isInstalled(ctx, tiny));
        assertEquals(100, AsrModels.progressPercent());
        assertEquals(payload.length, AsrModels.downloadedBytes());
        assertEquals(payload.length, AsrModels.totalBytes());
        assertFalse(AsrModels.isVerifying());
        assertEquals("", AsrModels.lastError());

        // Delete installed model and leftover .part file
        File part = new File(existing.getParentFile(), tiny.fileName + ".part");
        try (FileOutputStream fos = new FileOutputStream(part)) {
            fos.write(2);
        }
        assertTrue(AsrModels.deleteModel(ctx, tiny));
        assertFalse(existing.exists());
        assertFalse(part.exists());
    }

    @Test
    public void downloadingQ4AutoInstallsCompanionVadAndEnsureVadAsyncBackfills() throws Exception {
        MessageDigest q4Digest = mock(MessageDigest.class);
        when(q4Digest.digest()).thenReturn(fromHex(AsrModels.Q4.sha256));
        MessageDigest vadDigest = mock(MessageDigest.class);
        when(vadDigest.digest()).thenReturn(fromHex(AsrModels.VAD.sha256));

        AtomicInteger urlsFetched = new AtomicInteger();
        AsrModels.opener = url -> {
            urlsFetched.incrementAndGet();
            long size = url.toString().equals(AsrModels.Q4.url) ? AsrModels.Q4.sizeBytes : AsrModels.VAD.sizeBytes;
            return response(size, new InputStream() {
                long remaining = size;

                @Override
                public int read() {
                    return remaining-- > 0 ? 0 : -1;
                }

                @Override
                public int read(byte[] b, int off, int len) {
                    if (remaining == 0) return -1;
                    int n = (int) Math.min(remaining, len);
                    remaining -= n;
                    return n;
                }
            });
        };

        AtomicInteger digestTurn = new AtomicInteger();
        try (MockedStatic<MessageDigest> mdStatic = mockStatic(MessageDigest.class)) {
            mdStatic.when(() -> MessageDigest.getInstance("SHA-256"))
                    .thenAnswer(inv -> digestTurn.getAndIncrement() == 0 ? q4Digest : vadDigest);
            AsrModels.runDownload(ctx, AsrModels.Q4);
        }
        assertEquals(2, urlsFetched.get());
        File q4File = AsrModels.modelFile(ctx, AsrModels.Q4);
        File vadFile = AsrModels.modelFile(ctx, AsrModels.VAD);
        assertTrue(q4File.isFile());
        assertTrue(vadFile.isFile());

        assertTrue(AsrModels.isInstalled(ctx, AsrModels.Q4));
        assertTrue(AsrModels.isInstalled(ctx, AsrModels.VAD));
        AsrModels.ensureVadAsync(null);
        AsrModels.ensureVadAsync(ctx);
        assertEquals(2, urlsFetched.get());

        // Deleting last ASR model (Q4, with Q8 absent) also removes companion VAD + leftover .part
        File vadPart = new File(vadFile.getParentFile(), AsrModels.VAD.fileName + ".part");
        try (FileOutputStream fos = new FileOutputStream(vadPart)) {
            fos.write(1);
        }
        assertTrue(AsrModels.deleteModel(ctx, AsrModels.Q4));
        assertFalse(q4File.exists());
        assertFalse(vadFile.exists());
        assertFalse(vadPart.exists());

        markInstalled(AsrModels.Q4);
        AsrModels.vadDownload = new AsrModels.Download();
        AsrModels.ensureVadAsync(ctx);
        assertEquals(2, urlsFetched.get());
        AsrModels.vadDownload = null;

        // An offline attempt and a bad VAD hash both leave the foreground error alone.
        AsrModels.opener = url -> {
            throw new IOException("temporary offline");
        };
        AsrModels.ensureVadAsync(ctx);
        awaitVad();
        assertEquals("", AsrModels.lastError());
        assertEquals(1, AsrModels.vadFailures);

        CountDownLatch vadAttempted = new CountDownLatch(1);
        AsrModels.clock = () -> 30_000;
        byte[] stubBytes = new byte[(int) AsrModels.VAD.sizeBytes];
        AsrModels.opener = url -> {
            HttpURLConnection conn = mock(HttpURLConnection.class);
            when(conn.getResponseCode()).thenReturn(200);
            when(conn.getContentLengthLong()).thenReturn((long) stubBytes.length);
            when(conn.getInputStream()).thenAnswer(inv -> {
                vadAttempted.countDown();
                return new ByteArrayInputStream(stubBytes);
            });
            return conn;
        };
        AsrModels.ensureVadAsync(ctx);
        assertTrue(vadAttempted.await(5, TimeUnit.SECONDS));
        awaitVad();
        assertEquals(2, AsrModels.vadFailures);
        assertFalse(vadFile.exists());
    }

    private static void awaitVad() throws Exception {
        for (int i = 0; i < 500 && AsrModels.vadDownload != null; i++) Thread.sleep(10);
        assertNull(AsrModels.vadDownload);
    }

    @Test
    public void backgroundVadReportsStartAndFinishWithoutRetryingFromTheWorker() throws Exception {
        markInstalled(AsrModels.Q4);
        AtomicInteger requests = new AtomicInteger();
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch finished = new CountDownLatch(1);
        Runnable listener = () -> {
            if (AsrModels.downloadingVad()) started.countDown();
            else finished.countDown();
        };
        AsrModels.opener = url -> {
            requests.incrementAndGet();
            throw new IOException("unavailable");
        };
        AsrModels.addListener(listener);
        try {
            AsrModels.ensureVadAsync(ctx);
            awaitVad();
            assertTrue(started.await(1, TimeUnit.SECONDS));
            assertTrue(finished.await(1, TimeUnit.SECONDS));
            for (int i = 0; i < 10; i++) AsrModels.ensureVadAsync(ctx);
            assertEquals(1, requests.get());
            assertEquals(1, AsrModels.vadFailures);
        } finally {
            AsrModels.removeListener(listener);
        }
    }

    @Test
    public void ensureVadAsyncSkipsOfflineAppliesExponentialBackoffAndResetsOnManualDownload() throws Exception {
        // Exercise default clock & online suppliers first
        AsrModels.clock.getAsLong();
        assertTrue(AsrModels.online.test(ctx));

        long[] now = {1_000L};
        boolean[] isOnline = {false};
        markInstalled(AsrModels.Q4);
        AsrModels.clock = () -> now[0];
        AsrModels.online = c -> isOnline[0];

        AtomicInteger attempts = new AtomicInteger();
        AsrModels.opener = url -> {
            attempts.incrementAndGet();
            throw new IOException("HTTP 503");
        };

        // 1. Offline: zero threads or HTTP requests spawned on tick
        AsrModels.ensureVadAsync(ctx);
        awaitVad();
        assertEquals(0, attempts.get());
        assertEquals(0, AsrModels.vadFailures);

        // 2. Online, fails 4 times with 30s -> 120s -> 600s -> 600s exponential backoff
        isOnline[0] = true;
        long[] expectedDelays = {30_000L, 120_000L, 600_000L, 600_000L};
        for (int i = 0; i < expectedDelays.length; i++) {
            int before = attempts.get();
            AsrModels.ensureVadAsync(ctx);
            awaitVad();
            assertEquals(before + 1, attempts.get());
            assertEquals(i + 1, AsrModels.vadFailures);
            assertEquals(now[0] + expectedDelays[i], AsrModels.vadRetryAt);

            // Ticks before retry deadline must NOT spawn another download
            now[0] += expectedDelays[i] - 1L;
            AsrModels.ensureVadAsync(ctx);
            awaitVad();
            assertEquals(before + 1, attempts.get());

            // Advance to exact retry deadline for next iteration
            now[0] += 1L;
        }

        // 3. Manual download success resets VAD backoff state immediately
        byte[] payload = "manual-ok".getBytes(StandardCharsets.UTF_8);
        AsrModels.Spec manual = new AsrModels.Spec(
                "man", "manual.gguf", "Manual",
                "https://huggingface.co/manual.gguf", payload.length, sha256(payload));
        AsrModels.opener = url -> {
            HttpURLConnection ok = mock(HttpURLConnection.class);
            when(ok.getResponseCode()).thenReturn(200);
            when(ok.getContentLengthLong()).thenReturn((long) payload.length);
            when(ok.getInputStream()).thenReturn(new ByteArrayInputStream(payload));
            return ok;
        };
        AsrModels.runDownload(ctx, manual);
        assertTrue(AsrModels.isInstalled(ctx, manual));
        assertEquals(0, AsrModels.vadFailures);
        assertEquals(0L, AsrModels.vadRetryAt);
    }

    @Test
    public void handlesErrorsRedirectsCancelAndResolveFallback() throws Exception {
        byte[] payload = "bad-hash-data".getBytes(StandardCharsets.UTF_8);
        AsrModels.Spec badHash = new AsrModels.Spec(
                "bad", "bad.gguf", "Bad",
                "https://huggingface.co/bad.gguf", payload.length, "0000");

        // 1. SHA-256 mismatch
        HttpURLConnection okBad = mock(HttpURLConnection.class);
        when(okBad.getResponseCode()).thenReturn(200);
        when(okBad.getContentLengthLong()).thenReturn(-1L);
        when(okBad.getInputStream()).thenReturn(new ByteArrayInputStream(payload));
        AsrModels.opener = url -> okBad;
        AsrModels.runDownload(ctx, badHash);
        assertTrue(AsrModels.lastError().contains("SHA-256"));

        // 2. Cancelled mid-stream (must NOT record lastError)
        AsrModels.deleteModel(ctx, badHash);
        HttpURLConnection cancelConn = mock(HttpURLConnection.class);
        when(cancelConn.getResponseCode()).thenReturn(200);
        when(cancelConn.getContentLengthLong()).thenReturn(badHash.sizeBytes);
        when(cancelConn.getInputStream()).thenReturn(new InputStream() {
            @Override
            public int read() {
                AsrModels.cancelDownload();
                return 'a';
            }
        });
        AsrModels.opener = url -> cancelConn;
        runForeground(badHash);
        assertEquals("", AsrModels.lastError());

        // 3. Redirect edge cases: non-HTTPS, missing Location, HTTP 404, too many redirects
        AsrModels.Download cancelled = new AsrModels.Download();
        assertTrue(assertThrows(IOException.class, () ->
                AsrModels.openFollowingRedirects("http://huggingface.co/insecure", cancelled)).getMessage().contains("HTTPS"));

        HttpURLConnection noLoc = mock(HttpURLConnection.class);
        when(noLoc.getResponseCode()).thenReturn(307);
        when(noLoc.getHeaderField("Location")).thenReturn("");
        AsrModels.opener = url -> noLoc;
        assertTrue(assertThrows(IOException.class,
                () -> AsrModels.openFollowingRedirects("https://huggingface.co/a", cancelled)).getMessage().contains("Location"));

        HttpURLConnection http404 = mock(HttpURLConnection.class);
        when(http404.getResponseCode()).thenReturn(404);
        AsrModels.opener = url -> http404;
        assertTrue(assertThrows(IOException.class,
                () -> AsrModels.openFollowingRedirects("https://huggingface.co/missing", cancelled)).getMessage().contains("404"));

        HttpURLConnection loop = mock(HttpURLConnection.class);
        when(loop.getResponseCode()).thenReturn(308);
        when(loop.getHeaderField("Location")).thenReturn("/again");
        AsrModels.opener = url -> loop;
        IOException loopError = assertThrows(IOException.class,
                () -> AsrModels.openFollowingRedirects("https://huggingface.co/loop", cancelled));
        assertEquals(Notice.text("Too many redirects", "転送回数が上限を超えました"), loopError.getMessage());

        // 4. Null-message throwable and a non-empty directory blocking the atomic move
        AsrModels.opener = url -> {
            throw new RuntimeException();
        };
        AsrModels.runDownload(ctx, badHash);
        assertEquals("RuntimeException", AsrModels.lastError());

        byte[] goodBytes = "rename-fail-bytes".getBytes(StandardCharsets.UTF_8);
        AsrModels.Spec blockedSpec = new AsrModels.Spec(
                "blk", "blocked.gguf", "Blocked",
                "https://huggingface.co/blocked.gguf", goodBytes.length, sha256(goodBytes));
        File destAsDir = AsrModels.modelFile(ctx, blockedSpec);
        assertTrue(destAsDir.mkdirs());
        File inner = new File(destAsDir, "keep");
        try (FileOutputStream fos = new FileOutputStream(inner)) {
            fos.write(1);
        }
        HttpURLConnection okBlocked = mock(HttpURLConnection.class);
        when(okBlocked.getResponseCode()).thenReturn(200);
        when(okBlocked.getContentLengthLong()).thenReturn((long) goodBytes.length);
        when(okBlocked.getInputStream()).thenReturn(new ByteArrayInputStream(goodBytes));
        AsrModels.opener = url -> okBlocked;
        AsrModels.runDownload(ctx, blockedSpec);
        assertEquals(Notice.text("Could not move model into place", "モデルを保存できませんでした"), AsrModels.lastError());
        assertTrue(inner.isFile());
        inner.delete();
        destAsDir.delete();

        // 5. resolveActive falls back to Q8 when Q4 not installed, and vice versa
        try (MockedStatic<AsrModels> mock = mockStatic(AsrModels.class, CALLS_REAL_METHODS)) {
            mock.when(() -> AsrModels.isInstalled(ctx, AsrModels.Q4)).thenReturn(false);
            mock.when(() -> AsrModels.isInstalled(ctx, AsrModels.Q8)).thenReturn(true);
            assertEquals(AsrModels.modelFile(ctx, AsrModels.Q8), AsrModels.resolveActive(ctx, "q4"));
            assertEquals(AsrModels.modelFile(ctx, AsrModels.Q8), AsrModels.resolveActive(ctx, "q8"));
            mock.when(() -> AsrModels.isInstalled(ctx, AsrModels.Q4)).thenReturn(true);
            mock.when(() -> AsrModels.isInstalled(ctx, AsrModels.Q8)).thenReturn(false);
            assertEquals(AsrModels.modelFile(ctx, AsrModels.Q4), AsrModels.resolveActive(ctx, "q8"));
        }
    }
}
