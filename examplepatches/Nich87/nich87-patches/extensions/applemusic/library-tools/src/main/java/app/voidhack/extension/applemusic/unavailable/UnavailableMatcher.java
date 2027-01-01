package app.voidhack.extension.applemusic.unavailable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

final class UnavailableMatcher {
    private static final int MAX_SEARCH_OPTIONS = 5;
    private static final int MIN_SEARCH_SCORE = 35;
    private static final Pattern NON_WORD = Pattern.compile("[^\\p{L}\\p{Nd}]+");
    private static final Pattern ARTIST_SEPARATORS = Pattern.compile(
            "(?i)(?:\\s*(?:&|＆|,|、|・|/|×|feat\\.?|ft\\.?|featuring|from|with|cv[:：.]?|\\(|\\)|（|）)\\s*|\\s+)");
    private static final List<String> VARIANT_MARKERS = Arrays.asList(
            "off vocal", "offvocal", "instrumental", "inst.", "(inst)", "karaoke", "minus one",
            "remix", "live", "acoustic", "tv size", "tvsize", "short ver", "game size", "cover",
            "オルゴール", "ピアノ", "カラオケ", "インスト", "伴奏", "ライブ", "アコースティック", "カバー");

    private UnavailableMatcher() {}

    static List<UnavailableModels.ReplacementOption> buildReplacementOptions(
            UnavailableModels.UnavailableTrack track,
            List<UnavailableModels.ReplacementOption> equivalents,
            List<UnavailableModels.ReplacementOption> isrcAlternatives,
            List<UnavailableModels.ReplacementOption> searchFallbacks,
            Set<String> availableLibraryCatalogIds) {
        Map<String, UnavailableModels.ReplacementOption> merged = new LinkedHashMap<>();
        if (equivalents != null) {
            for (UnavailableModels.ReplacementOption opt : equivalents) {
                addMerged(merged, track, opt, UnavailableModels.MatchSource.EQUIVALENT, 1000, availableLibraryCatalogIds);
            }
        }
        if (isrcAlternatives != null) {
            List<UnavailableModels.ReplacementOption> sortedIsrc = new ArrayList<>(isrcAlternatives);
            sortedIsrc.sort(Comparator
                    .comparing((UnavailableModels.ReplacementOption o) -> !availableLibraryCatalogIds.contains(o.catalogId))
                    .thenComparing(o -> o.releaseDate.isEmpty() ? "9999" : o.releaseDate)
                    .thenComparing(o -> o.album));
            for (UnavailableModels.ReplacementOption opt : sortedIsrc) {
                addMerged(merged, track, opt, UnavailableModels.MatchSource.ISRC, 900, availableLibraryCatalogIds);
            }
        }
        if (merged.isEmpty() && searchFallbacks != null) {
            for (UnavailableModels.ReplacementOption opt : rankSearchCandidates(track, searchFallbacks, availableLibraryCatalogIds)) {
                merged.putIfAbsent(opt.catalogId, opt);
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(merged.values()));
    }

    private static void addMerged(Map<String, UnavailableModels.ReplacementOption> target,
                                  UnavailableModels.UnavailableTrack track,
                                  UnavailableModels.ReplacementOption option,
                                  UnavailableModels.MatchSource source,
                                  int baseScore,
                                  Set<String> availableLibraryCatalogIds) {
        if (option == null || option.catalogId.isEmpty() || option.catalogId.equals(track.catalogId)) return;
        if (target.containsKey(option.catalogId)) return;
        boolean inLib = availableLibraryCatalogIds != null && availableLibraryCatalogIds.contains(option.catalogId);
        target.put(option.catalogId, option.withSourceAndLibrary(source, inLib, baseScore));
    }

    static List<UnavailableModels.ReplacementOption> rankSearchCandidates(
            UnavailableModels.UnavailableTrack track,
            List<UnavailableModels.ReplacementOption> raw,
            Set<String> availableLibraryCatalogIds) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        Map<String, UnavailableModels.ReplacementOption> bestById = new LinkedHashMap<>();
        for (UnavailableModels.ReplacementOption option : raw) {
            if (option == null || option.catalogId.isEmpty() || option.catalogId.equals(track.catalogId)) continue;
            if (option.musicVideo != track.musicVideo) continue;
            int score = scoreCandidate(track, option);
            if (score < MIN_SEARCH_SCORE) continue;
            boolean inLib = availableLibraryCatalogIds != null && availableLibraryCatalogIds.contains(option.catalogId);
            UnavailableModels.ReplacementOption scored = option.withSourceAndLibrary(
                    UnavailableModels.MatchSource.SEARCH, inLib, score);
            UnavailableModels.ReplacementOption existing = bestById.get(scored.catalogId);
            if (existing == null || scored.score > existing.score) {
                bestById.put(scored.catalogId, scored);
            }
        }
        List<UnavailableModels.ReplacementOption> ranked = new ArrayList<>(bestById.values());
        ranked.sort((a, b) -> {
            int byScore = Integer.compare(b.score, a.score);
            if (byScore != 0) return byScore;
            int byLib = Boolean.compare(b.alreadyInLibrary, a.alreadyInLibrary);
            if (byLib != 0) return byLib;
            return a.catalogId.compareTo(b.catalogId);
        });
        if (ranked.size() > MAX_SEARCH_OPTIONS) {
            return Collections.unmodifiableList(new ArrayList<>(ranked.subList(0, MAX_SEARCH_OPTIONS)));
        }
        return Collections.unmodifiableList(ranked);
    }

    static int scoreCandidate(UnavailableModels.UnavailableTrack track, UnavailableModels.ReplacementOption candidate) {
        String origTitle = normalizeLoose(track.title);
        String candTitle = normalizeLoose(candidate.title);
        if (origTitle.isEmpty() || candTitle.isEmpty()) return 0;

        int score = 0;
        if (origTitle.equals(candTitle)) {
            score += 60;
        } else {
            String origCore = stripBrackets(track.title);
            String candCore = stripBrackets(candidate.title);
            if (!origCore.isEmpty() && origCore.equals(candCore)) {
                score += 48;
            } else if (candTitle.contains(origTitle) || origTitle.contains(candTitle)) {
                int minLen = Math.min(origTitle.length(), candTitle.length());
                int maxLen = Math.max(origTitle.length(), candTitle.length());
                score += (minLen * 38) / Math.max(1, maxLen);
            } else {
                int overlap = tokenOverlapScore(track.title, candidate.title, 32);
                if (overlap < 16) return 0;
                score += overlap;
            }
        }

        // Guard against instrumental / off-vocal / live / remix / tv-size mismatches
        if (hasMismatchedVariant(track.title, candidate.title)) {
            score -= 65;
        }

        // Artist similarity (handles "れみ from STAR☆ANIS" vs "れみ & STAR☆ANIS")
        if (!track.artist.isEmpty() && !candidate.artist.isEmpty()) {
            String origArtist = normalizeLoose(track.artist);
            String candArtist = normalizeLoose(candidate.artist);
            if (origArtist.equals(candArtist)) {
                score += 25;
            } else {
                Set<String> origTokens = artistTokens(track.artist);
                Set<String> candTokens = artistTokens(candidate.artist);
                int shared = 0;
                for (String token : origTokens) {
                    if (candTokens.contains(token)) shared++;
                }
                if (shared > 0) {
                    int denom = Math.max(1, Math.min(origTokens.size(), candTokens.size()));
                    score += Math.min(22, (shared * 22) / denom);
                } else {
                    score -= 15;
                }
            }
        }

        // Duration closeness (critical to reject TV-size / short edits)
        long candSeconds = candidate.durationSeconds();
        if (track.durationSeconds > 0L && candSeconds > 0L) {
            long diff = Math.abs(candSeconds - track.durationSeconds);
            if (diff <= 3L) score += 20;
            else if (diff <= 8L) score += 12;
            else if (diff <= 15L) score += 4;
            else if (diff > 30L) score -= 30;
        }

        // Slight preference if album matches loosely (re-issue of same album)
        String origAlbum = normalizeLoose(track.album);
        String candAlbum = normalizeLoose(candidate.album);
        if (!origAlbum.isEmpty() && origAlbum.equals(candAlbum)) {
            score += 6;
        }

        return score;
    }

    static boolean hasMismatchedVariant(String originalTitle, String candidateTitle) {
        String origLower = Normalizer.normalize(originalTitle == null ? "" : originalTitle, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT);
        String candLower = Normalizer.normalize(candidateTitle == null ? "" : candidateTitle, Normalizer.Form.NFKC)
                .toLowerCase(Locale.ROOT);
        for (String marker : VARIANT_MARKERS) {
            boolean inOrig = origLower.contains(marker);
            boolean inCand = candLower.contains(marker);
            if (inCand && !inOrig) return true;
        }
        return false;
    }

    static String normalizeLoose(String text) {
        if (text == null || text.isEmpty()) return "";
        String normalized = Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        return NON_WORD.matcher(normalized).replaceAll("");
    }

    private static String stripBrackets(String text) {
        if (text == null || text.isEmpty()) return "";
        String nfkc = Normalizer.normalize(text, Normalizer.Form.NFKC);
        String stripped = nfkc.replaceAll("\\([^)]*\\)", " ")
                .replaceAll("\\[[^\\]]*\\]", " ")
                .replaceAll("【[^】]*】", " ")
                .replaceAll("〜[^〜]*〜", " ");
        return normalizeLoose(stripped);
    }

    static Set<String> artistTokens(String artist) {
        Set<String> tokens = new LinkedHashSet<>();
        if (artist == null || artist.isEmpty()) return tokens;
        String nfkc = Normalizer.normalize(artist, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        for (String part : ARTIST_SEPARATORS.split(nfkc)) {
            String clean = NON_WORD.matcher(part).replaceAll("");
            if (!clean.isEmpty()) tokens.add(clean);
        }
        return tokens;
    }

    private static int tokenOverlapScore(String a, String b, int maxScore) {
        Set<String> tokensA = artistTokens(a);
        Set<String> tokensB = artistTokens(b);
        if (tokensA.isEmpty() || tokensB.isEmpty()) return 0;
        int shared = 0;
        for (String token : tokensA) {
            if (tokensB.contains(token)) shared++;
        }
        return (shared * maxScore) / Math.max(tokensA.size(), tokensB.size());
    }

    static final class PlaylistReplacementPlan {
        final List<Long> newOrderedPids;
        final int replacedSlots;
        final boolean changed;

        PlaylistReplacementPlan(List<Long> newOrderedPids, int replacedSlots, boolean changed) {
            this.newOrderedPids = Collections.unmodifiableList(new ArrayList<>(newOrderedPids));
            this.replacedSlots = replacedSlots;
            this.changed = changed;
        }
    }

    /**
     * Replaces unavailable track persistent IDs in-place at their exact playlist indices.
     * If a replacement PID is already present as a live untouched entry in the same playlist,
     * avoids introducing a duplicate entry while still removing the dead slot.
     */
    static PlaylistReplacementPlan planPlaylistReplacement(List<Long> currentPids, Map<Long, Long> oldToNewPid) {
        if (currentPids == null || currentPids.isEmpty() || oldToNewPid == null || oldToNewPid.isEmpty()) {
            return new PlaylistReplacementPlan(currentPids == null ? Collections.emptyList() : currentPids, 0, false);
        }
        Set<Long> untouchedExisting = new LinkedHashSet<>();
        for (Long pid : currentPids) {
            if (pid != null && !oldToNewPid.containsKey(pid)) {
                untouchedExisting.add(pid);
            }
        }
        Set<Long> emittedReplacements = new LinkedHashSet<>();
        List<Long> result = new ArrayList<>(currentPids.size());
        int replacedSlots = 0;
        boolean changed = false;
        for (Long pid : currentPids) {
            if (pid == null) continue;
            Long replacement = oldToNewPid.get(pid);
            if (replacement == null) {
                result.add(pid);
                continue;
            }
            changed = true;
            replacedSlots++;
            if (untouchedExisting.contains(replacement) || !emittedReplacements.add(replacement)) {
                // Already present in this playlist: drop dead duplicate slot.
                continue;
            }
            result.add(replacement);
        }
        return new PlaylistReplacementPlan(result, replacedSlots, changed);
    }
}
