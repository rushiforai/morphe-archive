package cv.nguoiquanli.nqlpatches.extension.soundcloud.lyrics;

import android.content.Context;
import android.icu.text.Transliterator;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class LyricsRomanizer {

    public enum ScriptType {
        LATIN,
        CYRILLIC,
        JAPANESE,
        KOREAN,
        CHINESE,
        OTHER_NON_LATIN
    }

    public static final class ScriptInfo {
        public final boolean hasNonLatin;
        public final boolean defaultRomanize;
        public final ScriptType scriptType;

        public ScriptInfo(boolean hasNonLatin, boolean defaultRomanize, ScriptType scriptType) {
            this.hasNonLatin = hasNonLatin;
            this.defaultRomanize = defaultRomanize;
            this.scriptType = scriptType;
        }
    }

    public interface BatchCallback {
        void onRomanized(List<String> lines);
    }

    private static final ExecutorService COORD_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "morphe-lyrics-ro");
        t.setDaemon(true);
        return t;
    });
    private static final ExecutorService LINE_POOL = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "morphe-lyrics-ro-worker");
        t.setDaemon(true);
        return t;
    });
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final Map<String, String> LINE_CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > 512;
                }
            });

    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= 29;
    }

    public static ScriptInfo inspect(LyricsModels.LyricsData data) {
        if (data == null || !data.hasContent()) return new ScriptInfo(false, false, ScriptType.LATIN);

        int cyr = 0, kana = 0, hangul = 0, han = 0, other = 0;
        if (data.isSynced()) {
            for (LyricsModels.Line ln : data.syncedLines) {
                int[] c = countScripts(ln.text);
                cyr += c[0];
                kana += c[1];
                hangul += c[2];
                han += c[3];
                other += c[4];
            }
        } else {
            int[] c = countScripts(data.plainLyrics);
            cyr += c[0];
            kana += c[1];
            hangul += c[2];
            han += c[3];
            other += c[4];
        }

        int total = cyr + kana + hangul + han + other;
        if (total < 4) return new ScriptInfo(false, false, ScriptType.LATIN);

        ScriptType type;
        if (kana > 0) {
            type = ScriptType.JAPANESE;
        } else if (hangul >= han && hangul >= cyr && hangul >= other && hangul > 0) {
            type = ScriptType.KOREAN;
        } else if (cyr >= han && cyr >= other && cyr > 0) {
            type = ScriptType.CYRILLIC;
        } else if (han >= other && han > 0) {
            type = ScriptType.CHINESE;
        } else {
            type = ScriptType.OTHER_NON_LATIN;
        }

        if (type != ScriptType.JAPANESE && type != ScriptType.CHINESE && !isSupported()) {
            return new ScriptInfo(false, false, ScriptType.LATIN);
        }

        boolean defaultOn = type != ScriptType.CYRILLIC;
        return new ScriptInfo(true, defaultOn, type);
    }

    public static void romanizeTrackAsync(
            Context ctx,
            String cacheKey,
            List<String> rawLines,
            ScriptType scriptType,
            BatchCallback cb) {
        if (rawLines == null || rawLines.isEmpty() || cb == null) return;

        List<String> cached = LyricsCache.getRomanized(ctx, cacheKey, rawLines.size());
        if (cached != null) {
            MAIN.post(() -> cb.onRomanized(cached));
            return;
        }

        if (scriptType != ScriptType.JAPANESE && scriptType != ScriptType.CHINESE) {
            List<String> local = new ArrayList<>(rawLines.size());
            for (String s : rawLines) local.add(romanizeLineLocal(s, scriptType));
            MAIN.post(() -> cb.onRomanized(local));
            return;
        }

        COORD_EXEC.execute(() -> {
            String sl = scriptType == ScriptType.JAPANESE ? "ja" : "zh-CN";
            List<String> result = new ArrayList<>(rawLines.size());
            boolean anyFromApi = false;

            final int batchSize = 8;
            for (int start = 0; start < rawLines.size(); start += batchSize) {
                int end = Math.min(rawLines.size(), start + batchSize);
                List<String> chunk = rawLines.subList(start, end);

                List<String> apiOut = fetchGoogleBatchGet(chunk, sl);
                if (apiOut == null || apiOut.size() != chunk.size()) {
                    apiOut = fetchGooglePerLineParallel(chunk, sl);
                }

                for (int k = 0; k < chunk.size(); k++) {
                    String apiLine = (apiOut != null && k < apiOut.size()) ? apiOut.get(k) : null;
                    if (apiLine != null && !apiLine.trim().isEmpty()) {
                        anyFromApi = true;
                        result.add(sanitizeTranslitOutput(apiLine));
                    } else {
                        // Google API only for Japanese: keep original line if offline/error
                        result.add(chunk.get(k));
                    }
                }
            }

            if (anyFromApi && result.size() == rawLines.size()) {
                LyricsCache.putRomanized(ctx, cacheKey, result);
            }
            MAIN.post(() -> cb.onRomanized(result));
        });
    }

    /** Local ICU transliteration (used only for non-Japanese scripts; Japanese relies strictly on Google API). */
    public static String romanizeLineLocal(String text, ScriptType scriptType) {
        if (text == null || text.isEmpty()) return "";
        if (scriptType == ScriptType.JAPANESE || scriptType == ScriptType.CHINESE) {
            return cleanDisplayArtifacts(text);
        }
        String key = scriptType.ordinal() + ":" + text;
        String cached = LINE_CACHE.get(key);
        if (cached != null) return cached;

        String cleaned = cleanDisplayArtifacts(text);
        String result = cleaned;
        try {
            if (isSupported()) {
                result = Api29Transliterator.transliterate(cleaned);
            }
            if (result == null || result.trim().isEmpty()) {
                result = cleaned;
            } else {
                result = sanitizeTranslitOutput(result);
            }
        } catch (Throwable ignored) {
            result = cleaned;
        }

        LINE_CACHE.put(key, result);
        return result;
    }

    private static List<String> fetchGoogleBatchGet(List<String> lines, String sl) {
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) joined.append('\n');
            String clean = cleanDisplayArtifacts(lines.get(i)).replace('\n', ' ');
            joined.append(clean.isEmpty() ? "-" : clean);
        }
        String rawRm = queryGoogleSingleGet(joined.toString(), sl);
        if (rawRm == null) return null;

        String[] split = rawRm.split("\\r?\\n", -1);
        if (split.length != lines.size()) return null;

        List<String> out = new ArrayList<>(split.length);
        for (int i = 0; i < split.length; i++) {
            String orig = cleanDisplayArtifacts(lines.get(i));
            out.add(orig.isEmpty() ? "" : split[i].trim());
        }
        return out;
    }

    private static List<String> fetchGooglePerLineParallel(List<String> lines, String sl) {
        List<Future<String>> futures = new ArrayList<>(lines.size());
        for (String line : lines) {
            final String clean = cleanDisplayArtifacts(line);
            futures.add(LINE_POOL.submit((Callable<String>) () -> {
                if (clean.isEmpty()) return "";
                return queryGoogleSingleGet(clean, sl);
            }));
        }
        List<String> out = new ArrayList<>(lines.size());
        for (Future<String> f : futures) {
            try {
                out.add(f.get());
            } catch (Throwable t) {
                out.add(null);
            }
        }
        return out;
    }

    private static String queryGoogleSingleGet(String text, String sl) {
        HttpURLConnection conn = null;
        try {
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl="
                    + sl + "&tl=en&dt=t&dt=rm&ie=UTF-8&oe=UTF-8&q="
                    + URLEncoder.encode(text, "UTF-8");
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(3500);
            conn.setReadTimeout(4000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            if (conn.getResponseCode() != 200) return null;

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String row;
                while ((row = br.readLine()) != null) sb.append(row);
            }

            JSONArray root = new JSONArray(sb.toString());
            JSONArray segments = root.optJSONArray(0);
            if (segments == null) return null;

            StringBuilder fullRm = new StringBuilder();
            for (int i = 0; i < segments.length(); i++) {
                JSONArray seg = segments.optJSONArray(i);
                if (seg == null) continue;
                String rm = (seg.length() > 3 && !seg.isNull(3)) ? seg.optString(3, "") : "";
                if (rm.isEmpty() && seg.length() > 2 && !seg.isNull(2)) {
                    rm = seg.optString(2, "");
                }
                if (!rm.isEmpty() && !"null".equalsIgnoreCase(rm)) {
                    fullRm.append(rm);
                }
            }
            String res = fullRm.toString().trim();
            return res.isEmpty() ? null : res;
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String cleanDisplayArtifacts(String s) {
        return s.replace('\u3000', ' ')
                .replaceAll("[\\u2460-\\u2473\\u3251-\\u32BF]", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static String sanitizeTranslitOutput(String s) {
        String decomposed = Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return decomposed.replace('\u02B9', '\'')
                .replace('\u02BA', '"')
                .replace('\u02BB', '\'')
                .replace('\u02BC', '\'')
                .replace('\u2032', '\'')
                .replace("~", "")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static int[] countScripts(String text) {
        int cyr = 0, kana = 0, hangul = 0, han = 0, other = 0;
        if (text == null) return new int[]{0, 0, 0, 0, 0};
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (!Character.isLetter(cp)) continue;
            Character.UnicodeScript script = Character.UnicodeScript.of(cp);
            if (script == Character.UnicodeScript.CYRILLIC) cyr++;
            else if (script == Character.UnicodeScript.HIRAGANA || script == Character.UnicodeScript.KATAKANA) kana++;
            else if (script == Character.UnicodeScript.HANGUL) hangul++;
            else if (script == Character.UnicodeScript.HAN) han++;
            else if (script != Character.UnicodeScript.LATIN
                    && script != Character.UnicodeScript.COMMON
                    && script != Character.UnicodeScript.INHERITED) other++;
        }
        return new int[]{cyr, kana, hangul, han, other};
    }

    private static final class Api29Transliterator {
        private static volatile Transliterator anyLatin;

        static String transliterate(String input) {
            Transliterator t = anyLatin;
            if (t == null) {
                t = Transliterator.getInstance("Any-Latin; Latin-ASCII");
                anyLatin = t;
            }
            return t.transliterate(input);
        }
    }

    private LyricsRomanizer() {}
}
