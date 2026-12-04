// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class AppTokenClientTest {
    private static final String CLIENT = "client";

    @Test
    public void dropsATokenIssuedElsewhere() {
        String issued = AppTokenClient.issuedTo(CLIENT, "token");
        assertEquals(1234L, AppTokenClient.expiryFor(issued, CLIENT, "token", 1234L));
        // Another client's token, a token this client didn't hand out, or one from before the patch: get a new one.
        assertEquals(0L, AppTokenClient.expiryFor("otherClient:" + AppTokenClient.sha256("token"), CLIENT, "token", 1234L));
        assertEquals(0L, AppTokenClient.expiryFor(issued, "otherClient", "token", 1234L));
        assertEquals(0L, AppTokenClient.expiryFor(issued, CLIENT, "other-token", 1234L));
        assertEquals(0L, AppTokenClient.expiryFor(null, CLIENT, "token", 1234L));
    }

    @Test
    public void tellsTokensApartWithoutStoringThem() {
        String issued = AppTokenClient.issuedTo(CLIENT, "secret-token");
        assertFalse(issued.contains("secret-token"));
        assertEquals(issued, AppTokenClient.issuedTo(CLIENT, "secret-token"));
        assertNotEquals(issued, AppTokenClient.issuedTo(CLIENT, "other-token"));
        assertEquals("2bb80d537b1da3e38bd30361aa855686bde0eacd7162fef6a25fe97bf527a25b", AppTokenClient.sha256("secret"));
    }
}
