package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Deterministic property-based fuzzing, strict idempotency, latency SLA,
 * multi-threaded concurrency stress, and heap sanity suite for the Rambler Bangla
 * v39 voice pipeline ({@link GboardRamblerScriptFix#processVoice(String)}).
 *
 * <p>Runs purely on the JVM without Robolectric so 4,500+ total evaluations finish
 * in well under 8 seconds on CI.</p>
 */
public final class RamblerPropertyAndFuzzTest {

    private static final long FUZZ_SEED = 0x52414D424C455239L;

    private static final String[] BANGLA_WORDS = {
            "আমি", "আমরা", "তুমি", "আপনি", "আজকে", "কালকে", "ঢাকায়", "অফিসে",
            "কাজ", "করছি", "ভালো", "লাগছে", "নতুন", "আপডেট", "বাংলা", "ভাষায়",
            "কথা", "বলছি", "সকালে", "বিকেলে", "রাতে", "বৃষ্টি", "হচ্ছে", "রাস্তায়",
            "জ্যাম", "অনেক", "কম", "সময়", "লাগে", "সবাই", "মিলে", "প্রজেক্ট",
            "দ্রুত", "শেষ", "করবো", "তাই", "এখন", "থেকে", "ঠিকমতো", "চেষ্টা",
            "কিবোর্ডে", "সুন্দর", "লিখতে", "পারি", "আশা", "করি", "সমস্যা", "সমাধান"
    };

    private static final String[] BANGLISH_WORDS = {
            "ami", "amra", "tumi", "ajke", "kalke", "amader", "tomader", "bhalo",
            "valo", "taratari", "korte", "bolbo", "ekdom", "dhonnobad", "kemon",
            "bujhte", "likhte", "shobai", "khub", "thikmoto", "mishti", "khabar",
            "korchi", "jabo", "ashbo", "dekhi", "purota", "motamuti", "byapar",
            "kotha", "shomoy", "dorkar", "kaj", "bari", "rasta", "bondhu"
    };

    private static final String[] ENGLISH_WORDS = {
            "client", "meeting", "mobile", "software", "network", "keyboard",
            "message", "account", "update", "feature", "project", "server",
            "browser", "schedule", "feedback", "delivery", "solution", "pipeline",
            "performance", "experience", "system", "release", "testing", "review",
            "summary", "report", "config", "memory", "thread", "latency"
    };

    private static final String[] PROTECTED_SPANS = {
            "https://github.com/muhib-karim/Rambler-Bangla?v=39#top",
            "https://example.org/docs/v39",
            "dev.user+tag@example.org",
            "support@rambler.dev",
            "@muhib_karim",
            "@rambler_bot",
            "#RamblerBangla39",
            "#VoiceTyping",
            "10:30am",
            "5:45pm",
            "39.0.0",
            "192.168.1.1"
    };

    private static final String[] EMOJIS = {
            "\uD83D\uDE80", "\uD83D\uDD25", "\uD83C\uDDE7\uD83C\uDDE9",
            "\uD83C\uDF89", "\u2728", "\uD83D\uDC4D"
    };

    private static final String[] DIGITS_AND_CURRENCIES = {
            "500tk", "25%", "100%", "$49.99", "2026", "5jon", "120", "৫০০ টাকা", "৮০%"
    };

    private static final String[] PUNCT_STORMS = {
            "...!!!???---", ",,,;;;:::...", "\"\"\"'''()[]{}", "—–-…!?।",
            "((([[[{{{}}}]]])))", "?!?!?!", "......", ":::---,,,"
    };

    private static final String[] ADVERSARIAL_UNICODE = {
            "\u200D", "\u200C", "\u09BC\u09BC", "\u09DC\u09BC", "\u09CD",
            "\u09BE", "\u09CB", "\u09CD\u09AF\u09BC", "\u09A1\u09BC\u09BF",
            "\u09AC\u09C7\u09BE", "\u09B0\u09CD\u200D\u09AF", "\u09A4\u09CD\u200C"
    };

    @BeforeClass
    public static void warmAllEngines() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 100000);
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 30000);
        assertTrue(GboardRamblerLoanRepair.loadBlockingForTesting() >= 500);
        assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000);
        assertTrue(GboardRamblerLoanSpell.banglishTableSize() >= 24000);
        assertTrue(GboardRamblerScriptFix.ensureDictionary() >= 20000);
        GboardRamblerCodeSwitchModel.preload();
        GboardRamblerPunctuation.preload();
    }

    @After
    public void resetStaticState() {
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0;
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        GboardRamblerSegmentLock.resetPin();
    }

    private static void setMode(int mode) {
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
        GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(
                GboardRamblerPunctuation.MODE_OFF);
        if (mode == 1) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "ime_bengali_bangladesh");
            GboardRamblerScriptFix.jvmLayoutKind = 1;
        } else if (mode == 2) {
            GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "ime_bengali_india_transliteration");
            GboardRamblerScriptFix.jvmLayoutKind = 2;
        } else {
            GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
            GboardRamblerScriptFix.jvmLayoutKind = 3;
        }
    }

    @Test
    public void fuzz3150InputsAcrossAllThreeModesNoCrashNoNullAndEnglishModePure() {
        Random rng = new Random(FUZZ_SEED);
        List<FuzzCase> cases = generateFuzzCorpus(rng, 1050);
        assertTrue("Expected >= 1050 distinct fuzz cases", cases.size() >= 1050);

        int totalEvaluations = 0;
        int wordDropChecked = 0;

        for (int mode = 1; mode <= 3; mode++) {
            setMode(mode);
            for (FuzzCase fc : cases) {
                String out = GboardRamblerScriptFix.processVoice(fc.input);
                totalEvaluations++;

                assertNotNull("processVoice returned null in mode=" + mode
                        + " kind=" + fc.kind + " input=" + fc.input, out);
                assertTrue("Output length exploded in mode=" + mode + " kind=" + fc.kind,
                        out.length() <= fc.input.length() * 6 + 96);

                if (mode == 3) {
                    assertEquals("Pure English mode (jvmLayoutKind=3) must NEVER alter input ("
                            + fc.kind + ")", fc.input, out);
                } else if (fc.checkWordPreservation) {
                    int inTokens = countWhitespaceTokens(fc.input);
                    int outTokens = countWhitespaceTokens(out);
                    int minAllowed = (int) Math.floor(inTokens * 0.65);
                    assertTrue(
                            "Silent word drop in mode=" + mode + " kind=" + fc.kind
                                    + " inTokens=" + inTokens + " outTokens=" + outTokens
                                    + " in=[" + fc.input + "] out=[" + out + "]",
                            outTokens >= minAllowed);
                    wordDropChecked++;
                }
            }
        }

        assertTrue("Expected >= 3,000 fuzzed evaluations, ran " + totalEvaluations,
                totalEvaluations >= 3000);
        assertTrue("Expected >= 1,000 word-preservation checks, ran " + wordDropChecked,
                wordDropChecked >= 1000);
    }

    @Test
    public void strictIdempotencyAcross1600WellFormedInputsInPureBanglaAndMixed() {
        Random rng = new Random(FUZZ_SEED ^ 0x1D335A5AL);
        StringBuilder failures = new StringBuilder();
        int checked = 0;

        // 850 well-formed utterances in Pure Bangla mode (jvmLayoutKind = 1)
        setMode(1);
        for (int i = 0; i < 850; i++) {
            String input = buildWellFormedPureBanglaUtterance(rng, i);
            String pass1 = GboardRamblerScriptFix.processVoice(input);
            assertNotNull(pass1);
            String pass2 = GboardRamblerScriptFix.processVoice(pass1);
            assertNotNull(pass2);
            checked++;
            if (!pass1.equals(pass2)) {
                if (failures.length() < 2000) {
                    failures.append("MODE1_IDEMPOTENCY[").append(i).append("]: in=")
                            .append(input).append(" | p1=").append(pass1)
                            .append(" | p2=").append(pass2).append('\n');
                }
            }
            if (!Normalizer.isNormalized(pass1, Normalizer.Form.NFC)) {
                if (failures.length() < 2000) {
                    failures.append("MODE1_NFC[").append(i).append("]: p1=").append(pass1).append('\n');
                }
            }
            if (!RamblerProductionBenchmarkV38Test.isWellFormedBengali(pass1)) {
                if (failures.length() < 2000) {
                    failures.append("MODE1_WF[").append(i).append("]: p1=").append(pass1).append('\n');
                }
            }
        }

        // 750 well-formed utterances in Mixed mode (jvmLayoutKind = 2)
        setMode(2);
        for (int i = 0; i < 750; i++) {
            String input = buildWellFormedMixedUtterance(rng, i);
            String pass1 = GboardRamblerScriptFix.processVoice(input);
            assertNotNull(pass1);
            String pass2 = GboardRamblerScriptFix.processVoice(pass1);
            assertNotNull(pass2);
            checked++;
            if (!pass1.equals(pass2)) {
                if (failures.length() < 2000) {
                    failures.append("MODE2_IDEMPOTENCY[").append(i).append("]: in=")
                            .append(input).append(" | p1=").append(pass1)
                            .append(" | p2=").append(pass2).append('\n');
                }
            }
            if (!Normalizer.isNormalized(pass1, Normalizer.Form.NFC)) {
                if (failures.length() < 2000) {
                    failures.append("MODE2_NFC[").append(i).append("]: p1=").append(pass1).append('\n');
                }
            }
            if (!RamblerProductionBenchmarkV38Test.isWellFormedBengali(pass1)) {
                if (failures.length() < 2000) {
                    failures.append("MODE2_WF[").append(i).append("]: p1=").append(pass1).append('\n');
                }
            }
        }

        assertTrue("Expected >= 1,500 strict idempotency checks, ran " + checked, checked >= 1500);
        assertEquals("Idempotency / NFC / well-formedness failures:\n" + failures, 0, failures.length());
    }

    @Test
    public void latencySlaOn1000RealisticUtterancesAnd100WordStressBlocks() {
        Random rng = new Random(FUZZ_SEED ^ 0x7A7E1C4L);

        // Warmup JIT across both active processing modes
        for (int round = 0; round < 100; round++) {
            setMode(1);
            GboardRamblerScriptFix.processVoice(buildWellFormedPureBanglaUtterance(rng, round));
            setMode(2);
            GboardRamblerScriptFix.processVoice(buildWellFormedMixedUtterance(rng, round));
        }

        double[] samplesMs = new double[1000];
        double sumMs = 0.0;

        setMode(1);
        for (int i = 0; i < 500; i++) {
            String utterance = buildWellFormedPureBanglaUtterance(rng, i);
            long t0 = System.nanoTime();
            String out = GboardRamblerScriptFix.processVoice(utterance);
            long t1 = System.nanoTime();
            assertNotNull(out);
            double ms = (t1 - t0) / 1_000_000.0;
            samplesMs[i] = ms;
            sumMs += ms;
        }

        setMode(2);
        for (int i = 0; i < 500; i++) {
            String utterance = buildWellFormedMixedUtterance(rng, i);
            long t0 = System.nanoTime();
            String out = GboardRamblerScriptFix.processVoice(utterance);
            long t1 = System.nanoTime();
            assertNotNull(out);
            double ms = (t1 - t0) / 1_000_000.0;
            samplesMs[500 + i] = ms;
            sumMs += ms;
        }

        Arrays.sort(samplesMs);
        double meanMs = sumMs / samplesMs.length;
        double p95Ms = samplesMs[(int) Math.ceil(0.95 * samplesMs.length) - 1];

        assertTrue(
                String.format(Locale.US, "Mean latency %.3fms exceeded 4.0ms CI SLA", meanMs),
                meanMs < 4.0);
        assertTrue(
                String.format(Locale.US, "p95 latency %.3fms exceeded 12.0ms CI SLA", p95Ms),
                p95Ms < 12.0);

        // 100-word stress blocks across Pure Bangla, Mixed, and English must each stay < 100ms
        for (int mode = 1; mode <= 3; mode++) {
            setMode(mode);
            for (int b = 0; b < 10; b++) {
                String block = buildStressParagraph(rng, 90 + rng.nextInt(31), mode);
                long t0 = System.nanoTime();
                String out = GboardRamblerScriptFix.processVoice(block);
                long t1 = System.nanoTime();
                assertNotNull(out);
                double ms = (t1 - t0) / 1_000_000.0;
                assertTrue(
                        String.format(Locale.US,
                                "100-word stress block (mode=%d, idx=%d) took %.3fms (> 100ms CI SLA)",
                                mode, b, ms),
                        ms < 100.0);
            }
        }
    }

    @Test
    public void multiThreadedConcurrencyStressAcrossAllModesIsDeterministic() throws Exception {
        final int threads = 8;
        final int callsPerThreadPerMode = 40; // 8 * 120 = 960 concurrent calls across modes 1/2/3
        Random rng = new Random(FUZZ_SEED ^ 0xC0C0A11EL);

        final List<String> workload = new ArrayList<String>(callsPerThreadPerMode);
        for (int i = 0; i < callsPerThreadPerMode; i++) {
            if (i % 3 == 0) {
                workload.add(buildWellFormedPureBanglaUtterance(rng, i));
            } else if (i % 3 == 1) {
                workload.add(buildWellFormedMixedUtterance(rng, i));
            } else {
                workload.add("Please review the " + ENGLISH_WORDS[i % ENGLISH_WORDS.length]
                        + " update at " + PROTECTED_SPANS[i % PROTECTED_SPANS.length] + ".");
            }
        }

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            for (int mode = 1; mode <= 3; mode++) {
                setMode(mode);
                final int activeMode = mode;
                final List<String> golden = new ArrayList<String>(workload.size());
                for (String input : workload) {
                    String out = GboardRamblerScriptFix.processVoice(input);
                    assertNotNull(out);
                    if (activeMode == 3) {
                        assertEquals(input, out);
                    }
                    golden.add(out);
                }

                final CountDownLatch ready = new CountDownLatch(threads);
                final CountDownLatch start = new CountDownLatch(1);
                List<Future<Integer>> futures = new ArrayList<Future<Integer>>(threads);
                for (int t = 0; t < threads; t++) {
                    final int threadOffset = t;
                    futures.add(pool.submit(new Callable<Integer>() {
                        @Override
                        public Integer call() throws Exception {
                            ready.countDown();
                            assertTrue("Start barrier timed out", start.await(5, TimeUnit.SECONDS));
                            int verified = 0;
                            for (int i = 0; i < workload.size(); i++) {
                                int idx = (i + threadOffset) % workload.size();
                                String actual = GboardRamblerScriptFix.processVoice(workload.get(idx));
                                assertNotNull(actual);
                                assertEquals(
                                        "Non-deterministic concurrent output in mode=" + activeMode
                                                + " idx=" + idx,
                                        golden.get(idx),
                                        actual);
                                verified++;
                            }
                            return verified;
                        }
                    }));
                }
                assertTrue("Worker ready barrier timed out", ready.await(5, TimeUnit.SECONDS));
                start.countDown();

                int modeTotal = 0;
                for (Future<Integer> future : futures) {
                    modeTotal += future.get(30, TimeUnit.SECONDS);
                }
                assertEquals(threads * callsPerThreadPerMode, modeTotal);
            }
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    public void retainedHeapAndEngineColdLoadSanityWithinBudget() {
        assertTrue("CodeSwitch CRF must be loaded", GboardRamblerCodeSwitchModel.isLoaded());
        assertTrue("AutoPunctuation CRF must be loaded", GboardRamblerPunctuation.isLoaded());

        Random rng = new Random(FUZZ_SEED ^ 0x4EA9L);
        setMode(1);
        for (int i = 0; i < 300; i++) {
            assertNotNull(GboardRamblerScriptFix.processVoice(
                    buildWellFormedPureBanglaUtterance(rng, i)));
        }

        long usedBefore = settleAndMeasureHeapBytes();
        setMode(2);
        for (int i = 0; i < 300; i++) {
            assertNotNull(GboardRamblerScriptFix.processVoice(
                    buildWellFormedMixedUtterance(rng, i)));
        }
        long usedAfter = settleAndMeasureHeapBytes();

        long mbAfter = usedAfter / (1024L * 1024L);
        long deltaMb = Math.max(0L, usedAfter - usedBefore) / (1024L * 1024L);
        assertTrue("Retained JVM heap after steady-state voice burst too large: " + mbAfter + " MB",
                mbAfter < 512L);
        assertTrue("Unbounded heap growth across 300 calls: +" + deltaMb + " MB",
                deltaMb < 64L);
    }

    private static long settleAndMeasureHeapBytes() {
        Runtime rt = Runtime.getRuntime();
        for (int i = 0; i < 2; i++) {
            System.gc();
            try {
                Thread.sleep(10L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        return rt.totalMemory() - rt.freeMemory();
    }

    private static final class FuzzCase {
        final String kind;
        final String input;
        final boolean checkWordPreservation;

        FuzzCase(String kind, String input, boolean checkWordPreservation) {
            this.kind = kind;
            this.input = input;
            this.checkWordPreservation = checkWordPreservation;
        }
    }

    private static List<FuzzCase> generateFuzzCorpus(Random rng, int totalCount) {
        List<FuzzCase> out = new ArrayList<FuzzCase>(totalCount);

        // Fixed boundary & control-character cases
        String[] fixedEdges = {
                "", " ", "   \t\n  ", "\r\n", "\u0000\u0007\u0008\u001B",
                "\u200D", "\u200C", "\u09CD", "\u09BC\u09BC", "\u09DC\u09BC",
                "a", "অ", "।", "?", "!", "---", "🚀🔥🇧🇩",
                "https://github.com/muhib-karim/Rambler-Bangla",
                "dev@example.org @muhib_karim #Rambler39 10:30am"
        };
        for (String edge : fixedEdges) {
            out.add(new FuzzCase("edge", edge, false));
        }

        while (out.size() < totalCount) {
            int bucket = out.size() % 11;
            switch (bucket) {
                case 0:
                    out.add(new FuzzCase("pure_bn", buildWellFormedPureBanglaUtterance(rng, out.size()), true));
                    break;
                case 1:
                    out.add(new FuzzCase("banglish", buildBanglishPhrase(rng), true));
                    break;
                case 2:
                    out.add(new FuzzCase("mixed", buildWellFormedMixedUtterance(rng, out.size()), true));
                    break;
                case 3: {
                    String base = buildWellFormedPureBanglaUtterance(rng, out.size());
                    String decomposed = Normalizer.normalize(
                            base, rng.nextBoolean() ? Normalizer.Form.NFD : Normalizer.Form.NFKD);
                    out.add(new FuzzCase("nfd_nfkd", decomposed, false));
                    break;
                }
                case 4:
                    out.add(new FuzzCase("zwj_nukta", buildAdversarialUnicodeMix(rng), false));
                    break;
                case 5:
                    out.add(new FuzzCase("emoji_mix", buildEmojiMix(rng), true));
                    break;
                case 6:
                    out.add(new FuzzCase("protected_spans", buildProtectedSpanMix(rng), true));
                    break;
                case 7:
                    out.add(new FuzzCase("digits_currency", buildDigitsMix(rng), true));
                    break;
                case 8:
                    out.add(new FuzzCase("punct_storm", buildPunctuationStorm(rng), false));
                    break;
                case 9:
                    out.add(new FuzzCase("control_ws", buildControlWhitespaceMix(rng), false));
                    break;
                default:
                    out.add(new FuzzCase("stress_100w", buildStressParagraph(rng, 80 + rng.nextInt(41), (out.size() % 3) + 1), true));
                    break;
            }
        }
        return out;
    }

    private static String buildWellFormedPureBanglaUtterance(Random rng, int variant) {
        String b1 = BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)];
        String b2 = BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)];
        String b3 = BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)];
        String loan = ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)];
        String bl = BANGLISH_WORDS[rng.nextInt(BANGLISH_WORDS.length)];
        String prot = PROTECTED_SPANS[rng.nextInt(PROTECTED_SPANS.length)];
        String emoji = EMOJIS[rng.nextInt(EMOJIS.length)];
        switch (variant % 6) {
            case 0:
                return "আমি আজকে " + loan + " নিয়ে " + b1 + " " + b2 + " করছি।";
            case 1:
                return "আমাদের নতুন " + loan + " এখন অনেক " + b1 + " চলছে " + emoji;
            case 2:
                return bl + " আজকে " + b1 + " এবং " + b2 + " দেখছে।";
            case 3:
                return "এই " + loan + " আপডেট " + prot + " লিংকে আছে।";
            case 4:
                return "সকালে " + b1 + " " + b2 + " " + b3 + " শেষ হয়েছে।";
            default:
                return "আজকে " + (10 + rng.nextInt(90)) + "% কাজ " + loan + " দিয়ে " + b1 + " করবো।";
        }
    }

    private static String buildWellFormedMixedUtterance(Random rng, int variant) {
        String en1 = ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)];
        String en2 = ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)];
        String b1 = BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)];
        String b2 = BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)];
        String prot = PROTECTED_SPANS[rng.nextInt(PROTECTED_SPANS.length)];
        switch (variant % 5) {
            case 0:
                return "Please check the " + en1 + " and " + en2 + " before release.";
            case 1:
                return "আমাদের " + en1 + " আর " + en2 + " এখন অনেক ভালো কাজ করছে।";
            case 2:
                return "আমি আজকে নতুন " + en1 + "-টা চেক করে " + b1 + " পাঠাবো।";
            case 3:
                return "We deployed the " + en1 + " patch to " + prot + " yesterday.";
            default:
                return "আজকে " + b1 + " " + b2 + " এর জন্য " + en1 + " ব্যবহার করছি।";
        }
    }

    private static String buildBanglishPhrase(Random rng) {
        int len = 4 + rng.nextInt(6);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            if (i > 0) sb.append(' ');
            sb.append(BANGLISH_WORDS[rng.nextInt(BANGLISH_WORDS.length)]);
        }
        sb.append('.');
        return sb.toString();
    }

    private static String buildAdversarialUnicodeMix(Random rng) {
        StringBuilder sb = new StringBuilder();
        int parts = 3 + rng.nextInt(5);
        for (int i = 0; i < parts; i++) {
            if (i > 0) sb.append(' ');
            sb.append(BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)]);
            sb.append(ADVERSARIAL_UNICODE[rng.nextInt(ADVERSARIAL_UNICODE.length)]);
            if (rng.nextBoolean()) {
                sb.append(ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)]);
            }
        }
        return sb.toString();
    }

    private static String buildEmojiMix(Random rng) {
        return BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)] + " "
                + EMOJIS[rng.nextInt(EMOJIS.length)] + " "
                + ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)] + " "
                + EMOJIS[rng.nextInt(EMOJIS.length)] + " "
                + BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)] + "।";
    }

    private static String buildProtectedSpanMix(Random rng) {
        return "আজকে " + PROTECTED_SPANS[rng.nextInt(PROTECTED_SPANS.length)] + " এবং "
                + PROTECTED_SPANS[rng.nextInt(PROTECTED_SPANS.length)] + " চেক করেছি।";
    }

    private static String buildDigitsMix(Random rng) {
        return "আমাদের " + DIGITS_AND_CURRENCIES[rng.nextInt(DIGITS_AND_CURRENCIES.length)]
                + " বাজেটে " + ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)]
                + " এবং " + DIGITS_AND_CURRENCIES[rng.nextInt(DIGITS_AND_CURRENCIES.length)] + " লাগবে।";
    }

    private static String buildPunctuationStorm(Random rng) {
        return PUNCT_STORMS[rng.nextInt(PUNCT_STORMS.length)] + " "
                + BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)]
                + PUNCT_STORMS[rng.nextInt(PUNCT_STORMS.length)]
                + ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)]
                + PUNCT_STORMS[rng.nextInt(PUNCT_STORMS.length)];
    }

    private static String buildControlWhitespaceMix(Random rng) {
        char ctrl = (char) rng.nextInt(32);
        return "  " + ctrl + BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)]
                + "\t\n" + ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)] + ctrl + "   ";
    }

    private static String buildStressParagraph(Random rng, int wordCount, int mode) {
        StringBuilder sb = new StringBuilder(wordCount * 10);
        for (int i = 0; i < wordCount; i++) {
            if (i > 0) sb.append(' ');
            if (mode == 3) {
                sb.append(ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)]);
            } else if (mode == 2) {
                if (i % 3 == 0) {
                    sb.append(ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)]);
                } else {
                    sb.append(BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)]);
                }
            } else {
                if (i % 5 == 0) {
                    sb.append(ENGLISH_WORDS[rng.nextInt(ENGLISH_WORDS.length)]);
                } else if (i % 7 == 0) {
                    sb.append(BANGLISH_WORDS[rng.nextInt(BANGLISH_WORDS.length)]);
                } else {
                    sb.append(BANGLA_WORDS[rng.nextInt(BANGLA_WORDS.length)]);
                }
            }
            if ((i + 1) % 15 == 0) {
                sb.append(mode == 3 ? '.' : '।');
            }
        }
        return sb.toString();
    }

    private static int countWhitespaceTokens(String s) {
        if (s == null) {
            return 0;
        }
        String trimmed = s.trim();
        if (trimmed.isEmpty()) {
            return 0;
        }
        return trimmed.split("\\s+").length;
    }
}
