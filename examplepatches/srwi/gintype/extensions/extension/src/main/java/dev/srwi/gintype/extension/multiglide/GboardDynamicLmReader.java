package dev.srwi.gintype.extension.multiglide;

import android.content.Context;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads learned words and bigrams from Gboard's Delight5 dynamic language models
 * ({@code USER_HISTORY}, {@code PERSONAL_DICTIONARY}, {@code CONTACTS}) via Gboard's
 * {@code DynamicLm} native JNI methods using raw protobuf wire format.
 *
 * <p>To avoid unloading or contending with Gboard's live Delight5 decoder, every dynamic LM
 * file is copied to a private temporary file in {@code cacheDir} before opening and iterating.
 */
public final class GboardDynamicLmReader {

    private static final String TAG = "GboardMultiGlideDict";
    private static final String DYNAMIC_LM_CLASS =
            "com.google.android.keyboard.client.delight5.DynamicLm";

    /** LanguageModelDescriptor.Type enum values from Gboard Delight5. */
    public static final int LM_TYPE_MAIN = 1;
    public static final int LM_TYPE_CONTACTS = 2;
    public static final int LM_TYPE_USER_HISTORY = 3;
    public static final int LM_TYPE_PERSONAL_DICTIONARY = 4;

    private static final long MAX_DYNAMIC_LM_FILE_BYTES = 16L * 1024L * 1024L;
    private static final int MAX_ITERATIONS = 50_000;
    private static final int MAX_ENTRIES = 25_000;
    private static final int MAX_WORD_LEN = 48;
    private static final int[] CANDIDATE_TOKEN_FIELDS = new int[] { 2, 3, 4, 5 };
    private static volatile int discoveredTokenField = -1;

    private static final Object REFLECTION_LOCK = new Object();
    private static volatile boolean reflectionProbed = false;
    private static volatile Method openDynamicLmNativeMethod;
    private static volatile Method iterateOverDynamicLmNativeMethod;
    private static volatile Method closeDynamicLmNativeMethod;

    public static final class NgramEntry {
        public final String word;
        public final String context;
        public final int count;
        public final long timestamp;

        public NgramEntry(String word, String context, int count, long timestamp) {
            this.word = word;
            this.context = context != null ? context : "";
            this.count = count;
            this.timestamp = timestamp;
        }
    }

    public static final class DynamicLmEntries {
        public final List<NgramEntry> entries;

        public DynamicLmEntries(List<NgramEntry> entries) {
            this.entries = entries;
        }
    }

    interface NativeBridge {
        boolean open(byte[] descriptorBytes) throws Exception;
        byte[] iterate(byte[] requestBytes) throws Exception;
        void close(byte[] descriptorBytes) throws Exception;
    }

    private GboardDynamicLmReader() {}

    /**
     * Copies {@code lmFile} to a private temporary file in {@code cacheDir} and iterates all
     * learned n-grams using Gboard's native {@code DynamicLm} JNI bridge.
     */
    public static DynamicLmEntries read(
            Context context,
            File lmFile,
            int lmType,
            String language,
            String country
    ) {
        if (context == null || lmFile == null || !lmFile.isFile()) {
            return new DynamicLmEntries(java.util.Collections.emptyList());
        }
        long length = lmFile.length();
        if (length <= 0L || length > MAX_DYNAMIC_LM_FILE_BYTES) {
            return new DynamicLmEntries(java.util.Collections.emptyList());
        }
        NativeBridge bridge = resolveNativeBridge(context);
        if (bridge == null) {
            return new DynamicLmEntries(java.util.Collections.emptyList());
        }

        File tempCopy = null;
        try {
            File cacheDir = context.getCacheDir();
            if (cacheDir == null || (!cacheDir.isDirectory() && !cacheDir.mkdirs())) {
                return new DynamicLmEntries(java.util.Collections.emptyList());
            }
            tempCopy = File.createTempFile("mg_dynlm_", ".tmp", cacheDir);
            copyFile(lmFile, tempCopy);
            return readWithBridge(bridge, tempCopy.getAbsolutePath(), lmType, language, country);
        } catch (Throwable t) {
            Log.w(TAG, "Dynamic LM read failed for " + lmFile.getName() + ": " + t.getMessage());
            return new DynamicLmEntries(java.util.Collections.emptyList());
        } finally {
            if (tempCopy != null) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    tempCopy.delete();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    static DynamicLmEntries readWithBridge(
            NativeBridge bridge,
            String filePath,
            int lmType,
            String language,
            String country
    ) {
        List<NgramEntry> entries = new ArrayList<>();
        byte[] descriptorBytes = encodeLanguageModelDescriptor(lmType, filePath, language, country);
        boolean opened = false;
        int iters = 0;
        String firstRespSummary = "";
        int usedTokenField = discoveredTokenField;
        try {
            opened = bridge.open(descriptorBytes);
            if (!opened) {
                if (isDebugLoggable()) {
                    safeLogDebug("DynamicLm open returned false (type=" + lmType + ", file=" + filePath + ")");
                }
                return new DynamicLmEntries(entries);
            }

            // First iteration (no token).
            byte[] firstReq = encodeIterateRequest(descriptorBytes, null, 2);
            byte[] firstResp = bridge.iterate(firstReq);
            if (firstResp == null || firstResp.length == 0) {
                return new DynamicLmEntries(entries);
            }
            iters = 1;
            if (isDebugLoggable()) {
                firstRespSummary = summarizeWireFields(firstResp);
            }
            ParsedIterateResponse parsed = parseIterateResponse(firstResp);
            collectValidEntries(parsed.entries, entries);
            byte[] token = parsed.nextToken;

            while (token != null && token.length > 0
                    && iters < MAX_ITERATIONS && entries.size() < MAX_ENTRIES) {
                if (usedTokenField > 0) {
                    byte[] nextResp = bridge.iterate(
                            encodeIterateRequest(descriptorBytes, token, usedTokenField));
                    iters++;
                    if (nextResp == null || nextResp.length == 0) {
                        break;
                    }
                    ParsedIterateResponse nextParsed = parseIterateResponse(nextResp);
                    if (Arrays.equals(token, nextParsed.nextToken)) {
                        break;
                    }
                    collectValidEntries(nextParsed.entries, entries);
                    token = nextParsed.nextToken;
                } else {
                    // Auto-discover the protobuf field number of `token` in IterateOverDynamicLmRequest.
                    ParsedIterateResponse advanced = null;
                    for (int candidateField : CANDIDATE_TOKEN_FIELDS) {
                        byte[] probeResp = bridge.iterate(
                                encodeIterateRequest(descriptorBytes, token, candidateField));
                        iters++;
                        if (probeResp == null || probeResp.length == 0) {
                            usedTokenField = candidateField;
                            discoveredTokenField = candidateField;
                            advanced = new ParsedIterateResponse(
                                    java.util.Collections.emptyList(), null);
                            break;
                        }
                        ParsedIterateResponse probeParsed = parseIterateResponse(probeResp);
                        if (!Arrays.equals(token, probeParsed.nextToken)) {
                            usedTokenField = candidateField;
                            discoveredTokenField = candidateField;
                            advanced = probeParsed;
                            break;
                        }
                    }
                    if (advanced == null) {
                        break;
                    }
                    collectValidEntries(advanced.entries, entries);
                    token = advanced.nextToken;
                }
            }
            if (isDebugLoggable()) {
                StringBuilder sample = new StringBuilder();
                int limit = Math.min(8, entries.size());
                for (int i = 0; i < limit; i++) {
                    if (i > 0) sample.append(',');
                    NgramEntry e = entries.get(i);
                    sample.append(e.word).append(':').append(e.count);
                }
                safeLogDebug("DynamicLm read (type=" + lmType + ", tokenField=" + usedTokenField
                        + ", iters=" + iters
                        + ", validEntries=" + entries.size()
                        + ", firstResp=" + firstRespSummary
                        + ", sample=[" + sample + "])");
            }
        } catch (Throwable t) {
            safeLogWarn("Dynamic LM iteration error (type=" + lmType + "): " + t.getMessage());
        } finally {
            if (opened) {
                try {
                    bridge.close(descriptorBytes);
                } catch (Throwable ignored) {
                }
            }
        }
        return new DynamicLmEntries(entries);
    }

    /**
     * Merges learned dynamic LM entries into {@code trie} and {@code bigrams}.
     * Returns the number of unigram words inserted/boosted.
     */
    public static int mergeIntoPack(
            DynamicLmEntries dynamicEntries,
            MultiGlideTrie trie,
            MultiGlideBigramTable bigrams,
            String lang,
            boolean hasDedicatedUmlauts
    ) {
        if (dynamicEntries == null || dynamicEntries.entries.isEmpty() || trie == null) {
            return 0;
        }
        int merged = 0;
        for (int i = 0; i < dynamicEntries.entries.size(); i++) {
            NgramEntry entry = dynamicEntries.entries.get(i);
            if (!isValidLearnedWord(entry.word)) {
                continue;
            }
            int existingFreq = trie.lookupFrequency(entry.word);
            int freqByte = freqByteForLearnedCount(entry.count, existingFreq);
            boolean isProper = Character.isUpperCase(entry.word.charAt(0));
            MultiGlideDictionaryLoader.insertWordIntoTrie(
                    trie, entry.word, freqByte, isProper, lang, hasDedicatedUmlauts);
            merged++;

            if (bigrams != null && !entry.context.isEmpty()) {
                String prevWord = extractLastContextWord(entry.context);
                if (isValidLearnedWord(prevWord)) {
                    int bigramWeight = Math.max(25, Math.min(500, Math.max(1, entry.count) * 25));
                    bigrams.put(prevWord, entry.word, bigramWeight);
                }
            }
        }
        return merged;
    }

    static int freqByteForLearnedCount(int count, int existingFreq) {
        int clampedCount = Math.max(1, count);
        int learnedBoost = 124 + Math.min(96, (int) Math.round(Math.log1p(clampedCount) * 24.0));
        return Math.min(255, Math.max(learnedBoost, existingFreq + 4));
    }

    static boolean isValidLearnedWord(String word) {
        if (word == null) return false;
        int len = word.length();
        if (len < 2 || len > MAX_WORD_LEN) return false;
        if (word.startsWith("<") && word.endsWith(">")) return false;
        if (word.startsWith("_") || word.endsWith("_")) return false;
        boolean hasLetter = false;
        for (int i = 0; i < len; i++) {
            char c = word.charAt(i);
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (c == '\'' || c == '\u2019' || c == '-') {
                if (i == 0 || i == len - 1) return false;
            } else {
                return false;
            }
        }
        return hasLetter;
    }

    private static String extractLastContextWord(String context) {
        String trimmed = context.trim();
        if (trimmed.isEmpty()) return "";
        int lastSpace = trimmed.lastIndexOf(' ');
        return lastSpace >= 0 ? trimmed.substring(lastSpace + 1).trim() : trimmed;
    }

    // ---- Protobuf wire format encoding/decoding ----

    static byte[] encodeLanguageModelDescriptor(
            int lmType,
            String filePath,
            String language,
            String country
    ) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(128);
        writeVarintField(out, 1, lmType);
        if (filePath != null && !filePath.isEmpty()) {
            writeStringField(out, 4, filePath);
        }
        if (language != null && !language.isEmpty()) {
            writeStringField(out, 7, language);
        }
        if (country != null && !country.isEmpty()) {
            writeStringField(out, 8, country);
        }
        return out.toByteArray();
    }

    private static void collectValidEntries(List<NgramEntry> src, List<NgramEntry> dst) {
        if (src == null) return;
        for (int i = 0; i < src.size() && dst.size() < MAX_ENTRIES; i++) {
            NgramEntry entry = src.get(i);
            if (isValidLearnedWord(entry.word)) {
                dst.add(entry);
            }
        }
    }

    static void resetDiscoveredTokenFieldForTests() {
        discoveredTokenField = -1;
    }

    static byte[] encodeIterateRequest(byte[] descriptorBytes, byte[] token) {
        return encodeIterateRequest(descriptorBytes, token, 2);
    }

    static byte[] encodeIterateRequest(byte[] descriptorBytes, byte[] token, int tokenFieldNumber) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(
                (descriptorBytes != null ? descriptorBytes.length : 0)
                        + (token != null ? token.length : 0) + 16);
        if (descriptorBytes != null && descriptorBytes.length > 0) {
            writeBytesField(out, 1, descriptorBytes);
        }
        if (token != null && token.length > 0) {
            writeBytesField(out, tokenFieldNumber, token);
        }
        return out.toByteArray();
    }

    static byte[] encodeNgramForTest(String word, String context, int count, long timestamp) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(64);
        if (word != null && !word.isEmpty()) {
            writeStringField(out, 1, word);
        }
        if (context != null && !context.isEmpty()) {
            writeStringField(out, 2, context);
        }
        if (count != 0) {
            writeVarintField(out, 3, count);
        }
        if (timestamp != 0L) {
            writeVarintField(out, 4, timestamp);
        }
        return out.toByteArray();
    }

    static final class ParsedIterateResponse {
        final List<NgramEntry> entries;
        final byte[] nextToken;

        ParsedIterateResponse(List<NgramEntry> entries, byte[] nextToken) {
            this.entries = entries;
            this.nextToken = nextToken;
        }
    }

    static ParsedIterateResponse parseIterateResponse(byte[] data) {
        List<NgramEntry> entries = new ArrayList<>();
        byte[] nextToken = null;
        if (data == null || data.length == 0) {
            return new ParsedIterateResponse(entries, null);
        }
        int pos = 0;
        int len = data.length;
        while (pos < len) {
            long tag = readVarint(data, pos);
            if (tag < 0) break;
            pos = skipVarint(data, pos);
            int fieldNum = (int) (tag >>> 3);
            int wireType = (int) (tag & 0x7);
            if (wireType == 2) {
                long subLenLong = readVarint(data, pos);
                if (subLenLong < 0) break;
                pos = skipVarint(data, pos);
                int subLen = (int) subLenLong;
                if (subLen < 0 || pos + subLen > len) break;
                byte[] slice = Arrays.copyOfRange(data, pos, pos + subLen);
                pos += subLen;

                NgramEntry ngram = tryParseNgramMessage(slice);
                if (ngram != null) {
                    entries.add(ngram);
                } else if (slice.length > 0 && (fieldNum == 1 || fieldNum == 2 || nextToken == null)) {
                    nextToken = slice;
                }
            } else {
                int nextPos = skipField(data, pos, wireType);
                if (nextPos < 0) break;
                pos = nextPos;
            }
        }
        return new ParsedIterateResponse(entries, nextToken);
    }

    /**
     * Parses a Delight5 {@code Ngram} protobuf ({@code Lywl}):
     * field 1 = word (string), field 2 = context (string), field 3 = count (int32),
     * field 4 = timestamp (int64).
     */
    static NgramEntry tryParseNgramMessage(byte[] data) {
        if (data == null || data.length < 3) return null;
        int pos = 0;
        int len = data.length;
        String word = null;
        String context = "";
        int count = 1;
        long timestamp = 0L;

        while (pos < len) {
            long tag = readVarint(data, pos);
            if (tag <= 0) return null;
            pos = skipVarint(data, pos);
            int fieldNum = (int) (tag >>> 3);
            int wireType = (int) (tag & 0x7);

            if (fieldNum == 1 && wireType == 2) {
                long sl = readVarint(data, pos);
                if (sl < 0) return null;
                pos = skipVarint(data, pos);
                int sLen = (int) sl;
                if (sLen <= 0 || sLen > 128 || pos + sLen > len) return null;
                word = decodeStrictUtf8(data, pos, sLen);
                if (word == null) return null;
                pos += sLen;
            } else if (fieldNum == 2 && wireType == 2) {
                long sl = readVarint(data, pos);
                if (sl < 0) return null;
                pos = skipVarint(data, pos);
                int sLen = (int) sl;
                if (sLen < 0 || sLen > 256 || pos + sLen > len) return null;
                context = decodeStrictUtf8(data, pos, sLen);
                if (context == null) return null;
                pos += sLen;
            } else if (fieldNum == 3 && wireType == 0) {
                long v = readVarint(data, pos);
                if (v < 0) return null;
                pos = skipVarint(data, pos);
                count = (int) Math.min(Integer.MAX_VALUE, v);
            } else if (fieldNum == 4 && wireType == 0) {
                long v = readVarint(data, pos);
                if (v < 0) return null;
                pos = skipVarint(data, pos);
                timestamp = v;
            } else if (fieldNum >= 5 && fieldNum <= 15) {
                int nextPos = skipField(data, pos, wireType);
                if (nextPos < 0) return null;
                pos = nextPos;
            } else {
                return null;
            }
        }
        if (word == null || word.isEmpty()) {
            return null;
        }
        return new NgramEntry(word, context, count, timestamp);
    }

    private static String decodeStrictUtf8(byte[] data, int offset, int length) {
        for (int i = 0; i < length; i++) {
            int b = data[offset + i] & 0xFF;
            if (b < 0x20 && b != '\t') {
                return null;
            }
        }
        String s = new String(data, offset, length, StandardCharsets.UTF_8);
        if (s.indexOf('\uFFFD') >= 0) {
            return null;
        }
        return s;
    }

    private static void writeVarintField(ByteArrayOutputStream out, int fieldNumber, long value) {
        writeVarint(out, ((long) fieldNumber << 3));
        writeVarint(out, value);
    }

    private static void writeStringField(ByteArrayOutputStream out, int fieldNumber, String value) {
        writeBytesField(out, fieldNumber, value.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeBytesField(ByteArrayOutputStream out, int fieldNumber, byte[] bytes) {
        writeVarint(out, ((long) fieldNumber << 3) | 2L);
        writeVarint(out, bytes.length);
        out.write(bytes, 0, bytes.length);
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while ((v & ~0x7FL) != 0L) {
            out.write((int) ((v & 0x7FL) | 0x80L));
            v >>>= 7;
        }
        out.write((int) v);
    }

    private static long readVarint(byte[] data, int pos) {
        long result = 0L;
        int shift = 0;
        while (pos < data.length && shift < 64) {
            int b = data[pos++] & 0xFF;
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return result;
            }
            shift += 7;
        }
        return -1L;
    }

    private static int skipVarint(byte[] data, int pos) {
        int shift = 0;
        while (pos < data.length && shift < 64) {
            int b = data[pos++] & 0xFF;
            if ((b & 0x80) == 0) {
                return pos;
            }
            shift += 7;
        }
        return data.length;
    }

    private static int skipField(byte[] data, int pos, int wireType) {
        switch (wireType) {
            case 0:
                return skipVarint(data, pos);
            case 1:
                return (pos + 8 <= data.length) ? pos + 8 : -1;
            case 2: {
                long subLen = readVarint(data, pos);
                if (subLen < 0) return -1;
                int afterLen = skipVarint(data, pos);
                long end = afterLen + subLen;
                return (end <= data.length && end >= afterLen) ? (int) end : -1;
            }
            case 5:
                return (pos + 4 <= data.length) ? pos + 4 : -1;
            default:
                return -1;
        }
    }

    private static boolean isDebugLoggable() {
        try {
            return Log.isLoggable(TAG, Log.DEBUG);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void safeLogDebug(String msg) {
        try {
            Log.d(TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    private static void safeLogWarn(String msg) {
        try {
            Log.w(TAG, msg);
        } catch (Throwable ignored) {
        }
    }

    private static String summarizeWireFields(byte[] data) {
        if (data == null || data.length == 0) return "empty";
        StringBuilder sb = new StringBuilder();
        sb.append("len=").append(data.length).append('[');
        int pos = 0;
        int fields = 0;
        while (pos < data.length && fields < 12) {
            long tag = readVarint(data, pos);
            if (tag <= 0) break;
            pos = skipVarint(data, pos);
            int fn = (int) (tag >>> 3);
            int wt = (int) (tag & 0x7);
            if (fields > 0) sb.append(',');
            sb.append('f').append(fn).append(':').append(wt);
            if (wt == 2) {
                long sl = readVarint(data, pos);
                if (sl < 0) break;
                pos = skipVarint(data, pos);
                sb.append('(').append(sl).append(')');
                pos += (int) sl;
            } else {
                int np = skipField(data, pos, wt);
                if (np < 0) break;
                pos = np;
            }
            fields++;
        }
        sb.append(']');
        return sb.toString();
    }

    private static void copyFile(File src, File dst) throws IOException {
        byte[] buf = new byte[16_384];
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
        }
    }

    private static NativeBridge resolveNativeBridge(Context context) {
        probeReflection(context);
        final Method openM = openDynamicLmNativeMethod;
        final Method iterM = iterateOverDynamicLmNativeMethod;
        final Method closeM = closeDynamicLmNativeMethod;
        if (openM == null || iterM == null || closeM == null) {
            return null;
        }
        return new NativeBridge() {
            @Override
            public boolean open(byte[] descriptorBytes) throws Exception {
                Object res = openM.invoke(null, (Object) descriptorBytes);
                return Boolean.TRUE.equals(res);
            }

            @Override
            public byte[] iterate(byte[] requestBytes) throws Exception {
                Object res = iterM.invoke(null, (Object) requestBytes);
                return (res instanceof byte[]) ? (byte[]) res : null;
            }

            @Override
            public void close(byte[] descriptorBytes) throws Exception {
                closeM.invoke(null, (Object) descriptorBytes);
            }
        };
    }

    private static void probeReflection(Context context) {
        if (reflectionProbed) return;
        synchronized (REFLECTION_LOCK) {
            if (reflectionProbed) return;
            try {
                ClassLoader cl = context != null
                        ? context.getClassLoader()
                        : GboardDynamicLmReader.class.getClassLoader();
                Class<?> cls = Class.forName(DYNAMIC_LM_CLASS, true, cl);
                Method openM = cls.getDeclaredMethod("openDynamicLmNative", byte[].class);
                Method iterM = cls.getDeclaredMethod("iterateOverDynamicLmNative", byte[].class);
                Method closeM = cls.getDeclaredMethod("closeDynamicLmNative", byte[].class);
                openM.setAccessible(true);
                iterM.setAccessible(true);
                closeM.setAccessible(true);
                openDynamicLmNativeMethod = openM;
                iterateOverDynamicLmNativeMethod = iterM;
                closeDynamicLmNativeMethod = closeM;
            } catch (Throwable t) {
                Log.w(TAG, "DynamicLm JNI methods unavailable: " + t.getMessage());
            } finally {
                reflectionProbed = true;
            }
        }
    }
}
