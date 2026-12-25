package me.toidicakhia.extension.tdtu.m3e;

import static me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class TabHistoryTest {
    @Test
    void backRetracesMenusWithoutReplayingReselectionsOrLooping() {
        TabHistory history = new TabHistory();
        history.visit(TAB_TODAY, TAB_SCHEDULE, false);
        history.visit(TAB_SCHEDULE, TAB_ME, false);
        history.visit(TAB_ME, TAB_ME, false);
        assertFalse(history.fromShortcut());
        assertEquals(TAB_SCHEDULE, history.pop());
        assertEquals(TAB_TODAY, history.pop());
        assertFalse(history.canPop());
    }

    @Test
    void shortcutsSkipTheIntermediateMenuAndPreserveEarlierVisits() {
        TabHistory history = new TabHistory();
        history.visit(TAB_TODAY, TAB_ME, true);
        assertTrue(history.fromShortcut());
        assertEquals(TAB_TODAY, history.pop());
        assertFalse(history.canPop());
        history.visit(TAB_TODAY, TAB_ME, false);
        history.visit(TAB_ME, TAB_NOTICES, false);
        history.visit(TAB_NOTICES, TAB_ME, true);
        assertEquals(TAB_NOTICES, history.pop());
        assertFalse(history.fromShortcut());
        assertEquals(TAB_ME, history.pop());
        assertEquals(TAB_TODAY, history.pop());
    }

    @Test
    void explicitHomeResetsHistoryAndTabRevisitsDoNotCycle() {
        TabHistory history = new TabHistory();
        history.visit(TAB_TODAY, TAB_NOTICES, false);
        history.visit(TAB_NOTICES, TAB_SCHEDULE, false);
        history.visit(TAB_SCHEDULE, TAB_NOTICES, false);
        assertEquals(TAB_SCHEDULE, history.pop());
        assertEquals(TAB_TODAY, history.pop());
        history.visit(TAB_TODAY, TAB_ME, true);
        history.visit(TAB_ME, TAB_TODAY, false);
        assertFalse(history.canPop());
        assertFalse(history.fromShortcut());
    }
}
