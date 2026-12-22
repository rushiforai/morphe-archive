/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import java.io.IOException;
import java.util.List;
import java.util.function.LongSupplier;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Asks Pinterest's media host whether it keeps the original behind a size Pinterest supplied.
 * Pinterest's app requests display sizes only, so most live pins reach a download this way. Each
 * question is a HEAD request to the supplied host that follows no redirect, and only a 200 with
 * the image type the address names counts. Worker threads only.
 */
final class OriginalLookup {
    private OriginalLookup() {}

    /** Tests replace it so they never reach the network. */
    static volatile PinTransfer.Connection connection = PinTransfer.NETWORK;
    /** One budget for every candidate, including slow headers and opening the connection. */
    static final long DEADLINE_MS = 10000;

    /** What a lookup chose, and whether the media host's answers settled it. */
    static final class Found {
        final PinMedia.Source source;
        /** False when the host couldn't answer, so asking again later may find the original. */
        final boolean settled;

        Found(PinMedia.Source source, boolean settled) {
            this.source = source;
            this.settled = settled;
        }
    }

    /** The original image behind a stand-in size when the media host has one, otherwise the stand-in itself. */
    static PinMedia.Source find(PinMedia.Source standIn) {
        return look(standIn).source;
    }

    /** {@link #find}, saying too whether the answer would hold if asked again. */
    static Found look(PinMedia.Source standIn) {
        return look(standIn, PinTransfer.CLOCK, DEADLINE_MS);
    }

    static Found look(PinMedia.Source standIn, LongSupplier clock, long budgetMs) {
        long deadline = clock.getAsLong() + budgetMs;
        List<PinMedia.Source> candidates = PinMedia.originals(standIn);
        if (candidates.isEmpty()) {
            HookStatus.counted(FamilyNames.DOWNLOAD_PINS, "original lookup skipped: no hash path");
            return new Found(standIn, true);
        }
        for (PinMedia.Source original : candidates) {
            try {
                if (PinTransfer.present(original, connection, clock, deadline)) {
                    HookStatus.counted(FamilyNames.DOWNLOAD_PINS, "original image found on media host");
                    return new Found(original, true);
                }
            } catch (IOException | RuntimeException unreachable) {
                // One failed question means the host can't answer now. Don't wait out the rest.
                HookStatus.counted(FamilyNames.DOWNLOAD_PINS, "original image lookup unreachable");
                return new Found(standIn, false);
            }
        }
        // When /originals/ is absent and the supplied stand-in is narrower than 736x (e.g. a 236x
        // closeup model, #71), try the standard 736x copy before settling for the small stand-in.
        PinMedia.Source larger = PinMedia.largerFallback(standIn);
        if (larger != null) {
            try {
                if (PinTransfer.present(larger, connection, clock, deadline)) {
                    HookStatus.counted(FamilyNames.DOWNLOAD_PINS, "736x image used when original absent");
                    return new Found(larger, true);
                }
            } catch (IOException | RuntimeException unreachable) {
                HookStatus.counted(FamilyNames.DOWNLOAD_PINS, "original image lookup unreachable");
                return new Found(standIn, false);
            }
        }
        HookStatus.counted(FamilyNames.DOWNLOAD_PINS, "original image absent, fell back to stand-in");
        return new Found(standIn, true);
    }
}
