package oto.audiotools;

import java.util.Random;

public final class AudioToolsTests {
    private AudioToolsTests() {}

    public static int run() {
        int checks = 0;
        // FFmpeg ebur128 reference, 3 seconds of a 1 kHz sine with amplitude 0.1.
        close(-23.0, tone(48_000, 1, 0).integrated(), 0.08);
        close(-23.0, tone(44_100, 1, 0).integrated(), 0.08);
        close(-20.0, tone(48_000, 2, 0).integrated(), 0.08);
        close(0.1, tone(48_000, 2, 0).peak(), 1e-10);
        checks += 4;
        Loudness quiet = tone(48_000, 1, 60);
        // The fade into silence can contribute a few partially filled blocks.
        close(-23.0, quiet.integrated(), 0.35);
        Loudness silence = new Loudness(48_000, 1);
        for (int i = 0; i < 48_000; i++) silence.sample(0, 0);
        if (Double.isFinite(silence.integrated())) throw new AssertionError("silence must not produce gain");
        checks += 2;

        Random reference = new Random(100);
        AbxTrials test = new AbxTrials(16, new Random(100));
        for (int i = 0; i < 16; i++) {
            boolean expected = reference.nextBoolean();
            if (test.xIsB() != expected || test.xIsB() != expected || test.number() != i + 1) {
                throw new AssertionError("X must stay fixed within each trial");
            }
            boolean guess = i < 12 ? expected : !expected;
            AbxTrials.Answer result = test.answer(guess);
            if (result.number != i + 1 || result.actualB != expected || result.guessedB != guess
                    || result.correct() != (i < 12)) {
                throw new AssertionError("Feedback must describe the trial just answered");
            }
            checks++;
        }
        if (!test.complete() || test.score() != 12) throw new AssertionError("ABX score");
        close(2517.0 / 65536, test.probability(), 1e-12);
        close(1.0, AbxTrials.chance(16, 0), 1e-12);
        close(1.0 / 65536, AbxTrials.chance(16, 16), 1e-12);
        return checks + 4;
    }

    private static Loudness tone(int rate, int channels, int quietSeconds) {
        Loudness meter = new Loudness(rate, channels);
        for (int i = 0; i < rate * (3 + quietSeconds); i++) {
            double amplitude = i < rate * 3 ? 0.1 : 0.0001;
            double sample = amplitude * Math.sin(2 * Math.PI * 1000 * i / rate);
            for (int channel = 0; channel < channels; channel++) meter.sample(channel, sample);
        }
        return meter;
    }

    private static void close(double expected, double actual, double tolerance) {
        if (!Double.isFinite(actual) || Math.abs(expected - actual) > tolerance) {
            throw new AssertionError("Expected " + expected + ", got " + actual);
        }
    }
}
