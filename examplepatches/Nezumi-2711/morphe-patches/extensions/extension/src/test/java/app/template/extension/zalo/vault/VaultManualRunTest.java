package app.template.extension.zalo.vault;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VaultManualRunTest {
    private static final long HOUR = 3_600_000;
    private static final long NOW = 1_000 * HOUR;

    private static VaultStore.Item item(String gid, int state) {
        VaultStore.Item item = new VaultStore.Item();
        item.owner = "1";
        item.gid = gid;
        item.state = state;
        item.enqueued = NOW - HOUR;
        item.downloadStarted = state == VaultStore.DOWNLOADING ? NOW - 60_000 : 0;
        return item;
    }

    private static List<VaultStore.Item> select(List<VaultStore.Item> rows) {
        return VaultWorker.select(rows, Collections.emptySet(), true, false, NOW);
    }

    @Test
    public void rowsThatCannotMoveDoNotHoldBackTheRest() {
        List<VaultStore.Item> rows = new ArrayList<>();
        for (int index = 0; index < 60; index++) rows.add(item("d" + index, VaultStore.DOWNLOADING));
        VaultStore.Item later = item("later", VaultStore.READY);
        later.nextTry = NOW + HOUR;
        VaultStore.Item uploading = item("up", VaultStore.READY);
        VaultStore.Item ready = item("ready", VaultStore.READY);
        Collections.addAll(rows, later, uploading, ready, item("pending", VaultStore.PENDING));
        // Zalo is full: the ready row goes, the pending one waits.
        assertEquals(Collections.singletonList(ready),
            VaultWorker.select(rows, Collections.singleton(uploading.key()), true, false, NOW));
    }

    @Test
    public void wifiOnlyRowsAreLeftOut() {
        VaultStore.Item old = item("old", VaultStore.READY);
        old.enqueued = NOW - 73 * HOUR;
        List<VaultStore.Item> rows = new ArrayList<>();
        Collections.addAll(rows, item("new", VaultStore.READY), old);
        assertEquals(Collections.singletonList(old), VaultWorker.select(rows, Collections.emptySet(), false, true, NOW));
    }

    @Test
    public void batchAndDownloadsAreBounded() {
        List<VaultStore.Item> rows = new ArrayList<>();
        for (int index = 0; index < 70; index++) rows.add(item("p" + index, VaultStore.PENDING));
        assertEquals(rows.subList(0, 50), select(rows));
        for (int index = 0; index < 30; index++) rows.add(item("d" + index, VaultStore.DOWNLOADING));
        assertEquals(rows.subList(0, 20), select(rows));
        // Timed-out downloads no longer count, and are looked at again.
        for (VaultStore.Item row : rows.subList(70, 100)) row.downloadStarted = NOW - HOUR;
        assertEquals(rows.subList(0, 50), select(rows));
    }

    private static boolean active(VaultStore.Item item, boolean online, boolean wifi) {
        return VaultManualRun.active(item, false, online, wifi, true, NOW);
    }

    @Test
    public void activeRowsAreTheOnesThatCanMoveNow() {
        assertTrue(active(item("a", VaultStore.PENDING), true, true));
        assertTrue(active(item("a", VaultStore.READY), true, true));
        VaultStore.Item download = item("a", VaultStore.DOWNLOADING);
        assertTrue(active(download, true, true));
        download.downloadStarted = NOW - 3 * 60_000;
        assertFalse(active(download, true, true));
        assertFalse(active(item("a", VaultStore.READY), false, true));
        assertFalse(active(item("a", VaultStore.READY), true, false));
        VaultStore.Item later = item("a", VaultStore.PENDING);
        later.nextTry = NOW + 1;
        assertFalse(active(later, true, true));
        assertTrue(VaultManualRun.active(later, true, false, false, true, NOW));
    }

    @Test
    public void endsWhenJobsAndRowsAreDoneOrAfterAnHour() {
        assertFalse(VaultManualRun.finished(false, 0, NOW, NOW));
        assertFalse(VaultManualRun.finished(true, 1, NOW, NOW));
        assertFalse(VaultManualRun.finished(true, -1, NOW, NOW));
        assertTrue(VaultManualRun.finished(true, 0, NOW, NOW));
        assertTrue(VaultManualRun.finished(false, 5, NOW - HOUR, NOW));
    }

    @Test
    public void resultSaysWhatIsLeft() {
        VaultManualRun.Outcome outcome = new VaultManualRun.Outcome();
        assertEquals("Backup finished", VaultManualRun.resultText(outcome, false));
        assertEquals("Đã sao lưu xong", VaultManualRun.resultText(outcome, true));
        outcome.lost = 12;
        assertEquals("Backup finished: 12 files had expired on Zalo", VaultManualRun.resultText(outcome, false));
        assertEquals("Đã sao lưu xong: 12 tệp đã hết hạn trên Zalo", VaultManualRun.resultText(outcome, true));
        outcome.failed = 1;
        assertEquals("Backup not finished: 1 file failed, 12 files had expired on Zalo", VaultManualRun.resultText(outcome, false));
        outcome.lost = outcome.failed = 0;
        outcome.messagesFailed = true;
        assertEquals("Backup not finished: messages not finished", VaultManualRun.resultText(outcome, false));
        outcome.failed = 1;
        outcome.waiting = 2;
        assertEquals("Backup not finished: 1 file failed, 2 files still waiting, messages not finished",
            VaultManualRun.resultText(outcome, false));
        assertEquals("Sao lưu chưa xong: 1 tệp bị lỗi, 2 tệp còn đang chờ, tin nhắn chưa sao lưu xong",
            VaultManualRun.resultText(outcome, true));
    }
}
