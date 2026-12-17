/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.cast;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

public class CastReceiverStateTest {
    @Test
    public void muteOnlyStatusDoesNotInventADeviceVolume() throws Exception {
        CastConnection.ReceiverState receiver = new CastConnection.ReceiverState();
        receiver.update(new JSONObject().put("volume", new JSONObject().put("muted", true)));
        assertTrue(Double.isNaN(receiver.volumeLevel));
        assertTrue(receiver.muted);

        receiver.update(new JSONObject().put("volume", new JSONObject().put("level", 0.12)));
        receiver.update(new JSONObject().put("volume", new JSONObject().put("muted", false)));
        receiver.update(new JSONObject().put("volume", new JSONObject().put("level", -1)));
        assertEquals(0.12, receiver.volumeLevel, 0.0);
        assertFalse(receiver.muted);
    }

    @Test
    public void sameReceiverAppIdDoesNotAuthorizeAReplacementTransportOrSession() throws Exception {
        CastConnection.ReceiverState receiver = new CastConnection.ReceiverState();
        assertTrue(receiver.update(application("transport-a", "session-a")));
        assertTrue(receiver.update(new JSONObject().put("volume", new JSONObject().put("level", 0.12))));
        assertFalse(receiver.update(application("transport-a", "session-b")));
        assertFalse(receiver.update(application("transport-b", "session-a")));
        assertTrue(receiver.update(application("transport-a", "session-a")));
        assertFalse(receiver.update(new JSONObject().put("applications", new JSONArray())));
    }

    @Test
    public void uncorrelatedMediaCannotAuthorizeStopForAnUnrelatedLoad() throws Exception {
        String url = "http://phone.test/live.wav";
        JSONObject loadReply = new JSONObject().put("requestId", 5);
        JSONObject broadcast = new JSONObject();
        JSONObject foreignMedia = new JSONObject().put("media", new JSONObject().put("contentId", "other"));
        JSONObject ourMedia = new JSONObject().put("media", new JSONObject().put("contentId", url));
        assertTrue(CastConnection.belongsToLoad(loadReply, new JSONObject(), 5, url));
        assertTrue(CastConnection.belongsToLoad(broadcast, ourMedia, 5, url));
        assertFalse(CastConnection.belongsToLoad(broadcast, new JSONObject(), 5, url));
        assertFalse(CastConnection.belongsToLoad(loadReply, foreignMedia, 5, url));
    }

    private static JSONObject application(String transport, String session) throws Exception {
        JSONObject app = new JSONObject().put("appId", "CC1AD845")
                .put("transportId", transport).put("sessionId", session);
        return new JSONObject().put("applications", new JSONArray().put(app));
    }
}
