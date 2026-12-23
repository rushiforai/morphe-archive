/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-22.
 */
package app.morphe.extension.music.sponsorblock.requests;

import static org.junit.Assert.*;

import android.content.pm.PackageInfo;

import org.json.JSONArray;
import org.json.JSONException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicSegmentsTest {
    @Before public void setup() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "9.45.51";
        info.applicationInfo = app.getApplicationInfo();
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }

    private JSONArray reply(String range) throws JSONException {
        return new JSONArray("[{\"category\":\"music_offtopic\",\"UUID\":\"abc\",\"locked\":1,\"segment\":"
                + range + "}]");
    }

    @Test public void aNonMusicRangeUsesTheRecordedMillisecondBoundaries() throws Exception {
        var segments = SBRequester.parseSegments(reply("[0.125,34.875]"));
        assertEquals("music_offtopic", segments[0].category.keyValue);
        assertEquals(125, segments[0].start);
        assertEquals(34_875, segments[0].end);
        assertTrue(segments[0].isLocked);
    }

    @Test public void malformedRepliesAreNotNegativeCacheEntries() throws Exception {
        for (String range : new String[]{"[9,3]", "[0,0]", "[-1,3]", "[1]", "[1,\"Infinity\"]"}) {
            assertThrows(JSONException.class, () -> SBRequester.parseSegments(reply(range)));
        }
        assertEquals(0, SBRequester.parseSegments(new JSONArray()).length);
    }
}
