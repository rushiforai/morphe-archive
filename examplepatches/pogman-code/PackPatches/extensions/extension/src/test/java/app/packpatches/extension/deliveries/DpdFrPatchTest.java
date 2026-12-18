package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DpdFrPatchTest {
    @Test
    public void recognizesTheTrackingPage() {
        assertTrue(DpdFrPatch.isTrackingPage("<div id=\"trace\"><table><tr>"));
    }

    @Test
    public void rejectsTheCloudflareChallenge() {
        assertFalse(DpdFrPatch.isTrackingPage("<title>Just a moment...</title>"));
        assertFalse(DpdFrPatch.isTrackingPage(null));
    }

    @Test
    public void doesNotUpdateWithoutAnActivity() {
        // Automatic updates run without an activity: only a manual refresh opens the page.
        assertNull(DpdFrPatch.page(null, "https://trace.dpd.fr/trace/123"));
    }
}
