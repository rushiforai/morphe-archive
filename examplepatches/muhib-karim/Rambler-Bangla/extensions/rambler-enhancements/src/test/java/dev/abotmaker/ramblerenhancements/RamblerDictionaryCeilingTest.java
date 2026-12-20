package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.util.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerDictionaryCeilingTest {
    @Test
    public void ceilingsAreSaneAndContactSeedingCannotFloodTheDictionary() {
        assertEquals(500, RamblerMuseStatsBridge.MAX_WORDS);
        assertEquals(100, RamblerContactsRuntime.MAX_NAMES);
        assertTrue(RamblerContactsRuntime.MAX_NAMES < RamblerMuseStatsBridge.MAX_WORDS);
    }

    @Test
    public void addsAreRefusedOnceTheCeilingIsReached() {
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerTestFixtures.FakeMuseBackend backend = new RamblerTestFixtures.FakeMuseBackend();
        RamblerMuseStatsBridge.setBackendForTesting(backend);
        try {
            backend.words.addAll(manyWords(RamblerMuseStatsBridge.MAX_WORDS));
            assertTrue(RamblerMuseStatsBridge.isAtCeiling(ctx));
            assertFalse(RamblerMuseStatsBridge.addWords(ctx, manyWords(10)));
            assertEquals(RamblerMuseStatsBridge.MAX_WORDS, backend.words.size());
        } finally { RamblerMuseStatsBridge.setBackendForTesting(null); }
    }

    @Test
    public void aBulkAddIsTrimmedToTheRemainingRoom() {
        Context ctx = RuntimeEnvironment.getApplication();
        RamblerTestFixtures.FakeMuseBackend backend = new RamblerTestFixtures.FakeMuseBackend();
        RamblerMuseStatsBridge.setBackendForTesting(backend);
        try {
            backend.words.addAll(manyWords(RamblerMuseStatsBridge.MAX_WORDS - 3));
            List<String> bulk = new ArrayList<>(); for (int i = 0; i < 20; i++) bulk.add("bulkword" + i);
            assertTrue(RamblerMuseStatsBridge.addWords(ctx, bulk));
            assertEquals(RamblerMuseStatsBridge.MAX_WORDS, backend.words.size());
        } finally { RamblerMuseStatsBridge.setBackendForTesting(null); }
    }

    private static List<String> manyWords(int count) {
        List<String> w = new ArrayList<>(count); for (int i = 0; i < count; i++) w.add("word" + i); return w;
    }
}
