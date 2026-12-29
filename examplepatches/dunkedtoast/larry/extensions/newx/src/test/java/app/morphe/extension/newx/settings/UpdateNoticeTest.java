package app.morphe.extension.newx.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class UpdateNoticeTest {
    @Test
    public void comparesVersionsByNumber() {
        assertTrue(UpdateNotice.isNewer("1.3.0", "1.2.0"));
        assertTrue(UpdateNotice.isNewer("1.10.0", "1.9.2"));
        assertTrue(UpdateNotice.isNewer("v2.0.0", "1.99.99"));
        assertFalse(UpdateNotice.isNewer("1.2.0", "1.2.0"));
        assertFalse(UpdateNotice.isNewer("1.1.9", "1.2.0"));
    }

    @Test
    public void ignoresUnreadableVersions() {
        assertFalse(UpdateNotice.isNewer(null, "1.2.0"));
        assertFalse(UpdateNotice.isNewer("<html>", "1.2.0"));
        assertFalse(UpdateNotice.isNewer("1.3.0", null));
        assertFalse(UpdateNotice.isNewer("1.3", "1.2.0"));
    }
}
