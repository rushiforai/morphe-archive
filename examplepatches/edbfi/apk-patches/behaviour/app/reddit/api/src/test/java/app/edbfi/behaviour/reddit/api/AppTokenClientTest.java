// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.reddit.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class AppTokenClientTest {
    private static final String CLIENT = "client";

    @Test
    public void tellsTokensApartWithoutStoringThem() {
        String issued = AppTokenClient.issuedTo(CLIENT, "secret-token");
        assertFalse(issued.contains("secret-token"));
        assertEquals(issued, AppTokenClient.issuedTo(CLIENT, "secret-token"));
        assertNotEquals(issued, AppTokenClient.issuedTo(CLIENT, "other-token"));
        assertNotEquals(issued, AppTokenClient.issuedTo("otherClient", "secret-token"));
        assertEquals("2bb80d537b1da3e38bd30361aa855686bde0eacd7162fef6a25fe97bf527a25b", AppTokenClient.sha256("secret"));
    }
}
