package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Full-scale 3,000-case Real-World Noisy Bangladeshi ASR Benchmark runner (V40).
 *
 * <p>Pure-JDK JUnit test (zero Android/org.json dependencies) exercising the full offline Rambler
 * Bangla pipeline across 3,000 real multi-sentence utterances (YouTube podcasts/vlogs, Ben-10
 * dialects, fayez94 real code-mix, unpunctuated questions/statements, and 300 pure-English
 * negative guards). Emits {@code build/reports/production_benchmark_v40_real_asr.json} consumed by
 * {@code scripts/score_production_benchmark_v40.py} and enforces all 10 production gates.</p>
 */
public final class RamblerProductionBenchmarkV40Test {

    private static final int EXPECTED_TOTAL = 3000;
    private static final String BENCHMARK_REL_PATH =
            "tests/dictation/production_benchmark_v40_real_asr.jsonl";

    private static final class FailureRecord {
        final String id;
        final String category;
        final String mode;
        final String reason;
        final String input;
        final String actual;

        FailureRecord(String id, String category, String mode, String reason, String input, String actual) {
            this.id = id;
            this.category = category;
            this.mode = mode;
            this.reason = reason;
            this.input = input;
            this.actual = actual;
        }
    }

    @Test
    public void runProductionBenchmarkV40RealAsr3000() throws Exception {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 100000);
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 30000);
        assertTrue(GboardRamblerLoanRepair.loadBlockingForTesting() >= 500);
        assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000);
        assertTrue(GboardRamblerScriptFix.ensureDictionary() >= 20000);
        GboardRamblerCodeSwitchModel.preload();
        GboardRamblerPunctuation.preload();

        File repoRoot = findRepoRoot();
        assertNotNull("Could not locate repo root containing " + BENCHMARK_REL_PATH, repoRoot);
        File benchFile = new File(repoRoot, BENCHMARK_REL_PATH);
        assertTrue("Missing V40 benchmark file: " + benchFile, benchFile.isFile());

        List<Map<String, Object>> cases = readJsonl(benchFile);
        assertEquals("Expected exact 3,000 V40 cases", EXPECTED_TOTAL, cases.size());

        LinkedHashMap<String, int[]> catTotals = new LinkedHashMap<String, int[]>();
        LinkedHashMap<String, Integer> catFailLogged = new LinkedHashMap<String, Integer>();
        double[] latenciesMs = new double[cases.size()];
        int totalPassed = 0;
        int nfcPassed = 0;
        int wfPassed = 0;
        int idemPassed = 0;
        BenchmarkErrorMetrics errorMetrics = new BenchmarkErrorMetrics();
        List<FailureRecord> failures = new ArrayList<FailureRecord>();

        try {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
            GboardRamblerSegmentLock.resetPin();

            // Warm up JIT + all offline engines before timing
            for (int r = 0; r < 15; r++) {
                configureMode("pure_bn");
                executeMode("pure_bn", "আমি এখন ঢাকা থেকে কথা বলছি");
                configureMode("mixed");
                executeMode("mixed", "This is a warm up English sentence.");
                configureMode("pure_bn_autopunct_smart");
                executeMode("pure_bn_autopunct_smart", "তুমি কখন আসবে");
            }

            for (int i = 0; i < cases.size(); i++) {
                Map<String, Object> c = cases.get(i);
                String id = strField(c, "id");
                String cat = strField(c, "category");
                String mode = strField(c, "mode");
                String input = strField(c, "input");
                String expectedExact = strField(c, "expected_exact");
                String expectedEnd = strField(c, "expected_end");
                double minWordRatio = doubleField(c, "min_word_ratio", 0.80);
                List<String> mc = strListField(c, "must_contain");
                List<String> mnc = strListField(c, "must_not_contain");

                configureMode(mode);
                long t0 = System.nanoTime();
                String actual = executeMode(mode, input);
                long t1 = System.nanoTime();
                latenciesMs[i] = (t1 - t0) / 1_000_000.0;
                if (expectedExact != null && !expectedExact.isEmpty()) {
                    errorMetrics.record(expectedExact, actual);
                }

                String secondPass = executeMode(mode, actual);
                boolean isNfc = Normalizer.isNormalized(actual, Normalizer.Form.NFC);
                boolean isWf = RamblerProductionBenchmarkV38Test.isWellFormedBengali(actual);
                boolean isIdem = actual.equals(secondPass);
                if (isNfc) nfcPassed++;
                if (isWf) wfPassed++;
                if (isIdem) {
                    idemPassed++;
                } else {
                    failures.add(new FailureRecord(id, cat, mode, "non_idempotent(p2=" + secondPass + ")", input, actual));
                }

                String reason = evaluateCase(
                        input, actual, expectedExact, expectedEnd, mc, mnc, minWordRatio);
                int[] st = catTotals.get(cat);
                if (st == null) {
                    st = new int[2];
                    catTotals.put(cat, st);
                }
                st[0]++;
                if (reason == null) {
                    st[1]++;
                    totalPassed++;
                } else {
                    int logged = catFailLogged.containsKey(cat) ? catFailLogged.get(cat) : 0;
                    if (logged < 12) {
                        catFailLogged.put(cat, logged + 1);
                        failures.add(new FailureRecord(id, cat, mode, reason, input, actual));
                    }
                }
            }
        } finally {
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerScriptFix.setActiveGboardKeyboard("", "");
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(null);
            GboardRamblerSegmentLock.resetPin();
        }

        double[] sortedLat = Arrays.copyOf(latenciesMs, latenciesMs.length);
        Arrays.sort(sortedLat);
        double sum = 0.0;
        for (double v : sortedLat) sum += v;
        double meanMs = sum / sortedLat.length;
        double p95Ms = sortedLat[(int) Math.min(sortedLat.length - 1, Math.floor(sortedLat.length * 0.95))];
        double maxMs = sortedLat[sortedLat.length - 1];

        File reportFile = new File("build/reports/production_benchmark_v40_real_asr.json");
        writeJsonReport(
                reportFile, cases.size(), totalPassed, catTotals,
                nfcPassed, wfPassed, idemPassed, meanMs, p95Ms, maxMs, errorMetrics, failures);

        System.out.println(String.format(
                Locale.US,
                "V40_BENCHMARK total=%d passed=%d nfc=%d wf=%d idem=%d "
                        + "error_metrics(cases=%d raw_wer=%.4f raw_cer=%.4f norm_wer=%.4f norm_cer=%.4f) "
                        + "latency(mean=%.3fms p95=%.3fms max=%.3fms)",
                cases.size(), totalPassed, nfcPassed, wfPassed, idemPassed,
                errorMetrics.getScoredCases(),
                errorMetrics.getRawWer(), errorMetrics.getRawCer(),
                errorMetrics.getNormWer(), errorMetrics.getNormCer(),
                meanMs, p95Ms, maxMs));

        int[] enSt = catTotals.get("V40_pure_english_guard");
        assertEquals("Pure-English 0.00% FP violated", enSt[0], enSt[1]);
        assertEquals("NFC invariant violated", cases.size(), nfcPassed);
        assertEquals("Bengali well-formedness violated", cases.size(), wfPassed);
        assertEquals("Pipeline idempotency violated", cases.size(), idemPassed);

        int[] longSt = catTotals.get("V40_long_spoken_bd");
        assertTrue(
                "Long spoken BD preservation < 99.0%: " + longSt[1] + "/" + longSt[0],
                longSt[1] >= longSt[0] * 0.99);
        int[] repSt = catTotals.get("V40_noisy_asr_repairs");
        assertTrue(
                "Noisy ASR repair recall < 90.0%: " + repSt[1] + "/" + repSt[0],
                repSt[1] >= repSt[0] * 0.90);
        int[] cmSt = catTotals.get("V40_real_codemix_bd");
        assertTrue(
                "Real BD code-mix preservation < 95.0%: " + cmSt[1] + "/" + cmSt[0],
                cmSt[1] >= cmSt[0] * 0.95);
        int[] ptSt = catTotals.get("V40_unpunctuated_bd");
        assertTrue(
                "Unpunctuated BD accuracy < 80.0%: " + ptSt[1] + "/" + ptSt[0],
                ptSt[1] >= ptSt[0] * 0.80);
        assertTrue("Mean latency > 2.5ms: " + meanMs, meanMs <= 2.5);
        assertTrue("P95 latency > 8.0ms: " + p95Ms, p95Ms <= 8.0);
        assertTrue("Max latency > 150.0ms: " + maxMs, maxMs <= 150.0);
    }

    private static void configureMode(String mode) {
        if ("mixed".equals(mode)) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                    GboardRamblerPunctuation.MODE_OFF);
        } else if ("pure_bn_autopunct_smart".equals(mode)) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                    GboardRamblerPunctuation.MODE_SMART);
        } else {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                    GboardRamblerPunctuation.MODE_OFF);
        }
    }

    private static String executeMode(String mode, String input) {
        String out = GboardRamblerScriptFix.processVoice(input);
        if (out == null) {
            out = "";
        }
        if ("pure_bn_autopunct_smart".equals(mode)) {
            out = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                    out, GboardRamblerPunctuation.MODE_SMART, true);
        }
        return out == null ? "" : out;
    }

    private static String evaluateCase(
            String input,
            String actual,
            String expectedExact,
            String expectedEnd,
            List<String> mc,
            List<String> mnc,
            double minWordRatio) {
        if (actual == null || actual.trim().isEmpty()) {
            return "empty_output";
        }
        if (expectedExact != null && !expectedExact.isEmpty()) {
            return expectedExact.equals(actual) ? null : "exact_mismatch";
        }
        int inWords = countWords(input);
        int outWords = countWords(actual);
        if (inWords > 0 && outWords < (int) Math.floor(inWords * minWordRatio)) {
            return "word_drop(" + outWords + "/" + inWords + ")";
        }
        if (expectedEnd != null && !expectedEnd.isEmpty() && !actual.trim().endsWith(expectedEnd)) {
            return "end_punct_mismatch(exp=" + expectedEnd + ")";
        }
        for (String needle : mc) {
            if (!needle.isEmpty() && !actual.contains(needle)) {
                return "missing(" + needle + ")";
            }
        }
        for (String bad : mnc) {
            if (!bad.isEmpty() && containsWholeToken(actual, bad)) {
                return "forbidden(" + bad + ")";
            }
        }
        return null;
    }

    private static boolean containsWholeToken(String text, String needle) {
        int idx = 0;
        int nLen = needle.length();
        int tLen = text.length();
        while ((idx = text.indexOf(needle, idx)) >= 0) {
            boolean leftOk = idx == 0 || !isWordChar(text.charAt(idx - 1));
            int end = idx + nLen;
            boolean rightOk = end == tLen || !isWordChar(text.charAt(end));
            if (leftOk && rightOk) {
                return true;
            }
            idx += 1;
        }
        return false;
    }

    private static boolean isWordChar(char c) {
        return (c >= '\u0980' && c <= '\u09FF')
                || (c >= 'A' && c <= 'Z')
                || (c >= 'a' && c <= 'z')
                || (c >= '0' && c <= '9');
    }

    private static int countWords(String s) {
        String t = s == null ? "" : s.trim();
        return t.isEmpty() ? 0 : t.split("\\s+").length;
    }

    private static File findRepoRoot() {
        File dir = new File(".").getAbsoluteFile();
        for (int i = 0; i < 8 && dir != null; i++) {
            if (new File(dir, BENCHMARK_REL_PATH).isFile()) {
                return dir;
            }
            dir = dir.getParentFile();
        }
        return null;
    }

    // ---- Minimal pure-JDK JSONL reader & JSON report writer (zero Android/org.json dependency) ----

    private static List<Map<String, Object>> readJsonl(File file) throws Exception {
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>(EXPECTED_TOTAL);
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    rows.add(new MiniJsonParser(line).parseObject());
                }
            }
        }
        return rows;
    }

    private static String strField(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v instanceof String ? (String) v : "";
    }

    private static double doubleField(Map<String, Object> m, String key, double def) {
        Object v = m.get(key);
        return v instanceof Number ? ((Number) v).doubleValue() : def;
    }

    @SuppressWarnings("unchecked")
    private static List<String> strListField(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (!(v instanceof List<?>)) {
            return Collections.emptyList();
        }
        List<?> raw = (List<?>) v;
        List<String> out = new ArrayList<String>(raw.size());
        for (Object item : raw) {
            if (item instanceof String) {
                out.add((String) item);
            }
        }
        return out;
    }

    private static void writeJsonReport(
            File outFile,
            int total,
            int passed,
            Map<String, int[]> catTotals,
            int nfcPassed,
            int wfPassed,
            int idemPassed,
            double meanMs,
            double p95Ms,
            double maxMs,
            BenchmarkErrorMetrics errorMetrics,
            List<FailureRecord> failures) throws Exception {
        File parent = outFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        StringBuilder sb = new StringBuilder(8192);
        sb.append("{\n");
        sb.append("  \"curated\": {\n");
        sb.append("    \"total\": ").append(total).append(",\n");
        sb.append("    \"passed\": ").append(passed).append(",\n");
        sb.append("    \"failed\": ").append(total - passed).append(",\n");
        sb.append("    \"categories\": {\n");
        int ci = 0;
        for (Map.Entry<String, int[]> e : catTotals.entrySet()) {
            sb.append("      ").append(jsonStr(e.getKey())).append(": {\"total\": ")
                    .append(e.getValue()[0]).append(", \"passed\": ").append(e.getValue()[1]).append('}');
            if (++ci < catTotals.size()) sb.append(',');
            sb.append('\n');
        }
        sb.append("    }\n  },\n");
        sb.append("  \"invariants\": {\n");
        sb.append("    \"total_checked\": ").append(total).append(",\n");
        sb.append("    \"nfc_passed\": ").append(nfcPassed).append(",\n");
        sb.append("    \"nfc_violations\": ").append(total - nfcPassed).append(",\n");
        sb.append("    \"well_formed_passed\": ").append(wfPassed).append(",\n");
        sb.append("    \"well_formed_violations\": ").append(total - wfPassed).append(",\n");
        sb.append("    \"idempotent_passed\": ").append(idemPassed).append(",\n");
        sb.append("    \"idempotent_violations\": ").append(total - idemPassed).append('\n');
        sb.append("  },\n");
        sb.append("  \"latency_ms\": {\n");
        sb.append("    \"samples\": ").append(total).append(",\n");
        sb.append(String.format(Locale.US, "    \"mean\": %.4f,\n", meanMs));
        sb.append(String.format(Locale.US, "    \"p95\": %.4f,\n", p95Ms));
        sb.append(String.format(Locale.US, "    \"max\": %.4f\n", maxMs));
        sb.append("  },\n");
        sb.append(errorMetrics.toJsonBlock("  ")).append(",\n");
        sb.append("  \"failures\": [\n");
        for (int i = 0; i < failures.size(); i++) {
            FailureRecord f = failures.get(i);
            sb.append("    {\"id\": ").append(jsonStr(f.id))
                    .append(", \"category\": ").append(jsonStr(f.category))
                    .append(", \"mode\": ").append(jsonStr(f.mode))
                    .append(", \"reason\": ").append(jsonStr(f.reason))
                    .append(", \"input\": ").append(jsonStr(f.input))
                    .append(", \"actual\": ").append(jsonStr(f.actual)).append('}');
            if (i + 1 < failures.size()) sb.append(',');
            sb.append('\n');
        }
        sb.append("  ]\n}\n");
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outFile), StandardCharsets.UTF_8))) {
            bw.write(sb.toString());
        }
    }

    private static String jsonStr(String s) {
        if (s == null) return "\"\"";
        StringBuilder sb = new StringBuilder(s.length() + 8);
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') sb.append("\\\"");
            else if (c == '\\') sb.append("\\\\");
            else if (c == '\n') sb.append("\\n");
            else if (c == '\r') sb.append("\\r");
            else if (c == '\t') sb.append("\\t");
            else if (c < 0x20) sb.append(String.format(Locale.US, "\\u%04x", (int) c));
            else sb.append(c);
        }
        sb.append('"');
        return sb.toString();
    }

    private static final class MiniJsonParser {
        private final String s;
        private int pos;

        MiniJsonParser(String s) {
            this.s = s;
        }

        Map<String, Object> parseObject() {
            skipWs();
            expect('{');
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            skipWs();
            if (peek() == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWs();
                String key = parseString();
                skipWs();
                expect(':');
                Object val = parseValue();
                map.put(key, val);
                skipWs();
                char c = peek();
                if (c == ',') {
                    pos++;
                } else if (c == '}') {
                    pos++;
                    return map;
                } else {
                    throw new IllegalArgumentException("Expected ',' or '}' at " + pos);
                }
            }
        }

        private Object parseValue() {
            skipWs();
            char c = peek();
            if (c == '"') return parseString();
            if (c == '[') return parseArray();
            if (c == '{') return parseObject();
            if (c == 't') { pos += 4; return Boolean.TRUE; }
            if (c == 'f') { pos += 5; return Boolean.FALSE; }
            if (c == 'n') { pos += 4; return null; }
            int start = pos;
            while (pos < s.length()) {
                char ch = s.charAt(pos);
                if ((ch >= '0' && ch <= '9') || ch == '-' || ch == '+' || ch == '.' || ch == 'e' || ch == 'E') {
                    pos++;
                } else {
                    break;
                }
            }
            return Double.valueOf(s.substring(start, pos));
        }

        private List<Object> parseArray() {
            expect('[');
            List<Object> list = new ArrayList<Object>();
            skipWs();
            if (peek() == ']') {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWs();
                char c = peek();
                if (c == ',') {
                    pos++;
                } else if (c == ']') {
                    pos++;
                    return list;
                } else {
                    throw new IllegalArgumentException("Expected ',' or ']' at " + pos);
                }
            }
        }

        private String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char esc = s.charAt(pos++);
                    if (esc == '"' || esc == '\\' || esc == '/') sb.append(esc);
                    else if (esc == 'n') sb.append('\n');
                    else if (esc == 'r') sb.append('\r');
                    else if (esc == 't') sb.append('\t');
                    else if (esc == 'b') sb.append('\b');
                    else if (esc == 'f') sb.append('\f');
                    else if (esc == 'u') {
                        int code = Integer.parseInt(s.substring(pos, pos + 4), 16);
                        pos += 4;
                        sb.append((char) code);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated JSON string");
        }

        private void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }

        private char peek() {
            return pos < s.length() ? s.charAt(pos) : '\0';
        }

        private void expect(char expected) {
            if (pos >= s.length() || s.charAt(pos) != expected) {
                throw new IllegalArgumentException("Expected '" + expected + "' at " + pos);
            }
            pos++;
        }
    }
}
