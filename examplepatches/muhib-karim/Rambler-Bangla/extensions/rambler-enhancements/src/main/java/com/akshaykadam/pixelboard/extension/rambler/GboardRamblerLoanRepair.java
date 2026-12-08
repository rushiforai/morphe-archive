package com.akshaykadam.pixelboard.extension.rambler;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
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

    private static final ThreadLocal<byte[]> UTF8_SCRATCH = new ThreadLocal<byte[]>() {
        @Override
        protected byte[] initialValue() {
            return new byte[256];
        }
    };

    /**
     * Compact flat UTF-8 open-addressing map ({@code String -> String}) with zero retained
     * {@code HashMap$Node} or per-entry {@code String} objects and zero allocations on lookup miss.
     */
    static final class CompactUtf8Map {
        private static final CompactUtf8Map EMPTY =
                new CompactUtf8Map(new byte[0], new int[] {0}, 0, new int[0]);

        final byte[] blob;
        final int[] offsets; // length = 2 * entryRecords + 1: key=[2i..2i+1), val=[2i+1..2i+2)
        final int count;
        final int[] hashTable;
        final int hashMask;

        CompactUtf8Map(byte[] blob, int[] offsets, int count, int[] hashTable) {
            this.blob = blob;
            this.offsets = offsets;
            this.count = count;
            this.hashTable = hashTable;
            this.hashMask = hashTable.length == 0 ? 0 : (hashTable.length - 1);
        }

        static CompactUtf8Map empty() {
            return EMPTY;
        }

        int size() {
            return count;
        }

        boolean isEmpty() {
            return count == 0;
        }

        String get(String key) {
            if (key == null || count == 0) {
                return null;
            }
            byte[] buf = encodeScratchUtf8(key);
            int keyLen = GboardRamblerBanglaLexicon.appendUtf8(buf, 0, key);
            int slot = fnv1a32Bytes(buf, 0, keyLen) & hashMask;
            int[] table = hashTable;
            int[] offs = offsets;
            byte[] b = blob;
            while (true) {
                int idx = table[slot];
                if (idx < 0) {
                    return null;
                }
                int offIdx = idx << 1;
                int kStart = offs[offIdx];
                int kEnd = offs[offIdx + 1];
                if (kEnd - kStart == keyLen && bytesEqual(b, kStart, buf, 0, keyLen)) {
                    int vEnd = offs[offIdx + 2];
                    return new String(b, kEnd, vEnd - kEnd, StandardCharsets.UTF_8);
                }
                slot = (slot + 1) & hashMask;
            }
        }

        CompactUtf8ValueSet buildValueSet() {
            if (count == 0) {
                return CompactUtf8ValueSet.empty();
            }
            int cap = tableCapacityFor(count);
            int[] valTable = new int[cap];
            Arrays.fill(valTable, -1);
            int mask = cap - 1;
            int unique = 0;
            byte[] b = blob;
            int[] offs = offsets;
            int[] srcTable = hashTable;
            for (int i = 0; i < srcTable.length; i++) {
                int idx = srcTable[i];
                if (idx < 0) {
                    continue;
                }
                int offIdx = idx << 1;
                int vStart = offs[offIdx + 1];
                int vLen = offs[offIdx + 2] - vStart;
                int slot = fnv1a32Bytes(b, vStart, vLen) & mask;
                while (true) {
                    int existing = valTable[slot];
                    if (existing < 0) {
                        valTable[slot] = idx;
                        unique++;
                        break;
                    }
                    int eOff = existing << 1;
                    int evStart = offs[eOff + 1];
                    int evLen = offs[eOff + 2] - evStart;
                    if (evLen == vLen && bytesEqual(b, evStart, b, vStart, vLen)) {
                        break;
                    }
                    slot = (slot + 1) & mask;
                }
            }
            return new CompactUtf8ValueSet(b, offs, valTable, unique);
        }

        static CompactUtf8Map fromTsvBytes(
                byte[] raw, int startOff, int length, int expectedEntries, boolean strict) {
            if (length == 0) {
                if (strict && expectedEntries != 0) {
                    throw new IllegalStateException(
                            "RBLR entry count mismatch: expected " + expectedEntries + ", parsed 0");
                }
                return EMPTY;
            }
            if (strict && expectedEntries == 0) {
                throw new IllegalStateException("Non-empty payload for 0 RBLR entries");
            }
            int est = Math.max(expectedEntries, 16);
            byte[] blob = new byte[Math.max(64, length)];
            int[] offsets = new int[est * 2 + 1];
            int blobPos = 0;
            int parsed = 0;
            int endOff = startOff + length;
            int lineStart = startOff;
            while (lineStart <= endOff) {
                int nl = -1;
                for (int i = lineStart; i < endOff; i++) {
                    if (raw[i] == '\n') {
                        nl = i;
                        break;
                    }
                }
                int lineEnd = nl < 0 ? endOff : nl;
                if (lineEnd > lineStart) {
                    int tab = -1;
                    for (int i = lineStart; i < lineEnd; i++) {
                        if (raw[i] == '\t') {
                            tab = i;
                            break;
                        }
                    }
                    if (tab <= lineStart || tab + 1 >= lineEnd) {
                        if (strict) {
                            throw new IllegalStateException("Malformed RBLR line at index " + parsed);
                        }
                    } else {
                        if (strict) {
                            for (int i = tab + 1; i < lineEnd; i++) {
                                if (raw[i] == '\t') {
                                    throw new IllegalStateException("Extra tab in RBLR line at index " + parsed);
                                }
                            }
                        }
                        int kLen = tab - lineStart;
                        int vLen = lineEnd - (tab + 1);
                        if ((parsed + 1) * 2 >= offsets.length) {
                            offsets = Arrays.copyOf(offsets, offsets.length * 2 + 2);
                        }
                        if (blobPos + kLen + vLen > blob.length) {
                            blob = Arrays.copyOf(blob, Math.max(blob.length * 2, blobPos + kLen + vLen + 256));
                        }
                        offsets[parsed << 1] = blobPos;
                        System.arraycopy(raw, lineStart, blob, blobPos, kLen);
                        blobPos += kLen;
                        offsets[(parsed << 1) + 1] = blobPos;
                        System.arraycopy(raw, tab + 1, blob, blobPos, vLen);
                        blobPos += vLen;
                        parsed++;
                    }
                }
                if (nl < 0) {
                    break;
                }
                lineStart = nl + 1;
            }
            if (strict && parsed != expectedEntries) {
                throw new IllegalStateException("RBLR entry count mismatch: expected "
                        + expectedEntries + ", parsed " + parsed);
            }
            offsets[parsed << 1] = blobPos;
            return finalizeTable(blob, blobPos, offsets, parsed);
        }

        static CompactUtf8Map fromGzipTsvChunks(String[] base64Chunks, int initEntries, int initBytes)
                throws Exception {
            byte[] gz = GboardRamblerBanglaLexicon.decodeBase64Chunks(base64Chunks);
            byte[] blob = new byte[Math.max(1024, initBytes)];
            int[] offsets = new int[Math.max(32, initEntries) * 2 + 1];
            int blobPos = 0;
            int parsed = 0;

            byte[] ioBuf = new byte[16384];
            byte[] lineBuf = new byte[256];
            int lineLen = 0;
            try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(gz), 16384)) {
                int n;
                while ((n = gis.read(ioBuf)) >= 0) {
                    for (int i = 0; i < n; i++) {
                        byte b = ioBuf[i];
                        if (b == '\n') {
                            int effLen = (lineLen > 0 && lineBuf[lineLen - 1] == '\r') ? (lineLen - 1) : lineLen;
                            if (effLen > 0) {
                                int tab = -1;
                                for (int j = 0; j < effLen; j++) {
                                    if (lineBuf[j] == '\t') {
                                        tab = j;
                                        break;
                                    }
                                }
                                if (tab > 0 && tab + 1 < effLen) {
                                    int kLen = tab;
                                    int vLen = effLen - tab - 1;
                                    if ((parsed + 1) * 2 >= offsets.length) {
                                        offsets = Arrays.copyOf(offsets, offsets.length * 2 + 2);
                                    }
                                    if (blobPos + kLen + vLen > blob.length) {
                                        blob = Arrays.copyOf(blob, Math.max(blob.length * 2, blobPos + kLen + vLen + 4096));
                                    }
                                    offsets[parsed << 1] = blobPos;
                                    System.arraycopy(lineBuf, 0, blob, blobPos, kLen);
                                    blobPos += kLen;
                                    offsets[(parsed << 1) + 1] = blobPos;
                                    System.arraycopy(lineBuf, tab + 1, blob, blobPos, vLen);
                                    blobPos += vLen;
                                    parsed++;
                                }
                            }
                            lineLen = 0;
                        } else {
                            if (lineLen == lineBuf.length) {
                                lineBuf = Arrays.copyOf(lineBuf, lineBuf.length * 2);
                            }
                            lineBuf[lineLen++] = b;
                        }
                    }
                }
            }
            if (lineLen > 0) {
                int effLen = lineBuf[lineLen - 1] == '\r' ? (lineLen - 1) : lineLen;
                int tab = -1;
                for (int j = 0; j < effLen; j++) {
                    if (lineBuf[j] == '\t') {
                        tab = j;
                        break;
                    }
                }
                if (tab > 0 && tab + 1 < effLen) {
                    int kLen = tab;
                    int vLen = effLen - tab - 1;
                    if ((parsed + 1) * 2 >= offsets.length) {
                        offsets = Arrays.copyOf(offsets, offsets.length * 2 + 2);
                    }
                    if (blobPos + kLen + vLen > blob.length) {
                        blob = Arrays.copyOf(blob, blobPos + kLen + vLen);
                    }
                    offsets[parsed << 1] = blobPos;
                    System.arraycopy(lineBuf, 0, blob, blobPos, kLen);
                    blobPos += kLen;
                    offsets[(parsed << 1) + 1] = blobPos;
                    System.arraycopy(lineBuf, tab + 1, blob, blobPos, vLen);
                    blobPos += vLen;
                    parsed++;
                }
            }
            offsets[parsed << 1] = blobPos;
            return finalizeTable(blob, blobPos, offsets, parsed);
        }

        private static CompactUtf8Map finalizeTable(byte[] blob, int blobPos, int[] offsets, int parsed) {
            if (parsed == 0) {
                return EMPTY;
            }
            byte[] trimmedBlob = blobPos == blob.length ? blob : Arrays.copyOf(blob, blobPos);
            int[] trimmedOffsets = (parsed * 2 + 1) == offsets.length
                    ? offsets
                    : Arrays.copyOf(offsets, parsed * 2 + 1);
            int cap = tableCapacityFor(parsed);
            int[] table = new int[cap];
            Arrays.fill(table, -1);
            int mask = cap - 1;
            int unique = 0;
            for (int i = 0; i < parsed; i++) {
                int kStart = trimmedOffsets[i << 1];
                int kLen = trimmedOffsets[(i << 1) + 1] - kStart;
                int slot = fnv1a32Bytes(trimmedBlob, kStart, kLen) & mask;
                while (true) {
                    int existing = table[slot];
                    if (existing < 0) {
                        table[slot] = i;
                        unique++;
                        break;
                    }
                    int ekStart = trimmedOffsets[existing << 1];
                    int ekLen = trimmedOffsets[(existing << 1) + 1] - ekStart;
                    if (ekLen == kLen && bytesEqual(trimmedBlob, ekStart, trimmedBlob, kStart, kLen)) {
                        table[slot] = i; // latest value wins, matching HashMap.put
                        break;
                    }
                    slot = (slot + 1) & mask;
                }
            }
            return new CompactUtf8Map(trimmedBlob, trimmedOffsets, unique, table);
        }
    }

    /**
     * Zero-allocation UTF-8 value membership set sharing the backing {@code byte[]} and
     * {@code int[]} offsets of a {@link CompactUtf8Map}.
     */
    static final class CompactUtf8ValueSet {
        private static final CompactUtf8ValueSet EMPTY =
                new CompactUtf8ValueSet(new byte[0], new int[] {0}, new int[0], 0);

        final byte[] blob;
        final int[] offsets;
        final int[] hashTable;
        final int hashMask;
        final int count;

        CompactUtf8ValueSet(byte[] blob, int[] offsets, int[] hashTable, int count) {
            this.blob = blob;
            this.offsets = offsets;
            this.hashTable = hashTable;
            this.hashMask = hashTable.length == 0 ? 0 : (hashTable.length - 1);
            this.count = count;
        }

        static CompactUtf8ValueSet empty() {
            return EMPTY;
        }

        int size() {
            return count;
        }

        boolean isEmpty() {
            return count == 0;
        }

        boolean contains(String val) {
            if (val == null || count == 0) {
                return false;
            }
            byte[] buf = encodeScratchUtf8(val);
            int vLen = GboardRamblerBanglaLexicon.appendUtf8(buf, 0, val);
            int slot = fnv1a32Bytes(buf, 0, vLen) & hashMask;
            int[] table = hashTable;
            int[] offs = offsets;
            byte[] b = blob;
            while (true) {
                int idx = table[slot];
                if (idx < 0) {
                    return false;
                }
                int offIdx = idx << 1;
                int vStart = offs[offIdx + 1];
                int vEnd = offs[offIdx + 2];
                if (vEnd - vStart == vLen && bytesEqual(b, vStart, buf, 0, vLen)) {
                    return true;
                }
                slot = (slot + 1) & hashMask;
            }
        }
    }

    private static byte[] encodeScratchUtf8(String s) {
        int maxBytes = s.length() * 3 + 4;
        byte[] buf = UTF8_SCRATCH.get();
        if (buf.length < maxBytes) {
            buf = new byte[maxBytes];
        }
        return buf;
    }

    static int tableCapacityFor(int count) {
        int min = Math.max(16, count * 2);
        int cap = 16;
        while (cap < min && cap < (1 << 30)) {
            cap <<= 1;
        }
        return cap;
    }

    static int fnv1a32Bytes(byte[] b, int off, int len) {
        int h = 0x811c9dc5;
        int end = off + len;
        for (int i = off; i < end; i++) {
            h ^= (b[i] & 0xFF);
            h *= 0x01000193;
        }
        return h;
    }

    static boolean bytesEqual(byte[] a, int aOff, byte[] b, int bOff, int len) {
        for (int i = 0; i < len; i++) {
            if (a[aOff + i] != b[bOff + i]) {
                return false;
            }
        }
        return true;
    }

    static final class Snapshot {
        final CompactUtf8Map repairMap;
        final CompactUtf8ValueSet canonicalTargets;

        Snapshot(CompactUtf8Map repairMap, CompactUtf8ValueSet canonicalTargets) {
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
        int len = word.length();
        boolean needsNfcCheck = false;
        for (int i = 0; i < len; i++) {
            char c = word.charAt(i);
            if (c < 0x80) {
                continue;
            }
            if (c == '\u09dc' || c == '\u09dd' || c == '\u09df' || c == '\u09bc'
                    || c == '\u09d7'
                    || (c == '\u09be' && i > 0 && word.charAt(i - 1) == '\u09c7')
                    || c < '\u0980' || c > '\u09ff') {
                needsNfcCheck = true;
                break;
            }
        }
        if (!needsNfcCheck) {
            return word;
        }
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

        if (entryCount == 0) {
            if (payloadUtf8Len != 0) {
                throw new IllegalStateException("Non-empty payload for 0 RBLR entries");
            }
            return new Snapshot(CompactUtf8Map.empty(), CompactUtf8ValueSet.empty());
        }

        CompactUtf8Map repairMap = CompactUtf8Map.fromTsvBytes(
                raw, RBLR_HEADER_BYTES, payloadUtf8Len, entryCount, true);
        CompactUtf8ValueSet canonicalTargets = repairMap.buildValueSet();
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
