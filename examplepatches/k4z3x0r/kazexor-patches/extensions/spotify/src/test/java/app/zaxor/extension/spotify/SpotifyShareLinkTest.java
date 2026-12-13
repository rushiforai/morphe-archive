/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.spotify;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class SpotifyShareLinkTest {
    private static final String T = "https://open.spotify.com/track/4uLU6hMCjMI75M1A2tKUQC";

    @Test public void stripsSi() { assertEquals(T, SpotifyShareLink.sanitize(T + "?si=abc123")); }
    @Test public void noQueryUntouched() { assertSame(T, SpotifyShareLink.sanitize(T)); }
    @Test public void keepsFunctionalParams() {
        assertEquals(T + "?go=1", SpotifyShareLink.sanitize(T + "?si=x&go=1"));
        assertEquals(T + "?go=1&t=30", SpotifyShareLink.sanitize(T + "?go=1&si=x&t=30"));
    }
    @Test public void stripsMultipleTracking() {
        assertEquals(T, SpotifyShareLink.sanitize(T + "?si=a&utm_source=copy-link&utm_medium=g&context=spotify%3Aplaylist%3A1&nd=1&dlsi=z"));
    }
    @Test public void preservesFragment() {
        assertEquals(T + "#frag", SpotifyShareLink.sanitize(T + "?si=a#frag"));
        assertEquals(T + "?go=1#frag", SpotifyShareLink.sanitize(T + "?go=1&si=a#frag"));
        assertEquals(T + "#a?si=b", SpotifyShareLink.sanitize(T + "#a?si=b"));
    }
    @Test public void caseInsensitiveNamesAndHost() {
        assertEquals("https://OPEN.spotify.com/album/1", SpotifyShareLink.sanitize("https://OPEN.spotify.com/album/1?SI=a&UTM_Source=b"));
    }
    @Test public void bareFlagAndEmptyValue() {
        assertEquals(T, SpotifyShareLink.sanitize(T + "?si"));
        assertEquals(T, SpotifyShareLink.sanitize(T + "?si="));
        assertEquals(T, SpotifyShareLink.sanitize(T + "?"));
    }
    @Test public void doesNotMatchPrefixNames() {
        assertEquals(T + "?sig=1&silent=2", SpotifyShareLink.sanitize(T + "?sig=1&silent=2&si=3"));
    }
    @Test public void nonSpotifyUntouched() {
        String u = "https://example.com/a?si=1&utm_source=x";
        assertSame(u, SpotifyShareLink.sanitize(u));
        String evil = "https://open.spotify.com.evil.com/a?si=1";
        assertSame(evil, SpotifyShareLink.sanitize(evil));
        String user = "https://evil.com/open.spotify.com/a?si=1";
        assertSame(user, SpotifyShareLink.sanitize(user));
    }
    @Test public void nonHttpAndGarbageUntouched() {
        assertNull(SpotifyShareLink.sanitize(null));
        assertEquals("", SpotifyShareLink.sanitize(""));
        assertEquals("spotify:track:1?si=1", SpotifyShareLink.sanitize("spotify:track:1?si=1"));
        assertEquals("not a url", SpotifyShareLink.sanitize("not a url"));
        assertEquals("https://", SpotifyShareLink.sanitize("https://"));
    }
    @Test public void portAndPathOnlyHost() {
        assertEquals("https://open.spotify.com:443/x", SpotifyShareLink.sanitize("https://open.spotify.com:443/x?si=1"));
        assertEquals("https://open.spotify.com", SpotifyShareLink.sanitize("https://open.spotify.com?si=1"));
    }
}
