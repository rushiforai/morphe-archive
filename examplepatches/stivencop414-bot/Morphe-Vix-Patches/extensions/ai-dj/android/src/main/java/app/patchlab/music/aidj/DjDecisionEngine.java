package app.patchlab.music.aidj;

/**
 * Deterministic safety and pacing gatekeeper for Ambient Host AI DJ interventions.
 * Coordinates both track-change interventions AND mid-song ambient check-ins
 * without ever spamming or colliding.
 */
public final class DjDecisionEngine {

    private long lastInterventionCompletedMs = 0L;
    private int tracksSinceLastIntervention = 0;
    private int tracksSinceLastReplan = 0;
    private int dynamicMinTracks = 2;
    private long dynamicMinIntervalMs = 3 * 60_000L;
    private String lastEvaluatedTrackKey = "";
    private String lastMidSongTrackKey = "";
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
        if (brainNextMinTracks >= 2 && brainNextMinTracks <= 8) {
            dynamicMinTracks = brainNextMinTracks;
        }
        if (brainNextMinMinutes >= 2 && brainNextMinMinutes <= 30) {
            dynamicMinIntervalMs = brainNextMinMinutes * 60_000L;
        }
    }

    public synchronized void recordMidSongTriggered(String trackKey) {
        if (trackKey != null) lastMidSongTrackKey = trackKey;
    }

    public synchronized void recordReplanCompleted() {
        tracksSinceLastReplan = 0;
    }

    public synchronized void resetSession() {
        lastInterventionCompletedMs = 0L;
        tracksSinceLastIntervention = 0;
        tracksSinceLastReplan = 0;
        dynamicMinTracks = 2;
        dynamicMinIntervalMs = 3 * 60_000L;
        lastEvaluatedTrackKey = "";
        lastMidSongTrackKey = "";
        lastGateReason = "";
    }

    public synchronized boolean shouldReplanQueue(int currentPlannedSize, boolean forced) {
        if (forced) return true;
        return DjSettings.isAllowQueueAutomation() && currentPlannedSize <= 1 && tracksSinceLastReplan >= 2;
    }

    /**
     * Checks whether a brief mid-song ambient vibe intervention should fire right over the current track.
     * Enforces max 1 mid-song check-in per song, lets the song breathe first (>=26s played),
     * stays clear of track endings (>=24s remaining), and respects configured frequency cooldown.
     */
    public synchronized boolean isMidSongSpeechAllowedNow(
            DjContextEngine.ContextSnapshot snap, long positionMs, long durationMs
    ) {
        return isMidSongSpeechAllowedNow(snap, positionMs, durationMs, false);
    }

    public synchronized boolean isMidSongSpeechAllowedNow(
            DjContextEngine.ContextSnapshot snap, long positionMs, long durationMs, boolean trackWasRewound
    ) {
        if (!DjSettings.isEnabled()) return false;
        if (!DjSettings.isAllowMidSongInterrupt()) return false;
        if (snap == null || snap.current == null || !snap.current.isValid()) return false;

        DjSettings.Frequency freq = DjSettings.getFrequency();
        if (freq == DjSettings.Frequency.SILENT || freq == DjSettings.Frequency.ON_DEMAND) return false;

        // Smart Respect (#4): never interrupt mid-song if listener rewound to replay a part,
        // or on short emotional/intro tracks (< 75s) when Smart Respect is enabled!
        if (DjSettings.isSmartRespectEnabled()) {
            if (trackWasRewound) {
                lastGateReason = "smart_respect_rewind";
                return false;
            }
            if (durationMs > 0L && durationMs < 75_000L) {
                lastGateReason = "smart_respect_short";
                return false;
            }
        }

        String curKey = snap.current.identityKey();
        if (curKey.equals(lastMidSongTrackKey)) return false;

        // Only intervene mid-song on real tracks (>= 55s), after letting intro breathe (>= 28s),
        // and well before outro/pre-transition window (>= 26s remaining)
        if (durationMs < 55_000L) return false;
        long targetWindowStart = Math.max(28_000L, Math.min(55_000L, (long) (durationMs * 0.34)));
        long remaining = durationMs - positionMs;
        if (positionMs < targetWindowStart || remaining < 26_000L) return false;

        long now = System.currentTimeMillis();
        long elapsed = lastInterventionCompletedMs == 0L ? Long.MAX_VALUE : (now - lastInterventionCompletedMs);
        long cooldownMs = (freq == DjSettings.Frequency.CUSTOM)
                ? Math.max(45_000L, DjSettings.getCustomIntervalMinutes() * 60_000L)
                : freq.defaultMidSongCooldownMs;
        if (elapsed < cooldownMs) return false;

        lastGateReason = "mid_song_ambient_ok";
        return true;
    }

    public synchronized boolean isSpeechAllowedNow(DjContextEngine.ContextSnapshot snap, int rapidSkipCount, boolean forcedOnDemand) {
        if (!DjSettings.isEnabled()) { lastGateReason = "disabled"; return false; }
        if (snap == null || snap.current == null || !snap.current.isValid()) { lastGateReason = "no_track"; return false; }

        DjSettings.Frequency freq = DjSettings.getFrequency();
        if (freq == DjSettings.Frequency.SILENT) { lastGateReason = "silent_mode"; return false; }
        if (forcedOnDemand) { lastGateReason = "on_demand"; return true; }
        if (freq == DjSettings.Frequency.ON_DEMAND) { lastGateReason = "manual_only"; return false; }

        // Avoid interrupting ultra-short clips (<15s) or frantic skipping (>=4 skips <3.5s apart)
        if (snap.current.durationMs > 0 && snap.current.durationMs < 15_000L) {
            lastGateReason = "short_track";
            return false;
        }
        if (rapidSkipCount >= 4) {
            lastGateReason = "rapid_skip(" + rapidSkipCount + ")";
            return false;
        }

        long now = System.currentTimeMillis();
        long elapsed = lastInterventionCompletedMs == 0L ? Long.MAX_VALUE : (now - lastInterventionCompletedMs);

        // First track of a session always gets a warm welcome!
        if (lastInterventionCompletedMs == 0L && snap.tracksPlayedInSession >= 1) {
            lastGateReason = "first_track_welcome";
            return true;
        }

        // In EVERY_TRACK mode, speak on every genuinely new track (just guard 8s min gap)
        if (freq == DjSettings.Frequency.EVERY_TRACK) {
            boolean ok = elapsed >= 8_000L;
            lastGateReason = ok ? "every_track_ok" : "cooldown_8s";
            return ok;
        }

        int requiredTracks;
        long requiredIntervalMs;
        if (freq == DjSettings.Frequency.CUSTOM) {
            requiredTracks = 1;
            requiredIntervalMs = DjSettings.getCustomIntervalMinutes() * 60_000L;
        } else if (freq == DjSettings.Frequency.SMART) {
            requiredTracks = Math.max(2, Math.min(5, dynamicMinTracks));
            requiredIntervalMs = Math.max(3 * 60_000L, dynamicMinIntervalMs);
        } else {
            requiredTracks = freq.defaultMinTracks;
            requiredIntervalMs = freq.defaultMinIntervalMs;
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
        if ("on_demand".equals(triggerReason)
                || "prefetch_next".equals(triggerReason)
                || "mid_song_ambient".equals(triggerReason)
                || "session_start".equals(triggerReason)) {
            return true;
        }
        if (lastInterventionCompletedMs == 0L) return true;
        DjSettings.Frequency f = DjSettings.getFrequency();
        return f == DjSettings.Frequency.EVERY_TRACK
                || f == DjSettings.Frequency.VERY_FREQUENT
                || f == DjSettings.Frequency.FREQUENT
                || f == DjSettings.Frequency.MODERATE
                || f == DjSettings.Frequency.SMART
                || f == DjSettings.Frequency.CUSTOM;
    }
}
