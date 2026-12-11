package org.ungoogled.car;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** A sign ahead from the server, and the companion app's rules to keep the list between answers. */
final class CarHubUpcoming {
    static final double PASSED_DISTANCE_M = 5.0;

    final String id;
    final String category;
    final int type;
    final double distanceM;
    final int limit;
    final String voiceKey;
    final String approachKey;

    CarHubUpcoming(String id, String category, int type, double distanceM, int limit, String voiceKey,
                   String approachKey) {
        this.id = id;
        this.category = category;
        this.type = type;
        this.distanceM = distanceM;
        this.limit = limit;
        this.voiceKey = voiceKey;
        this.approachKey = approachKey;
    }

    CarHubUpcoming withDistance(double distance) {
        return new CarHubUpcoming(id, category, type, distance, limit, voiceKey, approachKey);
    }

    /** Per category only the nearest sign ahead, nearest first. */
    static List<CarHubUpcoming> reconcile(List<CarHubUpcoming> incoming) {
        List<CarHubUpcoming> kept = new ArrayList<>(incoming.size());
        for (CarHubUpcoming alert : incoming) {
            if (!Double.isFinite(alert.distanceM) || alert.distanceM < PASSED_DISTANCE_M) continue;
            CarHubUpcoming same = null;
            for (CarHubUpcoming k : kept) {
                if (k.category.equals(alert.category) && (same == null || k.distanceM < same.distanceM)) same = k;
            }
            if (same != null && same.distanceM >= PASSED_DISTANCE_M && same.distanceM <= alert.distanceM) continue;
            kept.removeIf(k -> k.category.equals(alert.category));
            kept.add(alert);
        }
        kept.sort(Comparator.comparingDouble(a -> a.distanceM));
        return kept;
    }

    static List<CarHubUpcoming> withoutCurrentLimit(List<CarHubUpcoming> alerts, int currentLimit) {
        if (currentLimit <= 0) return alerts;
        List<CarHubUpcoming> kept = new ArrayList<>(alerts.size());
        for (CarHubUpcoming alert : alerts) {
            if (!"speed_limit".equals(alert.category) || alert.limit != currentLimit) kept.add(alert);
        }
        return kept;
    }

    static List<CarHubUpcoming> within(List<CarHubUpcoming> alerts, double radiusM) {
        List<CarHubUpcoming> kept = new ArrayList<>(alerts.size());
        for (CarHubUpcoming alert : alerts) {
            if (Double.isFinite(alert.distanceM) && alert.distanceM <= radiusM) kept.add(alert);
        }
        return kept;
    }

    /** Moved [travelledM] closer; the ones passed are dropped. */
    static List<CarHubUpcoming> advanced(List<CarHubUpcoming> alerts, double travelledM) {
        List<CarHubUpcoming> kept = new ArrayList<>(alerts.size());
        for (CarHubUpcoming alert : alerts) {
            double distance = Math.max(0.0, alert.distanceM - travelledM);
            if (Double.isFinite(distance) && distance >= PASSED_DISTANCE_M) kept.add(alert.withDistance(distance));
        }
        return kept;
    }
}
