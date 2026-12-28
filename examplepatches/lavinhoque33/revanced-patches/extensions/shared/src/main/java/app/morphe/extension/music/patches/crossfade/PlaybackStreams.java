/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.crossfade;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.WeakHashMap;

/** Keeps the native sample queues of an outgoing player alive, not every stream in the process. */
public final class PlaybackStreams {
    public interface Source {
        void patch_closeStream();
    }

    // The two renderers read audio and video on the same Exo playback thread as the PCM sink. Cache both
    // identities so interleaved reads do not allocate per sample or retain a discarded native sample queue.
    private static final class Reads {
        WeakReference<Object> last;
        WeakReference<Object> other;
    }

    private static final ThreadLocal<Reads> READS = new ThreadLocal<>();

    public static void read(Object holder) {
        Reads reads = READS.get();
        if (reads == null) {
            reads = new Reads();
            READS.set(reads);
        } else if (reads.last.get() == holder) {
            return;
        }
        WeakReference<Object> previous = reads.last;
        reads.last = reads.other != null && reads.other.get() == holder ? reads.other : new WeakReference<>(holder);
        reads.other = previous;
    }

    static WeakReference<Object> rendering() {
        Reads reads = READS.get();
        return reads == null ? null : reads.last;
    }

    private static final class Lease {
        final Object holder;
        ArrayList<Source> deferred;

        Lease(Object holder) {
            this.holder = holder;
        }
    }

    private final IdentityHashMap<Object, Lease> outgoing = new IdentityHashMap<>();
    // Native playback controllers inherit Object equality. A late second close must not clear the buffers twice.
    private final WeakHashMap<Source, Boolean> closed = new WeakHashMap<>();

    public synchronized void hold(Object player, Object holder) {
        if (holder != null && !outgoing.containsKey(player)) outgoing.put(player, new Lease(holder));
    }

    public enum CloseResult { CLOSED, DEFERRED, DUPLICATE }

    public CloseResult close(Source source, Object first, Object second) {
        synchronized (this) {
            if (closed.put(source, Boolean.TRUE) != null) return CloseResult.DUPLICATE;
            for (Lease lease : outgoing.values()) {
                if (lease.holder == first || lease.holder == second) {
                    if (lease.deferred == null) lease.deferred = new ArrayList<>(1);
                    lease.deferred.add(source);
                    return CloseResult.DEFERRED;
                }
            }
        }
        source.patch_closeStream();
        return CloseResult.CLOSED;
    }

    /** Do not call into native code under the lease lock: a close can synchronously dispatch another close. */
    public void release(Object player) {
        Lease lease;
        synchronized (this) {
            lease = outgoing.remove(player);
        }
        if (lease == null || lease.deferred == null) return;
        for (Source source : lease.deferred) source.patch_closeStream();
    }
}
