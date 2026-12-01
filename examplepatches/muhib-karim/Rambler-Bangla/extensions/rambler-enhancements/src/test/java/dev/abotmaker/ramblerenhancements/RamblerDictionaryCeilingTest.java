package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Guards the ceiling on Rambler's biasing dictionary.
 *
 * <p>Importing another keyboard's typing dictionary once pushed ~1000 contact names into
 * MUSE_STATS, and every one of them competed with the words actually being spoken, so dictation
 * returned names. Contact seeding is capped and the dictionary refuses to grow past its ceiling.</p>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerDictionaryCeilingTest {
    @Test
    public void ceilingsAreSaneAndContactSeedingCannotFloodTheDictionary() {
        assertEquals("biasing dictionary ceiling", 500, RamblerMuseStatsBridge.MAX_WORDS);
        assertEquals("contact names seeded at most", 100, RamblerContactsRuntime.MAX_NAMES);
        assertTrue("seeding must stay well under the dictionary ceiling",
                RamblerContactsRuntime.MAX_NAMES < RamblerMuseStatsBridge.MAX_WORDS);
    }

    @Test
    public void addsAreRefusedOnceTheCeilingIsReached() {
        Context context = RuntimeEnvironment.getApplication();
        FakeBackend backend = new FakeBackend();
        RamblerMuseStatsBridge.setBackendForTesting(backend);
        try {
            backend.words = manyWords(RamblerMuseStatsBridge.MAX_WORDS);
            assertTrue(RamblerMuseStatsBridge.isAtCeiling(context));
            assertFalse("no room left, so nothing is added",
                    RamblerMuseStatsBridge.addWords(context, manyWords(10)));
            assertEquals(RamblerMuseStatsBridge.MAX_WORDS, backend.words.size());
        } finally {
            RamblerMuseStatsBridge.setBackendForTesting(null);
        }
    }

    @Test
    public void aBulkAddIsTrimmedToTheRemainingRoom() {
        Context context = RuntimeEnvironment.getApplication();
        FakeBackend backend = new FakeBackend();
        RamblerMuseStatsBridge.setBackendForTesting(backend);
        try {
            backend.words = manyWords(RamblerMuseStatsBridge.MAX_WORDS - 3);
            List<String> bulk = new ArrayList<String>();
            for (int i = 0; i < 20; i++) {
                bulk.add("bulkword" + i);
            }
            assertTrue(RamblerMuseStatsBridge.addWords(context, bulk));
            assertEquals("must stop exactly at the ceiling",
                    RamblerMuseStatsBridge.MAX_WORDS, backend.words.size());
        } finally {
            RamblerMuseStatsBridge.setBackendForTesting(null);
        }
    }

    private static List<String> manyWords(int count) {
        List<String> words = new ArrayList<String>(count);
        for (int i = 0; i < count; i++) {
            words.add("word" + i);
        }
        return words;
    }

    /** Minimal in-memory stand-in for Gboard's MUSE_STATS store. */
    private static final class FakeBackend implements RamblerMuseStatsBridge.Backend {
        List<String> words = new ArrayList<String>();
        String instruction = "";

        @Override public List<String> readWords(Context context) {
            return new ArrayList<String>(words);
        }

        @Override public boolean addWords(Context context, Collection<String> additions) {
            words.addAll(additions);
            return true;
        }

        @Override public boolean removeWord(Context context, String word) {
            return words.remove(word);
        }

        @Override public boolean clearAllWords(Context context) {
            words.clear();
            return true;
        }

        @Override public String readCustomInstruction(Context context) {
            return instruction;
        }

        @Override public boolean writeCustomInstruction(Context context, String value) {
            instruction = value;
            return true;
        }
    }
}
