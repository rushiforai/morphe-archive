package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.View;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** GTA 5-style circular radial selection wheel hosted inside the floating voice overlay. */
public final class RamblerRadialWheelView extends View {
    public static final int MODE_ORB_WHEEL = 0, MODE_LANGUAGES_ONLY = 1, MODE_MIC_VOICE_WHEEL = 2;
    public static final int TYPE_LANGUAGE = 0, TYPE_EXPAND_TOOLBAR = 1, ACTION_EXPAND_TOOLBAR = 1,
            TYPE_FULL_KEYBOARD = 2, ACTION_FULL_KEYBOARD = 2, ACTION_UNDO_LAST = 3, ACTION_SEND_ENTER = 4,
            TYPE_OPEN_SETTINGS = 5, ACTION_OPEN_SETTINGS = 5, TYPE_ADD_LANGUAGES = 6, ACTION_ADD_LANGUAGES = 6,
            TYPE_VOICE_MODE_RAMBLER_PLUS = 7, TYPE_VOICE_MODE_STANDARD = 8, TYPE_VOICE_MODE_OFFLINE = 9,
            TYPE_TOGGLE_TRANSLATE = 10, TYPE_VOICE_SETTINGS = 11, TYPE_CYCLE_VOICE_MODE = 12;
    public static final float OUTER_RADIUS_DP = 112f, INNER_HUB_RADIUS_DP = 34f, HOVER_POP_DP = 6f,
            EDGE_MARGIN_DP = 8f, NORMAL_ARM_DRAG_DP = 10f, EDGE_ARM_DRAG_DP = 15f;
    public static final long BLOOM_DURATION_MS = 160L;

    private static final int MAX_WHEEL_LANGUAGES = 10;
    private static final float[] QA_TOP_SWEEP = {108f, 96f, 92f, 86f, 82f, 78f, 78f, 74f}, QA_BOT_SWEEP = {84f, 72f, 60f, 52f, 46f, 42f, 42f, 38f},
            STD_TOP_SWEEP = {108f, 108f, 108f, 100f, 96f, 90f, 90f, 84f}, STD_BOT_SWEEP = {84f, 84f, 84f, 72f, 60f, 52f, 52f, 46f};

    public static final class Sector {
        public final int type;
        public final String shortLabel, detailLabel;
        public final RamblerVoiceOrbLanguageBridge.LanguageOption languageOption;
        public final boolean activeLanguage;
        public final float startDeg, sweepDeg, midDeg;
        public Sector(int type, String shortLabel, String detailLabel,
                RamblerVoiceOrbLanguageBridge.LanguageOption languageOption, boolean activeLanguage, float startDeg, float sweepDeg) {
            this.type = type; this.shortLabel = shortLabel == null ? "" : shortLabel; this.detailLabel = detailLabel == null ? "" : detailLabel;
            this.languageOption = languageOption; this.activeLanguage = activeLanguage;
            this.startDeg = normalizeDegrees(startDeg); this.sweepDeg = Math.max(0f, Math.min(360f, sweepDeg)); this.midDeg = normalizeDegrees(this.startDeg + this.sweepDeg * 0.5f);
        }
    }

    public interface Listener { void onSectorCommitted(Sector sector); void onWheelCancelled(); }

    private final float density;
    private final Paint scrimPaint = RamblerWaveformPrimitives.newFillPaint(), shadowPaint = RamblerWaveformPrimitives.newFillPaint(),
            wedgeFillPaint = RamblerWaveformPrimitives.newFillPaint(), wedgeStrokePaint = RamblerWaveformPrimitives.newStrokePaint(0f),
            hubFillPaint = RamblerWaveformPrimitives.newFillPaint(), hubBorderPaint = RamblerWaveformPrimitives.newStrokePaint(0f),
            iconFillPaint = RamblerWaveformPrimitives.newFillPaint(), iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(),
            labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG), hubTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG), activeDotPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint.FontMetrics fmScratch = new Paint.FontMetrics();
    private final Path wedgePath = new Path(), iconPath = new Path();
    private final RectF outerArcRect = new RectF(), innerArcRect = new RectF(), iconRect = new RectF(), safeBounds = new RectF();
    private final float[] centerOut = new float[2];

    private boolean wheelOpen, wheelCenterShifted, pointerArmed, darkMode = true, reduceMotion;
    private List<Sector> sectors = Collections.emptyList();
    private int hoveredIndex = -1;
    private float wheelCenterX, wheelCenterY, openPointerX, openPointerY, effectiveOuterRadiusPx, effectiveInnerRadiusPx, lastHubMaxW = -1f;
    private long openUptimeMs;
    private RamblerKeyboardThemeSampler.KeyboardPalette keyboardPalette;
    private Listener listener;
    private String lastHubRaw = "", lastHubLine1 = "", lastHubLine2 = "";

    public RamblerRadialWheelView(Context ctx) {
        super(ctx); density = RamblerWaveformPrimitives.densityOrDefault(ctx, 2f);
        effectiveOuterRadiusPx = dp(OUTER_RADIUS_DP); effectiveInnerRadiusPx = dp(INNER_HUB_RADIUS_DP);
        wedgeStrokePaint.setStrokeWidth(dp(1.4f)); hubBorderPaint.setStrokeWidth(dp(1.35f));
        Typeface bold = Typeface.create(Typeface.DEFAULT, Typeface.BOLD);
        labelPaint.setTextAlign(Paint.Align.CENTER); labelPaint.setTypeface(bold); labelPaint.setTextSize(dp(12f));
        hubTextPaint.setTextAlign(Paint.Align.CENTER); hubTextPaint.setTypeface(bold); hubTextPaint.setTextSize(dp(10.5f));
        refreshTheme(); setVisibility(View.GONE); setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setListener(Listener l) { listener = l; }
    public boolean isWheelOpen() { return wheelOpen; }
    public int getHoveredIndex() { return hoveredIndex; }
    public Sector getHoveredSector() { return (hoveredIndex >= 0 && hoveredIndex < sectors.size()) ? sectors.get(hoveredIndex) : null; }
    public List<Sector> getSectorsForTesting() { return sectors; }
    public float getWheelCenterX() { return wheelCenterX; }
    public float getWheelCenterY() { return wheelCenterY; }
    public float getEffectiveOuterRadiusPx() { return effectiveOuterRadiusPx; }
    public float getEffectiveInnerRadiusPx() { return effectiveInnerRadiusPx; }
    public RamblerKeyboardThemeSampler.KeyboardPalette getKeyboardPaletteForTesting() { return keyboardPalette; }
    public void refreshTheme() { refreshTheme(null); }
    public void refreshTheme(Boolean d) { applyKeyboardPalette(RamblerKeyboardThemeSampler.fallbackPalette(getContext(), d)); }
    public void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette p) {
        Context c = getContext(); RamblerKeyboardThemeSampler.KeyboardPalette res = p != null ? p : RamblerKeyboardThemeSampler.fallbackPalette(c, null);
        keyboardPalette = res; darkMode = res.dark; reduceMotion = RamblerWaveformPrimitives.isReduceMotion(c); invalidate();
    }

    public boolean open(int m, List<RamblerVoiceOrbLanguageBridge.LanguageOption> l, float ax, float ay, RectF b) { return open(m, l, ax, ay, ax, ay, b, false); }
    public boolean open(int m, List<RamblerVoiceOrbLanguageBridge.LanguageOption> l, float ax, float ay, float px, float py, RectF b) { return open(m, l, ax, ay, px, py, b, false); }
    public boolean open(int m, float ax, float ay, float px, float py, List<RamblerVoiceOrbLanguageBridge.LanguageOption> l, String activeId, boolean qa) { return open(m, applyActiveLanguageId(l, activeId), ax, ay, px, py, null, qa); }
    public boolean open(int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs, float ax, float ay, float px, float py, RectF bounds, boolean qa) {
        return openWithSectors(buildSectors(mode, langs, qa), ax, ay, px, py, bounds);
    }

    public boolean openMicVoiceWheel(String activeVoiceMode, boolean translateOn, String translateTargetBadge,
            float ax, float ay, float px, float py, RectF bounds) {
        return openWithSectors(buildMicVoiceSectors(activeVoiceMode, translateOn, translateTargetBadge), ax, ay, px, py, bounds);
    }

    public boolean openOrbWithVoiceControls(List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs, boolean qa,
            String activeVoiceMode, boolean translateOn, String translateTargetBadge,
            float ax, float ay, float px, float py, RectF bounds) {
        return openWithSectors(buildOrbSectorsWithVoiceControls(langs, qa, activeVoiceMode, translateOn, translateTargetBadge), ax, ay, px, py, bounds);
    }

    private boolean openWithSectors(List<Sector> built, float ax, float ay, float px, float py, RectF bounds) {
        if (keyboardPalette == null) refreshTheme(); else reduceMotion = RamblerWaveformPrimitives.isReduceMotion(getContext());
        if (built == null || built.isEmpty()) return false;
        sectors = built; hoveredIndex = -1;
        if (bounds != null && bounds.width() > 0f && bounds.height() > 0f) safeBounds.set(bounds);
        else safeBounds.set(0f, 0f, getWidth() > 0 ? getWidth() : dp(360f), getHeight() > 0 ? getHeight() : dp(640f));
        float edgePad = dp(EDGE_MARGIN_DP), maxFit = Math.max(dp(68f), Math.min(safeBounds.width(), safeBounds.height()) * 0.5f - edgePad - dp(HOVER_POP_DP));
        effectiveOuterRadiusPx = Math.min(dp(OUTER_RADIUS_DP), maxFit); effectiveInnerRadiusPx = Math.min(dp(INNER_HUB_RADIUS_DP), effectiveOuterRadiusPx * 0.34f);
        clampWheelCenter(ax, ay, effectiveOuterRadiusPx + dp(HOVER_POP_DP), edgePad, safeBounds, centerOut);
        wheelCenterX = centerOut[0]; wheelCenterY = centerOut[1]; openPointerX = px; openPointerY = py;
        float dx = wheelCenterX - ax, dy = wheelCenterY - ay, eps = dp(6f); wheelCenterShifted = (dx * dx + dy * dy) > (eps * eps);
        pointerArmed = false; openUptimeMs = SystemClock.uptimeMillis(); wheelOpen = true;
        setVisibility(View.VISIBLE); invalidate(); if (!reduceMotion) postInvalidateOnAnimation(); return true;
    }

    public void updatePointer(float x, float y) {
        if (!wheelOpen) return;
        if (!pointerArmed) {
            float dx = x - openPointerX, dy = y - openPointerY, th = dp(wheelCenterShifted ? EDGE_ARM_DRAG_DP : NORMAL_ARM_DRAG_DP);
            if (dx * dx + dy * dy < th * th) { if (hoveredIndex != -1) { hoveredIndex = -1; invalidate(); } return; }
            pointerArmed = true;
        }
        int next = computeSectorIndex(x - wheelCenterX, y - wheelCenterY, effectiveInnerRadiusPx, sectors);
        if (next != hoveredIndex) { hoveredIndex = next; if (next >= 0) try { performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) {} invalidate(); }
    }

    public Sector commitAndDismiss() { if (!wheelOpen) return null; Sector c = getHoveredSector(); closeInternal(); if (listener != null) { if (c != null) listener.onSectorCommitted(c); else listener.onWheelCancelled(); } return c; }
    public void cancelAndDismiss() { if (!wheelOpen) return; closeInternal(); if (listener != null) listener.onWheelCancelled(); }
    private void closeInternal() { wheelOpen = wheelCenterShifted = pointerArmed = false; hoveredIndex = -1; setVisibility(View.GONE); invalidate(); }

    public static float normalizeDegrees(float d) { float m = d % 360f; return m < 0f ? m + 360f : m; }
    public static boolean angleInSector(float a, float start, float sweep) { return sweep >= 360f || (sweep > 0f && normalizeDegrees(a - start) < sweep); }
    public static int computeSectorIndex(float dx, float dy, float deadR, List<Sector> sectors) {
        if (sectors == null || sectors.isEmpty() || dx * dx + dy * dy < Math.max(0f, deadR) * Math.max(0f, deadR)) return -1;
        float deg = normalizeDegrees((float) Math.toDegrees(Math.atan2(dy, dx)));
        for (int i = 0; i < sectors.size(); i++) { Sector s = sectors.get(i); if (s != null && angleInSector(deg, s.startDeg, s.sweepDeg)) return i; }
        return -1;
    }
    public static void clampWheelCenter(float ax, float ay, float outerR, float margin, RectF safe, float[] out) {
        if (out == null || out.length < 2) return; if (safe == null) { out[0] = ax; out[1] = ay; return; }
        float pad = Math.max(0f, outerR) + Math.max(0f, margin), minX = safe.left + pad, maxX = safe.right - pad, minY = safe.top + pad, maxY = safe.bottom - pad;
        out[0] = minX <= maxX ? RamblerWaveformPrimitives.clamp(ax, minX, maxX) : safe.centerX();
        out[1] = minY <= maxY ? RamblerWaveformPrimitives.clamp(ay, minY, maxY) : safe.centerY();
    }

    private static List<RamblerVoiceOrbLanguageBridge.LanguageOption> applyActiveLanguageId(List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs, String id) {
        if (langs == null || langs.isEmpty() || id == null || id.trim().isEmpty()) return langs;
        String t = id.trim(); boolean m = false;
        for (RamblerVoiceOrbLanguageBridge.LanguageOption o : langs) if (o != null && matchesLanguageId(o, t)) { m = true; break; }
        if (!m) return langs;
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> upd = new ArrayList<>(langs.size());
        for (RamblerVoiceOrbLanguageBridge.LanguageOption o : langs) if (o != null) upd.add(o.withActive(matchesLanguageId(o, t)));
        return upd;
    }
    private static boolean matchesLanguageId(RamblerVoiceOrbLanguageBridge.LanguageOption o, String t) { return t.equalsIgnoreCase(o.badge) || t.equalsIgnoreCase(o.languageTag) || t.equalsIgnoreCase(o.layoutId) || t.equalsIgnoreCase(o.displayName); }

    public static List<Sector> buildSectors(int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> raw) { return buildSectors(mode, raw, false); }
    public static List<Sector> buildSectors(int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> raw, boolean qa) {
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs = new ArrayList<>();
        if (raw != null) for (RamblerVoiceOrbLanguageBridge.LanguageOption o : raw) if (o != null && langs.size() < MAX_WHEEL_LANGUAGES) langs.add(o);
        int n = langs.size();
        if (mode == MODE_LANGUAGES_ONLY) {
            List<Sector> res = new ArrayList<>(n + 1); float sw = 360f / (n + 1), st = normalizeDegrees(90f - sw * 0.5f), cur = normalizeDegrees(st + sw);
            res.add(new Sector(TYPE_ADD_LANGUAGES, "+ Langs", "Add Languages", null, false, st, sw));
            for (int i = 0; i < n; i++) { RamblerVoiceOrbLanguageBridge.LanguageOption o = langs.get(i); res.add(new Sector(TYPE_LANGUAGE, o.badge, o.displayName, o, o.active, cur + i * sw, (i == n - 1) ? (360f - sw - i * sw) : sw)); }
            return Collections.unmodifiableList(res);
        }
        if (!qa && n <= 1) {
            List<Sector> res = new ArrayList<>(n + 3);
            res.add(new Sector(TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 180f, 90f));
            res.add(new Sector(TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, n == 0 ? 90f : 70f));
            if (n == 1) { RamblerVoiceOrbLanguageBridge.LanguageOption o = langs.get(0); res.add(new Sector(TYPE_LANGUAGE, o.badge, o.displayName, o, o.active, 340f, 70f)); }
            res.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, n == 0 ? 0f : 50f, n == 0 ? 180f : 130f));
            return Collections.unmodifiableList(res);
        }
        int ti = Math.min(n, QA_TOP_SWEEP.length - 1), qai = qa ? 1 : 0, right = (n + 1) / 2, left = n - right;
        float topSw = (qa ? QA_TOP_SWEEP : STD_TOP_SWEEP)[ti], botSw = (qa ? QA_BOT_SWEEP : STD_BOT_SWEEP)[ti], ht = topSw * 0.5f, hb = botSw * 0.5f, arc = 180f - ht - hb;
        List<Sector> res = new ArrayList<>(n + (qa ? 5 : 3));
        res.add(new Sector(TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 270f - ht, ht));
        res.add(new Sector(TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, ht));
        addSideSectors(res, langs, 0, right, normalizeDegrees(270f + ht), arc / (right + qai), arc, qa, false);
        res.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 90f - hb, botSw));
        addSideSectors(res, langs, right, left, normalizeDegrees(90f + hb), arc / (left + qai), arc, qa, true);
        return Collections.unmodifiableList(res);
    }

    public static List<Sector> buildMicVoiceSectors(String activeVoiceMode, boolean translateOn, String translateTargetBadge) {
        String norm = normalizeVoiceModeKey(activeVoiceMode);
        boolean isOff = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(norm),
                isStd = RamblerEnhancementsSettings.VOICE_MODE_STANDARD.equals(norm),
                isRp = !isOff && !isStd;
        String safeBadge = (translateTargetBadge == null || translateTargetBadge.trim().isEmpty()) ? "EN" : translateTargetBadge.trim();
        List<Sector> res = new ArrayList<>(5);
        res.add(new Sector(TYPE_VOICE_MODE_RAMBLER_PLUS, "Rambler+", "Rambler+ Voice", null, isRp, 180f, 60f));
        res.add(new Sector(TYPE_VOICE_MODE_STANDARD, "Standard", "Standard Voice", null, isStd, 240f, 60f));
        res.add(new Sector(TYPE_VOICE_MODE_OFFLINE, "Offline", "Offline (Beta)", null, isOff, 300f, 60f));
        res.add(new Sector(TYPE_TOGGLE_TRANSLATE, translateOn ? (safeBadge.contains("\u21C4") ? safeBadge : ("\u21C4 " + safeBadge)) : "Translate",
                translateOn ? ("Translate ON (" + (safeBadge.contains("\u21C4") ? safeBadge : ("\u21C4 " + safeBadge)) + ")") : "Translate OFF", null, translateOn, 0f, 90f));
        res.add(new Sector(TYPE_VOICE_SETTINGS, "Settings", "Voice Settings", null, false, 90f, 90f));
        return Collections.unmodifiableList(res);
    }

    public static List<Sector> buildOrbSectorsWithVoiceControls(List<RamblerVoiceOrbLanguageBridge.LanguageOption> raw,
            boolean qa, String activeVoiceMode, boolean translateOn, String translateTargetBadge) {
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs = new ArrayList<>();
        if (raw != null) for (RamblerVoiceOrbLanguageBridge.LanguageOption o : raw) if (o != null && langs.size() < MAX_WHEEL_LANGUAGES) langs.add(o);
        int n = langs.size(), ti = Math.min(n, QA_TOP_SWEEP.length - 1), qai = qa ? 1 : 0, right = (n + 1) / 2, left = n - right;
        float topSw = (qa ? QA_TOP_SWEEP : STD_TOP_SWEEP)[ti], botSw = (qa ? QA_BOT_SWEEP : STD_BOT_SWEEP)[ti], ht = topSw * 0.5f, hb = botSw * 0.5f, arc = 180f - ht - hb;
        String norm = normalizeVoiceModeKey(activeVoiceMode);
        String modeShort = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(norm) ? "Offline"
                : (RamblerEnhancementsSettings.VOICE_MODE_STANDARD.equals(norm) ? "Std" : "Rambler+");
        String modeDetail = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(norm) ? "Mode: Offline"
                : (RamblerEnhancementsSettings.VOICE_MODE_STANDARD.equals(norm) ? "Mode: Standard" : "Mode: Rambler+");
        String safeBadge = (translateTargetBadge == null || translateTargetBadge.trim().isEmpty()) ? "EN" : translateTargetBadge.trim();
        String trShort = translateOn ? (safeBadge.contains("\u21C4") ? safeBadge : ("\u21C4 " + safeBadge)) : "Translate";
        String trDetail = translateOn ? ("Translate ON (" + (safeBadge.contains("\u21C4") ? safeBadge : ("\u21C4 " + safeBadge)) + ")") : "Translate OFF";
        if (!qa && n <= 2) {
            List<Sector> res = new ArrayList<>(n + 5);
            res.add(new Sector(TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 218f, 52f));
            res.add(new Sector(TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, 52f));
            if (n == 0) {
                res.add(new Sector(TYPE_TOGGLE_TRANSLATE, trShort, trDetail, null, translateOn, 322f, 70f));
                res.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 32f, 116f));
                res.add(new Sector(TYPE_CYCLE_VOICE_MODE, modeShort, modeDetail, null, false, 148f, 70f));
            } else if (n == 1) {
                RamblerVoiceOrbLanguageBridge.LanguageOption o0 = langs.get(0);
                res.add(new Sector(TYPE_LANGUAGE, o0.badge, o0.displayName, o0, o0.active, 322f, 42f));
                res.add(new Sector(TYPE_TOGGLE_TRANSLATE, trShort, trDetail, null, translateOn, 4f, 28f));
                res.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 32f, 116f));
                res.add(new Sector(TYPE_CYCLE_VOICE_MODE, modeShort, modeDetail, null, false, 148f, 70f));
            } else {
                RamblerVoiceOrbLanguageBridge.LanguageOption o0 = langs.get(0), o1 = langs.get(1);
                res.add(new Sector(TYPE_LANGUAGE, o0.badge, o0.displayName, o0, o0.active, 322f, 42f));
                res.add(new Sector(TYPE_TOGGLE_TRANSLATE, trShort, trDetail, null, translateOn, 4f, 30f));
                res.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 34f, 112f));
                res.add(new Sector(TYPE_CYCLE_VOICE_MODE, modeShort, modeDetail, null, false, 146f, 30f));
                res.add(new Sector(TYPE_LANGUAGE, o1.badge, o1.displayName, o1, o1.active, 176f, 42f));
            }
            return Collections.unmodifiableList(res);
        }
        List<Sector> res = new ArrayList<>(n + (qa ? 7 : 5));
        res.add(new Sector(TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 270f - ht, ht));
        res.add(new Sector(TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, ht));
        float rStart = normalizeDegrees(270f + ht), rStep = arc / (right + 1 + qai);
        for (int i = 0; i < right; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption o = langs.get(i);
            res.add(new Sector(TYPE_LANGUAGE, o.badge, o.displayName, o, o.active, rStart + i * rStep, rStep));
        }
        res.add(new Sector(TYPE_TOGGLE_TRANSLATE, trShort, trDetail, null, translateOn, rStart + right * rStep, qa ? rStep : (arc - right * rStep)));
        if (qa) res.add(new Sector(ACTION_SEND_ENTER, "Enter", "Enter / Submit", null, false, rStart + (right + 1) * rStep, arc - (right + 1) * rStep));
        res.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 90f - hb, botSw));
        float lStart = normalizeDegrees(90f + hb), lStep = arc / (left + 1 + qai);
        int lOff = 0;
        if (qa) res.add(new Sector(ACTION_UNDO_LAST, "Undo", "Undo Last", null, false, lStart + (lOff++) * lStep, lStep));
        res.add(new Sector(TYPE_CYCLE_VOICE_MODE, modeShort, modeDetail, null, false, lStart + (lOff++) * lStep, left == 0 ? (arc - (lOff - 1) * lStep) : lStep));
        for (int i = 0; i < left; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption o = langs.get(right + i);
            int sl = i + lOff;
            res.add(new Sector(TYPE_LANGUAGE, o.badge, o.displayName, o, o.active, lStart + sl * lStep, i == left - 1 ? (arc - sl * lStep) : lStep));
        }
        return Collections.unmodifiableList(res);
    }

    private static String normalizeVoiceModeKey(String raw) {
        if (raw == null) return RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS;
        String t = raw.trim().toLowerCase(java.util.Locale.US);
        if ("offline".equals(t) || "hex".equals(t)) return RamblerEnhancementsSettings.VOICE_MODE_OFFLINE;
        if ("standard".equals(t) || "traditional".equals(t) || "basic".equals(t)) return RamblerEnhancementsSettings.VOICE_MODE_STANDARD;
        return RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS;
    }

    private static void addSideSectors(List<Sector> out, List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs, int off, int count, float st, float step, float arc, boolean qa, boolean undoFirst) {
        int qOff = (qa && undoFirst) ? 1 : 0;
        if (qa && undoFirst) out.add(new Sector(ACTION_UNDO_LAST, "Undo", "Undo Last", null, false, st, count == 0 ? arc : step));
        for (int i = 0; i < count; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption o = langs.get(off + i); int sl = i + qOff;
            out.add(new Sector(TYPE_LANGUAGE, o.badge, o.displayName, o, o.active, st + sl * step, (i == count - 1 && (!qa || undoFirst)) ? (arc - sl * step) : step));
        }
        if (qa && !undoFirst) out.add(new Sector(ACTION_SEND_ENTER, "Enter", "Enter / Submit", null, false, st + count * step, arc - count * step));
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c); if (!wheelOpen || sectors.isEmpty()) return;
        RamblerKeyboardThemeSampler.KeyboardPalette p = keyboardPalette != null ? keyboardPalette : (keyboardPalette = RamblerKeyboardThemeSampler.fallbackPalette(getContext(), darkMode));
        float bloom = reduceMotion ? 1f : RamblerWaveformPrimitives.clamp((SystemClock.uptimeMillis() - openUptimeMs) / (float) BLOOM_DURATION_MS, 0.05f, 1f);
        float inv = bloom - 1f, scale = reduceMotion ? 1f : (1f + 2.15f * inv * inv * inv + 1.15f * inv * inv), af = RamblerWaveformPrimitives.clamp(bloom * 1.25f, 0f, 1f);
        scrimPaint.setColor(Color.argb(Math.round((p.dark ? 88 : 52) * af), 0, 0, 0)); c.drawRect(0f, 0f, getWidth(), getHeight(), scrimPaint);
        c.save(); c.translate(wheelCenterX, wheelCenterY); c.scale(scale, scale);
        float outR = effectiveOuterRadiusPx, inR = effectiveInnerRadiusPx, pop = dp(HOVER_POP_DP);
        shadowPaint.setColor(Color.argb(Math.round((p.dark ? 105 : 48) * af), 0, 0, 0)); c.drawCircle(0f, dp(3f), outR + dp(5f), shadowPaint);
        int baseBg = RamblerWaveformPrimitives.applyAlpha(RamblerWaveformPrimitives.blendColor(p.surface, p.dark ? Color.BLACK : Color.WHITE, 0.14f), 0.92f);
        wedgeFillPaint.setColor(RamblerWaveformPrimitives.applyAlpha(baseBg, af)); drawAnnulusWedge(c, 0f, 360f, inR, outR, wedgeFillPaint);
        int idleBg = RamblerWaveformPrimitives.applyAlpha(p.amoled ? p.surfaceElevated : p.surface, 0.95f), expBg = RamblerWaveformPrimitives.blendColor(idleBg, p.accent, p.dark ? 0.18f : 0.12f), qaBg = RamblerWaveformPrimitives.applyAlpha(p.surfaceElevated, 0.96f);
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < sectors.size(); i++) {
            boolean hov = i == hoveredIndex; if (hov != (pass == 1)) continue;
            Sector s = sectors.get(i); float wOutR = hov ? outR + pop : outR;
            int fill = hov ? p.accent : (isActiveVoiceOrTranslate(s) ? RamblerWaveformPrimitives.blendColor(idleBg, p.accent, p.dark ? 0.28f : 0.18f)
                    : ((s.type == TYPE_EXPAND_TOOLBAR || s.type == TYPE_ADD_LANGUAGES) ? expBg : ((s.type == TYPE_OPEN_SETTINGS || s.type == TYPE_VOICE_SETTINGS || s.type == ACTION_UNDO_LAST || s.type == ACTION_SEND_ENTER) ? qaBg : idleBg)));
            wedgeFillPaint.setColor(RamblerWaveformPrimitives.applyAlpha(fill, af)); drawAnnulusWedge(c, s.startDeg, s.sweepDeg, inR + dp(1.5f), wOutR, wedgeFillPaint);
            wedgeStrokePaint.setColor(RamblerWaveformPrimitives.applyAlpha(hov ? (p.dark ? 0xCCFFFFFF : 0x99FFFFFF) : p.border, af)); wedgeStrokePaint.setStrokeWidth(hov ? dp(2f) : dp(1.25f));
            drawAnnulusWedge(c, s.startDeg, s.sweepDeg, inR + dp(1.5f), wOutR, wedgeStrokePaint);
            drawSectorContent(c, s, inR, wOutR, hov, hov ? p.onAccent : p.foreground, p, af);
        }
        int hubBg = RamblerWaveformPrimitives.applyAlpha(p.amoled ? 0xFF06070A : RamblerWaveformPrimitives.blendColor(p.surface, p.dark ? Color.BLACK : Color.WHITE, 0.12f), 0.97f);
        hubFillPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hubBg, af)); c.drawCircle(0f, 0f, inR, hubFillPaint);
        hubBorderPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hoveredIndex >= 0 ? p.accent : p.border, af)); c.drawCircle(0f, 0f, inR, hubBorderPaint);
        drawCenterHubLabel(c, inR, p, af); c.restore(); if (!reduceMotion && bloom < 1f) postInvalidateOnAnimation();
    }

    private void drawAnnulusWedge(Canvas c, float start, float sweep, float inR, float outR, Paint paint) {
        wedgePath.reset();
        if (sweep >= 359.9f) { wedgePath.addCircle(0f, 0f, outR, Path.Direction.CW); wedgePath.addCircle(0f, 0f, inR, Path.Direction.CCW); wedgePath.setFillType(Path.FillType.EVEN_ODD); }
        else { outerArcRect.set(-outR, -outR, outR, outR); innerArcRect.set(-inR, -inR, inR, inR); wedgePath.arcTo(outerArcRect, start, sweep, true); wedgePath.arcTo(innerArcRect, start + sweep, -sweep, false); wedgePath.close(); }
        c.drawPath(wedgePath, paint);
    }

    private void drawSectorContent(Canvas c, Sector s, float inR, float outR, boolean hov, int fgColor, RamblerKeyboardThemeSampler.KeyboardPalette p, float af) {
        float midR = (inR + outR) * 0.52f; double rad = Math.toRadians(s.midDeg); float cx = (float) (Math.cos(rad) * midR), cy = (float) (Math.sin(rad) * midR);
        int fg = RamblerWaveformPrimitives.applyAlpha(fgColor, af);
        if (s.type != TYPE_LANGUAGE) {
            float sz = dp(s.sweepDeg < 46f ? 8.2f : 9.5f), iy = cy - dp(6f);
            iconStrokePaint.setColor(fg); iconStrokePaint.setStrokeWidth(dp(1.75f)); iconFillPaint.setColor(fg);
            switch (s.type) {
                case TYPE_EXPAND_TOOLBAR -> { iconStrokePaint.setStrokeWidth(dp(1.7f)); float w = sz * 1.15f, h = sz * 0.68f, dR = dp(1.5f); iconRect.set(cx - w, iy - h, cx + w, iy + h); c.drawRoundRect(iconRect, h, h, iconStrokePaint); c.drawCircle(cx - w * 0.45f, iy, dR, iconFillPaint); c.drawCircle(cx, iy, dR * 1.2f, iconFillPaint); c.drawCircle(cx + w * 0.45f, iy, dR, iconFillPaint); }
                case TYPE_OPEN_SETTINGS, TYPE_VOICE_SETTINGS -> RamblerWaveformPrimitives.drawSettingsGearIcon(c, cx, iy, sz, dp(1.65f), fg, iconStrokePaint);
                case TYPE_ADD_LANGUAGES -> { float arm = sz * 0.42f; c.drawCircle(cx, iy, sz * 0.80f, iconStrokePaint); c.drawLine(cx - arm, iy, cx + arm, iy, iconStrokePaint); c.drawLine(cx, iy - arm, cx, iy + arm, iconStrokePaint); }
                case TYPE_FULL_KEYBOARD -> RamblerWaveformPrimitives.drawKeyboardIcon(c, cx, iy, sz * 1.12f, sz * 0.78f, dp(2.4f), dp(1.05f), dp(1.55f), fg, iconFillPaint, iconStrokePaint, iconRect);
                case ACTION_UNDO_LAST -> drawUndoIcon(c, cx, iy, sz);
                case ACTION_SEND_ENTER -> RamblerWaveformPrimitives.drawEnterOrSearchIcon(c, cx, iy, sz, dp(1.75f), false, fg, iconStrokePaint, iconPath);
                case TYPE_VOICE_MODE_RAMBLER_PLUS, TYPE_VOICE_MODE_STANDARD, TYPE_VOICE_MODE_OFFLINE, TYPE_CYCLE_VOICE_MODE ->
                        RamblerWaveformPrimitives.drawMicWithBadge(c, cx, iy, sz * 0.92f, dp(1.45f), fg, iconFillPaint, iconStrokePaint, iconRect, iconPath,
                                s.type != TYPE_VOICE_MODE_OFFLINE && !(s.type == TYPE_CYCLE_VOICE_MODE && "Offline".equals(s.shortLabel)));
                case TYPE_TOGGLE_TRANSLATE -> drawSwapArrowsIcon(c, cx, iy, sz * 0.95f);
                default -> {}
            }
            labelPaint.setColor(fg); labelPaint.setTextSize(dp(s.sweepDeg < 46f ? 9.4f : 10.5f)); c.drawText(s.shortLabel, cx, cy + dp(12f), labelPaint);
            if (isActiveVoiceOrTranslate(s)) {
                activeDotPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hov ? p.onAccent : p.accent, af));
                c.drawCircle(cx, cy + dp(18.5f), dp(2.5f), activeDotPaint);
            }
            return;
        }
        String badge = s.shortLabel != null ? s.shortLabel : "";
        if (RamblerFloatingVoiceToolbarView.isMixedBadge(badge)) {
            boolean sub = s.sweepDeg >= 42f; labelPaint.setColor(fg); labelPaint.setTextSize(dp(sub ? 12.6f : 11.2f)); labelPaint.getFontMetrics(fmScratch);
            c.drawText("MIX", cx, (sub ? (cy - dp(4.5f)) : (cy - (s.activeLanguage ? dp(3.5f) : 0f))) - (fmScratch.ascent + fmScratch.descent) * 0.5f, labelPaint);
            if (sub) { labelPaint.setColor(RamblerWaveformPrimitives.applyAlpha(fgColor, af * 0.78f)); labelPaint.setTextSize(dp(8.4f)); labelPaint.getFontMetrics(fmScratch); c.drawText(badge.contains("\u2192") ? badge : "abc\u2192\u09ac\u09be\u0982", cx, cy + dp(6.2f) - (fmScratch.ascent + fmScratch.descent) * 0.5f, labelPaint); }
            if (s.activeLanguage) { activeDotPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hov ? p.onAccent : 0xFFF59E0B, af)); c.drawCircle(cx, cy + dp(sub ? 14f : 9.5f), dp(2.8f), activeDotPaint); }
            return;
        }
        float tsDp = (badge.length() >= 6 ? 10.5f : (badge.length() >= 4 ? 11.8f : 13.5f)) - (s.sweepDeg < 42f ? 1.4f : 0f);
        labelPaint.setColor(fg); labelPaint.setTextSize(computeClampedBadgeTextSizePx(labelPaint, badge, dp(tsDp), dp(7.5f), midR, s.sweepDeg, dp(8f)));
        labelPaint.getFontMetrics(fmScratch); c.drawText(badge, cx, cy - (fmScratch.ascent + fmScratch.descent) * 0.5f - (s.activeLanguage ? dp(3.5f) : 0f), labelPaint);
        if (s.activeLanguage) { activeDotPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hov ? p.onAccent : (RamblerFloatingVoiceToolbarView.isPureBanglaBadge(badge) ? 0xFF10B981 : p.accent), af)); c.drawCircle(cx, cy + dp(10.5f), dp(3.1f), activeDotPaint); }
    }

    static float computeClampedBadgeTextSizePx(Paint p, String badge, float desPx, float minPx, float midR, float sweepDeg, float padPx) {
        if (p == null || badge == null || badge.isEmpty() || desPx <= 0f) return Math.max(0f, desPx);
        p.setTextSize(desPx); float mw = p.measureText(badge); if (mw <= 0f || midR <= 0f) return desPx;
        float maxW = Math.max(minPx, 2f * midR * (float) Math.sin(Math.toRadians(Math.min(160.0, Math.max(1.0, sweepDeg)) * 0.5)) - Math.max(0f, padPx));
        return mw <= maxW ? desPx : Math.max(minPx, desPx * (maxW / mw));
    }

    private static boolean isActiveVoiceOrTranslate(Sector s) {
        return s.activeLanguage && (s.type == TYPE_VOICE_MODE_RAMBLER_PLUS || s.type == TYPE_VOICE_MODE_STANDARD
                || s.type == TYPE_VOICE_MODE_OFFLINE || s.type == TYPE_TOGGLE_TRANSLATE);
    }

    private void drawSwapArrowsIcon(Canvas c, float cx, float cy, float sz) {
        float w = sz * 0.85f, dy = sz * 0.34f, hd = sz * 0.30f;
        iconPath.reset();
        iconPath.moveTo(cx - w, cy - dy); iconPath.lineTo(cx + w, cy - dy);
        iconPath.moveTo(cx + w - hd, cy - dy - hd); iconPath.lineTo(cx + w, cy - dy); iconPath.lineTo(cx + w - hd, cy - dy + hd);
        iconPath.moveTo(cx + w, cy + dy); iconPath.lineTo(cx - w, cy + dy);
        iconPath.moveTo(cx - w + hd, cy + dy - hd); iconPath.lineTo(cx - w, cy + dy); iconPath.lineTo(cx - w + hd, cy + dy + hd);
        c.drawPath(iconPath, iconStrokePaint);
    }

    private void drawUndoIcon(Canvas c, float cx, float cy, float sz) {
        float ty = cy - sz * 0.34f, by = cy + sz * 0.54f, lx = cx - sz * 0.72f, ar = (by - ty) * 0.5f, acx = cx + sz * 0.28f, hd = sz * 0.34f;
        iconPath.reset(); iconPath.moveTo(lx, ty); iconPath.lineTo(acx, ty); iconRect.set(acx - ar, ty, acx + ar, by);
        iconPath.arcTo(iconRect, -90f, 180f, false); iconPath.lineTo(cx - sz * 0.36f, by); c.drawPath(iconPath, iconStrokePaint);
        iconPath.reset(); iconPath.moveTo(lx + hd, ty - hd); iconPath.lineTo(lx, ty); iconPath.lineTo(lx + hd, ty + hd); c.drawPath(iconPath, iconStrokePaint);
    }

    private void drawCenterHubLabel(Canvas c, float inR, RamblerKeyboardThemeSampler.KeyboardPalette p, float af) {
        Sector hov = getHoveredSector(); String txt = hov != null ? hov.detailLabel : "Drag to pick";
        hubTextPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hov != null ? p.foreground : p.foregroundMuted, af));
        hubTextPaint.setTextSize(dp(hov != null ? 10.2f : 9.4f)); hubTextPaint.getFontMetrics(fmScratch);
        float mid = -(fmScratch.ascent + fmScratch.descent) * 0.5f, maxW = inR * 1.66f;
        if (hubTextPaint.measureText(txt) <= maxW) { c.drawText(txt, 0f, mid, hubTextPaint); return; }
        if (!txt.equals(lastHubRaw) || Math.abs(maxW - lastHubMaxW) > 0.5f) {
            int sp = txt.indexOf(' '), cut = (sp > 0 && sp < txt.length() - 1) ? sp : Math.max(1, txt.length() / 2);
            lastHubLine1 = ellipsizeToWidth(txt.substring(0, cut).trim(), hubTextPaint, maxW);
            lastHubLine2 = ellipsizeToWidth(txt.substring(sp == cut ? cut + 1 : cut).trim(), hubTextPaint, maxW);
            lastHubRaw = txt; lastHubMaxW = maxW;
        }
        float lh = (fmScratch.descent - fmScratch.ascent) * 0.92f;
        c.drawText(lastHubLine1, 0f, mid - lh * 0.48f, hubTextPaint); c.drawText(lastHubLine2, 0f, mid + lh * 0.52f, hubTextPaint);
    }

    private static String ellipsizeToWidth(String t, Paint p, float maxW) {
        if (t == null || t.isEmpty() || p.measureText(t) <= maxW) return t == null ? "" : t;
        int e = t.length() - 1; while (e > 1 && p.measureText(t.substring(0, e) + "\u2026") > maxW) e--;
        return t.substring(0, Math.max(1, e)) + "\u2026";
    }
    private float dp(float v) { return v * density; }
}
