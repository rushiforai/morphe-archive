package app.morphe.extension.sabp.read;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Filled passages: generated narration for Skipped passages, published by the Narrator voice repo next to an audio
 * file as {@code <audio name>.narration/index.json} plus one clip per passage (that repo's docs/adr/0001). This
 * finds which of them can be played here: the passage found at run time must have the clip's fingerprint, and the
 * transcript words the real audio stops after and picks up at must each come up exactly once near the crossing.
 * Plain Java with no Android in it, so the PC helper and the phone use the same rules.
 */
public final class FilledPassages {
    /** How far from the crossing the stop and pick-up words are looked for (the publisher made them unique there). */
    public static final long NEAR_MS = 120_000;

    /** Where a skipped passage is crossed in this audio file's own time (ms), or -1 when it isn't in this file. */
    public interface Crossing {
        long ms(int[] skipped);
    }

    /** One playable Filled passage. */
    public static final class Fill {
        public final int first, last;        // the skipped passage's document words
        public final boolean confirmed;      // Narrate skipped passages plays only these
        public final String clip;            // file name in the .narration folder
        public final long clipMs;
        public final long stopMs, resumeMs;  // the real audio stops here and picks up here, in the audio file's time
        private final long[][] times;        // [start ms, end ms] of each word heard in the clip
        private final String[] heard;        // the words heard
        private int[] docWords;              // the document word of each heard word, matched on first use

        Fill(int first, int last, boolean confirmed, String clip, long clipMs, long stopMs, long resumeMs, long[][] times, String[] heard) {
            this.first = first;
            this.last = last;
            this.confirmed = confirmed;
            this.clip = clip;
            this.clipMs = clipMs;
            this.stopMs = stopMs;
            this.resumeMs = resumeMs;
            this.times = times;
            this.heard = heard;
        }

        /** Heard words as {start ms, end ms, document word}, for the read-along text to follow the clip. */
        public synchronized long[][] words(BookText text) {
            if (docWords == null) docWords = match(text);
            long[][] out = new long[heard.length][];
            for (int i = 0; i < out.length; i++) out[i] = new long[]{times[i][0], times[i][1], docWords[i]};
            return out;
        }

        /** Each heard word's document word: the longest common run of words with the text around the passage. */
        private int[] match(BookText text) {
            int n = heard.length;
            int lo = Math.max(0, text.sentence(first)[0] - 80);
            int hi = Math.min(text.wordCount() - 1, text.sentence(last)[1] + 80);
            int m = hi - lo + 1;
            String[] a = new String[n];
            for (int i = 0; i < n; i++) a[i] = BookText.normalize(heard[i]);
            int[] dp = new int[(n + 1) * (m + 1)]; // dp[i][j]: common words of a[i..] and the text from lo + j on
            for (int i = n - 1; i >= 0; i--) {
                for (int j = m - 1; j >= 0; j--) {
                    int k = i * (m + 1) + j;
                    dp[k] = !a[i].isEmpty() && a[i].equals(text.words[lo + j]) ? dp[k + m + 2] + 1 : Math.max(dp[k + m + 1], dp[k + 1]);
                }
            }
            int[] out = new int[n];
            java.util.Arrays.fill(out, -1);
            for (int i = 0, j = 0; i < n && j < m; ) {
                int k = i * (m + 1) + j;
                if (!a[i].isEmpty() && a[i].equals(text.words[lo + j]) && dp[k] == dp[k + m + 2] + 1) out[i++] = lo + j++;
                else if (dp[k + m + 1] >= dp[k + 1]) i++;
                else j++;
            }
            // Words the text doesn't have (Whisper's spellings of names) take the word before them, or after at the start.
            int prev = -1;
            for (int i = 0; i < n; i++) if (out[i] >= 0) prev = out[i]; else out[i] = prev;
            int next = -1;
            for (int i = n - 1; i >= 0; i--) if (out[i] >= 0) next = out[i]; else out[i] = next >= 0 ? next : first;
            return out;
        }
    }

    public final String voice;
    public final int published, publishedConfirmed;  // entries in the index
    public final List<Fill> fills = new ArrayList<>(); // the ones that can be played here, in passage order

    private FilledPassages(String voice, int published, int publishedConfirmed) {
        this.voice = voice;
        this.published = published;
        this.publishedConfirmed = publishedConfirmed;
    }

    /** How many published Filled passages don't match the text or transcript here (published again, they would). */
    public int unusable() {
        return published - fills.size();
    }

    /** The audio file's .narration folder (it may not exist). */
    public static File folder(File bookFolder, String audioName) {
        int dot = audioName.lastIndexOf('.');
        return new File(bookFolder, (dot > 0 ? audioName.substring(0, dot) : audioName) + ".narration");
    }

    /**
     * The playable Filled passages of one audio file, from its index.json. {@code heard} is that file's transcript
     * words; {@code skipped} the book's skipped passages as eppy found them.
     */
    public static FilledPassages read(String indexJson, BookText text, List<int[]> skipped, List<FileTranscript.Word> heard,
                                      Crossing crossing) throws Exception {
        JSONObject index = new JSONObject(indexJson);
        if (index.optInt("v", 1) != 1) throw new IllegalArgumentException("Filled passages format version " + index.optInt("v"));
        JSONArray clips = index.getJSONArray("clips");
        Map<String, JSONObject> byPrint = new HashMap<>();
        int confirmed = 0;
        for (int i = 0; i < clips.length(); i++) {
            JSONObject c = clips.getJSONObject(i);
            byPrint.put(c.getString("fingerprint"), c);
            if (c.optBoolean("confirmed")) confirmed++;
        }
        FilledPassages out = new FilledPassages(index.optString("voice", ""), clips.length(), confirmed);
        for (int[] sk : skipped) {
            JSONObject c = byPrint.remove(fingerprint(text, sk[0], sk[1]));
            long at = c == null ? -1 : crossing.ms(sk);
            if (at < 0) continue;
            String[] stopAfter = strings(c.getJSONArray("stopAfter")), resumeAt = strings(c.getJSONArray("resumeAt"));
            int s = find(heard, stopAfter, at), r = find(heard, resumeAt, at);
            if (s < 0 || r < 0) continue;
            long stop = heard.get(s + stopAfter.length - 1).t1 + c.getLong("stopOffsetMs");
            long resume = heard.get(r).t0 - c.getLong("resumeOffsetMs");
            if (resume < stop - 50) continue;
            // Parsed now: Android's org.json throws checked exceptions, so nothing after read() touches JSON.
            JSONArray w = c.getJSONArray("words");
            long[][] times = new long[w.length()][];
            String[] words = new String[w.length()];
            for (int i = 0; i < times.length; i++) {
                JSONArray x = w.getJSONArray(i);
                times[i] = new long[]{x.getLong(0), x.getLong(1)};
                words[i] = x.getString(2);
            }
            out.fills.add(new Fill(sk[0], sk[1], c.optBoolean("confirmed"), c.getString("clip"), c.getLong("ms"),
                    stop, resume, times, words));
        }
        return out;
    }

    private static String[] strings(JSONArray a) throws Exception {
        String[] out = new String[a.length()];
        for (int i = 0; i < out.length; i++) out[i] = a.getString(i);
        return out;
    }

    /** Where a run of transcript words starts, if it comes up exactly once among the words starting near {@code at}. */
    static int find(List<FileTranscript.Word> heard, String[] words, long at) {
        int found = -1, n = words.length;
        if (n == 0) return -1;
        for (int i = 0; i + n <= heard.size(); i++) {
            if (Math.abs(heard.get(i).t0 - at) >= NEAR_MS) continue;
            boolean same = true;
            for (int k = 0; k < n && same; k++) same = heard.get(i + k).text.equals(words[k]);
            if (!same) continue;
            if (found >= 0) return -1;
            found = i;
        }
        return found;
    }

    /**
     * The passage's fingerprint: the first 16 hex digits of SHA-1 of its words, lowercased, apostrophes dropped,
     * everything but a-z and 0-9 turned into spaces, joined with one space (the publisher's {@code fingerprint}).
     */
    public static String fingerprint(BookText t, int first, int last) throws Exception {
        StringBuilder s = new StringBuilder();
        for (int p = t.wordPara[first]; p <= t.wordPara[last]; p++) {
            String para = t.paras.get(p).text;
            int from = p == t.wordPara[first] ? t.wordStart[first] : 0;
            int to = p == t.wordPara[last] ? t.wordEnd[last] : para.length();
            s.append(' ').append(para, from, to);
        }
        String norm = s.toString().toLowerCase(Locale.ROOT).replace("’", "").replace("'", "").replaceAll("[^a-z0-9 ]", " ").trim();
        byte[] d = MessageDigest.getInstance("SHA-1").digest(String.join(" ", norm.split(" +")).getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 8; i++) hex.append(String.format("%02x", d[i]));
        return hex.toString();
    }
}
