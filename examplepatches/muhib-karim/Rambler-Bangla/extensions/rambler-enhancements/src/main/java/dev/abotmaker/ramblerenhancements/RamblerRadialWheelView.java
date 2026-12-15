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

/**
 * GTA 5-style circular radial selection wheel hosted inside the floating voice overlay.
 * Supports {@link #MODE_ORB_WHEEL} (with optional Quick Actions) and {@link #MODE_LANGUAGES_ONLY},
 * edge-aware center clamping, smooth bloom-in, center hub preview, and tactile clock-tick haptics.
 */
public final class RamblerRadialWheelView extends View {
    public static final int MODE_ORB_WHEEL = 0;
    public static final int MODE_LANGUAGES_ONLY = 1;

    public static final int TYPE_LANGUAGE = 0;
    public static final int TYPE_EXPAND_TOOLBAR = 1;
    public static final int TYPE_FULL_KEYBOARD = 2;
    public static final int ACTION_EXPAND_TOOLBAR = TYPE_EXPAND_TOOLBAR;
    public static final int ACTION_FULL_KEYBOARD = TYPE_FULL_KEYBOARD;
    public static final int ACTION_UNDO_LAST = 3;
    public static final int ACTION_SEND_ENTER = 4;
    public static final int TYPE_OPEN_SETTINGS = 5;
    public static final int ACTION_OPEN_SETTINGS = TYPE_OPEN_SETTINGS;
    public static final int TYPE_ADD_LANGUAGES = 6;
    public static final int ACTION_ADD_LANGUAGES = TYPE_ADD_LANGUAGES;

    public static final float OUTER_RADIUS_DP = 112f;
    public static final float INNER_HUB_RADIUS_DP = 34f;
    public static final float HOVER_POP_DP = 6f;
    public static final float EDGE_MARGIN_DP = 8f;
    public static final float NORMAL_ARM_DRAG_DP = 10f;
    public static final float EDGE_ARM_DRAG_DP = 15f;
    public static final long BLOOM_DURATION_MS = 160L;

    private static final int MAX_WHEEL_LANGUAGES = 10;

    public static final class Sector {
        public final int type;
        public final String shortLabel;
        public final String detailLabel;
        public final RamblerVoiceOrbLanguageBridge.LanguageOption languageOption;
        public final boolean activeLanguage;
        public final float startDeg;
        public final float sweepDeg;
        public final float midDeg;

        public Sector(int type, String shortLabel, String detailLabel,
                RamblerVoiceOrbLanguageBridge.LanguageOption languageOption,
                boolean activeLanguage, float startDeg, float sweepDeg) {
            this.type = type;
            this.shortLabel = shortLabel == null ? "" : shortLabel;
            this.detailLabel = detailLabel == null ? "" : detailLabel;
            this.languageOption = languageOption;
            this.activeLanguage = activeLanguage;
            this.startDeg = normalizeDegrees(startDeg);
            this.sweepDeg = Math.max(0f, Math.min(360f, sweepDeg));
            this.midDeg = normalizeDegrees(this.startDeg + this.sweepDeg * 0.5f);
        }
    }

    public interface Listener {
        void onSectorCommitted(Sector sector);
        void onWheelCancelled();
    }

    private final float density;
    private final Paint scrimPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint shadowPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint wedgeFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint wedgeStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint hubBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint iconStrokePaint = RamblerWaveformPrimitives.newRoundStrokePaint();
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activeDotPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Paint.FontMetrics fmScratch = new Paint.FontMetrics();

    private final Path wedgePath = new Path(), iconPath = new Path();
    private final RectF outerArcRect = new RectF(), innerArcRect = new RectF();
    private final RectF iconRect = new RectF(), safeBounds = new RectF();
    private final float[] centerOut = new float[2];

    private boolean wheelOpen, wheelCenterShifted, pointerArmed, darkMode = true, reduceMotion;
    private List<Sector> sectors = Collections.emptyList();
    private int hoveredIndex = -1;
    private float wheelCenterX, wheelCenterY, openPointerX, openPointerY;
    private float effectiveOuterRadiusPx, effectiveInnerRadiusPx;
    private long openUptimeMs;
    private RamblerKeyboardThemeSampler.KeyboardPalette keyboardPalette;
    private Listener listener;

    public RamblerRadialWheelView(Context context) {
        super(context);
        this.density = RamblerWaveformPrimitives.densityOrDefault(context, 2.0f);
        this.effectiveOuterRadiusPx = dp(OUTER_RADIUS_DP);
        this.effectiveInnerRadiusPx = dp(INNER_HUB_RADIUS_DP);

        wedgeStrokePaint.setStyle(Paint.Style.STROKE);
        wedgeStrokePaint.setStrokeWidth(dp(1.4f));
        hubBorderPaint.setStyle(Paint.Style.STROKE);
        hubBorderPaint.setStrokeWidth(dp(1.35f));

        Typeface bold = Typeface.create(Typeface.DEFAULT, Typeface.BOLD);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(bold);
        labelPaint.setTextSize(dp(12f));
        hubTextPaint.setTextAlign(Paint.Align.CENTER);
        hubTextPaint.setTypeface(bold);
        hubTextPaint.setTextSize(dp(10.5f));

        refreshTheme();
        setVisibility(View.GONE);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void setListener(Listener listener) { this.listener = listener; }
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

    public void refreshTheme(Boolean forcedDarkMode) {
        applyKeyboardPalette(RamblerKeyboardThemeSampler.fallbackPalette(getContext(), forcedDarkMode));
    }

    public void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        Context ctx = getContext();
        RamblerKeyboardThemeSampler.KeyboardPalette resolved =
                palette != null ? palette : RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
        keyboardPalette = resolved;
        darkMode = resolved.dark;
        reduceMotion = RamblerWaveformPrimitives.isReduceMotion(ctx);
        invalidate();
    }

    public boolean open(int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            float anchorX, float anchorY, RectF bounds) {
        return open(mode, languages, anchorX, anchorY, anchorX, anchorY, bounds, false);
    }

    public boolean open(int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            float anchorX, float anchorY, float initialPointerX, float initialPointerY, RectF bounds) {
        return open(mode, languages, anchorX, anchorY, initialPointerX, initialPointerY, bounds, false);
    }

    public boolean open(int mode, float anchorX, float anchorY, float pointerX, float pointerY,
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            String activeLanguageId, boolean includeQuickActions) {
        return open(mode, applyActiveLanguageId(languages, activeLanguageId),
                anchorX, anchorY, pointerX, pointerY, null, includeQuickActions);
    }

    public boolean open(int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            float anchorX, float anchorY, float initialPointerX, float initialPointerY,
            RectF bounds, boolean includeQuickActions) {
        if (keyboardPalette == null) {
            refreshTheme();
        } else {
            reduceMotion = RamblerWaveformPrimitives.isReduceMotion(getContext());
        }
        List<Sector> built = buildSectors(mode, languages, includeQuickActions);
        if (built.isEmpty()) {
            return false;
        }
        sectors = built;
        hoveredIndex = -1;

        if (bounds != null && bounds.width() > 0f && bounds.height() > 0f) {
            safeBounds.set(bounds);
        } else {
            safeBounds.set(0f, 0f, getWidth() > 0 ? getWidth() : dp(360f), getHeight() > 0 ? getHeight() : dp(640f));
        }

        float edgePad = dp(EDGE_MARGIN_DP);
        float maxFitRadius = Math.max(dp(68f),
                Math.min(safeBounds.width(), safeBounds.height()) * 0.5f - edgePad - dp(HOVER_POP_DP));
        effectiveOuterRadiusPx = Math.min(dp(OUTER_RADIUS_DP), maxFitRadius);
        effectiveInnerRadiusPx = Math.min(dp(INNER_HUB_RADIUS_DP), effectiveOuterRadiusPx * 0.34f);

        clampWheelCenter(anchorX, anchorY, effectiveOuterRadiusPx + dp(HOVER_POP_DP), edgePad, safeBounds, centerOut);
        wheelCenterX = centerOut[0];
        wheelCenterY = centerOut[1];
        openPointerX = initialPointerX;
        openPointerY = initialPointerY;
        float shiftDx = wheelCenterX - anchorX, shiftDy = wheelCenterY - anchorY, shiftEps = dp(6f);
        wheelCenterShifted = (shiftDx * shiftDx + shiftDy * shiftDy) > (shiftEps * shiftEps);
        pointerArmed = false;
        openUptimeMs = SystemClock.uptimeMillis();
        wheelOpen = true;

        setVisibility(View.VISIBLE);
        invalidate();
        if (!reduceMotion) {
            postInvalidateOnAnimation();
        }
        return true;
    }

    public void updatePointer(float xInOverlay, float yInOverlay) {
        if (!wheelOpen) {
            return;
        }
        if (!pointerArmed) {
            float adx = xInOverlay - openPointerX, ady = yInOverlay - openPointerY;
            float threshold = dp(wheelCenterShifted ? EDGE_ARM_DRAG_DP : NORMAL_ARM_DRAG_DP);
            if (adx * adx + ady * ady < threshold * threshold) {
                if (hoveredIndex != -1) {
                    hoveredIndex = -1;
                    invalidate();
                }
                return;
            }
            pointerArmed = true;
        }
        int next = computeSectorIndex(xInOverlay - wheelCenterX, yInOverlay - wheelCenterY, effectiveInnerRadiusPx, sectors);
        if (next != hoveredIndex) {
            hoveredIndex = next;
            if (next >= 0) {
                try { performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); } catch (Throwable ignored) {}
            }
            invalidate();
        }
    }

    public Sector commitAndDismiss() {
        if (!wheelOpen) {
            return null;
        }
        Sector chosen = getHoveredSector();
        closeInternal();
        Listener current = listener;
        if (current != null) {
            if (chosen != null) current.onSectorCommitted(chosen); else current.onWheelCancelled();
        }
        return chosen;
    }

    public void cancelAndDismiss() {
        if (!wheelOpen) {
            return;
        }
        closeInternal();
        Listener current = listener;
        if (current != null) {
            current.onWheelCancelled();
        }
    }

    private void closeInternal() {
        wheelOpen = false;
        hoveredIndex = -1;
        wheelCenterShifted = false;
        pointerArmed = false;
        setVisibility(View.GONE);
        invalidate();
    }

    // ---- Pure-Math Geometry & Sector Layout Helpers (Unit-Testable) ----

    public static float normalizeDegrees(float deg) {
        float mod = deg % 360f;
        return mod < 0f ? mod + 360f : mod;
    }

    public static boolean angleInSector(float angleDeg, float startDeg, float sweepDeg) {
        if (sweepDeg >= 360f) return true;
        if (sweepDeg <= 0f) return false;
        return normalizeDegrees(angleDeg - startDeg) < sweepDeg;
    }

    public static int computeSectorIndex(float dx, float dy, float deadzoneRadiusPx, List<Sector> sectors) {
        if (sectors == null || sectors.isEmpty()) return -1;
        float minDist = Math.max(0f, deadzoneRadiusPx);
        if (dx * dx + dy * dy < minDist * minDist) return -1;
        float angleDeg = normalizeDegrees((float) Math.toDegrees(Math.atan2(dy, dx)));
        for (int i = 0; i < sectors.size(); i++) {
            Sector sector = sectors.get(i);
            if (sector != null && angleInSector(angleDeg, sector.startDeg, sector.sweepDeg)) {
                return i;
            }
        }
        return -1;
    }

    public static void clampWheelCenter(
            float anchorX, float anchorY, float outerRadiusPx, float edgeMarginPx, RectF safeBounds, float[] outCenter) {
        if (outCenter == null || outCenter.length < 2) return;
        if (safeBounds == null) {
            outCenter[0] = anchorX;
            outCenter[1] = anchorY;
            return;
        }
        float pad = Math.max(0f, outerRadiusPx) + Math.max(0f, edgeMarginPx);
        float minX = safeBounds.left + pad, maxX = safeBounds.right - pad;
        float minY = safeBounds.top + pad, maxY = safeBounds.bottom - pad;
        outCenter[0] = minX <= maxX ? RamblerWaveformPrimitives.clamp(anchorX, minX, maxX) : safeBounds.centerX();
        outCenter[1] = minY <= maxY ? RamblerWaveformPrimitives.clamp(anchorY, minY, maxY) : safeBounds.centerY();
    }

    private static List<RamblerVoiceOrbLanguageBridge.LanguageOption> applyActiveLanguageId(
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages, String activeLanguageId) {
        if (languages == null || languages.isEmpty() || activeLanguageId == null || activeLanguageId.trim().isEmpty()) {
            return languages;
        }
        String target = activeLanguageId.trim();
        boolean matched = false;
        for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : languages) {
            if (opt != null && matchesLanguageId(opt, target)) { matched = true; break; }
        }
        if (!matched) return languages;
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> updated = new ArrayList<>(languages.size());
        for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : languages) {
            if (opt != null) updated.add(opt.withActive(matchesLanguageId(opt, target)));
        }
        return updated;
    }

    private static boolean matchesLanguageId(RamblerVoiceOrbLanguageBridge.LanguageOption opt, String target) {
        return target.equalsIgnoreCase(opt.badge) || target.equalsIgnoreCase(opt.languageTag)
                || target.equalsIgnoreCase(opt.layoutId) || target.equalsIgnoreCase(opt.displayName);
    }

    public static List<Sector> buildSectors(int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> rawLanguages) {
        return buildSectors(mode, rawLanguages, false);
    }

    public static List<Sector> buildSectors(
            int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> rawLanguages, boolean includeQuickActions) {
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs = new ArrayList<>();
        if (rawLanguages != null) {
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : rawLanguages) {
                if (opt != null && langs.size() < MAX_WHEEL_LANGUAGES) langs.add(opt);
            }
        }

        if (mode == MODE_LANGUAGES_ONLY) {
            int n = langs.size(), total = n + 1;
            List<Sector> result = new ArrayList<>(total);
            float sweep = 360f / total, addStart = normalizeDegrees(90f - sweep * 0.5f);
            result.add(new Sector(TYPE_ADD_LANGUAGES, "+ Langs", "Add Languages", null, false, addStart, sweep));
            float langCursor = normalizeDegrees(addStart + sweep);
            for (int i = 0; i < n; i++) {
                RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(i);
                result.add(new Sector(TYPE_LANGUAGE, opt.badge, opt.displayName, opt, opt.active,
                        langCursor + i * sweep, (i == n - 1) ? (360f - sweep - i * sweep) : sweep));
            }
            return Collections.unmodifiableList(result);
        }

        int n = langs.size();
        if (!includeQuickActions && n <= 1) {
            List<Sector> result = new ArrayList<>(n + 3);
            result.add(new Sector(TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 180f, 90f));
            if (n == 0) {
                result.add(new Sector(TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, 90f));
                result.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 0f, 180f));
            } else {
                RamblerVoiceOrbLanguageBridge.LanguageOption only = langs.get(0);
                result.add(new Sector(TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, 70f));
                result.add(new Sector(TYPE_LANGUAGE, only.badge, only.displayName, only, only.active, 340f, 70f));
                result.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 50f, 130f));
            }
            return Collections.unmodifiableList(result);
        }

        int rightLangCount = (n + 1) / 2, leftLangCount = n - rightLangCount;
        int rightSlots = rightLangCount + (includeQuickActions ? 1 : 0);
        int leftSlots = leftLangCount + (includeQuickActions ? 1 : 0);
        int maxSide = Math.max(rightSlots, leftSlots);

        float topTotalSweep, bottomSweep;
        if (includeQuickActions) {
            if (n == 0) { topTotalSweep = 108f; bottomSweep = 84f; }
            else if (n == 1) { topTotalSweep = 96f; bottomSweep = 72f; }
            else if (n == 2) { topTotalSweep = 92f; bottomSweep = 60f; }
            else if (n == 3) { topTotalSweep = 86f; bottomSweep = 52f; }
            else if (n == 4) { topTotalSweep = 82f; bottomSweep = 46f; }
            else if (maxSide == 4) { topTotalSweep = 78f; bottomSweep = 42f; }
            else { topTotalSweep = 74f; bottomSweep = 38f; }
        } else {
            if (maxSide == 1) { topTotalSweep = 108f; bottomSweep = 84f; }
            else if (n == 3) { topTotalSweep = 100f; bottomSweep = 72f; }
            else if (maxSide == 2) { topTotalSweep = 96f; bottomSweep = 60f; }
            else if (maxSide == 3) { topTotalSweep = 90f; bottomSweep = 52f; }
            else { topTotalSweep = 84f; bottomSweep = 46f; }
        }

        float halfTop = topTotalSweep * 0.5f, halfBottom = bottomSweep * 0.5f;
        float sideArcSweep = 180f - halfTop - halfBottom;
        List<Sector> result = new ArrayList<>(n + (includeQuickActions ? 5 : 3));

        result.add(new Sector(TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 270f - halfTop, halfTop));
        result.add(new Sector(TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, halfTop));

        float rightStart = normalizeDegrees(270f + halfTop), rightStep = sideArcSweep / rightSlots;
        for (int i = 0; i < rightLangCount; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(i);
            float sweep = (!includeQuickActions && i == rightLangCount - 1) ? (sideArcSweep - i * rightStep) : rightStep;
            result.add(new Sector(TYPE_LANGUAGE, opt.badge, opt.displayName, opt, opt.active, rightStart + i * rightStep, sweep));
        }
        if (includeQuickActions) {
            result.add(new Sector(ACTION_SEND_ENTER, "Enter", "Enter / Submit", null, false,
                    rightStart + rightLangCount * rightStep, sideArcSweep - rightLangCount * rightStep));
        }

        result.add(new Sector(TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 90f - halfBottom, bottomSweep));

        float leftStart = normalizeDegrees(90f + halfBottom), leftStep = sideArcSweep / leftSlots;
        int leftOffset = 0;
        if (includeQuickActions) {
            result.add(new Sector(ACTION_UNDO_LAST, "Undo", "Undo Last", null, false,
                    leftStart, leftLangCount == 0 ? sideArcSweep : leftStep));
            leftOffset = 1;
        }
        for (int i = 0; i < leftLangCount; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(rightLangCount + i);
            int slotIndex = i + leftOffset;
            float sweep = (i == leftLangCount - 1) ? (sideArcSweep - slotIndex * leftStep) : leftStep;
            result.add(new Sector(TYPE_LANGUAGE, opt.badge, opt.displayName, opt, opt.active, leftStart + slotIndex * leftStep, sweep));
        }
        return Collections.unmodifiableList(result);
    }

    // ---- Rendering ----

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!wheelOpen || sectors.isEmpty()) {
            return;
        }
        RamblerKeyboardThemeSampler.KeyboardPalette palette = resolveActivePalette();
        float bloom = computeBloomProgress();
        float scale = reduceMotion ? 1f : easeOutBack(bloom);
        float alphaFactor = RamblerWaveformPrimitives.clamp(bloom * 1.25f, 0f, 1f);

        scrimPaint.setColor(Color.argb(Math.round((palette.dark ? 88 : 52) * alphaFactor), 0, 0, 0));
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), scrimPaint);

        canvas.save();
        canvas.translate(wheelCenterX, wheelCenterY);
        canvas.scale(scale, scale);

        float outerR = effectiveOuterRadiusPx, innerR = effectiveInnerRadiusPx, hoverPop = dp(HOVER_POP_DP);
        shadowPaint.setColor(Color.argb(Math.round((palette.dark ? 105 : 48) * alphaFactor), 0, 0, 0));
        canvas.drawCircle(0f, dp(3f), outerR + dp(5f), shadowPaint);

        int baseRingBg = RamblerWaveformPrimitives.applyAlpha(
                RamblerWaveformPrimitives.blendColor(palette.surface, palette.dark ? Color.BLACK : Color.WHITE, 0.14f), 0.92f);
        wedgeFillPaint.setColor(RamblerWaveformPrimitives.applyAlpha(baseRingBg, alphaFactor));
        drawAnnulusWedge(canvas, 0f, 360f, innerR, outerR, wedgeFillPaint);

        int idleWedgeBg = RamblerWaveformPrimitives.applyAlpha(palette.amoled ? palette.surfaceElevated : palette.surface, 0.95f);
        int expandIdleBg = RamblerWaveformPrimitives.blendColor(idleWedgeBg, palette.accent, palette.dark ? 0.18f : 0.12f);
        int quickActionIdleBg = RamblerWaveformPrimitives.applyAlpha(palette.surfaceElevated, 0.96f);

        for (int pass = 0; pass < 2; pass++) {
            boolean drawHoveredPass = pass == 1;
            for (int i = 0; i < sectors.size(); i++) {
                boolean isHovered = i == hoveredIndex;
                if (isHovered != drawHoveredPass) continue;
                Sector s = sectors.get(i);
                float wedgeOuterR = isHovered ? outerR + hoverPop : outerR;
                int fill = isHovered ? palette.accent
                        : (s.type == TYPE_EXPAND_TOOLBAR || s.type == TYPE_ADD_LANGUAGES) ? expandIdleBg
                        : (s.type == TYPE_OPEN_SETTINGS || s.type == ACTION_UNDO_LAST || s.type == ACTION_SEND_ENTER)
                                ? quickActionIdleBg : idleWedgeBg;
                wedgeFillPaint.setColor(RamblerWaveformPrimitives.applyAlpha(fill, alphaFactor));
                drawAnnulusWedge(canvas, s.startDeg, s.sweepDeg, innerR + dp(1.5f), wedgeOuterR, wedgeFillPaint);

                wedgeStrokePaint.setColor(RamblerWaveformPrimitives.applyAlpha(
                        isHovered ? (palette.dark ? 0xCCFFFFFF : 0x99FFFFFF) : palette.border, alphaFactor));
                wedgeStrokePaint.setStrokeWidth(isHovered ? dp(2f) : dp(1.25f));
                drawAnnulusWedge(canvas, s.startDeg, s.sweepDeg, innerR + dp(1.5f), wedgeOuterR, wedgeStrokePaint);

                drawSectorContent(canvas, s, innerR, wedgeOuterR, isHovered,
                        isHovered ? palette.onAccent : palette.foreground, palette, alphaFactor);
            }
        }

        int hubBg = RamblerWaveformPrimitives.applyAlpha(palette.amoled ? 0xFF06070A
                : RamblerWaveformPrimitives.blendColor(palette.surface, palette.dark ? Color.BLACK : Color.WHITE, 0.12f), 0.97f);
        hubFillPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hubBg, alphaFactor));
        canvas.drawCircle(0f, 0f, innerR, hubFillPaint);
        hubBorderPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hoveredIndex >= 0 ? palette.accent : palette.border, alphaFactor));
        canvas.drawCircle(0f, 0f, innerR, hubBorderPaint);

        drawCenterHubLabel(canvas, innerR, palette, alphaFactor);
        canvas.restore();
        if (!reduceMotion && bloom < 1f) {
            postInvalidateOnAnimation();
        }
    }

    private RamblerKeyboardThemeSampler.KeyboardPalette resolveActivePalette() {
        if (keyboardPalette == null) {
            keyboardPalette = RamblerKeyboardThemeSampler.fallbackPalette(getContext(), darkMode);
        }
        return keyboardPalette;
    }

    private void drawAnnulusWedge(Canvas canvas, float startDeg, float sweepDeg, float innerR, float outerR, Paint paint) {
        wedgePath.reset();
        if (sweepDeg >= 359.9f) {
            wedgePath.addCircle(0f, 0f, outerR, Path.Direction.CW);
            wedgePath.addCircle(0f, 0f, innerR, Path.Direction.CCW);
            wedgePath.setFillType(Path.FillType.EVEN_ODD);
        } else {
            outerArcRect.set(-outerR, -outerR, outerR, outerR);
            innerArcRect.set(-innerR, -innerR, innerR, innerR);
            wedgePath.arcTo(outerArcRect, startDeg, sweepDeg, true);
            wedgePath.arcTo(innerArcRect, startDeg + sweepDeg, -sweepDeg, false);
            wedgePath.close();
        }
        canvas.drawPath(wedgePath, paint);
    }

    private void drawSectorContent(
            Canvas canvas, Sector sector, float innerR, float outerR, boolean hovered,
            int fgColor, RamblerKeyboardThemeSampler.KeyboardPalette palette, float alphaFactor) {
        float midRadius = (innerR + outerR) * 0.52f;
        double rad = Math.toRadians(sector.midDeg);
        float cx = (float) (Math.cos(rad) * midRadius), cy = (float) (Math.sin(rad) * midRadius);
        int fg = RamblerWaveformPrimitives.applyAlpha(fgColor, alphaFactor);

        if (sector.type != TYPE_LANGUAGE) {
            float iconSize = dp(sector.sweepDeg < 46f ? 8.2f : 9.5f);
            float iy = cy - dp(6.0f);
            switch (sector.type) {
                case TYPE_EXPAND_TOOLBAR: drawExpandToolbarIcon(canvas, cx, iy, iconSize, fg); break;
                case TYPE_OPEN_SETTINGS:
                    RamblerWaveformPrimitives.drawSettingsGearIcon(canvas, cx, iy, iconSize, dp(1.65f), fg, iconStrokePaint);
                    break;
                case TYPE_ADD_LANGUAGES: drawAddLanguagesIcon(canvas, cx, iy, iconSize, fg); break;
                case TYPE_FULL_KEYBOARD:
                    RamblerWaveformPrimitives.drawKeyboardIcon(canvas, cx, iy, iconSize * 1.12f, iconSize * 0.78f,
                            dp(2.4f), dp(1.05f), dp(1.55f), fg, iconFillPaint, iconStrokePaint, iconRect);
                    break;
                case ACTION_UNDO_LAST: drawUndoIcon(canvas, cx, iy, iconSize, fg); break;
                case ACTION_SEND_ENTER:
                    RamblerWaveformPrimitives.drawEnterOrSearchIcon(canvas, cx, iy, iconSize, dp(1.75f), false, fg, iconStrokePaint, iconPath);
                    break;
                default: break;
            }
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(sector.sweepDeg < 46f ? 9.4f : 10.5f));
            canvas.drawText(sector.shortLabel, cx, cy + dp(12.0f), labelPaint);
            return;
        }

        String badge = sector.shortLabel != null ? sector.shortLabel : "";
        if (RamblerFloatingVoiceToolbarView.isMixedBadge(badge)) {
            boolean showSubtitle = sector.sweepDeg >= 42f;
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(showSubtitle ? 12.6f : 11.2f));
            labelPaint.getFontMetrics(fmScratch);
            float mainY = showSubtitle ? (cy - dp(4.5f)) : (cy - (sector.activeLanguage ? dp(3.5f) : 0f));
            canvas.drawText("MIX", cx, mainY - (fmScratch.ascent + fmScratch.descent) * 0.5f, labelPaint);
            if (showSubtitle) {
                String subtitle = badge.contains("\u2192") ? badge : "abc\u2192\u09ac\u09be\u0982";
                labelPaint.setColor(RamblerWaveformPrimitives.applyAlpha(fgColor, alphaFactor * 0.78f));
                labelPaint.setTextSize(dp(8.4f));
                labelPaint.getFontMetrics(fmScratch);
                canvas.drawText(subtitle, cx, cy + dp(6.2f) - (fmScratch.ascent + fmScratch.descent) * 0.5f, labelPaint);
            }
            if (sector.activeLanguage) {
                activeDotPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hovered ? palette.onAccent : 0xFFF59E0B, alphaFactor));
                canvas.drawCircle(cx, cy + dp(showSubtitle ? 14.0f : 9.5f), dp(2.8f), activeDotPaint);
            }
            return;
        }

        float textSizeDp = (badge.length() >= 6 ? 10.5f : (badge.length() >= 4 ? 11.8f : 13.5f))
                - (sector.sweepDeg < 42f ? 1.4f : 0f);
        labelPaint.setColor(fg);
        labelPaint.setTextSize(computeClampedBadgeTextSizePx(
                labelPaint, badge, dp(textSizeDp), dp(7.5f), midRadius, sector.sweepDeg, dp(8.0f)));
        labelPaint.getFontMetrics(fmScratch);
        canvas.drawText(badge, cx,
                cy - (fmScratch.ascent + fmScratch.descent) * 0.5f - (sector.activeLanguage ? dp(3.5f) : 0f), labelPaint);
        if (sector.activeLanguage) {
            int dotColor = hovered ? palette.onAccent
                    : (RamblerFloatingVoiceToolbarView.isPureBanglaBadge(badge) ? 0xFF10B981 : palette.accent);
            activeDotPaint.setColor(RamblerWaveformPrimitives.applyAlpha(dotColor, alphaFactor));
            canvas.drawCircle(cx, cy + dp(10.5f), dp(3.1f), activeDotPaint);
        }
    }

    static float computeClampedBadgeTextSizePx(
            Paint paint, String badge, float desiredSizePx, float minSizePx,
            float midRadiusPx, float sweepDeg, float horizontalPaddingPx) {
        if (paint == null || badge == null || badge.isEmpty() || desiredSizePx <= 0f) {
            return Math.max(0f, desiredSizePx);
        }
        paint.setTextSize(desiredSizePx);
        float measuredWidth = paint.measureText(badge);
        if (measuredWidth <= 0f || midRadiusPx <= 0f) {
            return desiredSizePx;
        }
        double clampedSweep = Math.min(160.0, Math.max(1.0, (double) sweepDeg));
        float chordWidth = 2.0f * midRadiusPx * (float) Math.sin(Math.toRadians(clampedSweep * 0.5));
        float maxTextWidth = Math.max(minSizePx, chordWidth - Math.max(0f, horizontalPaddingPx));
        return measuredWidth <= maxTextWidth ? desiredSizePx : Math.max(minSizePx, desiredSizePx * (maxTextWidth / measuredWidth));
    }

    private void drawExpandToolbarIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.7f));
        iconFillPaint.setColor(color);
        float w = halfSize * 1.15f, h = halfSize * 0.68f, dotR = dp(1.5f);
        iconRect.set(cx - w, cy - h, cx + w, cy + h);
        canvas.drawRoundRect(iconRect, h, h, iconStrokePaint);
        canvas.drawCircle(cx - w * 0.45f, cy, dotR, iconFillPaint);
        canvas.drawCircle(cx, cy, dotR * 1.2f, iconFillPaint);
        canvas.drawCircle(cx + w * 0.45f, cy, dotR, iconFillPaint);
    }

    private void drawUndoIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.75f));
        float topY = cy - halfSize * 0.34f, botY = cy + halfSize * 0.54f, leftX = cx - halfSize * 0.72f;
        float arcR = (botY - topY) * 0.5f, arcCx = cx + halfSize * 0.28f;
        iconPath.reset();
        iconPath.moveTo(leftX, topY);
        iconPath.lineTo(arcCx, topY);
        iconRect.set(arcCx - arcR, topY, arcCx + arcR, botY);
        iconPath.arcTo(iconRect, -90f, 180f, false);
        iconPath.lineTo(cx - halfSize * 0.36f, botY);
        canvas.drawPath(iconPath, iconStrokePaint);
        float head = halfSize * 0.34f;
        iconPath.reset();
        iconPath.moveTo(leftX + head, topY - head);
        iconPath.lineTo(leftX, topY);
        iconPath.lineTo(leftX + head, topY + head);
        canvas.drawPath(iconPath, iconStrokePaint);
    }

    private void drawAddLanguagesIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.75f));
        canvas.drawCircle(cx, cy, halfSize * 0.80f, iconStrokePaint);
        float arm = halfSize * 0.42f;
        canvas.drawLine(cx - arm, cy, cx + arm, cy, iconStrokePaint);
        canvas.drawLine(cx, cy - arm, cx, cy + arm, iconStrokePaint);
    }

    private void drawCenterHubLabel(
            Canvas canvas, float innerR, RamblerKeyboardThemeSampler.KeyboardPalette palette, float alphaFactor) {
        Sector hovered = getHoveredSector();
        String text = hovered != null ? hovered.detailLabel : "Drag to pick";
        hubTextPaint.setColor(RamblerWaveformPrimitives.applyAlpha(hovered != null ? palette.foreground : palette.foregroundMuted, alphaFactor));
        hubTextPaint.setTextSize(dp(hovered != null ? 10.2f : 9.4f));
        hubTextPaint.getFontMetrics(fmScratch);
        float midBaseline = -(fmScratch.ascent + fmScratch.descent) * 0.5f;

        float maxWidth = innerR * 1.66f;
        if (hubTextPaint.measureText(text) <= maxWidth) {
            canvas.drawText(text, 0f, midBaseline, hubTextPaint);
            return;
        }
        int spaceIdx = text.indexOf(' ');
        int cut = (spaceIdx > 0 && spaceIdx < text.length() - 1) ? spaceIdx : Math.max(1, text.length() / 2);
        String line1 = ellipsizeToWidth(text.substring(0, cut).trim(), hubTextPaint, maxWidth);
        String line2 = ellipsizeToWidth(text.substring(spaceIdx == cut ? cut + 1 : cut).trim(), hubTextPaint, maxWidth);
        float lineH = (fmScratch.descent - fmScratch.ascent) * 0.92f;
        canvas.drawText(line1, 0f, midBaseline - lineH * 0.48f, hubTextPaint);
        canvas.drawText(line2, 0f, midBaseline + lineH * 0.52f, hubTextPaint);
    }

    private static String ellipsizeToWidth(String text, Paint paint, float maxWidth) {
        if (text == null || text.isEmpty() || paint.measureText(text) <= maxWidth) {
            return text == null ? "" : text;
        }
        int end = text.length() - 1;
        while (end > 1 && paint.measureText(text.substring(0, end) + "\u2026") > maxWidth) {
            end--;
        }
        return text.substring(0, Math.max(1, end)) + "\u2026";
    }

    private float computeBloomProgress() {
        if (reduceMotion) return 1f;
        long elapsed = SystemClock.uptimeMillis() - openUptimeMs;
        return elapsed <= 0L ? 0.05f : (elapsed >= BLOOM_DURATION_MS ? 1f : RamblerWaveformPrimitives.clamp(elapsed / (float) BLOOM_DURATION_MS, 0.05f, 1f));
    }

    private static float easeOutBack(float t) {
        float inv = RamblerWaveformPrimitives.clamp(t, 0f, 1f) - 1f;
        return 1f + 2.15f * inv * inv * inv + 1.15f * inv * inv;
    }

    private float dp(float value) { return value * density; }
}
