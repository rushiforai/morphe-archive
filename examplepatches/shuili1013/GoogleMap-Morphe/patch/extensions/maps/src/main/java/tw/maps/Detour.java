package tw.maps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One trip of a large motorcycle, asked of Google again in other ways until there is one it may take. Google has only
 * "avoid highways", which keeps it off open expressways as well, so the first question is without that: often one of the
 * answers is fine as it is. Where not, it is asked to pass a place beside the barred section, to avoid highways, or both
 * with places on the coastal expressway. The quickest that is allowed is taken; how long and how far it is is Google's
 * own calculation for that way.
 */
final class Detour {
    /** What is asked: whether highways are avoided, and the places to pass through, which are no stops. */
    static final class Question {
        final boolean avoid;
        final List<double[]> through;
        /** The section it goes round and which of its places, or -1; and whether it is along the coast. */
        final int place;
        final boolean coast;

        Question(boolean avoid, List<double[]> through, int place, boolean coast) {
            this.avoid = avoid; this.through = through; this.place = place; this.coast = coast;
        }
    }

    /** One of the trips of an answer. */
    static final class Trip {
        final int seconds, metres;
        final Map<LargeRoads.Stretch, Double> barred;

        Trip(int seconds, int metres, Map<LargeRoads.Stretch, Double> barred) {
            this.seconds = seconds; this.metres = metres; this.barred = barred;
        }

        @Override public String toString() {
            StringBuilder out = new StringBuilder().append(seconds / 60).append(" min ").append(metres / 1000).append(" km");
            for (Map.Entry<LargeRoads.Stretch, Double> e : barred.entrySet()) out.append(' ').append(e.getKey().road).append(':').append(e.getValue().intValue());
            return out.toString();
        }
    }

    /** The answer to give to Maps, and which of its trips are allowed: none if there is no such way. */
    static final class Best {
        final Object answer;
        final Question question;
        final List<Integer> allowed;
        final Trip trip;

        Best(Object answer, Question question, List<Integer> allowed, Trip trip) {
            this.answer = answer; this.question = question; this.allowed = allowed; this.trip = trip;
        }
    }

    static final Question PLAIN = new Question(false, Collections.emptyList(), -1, false);
    static final Question AVOIDING = new Question(true, Collections.emptyList(), -1, false);
    /** All of them together are done within about two seconds. */
    static final int MOST = 6;
    private static final int PLACES = 3;
    /** Another way has to be this much quicker to be worth not taking the plain one. */
    private static final double WORTH = 0.95;
    /** So much of a freeway that joins a section is gone round together with it. */
    private static final double JOINING = 2500;
    /** For less it is not worth going to the coast. */
    private static final double FAR = 60_000;

    final LargeRoads roads;
    /** More than one leg: a place would have to be told which it belongs to. */
    private final boolean single;
    private int asked;
    /** The trip Google would have taken first. */
    Trip first;
    Best best;
    /** If nothing is allowed: what comes closest. */
    private Best least;
    private double[] from, to;
    /** The roads for which another way was looked for. */
    final Set<String> avoided = new LinkedHashSet<>();

    Detour(LargeRoads roads, boolean single) { this.roads = roads; this.single = single; }

    /** Takes in an answer with its [trips], which go [from] and [to], and says what to ask next, or null if that was it. */
    Question next(Question question, Object answer, List<Trip> trips, double[] from, double[] to) {
        asked++;
        if (first == null) {
            first = trips.get(0); this.from = from; this.to = to;
            for (LargeRoads.Stretch s : first.barred.keySet()) avoided.add(s.road);
        }
        List<Integer> allowed = new ArrayList<>();
        Trip quickest = null, mildest = trips.get(0);
        for (int i = 0; i < trips.size(); i++) {
            Trip t = trips.get(i);
            if (t.barred.isEmpty()) {
                allowed.add(i);
                if (quickest == null || t.seconds < quickest.seconds) quickest = t;
            }
            if (metres(t) < metres(mildest)) mildest = t;
        }
        if (quickest != null && (best == null || quickest.seconds < best.trip.seconds * WORTH)) best = new Best(answer, question, allowed, quickest);
        if (quickest == null && (least == null || metres(mildest) < metres(least.trip))) least = new Best(answer, question, allowed, mildest);
        return asked >= MOST ? null : after(question, trips.get(0));
    }

    private Question after(Question last, Trip shown) {
        if (last.coast) return null;
        if (last.place >= 0) {
            if (best != null && !last.avoid) return null;
            if (best == null && last.place + 1 < PLACES) return past(last.avoid, last.avoid ? least.trip : first, last.place + 1);
            return last.avoid ? coast() : AVOIDING;
        }
        if (!last.avoid) {
            if (best != null) return null;
            Question past = past(false, shown, 0);
            return past != null ? past : AVOIDING;
        }
        if (best == null) {
            Question past = past(true, shown, 0);
            if (past != null) return past;
        }
        return coast();
    }

    /** Round all sections on the way of [trip], or null if there is a freeway in it, which has no one place beside it. */
    private Question past(boolean avoid, Trip trip, int place) {
        if (!single || trip.barred.isEmpty()) return null;
        List<double[]> through = new ArrayList<>();
        for (Map.Entry<LargeRoads.Stretch, Double> e : trip.barred.entrySet()) {
            LargeRoads.Stretch s = e.getKey();
            if (s.whole && e.getValue() <= JOINING && joined(s, trip)) continue;
            if (s.whole || s.past.length == 0) return null;
            through.add(s.past[Math.min(place, s.past.length - 1)]);
        }
        return new Question(avoid, through, place, false);
    }

    private static boolean joined(LargeRoads.Stretch freeway, Trip trip) {
        for (LargeRoads.Stretch s : trip.barred.keySet()) if (s.joins.equals(freeway.road)) return true;
        return false;
    }

    private Question coast() {
        if (!single || first.metres < FAR) return null;
        LargeRoads.Along along = roads.coast(from, to);
        return along == null ? null : new Question(true, Arrays.asList(along.places), -1, true);
    }

    /** What Maps gets in the end. */
    Best end() { return best != null ? best : least; }

    /** Whether it is another way than Google would have taken because of a barred road. */
    boolean changed() { return !first.barred.isEmpty(); }

    private static double metres(Trip t) {
        double sum = 0;
        for (double m : t.barred.values()) sum += m;
        return sum;
    }
}
