/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.netflix;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;

/**
 * Exclusive KazeXor Per-Title Player Profile Memory (LRU 200 Shows) for Netflix.
 *
 * <p>Remembers your custom Playback Speed, Audio DSP preset (Dialogue Clarity / Night DRC /
 * Cinema Bass), and Night Dim level per movie or series (e.g. Anime at 1.25x vs. Action Film
 * at 1.0x + Dialogue Clarity) so switching between titles takes a single tap.</p>
 */
public final class NetflixPerTitleMemory {
    private NetflixPerTitleMemory() { }

    public static final int MAX_TITLES = 200;
    public static final int ZOOM_UNSET = -1;
    private static final String KEY_PROFILES_STORE = "nf_per_title_profiles_v1";

    public static final class TitleProfile {
        public final String titleName;
        public final int speedX100;
        public final String dspPreset;
        public final int nightDimPct;
        public final int audioBoostDb;
        public final int videoZoomPct;
        public final int darkLiftPct;

        public TitleProfile(String titleName, int speedX100, String dspPreset, int nightDimPct) {
            this(titleName, speedX100, dspPreset, nightDimPct, 0, ZOOM_UNSET, 0);
        }

        public TitleProfile(
                String titleName,
                int speedX100,
                String dspPreset,
                int nightDimPct,
                int audioBoostDb,
                int videoZoomPct,
                int darkLiftPct
        ) {
            this.titleName = titleName != null ? titleName.trim() : "";
            this.speedX100 = Math.max(50, Math.min(300, speedX100));
            this.dspPreset = dspPreset != null && !dspPreset.trim().isEmpty()
                ? dspPreset.trim().toLowerCase(Locale.ROOT)
                : NetflixAudioDsp.PRESET_OFF;
            this.nightDimPct = Math.max(0, Math.min(80, nightDimPct));
            this.audioBoostDb = Math.max(0, Math.min(15, audioBoostDb));
            if (videoZoomPct < 0) {
                this.videoZoomPct = ZOOM_UNSET;
            } else if (videoZoomPct == 0) {
                this.videoZoomPct = 0;
            } else {
                this.videoZoomPct = Math.max(100, Math.min(135, videoZoomPct));
            }
            this.darkLiftPct = Math.max(0, Math.min(45, darkLiftPct));
        }
    }

    /** Inserts/updates a title profile at the head of an LRU-bounded map (max 200 entries). */
    public static LinkedHashMap<String, TitleProfile> upsertLru(
            Map<String, TitleProfile> existing, TitleProfile profile) {
        LinkedHashMap<String, TitleProfile> out = new LinkedHashMap<>();
        if (profile != null && !profile.titleName.isEmpty()) {
            out.put(normalizeKey(profile.titleName), profile);
        }
        if (existing != null) {
            for (Map.Entry<String, TitleProfile> e : existing.entrySet()) {
                if (out.size() >= MAX_TITLES) break;
                if (!out.containsKey(e.getKey()) && e.getValue() != null) {
                    out.put(e.getKey(), e.getValue());
                }
            }
        }
        return out;
    }

    public static String serialize(Map<String, TitleProfile> profiles) {
        if (profiles == null || profiles.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (TitleProfile p : profiles.values()) {
            if (p == null || p.titleName.isEmpty() || count >= MAX_TITLES) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(p.titleName.replace("|", " ").replace("\n", " "))
                .append('|').append(p.speedX100)
                .append('|').append(p.dspPreset)
                .append('|').append(p.nightDimPct)
                .append('|').append(p.audioBoostDb)
                .append('|').append(p.videoZoomPct)
                .append('|').append(p.darkLiftPct);
            count++;
        }
        return sb.toString();
    }

    public static LinkedHashMap<String, TitleProfile> parse(String raw) {
        LinkedHashMap<String, TitleProfile> out = new LinkedHashMap<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        for (String line : raw.split("\n")) {
            String[] parts = line.split("\\|");
            if (parts.length < 4) continue;
            try {
                String name = parts[0].trim();
                int spd = Integer.parseInt(parts[1].trim());
                String dsp = parts[2].trim();
                int dim = Integer.parseInt(parts[3].trim());
                int boost = parts.length >= 5 ? Integer.parseInt(parts[4].trim()) : 0;
                int zoom = parts.length >= 6 ? Integer.parseInt(parts[5].trim()) : ZOOM_UNSET;
                int lift = parts.length >= 7 ? Integer.parseInt(parts[6].trim()) : 0;
                if (!name.isEmpty() && out.size() < MAX_TITLES) {
                    out.put(normalizeKey(name), new TitleProfile(name, spd, dsp, dim, boost, zoom, lift));
                }
            } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    public static LinkedHashMap<String, TitleProfile> loadAll(Context ctx) {
        SharedPreferences sp = prefs(ctx);
        if (sp == null) return new LinkedHashMap<>();
        return parse(sp.getString(KEY_PROFILES_STORE, ""));
    }

    public static void saveCurrentForTitle(Context ctx, String titleName) {
        if (titleName == null || titleName.trim().isEmpty()) return;
        TitleProfile profile = new TitleProfile(
            titleName.trim(),
            NetflixSettings.getPersistentSpeedX100(),
            NetflixSettings.getAudioDspPreset(),
            NetflixSettings.getNightDimPercent(),
            NetflixSettings.getAudioBoostDb(),
            NetflixSettings.getVideoZoomPercent(),
            NetflixSettings.getDarkSceneLiftPercent());
        LinkedHashMap<String, TitleProfile> updated = upsertLru(loadAll(ctx), profile);
        SharedPreferences sp = prefs(ctx);
        if (sp != null) {
            sp.edit().putString(KEY_PROFILES_STORE, serialize(updated)).apply();
        }
    }

    public static void applyProfileLive(Activity activity, TitleProfile p) {
        if (p == null) return;
        NetflixRuntime.applyLivePlaybackSpeed(p.speedX100 / 100f);
        NetflixSettings.setAudioDspPreset(p.dspPreset);
        NetflixSettings.setAudioBoostDb(p.audioBoostDb);
        NetflixAudioDsp.refresh();
        NetflixSettings.setNightDimPercent(p.nightDimPct);
        NetflixSettings.setDarkSceneLiftPercent(p.darkLiftPct);
        if (p.videoZoomPct != ZOOM_UNSET) {
            NetflixSettings.setVideoZoomPercent(p.videoZoomPct);
            NetflixRuntime.applyActiveVideoZoom();
        }
        if (activity != null) {
            NetflixPlayerToolbox.refreshNightFilter(activity);
            NetflixCinemaHud.refreshHud(activity);
        }
    }

    /** Formats a 100% local offline personal cinema watch-stats summary report (pure JVM testable). */
    public static String formatWatchSummaryReport(
            NetflixBingeAnalytics.WeeklySummary weekly,
            long totalWatchSec,
            int profileCount,
            int quoteCount,
            int bookmarkCount
    ) {
        long safeSec = Math.max(0L, totalWatchSec);
        long hrs = safeSec / 3600L;
        long mins = (safeSec % 3600L) / 60L;
        int wTotal = weekly != null ? weekly.totalMinutes7d : 0;
        int wAvg = weekly != null ? weekly.dailyAvgMinutes : 0;
        int wPeak = weekly != null ? weekly.peakMinutes : 0;
        String spark = (weekly != null && weekly.sparkline != null) ? weekly.sparkline : "▁▁▁▁▁▁▁";
        return String.format(Locale.US,
                "# Netflix Aurora — Local Cinema Wrapped\n"
                        + "- All-Time Local Watch Time: %dh %02dm\n"
                        + "- Last 7 Days: %d min (Avg %d min/day, Peak %d min) [%s]\n"
                        + "- Saved Per-Title Profiles: %d / %d\n"
                        + "- Anki Study Quotes: %d\n"
                        + "- Scene Bookmarks: %d\n",
                hrs, mins, wTotal, wAvg, wPeak, spark,
                Math.max(0, profileCount), MAX_TITLES,
                Math.max(0, quoteCount), Math.max(0, bookmarkCount));
    }

    public static String buildWatchSummaryReport(Context ctx) {
        NetflixBingeAnalytics.WeeklySummary weekly = NetflixBingeAnalytics.loadWeeklySummary(ctx);
        long totalSec = NetflixSettings.getWatchSecondsTotal();
        int profiles = loadAll(ctx).size();
        int quotes = NetflixQuoteStudyLab.loadAll(ctx).size();
        int bookmarks = NetflixSceneBookmarks.list().size();
        return formatWatchSummaryReport(weekly, totalSec, profiles, quotes, bookmarks);
    }

    /** Opens the Per-Title Saved Player Profiles sheet inside Player Toolbox or Hub. */
    public static void openProfilesSheet(Activity activity, Runnable onApplied) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = NetflixSettingsDialog.isViUi();
        AuroraTokens.BrandSpec brand = NetflixSettingsDialog.brandSpec(activity);
        LinkedHashMap<String, TitleProfile> map = loadAll(activity);

        List<AuroraComponents.SheetAction> actions = new ArrayList<>();
        actions.add(AuroraComponents.SheetAction.of(
            vi ? "+ Lưu Cấu Hình Hiện Tại Cho Bộ Phim..." : "+ Save Current Player Settings for a Show...",
            String.format(Locale.US, "%.2fx \u2022 +%ddB %s \u2022 Zoom:%s \u2022 Dim:%d%% Lift:%d%%",
                NetflixSettings.getPersistentSpeedX100() / 100f,
                NetflixSettings.getAudioBoostDb(),
                NetflixSettings.getAudioDspPreset(),
                NetflixCinemaHud.formatZoomLabel(NetflixSettings.getVideoZoomPercent()),
                NetflixSettings.getNightDimPercent(),
                NetflixSettings.getDarkSceneLiftPercent()),
            () -> AuroraComponents.showGlassInputModal(activity, brand,
                vi ? "Tên Bộ Phim / Thể Loại" : "Show / Category Name",
                vi ? "Ví dụ: One Piece (Anime), Phim Hành Động Đêm, Học Tiếng Anh..."
                    : "Example: One Piece (Anime), Late-Night Action, English Study...",
                "Anime 1.25x", "", InputType.TYPE_CLASS_TEXT, 64,
                vi ? "Lưu Cấu Hình" : "Save Profile",
                name -> {
                    if (name == null || name.trim().isEmpty()) return;
                    saveCurrentForTitle(activity, name.trim());
                    Toast.makeText(activity,
                        vi ? ("Đã lưu cấu hình riêng cho \"" + name.trim() + "\"!")
                            : ("Saved custom profile for \"" + name.trim() + "\"!"),
                        Toast.LENGTH_SHORT).show();
                    if (onApplied != null) onApplied.run();
                })));

        actions.add(AuroraComponents.SheetAction.of(
            vi ? "📋 Sao chép Báo cáo Thống kê Xem phim (Wrapped)" : "📋 Copy Local Cinema Watch Report (Wrapped)",
            vi ? "Xuất biểu đồ 7 ngày + tổng giờ xem + số câu thoại Anki (100% nội bộ)"
                : "Export 7-day sparkline + watch hours + Anki quote stats (100% offline)",
            () -> {
                String report = buildWatchSummaryReport(activity);
                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Netflix Aurora Cinema Wrapped", report));
                }
                Toast.makeText(activity,
                    vi ? "Đã chép Báo cáo Thống kê Xem phim vào Clipboard!"
                        : "Copied Local Cinema Watch Report to Clipboard!",
                    Toast.LENGTH_SHORT).show();
            }));

        for (final TitleProfile p : map.values()) {
            String zoomTxt = p.videoZoomPct == ZOOM_UNSET ? "Keep" : NetflixCinemaHud.formatZoomLabel(p.videoZoomPct);
            String sub = String.format(Locale.US, "%.2fx \u2022 +%ddB %s \u2022 Zoom:%s \u2022 Dim:%d%% Lift:%d%%",
                p.speedX100 / 100f, p.audioBoostDb, p.dspPreset, zoomTxt, p.nightDimPct, p.darkLiftPct);
            actions.add(AuroraComponents.SheetAction.of(p.titleName, sub, () -> {
                applyProfileLive(activity, p);
                Toast.makeText(activity,
                    vi ? ("Đã áp dụng cấu hình phim: " + p.titleName)
                        : ("Applied show profile: " + p.titleName),
                    Toast.LENGTH_SHORT).show();
                if (onApplied != null) onApplied.run();
            }));
        }

        AuroraComponents.showGlassActionSheet(activity, brand,
            vi ? "Nhớ Cấu Hình Riêng Từng Phim (LRU 200)" : "Per-Title Player Memory (LRU 200)",
            vi ? "Lưu Tốc độ + Audio Boost/DSP + Zoom + Lọc đêm/Nâng sáng riêng từng phim • 1 chạm"
                : "Saves Speed + Boost/DSP + Zoom + Night Dim/Dark Lift per show • 1-tap switch",
            actions, vi ? "Đóng" : "Close", null);
    }

    public static String normalizeKey(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    private static SharedPreferences prefs(Context ctx) {
        Context c = ctx != null ? ctx : NetflixSettings.getAppContext();
        if (c == null) return null;
        Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        return app.getSharedPreferences(NetflixSettings.PREFS_NAME, Context.MODE_PRIVATE);
    }
}
