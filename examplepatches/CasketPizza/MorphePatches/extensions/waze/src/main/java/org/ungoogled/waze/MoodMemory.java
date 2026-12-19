package org.ungoogled.waze;

/** Main-thread state. The saved preference, not the last server response, owns the pin. */
final class MoodMemory {
    private String displayed = "";
    private long retryAfter;

    String displayed() { return displayed; }

    void picked(String mood) {
        displayed = mood;
        retryAfter = 0;
    }

    String refresh(String incoming, String pin) {
        if (pin == null || pin.isEmpty() || pin.equals(incoming)) {
            if (incoming != null && !incoming.isEmpty()) displayed = incoming;
            retryAfter = 0;
            return null;
        }
        displayed = pin;
        return pin;
    }

    // A rejected native update can immediately trigger another refresh. Do not
    // spin or run a background timer. A matching response ends the reset episode.
    boolean shouldSubmit(long now) {
        if (now < retryAfter) return false;
        retryAfter = now + 30_000;
        return true;
    }
}
