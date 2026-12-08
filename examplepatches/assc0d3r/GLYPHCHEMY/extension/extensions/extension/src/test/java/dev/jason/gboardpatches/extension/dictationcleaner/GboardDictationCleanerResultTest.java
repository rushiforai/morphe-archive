package dev.jason.gboardpatches.extension.dictationcleaner;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

import dev.jason.gboardpatches.extension.ime.ImeService;

/**
 * Covers the runtime paths around the text rules with a fake recogniser result and editor. The
 * remaining on-device check is Gboard 18.8.1 itself: its real final-result shape and the rendered
 * Undo chip still need to be verified on a device, because neither is exercised by these JVM tests.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public class GboardDictationCleanerResultTest {
    private Context context;
    private ProbeIme ime;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        assertTrue(GboardDictationCleanerSettings.writeEnabled(context, true));
        ime = new ProbeIme();
        ime.info = new EditorInfo();
        ime.info.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL;
        ime.info.packageName = "com.example.editor";
        ImeService.setService(ime);
    }

    @After
    public void tearDown() {
        ImeService.clearService();
        GboardDictationCleanerSettings.writeEnabled(context, false);
    }

    @Test
    public void cleansFinalResultObjectAndLeavesPartialHypothesesAlone() {
        FakeHypothesis partial = new FakeHypothesis(false, "Uh, still talking");
        FakeHypothesis finalHypothesis = new FakeHypothesis(true, "Um, hello there.");

        GboardDictationCleanerRuntime.cleanResult(new FakeResult(partial, finalHypothesis));

        assertEquals("Uh, still talking", partial.text);
        assertEquals("Hello there.", finalHypothesis.text);
    }

    @Test
    public void leavesPasswordPrivateAndUnknownEditorFieldsAlone() {
        int[] guardedTypes = {
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS,
                InputType.TYPE_NULL,
        };

        for (int guardedType : guardedTypes) {
            ime.info.inputType = guardedType;
            ime.info.imeOptions = 0;
            FakeHypothesis guarded = new FakeHypothesis(true, "Um, private note");

            GboardDictationCleanerRuntime.cleanResult(new FakeResult(guarded));

            assertEquals("Um, private note", guarded.text);
        }

        ime.info.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_NORMAL;
        ime.info.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        FakeHypothesis privateLearning = new FakeHypothesis(true, "Um, do not learn this");

        GboardDictationCleanerRuntime.cleanResult(new FakeResult(privateLearning));

        assertEquals("Um, do not learn this", privateLearning.text);
    }

    @Test
    public void undoMatchRequiresTheExactCleanedCommittedText() {
        assertArrayEquals(new String[]{"Hello there.", "Um, hello there."},
                GboardDictationCleanerRuntime.matchUndo(
                        "Hello there.", null, "Hello there.", "Um, hello there."));
        assertNull(GboardDictationCleanerRuntime.matchUndo(
                "Hello there. More", null, "Hello there.", "Um, hello there."));
        assertNull(GboardDictationCleanerRuntime.matchUndo(
                "", null, "Hello there.", "Um, hello there."));
    }

    @Test
    public void undoMatchIncludesAndRestoresTheSeparatorSpace() {
        assertArrayEquals(new String[]{" Hello there.", " Um, hello there."},
                GboardDictationCleanerRuntime.matchUndo(
                        null, " Hello there.", "Hello there.", "Um, hello there."));
        assertArrayEquals(new String[]{" Hello there.", " um, hello there."},
                GboardDictationCleanerRuntime.matchUndo(
                        null, " Hello there.", "Hello there.", " um, hello there."));
        assertNull(GboardDictationCleanerRuntime.matchUndo(
                null, "  Hello there.", "Hello there.", "Um, hello there."));
        assertNull(GboardDictationCleanerRuntime.matchUndo(
                null, " Hello there.", " Hello there.", "Um, hello there."));
    }

    private static final class FakeResult {
        private final List<FakeHypothesis> hypotheses;

        FakeResult(FakeHypothesis... hypotheses) {
            this.hypotheses = Arrays.asList(hypotheses);
        }
    }

    private static final class FakeHypothesis {
        private String text;
        private boolean d;

        FakeHypothesis(boolean isFinal, String text) {
            this.d = isFinal;
            this.text = text;
        }
    }

    private static final class ProbeIme extends InputMethodService {
        private EditorInfo info;

        ProbeIme() {
            attachBaseContext(RuntimeEnvironment.getApplication());
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return info;
        }
    }
}
