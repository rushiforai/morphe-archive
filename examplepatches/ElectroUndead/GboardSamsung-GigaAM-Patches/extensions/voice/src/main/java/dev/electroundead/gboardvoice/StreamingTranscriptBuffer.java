package dev.electroundead.gboardvoice;

import java.util.Locale;

/**
 * Pure-Java incremental buffer for experimental pseudo-streaming dictation.
 *
 * <p>Callers must invoke {@link #advanceSegments} and {@link #decodeFull} on a single worker
 * thread per session so segment boundaries and finalization cannot race.
 */
final class StreamingTranscriptBuffer {
    static final int SAMPLE_RATE = 16000;
    static final int MIN_TAIL_SAMPLES = SAMPLE_RATE / 5; // 200 ms
    static final int SEGMENT_TRIGGER_SAMPLES = 18 * SAMPLE_RATE; // 18 s
    static final int SEARCH_BACK_SAMPLES = 5 * SAMPLE_RATE; // search quiet split in [13s, 18s]
    static final int OVERLAP_SAMPLES = 2 * SAMPLE_RATE; // 2.0 s left context (matches transcribe.cpp)
    static final int ENERGY_WINDOW_SAMPLES = 320; // 20 ms
    private static final int MAX_OVERLAP_WORDS = 14;

    interface Transcriber {
        String transcribe(float[] slice) throws Exception;
    }

    interface ChunkLogger {
        void onChunk(int chunkIndex, int fromSample, int toSample, int rawChars, int totalChars, long elapsedMs);
    }

    private int doneSamples = 0;
    private int chunkCount = 0;
    private String doneText = "";

    int getDoneSamples() {
        return doneSamples;
    }

    int getChunkCount() {
        return chunkCount;
    }

    String getDoneText() {
        return doneText;
    }

    /**
     * Finalizes any completed segments beyond {@link #SEGMENT_TRIGGER_SAMPLES} so live partial
     * decoding only re-runs on the short active tail.
     */
    void advanceSegments(float[] pcm, int validLength, Transcriber transcriber, ChunkLogger logger) throws Exception {
        if (pcm == null || validLength <= 0 || transcriber == null) {
            return;
        }
        int limit = Math.min(validLength, pcm.length);
        while (limit - doneSamples > SEGMENT_TRIGGER_SAMPLES) {
            int searchFrom = Math.max(doneSamples, doneSamples + SEGMENT_TRIGGER_SAMPLES - SEARCH_BACK_SAMPLES);
            int searchTo = Math.min(limit, doneSamples + SEGMENT_TRIGGER_SAMPLES);
            int cut = findQuietestSplitPoint(pcm, searchFrom, searchTo);
            if (cut <= doneSamples + MIN_TAIL_SAMPLES) {
                cut = searchTo;
            }
            int sliceStart = doneSamples > 0 ? Math.max(0, doneSamples - OVERLAP_SAMPLES) : 0;
            float[] slice = copySlice(pcm, sliceStart, cut);

            long t0 = System.currentTimeMillis();
            String raw = transcriber.transcribe(slice);
            long elapsed = System.currentTimeMillis() - t0;

            String trimmed = raw == null ? "" : raw.trim();
            doneText = mergeWithOverlap(doneText, trimmed);
            doneSamples = cut;
            chunkCount++;
            if (logger != null) {
                logger.onChunk(chunkCount, sliceStart, cut, trimmed.length(), doneText.length(), elapsed);
            }
        }
    }

    /**
     * Advances completed segments, decodes the active tail, and returns the merged transcript
     * without mutating {@code doneText} for the tail portion.
     */
    String decodeFull(float[] pcm, int validLength, Transcriber transcriber, ChunkLogger logger) throws Exception {
        if (pcm == null || validLength <= 0 || transcriber == null) {
            return doneText;
        }
        int limit = Math.min(validLength, pcm.length);
        advanceSegments(pcm, limit, transcriber, logger);
        if (limit - doneSamples < MIN_TAIL_SAMPLES) {
            return doneText;
        }
        int sliceStart = doneSamples > 0 ? Math.max(0, doneSamples - OVERLAP_SAMPLES) : 0;
        float[] tailSlice = copySlice(pcm, sliceStart, limit);
        String rawTail = transcriber.transcribe(tailSlice);
        String tailTrimmed = rawTail == null ? "" : rawTail.trim();
        return mergeWithOverlap(doneText, tailTrimmed);
    }

    static int findQuietestSplitPoint(float[] pcm, int from, int to) {
        int safeFrom = Math.max(0, from);
        int safeTo = Math.min(pcm.length, to);
        if (safeTo - safeFrom <= ENERGY_WINDOW_SAMPLES) {
            return safeTo;
        }
        int bestPos = safeTo;
        double bestEnergy = Double.MAX_VALUE;
        for (int pos = safeFrom; pos + ENERGY_WINDOW_SAMPLES <= safeTo; pos += ENERGY_WINDOW_SAMPLES) {
            double energy = 0.0;
            for (int i = 0; i < ENERGY_WINDOW_SAMPLES; i++) {
                float v = pcm[pos + i];
                energy += (double) v * (double) v;
            }
            if (energy < bestEnergy) {
                bestEnergy = energy;
                bestPos = pos + ENERGY_WINDOW_SAMPLES / 2;
            }
        }
        return bestPos;
    }

    /**
     * Joins {@code existing} and {@code incoming}, trimming any repeated boundary phrase produced
     * by the left audio overlap. Uses exact suffix/prefix matching first, then falls back to the
     * longest >=2-word interior anchor inside the seam window so a single clipped or altered edge
     * word never breaks deduplication.
     */
    static String mergeWithOverlap(String existing, String incoming) {
        String a = existing == null ? "" : existing.trim().replaceAll("\\s+", " ");
        String b = incoming == null ? "" : incoming.trim().replaceAll("\\s+", " ");
        if (a.isEmpty()) return b;
        if (b.isEmpty()) return a;

        String[] aWords = a.split(" ");
        String[] bWords = b.split(" ");
        String[] aNorm = new String[aWords.length];
        String[] bNorm = new String[bWords.length];
        for (int i = 0; i < aWords.length; i++) aNorm[i] = normalizeWord(aWords[i]);
        for (int i = 0; i < bWords.length; i++) bNorm[i] = normalizeWord(bWords[i]);

        int maxOverlap = Math.min(MAX_OVERLAP_WORDS, Math.min(aWords.length, bWords.length));

        // 1. Exact suffix/prefix match.
        for (int len = maxOverlap; len >= 1; len--) {
            boolean allEqual = true;
            for (int i = 0; i < len; i++) {
                String aw = aNorm[aWords.length - len + i];
                String bw = bNorm[i];
                if (aw.isEmpty() || !aw.equals(bw)) {
                    allEqual = false;
                    break;
                }
            }
            if (allEqual) {
                if (len >= bWords.length) {
                    return a;
                }
                StringBuilder sb = new StringBuilder(a);
                for (int i = len; i < bWords.length; i++) {
                    sb.append(' ').append(bWords[i]);
                }
                return sb.toString();
            }
        }

        // 1b. Clipped left-edge word before an exact suffix match (e.g. "голосового ввода." +
        //     "Сового ввода предложение..." where the slice started mid-word at "голо|сового").
        int maxClipped = Math.min(maxOverlap - 1, Math.min(aWords.length - 1, bWords.length - 1));
        for (int len = maxClipped; len >= 1; len--) {
            String bFirst = bNorm[0];
            String aPrev = aNorm[aWords.length - len - 1];
            if (bFirst.length() < 3 || aPrev.length() <= bFirst.length() || !aPrev.endsWith(bFirst)) {
                continue;
            }
            boolean tailMatches = true;
            for (int i = 0; i < len; i++) {
                String aw = aNorm[aWords.length - len + i];
                String bw = bNorm[1 + i];
                if (aw.isEmpty() || !aw.equals(bw)) {
                    tailMatches = false;
                    break;
                }
            }
            if (tailMatches) {
                if (1 + len >= bWords.length) {
                    return a;
                }
                StringBuilder sb = new StringBuilder(a);
                for (int i = 1 + len; i < bWords.length; i++) {
                    sb.append(' ').append(bWords[i]);
                }
                return sb.toString();
            }
        }

        // 2. Interior anchor inside the seam window (handles clipped/altered edge words without
        //    collapsing unrelated sentences that happen to share a 2-word phrase).
        //    - A 2-word anchor must start at the beginning of b (bi == 0) with <= 2 trailing words in a.
        //    - A 3+-word anchor allows at most 1 differing leading/trailing word on each side.
        int aStart = Math.max(0, aWords.length - MAX_OVERLAP_WORDS);
        int bEnd = Math.min(bWords.length, MAX_OVERLAP_WORDS);
        int bestLen = 0;
        int bestA = -1;
        int bestB = -1;
        for (int ai = aStart; ai < aWords.length; ai++) {
            for (int bi = 0; bi < bEnd; bi++) {
                int len = 0;
                while (ai + len < aWords.length
                        && bi + len < bEnd
                        && !aNorm[ai + len].isEmpty()
                        && aNorm[ai + len].equals(bNorm[bi + len])) {
                    len++;
                }
                int aTail = aWords.length - (ai + len);
                boolean allowed = (len >= 2 && bi == 0 && aTail <= 2)
                        || (len >= 3 && bi <= 1 && aTail <= 1);
                if (allowed && (len > bestLen || (len == bestLen && ai > bestA))) {
                    bestLen = len;
                    bestA = ai;
                    bestB = bi;
                }
            }
        }
        if (bestLen >= 2) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < bestA; i++) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(aWords[i]);
            }
            for (int i = bestB; i < bWords.length; i++) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(bWords[i]);
            }
            return sb.toString();
        }

        return a + " " + b;
    }

    static String normalizeWord(String word) {
        if (word == null) return "";
        String lower = word.toLowerCase(Locale.ROOT);
        int start = 0;
        int end = lower.length();
        while (start < end && !Character.isLetterOrDigit(lower.charAt(start))) {
            start++;
        }
        while (end > start && !Character.isLetterOrDigit(lower.charAt(end - 1))) {
            end--;
        }
        return lower.substring(start, end);
    }

    private static float[] copySlice(float[] pcm, int from, int to) {
        int len = Math.max(0, to - from);
        float[] slice = new float[len];
        if (len > 0) {
            System.arraycopy(pcm, from, slice, 0, len);
        }
        return slice;
    }
}
