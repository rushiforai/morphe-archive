package app.southstar21.extension.youtubemusic.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class MusicCommunityTest {
    @Before
    public void settings() {
        TestPreferences.load(new HashMap<>());
    }

    @Test
    public void theNamesOfYourShelvesNeverGo() {
        BooleanSetting shelf = new BooleanSetting(Patches.SHELF_KEY + "Mixed for someone", "Mixed for someone", null, false,
                () -> true, v -> {
                });
        BooleanSetting plain = new BooleanSetting("plain", "Plain", null, false, () -> true, v -> {
        });
        List<String[]> rows = MusicCommunity.rows(Arrays.asList(shelf, plain));
        assertEquals(1, rows.size());
        assertEquals("Plain", rows.get(0)[0]);
        assertEquals("On", rows.get(0)[1]);
    }

    @Test
    public void everyPatchsSettingsAreReadInEnglish() {
        for (PatchSettings patch : Patches.all()) {
            for (String[] row : MusicCommunity.rows(patch.settings())) {
                assertFalse(patch.title + ": " + row[0], row[0].isEmpty() || row[1] == null || row[1].isEmpty());
            }
        }
    }
}
