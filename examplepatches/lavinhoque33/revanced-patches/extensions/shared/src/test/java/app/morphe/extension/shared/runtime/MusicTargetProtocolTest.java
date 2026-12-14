/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-13.
 */

package app.morphe.extension.shared.runtime;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MusicTargetProtocolTest {
    private static final String PACKAGE = "test.music_player";
    private static final String NATIVE_LINK = "vnd.youtube.music://music.youtube.com/watch?v=aB0_12-xyzQ";
    private static final String WATCH = "https://music.youtube.com/watch?v=aB0_12-xyzQ";

    @Test
    public void acceptsOnlyOneExactPackageAndBoundedMusicLinks() {
        assertTrue(MusicTargetProtocol.validRequest(PACKAGE, null, null));
        assertTrue(MusicTargetProtocol.validRequest(PACKAGE, NATIVE_LINK, WATCH));
        assertTrue(MusicTargetProtocol.validRequest(PACKAGE, WATCH, null));

        for (String invalidPackage : new String[]{"", "*", "test..music", "test.music/Activity",
                "test.music,test.other", RuntimeProtocol.YOUTUBE}) {
            assertFalse(invalidPackage, MusicTargetProtocol.validRequest(invalidPackage, null, null));
        }

        for (String invalidUrl : new String[]{
                "https://music.youtube.com.evil.test/watch?v=aB0_12-xyzQ",
                "https://music.youtube.com@evil.test/",
                "https://evil.test@music.youtube.com/",
                "https://music.youtube.com\\@evil.test/",
                "https://%6dusic.youtube.com/",
                "https://evil.test/?url=https://music.youtube.com/",
                "content://music.youtube.com/song",
                "https://music.youtube.com/?" + "x".repeat(4096)}) {
            assertFalse(invalidUrl, MusicTargetProtocol.validRequest(PACKAGE, invalidUrl, null));
        }

        assertFalse(MusicTargetProtocol.validRequest(PACKAGE, null, WATCH));
        assertFalse(MusicTargetProtocol.validRequest(PACKAGE, NATIVE_LINK, WATCH + "&redirect=evil.test"));
    }
}
