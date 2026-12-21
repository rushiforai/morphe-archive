package app.template.extension.pdb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Pins the "Show profile IDs on names" default and decoration contract.
 *
 * <p>The Extras switch, the floating power button, the bytecode patch and
 * {@link PdbSettings#defaultBool(String)} all default the feature to on. The
 * startup path must agree, otherwise a fresh install shows the switch as on
 * while the patched names are rendered undecorated.
 */
public class PdbProfileIdsTest {

    @Test
    public void showProfileIdsIsOnByDefault() {
        assertTrue(PdbSettings.defaultBool(PdbSettings.IDS_EVERYWHERE));
    }

    @Test
    public void decorateNameAppendsIdOnlyWhileEnabled() {
        boolean previous = PdbUi.IDS_EVERYWHERE;
        try {
            PdbUi.IDS_EVERYWHERE = false;
            assertEquals("Camette", PdbUi.decorateName("Camette", "1234567"));

            PdbUi.IDS_EVERYWHERE = true;
            assertEquals("Camette #1234567", PdbUi.decorateName("Camette", "1234567"));
            // Already-decorated names must not accumulate a second suffix.
            assertEquals("Camette #1234567",
                PdbUi.decorateName("Camette #1234567", "1234567"));
        } finally {
            PdbUi.IDS_EVERYWHERE = previous;
        }
    }

    @Test
    public void decorateNameFallsBackSafelyWithoutId() {
        boolean previous = PdbUi.IDS_EVERYWHERE;
        try {
            PdbUi.IDS_EVERYWHERE = true;
            assertEquals("Camette", PdbUi.decorateName("Camette", null));
            assertEquals("Camette", PdbUi.decorateName("Camette", ""));
            assertNull(PdbUi.decorateName(null, "1234567"));
            PdbUi.IDS_EVERYWHERE = false;
            assertFalse(PdbUi.decorateName("Camette", "1234567").contains("#"));
        } finally {
            PdbUi.IDS_EVERYWHERE = previous;
        }
    }
}
