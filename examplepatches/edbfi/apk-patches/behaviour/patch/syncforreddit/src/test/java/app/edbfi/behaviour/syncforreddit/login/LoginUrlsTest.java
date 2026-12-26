// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.syncforreddit.login;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class LoginUrlsTest {
    private static final String TOKEN = LoginUrls.STOCK + "access_token";
    private static final String AUTHORIZE = LoginUrls.STOCK + "authorize.compact?client_id=stock&response_type=code";

    @Test
    public void movesTheUrlsToWwwWithTheClientId() {
        assertEquals("https://www.reddit.com/api/v1/access_token#ours", LoginUrls.onWww(TOKEN, "ours"));
        assertEquals("https://www.reddit.com/api/v1/authorize.compact?client_id=ours&response_type=code", LoginUrls.onWww(AUTHORIZE, "ours"));
        assertNull(LoginUrls.onWww("https://www.reddit.com/api/v1/access_token", "ours"));
    }
}
