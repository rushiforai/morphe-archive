package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {30, 35}, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerVoiceTranslateRuntimeTest {
    @Test public void undoMatchesDecomposedTailWithoutReplacingPrefixOrFollowingText() {
        EditText editor = new EditText(RuntimeEnvironment.getApplication());
        String raw = "cafe\u0301";
        for (String tail : new String[]{"Cafe\u0301 ক\u09c7\u09be", "Café ক\u09c7\u09be"}) {
            for (String space : new String[]{"", " "}) {
                String before = "Prefix: " + tail + space;
                editor.setText(before + "Next");
                editor.setSelection(before.length());
                var ic = editor.onCreateInputConnection(new EditorInfo());
                assertFalse(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "Café গো", raw));
                assertEquals(before + "Next", editor.getText().toString());
                assertTrue(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "Café কো", raw));
                assertEquals("Prefix: " + raw + space + "Next", editor.getText().toString());
            }
        }
    }

    @Test public void undoReplacesSelectionNotAnUnrelatedComposingSpan() {
        EditText editor = new EditText(RuntimeEnvironment.getApplication());
        editor.setText("Keep Cafe\u0301 Next");
        var ic = editor.onCreateInputConnection(new EditorInfo());
        assertTrue(ic.setComposingRegion(0, 4));
        editor.setSelection(5, 10);
        assertTrue(RamblerVoiceTranslateRuntime.replaceTranslatedTail(ic, "Café", "কফি"));
        assertEquals("Keep কফি Next", editor.getText().toString());
    }
}
