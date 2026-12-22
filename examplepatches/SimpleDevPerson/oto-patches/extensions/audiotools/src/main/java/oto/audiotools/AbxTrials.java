package oto.audiotools;

import java.util.Random;

final class AbxTrials {
    private final Random random;
    final int total;
    private int answered;
    private int correct;
    private boolean xIsB;

    AbxTrials(int total, Random random) {
        if (total < 1 || total > 30) throw new IllegalArgumentException("Invalid trial count");
        this.total = total;
        this.random = random;
        xIsB = random.nextBoolean();
    }

    boolean xIsB() {
        return xIsB;
    }

    Answer answer(boolean guessedB) {
        if (complete()) throw new IllegalStateException("ABX test already complete");
        Answer result = new Answer(number(), guessedB, xIsB);
        if (result.correct()) correct++;
        if (++answered < total) xIsB = random.nextBoolean();
        return result;
    }

    static final class Answer {
        final int number;
        final boolean guessedB;
        final boolean actualB;

        Answer(int number, boolean guessedB, boolean actualB) {
            this.number = number;
            this.guessedB = guessedB;
            this.actualB = actualB;
        }

        boolean correct() {
            return guessedB == actualB;
        }
    }

    int number() {
        return Math.min(answered + 1, total);
    }

    boolean complete() {
        return answered == total;
    }

    int score() {
        if (!complete()) throw new IllegalStateException("ABX test in progress");
        return correct;
    }

    double probability() {
        return chance(total, score());
    }

    static double chance(int total, int correct) {
        double term = Math.scalb(1.0, -total);
        double tail = 0;
        for (int i = 0; i <= total; i++) {
            if (i >= correct) tail += term;
            term *= (total - i) / (double) (i + 1);
        }
        return Math.min(1, tail);
    }
}
