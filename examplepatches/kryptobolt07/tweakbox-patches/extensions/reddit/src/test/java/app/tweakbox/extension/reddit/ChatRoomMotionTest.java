package app.tweakbox.extension.reddit;

import org.junit.Test;
import static org.junit.Assert.*;

public class ChatRoomMotionTest {
    @Test public void chatRouteUsesCentreZoomAndFade() {
        assertEquals(332, ChatRoomMotion.ZOOM_MS);
        assertEquals(0.9f, ChatRoomMotion.chatScale(0), 0f);
        assertEquals(1f, ChatRoomMotion.chatScale(1), 0f);
        assertEquals(1f, ChatRoomMotion.resultsScale(0), 0f);
        assertEquals(1.1f, ChatRoomMotion.resultsScale(1), 0f);
        final float at100 = 100f / ChatRoomMotion.ZOOM_MS;
        assertEquals(0.593994f, ChatRoomMotion.visibility(at100, true), 0.00001f);
        assertEquals(0.406006f, ChatRoomMotion.visibility(at100, false), 0.00001f);
    }

    @Test public void bothModesAdvanceByTimeAtEachRefreshRate() {
        for (int hz : new int[]{60, 90, 120, 144, 165}) {
            float progress = 0, distance = 0, opacity = 1;
            for (int i = 1; progress < 1f; i++) {
                final float ms = i * 1000f / hz;
                final float t = Math.min(1f, ms / ChatRoomMotion.ZOOM_MS);
                final float next = ChatRoomMotion.visibility(t, true);
                assertTrue(next > progress);
                assertEquals(1f - next, ChatRoomMotion.visibility(t, false), 0.000001f);
                progress = next;
                final float exit = Math.min(1f, ms / ChatRoomMotion.EXIT_MS);
                if (distance < 1f) {
                    assertTrue(ChatRoomMotion.exitDistance(exit) > distance);
                    assertTrue(ChatRoomMotion.exitAlpha(exit) < opacity);
                    distance = ChatRoomMotion.exitDistance(exit);
                    opacity = ChatRoomMotion.exitAlpha(exit);
                }
            }
            assertEquals(1f, distance, 0f);
            assertEquals(0f, opacity, 0f);
        }
    }
}
