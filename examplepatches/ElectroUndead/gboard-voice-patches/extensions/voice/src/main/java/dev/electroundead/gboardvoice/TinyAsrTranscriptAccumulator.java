package dev.electroundead.gboardvoice;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Pure-Java parser and transcript accumulator for TinyASR JSON output.
 * Handles both full-context file chunks and live streaming commit/replace/partial events.
 */
public final class TinyAsrTranscriptAccumulator {
    private static final class Word {
        final String text;
        final boolean join;

        Word(String text, boolean join) {
            this.text = text;
            this.join = join;
        }
    }

    private final List<Word> committed = new ArrayList<>();
    private final List<Word> partial = new ArrayList<>();

    public synchronized void reset() {
        committed.clear();
        partial.clear();
    }

    /**
     * Applies a JSON array of streaming events returned by tinyasr_session_push / finish.
     *
     * @return current combined transcript (committed + partial)
     */
    public synchronized String applyEventsJson(String eventsJson) {
        if (eventsJson == null || eventsJson.isEmpty()) {
            return formatCurrentLocked();
        }
        try {
            JSONArray events = new JSONArray(eventsJson);
            for (int i = 0; i < events.length(); i++) {
                JSONObject ev = events.optJSONObject(i);
                if (ev == null) continue;
                String type = ev.optString("type", "");
                if ("commit".equals(type)) {
                    appendWords(committed, ev.optJSONArray("words"));
                    partial.clear();
                } else if ("replace".equals(type)) {
                    committed.clear();
                    appendWords(committed, ev.optJSONArray("words"));
                    partial.clear();
                } else if ("partial".equals(type)) {
                    partial.clear();
                    appendWords(partial, ev.optJSONArray("open"));
                    appendWords(partial, ev.optJSONArray("tail"));
                }
            }
        } catch (Throwable ignored) {
            // Keep existing transcript state if a malformed JSON fragment arrives.
        }
        return formatCurrentLocked();
    }

    public synchronized String getCurrentText() {
        return formatCurrentLocked();
    }

    private String formatCurrentLocked() {
        List<Word> all = new ArrayList<>(committed.size() + partial.size());
        all.addAll(committed);
        all.addAll(partial);
        return joinWords(all);
    }

    /**
     * Parses the JSON array of chunk arrays produced by {@code nativeTranscribeFile}:
     * {@code [[{"text":"Hello","start":0.1,"end":0.4}, ...], ...]}.
     */
    public static String parseFileChunksJson(String chunksJson) {
        if (chunksJson == null || chunksJson.isEmpty()) return "";
        try {
            JSONArray chunks = new JSONArray(chunksJson);
            List<Word> all = new ArrayList<>();
            for (int i = 0; i < chunks.length(); i++) {
                JSONArray chunk = chunks.optJSONArray(i);
                appendWords(all, chunk);
            }
            return joinWords(all);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void appendWords(List<Word> dst, JSONArray arr) {
        if (arr == null) return;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject obj = arr.optJSONObject(i);
            if (obj == null) continue;
            String text = obj.optString("text", "");
            if (text.isEmpty()) continue;
            boolean join = obj.optBoolean("join", false);
            dst.add(new Word(text, join));
        }
    }

    private static String joinWords(List<Word> words) {
        if (words.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Word w : words) {
            if (w.text == null || w.text.isEmpty()) continue;
            if (sb.length() > 0 && !w.join) {
                char prev = sb.charAt(sb.length() - 1);
                if (prev != ' ' && prev != '\n' && prev != '\t') {
                    sb.append(' ');
                }
            }
            sb.append(w.text);
        }
        return sb.toString().trim();
    }
}
