/*
 * [INPUT]: Netflix 字幕軌與語言偏好
 * [OUTPUT]: 可辨識的軌名、可顯示軌與排序後的下載候選
 * [POS]: 橋接層與下載器共用的選軌規則
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Pure-Java track filtering, ordered multi-CDN downloadable candidate lists, and auto-selection.
 */
public final class TrackSelector {
    public static final String PROFILE_WEBVTT = "webvtt-lssdh-ios8";
    public static final String PROFILE_IMSC = "imsc1.1";
    public static final String PROFILE_DFXP = "dfxp-ls-sdh";
    public static final String PROFILE_IMAGE_CMISC = "nflx-cmisc";

    public static final List<String> PROFILE_PRIORITY = Collections.unmodifiableList(
            Arrays.asList(PROFILE_WEBVTT, PROFILE_IMSC, PROFILE_DFXP));

    private static final Pattern PLACEHOLDER = Pattern.compile(
            "forced[ _-]*narrative|(?:^|[^a-z])(?:none|off|forced|fn)(?:$|[^a-z])", Pattern.CASE_INSENSITIVE);

    private TrackSelector() {}

    public static final class DownloadCandidate {
        public final String profile;
        public final String url;

        public DownloadCandidate(String profile, String url) {
            this.profile = profile;
            this.url = url;
        }
    }

    public static final class TrackInfo {
        public final String newTrackId;
        public final String language;
        public final String languageDescription;
        public final String trackType;
        public final boolean isForcedNarrative;
        public final boolean isNoneTrack;
        public final boolean isHydrated;
        private final boolean placeholder;
        public final Map<String, List<String>> profileUrls;
        public final List<String> encodingProfileNames;

        public TrackInfo(
                String newTrackId,
                String language,
                String languageDescription,
                String trackType,
                boolean isForcedNarrative,
                boolean isNoneTrack,
                boolean isHydrated,
                Map<String, List<String>> profileUrls,
                List<String> encodingProfileNames) {
            this.newTrackId = newTrackId == null ? "" : newTrackId;
            this.language = language == null ? "" : language;
            this.languageDescription = languageDescription == null ? "" : languageDescription;
            this.trackType = trackType == null ? "" : trackType;
            this.isForcedNarrative = isForcedNarrative;
            this.isNoneTrack = isNoneTrack;
            this.isHydrated = isHydrated;
            this.placeholder = detectPlaceholder();
            this.profileUrls = profileUrls == null ? Collections.<String, List<String>>emptyMap() : profileUrls;
            this.encodingProfileNames = encodingProfileNames == null ? Collections.<String>emptyList() : encodingProfileNames;
        }

        public boolean isSdh() {
            String tt = trackType.toUpperCase(Locale.US);
            return tt.equals("CC") || tt.contains("ASSISTIVE") || tt.contains("SDH") || tt.contains("CLOSED_CAPTION");
        }

        boolean isPlaceholder() {
            return placeholder;
        }

        private boolean detectPlaceholder() {
            String name = languageDescription.trim();
            return isForcedNarrative || isNoneTrack || newTrackId.trim().isEmpty() || language.trim().isEmpty()
                    || PLACEHOLDER.matcher(newTrackId).find() || PLACEHOLDER.matcher(trackType).find()
                    || PLACEHOLDER.matcher(language).find() || name.equalsIgnoreCase("Off")
                    || name.equalsIgnoreCase("None") || name.equals("關閉") || name.equals("关闭");
        }

        private String name() {
            return languageDescription.trim().isEmpty() ? language.toUpperCase(Locale.US) : languageDescription.trim();
        }

        public String displayLabel() {
            if (!isSdh()) return name();
            return name() + (trackType.equalsIgnoreCase("CC") || trackType.toUpperCase(Locale.US).contains("CLOSED_CAPTION")
                    ? " [CC]" : " [SDH]");
        }

        public String shortCode() {
            if (language.isEmpty()) {
                return "ON";
            }
            int dash = language.indexOf('-');
            String code = dash > 0 ? language.substring(0, dash) : language;
            return code.toUpperCase(Locale.US);
        }
    }

    static List<String> labels(List<TrackInfo> tracks) {
        List<String> labels = new ArrayList<>();
        for (TrackInfo track : tracks) {
            boolean sameName = false;
            boolean differentLocale = false;
            for (TrackInfo other : tracks) {
                if (track == other || !track.name().equals(other.name())) continue;
                sameName = true;
                if (!track.language.equalsIgnoreCase(other.language)) differentLocale = true;
            }
            String label = sameName ? track.displayLabel() : track.name();
            if (differentLocale) label += " [" + track.language + "]";
            labels.add(label);
        }
        return labels;
    }

    public static List<TrackInfo> filterDisplayableTracks(List<TrackInfo> tracks) {
        Map<String, TrackInfo> unique = new LinkedHashMap<>();
        if (tracks == null) return new ArrayList<>();
        for (TrackInfo track : tracks) {
            if (!hasSupportedTextProfile(track)) continue;
            String key = track.language.toLowerCase(Locale.US) + ":" + track.displayLabel();
            TrackInfo previous = unique.get(key);
            if (previous == null || (!previous.isHydrated && track.isHydrated)) {
                unique.put(key, track);
            }
        }
        return new ArrayList<>(unique.values());
    }

    public static boolean hasSupportedTextProfile(TrackInfo track) {
        if (track == null || track.isPlaceholder()) {
            return false;
        }
        if (!pickDownloadCandidates(track).isEmpty()) {
            return true;
        }
        if (!track.isHydrated) {
            if (track.encodingProfileNames.isEmpty()) {
                return true;
            }
            for (int i = 0; i < PROFILE_PRIORITY.size(); i++) {
                if (track.encodingProfileNames.contains(PROFILE_PRIORITY.get(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static DownloadCandidate pickDownloadCandidate(TrackInfo track) {
        List<DownloadCandidate> list = pickDownloadCandidates(track);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Returns all valid downloadable candidates ordered by profile priority:
     * webvtt-lssdh-ios8 -> imsc1.1 -> dfxp-ls-sdh, preserving CDN order within each profile.
     * Excludes nflx-cmisc, nflx://dummy, non-HTTP(S) schemes, and live SegmentTemplate markers.
     */
    public static List<DownloadCandidate> pickDownloadCandidates(TrackInfo track) {
        if (track == null || track.isPlaceholder()) {
            return Collections.emptyList();
        }
        List<DownloadCandidate> candidates = new ArrayList<DownloadCandidate>();
        Set<String> seenUrls = new HashSet<String>();
        for (int i = 0; i < PROFILE_PRIORITY.size(); i++) {
            String profile = PROFILE_PRIORITY.get(i);
            if (PROFILE_IMAGE_CMISC.equalsIgnoreCase(profile)) {
                continue;
            }
            List<String> urls = track.profileUrls.get(profile);
            if (urls == null || urls.isEmpty()) {
                continue;
            }
            for (int j = 0; j < urls.size(); j++) {
                String url = urls.get(j);
                if (isValidSubtitleUrl(url)) {
                    String trimmed = url.trim();
                    if (seenUrls.add(trimmed)) {
                        candidates.add(new DownloadCandidate(profile, trimmed));
                    }
                }
            }
        }
        return candidates;
    }

    public static boolean isValidSubtitleUrl(String url) {
        if (url == null) {
            return false;
        }
        String trimmed = url.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        String lower = trimmed.toLowerCase(Locale.US);
        if (lower.startsWith("nflx://")) {
            return false;
        }
        if (!(lower.startsWith("https://") || lower.startsWith("http://"))) {
            return false;
        }
        if (lower.contains("segmenttemplate") || lower.contains("$number$") || lower.contains("$time$")) {
            return false;
        }
        return true;
    }

    /**
     * Selects the best matching track for a saved preferred language + SDH preference.
     * Prefers exact language matches, falling back to base language tag.
     */
    public static TrackInfo selectPreferredTrack(List<TrackInfo> tracks, String preferredLanguage, boolean preferSdh) {
        if (tracks == null || tracks.isEmpty() || preferredLanguage == null || preferredLanguage.trim().isEmpty()) {
            return null;
        }
        String target = preferredLanguage.trim().toLowerCase(Locale.US);
        String targetBase = baseLang(target);

        TrackInfo best = null;
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < tracks.size(); i++) {
            TrackInfo t = tracks.get(i);
            if (!hasSupportedTextProfile(t)) {
                continue;
            }
            String lang = t.language.trim().toLowerCase(Locale.US);
            int score;
            if (lang.equals(target)) {
                score = 100;
            } else if (!targetBase.isEmpty() && baseLang(lang).equals(targetBase)) {
                score = 60;
            } else {
                continue;
            }
            if (t.isSdh() == preferSdh) {
                score += 20;
            }
            if (t.isHydrated && !pickDownloadCandidates(t).isEmpty()) {
                score += 5;
            }
            if (score > bestScore) {
                bestScore = score;
                best = t;
            }
        }
        return best;
    }

    private static String baseLang(String lang) {
        int dash = lang.indexOf('-');
        int underscore = lang.indexOf('_');
        int cut = -1;
        if (dash >= 0 && underscore >= 0) {
            cut = Math.min(dash, underscore);
        } else if (dash >= 0) {
            cut = dash;
        } else if (underscore >= 0) {
            cut = underscore;
        }
        return cut > 0 ? lang.substring(0, cut) : lang;
    }
}
