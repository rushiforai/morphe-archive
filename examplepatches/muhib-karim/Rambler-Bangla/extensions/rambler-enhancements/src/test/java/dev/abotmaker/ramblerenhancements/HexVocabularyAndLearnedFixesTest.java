package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.inputmethod.EditorInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.List;

/** Unit tests for {@link HexVocabularyStore} (.hexwords + undo) & {@link HexLearnedFixesStore} (2-strike & privacy). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class HexVocabularyAndLearnedFixesTest {
    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        HexOfflineSettings.preferencesOrNull(ctx).edit().clear().commit();
    }

    @Test
    public void hexWordsImportExportAndUndoRoundTripCleanly() {
        assertTrue(HexVocabularyStore.addWord(ctx, "InitialWord"));
        String importJson = """
                {
                  "version": 2,
                  "words": ["Shobdo", "Sylhet"],
                  "replacements": [{"from": "ai bar", "to": "AI Bar"}]
                }
                """;
        HexVocabularyStore.ImportSummary summary = HexVocabularyStore.importHexWordsJson(ctx, importJson);
        assertTrue(summary.ok);
        assertEquals(2, summary.wordsAdded);
        assertEquals(1, summary.replacementsAdded);
        assertTrue(HexVocabularyStore.canUndoLastImport(ctx));

        HexVocabularyStore.VocabSnapshot snap = HexVocabularyStore.snapshot(ctx);
        assertEquals(3, snap.words.size());
        assertEquals("AI Bar", snap.replacements.get(0).to);

        String exported = HexVocabularyStore.exportHexWordsJson(snap);
        assertTrue(exported.contains("\"Sylhet\""));
        assertTrue(exported.contains("\"ai bar\""));

        assertTrue(HexVocabularyStore.undoLastImport(ctx));
        assertFalse(HexVocabularyStore.canUndoLastImport(ctx));
        HexVocabularyStore.VocabSnapshot reverted = HexVocabularyStore.snapshot(ctx);
        assertEquals(List.of("InitialWord"), reverted.words);
        assertTrue(reverted.replacements.isEmpty());
    }

    @Test
    public void learnedFixesPromoteOnSecondStrikeAndBlockContradictionsAndPasswords() {
        EditorInfo normal = new EditorInfo();
        normal.inputType = EditorInfo.TYPE_CLASS_TEXT;

        HexLearnedFixesStore.FixRule strike1 = HexLearnedFixesStore.recordCorrection(
                ctx, normal, "muhib", "Muhib", 1000L);
        assertNotNull(strike1);
        assertFalse(strike1.promoted);

        HexLearnedFixesStore.FixRule strike2 = HexLearnedFixesStore.recordCorrection(
                ctx, normal, "muhib", "Muhib", 2000L);
        assertNotNull(strike2);
        assertTrue(strike2.promoted);
        assertEquals(1, HexLearnedFixesStore.readActivePromoted(ctx).size());

        // Contradiction demotes prior conflicting rule
        HexLearnedFixesStore.recordCorrection(ctx, normal, "muhib", "Mohib", 3000L);
        assertEquals(0, HexLearnedFixesStore.readActivePromoted(ctx).size());

        // Password field must fail closed
        EditorInfo pwd = new EditorInfo();
        pwd.inputType = EditorInfo.TYPE_CLASS_TEXT | EditorInfo.TYPE_TEXT_VARIATION_PASSWORD;
        assertNull(HexLearnedFixesStore.recordCorrection(ctx, pwd, "foo", "Bar", 4000L));
    }
}
