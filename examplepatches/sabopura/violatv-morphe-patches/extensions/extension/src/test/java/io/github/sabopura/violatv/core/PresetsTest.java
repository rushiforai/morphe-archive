package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import android.content.Context;

import java.lang.reflect.Field;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Quiet watching turns on the features this app was patched with, with its checks, leaves the rest as the viewer set
 * it, changes nothing twice, and Undo puts back only what it changed.
 */
public class PresetsTest {
    private static final int QUIET = Features.PRESET_INTERFACE_QUIET_WATCHING;
    private final Context context = mock(Context.class);
    private Object before;

    /** A ledger with every feature of Quiet watching applied, but [skipped] left out on this Twitch and [missing] not patched. */
    private static Patched patched(int skipped, int missing) {
        StringBuilder applied = new StringBuilder();
        for (int feature : Features.PRESET_FEATURES[QUIET]) {
            if (feature == skipped || feature == missing) continue;
            applied.append(applied.length() == 0 ? "" : ",").append('"').append(Features.KEYS[feature]).append("\":[]");
        }
        String left = skipped < 0 ? "" : "\"" + Features.KEYS[skipped] + "\":\"changed\"";
        return Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{" + applied + "},\"skipped\":{" + left + "}}");
    }

    private static final Patched ALL = patched(-1, -1);
    private static final int SAVE = Features.PRESET_PLAYBACK_SAVE_DATA;
    private static final int MOBILE = Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_MOBILE;

    /** A ledger with every feature of [preset] applied. */
    private static Patched every(int preset) {
        StringBuilder applied = new StringBuilder();
        for (int feature : Features.PRESET_FEATURES[preset]) {
            applied.append(applied.length() == 0 ? "" : ",").append('"').append(Features.KEYS[feature]).append("\":[]");
        }
        return Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{" + applied + "},\"skipped\":{}}");
    }

    @Before
    public void start() throws ReflectiveOperationException {
        Switches.reset();
        Field preferences = Settings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        before = preferences.get(null);
        preferences.set(null, new MemoryPreferences());
    }

    @After
    public void end() throws ReflectiveOperationException {
        Field preferences = Settings.class.getDeclaredField("preferences");
        preferences.setAccessible(true);
        preferences.set(null, before);
        Switches.reset();
    }

    @Test
    public void aFeatureThatWasOffGetsOnlyThePresetsChecks() {
        assertEquals(Features.PRESET_FEATURES[QUIET].length, Presets.features(ALL, QUIET));
        assertFalse(Presets.applied(ALL, QUIET));
        assertFalse(Settings.switched(Features.PLAYBACK_HIDE_BUTTONS));
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        Presets.Change change = Presets.apply(context, ALL, QUIET);
        assertNotNull(change);
        // Hide parts of Home needs a restart, and the tap turned it on.
        assertTrue(change.needsRestart());
        assertTrue(Presets.applied(ALL, QUIET));
        for (int feature : Features.PRESET_FEATURES[QUIET]) assertTrue(Settings.switched(feature));
        // Hide player buttons was off: its full screen column goes, Clip and Cast (ticked by default) stay shown.
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW));
        assertFalse(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        assertFalse(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CAST));
        // Hide parts of Home was off: Stories and recaps go, Continue Watching stays.
        assertTrue(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_EXTRAS));
        assertFalse(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_WATCHED));
        assertNull(Presets.apply(context, ALL, QUIET));
        // Afterwards each switch is the viewer's again.
        Settings.set(context, Features.INTERFACE_HIDE_BITS, false);
        assertFalse(Settings.switched(Features.INTERFACE_HIDE_BITS));
        assertFalse(Presets.applied(ALL, QUIET));
    }

    @Test
    public void aFeatureAlreadyOnKeepsItsChecksAndGainsThePresets() {
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, false);
        Switches.set(Features.INTERFACE_HIDE_HOME_SECTIONS, true);
        Presets.apply(context, ALL, QUIET);
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW));
        assertTrue(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_WATCHED));
        assertTrue(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_EXTRAS));
    }

    @Test
    public void aNamedCheckUntickedWithItsFeatureOnStopsItBeingApplied() {
        Presets.apply(context, ALL, QUIET);
        Settings.tick(context, Features.CHECK_INTERFACE_QUIET_HAPTICS_NOTICES, false);
        assertFalse(Presets.applied(ALL, QUIET));
    }

    @Test
    public void aFeatureLeftOutOrNotPatchedStaysAsItIs() {
        Patched some = patched(Features.PLAYBACK_HIDE_BUTTONS, Features.INTERFACE_HIDE_HOME_SECTIONS);
        assertEquals(Features.PRESET_FEATURES[QUIET].length - 2, Presets.features(some, QUIET));
        Presets.Change change = Presets.apply(context, some, QUIET);
        assertNotNull(change);
        // Neither the switch left out on this Twitch (grey, so it couldn't go back off) nor the one not patched turns on,
        // their checks stay; and as Hide upsells starts on, no switch it turned on needs a restart.
        assertFalse(change.needsRestart());
        assertFalse(Settings.switched(Features.PLAYBACK_HIDE_BUTTONS));
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        assertFalse(Settings.switched(Features.INTERFACE_HIDE_HOME_SECTIONS));
        assertTrue(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_WATCHED));
        assertFalse(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_EXTRAS));
        assertTrue(Settings.switched(Features.INTERFACE_QUIET_HAPTICS));
        // What it can turn on is on, so the row says so and a second tap changes nothing.
        assertTrue(Presets.applied(some, QUIET));
        assertNull(Presets.apply(context, some, QUIET));
        assertFalse(Presets.applied(ALL, QUIET));
    }

    @Test
    public void aPresetWithNoneOfItsFeaturesPatchedHasNothingToTurnOn() {
        Patched none = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{}}");
        assertEquals(0, Presets.features(none, QUIET));
        assertNull(Presets.apply(context, none, QUIET));
        for (int feature : Features.PRESET_FEATURES[QUIET]) assertEquals(Features.DEFAULT_ON[feature], Settings.switched(feature));
    }

    @Test
    public void undoPutsBackOnlyWhatTheTapChanged() {
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        Switches.tick(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW, false);
        Presets.Change change = Presets.apply(context, ALL, QUIET);
        assertFalse(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_WATCHED));
        // Before Undo, a word is typed into a list and a check the tap didn't touch is ticked.
        Settings.keep(context, Features.LIST_CHAT_FILTERS_HIDDEN_WORDS, "spoiler");
        Settings.tick(context, Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE, true);
        change.undo(context);
        assertArrayEquals(new String[] {"spoiler"}, Settings.words(Features.LIST_CHAT_FILTERS_HIDDEN_WORDS));
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE));
        // The check the tap unticked is ticked again.
        assertTrue(Settings.checked(Features.CHECK_INTERFACE_HIDE_HOME_SECTIONS_WATCHED));
        // The switch that was on stays on with its check as it was; the ones the tap turned on go back off.
        assertTrue(Settings.switched(Features.PLAYBACK_HIDE_BUTTONS));
        assertFalse(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_FOLLOW));
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        assertFalse(Settings.switched(Features.INTERFACE_HIDE_HOME_SECTIONS));
        assertFalse(Settings.switched(Features.INTERFACE_QUIET_HAPTICS));
        assertTrue(Settings.checked(Features.CHECK_INTERFACE_QUIET_HAPTICS_TAPS));
        assertFalse(Presets.applied(ALL, QUIET));
    }

    @Test
    public void saveDataSetsTheQualityOnMobileDataWhileItHasItsDefault() {
        Patched all = every(SAVE);
        assertFalse(Presets.applied(all, SAVE));
        Presets.Change change = Presets.apply(context, all, SAVE);
        assertNotNull(change);
        assertEquals("480p", Settings.choice(MOBILE));
        assertEquals(Features.CHOICE_DEFAULT[Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_WIFI], Settings.choice(Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_WIFI));
        // Audio only was off: only when the phone lies face down, not on mobile data.
        assertTrue(Settings.switched(Features.PLAYBACK_AUDIO_ONLY));
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_AUDIO_ONLY_FACE_DOWN));
        assertFalse(Settings.checked(Features.CHECK_PLAYBACK_AUDIO_ONLY_MOBILE));
        assertTrue(Presets.applied(all, SAVE));
        assertNull(Presets.apply(context, all, SAVE));
        change.undo(context);
        assertEquals(Features.CHOICE_DEFAULT[MOBILE], Settings.choice(MOBILE));
        assertFalse(Settings.switched(Features.PLAYBACK_AUDIO_ONLY));
        assertTrue(Settings.checked(Features.CHECK_PLAYBACK_AUDIO_ONLY_MOBILE));
    }

    @Test
    public void aQualityTheViewerPickedStays() {
        Patched all = every(SAVE);
        Settings.choose(context, MOBILE, "360p");
        assertFalse(Presets.applied(all, SAVE));
        Presets.apply(context, all, SAVE);
        assertEquals("360p", Settings.choice(MOBILE));
        assertTrue(Presets.applied(all, SAVE));
    }

    @Test
    public void aFeatureTheTapTurnsOnGetsThePresetsChoice() {
        Patched all = every(SAVE);
        Switches.set(Features.PLAYBACK_DEFAULT_QUALITY, false);
        Settings.choose(context, MOBILE, "720p");
        Presets.Change change = Presets.apply(context, all, SAVE);
        assertTrue(Settings.switched(Features.PLAYBACK_DEFAULT_QUALITY));
        assertEquals("480p", Settings.choice(MOBILE));
        change.undo(context);
        assertFalse(Settings.switched(Features.PLAYBACK_DEFAULT_QUALITY));
        assertEquals("720p", Settings.choice(MOBILE));
    }

    @Test
    public void aChoiceWithItsFeatureLeftOutIsNotCounted() {
        Patched none = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{}}");
        assertTrue(Presets.applied(none, SAVE));
        assertNull(Presets.apply(context, none, SAVE));
        assertEquals(Features.CHOICE_DEFAULT[MOBILE], Settings.choice(MOBILE));
    }

    @Test
    public void theStartsAreOfferedUntilOneIsPickedOrPutOffAndAgainAfterAReset() {
        assertTrue(Presets.offerStarts(context));
        Presets.startsOffered(context);
        assertFalse(Presets.offerStarts(context));
        Settings.reset(context);
        assertTrue(Presets.offerStarts(context));
    }

    @Test
    public void theStartsAreThreeOfThePresets() {
        assertArrayEquals(new int[] {QUIET, SAVE, Features.PRESET_CHAT_ENJOY_CHAT}, Features.START_PRESETS);
        assertEquals(Features.START_PRESETS.length, Features.START_LINE_EN.length);
        assertEquals(Features.START_PRESETS.length, Features.START_LINE_JA.length);
    }
}
