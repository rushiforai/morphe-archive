package app.plexseek.extension;

import java.io.BufferedReader;
import java.io.FileReader;

/**
 * Sizes Plex's player buffers from the memory that is free right now.
 *
 * Called by code the patches add to Plex. Uses only java.* so it builds without the Android SDK.
 *
 * Plex buffers media in two places, one after the other:
 *   network -> native demuxer cache (a ring of container bytes) -> demuxer -> ExoPlayer sample queues
 * Both are sized here from one budget: (MemAvailable - reserve) * share.
 *
 * The opt*() methods are placeholders: the patch replaces their bodies with the option values.
 */
@SuppressWarnings("unused")
public final class PlexBuffers {
    private PlexBuffers() {
    }

    private static final long MIB = 1024L * 1024L;
    // ExoPlayer's allocator hands out 64 KiB segments.
    private static final long SEGMENT = 64L * 1024L;
    // Never go below this, or playback has nothing to ride out a network hiccup.
    private static final long MIN_TARGET_BYTES = 24L * MIB;
    // Bitrate Plex itself assumes while the real one is unknown, in Kibit/s.
    private static final int ASSUMED_BITRATE_KBPS = 10000;

    private static volatile int lastBitrateKbps;
    private static volatile int lastTier = -1;

    // What the hooks handed out last, and what the process used before it had any buffers.
    // A player that is rebuilt mid film (another audio track, another quality) sizes its buffers
    // while the buffers of the previous one are still allocated. Without counting those as free
    // again, the new player would get less than the one it replaces.
    private static volatile long grantedRingBytes;
    private static volatile long grantedTargetBytes;
    private static volatile long residentBaselineBytes = -1;
    private static volatile long heapBaselineBytes = -1;
    private static volatile long memAvailableBytes = -1;
    private static volatile long memAvailableReadAt;

    // ---- Options, replaced by the patch. ----

    /** Memory left to the rest of the system, in MiB. */
    private static int optReserveMb() {
        return 400;
    }

    /** Share of the memory above the reserve that buffers may use, in percent. */
    private static int optRamSharePercent() {
        return 50;
    }

    /** Share of the free Java heap the sample queues may use, in percent. */
    private static int optHeapSharePercent() {
        return 50;
    }

    /** Upper limit of the sample queues, in MiB. */
    private static int optMaxSampleBufferMb() {
        return 384;
    }

    /** Media the sample queues should hold when memory allows, in seconds. */
    private static int optTargetSeconds() {
        return 180;
    }

    /** Longest back buffer, in milliseconds. 0 keeps Plex's behaviour (none). */
    private static int optBackBufferMaxMs() {
        return 60000;
    }

    /** Share of the sample queue budget the back buffer may use, in percent. */
    private static int optBackBufferSharePercent() {
        return 33;
    }

    // Capacity of the native demuxer cache per tier, in MiB. These are Plex's own sizes; the
    // native patch replaces them together with the table in the library.

    private static int optDemuxCacheLargeMb() {
        return 50;
    }

    private static int optDemuxCacheMediumMb() {
        return 32;
    }

    private static int optDemuxCacheSmallMb() {
        return 20;
    }

    private static int demuxCacheMb(int tier) {
        return tier <= 0 ? optDemuxCacheLargeMb() : tier == 1 ? optDemuxCacheMediumMb() : optDemuxCacheSmallMb();
    }

    // ---- Hooks. ----

    /**
     * Picks the tier of the native demuxer cache from free memory instead of the device class.
     *
     * @param stockTier The tier Plex chose: 0 above 192 MiB memory class, 1 above 128, else 2,
     *                  one higher after recent memory pressure.
     */
    public static int demuxCacheTier(int stockTier) {
        int tier = stockTier;
        try {
            long budget = budgetBytes();
            if (budget >= 0) {
                // A tier fits when its ring leaves at least half as much again for the sample queues.
                if (budget >= demuxCacheMb(0) * MIB * 3 / 2) {
                    tier = 0;
                } else if (budget >= demuxCacheMb(1) * MIB * 3 / 2) {
                    tier = 1;
                } else {
                    tier = 2;
                }
            }
            log("demux cache tier " + tier + " (stock " + stockTier + "), budget " + mib(budget)
                    + ", own buffers counted as free " + mib(ownResidentBytes()));
        } catch (Throwable t) {
            tier = stockTier;
        }
        lastTier = tier;
        grantedRingBytes = demuxCacheMb(tier) * MIB;
        return tier;
    }

    /** Remembers the bitrate the next {@link #targetBufferBytes(long)} call is for, in Kibit/s. */
    public static void setBitrate(int bitrateKbps) {
        lastBitrateKbps = bitrateKbps;
    }

    /**
     * Replaces the byte budget of the ExoPlayer sample queues.
     *
     * @param stock What Plex calculated: 120 s of media, at most 20 % of the memory class and 140 MiB.
     */
    public static long targetBufferBytes(long stock) {
        try {
            int bitrate = Math.max(lastBitrateKbps, ASSUMED_BITRATE_KBPS);
            long wanted = bitrate * 1024L / 8L * optTargetSeconds();

            // The sample queues are byte[] on the Java heap.
            Runtime runtime = Runtime.getRuntime();
            long heapUsed = runtime.totalMemory() - runtime.freeMemory();
            long heapFree = runtime.maxMemory() - heapUsed;
            if (heapBaselineBytes < 0) heapBaselineBytes = heapUsed;
            // Heap the previous buffer still holds and gives back once its player is released.
            long heapReclaimable = clamp(heapUsed - heapBaselineBytes, 0, grantedTargetBytes);
            long heapLimit = (heapFree + heapReclaimable) * optHeapSharePercent() / 100L;

            long target = Math.min(Math.min(wanted, heapLimit), optMaxSampleBufferMb() * MIB);

            long budget = budgetBytes();
            if (budget >= 0) {
                // The native ring is allocated already but not filled, so it is still counted as free.
                long ring = lastTier >= 0 ? demuxCacheMb(lastTier) * MIB : 0;
                target = Math.min(target, budget - ring);
            }

            target = Math.max(target, Math.min(stock, MIN_TARGET_BYTES));
            target = Math.max(target / SEGMENT, 256L) * SEGMENT;
            // Callers narrow the result to int.
            target = Math.min(target, 1024L * MIB);

            log("sample buffer " + (target / MIB) + " MiB (stock " + (stock / MIB) + " MiB), bitrate "
                    + lastBitrateKbps + " kbps, heap free " + (heapFree / MIB) + " MiB + "
                    + (heapReclaimable / MIB) + " MiB reclaimable, budget " + mib(budget));
            grantedTargetBytes = target;
            return target;
        } catch (Throwable t) {
            return stock;
        }
    }

    /**
     * Back buffer duration in microseconds.
     *
     * The back buffer counts against the same byte budget as the forward buffer, so it is limited
     * to a share of that budget at the current bitrate.
     */
    public static long backBufferUs(long targetBufferBytes, int bitrateKbps) {
        try {
            long maxMs = optBackBufferMaxMs();
            if (maxMs <= 0 || targetBufferBytes <= 0) return 0;
            long bytesPerSecond = Math.max(bitrateKbps, ASSUMED_BITRATE_KBPS) * 1024L / 8L;
            long budgetMs = targetBufferBytes * optBackBufferSharePercent() / 100L * 1000L / bytesPerSecond;
            return Math.min(maxMs, budgetMs) * 1000L;
        } catch (Throwable t) {
            return 0;
        }
    }

    // ---- Memory. ----

    /** Bytes the buffers may use in total, or -1 when free memory cannot be read. */
    private static long budgetBytes() {
        long available = memAvailableBytes();
        if (available < 0) return -1;
        long budget = (available + ownResidentBytes() - optReserveMb() * MIB) * optRamSharePercent() / 100L;
        return Math.max(budget, 0);
    }

    /**
     * Memory this process took since the first hook call, at most what the hooks handed out:
     * the buffers of the current or the previous player. It is free again for a new player.
     */
    private static long ownResidentBytes() {
        long resident = residentBytes();
        if (resident < 0) return 0;
        if (residentBaselineBytes < 0) {
            residentBaselineBytes = resident;
            return 0;
        }
        return clamp(resident - residentBaselineBytes, 0, grantedRingBytes + grantedTargetBytes);
    }

    /** VmRSS of /proc/self/status, or -1. */
    private static long residentBytes() {
        return readKilobytes("/proc/self/status", "VmRSS:");
    }

    private static long clamp(long value, long min, long max) {
        return Math.max(min, Math.min(value, max));
    }

    /** MemAvailable of /proc/meminfo: what the kernel can hand out without swapping. */
    private static long memAvailableBytes() {
        long now = System.nanoTime();
        if (memAvailableBytes >= 0 && now - memAvailableReadAt < 2000000000L) return memAvailableBytes;

        long result = readKilobytes("/proc/meminfo", "MemAvailable:");
        memAvailableBytes = result;
        memAvailableReadAt = now;
        return result;
    }

    /** The value of a "Key:   123 kB" line of a /proc file in bytes, or -1. */
    private static long readKilobytes(String file, String key) {
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file), 1024);
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(key)) continue;
                String digits = line.replaceAll("[^0-9]", "");
                return digits.length() > 0 ? Long.parseLong(digits) * 1024L : -1;
            }
        } catch (Throwable ignored) {
            // Leave -1: callers keep Plex's own sizes.
        } finally {
            try {
                if (reader != null) reader.close();
            } catch (Throwable ignored) {
                // Nothing to do.
            }
        }
        return -1;
    }

    private static String mib(long bytes) {
        return bytes < 0 ? "unknown" : (bytes / MIB) + " MiB";
    }

    private static void log(String message) {
        // Ends up in logcat with the tag System.out.
        System.out.println("PlexSeek: " + message);
    }
}
