/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import java.io.InterruptedIOException;
import java.util.concurrent.TimeUnit;

/** A single 100 ms media budget, shared across all songs, playlists and video tracks. */
final class StreamBudget {
    private long window;
    private long spent;
    private int rate;

    synchronized int grant(int requested, int kbps, long now) {
        if (rate != kbps || now - window >= 100 || now < window) {
            window = now;
            spent = 0;
            rate = kbps;
        }
        if (kbps <= 0) return requested;
        int granted = (int) Math.min(requested, kbps * 100L - spent);
        spent += granted;
        return granted;
    }

    int permit(int requested, Runnable check) throws InterruptedIOException {
        while (true) {
            check.run();
            int bytes = grant(requested, StreamTransfers.limit, TimeUnit.NANOSECONDS.toMillis(System.nanoTime()));
            if (bytes > 0) return bytes;
            try {
                Thread.sleep(20);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new InterruptedIOException("Download interrupted");
            }
        }
    }
}
