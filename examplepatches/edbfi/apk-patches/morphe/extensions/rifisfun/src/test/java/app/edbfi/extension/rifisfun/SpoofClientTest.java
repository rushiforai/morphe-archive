// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SpoofClientTest {
    @Test
    public void keepsTheTokenWithoutPreferences() {
        // Before the app started there is nowhere to read which client a token belongs to: keep it.
        assertEquals(1234L, SpoofClient.appTokenExpiry("token", 1234L));
        assertEquals(1234L, SpoofClient.appTokenExpiry("", 1234L));
    }
}
