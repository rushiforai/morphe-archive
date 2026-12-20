package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import org.junit.*;

import java.nio.charset.StandardCharsets;

public final class GboardRamblerLoanRepairTest {

    @BeforeClass
    public static void loadTables() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 100000);
        assertTrue(GboardRamblerLoanRepair.loadBlockingForTesting() >= 500);
    }

    @Test
    public void rblrTableLoadsCleanlyAndReportsValidMetadata() {
        assertTrue(GboardRamblerLoanRepair.isLoaded());
        assertEquals(GboardRamblerLoanRepairData.ENTRY_COUNT, GboardRamblerLoanRepair.entryCount());
        assertTrue(GboardRamblerLoanRepair.entryCount() >= 500 && GboardRamblerLoanRepair.getLoadMs() >= 0L);
    }

    @Test
    public void verifiedLlmTransliterationSeedsRepairToCanonicalTargets() {
        String[][] cases = {
                {"অ্যাকুরাতে", "অ্যাকিউরেট"}, {"আকুরাতে", "অ্যাকিউরেট"}, {"অ্যাকুরেট", "অ্যাকিউরেট"},
                {"কনভেরসেতিওন", "কনভারসেশন"}, {"কনভারসেতিওন", "কনভারসেশন"}, {"ইম্প্রুভে", "ইমপ্রুভ"}, {"ইমপ্রুভে", "ইমপ্রুভ"},
                {"ভিদেওশ", "ভিডিওস"}, {"ভিদেওস", "ভিডিওস"}, {"পদকুস্ত", "পডকাস্ট"}, {"পডকুস্ত", "পডকাস্ট"}, {"পদকস্ত", "পডকাস্ট"},
                {"আউতনমৌসল্য", "অটোনোমাসলি"}, {"আউতনমাসলি", "অটোনোমাসলি"}, {"আটনমস", "অটোনোমাস"}, {"মাল্টপল", "মাল্টিপল"},
                {"পাউআরফাল", "পাওয়ারফুল"}, {"অ্যামবিশিস", "অ্যাম্বিশাস"}, {"ডিকটাতে", "ডিক্টেট"}, {"ডিকতাতে", "ডিক্টেট"},
                {"পেরালেল", "প্যারালেল"}, {"আগ্রেসিভ", "অ্যাগ্রেসিভ"}, {"আডভ্যানসড", "অ্যাডভান্সড"}, {"মেথোডস", "মেথডস"},
                {"রিসর্সিজ", "রিসোর্সেস"}, {"রিসর্সেজ", "রিসোর্সেস"}, {"ফ্যাক্টারি", "ফ্যাক্টরি"}, {"ইম্পলিমেন্টেড", "ইমপ্লিমেন্টেড"},
                {"ইম্পলিমেন্ট", "ইমপ্লিমেন্ট"}, {"উঠবের", "ইউটিউবের"}, {"ইশু", "ইস্যু"}, {"ইশুজ", "ইস্যুজ"}, {"ইষুটা", "ইস্যুটা"},
                {"অ্যাকিয়ারাট", "অ্যাকিউরেট"}, {"অ্যাকিয়ারটলি", "অ্যাকিউরেটলি"}, {"ইম্প্লেমেন্ট", "ইমপ্লিমেন্ট"},
                {"কন্টিনিউঅসলি", "কন্টিনিউয়াসলি"}, {"প্রাইঅরটি", "প্রায়োরিটি"}, {"রেজুম", "রিজিউম"},
                {"আডভ্যানস্ট", "অ্যাডভান্সড"}, {"জেমিনাই", "জেমিনি"}, {"বান্চ", "বাঞ্চ"}
        };
        for (String[] p : cases) {
            String fx = GboardRamblerLoanRepair.repairWord(p[0]);
            assertEquals(p[1], fx); assertTrue(GboardRamblerLoanRepair.isCanonicalLoanTarget(p[1]));
            assertNull(GboardRamblerLoanRepair.repairWord(fx));
        }
    }

    @Test
    public void systematicAvroSilentEAndDentalizedVariantsRepairCleanly() {
        for (String[] p : new String[][]{
                {"অ্যাকাউন্ত", "অ্যাকাউন্ট"}, {"ইন্তারনেত", "ইন্টারনেট"}, {"আপদেত", "আপডেট"}, {"দিলিত", "ডিলিট"}, {"কিবোর্দ", "কিবোর্ড"},
                {"দেভেলপমেন্ত", "ডেভেলপমেন্ট"}, {"নোটিফিকেতিওন", "নোটিফিকেশন"}, {"প্রেজেন্টেতিওন", "প্রেজেন্টেশন"},
                {"ট্রান্সলাতে", "ট্রান্সলেট"}, {"চকলাতে", "চকলেট"}, {"অ্যান্দ্রয়েদ", "অ্যান্ড্রয়েড"}
        }) {
            String fx = GboardRamblerLoanRepair.repairWord(p[0]);
            assertEquals(p[1], fx); assertNull(GboardRamblerLoanRepair.repairWord(fx));
        }
    }

    @Test
    public void safeEncliticSuffixFallbackRepairsInflectedBadLoanwords() {
        for (String[] p : new String[][]{
                {"পডকুস্তটা", "পডকাস্টটা"}, {"পডকুস্তের", "পডকাস্টের"}, {"পডকুস্তগুলো", "পডকাস্টগুলো"}, {"পডকুস্তগুলোতে", "পডকাস্টগুলোতে"},
                {"অ্যাকুরাতেটা", "অ্যাকিউরেটটা"}, {"অ্যাকুরাতেই", "অ্যাকিউরেটই"}, {"ইশুটা", "ইস্যুটা"}, {"ইশুর", "ইস্যুর"},
                {"ইশুগুলো", "ইস্যুগুলো"}, {"ইষুটা", "ইস্যুটা"}, {"কনভেরসেতিওনটা", "কনভারসেশনটা"}, {"কনভেরসেতিওনের", "কনভারসেশনের"}
        }) assertEquals(p[1], GboardRamblerLoanRepair.repairWord(p[0]));
        for (String u : new String[]{"ইশুের", "অ্যাকুরাতের", "পডকাস্টটা", "ইস্যুটা", "অ্যাকিউরেটটা"})
            assertNull(GboardRamblerLoanRepair.repairWord(u));
    }

    @Test
    public void zeroFalsePositivesOnValidBengaliAndCuratedLoanOutputs() {
        for (String s : new String[]{null, "", "কখ"}) assertNull(GboardRamblerLoanRepair.repairWord(s));
        assertFalse(GboardRamblerLoanRepair.isCanonicalLoanTarget(null) || GboardRamblerLoanRepair.isCanonicalLoanTarget(""));
        for (String w : new String[]{"আমি", "বাংলাদেশ", "কথা", "ভালো", "অনেক", "ব্যবহার", "সমস্যা", "পৃথিবী", "বিদ্যালয়", "ইষু",
                "কল", "বাস", "কার", "রং", "নাও", "বিকাশ", "নগদ", "আপডেটে", "মেসেজে", "ফোনে", "ফাইলে", "কিবোর্ডে", "পডকাস্টে",
                "অফিসে", "পডকাস্ট", "অ্যাকিউরেট", "ইস্যু", "ইমপ্রুভ"})
            assertNull(GboardRamblerLoanRepair.repairWord(w));
        for (String h : new String[]{"কল", "বাস", "কার", "আর", "নাও", "রং", "বিকাশ", "নগদ"})
            assertFalse(GboardRamblerLoanRepair.isCanonicalLoanTarget(h));
    }

    @Test
    public void precomposedNuktaNormalizesToNfcCleanly() {
        assertEquals("অ্যান্ড্রয়েড", GboardRamblerLoanRepair.repairWord("অ্যান্দ্র\u09dfেদ"));
        assertTrue(GboardRamblerLoanRepair.isCanonicalLoanTarget("পাও\u09dfারফুল"));
    }

    @Test
    public void decodeRblrV1RejectsMalformedPayloadsAndAcceptsEmptyTable() {
        GboardRamblerLoanRepair.Snapshot empty = GboardRamblerLoanRepair.decodeRblrV1(new byte[]{'R', 'B', 'L', 'R', 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
        assertEquals(0, empty.repairMap.size()); assertEquals(0, empty.canonicalTargets.size());
        expectDecodeThrows(new byte[]{'R', 'B', 'L', 'M', 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
        expectDecodeThrows(new byte[]{'R', 'B', 'L', 'R', 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
        expectDecodeThrows(new byte[]{'R', 'B', 'L', 'R', 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0});
        expectDecodeThrows(new byte[]{'R', 'B', 'L', 'R'});
        byte[] pl = "অ্যাকুরাতে\tঅ্যাকিউরেট".getBytes(StandardCharsets.UTF_8), bad = new byte[16 + pl.length];
        bad[0] = 'R'; bad[1] = 'B'; bad[2] = 'L'; bad[3] = 'R'; bad[5] = 1; bad[11] = 2; bad[15] = (byte) pl.length;
        System.arraycopy(pl, 0, bad, 16, pl.length);
        expectDecodeThrows(bad);
    }

    @Test
    public void preloadIsIdempotentAndSafeOutsideVoice() {
        GboardRamblerLoanRepair.preload(); GboardRamblerLoanRepair.preload();
        assertTrue(GboardRamblerLoanRepair.isLoaded());
        assertEquals("পডকাস্ট", GboardRamblerLoanRepair.repairWord("পদকুস্ত"));
    }

    private static void expectDecodeThrows(byte[] raw) {
        try { GboardRamblerLoanRepair.decodeRblrV1(raw); fail(); } catch (IllegalStateException expected) {}
    }
}
