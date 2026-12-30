package app.template.extension.hevalcontrols.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class RowInfoTest {
    private static final String TEXT = "Hides the match chat tab and its live comment previews.";

    @Test
    public void noLayoutYetIsNeverCut() {
        assertFalse(RowInfo.isCut(TEXT, 0, 0, 0));
        assertFalse(RowInfo.isCut(null, 2, 0, 0));
    }

    @Test
    public void textThatFitsIsNotCut() {
        assertFalse(RowInfo.isCut(TEXT, 2, TEXT.length(), 0));
    }

    @Test
    public void ellipsisOnTheLastLineIsCut() {
        // With maxLines and an END ellipsis the last line can end at the text's end yet be cut.
        assertTrue(RowInfo.isCut(TEXT, 2, TEXT.length(), 12));
    }

    @Test
    public void linesBeyondTheLimitAreCut() {
        assertTrue(RowInfo.isCut(TEXT, 2, 30, 0));
    }

    @Test
    public void trailingWhiteSpaceAloneIsNotCut() {
        String padded = TEXT + "\n ";
        assertFalse(RowInfo.isCut(padded, 2, TEXT.length(), 0));
    }

    @Test
    public void aPlainSettingHasNoNotes() {
        assertEquals(Collections.emptyList(), RowInfo.notes("", false, false));
        assertEquals(Collections.emptyList(), RowInfo.notes(null, false, false));
    }

    @Test
    public void notesNameDependenciesThenRestart() {
        assertEquals(Arrays.asList("Needs Spoiler-free mode.", "Restart the app after changing it."),
                RowInfo.notes("Spoiler-free mode", true, false));
    }

    @Test
    public void buildTimeOnlyReplacesTheRestartNote() {
        assertEquals(Collections.singletonList("Applied at patch time; it cannot be changed here."),
                RowInfo.notes("", true, true));
    }

    @Test
    public void labelNamesTheFeature() {
        assertEquals("Full description of Hide match chat", RowInfo.label("Hide match chat"));
    }
}
