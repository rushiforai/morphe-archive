package app.southstar21.extension.shared.compat;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What a report says of Morphe Patches' settings: switches, numbers and choices, never what was typed. */
public class MorphePreferencesTest {
    @Test
    public void onlyWhatIsPlainlyASettingGoes() {
        Map<String, Object> stored = new HashMap<>();
        stored.put("morphe_hide_ads", true);
        stored.put("morphe_navigation_bar_style", "OPAQUE");
        stored.put("morphe_navigation_icon_size", "110");
        stored.put("morphe_music_miniplayer_glass", true);
        // Typed, or not theirs, or bookkeeping.
        stored.put("morphe_hide_keyword_content_phrases", "SPOILER");
        stored.put("morphe_filter_list", "cats");
        stored.put("morphe_greeting", "Hello");
        stored.put("morphe_custom_speeds", "1.0\n1.5");
        stored.put("morphe_code", "123456");
        stored.put("morphe_tabs", Collections.singleton("home"));
        stored.put("morphe_user_id", "ABC");
        stored.put("other_switch", true);
        List<String[]> rows = MorphePreferences.changed(stored, Collections.singleton("morphe_music_miniplayer_glass"));
        assertEquals(4, rows.size());
        assertArrayEquals(new String[]{"Miniplayer glass", "On", "clash"}, rows.get(0));
        assertArrayEquals(new String[]{"Hide ads", "On", ""}, rows.get(1));
        assertArrayEquals(new String[]{"Navigation bar style", "Opaque", ""}, rows.get(2));
        assertArrayEquals(new String[]{"Navigation icon size", "110", ""}, rows.get(3));
    }
}
