package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;
import android.view.inputmethod.EditorInfo;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.util.Collections;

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
        HexVocabularyStore.ImportSummary summary = HexVocabularyStore.importHexWordsJson(
                ctx, "{\"version\":2,\"words\":[\"Shobdo\",\"Sylhet\"],\"replacements\":[{\"from\":\"ai bar\",\"to\":\"AI Bar\"}]}");
        assertTrue(summary.ok); assertEquals(2, summary.wordsAdded); assertEquals(1, summary.replacementsAdded);
        assertTrue(HexVocabularyStore.canUndoLastImport(ctx));

        HexVocabularyStore.VocabSnapshot snap = HexVocabularyStore.snapshot(ctx);
        assertEquals(3, snap.words.size()); assertEquals("AI Bar", snap.replacements.get(0).to);
        String exported = HexVocabularyStore.exportHexWordsJson(snap);
        assertTrue(exported.contains("\"Sylhet\"") && exported.contains("\"ai bar\""));

        assertTrue(HexVocabularyStore.undoLastImport(ctx)); assertFalse(HexVocabularyStore.canUndoLastImport(ctx));
        HexVocabularyStore.VocabSnapshot reverted = HexVocabularyStore.snapshot(ctx);
        assertEquals(Collections.singletonList("InitialWord"), reverted.words);
        assertTrue(reverted.replacements.isEmpty());
    }

    @Test
    public void learnedFixesPromoteOnSecondStrikeAndBlockContradictionsAndPasswords() {
        EditorInfo normal = new EditorInfo(); normal.inputType = EditorInfo.TYPE_CLASS_TEXT;
        HexLearnedFixesStore.FixRule s1 = HexLearnedFixesStore.recordCorrection(ctx, normal, "muhib", "Muhib", 1000L);
        assertNotNull(s1); assertFalse(s1.promoted);
        HexLearnedFixesStore.FixRule s2 = HexLearnedFixesStore.recordCorrection(ctx, normal, "muhib", "Muhib", 2000L);
        assertNotNull(s2); assertTrue(s2.promoted); assertEquals(1, HexLearnedFixesStore.readActivePromoted(ctx).size());

        HexLearnedFixesStore.recordCorrection(ctx, normal, "muhib", "Mohib", 3000L);
        assertEquals(0, HexLearnedFixesStore.readActivePromoted(ctx).size());
        EditorInfo pwd = new EditorInfo(); pwd.inputType = EditorInfo.TYPE_CLASS_TEXT | EditorInfo.TYPE_TEXT_VARIATION_PASSWORD;
        assertNull(HexLearnedFixesStore.recordCorrection(ctx, pwd, "foo", "Bar", 4000L));
    }
}
