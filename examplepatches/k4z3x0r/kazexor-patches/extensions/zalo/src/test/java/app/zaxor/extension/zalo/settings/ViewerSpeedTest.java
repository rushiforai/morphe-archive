/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import org.junit.Test;
import static org.junit.Assert.*;

public class ViewerSpeedTest {
    public static final class Player {
        float speed = 1f;
        int writes;
        boolean ignore;
        public float getSpeed(float fallback) { return speed; }
        public void setSpeed(float value) { writes++; if (!ignore) speed = value; }
    }
    @Test public void requiresBindingExactOwnerBackendAndPlayingState() {
        assertFalse(ViewerSpeed.available());
        assertTrue(ViewerSpeed.eligible(ViewerSpeed.VIEWER, ViewerSpeed.PLAYER, 3));
        assertFalse(ViewerSpeed.eligible("FeedMinimizableVideoPlayerView", ViewerSpeed.PLAYER, 3));
        assertFalse(ViewerSpeed.eligible(ViewerSpeed.VIEWER, "android.media.MediaPlayer", 3));
        assertFalse(ViewerSpeed.eligible(ViewerSpeed.VIEWER, ViewerSpeed.PLAYER, 2));
        assertFalse(ViewerSpeed.eligible(null, null, 3));
    }
    @Test public void liveChangesRestoreOriginalAndAvoidRepeatedWrites() throws Exception {
        ViewerSpeed.Session session = new ViewerSpeed.Session();
        Player p = new Player();
        p.speed = 0.75f;
        assertFalse(session.update(p, 150, false));
        assertEquals(0, p.writes);
        assertTrue(session.update(p, 150, true));
        assertTrue(session.update(p, 150, true));
        assertEquals(1, p.writes);
        assertTrue(session.update(p, 175, true));
        assertEquals(1.75f, p.speed, 0f);
        assertFalse(session.update(p, 175, false));
        assertEquals(0.75f, p.speed, 0f);
        assertEquals(3, p.writes);
    }
    @Test public void hostChangeAndRejectedSpeedAreNotOverwrittenOnDisable() throws Exception {
        ViewerSpeed.Session session = new ViewerSpeed.Session();
        Player p = new Player();
        assertTrue(session.update(p, 200, true));
        p.speed = 1.25f;
        assertFalse(session.update(p, 200, false));
        assertEquals(1.25f, p.speed, 0f);
        p.ignore = true;
        assertFalse(session.update(p, 50, true));
        assertFalse(session.update(p, 50, false));
        assertEquals(2, p.writes);
    }
    @Test public void skipUnavailableNativeSpeedAndClampBadPreferences() throws Exception {
        Player p = new Player();
        for (float f : new float[]{0, -1, Float.NaN, Float.POSITIVE_INFINITY}) {
            p.speed = f;
            assertFalse(new ViewerSpeed.Session().update(p, 150, true));
        }
        assertEquals(0, p.writes);
        for (int n : new int[]{50,75,100,125,150,175,200}) assertEquals(n, ViewerSpeed.rate(n));
        assertEquals(100, ViewerSpeed.rate(99));
        assertEquals(100, ViewerSpeed.rate(Integer.MAX_VALUE));
    }
}
