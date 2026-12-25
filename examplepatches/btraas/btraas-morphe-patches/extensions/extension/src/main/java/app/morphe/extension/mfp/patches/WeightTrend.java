package app.morphe.extension.mfp.patches;

import java.util.List;
import java.util.Locale;

/**
 * Weight change math and text shared by the classic dashboard and the weight progress screen:
 * the estimated change per week over a time range, and the change between two entries.
 */
public final class WeightTrend {
    /** Change toward the goal weight. */
    static final int GREEN = 0xFF2DA44E;
    /** Change away from the goal weight. */
    static final int RED = 0xFFE5484D;

    private static final double DAY_MILLIS = 24 * 60 * 60 * 1000d;

    private WeightTrend() {
    }

    /**
     * Estimated change per week, from the straight line that best fits the entries
     * (least squares), so a single high or low entry does not decide it.
     *
     * @param points {time in milliseconds, weight}, in any order.
     * @return NaN with fewer than 2 entries, or entries less than a day apart.
     */
    static double weeklyRate(List<double[]> points) {
        int count = points.size();
        if (count < 2) return Double.NaN;
        double meanX = 0, meanY = 0, minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        for (double[] point : points) {
            double x = point[0] / DAY_MILLIS;
            meanX += x;
            meanY += point[1];
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
        }
        if (maxX - minX < 1) return Double.NaN;
        meanX /= count;
        meanY /= count;
        double covariance = 0, variance = 0;
        for (double[] point : points) {
            double dx = point[0] / DAY_MILLIS - meanX;
            covariance += dx * (point[1] - meanY);
            variance += dx * dx;
        }
        return variance == 0 ? Double.NaN : covariance / variance * 7;
    }

    /** Such as "-1.2 lb/wk", or "+0.4 kg/wk". */
    static String rateText(double perWeek, boolean kilograms) {
        return signed(perWeek) + (kilograms ? " kg/wk" : " lb/wk");
    }

    /** Such as "-1.2 lb", or "+0.4 kg". */
    static String changeText(double change, boolean kilograms) {
        return signed(change) + (kilograms ? " kg" : " lb");
    }

    /** Such as "-1.2" or "+0.4", with one decimal as the app shows weights. */
    static String signed(double value) {
        double rounded = Math.round(value * 10) / 10d;
        if (rounded == 0) return "0.0";
        return (rounded > 0 ? "+" : "-") + String.format(Locale.getDefault(), "%.1f", Math.abs(rounded));
    }

    /** A weight rounded to one decimal, as the app shows it. */
    static double round(double value) {
        return Math.round(value * 10) / 10d;
    }

    /**
     * The color of a change from one weight to another: green if it brings the weight closer to
     * the goal, red if further. Null without a goal, or if the distance to the goal is the same.
     */
    static Integer color(double from, double to, double goal) {
        if (goal <= 0) return null;
        double before = Math.abs(round(from) - round(goal));
        double after = Math.abs(round(to) - round(goal));
        if (Math.abs(after - before) < 0.05) return null;
        return after < before ? GREEN : RED;
    }

    /** The color of a weekly rate from the latest weight, as {@link #color}. */
    static Integer rateColor(double latest, double perWeek, double goal) {
        if (Double.isNaN(perWeek) || round(perWeek) == 0) return null;
        return color(latest, latest + perWeek, goal);
    }
}
