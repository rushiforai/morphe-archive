/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramProfileAndMediaApexEngine.java
// Java / Android API 26+ / Clean-Room Reels Sorter, Comment Search, VP9 Codec, Resume Store & Story Priority Engine

package app.zaxor.extension.instagram;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room runtime engine backing Instagram Wave 4 Profile, Comment, VP9 Codec, Resume & Story Priority patches.
 */
public final class InstagramProfileAndMediaApexEngine {

    public static final class ReelMetricItem {
        public final String id;
        public final long views;
        public final long likes;
        public final long timestampMs;

        public ReelMetricItem(String id, long views, long likes, long timestampMs) {
            this.id = id;
            this.views = views;
            this.likes = likes;
            this.timestampMs = timestampMs;
        }
    }

    private static volatile String preferredCodec = "vp9";
    private static volatile int storyProgressBarDp = 4;
    private static volatile int storyRingScalePct = 100;
    private static final ConcurrentHashMap<String, Long> VIDEO_RESUME_MS = new ConcurrentHashMap<>();
    private static final Set<String> VIP_STORY_ACCOUNTS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private InstagramProfileAndMediaApexEngine() {}

    /** Sorts profile Reels deterministically by views, likes, or newest timestamp. */
    public static List<ReelMetricItem> sortProfileReels(List<ReelMetricItem> items, final String sortBy) {
        if (items == null || items.isEmpty()) return Collections.emptyList();
        List<ReelMetricItem> out = new ArrayList<>(items);
        Comparator<ReelMetricItem> cmp;
        if ("likes".equalsIgnoreCase(sortBy)) {
            cmp = (a, b) -> Long.compare(b.likes, a.likes);
        } else if ("date".equalsIgnoreCase(sortBy)) {
            cmp = (a, b) -> Long.compare(b.timestampMs, a.timestampMs);
        } else {
            cmp = (a, b) -> Long.compare(b.views, a.views);
        }
        Collections.sort(out, cmp);
        return out;
    }

    /** Filters comments matching an inline search query (case-insensitive). */
    public static List<String> searchComments(Collection<String> comments, String query) {
        if (comments == null || comments.isEmpty()) return Collections.emptyList();
        if (query == null || query.trim().isEmpty()) return new ArrayList<>(comments);
        String needle = query.trim().toLowerCase(Locale.ROOT);
        List<String> hits = new ArrayList<>();
        for (String c : comments) {
            if (c != null && c.toLowerCase(Locale.ROOT).contains(needle)) {
                hits.add(c);
            }
        }
        return hits;
    }

    public static String getPreferredCodec() {
        return preferredCodec;
    }

    public static void setPreferredCodec(String codec) {
        if ("vp9".equalsIgnoreCase(codec) || "hevc".equalsIgnoreCase(codec) || "av1".equalsIgnoreCase(codec)) {
            preferredCodec = codec.toLowerCase(Locale.ROOT);
        }
    }

    public static boolean shouldPreferVp9OverAv1() {
        return InstagramSettings.isFeatureActive(InstagramPatchFeature.VP9_CODEC_QUALITY_LOCK)
                && "vp9".equals(preferredCodec);
    }

    public static void saveVideoResumePositionMs(String mediaId, long posMs) {
        if (mediaId == null || mediaId.trim().isEmpty() || posMs < 0L) return;
        VIDEO_RESUME_MS.put(mediaId.trim(), posMs);
    }

    public static long getVideoResumePositionMs(String mediaId) {
        if (mediaId == null) return 0L;
        Long v = VIDEO_RESUME_MS.get(mediaId.trim());
        return v != null ? v : 0L;
    }

    public static void pinVipStoryAccount(String username, boolean pinned) {
        if (username == null || username.trim().isEmpty()) return;
        String norm = username.trim().toLowerCase(Locale.ROOT);
        if (pinned) VIP_STORY_ACCOUNTS.add(norm);
        else VIP_STORY_ACCOUNTS.remove(norm);
    }

    /** Reorders story tray usernames so pinned VIP / Close Friends always appear first. */
    public static List<String> reorderStoriesByVipPriority(List<String> handles) {
        if (handles == null || handles.isEmpty()) return Collections.emptyList();
        if (!InstagramSettings.isFeatureActive(InstagramPatchFeature.STORY_PRIORITY_ZOOM_PLAYBACK)
                || VIP_STORY_ACCOUNTS.isEmpty()) {
            return new ArrayList<>(handles);
        }
        List<String> vips = new ArrayList<>();
        List<String> rest = new ArrayList<>();
        for (String h : handles) {
            if (h == null) continue;
            if (VIP_STORY_ACCOUNTS.contains(h.trim().toLowerCase(Locale.ROOT))) {
                vips.add(h);
            } else {
                rest.add(h);
            }
        }
        vips.addAll(rest);
        return vips;
    }

    public static int getStoryProgressBarDp() {
        return storyProgressBarDp;
    }

    public static void setStoryProgressBarDp(int dp) {
        storyProgressBarDp = Math.max(2, Math.min(10, dp));
    }

    public static int getStoryRingScalePercent() {
        return storyRingScalePct;
    }

    public static void setStoryRingScalePercent(int pct) {
        storyRingScalePct = Math.max(60, Math.min(130, pct));
    }

    public static void clearTestState() {
        preferredCodec = "vp9";
        storyProgressBarDp = 4;
        storyRingScalePct = 100;
        VIDEO_RESUME_MS.clear();
        VIP_STORY_ACCOUNTS.clear();
    }
}
