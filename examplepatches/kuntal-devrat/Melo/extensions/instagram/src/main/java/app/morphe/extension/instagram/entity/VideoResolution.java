/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import app.morphe.extension.crimera.legacydownloader.MediaType;

/** One resolution in the chooser, retaining its other renditions for download retries. */
public final class VideoResolution implements MediaInterface {
    private final int resolution;
    private final List<VideoVariant> candidates;
    private final Map<VideoVariant, Long> pixels;

    private VideoResolution(int resolution, List<VideoVariant> candidates, Map<VideoVariant, Long> pixels) {
        this.resolution = resolution;
        this.pixels = pixels;
        this.candidates = Collections.unmodifiableList(rankByQuality(candidates));
    }

    public static List<VideoResolution> group(List<? extends VideoVariant> variants) throws Exception {
        Map<VideoVariant, Long> pixels = new IdentityHashMap<>();
        Map<Integer, List<VideoVariant>> groups = new TreeMap<>(Collections.reverseOrder());
        for (VideoVariant variant : variants) {
            if (variant == null) continue;
            try {
                String url = variant.getUrl();
                if (url == null || url.trim().isEmpty()) continue;
                Integer width = variant.getWidth();
                Integer height = variant.getHeight();
                int size = width == null || height == null ? 0 : Math.max(0, Math.min(width, height));
                pixels.put(variant, size == 0 ? 0L : (long) width * height);
                groups.computeIfAbsent(size, ignored -> new ArrayList<>()).add(variant);
            } catch (Exception | LinkageError ignored) {
                // One unreadable rendition must not hide the remaining resolutions.
            }
        }
        List<VideoResolution> result = new ArrayList<>();
        for (Map.Entry<Integer, List<VideoVariant>> entry : groups.entrySet()) {
            result.add(new VideoResolution(entry.getKey(), entry.getValue(), pixels));
        }
        return result;
    }

    private static long highFrameRate(VideoVariant video) {
        double fps = video.getFrameRate();
        long rounded = Double.isFinite(fps) ? Math.round(fps) : 0;
        // 59.94 and 60 are peers. Don't favour 30 over 24 or an unlabelled file.
        return rounded >= 48 ? rounded : 0;
    }

    private static boolean hasBetterAlternative(VideoVariant video, List<VideoVariant> alternatives) {
        for (VideoVariant other : alternatives) {
            if (other != video && better(other, video)) return true;
        }
        return false;
    }

    private List<VideoVariant> rankByQuality(List<VideoVariant> variants) {
        List<VideoVariant> remaining = new ArrayList<>(variants);
        List<VideoVariant> ranked = new ArrayList<>(variants.size());
        while (!remaining.isEmpty()) {
            // Re-evaluate after each removal to keep the chooser's order when some scores are missing.
            int best = 0;
            for (int i = 0; i < remaining.size(); i++) {
                if (!hasBetterAlternative(remaining.get(i), remaining)) {
                    best = i;
                    break;
                }
            }
            ranked.add(remaining.remove(best));
        }
        ranked.sort(Comparator.comparingLong((VideoVariant video) -> pixels.get(video)).reversed());
        return ranked;
    }

    /** Includes track formats read from cached progressive videos on the download worker. */
    public List<List<VideoVariant>> qualityTiers(boolean preferQuality) {
        return qualityTiers(preferQuality, false);
    }

    /**
     * Groups candidates into quality tiers. When {@code preferCompatible} is true, SDR H.264
     * renditions (preferring AAC / progressive MP4) outrank H.265, VP9, AV1, and HDR at the same
     * resolution so saved files play reliably in WhatsApp and CapCut.
     */
    public List<List<VideoVariant>> qualityTiers(boolean preferQuality, boolean preferCompatible) {
        if (preferCompatible) {
            List<VideoVariant> sorted = new ArrayList<>(candidates);
            sorted.sort(Comparator.comparingInt(VideoResolution::compatibilityRank)
                    .thenComparing(Comparator.comparingLong((VideoVariant video) -> pixels.get(video)).reversed())
                    .thenComparing(Comparator.comparingLong(VideoResolution::highFrameRate).reversed())
                    .thenComparing(Comparator.comparingInt(VideoVariant::getBitrate).reversed()));
            List<List<VideoVariant>> tiers = new ArrayList<>(sorted.size());
            for (VideoVariant v : sorted) tiers.add(Collections.singletonList(v));
            return tiers;
        }
        if (!preferQuality) return Collections.singletonList(rankByQuality(candidates));
        Comparator<VideoVariant> picture = Comparator.<VideoVariant>comparingLong(pixels::get)
                .thenComparingLong(VideoResolution::highFrameRate);
        List<VideoVariant> remaining = new ArrayList<>(candidates);
        remaining.sort(picture.reversed());
        List<List<VideoVariant>> result = new ArrayList<>();
        while (!remaining.isEmpty()) {
            int end = 1;
            while (end < remaining.size() && picture.compare(remaining.get(0), remaining.get(end)) == 0) end++;
            List<VideoVariant> peers = remaining.subList(0, end);
            // Missing scores make this a partial comparison. Only known differences outrank a cache hit.
            List<VideoVariant> tier = new ArrayList<>();
            for (VideoVariant video : peers) {
                if (!hasBetterAlternative(video, peers)) tier.add(video);
            }
            // Contradictory metadata can form a cycle. Keep the original order within the tie.
            if (tier.isEmpty()) tier.addAll(peers);
            result.add(tier);
            peers.removeAll(tier);
        }
        return result;
    }

    /** Lower is more compatible with WhatsApp / CapCut. */
    public static int compatibilityRank(VideoVariant video) {
        if (video == null) return 99;
        if (video.isHdr()) return 10;
        String codec = video.getVideoCodec();
        boolean isProgressive = !(video instanceof DashVideoData);
        boolean hasSafeAudio = video.getAudioUrl() == null
                || video.getAudioCodec().isEmpty()
                || "audio/mp4a-latm".equals(video.getAudioCodec());
        if ("H.264".equals(codec) || (isProgressive && codec.isEmpty())) {
            return hasSafeAudio ? 0 : 1;
        }
        if ("H.265".equals(codec)) return 2;
        if ("VP9".equals(codec)) return 3;
        if ("AV1".equals(codec)) return 4;
        return 5;
    }

    private static boolean better(VideoVariant candidate, VideoVariant current) {
        Map<Integer, Double> scores = candidate.getQualityScores();
        Map<Integer, Double> currentScores = current.getQualityScores();
        int commonResolution = -1;
        for (int size : scores.keySet()) {
            if (size > commonResolution && currentScores.containsKey(size)) commonResolution = size;
        }
        if (commonResolution >= 0) {
            int quality = Double.compare(scores.get(commonResolution), currentScores.get(commonResolution));
            if (quality != 0) return quality > 0;
        }
        // A bitrate across different codecs is not a reliable measure of visual quality.
        String codec = candidate.getVideoCodec();
        if (!codec.isEmpty() && codec.equals(current.getVideoCodec())
                && candidate.getBitrate() > 0 && current.getBitrate() > 0
                && candidate.getBitrate() != current.getBitrate()) {
            return candidate.getBitrate() > current.getBitrate();
        }
        String audioCodec = candidate.getAudioCodec();
        return !audioCodec.isEmpty() && audioCodec.equals(current.getAudioCodec())
                && candidate.getAudioBitrate() > 0 && current.getAudioBitrate() > 0
                && candidate.getAudioBitrate() > current.getAudioBitrate();
    }

    public List<VideoVariant> getCandidates() {
        return candidates;
    }

    @Override
    public int shortSide() {
        return resolution;
    }

    @Override
    public String getLabel() {
        return resolution > 0 ? resolution + "p" : "?";
    }

    @Override
    public String getVariantTag() {
        // Retries may switch codecs, but every candidate belongs to this resolution.
        return resolution > 0 ? resolution + "p" : "unknown";
    }

    @Override
    public Integer getHeight() throws Exception {
        return candidates.get(0).getHeight();
    }

    @Override
    public Integer getWidth() throws Exception {
        return candidates.get(0).getWidth();
    }

    @Override
    public String getUrl() throws Exception {
        return candidates.get(0).getUrl();
    }

    @Override
    public String getAudioUrl() {
        return candidates.get(0).getAudioUrl();
    }

    @Override
    public MediaType getMediaType() {
        return MediaType.VIDEO;
    }
}
