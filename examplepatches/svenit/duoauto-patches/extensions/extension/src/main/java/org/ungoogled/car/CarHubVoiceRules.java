package org.ungoogled.car;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongPredicate;

/** The companion app's rules for what may be read out, kept apart from the playing. */
final class CarHubVoiceRules {
    private CarHubVoiceRules() {}

    /** A sign the car is at now, from the server's current.signs. */
    static final class Sign {
        final String id, type, voiceKey;
        final int overlayType;

        Sign(String id, String type, String voiceKey, int overlayType) {
            this.id = id;
            this.type = type;
            this.voiceKey = voiceKey;
            this.overlayType = overlayType;
        }
    }

    static final class Event {
        final String key, voiceKey;
        final int priority;

        Event(String key, String voiceKey, int priority) {
            this.key = key;
            this.voiceKey = voiceKey;
            this.priority = priority;
        }
    }

    static boolean fresh(long ageMs) {
        return CarHubProbePolicy.isIncomingContextFresh(ageMs, 0f);
    }

    /** The signs ahead of the last answer: each may be read while still 5 m or more ahead and the answer fresh. */
    static final class Incoming {
        private final Map<String, Double> distances = new HashMap<>();
        private final LongPredicate valid;
        private long requestedAt;

        Incoming(LongPredicate valid) {
            this.valid = valid;
        }

        static String key(CarHubUpcoming alert) {
            return "incoming:" + alert.approachKey + ":" + alert.voiceKey + ":" + alert.limit;
        }

        void update(List<CarHubUpcoming> alerts, long requestedAt) {
            distances.clear();
            this.requestedAt = requestedAt;
            for (CarHubUpcoming alert : alerts) {
                if (alert.voiceKey == null || alert.id.isEmpty()) continue;
                distances.merge(key(alert), alert.distanceM, Math::min);
            }
        }

        boolean canPlay(String key, long now) {
            if (key == null) return false;
            if (!key.startsWith("incoming:")) return true;
            Double distance = distances.get(key);
            return distance != null && Double.isFinite(distance) && distance >= 5.0
                    && fresh(now - requestedAt) && valid.test(requestedAt);
        }

        boolean isUrgent(String key) {
            Double distance = distances.get(key);
            return distance != null && Double.isFinite(distance) && distance >= 5.0 && distance <= 100.0;
        }

        /** The current limit first, then signs within 100 m, then the nearest, then by priority. */
        int compare(Event first, Event second) {
            boolean firstCurrent = first.key.startsWith("current:");
            boolean secondCurrent = second.key.startsWith("current:");
            if (firstCurrent != secondCurrent) return firstCurrent ? -1 : 1;
            if (isUrgent(first.key) != isUrgent(second.key)) return isUrgent(first.key) ? -1 : 1;
            if (first.key.startsWith("incoming:") && second.key.startsWith("incoming:")) {
                int order = Double.compare(distances.getOrDefault(first.key, Double.POSITIVE_INFINITY),
                        distances.getOrDefault(second.key, Double.POSITIVE_INFINITY));
                if (order != 0) return order;
            }
            return Integer.compare(first.priority, second.priority);
        }
    }

    /** The current limit is read once each time it changes. */
    static final class Current {
        private String desired, started;

        String accept(String key) {
            desired = key;
            return desired;
        }

        boolean needsPlayback() {
            return desired != null && !desired.equals(started);
        }

        void started(String key) {
            started = key;
        }

        void cancelStarted(String key) {
            if (key != null && key.equals(started)) started = null;
        }

        void reset() {
            desired = null;
            started = null;
        }
    }

    /** "No cars" here: repeated every 5 s while the car is on that road. */
    static final class Restriction {
        static final String EVENT_KEY = "restriction:no_car";
        private static final long INTERVAL_MS = 5_000L;
        private final LongPredicate valid;
        private boolean active;
        private long requestedAt;
        private long lastStartedAt = -1L;

        Restriction(LongPredicate valid) {
            this.valid = valid;
        }

        void update(List<Sign> signs, long requestedAt) {
            this.requestedAt = requestedAt;
            active = false;
            for (Sign sign : signs) if ("no_car".equals(sign.type) && "no_car".equals(sign.voiceKey)) active = true;
            if (!active) lastStartedAt = -1L;
        }

        boolean canPlay(long now) {
            return active && fresh(now - requestedAt) && valid.test(requestedAt);
        }

        boolean isDue(long now) {
            return canPlay(now) && (lastStartedAt < 0 || now - lastStartedAt >= INTERVAL_MS);
        }

        void started(long now) {
            lastStartedAt = now;
        }
    }

    /** In a tunnel: read once, again only after 30 s out of it. */
    static final class Tunnel {
        static final String EVENT_KEY = "tunnel:current";
        private static final long EXIT_CONFIRM_MS = 30_000L;
        private final LongPredicate valid;
        private String voiceKey, spoken;
        private long requestedAt;
        private long absentSince = -1L;

        Tunnel(LongPredicate valid) {
            this.valid = valid;
        }

        void update(List<Sign> signs, long requestedAt, long now) {
            this.requestedAt = requestedAt;
            voiceKey = null;
            for (Sign sign : signs) {
                if (!sign.type.equals(sign.voiceKey)) continue;
                if ("tunnel_with_light".equals(sign.type)) {
                    voiceKey = sign.type;
                    break;
                }
                if ("tunnel".equals(sign.type)) voiceKey = sign.type;
            }
            if (voiceKey != null) absentSince = -1L;
            else if (valid(now)) {
                if (absentSince < 0) absentSince = now;
                if (now - absentSince >= EXIT_CONFIRM_MS) spoken = null;
            } else absentSince = -1L;
        }

        String voiceKey() {
            return voiceKey;
        }

        String pendingVoice(long now) {
            if (!canPlay(EVENT_KEY, now) || hasSpoken(voiceKey)) return null;
            return voiceKey;
        }

        boolean hasSpoken(String key) {
            return key != null && ("tunnel_with_light".equals(spoken) || key.equals(spoken));
        }

        boolean canPlay(String key, long now) {
            return !EVENT_KEY.equals(key) || (voiceKey != null && valid(now));
        }

        private boolean valid(long now) {
            return fresh(now - requestedAt) && valid.test(requestedAt);
        }

        void started(String key) {
            spoken = key;
        }

        void clear() {
            voiceKey = null;
            spoken = null;
            requestedAt = 0L;
            absentSince = -1L;
        }
    }
}
