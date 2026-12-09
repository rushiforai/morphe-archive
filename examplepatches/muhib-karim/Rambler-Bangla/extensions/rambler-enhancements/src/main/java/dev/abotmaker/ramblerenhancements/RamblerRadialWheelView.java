package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.View;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * GTA 5-style circular radial selection wheel hosted inside the floating voice overlay.
 *
 * <p>In {@link #MODE_ORB_WHEEL} (long-pressing the shrunk circular orb):</p>
 * <ul>
 *   <li><b>12 o'clock ({@code -90°})</b>: {@code Expand Toolbar} — morphs the orb back into the
 *       full floating voice toolbar.</li>
 *   <li><b>6 o'clock ({@code +90°})</b>: {@code Full Keyboard} — exits floating mode and restores
 *       full Gboard QWERTY.</li>
 *   <li><b>Left &amp; Right arcs</b>: All enabled Gboard languages with an active-language dot.</li>
 * </ul>
 *
 * <p>In {@link #MODE_LANGUAGES_ONLY} (long-pressing the Language button on the full toolbar):
 * distributes all enabled Gboard languages evenly around 360°.</p>
 *
 * <p>Features edge-aware center clamping so zero wedges clip off-screen even when triggered at a
 * corner, smooth 160ms bloom-in animation (respecting reduced motion), live center hub preview,
 * and {@link HapticFeedbackConstants#CLOCK_TICK} tactile feedback on sector changes.</p>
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
    private static final int DEFAULT_ACCENT = 0xFF4285F4;

    /** Immutable descriptor for a single radial wheel wedge. */
    public static final class Sector {
        public final int type;
        public final String shortLabel;
        public final String detailLabel;
        public final RamblerVoiceOrbLanguageBridge.LanguageOption languageOption;
        public final boolean activeLanguage;
        public final float startDeg;
        public final float sweepDeg;
        public final float midDeg;

        public Sector(
                int type,
                String shortLabel,
                String detailLabel,
                RamblerVoiceOrbLanguageBridge.LanguageOption languageOption,
                boolean activeLanguage,
                float startDeg,
                float sweepDeg) {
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

    /** Callback emitted when the user releases on a radial sector or cancels inside the hub. */
    public interface Listener {
        void onSectorCommitted(Sector sector);

        void onWheelCancelled();
    }

    private final float density;

    // Pre-allocated drawing primitives (zero heap allocations in onDraw)
    private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wedgeFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wedgeStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint iconStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint activeDotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointerRayPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path wedgePath = new Path();
    private final Path iconPath = new Path();
    private final RectF outerArcRect = new RectF();
    private final RectF innerArcRect = new RectF();
    private final RectF iconRect = new RectF();
    private final RectF safeBounds = new RectF();
    private final float[] centerOut = new float[2];

    private boolean wheelOpen = false;
    private int currentMode = MODE_ORB_WHEEL;
    private List<Sector> sectors = Collections.emptyList();
    private int hoveredIndex = -1;
    private float wheelCenterX = 0f;
    private float wheelCenterY = 0f;
    private float openPointerX = 0f;
    private float openPointerY = 0f;
    private boolean wheelCenterShifted = false;
    private boolean pointerArmed = false;
    private float effectiveOuterRadiusPx;
    private float effectiveInnerRadiusPx;
    private float pointerX = Float.NaN;
    private float pointerY = Float.NaN;
    private long openUptimeMs = 0L;

    private boolean darkMode = true;
    private boolean amoledMode = false;
    private int themeAccent = DEFAULT_ACCENT;
    private RamblerKeyboardThemeSampler.KeyboardPalette keyboardPalette;
    private boolean reduceMotion = false;
    private Listener listener;

    public RamblerRadialWheelView(Context context) {
        super(context);
        float d = (context != null && context.getResources() != null)
                ? context.getResources().getDisplayMetrics().density
                : 2.0f;
        this.density = d > 0f ? d : 2.0f;
        this.effectiveOuterRadiusPx = dp(OUTER_RADIUS_DP);
        this.effectiveInnerRadiusPx = dp(INNER_HUB_RADIUS_DP);

        initPaints();
        refreshTheme();
        setVisibility(View.GONE);
        setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private void initPaints() {
        scrimPaint.setStyle(Paint.Style.FILL);
        shadowPaint.setStyle(Paint.Style.FILL);
        wedgeFillPaint.setStyle(Paint.Style.FILL);

        wedgeStrokePaint.setStyle(Paint.Style.STROKE);
        wedgeStrokePaint.setStrokeWidth(dp(1.4f));

        hubFillPaint.setStyle(Paint.Style.FILL);
        hubBorderPaint.setStyle(Paint.Style.STROKE);
        hubBorderPaint.setStrokeWidth(dp(1.35f));

        iconFillPaint.setStyle(Paint.Style.FILL);
        iconStrokePaint.setStyle(Paint.Style.STROKE);
        iconStrokePaint.setStrokeCap(Paint.Cap.ROUND);
        iconStrokePaint.setStrokeJoin(Paint.Join.ROUND);

        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        labelPaint.setTextSize(dp(12f));

        hubTextPaint.setTextAlign(Paint.Align.CENTER);
        hubTextPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        hubTextPaint.setTextSize(dp(10.5f));

        activeDotPaint.setStyle(Paint.Style.FILL);

        pointerRayPaint.setStyle(Paint.Style.STROKE);
        pointerRayPaint.setStrokeWidth(dp(2f));
        pointerRayPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public boolean isWheelOpen() {
        return wheelOpen;
    }

    public int getHoveredIndex() {
        return hoveredIndex;
    }

    public Sector getHoveredSector() {
        if (hoveredIndex >= 0 && hoveredIndex < sectors.size()) {
            return sectors.get(hoveredIndex);
        }
        return null;
    }

    public List<Sector> getSectorsForTesting() {
        return sectors;
    }

    public float getWheelCenterX() {
        return wheelCenterX;
    }

    public float getWheelCenterY() {
        return wheelCenterY;
    }

    public float getEffectiveOuterRadiusPx() {
        return effectiveOuterRadiusPx;
    }

    public float getEffectiveInnerRadiusPx() {
        return effectiveInnerRadiusPx;
    }

    public void refreshTheme() {
        refreshTheme(null);
    }

    public void refreshTheme(Boolean forcedDarkMode) {
        Context ctx = getContext();
        applyKeyboardPalette(RamblerKeyboardThemeSampler.fallbackPalette(ctx, forcedDarkMode));
    }

    /** Applies a live-sampled keyboard color palette to the radial wheel wedges and center hub. */
    public void applyKeyboardPalette(RamblerKeyboardThemeSampler.KeyboardPalette palette) {
        Context ctx = getContext();
        RamblerKeyboardThemeSampler.KeyboardPalette resolved = palette != null
                ? palette
                : RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
        this.keyboardPalette = resolved;
        this.darkMode = resolved.dark;
        this.amoledMode = resolved.amoled;
        this.themeAccent = resolved.accent;
        this.reduceMotion = readReduceMotion(ctx);
        invalidate();
    }

    public RamblerKeyboardThemeSampler.KeyboardPalette getKeyboardPaletteForTesting() {
        return keyboardPalette;
    }

    /**
     * Opens the GTA 5 radial wheel anchored near {@code (anchorX, anchorY)}, assuming the thumb
     * started at {@code (anchorX, anchorY)}.
     */
    public boolean open(
            int mode,
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            float anchorX,
            float anchorY,
            RectF bounds) {
        return open(mode, languages, anchorX, anchorY, anchorX, anchorY, bounds, false);
    }

    /**
     * Opens the GTA 5 radial wheel anchored near {@code (anchorX, anchorY)} while tracking the
     * actual initial finger position {@code (initialPointerX, initialPointerY)} separately for the
     * edge-shift neutral guard, clamping its center strictly inside {@code bounds} so zero wedges
     * clip off-screen.
     *
     * @return {@code true} if the wheel opened with at least one sector.
     */
    public boolean open(
            int mode,
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            float anchorX,
            float anchorY,
            float initialPointerX,
            float initialPointerY,
            RectF bounds) {
        return open(mode, languages, anchorX, anchorY, initialPointerX, initialPointerY, bounds, false);
    }

    /**
     * Opens the GTA 5 radial wheel with optional Quick Actions ({@link #ACTION_UNDO_LAST} and
     * {@link #ACTION_SEND_ENTER}) and optional active-language override.
     */
    public boolean open(
            int mode,
            float anchorX,
            float anchorY,
            float pointerX,
            float pointerY,
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            String activeLanguageId,
            boolean includeQuickActions) {
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> resolvedLanguages =
                applyActiveLanguageId(languages, activeLanguageId);
        return open(mode, resolvedLanguages, anchorX, anchorY, pointerX, pointerY, null, includeQuickActions);
    }

    /**
     * Opens the GTA 5 radial wheel anchored near {@code (anchorX, anchorY)} with safe screen bounds
     * clamping and optional Quick Actions ({@link #ACTION_UNDO_LAST} and {@link #ACTION_SEND_ENTER}).
     */
    public boolean open(
            int mode,
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            float anchorX,
            float anchorY,
            float initialPointerX,
            float initialPointerY,
            RectF bounds,
            boolean includeQuickActions) {
        if (keyboardPalette == null) {
            refreshTheme();
        } else {
            reduceMotion = readReduceMotion(getContext());
        }
        List<Sector> built = buildSectors(mode, languages, includeQuickActions);
        if (built.isEmpty()) {
            return false;
        }
        this.currentMode = mode;
        this.sectors = built;
        this.hoveredIndex = -1;
        this.pointerX = initialPointerX;
        this.pointerY = initialPointerY;

        float fallbackW = getWidth() > 0 ? getWidth() : dp(360f);
        float fallbackH = getHeight() > 0 ? getHeight() : dp(640f);
        if (bounds != null && bounds.width() > 0f && bounds.height() > 0f) {
            safeBounds.set(bounds);
        } else {
            safeBounds.set(0f, 0f, fallbackW, fallbackH);
        }

        float edgePad = dp(EDGE_MARGIN_DP);
        float maxFitRadius = Math.max(
                dp(68f),
                Math.min(safeBounds.width(), safeBounds.height()) * 0.5f - edgePad - dp(HOVER_POP_DP));
        this.effectiveOuterRadiusPx = Math.min(dp(OUTER_RADIUS_DP), maxFitRadius);
        this.effectiveInnerRadiusPx = Math.min(
                dp(INNER_HUB_RADIUS_DP), this.effectiveOuterRadiusPx * 0.34f);

        clampWheelCenter(
                anchorX,
                anchorY,
                effectiveOuterRadiusPx + dp(HOVER_POP_DP),
                edgePad,
                safeBounds,
                centerOut);
        this.wheelCenterX = centerOut[0];
        this.wheelCenterY = centerOut[1];
        this.openPointerX = initialPointerX;
        this.openPointerY = initialPointerY;
        float shiftDx = this.wheelCenterX - anchorX;
        float shiftDy = this.wheelCenterY - anchorY;
        float shiftEps = dp(6f);
        this.wheelCenterShifted = (shiftDx * shiftDx + shiftDy * shiftDy) > (shiftEps * shiftEps);
        this.pointerArmed = false;
        this.openUptimeMs = SystemClock.uptimeMillis();
        this.wheelOpen = true;

        setVisibility(View.VISIBLE);
        invalidate();
        if (!reduceMotion) {
            postInvalidateOnAnimation();
        }
        return true;
    }

    /** Updates pointer coordinates (in overlay space) while finger slides across the wheel. */
    public void updatePointer(float xInOverlay, float yInOverlay) {
        if (!wheelOpen) {
            return;
        }
        pointerX = xInOverlay;
        pointerY = yInOverlay;
        if (!pointerArmed) {
            float adx = xInOverlay - openPointerX;
            float ady = yInOverlay - openPointerY;
            float moveThreshold = dp(wheelCenterShifted ? EDGE_ARM_DRAG_DP : NORMAL_ARM_DRAG_DP);
            if (adx * adx + ady * ady < moveThreshold * moveThreshold) {
                if (hoveredIndex != -1) {
                    hoveredIndex = -1;
                    invalidate();
                }
                return;
            }
            pointerArmed = true;
        }
        int next = computeSectorIndex(
                xInOverlay - wheelCenterX,
                yInOverlay - wheelCenterY,
                effectiveInnerRadiusPx,
                sectors);
        if (next != hoveredIndex) {
            hoveredIndex = next;
            if (next >= 0) {
                try {
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                } catch (Throwable ignored) {
                    // Haptics are optional.
                }
            }
            invalidate();
        }
    }

    /** Commits the currently hovered sector (or cancels if inside deadzone) and closes the wheel. */
    public Sector commitAndDismiss() {
        if (!wheelOpen) {
            return null;
        }
        Sector chosen = getHoveredSector();
        closeInternal();
        Listener current = listener;
        if (current != null) {
            if (chosen != null) {
                current.onSectorCommitted(chosen);
            } else {
                current.onWheelCancelled();
            }
        }
        return chosen;
    }

    /** Cancels and hides the radial wheel without committing any sector. */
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
        pointerX = Float.NaN;
        pointerY = Float.NaN;
        setVisibility(View.GONE);
        invalidate();
    }

    // ---- Pure-Math Geometry & Sector Layout Helpers (Unit-Testable) ----

    /** Normalizes any angle in degrees into {@code [0, 360)}. */
    public static float normalizeDegrees(float deg) {
        float mod = deg % 360f;
        return mod < 0f ? mod + 360f : mod;
    }

    /** Returns {@code true} if {@code angleDeg} falls in the clockwise arc {@code [startDeg, startDeg + sweepDeg)}. */
    public static boolean angleInSector(float angleDeg, float startDeg, float sweepDeg) {
        if (sweepDeg >= 360f) {
            return true;
        }
        if (sweepDeg <= 0f) {
            return false;
        }
        float delta = normalizeDegrees(angleDeg - startDeg);
        return delta < sweepDeg;
    }

    /**
     * Pure-math hit test returning the hovered sector index for displacement {@code (dx, dy)}
     * relative to wheel center, or {@code -1} when inside the center deadzone or an empty notch.
     */
    public static int computeSectorIndex(
            float dx, float dy, float deadzoneRadiusPx, List<Sector> sectors) {
        if (sectors == null || sectors.isEmpty()) {
            return -1;
        }
        float minDist = Math.max(0f, deadzoneRadiusPx);
        if (dx * dx + dy * dy < minDist * minDist) {
            return -1;
        }
        float angleDeg = normalizeDegrees((float) Math.toDegrees(Math.atan2(dy, dx)));
        for (int i = 0; i < sectors.size(); i++) {
            Sector sector = sectors.get(i);
            if (sector != null && angleInSector(angleDeg, sector.startDeg, sector.sweepDeg)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Clamps wheel center {@code (anchorX, anchorY)} into {@code safeBounds} inset by
     * {@code outerRadiusPx + edgeMarginPx} so zero wedges ever clip off-screen.
     */
    public static void clampWheelCenter(
            float anchorX,
            float anchorY,
            float outerRadiusPx,
            float edgeMarginPx,
            RectF safeBounds,
            float[] outCenter) {
        if (outCenter == null || outCenter.length < 2) {
            return;
        }
        if (safeBounds == null) {
            outCenter[0] = anchorX;
            outCenter[1] = anchorY;
            return;
        }
        float pad = Math.max(0f, outerRadiusPx) + Math.max(0f, edgeMarginPx);
        float minX = safeBounds.left + pad;
        float maxX = safeBounds.right - pad;
        float minY = safeBounds.top + pad;
        float maxY = safeBounds.bottom - pad;
        outCenter[0] = minX <= maxX ? clamp(anchorX, minX, maxX) : safeBounds.centerX();
        outCenter[1] = minY <= maxY ? clamp(anchorY, minY, maxY) : safeBounds.centerY();
    }

    private static List<RamblerVoiceOrbLanguageBridge.LanguageOption> applyActiveLanguageId(
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> languages,
            String activeLanguageId) {
        if (languages == null || languages.isEmpty()
                || activeLanguageId == null || activeLanguageId.trim().isEmpty()) {
            return languages;
        }
        String target = activeLanguageId.trim();
        boolean matched = false;
        for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : languages) {
            if (opt != null && matchesLanguageId(opt, target)) {
                matched = true;
                break;
            }
        }
        if (!matched) {
            return languages;
        }
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> updated =
                new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>(languages.size());
        for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : languages) {
            if (opt == null) {
                continue;
            }
            updated.add(opt.withActive(matchesLanguageId(opt, target)));
        }
        return updated;
    }

    private static boolean matchesLanguageId(
            RamblerVoiceOrbLanguageBridge.LanguageOption opt, String target) {
        return target.equalsIgnoreCase(opt.badge)
                || target.equalsIgnoreCase(opt.languageTag)
                || target.equalsIgnoreCase(opt.layoutId)
                || target.equalsIgnoreCase(opt.displayName);
    }

    /**
     * Builds deterministic GTA 5 radial sectors for {@link #MODE_ORB_WHEEL} or
     * {@link #MODE_LANGUAGES_ONLY} with Quick Actions disabled.
     */
    public static List<Sector> buildSectors(
            int mode, List<RamblerVoiceOrbLanguageBridge.LanguageOption> rawLanguages) {
        return buildSectors(mode, rawLanguages, false);
    }

    /**
     * Builds deterministic GTA 5 radial sectors for {@link #MODE_ORB_WHEEL} or
     * {@link #MODE_LANGUAGES_ONLY}, optionally adding {@link #ACTION_UNDO_LAST} (lower-left) and
     * {@link #ACTION_SEND_ENTER} (lower-right) in {@link #MODE_ORB_WHEEL}.
     */
    public static List<Sector> buildSectors(
            int mode,
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> rawLanguages,
            boolean includeQuickActions) {
        List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs =
                new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>();
        if (rawLanguages != null) {
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : rawLanguages) {
                if (opt != null && langs.size() < MAX_WHEEL_LANGUAGES) {
                    langs.add(opt);
                }
            }
        }

        if (mode == MODE_LANGUAGES_ONLY) {
            // Always include a dedicated 6 o'clock "+ Langs" wedge so users can jump straight to
            // Gboard's Languages tab to add/manage keyboards even when only 0 or 1 language is active.
            int n = langs.size();
            int total = n + 1;
            List<Sector> result = new ArrayList<Sector>(total);
            float sweep = 360f / total;
            float addStart = normalizeDegrees(90f - sweep * 0.5f);
            result.add(new Sector(
                    TYPE_ADD_LANGUAGES,
                    "+ Langs",
                    "Add Languages",
                    null,
                    false,
                    addStart,
                    sweep));
            float langCursor = normalizeDegrees(addStart + sweep);
            for (int i = 0; i < n; i++) {
                RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(i);
                float thisSweep = (i == n - 1) ? (360f - sweep - i * sweep) : sweep;
                result.add(new Sector(
                        TYPE_LANGUAGE,
                        opt.badge,
                        opt.displayName,
                        opt,
                        opt.active,
                        langCursor + i * sweep,
                        thisSweep));
            }
            return Collections.unmodifiableList(result);
        }

        if (includeQuickActions) {
            return buildOrbWheelWithQuickActions(langs);
        }

        // MODE_ORB_WHEEL (standard):
        // Top 12 o'clock area is split cleanly in half:
        //   - Top-left  (11 o'clock): Expand Toolbar
        //   - Top-right ( 1 o'clock): Orb Settings
        //  6 o'clock (+90° /  90°) = Full Keyboard
        // Right & Left arcs = enabled Gboard languages
        int n = langs.size();
        List<Sector> result = new ArrayList<Sector>(n + 3);
        if (n == 0) {
            result.add(new Sector(
                    TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 180f, 90f));
            result.add(new Sector(
                    TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, 90f));
            result.add(new Sector(
                    TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 0f, 180f));
            return Collections.unmodifiableList(result);
        }

        if (n == 1) {
            RamblerVoiceOrbLanguageBridge.LanguageOption only = langs.get(0);
            result.add(new Sector(
                    TYPE_EXPAND_TOOLBAR, "Toolbar", "Expand Toolbar", null, false, 180f, 90f));
            result.add(new Sector(
                    TYPE_OPEN_SETTINGS, "Settings", "Orb Settings", null, false, 270f, 70f));
            result.add(new Sector(
                    TYPE_LANGUAGE, only.badge, only.displayName, only, only.active, 340f, 70f));
            result.add(new Sector(
                    TYPE_FULL_KEYBOARD, "Keyboard", "Full Keyboard", null, false, 50f, 130f));
            return Collections.unmodifiableList(result);
        }

        int rightCount = (n + 1) / 2;
        int leftCount = n - rightCount;
        int maxSide = Math.max(rightCount, leftCount);

        float topTotalSweep;
        float bottomSweep;
        if (maxSide == 1) {
            topTotalSweep = 108f; // 54° Toolbar + 54° Settings
            bottomSweep = 84f;
        } else if (n == 3) {
            topTotalSweep = 100f; // 50° each
            bottomSweep = 72f;
        } else if (maxSide == 2) {
            topTotalSweep = 96f;  // 48° each
            bottomSweep = 60f;
        } else if (maxSide == 3) {
            topTotalSweep = 90f;  // 45° each
            bottomSweep = 52f;
        } else {
            topTotalSweep = 84f;  // 42° each
            bottomSweep = 46f;
        }
        float halfTop = topTotalSweep * 0.5f;
        float halfBottom = bottomSweep * 0.5f;
        float sideArcSweep = 180f - halfTop - halfBottom;

        // 1. Top area split: 11 o'clock Toolbar + 1 o'clock Settings
        result.add(new Sector(
                TYPE_EXPAND_TOOLBAR,
                "Toolbar",
                "Expand Toolbar",
                null,
                false,
                270f - halfTop,
                halfTop));
        result.add(new Sector(
                TYPE_OPEN_SETTINGS,
                "Settings",
                "Orb Settings",
                null,
                false,
                270f,
                halfTop));

        // 2. Right arc wedges: from (270° + halfTop) clockwise to (90° - halfBottom)
        float rightStart = normalizeDegrees(270f + halfTop);
        float rightStep = sideArcSweep / rightCount;
        for (int i = 0; i < rightCount; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(i);
            float sweep = (i == rightCount - 1) ? (sideArcSweep - i * rightStep) : rightStep;
            result.add(new Sector(
                    TYPE_LANGUAGE,
                    opt.badge,
                    opt.displayName,
                    opt,
                    opt.active,
                    rightStart + i * rightStep,
                    sweep));
        }

        // 3. Bottom wedge: 6 o'clock (centered at 90°)
        result.add(new Sector(
                TYPE_FULL_KEYBOARD,
                "Keyboard",
                "Full Keyboard",
                null,
                false,
                90f - halfBottom,
                bottomSweep));

        // 4. Left arc wedges: from (90° + halfBottom) clockwise to (270° - halfTop)
        float leftStart = normalizeDegrees(90f + halfBottom);
        float leftStep = sideArcSweep / leftCount;
        for (int i = 0; i < leftCount; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(rightCount + i);
            float sweep = (i == leftCount - 1) ? (sideArcSweep - i * leftStep) : leftStep;
            result.add(new Sector(
                    TYPE_LANGUAGE,
                    opt.badge,
                    opt.displayName,
                    opt,
                    opt.active,
                    leftStart + i * leftStep,
                    sweep));
        }

        return Collections.unmodifiableList(result);
    }

    private static List<Sector> buildOrbWheelWithQuickActions(
            List<RamblerVoiceOrbLanguageBridge.LanguageOption> langs) {
        int n = langs.size();
        int rightLangCount = (n + 1) / 2;
        int leftLangCount = n - rightLangCount;
        int rightSlots = rightLangCount + 1; // right languages + Send (lower-right)
        int leftSlots = leftLangCount + 1;   // Undo (lower-left) + left languages
        int maxSideSlots = Math.max(rightSlots, leftSlots);

        float topTotalSweep;
        float bottomSweep;
        if (n == 0) {
            topTotalSweep = 108f; // 54° Toolbar + 54° Settings
            bottomSweep = 84f;
        } else if (n == 1) {
            topTotalSweep = 96f;
            bottomSweep = 72f;
        } else if (n == 2) {
            topTotalSweep = 92f;
            bottomSweep = 60f;
        } else if (n == 3) {
            topTotalSweep = 86f;
            bottomSweep = 52f;
        } else if (n == 4) {
            topTotalSweep = 82f;
            bottomSweep = 46f;
        } else if (maxSideSlots == 4) {
            topTotalSweep = 78f;
            bottomSweep = 42f;
        } else {
            topTotalSweep = 74f;
            bottomSweep = 38f;
        }

        float halfTop = topTotalSweep * 0.5f;
        float halfBottom = bottomSweep * 0.5f;
        float sideArcSweep = 180f - halfTop - halfBottom;
        List<Sector> result = new ArrayList<Sector>(n + 5);

        // 1. Top area split: 11 o'clock Toolbar + 1 o'clock Settings
        result.add(new Sector(
                ACTION_EXPAND_TOOLBAR,
                "Toolbar",
                "Expand Toolbar",
                null,
                false,
                270f - halfTop,
                halfTop));
        result.add(new Sector(
                ACTION_OPEN_SETTINGS,
                "Settings",
                "Orb Settings",
                null,
                false,
                270f,
                halfTop));

        // 2. Right arc: upper/middle right Languages + lower-right Send
        float rightStart = normalizeDegrees(270f + halfTop);
        float rightStep = sideArcSweep / rightSlots;
        for (int i = 0; i < rightLangCount; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(i);
            result.add(new Sector(
                    TYPE_LANGUAGE,
                    opt.badge,
                    opt.displayName,
                    opt,
                    opt.active,
                    rightStart + i * rightStep,
                    rightStep));
        }
        float sendSweep = sideArcSweep - rightLangCount * rightStep;
        result.add(new Sector(
                ACTION_SEND_ENTER,
                "Enter",
                "Enter / Submit",
                null,
                false,
                rightStart + rightLangCount * rightStep,
                sendSweep));

        // 3. Fixed 6 o'clock (centered at 90°): Keyboard
        result.add(new Sector(
                ACTION_FULL_KEYBOARD,
                "Keyboard",
                "Full Keyboard",
                null,
                false,
                90f - halfBottom,
                bottomSweep));

        // 4. Left arc: lower-left Undo + middle/upper left Languages
        float leftStart = normalizeDegrees(90f + halfBottom);
        float leftStep = sideArcSweep / leftSlots;
        float undoSweep = leftLangCount == 0 ? sideArcSweep : leftStep;
        result.add(new Sector(
                ACTION_UNDO_LAST,
                "Undo",
                "Undo Last",
                null,
                false,
                leftStart,
                undoSweep));
        for (int i = 0; i < leftLangCount; i++) {
            RamblerVoiceOrbLanguageBridge.LanguageOption opt = langs.get(rightLangCount + i);
            int slotIndex = i + 1;
            float sweep = (i == leftLangCount - 1)
                    ? (sideArcSweep - slotIndex * leftStep)
                    : leftStep;
            result.add(new Sector(
                    TYPE_LANGUAGE,
                    opt.badge,
                    opt.displayName,
                    opt,
                    opt.active,
                    leftStart + slotIndex * leftStep,
                    sweep));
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
        float alphaFactor = clamp(bloom * 1.25f, 0f, 1f);

        // Subtle backdrop scrim
        int scrimAlpha = Math.round((palette.dark ? 88 : 52) * alphaFactor);
        scrimPaint.setColor(Color.argb(scrimAlpha, 0, 0, 0));
        canvas.drawRect(0f, 0f, getWidth(), getHeight(), scrimPaint);

        canvas.save();
        canvas.translate(wheelCenterX, wheelCenterY);
        canvas.scale(scale, scale);

        float outerR = effectiveOuterRadiusPx;
        float innerR = effectiveInnerRadiusPx;
        float hoverPop = dp(HOVER_POP_DP);

        // Soft drop halo behind the radial wheel
        shadowPaint.setColor(Color.argb(Math.round((palette.dark ? 105 : 48) * alphaFactor), 0, 0, 0));
        canvas.drawCircle(0f, dp(3f), outerR + dp(5f), shadowPaint);

        // Base ring fill so 1-language left notch still looks like a complete cohesive ring
        int baseRingBg = applyAlpha(
                blendColor(palette.surface, palette.dark ? Color.BLACK : Color.WHITE, 0.14f),
                0.92f);
        wedgeFillPaint.setColor(applyAlpha(baseRingBg, alphaFactor));
        drawAnnulusWedge(canvas, 0f, 360f, innerR, outerR, wedgeFillPaint);

        int idleWedgeBg = applyAlpha(
                palette.amoled ? palette.surfaceElevated : palette.surface,
                0.95f);
        int expandIdleBg = blendColor(idleWedgeBg, palette.accent, palette.dark ? 0.18f : 0.12f);
        int quickActionIdleBg = applyAlpha(palette.surfaceElevated, 0.96f);
        int dividerColor = palette.border;
        int idleFg = palette.foreground;
        int hoverFg = palette.onAccent;

        // Draw non-hovered wedges first, then hovered wedge on top so pop-out never gets occluded
        for (int pass = 0; pass < 2; pass++) {
            boolean drawHoveredPass = (pass == 1);
            for (int i = 0; i < sectors.size(); i++) {
                boolean isHovered = (i == hoveredIndex);
                if (isHovered != drawHoveredPass) {
                    continue;
                }
                Sector s = sectors.get(i);
                float wedgeOuterR = isHovered ? outerR + hoverPop : outerR;
                int fill;
                if (isHovered) {
                    fill = palette.accent;
                } else if (s.type == TYPE_EXPAND_TOOLBAR || s.type == TYPE_ADD_LANGUAGES) {
                    fill = expandIdleBg;
                } else if (s.type == TYPE_OPEN_SETTINGS
                        || s.type == ACTION_UNDO_LAST
                        || s.type == ACTION_SEND_ENTER) {
                    fill = quickActionIdleBg;
                } else {
                    fill = idleWedgeBg;
                }
                wedgeFillPaint.setColor(applyAlpha(fill, alphaFactor));
                drawAnnulusWedge(canvas, s.startDeg, s.sweepDeg, innerR + dp(1.5f), wedgeOuterR, wedgeFillPaint);

                wedgeStrokePaint.setColor(applyAlpha(
                        isHovered ? (palette.dark ? 0xCCFFFFFF : 0x99FFFFFF) : dividerColor,
                        alphaFactor));
                wedgeStrokePaint.setStrokeWidth(isHovered ? dp(2f) : dp(1.25f));
                drawAnnulusWedge(canvas, s.startDeg, s.sweepDeg, innerR + dp(1.5f), wedgeOuterR, wedgeStrokePaint);

                drawSectorContent(
                        canvas, s, innerR, wedgeOuterR, isHovered,
                        isHovered ? hoverFg : idleFg, palette, alphaFactor);
            }
        }

        // Draw crisp center hub
        int hubBg = applyAlpha(
                palette.amoled ? 0xFF06070A : blendColor(palette.surface, palette.dark ? Color.BLACK : Color.WHITE, 0.12f),
                0.97f);
        hubFillPaint.setColor(applyAlpha(hubBg, alphaFactor));
        canvas.drawCircle(0f, 0f, innerR, hubFillPaint);

        int hubRim = hoveredIndex >= 0 ? palette.accent : palette.border;
        hubBorderPaint.setColor(applyAlpha(hubRim, alphaFactor));
        canvas.drawCircle(0f, 0f, innerR, hubBorderPaint);

        drawCenterHubLabel(canvas, innerR, palette, alphaFactor);
        canvas.restore();

        if (!reduceMotion && bloom < 1f) {
            postInvalidateOnAnimation();
        }
    }

    private RamblerKeyboardThemeSampler.KeyboardPalette resolveActivePalette() {
        RamblerKeyboardThemeSampler.KeyboardPalette current = keyboardPalette;
        if (current != null) {
            return current;
        }
        RamblerKeyboardThemeSampler.KeyboardPalette fallback =
                RamblerKeyboardThemeSampler.fallbackPalette(getContext(), darkMode);
        keyboardPalette = fallback;
        return fallback;
    }

    private void drawAnnulusWedge(
            Canvas canvas, float startDeg, float sweepDeg, float innerR, float outerR, Paint paint) {
        if (sweepDeg >= 359.9f) {
            wedgePath.reset();
            wedgePath.addCircle(0f, 0f, outerR, Path.Direction.CW);
            wedgePath.addCircle(0f, 0f, innerR, Path.Direction.CCW);
            wedgePath.setFillType(Path.FillType.EVEN_ODD);
            canvas.drawPath(wedgePath, paint);
            return;
        }
        wedgePath.reset();
        outerArcRect.set(-outerR, -outerR, outerR, outerR);
        innerArcRect.set(-innerR, -innerR, innerR, innerR);
        wedgePath.arcTo(outerArcRect, startDeg, sweepDeg, true);
        wedgePath.arcTo(innerArcRect, startDeg + sweepDeg, -sweepDeg, false);
        wedgePath.close();
        canvas.drawPath(wedgePath, paint);
    }

    private void drawSectorContent(
            Canvas canvas,
            Sector sector,
            float innerR,
            float outerR,
            boolean hovered,
            int fgColor,
            RamblerKeyboardThemeSampler.KeyboardPalette palette,
            float alphaFactor) {
        float midRadius = (innerR + outerR) * 0.52f;
        double rad = Math.toRadians(sector.midDeg);
        float cx = (float) (Math.cos(rad) * midRadius);
        float cy = (float) (Math.sin(rad) * midRadius);
        int fg = applyAlpha(fgColor, alphaFactor);
        float compactLabelDp = sector.sweepDeg < 46f ? 9.4f : 10.5f;
        float iconHalfDp = sector.sweepDeg < 46f ? 8.2f : 9.5f;

        if (sector.type == TYPE_EXPAND_TOOLBAR) {
            drawExpandToolbarIcon(canvas, cx, cy - dp(6.0f), dp(iconHalfDp), fg);
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(compactLabelDp));
            canvas.drawText(sector.shortLabel, cx, cy + dp(12.0f), labelPaint);
        } else if (sector.type == TYPE_OPEN_SETTINGS) {
            drawSettingsGearIcon(canvas, cx, cy - dp(6.0f), dp(iconHalfDp), fg);
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(compactLabelDp));
            canvas.drawText(sector.shortLabel, cx, cy + dp(12.0f), labelPaint);
        } else if (sector.type == TYPE_ADD_LANGUAGES) {
            drawAddLanguagesIcon(canvas, cx, cy - dp(6.0f), dp(iconHalfDp), fg);
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(compactLabelDp));
            canvas.drawText(sector.shortLabel, cx, cy + dp(12.0f), labelPaint);
        } else if (sector.type == TYPE_FULL_KEYBOARD) {
            drawKeyboardIcon(canvas, cx, cy - dp(6.0f), dp(iconHalfDp), fg);
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(compactLabelDp));
            canvas.drawText(sector.shortLabel, cx, cy + dp(12.0f), labelPaint);
        } else if (sector.type == ACTION_UNDO_LAST) {
            drawUndoIcon(canvas, cx, cy - dp(6.0f), dp(iconHalfDp), fg);
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(compactLabelDp));
            canvas.drawText(sector.shortLabel, cx, cy + dp(12.0f), labelPaint);
        } else if (sector.type == ACTION_SEND_ENTER) {
            drawEnterIcon(canvas, cx, cy - dp(6.0f), dp(iconHalfDp), fg);
            labelPaint.setColor(fg);
            labelPaint.setTextSize(dp(compactLabelDp));
            canvas.drawText(sector.shortLabel, cx, cy + dp(12.0f), labelPaint);
        } else {
            String badge = sector.shortLabel;
            boolean isMixed = RamblerFloatingVoiceToolbarView.isMixedBadge(badge);
            if (isMixed) {
                boolean showSubtitle = sector.sweepDeg >= 42f;
                float mainSizeDp = showSubtitle ? 12.6f : 11.2f;
                labelPaint.setColor(fg);
                labelPaint.setTextSize(dp(mainSizeDp));
                Paint.FontMetrics mainFm = labelPaint.getFontMetrics();
                float mainY = showSubtitle ? (cy - dp(4.5f)) : (cy - (sector.activeLanguage ? dp(3.5f) : 0f));
                float mainBaseline = mainY - (mainFm.ascent + mainFm.descent) * 0.5f;
                canvas.drawText("MIX", cx, mainBaseline, labelPaint);

                if (showSubtitle) {
                    String subtitle = (badge != null && badge.contains("\u2192"))
                            ? badge
                            : "abc\u2192\u09ac\u09be\u0982";
                    labelPaint.setColor(applyAlpha(fgColor, alphaFactor * 0.78f));
                    labelPaint.setTextSize(dp(8.4f));
                    Paint.FontMetrics subFm = labelPaint.getFontMetrics();
                    float subBaseline = cy + dp(6.2f) - (subFm.ascent + subFm.descent) * 0.5f;
                    canvas.drawText(subtitle, cx, subBaseline, labelPaint);
                }

                if (sector.activeLanguage) {
                    int dotColor = hovered ? palette.onAccent : 0xFFF59E0B;
                    activeDotPaint.setColor(applyAlpha(dotColor, alphaFactor));
                    float dotY = showSubtitle ? (cy + dp(14.0f)) : (cy + dp(9.5f));
                    canvas.drawCircle(cx, dotY, dp(2.8f), activeDotPaint);
                }
            } else {
                float textSizeDp = badge.length() >= 6 ? 10.5f : (badge.length() >= 4 ? 11.8f : 13.5f);
                if (sector.sweepDeg < 42f) {
                    textSizeDp -= 1.4f;
                }
                labelPaint.setColor(fg);
                labelPaint.setTextSize(dp(textSizeDp));
                Paint.FontMetrics fm = labelPaint.getFontMetrics();
                float textBaseline = cy - (fm.ascent + fm.descent) * 0.5f
                        - (sector.activeLanguage ? dp(3.5f) : 0f);
                canvas.drawText(badge, cx, textBaseline, labelPaint);

                if (sector.activeLanguage) {
                    int dotColor = hovered
                            ? palette.onAccent
                            : (RamblerFloatingVoiceToolbarView.isPureBanglaBadge(badge)
                                    ? 0xFF10B981
                                    : palette.accent);
                    activeDotPaint.setColor(applyAlpha(dotColor, alphaFactor));
                    canvas.drawCircle(cx, cy + dp(10.5f), dp(3.1f), activeDotPaint);
                }
            }
        }
    }

    private void drawExpandToolbarIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.7f));
        iconFillPaint.setColor(color);

        // Sleek pill outline representing floating voice toolbar
        float w = halfSize * 1.15f;
        float h = halfSize * 0.68f;
        iconRect.set(cx - w, cy - h, cx + w, cy + h);
        canvas.drawRoundRect(iconRect, h, h, iconStrokePaint);

        // Three mini toolbar control dots inside the pill
        float dotR = dp(1.5f);
        canvas.drawCircle(cx - w * 0.45f, cy, dotR, iconFillPaint);
        canvas.drawCircle(cx, cy, dotR * 1.2f, iconFillPaint);
        canvas.drawCircle(cx + w * 0.45f, cy, dotR, iconFillPaint);
    }

    private void drawKeyboardIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.55f));
        iconFillPaint.setColor(color);

        float w = halfSize * 1.12f;
        float h = halfSize * 0.78f;
        iconRect.set(cx - w, cy - h, cx + w, cy + h);
        canvas.drawRoundRect(iconRect, dp(2.4f), dp(2.4f), iconStrokePaint);

        // Two mini key rows + spacebar
        float keyR = dp(1.05f);
        float row1Y = cy - h * 0.34f;
        float row2Y = cy + h * 0.04f;
        for (int col = -2; col <= 2; col++) {
            float kx = cx + col * (w * 0.34f);
            canvas.drawCircle(kx, row1Y, keyR, iconFillPaint);
            if (col >= -1 && col <= 1) {
                canvas.drawCircle(kx, row2Y, keyR, iconFillPaint);
            }
        }
        float barY = cy + h * 0.48f;
        canvas.drawLine(cx - w * 0.45f, barY, cx + w * 0.45f, barY, iconStrokePaint);
    }

    private void drawUndoIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.75f));

        // Curved undo U-turn arrow: top horizontal tail -> right semicircular arc -> bottom bar
        float topY = cy - halfSize * 0.34f;
        float botY = cy + halfSize * 0.54f;
        float leftX = cx - halfSize * 0.72f;
        float arcR = (botY - topY) * 0.5f;
        float arcCenterX = cx + halfSize * 0.28f;
        float arcCenterY = (topY + botY) * 0.5f;

        iconPath.reset();
        iconPath.moveTo(leftX, topY);
        iconPath.lineTo(arcCenterX, topY);
        iconRect.set(arcCenterX - arcR, topY, arcCenterX + arcR, botY);
        iconPath.arcTo(iconRect, -90f, 180f, false);
        iconPath.lineTo(cx - halfSize * 0.36f, botY);
        canvas.drawPath(iconPath, iconStrokePaint);

        // Crisp left-pointing arrowhead
        float head = halfSize * 0.34f;
        iconPath.reset();
        iconPath.moveTo(leftX + head, topY - head);
        iconPath.lineTo(leftX, topY);
        iconPath.lineTo(leftX + head, topY + head);
        canvas.drawPath(iconPath, iconStrokePaint);
    }

    private void drawEnterIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.75f));

        // Crisp Enter return arrow (matches Floating Toolbar Enter key)
        float right = cx + halfSize * 0.72f;
        float left = cx - halfSize * 0.72f;
        float top = cy - halfSize * 0.52f;
        float midY = cy + halfSize * 0.18f;
        float head = halfSize * 0.36f;

        iconPath.reset();
        iconPath.moveTo(right, top);
        iconPath.lineTo(right, midY);
        iconPath.lineTo(left, midY);
        canvas.drawPath(iconPath, iconStrokePaint);

        iconPath.reset();
        iconPath.moveTo(left + head, midY - head);
        iconPath.lineTo(left, midY);
        iconPath.lineTo(left + head, midY + head);
        canvas.drawPath(iconPath, iconStrokePaint);
    }

    private void drawSettingsGearIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.65f));
        float outerR = halfSize * 0.64f;
        float toothOuter = halfSize * 0.90f;
        float toothInner = halfSize * 0.58f;
        canvas.drawCircle(cx, cy, outerR * 0.48f, iconStrokePaint);
        canvas.drawCircle(cx, cy, outerR, iconStrokePaint);
        for (int i = 0; i < 8; i++) {
            double rad = i * (Math.PI * 0.25);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            canvas.drawLine(
                    cx + cos * toothInner, cy + sin * toothInner,
                    cx + cos * toothOuter, cy + sin * toothOuter,
                    iconStrokePaint);
        }
    }

    private void drawAddLanguagesIcon(Canvas canvas, float cx, float cy, float halfSize, int color) {
        iconStrokePaint.setColor(color);
        iconStrokePaint.setStrokeWidth(dp(1.75f));
        float r = halfSize * 0.80f;
        canvas.drawCircle(cx, cy, r, iconStrokePaint);
        float arm = halfSize * 0.42f;
        canvas.drawLine(cx - arm, cy, cx + arm, cy, iconStrokePaint);
        canvas.drawLine(cx, cy - arm, cx, cy + arm, iconStrokePaint);
    }

    private void drawCenterHubLabel(
            Canvas canvas,
            float innerR,
            RamblerKeyboardThemeSampler.KeyboardPalette palette,
            float alphaFactor) {
        Sector hovered = getHoveredSector();
        String text = hovered != null ? hovered.detailLabel : "Drag to pick";
        int fg = hovered != null ? palette.foreground : palette.foregroundMuted;
        hubTextPaint.setColor(applyAlpha(fg, alphaFactor));
        hubTextPaint.setTextSize(dp(hovered != null ? 10.2f : 9.4f));

        float maxWidth = innerR * 1.66f;
        if (hubTextPaint.measureText(text) <= maxWidth) {
            Paint.FontMetrics fm = hubTextPaint.getFontMetrics();
            float baseline = -(fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(text, 0f, baseline, hubTextPaint);
            return;
        }

        // Clean 2-line split on whitespace (or mid-string fallback)
        String line1;
        String line2;
        int spaceIdx = text.indexOf(' ');
        if (spaceIdx > 0 && spaceIdx < text.length() - 1) {
            line1 = text.substring(0, spaceIdx).trim();
            line2 = text.substring(spaceIdx + 1).trim();
        } else {
            int cut = Math.max(1, text.length() / 2);
            line1 = text.substring(0, cut);
            line2 = text.substring(cut);
        }
        line1 = ellipsizeToWidth(line1, hubTextPaint, maxWidth);
        line2 = ellipsizeToWidth(line2, hubTextPaint, maxWidth);

        Paint.FontMetrics fm = hubTextPaint.getFontMetrics();
        float lineH = (fm.descent - fm.ascent) * 0.92f;
        float midBaseline = -(fm.ascent + fm.descent) * 0.5f;
        canvas.drawText(line1, 0f, midBaseline - lineH * 0.48f, hubTextPaint);
        canvas.drawText(line2, 0f, midBaseline + lineH * 0.52f, hubTextPaint);
    }

    private static String ellipsizeToWidth(String text, Paint paint, float maxWidth) {
        if (text == null || text.isEmpty() || paint.measureText(text) <= maxWidth) {
            return text == null ? "" : text;
        }
        String suffix = "\u2026";
        int end = text.length() - 1;
        while (end > 1 && paint.measureText(text.substring(0, end) + suffix) > maxWidth) {
            end--;
        }
        return text.substring(0, Math.max(1, end)) + suffix;
    }

    private float computeBloomProgress() {
        if (reduceMotion) {
            return 1f;
        }
        long elapsed = SystemClock.uptimeMillis() - openUptimeMs;
        if (elapsed <= 0L) {
            return 0.05f;
        }
        if (elapsed >= BLOOM_DURATION_MS) {
            return 1f;
        }
        return clamp(elapsed / (float) BLOOM_DURATION_MS, 0.05f, 1f);
    }

    private static float easeOutBack(float t) {
        float u = clamp(t, 0f, 1f);
        float c1 = 1.15f;
        float c3 = c1 + 1f;
        float inv = u - 1f;
        return 1f + c3 * inv * inv * inv + c1 * inv * inv;
    }

    private float dp(float value) {
        return value * density;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static int applyAlpha(int color, float factor) {
        int a = Math.round(Color.alpha(color) * clamp(factor, 0f, 1f));
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static int blendColor(int base, int overlay, float ratio) {
        float t = clamp(ratio, 0f, 1f);
        int a = Color.alpha(base);
        int r = Math.round(Color.red(base) * (1f - t) + Color.red(overlay) * t);
        int g = Math.round(Color.green(base) * (1f - t) + Color.green(overlay) * t);
        int b = Math.round(Color.blue(base) * (1f - t) + Color.blue(overlay) * t);
        return Color.argb(a, r, g, b);
    }

    private static boolean isLightColor(int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        return (0.299f * r + 0.587f * g + 0.114f * b) > 175f;
    }

    private static boolean isDarkMode(Context context) {
        if (context == null || context.getResources() == null) {
            return true;
        }
        try {
            return (context.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static int resolveThemeAccent(Context context) {
        if (context == null) {
            return DEFAULT_ACCENT;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return context.getColor(android.R.color.system_accent1_500);
            } catch (Throwable ignored) {
                // Fall back to theme attribute.
            }
        }
        try {
            TypedValue out = new TypedValue();
            if (context.getTheme() != null
                    && context.getTheme().resolveAttribute(android.R.attr.colorAccent, out, true)) {
                return out.data;
            }
        } catch (Throwable ignored) {
            // Fall back to default accent.
        }
        return DEFAULT_ACCENT;
    }

    private static boolean readReduceMotion(Context context) {
        if (context == null) {
            return false;
        }
        try {
            float scale = Settings.Global.getFloat(
                    context.getContentResolver(),
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1.0f);
            return scale <= 0.01f;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
