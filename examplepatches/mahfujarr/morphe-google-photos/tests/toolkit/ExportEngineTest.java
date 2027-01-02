import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import app.morphe.extension.shared.patches.LocalCreationDownloader;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.ItemStatus;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionSnapshot;
import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState;
import app.morphe.extension.shared.patches.toolkit.LibraryCarry;
import app.morphe.extension.shared.patches.toolkit.LocalOriginalStaging;
import app.morphe.extension.shared.patches.toolkit.ManualBackupScheduler;
import app.morphe.extension.shared.patches.toolkit.MediaExportEngine;
import app.morphe.extension.shared.patches.toolkit.SafeOffloadJobService;
import app.morphe.extension.shared.patches.toolkit.NativeToolkitDialog;
import app.morphe.extension.shared.patches.toolkit.StorageScanner;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo;
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem;
import app.morphe.extension.shared.patches.toolkit.ToolkitBatchPlanner;
import app.morphe.extension.shared.requests.MediaExport;
import app.morphe.extension.shared.settings.PhotosPalette;
import app.morphe.extension.shared.settings.PhotosPalette.PaletteRole;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public final class ExportEngineTest {
    private static int checks = 0;
    private static final List<String> failures = new ArrayList<>();

    private static void check(boolean ok, String msg) {
        checks++;
        if (!ok) throw new AssertionError(msg);
    }

    private static void checkAll(boolean ok, String msg) {
        checks++;
        if (!ok) {
            failures.add(msg);
        }
    }

    private interface MockResponder {
        MockHttpConnection respond(URL url, String authHeader, String rangeHeader);
    }

    private static final Map<String, Queue<MockResponder>> ROUTES = new ConcurrentHashMap<>();

    private static void enqueueRoute(String pathSubstring, MockResponder r) {
        ROUTES.computeIfAbsent(pathSubstring, k -> new ConcurrentLinkedQueue<>()).add(r);
    }

    private static void installMockUrlFactory() {
        URL.setURLStreamHandlerFactory(protocol -> {
            if (!"https".equalsIgnoreCase(protocol)) return null;
            return new URLStreamHandler() {
                @Override
                protected URLConnection openConnection(URL url) {
                    return new DispatchHttpConnection(url);
                }
            };
        });
    }

    private static final class DispatchHttpConnection extends HttpURLConnection {
        private final Map<String, String> reqHeaders = new HashMap<>();
        private MockHttpConnection resolved;

        DispatchHttpConnection(URL u) { super(u); }

        @Override public void setRequestProperty(String k, String v) { reqHeaders.put(k, v); }
        @Override public String getRequestProperty(String k) { return reqHeaders.get(k); }

        private MockHttpConnection ensureResolved() throws IOException {
            if (resolved == null) {
                String path = url.toString();
                for (Map.Entry<String, Queue<MockResponder>> e : ROUTES.entrySet()) {
                    if (path.contains(e.getKey())) {
                        MockResponder r = e.getValue().poll();
                        if (r != null) {
                            resolved = r.respond(url, reqHeaders.get("Authorization"), reqHeaders.get("Range"));
                            break;
                        }
                    }
                }
                if (resolved == null) {
                    throw new IOException("No mock responder left for URL: " + path);
                }
            }
            return resolved;
        }

        @Override public int getResponseCode() throws IOException { return ensureResolved().code; }
        @Override public String getHeaderField(String name) {
            return resolved != null ? resolved.headers.get(name) : null;
        }
        @Override public long getContentLengthLong() {
            return resolved != null ? resolved.contentLength : -1L;
        }
        @Override public InputStream getInputStream() throws IOException { return ensureResolved().bodyStream(); }
        @Override public void disconnect() {}
        @Override public boolean usingProxy() { return false; }
        @Override public void connect() throws IOException { ensureResolved(); }
    }

    private static final class MockHttpConnection {
        final int code;
        final long contentLength;
        final Map<String, String> headers = new HashMap<>();
        final byte[] body;
        final int failAfterBytes;
        final IOException streamError;

        MockHttpConnection(int code, byte[] body, long contentLength, String contentRange) {
            this(code, body, contentLength, contentRange, -1, null);
        }

        MockHttpConnection(int code, byte[] body, long contentLength, String contentRange,
                           int failAfterBytes, IOException streamError) {
            this.code = code;
            this.body = body != null ? body : new byte[0];
            this.contentLength = contentLength;
            if (contentRange != null) headers.put("Content-Range", contentRange);
            this.failAfterBytes = failAfterBytes;
            this.streamError = streamError;
        }

        InputStream bodyStream() {
            ByteArrayInputStream bais = new ByteArrayInputStream(body);
            if (failAfterBytes < 0 || streamError == null) return bais;
            return new FilterInputStream(bais) {
                private int totalRead = 0;

                @Override
                public int read(byte[] b, int off, int len) throws IOException {
                    if (totalRead >= failAfterBytes) {
                        throw streamError;
                    }
                    int allowed = Math.min(len, failAfterBytes - totalRead);
                    int n = super.read(b, off, allowed);
                    if (n > 0) totalRead += n;
                    return n;
                }
            };
        }
    }

    private static byte[] buildMinimalJpeg(int totalLen) {
        byte[] out = new byte[Math.max(16, totalLen)];
        out[0] = (byte) 0xFF; out[1] = (byte) 0xD8; // SOI
        out[2] = (byte) 0xFF; out[3] = (byte) 0xE0; out[4] = 0x00; out[5] = 0x04;
        out[8] = (byte) 0xFF; out[9] = (byte) 0xC0; // SOF0
        int payloadLen = out.length - 12;
        out[10] = (byte) ((payloadLen >>> 8) & 0xFF);
        out[11] = (byte) (payloadLen & 0xFF);
        for (int i = 12; i < out.length; i++) out[i] = (byte) (i & 0x7F);
        return out;
    }

    private static MediaItem remoteItem(String dedupKey, String filename, long sizeBytes, long quotaBytes, String mime) {
        return new MediaItem(
                dedupKey, "mk_" + dedupKey, filename, sizeBytes, quotaBytes,
                1700000000000L, "https://lh3.googleusercontent.com/" + dedupKey,
                0L, 1920, 1080, 0L, false, false, false, mime, 0.0, 0.0, ""
        );
    }

    public static void main(String[] args) throws Exception {
        installMockUrlFactory();
        Path tmp = Files.createTempDirectory("morphe-engine-test");
        try {
            File assets = Paths.get("extensions/shared/library/src/main/assets").toFile();
            Environment.mockPicturesDir = tmp.resolve("pictures").toFile();
            Context ctx = new Context(tmp.toFile(), assets);
            AccountInfo acc = new AccountInfo(1, "user@example.com", "/tmp/gphotos2.db", "gaia");
            MediaExportEngine engine = MediaExportEngine.getInstance(ctx);
            ContentResolver cr = ctx.getContentResolver();

            // ------------------------------------------------------------------
            // Scenario 1: HTTP 206 resume from partial .part + Safe Offload dedup check
            // ------------------------------------------------------------------
            StorageScanner.reset();
            LocalCreationDownloader.reset();
            ROUTES.clear();

            byte[] jpeg100k = buildMinimalJpeg(100_000);
            MediaItem jpgResume = remoteItem("dk_resume", "IMG_RESUME.jpg", 100_000L, 100_000L, "image/jpeg");
            MediaItem unsupportedBin = remoteItem("dk_bin", "RAW_BLOB.bin", 64L, 64L, "application/octet-stream");
            MediaItem zeroQuota = remoteItem("dk_free", "FREE_JPG.jpg", 32_768L, 0L, "image/jpeg");
            StorageScanner.verifiedReuploadDedupKeys.add("dk_resume");
            StorageScanner.verifiedReuploadDedupKeys.add("dk_free");

            engine.prepareNewSession(acc, Arrays.asList(jpgResume, unsupportedBin, zeroQuota), true);
            Entry eResume = engine.getLedger().getAllEntriesCopy().get(0);
            File stageResume = engine.getLedger().getStageFile(eResume);
            try (FileOutputStream fos = new FileOutputStream(stageResume)) {
                fos.write(jpeg100k, 0, 40_960);
            }
            eResume.bytesDownloaded = 40_960L;

            enqueueRoute("dk_resume", (url, auth, range) -> {
                check("bytes=40960-".equals(range), "Expected Range: bytes=40960-, got " + range);
                return new MockHttpConnection(
                        206,
                        Arrays.copyOfRange(jpeg100k, 40_960, jpeg100k.length),
                        jpeg100k.length - 40_960,
                        "bytes 40960-99999/100000"
                );
            });
            enqueueRoute("dk_bin", (url, auth, range) -> {
                byte[] bin = new byte[64];
                Arrays.fill(bin, (byte) 0x5A);
                return new MockHttpConnection(200, bin, bin.length, null);
            });
            byte[] freeJpeg = buildMinimalJpeg(32_768);
            enqueueRoute("dk_free", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null)
            );

            SessionSnapshot snap1 = engine.executeBlocking();
            check(snap1.state == SessionState.COMPLETED && snap1.doneCount == 3 && snap1.failedCount == 0,
                    "Scenario 1 failed: state=" + snap1.state + " done=" + snap1.doneCount + " fail=" + snap1.failedCount);
            check(!stageResume.exists(), "Staged .part file should be cleaned after publish");
            // Verify unsupported binary was NOT trashed even with deleteFromCloudAfter=true
            List<String> trashedKeys = new ArrayList<>();
            for (MediaItem ti : StorageScanner.trashedItems) trashedKeys.add(ti.dedupKey);
            check(trashedKeys.contains("dk_resume") && trashedKeys.contains("dk_free") && !trashedKeys.contains("dk_bin"),
                    "Safe Offload trashed wrong keys (must exclude dedupTagged=false dk_bin): " + trashedKeys);

            // Verify resume after COMPLETED/PAUSED does NOT re-queue dedupTagged=false dk_bin to trash!
            StorageScanner.trashedItems.clear();
            engine.getLedger().state = SessionState.PAUSED;
            engine.prepareResumeSession();
            engine.executeBlocking();
            check(StorageScanner.trashedItems.isEmpty(),
                    "Resumed session leaked dedupTagged=false item into Safe Offload trash batch: " + StorageScanner.trashedItems.size());

            // ------------------------------------------------------------------
            // Scenario 2: 401 token refresh -> 200 OK, plus 416 full restart recovery
            // ------------------------------------------------------------------
            StorageScanner.reset();
            LocalCreationDownloader.reset();
            ROUTES.clear();

            MediaItem authItem = remoteItem("dk_auth", "AUTH.jpg", 32_768L, 0L, "image/jpeg");
            MediaItem stale416Item = remoteItem("dk_416", "RESTART.jpg", 32_768L, 0L, "image/jpeg");
            engine.prepareNewSession(acc, Arrays.asList(authItem, stale416Item), false);

            Entry e416 = engine.getLedger().getAllEntriesCopy().get(1);
            File stage416 = engine.getLedger().getStageFile(e416);
            try (FileOutputStream fos = new FileOutputStream(stage416)) {
                fos.write(new byte[10_000]);
            }
            e416.bytesDownloaded = 10_000L;

            enqueueRoute("dk_auth", (url, auth, range) -> {
                check("Bearer token-1".equals(auth), "Expected initial token-1");
                return new MockHttpConnection(401, new byte[0], 0, null);
            });
            enqueueRoute("dk_auth", (url, auth, range) -> {
                check("Bearer token-2".equals(auth), "Expected refreshed token-2 after 401");
                return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
            });
            // Server sends 416 indicating stale range beyond EOF (< 10_000 or */* triggers clean full restart)
            enqueueRoute("dk_416", (url, auth, range) ->
                    new MockHttpConnection(416, new byte[0], 0, "bytes */*")
            );
            enqueueRoute("dk_416", (url, auth, range) -> {
                check(range == null, "Expected Range cleared after 416 full restart, got " + range);
                return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
            });

            SessionSnapshot snap2 = engine.executeBlocking();
            check(snap2.state == SessionState.COMPLETED && snap2.doneCount == 2 && snap2.failedCount == 0,
                    "Scenario 2 (401 refresh + 416 restart) failed");
            check(LocalCreationDownloader.invalidateCalls.get() == 1,
                    "Expected exactly 1 auth token invalidation on 401");

            // ------------------------------------------------------------------
            // Scenario 3: Mid-stream SocketTimeoutException after >= 65536 bytes resumes cleanly
            // ------------------------------------------------------------------
            StorageScanner.reset();
            LocalCreationDownloader.reset();
            ROUTES.clear();

            byte[] jpg80k = buildMinimalJpeg(80_000);
            MediaItem dropItem = remoteItem("dk_drop", "DROP.jpg", 80_000L, 0L, "image/jpeg");
            engine.prepareNewSession(acc, Collections.singletonList(dropItem), false);

            enqueueRoute("dk_drop", (url, auth, range) ->
                    new MockHttpConnection(
                            200, jpg80k, jpg80k.length, null,
                            70_000, new SocketTimeoutException("Simulated mid-transfer stall")
                    )
            );
            enqueueRoute("dk_drop", (url, auth, range) -> {
                check("bytes=70000-".equals(range), "Expected resume at bytes=70000-, got " + range);
                return new MockHttpConnection(
                        206,
                        Arrays.copyOfRange(jpg80k, 70_000, jpg80k.length),
                        10_000L,
                        "bytes 70000-79999/80000"
                );
            });

            SessionSnapshot snap3 = engine.executeBlocking();
            check(snap3.state == SessionState.COMPLETED && snap3.doneCount == 1,
                    "Scenario 3 (mid-stream stall resume) failed");

            // ------------------------------------------------------------------
            // Scenario 4: Low device space pauses without trashing or failing
            // ------------------------------------------------------------------
            StorageScanner.reset();
            ROUTES.clear();
            StatFs.mockAvailableBytes = 50L * 1024L * 1024L; // Below 150 MB safety reserve
            try {
                MediaItem bigItem = remoteItem("dk_lowspace", "BIG.mp4", 500_000_000L, 500_000_000L, "video/mp4");
                engine.prepareNewSession(acc, Collections.singletonList(bigItem), true);
                SessionSnapshot snap4 = engine.executeBlocking();
                check(snap4.state == SessionState.PAUSED && snap4.failedCount == 0 && snap4.doneCount == 0,
                        "Low storage should PAUSE cleanly with 0 failures/done, got " + snap4.state);
                check(StorageScanner.trashedItems.isEmpty(), "Low storage pause must never trash items");
            } finally {
                StatFs.mockAvailableBytes = 64L * 1024L * 1024L * 1024L;
            }

            // ------------------------------------------------------------------
            // Scenario 5: MediaStore IS_PENDING commit failure deletes pending row and skips trash
            // ------------------------------------------------------------------
            StorageScanner.reset();
            ROUTES.clear();
            MediaItem commitFailItem = remoteItem("dk_commitfail", "COMMIT_FAIL.jpg", 32_768L, 32_768L, "image/jpeg");
            StorageScanner.verifiedReuploadDedupKeys.add("dk_commitfail");
            engine.prepareNewSession(acc, Collections.singletonList(commitFailItem), true);
            for (int i = 0; i < 4; i++) {
                enqueueRoute("dk_commitfail", (url, auth, range) ->
                        new MockHttpConnection(200, freeJpeg, freeJpeg.length, null)
                );
            }
            // Single transient commit failure should recover via retry
            cr.failNextCommit = true;
            SessionSnapshot snap5 = engine.executeBlocking();
            check(snap5.state == SessionState.COMPLETED && snap5.doneCount == 1,
                    "Transient MediaStore commit failure should recover via retry");
            boolean sawDeletedOrphan = false;
            for (ContentResolver.PublishedEntry pe : cr.entries.values()) {
                if ("COMMIT_FAIL.jpg".equals(pe.displayName) && pe.deleted) sawDeletedOrphan = true;
            }
            check(sawDeletedOrphan, "Failed MediaStore publish attempt must delete its orphaned IS_PENDING row");

            // Permanent commit failure across all retries must fail safely without trashing
            StorageScanner.reset();
            ROUTES.clear();
            MediaItem permCommitFail = remoteItem("dk_permfail", "PERM_FAIL.jpg", 32_768L, 32_768L, "image/jpeg");
            engine.prepareNewSession(acc, Collections.singletonList(permCommitFail), true);
            for (int i = 0; i < 4; i++) {
                enqueueRoute("dk_permfail", (url, auth, range) ->
                        new MockHttpConnection(200, freeJpeg, freeJpeg.length, null)
                );
            }
            cr.failCommitCount = 10;
            try {
                SessionSnapshot snap5b = engine.executeBlocking();
                check(snap5b.failedCount == 1 && snap5b.doneCount == 0 && StorageScanner.trashedItems.isEmpty(),
                        "Permanent commit failure across retries must mark FAILED and never trash");
            } finally {
                cr.failCommitCount = 0;
            }

            // ------------------------------------------------------------------
            // Scenario 6: Oversized stale .part (> expectedBytes) must wipe & re-download cleanly
            // ------------------------------------------------------------------
            StorageScanner.reset();
            ROUTES.clear();
            MediaItem oversizedStageItem = remoteItem("dk_oversize", "OVERSIZE.jpg", 32_768L, 0L, "image/jpeg");
            engine.prepareNewSession(acc, Collections.singletonList(oversizedStageItem), false);
            Entry eOver = engine.getLedger().getAllEntriesCopy().get(0);
            File stageOver = engine.getLedger().getStageFile(eOver);
            try (FileOutputStream fos = new FileOutputStream(stageOver)) {
                fos.write(new byte[60_000]);
            }
            enqueueRoute("dk_oversize", (url, auth, range) -> {
                check(range == null, "Oversized corrupt .part must reset rangeStart to 0, got " + range);
                return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
            });
            SessionSnapshot snap6 = engine.executeBlocking();
            check(snap6.state == SessionState.COMPLETED && snap6.doneCount == 1,
                    "Scenario 6 (oversized .part recovery) failed");

            // ------------------------------------------------------------------
            // Scenario 7: Thumbnail fallback rules: blocked under Safe Offload, allowed on zero-quota export
            // ------------------------------------------------------------------
            StorageScanner.reset();
            ROUTES.clear();
            NativeToolkitDialog.mockThumb = new Bitmap(freeJpeg);
            try {
                // Case A: Safe Offload (deleteFromCloudAfter=true) must BLOCK thumbnail fallback and fail safely
                MediaItem offloadThumbDenied = new MediaItem(
                        "dk_thumb_offload", "mk_thumb", "OFFLOAD_NO_THUMB.jpg", 32_768L, 0L,
                        1700000000000L, "https://invalid.example.invalid/thumb",
                        0L, 1920, 1080, 0L, false, false, false, "image/jpeg", 0.0, 0.0, ""
                );
                engine.prepareNewSession(acc, Collections.singletonList(offloadThumbDenied), true);
                SessionSnapshot snap7a = engine.executeBlocking();
                check(snap7a.failedCount == 1 && snap7a.doneCount == 0 && StorageScanner.trashedItems.isEmpty(),
                        "Safe Offload must refuse thumbnail fallback and fail without trashing");

                // Case B: Regular zero-quota export (deleteFromCloudAfter=false) uses thumbnail fallback cleanly
                MediaItem regularThumbAllowed = new MediaItem(
                        "dk_thumb_ok", "mk_thumb2", "THUMB_OK.jpg", 32_768L, 0L,
                        1700000000000L, "https://invalid.example.invalid/thumb",
                        0L, 1920, 1080, 0L, false, false, false, "image/jpeg", 0.0, 0.0, ""
                );
                engine.prepareNewSession(acc, Collections.singletonList(regularThumbAllowed), false);
                SessionSnapshot snap7b = engine.executeBlocking();
                Entry thumbEntry = engine.getLedger().getAllEntriesCopy().get(0);
                check(snap7b.state == SessionState.COMPLETED && thumbEntry.usedThumbFallback,
                        "Zero-quota non-Safe-Offload export should recover via thumbnail fallback");
            } finally {
                NativeToolkitDialog.mockThumb = null;
            }

            // ------------------------------------------------------------------
            // Scenario 8: 416 complete-on-server, 403 refresh, and non-206 full restart
            // ------------------------------------------------------------------
            StorageScanner.reset();
            LocalCreationDownloader.reset();
            ROUTES.clear();
            MediaItem done416Item = remoteItem("dk_416done", "DONE416.jpg", 32_768L, 0L, "image/jpeg");
            MediaItem auth403Item = remoteItem("dk_403", "AUTH403.jpg", 32_768L, 0L, "image/jpeg");
            MediaItem no206Item = remoteItem("dk_no206", "NO206.jpg", 32_768L, 0L, "image/jpeg");
            engine.prepareNewSession(acc, Arrays.asList(done416Item, auth403Item, no206Item), false);

            Entry e416Done = engine.getLedger().getAllEntriesCopy().get(0);
            try (FileOutputStream fos = new FileOutputStream(engine.getLedger().getStageFile(e416Done))) {
                fos.write(freeJpeg);
            }
            e416Done.bytesDownloaded = freeJpeg.length;
            enqueueRoute("dk_416done", (url, auth, range) ->
                    new MockHttpConnection(416, new byte[0], 0, "bytes */" + freeJpeg.length)
            );

            enqueueRoute("dk_403", (url, auth, range) ->
                    new MockHttpConnection(403, new byte[0], 0, null)
            );
            enqueueRoute("dk_403", (url, auth, range) -> {
                check("Bearer token-2".equals(auth), "Expected refreshed token-2 after 403");
                return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
            });

            Entry eNo206 = engine.getLedger().getAllEntriesCopy().get(2);
            try (FileOutputStream fos = new FileOutputStream(engine.getLedger().getStageFile(eNo206))) {
                fos.write(freeJpeg, 0, 1024);
            }
            eNo206.bytesDownloaded = 1024L;
            enqueueRoute("dk_no206", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null)
            );

            SessionSnapshot snap8 = engine.executeBlocking();
            check(snap8.state == SessionState.COMPLETED && snap8.doneCount == 3 && snap8.failedCount == 0,
                    "Scenario 8 (416 complete + 403 refresh + non-206 restart) failed: done=" + snap8.doneCount + " fail=" + snap8.failedCount);
            check(LocalCreationDownloader.invalidateCalls.get() == 1,
                    "Expected 1 auth token invalidation on 403");

            // ------------------------------------------------------------------
            // Scenario 9: Safe Offload must verify re-upload before trashing & retry failed trash batches
            // ------------------------------------------------------------------
            StorageScanner.reset();
            ROUTES.clear();
            List<MediaItem> unverifiedBatch = new ArrayList<>();
            for (int i = 0; i < 55; i++) {
                String dk = "dk_batch_" + i;
                unverifiedBatch.add(remoteItem(dk, "BATCH_" + i + ".jpg", 32_768L, 32_768L, "image/jpeg"));
                enqueueRoute(dk, (url, auth, range) ->
                        new MockHttpConnection(200, freeJpeg, freeJpeg.length, null)
                );
            }
            // No re-uploads verified in Photos yet: Safe Offload must NOT trash originals immediately.
            engine.prepareNewSession(acc, unverifiedBatch, true);
            SessionSnapshot snap9 = engine.executeBlocking();
            checkAll(StorageScanner.trashedItems.isEmpty(),
                    "Safe Offload trashed " + StorageScanner.trashedItems.size()
                            + " originals before their stamped re-uploads were verified in Photos");
            long markedTrashedBeforeVerify = engine.getLedger().getAllEntriesCopy().stream()
                    .filter(e -> e.isTrashed)
                    .count();
            checkAll(markedTrashedBeforeVerify == 0,
                    "Safe Offload marked " + markedTrashedBeforeVerify + " items isTrashed before verification");
            checkAll(snap9.doneCount == 0,
                    "Safe Offload counted " + snap9.doneCount + " items Done before original was trashed");

            // failTrashAction = true must NOT drop failed trash batches; retrying after recovery must trash them
            StorageScanner.reset();
            ROUTES.clear();
            StorageScanner.failTrashAction = true;
            MediaItem trashFailItem = remoteItem("dk_trashfail", "TRASH_FAIL.jpg", 32_768L, 32_768L, "image/jpeg");
            StorageScanner.verifiedReuploadDedupKeys.add("dk_trashfail");
            enqueueRoute("dk_trashfail", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null)
            );
            engine.prepareNewSession(acc, Collections.singletonList(trashFailItem), true);
            SessionSnapshot snap9b = engine.executeBlocking();
            checkAll(!engine.getLedger().getAllEntriesCopy().get(0).isTrashed,
                    "Entry must remain isTrashed=false when trash batch failed");
            checkAll(snap9b.doneCount == 0,
                    "Safe Offload must not count item Done when trash batch failed (got doneCount=" + snap9b.doneCount + ")");

            // Simulate recovery & retry: failed batch must not have been dropped
            StorageScanner.failTrashAction = false;
            engine.prepareResumeSession();
            engine.executeBlocking();
            checkAll(StorageScanner.trashedItems.size() == 1 && engine.getLedger().getAllEntriesCopy().get(0).isTrashed,
                    "Failed Safe Offload trash batch was dropped instead of retried on recovery (trashed="
                            + StorageScanner.trashedItems.size() + ")");

            // ------------------------------------------------------------------
            // Scenario 10: pauseSession() + prepareResumeSession() & cancelSession()
            // ------------------------------------------------------------------
            StorageScanner.reset();
            ROUTES.clear();
            MediaItem pauseItem = remoteItem("dk_pause", "PAUSE.jpg", 32_768L, 0L, "image/jpeg");
            enqueueRoute("dk_pause", (url, auth, range) -> {
                engine.pauseSession("User paused");
                return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
            });
            engine.prepareNewSession(acc, Collections.singletonList(pauseItem), false);
            SessionSnapshot snap10 = engine.executeBlocking();
            check(snap10.state == SessionState.PAUSED,
                    "pauseSession() mid-run must result in PAUSED state, got " + snap10.state);
            enqueueRoute("dk_pause", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null)
            );
            engine.prepareResumeSession();
            SessionSnapshot snap10Resumed = engine.executeBlocking();
            check(snap10Resumed.state == SessionState.COMPLETED && snap10Resumed.doneCount == 1,
                    "Resumed paused session must complete cleanly");

            ROUTES.clear();
            MediaItem cancelItem = remoteItem("dk_cancel", "CANCEL.jpg", 32_768L, 0L, "image/jpeg");
            enqueueRoute("dk_cancel", (url, auth, range) -> {
                engine.cancelSession();
                return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
            });
            engine.prepareNewSession(acc, Collections.singletonList(cancelItem), false);
            SessionSnapshot snap10Cancel = engine.executeBlocking();
            check(snap10Cancel.state == SessionState.CANCELLED,
                    "cancelSession() mid-run must result in CANCELLED state, got " + snap10Cancel.state);

            // ------------------------------------------------------------------
            // Scenario 11: MediaExport pre-API-29 (< Q) collision naming & Os.open EEXIST
            // ------------------------------------------------------------------
            int prevSdk = Build.VERSION.SDK_INT;
            Build.VERSION.SDK_INT = 28;
            try {
                File picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES);
                picturesDir.mkdirs();
                File exportDir = new File(picturesDir, "GooglePhotos_Export");
                String p1 = MediaExport.publishStream(ctx, "DUP.jpg", "image/jpeg",
                        out -> out.write(freeJpeg));
                String p2 = MediaExport.publishStream(ctx, "DUP.jpg", "image/jpeg",
                        out -> out.write(freeJpeg));
                check(p1.endsWith("DUP.jpg") && p2.endsWith("1_DUP.jpg"),
                        "Pre-API-29 collision naming failed: " + p1 + " vs " + p2);
                check(new File(p1).length() == freeJpeg.length && new File(p2).length() == freeJpeg.length,
                        "Pre-API-29 exported byte sizes mismatch");
                check(new File(p1).getCanonicalFile().getParentFile().equals(exportDir.getCanonicalFile()),
                        "Pre-API-29 path confinement check failed");

                android.system.Os.mockForceEexist = true;
                boolean threwExhausted = false;
                try {
                    MediaExport.publishStream(ctx, "FAIL.jpg", "image/jpeg", out -> out.write(freeJpeg));
                } catch (IOException expected) {
                    threwExhausted = expected.getMessage() != null && expected.getMessage().contains("EXPORT_NAME_EXHAUSTED");
                } finally {
                    android.system.Os.mockForceEexist = false;
                }
                check(threwExhausted, "Pre-API-29 EEXIST loop must throw EXPORT_NAME_EXHAUSTED");
            } finally {
                Build.VERSION.SDK_INT = prevSdk;
            }

            // ------------------------------------------------------------------
            // Scenario 12: Scoped Storage (API 29+) duplicate filename collision
            // ------------------------------------------------------------------
            int prevSdkQ = Build.VERSION.SDK_INT;
            Build.VERSION.SDK_INT = 34;
            ContentResolver dupCr = ctx.getContentResolver();
            dupCr.rejectDuplicateDisplayName = true;
            try {
                try {
                    String u1 = MediaExport.publishStream(ctx, "COLLIDE.jpg", "image/jpeg", out -> out.write(freeJpeg));
                    String u2 = MediaExport.publishStream(ctx, "COLLIDE.jpg", "image/jpeg", out -> out.write(freeJpeg));
                    checkAll(u1 != null && u2 != null && !u1.equals(u2),
                            "Scoped Storage duplicate filename publish did not produce distinct URIs");
                } catch (Exception e) {
                    checkAll(false, "Scoped Storage duplicate filename failed when MediaStore rejects collisions: " + e.getMessage());
                }
            } finally {
                dupCr.rejectDuplicateDisplayName = false;
                Build.VERSION.SDK_INT = prevSdkQ;
            }

            // ------------------------------------------------------------------
            // Scenario 13: Capture dates, Offload Folder, ManualBackup window, & PhotosPalette
            // ------------------------------------------------------------------
            checkAll(ManualBackupScheduler.MAX_ACTIVE_WINDOW == 200,
                    "ManualBackupScheduler.MAX_ACTIVE_WINDOW must be 200");
            checkAll(ManualBackupScheduler.startWindowed(ctx, 1, Arrays.asList("k1", "k2"), 200).isEmpty(),
                    "ManualBackupScheduler.startWindowed must respect full 200-item window");

            long capTs = 1700001234000L;
            String capUri = MediaExport.publishStream(ctx, "CAPTURE_DATE.jpg", "image/jpeg", capTs, out -> out.write(freeJpeg));
            ContentResolver.PublishedEntry capEntry = dupCr.entries.get(capUri);
            checkAll(capEntry != null && capEntry.dateTaken == capTs && capEntry.dateAdded == capTs / 1000L,
                    "MediaExport must preserve capture DATE_TAKEN and DATE_ADDED");

            StorageScanner.reset();
            ROUTES.clear();
            File offloadFile = Files.createTempFile(tmp, "offload_", ".jpg").toFile();
            try (FileOutputStream fos = new FileOutputStream(offloadFile)) {
                fos.write(freeJpeg);
            }
            MediaItem offloadItem = remoteItem("dk_offload_folder", "OFFLOAD_F.jpg", 32_768L, 32_768L, "image/jpeg");
            StorageScanner.verifiedReuploadDedupKeys.add("dk_offload_folder");
            engine.prepareOffloadFolderSession(acc, Collections.singletonMap(offloadItem, offloadFile.getAbsolutePath()));
            SessionSnapshot snap13 = engine.executeBlocking();
            checkAll(snap13.state == SessionState.COMPLETED && snap13.doneCount == 1
                            && StorageScanner.trashedItems.size() == 1
                            && "dk_offload_folder".equals(StorageScanner.trashedItems.get(0).dedupKey),
                    "Offload Folder session must verify & trash without re-downloading");

            checkAll(PhotosPalette.resolve(attr -> "colorPrimary".equals(attr) ? null : 0xFF112233) == null,
                    "PhotosPalette.resolve must return null when any attribute is missing");
            java.util.Map<PaletteRole, Integer> fullPalette = PhotosPalette.resolve(attr -> 0xFFABCDEF);
            checkAll(fullPalette != null && fullPalette.size() == PaletteRole.values().length,
                    "PhotosPalette.resolve must map all PaletteRoles when every attribute resolves");

            // Scenario 14: LocalOriginalStaging quality & timestamp tolerance checks
            MediaItem qItem = new MediaItem("dk_q", "mk_q", "IMG_Q.jpg", 4096L, 4096L,
                    1700005000000L, "https://lh3.googleusercontent.com/q", 0L, 4000, 3000,
                    0L, false, false, false, "image/jpeg", 0.0, 0.0, "");
            checkAll(LocalOriginalStaging.matchesQuality(4096L, 4000, 3000, qItem),
                    "Exact size and dimensions must pass LocalOriginalStaging.matchesQuality");
            checkAll(LocalOriginalStaging.matchesQuality(4096L, 3000, 4000, qItem),
                    "Rotated dimensions with exact byte size must pass LocalOriginalStaging.matchesQuality");
            checkAll(!LocalOriginalStaging.matchesQuality(2048L, 4000, 3000, qItem),
                    "Compressed/wrong byte size must fail LocalOriginalStaging.matchesQuality");
            checkAll(!LocalOriginalStaging.matchesQuality(4096L, 1920, 1080, qItem),
                    "Downscaled resolution must fail LocalOriginalStaging.matchesQuality");
            checkAll(LocalOriginalStaging.withinTimestampTolerance(1700005001500L, 1700005000000L),
                    "+1.5s capture timestamp must be within 2s tolerance");
            checkAll(LocalOriginalStaging.withinTimestampTolerance(1700005001L, 1700005000000L),
                    "Epoch seconds must normalize cleanly against ms timestamp");
            checkAll(!LocalOriginalStaging.withinTimestampTolerance(1700005002500L, 1700005000000L),
                    "+2.5s capture timestamp must exceed 2s tolerance");

            // Scenario 15: LibraryCarry preserves favorite, archive, and albums BEFORE trashing original
            StorageScanner.reset();
            ROUTES.clear();
            engine.clearSession();
            MediaItem carryItem = new MediaItem("dk_carry_orig", "mk_carry", "CARRY.jpg", 32_768L, 32_768L,
                    1700006000000L, "https://lh3.googleusercontent.com/carry", 0L, 0, 0,
                    0L, true, true, false, "image/jpeg", 0.0, 0.0, "");
            enqueueRoute("/carry", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null));
            StorageScanner.exportedCopyDedupOverrides.put("dk_carry_orig", "dk_carry_copy");
            StorageScanner.metadataSnapshotOverrides.put("dk_carry_orig",
                    new LibraryCarry.MetadataSnapshot("dk_carry_orig", true, true, Arrays.asList("alb_1", "alb_2")));
            StorageScanner.verifiedReuploadDedupKeys.add("dk_carry_orig");
            engine.prepareNewSession(acc, Collections.singletonList(carryItem), true);
            SessionSnapshot snap15 = engine.executeBlocking();
            int trashIdx = -1;
            int favIdx = -1;
            int archIdx = -1;
            int alb1Idx = -1;
            int alb2Idx = -1;
            for (int idx = 0; idx < StorageScanner.actionLog.size(); idx++) {
                String a = StorageScanner.actionLog.get(idx);
                if (a.startsWith("toFavorite:dk_carry_copy:")) favIdx = idx;
                else if (a.startsWith("toArchive:dk_carry_copy:")) archIdx = idx;
                else if ("toExistingAlbum:dk_carry_copy:alb_1".equals(a)) alb1Idx = idx;
                else if ("toExistingAlbum:dk_carry_copy:alb_2".equals(a)) alb2Idx = idx;
                else if (a.startsWith("toTrash:dk_carry_orig:")) trashIdx = idx;
            }
            checkAll(snap15.state == SessionState.COMPLETED && favIdx >= 0 && archIdx >= 0 && alb1Idx >= 0 && alb2Idx >= 0
                            && trashIdx > Math.max(Math.max(favIdx, archIdx), Math.max(alb1Idx, alb2Idx)),
                    "LibraryCarry must apply favorite, archive, and album memberships BEFORE trashing original");

            // Scenario 16: SafeOffloadJobService schedules 2m-4m network verification when awaiting re-upload, and executes verification
            StorageScanner.reset();
            ROUTES.clear();
            engine.clearSession();
            ctx.getJobScheduler().scheduled.clear();
            MediaItem waitItem = new MediaItem("dk_job_wait", "mk_wait", "WAIT.jpg", 32_768L, 32_768L,
                    1700007000000L, "https://lh3.googleusercontent.com/wait", 0L, 0, 0,
                    0L, false, false, false, "image/jpeg", 0.0, 0.0, "");
            enqueueRoute("/wait", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null));
            engine.prepareNewSession(acc, Collections.singletonList(waitItem), true);
            SessionSnapshot snap16 = engine.executeBlocking();
            android.app.job.JobInfo scheduledJob = ctx.getJobScheduler().scheduled.get(SafeOffloadJobService.JOB_ID);
            checkAll(snap16.state == SessionState.COMPLETED && StorageScanner.trashedItems.isEmpty()
                            && scheduledJob != null
                            && scheduledJob.getNetworkType() == android.app.job.JobInfo.NETWORK_TYPE_ANY
                            && scheduledJob.getMinLatencyMillis() == SafeOffloadJobService.MIN_LATENCY_MS
                            && scheduledJob.getMaxExecutionDelayMillis() == SafeOffloadJobService.OVERRIDE_DEADLINE_MS,
                    "Unverified Safe Offload must schedule 2m-4m network-constrained SafeOffloadJobService");

            StorageScanner.verifiedReuploadDedupKeys.add("dk_job_wait");
            boolean stillPending = engine.verifyPendingSafeOffloadOnce();
            checkAll(!stillPending && StorageScanner.trashedItems.size() == 1
                            && "dk_job_wait".equals(StorageScanner.trashedItems.get(0).dedupKey)
                            && ctx.getJobScheduler().scheduled.isEmpty(),
                    "SafeOffloadJobService verification pass must trash verified item and cancel job");

            // Scenario 17: a copy smaller than 90% of the original never lets the original be trashed
            StorageScanner.reset();
            ROUTES.clear();
            engine.clearSession();
            MediaItem shortItem = remoteItem("dk_short", "SHORT.jpg", 65_536L, 65_536L, "image/jpeg");
            enqueueRoute("dk_short", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null));
            StorageScanner.verifiedReuploadDedupKeys.add("dk_short");
            engine.prepareNewSession(acc, Collections.singletonList(shortItem), true);
            SessionSnapshot snap17 = engine.executeBlocking();
            boolean shortPending = engine.verifyPendingSafeOffloadOnce();
            engine.getLedger().state = SessionState.PAUSED;
            engine.prepareResumeSession();
            engine.executeBlocking();
            checkAll(snap17.state == SessionState.COMPLETED && snap17.doneCount == 1 && !shortPending
                            && StorageScanner.trashedItems.isEmpty(),
                    "Background and resume passes must not trash an original whose copy is too small");

            StorageScanner.reset();
            engine.prepareOffloadFolderSession(acc, Collections.singletonMap(shortItem, offloadFile.getAbsolutePath()));
            StorageScanner.verifiedReuploadDedupKeys.add("dk_short");
            engine.executeBlocking();
            checkAll(StorageScanner.trashedItems.isEmpty(),
                    "Offload Folder must not trash an original whose local file is too small");

            // Scenario 18: cancel and pause stop trashing, also after the run and in the background job
            for (boolean cancel : new boolean[]{true, false}) {
                String label = cancel ? "cancelSession()" : "pauseSession()";
                StorageScanner.reset();
                ROUTES.clear();
                engine.clearSession();
                MediaItem first = remoteItem("dk_stop_a", "STOP_A.jpg", 32_768L, 32_768L, "image/jpeg");
                MediaItem second = remoteItem("dk_stop_b", "STOP_B.jpg", 32_768L, 32_768L, "image/jpeg");
                engine.prepareNewSession(acc, Arrays.asList(first, second), true);
                Entry published = engine.getLedger().getAllEntriesCopy().get(0);
                published.status = ItemStatus.PUBLISHED;
                published.publishedUri = offloadFile.getAbsolutePath();
                published.bytesDownloaded = freeJpeg.length;
                enqueueRoute("dk_stop_b", (url, auth, range) -> {
                    if (cancel) engine.cancelSession();
                    else engine.pauseSession("User paused");
                    return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
                });
                StorageScanner.verifiedReuploadDedupKeys.addAll(Arrays.asList("dk_stop_a", "dk_stop_b"));
                engine.executeBlocking();
                checkAll(!engine.verifyPendingSafeOffloadOnce() && StorageScanner.trashedItems.isEmpty()
                                && ctx.getJobScheduler().scheduled.isEmpty(),
                        label + " mid-run must stop trashing and the background job");
            }
            enqueueRoute("dk_stop_b", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null));
            engine.prepareResumeSession();
            engine.executeBlocking();
            checkAll(StorageScanner.trashedItems.size() == 2,
                    "Resuming a paused Safe Offload must finish it, trashed " + StorageScanner.trashedItems.size());

            StorageScanner.reset();
            ROUTES.clear();
            enqueueRoute("/wait", (url, auth, range) ->
                    new MockHttpConnection(200, freeJpeg, freeJpeg.length, null));
            engine.prepareNewSession(acc, Collections.singletonList(waitItem), true);
            engine.executeBlocking();
            engine.cancelSession();
            StorageScanner.verifiedReuploadDedupKeys.add("dk_job_wait");
            checkAll(!engine.verifyPendingSafeOffloadOnce() && StorageScanner.trashedItems.isEmpty()
                            && ctx.getJobScheduler().scheduled.isEmpty(),
                    "cancelSession() after the run must stop the background job");

            // The stop arrives while the pass is looking up uploaded copies
            for (boolean cancel : new boolean[]{true, false}) {
                StorageScanner.reset();
                engine.clearSession();
                engine.prepareOffloadFolderSession(acc,
                        Collections.singletonMap(offloadItem, offloadFile.getAbsolutePath()));
                StorageScanner.verifiedReuploadDedupKeys.add("dk_offload_folder");
                StorageScanner.duringVerification = () -> {
                    if (cancel) engine.cancelSession();
                    else engine.pauseSession("User paused");
                };
                engine.executeBlocking();
                checkAll(StorageScanner.trashedItems.isEmpty() && ctx.getJobScheduler().scheduled.isEmpty(),
                        (cancel ? "cancelSession()" : "pauseSession()") + " during verification must stop trashing");
            }

            // An original queued for the trash stays when its copy is gone by the time of the request
            StorageScanner.reset();
            engine.clearSession();
            java.util.Map<MediaItem, String> queuedItems = new java.util.LinkedHashMap<>();
            queuedItems.put(remoteItem("dk_stale", "STALE.jpg", 32_768L, 32_768L, "image/jpeg"),
                    offloadFile.getAbsolutePath());
            queuedItems.put(remoteItem("dk_fresh", "FRESH.jpg", 32_768L, 32_768L, "image/jpeg"),
                    offloadFile.getAbsolutePath());
            engine.prepareOffloadFolderSession(acc, queuedItems);
            StorageScanner.verifiedReuploadDedupKeys.addAll(Arrays.asList("dk_stale", "dk_fresh"));
            StorageScanner.failTrashAction = true;
            engine.executeBlocking();
            StorageScanner.failTrashAction = false;
            StorageScanner.verifiedReuploadDedupKeys.remove("dk_stale");
            boolean stalePending = engine.verifyPendingSafeOffloadOnce();
            checkAll(stalePending && StorageScanner.trashedItems.size() == 1
                            && "dk_fresh".equals(StorageScanner.trashedItems.get(0).dedupKey)
                            && ctx.getJobScheduler().scheduled.containsKey(SafeOffloadJobService.JOB_ID),
                    "A retried trash request must leave out an original whose copy is gone");
            StorageScanner.verifiedReuploadDedupKeys.add("dk_stale");
            checkAll(!engine.verifyPendingSafeOffloadOnce() && StorageScanner.trashedItems.size() == 2,
                    "An original left out of the trash must go once its copy is confirmed again");

            // A pause resumed before the run has ended must not lose already published items
            StorageScanner.reset();
            ROUTES.clear();
            engine.clearSession();
            engine.prepareNewSession(acc, Arrays.asList(
                    remoteItem("dk_quick_a", "QUICK_A.jpg", 32_768L, 32_768L, "image/jpeg"),
                    remoteItem("dk_quick_b", "QUICK_B.jpg", 32_768L, 32_768L, "image/jpeg")), true);
            Entry quick = engine.getLedger().getAllEntriesCopy().get(0);
            quick.status = ItemStatus.PUBLISHED;
            quick.publishedUri = offloadFile.getAbsolutePath();
            quick.bytesDownloaded = freeJpeg.length;
            enqueueRoute("dk_quick_b", (url, auth, range) -> {
                engine.pauseSession("User paused");
                engine.prepareResumeSession();
                return new MockHttpConnection(200, freeJpeg, freeJpeg.length, null);
            });
            StorageScanner.verifiedReuploadDedupKeys.addAll(Arrays.asList("dk_quick_a", "dk_quick_b"));
            engine.executeBlocking();
            if (engine.getLedger().state == SessionState.PAUSED) {
                engine.prepareResumeSession();
                engine.executeBlocking();
            }
            checkAll(StorageScanner.trashedItems.size() == 2,
                    "Quick pause and resume must not strand published items, trashed "
                            + StorageScanner.trashedItems.size());

            // Scenario 19: only a complete upload confirms a copy
            String fullQuery = ToolkitBatchPlanner.confirmedCopyQuery(col -> true);
            checkAll(fullQuery.contains(" AND upload_status = 100 ")
                            && fullQuery.contains("trash_timestamp = 0") && fullQuery.contains("quota_charged_bytes = 0"),
                    "Copy confirmation must require a complete, untrashed, quota-free upload: " + fullQuery);
            checkAll("SELECT 1 FROM remote_media WHERE dedup_key = ? AND state = 0 LIMIT 1"
                            .equals(ToolkitBatchPlanner.confirmedCopyQuery(col -> false)),
                    "Copy confirmation must not reference columns the database does not have");

            engine.clearSession();
        } finally {
            Files.walk(tmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }
        if (!failures.isEmpty()) {
            StringBuilder sb = new StringBuilder("ExportEngineTest detected " + failures.size() + " bug(s):");
            for (String f : failures) {
                sb.append("\n  - ").append(f);
            }
            throw new AssertionError(sb.toString());
        }
        System.out.println("Passed " + checks + " export engine runtime checks.");
    }
}
