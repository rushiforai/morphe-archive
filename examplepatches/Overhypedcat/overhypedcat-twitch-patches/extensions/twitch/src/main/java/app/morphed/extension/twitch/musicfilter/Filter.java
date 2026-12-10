package app.morphed.extension.twitch.musicfilter;

import static app.morphed.extension.twitch.musicfilter.Canceller.DELAY;
import static app.morphed.extension.twitch.musicfilter.Canceller.HOP;
import static app.morphed.extension.twitch.musicfilter.Canceller.QUIET_VOLUME;
import static app.morphed.extension.twitch.musicfilter.Canceller.RATE;

/**
 * The stream's sound in, the same with the song taken out; DELAY samples behind. {@link #wanted} is the song the
 * tracker says plays now (or null); every sample taken in also goes to the heard listener (mono), for the tracker.
 * A port of Mor Assistant's Filter: once anything in it fails, the sound goes through unfiltered from then on, still DELAY
 * behind so it stays in step with the picture, and the failure is told once.
 */
public final class Filter {
    /** Where the filtered sound goes, a HOP at a time. */
    public interface Output {
        /** The arrays are the filter's own and reused: valid during the call only (copy what's kept). */
        void block(float[] left, float[] right);
    }

    public interface HeardListener {
        void heard(float[] mono, int length);
    }

    public interface ProblemListener {
        void problem(String text);
    }

    /** How far the sound was turned down while a song was taken out, about once a second. */
    public static final class Removal {
        /** dB taken out of both ears together. */
        public final double removed;
        /** dB taken out of each ear (NaN: nothing heard there). */
        public final double[] ears;
        /** Times the song was found in step with its copy this second (a copy of another version never is). */
        public final int clear;
        /** The Follower's speed (how much faster the stream runs than the copy) and its last gap (NaN: none). */
        public final double rate, gap;
        /** Each ear's canceller volume, before any fresh start (what locked an ear out, for the log). */
        public final double[] volumes;
        /** The ears whose canceller was stuck and started afresh just now (0 left, 1 right). */
        public final int[] fresh;

        Removal(double removed, double[] ears, int clear, double rate, double gap, double[] volumes, int[] fresh) {
            this.removed = removed;
            this.ears = ears;
            this.clear = clear;
            this.rate = rate;
            this.gap = gap;
            this.volumes = volumes;
            this.fresh = fresh;
        }
    }

    public interface RemovalListener {
        void removal(Removal removal);
    }

    static final int JUMP = HOP; // the song's place moving by more than this: the cancellers start over there
    static final int REMOVAL_SLICES = Math.round(RATE / (float) HOP); // slices of a song per removal told (about 1 s)
    // One ear's canceller can lock itself out: a wrong EQ learned (on a copy that didn't match) makes the song seem too
    // quiet there, and a song too quiet isn't learned from, so it stays wrong, song after song. Such an ear (taking out
    // less than EAR_STUCK_DB a second while the other takes out EAR_WORKS_DB or more, EAR_STUCK_S seconds running) gets
    // a fresh start (reset: what it learned goes, the sound flowing through it stays). Only a canceller locked out that
    // way: its volume under QUIET_VOLUME (a mic in one ear keeps a working canceller's volume up).
    static final double EAR_STUCK_DB = 2;
    static final double EAR_WORKS_DB = 6;
    static final int EAR_STUCK_S = 5;

    private final HeardListener onHeard;
    private final ProblemListener onProblem;
    private final RemovalListener onRemoval;
    final Canceller[] cancellers = {new Canceller(), new Canceller()};
    /** Where in the song the stream is, to a fraction of a sample, and its speed. */
    Follower follower = new Follower();
    // the sound in and out while a song is taken out (both ears, and each), and the follower's clear gaps then
    private int takenSlices, takenClear;
    private double takenIn, takenOut;
    private final double[] earIn = new double[2], earOut = new double[2];
    /** Seconds running each ear took nothing out while the other did. */
    final int[] stuck = new int[2];
    /** The two cancellers' output for one HOP (their arrays, reused). */
    private final float[][] filtered = new float[2][];
    private final float[][] pending = {new float[HOP], new float[HOP]}; // sound not yet a whole HOP
    private int pendingLength;
    private long fed;
    private Playing current;
    /** The latest Playing from the tracker; read once per HOP. */
    public volatile Playing wanted;
    /** While false the sound only goes through the delay (the switch is off): same timing, nothing taken out. */
    public volatile boolean enabled = true;
    private boolean broken;
    private final float[][] held = {new float[DELAY], new float[DELAY]};
    private final float[] songLeft = new float[HOP], songRight = new float[HOP];
    /** The delayed block, reused: the output takes it before the next. */
    private final float[][] delayed = {new float[HOP], new float[HOP]};
    private float[] mono = new float[0];

    public Filter(HeardListener onHeard, ProblemListener onProblem) {
        this(onHeard, onProblem, removal -> { });
    }

    public Filter(HeardListener onHeard, ProblemListener onProblem, RemovalListener onRemoval) {
        this.onHeard = onHeard;
        this.onProblem = onProblem;
        this.onRemoval = onRemoval;
    }

    /** The stream sample the next one taken in is: lines this filter up with the tracker's count of what it heard. */
    public void continueAt(long sample) {
        fed = sample - pendingLength;
    }

    /** {@code count} stereo samples in; finished HOPs out through {@code output}. */
    public void push(float[] left, float[] right, int count, Output output) {
        if (mono.length < count) mono = new float[count];
        for (int i = 0; i < count; i++) mono[i] = (left[i] + right[i]) / 2;
        onHeard.heard(mono, count);
        int at = 0;
        while (at < count) {
            int take = Math.min(count - at, HOP - pendingLength);
            System.arraycopy(left, at, pending[0], pendingLength, take);
            System.arraycopy(right, at, pending[1], pendingLength, take);
            pendingLength += take;
            at += take;
            if (pendingLength < HOP) break;
            pendingLength = 0;
            // The plain delayed sound is always kept up to date, so switching the cancellers off (or them breaking)
            // carries on seamlessly, in step with the picture.
            passThrough(0, delayed[0]);
            passThrough(1, delayed[1]);
            float[][] result = null;
            if (!broken && enabled) {
                boolean hasSong = song(fed);
                try {
                    filtered[0] = cancellers[0].process(pending[0], hasSong ? songLeft : null);
                    filtered[1] = cancellers[1].process(pending[1], hasSong ? songRight : null);
                    result = filtered;
                    if (hasSong) {
                        follower.measure(cancellers);
                        removal(pending, filtered);
                    } else {
                        clearTaken();
                    }
                } catch (Throwable error) { // the filter must never stop the sound: from now on it goes through
                    broken = true;
                    onProblem.problem("Filter broke | Song removal broke, the sound plays unfiltered: "
                            + app.morphed.extension.twitch.Messages.of(error));
                }
            }
            if (result == null) {
                result = delayed; // still DELAY behind
                clearTaken();
            }
            output.block(result[0], result[1]);
            fed += HOP;
        }
    }

    private void clearTaken() {
        takenSlices = 0;
        takenIn = 0;
        takenOut = 0;
        takenClear = follower.clear;
        earIn[0] = earIn[1] = earOut[0] = earOut[1] = 0;
        stuck[0] = stuck[1] = 0;
    }

    /**
     * How far the sound was turned down while the song was taken out, told about once a second (dB, with the
     * follower's speed and its last gap): the tracker changes a copy that takes nothing out.
     */
    private void removal(float[][] block, float[][] result) {
        for (int ch = 0; ch < 2; ch++) {
            double into = 0, out = 0;
            for (int i = 0; i < HOP; i++) {
                into += block[ch][i] * block[ch][i];
                out += result[ch][i] * result[ch][i];
            }
            takenIn += into;
            takenOut += out;
            earIn[ch] += into;
            earOut[ch] += out;
        }
        if (++takenSlices < REMOVAL_SLICES) return;
        double[] ears = new double[2];
        for (int ch = 0; ch < 2; ch++) {
            ears[ch] = earIn[ch] > 1e-9 ? 10 * Math.log10(earIn[ch] / Math.max(earOut[ch], 1e-12)) : Double.NaN;
        }
        double[] volumes = {cancellers[0].volume, cancellers[1].volume}; // (before a fresh start: for the log)
        int[] fresh = checkEars(ears);
        // clear: how many times this second the song was found in step with its copy. A song quiet under talking
        // comes out little, but it's found in step all the same; a copy of another version never is
        int clear = follower.clear - takenClear;
        if (takenIn > 1e-9) {
            onRemoval.removal(new Removal(10 * Math.log10(takenIn / Math.max(takenOut, 1e-12)), ears, clear,
                    follower.rate, follower.gap, volumes, fresh));
        }
        takenSlices = 0;
        takenIn = 0;
        takenOut = 0;
        takenClear = follower.clear;
        earIn[0] = earIn[1] = earOut[0] = earOut[1] = 0;
    }

    /** A second's dB taken out of each ear (NaN: nothing heard there): the ears made afresh just now. */
    int[] checkEars(double[] ears) {
        for (int ch = 0; ch < 2; ch++) {
            double own = ears[ch], other = ears[1 - ch];
            boolean stuckNow = !Double.isNaN(own) && !Double.isNaN(other) && own < EAR_STUCK_DB
                    && other >= EAR_WORKS_DB && cancellers[ch].volume < QUIET_VOLUME;
            stuck[ch] = stuckNow ? stuck[ch] + 1 : 0;
        }
        int count = 0;
        int[] made = new int[2];
        for (int ch = 0; ch < 2; ch++) {
            if (stuck[ch] < EAR_STUCK_S) continue;
            cancellers[ch].reset(); // (not a new one: its sound buffers would start empty, a gap in that ear)
            stuck[ch] = 0;
            made[count++] = ch;
        }
        return java.util.Arrays.copyOf(made, count);
    }

    /** The block DELAY samples back into out: the sound unfiltered, in step with what the cancellers give. */
    private void passThrough(int channel, float[] out) {
        float[] keep = held[channel];
        System.arraycopy(keep, 0, out, 0, HOP);
        System.arraycopy(keep, HOP, keep, 0, DELAY - HOP);
        System.arraycopy(pending[channel], 0, keep, DELAY - HOP, HOP);
    }

    /**
     * Follows what the tracker says plays: the cancellers restart for another song or a jump, start from nothing
     * for a retry. Fills songLeft/songRight; false when there's nothing to take out under these samples.
     */
    private boolean song(long start) {
        Playing playing = wanted;
        Playing before = current;
        if (playing != before) {
            double place = playing != null ? playing.at(start) : 0;
            if (playing != null && before != null && playing.round != before.round) {
                // a retry: from nothing, what they learned of the stream's EQ, delay and speed too (it may be what
                // failed); reset, not new ones: their sound buffers would start empty, a gap in the sound
                for (Canceller c : cancellers) c.reset();
                follower = new Follower();
                stuck[0] = stuck[1] = 0;
                takenClear = 0;
            } else if (playing == null || before == null || !playing.sameSong(before)
                    || Math.abs(place - follower.pos) > JUMP) {
                for (Canceller c : cancellers) c.restart(); // the streamer's EQ, delay and speed they learned stay
            }
            if (playing != null) follower.place(place, playing.rate);
            current = playing;
        }
        if (playing == null) return false;
        if (follower.pos + HOP * 2 <= 0 || follower.pos >= playing.copy.length()) {
            follower.pos += HOP; // (before it starts, or over: nothing to take out, but its place goes on)
            return false;
        }
        follower.slice(playing.copy, songLeft, songRight);
        return true;
    }
}
