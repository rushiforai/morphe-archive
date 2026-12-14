/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.instagram;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InstagramWave5ExclusiveTest {

    @Before
    public void setUp() {
        InstagramSettings.clearTestState();
        InstagramSignatureExclusiveEngine.clearTestState();
    }

    @After
    public void tearDown() {
        InstagramSettings.clearTestState();
        InstagramSignatureExclusiveEngine.clearTestState();
    }

    private void enable(InstagramPatchFeature f) {
        InstagramSettings.markApplied(f.id);
        InstagramSettings.setFeatureEnabled(f, true);
    }

    @Test
    public void testFlipToHideThresholdAndCircadianRamp() {
        assertTrue(InstagramSignatureExclusiveEngine.isFaceDownReading(-9.4f));
        assertFalse(InstagramSignatureExclusiveEngine.isFaceDownReading(9.6f));
        assertEquals(0, InstagramSignatureExclusiveEngine.computeCircadianWarmAlphaPercent(14));
        assertEquals(10, InstagramSignatureExclusiveEngine.computeCircadianWarmAlphaPercent(21));
        assertEquals(24, InstagramSignatureExclusiveEngine.computeCircadianWarmAlphaPercent(23));
        assertEquals(38, InstagramSignatureExclusiveEngine.computeCircadianWarmAlphaPercent(2));
    }

    @Test
    public void testOfflineDmContactCrmNotes() {
        InstagramSignatureExclusiveEngine.setContactNote(null, "minh_design", "VIP", "Paid 500k deposit");
        assertEquals("[VIP] Paid 500k deposit", InstagramSignatureExclusiveEngine.getContactNote(null, "@minh_design"));
        assertEquals(1, InstagramSignatureExclusiveEngine.getContactNotesCount(null));
    }

    @Test
    public void testMediaForensicCdnObserverCapturesCleanUrls() {
        enable(InstagramPatchFeature.MEDIA_FORENSIC_QUOTE_INSPECTOR);
        InstagramHooks.filterTigonUrl("https://scontent-sin6-1.cdninstagram.com/v/t51.2885-15/video.mp4?igsh=abc123&oh=xyz");
        List<InstagramSignatureExclusiveEngine.MediaObservation> list = InstagramSignatureExclusiveEngine.getObservedMedia();
        assertEquals(1, list.size());
        assertEquals("Video/Reels", list.get(0).mediaKind);
        assertEquals("scontent-sin6-1.cdninstagram.com", list.get(0).host);
        assertFalse(list.get(0).cleanUrl.contains("igsh="));
    }

    @Test
    public void testRecalledDmSqliteGuardAndInlineTimeBadge() {
        assertTrue(InstagramRecalledDmKeeper.shouldPreserveSingleMessageDelete("messages", "message_id = ?"));
        assertTrue(InstagramRecalledDmKeeper.shouldPreserveSingleMessageDelete("direct_messages", "item_id = ? AND thread_id = ?"));
        assertFalse(InstagramRecalledDmKeeper.shouldPreserveSingleMessageDelete("messages", "thread_id = ?"));
        assertFalse(InstagramRecalledDmKeeper.shouldPreserveSingleMessageDelete("threads", "thread_id = ?"));

        InstagramRecalledDmKeeper.markMessageRecalled("Meet at 7pm", 1734134400000L);
        assertTrue(InstagramRecalledDmKeeper.getRecalledTimestamp("Meet at 7pm") > 0L);
        String badgeVi = InstagramRecalledDmKeeper.formatRecallBadge(1734134400000L, true);
        String badgeEn = InstagramRecalledDmKeeper.formatRecallBadge(1734134400000L, false);
        assertTrue(badgeVi.contains("Đã thu hồi • "));
        assertTrue(badgeEn.contains("Recalled • "));
    }
}
