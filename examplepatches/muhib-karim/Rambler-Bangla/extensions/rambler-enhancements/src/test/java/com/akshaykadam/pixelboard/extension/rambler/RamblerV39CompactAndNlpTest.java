package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import org.junit.Test;

import java.io.*;
import java.nio.MappedByteBuffer;
import java.nio.file.Files;
import java.util.*;

public final class RamblerV39CompactAndNlpTest {

    @Test
    public void englishWordsCleanupAndImmutableCompactSet() {
        assertTrue(GboardRamblerEnglishWords.WORD_COUNT >= 20000);
        assertTrue(GboardRamblerScriptFix.ensureDictionary() >= 20000);
        for (String ok : new String[]{"light", "packing", "requests", "sufficient", "office"}) assertTrue(GboardRamblerScriptFix.ENGLISH.contains(ok));
        for (String bad : new String[]{"cumshot", "phonephone", "accomodation", "alot"}) assertFalse(GboardRamblerScriptFix.ENGLISH.contains(bad));
        try { GboardRamblerScriptFix.ENGLISH.add("zztest"); fail(); } catch (UnsupportedOperationException expected) {}
    }

    @Test
    public void englishG2pDistinguishesGermanicHardGFromRomanceSoftG() {
        for (String w : new String[]{"target", "begin", "finger", "burger", "hamburger", "get", "give", "gear", "girl", "gift", "eager", "anger", "angry",
                "tiger", "trigger", "debugger", "logger", "bigger", "dagger", "stagger", "linger", "hunger", "hungry", "forget", "forgive", "together"})
            assertTrue(GboardRamblerEnglishG2P.transliterate(w, Collections.<String>emptySet()).contains("গ"));
        for (String w : new String[]{"forge", "vegetable", "suggest", "exaggerate", "page", "giant", "magic", "energy"})
            assertTrue(GboardRamblerEnglishG2P.transliterate(w, Collections.<String>emptySet()).contains("জ"));
    }

    @Test
    public void banglaItnHandlesDecimalsPercentagesDatesAndClockTimesWithZeroFpGuards() {
        assertEquals("তাপমাত্রা 3.5 ডিগ্রি", GboardRamblerBanglaITN.normalize("তাপমাত্রা তিন দশমিক পাঁচ ডিগ্রি", false));
        for (String[] p : new String[][]{
                {"তাপমাত্রা তিন দশমিক পাঁচ ডিগ্রি", "তাপমাত্রা ৩.৫ ডিগ্রি"}, {"মান শূন্য দশমিক দুই পাঁচ হবে", "মান ০.২৫ হবে"},
                {"ছাড় পঞ্চাশ পার্সেন্ট চলছে", "ছাড় ৫০% চলছে"}, {"ব্যাটারি একশো শতাংশ ফুল", "ব্যাটারি ১০০% ফুল"}, {"সুদ তিন দশমিক পাঁচ শতাংশ হবে", "সুদ ৩.৫% হবে"},
                {"আমার ফোনের চার্জ এখন আশি শতাংশ।", "আমার ফোনের চার্জ এখন আশি শতাংশ।"},
                {"একুশে ফেব্রুয়ারি আন্তর্জাতিক মাতৃভাষা দিবস", "২১শে ফেব্রুয়ারি আন্তর্জাতিক মাতৃভাষা দিবস"}, {"পনেরোই আগস্ট শোক দিবস", "১৫ই আগস্ট শোক দিবস"},
                {"ষোলই ডিসেম্বর বিজয় দিবস", "১৬ই ডিসেম্বর বিজয় দিবস"}, {"ছাব্বিশে মার্চ স্বাধীনতা দিবস", "২৬শে মার্চ স্বাধীনতা দিবস"},
                {"‘একুশে ফেব্রুয়ারি’ আমাদের গর্ব", "‘একুশে ফেব্রুয়ারি’ আমাদের গর্ব"}, {"পহেলা বৈশাখে রমনার বটমূলে গান শুনতে যাই।", "পহেলা বৈশাখে রমনার বটমূলে গান শুনতে যাই।"},
                {"সকাল নয়টা পনেরো মিটিং", "সকাল ৯:১৫ মিটিং"}, {"রাত দশটা পঁয়তাল্লিশ মিনিট বাস ছাড়বে", "রাত ১০:৪৫ বাস ছাড়বে"},
                {"এখন নয়টা বাজে", "এখন ৯টা বাজে"}, {"এটা একটা বাজে কাজ", "এটা একটা বাজে কাজ"}, {"সকাল সাতটায় ঘুম থেকে উঠি", "সকাল সাতটায় ঘুম থেকে উঠি"}
        }) assertEquals(p[1], GboardRamblerBanglaITN.normalize(p[0], true));

        for (String s : new String[]{"তাপমাত্রা তিন দশমিক পাঁচ ডিগ্রি", "ছাড় পঞ্চাশ পার্সেন্ট চলছে", "একুশে ফেব্রুয়ারি আমাদের গর্ব", "সকাল নয়টা পনেরো মিটিং", "এখন নয়টা বাজে"}) {
            String first = GboardRamblerBanglaITN.normalize(s, true);
            assertEquals(first, GboardRamblerBanglaITN.normalize(first, true));
        }
    }

    @Test
    public void normalizerPreservesStandaloneCorpseAndUnifiesBanglaAcademySpellings() {
        GboardRamblerBanglaNormalizer.setUserDictionaryWords(Collections.<String>emptySet());
        assertTrue(GboardRamblerBanglaNormalizer.normalize("নদীর তীরে একটি শব ভেসে এলো।", false).contains("শব"));
        assertTrue(GboardRamblerBanglaNormalizer.normalize("শবকিছু ঠিক আছে", false).contains("সবকিছু"));
        String acad = GboardRamblerBanglaNormalizer.normalize("ব্যাক্তি জানুয়ারী মাসে নতুন স্ক্রীন ও ডেক্সটপ সনাক্ত করেছে", false);
        for (String w : new String[]{"ব্যক্তি", "জানুয়ারি", "স্ক্রিন", "ডেস্কটপ", "শনাক্ত"}) assertTrue(acad.contains(w));
    }

    @Test
    public void punctuationHandlesInlineDecimalsVersionsAbbrevsLongLinesAndIsIdempotent() {
        GboardRamblerPunctuation.preload(); assertTrue(GboardRamblerPunctuation.isLoaded());
        String dec = GboardRamblerPunctuation.punctuate("দাম ৩.৫ লাখ টাকা হবে", GboardRamblerPunctuation.MODE_SMART);
        assertTrue(dec.endsWith("।")); assertEquals(dec, GboardRamblerPunctuation.punctuate(dec, GboardRamblerPunctuation.MODE_SMART));
        assertTrue(GboardRamblerPunctuation.punctuate("ভার্সন v39.0 খুব দ্রুত কাজ করে", GboardRamblerPunctuation.MODE_SMART).endsWith("।"));
        assertTrue(GboardRamblerPunctuation.punctuate("ডা. করিম আজ অফিসে এসেছেন", GboardRamblerPunctuation.MODE_SMART).endsWith("।"));
        assertTrue(GboardRamblerPunctuation.punctuate("আজকের স্কোর হলো ৫০০", GboardRamblerPunctuation.MODE_SMART).endsWith("।"));

        StringBuilder ll = new StringBuilder();
        for (int i = 0; i < 16; i++) { if (i > 0) ll.append(' '); ll.append("আমি আজকে অফিসে গিয়ে নতুন প্রজেক্টের কাজ শেষ করেছি"); }
        String rawL = ll.toString(); assertTrue(rawL.length() > 512 && rawL.length() <= 2048);
        String p1 = GboardRamblerPunctuation.punctuate(rawL, GboardRamblerPunctuation.MODE_SMART);
        assertFalse(p1.equals(rawL)); assertEquals(p1, GboardRamblerPunctuation.punctuate(p1, GboardRamblerPunctuation.MODE_SMART));

        StringBuilder cont = new StringBuilder();
        for (int i = 0; i < 16; i++) { if (i > 0) cont.append(' '); cont.append("আজকের বড় মিটিংয়ের নতুন রিপোর্টের বিস্তারিত তথ্য"); }
        cont.append(" ভালোভাবে আলোচনা করা হয়েছে");
        String rawC = cont.toString(); assertTrue(rawC.length() > 512 && rawC.length() <= 2048);
        String pCont = GboardRamblerPunctuation.punctuate(rawC, GboardRamblerPunctuation.MODE_SMART);
        assertTrue(pCont.endsWith("।"));
        String mid = pCont.substring(0, pCont.length() - 1);
        assertFalse(mid.contains("?") || mid.contains("।"));
        assertEquals(pCont, GboardRamblerPunctuation.punctuate(pCont, GboardRamblerPunctuation.MODE_SMART));
    }

    @Test
    public void binaryCacheAtomicRoundTripAndCorruptFallback() throws Exception {
        File tmpDir = Files.createTempDirectory("rambler_codec_test").toFile();
        try {
            File stale = new File(new File(tmpDir, "rambler_ml_cache"), "old_v0");
            assertTrue(stale.mkdirs()); assertTrue(new File(stale, "stale.bin").createNewFile());
            GboardRamblerPayloadCodec.testCacheDirOverride = tmpDir;
            File cacheDir = GboardRamblerPayloadCodec.resolveUnlockedCacheDir();
            assertNotNull(cacheDir); assertTrue(cacheDir.isDirectory());
            assertEquals("test", cacheDir.getName()); assertEquals("rambler_ml_cache", cacheDir.getParentFile().getName());
            assertFalse(stale.exists());

            int magic = 0x52425431, ver = 1, schema = 42;
            byte[] eb = {1, 2, 3, -4, 5, 127}; int[] ei = {10, -20, 300000, Integer.MAX_VALUE};
            char[] ec = {'ক', 'ল', 'ম', 'Z'}; long[] el = {0L, 1234567890123L, -9876543210L};
            assertTrue(GboardRamblerPayloadCodec.writeBinaryCacheAtomic(cacheDir, "test_idx.bin", magic, ver, schema, (ch, buf) -> {
                GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, eb); GboardRamblerPayloadCodec.writeAlignedIntArray(ch, buf, ei);
                GboardRamblerPayloadCodec.writeAlignedCharArray(ch, buf, ec); GboardRamblerPayloadCodec.writeAlignedLongArray(ch, buf, el);
            }));
            File cf = new File(cacheDir, "test_idx.bin");
            MappedByteBuffer mbb = GboardRamblerPayloadCodec.mapCacheFileReadOnly(cf, magic, ver, schema);
            assertNotNull(mbb);
            assertArrayEquals(eb, GboardRamblerPayloadCodec.readAlignedByteArray(mbb, 64));
            assertArrayEquals(ei, GboardRamblerPayloadCodec.readAlignedIntArray(mbb, 64));
            assertArrayEquals(ec, GboardRamblerPayloadCodec.readAlignedCharArray(mbb, 64));
            assertArrayEquals(el, GboardRamblerPayloadCodec.readAlignedLongArray(mbb, 64));

            for (int[] bad : new int[][]{{magic ^ 1, ver, schema}, {magic, ver, schema + 1}})
                try { GboardRamblerPayloadCodec.mapCacheFileReadOnly(cf, bad[0], bad[1], bad[2]); fail(); } catch (IOException expected) {}

            File flipped = new File(cacheDir, "bad_footer.bin"); Files.copy(cf.toPath(), flipped.toPath());
            try (RandomAccessFile raf = new RandomAccessFile(flipped, "rw")) { long pos = raf.length() - 1; raf.seek(pos); int b = raf.read(); raf.seek(pos); raf.write(b ^ 1); }
            try { GboardRamblerPayloadCodec.mapCacheFileReadOnly(flipped, magic, ver, schema); fail(); } catch (IOException expected) {}

            File trunc = new File(cacheDir, "truncated.bin"); Files.write(trunc.toPath(), Arrays.copyOf(Files.readAllBytes(cf.toPath()), 16));
            try { GboardRamblerPayloadCodec.mapCacheFileReadOnly(trunc, magic, ver, schema); fail(); } catch (IOException expected) {}

            for (String bad : new String[]{"../escape.bin", "sub/file.bin"}) {
                assertFalse(GboardRamblerPayloadCodec.writeBinaryCacheAtomic(cacheDir, bad, magic, ver, schema, (ch, buf) -> {}));
                try { GboardRamblerPayloadCodec.openAssetStream(bad).close(); fail(); } catch (IOException expected) {}
            }
        } finally { GboardRamblerPayloadCodec.testCacheDirOverride = null; deleteTree(tmpDir); }
    }

    private static void deleteTree(File t) {
        if (t == null || !t.exists()) return;
        File[] ch = t.listFiles(); if (ch != null) for (File c : ch) deleteTree(c);
        t.delete();
    }
}
