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
    private static final String KEY_PROFILES_STORE = "nf_per_title_profiles_v1";

    public static final class TitleProfile {
        public final String titleName;
        public final int speedX100;
        public final String dspPreset;
        public final int nightDimPct;

        public TitleProfile(String titleName, int speedX100, String dspPreset, int nightDimPct) {
            this.titleName = titleName != null ? titleName.trim() : "";
            this.speedX100 = Math.max(50, Math.min(200, speedX100));
            this.dspPreset = dspPreset != null && !dspPreset.trim().isEmpty()
                ? dspPreset.trim().toLowerCase(Locale.ROOT)
                : NetflixAudioDsp.PRESET_OFF;
            this.nightDimPct = Math.max(0, Math.min(80, nightDimPct));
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
                .append('|').append(p.nightDimPct);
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
                if (!name.isEmpty() && out.size() < MAX_TITLES) {
                    out.put(normalizeKey(name), new TitleProfile(name, spd, dsp, dim));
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
            NetflixSettings.getNightDimPercent());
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
        NetflixAudioDsp.refresh();
        NetflixSettings.setNightDimPercent(p.nightDimPct);
        if (activity != null) {
            NetflixPlayerToolbox.refreshNightFilter(activity);
        }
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
            String.format(Locale.US, "%.2fx \u2022 DSP:%s \u2022 Dim:%d%%",
                NetflixSettings.getPersistentSpeedX100() / 100f,
                NetflixSettings.getAudioDspPreset(),
                NetflixSettings.getNightDimPercent()),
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

        for (final TitleProfile p : map.values()) {
            String sub = String.format(Locale.US, "%.2fx \u2022 DSP: %s \u2022 Night Dim: %d%%",
                p.speedX100 / 100f, p.dspPreset, p.nightDimPct);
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
            vi ? "Tự lưu Tốc độ + Audio DSP + Độ tối đêm riêng từng bộ phim • Chuyển 1 chạm"
                : "Saves Speed + Audio DSP + Night Dim per show • 1-tap instant switch",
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
