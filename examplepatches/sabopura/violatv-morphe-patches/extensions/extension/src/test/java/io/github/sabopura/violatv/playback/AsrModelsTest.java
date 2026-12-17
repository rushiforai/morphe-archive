package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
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
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class AsrModelsTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private Consumer<Runnable> savedPost;
    private AsrModels.Opener savedOpener;
    private Context ctx;
    private File noBackupDir;
    private File filesDir;

    @Before
    public void setUp() throws IOException {
        savedPost = AsrModels.post;
        savedOpener = AsrModels.opener;
        AsrModels.post = Runnable::run;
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
        AsrModels.cancelDownload();
    }

    private static String sha256(byte[] data) throws Exception {
        return AsrModels.toHex(MessageDigest.getInstance("SHA-256").digest(data));
    }

    @Test
    public void specCatalogFallbackDirAndDeleteWork() throws IOException {
        assertEquals(AsrModels.Q4, AsrModels.spec("q4"));
        assertEquals(AsrModels.Q4, AsrModels.spec("unknown"));
        assertEquals(AsrModels.Q8, AsrModels.spec("q8"));
        assertEquals("319 MiB", AsrModels.formatMiB(AsrModels.Q4.sizeBytes));
        assertFalse(AsrModels.isInstalled(null, AsrModels.Q4));
        assertFalse(AsrModels.isInstalled(ctx, null));
        assertNull(AsrModels.resolveActive(null, "q4"));
        assertNull(AsrModels.resolveActive(ctx, "q4"));
        assertFalse(AsrModels.deleteModel(null, AsrModels.Q4));
        assertFalse(AsrModels.deleteModel(ctx, null));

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
        // Exercise zero-length read and multi-chunk read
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
        when(cancelConn.getContentLengthLong()).thenReturn(100L);
        when(cancelConn.getInputStream()).thenReturn(new InputStream() {
            @Override
            public int read() {
                AsrModels.cancelDownload();
                return 'a';
            }
        });
        AsrModels.opener = url -> cancelConn;
        AsrModels.runDownload(ctx, badHash);
        assertEquals("", AsrModels.lastError());

        // 3. Redirect edge cases: non-HTTPS, missing Location, HTTP 404, too many redirects
        try {
            AsrModels.openFollowingRedirects("http://huggingface.co/insecure");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("HTTPS"));
        }

        HttpURLConnection noLoc = mock(HttpURLConnection.class);
        when(noLoc.getResponseCode()).thenReturn(307);
        when(noLoc.getHeaderField("Location")).thenReturn("");
        AsrModels.opener = url -> noLoc;
        try {
            AsrModels.openFollowingRedirects("https://huggingface.co/a");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Location"));
        }

        HttpURLConnection http404 = mock(HttpURLConnection.class);
        when(http404.getResponseCode()).thenReturn(404);
        AsrModels.opener = url -> http404;
        try {
            AsrModels.openFollowingRedirects("https://huggingface.co/missing");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("404"));
        }

        HttpURLConnection loop = mock(HttpURLConnection.class);
        when(loop.getResponseCode()).thenReturn(308);
        when(loop.getHeaderField("Location")).thenReturn("/again");
        AsrModels.opener = url -> loop;
        try {
            AsrModels.openFollowingRedirects("https://huggingface.co/loop");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("redirects"));
        }

        // 4. Null-message throwable & rename failure (non-empty dir at dest blocks renameTo)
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
        assertTrue(AsrModels.lastError().contains("move model"));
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
