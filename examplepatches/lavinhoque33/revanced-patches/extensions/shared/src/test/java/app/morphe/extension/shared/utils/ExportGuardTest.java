/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

public class ExportGuardTest {
    @Test
    public void queuedFilenameAndPartialReportAreNotShownAfterRevocation() {
        var authorized = new AtomicBoolean(true);
        var guard = new ExportGuard(authorized::get, Runnable::run);
        var shown = new ArrayList<String>();
        Runnable saved = () -> guard.deliver(() -> shown.add("private.zip"));
        Runnable partial = () -> guard.deliver(() -> shown.add("Incomplete: private.zip"));
        guard.check();
        authorized.set(false);
        saved.run();
        authorized.set(true);
        partial.run();
        assertEquals(List.of(), shown);
        assertThrows(CancellationException.class, guard::check);
    }

    @Test
    public void identityChangeDuringSheetTeardownWithholdsTheFilename() {
        var authorized = new AtomicBoolean(true);
        var guard = new ExportGuard(authorized::get, Runnable::run);
        var shown = new ArrayList<String>();
        guard.finish(() -> authorized.set(false), () -> shown.add("private.zip"));
        assertEquals(List.of(), shown);
    }

    @Test
    public void dismissingProgressAlsoRevokesQueuedDelivery() {
        var guard = new ExportGuard(() -> true, Runnable::run);
        var shown = new ArrayList<String>();
        guard.deliver(() -> shown.add("progress"));
        guard.cancel();
        guard.deliver(() -> shown.add("private.zip"));
        assertEquals(List.of("progress"), shown);
    }
}
