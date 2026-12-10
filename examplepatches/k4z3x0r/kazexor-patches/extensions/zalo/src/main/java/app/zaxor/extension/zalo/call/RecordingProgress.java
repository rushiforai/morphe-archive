/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import java.util.ArrayList;
import java.util.List;

/**
 * Processing state of finished call recordings: one {@link Job} per recording, moving through the
 * steps of {@link RecordingSaver} and {@link RecordingSender}. Plain Java and thread-safe (the saver
 * and sender run on worker threads); {@link RecordingProgressUi} listens and draws it.
 */
final class RecordingProgress {
    enum Step { FINISH_VIDEO, FINISH_AUDIO, ENCODE, MUX, SAVE, SEND }

    enum State { PENDING, ACTIVE, DONE, WARNED, FAILED, SKIPPED }

    /** How a job ended; null while it is still running. */
    enum Result { SAVED, SENT, SENT_DELETED, DROPPED, NO_DATA, SAVE_FAILED, SEND_FAILED, SEND_SKIPPED }

    enum Severity { RUNNING, OK, WARNING, ERROR, DROPPED }

    interface Listener {
        /** {@code structural}: a step or result changed (rebuild); false: only a percentage moved. */
        void onChanged(boolean structural);
    }

    /** Why auto-send did not run although it is on. */
    static final int SKIP_TOO_LARGE = 1;
    static final int SKIP_NO_RECIPIENT = 2;

    static final long SUCCESS_DISMISS_MS = 5000;
    static final long DROPPED_DISMISS_MS = 3000;

    static final RecordingProgress INSTANCE = new RecordingProgress();

    private final List<Job> jobs = new ArrayList<>();
    private volatile Listener listener;
    private int nextId = 1;

    void setListener(Listener listener) {
        this.listener = listener;
    }

    /** A recording stopped and its processing starts now. */
    Job begin(boolean video, String peerName, long durationMs, boolean autoSend) {
        Job job;
        synchronized (this) {
            // Settled successes make room; problems stay until the user closes them.
            jobs.removeIf(old -> old.result != null && old.severity() != Severity.WARNING && old.severity() != Severity.ERROR);
            job = new Job(this, nextId++, video, peerName, durationMs, autoSend);
            jobs.add(job);
        }
        notifyListener(true);
        return job;
    }

    synchronized List<Job> jobs() {
        return new ArrayList<>(jobs);
    }

    /** Drops every finished job (the user closed the popup, or it went away on its own). */
    void clearFinished() {
        synchronized (this) {
            jobs.removeIf(job -> job.result != null);
        }
        notifyListener(true);
    }

    private void notifyListener(boolean structural) {
        Listener current = listener;
        if (current != null) current.onChanged(structural);
    }

    // ---- summaries for the popup ----

    static int running(List<Job> jobs) {
        int count = 0;
        for (Job job : jobs) if (job.result() == null) count++;
        return count;
    }

    /** Mean progress of the running jobs, 100 when none is running. */
    static int overallPercent(List<Job> jobs) {
        int sum = 0;
        int count = 0;
        for (Job job : jobs) {
            if (job.result() != null) continue;
            sum += job.percent();
            count++;
        }
        return count == 0 ? 100 : sum / count;
    }

    /** RUNNING while any job runs, else the worst finished outcome. */
    static Severity summary(List<Job> jobs) {
        if (running(jobs) > 0) return Severity.RUNNING;
        boolean warning = false;
        boolean allDropped = !jobs.isEmpty();
        for (Job job : jobs) {
            Severity severity = job.severity();
            if (severity == Severity.ERROR) return Severity.ERROR;
            if (severity == Severity.WARNING) warning = true;
            if (severity != Severity.DROPPED) allDropped = false;
        }
        if (warning) return Severity.WARNING;
        return allDropped ? Severity.DROPPED : Severity.OK;
    }

    /** True once for each job that ended in an error, so a failure opens the popup but not again after it was hidden. */
    static boolean takeNewErrors(List<Job> jobs) {
        boolean fresh = false;
        for (Job job : jobs) if (job.takeErrorNotice()) fresh = true;
        return fresh;
    }

    /** When the popup may go away by itself; -1 while it must stay (running, warning or error). */
    static long autoDismissMs(List<Job> jobs) {
        if (jobs.isEmpty()) return -1;
        Severity severity = summary(jobs);
        if (severity == Severity.OK) return SUCCESS_DISMISS_MS;
        if (severity == Severity.DROPPED) return DROPPED_DISMISS_MS;
        return -1;
    }

    /** One recording being processed. Mutators are called by the saver/sender, getters by the UI. */
    static final class Job {
        private final RecordingProgress owner;
        final int id;
        final boolean video;
        final String peerName;
        final long durationMs;
        private final Step[] steps;
        private final State[] states;
        private final int[] percents;
        private String fileName;
        private String folder;
        private Object saved;
        private Result result;
        private String keptPath;
        private boolean videoLost;
        private boolean wavFallback;
        private boolean audioCodecFallback;
        private boolean videoCodecFallback;
        private boolean folderFallback;
        private boolean deleteFailed;
        private int skipReason;
        private boolean errorNoticed;

        Job(RecordingProgress owner, int id, boolean video, String peerName, long durationMs, boolean autoSend) {
            this.owner = owner;
            this.id = id;
            this.video = video;
            this.peerName = peerName == null ? "" : peerName;
            this.durationMs = durationMs;
            List<Step> plan = new ArrayList<>();
            if (video) {
                plan.add(Step.FINISH_VIDEO);
                plan.add(Step.ENCODE);
                plan.add(Step.MUX);
            } else {
                plan.add(Step.FINISH_AUDIO);
                plan.add(Step.ENCODE);
            }
            plan.add(Step.SAVE);
            if (autoSend) plan.add(Step.SEND);
            steps = plan.toArray(new Step[0]);
            states = new State[steps.length];
            percents = new int[steps.length];
            java.util.Arrays.fill(states, State.PENDING);
        }

        // ---- mutators ----

        /** {@code step} begins: the running step is done, steps it jumped over are skipped. */
        void start(Step step) {
            synchronized (owner) {
                int index = indexOf(step);
                if (index < 0 || result != null) return;
                for (int i = 0; i < index; i++) {
                    if (states[i] == State.ACTIVE) {
                        states[i] = State.DONE;
                        percents[i] = 100;
                    } else if (states[i] == State.PENDING) {
                        states[i] = State.SKIPPED;
                    }
                }
                states[index] = State.ACTIVE;
                percents[index] = 0;
            }
            owner.notifyListener(true);
        }

        /** Progress of a measurable step (encode, mux), 0..1. Notifies only when the whole percent changes. */
        void progress(Step step, double fraction) {
            boolean changed;
            synchronized (owner) {
                int index = indexOf(step);
                if (index < 0 || states[index] != State.ACTIVE) return;
                int value = (int) Math.max(0, Math.min(100, Math.floor(fraction * 100)));
                changed = value != percents[index];
                percents[index] = value;
            }
            if (changed) owner.notifyListener(false);
        }

        /** {@code step} fell back (m4a encode -> WAV, mux -> audio only); processing goes on. */
        void warn(Step step) {
            synchronized (owner) {
                int index = indexOf(step);
                if (index < 0) return;
                states[index] = State.WARNED;
                percents[index] = 100;
                if (step == Step.MUX || step == Step.FINISH_VIDEO) videoLost = true;
                if (step == Step.ENCODE) {
                    wavFallback = true;
                    if (video) videoLost = true; // no m4a to put next to the picture
                }
            }
            owner.notifyListener(true);
        }

        /**
         * The chosen codec could not be used and {@code step} fell back (encode: Opus -> AAC, finish video:
         * H.265 -> H.264); processing goes on.
         */
        void codecFallback(Step step) {
            synchronized (owner) {
                int index = indexOf(step);
                if (index < 0) return;
                states[index] = State.WARNED;
                percents[index] = 100;
                if (step == Step.ENCODE) audioCodecFallback = true;
                if (step == Step.FINISH_VIDEO) videoCodecFallback = true;
            }
            owner.notifyListener(true);
        }

        /** A video call recorded without picture (its encoder never started). */
        void markVideoLost() {
            synchronized (owner) {
                videoLost = true;
            }
            owner.notifyListener(true);
        }

        /** Shorter than the minimum: nothing is kept. */
        void dropped() {
            finish(Result.DROPPED, null, -1);
        }

        /** Nothing usable came out of the recorder. */
        void noData() {
            finish(Result.NO_DATA, null, indexOf(Step.SAVE));
        }

        /** The file could not be written anywhere; {@code keptPath} is where the raw data stayed, or null. */
        void saveFailed(String keptPath) {
            int index;
            synchronized (owner) {
                index = activeIndex();
                if (index < 0) index = indexOf(Step.SAVE);
            }
            finish(Result.SAVE_FAILED, keptPath, index);
        }

        /** Where the file is about to be written, shown on the save step. */
        void folder(String folder) {
            synchronized (owner) {
                this.folder = folder;
            }
            owner.notifyListener(true);
        }

        /** Written to {@code folder}; the job ends here unless it is being sent. */
        void saved(String fileName, String folder, Object saved, boolean folderFallback) {
            boolean sending;
            synchronized (owner) {
                if (result != null) return;
                this.fileName = fileName;
                this.folder = folder;
                this.saved = saved;
                this.folderFallback = folderFallback;
                int index = indexOf(Step.SAVE);
                for (int i = 0; i <= index; i++) {
                    if (states[i] == State.ACTIVE) {
                        states[i] = State.DONE;
                        percents[i] = 100;
                    } else if (states[i] == State.PENDING) {
                        states[i] = State.SKIPPED;
                    }
                }
                sending = indexOf(Step.SEND) >= 0;
                if (!sending) result = Result.SAVED;
            }
            owner.notifyListener(true);
        }

        /** Auto-send did not go ahead ({@link #SKIP_TOO_LARGE}, {@link #SKIP_NO_RECIPIENT}); the file stays on the device. */
        void sendSkipped(int reason) {
            synchronized (owner) {
                skipReason = reason;
            }
            finish(Result.SEND_SKIPPED, null, -1);
        }

        /** Auto-send was turned off after the recording stopped: the job ends as saved. */
        void sendOff() {
            finish(Result.SAVED, null, -1);
        }

        void sendFailed() {
            int index;
            synchronized (owner) {
                index = indexOf(Step.SEND);
            }
            finish(Result.SEND_FAILED, null, index);
        }

        /** Zalo confirmed the send; {@code deleted}: the saved copy was removed as asked. */
        void sent(boolean deleted) {
            synchronized (owner) {
                int index = indexOf(Step.SEND);
                if (index >= 0) {
                    states[index] = State.DONE;
                    percents[index] = 100;
                }
                result = deleted ? Result.SENT_DELETED : Result.SENT;
            }
            owner.notifyListener(true);
        }

        /** Sent, but deleting the saved copy afterwards failed (it is still on the device). */
        void markDeleteFailed() {
            synchronized (owner) {
                deleteFailed = true;
                if (result == Result.SENT_DELETED) result = Result.SENT;
            }
            owner.notifyListener(true);
        }

        /** Ends the job; {@code failedIndex} is marked failed (-1: none), the remaining steps skipped. */
        private void finish(Result value, String path, int failedIndex) {
            synchronized (owner) {
                if (result != null && result != Result.SEND_FAILED) return;
                result = value;
                keptPath = path;
                for (int i = 0; i < steps.length; i++) {
                    if (i == failedIndex) {
                        states[i] = State.FAILED;
                    } else if (states[i] == State.PENDING || states[i] == State.ACTIVE) {
                        states[i] = failedIndex >= 0 && i < failedIndex && states[i] == State.ACTIVE ? State.DONE : State.SKIPPED;
                    }
                }
            }
            owner.notifyListener(true);
        }

        private int indexOf(Step step) {
            for (int i = 0; i < steps.length; i++) if (steps[i] == step) return i;
            return -1;
        }

        private int activeIndex() {
            for (int i = 0; i < steps.length; i++) if (states[i] == State.ACTIVE) return i;
            return -1;
        }

        // ---- getters ----

        Step[] steps() {
            return steps.clone();
        }

        State state(int index) {
            synchronized (owner) {
                return states[index];
            }
        }

        int stepPercent(int index) {
            synchronized (owner) {
                return percents[index];
            }
        }

        /** Overall progress of this job: finished steps count whole, the running one by its percent. */
        int percent() {
            synchronized (owner) {
                if (result != null && severity() != Severity.ERROR) return 100;
                int done = 0;
                for (int i = 0; i < steps.length; i++) {
                    if (states[i] == State.DONE || states[i] == State.WARNED || states[i] == State.SKIPPED) done += 100;
                    else if (states[i] == State.ACTIVE || states[i] == State.FAILED) done += percents[i];
                }
                return done / steps.length;
            }
        }

        Step activeStep() {
            synchronized (owner) {
                int index = activeIndex();
                return index < 0 ? null : steps[index];
            }
        }

        Result result() {
            synchronized (owner) {
                return result;
            }
        }

        Severity severity() {
            synchronized (owner) {
                if (result == null) return Severity.RUNNING;
                switch (result) {
                    case DROPPED:
                        return Severity.DROPPED;
                    case NO_DATA:
                    case SAVE_FAILED:
                    case SEND_FAILED:
                        return Severity.ERROR;
                    case SEND_SKIPPED:
                        return Severity.WARNING;
                    default:
                        return videoLost || wavFallback || audioCodecFallback || videoCodecFallback || folderFallback || deleteFailed
                            ? Severity.WARNING : Severity.OK;
                }
            }
        }

        /** True the first time it is asked after this job ended in an error; false afterwards. */
        boolean takeErrorNotice() {
            synchronized (owner) {
                if (errorNoticed || severity() != Severity.ERROR) return false;
                errorNoticed = true;
                return true;
            }
        }

        /** The saved file can still be played or shown in its folder. */
        boolean hasFile() {
            synchronized (owner) {
                return saved != null && result != Result.SENT_DELETED;
            }
        }

        String fileName() {
            synchronized (owner) {
                return fileName;
            }
        }

        String folder() {
            synchronized (owner) {
                return folder;
            }
        }

        Object saved() {
            synchronized (owner) {
                return saved;
            }
        }

        String keptPath() {
            synchronized (owner) {
                return keptPath;
            }
        }

        boolean videoLost() {
            synchronized (owner) {
                return videoLost;
            }
        }

        boolean wavFallback() {
            synchronized (owner) {
                return wavFallback;
            }
        }

        boolean audioCodecFallback() {
            synchronized (owner) {
                return audioCodecFallback;
            }
        }

        boolean videoCodecFallback() {
            synchronized (owner) {
                return videoCodecFallback;
            }
        }

        boolean folderFallback() {
            synchronized (owner) {
                return folderFallback;
            }
        }

        boolean deleteFailed() {
            synchronized (owner) {
                return deleteFailed;
            }
        }

        int skipReason() {
            synchronized (owner) {
                return skipReason;
            }
        }
    }
}
