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
 * Production accuracy, zero-false-positive, Unicode well-formedness, idempotency, ML readiness,
 * and latency benchmark runner for Rambler Bangla v37.2.0 (v38 suite).
 *
 * <p>Executes all 2,300 curated cases in {@code tests/dictation/production_benchmark_v38.jsonl}
 * across C1-C14 and all 8 pipeline modes ({@code pure_bn}, {@code mixed}, {@code en},
 * {@code pure_bn_ascii_digits}, {@code pure_bn_autopunct_smart}, {@code pure_bn_autopunct_dari},
 * {@code pure_bn_itn}, {@code pure_bn_spoken_cmd}) plus all 353 untouched gold utterances in
 * {@code tests/dictation/bangla_eval.jsonl} (2,653 total cases), writes a structured JSON report
 * to {@code build/reports/production_benchmark_v38.json}, and asserts 100.0% pass across all 14
 * production gates.</p>
 */
public final class RamblerProductionBenchmarkV38Test {

    private static final int EXPECTED_CURATED_TOTAL = 2300;
    private static final int EXPECTED_EVAL_TOTAL = 353;
    private static final int EXPECTED_EVAL_BN = 275;
    private static final int EXPECTED_EVAL_MIXED = 78;

    private static final class FailureRecord {
        final String id;
        final String category;
        final String mode;
        final String reason;
        final String input;
        final String expected;
        final String actual;

        FailureRecord(
                String id,
                String category,
                String mode,
                String reason,
                String input,
                String expected,
                String actual) {
            this.id = id;
            this.category = category;
            this.mode = mode;
            this.reason = reason;
            this.input = input;
            this.expected = expected;
            this.actual = actual;
        }
    }

    private static final class CategoryStats {
        int total;
        int passed;
        int failed;
    }

    @Test
    public void runFull2653CaseProductionBenchmarkAndEmitReport() throws Exception {
        int lexiconWords = GboardRamblerBanglaLexicon.loadBlockingForTesting();
        int lmVocab = GboardRamblerBanglaLM.loadBlockingForTesting();
        int loanTableEntries = GboardRamblerLoanSpell.loanTableSize();
        int banglishEntries = GboardRamblerLoanSpell.banglishTableSize();
        int englishWords = GboardRamblerScriptFix.ensureDictionary();
        GboardRamblerCodeSwitchModel.preload();
        GboardRamblerPunctuation.preload();
        boolean csCrfLoaded = GboardRamblerCodeSwitchModel.isLoaded();
        boolean autoPunctLoaded = GboardRamblerPunctuation.isLoaded();

        assertTrue("Lexicon must carry >= 150,000 words, got " + lexiconWords, lexiconWords >= 150000);
        assertTrue("Context LM must carry >= 30,000 vocab, got " + lmVocab, lmVocab >= 30000);
        assertTrue("Loan table must carry >= 20,000 entries, got " + loanTableEntries, loanTableEntries >= 20000);
        assertTrue("Banglish table must carry >= 24,000 entries, got " + banglishEntries, banglishEntries >= 24000);
        assertTrue("English dictionary must be loaded, got " + englishWords, englishWords >= 20000);
        assertTrue("Code-Switch CRF model (RBCS v1) must be loaded", csCrfLoaded);
        assertTrue("Auto-Punctuation model (RBPN v1) must be loaded", autoPunctLoaded);

        File repoRoot = findRepoRoot();
        assertNotNull("Could not locate repository root containing tests/dictation/production_benchmark_v38.jsonl",
                repoRoot);
        File benchmarkFile = new File(repoRoot, "tests/dictation/production_benchmark_v38.jsonl");
        File evalFile = new File(repoRoot, "tests/dictation/bangla_eval.jsonl");
        assertTrue("Missing benchmark JSONL: " + benchmarkFile, benchmarkFile.isFile());
        assertTrue("Missing eval JSONL: " + evalFile, evalFile.isFile());

        List<Map<String, Object>> curatedCases = readJsonl(benchmarkFile);
        List<Map<String, Object>> evalCases = readJsonl(evalFile);
        assertEquals("Expected 2300 curated benchmark cases", EXPECTED_CURATED_TOTAL, curatedCases.size());
        assertEquals("Expected 353 bangla_eval.jsonl utterances", EXPECTED_EVAL_TOTAL, evalCases.size());

        List<FailureRecord> failures = new ArrayList<>();
        LinkedHashMap<String, CategoryStats> catStats = new LinkedHashMap<>();
        int curatedPassed = 0;
        int curatedFailed = 0;

        int c7PosTotal = 0;
        int c7PosPassed = 0;
        int c7NegTotal = 0;
        int c7NegPassed = 0;
        int c7NegFp = 0;

        int c13ItnTotal = 0;
        int c13ItnPassed = 0;
        int c13SpokenTotal = 0;
        int c13SpokenPassed = 0;

        int c14SmartTotal = 0;
        int c14SmartPassed = 0;
        int c14DariTotal = 0;
        int c14DariPassed = 0;
        int c14RblmTotal = 0;
        int c14RblmPassed = 0;

        int evalBnTotal = 0;
        int evalBnPassed = 0;
        int evalBnFp = 0;
        int evalMixedTotal = 0;
        int evalMixedPassed = 0;
        int evalMixedFailed = 0;

        int totalChecked = 0;
        int nfcPassed = 0;
        int nfcViolations = 0;
        int wellFormedPassed = 0;
        int wellFormedViolations = 0;
        int idempotentPassed = 0;
        int idempotentViolations = 0;

        double[] latenciesMs = new double[curatedCases.size() + evalCases.size()];
        int latIdx = 0;

        try {
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
            GboardRamblerSegmentLock.resetPin();

            // JIT warmup across all 8 modes before collecting latency telemetry
            warmupPipeline();

            // 1. Execute all 2,300 curated benchmark cases
            for (Map<String, Object> item : curatedCases) {
                String id = strField(item, "id");
                String category = strField(item, "category");
                String mode = strField(item, "mode");
                String input = strField(item, "input");
                String expected = strField(item, "expected");
                List<String> mustContain = strListField(item, "must_contain");
                List<String> mustNotContain = strListField(item, "must_not_contain");
                boolean exact = boolField(item, "exact");

                CategoryStats st = catStats.get(category);
                if (st == null) {
                    st = new CategoryStats();
                    catStats.put(category, st);
                }
                st.total++;

                boolean isC7Pos = "C7_context_lm_homophones".equals(category) && id.startsWith("c7-pos-");
                boolean isC7Neg = "C7_context_lm_homophones".equals(category) && id.startsWith("c7-neg-");
                if (isC7Pos) {
                    c7PosTotal++;
                } else if (isC7Neg) {
                    c7NegTotal++;
                }

                boolean isC13Itn = "C13_bangla_itn_and_spoken_commands".equals(category)
                        && "pure_bn_itn".equals(mode);
                boolean isC13Spoken = "C13_bangla_itn_and_spoken_commands".equals(category)
                        && "pure_bn_spoken_cmd".equals(mode);
                if (isC13Itn) {
                    c13ItnTotal++;
                } else if (isC13Spoken) {
                    c13SpokenTotal++;
                }

                boolean isC14Smart = "C14_auto_punctuation_and_rblm_v3".equals(category)
                        && "pure_bn_autopunct_smart".equals(mode);
                boolean isC14Dari = "C14_auto_punctuation_and_rblm_v3".equals(category)
                        && "pure_bn_autopunct_dari".equals(mode);
                boolean isC14Rblm = "C14_auto_punctuation_and_rblm_v3".equals(category)
                        && "pure_bn".equals(mode);
                if (isC14Smart) {
                    c14SmartTotal++;
                } else if (isC14Dari) {
                    c14DariTotal++;
                } else if (isC14Rblm) {
                    c14RblmTotal++;
                }

                configureMode(mode);
                long t0 = System.nanoTime();
                String actual = executeMode(mode, input);
                long t1 = System.nanoTime();
                latenciesMs[latIdx++] = (t1 - t0) / 1_000_000.0;
                if (actual == null) {
                    actual = "";
                }

                String secondPass = executeMode(mode, actual);
                if (secondPass == null) {
                    secondPass = "";
                }

                totalChecked++;
                boolean isNfc = Normalizer.isNormalized(actual, Normalizer.Form.NFC);
                boolean isWellFormed = isWellFormedBengali(actual);
                boolean isIdempotent = actual.equals(secondPass);

                if (isNfc) {
                    nfcPassed++;
                } else {
                    nfcViolations++;
                }
                if (isWellFormed) {
                    wellFormedPassed++;
                } else {
                    wellFormedViolations++;
                }
                if (isIdempotent) {
                    idempotentPassed++;
                } else {
                    idempotentViolations++;
                }

                String reason = evaluateCase(exact, expected, mustContain, mustNotContain, actual);
                if (reason == null && !isNfc) {
                    reason = "output not Unicode NFC";
                }
                if (reason == null && !isWellFormed) {
                    reason = "output fails Bengali well-formedness";
                }
                if (reason == null && !isIdempotent) {
                    reason = "pipeline not idempotent: f(f(x))=" + secondPass;
                }

                if (reason == null) {
                    curatedPassed++;
                    st.passed++;
                    if (isC7Pos) {
                        c7PosPassed++;
                    } else if (isC7Neg) {
                        c7NegPassed++;
                    } else if (isC13Itn) {
                        c13ItnPassed++;
                    } else if (isC13Spoken) {
                        c13SpokenPassed++;
                    } else if (isC14Smart) {
                        c14SmartPassed++;
                    } else if (isC14Dari) {
                        c14DariPassed++;
                    } else if (isC14Rblm) {
                        c14RblmPassed++;
                    }
                } else {
                    curatedFailed++;
                    st.failed++;
                    if (isC7Neg) {
                        c7NegFp++;
                    }
                    failures.add(new FailureRecord(id, category, mode, reason, input, expected, actual));
                }
            }

            // 2. Execute all 353 gold utterances in tests/dictation/bangla_eval.jsonl
            for (Map<String, Object> item : evalCases) {
                String id = strField(item, "id");
                String lang = strField(item, "lang");
                String say = strField(item, "say");
                boolean isBn = "bn".equals(lang);
                String mode = isBn ? "pure_bn" : "mixed";

                configureMode(mode);
                long t0 = System.nanoTime();
                String actual = executeMode(mode, say);
                long t1 = System.nanoTime();
                latenciesMs[latIdx++] = (t1 - t0) / 1_000_000.0;
                if (actual == null) {
                    actual = "";
                }

                String secondPass = executeMode(mode, actual);
                if (secondPass == null) {
                    secondPass = "";
                }

                totalChecked++;
                boolean isNfc = Normalizer.isNormalized(actual, Normalizer.Form.NFC);
                boolean isWellFormed = isWellFormedBengali(actual);
                boolean isIdempotent = actual.equals(secondPass);

                if (isNfc) {
                    nfcPassed++;
                } else {
                    nfcViolations++;
                }
                if (isWellFormed) {
                    wellFormedPassed++;
                } else {
                    wellFormedViolations++;
                }
                if (isIdempotent) {
                    idempotentPassed++;
                } else {
                    idempotentViolations++;
                }

                String reason = null;
                if (!actual.equals(say)) {
                    reason = isBn ? "gold bn false-positive alteration" : "gold mixed alteration";
                } else if (!isNfc) {
                    reason = "output not Unicode NFC";
                } else if (!isWellFormed) {
                    reason = "output fails Bengali well-formedness";
                } else if (!isIdempotent) {
                    reason = "pipeline not idempotent: f(f(x))=" + secondPass;
                }

                if (isBn) {
                    evalBnTotal++;
                    if (reason == null) {
                        evalBnPassed++;
                    } else {
                        evalBnFp++;
                        failures.add(new FailureRecord(id, "bangla_eval_bn", mode, reason, say, say, actual));
                    }
                } else {
                    evalMixedTotal++;
                    if (reason == null) {
                        evalMixedPassed++;
                    } else {
                        evalMixedFailed++;
                        failures.add(new FailureRecord(id, "bangla_eval_mixed", mode, reason, say, say, actual));
                    }
                }
            }
        } finally {
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(null);
            GboardRamblerScriptFix.jvmLayoutKind = 0;
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
            GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
            GboardRamblerSegmentLock.resetPin();
        }

        // Compute latency distribution
        double[] sortedLat = Arrays.copyOf(latenciesMs, latIdx);
        Arrays.sort(sortedLat);
        double sumLat = 0.0;
        for (double v : sortedLat) {
            sumLat += v;
        }
        double meanMs = sortedLat.length == 0 ? 0.0 : sumLat / sortedLat.length;
        double p50Ms = percentile(sortedLat, 0.50);
        double p95Ms = percentile(sortedLat, 0.95);
        double p99Ms = percentile(sortedLat, 0.99);
        double maxMs = sortedLat.length == 0 ? 0.0 : sortedLat[sortedLat.length - 1];

        String reportJson = buildReportJson(
                lexiconWords,
                lmVocab,
                loanTableEntries,
                englishWords,
                csCrfLoaded,
                autoPunctLoaded,
                curatedCases.size(),
                curatedPassed,
                curatedFailed,
                catStats,
                c7PosTotal,
                c7PosPassed,
                c7NegTotal,
                c7NegPassed,
                c7NegFp,
                c13ItnTotal,
                c13ItnPassed,
                c13SpokenTotal,
                c13SpokenPassed,
                c14SmartTotal,
                c14SmartPassed,
                c14DariTotal,
                c14DariPassed,
                c14RblmTotal,
                c14RblmPassed,
                evalCases.size(),
                evalBnTotal,
                evalBnPassed,
                evalBnFp,
                evalMixedTotal,
                evalMixedPassed,
                evalMixedFailed,
                totalChecked,
                nfcPassed,
                nfcViolations,
                wellFormedPassed,
                wellFormedViolations,
                idempotentPassed,
                idempotentViolations,
                latIdx,
                meanMs,
                p50Ms,
                p95Ms,
                p99Ms,
                maxMs,
                failures);

        // Write report to module build/reports AND root build/reports
        File moduleReport = new File("build/reports/production_benchmark_v38.json").getAbsoluteFile();
        writeUtf8File(moduleReport, reportJson);
        File rootReport = new File(repoRoot, "build/reports/production_benchmark_v38.json").getAbsoluteFile();
        if (!rootReport.equals(moduleReport)) {
            writeUtf8File(rootReport, reportJson);
        }

        System.out.println(String.format(
                Locale.US,
                "RamblerProductionBenchmarkV38Test: curated=%d/%d eval_bn=%d/%d (fp=%d) eval_mixed=%d/%d "
                        + "nfc=%d/%d well_formed=%d/%d idempotent=%d/%d latency_ms(mean=%.3f p50=%.3f p95=%.3f max=%.3f) report=%s",
                curatedPassed, curatedCases.size(),
                evalBnPassed, evalBnTotal, evalBnFp,
                evalMixedPassed, evalMixedTotal,
                nfcPassed, totalChecked,
                wellFormedPassed, totalChecked,
                idempotentPassed, totalChecked,
                meanMs, p50Ms, p95Ms, maxMs,
                moduleReport.getPath()));

        assertEquals("Expected 275 gold bn eval utterances", EXPECTED_EVAL_BN, evalBnTotal);
        assertEquals("Expected 78 gold mixed eval utterances", EXPECTED_EVAL_MIXED, evalMixedTotal);

        if (!failures.isEmpty()) {
            StringBuilder msg = new StringBuilder();
            msg.append("Production benchmark v38 had ").append(failures.size())
                    .append(" failure(s) out of ").append(totalChecked)
                    .append(" cases (report written to ").append(moduleReport.getPath()).append("):\n");
            int limit = Math.min(30, failures.size());
            for (int i = 0; i < limit; i++) {
                FailureRecord f = failures.get(i);
                msg.append("  ").append(i + 1).append(". [").append(f.id).append(" | ")
                        .append(f.category).append(" | ").append(f.mode).append("] ")
                        .append(f.reason)
                        .append("\n     in : ").append(f.input)
                        .append("\n     exp: ").append(f.expected)
                        .append("\n     got: ").append(f.actual).append('\n');
            }
            if (failures.size() > limit) {
                msg.append("  ... and ").append(failures.size() - limit)
                        .append(" more (see JSON report).\n");
            }
            org.junit.Assert.fail(msg.toString());
        }

        assertEquals("NFC violations must be 0", 0, nfcViolations);
        assertEquals("Well-formedness violations must be 0", 0, wellFormedViolations);
        assertEquals("Idempotency violations must be 0", 0, idempotentViolations);
    }

    private static void configureMode(String mode) {
        if ("pure_bn".equals(mode) || "pure_bn_itn".equals(mode) || "pure_bn_spoken_cmd".equals(mode)) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                    GboardRamblerPunctuation.MODE_OFF);
        } else if ("pure_bn_ascii_digits".equals(mode)) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.FALSE);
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
        } else if ("pure_bn_autopunct_dari".equals(mode)) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                    GboardRamblerPunctuation.MODE_DARI_ONLY);
        } else if ("mixed".equals(mode)) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                    GboardRamblerPunctuation.MODE_OFF);
        } else if ("en".equals(mode)) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
            GboardRamblerScriptFix.jvmLayoutKind = 3;
            GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
            GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
            GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                    GboardRamblerPunctuation.MODE_OFF);
        } else {
            throw new IllegalArgumentException("Unknown benchmark mode: " + mode);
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
        } else if ("pure_bn_autopunct_dari".equals(mode)) {
            out = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                    out, GboardRamblerPunctuation.MODE_DARI_ONLY, true);
        } else if ("pure_bn_spoken_cmd".equals(mode)) {
            out = GboardRamblerSpokenCommands.apply(out, true);
        }
        return out == null ? "" : out;
    }

    private static void warmupPipeline() {
        String[][] samples = new String[][] {
                {"pure_bn", "আমি আজ সকালে বাড়ি যাব।"},
                {"pure_bn", "সে কাজটা করতে পাড়ে এবং আমার অফিসে অনেক কাজ আসে।"},
                {"pure_bn", "Ami new dark mode update test korbo, https://example.org/docs 5pm 37.2.0 192.168.1.1."},
                {"pure_bn", "I don\u2019t know his name, bkash nagad foodpanda chatgpt."},
                {"pure_bn_ascii_digits", "আজ 25 তারিখ, 500tk লাগবে।"},
                {"pure_bn_itn", "সকালে সাড়ে পাঁচটায় দুই হাজার পাঁচশো টাকা জিরো ওয়ান সেভেন ওয়ান টু।"},
                {"pure_bn_spoken_cmd", "আমি আজ আসব নতুন লাইন তুমি ভুল শেষ শব্দ মুছো থেকো।"},
                {"pure_bn_autopunct_smart", "আমি আজ সকালে অফিসে গিয়েছিলাম"},
                {"pure_bn_autopunct_dari", "আমরা আগামী সপ্তাহে খুলনা যাব"},
                {"mixed", "Ami new dark mode update test korbo, black hat vs amar hat."},
                {"mixed", "Please check my GitHub pull request before deploying today."},
                {"en", "The offline speech recognition runs entirely on device."}
        };
        for (int round = 0; round < 25; round++) {
            for (String[] pair : samples) {
                configureMode(pair[0]);
                executeMode(pair[0], pair[1]);
            }
        }
    }

    private static String evaluateCase(
            boolean exact,
            String expected,
            List<String> mustContain,
            List<String> mustNotContain,
            String actual) {
        if (exact && !actual.equals(expected)) {
            return "exact mismatch";
        }
        for (String needle : mustContain) {
            if (!actual.contains(needle)) {
                return "missing must_contain: " + needle;
            }
        }
        for (String forbidden : mustNotContain) {
            if (actual.contains(forbidden)) {
                return "present must_not_contain: " + forbidden;
            }
        }
        return null;
    }

    static boolean isWellFormedBengali(String text) {
        if (text == null || text.isEmpty()) {
            return true;
        }
        int n = text.length();
        for (int i = 0; i < n; i++) {
            char c = text.charAt(i);
            if (isBnSign(c)) {
                if (i == 0 || !isBnBase(text.charAt(i - 1))) {
                    return false;
                }
            }
            if (c == '\u09bc' && i > 0) {
                char prev = text.charAt(i - 1);
                if (prev == '\u09bc' || prev == '\u09dc' || prev == '\u09dd' || prev == '\u09df') {
                    return false;
                }
            }
            if (c == '\u09df' && i > 0 && text.charAt(i - 1) == '\u09cd') {
                return false;
            }
            if (c == '\u09bc' && i >= 2 && text.charAt(i - 1) == '\u09af' && text.charAt(i - 2) == '\u09cd') {
                return false;
            }
            if (c == '\u09cd') {
                if (i + 1 == n || !isBnWordChar(text.charAt(i + 1))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isBnSign(char c) {
        return (c >= '\u09be' && c <= '\u09cc') || c == '\u09d7';
    }

    private static boolean isBnBase(char c) {
        return (c >= '\u0995' && c <= '\u09b9')
                || (c >= '\u09dc' && c <= '\u09df')
                || c == '\u09bc';
    }

    private static boolean isBnWordChar(char c) {
        if (c >= '\u0980' && c <= '\u09ff') {
            if (c >= '\u09e6' && c <= '\u09ef') {
                return false;
            }
            return c != '\u0964' && c != '\u0965' && c != '\u09f7';
        }
        return c == '\u200c' || c == '\u200d';
    }

    private static double percentile(double[] sorted, double p) {
        if (sorted.length == 0) {
            return 0.0;
        }
        int idx = (int) Math.ceil(p * sorted.length) - 1;
        if (idx < 0) {
            idx = 0;
        } else if (idx >= sorted.length) {
            idx = sorted.length - 1;
        }
        return sorted[idx];
    }

    private static File findRepoRoot() {
        File dir = new File(".").getAbsoluteFile();
        for (int i = 0; i < 8 && dir != null; i++) {
            File marker = new File(dir, "tests/dictation/production_benchmark_v38.jsonl");
            if (marker.isFile()) {
                return dir;
            }
            dir = dir.getParentFile();
        }
        return null;
    }

    private static List<Map<String, Object>> readJsonl(File file) throws Exception {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                Object parsed = new MiniJsonParser(trimmed).parseValue();
                if (!(parsed instanceof Map)) {
                    throw new IllegalArgumentException(file.getName() + ":" + lineNo + " expected JSON object");
                }
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) parsed;
                rows.add(map);
            }
        }
        return rows;
    }

    private static String strField(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (!(v instanceof String)) {
            throw new IllegalArgumentException("Expected string field '" + key + "'");
        }
        return (String) v;
    }

    private static boolean boolField(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (!(v instanceof Boolean)) {
            throw new IllegalArgumentException("Expected boolean field '" + key + "'");
        }
        return (Boolean) v;
    }

    private static List<String> strListField(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (!(v instanceof List)) {
            throw new IllegalArgumentException("Expected array field '" + key + "'");
        }
        List<?> raw = (List<?>) v;
        List<String> out = new ArrayList<>(raw.size());
        for (Object item : raw) {
            if (!(item instanceof String)) {
                throw new IllegalArgumentException("Expected string element in '" + key + "'");
            }
            out.add((String) item);
        }
        return out;
    }

    private static void writeUtf8File(File file, String content) throws Exception {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            bw.write(content);
        }
    }

    private static String buildReportJson(
            int lexiconWords,
            int lmVocab,
            int loanTableEntries,
            int englishWords,
            boolean csCrfLoaded,
            boolean autoPunctLoaded,
            int curatedTotal,
            int curatedPassed,
            int curatedFailed,
            LinkedHashMap<String, CategoryStats> catStats,
            int c7PosTotal,
            int c7PosPassed,
            int c7NegTotal,
            int c7NegPassed,
            int c7NegFp,
            int c13ItnTotal,
            int c13ItnPassed,
            int c13SpokenTotal,
            int c13SpokenPassed,
            int c14SmartTotal,
            int c14SmartPassed,
            int c14DariTotal,
            int c14DariPassed,
            int c14RblmTotal,
            int c14RblmPassed,
            int evalTotal,
            int evalBnTotal,
            int evalBnPassed,
            int evalBnFp,
            int evalMixedTotal,
            int evalMixedPassed,
            int evalMixedFailed,
            int totalChecked,
            int nfcPassed,
            int nfcViolations,
            int wellFormedPassed,
            int wellFormedViolations,
            int idempotentPassed,
            int idempotentViolations,
            int latencySamples,
            double meanMs,
            double p50Ms,
            double p95Ms,
            double p99Ms,
            double maxMs,
            List<FailureRecord> failures) {
        StringBuilder sb = new StringBuilder(16384);
        sb.append("{\n");
        sb.append("  \"schema_version\": 2,\n");
        sb.append("  \"benchmark_version\": \"37.2.0\",\n");
        sb.append("  \"resources\": {\n");
        sb.append("    \"lexicon_words\": ").append(lexiconWords).append(",\n");
        sb.append("    \"lm_vocab\": ").append(lmVocab).append(",\n");
        sb.append("    \"loan_table_entries\": ").append(loanTableEntries).append(",\n");
        sb.append("    \"english_words\": ").append(englishWords).append(",\n");
        sb.append("    \"cs_crf_loaded\": ").append(csCrfLoaded).append(",\n");
        sb.append("    \"autopunct_loaded\": ").append(autoPunctLoaded).append("\n");
        sb.append("  },\n");
        sb.append("  \"curated\": {\n");
        sb.append("    \"total\": ").append(curatedTotal).append(",\n");
        sb.append("    \"passed\": ").append(curatedPassed).append(",\n");
        sb.append("    \"failed\": ").append(curatedFailed).append(",\n");
        sb.append("    \"categories\": {\n");
        int cIdx = 0;
        for (Map.Entry<String, CategoryStats> entry : catStats.entrySet()) {
            CategoryStats st = entry.getValue();
            sb.append("      \"").append(jsonEscape(entry.getKey())).append("\": {")
                    .append("\"total\": ").append(st.total)
                    .append(", \"passed\": ").append(st.passed)
                    .append(", \"failed\": ").append(st.failed).append("}");
            if (++cIdx < catStats.size()) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sb.append("    },\n");
        sb.append("    \"c7_breakdown\": {\n");
        sb.append("      \"positive_total\": ").append(c7PosTotal).append(",\n");
        sb.append("      \"positive_passed\": ").append(c7PosPassed).append(",\n");
        sb.append("      \"negative_total\": ").append(c7NegTotal).append(",\n");
        sb.append("      \"negative_passed\": ").append(c7NegPassed).append(",\n");
        sb.append("      \"negative_fp\": ").append(c7NegFp).append("\n");
        sb.append("    },\n");
        sb.append("    \"c13_breakdown\": {\n");
        sb.append("      \"itn_total\": ").append(c13ItnTotal).append(",\n");
        sb.append("      \"itn_passed\": ").append(c13ItnPassed).append(",\n");
        sb.append("      \"spoken_cmd_total\": ").append(c13SpokenTotal).append(",\n");
        sb.append("      \"spoken_cmd_passed\": ").append(c13SpokenPassed).append("\n");
        sb.append("    },\n");
        sb.append("    \"c14_breakdown\": {\n");
        sb.append("      \"smart_total\": ").append(c14SmartTotal).append(",\n");
        sb.append("      \"smart_passed\": ").append(c14SmartPassed).append(",\n");
        sb.append("      \"dari_total\": ").append(c14DariTotal).append(",\n");
        sb.append("      \"dari_passed\": ").append(c14DariPassed).append(",\n");
        sb.append("      \"rblm_total\": ").append(c14RblmTotal).append(",\n");
        sb.append("      \"rblm_passed\": ").append(c14RblmPassed).append("\n");
        sb.append("    }\n");
        sb.append("  },\n");
        sb.append("  \"bangla_eval\": {\n");
        sb.append("    \"total\": ").append(evalTotal).append(",\n");
        sb.append("    \"bn_total\": ").append(evalBnTotal).append(",\n");
        sb.append("    \"bn_passed\": ").append(evalBnPassed).append(",\n");
        sb.append("    \"bn_fp\": ").append(evalBnFp).append(",\n");
        sb.append("    \"mixed_total\": ").append(evalMixedTotal).append(",\n");
        sb.append("    \"mixed_passed\": ").append(evalMixedPassed).append(",\n");
        sb.append("    \"mixed_failed\": ").append(evalMixedFailed).append("\n");
        sb.append("  },\n");
        sb.append("  \"invariants\": {\n");
        sb.append("    \"total_checked\": ").append(totalChecked).append(",\n");
        sb.append("    \"nfc_passed\": ").append(nfcPassed).append(",\n");
        sb.append("    \"nfc_violations\": ").append(nfcViolations).append(",\n");
        sb.append("    \"well_formed_passed\": ").append(wellFormedPassed).append(",\n");
        sb.append("    \"well_formed_violations\": ").append(wellFormedViolations).append(",\n");
        sb.append("    \"idempotent_passed\": ").append(idempotentPassed).append(",\n");
        sb.append("    \"idempotent_violations\": ").append(idempotentViolations).append("\n");
        sb.append("  },\n");
        sb.append("  \"latency_ms\": {\n");
        sb.append("    \"samples\": ").append(latencySamples).append(",\n");
        sb.append("    \"mean\": ").append(String.format(Locale.US, "%.4f", meanMs)).append(",\n");
        sb.append("    \"p50\": ").append(String.format(Locale.US, "%.4f", p50Ms)).append(",\n");
        sb.append("    \"p95\": ").append(String.format(Locale.US, "%.4f", p95Ms)).append(",\n");
        sb.append("    \"p99\": ").append(String.format(Locale.US, "%.4f", p99Ms)).append(",\n");
        sb.append("    \"max\": ").append(String.format(Locale.US, "%.4f", maxMs)).append("\n");
        sb.append("  },\n");
        sb.append("  \"failures\": [");
        if (!failures.isEmpty()) {
            sb.append('\n');
            for (int i = 0; i < failures.size(); i++) {
                FailureRecord f = failures.get(i);
                sb.append("    {\n");
                sb.append("      \"id\": \"").append(jsonEscape(f.id)).append("\",\n");
                sb.append("      \"category\": \"").append(jsonEscape(f.category)).append("\",\n");
                sb.append("      \"mode\": \"").append(jsonEscape(f.mode)).append("\",\n");
                sb.append("      \"reason\": \"").append(jsonEscape(f.reason)).append("\",\n");
                sb.append("      \"input\": \"").append(jsonEscape(f.input)).append("\",\n");
                sb.append("      \"expected\": \"").append(jsonEscape(f.expected)).append("\",\n");
                sb.append("      \"actual\": \"").append(jsonEscape(f.actual)).append("\"\n");
                sb.append("    }");
                if (i + 1 < failures.size()) {
                    sb.append(',');
                }
                sb.append('\n');
            }
            sb.append("  ");
        }
        sb.append("]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private static String jsonEscape(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.toString();
    }

    /** Minimal zero-dependency RFC-8259 JSON parser (safe on pure JVM without Robolectric). */
    private static final class MiniJsonParser {
        private final String s;
        private int pos;

        MiniJsonParser(String s) {
            this.s = s;
        }

        Object parseValue() {
            skipWs();
            if (pos >= s.length()) {
                throw new IllegalArgumentException("Unexpected end of JSON");
            }
            char c = s.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't') {
                expectLiteral("true");
                return Boolean.TRUE;
            }
            if (c == 'f') {
                expectLiteral("false");
                return Boolean.FALSE;
            }
            if (c == 'n') {
                expectLiteral("null");
                return null;
            }
            if (c == '-' || (c >= '0' && c <= '9')) {
                return parseNumber();
            }
            throw new IllegalArgumentException("Unexpected char '" + c + "' at " + pos);
        }

        private Map<String, Object> parseObject() {
            pos++;
            Map<String, Object> map = new LinkedHashMap<>();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWs();
                String key = parseString();
                skipWs();
                if (pos >= s.length() || s.charAt(pos) != ':') {
                    throw new IllegalArgumentException("Expected ':' at " + pos);
                }
                pos++;
                Object val = parseValue();
                map.put(key, val);
                skipWs();
                if (pos >= s.length()) {
                    throw new IllegalArgumentException("Unterminated object");
                }
                char sep = s.charAt(pos++);
                if (sep == '}') {
                    return map;
                }
                if (sep != ',') {
                    throw new IllegalArgumentException("Expected ',' or '}' at " + (pos - 1));
                }
            }
        }

        private List<Object> parseArray() {
            pos++;
            List<Object> list = new ArrayList<>();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWs();
                if (pos >= s.length()) {
                    throw new IllegalArgumentException("Unterminated array");
                }
                char sep = s.charAt(pos++);
                if (sep == ']') {
                    return list;
                }
                if (sep != ',') {
                    throw new IllegalArgumentException("Expected ',' or ']' at " + (pos - 1));
                }
            }
        }

        private String parseString() {
            if (pos >= s.length() || s.charAt(pos) != '"') {
                throw new IllegalArgumentException("Expected '\"' at " + pos);
            }
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= s.length()) {
                        throw new IllegalArgumentException("Unterminated escape");
                    }
                    char e = s.charAt(pos++);
                    switch (e) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'n': sb.append('\n'); break;
                        case 'r': sb.append('\r'); break;
                        case 't': sb.append('\t'); break;
                        case 'u':
                            if (pos + 4 > s.length()) {
                                throw new IllegalArgumentException("Incomplete \\u escape at " + pos);
                            }
                            int cp = Integer.parseInt(s.substring(pos, pos + 4), 16);
                            sb.append((char) cp);
                            pos += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("Invalid escape \\" + e);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated string");
        }

        private Number parseNumber() {
            int start = pos;
            if (s.charAt(pos) == '-') pos++;
            while (pos < s.length() && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') pos++;
            boolean isFloat = false;
            if (pos < s.length() && s.charAt(pos) == '.') {
                isFloat = true;
                pos++;
                while (pos < s.length() && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') pos++;
            }
            if (pos < s.length() && (s.charAt(pos) == 'e' || s.charAt(pos) == 'E')) {
                isFloat = true;
                pos++;
                if (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) pos++;
                while (pos < s.length() && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') pos++;
            }
            String num = s.substring(start, pos);
            return isFloat ? Double.valueOf(num) : Long.valueOf(num);
        }

        private void expectLiteral(String lit) {
            if (!s.regionMatches(pos, lit, 0, lit.length())) {
                throw new IllegalArgumentException("Expected '" + lit + "' at " + pos);
            }
            pos += lit.length();
        }

        private void skipWs() {
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    pos++;
                } else {
                    break;
                }
            }
        }
    }
}
