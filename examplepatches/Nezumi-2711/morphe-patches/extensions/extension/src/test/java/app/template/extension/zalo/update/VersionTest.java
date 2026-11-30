package app.template.extension.zalo.update;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VersionTest {
    private static int compare(String left, String right) {
        return Version.parse(left).compareTo(Version.parse(right));
    }

    @Test
    public void prereleaseOrdering() {
        assertTrue(compare("1.9.0-dev.3", "1.9.0-dev.4") < 0);
        assertTrue(compare("1.9.0-dev.4", "1.9.0") < 0);
        assertTrue(compare("1.9.0", "1.9.0-dev.4") > 0);
        assertTrue(compare("1.9.0-dev.10", "1.9.0-dev.9") > 0);
        assertTrue(compare("1.9.0", "1.10.0") < 0);
        assertTrue(compare("1.9.1-dev.1", "1.9.0") > 0);
        assertTrue(compare("2.0.0", "1.99.99") > 0);
        assertTrue(compare("v1.9.0", "1.9.0") == 0);
        assertTrue(compare("1.9.0-dev", "1.9.0-dev.1") < 0);
        assertTrue(compare("1.9.0-dev.1", "1.9.0-rc.1") < 0);
    }

    @Test
    public void parsing() {
        assertNull(Version.parse("unknown"));
        assertNull(Version.parse(""));
        assertNull(Version.parse(null));
        assertNull(Version.parse("1.9"));
        assertNull(Version.parse("1.9.0-"));
        assertTrue(Version.parse("1.9.0-dev.3").isPrerelease());
        assertFalse(Version.parse("1.9.0").isPrerelease());
        assertFalse(Version.parse("1.9.0+build.5").isPrerelease());
    }
}
