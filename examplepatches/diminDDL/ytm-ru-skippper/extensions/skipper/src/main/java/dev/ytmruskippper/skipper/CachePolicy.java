package dev.ytmruskippper.skipper;

import java.util.concurrent.TimeUnit;

/**
 * When cached artists expire. An entry is dropped once nobody has read it for the time to live,
 * and every read restarts that time. An entry that was last confirmed with MusicBrainz longer ago
 * than the maximum age is still used, but has to be confirmed again.
 */
final class CachePolicy {
    /** Artists without a country are confirmed sooner, since MusicBrainz may have added them. */
    static final long MAX_UNKNOWN_AGE_MS = TimeUnit.DAYS.toMillis(7);

    final long timeToLiveMs;
    final long maxAgeMs;

    CachePolicy(long timeToLiveMs, long maxAgeMs) {
        this.timeToLiveMs = timeToLiveMs;
        this.maxAgeMs = maxAgeMs;
    }

    boolean isExpired(long now, long lastRead) {
        return now - lastRead > timeToLiveMs;
    }

    boolean needsConfirmation(long now, long lastConfirmed, boolean hasCountry) {
        long limit = hasCountry ? maxAgeMs : Math.min(maxAgeMs, MAX_UNKNOWN_AGE_MS);
        // A confirmation from the future means that the device clock was changed.
        return now - lastConfirmed > limit || lastConfirmed > now;
    }
}
