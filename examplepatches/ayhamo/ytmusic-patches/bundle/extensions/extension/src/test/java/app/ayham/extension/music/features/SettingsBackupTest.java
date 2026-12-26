package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import app.ayham.extension.music.automix.Json;

public class SettingsBackupTest {
    /** Every other ayham_ name in the code, and why it is not a setting to export. A new name goes here or in KEYS. */
    private static final Set<String> NOT_EXPORTED = new HashSet<>(Arrays.asList(
            // screens, groups and buttons: they hold no value
            "ayham_screen", "ayham_features", "ayham_cat_art", "ayham_cat_playback", "ayham_cat_downloads", "ayham_addons_category",
            "ayham_automix", "ayham_automix_mix_files", "ayham_automix_saved", "ayham_addon_links_ui", "ayham_canvas_sources",
            "ayham_clear_canvas_cache", "ayham_clear_dl_$kind", "ayham_export_downloads", "ayham_spotify_signin",
            "ayham_export_picker", "ayham_mix_files", "ayham_seekTo",
            // saved mixes: the mix file export has them
            "ayham_automix_pair_picks",
            // learned on this phone, or measured from its screen
            "ayham_automix_seek_lead", "ayham_landscape",
            // one-time markers and keys of older versions
            "ayham_drc_off_default", "ayham_live_lyrics_default_done", "ayham_autoSong", "ayham_autoSongMigrated",
            "ayham_noVideoDefault_", "ayham_lyricLine", "ayham_lyricsRealTiming", "ayham_lyrics",
            // the downloads saved without lyrics on purpose: downloads aren't exported
            "ayham_no_lyrics",
            // a cache
            "ayham_artist_header",
            // the Spotify sign-in
            "ayham_spotify",
            // the export's own names for the per-song choices, and the files those are in
            SettingsBackup.SONG_CANVAS, SettingsBackup.SONG_BEST_PART, SettingsBackup.SONG_LYRICS_OFFSET, SettingsBackup.CANVAS_FILE, SettingsBackup.BEST_PART_FILE));

    private static Path bundle() {
        for (File d = new File("").getAbsoluteFile(); d != null; d = d.getParentFile()) {
            for (File b : new File[]{d, new File(d, "bundle")}) {
                if (new File(b, "patches/src/main/kotlin").isDirectory() && new File(b, "extensions/extension/src/main/java").isDirectory()) return b.toPath();
            }
        }
        throw new AssertionError("the sources were not found above " + new File("").getAbsolutePath());
    }

    private static String sources() throws IOException {
        StringBuilder b = new StringBuilder();
        for (String dir : new String[]{"patches/src/main/kotlin", "extensions/extension/src/main/java"}) {
            try (Stream<Path> files = Files.walk(bundle().resolve(dir))) {
                for (Path p : files.filter(Files::isRegularFile).collect(Collectors.toList())) {
                    b.append(new String(Files.readAllBytes(p), StandardCharsets.UTF_8)).append('\n');
                }
            }
        }
        return b.toString();
    }

    @Test
    public void everySettingIsExportedOrLeftOutOnPurpose() throws IOException {
        String code = sources();
        Set<String> names = new TreeSet<>();
        Matcher m = Pattern.compile("\"(ayham_[A-Za-z0-9_$]+)").matcher(code);
        while (m.find()) names.add(m.group(1));
        m = Pattern.compile("\\b(?:flag|switchOn|setSwitch)\\(\"(\\w+)\"").matcher(code);
        while (m.find()) names.add("ayham_" + m.group(1));
        for (String s : Features.SWITCHES) names.add("ayham_" + s);
        assertTrue("the scan found only " + names.size() + " names", names.size() > 50);

        Set<String> missing = new TreeSet<>(names);
        missing.removeAll(SettingsBackup.KEYS.keySet());
        missing.removeAll(NOT_EXPORTED);
        assertEquals("settings neither in SettingsBackup.KEYS nor left out on purpose", Collections.emptySet(), missing);

        Set<String> gone = new TreeSet<>(SettingsBackup.KEYS.keySet());
        gone.removeAll(names);
        assertEquals("exported, but no longer in the code", Collections.emptySet(), gone);
    }

    private static Map<String, Object> allSet() {
        Map<String, Object> prefs = new HashMap<>();
        boolean on = false;
        for (Map.Entry<String, Class<?>> k : SettingsBackup.KEYS.entrySet()) {
            prefs.put(k.getKey(), k.getValue() == Boolean.class ? (Object) (on = !on) : "value of " + k.getKey());
        }
        prefs.put("ayham_addon_links", "https://one.example/a\"b\\c/manifest.json\nhttps://two.example/ü");
        return prefs;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> parse(String export) {
        assertTrue(export.endsWith(","));
        return (Map<String, Object>) Json.parse("{" + export.substring(0, export.length() - 1) + "}");
    }

    @Test
    public void allOfItComesBack() {
        Map<String, Object> prefs = allSet();
        Map<String, String> canvas = Collections.singletonMap("song1", "{\"off\":[\"apple\"],\"video\":\"abc\"}");
        Map<String, Long> best = Collections.singletonMap("song2", 73250L);
        Map<String, Object> offsets = new HashMap<>();
        offsets.put("3fa9c1", -250);
        offsets.put("order", "3fa9c1");
        SettingsBackup.Plan p = SettingsBackup.read(parse(SettingsBackup.join("\"morphe_key\": true,", SettingsBackup.write(prefs, canvas, best, offsets))));
        assertEquals(prefs, p.settings);
        assertEquals(canvas, p.canvas);
        assertEquals(best, p.bestPart);
        assertEquals(offsets, p.offsets);
    }

    @Test
    public void notSetIsWrittenAsNotSet() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("ayham_eq", true);
        SettingsBackup.Plan p = SettingsBackup.read(parse(SettingsBackup.join("", SettingsBackup.write(prefs, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap()))));
        assertEquals(SettingsBackup.KEYS.keySet(), p.settings.keySet());
        assertEquals(true, p.settings.get("ayham_eq"));
        assertNull(p.settings.get("ayham_ui"));
    }

    @Test
    public void whatIsLeftOutNeverGetsInTheText() {
        Map<String, Object> prefs = allSet();
        prefs.put("sp_dc", "secret");
        prefs.put("ayham_spotify", "secret");
        prefs.put("ayham_automix_pair_picks", "secret");
        assertFalse(SettingsBackup.write(prefs, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap()).contains("secret"));
    }

    @Test
    public void nothingSetLeavesMorphesExportAsItIs() {
        String ours = SettingsBackup.write(Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
        assertEquals("", ours);
        assertEquals("", SettingsBackup.join("", ours));
        assertEquals("\"morphe_key\": true,", SettingsBackup.join("\"morphe_key\": true,", ours));
    }

    @Test
    public void anExportWithoutOurPartChangesNothingOfOurs() {
        assertTrue(SettingsBackup.read(Collections.singletonMap("morphe_key", true)).empty());
    }

    @Test
    public void aPartialExportChangesOnlyWhatItHolds() {
        SettingsBackup.Plan p = SettingsBackup.read(Collections.singletonMap("ayham_eq_preset", "night"));
        assertEquals(Collections.singletonMap("ayham_eq_preset", "night"), p.settings);
        assertNull(p.canvas);
        assertNull(p.bestPart);
        assertNull(p.offsets);
    }

    @Test
    public void aWrongPartRefusesTheWholeText() {
        Map<String, Object> wrong = new LinkedHashMap<>();
        wrong.put("ayham_ui", "yes");
        wrong.put("ayham_eq_preset", true);
        wrong.put("ayham_addon_links", Collections.singletonList("x"));
        wrong.put(SettingsBackup.SONG_CANVAS, "text");
        wrong.put(SettingsBackup.SONG_BEST_PART, null);
        List<Map<String, Object>> songs = Arrays.asList(
                Collections.singletonMap(SettingsBackup.SONG_CANVAS, (Object) Collections.singletonMap("a", "{not json")),
                Collections.singletonMap(SettingsBackup.SONG_BEST_PART, (Object) Collections.singletonMap("a", -5)),
                Collections.singletonMap(SettingsBackup.SONG_BEST_PART, (Object) Collections.singletonMap("a", "5")),
                Collections.singletonMap(SettingsBackup.SONG_LYRICS_OFFSET, (Object) Collections.singletonMap("a", 1.5)),
                Collections.singletonMap(SettingsBackup.SONG_LYRICS_OFFSET, (Object) Collections.singletonMap("a", true)));
        for (Map.Entry<String, Object> e : wrong.entrySet()) refused(Collections.singletonMap(e.getKey(), e.getValue()));
        for (Map<String, Object> s : songs) refused(s);
    }

    private static void refused(Map<String, Object> json) {
        try {
            SettingsBackup.read(json);
        } catch (IllegalArgumentException e) {
            assertTrue("names only the key: " + e.getMessage(), json.containsKey(e.getMessage()));
            return;
        }
        fail("accepted: " + json);
    }
}
