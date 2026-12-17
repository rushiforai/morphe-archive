package com.akshaykadam.pixelboard.extension.rambler;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

/**
 * Tier 3A offline Bengali-script English loanword repair engine ({@code RBLR v1}).
 * Strict 0.00% FP on valid Bengali words and strict idempotency ({@code f(f(x)) == f(x)}).
 */
public final class GboardRamblerLoanRepair {
    private static final int RBLR_HEADER_BYTES = 16;
    private static final int RBLR_VERSION = 1;
    private static final int MAX_WORD_LEN = 64;
    private static final long LOAD_RETRY_COOLDOWN_MS = 5000L;

    private static final String[] ENCLITIC_SUFFIXES = {
        "গুলোতে", "গুলোকে", "গুলোর", "গুলো", "গুলা",
        "টাকে", "টাতে", "টার", "টির", "টায়", "টাও", "টাই",
        "টা", "টি", "ের", "কে", "তে", "র", "ও", "ই"
    };

    private static final ThreadLocal<byte[]> UTF8_SCRATCH = ThreadLocal.withInitial(() -> new byte[256]);

    /** Compact flat UTF-8 open-addressing map ({@code String -> String}) with zero per-entry String heap bloat. */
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

        static CompactUtf8Map empty() { return EMPTY; }
        int size() { return count; }
        boolean isEmpty() { return count == 0; }

        String get(String key) {
            if (key == null || count == 0) return null;
            byte[] buf = encodeScratchUtf8(key);
            int keyLen = GboardRamblerPayloadCodec.appendUtf8(buf, 0, key);
            int slot = fnv1a32Bytes(buf, 0, keyLen) & hashMask;
            while (true) {
                int idx = hashTable[slot];
                if (idx < 0) return null;
                int offIdx = idx << 1;
                int kStart = offsets[offIdx], kEnd = offsets[offIdx + 1];
                if (kEnd - kStart == keyLen && bytesEqual(blob, kStart, buf, 0, keyLen)) {
                    return new String(blob, kEnd, offsets[offIdx + 2] - kEnd, StandardCharsets.UTF_8);
                }
                slot = (slot + 1) & hashMask;
            }
        }

        CompactUtf8ValueSet buildValueSet() {
            if (count == 0) return CompactUtf8ValueSet.empty();
            int cap = tableCapacityFor(count), mask = cap - 1, unique = 0;
            int[] valTable = new int[cap];
            Arrays.fill(valTable, -1);
            for (int idx : hashTable) {
                if (idx < 0) continue;
                int offIdx = idx << 1;
                int vStart = offsets[offIdx + 1], vLen = offsets[offIdx + 2] - vStart;
                int slot = fnv1a32Bytes(blob, vStart, vLen) & mask;
                while (true) {
                    int existing = valTable[slot];
                    if (existing < 0) { valTable[slot] = idx; unique++; break; }
                    int eOff = existing << 1;
                    int evStart = offsets[eOff + 1];
                    if (offsets[eOff + 2] - evStart == vLen && bytesEqual(blob, evStart, blob, vStart, vLen)) break;
                    slot = (slot + 1) & mask;
                }
            }
            return new CompactUtf8ValueSet(blob, offsets, valTable, unique);
        }

        private static final class TsvAcc {
            byte[] blob;
            int[] offsets;
            int blobPos, parsed;

            TsvAcc(int estEntries, int estBytes) {
                blob = new byte[Math.max(64, estBytes)];
                offsets = new int[Math.max(16, estEntries) * 2 + 1];
            }

            void acceptLine(byte[] src, int lineStart, int lineEnd, boolean strict) {
                if (lineEnd <= lineStart) return;
                int tab = -1;
                for (int i = lineStart; i < lineEnd; i++) {
                    if (src[i] == '\t') { tab = i; break; }
                }
                if (tab <= lineStart || tab + 1 >= lineEnd) {
                    if (strict) throw new IllegalStateException("Malformed RBLR line at index " + parsed);
                    return;
                }
                if (strict) {
                    for (int i = tab + 1; i < lineEnd; i++) {
                        if (src[i] == '\t') throw new IllegalStateException("Extra tab in RBLR line at index " + parsed);
                    }
                }
                int kLen = tab - lineStart, vLen = lineEnd - (tab + 1);
                if ((parsed + 1) * 2 >= offsets.length) offsets = Arrays.copyOf(offsets, offsets.length * 2 + 2);
                if (blobPos + kLen + vLen > blob.length) {
                    blob = Arrays.copyOf(blob, Math.max(blob.length * 2, blobPos + kLen + vLen + 256));
                }
                offsets[parsed << 1] = blobPos;
                System.arraycopy(src, lineStart, blob, blobPos, kLen);
                blobPos += kLen;
                offsets[(parsed << 1) + 1] = blobPos;
                System.arraycopy(src, tab + 1, blob, blobPos, vLen);
                blobPos += vLen;
                parsed++;
            }

            CompactUtf8Map finish() {
                offsets[parsed << 1] = blobPos;
                return finalizeTable(blob, blobPos, offsets, parsed);
            }
        }

        static CompactUtf8Map fromTsvBytes(byte[] raw, int startOff, int length, int expectedEntries, boolean strict) {
            if (length == 0) {
                if (strict && expectedEntries != 0) {
                    throw new IllegalStateException("RBLR entry count mismatch: expected " + expectedEntries + ", parsed 0");
                }
                return EMPTY;
            }
            if (strict && expectedEntries == 0) throw new IllegalStateException("Non-empty payload for 0 RBLR entries");
            TsvAcc acc = new TsvAcc(expectedEntries, length);
            int endOff = startOff + length, lineStart = startOff;
            while (lineStart <= endOff) {
                int nl = -1;
                for (int i = lineStart; i < endOff; i++) if (raw[i] == '\n') { nl = i; break; }
                acc.acceptLine(raw, lineStart, nl < 0 ? endOff : nl, strict);
                if (nl < 0) break;
                lineStart = nl + 1;
            }
            if (strict && acc.parsed != expectedEntries) {
                throw new IllegalStateException("RBLR entry count mismatch: expected " + expectedEntries + ", parsed " + acc.parsed);
            }
            return acc.finish();
        }

        static CompactUtf8Map fromGzipTsvChunks(String[] base64Chunks, int initEntries, int initBytes) throws Exception {
            try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzip(base64Chunks, 16384)) {
                return fromGzipTsvStream(gis, initEntries, initBytes);
            }
        }

        static CompactUtf8Map fromGzipTsvAsset(String assetName, int initEntries, int initBytes) throws Exception {
            try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzipAsset(assetName, 16384)) {
                return fromGzipTsvStream(gis, initEntries, initBytes);
            }
        }

        private static CompactUtf8Map fromGzipTsvStream(GZIPInputStream gis, int initEntries, int initBytes) throws Exception {
            TsvAcc acc = new TsvAcc(Math.max(32, initEntries), Math.max(1024, initBytes));
            byte[] ioBuf = new byte[16384], lineBuf = new byte[256];
            int lineLen = 0;
            for (int n; (n = gis.read(ioBuf)) >= 0; ) {
                for (int i = 0; i < n; i++) {
                    byte b = ioBuf[i];
                    if (b == '\n') {
                        int effLen = (lineLen > 0 && lineBuf[lineLen - 1] == '\r') ? (lineLen - 1) : lineLen;
                        acc.acceptLine(lineBuf, 0, effLen, false);
                        lineLen = 0;
                    } else {
                        if (lineLen == lineBuf.length) lineBuf = Arrays.copyOf(lineBuf, lineBuf.length * 2);
                        lineBuf[lineLen++] = b;
                    }
                }
            }
            if (lineLen > 0) {
                int effLen = lineBuf[lineLen - 1] == '\r' ? (lineLen - 1) : lineLen;
                acc.acceptLine(lineBuf, 0, effLen, false);
            }
            return acc.finish();
        }

        private static CompactUtf8Map finalizeTable(byte[] blob, int blobPos, int[] offsets, int parsed) {
            if (parsed == 0) return EMPTY;
            byte[] trimmedBlob = blobPos == blob.length ? blob : Arrays.copyOf(blob, blobPos);
            int[] trimmedOffsets = (parsed * 2 + 1) == offsets.length ? offsets : Arrays.copyOf(offsets, parsed * 2 + 1);
            int cap = tableCapacityFor(parsed), mask = cap - 1, unique = 0;
            int[] table = new int[cap];
            Arrays.fill(table, -1);
            for (int i = 0; i < parsed; i++) {
                int kStart = trimmedOffsets[i << 1], kLen = trimmedOffsets[(i << 1) + 1] - kStart;
                int slot = fnv1a32Bytes(trimmedBlob, kStart, kLen) & mask;
                while (true) {
                    int existing = table[slot];
                    if (existing < 0) { table[slot] = i; unique++; break; }
                    int ekStart = trimmedOffsets[existing << 1];
                    if (trimmedOffsets[(existing << 1) + 1] - ekStart == kLen
                            && bytesEqual(trimmedBlob, ekStart, trimmedBlob, kStart, kLen)) {
                        table[slot] = i; // latest value wins, matching HashMap.put
                        break;
                    }
                    slot = (slot + 1) & mask;
                }
            }
            return new CompactUtf8Map(trimmedBlob, trimmedOffsets, unique, table);
        }
    }

    /** Zero-allocation UTF-8 value membership set sharing the backing blob/offsets of a {@link CompactUtf8Map}. */
    static final class CompactUtf8ValueSet {
        private static final CompactUtf8ValueSet EMPTY =
                new CompactUtf8ValueSet(new byte[0], new int[] {0}, new int[0], 0);

        final byte[] blob;
        final int[] offsets, hashTable;
        final int hashMask, count;

        CompactUtf8ValueSet(byte[] blob, int[] offsets, int[] hashTable, int count) {
            this.blob = blob;
            this.offsets = offsets;
            this.hashTable = hashTable;
            this.hashMask = hashTable.length == 0 ? 0 : (hashTable.length - 1);
            this.count = count;
        }

        static CompactUtf8ValueSet empty() { return EMPTY; }
        int size() { return count; }
        boolean isEmpty() { return count == 0; }

        boolean contains(String val) {
            if (val == null || count == 0) return false;
            byte[] buf = encodeScratchUtf8(val);
            int vLen = GboardRamblerPayloadCodec.appendUtf8(buf, 0, val);
            int slot = fnv1a32Bytes(buf, 0, vLen) & hashMask;
            while (true) {
                int idx = hashTable[slot];
                if (idx < 0) return false;
                int offIdx = idx << 1;
                int vStart = offsets[offIdx + 1];
                if (offsets[offIdx + 2] - vStart == vLen && bytesEqual(blob, vStart, buf, 0, vLen)) return true;
                slot = (slot + 1) & hashMask;
            }
        }
    }

    private static byte[] encodeScratchUtf8(String s) {
        int maxBytes = s.length() * 3 + 4;
        byte[] buf = UTF8_SCRATCH.get();
        return buf.length < maxBytes ? new byte[maxBytes] : buf;
    }

    static int tableCapacityFor(int count) {
        int min = Math.max(16, count * 2), cap = 16;
        while (cap < min && cap < (1 << 30)) cap <<= 1;
        return cap;
    }

    static int fnv1a32Bytes(byte[] b, int off, int len) {
        int h = 0x811c9dc5;
        for (int i = off, end = off + len; i < end; i++) h = (h ^ (b[i] & 0xFF)) * 0x01000193;
        return h;
    }

    static boolean bytesEqual(byte[] a, int aOff, byte[] b, int bOff, int len) {
        for (int i = 0; i < len; i++) if (a[aOff + i] != b[bOff + i]) return false;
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

    private GboardRamblerLoanRepair() {}

    private static boolean inFailureCooldown() {
        long failAt = lastLoadFailureMs;
        if (failAt == 0L) return false;
        long elapsed = System.currentTimeMillis() - failAt;
        return elapsed >= 0L && elapsed < LOAD_RETRY_COOLDOWN_MS;
    }

    private static boolean tryBeginLoad() {
        if (snapshot != null || loading || inFailureCooldown()) return false;
        synchronized (GboardRamblerLoanRepair.class) {
            if (snapshot != null || loading || inFailureCooldown()) return false;
            if (READY.getCount() == 0L) READY = new CountDownLatch(1);
            loading = true;
            return true;
        }
    }

    public static void preload() {
        if (!tryBeginLoad()) return;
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

    static void resetColdWaitForVoice() { COLD_WAITED.remove(); }

    static Snapshot ensureSnapshotNonBlocking() {
        Snapshot s = snapshot;
        if (s != null) return s;
        preload();
        if ((s = snapshot) != null) return s;
        if (loading && GboardRamblerLoanSpell.inVoice()) {
            long remMs = GboardRamblerLoanSpell.remainingColdWaitMs();
            if (remMs > 0L && COLD_WAITED.get() != Boolean.TRUE) {
                COLD_WAITED.set(Boolean.TRUE);
                try {
                    READY.await(remMs, TimeUnit.MILLISECONDS);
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

    public static int loadBlockingForTesting() {
        loadNow();
        Snapshot s = snapshot;
        return s == null ? 0 : s.repairMap.size();
    }

    public static boolean isLoaded() { Snapshot s = snapshot; return s != null && !s.repairMap.isEmpty(); }
    public static int entryCount() { Snapshot s = snapshot; return s != null ? s.repairMap.size() : GboardRamblerLoanRepairData.ENTRY_COUNT; }
    public static long getLoadMs() { return loadMs; }

    public static boolean isCanonicalLoanTarget(String word) {
        if (word == null || word.isEmpty()) return false;
        Snapshot s = ensureSnapshotNonBlocking();
        return s != null && s.canonicalTargets.contains(normalizeNfc(word));
    }

    public static String repairWord(String word) {
        if (word == null || word.length() < 3 || word.length() > MAX_WORD_LEN) return null;
        Snapshot snap = ensureSnapshotNonBlocking();
        if (snap == null || snap.repairMap.isEmpty()) return null;
        String norm = normalizeNfc(word);
        if (norm.length() < 3 || snap.canonicalTargets.contains(norm)
                || GboardRamblerLoanSpell.isCuratedLoanOutput(norm)) return null;

        String direct = snap.repairMap.get(norm);
        if (direct != null) return GboardRamblerBanglaLexicon.isValid(norm) ? null : direct;

        boolean checkedWordValid = false;
        for (String suf : ENCLITIC_SUFFIXES) {
            if (norm.length() < suf.length() + 3 || !norm.endsWith(suf)) continue;
            String stem = norm.substring(0, norm.length() - suf.length());
            String fixedStem = snap.repairMap.get(stem);
            if (fixedStem == null || fixedStem.equals(stem)) continue;
            if (!checkedWordValid) {
                if (GboardRamblerBanglaLexicon.isValid(norm)) return null;
                checkedWordValid = true;
            }
            if (GboardRamblerBanglaLexicon.isValid(stem) || snap.canonicalTargets.contains(stem)
                    || GboardRamblerLoanSpell.isCuratedLoanOutput(stem)) continue;
            if (GboardRamblerBanglaLexicon.isSuffixCompatible(fixedStem, suf)) return fixedStem + suf;
        }
        return null;
    }

    private static String normalizeNfc(String word) {
        boolean needsNfcCheck = false;
        for (int i = 0, len = word.length(); i < len; i++) {
            char c = word.charAt(i);
            if (c < 0x80) continue;
            if (c == '\u09dc' || c == '\u09dd' || c == '\u09df' || c == '\u09bc' || c == '\u09d7'
                    || (c == '\u09be' && i > 0 && word.charAt(i - 1) == '\u09c7')
                    || !GboardRamblerPayloadCodec.isBengali(c)) {
                needsNfcCheck = true;
                break;
            }
        }
        if (!needsNfcCheck) return word;
        return Normalizer.isNormalized(word, Normalizer.Form.NFC) ? word : Normalizer.normalize(word, Normalizer.Form.NFC);
    }

    static void loadQuietlyIfNeeded() {
        if (tryBeginLoad()) loadNow();
    }

    static void loadNow() {
        if (snapshot != null) { loading = false; READY.countDown(); return; }
        synchronized (LOAD_LOCK) {
            if (snapshot != null) { READY.countDown(); return; }
            long t0 = System.nanoTime();
            try {
                byte[] raw = GboardRamblerPayloadCodec.gunzipAssetAll(
                        GboardRamblerLoanRepairData.assetName(), 980_000);
                snapshot = decodeRblrV1(raw);
                loadMs = (System.nanoTime() - t0) / 1_000_000L;
                lastLoadFailureMs = 0L;
            } catch (Throwable ignored) {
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
        int version = GboardRamblerPayloadCodec.u16(raw, 4);
        if (version != RBLR_VERSION) throw new IllegalStateException("Unsupported RBLR version: " + version);
        int flags = GboardRamblerPayloadCodec.u16(raw, 6);
        if (flags != 0) throw new IllegalStateException("Unsupported RBLR flags: " + flags);
        int entryCount = GboardRamblerPayloadCodec.s32(raw, 8);
        int payloadUtf8Len = GboardRamblerPayloadCodec.s32(raw, 12);
        if (entryCount < 0 || payloadUtf8Len < 0 || raw.length - RBLR_HEADER_BYTES != payloadUtf8Len) {
            throw new IllegalStateException("Corrupt RBLR payload bounds");
        }
        if (entryCount == 0) {
            if (payloadUtf8Len != 0) throw new IllegalStateException("Non-empty payload for 0 RBLR entries");
            return new Snapshot(CompactUtf8Map.empty(), CompactUtf8ValueSet.empty());
        }
        CompactUtf8Map repairMap = CompactUtf8Map.fromTsvBytes(raw, RBLR_HEADER_BYTES, payloadUtf8Len, entryCount, true);
        return new Snapshot(repairMap, repairMap.buildValueSet());
    }
}
