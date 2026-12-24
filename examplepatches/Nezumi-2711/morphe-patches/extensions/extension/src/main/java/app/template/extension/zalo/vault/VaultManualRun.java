package app.template.extension.zalo.vault;

import java.util.ArrayList;
import java.util.List;

/**
 * The one "Back up now" run of this process: what {@link VaultWorker#runNow} has reached, for the dashboard's button
 * and result. Kept in memory only, so a restart ends it.
 */
final class VaultManualRun {
    private VaultManualRun() { }

    /** The run ends after this long, whatever is left. */
    static final long LIMIT = 60 * 60_000L;
    /** A download older than this no longer keeps the run going, and is asked for again when a run starts. */
    static final long STUCK = 2 * 60_000L;

    /** What a run left behind. */
    static final class Outcome {
        long failed;
        long waiting;
        /** Found out in this run to have expired on Zalo's side: nothing left to back up, so not a failure. */
        long lost;
        boolean messagesFailed;
        boolean scanFailed;
        /** The queue could not be read. */
        boolean unknown;
    }

    private static volatile long startedAt;
    private static volatile int left;
    private static volatile boolean jobsDone;
    private static volatile boolean scanFailed;
    private static volatile boolean messagesFailed;
    private static volatile Outcome outcome;
    /** Skipped and lost rows when the run started; -1 when unknown. */
    static volatile long skippedBefore;
    static volatile long lostBefore;

    /** False while a run goes on. */
    static synchronized boolean begin(long now) {
        if (running()) return false;
        left = 0;
        jobsDone = scanFailed = messagesFailed = false;
        outcome = null;
        skippedBefore = lostBefore = -1;
        startedAt = now;
        return true;
    }

    static boolean running() {
        long started = startedAt;
        // The worker ends the run at the limit; the extra minute only covers a worker that is stuck.
        return started != 0 && System.currentTimeMillis() - started < LIMIT + 60_000L;
    }

    static long startedAt() {
        return startedAt;
    }

    /** Files still on their way. */
    static int left() {
        return left;
    }

    static void left(int count) {
        left = count;
    }

    /** The scan and the message backup of the run started at {@code run} are over; ignored when that run hit the limit. */
    static synchronized void jobsDone(long run, boolean scanFailed, boolean messagesFailed) {
        if (run != startedAt) return;
        VaultManualRun.scanFailed = scanFailed;
        VaultManualRun.messagesFailed = messagesFailed;
        jobsDone = true;
    }

    static boolean jobsDone() {
        return jobsDone;
    }

    static boolean scanFailed() {
        // Not done at the limit: not finished.
        return !jobsDone || scanFailed;
    }

    static boolean messagesFailed() {
        return !jobsDone || messagesFailed;
    }

    static synchronized void end(Outcome result) {
        outcome = result;
        startedAt = 0;
        left = 0;
    }

    /** Of the last run; null while one goes on or before the first. */
    static Outcome outcome() {
        return outcome;
    }

    /** Whether this unfinished row keeps the run going: uploading, or able to move now. */
    static boolean active(VaultStore.Item item, boolean inFlight, boolean online, boolean wifi, boolean wifiOnly, long now) {
        if (inFlight) return true;
        if (item.nextTry > now || !online || VaultWorker.waitsForWifi(item, wifi, wifiOnly, now)) return false;
        return item.state == VaultStore.READY || item.state == VaultStore.PENDING
            || item.state == VaultStore.DOWNLOADING && now - item.downloadStarted < STUCK;
    }

    /** {@code active} is the number of active rows, -1 when they could not be counted. */
    static boolean finished(boolean jobsDone, int active, long startedAt, long now) {
        return now - startedAt >= LIMIT || jobsDone && active == 0;
    }

    static String resultText(Outcome outcome, boolean vi) {
        if (outcome.unknown) return vi ? "Không kiểm tra được kết quả sao lưu" : "Could not check the backup result";
        List<String> parts = new ArrayList<>();
        if (outcome.failed > 0) {
            parts.add(VaultStatus.number(outcome.failed, vi) + (vi ? " tệp bị lỗi" : outcome.failed == 1 ? " file failed" : " files failed"));
        }
        if (outcome.waiting > 0) {
            parts.add(VaultStatus.number(outcome.waiting, vi)
                + (vi ? " tệp còn đang chờ" : outcome.waiting == 1 ? " file still waiting" : " files still waiting"));
        }
        if (outcome.messagesFailed) parts.add(vi ? "tin nhắn chưa sao lưu xong" : "messages not finished");
        if (outcome.scanFailed) parts.add(vi ? "chưa quét hết tệp bị sót" : "missed-file scan not finished");
        String done = !parts.isEmpty() ? null : vi ? "Đã sao lưu xong" : "Backup finished";
        if (done != null && outcome.lost == 0) return done;
        if (outcome.lost > 0) {
            parts.add(VaultStatus.number(outcome.lost, vi)
                + (vi ? " tệp đã hết hạn trên Zalo" : outcome.lost == 1 ? " file had expired on Zalo" : " files had expired on Zalo"));
        }
        if (done != null) return done + ": " + parts.get(0);
        return (vi ? "Sao lưu chưa xong: " : "Backup not finished: ") + String.join(", ", parts);
    }
}
