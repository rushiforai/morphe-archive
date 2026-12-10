package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Morphe's Apple catalog token is used when it has one; ours (null here) when it has none. */
public class UpstreamAppleTokenTest {
    /** Morphe's AppleMusicCatalog's shape: private static synchronized getToken(), clearToken(String). */
    static final class Catalog {
        static String token = "eyA.eyB.C";

        private static synchronized String getToken() {
            return token;
        }

        private static void clearToken(String expired) {
            if (expired.equals(token)) token = null;
        }
    }

    static final class Throws {
        private static String getToken() {
            throw new IllegalStateException("no network");
        }
    }

    static final class OtherShape {
        String getToken() {
            return "not static";
        }
    }

    @Test
    public void upstreamsTokenIsUsedWhenItHasOne() {
        Catalog.token = "eyA.eyB.C";
        assertEquals("eyA.eyB.C", UpstreamAppleToken.tokenFrom(Catalog.class));
    }

    @Test
    public void oursWhenTheClassIsMissingReturnsNullThrowsOrChanged() {
        assertNull(UpstreamAppleToken.tokenFrom(null));
        Catalog.token = null;
        assertNull(UpstreamAppleToken.tokenFrom(Catalog.class));
        Catalog.token = "";
        assertNull(UpstreamAppleToken.tokenFrom(Catalog.class));
        assertNull(UpstreamAppleToken.tokenFrom(Throws.class));
        assertNull(UpstreamAppleToken.tokenFrom(OtherShape.class));
        assertNull(UpstreamAppleToken.tokenFrom(String.class));
    }

    @Test
    public void aRefusedTokenIsClearedUpstreamToo() {
        Catalog.token = "eyA.eyB.C";
        assertTrue(UpstreamAppleToken.clearIn(Catalog.class, "eyOther.eyB.C"));
        assertEquals("eyA.eyB.C", Catalog.token); // another token: upstream keeps its own
        assertTrue(UpstreamAppleToken.clearIn(Catalog.class, "eyA.eyB.C"));
        assertNull(Catalog.token);
        assertFalse(UpstreamAppleToken.clearIn(null, "eyA.eyB.C"));
        assertFalse(UpstreamAppleToken.clearIn(Throws.class, "eyA.eyB.C"));
    }
}
