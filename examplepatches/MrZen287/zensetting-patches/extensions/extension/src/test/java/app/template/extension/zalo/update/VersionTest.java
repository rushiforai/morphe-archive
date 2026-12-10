package app.template.extension.zalo.update;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

// [Antigravity 2026-12-06] Unit tests for Zen semantic/4-part Version parsing & ordering
public class VersionTest {
    @Test
    public void ordersBetaAndStableReleasesNumerically() {
        Version beta2 = Version.parse("2.1.0.1-beta.2");
        Version beta13 = Version.parse("v2.1.0.1-beta.13");
        Version stable = Version.parse("2.1.0.1");
        Version next = Version.parse("2.1.0.2-beta.1");

        assertTrue(beta2.isPrerelease());
        assertTrue(beta13.isPrerelease());
        assertFalse(stable.isPrerelease());
        assertTrue(beta2.compareTo(beta13) < 0);
        assertTrue(beta13.compareTo(stable) < 0);
        assertTrue(stable.compareTo(next) < 0);
    }

    @Test
    public void ignoresBuildMetadataAndRejectsInvalidStrings() {
        Version plain = Version.parse("2.1.0.1");
        Version withMeta = Version.parse("v2.1.0.1+build.42");
        assertEquals(0, plain.compareTo(withMeta));
        assertNull(Version.parse("2.1"));
        assertNull(Version.parse("not-a-version"));
        assertNull(Version.parse(null));
    }
}
