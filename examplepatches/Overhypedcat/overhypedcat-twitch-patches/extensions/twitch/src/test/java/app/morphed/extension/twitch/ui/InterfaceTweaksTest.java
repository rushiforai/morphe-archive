package app.morphed.extension.twitch.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Set;

/** What a walk of a screen makes of its test ids, and the debug dump of them. */
public class InterfaceTweaksTest {
    @Test
    public void aWalkFindsTheTabHomeAStreamAndWhatStillShows() {
        InterfaceTweaks.Found found = new InterfaceTweaks.Found(Set.of("chat-top-of-chat"));
        found.saw("feed-tabs-bar", null, true);
        found.saw("chat-top-of-chat", null, false); // (not shown: it doesn't count)
        assertTrue(found.tabs);
        assertFalse(found.stream);
        assertNull(found.stillShown);
        found.saw("theatre-portrait-layout", null, true);
        found.saw("chat-top-of-chat", null, true);
        assertTrue(found.stream);
        assertEquals("chat-top-of-chat", found.stillShown);
    }

    @Test
    public void dumpLinesShowDepthPlaceSizeAndHidden() {
        assertEquals("chat-area 0,1011 1080x1287", InterfaceTweaks.dumpLine("chat-area", 0, 0, 1011, 1080, 1287, true));
        assertEquals("    gift-button 10,20 30x40 hidden",
                InterfaceTweaks.dumpLine("gift-button", 2, 10, 20, 30, 40, false));
        // (deep trees indented no further than 40 levels)
        assertEquals(80 + "x 0,0 1x1".length(), InterfaceTweaks.dumpLine("x", 99, 0, 0, 1, 1, true).length());
    }

    @Test
    public void noFingerCountsAsDownBeforeAnyTouch() {
        assertFalse(InterfaceTweaks.fingerOn(0));
    }

    @Test
    public void aProblemClearsOnlyWhenItsCauseIsGone() {
        InterfacePrelude.report(InterfaceTweaks.STILL_SHOWN + "chat-top-of-chat: its hiding didn't take");
        InterfacePrelude.cleared("Home's");
        assertTrue(InterfacePrelude.problem().startsWith(InterfaceTweaks.STILL_SHOWN));
        InterfacePrelude.cleared(InterfaceTweaks.STILL_SHOWN);
        assertNull(InterfacePrelude.problem());
    }

    @Test
    public void whatStillShowsClearsOnlyOnItsOwnScreenWithoutIt() {
        InterfaceTweaks.Found settings = new InterfaceTweaks.Found(Set.of("chat-top-of-chat"));
        assertFalse("a screen with no test ids", InterfaceTweaks.clears(settings, true));
        InterfaceTweaks.Found home = new InterfaceTweaks.Found(Set.of("chat-top-of-chat"));
        home.saw("feed-tabs-bar", null, true);
        assertFalse("Home, for a stream's element", InterfaceTweaks.clears(home, true));
        assertTrue("Home, for Home's", InterfaceTweaks.clears(home, false));
        InterfaceTweaks.Found stream = new InterfaceTweaks.Found(Set.of("chat-top-of-chat"));
        stream.saw("theatre-portrait-layout", null, true);
        assertTrue(InterfaceTweaks.clears(stream, true));
        stream.saw("chat-top-of-chat", null, true);
        assertFalse("still there", InterfaceTweaks.clears(stream, true));
    }

    @Test
    public void theTapWaitsForHomeToComeToTheFrontWithinAMinute() {
        // Settings over Home since the start: not over until a minute
        assertFalse(InterfaceTweaks.followOver(40_000, 0, -1));
        assertTrue(InterfaceTweaks.followOver(61_000, 0, -1));
        // in front from 30 s: 15 s from there
        assertFalse(InterfaceTweaks.followOver(44_000, 0, 30_000));
        assertTrue(InterfaceTweaks.followOver(46_000, 0, 30_000));
    }
}
