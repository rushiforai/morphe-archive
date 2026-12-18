/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.extras;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;
import java.util.List;

import app.zaxor.extension.zalo.call.ZaloCallAutomation;
import app.zaxor.extension.zalo.chat.ZaloScheduledMessages;
import app.zaxor.extension.zalo.media.ZaloMediaAutoPurge;
import app.zaxor.extension.zalo.passcode.ZaloHiddenChatShield;
import app.zaxor.extension.zalo.voice.ZaloVoiceDspStudio;

public class Zalo65WaveEnginesTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void scheduledMessagesQueueHandlesOnceDailyAndCancel() {
        long now = 1_700_000_000_000L;
        java.util.List<ZaloScheduledMessages.Entry> list = new java.util.ArrayList<>();
        list.add(new ZaloScheduledMessages.Entry("m1", "u1", "An", "Chuc mung", now - 1000L, ZaloScheduledMessages.REPEAT_ONCE, ZaloScheduledMessages.STATUS_PENDING));
        list.add(new ZaloScheduledMessages.Entry("m2", "u2", "Binh", "Hop 9h", now - 500L, ZaloScheduledMessages.REPEAT_DAILY, ZaloScheduledMessages.STATUS_PENDING));
        list.add(new ZaloScheduledMessages.Entry("m3", "u3", "Chi", "Sinh nhat", now + 60_000L, ZaloScheduledMessages.REPEAT_YEARLY, ZaloScheduledMessages.STATUS_PENDING));

        List<ZaloScheduledMessages.Entry> due = ZaloScheduledMessages.dueEntries(list, now);
        assertEquals(2, due.size());

        String serialized = ZaloScheduledMessages.serializeQueue(list);
        assertTrue(serialized.contains("\"id\":\"m1\""));
        assertTrue(serialized.contains("\"repeatMode\":\"DAILY\""));
    }

    @Test
    public void callAutomationEnforcesWhitelistAndCsvRoundTrip() {
        assertTrue(ZaloCallAutomation.shouldAutoRecordContact("", false, "123"));
        assertFalse(ZaloCallAutomation.shouldAutoRecordContact("100, 200", true, "300"));
        assertTrue(ZaloCallAutomation.shouldAutoRecordContact("100, 200", true, "200"));
        assertEquals(2, ZaloCallAutomation.parseUidSet(" 100 , 200 , ").size());
    }

    @Test
    public void voiceDspAppliesNoiseGateAndSoftKneeLimiter() {
        short[] samples = new short[] { 10, -20, 4000, 25000, -25000 };
        ZaloVoiceDspStudio.processPcm16(samples, 2.5f, -45.0f);
        assertEquals(0, samples[0]);
        assertEquals(0, samples[1]);
        assertEquals(10000, samples[2]);
        assertTrue("Peak must be soft-limited below 32767", samples[3] > 29000 && samples[3] < 32767);
        assertTrue("Negative peak must be soft-limited above -32767", samples[4] < -29000 && samples[4] > -32767);
    }

    @Test
    public void mediaAutoPurgeDeletesOldFilesAndProtectsVaults() throws Exception {
        File root = tmp.newFolder("zalo_media");
        File oldCache = new File(root, "old_video.mp4");
        File freshCache = new File(root, "fresh_photo.jpg");
        File vaultFile = new File(root, "secret.kxv");
        for (File f : new File[] { oldCache, freshCache, vaultFile }) {
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(new byte[128]);
            }
        }
        long now = System.currentTimeMillis();
        oldCache.setLastModified(now - (45L * 86_400_000L));
        vaultFile.setLastModified(now - (45L * 86_400_000L));
        freshCache.setLastModified(now - (2L * 86_400_000L));

        ZaloMediaAutoPurge.PurgeReport dry = ZaloMediaAutoPurge.scanOrPurge(root, 30, now, true);
        assertEquals(1, dry.filesMatched);
        assertEquals(0, dry.filesDeleted);
        assertEquals(128L, dry.bytesReclaimed);
        assertTrue(oldCache.exists());

        ZaloMediaAutoPurge.PurgeReport real = ZaloMediaAutoPurge.scanOrPurge(root, 30, now, false);
        assertEquals(1, real.filesDeleted);
        assertFalse(oldCache.exists());
        assertTrue(freshCache.exists());
        assertTrue(vaultFile.exists());
    }

    @Test
    public void hiddenChatShieldFiltersSearchUnlessRevealed() {
        List<String> input = Arrays.asList("u1", "u2", "u3");
        List<String> filtered = ZaloHiddenChatShield.filterSearchUids(input, "u2,u9", true, false);
        assertEquals(Arrays.asList("u1", "u3"), filtered);
        assertEquals(input, ZaloHiddenChatShield.filterSearchUids(input, "u2,u9", true, true));
        assertTrue(ZaloHiddenChatShield.shouldHideFromSearch("u2", true, false, "u2"));
        assertFalse(ZaloHiddenChatShield.shouldHideFromSearch("u2", false, false, "u2"));
    }
}
