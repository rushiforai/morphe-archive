package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.HashMap;
import java.util.Map;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Switches;

/**
 * Don't autoplay previews and clips: while on, each decision hears no (and the observer Never), and Auto-Advance
 * reads as no until you set it; Twitch's setting itself is never written or read differently.
 */
public class AutoplayTest {
    private static final Object ALWAYS = new Object();
    private static final Object NEVER = new Object();
    private static final String OTHER_KEY = "mute_feed_by_default_20.5";

    /** Twitch's settings store as the bridge reads it: what was saved, else the fallback. */
    private final Map<String, Boolean> saved = new HashMap<>();
    private final Object store = new Object();

    @Before
    @After
    public void reset() {
        Switches.reset();
        saved.clear();
    }

    private static Object observed(Object chosen) {
        try (MockedStatic<Autoplay> autoplay = mockStatic(Autoplay.class, CALLS_REAL_METHODS)) {
            autoplay.when(Autoplay::never).thenReturn(NEVER);
            return Autoplay.observed(chosen);
        }
    }

    private boolean read(String key, boolean unset) {
        try (MockedStatic<Autoplay> autoplay = mockStatic(Autoplay.class, CALLS_REAL_METHODS)) {
            autoplay.when(() -> Autoplay.read(any(), anyString(), anyBoolean())).thenAnswer(call -> {
                assertSame(store, call.getArgument(0));
                Boolean value = saved.get(call.<String>getArgument(1));
                return value != null ? value : call.<Boolean>getArgument(2);
            });
            return Autoplay.saved(store, key, unset);
        }
    }

    @Test
    public void offTwitchsChoicesStand() {
        // A choice of the commander's: most users of the first release want previews still.
        assertTrue(Features.DEFAULT_ON[Features.PLAYBACK_FEED_AUTOPLAY]);
        Switches.set(Features.PLAYBACK_FEED_AUTOPLAY, false);
        assertTrue(Autoplay.play(true));
        assertFalse(Autoplay.play(false));
        assertSame(ALWAYS, observed(ALWAYS));
        assertTrue(read(Autoplay.CLIP_AUTO_ADVANCE, true));
        assertFalse(Autoplay.clipOptions(false));
        assertTrue(Autoplay.clipOptions(true));
    }

    @Test
    public void onNothingPlaysByItself() {
        assertFalse(Autoplay.play(true));
        assertSame(NEVER, observed(ALWAYS));
        assertSame(NEVER, observed(NEVER));
        // The clips feed follows Auto-Advance, which reads no while it was never set.
        assertTrue(Autoplay.clipOptions(false));
        assertFalse(read(Autoplay.CLIP_AUTO_ADVANCE, true));
    }

    @Test
    public void autoAdvanceOnceSetIsAsItWasSet() {
        // Set in a clip's menu: shown there and followed as set.
        saved.put(Autoplay.CLIP_AUTO_ADVANCE, true);
        assertTrue(read(Autoplay.CLIP_AUTO_ADVANCE, true));
        saved.put(Autoplay.CLIP_AUTO_ADVANCE, false);
        assertFalse(read(Autoplay.CLIP_AUTO_ADVANCE, true));
    }

    @Test
    public void theStoresOtherYesNosAreReadAsTheyAre() {
        // The Android home's feed reads others in the same method.
        assertTrue(read(OTHER_KEY, true));
        saved.put(OTHER_KEY, false);
        assertFalse(read(OTHER_KEY, true));
    }

    @Test
    public void withoutTwitchsNeverTheChoiceStands() {
        // The bridges' own bodies: the patch fills them in.
        assertSame(ALWAYS, Autoplay.observed(ALWAYS));
        assertTrue(Autoplay.read(store, Autoplay.CLIP_AUTO_ADVANCE, true));
    }

    @Test
    public void aFailureLeavesTwitchsChoice() {
        try (MockedStatic<Autoplay> autoplay = mockStatic(Autoplay.class, CALLS_REAL_METHODS)) {
            autoplay.when(Autoplay::never).thenThrow(new IllegalStateException("no enum"));
            assertSame(ALWAYS, Autoplay.observed(ALWAYS));
        }
        assertTrue(Guard.failed(Features.PLAYBACK_FEED_AUTOPLAY));
        // Turned off, each place decides as Twitch would.
        assertTrue(Autoplay.play(true));
        assertTrue(read(Autoplay.CLIP_AUTO_ADVANCE, true));
        assertFalse(Autoplay.clipOptions(false));
    }

    @Test
    public void aBrokenSwitchLeavesEveryDecisionAsTwitchMadeIt() {
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.PLAYBACK_FEED_AUTOPLAY)).thenThrow(new IllegalStateException("no settings"));
            assertTrue(Autoplay.play(true));
            assertSame(ALWAYS, observed(ALWAYS));
            assertTrue(read(Autoplay.CLIP_AUTO_ADVANCE, true));
            assertFalse(Autoplay.clipOptions(false));
        }
    }
}
