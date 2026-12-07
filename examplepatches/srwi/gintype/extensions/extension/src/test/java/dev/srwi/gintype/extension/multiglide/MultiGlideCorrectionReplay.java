package dev.srwi.gintype.extension.multiglide;

import dev.srwi.gintype.extension.multiglide.MultiGlideCorrectionTracker.Method;
import dev.srwi.gintype.extension.multiglide.MultiGlideGeometry.KeySpec;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.Dwell;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.KeyContact;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.TouchPoint;
import dev.srwi.gintype.extension.multiglide.MultiGlideInputToken.WordCandidate;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pure-JVM JSONL parser and unit-test replay harness for exported {@code multiglide_corrections.jsonl}
 * logs.
 */
final class MultiGlideCorrectionReplay {

    private MultiGlideCorrectionReplay() {}

    static final class RecordedCorrection {
        final long tsMs;
        final long delayMs;
        final String method;
        final int geomHash;
        final String lang;
        final List<String> activeLangs;
        final String originalWord;
        final String correctedWord;
        final int recordedRank;
        final String prevWord;
        final List<String> contextWords;
        final String capsMode;
        final boolean capitalizeFirst;
        final int beamWidth;
        final float geoExponent;
        final float freqWeightFloor;
        final float beamFreqWeight;
        final List<MultiGlideInputToken> tokens;
        final MultiGlideGeometry geometry;

        RecordedCorrection(
                long tsMs,
                long delayMs,
                String method,
                int geomHash,
                String lang,
                List<String> activeLangs,
                String originalWord,
                String correctedWord,
                int recordedRank,
                String prevWord,
                List<String> contextWords,
                String capsMode,
                boolean capitalizeFirst,
                int beamWidth,
                float geoExponent,
                float freqWeightFloor,
                float beamFreqWeight,
                List<MultiGlideInputToken> tokens,
                MultiGlideGeometry geometry
        ) {
            this.tsMs = tsMs;
            this.delayMs = delayMs;
            this.method = method;
            this.geomHash = geomHash;
            this.lang = lang;
            this.activeLangs = activeLangs;
            this.originalWord = originalWord;
            this.correctedWord = correctedWord;
            this.recordedRank = recordedRank;
            this.prevWord = prevWord;
            this.contextWords = contextWords;
            this.capsMode = capsMode;
            this.capitalizeFirst = capitalizeFirst;
            this.beamWidth = beamWidth;
            this.geoExponent = geoExponent;
            this.freqWeightFloor = freqWeightFloor;
            this.beamFreqWeight = beamFreqWeight;
            this.tokens = tokens;
            this.geometry = geometry;
        }
    }

    static final class MethodStats {
        int total;
        int top1Hits;
        int top3Hits;
    }

    static final class ReplayCaseResult {
        final RecordedCorrection recorded;
        final List<WordCandidate> replayedCandidates;
        final int replayedRank;

        ReplayCaseResult(
                RecordedCorrection recorded,
                List<WordCandidate> replayedCandidates,
                int replayedRank
        ) {
            this.recorded = recorded;
            this.replayedCandidates = replayedCandidates;
            this.replayedRank = replayedRank;
        }
    }

    static final class ReplayReport {
        final int total;
        final int top1Hits;
        final int top3Hits;
        final Map<String, MethodStats> byMethod;
        final List<ReplayCaseResult> results;

        ReplayReport(
                int total,
                int top1Hits,
                int top3Hits,
                Map<String, MethodStats> byMethod,
                List<ReplayCaseResult> results
        ) {
            this.total = total;
            this.top1Hits = top1Hits;
            this.top3Hits = top3Hits;
            this.byMethod = byMethod;
            this.results = results;
        }
    }

    static List<RecordedCorrection> parseJsonlFile(File file) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    lines.add(line);
                }
            }
        }
        return parseJsonlLines(lines);
    }

    static List<RecordedCorrection> parseJsonlLines(List<String> lines) {
        Map<Integer, MultiGlideGeometry> geometries = new LinkedHashMap<>();
        List<RecordedCorrection> out = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.trim().isEmpty()) continue;
            Object parsed = new JsonParser(line).parseValue();
            if (!(parsed instanceof Map)) continue;
            @SuppressWarnings("unchecked")
            Map<String, Object> obj = (Map<String, Object>) parsed;
            String type = asString(obj.get("type"), "");
            if ("geom".equals(type)) {
                int geomHash = asInt(obj.get("geom"), 0);
                MultiGlideGeometry geom = parseGeometry(obj);
                if (geomHash != 0 && geom != null) {
                    geometries.put(geomHash, geom);
                }
            } else if ("correction".equals(type)) {
                int geomHash = asInt(obj.get("geom"), 0);
                MultiGlideGeometry geom = geometries.get(geomHash);
                out.add(parseCorrection(obj, geomHash, geom));
            }
        }
        return out;
    }

    static ReplayReport replay(
            List<RecordedCorrection> records,
            Method methodFilter,
            KineticaDtwDecoder decoder,
            MultiGlideTrie trie,
            MultiGlideBigramTable bigrams
    ) {
        int total = 0;
        int top1Hits = 0;
        int top3Hits = 0;
        Map<String, MethodStats> byMethod = new LinkedHashMap<>();
        List<ReplayCaseResult> results = new ArrayList<>();

        for (int i = 0; i < records.size(); i++) {
            RecordedCorrection rec = records.get(i);
            if (methodFilter != null && !methodFilter.wireName.equals(rec.method)) {
                continue;
            }
            if (rec.geometry == null || !rec.geometry.isValid() || rec.tokens.isEmpty()) {
                continue;
            }
            List<WordCandidate> candidates = decoder.decode(
                    rec.tokens, trie, bigrams, rec.geometry, rec.prevWord);
            int rank = -1;
            for (int c = 0; c < candidates.size(); c++) {
                if (candidates.get(c).word != null
                        && candidates.get(c).word.equalsIgnoreCase(rec.correctedWord)) {
                    rank = c + 1;
                    break;
                }
            }

            total++;
            if (rank == 1) top1Hits++;
            if (rank >= 1 && rank <= 3) top3Hits++;

            MethodStats ms = byMethod.get(rec.method);
            if (ms == null) {
                ms = new MethodStats();
                byMethod.put(rec.method, ms);
            }
            ms.total++;
            if (rank == 1) ms.top1Hits++;
            if (rank >= 1 && rank <= 3) ms.top3Hits++;

            results.add(new ReplayCaseResult(rec, candidates, rank));
        }

        return new ReplayReport(total, top1Hits, top3Hits, byMethod, results);
    }

    @SuppressWarnings("unchecked")
    private static MultiGlideGeometry parseGeometry(Map<String, Object> obj) {
        float kw = asFloat(obj.get("kw"), 96f);
        float kh = asFloat(obj.get("kh"), 140f);
        boolean umlauts = asBoolean(obj.get("umlauts"), false);
        Object keysObj = obj.get("keys");
        if (!(keysObj instanceof Map)) return null;
        Map<String, Object> keysMap = (Map<String, Object>) keysObj;
        List<KeySpec> specs = new ArrayList<>(keysMap.size());
        for (Map.Entry<String, Object> entry : keysMap.entrySet()) {
            String keyLabel = entry.getKey();
            if (keyLabel == null || keyLabel.isEmpty()) continue;
            if (!(entry.getValue() instanceof List)) continue;
            List<Object> arr = (List<Object>) entry.getValue();
            if (arr.size() < 4) continue;
            char ch = keyLabel.charAt(0);
            specs.add(new KeySpec(
                    ch,
                    asFloat(arr.get(0), 0f),
                    asFloat(arr.get(1), 0f),
                    asFloat(arr.get(2), kw),
                    asFloat(arr.get(3), kh)));
        }
        MultiGlideGeometry geometry = new MultiGlideGeometry();
        geometry.setKeys(specs, kw, kh, umlauts);
        return geometry;
    }

    @SuppressWarnings("unchecked")
    private static RecordedCorrection parseCorrection(
            Map<String, Object> obj,
            int geomHash,
            MultiGlideGeometry geometry
    ) {
        Map<String, Object> tuning = obj.get("tuning") instanceof Map
                ? (Map<String, Object>) obj.get("tuning")
                : Collections.emptyMap();
        List<MultiGlideInputToken> tokens = parseTokens(obj.get("tokens"));
        return new RecordedCorrection(
                asLong(obj.get("ts"), 0L),
                asLong(obj.get("delayMs"), 0L),
                asString(obj.get("method"), ""),
                geomHash,
                asString(obj.get("lang"), ""),
                asStringList(obj.get("activeLangs")),
                asString(obj.get("original"), ""),
                asString(obj.get("corrected"), ""),
                asInt(obj.get("correctedRank"), -1),
                asString(obj.get("prevWord"), null),
                asStringList(obj.get("contextWords")),
                asString(obj.get("capsMode"), "AUTO"),
                asBoolean(obj.get("capFirst"), false),
                asInt(tuning.get("beamWidth"), GboardMultiGlideSettings.DEFAULT_BEAM_WIDTH),
                asFloat(tuning.get("geoExponent"), GboardMultiGlideSettings.DEFAULT_GEO_EXPONENT),
                asFloat(tuning.get("freqWeightFloor"), GboardMultiGlideSettings.DEFAULT_FREQ_WEIGHT_FLOOR),
                asFloat(tuning.get("beamFreqWeight"), GboardMultiGlideSettings.DEFAULT_BEAM_FREQ_WEIGHT),
                tokens,
                geometry);
    }

    @SuppressWarnings("unchecked")
    private static List<MultiGlideInputToken> parseTokens(Object tokensObj) {
        if (!(tokensObj instanceof List)) return Collections.emptyList();
        List<Object> rawList = (List<Object>) tokensObj;
        List<MultiGlideInputToken> tokens = new ArrayList<>(rawList.size());
        for (int i = 0; i < rawList.size(); i++) {
            if (!(rawList.get(i) instanceof Map)) continue;
            Map<String, Object> t = (Map<String, Object>) rawList.get(i);
            String kind = asString(t.get("kind"), "");
            int ptr = asInt(t.get("ptr"), 0);
            int st = asInt(t.get("st"), -1);
            long t0 = asLong(t.get("t0"), 0L);
            long t1 = asLong(t.get("t1"), 0L);
            if ("TAP".equals(kind)) {
                String chStr = asString(t.get("c"), "");
                char ch = chStr.isEmpty() ? '\0' : chStr.charAt(0);
                float x = asFloat(t.get("x"), 0f);
                float y = asFloat(t.get("y"), 0f);
                tokens.add(MultiGlideInputToken.tap(ptr, st, ch, x, y, t0, t1));
            } else if ("SWIPE".equals(kind)) {
                float len = asFloat(t.get("len"), 0f);
                List<TouchPoint> pts = parsePoints(t.get("pts"), ptr);
                List<KeyContact> contacts = parseContacts(t.get("contacts"));
                List<Dwell> dwells = parseDwells(t.get("dwells"));
                tokens.add(MultiGlideInputToken.swipe(
                        ptr, st, pts, len, t0, t1, contacts, dwells, false, false));
            }
        }
        return tokens;
    }

    @SuppressWarnings("unchecked")
    private static List<TouchPoint> parsePoints(Object ptsObj, int ptr) {
        if (!(ptsObj instanceof List)) return Collections.emptyList();
        List<Object> arr = (List<Object>) ptsObj;
        List<TouchPoint> pts = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            if (!(arr.get(i) instanceof List)) continue;
            List<Object> row = (List<Object>) arr.get(i);
            if (row.size() < 3) continue;
            long t = asLong(row.get(0), 0L);
            float x = asFloat(row.get(1), 0f);
            float y = asFloat(row.get(2), 0f);
            pts.add(new TouchPoint(x, y, t, ptr));
        }
        return pts;
    }

    @SuppressWarnings("unchecked")
    private static List<KeyContact> parseContacts(Object contactsObj) {
        if (!(contactsObj instanceof List)) return Collections.emptyList();
        List<Object> arr = (List<Object>) contactsObj;
        List<KeyContact> contacts = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            if (!(arr.get(i) instanceof List)) continue;
            List<Object> row = (List<Object>) arr.get(i);
            if (row.size() < 3) continue;
            String keyStr = asString(row.get(0), "");
            int code = -1;
            if (keyStr.length() == 1) {
                code = MultiGlideAlphabet.charIndex(keyStr.charAt(0));
            }
            if (code < 0) {
                try {
                    code = Integer.parseInt(keyStr);
                } catch (NumberFormatException ignored) {
                    code = -1;
                }
            }
            if (code >= 0) {
                contacts.add(new KeyContact(code, asLong(row.get(1), 0L), asLong(row.get(2), 0L)));
            }
        }
        return contacts;
    }

    @SuppressWarnings("unchecked")
    private static List<Dwell> parseDwells(Object dwellsObj) {
        if (!(dwellsObj instanceof List)) return Collections.emptyList();
        List<Object> arr = (List<Object>) dwellsObj;
        List<Dwell> dwells = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            if (!(arr.get(i) instanceof List)) continue;
            List<Object> row = (List<Object>) arr.get(i);
            if (row.size() < 4) continue;
            dwells.add(new Dwell(
                    asInt(row.get(0), 0),
                    asInt(row.get(1), 0),
                    asLong(row.get(2), 0L),
                    asLong(row.get(3), 0L)));
        }
        return dwells;
    }

    private static List<String> asStringList(Object obj) {
        if (!(obj instanceof List)) return Collections.emptyList();
        List<?> raw = (List<?>) obj;
        List<String> out = new ArrayList<>(raw.size());
        for (int i = 0; i < raw.size(); i++) {
            if (raw.get(i) != null) out.add(String.valueOf(raw.get(i)));
        }
        return out;
    }

    private static String asString(Object obj, String fallback) {
        return obj == null ? fallback : String.valueOf(obj);
    }

    private static int asInt(Object obj, int fallback) {
        return obj instanceof Number ? ((Number) obj).intValue() : fallback;
    }

    private static long asLong(Object obj, long fallback) {
        return obj instanceof Number ? ((Number) obj).longValue() : fallback;
    }

    private static float asFloat(Object obj, float fallback) {
        return obj instanceof Number ? ((Number) obj).floatValue() : fallback;
    }

    private static boolean asBoolean(Object obj, boolean fallback) {
        return obj instanceof Boolean ? (Boolean) obj : fallback;
    }

    private static final class JsonParser {
        private final String s;
        private int pos;

        JsonParser(String s) {
            this.s = s;
        }

        Object parseValue() {
            skipWhitespace();
            if (pos >= s.length()) return null;
            char c = s.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't' && s.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (c == 'f' && s.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            if (c == 'n' && s.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            return parseNumber();
        }

        private Map<String, Object> parseObject() {
            pos++; // '{'
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (pos < s.length() && s.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (pos < s.length()) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                if (pos < s.length() && s.charAt(pos) == ':') pos++;
                Object val = parseValue();
                map.put(key, val);
                skipWhitespace();
                if (pos < s.length() && s.charAt(pos) == ',') {
                    pos++;
                } else {
                    if (pos < s.length() && s.charAt(pos) == '}') pos++;
                    break;
                }
            }
            return map;
        }

        private List<Object> parseArray() {
            pos++; // '['
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (pos < s.length() && s.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (pos < s.length()) {
                list.add(parseValue());
                skipWhitespace();
                if (pos < s.length() && s.charAt(pos) == ',') {
                    pos++;
                } else {
                    if (pos < s.length() && s.charAt(pos) == ']') pos++;
                    break;
                }
            }
            return list;
        }

        private String parseString() {
            if (pos >= s.length() || s.charAt(pos) != '"') return "";
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') break;
                if (c == '\\' && pos < s.length()) {
                    char esc = s.charAt(pos++);
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (pos + 4 <= s.length()) {
                                sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                                pos += 4;
                            }
                            break;
                        default: sb.append(esc); break;
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        private Number parseNumber() {
            int start = pos;
            boolean isFloat = false;
            if (pos < s.length() && s.charAt(pos) == '-') pos++;
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (Character.isDigit(c)) {
                    pos++;
                } else if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                    isFloat = true;
                    pos++;
                } else {
                    break;
                }
            }
            String numStr = s.substring(start, pos);
            try {
                return isFloat ? (Number) Double.parseDouble(numStr) : Long.parseLong(numStr);
            } catch (NumberFormatException e) {
                return 0L;
            }
        }

        private void skipWhitespace() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }
    }
}
