package org.ungoogled.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class MicroGNoticeTest {
    @Test
    public void classifyNoticeCoversMissingHiddenAndVisibleStates() {
        assertEquals(MicroG.NoticeKind.MISSING, MicroG.classifyNotice(false, 0));
        assertEquals(MicroG.NoticeKind.MISSING, MicroG.classifyNotice(false, -1));
        assertEquals(MicroG.NoticeKind.NO_VISIBLE_ACCOUNT, MicroG.classifyNotice(true, 0));
        assertEquals(MicroG.NoticeKind.NONE, MicroG.classifyNotice(true, 1));
        assertEquals(MicroG.NoticeKind.NONE, MicroG.classifyNotice(true, 3));
        // Lookup errors must fail quiet and never nag the user.
        assertEquals(MicroG.NoticeKind.NONE, MicroG.classifyNotice(true, -1));
    }
}
