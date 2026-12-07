package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.nio.charset.StandardCharsets;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * Unit tests for the Tier 3A RBLR v1 Bengali-script loanword repair engine
 * ({@link GboardRamblerLoanRepair} and {@link GboardRamblerLoanRepairData}).
 */
public final class GboardRamblerLoanRepairTest {

    @BeforeClass
    public static void loadTables() {
        assertTrue(GboardRamblerBanglaLexicon.loadBlockingForTesting() >= 100000);
        int count = GboardRamblerLoanRepair.loadBlockingForTesting();
        assertTrue("Expected >= 500 RBLR entries, got " + count, count >= 500);
    }

    @Test
    public void rblrTableLoadsCleanlyAndReportsValidMetadata() {
        assertTrue(GboardRamblerLoanRepair.isLoaded());
        assertEquals(GboardRamblerLoanRepairData.ENTRY_COUNT, GboardRamblerLoanRepair.entryCount());
        assertTrue(GboardRamblerLoanRepair.entryCount() >= 500);
        assertTrue(GboardRamblerLoanRepair.getLoadMs() >= 0L);
    }

    @Test
    public void verifiedLlmTransliterationSeedsRepairToCanonicalTargets() {
        String[][] cases = {
            {"অ্যাকুরাতে", "অ্যাকিউরেট"},
            {"আকুরাতে", "অ্যাকিউরেট"},
            {"অ্যাকুরেট", "অ্যাকিউরেট"},
            {"কনভেরসেতিওন", "কনভারসেশন"},
            {"কনভারসেতিওন", "কনভারসেশন"},
            {"ইম্প্রুভে", "ইমপ্রুভ"},
            {"ইমপ্রুভে", "ইমপ্রুভ"},
            {"ভিদেওশ", "ভিডিওস"},
            {"ভিদেওস", "ভিডিওস"},
            {"পদকুস্ত", "পডকাস্ট"},
            {"পডকুস্ত", "পডকাস্ট"},
            {"পদকস্ত", "পডকাস্ট"},
            {"আউতনমৌসল্য", "অটোনোমাসলি"},
            {"আউতনমাসলি", "অটোনোমাসলি"},
            {"আটনমস", "অটোনোমাস"},
            {"মাল্টপল", "মাল্টিপল"},
            {"পাউআরফাল", "পাওয়ারফুল"},
            {"অ্যামবিশিস", "অ্যাম্বিশাস"},
            {"ডিকটাতে", "ডিক্টেট"},
            {"ডিকতাতে", "ডিক্টেট"},
            {"পেরালেল", "প্যারালেল"},
            {"আগ্রেসিভ", "অ্যাগ্রেসিভ"},
            {"আডভ্যানসড", "অ্যাডভান্সড"},
            {"মেথোডস", "মেথডস"},
            {"রিসর্সিজ", "রিসোর্সেস"},
            {"রিসর্সেজ", "রিসোর্সেস"},
            {"ফ্যাক্টারি", "ফ্যাক্টরি"},
            {"ইম্পলিমেন্টেড", "ইমপ্লিমেন্টেড"},
            {"ইম্পলিমেন্ট", "ইমপ্লিমেন্ট"},
            {"উঠবের", "ইউটিউবের"},
            {"ইশু", "ইস্যু"},
            {"ইশুজ", "ইস্যুজ"},
            {"ইষুটা", "ইস্যুটা"},
            {"অ্যাকিয়ারাট", "অ্যাকিউরেট"},
            {"অ্যাকিয়ারটলি", "অ্যাকিউরেটলি"},
            {"ইম্প্লেমেন্ট", "ইমপ্লিমেন্ট"},
            {"কন্টিনিউঅসলি", "কন্টিনিউয়াসলি"},
            {"প্রাইঅরটি", "প্রায়োরিটি"},
            {"রেজুম", "রিজিউম"},
            {"আডভ্যানস্ট", "অ্যাডভান্সড"},
            {"জেমিনাই", "জেমিনি"},
            {"বান্চ", "বাঞ্চ"},
        };
        for (String[] pair : cases) {
            String fixed = GboardRamblerLoanRepair.repairWord(pair[0]);
            assertEquals("Failed repair for " + pair[0], pair[1], fixed);
            assertTrue("Expected canonical target: " + pair[1],
                    GboardRamblerLoanRepair.isCanonicalLoanTarget(pair[1]));
            assertNull("repairWord must be strictly idempotent on " + fixed,
                    GboardRamblerLoanRepair.repairWord(fixed));
        }
    }

    @Test
    public void systematicAvroSilentEAndDentalizedVariantsRepairCleanly() {
        String[][] cases = {
            {"অ্যাকাউন্ত", "অ্যাকাউন্ট"},
            {"ইন্তারনেত", "ইন্টারনেট"},
            {"আপদেত", "আপডেট"},
            {"দিলিত", "ডিলিট"},
            {"কিবোর্দ", "কিবোর্ড"},
            {"দেভেলপমেন্ত", "ডেভেলপমেন্ট"},
            {"নোটিফিকেতিওন", "নোটিফিকেশন"},
            {"প্রেজেন্টেতিওন", "প্রেজেন্টেশন"},
            {"ট্রান্সলাতে", "ট্রান্সলেট"},
            {"চকলাতে", "চকলেট"},
            {"অ্যান্দ্রয়েদ", "অ্যান্ড্রয়েড"},
        };
        for (String[] pair : cases) {
            String fixed = GboardRamblerLoanRepair.repairWord(pair[0]);
            assertEquals("Failed variant repair for " + pair[0], pair[1], fixed);
            assertNull("Idempotency violation on " + fixed,
                    GboardRamblerLoanRepair.repairWord(fixed));
        }
    }

    @Test
    public void safeEncliticSuffixFallbackRepairsInflectedBadLoanwords() {
        assertEquals("পডকাস্টটা", GboardRamblerLoanRepair.repairWord("পডকুস্তটা"));
        assertEquals("পডকাস্টের", GboardRamblerLoanRepair.repairWord("পডকুস্তের"));
        assertEquals("পডকাস্টগুলো", GboardRamblerLoanRepair.repairWord("পডকুস্তগুলো"));
        assertEquals("পডকাস্টগুলোতে", GboardRamblerLoanRepair.repairWord("পডকুস্তগুলোতে"));
        assertEquals("অ্যাকিউরেটটা", GboardRamblerLoanRepair.repairWord("অ্যাকুরাতেটা"));
        assertEquals("অ্যাকিউরেটই", GboardRamblerLoanRepair.repairWord("অ্যাকুরাতেই"));
        assertEquals("ইস্যুটা", GboardRamblerLoanRepair.repairWord("ইশুটা"));
        assertEquals("ইস্যুর", GboardRamblerLoanRepair.repairWord("ইশুর"));
        assertEquals("ইস্যুগুলো", GboardRamblerLoanRepair.repairWord("ইশুগুলো"));
        assertEquals("ইস্যুটা", GboardRamblerLoanRepair.repairWord("ইষুটা"));
        assertEquals("কনভারসেশনটা", GboardRamblerLoanRepair.repairWord("কনভেরসেতিওনটা"));
        assertEquals("কনভারসেশনের", GboardRamblerLoanRepair.repairWord("কনভেরসেতিওনের"));

        // Morphophonemic suffix incompatibility is rejected cleanly
        assertNull(GboardRamblerLoanRepair.repairWord("ইশুের"));
        assertNull(GboardRamblerLoanRepair.repairWord("অ্যাকুরাতের"));

        // Already-repaired suffixed loanwords stay strictly untouched
        assertNull(GboardRamblerLoanRepair.repairWord("পডকাস্টটা"));
        assertNull(GboardRamblerLoanRepair.repairWord("ইস্যুটা"));
        assertNull(GboardRamblerLoanRepair.repairWord("অ্যাকিউরেটটা"));
    }

    @Test
    public void zeroFalsePositivesOnValidBengaliAndCuratedLoanOutputs() {
        assertNull(GboardRamblerLoanRepair.repairWord(null));
        assertNull(GboardRamblerLoanRepair.repairWord(""));
        assertNull(GboardRamblerLoanRepair.repairWord("কখ"));
        assertFalse(GboardRamblerLoanRepair.isCanonicalLoanTarget(null));
        assertFalse(GboardRamblerLoanRepair.isCanonicalLoanTarget(""));

        String[] protectedWords = {
            "আমি", "বাংলাদেশ", "কথা", "ভালো", "অনেক", "ব্যবহার", "সমস্যা",
            "পৃথিবী", "বিদ্যালয়", "ইষু", "কল", "বাস", "কার", "রং", "নাও",
            "বিকাশ", "নগদ", "আপডেটে", "মেসেজে", "ফোনে", "ফাইলে", "কিবোর্ডে",
            "পডকাস্টে", "অফিসে", "পডকাস্ট", "অ্যাকিউরেট", "ইস্যু", "ইমপ্রুভ"
        };
        for (String w : protectedWords) {
            assertNull("Must never alter protected word: " + w,
                    GboardRamblerLoanRepair.repairWord(w));
        }

        // Native Bengali homographs must never be flagged as canonical loan targets
        for (String homograph : new String[] {"কল", "বাস", "কার", "আর", "নাও", "রং", "বিকাশ", "নগদ"}) {
            assertFalse("Native homograph must not be canonical target: " + homograph,
                    GboardRamblerLoanRepair.isCanonicalLoanTarget(homograph));
        }
    }

    @Test
    public void precomposedNuktaNormalizesToNfcCleanly() {
        // U+09DF (precomposed য়) normalizes to U+09AF U+09BC in NFC
        assertEquals("অ্যান্ড্রয়েড", GboardRamblerLoanRepair.repairWord("অ্যান্দ্র\u09dfেদ"));
        assertTrue(GboardRamblerLoanRepair.isCanonicalLoanTarget("পাও\u09dfারফুল"));
    }

    @Test
    public void decodeRblrV1RejectsMalformedPayloadsAndAcceptsEmptyTable() {
        // Valid 0-entry empty RBLR v1 header
        byte[] empty = new byte[] {
            'R', 'B', 'L', 'R', 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
        };
        GboardRamblerLoanRepair.Snapshot emptySnap = GboardRamblerLoanRepair.decodeRblrV1(empty);
        assertEquals(0, emptySnap.repairMap.size());
        assertEquals(0, emptySnap.canonicalTargets.size());

        // Invalid magic
        expectDecodeThrows(new byte[] {'R', 'B', 'L', 'M', 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
        // Unsupported version
        expectDecodeThrows(new byte[] {'R', 'B', 'L', 'R', 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
        // Unsupported flags
        expectDecodeThrows(new byte[] {'R', 'B', 'L', 'R', 0, 1, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0});
        // Truncated header
        expectDecodeThrows(new byte[] {'R', 'B', 'L', 'R'});
        // Entry count mismatch
        byte[] payload = "অ্যাকুরাতে\tঅ্যাকিউরেট".getBytes(StandardCharsets.UTF_8);
        byte[] badCount = new byte[16 + payload.length];
        badCount[0] = 'R';
        badCount[1] = 'B';
        badCount[2] = 'L';
        badCount[3] = 'R';
        badCount[5] = 1;
        badCount[11] = 2; // claims 2 entries, only 1 present
        badCount[15] = (byte) payload.length;
        System.arraycopy(payload, 0, badCount, 16, payload.length);
        expectDecodeThrows(badCount);
    }

    @Test
    public void preloadIsIdempotentAndSafeOutsideVoice() {
        GboardRamblerLoanRepair.preload();
        GboardRamblerLoanRepair.preload();
        assertTrue(GboardRamblerLoanRepair.isLoaded());
        assertEquals("পডকাস্ট", GboardRamblerLoanRepair.repairWord("পদকুস্ত"));
    }

    private static void expectDecodeThrows(byte[] raw) {
        try {
            GboardRamblerLoanRepair.decodeRblrV1(raw);
            fail("Expected IllegalStateException for malformed RBLR payload");
        } catch (IllegalStateException expected) {
            // Expected
        }
    }
}
