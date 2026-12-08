package app.template.extension.zalo.call;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import app.template.extension.zalo.call.RecordingProgress.Job;
import app.template.extension.zalo.call.RecordingProgress.Result;
import app.template.extension.zalo.call.RecordingProgress.Severity;
import app.template.extension.zalo.call.RecordingProgress.State;
import app.template.extension.zalo.call.RecordingProgress.Step;

public class RecordingProgressTest {
    private static final Object SAVED = new Object();

    @Test
    public void stepsFollowTheCallTypeAndAutoSend() {
        RecordingProgress board = new RecordingProgress();
        assertArrayEquals(new Step[] { Step.FINISH_AUDIO, Step.ENCODE, Step.SAVE },
            board.begin(false, "A", 5000, false).steps());
        assertArrayEquals(new Step[] { Step.FINISH_VIDEO, Step.ENCODE, Step.MUX, Step.SAVE, Step.SEND },
            board.begin(true, "A", 5000, true).steps());
    }

    @Test
    public void voiceRecordingSavedWithoutSendingEndsOk() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(false, "Minh Anh", 5000, false);
        job.start(Step.FINISH_AUDIO);
        job.start(Step.ENCODE);
        job.progress(Step.ENCODE, 0.5);
        assertEquals(50, job.stepPercent(1));
        assertEquals((100 + 50) / 3, job.percent());
        assertEquals(Severity.RUNNING, job.severity());
        job.folder("Music/ZaloRecordings");
        job.start(Step.SAVE);
        job.saved("Minh_Anh_out_1.m4a", "Music/ZaloRecordings", SAVED, false);
        assertEquals(Result.SAVED, job.result());
        assertEquals(Severity.OK, job.severity());
        assertEquals(State.DONE, job.state(2));
        assertEquals(100, job.percent());
        assertTrue(job.hasFile());
    }

    @Test
    public void progressNotifiesOnlyWhenTheWholePercentChanges() {
        RecordingProgress board = new RecordingProgress();
        List<Boolean> events = new ArrayList<>();
        Job job = board.begin(false, "A", 5000, false);
        board.setListener(events::add);
        job.start(Step.ENCODE);
        events.clear();
        job.progress(Step.ENCODE, 0.101);
        job.progress(Step.ENCODE, 0.105);
        job.progress(Step.ENCODE, 0.2);
        assertEquals(2, events.size());
        assertFalse(events.get(0));
    }

    @Test
    public void skippedStepsAreMarkedWhenALaterStepStarts() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(true, "A", 5000, false);
        job.start(Step.FINISH_VIDEO);
        job.start(Step.SAVE); // no audio: encode and mux never ran
        assertEquals(State.DONE, job.state(0));
        assertEquals(State.SKIPPED, job.state(1));
        assertEquals(State.SKIPPED, job.state(2));
        assertEquals(State.ACTIVE, job.state(3));
    }

    @Test
    public void lostVideoIsAWarningThatStays() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(true, "A", 5000, true);
        job.start(Step.MUX);
        job.warn(Step.MUX);
        job.start(Step.SAVE);
        job.saved("a.m4a", "Music/ZaloRecordings", SAVED, false);
        job.start(Step.SEND);
        job.sent(false);
        assertTrue(job.videoLost());
        assertEquals(State.WARNED, job.state(2));
        assertEquals(Result.SENT, job.result());
        assertEquals(Severity.WARNING, job.severity());
        assertEquals(-1, RecordingProgress.autoDismissMs(board.jobs()));
    }

    @Test
    public void sendFailureIsAnErrorAndALaterResendStillCounts() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(false, "A", 5000, true);
        job.saved("a.m4a", "Music/ZaloRecordings", SAVED, false);
        assertNull(job.result());
        job.start(Step.SEND);
        job.sendFailed();
        assertEquals(Severity.ERROR, job.severity());
        assertEquals(State.FAILED, job.state(3));
        assertTrue(job.hasFile());
        job.sent(false);
        assertEquals(Severity.OK, job.severity());
        assertEquals(State.DONE, job.state(3));
    }

    @Test
    public void deletedAfterSendHasNoFileLeft() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(false, "A", 5000, true);
        job.saved("a.m4a", "Music/ZaloRecordings", SAVED, false);
        job.start(Step.SEND);
        job.sent(true);
        assertEquals(Result.SENT_DELETED, job.result());
        assertFalse(job.hasFile());
        job.markDeleteFailed();
        assertEquals(Result.SENT, job.result());
        assertEquals(Severity.WARNING, job.severity());
    }

    @Test
    public void saveFailureMarksTheRunningStepAndKeepsThePath() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(false, "A", 5000, true);
        job.start(Step.SAVE);
        job.saveFailed("/cache/rec.wav");
        assertEquals(Result.SAVE_FAILED, job.result());
        assertEquals(State.FAILED, job.state(2));
        assertEquals(State.SKIPPED, job.state(3));
        assertEquals("/cache/rec.wav", job.keptPath());
        assertFalse(job.hasFile());
    }

    @Test
    public void dismissDelaysFollowTheOutcome() {
        RecordingProgress board = new RecordingProgress();
        Job short1 = board.begin(false, "A", 1000, false);
        assertEquals(-1, RecordingProgress.autoDismissMs(board.jobs()));
        short1.dropped();
        assertEquals(Severity.DROPPED, RecordingProgress.summary(board.jobs()));
        assertEquals(RecordingProgress.DROPPED_DISMISS_MS, RecordingProgress.autoDismissMs(board.jobs()));

        Job ok = board.begin(false, "A", 9000, false);
        assertEquals(1, board.jobs().size()); // the settled drop made room
        ok.saved("a.m4a", "Music/ZaloRecordings", SAVED, false);
        assertEquals(RecordingProgress.SUCCESS_DISMISS_MS, RecordingProgress.autoDismissMs(board.jobs()));
    }

    @Test
    public void problemsStayWhenANewRecordingStarts() {
        RecordingProgress board = new RecordingProgress();
        Job failed = board.begin(false, "A", 5000, false);
        failed.saveFailed(null);
        Job next = board.begin(true, "A", 5000, false);
        assertEquals(2, board.jobs().size());
        assertEquals(1, RecordingProgress.running(board.jobs()));
        assertEquals(Severity.RUNNING, RecordingProgress.summary(board.jobs()));
        assertEquals(next.percent(), RecordingProgress.overallPercent(board.jobs()));
        next.saved("b.mp4", "Movies/ZaloRecordings", SAVED, false);
        assertEquals(Severity.ERROR, RecordingProgress.summary(board.jobs()));
        board.clearFinished();
        assertTrue(board.jobs().isEmpty());
    }

    @Test
    public void skippedSendIsAWarningWithItsReason() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(false, "", 5000, true);
        job.saved("a.m4a", "Music/ZaloRecordings", SAVED, false);
        job.sendSkipped(RecordingProgress.SKIP_NO_RECIPIENT);
        assertEquals(Result.SEND_SKIPPED, job.result());
        assertEquals(RecordingProgress.SKIP_NO_RECIPIENT, job.skipReason());
        assertEquals(Severity.WARNING, job.severity());
        assertEquals(State.SKIPPED, job.state(3));
    }

    @Test
    public void opusFallingBackToAacIsAWarningButNotWav() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(false, "A", 5000, false);
        job.start(Step.ENCODE);
        job.codecFallback(Step.ENCODE);
        assertEquals(State.WARNED, job.state(1));
        job.start(Step.SAVE);
        job.saved("A_out_1.m4a", "Music/ZaloRecordings", SAVED, false);
        assertTrue(job.audioCodecFallback());
        assertFalse(job.wavFallback());
        assertFalse(job.videoLost());
        assertEquals(State.WARNED, job.state(1));
        assertEquals(Severity.WARNING, job.severity());
    }

    @Test
    public void h265FallingBackToH264KeepsTheVideo() {
        RecordingProgress board = new RecordingProgress();
        Job job = board.begin(true, "A", 5000, false);
        job.start(Step.FINISH_VIDEO);
        job.codecFallback(Step.FINISH_VIDEO);
        job.start(Step.ENCODE);
        job.start(Step.MUX);
        job.start(Step.SAVE);
        job.saved("A_out_1.mp4", "Movies/ZaloRecordings", SAVED, false);
        assertEquals(State.WARNED, job.state(0));
        assertTrue(job.videoCodecFallback());
        assertFalse(job.videoLost());
        assertEquals(Severity.WARNING, job.severity());
    }

    @Test
    public void eachErrorOpensThePopupOnlyOnce() {
        RecordingProgress board = new RecordingProgress();
        Job ok = board.begin(false, "A", 5000, false);
        ok.saved("A_out_1.m4a", "Music/ZaloRecordings", SAVED, false);
        Job running = board.begin(false, "B", 5000, false);
        assertFalse(RecordingProgress.takeNewErrors(board.jobs()));

        running.saveFailed(null);
        assertTrue(RecordingProgress.takeNewErrors(board.jobs()));
        assertFalse(RecordingProgress.takeNewErrors(board.jobs()));

        Job warned = board.begin(true, "C", 5000, false);
        warned.markVideoLost();
        warned.saved("C_out_1.m4a", "Music/ZaloRecordings", SAVED, false);
        assertEquals(Severity.WARNING, warned.severity());
        assertFalse(RecordingProgress.takeNewErrors(board.jobs()));

        board.begin(false, "D", 5000, false).noData();
        assertTrue(RecordingProgress.takeNewErrors(board.jobs()));
        assertFalse(RecordingProgress.takeNewErrors(board.jobs()));
    }
}
