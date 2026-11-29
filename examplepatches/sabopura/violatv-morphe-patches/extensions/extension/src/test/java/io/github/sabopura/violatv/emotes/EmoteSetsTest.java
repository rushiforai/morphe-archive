package io.github.sabopura.violatv.emotes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Map;

import org.json.JSONException;
import org.junit.Test;

/** The three services' answers, as their public APIs give them, become codes and image addresses. */
public class EmoteSetsTest {
    @Test
    public void betterTtvGivesItsGlobalListAndAChannelsOwnAndSharedEmotes() throws JSONException {
        Map<String, String> global = EmoteSets.bttv(" [{\"id\":\"1\",\"code\":\"KEKW\"}] ");
        assertEquals("https://cdn.betterttv.net/emote/1/2x", global.get("KEKW"));
        Map<String, String> channel = EmoteSets.bttv("{\"channelEmotes\":[{\"id\":\"2\",\"code\":\"cohhO\"}],\"sharedEmotes\":[{\"id\":\"3\",\"code\":\"catJAM\"}]}");
        assertEquals(2, channel.size());
        assertEquals("https://cdn.betterttv.net/emote/3/2x", channel.get("catJAM"));
        assertTrue(EmoteSets.bttv("{\"id\":\"x\"}").isEmpty());
    }

    @Test
    public void frankerFaceZTakesTheDoubleSizeImageWhereThereIsOne() throws JSONException {
        Map<String, String> emotes = EmoteSets.ffz("{\"room\":{},\"sets\":{\"1\":{\"emoticons\":["
                + "{\"name\":\"OMEGALUL\",\"urls\":{\"1\":\"https://cdn.frankerfacez.com/emote/1/1\",\"2\":\"https://cdn.frankerfacez.com/emote/1/2\"}},"
                + "{\"name\":\"ZreknarF\",\"urls\":{\"1\":\"//cdn.frankerfacez.com/emote/2/1\"}}]},\"2\":{}}}");
        assertEquals("https://cdn.frankerfacez.com/emote/1/2", emotes.get("OMEGALUL"));
        assertEquals("https://cdn.frankerfacez.com/emote/2/1", emotes.get("ZreknarF"));
        assertTrue(EmoteSets.ffz("{\"error\":\"No such room\"}").isEmpty());
    }

    @Test
    public void sevenTvGivesAnEmoteSetOrAUsersSet() throws JSONException {
        String emote = "{\"name\":\"peepoHey\",\"data\":{\"host\":{\"url\":\"//cdn.7tv.app/emote/9\"}}}";
        assertEquals("https://cdn.7tv.app/emote/9/2x.webp", EmoteSets.seventv("{\"emotes\":[" + emote + "]}").get("peepoHey"));
        String https = "{\"name\":\"Wave\",\"data\":{\"host\":{\"url\":\"https://cdn.7tv.app/emote/8\"}}}";
        assertEquals("https://cdn.7tv.app/emote/8/2x.webp", EmoteSets.seventv("{\"emote_set\":{\"emotes\":[" + https + "]}}").get("Wave"));
        String animated = "{\"name\":\"PETPET\",\"data\":{\"animated\":true,\"host\":{\"url\":\"//cdn.7tv.app/emote/7\"}}}";
        assertEquals("an animated one's still frame", "https://cdn.7tv.app/emote/7/2x_static.webp", EmoteSets.seventv("{\"emotes\":[" + animated + "]}").get("PETPET"));
        assertTrue(EmoteSets.seventv("{\"emote_set\":null}").isEmpty());
        assertTrue(EmoteSets.seventv("{\"emote_set\":{}}").isEmpty());
    }
}
