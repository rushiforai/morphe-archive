package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import org.junit.*;

import java.text.Normalizer;
import java.util.*;
import java.util.concurrent.*;

public final class RamblerPropertyAndFuzzTest {
    private static final long FUZZ_SEED = 0x52414D424C455239L;
    private static final String[] BANGLA_WORDS = {
            "আমি", "আমরা", "তুমি", "আপনি", "আজকে", "কালকে", "ঢাকায়", "অফিসে", "কাজ", "করছি", "ভালো", "লাগছে",
            "নতুন", "আপডেট", "বাংলা", "ভাষায়", "কথা", "বলছি", "সকালে", "বিকেলে", "রাতে", "বৃষ্টি", "হচ্ছে", "রাস্তায়",
            "জ্যাম", "অনেক", "কম", "সময়", "লাগে", "সবাই", "মিলে", "প্রজেক্ট", "দ্রুত", "শেষ", "করবো", "তাই",
            "এখন", "থেকে", "ঠিকমতো", "চেষ্টা", "কিবোর্ডে", "সুন্দর", "লিখতে", "পারি", "আশা", "করি", "সমস্যা", "সমাধান"
    };
    private static final String[] BANGLISH_WORDS = {
            "ami", "amra", "tumi", "ajke", "kalke", "amader", "tomader", "bhalo", "valo", "taratari", "korte", "bolbo",
            "ekdom", "dhonnobad", "kemon", "bujhte", "likhte", "shobai", "khub", "thikmoto", "mishti", "khabar", "korchi",
            "jabo", "ashbo", "dekhi", "purota", "motamuti", "byapar", "kotha", "shomoy", "dorkar", "kaj", "bari", "rasta", "bondhu"
    };
    private static final String[] ENGLISH_WORDS = {
            "client", "meeting", "mobile", "software", "network", "keyboard", "message", "account", "update", "feature",
            "project", "server", "browser", "schedule", "feedback", "delivery", "solution", "pipeline", "performance", "experience",
            "system", "release", "testing", "review", "summary", "report", "config", "memory", "thread", "latency"
    };
    private static final String[] PROTECTED_SPANS = {
            "https://github.com/muhib-karim/Rambler-Bangla?v=39#top", "https://example.org/docs/v39", "dev.user+tag@example.org",
            "support@rambler.dev", "@muhib_karim", "@rambler_bot", "#RamblerBangla39", "#VoiceTyping", "10:30am", "5:45pm", "39.0.0", "192.168.1.1"
    };
    private static final String[] EMOJIS = {"\uD83D\uDE80", "\uD83D\uDD25", "\uD83C\uDDE7\uD83C\uDDE9", "\uD83C\uDF89", "\u2728", "\uD83D\uDC4D"};
    private static final String[] DIGITS_AND_CURRENCIES = {"500tk", "25%", "100%", "$49.99", "2026", "5jon", "120", "৫০০ টাকা", "৮০%"};
    private static final String[] PUNCT_STORMS = {"...!!!???---", ",,,;;;:::...", "\"\"\"'''()[]{}", "—–-…!?।", "((([[[{{{}}}]]])))", "?!?!?!", "......", ":::---,,,"};
    private static final String[] ADVERSARIAL_UNICODE = {"\u200D", "\u200C", "\u09BC\u09BC", "\u09DC\u09BC", "\u09CD", "\u09BE", "\u09CB", "\u09CD\u09AF\u09BC", "\u09A1\u09BC\u09BF", "\u09AC\u09C7\u09BE", "\u09B0\u09CD\u200D\u09AF", "\u09A4\u09CD\u200C"};

    @BeforeClass
    public static void warmAllEngines() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 100000);
        assertTrue(GboardRamblerBanglaLM.loadBlockingForTesting() >= 30000);
        assertTrue(GboardRamblerLoanRepair.loadBlockingForTesting() >= 500);
        assertTrue(GboardRamblerLoanSpell.loanTableSize() >= 20000);
        assertTrue(GboardRamblerLoanSpell.banglishTableSize() >= 24000);
        assertTrue(GboardRamblerScriptFix.ensureDictionary() >= 20000);
        GboardRamblerCodeSwitchModel.preload(); GboardRamblerPunctuation.preload();
    }

    @After
    public void resetStaticState() {
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(null);
        GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(null);
        GboardRamblerScriptFix.jvmLayoutKind = 0; GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        GboardRamblerSegmentLock.resetPin();
    }

    private static void setMode(int mode) {
        GboardRamblerScriptFixSettings.setBanglaDigitsOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setBanglaItnOverrideForTesting(Boolean.TRUE);
        GboardRamblerScriptFixSettings.setAutoPunctuationOverrideForTesting(Boolean.FALSE);
        GboardRamblerScriptFixSettings.setAutoPunctuationModeOverrideForTesting(GboardRamblerPunctuation.MODE_OFF);
        String[] langs = {"bn-BD", "bn-XU", "en-US"}, layouts = {"ime_bengali_bangladesh", "ime_bengali_india_transliteration", "qwerty"};
        GboardRamblerScriptFix.setActiveGboardKeyboard(langs[mode - 1], layouts[mode - 1]);
        GboardRamblerScriptFix.jvmLayoutKind = mode;
    }

    @Test
    public void fuzz3150InputsAcrossAllThreeModesNoCrashNoNullAndEnglishModePure() {
        List<FuzzCase> cases = generateFuzzCorpus(new Random(FUZZ_SEED), 1050);
        assertTrue(cases.size() >= 1050);
        int total = 0, dropChecked = 0;
        for (int mode = 1; mode <= 3; mode++) {
            setMode(mode);
            for (FuzzCase fc : cases) {
                String out = GboardRamblerScriptFix.processVoice(fc.input); total++;
                assertNotNull(out);
                assertTrue(out.length() <= fc.input.length() * 6 + 96);
                if (mode == 3) assertEquals("Pure English mode must NEVER alter input (" + fc.kind + ")", fc.input, out);
                else if (fc.checkWordPreservation) {
                    assertTrue(countTokens(out) >= (int) Math.floor(countTokens(fc.input) * 0.65));
                    dropChecked++;
                }
            }
        }
        assertTrue(total >= 3000 && dropChecked >= 1000);
    }

    @Test
    public void strictIdempotencyAcross1600WellFormedInputsInPureBanglaAndMixed() {
        Random rng = new Random(FUZZ_SEED ^ 0x1D335A5AL);
        StringBuilder failures = new StringBuilder();
        int checked = checkIdempotencyBatch(rng, 1, 850, failures) + checkIdempotencyBatch(rng, 2, 750, failures);
        assertTrue(checked >= 1500);
        assertEquals("Idempotency / NFC / well-formedness failures:\n" + failures, 0, failures.length());
    }

    private static int checkIdempotencyBatch(Random rng, int mode, int count, StringBuilder failures) {
        setMode(mode);
        for (int i = 0; i < count; i++) {
            String in = mode == 1 ? buildWellFormedPureBanglaUtterance(rng, i) : buildWellFormedMixedUtterance(rng, i);
            String p1 = GboardRamblerScriptFix.processVoice(in), p2 = GboardRamblerScriptFix.processVoice(p1);
            assertNotNull(p1); assertNotNull(p2);
            if (!p1.equals(p2) && failures.length() < 2000) failures.append("MODE").append(mode).append("_IDEM[").append(i).append("]: ").append(p1).append(" vs ").append(p2).append('\n');
            if (!Normalizer.isNormalized(p1, Normalizer.Form.NFC) && failures.length() < 2000) failures.append("MODE").append(mode).append("_NFC[").append(i).append("]: ").append(p1).append('\n');
            if (!RamblerProductionBenchmarkV38Test.isWellFormedBengali(p1) && failures.length() < 2000) failures.append("MODE").append(mode).append("_WF[").append(i).append("]: ").append(p1).append('\n');
        }
        return count;
    }

    @Test
    public void latencySlaOn1000RealisticUtterancesAnd100WordStressBlocks() {
        Random rng = new Random(FUZZ_SEED ^ 0x7A7E1C4L);
        for (int r = 0; r < 100; r++) {
            setMode(1); GboardRamblerScriptFix.processVoice(buildWellFormedPureBanglaUtterance(rng, r));
            setMode(2); GboardRamblerScriptFix.processVoice(buildWellFormedMixedUtterance(rng, r));
        }
        double[] samples = new double[1000]; double sum = 0.0;
        for (int mode = 1; mode <= 2; mode++) {
            setMode(mode);
            for (int i = 0; i < 500; i++) {
                String u = mode == 1 ? buildWellFormedPureBanglaUtterance(rng, i) : buildWellFormedMixedUtterance(rng, i);
                long t0 = System.nanoTime(); String out = GboardRamblerScriptFix.processVoice(u);
                double ms = (System.nanoTime() - t0) / 1_000_000.0; assertNotNull(out);
                samples[(mode - 1) * 500 + i] = ms; sum += ms;
            }
        }
        Arrays.sort(samples);
        double mean = sum / samples.length, p95 = samples[(int) Math.ceil(0.95 * samples.length) - 1];
        assertTrue(String.format(Locale.US, "Mean %.3fms > 4.0ms", mean), mean < 4.0);
        assertTrue(String.format(Locale.US, "p95 %.3fms > 12.0ms", p95), p95 < 12.0);
        for (int mode = 1; mode <= 3; mode++) {
            setMode(mode);
            for (int b = 0; b < 10; b++) {
                String blk = buildStressParagraph(rng, 90 + rng.nextInt(31), mode);
                long t0 = System.nanoTime(); String out = GboardRamblerScriptFix.processVoice(blk);
                double ms = (System.nanoTime() - t0) / 1_000_000.0; assertNotNull(out);
                assertTrue(String.format(Locale.US, "mode=%d idx=%d took %.3fms", mode, b, ms), ms < 100.0);
            }
        }
    }

    @Test
    public void multiThreadedConcurrencyStressAcrossAllModesIsDeterministic() throws Exception {
        final int threads = 8, calls = 40;
        Random rng = new Random(FUZZ_SEED ^ 0xC0C0A11EL);
        final List<String> work = new ArrayList<>(calls);
        for (int i = 0; i < calls; i++)
            work.add(i % 3 == 0 ? buildWellFormedPureBanglaUtterance(rng, i) : i % 3 == 1 ? buildWellFormedMixedUtterance(rng, i)
                    : "Please review the " + ENGLISH_WORDS[i % ENGLISH_WORDS.length] + " update at " + PROTECTED_SPANS[i % PROTECTED_SPANS.length] + ".");
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            for (int mode = 1; mode <= 3; mode++) {
                setMode(mode);
                final List<String> golden = new ArrayList<>(work.size());
                for (String in : work) { String o = GboardRamblerScriptFix.processVoice(in); assertNotNull(o); if (mode == 3) assertEquals(in, o); golden.add(o); }
                final CountDownLatch ready = new CountDownLatch(threads), start = new CountDownLatch(1);
                List<Future<Integer>> futures = new ArrayList<>(threads);
                for (int t = 0; t < threads; t++) {
                    final int off = t;
                    futures.add(pool.submit(() -> {
                        ready.countDown(); assertTrue(start.await(5, TimeUnit.SECONDS));
                        for (int i = 0; i < work.size(); i++) {
                            int idx = (i + off) % work.size();
                            assertEquals(golden.get(idx), GboardRamblerScriptFix.processVoice(work.get(idx)));
                        }
                        return work.size();
                    }));
                }
                assertTrue(ready.await(5, TimeUnit.SECONDS)); start.countDown();
                int done = 0; for (Future<Integer> f : futures) done += f.get(30, TimeUnit.SECONDS);
                assertEquals(threads * calls, done);
            }
        } finally { pool.shutdownNow(); pool.awaitTermination(5, TimeUnit.SECONDS); }
    }

    @Test
    public void retainedHeapAndEngineColdLoadSanityWithinBudget() {
        assertTrue(GboardRamblerCodeSwitchModel.isLoaded() && GboardRamblerPunctuation.isLoaded());
        Random rng = new Random(FUZZ_SEED ^ 0x4EA9L);
        setMode(1); for (int i = 0; i < 300; i++) assertNotNull(GboardRamblerScriptFix.processVoice(buildWellFormedPureBanglaUtterance(rng, i)));
        long before = settleHeap();
        setMode(2); for (int i = 0; i < 300; i++) assertNotNull(GboardRamblerScriptFix.processVoice(buildWellFormedMixedUtterance(rng, i)));
        long after = settleHeap();
        assertTrue((after / (1024L * 1024L)) < 512L);
        assertTrue((Math.max(0L, after - before) / (1024L * 1024L)) < 64L);
    }

    private static long settleHeap() {
        Runtime rt = Runtime.getRuntime();
        for (int i = 0; i < 2; i++) { System.gc(); try { Thread.sleep(10L); } catch (InterruptedException ig) { Thread.currentThread().interrupt(); } }
        return rt.totalMemory() - rt.freeMemory();
    }

    private static final class FuzzCase {
        final String kind, input; final boolean checkWordPreservation;
        FuzzCase(String k, String i, boolean c) { kind = k; input = i; checkWordPreservation = c; }
    }

    private static <T> T pick(Random rng, T[] arr) { return arr[rng.nextInt(arr.length)]; }

    private static List<FuzzCase> generateFuzzCorpus(Random rng, int totalCount) {
        List<FuzzCase> out = new ArrayList<>(totalCount);
        for (String e : new String[]{"", " ", "   \t\n  ", "\r\n", "\u0000\u0007\u0008\u001B", "\u200D", "\u200C", "\u09CD", "\u09BC\u09BC", "\u09DC\u09BC",
                "a", "অ", "।", "?", "!", "---", "🚀🔥🇧🇩", "https://github.com/muhib-karim/Rambler-Bangla", "dev@example.org @muhib_karim #Rambler39 10:30am"})
            out.add(new FuzzCase("edge", e, false));
        while (out.size() < totalCount) {
            int sz = out.size();
            switch (sz % 11) {
                case 0: out.add(new FuzzCase("pure_bn", buildWellFormedPureBanglaUtterance(rng, sz), true)); break;
                case 1: out.add(new FuzzCase("banglish", buildJoin(rng, 4 + rng.nextInt(6), BANGLISH_WORDS) + ".", true)); break;
                case 2: out.add(new FuzzCase("mixed", buildWellFormedMixedUtterance(rng, sz), true)); break;
                case 3: out.add(new FuzzCase("nfd_nfkd", Normalizer.normalize(buildWellFormedPureBanglaUtterance(rng, sz), rng.nextBoolean() ? Normalizer.Form.NFD : Normalizer.Form.NFKD), false)); break;
                case 4: {
                    StringBuilder sb = new StringBuilder(); int parts = 3 + rng.nextInt(5);
                    for (int i = 0; i < parts; i++) { if (i > 0) sb.append(' '); sb.append(pick(rng, BANGLA_WORDS)).append(pick(rng, ADVERSARIAL_UNICODE)); if (rng.nextBoolean()) sb.append(pick(rng, ENGLISH_WORDS)); }
                    out.add(new FuzzCase("zwj_nukta", sb.toString(), false)); break;
                }
                case 5: out.add(new FuzzCase("emoji_mix", pick(rng, BANGLA_WORDS) + " " + pick(rng, EMOJIS) + " " + pick(rng, ENGLISH_WORDS) + " " + pick(rng, EMOJIS) + " " + pick(rng, BANGLA_WORDS) + "।", true)); break;
                case 6: out.add(new FuzzCase("protected_spans", "আজকে " + pick(rng, PROTECTED_SPANS) + " এবং " + pick(rng, PROTECTED_SPANS) + " চেক করেছি।", true)); break;
                case 7: out.add(new FuzzCase("digits_currency", "আমাদের " + pick(rng, DIGITS_AND_CURRENCIES) + " বাজেটে " + pick(rng, ENGLISH_WORDS) + " এবং " + pick(rng, DIGITS_AND_CURRENCIES) + " লাগবে।", true)); break;
                case 8: out.add(new FuzzCase("punct_storm", pick(rng, PUNCT_STORMS) + " " + pick(rng, BANGLA_WORDS) + pick(rng, PUNCT_STORMS) + pick(rng, ENGLISH_WORDS) + pick(rng, PUNCT_STORMS), false)); break;
                case 9: { char ctrl = (char) rng.nextInt(32); out.add(new FuzzCase("control_ws", "  " + ctrl + pick(rng, BANGLA_WORDS) + "\t\n" + pick(rng, ENGLISH_WORDS) + ctrl + "   ", false)); break; }
                default: out.add(new FuzzCase("stress_100w", buildStressParagraph(rng, 80 + rng.nextInt(41), (sz % 3) + 1), true)); break;
            }
        }
        return out;
    }

    private static String buildJoin(Random rng, int len, String[] src) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) { if (i > 0) sb.append(' '); sb.append(pick(rng, src)); }
        return sb.toString();
    }

    private static String buildWellFormedPureBanglaUtterance(Random rng, int variant) {
        String b1 = pick(rng, BANGLA_WORDS), b2 = pick(rng, BANGLA_WORDS), b3 = pick(rng, BANGLA_WORDS),
                loan = pick(rng, ENGLISH_WORDS), bl = pick(rng, BANGLISH_WORDS), prot = pick(rng, PROTECTED_SPANS), emoji = pick(rng, EMOJIS);
        switch (variant % 6) {
            case 0: return "আমি আজকে " + loan + " নিয়ে " + b1 + " " + b2 + " করছি।";
            case 1: return "আমাদের নতুন " + loan + " এখন অনেক " + b1 + " চলছে " + emoji;
            case 2: return bl + " আজকে " + b1 + " এবং " + b2 + " দেখছে।";
            case 3: return "এই " + loan + " আপডেট " + prot + " লিংকে আছে।";
            case 4: return "সকালে " + b1 + " " + b2 + " " + b3 + " শেষ হয়েছে।";
            default: return "আজকে " + (10 + rng.nextInt(90)) + "% কাজ " + loan + " দিয়ে " + b1 + " করবো।";
        }
    }

    private static String buildWellFormedMixedUtterance(Random rng, int variant) {
        String en1 = pick(rng, ENGLISH_WORDS), en2 = pick(rng, ENGLISH_WORDS), b1 = pick(rng, BANGLA_WORDS), b2 = pick(rng, BANGLA_WORDS), prot = pick(rng, PROTECTED_SPANS);
        switch (variant % 5) {
            case 0: return "Please check the " + en1 + " and " + en2 + " before release.";
            case 1: return "আমাদের " + en1 + " আর " + en2 + " এখন অনেক ভালো কাজ করছে।";
            case 2: return "আমি আজকে নতুন " + en1 + "-টা চেক করে " + b1 + " পাঠাবো।";
            case 3: return "We deployed the " + en1 + " patch to " + prot + " yesterday.";
            default: return "আজকে " + b1 + " " + b2 + " এর জন্য " + en1 + " ব্যবহার করছি।";
        }
    }

    private static String buildStressParagraph(Random rng, int n, int mode) {
        StringBuilder sb = new StringBuilder(n * 10);
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(' ');
            sb.append(mode == 3 ? pick(rng, ENGLISH_WORDS) : mode == 2 ? (i % 3 == 0 ? pick(rng, ENGLISH_WORDS) : pick(rng, BANGLA_WORDS))
                    : (i % 5 == 0 ? pick(rng, ENGLISH_WORDS) : i % 7 == 0 ? pick(rng, BANGLISH_WORDS) : pick(rng, BANGLA_WORDS)));
            if ((i + 1) % 15 == 0) sb.append(mode == 3 ? '.' : '।');
        }
        return sb.toString();
    }

    private static int countTokens(String s) { String t = s == null ? "" : s.trim(); return t.isEmpty() ? 0 : t.split("\\s+").length; }
}
