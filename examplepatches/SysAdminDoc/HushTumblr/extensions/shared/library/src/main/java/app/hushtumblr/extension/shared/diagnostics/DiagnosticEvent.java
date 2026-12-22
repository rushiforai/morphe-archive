/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.hushtumblr.extension.shared.diagnostics;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DiagnosticEvent {
    /**
     * The stamp every diagnostic line and report carries, in UTC. A java.time formatter is
     * immutable, so one serves every thread: the SimpleDateFormat this replaced isn't thread safe,
     * and needed a copy per thread kept for the life of the thread.
     */
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).withZone(ZoneOffset.UTC);

    /** [epochMillis] as the stamp a diagnostic line carries. */
    public static String utc(long epochMillis) {
        return TIMESTAMP.format(Instant.ofEpochMilli(epochMillis));
    }

    public final DiagnosticCategory category;
    public final long timestamp;
    public final String thread;
    public final String source;
    public final String level;
    public final String message;

    /**
     * The line this event reads as, built once.
     *
     * <p>It was built on demand, and every build was a fresh SimpleDateFormat, a time zone
     * lookup and a pattern parse. Demand is more than one: appending an event asks for its
     * length, and evicting one asks again, which every event pays once the buffer is full. The
     * export, the crash snapshot and the clear and undo paths each ask again on top of that.
     * The eviction is the one that runs inside the buffer's lock, so it is paid by whichever
     * thread happened to be logging while every other logging thread waits behind it; the
     * append's own call is deliberately outside the lock. Every event that is built is appended,
     * so there is nothing to defer.
     */
    private final String formatted;

    public DiagnosticEvent(
            DiagnosticCategory category,
            long timestamp,
            String thread,
            String source,
            String level,
            String message
    ) {
        this.category = category;
        this.timestamp = timestamp;
        this.thread = thread;
        this.source = source;
        this.level = level;
        this.message = message;
        this.formatted = category.value + " | " + utc(timestamp)
                + " | " + thread + " | " + source + " | " + level + " | " + message;
    }

    public String format() {
        return formatted;
    }
}
