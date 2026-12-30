package app.morphe.extension.newx.translation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class TranslationCacheTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    @Before
    public void resetCache() {
        TranslationCache.clear();
        TranslationCache.resetDiskCacheForTest();
    }

    @After
    public void cleanupDiskState() {
        TranslationCache.resetDiskCacheForTest();
        TranslationCache.clear();
    }

    @Test
    public void cachesTextAndPostTranslationsAndClearsCleanly() throws Exception {
        AtomicInteger textCalls = new AtomicInteger();
        AtomicInteger postCalls = new AtomicInteger();
        TranslationProvider provider = new TranslationProvider() {
            @Override
            public String id() {
                return "stub";
            }

            @Override
            public String displayName() {
                return "Stub";
            }

            @Override
            public boolean supportsText() {
                return true;
            }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                textCalls.incrementAndGet();
                return new TranslationResult(text + "->" + targetLanguage, sourceHint);
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                postCalls.incrementAndGet();
                return new TranslationResult("post:" + postId + "->" + targetLanguage, "ja");
            }
        };

        TranslationResult first = TranslationCache.getOrLoadText(provider, "ja", "en", "こんにちは");
        TranslationResult second = TranslationCache.getOrLoadText(provider, "ja", "en", "こんにちは");
        assertEquals("こんにちは->en", first.text);
        assertEquals(first.text, second.text);
        assertEquals(1, textCalls.get());

        TranslationResult post1 = TranslationCache.getOrLoadPost(provider, "12345", "raw", "en");
        TranslationResult post2 = TranslationCache.getOrLoadPost(provider, "12345", "raw", "en");
        assertEquals("post:12345->en", post1.text);
        assertEquals(post1.text, post2.text);
        assertEquals(1, postCalls.get());

        AtomicInteger clearEvents = new AtomicInteger();
        TranslationCache.addClearListener(clearEvents::incrementAndGet);
        TranslationCache.clear();
        assertNull(TranslationCache.get(provider, "ja", "en", "こんにちは"));
        assertEquals(1, clearEvents.get());
    }

    @Test
    public void deduplicatesConcurrentInFlightRequestsForSameKey() throws Exception {
        AtomicInteger invocations = new AtomicInteger();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            TranslationCache.Loader loader = () -> {
                invocations.incrementAndGet();
                entered.countDown();
                try {
                    release.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException(interrupted);
                }
                return new TranslationResult("translated", "es");
            };

            Future<TranslationResult> first = pool.submit(() -> TranslationCache.getOrLoad("k1", loader));
            entered.await(5, TimeUnit.SECONDS);
            Future<TranslationResult> second = pool.submit(() -> TranslationCache.getOrLoad("k1", loader));
            Thread.sleep(50);
            release.countDown();

            assertEquals("translated", first.get(5, TimeUnit.SECONDS).text);
            assertEquals("translated", second.get(5, TimeUnit.SECONDS).text);
            assertEquals(1, invocations.get());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    public void clearDuringInFlightLoadPreventsStaleResultFromPopulatingCache() throws Exception {
        AtomicInteger invocations = new AtomicInteger();
        CountDownLatch entered = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);

        ExecutorService pool = Executors.newSingleThreadExecutor();
        try {
            Future<TranslationResult> inFlight = pool.submit(() -> TranslationCache.getOrLoad("race-key", () -> {
                invocations.incrementAndGet();
                entered.countDown();
                try {
                    release.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException(interrupted);
                }
                return new TranslationResult("stale", "ja");
            }));

            assertTrue(entered.await(5, TimeUnit.SECONDS));
            TranslationCache.clear();
            release.countDown();

            assertEquals("stale", inFlight.get(5, TimeUnit.SECONDS).text);

            // Because clear() bumped the cache epoch while inFlight was running, the stale value
            // must not be retained and a subsequent getOrLoad must execute the fresh loader.
            TranslationResult fresh = TranslationCache.getOrLoad(
                    "race-key",
                    () -> {
                        invocations.incrementAndGet();
                        return new TranslationResult("fresh", "ja");
                    }
            );
            assertEquals("fresh", fresh.text);
            assertEquals(2, invocations.get());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    public void putIfEpochIgnoresStaleEpochAndAcceptsCurrentEpoch() {
        TranslationProvider stub = new TranslationProvider() {
            @Override
            public String id() {
                return "stub";
            }

            @Override
            public String displayName() {
                return "Stub";
            }

            @Override
            public boolean supportsText() {
                return true;
            }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                return new TranslationResult(text, sourceHint);
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return new TranslationResult(postText, null);
            }
        };

        long staleEpoch = TranslationCache.currentEpoch();
        TranslationCache.clear();
        TranslationCache.putIfEpoch(staleEpoch, stub, "ja", "en", "こんにちは", new TranslationResult("Stale", "ja"));
        assertNull(TranslationCache.get(stub, "ja", "en", "こんにちは"));

        long currentEpoch = TranslationCache.currentEpoch();
        TranslationCache.putIfEpoch(currentEpoch, stub, "ja", "en", "こんにちは", new TranslationResult("Hello", "ja"));
        TranslationResult stored = TranslationCache.get(stub, "ja", "en", "こんにちは");
        assertNotNull(stored);
        assertEquals("Hello", stored.text);
    }

    @Test
    public void getWithFallbacksChecksPrimaryAutoSourceAndFallbackChain() {
        TranslationProvider primary = stubProvider("primary", "Primary");
        TranslationProvider fb1 = stubProvider("fb1", "Fallback1");
        TranslationProvider fb2 = stubProvider("fb2", "Fallback2");

        assertNull(TranslationCache.getWithFallbacks(primary, Arrays.asList(fb1, fb2), "ja", "en", ""));
        assertNull(TranslationCache.getWithFallbacks(primary, Arrays.asList(fb1, fb2), "ja", "en", "テスト"));

        // Hits fb2 auto-source when primary and fb1 miss.
        TranslationCache.put(fb2, null, "en", "テスト", new TranslationResult("FB2-auto", "ja"));
        TranslationCache.CachedHit hitFb2 = TranslationCache.getWithFallbacks(
                primary, Arrays.asList(fb1, fb2), "ja", "en", "テスト"
        );
        assertNotNull(hitFb2);
        assertSame(fb2, hitFb2.provider);
        assertEquals("FB2-auto", hitFb2.result.text);

        // Hits fb1 exact-source over fb2 when present.
        TranslationCache.put(fb1, "ja", "en", "テスト", new TranslationResult("FB1-exact", "ja"));
        TranslationCache.CachedHit hitFb1 = TranslationCache.getWithFallbacks(
                primary, Arrays.asList(fb1, fb2), "ja", "en", "テスト"
        );
        assertNotNull(hitFb1);
        assertSame(fb1, hitFb1.provider);
        assertEquals("FB1-exact", hitFb1.result.text);

        // Hits primary auto-source before fallbacks.
        TranslationCache.put(primary, null, "en", "テスト", new TranslationResult("Primary-auto", "ja"));
        TranslationCache.CachedHit hitPrimaryAuto = TranslationCache.getWithFallbacks(
                primary, Arrays.asList(fb1, fb2), "ja", "en", "テスト"
        );
        assertNotNull(hitPrimaryAuto);
        assertSame(primary, hitPrimaryAuto.provider);
        assertEquals("Primary-auto", hitPrimaryAuto.result.text);

        // Hits primary exact-source first.
        TranslationCache.put(primary, "ja", "en", "テスト", new TranslationResult("Primary-exact", "ja"));
        TranslationCache.CachedHit hitPrimaryExact = TranslationCache.getWithFallbacks(
                primary, Arrays.asList(fb1, fb2), "ja", "en", "テスト"
        );
        assertNotNull(hitPrimaryExact);
        assertSame(primary, hitPrimaryExact.provider);
        assertEquals("Primary-exact", hitPrimaryExact.result.text);

        // Null-source fallback lookups match hinted cache entries while get(..., null) stays exact.
        TranslationCache.put(fb2, "fr", "en", "Bonjour", new TranslationResult("Hello", "fr"));
        assertNull(TranslationCache.get(fb2, null, "en", "Bonjour"));
        TranslationCache.CachedHit hitViaNullLookup = TranslationCache.getWithFallbacks(
                primary, Arrays.asList(fb1, fb2), null, "en", "Bonjour"
        );
        assertNotNull(hitViaNullLookup);
        assertSame(fb2, hitViaNullLookup.provider);
        assertEquals("Hello", hitViaNullLookup.result.text);
    }

    @Test
    public void inMemoryCacheRetainsUpTo4096Entries() {
        TranslationProvider stub = stubProvider("cap", "Cap");
        for (int i = 0; i < 4098; i++) {
            TranslationCache.put(stub, "ja", "en", "text-" + i, new TranslationResult("tr-" + i, "ja"));
        }
        assertNull(TranslationCache.get(stub, "ja", "en", "text-0"));
        assertNull(TranslationCache.get(stub, "ja", "en", "text-1"));
        assertNotNull(TranslationCache.get(stub, "ja", "en", "text-2"));
        assertNotNull(TranslationCache.get(stub, "ja", "en", "text-2048"));
        assertNotNull(TranslationCache.get(stub, "ja", "en", "text-4097"));
    }

    @Test
    public void diskCacheBinaryRoundTripHandlesNullableSourceAndPreservesExistingEntries() throws Exception {
        TranslationProvider stub = stubProvider("disk", "Disk");
        TranslationCache.put(stub, "ja", "en", "おはよう", new TranslationResult("Good morning", "ja"));
        TranslationCache.put(stub, null, "en", "謎", new TranslationResult("Mystery", null));

        File cacheFile = new File(temp.getRoot(), "piko_translation_cache_v1.bin");
        TranslationCache.saveDiskCacheToFileForTest(cacheFile);
        assertTrue(cacheFile.isFile());

        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(cacheFile)))) {
            assertEquals(0x50494B4F, in.readInt());
            assertEquals(1, in.readInt());
            assertEquals(2, in.readInt());
        }

        TranslationCache.clear();
        assertNull(TranslationCache.get(stub, "ja", "en", "おはよう"));

        // Pre-populate one key with a fresh RAM value; disk load must not overwrite it.
        TranslationCache.put(stub, "ja", "en", "おはよう", new TranslationResult("Fresh RAM", "ja"));
        int merged = TranslationCache.loadDiskCacheFromFileForTest(cacheFile, TranslationCache.currentEpoch());
        assertEquals(1, merged);
        assertEquals("Fresh RAM", TranslationCache.get(stub, "ja", "en", "おはよう").text);

        TranslationResult restoredNullSource = TranslationCache.get(stub, null, "en", "謎");
        assertNotNull(restoredNullSource);
        assertEquals("Mystery", restoredNullSource.text);
        assertNull(restoredNullSource.sourceLanguage);
    }

    @Test
    public void diskCacheCapsSnapshotAt2048EntriesAndTwoMibPayload() throws Exception {
        TranslationProvider stub = stubProvider("limit", "Limit");
        for (int i = 0; i < 2200; i++) {
            TranslationCache.put(stub, "ja", "en", "k-" + i, new TranslationResult("v-" + i, "ja"));
        }

        File countCappedFile = new File(temp.getRoot(), "count_cap.bin");
        TranslationCache.saveDiskCacheToFileForTest(countCappedFile);

        TranslationCache.clear();
        int loadedCount = TranslationCache.loadDiskCacheFromFileForTest(
                countCappedFile, TranslationCache.currentEpoch()
        );
        assertEquals(2048, loadedCount);
        assertNull(TranslationCache.get(stub, "ja", "en", "k-0"));
        assertNull(TranslationCache.get(stub, "ja", "en", "k-151"));
        assertNotNull(TranslationCache.get(stub, "ja", "en", "k-152"));
        assertNotNull(TranslationCache.get(stub, "ja", "en", "k-2199"));

        // Verify 2 MiB UTF-8 payload byte cap retains newest entries and drops oldest.
        TranslationCache.clear();
        String bigValue = repeatChar('x', 220_000);
        for (int i = 0; i < 11; i++) {
            TranslationCache.put(stub, "ja", "en", "big-" + i, new TranslationResult(bigValue + i, "ja"));
        }
        File byteCappedFile = new File(temp.getRoot(), "byte_cap.bin");
        TranslationCache.saveDiskCacheToFileForTest(byteCappedFile);

        TranslationCache.clear();
        int loadedBig = TranslationCache.loadDiskCacheFromFileForTest(
                byteCappedFile, TranslationCache.currentEpoch()
        );
        assertEquals(9, loadedBig);
        assertNull(TranslationCache.get(stub, "ja", "en", "big-0"));
        assertNull(TranslationCache.get(stub, "ja", "en", "big-1"));
        assertNotNull(TranslationCache.get(stub, "ja", "en", "big-2"));
        assertNotNull(TranslationCache.get(stub, "ja", "en", "big-10"));
    }

    @Test
    public void diskCacheRejectsCorruptTruncatedAndOversizedLengthFilesSafely() throws Exception {
        long epoch = TranslationCache.currentEpoch();

        File missing = new File(temp.getRoot(), "does_not_exist.bin");
        assertEquals(0, TranslationCache.loadDiskCacheFromFileForTest(missing, epoch));

        File badMagic = new File(temp.getRoot(), "bad_magic.bin");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(badMagic))) {
            out.writeInt(0x12345678);
            out.writeInt(1);
            out.writeInt(0);
        }
        assertEquals(0, TranslationCache.loadDiskCacheFromFileForTest(badMagic, epoch));

        File badVersion = new File(temp.getRoot(), "bad_version.bin");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(badVersion))) {
            out.writeInt(0x50494B4F);
            out.writeInt(99);
            out.writeInt(0);
        }
        assertEquals(0, TranslationCache.loadDiskCacheFromFileForTest(badVersion, epoch));

        File hugeLength = new File(temp.getRoot(), "huge_len.bin");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(hugeLength))) {
            out.writeInt(0x50494B4F);
            out.writeInt(1);
            out.writeInt(1);
            out.writeInt(300_000); // > 262_144 max string bytes
        }
        assertEquals(0, TranslationCache.loadDiskCacheFromFileForTest(hugeLength, epoch));

        // Truncated file with valid header claiming 1 entry but missing payload bytes.
        File truncated = new File(temp.getRoot(), "truncated.bin");
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(truncated))) {
            out.writeInt(0x50494B4F);
            out.writeInt(1);
            out.writeInt(1);
            byte[] keyBytes = "k".getBytes(StandardCharsets.UTF_8);
            out.writeInt(keyBytes.length);
            out.write(keyBytes);
            out.writeInt(10); // claims 10 bytes, EOF follows
        }
        assertEquals(0, TranslationCache.loadDiskCacheFromFileForTest(truncated, epoch));
    }

    @Test
    public void diskCacheEnforcesEpochSafetyAndAllowsNullContextInit() throws Exception {
        TranslationCache.initDiskCache(null);

        TranslationProvider stub = stubProvider("epoch", "Epoch");
        TranslationCache.put(stub, "ja", "en", "桜", new TranslationResult("Cherry blossom", "ja"));
        File file = new File(temp.getRoot(), "epoch.bin");
        TranslationCache.saveDiskCacheToFileForTest(file);

        long staleEpoch = TranslationCache.currentEpoch();
        TranslationCache.clear();

        // Loading with stale epoch must merge 0 entries.
        assertEquals(0, TranslationCache.loadDiskCacheFromFileForTest(file, staleEpoch));
        assertNull(TranslationCache.get(stub, "ja", "en", "桜"));

        // Loading with current epoch succeeds.
        assertEquals(1, TranslationCache.loadDiskCacheFromFileForTest(file, TranslationCache.currentEpoch()));
        assertEquals("Cherry blossom", TranslationCache.get(stub, "ja", "en", "桜").text);
    }

    private static TranslationProvider stubProvider(String id, String displayName) {
        return new TranslationProvider() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public String displayName() {
                return displayName;
            }

            @Override
            public boolean supportsText() {
                return true;
            }

            @Override
            public TranslationResult translateText(String text, String sourceHint, String targetLanguage) {
                return new TranslationResult(text, sourceHint);
            }

            @Override
            public TranslationResult translatePost(String postId, String postText, String targetLanguage) {
                return new TranslationResult(postText, null);
            }
        };
    }

    private static String repeatChar(char c, int count) {
        char[] chars = new char[count];
        Arrays.fill(chars, c);
        return new String(chars);
    }
}
