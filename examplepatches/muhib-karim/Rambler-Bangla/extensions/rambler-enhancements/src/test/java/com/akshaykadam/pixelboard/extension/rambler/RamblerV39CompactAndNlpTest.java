package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.file.Files;
import java.util.Collections;

/**
 * Targeted regression suite for Rambler Bangla v39.0.0 compact engine, NLP bugfixes,
 * RBPN v2 Viterbi CRF runtime, Germanic hard-G G2P, and expanded zero-FP Bangla ITN.
 */
public final class RamblerV39CompactAndNlpTest {

    @Test
    public void englishWordsCleanupAndImmutableCompactSet() {
        assertTrue(GboardRamblerEnglishWords.WORD_COUNT >= 20000);
        int loaded = GboardRamblerScriptFix.ensureDictionary();
        assertTrue("Expected >= 20000 English words, got " + loaded, loaded >= 20000);

        // Repaired split words present
        assertTrue(GboardRamblerScriptFix.ENGLISH.contains("light"));
        assertTrue(GboardRamblerScriptFix.ENGLISH.contains("packing"));
        assertTrue(GboardRamblerScriptFix.ENGLISH.contains("requests"));
        assertTrue(GboardRamblerScriptFix.ENGLISH.contains("sufficient"));
        assertTrue(GboardRamblerScriptFix.ENGLISH.contains("office"));

        // Purged spam/adult/typo entries absent
        assertFalse(GboardRamblerScriptFix.ENGLISH.contains("cumshot"));
        assertFalse(GboardRamblerScriptFix.ENGLISH.contains("phonephone"));
        assertFalse(GboardRamblerScriptFix.ENGLISH.contains("accomodation"));
        assertFalse(GboardRamblerScriptFix.ENGLISH.contains("alot"));

        // CompactAsciiWordSet is strictly immutable
        try {
            GboardRamblerScriptFix.ENGLISH.add("zztest");
            fail("Expected UnsupportedOperationException on ENGLISH.add()");
        } catch (UnsupportedOperationException expected) {
            // Expected
        }
    }

    @Test
    public void englishG2pDistinguishesGermanicHardGFromRomanceSoftG() {
        String[] hardG = {
                "target", "begin", "finger", "burger", "hamburger", "get", "give", "gear",
                "girl", "gift", "eager", "anger", "angry", "tiger", "trigger", "debugger",
                "logger", "bigger", "dagger", "stagger", "linger", "hunger", "hungry",
                "forget", "forgive", "together"
        };
        for (String word : hardG) {
            String bn = GboardRamblerEnglishG2P.transliterate(word, Collections.<String>emptySet());
            assertTrue("Expected hard-G 'গ' in G2P(" + word + ") = " + bn, bn.contains("গ"));
        }

        String[] softG = {"forge", "vegetable", "suggest", "exaggerate", "page", "giant", "magic", "energy"};
        for (String word : softG) {
            String bn = GboardRamblerEnglishG2P.transliterate(word, Collections.<String>emptySet());
            assertTrue("Expected soft-G 'জ' in G2P(" + word + ") = " + bn, bn.contains("জ"));
        }
    }

    @Test
    public void banglaItnHandlesDecimalsPercentagesDatesAndClockTimesWithZeroFpGuards() {
        // Decimals
        assertEquals("তাপমাত্রা ৩.৫ ডিগ্রি", GboardRamblerBanglaITN.normalize("তাপমাত্রা তিন দশমিক পাঁচ ডিগ্রি", true));
        assertEquals("তাপমাত্রা 3.5 ডিগ্রি", GboardRamblerBanglaITN.normalize("তাপমাত্রা তিন দশমিক পাঁচ ডিগ্রি", false));
        assertEquals("মান ০.২৫ হবে", GboardRamblerBanglaITN.normalize("মান শূন্য দশমিক দুই পাঁচ হবে", true));

        // Percentages + v39-hy-08 guard
        assertEquals("ছাড় ৫০% চলছে", GboardRamblerBanglaITN.normalize("ছাড় পঞ্চাশ পার্সেন্ট চলছে", true));
        assertEquals("ব্যাটারি ১০০% ফুল", GboardRamblerBanglaITN.normalize("ব্যাটারি একশো শতাংশ ফুল", true));
        assertEquals("সুদ ৩.৫% হবে", GboardRamblerBanglaITN.normalize("সুদ তিন দশমিক পাঁচ শতাংশ হবে", true));
        assertEquals(
                "আমার ফোনের চার্জ এখন আশি শতাংশ।",
                GboardRamblerBanglaITN.normalize("আমার ফোনের চার্জ এখন আশি শতাংশ।", true));

        // Calendar dates + quote & পহেলা বৈশাখ guards
        assertEquals("২১শে ফেব্রুয়ারি আন্তর্জাতিক মাতৃভাষা দিবস",
                GboardRamblerBanglaITN.normalize("একুশে ফেব্রুয়ারি আন্তর্জাতিক মাতৃভাষা দিবস", true));
        assertEquals("১৫ই আগস্ট শোক দিবস",
                GboardRamblerBanglaITN.normalize("পনেরোই আগস্ট শোক দিবস", true));
        assertEquals("১৬ই ডিসেম্বর বিজয় দিবস",
                GboardRamblerBanglaITN.normalize("ষোলই ডিসেম্বর বিজয় দিবস", true));
        assertEquals("২৬শে মার্চ স্বাধীনতা দিবস",
                GboardRamblerBanglaITN.normalize("ছাব্বিশে মার্চ স্বাধীনতা দিবস", true));
        assertEquals("‘একুশে ফেব্রুয়ারি’ আমাদের গর্ব",
                GboardRamblerBanglaITN.normalize("‘একুশে ফেব্রুয়ারি’ আমাদের গর্ব", true));
        assertEquals("পহেলা বৈশাখে রমনার বটমূলে গান শুনতে যাই।",
                GboardRamblerBanglaITN.normalize("পহেলা বৈশাখে রমনার বটমূলে গান শুনতে যাই।", true));

        // Clock times + bangla_eval & "একটা বাজে কাজ" guards
        assertEquals("সকাল ৯:১৫ মিটিং",
                GboardRamblerBanglaITN.normalize("সকাল নয়টা পনেরো মিটিং", true));
        assertEquals("রাত ১০:৪৫ বাস ছাড়বে",
                GboardRamblerBanglaITN.normalize("রাত দশটা পঁয়তাল্লিশ মিনিট বাস ছাড়বে", true));
        assertEquals("এখন ৯টা বাজে",
                GboardRamblerBanglaITN.normalize("এখন নয়টা বাজে", true));
        assertEquals("এটা একটা বাজে কাজ",
                GboardRamblerBanglaITN.normalize("এটা একটা বাজে কাজ", true));
        assertEquals("সকাল সাতটায় ঘুম থেকে উঠি",
                GboardRamblerBanglaITN.normalize("সকাল সাতটায় ঘুম থেকে উঠি", true));

        // Strict idempotency on all converted outputs
        String[] samples = {
                "তাপমাত্রা তিন দশমিক পাঁচ ডিগ্রি",
                "ছাড় পঞ্চাশ পার্সেন্ট চলছে",
                "একুশে ফেব্রুয়ারি আমাদের গর্ব",
                "সকাল নয়টা পনেরো মিটিং",
                "এখন নয়টা বাজে"
        };
        for (String s : samples) {
            String first = GboardRamblerBanglaITN.normalize(s, true);
            String second = GboardRamblerBanglaITN.normalize(first, true);
            assertEquals("ITN must be idempotent for: " + s, first, second);
        }
    }

    @Test
    public void normalizerPreservesStandaloneCorpseAndUnifiesBanglaAcademySpellings() {
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        // Standalone "শব" is no longer blindly rewritten pre-LM
        String corpse = GboardRamblerBanglaNormalizer.normalize("নদীর তীরে একটি শব ভেসে এলো।", false);
        assertTrue("Expected standalone 'শব' preserved in corpse context: " + corpse, corpse.contains("শব"));

        // Unambiguous compound "শবকিছু" still normalizes
        String all = GboardRamblerBanglaNormalizer.normalize("শবকিছু ঠিক আছে", false);
        assertTrue("Expected 'সবকিছু' in: " + all, all.contains("সবকিছু"));

        // Unified Bangla Academy spellings
        String acad = GboardRamblerBanglaNormalizer.normalize("ব্যাক্তি জানুয়ারী মাসে নতুন স্ক্রীন ও ডেক্সটপ সনাক্ত করেছে", false);
        assertTrue(acad.contains("ব্যক্তি"));
        assertTrue(acad.contains("জানুয়ারি"));
        assertTrue(acad.contains("স্ক্রিন"));
        assertTrue(acad.contains("ডেস্কটপ"));
        assertTrue(acad.contains("শনাক্ত"));
    }

    @Test
    public void punctuationHandlesInlineDecimalsVersionsAbbrevsLongLinesAndIsIdempotent() {
        GboardRamblerPunctuation.preload();
        assertTrue(GboardRamblerPunctuation.isLoaded());

        String dec = GboardRamblerPunctuation.punctuate("দাম ৩.৫ লাখ টাকা হবে", GboardRamblerPunctuation.MODE_SMART);
        assertTrue("Inline decimal should not block terminal punct: " + dec, dec.endsWith("।"));
        assertEquals(dec, GboardRamblerPunctuation.punctuate(dec, GboardRamblerPunctuation.MODE_SMART));

        String ver = GboardRamblerPunctuation.punctuate("ভার্সন v39.0 খুব দ্রুত কাজ করে", GboardRamblerPunctuation.MODE_SMART);
        assertTrue("Inline version should not block terminal punct: " + ver, ver.endsWith("।"));

        String abbrev = GboardRamblerPunctuation.punctuate("ডা. করিম আজ অফিসে এসেছেন", GboardRamblerPunctuation.MODE_SMART);
        assertTrue("Inline abbreviation should not block terminal punct: " + abbrev, abbrev.endsWith("।"));

        String numEnd = GboardRamblerPunctuation.punctuate("আজকের স্কোর হলো ৫০০", GboardRamblerPunctuation.MODE_SMART);
        assertTrue("Numeric terminal token should receive punct: " + numEnd, numEnd.endsWith("।"));

        // Long single-line >512 chars must punctuate cleanly and remain strictly idempotent
        StringBuilder longLine = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0) longLine.append(' ');
            longLine.append("আমি আজকে অফিসে গিয়ে নতুন প্রজেক্টের কাজ শেষ করেছি");
        }
        String rawLong = longLine.toString();
        assertTrue(rawLong.length() > 512 && rawLong.length() <= 2048);
        String p1 = GboardRamblerPunctuation.punctuate(rawLong, GboardRamblerPunctuation.MODE_SMART);
        assertTrue("Long line >512 chars should be punctuated", !p1.equals(rawLong));
        String p2 = GboardRamblerPunctuation.punctuate(p1, GboardRamblerPunctuation.MODE_SMART);
        assertEquals("Long-line punctuation must be strictly idempotent", p1, p2);

        // Continuous >512-char single sentence with no clause starters around the 420-char split point
        // must NOT insert spurious mid-sentence terminal '।'/'?' at the chunk split boundary.
        StringBuilder continuous = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0) continuous.append(' ');
            continuous.append("আজকের বড় মিটিংয়ের নতুন রিপোর্টের বিস্তারিত তথ্য");
        }
        continuous.append(" ভালোভাবে আলোচনা করা হয়েছে");
        String rawCont = continuous.toString();
        assertTrue(rawCont.length() > 512 && rawCont.length() <= 2048);
        String pCont = GboardRamblerPunctuation.punctuate(rawCont, GboardRamblerPunctuation.MODE_SMART);
        assertTrue("Continuous >512-char sentence should still end with dari: " + pCont,
                pCont.endsWith("।"));
        // Verify no spurious mid-sentence '।' or '?' was injected near the ~420-char split boundary
        String beforeLast = pCont.substring(0, pCont.length() - 1);
        assertFalse("Mid-sentence chunk split must not inject spurious '?': " + pCont,
                beforeLast.contains("?"));
        assertFalse("Mid-sentence chunk split must not inject spurious '।': " + pCont,
                beforeLast.contains("।"));
        assertEquals("Continuous long-line punctuation must be idempotent",
                pCont, GboardRamblerPunctuation.punctuate(pCont, GboardRamblerPunctuation.MODE_SMART));
    }

    @Test
    public void binaryCacheAtomicRoundTripAndCorruptFallback() throws Exception {
        File tmpDir = Files.createTempDirectory("rambler_codec_test").toFile();
        try {
            File staleDir = new File(new File(tmpDir, "rambler_ml_cache"), "old_v0");
            assertTrue(staleDir.mkdirs());
            assertTrue(new File(staleDir, "stale.bin").createNewFile());

            GboardRamblerPayloadCodec.testCacheDirOverride = tmpDir;
            File cacheDir = GboardRamblerPayloadCodec.resolveUnlockedCacheDir();
            assertNotNull("Expected unlocked override cache directory", cacheDir);
            assertTrue(cacheDir.isDirectory());
            assertEquals("test", cacheDir.getName());
            assertEquals("rambler_ml_cache", cacheDir.getParentFile().getName());
            assertFalse("Stale sibling version dir should be pruned", staleDir.exists());

            final int magic = 0x52425431;
            final int version = 1;
            final int schemaHash = 42;
            final byte[] expectedBytes = new byte[] {1, 2, 3, -4, 5, 127};
            final int[] expectedInts = new int[] {10, -20, 300000, Integer.MAX_VALUE};
            final char[] expectedChars = new char[] {'ক', 'ল', 'ম', 'Z'};
            final long[] expectedLongs = new long[] {0L, 1234567890123L, -9876543210L};

            boolean wrote = GboardRamblerPayloadCodec.writeBinaryCacheAtomic(
                    cacheDir, "test_idx.bin", magic, version, schemaHash,
                    (ch, buf) -> {
                        GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, expectedBytes);
                        GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, expectedInts);
                        GboardRamblerPayloadCodec.writeAlignedCharArray(ch, buf, expectedChars);
                        GboardRamblerPayloadCodec.writeAlignedLongArray(ch, buf, expectedLongs);
                    });
            assertTrue("Atomic binary cache write should succeed", wrote);

            File cacheFile = new File(cacheDir, "test_idx.bin");
            MappedByteBuffer mbb = GboardRamblerPayloadCodec.mapCacheFileReadOnly(
                    cacheFile, magic, version, schemaHash);
            assertNotNull(mbb);
            assertArrayEquals(expectedBytes, GboardRamblerPayloadCodec.readAlignedByteArray(mbb, 64));
            assertArrayEquals(expectedInts, GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 64));
            assertArrayEquals(expectedChars, GboardRamblerPayloadCodec.readAlignedCharArray(mbb, 64));
            assertArrayEquals(expectedLongs, GboardRamblerPayloadCodec.readAlignedLongArray(mbb, 64));

            // Wrong magic / schema hash must fail closed with IOException
            for (int[] badHeader : new int[][] {
                    {magic ^ 1, version, schemaHash},
                    {magic, version, schemaHash + 1},
            }) {
                try {
                    GboardRamblerPayloadCodec.mapCacheFileReadOnly(
                            cacheFile, badHeader[0], badHeader[1], badHeader[2]);
                    fail("Expected IOException for mismatched cache header");
                } catch (IOException expected) {
                    // Expected
                }
            }

            // Flipped footer byte must fail footer integrity check
            File flippedFooter = new File(cacheDir, "bad_footer.bin");
            Files.copy(cacheFile.toPath(), flippedFooter.toPath());
            try (RandomAccessFile raf = new RandomAccessFile(flippedFooter, "rw")) {
                long pos = raf.length() - 1;
                raf.seek(pos);
                int b = raf.read();
                raf.seek(pos);
                raf.write(b ^ 0x01);
            }
            try {
                GboardRamblerPayloadCodec.mapCacheFileReadOnly(flippedFooter, magic, version, schemaHash);
                fail("Expected IOException for corrupted footer");
            } catch (IOException expected) {
                // Expected
            }

            // Truncated cache file must fail size/header check
            File truncated = new File(cacheDir, "truncated.bin");
            byte[] fullBytes = Files.readAllBytes(cacheFile.toPath());
            Files.write(truncated.toPath(), java.util.Arrays.copyOf(fullBytes, 16));
            try {
                GboardRamblerPayloadCodec.mapCacheFileReadOnly(truncated, magic, version, schemaHash);
                fail("Expected IOException for truncated cache file");
            } catch (IOException expected) {
                // Expected
            }

            // Path traversal filenames must be rejected fail-closed
            assertFalse(GboardRamblerPayloadCodec.writeBinaryCacheAtomic(
                    cacheDir, "../escape.bin", magic, version, schemaHash, (ch, buf) -> {}));
            assertFalse(GboardRamblerPayloadCodec.writeBinaryCacheAtomic(
                    cacheDir, "sub/file.bin", magic, version, schemaHash, (ch, buf) -> {}));
            for (String badAsset : new String[] {"../escape.bin", "sub/file.bin"}) {
                try {
                    GboardRamblerPayloadCodec.openAssetStream(badAsset).close();
                    fail("Expected IOException for path traversal asset name: " + badAsset);
                } catch (IOException expected) {
                    // Expected
                }
            }
        } finally {
            GboardRamblerPayloadCodec.testCacheDirOverride = null;
            deleteTestTree(tmpDir);
        }
    }

    private static void deleteTestTree(File target) {
        if (target == null || !target.exists()) return;
        File[] children = target.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteTestTree(child);
            }
        }
        target.delete();
    }
}
