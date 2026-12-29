// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.rifisfun.redgifs;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import org.json.JSONException;
import org.junit.Test;

public class RedgifsSoundTest {
    private final RedgifsSound sound = new RedgifsSound();

    private void learn(String reply) throws JSONException {
        sound.learn(reply.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void knowsOnlyGifsRedgifsSaysHaveSound() throws JSONException {
        learn("{\"gif\":{\"id\":\"loud\",\"hasAudio\":true}}");
        learn("{\"gif\":{\"id\":\"silent\",\"hasAudio\":false}}");
        learn("{\"gif\":{\"id\":\"unsaid\"}}");
        learn("{\"gif\":{\"id\":\"null\",\"hasAudio\":null}}");
        assertTrue(sound.has("loud"));
        assertFalse(sound.has("silent"));
        assertFalse(sound.has("unsaid"));
        assertFalse(sound.has("null"));
        assertFalse(sound.has("never looked up"));
        assertFalse(sound.has(null));
    }

    @Test
    public void takesTheLatestReply() throws JSONException {
        learn("{\"gif\":{\"id\":\"a\",\"hasAudio\":true}}");
        learn("{\"gif\":{\"id\":\"a\",\"hasAudio\":false}}");
        assertFalse(sound.has("a"));
    }

    @Test
    public void forgetsTheGifLearnedLongestAgo() throws JSONException {
        for (int i = 0; i < RedgifsSound.MAX_GIFS; i++) learn("{\"gif\":{\"id\":\"" + i + "\",\"hasAudio\":true}}");
        learn("{\"gif\":{\"id\":\"0\",\"hasAudio\":true}}");
        learn("{\"gif\":{\"id\":\"new\",\"hasAudio\":true}}");
        assertTrue(sound.has("0"));
        assertFalse(sound.has("1"));
        assertTrue(sound.has("2"));
        assertTrue(sound.has("new"));
    }

    @Test
    public void refusesAReplyWithoutAGif() {
        assertThrows(JSONException.class, () -> learn(""));
        assertThrows(JSONException.class, () -> learn("{\"error\":{}}"));
        assertThrows(JSONException.class, () -> learn("{\"gif\":{\"hasAudio\":true}}"));
    }
}
