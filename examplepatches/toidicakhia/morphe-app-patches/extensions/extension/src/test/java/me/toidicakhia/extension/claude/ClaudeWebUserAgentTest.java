/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.claude;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClaudeWebUserAgentTest {
    private static final String WEBVIEW_DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 16; sdk_gphone64_x86_64 Build/BE2A.250530.026.F3; wv) "
                    + "AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 "
                    + "Chrome/133.0.6943.137 Mobile Safari/537.36";

    @Test
    void buildsReducedChromeUserAgentFromTheWebViewVersion() {
        ClaudeWebUserAgent identity =
                ClaudeWebUserAgent.fromDefaultUserAgent(WEBVIEW_DEFAULT_USER_AGENT);
        assertEquals(
                "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 "
                        + "(KHTML, like Gecko) Chrome/133.0.0.0 Mobile Safari/537.36",
                identity.userAgent);
        assertEquals("133", identity.majorVersion);
        assertEquals("133.0.6943.137", identity.fullVersion);
    }

    @Test
    void fallsBackWhenTheDefaultUserAgentIsMissingOrHasNoChromeVersion() {
        for (String defaultUserAgent : new String[] {null, "", "Mozilla/5.0 AppleWebKit/537.36"}) {
            ClaudeWebUserAgent identity =
                    ClaudeWebUserAgent.fromDefaultUserAgent(defaultUserAgent);
            assertTrue(identity.userAgent.contains(" Chrome/131.0.0.0 Mobile Safari/537.36"));
            assertEquals("131", identity.majorVersion);
            assertEquals("131.0.0.0", identity.fullVersion);
        }
    }

    @Test
    void parsesAChromeVersionWithoutASuffix() {
        ClaudeWebUserAgent identity = ClaudeWebUserAgent.fromDefaultUserAgent(
                "Mozilla/5.0 (Linux; Android 16; Pixel 9) AppleWebKit/537.36 "
                        + "(KHTML, like Gecko) Chrome/140 Mobile Safari/537.36");
        assertEquals("140", identity.majorVersion);
        assertEquals("140.0.0.0", identity.fullVersion);
        assertTrue(identity.userAgent.contains(" Chrome/140.0.0.0 Mobile Safari/537.36"));
    }

    @Test
    void formatsTheAndroidReleaseLikeChromePlatformVersion() {
        assertEquals("16.0.0", ClaudeWebUserAgent.platformVersion("16"));
        assertEquals("16.0.0", ClaudeWebUserAgent.platformVersion("16.0.0"));
        assertEquals("14.1.0", ClaudeWebUserAgent.platformVersion("14.1"));
        assertEquals("14.1.2", ClaudeWebUserAgent.platformVersion("14.1.2"));
        assertEquals("14.1.2", ClaudeWebUserAgent.platformVersion("14.1.2.3"));
        assertEquals("", ClaudeWebUserAgent.platformVersion(""));
        assertEquals("", ClaudeWebUserAgent.platformVersion(null));
    }
}
