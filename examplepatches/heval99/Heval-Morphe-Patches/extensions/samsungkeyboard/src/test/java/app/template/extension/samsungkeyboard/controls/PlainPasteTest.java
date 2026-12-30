package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** When a clip with formatting is pasted as text only. */
public class PlainPasteTest {
    @Test
    public void onlyTextLosesItsFormattingAndOnlyWhenAsked() {
        assertEquals(0, PlainPaste.choose(1, "copied", true));
        assertEquals(1, PlainPaste.choose(1, "copied", false));
        assertEquals(7, PlainPaste.choose(7, "copied", false));
        // Already plain.
        assertEquals(0, PlainPaste.choose(0, "copied", false));
    }

    /** Plain text would paste nothing for a clip that is only a picture. */
    @Test
    public void aPictureStaysAPicture() {
        assertEquals(1, PlainPaste.choose(1, "", true));
        assertEquals(1, PlainPaste.choose(1, null, true));
    }

    /** The Paste button writes texts itself, and leaves a copy with anything else in it to the app. */
    @Test
    public void theButtonJoinsTextsButNothingElse() {
        assertEquals("copied", PlainPaste.join(new CharSequence[] {"copied"}));
        assertEquals("one\ntwo", PlainPaste.join(new CharSequence[] {"one", new StringBuilder("two")}));
        assertNull(PlainPaste.join(new CharSequence[] {"one", null}));
        assertNull(PlainPaste.join(new CharSequence[] {""}));
        assertNull(PlainPaste.join(new CharSequence[0]));
    }
}
