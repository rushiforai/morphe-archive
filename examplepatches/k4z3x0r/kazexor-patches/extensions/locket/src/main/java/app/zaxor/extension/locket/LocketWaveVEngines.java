/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWaveVEngines.java
// Java / Android API 26+ / Wave V Non-Root Engines: Battery-Aware Widget Throttle,
// Offline Caption & Music History LRU, and High-Contrast Outdoor Camera HUD.

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.PowerManager;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.EditText;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

/**
 * Pure non-root runtime engines for Locket X0R Wave V.
 * Zero root, zero DRM/entitlement bypass, API 26+ compile-clean, and 100% ON/OFF reversible.
 */
@SuppressWarnings("unused")
public final class LocketWaveVEngines {

    public static final int LOW_BATTERY_THRESHOLD_PCT = 15;
    public static final int THROTTLED_WIDGET_INTERVAL_MIN = 60;
    public static final int MAX_HISTORY_ITEMS = 40;

    private static final String PREF_CAPTION_HISTORY = "lp_wavev_caption_history";
    private static final String PREF_TRACK_HISTORY = "lp_wavev_track_history";
    private static final String HISTORY_DELIM = "\u001E";
    private static final Pattern HUD_LABEL_PATTERN = Pattern.compile(
            "^(?:\\d+(?:\\.\\d+)?[xXsS]|EV\\s*[+-]?\\d+(?:\\.\\d+)?|HDR|RAW|AUTO|FLASH|OFF|ON|1:1|4:3|16:9|\\d{1,2}:\\d{2})$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Object HISTORY_LOCK = new Object();
    private static final LinkedList<String> RECENT_CAPTIONS = new LinkedList<>();
    private static final LinkedList<String> RECENT_TRACKS = new LinkedList<>();
    private static volatile boolean historyHydrated;

    private static final Map<View, SavedHudStyle> TRACKED_HUD_VIEWS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, Boolean> FOCUS_LISTENER_ATTACHED =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final class SavedHudStyle {
        final ColorStateList textColors;
        final Drawable background;
        final boolean storedInViewTag;

        SavedHudStyle(android.widget.TextView tv, boolean storedInViewTag) {
            this.textColors = tv.getTextColors();
            this.background = tv.getBackground();
            this.storedInViewTag = storedInViewTag;
        }
    }

    private LocketWaveVEngines() {
    }

    // ── 1. Battery-Aware Widget Refresh Throttle ────────────────────────────

    public static boolean isWidgetBatteryThrottleActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.WIDGET_BATTERY_THROTTLE)
                && LocketPatchesSettings.isActive(LocketPatchFeature.WIDGET_BATTERY_THROTTLE);
    }

    /**
     * Pure refresh-interval calculator: when throttle is active and the device is in Battery Saver
     * or at/below 15% charge, stretches background refresh to at least 60 minutes without mutating
     * the user's saved widget interval preference. Manual mode (0 min) remains 0.
     */
    public static int resolveEffectiveWidgetIntervalMinutes(
            int configuredMinutes,
            boolean throttleActive,
            boolean powerSaveMode,
            int batteryPct
    ) {
        if (configuredMinutes <= 0) {
            return configuredMinutes;
        }
        if (!throttleActive) {
            return configuredMinutes;
        }
        boolean lowBattery = batteryPct >= 0 && batteryPct <= LOW_BATTERY_THRESHOLD_PCT;
        if (powerSaveMode || lowBattery) {
            return Math.max(configuredMinutes, THROTTLED_WIDGET_INTERVAL_MIN);
        }
        return configuredMinutes;
    }

    public static int resolveLiveWidgetIntervalMinutes(Context context, int configuredMinutes) {
        if (!isWidgetBatteryThrottleActive() || context == null) {
            return configuredMinutes;
        }
        boolean powerSave = false;
        int pct = 100;
        try {
            PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                powerSave = pm.isPowerSaveMode();
            }
            BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            if (bm != null) {
                int cap = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
                if (cap >= 0 && cap <= 100) {
                    pct = cap;
                }
            }
        } catch (Throwable ignored) {
        }
        return resolveEffectiveWidgetIntervalMinutes(configuredMinutes, true, powerSave, pct);
    }

    // ── 2. Offline Caption & Music History LRU ──────────────────────────────

    public static boolean isOfflineHistoryActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.OFFLINE_CAPTION_MUSIC_HISTORY)
                && LocketPatchesSettings.isActive(LocketPatchFeature.OFFLINE_CAPTION_MUSIC_HISTORY);
    }

    /** Hydrates persisted offline caption & music history from SharedPreferences once per process. */
    public static void init(Context context) {
        if (context == null || historyHydrated) return;
        historyHydrated = true;
        try {
            String rawCaps = LocketPatchesSettings.getExtraString(PREF_CAPTION_HISTORY, "");
            String rawTracks = LocketPatchesSettings.getExtraString(PREF_TRACK_HISTORY, "");
            synchronized (HISTORY_LOCK) {
                if (RECENT_CAPTIONS.isEmpty() && rawCaps != null && !rawCaps.isEmpty()) {
                    for (String item : rawCaps.split(HISTORY_DELIM)) {
                        String c = item.trim();
                        if (!c.isEmpty() && !RECENT_CAPTIONS.contains(c) && RECENT_CAPTIONS.size() < MAX_HISTORY_ITEMS) {
                            RECENT_CAPTIONS.addLast(c);
                        }
                    }
                }
                if (RECENT_TRACKS.isEmpty() && rawTracks != null && !rawTracks.isEmpty()) {
                    for (String item : rawTracks.split(HISTORY_DELIM)) {
                        String t = item.trim();
                        if (!t.isEmpty() && !RECENT_TRACKS.contains(t) && RECENT_TRACKS.size() < MAX_HISTORY_ITEMS) {
                            RECENT_TRACKS.addLast(t);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Unified live hook entry point called by Locket caption & Now Playing music hooks. */
    public static void recordCaptionAndMusicHistory(String captionText, String artist, String trackTitle) {
        recordCaptionAndMusicHistory(captionText, artist, trackTitle, isOfflineHistoryActive());
    }

    static void recordCaptionAndMusicHistory(String captionText, String artist, String trackTitle, boolean enabled) {
        if (!enabled) {
            return;
        }
        if (captionText != null && !captionText.trim().isEmpty()) {
            recordCaption(captionText, true);
        }
        if (trackTitle != null && !trackTitle.trim().isEmpty()) {
            recordMusicTrack(artist, trackTitle, true);
        }
    }

    public static void recordCaption(String captionText) {
        recordCaption(captionText, isOfflineHistoryActive());
    }

    static void recordCaption(String captionText, boolean enabled) {
        if (!enabled || captionText == null) {
            return;
        }
        String clean = captionText.replace('\u001E', ' ').replace('\r', ' ').replace('\n', ' ').trim();
        if (clean.isEmpty()) {
            return;
        }
        if (clean.length() > 140) {
            clean = clean.substring(0, 140);
        }
        synchronized (HISTORY_LOCK) {
            RECENT_CAPTIONS.remove(clean);
            RECENT_CAPTIONS.addFirst(clean);
            while (RECENT_CAPTIONS.size() > MAX_HISTORY_ITEMS) {
                RECENT_CAPTIONS.removeLast();
            }
            persistListBestEffort(PREF_CAPTION_HISTORY, RECENT_CAPTIONS);
        }
    }

    public static void recordMusicTrack(String artist, String title) {
        recordMusicTrack(artist, title, isOfflineHistoryActive());
    }

    static void recordMusicTrack(String artist, String title, boolean enabled) {
        if (!enabled || title == null || title.trim().isEmpty()) {
            return;
        }
        String cleanTitle = title.replace('\u001E', ' ').replace('\r', ' ').replace('\n', ' ').trim();
        String cleanArtist = artist == null ? "" : artist.replace('\u001E', ' ').replace('\r', ' ').replace('\n', ' ').trim();
        String entry = cleanArtist.isEmpty() ? cleanTitle : (cleanTitle + " — " + cleanArtist);
        if (entry.length() > 160) {
            entry = entry.substring(0, 160);
        }
        synchronized (HISTORY_LOCK) {
            RECENT_TRACKS.remove(entry);
            RECENT_TRACKS.addFirst(entry);
            while (RECENT_TRACKS.size() > MAX_HISTORY_ITEMS) {
                RECENT_TRACKS.removeLast();
            }
            persistListBestEffort(PREF_TRACK_HISTORY, RECENT_TRACKS);
        }
    }

    private static void persistListBestEffort(String key, List<String> items) {
        try {
            Context ctx = LocketPatchesEntry.getCurrentActivity();
            if (ctx == null) return;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                if (i > 0) sb.append(HISTORY_DELIM);
                sb.append(items.get(i));
            }
            LocketPatchesSettings.setExtraString(ctx, key, sb.toString());
        } catch (Throwable ignored) {
        }
    }

    public static List<String> getRecentCaptions() {
        synchronized (HISTORY_LOCK) {
            return Collections.unmodifiableList(new ArrayList<>(RECENT_CAPTIONS));
        }
    }

    public static List<String> getRecentTracks() {
        synchronized (HISTORY_LOCK) {
            return Collections.unmodifiableList(new ArrayList<>(RECENT_TRACKS));
        }
    }

    public static void clearHistory() {
        synchronized (HISTORY_LOCK) {
            RECENT_CAPTIONS.clear();
            RECENT_TRACKS.clear();
            persistListBestEffort(PREF_CAPTION_HISTORY, RECENT_CAPTIONS);
            persistListBestEffort(PREF_TRACK_HISTORY, RECENT_TRACKS);
        }
    }

    /** Opens the Offline Caption & Music History LRU dialog from Locket X0R Settings. */
    public static void openCaptionMusicHistoryDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (LocketAppLock.isLocked() || LocketPanicShield.isShieldActive()) return;
        init(activity);
        if (!isOfflineHistoryActive()) {
            Toast.makeText(activity, LocketI18n.tr(
                    "Hãy bật 'Lịch sử chú thích & nhạc ngoại tuyến' trước.",
                    "Enable 'Offline caption & music history' first."),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        List<String> captions = getRecentCaptions();
        List<String> tracks = getRecentTracks();
        List<String> display = new ArrayList<>();
        List<String> copyPayload = new ArrayList<>();
        for (String c : captions) {
            display.add("💬 " + c);
            copyPayload.add(c);
        }
        for (String t : tracks) {
            display.add("🎵 " + t);
            copyPayload.add(t);
        }

        AlertDialog.Builder b = new AlertDialog.Builder(activity)
                .setTitle(LocketI18n.tr(
                        "Lịch sử Chú thích & Nhạc (" + captions.size() + " / " + tracks.size() + ")",
                        "Offline Caption & Music History (" + captions.size() + " / " + tracks.size() + ")"));
        if (display.isEmpty()) {
            b.setMessage(LocketI18n.tr(
                    "Chưa có lịch sử chú thích hoặc bài hát nào. Khi bạn dùng chú thích hoặc nghe nhạc Now Playing, lịch sử sẽ tự động lưu ngoại tuyến tại đây.",
                    "No recent captions or music tracks yet. Captions you copy/save and Now Playing tracks are recorded automatically on-device."));
        } else {
            b.setItems(display.toArray(new String[0]), (dialog, which) -> {
                if (which < 0 || which >= copyPayload.size()) return;
                String chosen = copyPayload.get(which);
                if (LocketCaptionTemplatesStore.copyToClipboard(activity, chosen)) {
                    Toast.makeText(activity, LocketI18n.tr("Đã sao chép: " + chosen, "Copied: " + chosen),
                            Toast.LENGTH_SHORT).show();
                }
            });
        }
        b.setPositiveButton(LocketI18n.tr("+ Lưu chú thích", "+ Add Caption"), (d, w) -> {
            EditText input = new EditText(activity);
            input.setHint(LocketI18n.tr("Nhập chú thích nhanh...", "Enter caption to save..."));
            input.setInputType(InputType.TYPE_CLASS_TEXT);
            input.setSingleLine(true);
            AlertDialog addDlg = new AlertDialog.Builder(activity)
                    .setTitle(LocketI18n.tr("Thêm vào lịch sử ngoại tuyến", "Save to Offline History"))
                    .setView(input)
                    .setPositiveButton(LocketI18n.tr("Lưu", "Save"), (d2, w2) -> {
                        String val = input.getText() == null ? "" : input.getText().toString();
                        recordCaptionAndMusicHistory(val, null, null);
                        openCaptionMusicHistoryDialog(activity);
                    })
                    .setNegativeButton(LocketI18n.tr("Hủy", "Cancel"), null)
                    .create();
            LocketPatchesEntry.registerDialog(addDlg);
            addDlg.setOnDismissListener(ignored -> LocketPatchesEntry.unregisterDialog(addDlg));
            addDlg.show();
        });
        if (!display.isEmpty()) {
            b.setNeutralButton(LocketI18n.tr("Xóa lịch sử", "Clear History"), (d, w) -> {
                clearHistory();
                Toast.makeText(activity, LocketI18n.tr("Đã xóa lịch sử ngoại tuyến", "Cleared offline history"),
                        Toast.LENGTH_SHORT).show();
            });
        }
        b.setNegativeButton(LocketI18n.tr("Đóng", "Close"), null);
        AlertDialog dlg = b.create();
        LocketPatchesEntry.registerDialog(dlg);
        dlg.setOnDismissListener(ignored -> LocketPatchesEntry.unregisterDialog(dlg));
        try {
            dlg.show();
        } catch (Throwable ignored) {
            LocketPatchesEntry.unregisterDialog(dlg);
        }
    }

    // ── 3. High-Contrast Outdoor Camera HUD ─────────────────────────────────

    public static boolean isHighContrastHudActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.HIGH_CONTRAST_CAMERA_HUD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.HIGH_CONTRAST_CAMERA_HUD);
    }

    /**
     * Computes a WCAG AA high-contrast pill scrim ARGB color for camera HUD badges (zoom, timer,
     * flash, horizon) when shooting outdoors in direct sunlight.
     */
    public static int computeHudScrimArgb(boolean featureActive, boolean outdoorSunlight) {
        if (!featureActive) {
            return 0x66000000; // Stock subtle 40% scrim
        }
        return outdoorSunlight ? 0xEB090D16 : 0xD90B101B; // >= 85-92% obsidian scrim for >= 12:1 contrast
    }

    public static int computeHudTextArgb(boolean featureActive) {
        return featureActive ? 0xFFFFFFFF : 0xE6F8FAFC;
    }

    /** Pure-JVM matcher identifying compact camera HUD pill badges (zoom, timer, flash, EV). */
    public static boolean isCameraHudPillLabel(CharSequence text) {
        if (text == null) return false;
        String s = text.toString().trim();
        if (s.isEmpty() || s.length() > 14) return false;
        return HUD_LABEL_PATTERN.matcher(s).matches();
    }

    /**
     * Applies or cleanly reverses high-contrast WCAG AA scrim & text styling on Locket camera HUD pills.
     * Saves original text colors & backgrounds via View tags (when unobstructed) + WeakHashMap tracking
     * and restores original styling verbatim when toggled OFF.
     */
    public static void applyHighContrastCameraHud(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        attachWindowFocusHook(activity);
        final boolean active = isHighContrastHudActive();
        activity.runOnUiThread(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (!active) {
                restoreHighContrastCameraHud();
                return;
            }
            Window w = activity.getWindow();
            if (w == null) return;
            View decor = w.getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            boolean outdoor = LocketPatchesSettings.isApplied(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)
                    && LocketPatchesSettings.isActive(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST);
            int scrim = computeHudScrimArgb(true, outdoor);
            int fg = computeHudTextArgb(true);
            float density = activity.getResources().getDisplayMetrics().density;
            decor.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (!isHighContrastHudActive()) {
                    restoreHighContrastCameraHud();
                    return;
                }
                walkAndBoostCameraHud((ViewGroup) decor, scrim, fg, density, 0);
            });
        });
    }

    private static void attachWindowFocusHook(Activity activity) {
        synchronized (FOCUS_LISTENER_ATTACHED) {
            if (Boolean.TRUE.equals(FOCUS_LISTENER_ATTACHED.get(activity))) return;
            Window w = activity.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            if (decor == null) return;
            ViewTreeObserver vto = decor.getViewTreeObserver();
            if (vto == null || !vto.isAlive()) return;
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            vto.addOnWindowFocusChangeListener(hasFocus -> {
                if (!hasFocus) return;
                Activity a = actRef.get();
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    applyHighContrastCameraHud(a);
                }
            });
            FOCUS_LISTENER_ATTACHED.put(activity, Boolean.TRUE);
        }
    }

    private static void walkAndBoostCameraHud(ViewGroup root, int scrimArgb, int fgArgb, float density, int depth) {
        if (root == null || depth > 14) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof android.widget.TextView) {
                android.widget.TextView tv = (android.widget.TextView) child;
                if (isCameraHudPillLabel(tv.getText())) {
                    saveOriginalHudStyle(tv);
                    GradientDrawable gd = new GradientDrawable();
                    gd.setColor(scrimArgb);
                    gd.setCornerRadius(14f * density);
                    gd.setStroke(Math.max(1, Math.round(1f * density)), 0x66FFFFFF);
                    tv.setBackground(gd);
                    tv.setTextColor(fgArgb);
                }
            } else if (child instanceof ViewGroup) {
                walkAndBoostCameraHud((ViewGroup) child, scrimArgb, fgArgb, density, depth + 1);
            }
        }
    }

    private static void saveOriginalHudStyle(android.widget.TextView tv) {
        synchronized (TRACKED_HUD_VIEWS) {
            if (TRACKED_HUD_VIEWS.containsKey(tv)) return;
            Object existingTag = tv.getTag();
            boolean useTag = existingTag == null || existingTag instanceof SavedHudStyle;
            SavedHudStyle saved = existingTag instanceof SavedHudStyle
                    ? (SavedHudStyle) existingTag
                    : new SavedHudStyle(tv, useTag);
            if (useTag && !(existingTag instanceof SavedHudStyle)) {
                tv.setTag(saved);
            }
            TRACKED_HUD_VIEWS.put(tv, saved);
        }
    }

    public static void restoreHighContrastCameraHud() {
        List<Map.Entry<View, SavedHudStyle>> snapshot;
        synchronized (TRACKED_HUD_VIEWS) {
            if (TRACKED_HUD_VIEWS.isEmpty()) return;
            snapshot = new ArrayList<>(TRACKED_HUD_VIEWS.entrySet());
            TRACKED_HUD_VIEWS.clear();
        }
        for (Map.Entry<View, SavedHudStyle> entry : snapshot) {
            View v = entry.getKey();
            if (!(v instanceof android.widget.TextView)) continue;
            android.widget.TextView tv = (android.widget.TextView) v;
            Object tagObj = tv.getTag();
            SavedHudStyle saved = (tagObj instanceof SavedHudStyle) ? (SavedHudStyle) tagObj : entry.getValue();
            if (saved == null) continue;
            try {
                if (saved.textColors != null) {
                    tv.setTextColor(saved.textColors);
                }
                tv.setBackground(saved.background);
                if (saved.storedInViewTag && tv.getTag() instanceof SavedHudStyle) {
                    tv.setTag(null);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity != null) {
            FOCUS_LISTENER_ATTACHED.remove(activity);
        }
    }
}
