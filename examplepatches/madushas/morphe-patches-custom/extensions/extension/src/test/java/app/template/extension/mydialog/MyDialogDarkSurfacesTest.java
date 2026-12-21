package app.template.extension.mydialog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MyDialogDarkSurfacesTest {
    @Test
    public void opaqueWhiteBecomesDarkSurfaceWhileKeepingAlpha() {
        Integer dark = MyDialogDarkSurfaces.darkSurfaceColor(0xFFFFFFFF, false);
        assertNotNull(dark);
        assertEquals(0xFF, (int) (dark >>> 24) & 0xFF);
        assertTrue("result is dark", ((dark & 0xFF) + ((dark >>> 8) & 0xFF) + ((dark >>> 16) & 0xFF)) < 180);
    }

    @Test
    public void translucentWhiteBecomesVisibleAshWithOriginalAlpha() {
        Integer dark = MyDialogDarkSurfaces.darkSurfaceColor(0x80FFFFFF, false);
        assertNotNull(dark);
        assertEquals(0x80, (int) (dark >>> 24) & 0xFF);
        int r = (dark >>> 16) & 0xFF;
        assertTrue("ash is lighter than page", r > 0x16);
    }

    @Test
    public void brandPurpleAndDarkColoursAreUntouched() {
        assertNull(MyDialogDarkSurfaces.darkSurfaceColor(0xFF880167, false));
        assertNull(MyDialogDarkSurfaces.darkSurfaceColor(0xFF16161A, true));
        assertNull(MyDialogDarkSurfaces.darkSurfaceColor(0x00FFFFFF, false));
    }

    @Test
    public void neutralDarkTextDetectedButPurpleAccentKept() {
        assertTrue(MyDialogDarkSurfaces.isNeutralDarkText(0xFF333333));
        assertTrue(MyDialogDarkSurfaces.isNeutralDarkText(0xFF000000));
        assertTrue("inactive grey tab labels lift too", MyDialogDarkSurfaces.isNeutralDarkText(0xFF757575));
        assertFalse("brand purple stays", MyDialogDarkSurfaces.isNeutralDarkText(0xFF880167));
        assertFalse("already light text stays", MyDialogDarkSurfaces.isNeutralDarkText(0xFFFFFFFF));
    }
}
