package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.util.Arrays;

/**
 * Smoothly interpolated Preamp, Bass Boost (100 Hz low-shelf), and 10-band Peaking Equalizer.
 */
final class EqualizerAndToneStage implements DspStage {

    private static final double BASS_CORNER_HZ = 100.0;
    private static final double BAND_OCTAVES = 1.0;
    private static final double GLIDE_MS = 20.0;

    private static final int IDX_BASS = 0;
    private static final int IDX_BAND0 = 1;
    private static final int TOTAL_FILTERS = AudioSettingsSnapshot.NUM_BANDS + 1;

    private int sampleRate = 44100;
    private int glideFrames = 882;

    private final BiquadFilter[] filters = new BiquadFilter[TOTAL_FILTERS];
    private final boolean[] active = new boolean[TOTAL_FILTERS];
    private final boolean[] leaving = new boolean[TOTAL_FILTERS];
    private final BiquadFilter designer = new BiquadFilter();
    private final SmoothRamp preamp = new SmoothRamp(1.0);

    private AudioSettingsSnapshot applied;

    EqualizerAndToneStage() {
        for (int i = 0; i < TOTAL_FILTERS; i++) {
            filters[i] = new BiquadFilter();
        }
    }

    @Override
    public void configure(int sampleRate, int channels) {
        this.sampleRate = Math.max(8000, sampleRate);
        this.glideFrames = Math.max(1, (int) Math.round((GLIDE_MS / 1000.0) * this.sampleRate));
        for (BiquadFilter f : filters) {
            f.setChannels(channels);
        }
        Arrays.fill(active, false);
        Arrays.fill(leaving, false);
        preamp.snap(1.0);
        applied = null;
    }

    @Override
    public void reset() {
        for (BiquadFilter f : filters) f.clear();
        Arrays.fill(active, false);
        Arrays.fill(leaving, false);
        preamp.snap(1.0);
        applied = null;
    }

    @Override
    public void onSeekFlush() {
        for (BiquadFilter f : filters) f.clear();
    }

    @Override
    public void onNewTrack() {
        // Keep current filter parameters smooth across track transitions
    }

    @Override
    public void process(double[] interleaved, int frames, int channels, AudioSettingsSnapshot params) {
        retireSettled();
        refresh(params);

        if (isIdle()) {
            return;
        }

        for (int f = 0; f < frames; f++) {
            stepGlides();
            double pre = preamp.next();
            int base = f * channels;
            for (int c = 0; c < channels; c++) {
                double x = interleaved[base + c] * pre;
                for (int i = 0; i < TOTAL_FILTERS; i++) {
                    if (active[i]) {
                        x = filters[i].process(c, x);
                    }
                }
                interleaved[base + c] = x;
            }
        }
    }

    private void refresh(AudioSettingsSnapshot now) {
        if (now == applied) return;
        AudioSettingsSnapshot before = applied;
        int frames = before == null ? 0 : glideFrames;
        applied = now;

        if (before == null || before.preampDb != now.preampDb) {
            preamp.glideTo(Math.pow(10.0, now.preampDb / 20.0), frames);
        }
        if (before == null || before.bassBoostDb != now.bassBoostDb) {
            retune(IDX_BASS, now.bassBoostDb, frames);
        }
        for (int i = 0; i < AudioSettingsSnapshot.NUM_BANDS; i++) {
            if (before == null || before.eqBandsDb[i] != now.eqBandsDb[i]) {
                retune(IDX_BAND0 + i, now.eqBandsDb[i], frames);
            }
        }
    }

    private boolean design(BiquadFilter target, int idx, float db) {
        if (idx == IDX_BASS) {
            return target.lowShelf(BASS_CORNER_HZ, db, sampleRate);
        }
        return target.peaking(AudioSettingsSnapshot.BAND_HZ[idx - IDX_BAND0], db, BAND_OCTAVES, sampleRate);
    }

    private void retune(int idx, float db, int frames) {
        if (!design(designer, idx, db)) {
            active[idx] = false;
            leaving[idx] = false;
            return;
        }
        BiquadFilter filter = filters[idx];
        if (Math.abs(db) < 0.01f) {
            if (!active[idx]) return;
            leaving[idx] = true;
        } else {
            if (!active[idx]) {
                design(filter, idx, 0f);
                filter.clear();
                active[idx] = true;
            }
            leaving[idx] = false;
        }
        filter.glideTo(designer, frames);
    }

    private void retireSettled() {
        for (int i = 0; i < TOTAL_FILTERS; i++) {
            if (leaving[i] && !filters[i].isGliding() && filters[i].isQuiet()) {
                active[i] = false;
                leaving[i] = false;
            }
        }
    }

    private void stepGlides() {
        for (int i = 0; i < TOTAL_FILTERS; i++) {
            if (active[i]) {
                filters[i].advance();
            }
        }
    }

    private boolean isIdle() {
        if (preamp.isGliding() || Math.abs(preamp.value() - 1.0) > 1e-6) return false;
        for (boolean a : active) {
            if (a) return false;
        }
        return true;
    }
}