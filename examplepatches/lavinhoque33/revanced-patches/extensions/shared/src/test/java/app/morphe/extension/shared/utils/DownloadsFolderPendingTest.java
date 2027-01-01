/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public class DownloadsFolderPendingTest {
    private static final class PendingRow implements DownloadsFolder.Pending {
        final List<String> events = new ArrayList<>();
        volatile boolean revoked;
        boolean pending = true;
        boolean published;
        boolean holdUpdate;
        final CountDownLatch updating = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        boolean revokeAtClose;
        boolean failPublish;

        @Override
        public OutputStream open() {
            return new ByteArrayOutputStream() {
                @Override
                public void close() throws IOException {
                    super.close();
                    events.add("close");
                    if (revokeAtClose) revoked = true;
                }
            };
        }

        @Override
        public int publish() {
            events.add("publish");
            if (failPublish) return 0;
            if (holdUpdate) {
                updating.countDown();
                try {
                    assertTrue(release.await(5, TimeUnit.SECONDS));
                } catch (InterruptedException ex) {
                    throw new AssertionError(ex);
                }
            }
            pending = false;
            published = true;
            return 1;
        }

        @Override
        public void delete() {
            events.add("delete");
            pending = false;
            published = false;
        }

        final ExportGuard guard = new ExportGuard(() -> !revoked, Runnable::run);
    }

    @Test
    public void revocationAfterLastWriteDiscardsPendingDownloadWithoutPublishing() {
        var row = new PendingRow();
        row.revokeAtClose = true;
        assertThrows(CancellationException.class, () -> DownloadsFolder.writePending(row,
                out -> out.write(42), row.guard));
        assertEquals(List.of("close", "delete"), row.events);
    }

    @Test
    public void revocationDuringProviderUpdateDeletesPublishedUriAndWithholdsFilename() throws Exception {
        var row = new PendingRow();
        row.holdUpdate = true;
        var disclosed = new ArrayList<String>();
        var export = new FutureTask<Void>(() -> {
            DownloadsFolder.writePending(row, out -> out.write(42), row.guard);
            disclosed.add("Private.zip");
            return null;
        });
        var worker = new Thread(export);
        worker.start();
        try {
            assertTrue(row.updating.await(5, TimeUnit.SECONDS));
            row.revoked = true;
        } finally {
            row.release.countDown();
        }
        var failure = assertThrows(ExecutionException.class, () -> export.get(5, TimeUnit.SECONDS));
        assertTrue(failure.getCause() instanceof CancellationException);
        assertFalse(row.pending);
        assertFalse(row.published);
        assertTrue(disclosed.isEmpty());
        assertEquals(List.of("close", "publish", "delete"), row.events);
    }

    @Test
    public void cancelWhileCompletionIsQueuedRemovesOnlyThisExportAndNeverDisclosesItsName() throws Exception {
        var main = new ArrayDeque<Runnable>();
        var cleanup = new ArrayDeque<Runnable>();
        var shown = new ArrayList<String>();
        var previous = new PendingRow();
        var row = new PendingRow();
        var guard = new ExportGuard(() -> !row.revoked, cleanup::add);
        DownloadsFolder.writePending(previous, out -> out.write(1), null);
        DownloadsFolder.writePending(row, out -> out.write(2), guard);
        assertTrue(row.published);
        main.add(() -> guard.finish(guard::cancel, () -> shown.add("private.zip")));

        // The progress sheet's Cancel click and then its detach callback, before the main queue drains.
        guard.cancel();
        guard.cancel();
        main.remove().run();
        cleanup.remove().run();

        assertTrue(shown.isEmpty());
        assertTrue(previous.published);
        assertFalse(row.pending);
        assertFalse(row.published);
        assertTrue(cleanup.isEmpty());
        assertEquals(List.of("close", "publish", "delete"), row.events);
    }

    @Test
    public void uninterruptedCompletionClosesCancelActionAndKeepsExactlyOneArchive() throws Exception {
        var main = new ArrayDeque<Runnable>();
        var shown = new ArrayList<String>();
        var row = new PendingRow();
        DownloadsFolder.writePending(row, out -> out.write(42), row.guard);
        main.add(() -> row.guard.finish(() -> {
            shown.add("closed");
            row.guard.cancel(); // Dismissal detaches the progress sheet.
        }, () -> shown.add("private.zip")));

        main.remove().run();
        row.guard.cancel();
        assertEquals(List.of("closed", "private.zip"), shown);
        assertTrue(row.published);
        assertFalse(row.pending);
        assertEquals(List.of("close", "publish"), row.events);
    }

    @Test
    public void identityRevokedWhilePartialReportIsQueuedRemovesPublishedArchive() throws Exception {
        var main = new ArrayDeque<Runnable>();
        var shown = new ArrayList<String>();
        var row = new PendingRow();
        DownloadsFolder.writePending(row, out -> out.write(42), row.guard);
        main.add(() -> row.guard.finish(row.guard::cancel, () -> shown.add("Incomplete: private.zip")));

        row.revoked = true;
        main.remove().run();
        assertTrue(shown.isEmpty());
        assertFalse(row.published);
        assertFalse(row.pending);
        assertEquals(List.of("close", "publish", "delete"), row.events);
    }

    @Test
    public void revocationDuringMainQueueTeardownRemovesOnlyTheNewlyPublishedArchive() throws Exception {
        var main = new ArrayDeque<Runnable>();
        var cleanup = new ArrayDeque<Runnable>();
        var shown = new ArrayList<String>();
        var previous = new PendingRow();
        var row = new PendingRow();
        var guard = new ExportGuard(() -> !row.revoked, cleanup::add);
        DownloadsFolder.writePending(previous, out -> out.write(1), null);
        DownloadsFolder.writePending(row, out -> out.write(2), guard);
        assertTrue(row.published);

        main.add(() -> guard.finish(() -> {
            guard.cancel(); // The progress sheet's own detach.
            row.revoked = true;
        }, () -> shown.add("private.zip")));
        main.remove().run();
        cleanup.remove().run();

        assertTrue(previous.published);
        assertFalse(row.pending);
        assertFalse(row.published);
        assertTrue(shown.isEmpty());
        assertTrue(cleanup.isEmpty());
        assertEquals(List.of("close", "publish", "delete"), row.events);
    }

    @Test
    public void failedTeardownOrAuthorizationNeverStrandsAnUndisclosedArchive() throws Exception {
        for (String failure : List.of("before", "close", "after", "show")) {
            var row = new PendingRow();
            var point = new java.util.concurrent.atomic.AtomicReference<>("write");
            var guard = new ExportGuard(() -> {
                if (failure.equals(point.get())) throw new IllegalStateException(failure);
                return true;
            }, Runnable::run);
            DownloadsFolder.writePending(row, out -> out.write(42), guard);
            point.set("before");

            var thrown = assertThrows(IllegalStateException.class, () -> guard.finish(() -> {
                guard.cancel();
                if (failure.equals("close")) throw new IllegalStateException("close");
                point.set("after");
            }, () -> { throw new IllegalStateException("show"); }));

            assertEquals(failure, thrown.getMessage());
            assertFalse(row.pending);
            assertFalse(row.published);
            assertEquals(List.of("close", "publish", "delete"), row.events);
        }
    }

    @Test
    public void failedProviderUpdateRemovesPendingRow() {
        var row = new PendingRow();
        row.failPublish = true;
        assertThrows(IOException.class, () -> DownloadsFolder.writePending(row,
                out -> out.write(42), row.guard));
        assertEquals(List.of("close", "publish", "delete"), row.events);
    }

    @Test
    public void textDownloadWithoutJobGuardStillPublishesAfterClose() throws Exception {
        var row = new PendingRow();
        DownloadsFolder.writePending(row, out -> out.write(42), null);
        assertEquals(List.of("close", "publish"), row.events);
    }
}
