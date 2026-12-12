/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixHomeFeedGuard.java
// Java / Android API 26+ / Clean-room 2026 Home Feed Deduplicator, Podcasts/Clips Filter & Local Keyword Blacklist

package app.zaxor.extension.netflix;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.SystemClock;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Addresses the top 2026 Netflix Android Home Feed complaints:
 * <ul>
 *     <li>Hides 2026 Podcasts &amp; expanded TikTok-style Vertical Clips / Fast Laughs rows.</li>
 *     <li>Deduplicates repeated title cards across Home sub-genre rows within a browse session window.</li>
 *     <li>Local diacritic-folded keyword/title blacklist to hide unwanted rows or shows permanently.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class NetflixHomeFeedGuard {

    private static final long DEDUPE_WINDOW_MS = 12_000L;
    private static final int MAX_SEEN_IDS = 320;
    private static final int MAX_BLACKLIST_KEYWORDS = 40;

    private static final Object DEDUPE_LOCK = new Object();
    private static final Set<String> SEEN_ENTITY_KEYS = new LinkedHashSet<>();
    private static volatile long dedupeWindowStartedMs;

    private NetflixHomeFeedGuard() {
    }

    /** Matches 2026 Netflix Podcast rows/sections (PinotCuratedPodcast, PinotTimelyPodcast, PODCAST_SERIES). */
    public static boolean isPodcastRowText(String lower) {
        if (lower == null || lower.isEmpty()) return false;
        return lower.contains("podcast")
                || lower.contains("podcast_series")
                || lower.contains("pinotcuratedpodcast")
                || lower.contains("pinottimelypodcast")
                || lower.contains("pinotepisodicpodcast")
                || lower.contains("episodicpodcast");
    }

    /** Matches 2026 Vertical Clips / Fast Laughs / Shorts / Trending promo rows. */
    public static boolean isExpandedClipsRowText(String lower) {
        if (lower == null || lower.isEmpty()) return false;
        return lower.contains("verticalclipsinglemodule")
                || lower.contains("vertical_clip_single_module")
                || lower.contains("verticalclipgallery")
                || lower.contains("vertical_clip_gallery")
                || lower.contains("verticalclips")
                || lower.contains("pinotverticalclip")
                || lower.contains("fastlaughs")
                || lower.contains("fast_laughs")
                || lower.contains("clipsfeed")
                || lower.contains("shortform")
                || lower.contains("trendingnow")
                || lower.contains("trending_now")
                || lower.contains("gobehindthescenes")
                || lower.contains("behind_the_scenes");
    }

    /** Parses comma/newline-separated local blacklist keywords (diacritic-folded, bounded). */
    public static List<String> parseBlacklistKeywords(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String[] parts = raw.split("[,;\n]+");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String folded = NetflixI18n.fold(p.trim());
            if (folded.length() >= 2 && !out.contains(folded)) {
                out.add(folded);
                if (out.size() >= MAX_BLACKLIST_KEYWORDS) break;
            }
        }
        return out;
    }

    public static String normalizeBlacklistCsv(String raw) {
        List<String> keys = parseBlacklistKeywords(raw);
        if (keys.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keys.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(keys.get(i));
        }
        return sb.toString();
    }

    /** Returns true if candidate title/row text contains any configured local blacklist keyword. */
    public static boolean matchesBlacklist(String candidateText, String rawBlacklist) {
        if (candidateText == null || candidateText.isEmpty() || rawBlacklist == null || rawBlacklist.trim().isEmpty()) {
            return false;
        }
        List<String> keywords = parseBlacklistKeywords(rawBlacklist);
        if (keywords.isEmpty()) return false;
        String haystack = NetflixI18n.fold(candidateText);
        if (haystack.isEmpty()) return false;
        for (String kw : keywords) {
            if (haystack.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Evaluates a Pinot entity node (non-section title card) for keyword blacklist or cross-row deduplication.
     * Never hides {@code PinotPageData} containers or protected rows ({@code continueWatching}/{@code myList}).
     */
    public static boolean shouldHidePinotEntityNode(Object pinotNode) {
        if (pinotNode == null || !NetflixSettings.isActive(NetflixPatchFeature.DECLUTTER_HOME_FEED)) {
            return false;
        }
        boolean dedupeOn = NetflixSettings.isDedupeHomeFeed();
        String blacklist = NetflixSettings.getHomeBlacklistKeywords();
        boolean hasBlacklist = blacklist != null && !blacklist.trim().isEmpty();
        if (!dedupeOn && !hasBlacklist) {
            return false;
        }
        String clsName = pinotNode.getClass().getName();
        if (clsName.contains("PageData") || clsName.contains("Section")) {
            return false;
        }
        String desc;
        try {
            desc = pinotNode.toString();
        } catch (Throwable ignored) {
            return false;
        }
        if (desc == null || desc.isEmpty()) {
            return false;
        }
        String lowDesc = desc.toLowerCase(Locale.US);
        // Never hide Continue Watching / My List / Downloads items
        if (lowDesc.contains("continuewatching") || lowDesc.contains("continue_watching")
                || lowDesc.contains("mylist") || lowDesc.contains("my_list")
                || lowDesc.contains("downloads")) {
            return false;
        }
        if (hasBlacklist && matchesBlacklist(desc, blacklist)) {
            return true;
        }
        if (dedupeOn) {
            String entityKey = extractVideoEntityKey(desc);
            if (entityKey != null && !entityKey.isEmpty()) {
                return checkAndRecordSeenEntity(entityKey, safeElapsedMs());
            }
        }
        return false;
    }

    /** Extracts a stable video/entity ID from Pinot or LoMo entity string representations. */
    public static String extractVideoEntityKey(String rawDesc) {
        if (rawDesc == null || rawDesc.isEmpty()) return null;
        String[] markers = {"unifiedEntityId=", "videoId=", "entityId="};
        for (String m : markers) {
            int idx = rawDesc.indexOf(m);
            if (idx < 0) continue;
            int start = idx + m.length();
            int end = start;
            while (end < rawDesc.length()) {
                char c = rawDesc.charAt(end);
                if (c == ',' || c == ')' || c == ']' || c == ' ' || c == '}') break;
                end++;
            }
            if (end > start) {
                String val = rawDesc.substring(start, end).trim();
                if (!val.isEmpty() && !"null".equalsIgnoreCase(val) && !"0".equals(val)) {
                    return val;
                }
            }
        }
        return null;
    }

    /**
     * Pure-JVM testable sliding-window deduplicator: returns {@code true} if {@code entityKey}
     * was already shown within the current Home browse pass ({@value #DEDUPE_WINDOW_MS} ms).
     */
    public static boolean checkAndRecordSeenEntity(String entityKey, long nowMs) {
        if (entityKey == null || entityKey.isEmpty()) return false;
        synchronized (DEDUPE_LOCK) {
            if (dedupeWindowStartedMs == 0L || (nowMs - dedupeWindowStartedMs) > DEDUPE_WINDOW_MS
                    || SEEN_ENTITY_KEYS.size() >= MAX_SEEN_IDS) {
                SEEN_ENTITY_KEYS.clear();
                dedupeWindowStartedMs = nowMs;
            }
            if (SEEN_ENTITY_KEYS.contains(entityKey)) {
                return true;
            }
            SEEN_ENTITY_KEYS.add(entityKey);
            return false;
        }
    }

    public static void resetDedupeWindow() {
        synchronized (DEDUPE_LOCK) {
            SEEN_ENTITY_KEYS.clear();
            dedupeWindowStartedMs = 0L;
        }
    }

    /** Extracts a readable row title string from a LoMo/Pinot section object for keyword blacklist checks. */
    public static String extractRowTitleSafe(Object rowObj) {
        if (rowObj == null) return "";
        try {
            Class<?> cls = rowObj.getClass();
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) continue;
                String fn = f.getName().toLowerCase(Locale.US);
                if (fn.contains("title") || fn.contains("displayname") || fn.contains("header")) {
                    f.setAccessible(true);
                    Object v = f.get(rowObj);
                    if (v instanceof String && !((String) v).trim().isEmpty()) {
                        return (String) v;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            String s = rowObj.toString();
            return s != null ? s : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static void openBlacklistDialog(final Activity activity, final Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || NetflixAppLock.isLocked()) {
            return;
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView hint = new TextView(activity);
        hint.setText(NetflixI18n.t(
                "Nhập tên phim, dòng nội dung hoặc từ khóa muốn ẩn khỏi trang chủ (cách nhau bằng dấu phẩy, không phân biệt dấu). Ví dụ: reality, stand-up, bollywood, kinh di",
                "Enter show names, row titles, or keywords to hide from Home (comma-separated, case/accent-insensitive). Example: reality, stand-up, bollywood, horror"));
        hint.setTextColor(0xFFCCCCCC);
        box.addView(hint);

        final EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setMinLines(2);
        input.setText(NetflixSettings.getHomeBlacklistKeywords());
        input.setHint("reality, stand-up, podcasts...");
        box.addView(input);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(NetflixI18n.t("Ẩn phim & từ khóa trên Trang chủ", "Home Feed Keyword Blacklist"))
                .setView(box)
                .setPositiveButton(NetflixI18n.t("Lưu", "Save"), (d, w) -> {
                    String normalized = normalizeBlacklistCsv(input.getText() != null ? input.getText().toString() : "");
                    NetflixSettings.setHomeBlacklistKeywords(normalized);
                    resetDedupeWindow();
                    Toast.makeText(activity,
                            normalized.isEmpty()
                                    ? NetflixI18n.t("Đã xóa danh sách từ khóa ẩn.", "Cleared Home blacklist.")
                                    : NetflixI18n.t("Đã lưu " + parseBlacklistKeywords(normalized).size() + " từ khóa ẩn!",
                                    "Saved " + parseBlacklistKeywords(normalized).size() + " hidden keywords!"),
                            Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) onUpdated.run();
                })
                .setNeutralButton(NetflixI18n.t("Xóa hết", "Clear All"), (d, w) -> {
                    NetflixSettings.setHomeBlacklistKeywords("");
                    resetDedupeWindow();
                    if (onUpdated != null) onUpdated.run();
                })
                .setNegativeButton(NetflixI18n.t("Hủy", "Cancel"), null)
                .create();
        NetflixAppLock.secureAndTrackDialog(dlg);
        dlg.show();
    }

    private static long safeElapsedMs() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }
}
