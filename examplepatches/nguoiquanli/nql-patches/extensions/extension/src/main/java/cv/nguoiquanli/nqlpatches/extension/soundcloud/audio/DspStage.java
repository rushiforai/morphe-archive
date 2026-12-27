package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

/**
 * Modular interface for a single stage in the fixed DSP processing pipeline.
 */
interface DspStage {
    void configure(int sampleRate, int channels);

    void reset();

    default void onSeekFlush() {
        reset();
    }

    void onNewTrack();

    void process(double[] interleaved, int frames, int channels, AudioSettingsSnapshot params);
}