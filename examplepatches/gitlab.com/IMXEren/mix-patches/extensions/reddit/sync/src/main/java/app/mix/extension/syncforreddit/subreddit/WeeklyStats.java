/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

/**
 * Carries a subreddit's weekly visitors and contributions in the about response's
 * {@code accounts_active} number, the only count Sync keeps besides members, which Reddit no longer
 * fills. Each count keeps three significant digits, as much as the header's abbreviated form shows,
 * so the pair survives Sync's response cache without any state of its own.
 */
@SuppressWarnings("unused")
public final class WeeklyStats {
    private static final int MARKER = 1 << 30;
    private static final int BITS = 14;
    private static final int MASK = (1 << BITS) - 1;
    private static final int EXPONENT_BITS = 4;

    private WeeklyStats() {
    }

    static int pack(int visitors, int contributions) {
        return MARKER | compact(visitors) << BITS | compact(contributions);
    }

    public static boolean present(int packed) {
        return (packed & MARKER) != 0;
    }

    public static int visitors(int packed) {
        return expand(packed >> BITS & MASK);
    }

    public static int contributions(int packed) {
        return expand(packed & MASK);
    }

    private static int compact(int value) {
        int exponent = 0;
        while (value > 999) {
            value /= 10;
            exponent++;
        }
        return value << EXPONENT_BITS | exponent;
    }

    private static int expand(int compact) {
        int value = compact >> EXPONENT_BITS;
        for (int exponent = compact & (1 << EXPONENT_BITS) - 1; exponent > 0; exponent--) value *= 10;
        return value;
    }
}
