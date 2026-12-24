/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import java.util.Collections;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResearchLabTest {
    @Test public void appliedDependenciesAreRequiredTogether() {
        HashSet<String> ids = new HashSet<>();
        assertFalse(LabRequirements.supports("lab901_only_marked", ids));
        ids.add("compact-inbox-layout");
        assertTrue(LabRequirements.supports("lab901_mark_rows", ids));
        assertFalse(LabRequirements.supports("lab901_only_marked", ids));
        ids.add("inbox-filter-chips");
        assertTrue(LabRequirements.supports("lab901_only_marked", ids));
        assertFalse(LabRequirements.supports("lab901_unknown", ids));
        assertFalse(LabRequirements.supports("lab901_watch_audio", Collections.singleton("call-recording")));
    }
    @Test public void midnightAndMeteredFallback() {
        assertTrue(LocalPolicy.hours(22, 22, 7));
        assertTrue(LocalPolicy.hours(6, 22, 7));
        assertFalse(LocalPolicy.hours(7, 22, 7));
        assertFalse(LocalPolicy.hours(8, 8, 8));
        assertEquals("original", LocalPolicy.qualityFor(true, true, false));
        assertEquals("default", LocalPolicy.qualityFor(true, false, false));
        assertEquals("default", LocalPolicy.qualityFor(true, true, true));
        assertNull(LocalPolicy.qualityFor(false, false, false));
    }
    @Test public void delayedSendExpiresAndDoesNotCaptureCommands() {
        assertFalse(ComposerTools.eligible("/txt hello"));
        assertFalse(ComposerTools.eligible("/hen 5 hello"));
        assertFalse(ComposerTools.due(99, 100));
        assertTrue(ComposerTools.due(100, 100));
        assertFalse(ComposerTools.due(1301, 100));
        assertEquals("hello", ConversationTools.payload("/txt hello"));
        assertNull(ConversationTools.payload("😀".repeat(999)));
        assertNotNull(ConversationTools.payload("😀".repeat(1000)));
    }
    @Test public void localIdsAreScopedAndUnknownFlagsUnchanged() {
        assertNotEquals(ConversationTools.token("a", "bc"), ConversationTools.token("ab", "c"));
        assertNull(ConversationTools.token("0", "a"));
        assertEquals(7, Studio.setting("unknown", 7, true));
        assertEquals(7, Studio.setting("contacttab@max_speed_dial", 7, false));
        assertEquals(50, Studio.setting("contacttab@max_speed_dial", 7, true));
        assertEquals(80, Studio.setting("contacttab@max_speed_dial", 80, true));
    }
}
