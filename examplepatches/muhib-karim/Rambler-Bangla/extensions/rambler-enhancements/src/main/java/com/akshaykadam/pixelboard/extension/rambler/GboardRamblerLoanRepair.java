package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Tier 3A offline Bengali-script English loanword repair engine ({@code RBLR v1}).
 *
 * <p>Repairs ASR and on-device LLM Bengali-script corruptions of English loanwords (e.g.
 * {@code অ্যাকুরাতে} &rarr; {@code অ্যাকিউরেট}, {@code কনভেরসেতিওন} &rarr; {@code কনভারসেশন},
 * {@code পদকুস্ত} &rarr; {@code পডকাস্ট}, {@code ইমপ্রুভে} &rarr; {@code ইমপ্রুভ}) with strict
 * zero-false-positive guarantees on valid Bengali words and strict idempotency
 * ({@code f(f(x)) == f(x)}).</p>
 *
 * <p>Cold-start contract: loads once asynchronously on a daemon thread, shares the single 150 ms
 * voice cold-start wait budget via {@link GboardRamblerLoanSpell#remainingColdWaitMs()}, stays
 * 0 ms non-blocking outside voice commits, and backs off for {@value #LOAD_RETRY_COOLDOWN_MS} ms
 * before retrying after a load failure.</p>
 */
public final class GboardRamblerLoanRepair {
    private static final int RBLR_HEADER_BYTES = 16;
    private static final int RBLR_VERSION = 1;
    private static final int MAX_WORD_LEN = 64;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    /** Bengali enclitics and case suffixes ordered longest-first for safe stem fallback. */
    private static final String[] ENCLITIC_SUFFIXES = {
        "গুলোতে", "গুলোকে", "গুলোর", "গুলো", "গুলা",
        "টাকে", "টাতে", "টার", "টির", "টায়", "টাও", "টাই",
        "টা", "টি", "ের", "কে", "তে", "র", "ও", "ই"
    };

    static final class Snapshot {
        final HashMap<String, String> repairMap;
        final HashSet<String> canonicalTargets;

        Snapshot(HashMap<String, String> repairMap, HashSet<String> canonicalTargets) {
            this.repairMap = repairMap;
            this.canonicalTargets = canonicalTargets;
        }
    }

    private static volatile Snapshot snapshot;
    private static volatile boolean loading;
    private static volatile long lastLoadFailureMs;
    private static volatile CountDownLatch READY = new CountDownLatch(1);
    private static volatile long loadMs = -1L;
    private static final Object LOAD_LOCK = new Object();
    private static final ThreadLocal<Boolean> COLD_WAITED = new ThreadLocal<>();

    private GboardRamblerLoanRepair() {
    }

    /** Starts one-time background decompression &amp; indexing; never blocks and never throws. */
    public static void preload() {
        if (snapshot != null || loading) {
            return;
        }
        long failAt = lastLoadFailureMs;
        if (failAt != 0L) {
            long elapsed = System.currentTimeMillis() - failAt;
            if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                return;
            }
        }
        synchronized (GboardRamblerLoanRepair.class) {
            if (snapshot != null || loading) {
                return;
            }
            failAt = lastLoadFailureMs;
            if (failAt != 0L) {
                long elapsed = System.currentTimeMillis() - failAt;
                if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                    return;
                }
            }
            if (READY.getCount() == 0L) {
                READY = new CountDownLatch(1);
            }
            loading = true;
        }
        try {
            Thread t = new Thread(() -> {
                GboardRamblerScriptFix.setBackgroundThreadPrioritySafely();
                loadNow();
            }, "rambler-bn-loan-repair");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            synchronized (GboardRamblerLoanRepair.class) {
                loading = false;
                lastLoadFailureMs = System.currentTimeMillis();
                READY.countDown();
            }
        }
    }

    static void resetColdWaitForVoice() {
        COLD_WAITED.remove();
    }

    /**
     * Returns the loaded snapshot, waiting at most once per voice commit within the shared 150 ms
     * cold-start budget; non-voice callers stay strictly 0 ms non-blocking.
     */
    static Snapshot ensureSnapshotNonBlocking() {
        Snapshot s = snapshot;
        if (s != null) {
            return s;
        }
        preload();
        s = snapshot;
        if (s != null) {
            return s;
        }
        if (loading && GboardRamblerLoanSpell.inVoice()) {
            long remMs = GboardRamblerLoanSpell.remainingColdWaitMs();
            if (remMs > 0L && COLD_WAITED.get() != Boolean.TRUE) {
                COLD_WAITED.set(Boolean.TRUE);
                try {
                    CountDownLatch latch = READY;
                    latch.await(remMs, TimeUnit.MILLISECONDS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                s = snapshot;
            }
        } else if (!GboardRamblerLoanSpell.inVoice()) {
            COLD_WAITED.remove();
        }
        return s;
    }

    /** Deterministic blocking loader for JVM unit tests only (never call on UI/voice thread). */
    public static int loadBlockingForTesting() {
        loadNow();
        Snapshot s = snapshot;
        return s == null ? 0 : s.repairMap.size();
    }

    public static boolean isLoaded() {
        Snapshot s = snapshot;
        return s != null && !s.repairMap.isEmpty();
    }

    public static int entryCount() {
        Snapshot s = snapshot;
        return s != null ? s.repairMap.size() : GboardRamblerLoanRepairData.ENTRY_COUNT;
    }

    public static long getLoadMs() {
        return loadMs;
    }

    /**
     * O(1) check returning {@code true} if {@code word} is a canonical Bengali loanword target
     * emitted by this repair table, so {@link GboardRamblerBanglaLM} never reverts repaired
     * loanwords and {@link #repairWord(String)} remains strictly idempotent.
     */
    public static boolean isCanonicalLoanTarget(String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }
        Snapshot s = ensureSnapshotNonBlocking();
        if (s == null) {
            return false;
        }
        String norm = normalizeNfc(word);
        return s.canonicalTargets.contains(norm);
    }

    /**
     * Repairs a corrupted Bengali-script English loanword to its canonical Bangladeshi Bengali
     * spelling, or returns {@code null} if {@code word} should remain untouched.
     *
     * <p>Guarantees 0.00% false positives on valid Bengali words, curated loanwords, and canonical
     * targets, and strict idempotency ({@code repairWord(repairWord(x)) == null}).</p>
     */
    public static String repairWord(String word) {
        if (word == null || word.length() < 3 || word.length() > MAX_WORD_LEN) {
            return null;
        }
        Snapshot snap = ensureSnapshotNonBlocking();
        if (snap == null || snap.repairMap.isEmpty()) {
            return null;
        }
        String norm = normalizeNfc(word);
        if (norm.length() < 3) {
            return null;
        }
        if (snap.canonicalTargets.contains(norm)
                || GboardRamblerLoanSpell.isCuratedLoanOutput(norm)) {
            return null;
        }

        // Direct O(1) lookup (guarded against valid Bengali lexicon entries for 0.00% FP)
        String direct = snap.repairMap.get(norm);
        if (direct != null) {
            if (GboardRamblerBanglaLexicon.isValid(norm)) {
                return null;
            }
            return direct;
        }

        // Safe enclitic/case suffix-stripping fallback (e.g. পডকুস্তটা -> পডকাস্টটা, অ্যাকুরাতেটা -> অ্যাকিউরেটটা)
        boolean checkedWordValid = false;
        for (String suf : ENCLITIC_SUFFIXES) {
            if (norm.length() >= suf.length() + 3 && norm.endsWith(suf)) {
                String stem = norm.substring(0, norm.length() - suf.length());
                String fixedStem = snap.repairMap.get(stem);
                if (fixedStem == null || fixedStem.equals(stem)) {
                    continue;
                }
                if (!checkedWordValid) {
                    if (GboardRamblerBanglaLexicon.isValid(norm)) {
                        return null;
                    }
                    checkedWordValid = true;
                }
                if (GboardRamblerBanglaLexicon.isValid(stem)
                        || snap.canonicalTargets.contains(stem)
                        || GboardRamblerLoanSpell.isCuratedLoanOutput(stem)) {
                    continue;
                }
                if (GboardRamblerBanglaLexicon.isSuffixCompatible(fixedStem, suf)) {
                    return fixedStem + suf;
                }
            }
        }
        return null;
    }

    private static String normalizeNfc(String word) {
        return Normalizer.isNormalized(word, Normalizer.Form.NFC)
                ? word
                : Normalizer.normalize(word, Normalizer.Form.NFC);
    }

    static void loadQuietlyIfNeeded() {
        if (snapshot != null || loading) {
            return;
        }
        long failAt = lastLoadFailureMs;
        if (failAt != 0L) {
            long elapsed = System.currentTimeMillis() - failAt;
            if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                return;
            }
        }
        synchronized (GboardRamblerLoanRepair.class) {
            if (snapshot != null || loading) {
                return;
            }
            failAt = lastLoadFailureMs;
            if (failAt != 0L) {
                long elapsed = System.currentTimeMillis() - failAt;
                if (elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS) {
                    return;
                }
            }
            if (READY.getCount() == 0L) {
                READY = new CountDownLatch(1);
            }
            loading = true;
        }
        loadNow();
    }

    static void loadNow() {
        if (snapshot != null) {
            loading = false;
            READY.countDown();
            return;
        }
        synchronized (LOAD_LOCK) {
            if (snapshot != null) {
                READY.countDown();
                return;
            }
            long t0 = System.nanoTime();
            try {
                byte[] gz = GboardRamblerBanglaLexicon.decodeBase64Chunks(
                        GboardRamblerLoanRepairData.DATA_GZIP_BASE64_CHUNKS);
                byte[] raw = gunzipAll(gz);
                snapshot = decodeRblrV1(raw);
                loadMs = (System.nanoTime() - t0) / 1_000_000L;
                lastLoadFailureMs = 0L;
            } catch (Throwable ignored) {
                // Do not permanently cache a failed snapshot; allow retry after cooldown.
                lastLoadFailureMs = System.currentTimeMillis();
            } finally {
                loading = false;
                READY.countDown();
            }
        }
    }

    static Snapshot decodeRblrV1(byte[] raw) {
        if (raw == null || raw.length < RBLR_HEADER_BYTES
                || raw[0] != 'R' || raw[1] != 'B' || raw[2] != 'L' || raw[3] != 'R') {
            throw new IllegalStateException("Invalid RBLR header");
        }
        int version = u16(raw, 4);
        if (version != RBLR_VERSION) {
            throw new IllegalStateException("Unsupported RBLR version: " + version);
        }
        int flags = u16(raw, 6);
        if (flags != 0) {
            throw new IllegalStateException("Unsupported RBLR flags: " + flags);
        }
        int entryCount = s32(raw, 8);
        int payloadUtf8Len = s32(raw, 12);
        if (entryCount < 0 || payloadUtf8Len < 0
                || raw.length - RBLR_HEADER_BYTES != payloadUtf8Len) {
            throw new IllegalStateException("Corrupt RBLR payload bounds");
        }

        int mapCap = (int) (Math.max(entryCount, 16) / 0.75f) + 16;
        int setCap = (int) (Math.max(entryCount / 2, 16) / 0.75f) + 16;
        HashMap<String, String> repairMap = new HashMap<>(mapCap);
        HashSet<String> canonicalTargets = new HashSet<>(setCap);

        if (entryCount == 0) {
            if (payloadUtf8Len != 0) {
                throw new IllegalStateException("Non-empty payload for 0 RBLR entries");
            }
            return new Snapshot(repairMap, canonicalTargets);
        }

        String payload = new String(raw, RBLR_HEADER_BYTES, payloadUtf8Len, StandardCharsets.UTF_8);
        int len = payload.length();
        int lineStart = 0;
        int parsed = 0;
        while (lineStart <= len) {
            int nl = payload.indexOf('\n', lineStart);
            int lineEnd = nl < 0 ? len : nl;
            if (lineEnd > lineStart) {
                int tab = payload.indexOf('\t', lineStart);
                if (tab <= lineStart || tab + 1 >= lineEnd) {
                    throw new IllegalStateException("Malformed RBLR line at index " + parsed);
                }
                String bad = payload.substring(lineStart, tab);
                String canon = payload.substring(tab + 1, lineEnd);
                if (canon.indexOf('\t') >= 0) {
                    throw new IllegalStateException("Extra tab in RBLR line at index " + parsed);
                }
                repairMap.put(bad, canon);
                canonicalTargets.add(canon);
                parsed++;
            }
            if (nl < 0) {
                break;
            }
            lineStart = nl + 1;
        }
        if (parsed != entryCount) {
            throw new IllegalStateException("RBLR entry count mismatch: expected "
                    + entryCount + ", parsed " + parsed);
        }
        return new Snapshot(repairMap, canonicalTargets);
    }

    private static byte[] gunzipAll(byte[] gz) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream(32768);
        byte[] buf = new byte[8192];
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz))) {
            int n;
            while ((n = gis.read(buf)) >= 0) {
                if (n > 0) {
                    out.write(buf, 0, n);
                }
            }
        }
        return out.toByteArray();
    }

    private static int u16(byte[] b, int off) {
        return ((b[off] & 0xFF) << 8) | (b[off + 1] & 0xFF);
    }

    private static int s32(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }
}
