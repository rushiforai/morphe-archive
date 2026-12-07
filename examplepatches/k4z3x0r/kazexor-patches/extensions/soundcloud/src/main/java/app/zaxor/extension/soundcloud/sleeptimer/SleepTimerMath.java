// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/sleeptimer/SleepTimerMath.java
// Java / Pure JVM / Circular sleep timer angle, inertia, formatting & preset math
// Derived from 2kshoka/morphe-patches (GPL-3.0), upgraded for VI/EN bilingual support.

package app.zaxor.extension.soundcloud.sleeptimer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class SleepTimerMath {
    public static final double DEGREES_PER_MINUTE = 6.0;
    public static final int MIN_MINUTES = 1;
    public static final int MAX_MINUTES = 99_999;
    public static final double MIN_DEGREES = MIN_MINUTES * DEGREES_PER_MINUTE;
    public static final double MAX_DEGREES = MAX_MINUTES * DEGREES_PER_MINUTE;

    private SleepTimerMath() {
    }

    public static double positiveMod(double value, double modulus) {
        double r = value % modulus;
        return r < 0 ? r + modulus : r;
    }

    public static double normalizeDelta(double degrees) {
        double d = degrees % 360.0;
        if (d > 180.0) d -= 360.0;
        else if (d <= -180.0) d += 360.0;
        return d;
    }

    public static double angleOf(double dx, double dy) {
        return positiveMod(Math.toDegrees(Math.atan2(dx, -dy)), 360.0);
    }

    public static double clampDegrees(double degrees) {
        return Math.max(MIN_DEGREES, Math.min(MAX_DEGREES, degrees));
    }

    public static int minutesOf(double degrees) {
        double minutes = Math.floor(clampDegrees(degrees) / DEGREES_PER_MINUTE + 0.5);
        return (int) Math.max(MIN_MINUTES, Math.min(MAX_MINUTES, minutes));
    }

    public static double degreesOf(int minutes) {
        return clampDegrees(minutes * DEGREES_PER_MINUTE);
    }

    public static double snapDegrees(double degrees) {
        return degreesOf(minutesOf(degrees));
    }

    public static double nearestTotal(double currentTotal, double fingerAngle) {
        double onRing = positiveMod(currentTotal, 360.0);
        return clampDegrees(currentTotal + normalizeDelta(fingerAngle - onRing));
    }

    public static double sweepOf(double total) {
        if (total <= 0) return 0;
        int turnsBehind = (int) Math.ceil(total / 360.0) - 1;
        return total - turnsBehind * 360.0;
    }

    public static int turnsBehind(double total) {
        return total <= 0 ? 0 : (int) Math.ceil(total / 360.0) - 1;
    }

    public static final class Drag {
        public double total = MIN_DEGREES;
        private double lastFinger;

        public void down(double fingerAngle) {
            total = nearestTotal(total, fingerAngle);
            lastFinger = fingerAngle;
        }

        public void move(double fingerAngle) {
            total = clampDegrees(total + normalizeDelta(fingerAngle - lastFinger));
            lastFinger = fingerAngle;
        }
    }

    public static final class Velocity {
        private static final int CAPACITY = 12;
        private static final long WINDOW_MS = 100;
        private static final long STALE_MS = 80;
        private final long[] times = new long[CAPACITY];
        private final double[] angles = new double[CAPACITY];
        private int count;
        private int next;

        public void clear() {
            count = 0;
            next = 0;
        }

        public void add(long timeMs, double totalDegrees) {
            times[next] = timeMs;
            angles[next] = totalDegrees;
            next = (next + 1) % CAPACITY;
            if (count < CAPACITY) count++;
        }

        public double perSecond(long nowMs) {
            if (count < 2) return 0;
            int newest = (next - 1 + CAPACITY) % CAPACITY;
            if (nowMs - times[newest] > STALE_MS) return 0;
            int oldest = newest;
            for (int i = 1; i < count; i++) {
                int idx = (newest - i + CAPACITY) % CAPACITY;
                if (times[newest] - times[idx] > WINDOW_MS) break;
                oldest = idx;
            }
            long dt = times[newest] - times[oldest];
            if (dt <= 0) return 0;
            return (angles[newest] - angles[oldest]) / dt * 1000.0;
        }
    }

    public static final class Inertia {
        static final double DECAY_PER_SECOND = 3.2;
        static final double MIN_SPEED = 18.0;
        static final double MAX_SPEED = 5000.0;
        private double velocity;

        public void start(double degreesPerSecond) {
            velocity = Math.max(-MAX_SPEED, Math.min(MAX_SPEED, degreesPerSecond));
            if (Math.abs(velocity) < MIN_SPEED) velocity = 0;
        }

        public boolean active() {
            return Math.abs(velocity) >= MIN_SPEED;
        }

        public void stop() {
            velocity = 0;
        }

        public double step(double dtSeconds) {
            double k = Math.exp(-DECAY_PER_SECOND * dtSeconds);
            double delta = velocity * (1.0 - k) / DECAY_PER_SECOND;
            velocity *= k;
            if (Math.abs(velocity) < MIN_SPEED) velocity = 0;
            return delta;
        }
    }

    public static String formatMinutes(int minutes, boolean vi) {
        if (minutes < 60) {
            return vi ? (minutes + " phút") : (minutes + " min");
        }
        int hours = minutes / 60;
        int rest = minutes % 60;
        if (vi) {
            return rest == 0 ? (hours + " giờ") : (hours + " giờ " + rest + " phút");
        }
        return rest == 0 ? (hours + " h") : (hours + " h " + rest + " min");
    }

    public static String formatClock(long millis) {
        long seconds = Math.max(0, (millis + 999) / 1000);
        long h = seconds / 3600;
        long m = (seconds % 3600) / 60;
        long s = seconds % 60;
        return h > 0
                ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
                : String.format(Locale.ROOT, "%02d:%02d", m, s);
    }

    public static List<Integer> parseFavorites(String raw) {
        List<Integer> result = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return result;
        for (String part : raw.split(",")) {
            try {
                int value = Integer.parseInt(part.trim());
                if (value >= MIN_MINUTES && value <= MAX_MINUTES && !result.contains(value)) {
                    result.add(value);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        Collections.sort(result);
        return result;
    }

    public static String serializeFavorites(List<Integer> favorites) {
        StringBuilder sb = new StringBuilder();
        for (int value : favorites) {
            if (sb.length() > 0) sb.append(',');
            sb.append(value);
        }
        return sb.toString();
    }

    public static boolean addFavorite(List<Integer> favorites, int minutes) {
        if (minutes < MIN_MINUTES || minutes > MAX_MINUTES || favorites.contains(minutes)) return false;
        favorites.add(minutes);
        Collections.sort(favorites);
        return true;
    }

    public static boolean removeFavorite(List<Integer> favorites, int minutes) {
        return favorites.remove(Integer.valueOf(minutes));
    }
}
