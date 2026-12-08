package app.patchlab.music.aidj;

/**
 * Deterministic safety and pacing gatekeeper for AI DJ interventions.
 * Enforces configured frequency modes (default VERY_FREQUENT: every ~2 tracks, or EVERY_TRACK),
 * rapid-skip backoff, silence mode, and ResourceCostManager budgets.
 */
public final class DjDecisionEngine {

    private long lastInterventionCompletedMs = 0L;
    private int tracksSinceLastIntervention = 0;
    private int tracksSinceLastReplan = 0;
    private int dynamicMinTracks = 3;
    private long dynamicMinIntervalMs = 8 * 60_000L;
    private String lastEvaluatedTrackKey = "";
    private String lastGateReason = "";

    public synchronized String getLastGateReason() {
        return lastGateReason;
    }

    public synchronized void onTrackStarted(DjContextEngine.TrackInfo track) {
        if (track == null || !track.isValid()) return;
        String key = track.identityKey();
        if (key.equals(lastEvaluatedTrackKey)) return;
        lastEvaluatedTrackKey = key;
        tracksSinceLastIntervention++;
        tracksSinceLastReplan++;
    }

    public synchronized void recordInterventionPlayed(int brainNextMinTracks, int brainNextMinMinutes) {
        lastInterventionCompletedMs = System.currentTimeMillis();
        tracksSinceLastIntervention = 0;
        if (brainNextMinTracks >= 2 && brainNextMinTracks <= 12) {
            dynamicMinTracks = brainNextMinTracks;
        }
        if (brainNextMinMinutes >= 3 && brainNextMinMinutes <= 60) {
            dynamicMinIntervalMs = brainNextMinMinutes * 60_000L;
        }
    }

    public synchronized void recordReplanCompleted() {
        tracksSinceLastReplan = 0;
    }

    public synchronized void resetSession() {
        lastInterventionCompletedMs = 0L;
        tracksSinceLastIntervention = 0;
        tracksSinceLastReplan = 0;
        dynamicMinTracks = 3;
        dynamicMinIntervalMs = 8 * 60_000L;
        lastEvaluatedTrackKey = "";
        lastGateReason = "";
    }

    public synchronized boolean shouldReplanQueue(int currentPlannedSize, boolean forced) {
        if (forced) return true;
        return currentPlannedSize <= 1 && tracksSinceLastReplan >= 2;
    }

    public synchronized boolean isSpeechAllowedNow(DjContextEngine.ContextSnapshot snap, int rapidSkipCount, boolean forcedOnDemand) {
        if (!DjSettings.isEnabled()) { lastGateReason = "disabled"; return false; }
        if (snap == null || snap.current == null || !snap.current.isValid()) { lastGateReason = "no_track"; return false; }

        DjSettings.Frequency freq = DjSettings.getFrequency();
        if (freq == DjSettings.Frequency.SILENT) { lastGateReason = "silent_mode"; return false; }
        if (forcedOnDemand) { lastGateReason = "on_demand"; return true; }
        if (freq == DjSettings.Frequency.ON_DEMAND) { lastGateReason = "manual_only"; return false; }

        // Avoid interrupting ultra-short clips (<15s) or frantic spamming (>=4 skips <3.5s apart)
        if (snap.current.durationMs > 0 && snap.current.durationMs < 15_000L) {
            lastGateReason = "short_track";
            return false;
        }
        if (rapidSkipCount >= 4) {
            lastGateReason = "rapid_skip(" + rapidSkipCount + ")";
            return false;
        }

        if (!ResourceCostManager.canConsumeBrainRequest()) {
            lastGateReason = "budget_limit";
            return false;
        }

        long now = System.currentTimeMillis();
        long elapsed = lastInterventionCompletedMs == 0L ? Long.MAX_VALUE : (now - lastInterventionCompletedMs);

        int requiredTracks;
        long requiredIntervalMs;
        if (freq == DjSettings.Frequency.CUSTOM) {
            requiredTracks = 1;
            requiredIntervalMs = DjSettings.getCustomIntervalMinutes() * 60_000L;
        } else if (freq == DjSettings.Frequency.SMART) {
            requiredTracks = Math.max(3, Math.min(6, dynamicMinTracks));
            requiredIntervalMs = Math.max(5 * 60_000L, dynamicMinIntervalMs);
        } else {
            requiredTracks = freq.defaultMinTracks;
            requiredIntervalMs = freq.defaultMinIntervalMs;
        }

        // First track of a session always gets a warm welcome!
        if (lastInterventionCompletedMs == 0L && snap.tracksPlayedInSession >= 1) {
            lastGateReason = "first_track_welcome";
            return true;
        }

        // In EVERY_TRACK mode, speak on every genuinely new track (just guard 8s min gap)
        if (freq == DjSettings.Frequency.EVERY_TRACK) {
            boolean ok = elapsed >= 3_000L;
            lastGateReason = ok ? "every_track_ok" : "cooldown_3s";
            return ok;
        }

        boolean ok = tracksSinceLastIntervention >= requiredTracks && elapsed >= requiredIntervalMs;
        lastGateReason = ok
                ? ("allowed(" + tracksSinceLastIntervention + "/" + requiredTracks + ")")
                : ("wait(" + tracksSinceLastIntervention + "/" + requiredTracks + ", " + (elapsed / 1000) + "s/" + (requiredIntervalMs / 1000) + "s)");
        return ok;
    }

    /**
     * Returns true when the Brain should be strongly instructed to speak on this transition
     * instead of defaulting to silence.
     */
    public synchronized boolean shouldStronglySpeak(String triggerReason) {
        if ("on_demand".equals(triggerReason) || "prefetch_next".equals(triggerReason)) return true;
        if (lastInterventionCompletedMs == 0L) return true;
        DjSettings.Frequency f = DjSettings.getFrequency();
        return f == DjSettings.Frequency.EVERY_TRACK
                || f == DjSettings.Frequency.VERY_FREQUENT
                || f == DjSettings.Frequency.FREQUENT
                || f == DjSettings.Frequency.CUSTOM;
    }
}
