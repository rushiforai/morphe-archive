package app.template.extension.zalo.vault;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import app.template.extension.zalo.vault.VaultStatus.State;

public class VaultStatusTest {
    private static final long HOUR = 3_600_000;
    private static final long NOW = 1_000 * HOUR;

    private static VaultStatus healthy() {
        VaultStatus status = new VaultStatus();
        status.setUp = status.online = status.wifi = status.wifiOnly = status.messagesOn = true;
        status.messagesAt = NOW - HOUR / 2;
        return status;
    }

    @Test
    public void errorLastsUntilABackupWorks() {
        VaultStatus status = healthy();
        status.error = "timeout";
        status.errorAt = NOW - HOUR / 4;
        assertEquals(State.ERROR, status.state(NOW));
        status.messagesAt = NOW;
        assertEquals(State.OK, status.state(NOW));
        // Files still cannot be uploaded, whatever messages do.
        status.pending = 1;
        assertEquals(State.ERROR, status.state(NOW));
        status.lastUpload = NOW;
        assertEquals(State.PENDING, status.state(NOW));
    }

    @Test
    public void networkMattersOnlyWithSomethingToDo() {
        VaultStatus status = healthy();
        status.wifi = false;
        assertEquals(State.OK, status.state(NOW));
        status.messagesAt = NOW - 2 * HOUR;
        assertEquals(State.WAITING_FOR_WIFI, status.state(NOW));
        status.wifiOnly = false;
        assertEquals(State.OK, status.state(NOW));
        status.online = false;
        assertEquals(State.OFFLINE, status.state(NOW));
    }

    @Test
    public void tellsWhenMessagesAreLate() {
        VaultStatus status = healthy();
        status.messagesAt = NOW - 25 * HOUR;
        assertEquals(State.OVERDUE, status.state(NOW));
        status.messagesAt = 0;
        assertEquals(State.FIRST_RUN, status.state(NOW));
        status.messagesRunning = true;
        assertEquals(State.WORKING, status.state(NOW));
        status.messagesRunning = status.messagesOn = false;
        assertEquals(State.OK, status.state(NOW));
    }

    @Test
    public void setupProblemsComeFirst() {
        VaultStatus status = new VaultStatus();
        assertEquals(State.NOT_SET_UP, status.state(NOW));
        status.broken = true;
        assertEquals(State.INCOMPATIBLE, status.state(NOW));
    }

    @Test
    public void saysWhatAFileWaitsFor() {
        VaultStore.Item item = new VaultStore.Item();
        assertEquals(VaultStatus.Waiting.ZALO, VaultStatus.waitingFor(item, false, NOW));
        assertEquals(VaultStatus.Waiting.NETWORK, VaultStatus.waitingFor(item, true, NOW));
        item.state = VaultStore.READY;
        assertEquals(VaultStatus.Waiting.UPLOAD, VaultStatus.waitingFor(item, false, NOW));
        item.nextTry = NOW + HOUR;
        item.attempts = 1;
        assertEquals(VaultStatus.Waiting.RETRY, VaultStatus.waitingFor(item, true, NOW));
    }

    @Test
    public void wifiOnlyHoldsFilesForDays() {
        VaultStore.Item item = new VaultStore.Item();
        item.enqueued = NOW - HOUR;
        assertEquals(true, VaultWorker.waitsForWifi(item, false, true, NOW));
        assertEquals(false, VaultWorker.waitsForWifi(item, true, true, NOW));
        assertEquals(false, VaultWorker.waitsForWifi(item, false, false, NOW));
        item.enqueued = NOW - 73 * HOUR;
        assertEquals(false, VaultWorker.waitsForWifi(item, false, true, NOW));
    }
}
