// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.redgifs;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.Set;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Which gifs have sound, by the {@code hasAudio} of Redgifs' replies, {@code {"gif":{"id":"…","hasAudio":true,…}}}, which
 * rif doesn't read. Lookups learn it on their own threads, and the player asks on the main one.
 */
public final class RedgifsSound {
    /** Far more gifs than rif keeps: 20, and those of the open screens. */
    static final int MAX_GIFS = 200;

    /** The IDs of the gifs with sound, the one learned last at the end. */
    private final Set<String> withSound = new LinkedHashSet<>();

    /** Learns from one reply whether its gif has sound. Throws for a reply without a gif. */
    public void learn(byte[] reply) throws JSONException {
        JSONObject gif = new JSONObject(new String(reply, StandardCharsets.UTF_8)).getJSONObject("gif");
        // Parsed before the lock, which the main thread may wait for.
        learn(gif.getString("id"), gif.optBoolean("hasAudio"));
    }

    private synchronized void learn(String id, boolean hasSound) {
        withSound.remove(id);
        if (!hasSound) return;
        withSound.add(id);
        if (withSound.size() > MAX_GIFS) withSound.remove(withSound.iterator().next());
    }

    /** Whether the gif has sound: false for one no reply told of, or too long ago. */
    public synchronized boolean has(String id) {
        return withSound.contains(id);
    }
}
