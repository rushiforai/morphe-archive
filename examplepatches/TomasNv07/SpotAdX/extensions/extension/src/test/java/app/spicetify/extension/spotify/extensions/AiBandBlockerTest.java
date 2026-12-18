package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.SkipsTest.playing;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import java.util.Arrays;
import java.util.Map;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class AiBandBlockerTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void portsReginaldGillespiesBlocker() {
        assertEquals(AiBandBlocker.ID, Extensions.port("Reginald-Gillespie/Spotify-AI-Band-Blocker/dist/ai_band_blocker.js"));
    }

    @Test
    public void readsZoundhubsExport_leavingOutArtistsWithoutAScore() throws Exception {
        Map<String, String> scores = AiBandBlocker.download(url -> {
            assertEquals(AiBandBlocker.URL, url);
            return "{\"total\":3,\"artists\":[{\"id\":\"ai\",\"name\":\"Robot\",\"sh_score\":93.2},"
                    + "{\"id\":\"unscored\",\"name\":\"Person\",\"sh_score\":null},"
                    + "{\"id\":\"low\",\"name\":null,\"sh_score\":12}]}";
        });

        assertEquals(2, scores.size());
        assertEquals("93.2 Robot", scores.get("ai"));
        assertEquals("12.0 ", scores.get("low"));
    }

    @Test
    public void skipsAFirstArtistAtOrAboveTheScore() throws Exception {
        AiBandBlocker blocker = new AiBandBlocker();
        Map<String, String> scores = AiBandBlocker.download(url -> "{\"artists\":["
                + "{\"id\":\"ai\",\"name\":\"Robot\",\"sh_score\":93.2},{\"id\":\"maybe\",\"name\":\"M\",\"sh_score\":79}]}");
        blocker.list.keep(context, scores, System.currentTimeMillis());

        assertEquals("AI artist Robot (93% AI)", blocker.reason(context, by("ai")));
        assertNull("under 80, the default", blocker.reason(context, by("maybe")));
        assertNull("only the first artist counts", blocker.reason(context, by("human", "ai")));
        Extensions.preferences(context).edit().putInt("ai_band_blocker:threshold", 70).commit();
        assertEquals("AI artist M (79% AI)", blocker.reason(context, by("maybe")));

        Esperanto.PlayerState liked = by("ai");
        liked.liked = true;
        assertEquals("liked songs skip unless allowed", "AI artist Robot (93% AI)", blocker.reason(context, liked));
        Extensions.preferences(context).edit().putBoolean("ai_band_blocker:allow_liked", true).commit();
        assertNull(blocker.reason(context, liked));
    }

    private static Esperanto.PlayerState by(String... artists) {
        Esperanto.PlayerState state = playing("a", "Song");
        String[] uris = new String[artists.length];
        for (int i = 0; i < artists.length; i++) uris[i] = "spotify:artist:" + artists[i];
        state.artistUris = Arrays.asList(uris);
        return state;
    }
}
