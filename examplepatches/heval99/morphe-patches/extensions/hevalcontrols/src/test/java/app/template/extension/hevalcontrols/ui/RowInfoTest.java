package app.template.extension.hevalcontrols.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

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
    public void dialogTextIsTheDescriptionAlone() {
        assertEquals(TEXT, RowInfo.text(TEXT, "", false, false));
        assertEquals(TEXT, RowInfo.text(" " + TEXT + " ", null, false, false));
    }

    @Test
    public void dialogTextAddsDependenciesAndRestart() {
        assertEquals(TEXT + "\n\nNeeds Spoiler-free mode.\n\nRestart the app after changing it.",
                RowInfo.text(TEXT, "Spoiler-free mode", true, false));
    }

    @Test
    public void buildTimeOnlyReplacesTheRestartNote() {
        assertEquals(TEXT + "\n\nApplied at patch time; it cannot be changed here.",
                RowInfo.text(TEXT, "", true, true));
    }

    @Test
    public void emptyDescriptionStartsWithTheNotes() {
        assertEquals("Restart the app after changing it.", RowInfo.text("", "", true, false));
    }

    @Test
    public void labelNamesTheFeature() {
        assertEquals("Full description of Hide match chat", RowInfo.label("Hide match chat"));
    }
}
