package app.southstar21.extension.shared.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.lang.reflect.Field;

/** What earlier versions stored and how they talked to the server: an update has to find it all where it was. */
public class StoredReportsTest {
    private static Object constant(Class<?> type, String name) throws Exception {
        Field f = type.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    @Test
    public void whatIsStoredKeepsItsKeys() throws Exception {
        assertEquals("community_token", constant(Api.class, "KEY_TOKEN"));
        assertEquals("community_token_server", constant(Api.class, "KEY_TOKEN_SERVER"));
        assertEquals("community_account", constant(Api.class, "KEY_ACCOUNT"));
        assertEquals("community_added", constant(Api.class, "KEY_ADDED"));
        assertEquals("community_account_asked", constant(Api.class, "KEY_ASKED"));
        assertEquals("community_install", constant(Api.class, "KEY_INSTALL"));
        assertEquals("community_install_header", constant(Api.class, "KEY_INSTALL_HEADER"));
        assertEquals("community_consent", constant(Api.class, "KEY_CONSENT"));
        assertEquals("community_agreed_version", constant(Api.class, "KEY_AGREED"));
        assertEquals("community_agreed_at", constant(Api.class, "KEY_AGREED_AT"));
        assertEquals("community_bugs_cache", constant(Bugs.class, "KEY_CACHE"));
    }

    @Test
    public void theServerAndItsLimitsStay() throws Exception {
        assertEquals("https://patches.southstar21.dev", constant(Api.class, "BASE"));
        assertEquals("X-Install", constant(Api.class, "INSTALL_HEADER"));
        assertEquals(4, Bugs.MAX_SHOTS);
        assertEquals(10L * 1024 * 1024, Bugs.MAX_SHOT_BYTES);
    }

    @Test
    public void titlesAreReadAsBefore() {
        assertEquals("Tab bar covers the keyboard", Bugs.plainTitle("Bug: bug :  Tab bar   covers the keyboard "));
        assertEquals("Bug when I open Reels", Bugs.plainTitle("Bug when I open Reels"));
        assertTrue(Bugs.titleSaysEnough("Tab bar covers the keyboard"));
        assertFalse(Bugs.titleSaysEnough("bug: Button broken"));
        assertFalse(Bugs.titleSaysEnough("Button - broken"));
    }

    @Test
    public void linksAndTimesAreReadAsBefore() {
        assertTrue(Bugs.githubLink("https://github.com/southstar21dev/southstar21-patches/issues/12"));
        assertFalse(Bugs.githubLink("https://github.com/southstar21dev/southstar21-patches/pull/12"));
        assertFalse(Bugs.githubLink("https://example.com/issues/12"));
        assertEquals(1796565720000L, Bugs.millis("2026-12-06T14:02:00Z"));
        assertEquals(1796565720000L, Bugs.millis("2026-12-06 14:02:00.123Z"));
        assertEquals(0L, Bugs.millis(""));
    }
}
