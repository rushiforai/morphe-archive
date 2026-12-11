package app.patchlab.music.aidj;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 5-stage Hybrid Music Recommendation Engine supporting all 8 intelligent modes:
 * Smart Mix, Discovery, My Favorites, Throwback, Mood Session, Surprise Me, Flow Mix, Custom AI Session.
 * Stage 1: Real candidate retrieval (YTM search/radio + verified history).
 * Stage 2: Local filtering (exclusions, duplicates, recent tracks, diversity, mode balance).
 * Stage 3: Compact catalog passed to LLM Brain (assigns verified IDs `cand_01`..`cand_14`).
 * Stage 4: Strict validation rejecting any hallucinated IDs.
 * Stage 5: Deterministic local fallback scorer if LLM is unavailable.
 */
public final class MusicRecommendationEngine {

    private final MusicCandidateRetrieval retrieval;
    private final ListeningProfileEngine profile;

    public MusicRecommendationEngine(MusicCandidateRetrieval retrieval, ListeningProfileEngine profile) {
        this.retrieval = retrieval;
        this.profile = profile;
    }

    /**
     * Stages 1 & 2: Retrieves and locally filters a compact, high-signal, 100% real candidate pool
     * tailored to the active MusicMode, Mood, and optional Custom AI Session prompt.
     */
    public List<MusicCandidateRetrieval.CandidateTrack> buildVerifiedCandidatePool(
            DjContextEngine.ContextSnapshot ctx,
            DjSettings.MusicMode mode,
            DjSettings.Mood mood,
            String customSessionPrompt,
            String sessionFeedbackHint
    ) {
        List<MusicCandidateRetrieval.CandidateTrack> raw = new ArrayList<>();
        String currentVideoId = (ctx != null && ctx.current != null) ? ctx.current.mediaId : "";
        String currentArtist = (ctx != null && ctx.current != null) ? ctx.current.artist : "";

        // 1. Add profile favorites / throwbacks when relevant to mode
        if (mode == DjSettings.MusicMode.MY_FAVORITES || mode == DjSettings.MusicMode.SMART_MIX) {
            for (ListeningProfileEngine.TrackStats ts : profile.getFavoriteTracks(6)) {
                if (MusicCandidateRetrieval.isValidVideoId(ts.videoId)) {
                    raw.add(new MusicCandidateRetrieval.CandidateTrack("", ts.videoId, ts.title, ts.artist, "history_favorite", false));
                }
            }
        }
        if (mode == DjSettings.MusicMode.THROWBACK || mode == DjSettings.MusicMode.SMART_MIX) {
            for (ListeningProfileEngine.TrackStats ts : profile.getThrowbackTracks(6)) {
                if (MusicCandidateRetrieval.isValidVideoId(ts.videoId)) {
                    raw.add(new MusicCandidateRetrieval.CandidateTrack("", ts.videoId, ts.title, ts.artist, "history_throwback", false));
                }
            }
        }

        // 2. Fetch real related radio candidates from current videoId
        if (MusicCandidateRetrieval.isValidVideoId(currentVideoId)
                && mode != DjSettings.MusicMode.CUSTOM_AI_SESSION
                && mode != DjSettings.MusicMode.MOOD_SESSION) {
            raw.addAll(retrieval.fetchRelatedRadio(currentVideoId, 10, profile));
        }

        // 3. Build targeted real YouTube Music search queries based on active mode & mood
        boolean spanish = ctx == null || !"en".equalsIgnoreCase(ctx.resolvedLang);
        List<String> queries = buildQueriesForMode(mode, mood, customSessionPrompt, sessionFeedbackHint, currentArtist, spanish);
        for (String q : queries) {
            raw.addAll(retrieval.searchSongs(q, 8, profile));
            if (raw.size() >= 28) break;
        }

        // Stage 2: Strict local filtering (junk tracks, exclusions, duplicates, recently played, diversity)
        return filterAndAssignCandidateIds(raw, ctx, mode, mood, 14);
    }

    public List<MusicCandidateRetrieval.CandidateTrack> filterAndAssignCandidateIds(
            List<MusicCandidateRetrieval.CandidateTrack> raw,
            DjContextEngine.ContextSnapshot ctx,
            DjSettings.MusicMode mode,
            int maxPoolSize
    ) {
        return filterAndAssignCandidateIds(raw, ctx, mode, DjSettings.getSessionMood(), maxPoolSize);
    }

    public List<MusicCandidateRetrieval.CandidateTrack> filterAndAssignCandidateIds(
            List<MusicCandidateRetrieval.CandidateTrack> raw,
            DjContextEngine.ContextSnapshot ctx,
            DjSettings.MusicMode mode,
            DjSettings.Mood mood,
            int maxPoolSize
    ) {
        Set<String> recentIds = new HashSet<>();
        if (ctx != null) {
            if (ctx.current != null && !ctx.current.mediaId.isEmpty()) recentIds.add(ctx.current.mediaId);
            if (ctx.previous != null && !ctx.previous.mediaId.isEmpty()) recentIds.add(ctx.previous.mediaId);
            if (ctx.recentHistory != null) {
                for (DjContextEngine.TrackInfo t : ctx.recentHistory) {
                    if (!t.mediaId.isEmpty()) recentIds.add(t.mediaId);
                }
            }
        }

        Map<String, MusicCandidateRetrieval.CandidateTrack> dedup = new LinkedHashMap<>();
        Map<String, Integer> artistCount = new HashMap<>();
        int maxPerArtist = DjSettings.getDiversityPercent() >= 60 ? 2 : 3;

        for (MusicCandidateRetrieval.CandidateTrack c : raw) {
            if (c == null || !MusicCandidateRetrieval.isValidVideoId(c.videoId)) continue;
            if (recentIds.contains(c.videoId)) continue;
            if (dedup.containsKey(c.videoId)) continue;
            if (isJunkTrack(c.title, c.artist, mood)) continue;
            if (profile != null && profile.isTrackExcluded(c.videoId, c.title, c.artist)) continue;
            if (mode == DjSettings.MusicMode.DISCOVERY && !c.isDiscovery) continue;

            String aKey = normalizeArtistKey(c.artist);
            int cnt = artistCount.getOrDefault(aKey, 0);
            if (!aKey.isEmpty() && cnt >= maxPerArtist) continue;
            artistCount.put(aKey, cnt + 1);
            dedup.put(c.videoId, c);
        }

        // Assign compact sequential IDs (`cand_01`..`cand_N`) so the LLM selects ONLY verified IDs
        List<MusicCandidateRetrieval.CandidateTrack> indexed = new ArrayList<>();
        int idx = 1;
        for (MusicCandidateRetrieval.CandidateTrack c : dedup.values()) {
            if (indexed.size() >= maxPoolSize) break;
            String cid = String.format(Locale.US, "cand_%02d", idx++);
            indexed.add(new MusicCandidateRetrieval.CandidateTrack(cid, c.videoId, c.title, c.artist, c.source, c.isDiscovery));
        }
        return indexed;
    }

    /**
     * Filters out karaoke tracks, 1-hour loops, slowed+reverb edits, tutorials, interviews,
     * and amateur covers so the DJ mix stays studio-grade.
     */
    static boolean isJunkTrack(String title, String artist, DjSettings.Mood mood) {
        String combined = ((title == null ? "" : title) + " " + (artist == null ? "" : artist))
                .toLowerCase(Locale.ROOT);
        if (combined.contains("karaoke")
                || combined.contains("slowed + reverb")
                || combined.contains("slowed and reverb")
                || combined.contains("slowed & reverb")
                || combined.contains("sped up")
                || combined.contains("nightcore")
                || combined.contains("8d audio")
                || combined.contains("1 hour")
                || combined.contains("10 hours")
                || combined.contains("1 hora")
                || combined.contains("full album")
                || combined.contains("tutorial")
                || combined.contains("reaction")
                || combined.contains("interview")
                || combined.contains("entrevista")
                || combined.contains("podcast")
                || combined.contains("ringtone")
                || combined.contains("piano cover")
                || combined.contains("guitar cover")
                || combined.contains("cover by ")) {
            return true;
        }
        // Allow instrumentals ONLY for Focus or Relax moods
        boolean allowInstrumental = (mood == DjSettings.Mood.FOCUS || mood == DjSettings.Mood.RELAX);
        if (!allowInstrumental && (combined.contains("instrumental version") || combined.contains("(instrumental)")
                || combined.contains("[instrumental]"))) {
            return true;
        }
        return false;
    }

    private static String normalizeArtistKey(String artist) {
        if (artist == null) return "";
        return DjBrainContract.cleanArtistForSpeech(artist).toLowerCase(Locale.ROOT).trim();
    }

    /**
     * Stage 4: Validates LLM-selected candidate IDs strictly against the real pool (zero hallucinations).
     */
    public List<MusicCandidateRetrieval.CandidateTrack> validateSelectedCandidates(
            List<String> requestedIds,
            List<MusicCandidateRetrieval.CandidateTrack> verifiedPool
    ) {
        Map<String, MusicCandidateRetrieval.CandidateTrack> byId = new HashMap<>();
        for (MusicCandidateRetrieval.CandidateTrack c : verifiedPool) {
            byId.put(c.candidateId, c);
        }
        List<MusicCandidateRetrieval.CandidateTrack> approved = new ArrayList<>();
        Set<String> seenVideoIds = new HashSet<>();
        if (requestedIds != null) {
            for (String id : requestedIds) {
                MusicCandidateRetrieval.CandidateTrack hit = byId.get(id);
                if (hit != null && seenVideoIds.add(hit.videoId)) {
                    if (profile == null || !profile.isTrackExcluded(hit.videoId, hit.title, hit.artist)) {
                        approved.add(hit);
                    }
                }
            }
        }
        return approved;
    }

    /**
     * Stage 5 Fallback: Deterministic local recommender used when AI Brain is unavailable or over budget.
     */
    public List<MusicCandidateRetrieval.CandidateTrack> recommendLocally(
            List<MusicCandidateRetrieval.CandidateTrack> verifiedPool,
            DjSettings.MusicMode mode,
            int count
    ) {
        return orderMix(verifiedPool, mode, count, Collections.emptyList());
    }

    List<MusicCandidateRetrieval.CandidateTrack> orderMix(
            List<MusicCandidateRetrieval.CandidateTrack> verifiedPool,
            DjSettings.MusicMode mode, int count, List<String> preferredIds
    ) {
        List<MusicCandidateRetrieval.CandidateTrack> scored = new ArrayList<>(verifiedPool);
        int discPct = DjSettings.getDiscoveryPercent();
        Collections.sort(scored, (a, b) -> Double.compare(scoreCandidate(b, mode, discPct), scoreCandidate(a, mode, discPct)));
        List<MusicCandidateRetrieval.CandidateTrack> ordered = validateSelectedCandidates(preferredIds, verifiedPool);
        ordered.addAll(scored);

        // Deduplicate by videoId & normalized recording key first
        Set<String> ids = new HashSet<>();
        Set<String> recordings = new HashSet<>();
        List<MusicCandidateRetrieval.CandidateTrack> unique = new ArrayList<>();
        for (MusicCandidateRetrieval.CandidateTrack track : ordered) {
            String recording = (DjBrainContract.cleanTrackTitleForSpeech(track.title)
                    + "|" + normalizeArtistKey(track.artist)).toLowerCase(Locale.ROOT);
            if (!ids.contains(track.videoId) && recordings.add(recording)) {
                ids.add(track.videoId);
                unique.add(track);
            }
        }

        // Greedy artist interleaving: NEVER schedule two consecutive tracks by the same artist if any alternative exists!
        List<MusicCandidateRetrieval.CandidateTrack> remaining = new ArrayList<>(unique);
        List<MusicCandidateRetrieval.CandidateTrack> selected = new ArrayList<>();
        String lastArtist = "";
        while (selected.size() < count && !remaining.isEmpty()) {
            int pickIdx = -1;
            for (int i = 0; i < remaining.size(); i++) {
                String aKey = normalizeArtistKey(remaining.get(i).artist);
                if (lastArtist.isEmpty() || aKey.isEmpty() || !aKey.equals(lastArtist)) {
                    pickIdx = i;
                    break;
                }
            }
            if (pickIdx < 0) pickIdx = 0; // fallback only when all remaining share the same artist
            MusicCandidateRetrieval.CandidateTrack chosen = remaining.remove(pickIdx);
            selected.add(chosen);
            lastArtist = normalizeArtistKey(chosen.artist);
        }
        return selected;
    }

    private double scoreCandidate(MusicCandidateRetrieval.CandidateTrack c, DjSettings.MusicMode mode, int discoveryPct) {
        double aff = profile != null ? profile.getArtistAffinity(c.artist) : 0.0;
        switch (mode) {
            case DISCOVERY:
            case SURPRISE_ME:
                return (c.isDiscovery ? 3.0 : 0.0) + Math.min(2.0, aff * 0.4);
            case MY_FAVORITES:
                return aff * 1.5 + ("history_favorite".equals(c.source) ? 2.5 : 0.0);
            case THROWBACK:
                return ("history_throwback".equals(c.source) ? 4.0 : 0.0) + aff;
            case MOOD_SESSION:
            case CUSTOM_AI_SESSION:
                return "ytm_search".equals(c.source) ? 3.0 : 0.0;
            case FLOW_MIX:
                return ("ytm_radio".equals(c.source) ? 2.0 : 0.0) + aff * 0.3;
            case SMART_MIX:
            default:
                double discBonus = c.isDiscovery ? (discoveryPct / 35.0) : 0.8;
                double throwBonus = "history_throwback".equals(c.source) ? 1.4 : 0.0;
                return aff * 0.6 + discBonus + throwBonus;
        }
    }

    private List<String> buildQueriesForMode(
            DjSettings.MusicMode mode, DjSettings.Mood mood,
            String customPrompt, String feedbackHint, String currentArtist, boolean spanish
    ) {
        List<String> q = new ArrayList<>();
        List<String> top = profile != null ? profile.getTopArtists(3) : Collections.emptyList();
        String anchor = !top.isEmpty() ? top.get(0) : currentArtist;
        String moodTerm = (mood == DjSettings.Mood.CUSTOM && !DjSettings.getCustomMoodLabel().isEmpty())
                ? DjSettings.getCustomMoodLabel() : moodQueryTerm(mood, spanish);

        if (mode == DjSettings.MusicMode.CUSTOM_AI_SESSION && customPrompt != null && !customPrompt.isEmpty()) {
            q.add(customPrompt);
            return q;
        }
        if (mode == DjSettings.MusicMode.MOOD_SESSION) {
            q.add(moodTerm);
            if (!anchor.isEmpty()) q.add(moodTerm + " " + anchor);
            return q;
        }
        if (feedbackHint != null && !feedbackHint.isEmpty()) {
            q.add(feedbackHint + (anchor.isEmpty() ? "" : " " + anchor));
        }
        if (mode == DjSettings.MusicMode.DISCOVERY || mode == DjSettings.MusicMode.SURPRISE_ME) {
            if (!anchor.isEmpty()) {
                q.add(spanish ? ("artistas similares a " + anchor + " música nueva")
                        : ("artists similar to " + anchor + " new music"));
            } else {
                q.add(spanish ? "descubrimiento pop urbano indie latino mix" : "indie pop electronic discovery mix");
            }
        } else if (mode == DjSettings.MusicMode.FLOW_MIX) {
            q.add((anchor.isEmpty() ? moodTerm : anchor) + " flow mix");
        } else if (!anchor.isEmpty()) {
            if (mood != null && mood != DjSettings.Mood.AUTO) {
                q.add(anchor + " " + moodTerm);
            }
            q.add(anchor + " mix");
        } else {
            // Ensure fresh sessions with no listening history still retrieve real verified tracks
            q.add(moodTerm + (spanish ? " éxitos" : " top hits"));
        }
        return q;
    }

    private static String moodQueryTerm(DjSettings.Mood mood, boolean spanish) {
        if (mood == null) return spanish ? "buena música mix" : "good vibes music";
        switch (mood) {
            case PARTY: return spanish ? "fiesta rumba baile éxitos" : "party dance club hits";
            case RELAX: return spanish ? "música relajante chill acústico" : "chill relax acoustic lo-fi";
            case WORKOUT: return spanish ? "entrenamiento gym energía alta" : "workout gym high energy";
            case FOCUS: return spanish ? "concentración electrónica instrumental lo-fi" : "deep focus electronic instrumental";
            case TRAVEL: return spanish ? "viaje carretera indie pop" : "road trip driving indie pop";
            case NIGHT: return spanish ? "noche chill R&B synth suave" : "late night chill synth R&B";
            case NOSTALGIA: return spanish ? "clásicos nostalgia éxitos" : "classic throwback hits";
            default: return spanish ? "buena vibra música" : "good vibes music";
        }
    }
}
