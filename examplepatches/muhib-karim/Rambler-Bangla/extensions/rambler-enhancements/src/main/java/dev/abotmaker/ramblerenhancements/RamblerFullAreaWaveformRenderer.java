package dev.abotmaker.ramblerenhancements;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/** Zero-allocation Full-Area Studio renderer across all 15 Matrix, Plasma, and 3D Particle Sphere animations. */
final class RamblerFullAreaWaveformRenderer {
    private static final float TAU = RamblerWaveformPrimitives.TAU, PI = RamblerWaveformPrimitives.PI, REDUCE_T = 1.35f, REDUCE_PH = 2.10f;
    private static final int MATRIX_THUMB_N = 5, PLASMA_POINTS = 48, FLARE_RAYS = 14, FIB_COUNT = 112, MERIDIAN_COUNT = 120, SWARM_COUNT = 120, GYRO_RING = 44, GYRO_AXIS = 28, MAX_3D = 144;
    private static final float[] FIB_X = new float[FIB_COUNT], FIB_Y = new float[FIB_COUNT], FIB_Z = new float[FIB_COUNT], MORPH_THETA = new float[FIB_COUNT], MORPH_PHI = new float[FIB_COUNT],
            MER_X = new float[MERIDIAN_COUNT], MER_Y = new float[MERIDIAN_COUNT], MER_Z = new float[MERIDIAN_COUNT],
            SWARM_R = new float[SWARM_COUNT], SWARM_THETA = new float[SWARM_COUNT], SWARM_PHI = new float[SWARM_COUNT], SWARM_SIZE = new float[SWARM_COUNT];

    static {
        for (int i = 0; i < FIB_COUNT; i++) {
            float y = 1f - (2f * (i + 0.5f)) / FIB_COUNT, r = (float) Math.sqrt(Math.max(0f, 1f - y * y)), th = 2.3999632f * i;
            FIB_X[i] = (float) Math.cos(th) * r; FIB_Y[i] = y; FIB_Z[i] = (float) Math.sin(th) * r;
            MORPH_THETA[i] = th; MORPH_PHI[i] = (float) Math.acos(RamblerWaveformPrimitives.clamp(y, -1f, 1f));
        }
        int idx = 0;
        for (int ring = 0; ring < 6; ring++) {
            float lon = ring * (PI / 6f), cL = (float) Math.cos(lon), sL = (float) Math.sin(lon);
            for (int p = 0; p < 16; p++) { float lat = (p / 16f) * TAU, cLat = (float) Math.cos(lat); MER_X[idx] = cLat * cL; MER_Y[idx] = (float) Math.sin(lat); MER_Z[idx++] = cLat * sL; }
        }
        for (float yLat : new float[]{-0.52f, 0f, 0.52f}) {
            float rr = (float) Math.sqrt(Math.max(0f, 1f - yLat * yLat));
            for (int p = 0; p < 8; p++) { float a = (p / 8f) * TAU; MER_X[idx] = (float) Math.cos(a) * rr; MER_Y[idx] = yLat; MER_Z[idx++] = (float) Math.sin(a) * rr; }
        }
        int rng = 0x517CC1B7;
        for (int i = 0; i < SWARM_COUNT; i++) {
            rng = stepXor(rng); float r1 = ((rng >>> 1) & 0xFFFF) / 65535f;
            rng = stepXor(rng); float r2 = ((rng >>> 1) & 0xFFFF) / 65535f;
            rng = stepXor(rng); float r3 = ((rng >>> 1) & 0xFFFF) / 65535f;
            rng = stepXor(rng); float r4 = ((rng >>> 1) & 0xFFFF) / 65535f;
            SWARM_R[i] = 0.28f + 0.72f * (float) Math.sqrt(r1); SWARM_THETA[i] = r2 * TAU;
            SWARM_PHI[i] = (r3 - 0.5f) * PI * 0.92f; SWARM_SIZE[i] = 0.55f + 1.05f * r4;
        }
    }
    private static int stepXor(int x) { x ^= x << 13; x ^= x >>> 17; return x ^ (x << 5); }

    private final RamblerWaveformPrimitives.HeaderFrame frame = new RamblerWaveformPrimitives.HeaderFrame();
    private final RamblerWaveformPrimitives.WaveformClock clock = new RamblerWaveformPrimitives.WaveformClock(0.16f);
    private final RamblerWaveformPrimitives.GaussianCloudCache cloudCache = new RamblerWaveformPrimitives.GaussianCloudCache();
    private final RamblerWaveformPrimitives.BeamLinearCache beamCache = new RamblerWaveformPrimitives.BeamLinearCache(0x48, 0xCC);
    private final Paint fillPaint = RamblerWaveformPrimitives.newFillPaint(), glowPaint = RamblerWaveformPrimitives.newFillPaint(),
            strokePaint = RamblerWaveformPrimitives.newRoundStrokePaint(), shaderFillPaint = RamblerWaveformPrimitives.newFillPaint();
    private final Path wavePath = new Path(), clipPath = new Path();
    private final RectF scratchRect = new RectF(), tileRect = new RectF();
    private final Matrix shaderMatrix = new Matrix();
    private final int[] chord5 = new int[5];
    private final float[] baseRgb = new float[3], coreRgb = new float[3], hsvScratch = new float[3],
            projX = new float[MAX_3D], projY = new float[MAX_3D], projZ = new float[MAX_3D], projR = new float[MAX_3D], projAlpha = new float[MAX_3D];

    void reset() { clock.reset(0.16f); }

    boolean drawListening(Canvas c, Rect b, float d, float r, float li, float ti, float wf, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot s, float dt, float lvl, float op, boolean rm) {
        return drawBarInternal(c, b, d, r, li, ti, wf, dark, acc, s, false, dt, lvl, op, rm);
    }

    boolean drawProcessing(Canvas c, Rect b, float d, float r, float li, float ti, float wf, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot s, float dt, float op, boolean rm) {
        return drawBarInternal(c, b, d, r, li, ti, wf, dark, acc, s, true, dt, 0f, op, rm);
    }

    private boolean drawBarInternal(Canvas c, Rect b, float d, float cr, float li, float ti, float wf, boolean dark, int acc,
            RamblerWaveformSettings.SettingsSnapshot snap, boolean isProc, float dt, float lvl, float extOp, boolean rm) {
        if (!frame.prepare(c, b, d, cr, li, ti, wf, dark, acc, snap, dt, lvl, extOp, isProc, true)) return false;
        String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle(), col = isProc ? snap.getProcessingColorValue() : snap.getListeningColorValue();
        int family = RamblerWaveformSettings.fullAreaFamilyOf(style); if (family == 0) return false;
        clock.step(frame.dt, frame.level, snap.getVoiceResponse(), isProc, rm, 0.56f, 0.18f, 1.24f, 15f, 2.40f, 1.85f, 3.45f);
        RamblerWaveformPrimitives.resolveFullAreaChord5(family, col, dark, frame.baseColor, frame.coreColor, chord5, hsvScratch);
        frame.beginClipAndHalo(c, cr, dark, snap, clock.envelope, isProc ? 0f : 1f, isProc ? 1f : 0f, 0.78f);
        try { dispatchFamily(family, c, b.left, b.top, frame.widthPx, frame.heightPx, frame.density, dark, isProc, style, rm, clock.envelope, frame.glowScale, frame.effectiveOpacity, false); }
        finally { frame.endClip(c); }
        return true;
    }

    boolean drawToolbarSurface(Canvas c, RectF rect, float cr, float d, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot snap, int stage, float dt, float lvl, boolean rm) {
        float slotA = prepareContourSurface(rect, true, snap, stage, dark, acc, dt, lvl, rm);
        if (c == null || slotA < 0f) return false;
        boolean isProc = stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING; String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle();
        float w = rect.width(), h = rect.height(), r = Math.min(Math.max(0f, cr), Math.min(w, h) * 0.5f), safeD = (Float.isFinite(d) && d > 0.5f) ? d : 1f;
        int save = c.save(); clipPath.rewind(); clipPath.addRoundRect(rect, r, r, Path.Direction.CW); c.clipPath(clipPath);
        try { dispatchFamily(RamblerWaveformSettings.fullAreaFamilyOf(style), c, rect.left, rect.top, w, h, safeD, dark, isProc, style, rm, clock.envelope, snap.getGlowIntensity(), (dark ? 0.68f : 0.56f) * slotA, false); }
        finally { c.restoreToCount(save); }
        return true;
    }

    boolean drawOrbCenterpiece(Canvas c, RectF rect, float d, boolean dark, int acc, RamblerWaveformSettings.SettingsSnapshot snap, int stage, float dt, float lvl, boolean rm) {
        float slotA = prepareContourSurface(rect, false, snap, stage, dark, acc, dt, lvl, rm);
        if (c == null || slotA < 0f) return false;
        boolean isProc = stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING; String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle();
        float w = rect.width(), h = rect.height(), safeD = (Float.isFinite(d) && d > 0.5f) ? d : 1f;
        float cx = rect.centerX(), cy = rect.centerY(), orbR = Math.min(w, h) * 0.5f, embCy = cy - w * 0.06f, embH = w * 0.36f;
        int save = c.save(); clipPath.rewind(); clipPath.addCircle(cx, cy, orbR, Path.Direction.CW); c.clipPath(clipPath);
        try {
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, orbR * 1.05f, orbR * 1.05f, chord5[2] & 0xFFFFFF, (dark ? 0.32f : 0.20f) * (0.76f + 0.28f * clock.slowEnvelope) * slotA);
            dispatchFamily(RamblerWaveformSettings.fullAreaFamilyOf(style), c, cx - embH, embCy - embH, embH * 2f, embH * 2f, safeD, dark, isProc, style, rm, clock.envelope, snap.getGlowIntensity(), slotA, true);
        } finally { c.restoreToCount(save); }
        return true;
    }

    private float prepareContourSurface(RectF rect, boolean reqGlow, RamblerWaveformSettings.SettingsSnapshot snap, int stage,
            boolean dark, int acc, float dt, float lvl, boolean rm) {
        if (rect == null || snap == null || (reqGlow && !snap.isFullBarGlowEnabled())) return -1f;
        float w = rect.width(), h = rect.height(), minSz = reqGlow ? 8f : 4f;
        if (!RamblerWaveformPrimitives.isFinitePositive(w) || !RamblerWaveformPrimitives.isFinitePositive(h) || w <= minSz || h <= minSz || !Float.isFinite(rect.left) || !Float.isFinite(rect.top)) return -1f;
        boolean isProc = stage == RamblerBorderWaveformRenderer.STAGE_PROCESSING;
        if (!isProc && stage != RamblerBorderWaveformRenderer.STAGE_LISTENING) return -1f;
        String style = isProc ? snap.getProcessingStyle() : snap.getListeningStyle();
        int family = RamblerWaveformSettings.fullAreaFamilyOf(style); if (family == 0) return -1f;
        float slotA = resolvePaletteAndChord(family, style, isProc ? snap.getProcessingColorValue() : snap.getListeningColorValue(), dark, acc, isProc);
        clock.step(dt, lvl, snap.getVoiceResponse(), isProc, rm, 0.56f, 0.18f, 1.24f, 15f, 2.40f, 1.85f, 3.45f);
        return slotA;
    }

    private float resolvePaletteAndChord(int family, String style, String colSpec, boolean dark, int acc, boolean isProc) {
        float slotA = RamblerWaveformPrimitives.resolveEffectiveSlotPalette(style, colSpec, dark, acc, isProc, baseRgb, coreRgb, hsvScratch);
        RamblerWaveformPrimitives.resolveFullAreaChord5(family, colSpec, dark,
                HexDotScopeRenderer.packRgb(baseRgb[0], baseRgb[1], baseRgb[2]), HexDotScopeRenderer.packRgb(coreRgb[0], coreRgb[1], coreRgb[2]), chord5, hsvScratch);
        return slotA;
    }

    void drawSquareThumbnail(Canvas c, RectF box, float d, boolean dark, int acc, String style, String colSpec, float demoTime, float demoLvl, boolean isProc, boolean rm) {
        if (c == null || box == null || box.width() <= 4f || box.height() <= 4f) return;
        int family = RamblerWaveformSettings.fullAreaFamilyOf(style); if (family == 0) return;
        float slotA = resolvePaletteAndChord(family, style, colSpec, dark, acc, isProc), safeD = (Float.isFinite(d) && d > 0.5f) ? d : 1f;
        float env = isProc ? 0.56f : RamblerWaveformPrimitives.clamp(0.24f + 0.76f * demoLvl, 0.16f, 1.12f);
        float t = rm ? REDUCE_T : demoTime, ph = rm ? REDUCE_PH : (demoTime * (isProc ? 2.40f : 3.20f));
        drawFamilyCoords(family, c, box.left, box.top, box.width(), box.height(), safeD, dark, isProc, style, t, ph, env, 1f, slotA, true);
    }

    private void dispatchFamily(int family, Canvas c, float l, float t, float w, float h, float d, boolean dark, boolean isProc, String style, boolean rm, float env, float glowScale, float eff, boolean compact) {
        drawFamilyCoords(family, c, l, t, w, h, d, dark, isProc, style, rm ? REDUCE_T : clock.time, rm ? REDUCE_PH : clock.phase, env, glowScale, eff, compact);
    }

    private void drawFamilyCoords(int family, Canvas c, float l, float t, float w, float h, float d, boolean dark, boolean isProc,
            String style, float tm, float ph, float env, float glowScale, float eff, boolean compact) {
        if (family == 1) drawMatrixRect(c, l, t, w, h, d, dark, isProc, style, tm, ph, env, glowScale, eff, compact);
        else if (family == 2) drawPlasmaRect(c, l, t, w, h, d, dark, isProc, style, tm, ph, env, glowScale, eff, compact);
        else drawSphereRect(c, l, t, w, h, d, dark, isProc, style, tm, ph, env, glowScale, eff, compact);
    }

    private void drawMatrixRect(Canvas c, float l, float top, float w, float h, float d, boolean dark, boolean isProc,
            String style, float tm, float ph, float env, float glowScale, float eff, boolean sq) {
        int rows, cols; float sx, sy, startX, startY;
        if (sq) { rows = cols = MATRIX_THUMB_N; float span = Math.min(w, h) * 0.88f; sx = sy = span / MATRIX_THUMB_N; startX = l + (w - span) * 0.5f; startY = top + (h - span) * 0.5f; }
        else {
            rows = RamblerWaveformPrimitives.clampInt(Math.round((h / Math.max(1f, d)) / 9.5f), 5, 7);
            float uH = h * 0.90f, pitch = uH / rows, uW = w * 0.94f;
            cols = RamblerWaveformPrimitives.clampInt((int) Math.floor(uW / Math.max(4f, pitch)), 8, 44);
            float colStep = uW / cols; sx = colStep > pitch ? colStep : pitch; sy = colStep > pitch ? Math.min(pitch, colStep) : pitch;
            startX = colStep > pitch ? (l + w * 0.03f) : (l + (w - cols * colStep) * 0.5f); startY = top + (h - rows * pitch) * 0.5f;
        }
        float tileSide = Math.min(sx, sy) * 0.78f, rad = Math.max(1.2f, tileSide * 0.22f), gf = Math.min(1.6f, Math.max(0.20f, glowScale));
        int dimRgb = chord5[0] & 0xFFFFFF, midRgb = chord5[2] & 0xFFFFFF, brightRgb = chord5[3] & 0xFFFFFF, coreRgb = chord5[4] & 0xFFFFFF;
        if (!sq && glowScale > 0.01f) {
            float washA = (dark ? 0.22f : 0.14f) * (0.68f + 0.36f * clock.slowEnvelope) * gf * eff;
            for (int k = 0; k < 3; k++) {
                float u = (k == 0 ? 0.16f : (k == 1 ? 0.50f : 0.84f)) + 0.08f * (float) Math.sin(tm * (0.9f + 0.3f * k) + k * 2.1f);
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, l + w * u, top + h * 0.5f, w * 0.24f, h * 0.65f, chord5[1 + k] & 0xFFFFFF, washA);
            }
        }
        int pattern = RamblerWaveformSettings.LISTENING_MATRIX_CORNER.equals(style) ? 1 : RamblerWaveformSettings.LISTENING_MATRIX_FRAME.equals(style) ? 2
                : RamblerWaveformSettings.LISTENING_MATRIX_DIAMOND.equals(style) ? 3 : RamblerWaveformSettings.LISTENING_MATRIX_SPARKLE.equals(style) ? 4 : 0;
        float drive = isProc ? 0.78f : RamblerWaveformPrimitives.clamp(0.42f + 0.75f * env, 0.35f, 1.25f), dimA = (dark ? 0.14f : 0.11f) * eff;
        for (int r = 0; r < rows; r++) {
            float v = rows > 1 ? (r / (float) (rows - 1)) : 0.5f, cy = startY + (r + 0.5f) * sy;
            for (int col = 0; col < cols; col++) {
                float u = cols > 1 ? (col / (float) (cols - 1)) : 0.5f, cx = startX + (col + 0.5f) * sx;
                float e = RamblerWaveformPrimitives.clamp(evalMatrixEnergy(pattern, col, r, u, v, tm, ph, drive, sq), 0f, 1f);
                tileRect.set(cx - tileSide * 0.5f, cy - tileSide * 0.5f, cx + tileSide * 0.5f, cy + tileSide * 0.5f);
                if (e < 0.08f) { RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, tileRect, rad, rad, dimRgb, dimA, 0.28f); continue; }
                if (glowScale > 0.01f && e > 0.45f) {
                    float pad = tileSide * (0.22f + 0.14f * e); scratchRect.set(tileRect.left - pad, tileRect.top - pad, tileRect.right + pad, tileRect.bottom + pad);
                    RamblerWaveformPrimitives.drawFillRoundRect(c, glowPaint, scratchRect, rad + pad, rad + pad, midRgb, (dark ? 0.26f : 0.16f) * e * e * gf * eff, 0.55f);
                }
                RamblerWaveformPrimitives.drawFillRoundRect(c, fillPaint, tileRect, rad, rad, e > 0.78f ? coreRgb : (e > 0.42f ? brightRgb : midRgb),
                        RamblerWaveformPrimitives.clamp((0.20f + 0.78f * e) * eff, 0f, 1f), 0.98f);
            }
        }
    }

    private static float evalMatrixEnergy(int pat, int col, int row, float u, float v, float t, float ph, float drive, boolean sq) {
        if (pat == 1) {
            float w1 = 0.5f + 0.5f * (float) Math.sin((u * 0.65f + (1f - v) * 0.55f) * TAU * 1.35f - ph * 1.15f);
            float w2 = 0.5f + 0.5f * (float) Math.cos((u - v) * TAU * 0.9f + t * 2.2f);
            return (0.14f + 0.86f * RamblerWaveformPrimitives.smoothstep(0.15f, 0.95f, (1f - v) * 0.45f + w1 * 0.70f) * (0.72f + 0.28f * w2)) * drive;
        }
        if (pat == 2) {
            float rd = Math.min(Math.min(u, 1f - u) * (sq ? 1f : 1.6f), Math.min(v, 1f - v));
            float chase = 0.5f + 0.5f * (float) Math.sin((float) Math.atan2(v - 0.5f, u - 0.5f) * 2f - ph * 1.35f);
            float shell = 1f - RamblerWaveformPrimitives.smoothstep(0f, 0.34f, Math.abs(rd - 0.06f));
            return RamblerWaveformPrimitives.clamp(0.68f * shell * (0.45f + 0.55f * chase) + 0.42f * (0.5f + 0.5f * (float) Math.cos(rd * 14f - t * 4.4f)), 0f, 1f) * drive;
        }
        if (pat == 3) {
            float dist = Math.abs(u - 0.5f) * (sq ? 1.15f : 1.55f) + Math.abs(v - 0.5f), pulse = 0.5f + 0.5f * (float) Math.cos(dist * 7.2f - ph * 1.45f);
            float cross = (Math.abs(u - 0.5f) < 0.14f || Math.abs(v - 0.5f) < 0.20f) ? 0.30f : 0f;
            return RamblerWaveformPrimitives.clamp((0.25f + 0.75f * (1f - RamblerWaveformPrimitives.smoothstep(0.10f, 0.82f, dist))) * (0.45f + 0.55f * pulse) + cross * pulse, 0f, 1f) * drive;
        }
        if (pat == 4) {
            float h = RamblerWaveformPrimitives.positiveMod((float) Math.sin(col * 12.9898f + row * 78.233f) * 43758.5453f, 1f);
            float swp = 0.5f + 0.5f * (float) Math.sin((u * 1.25f - v * 0.85f) * TAU - ph * 1.10f), tw = 0.5f + 0.5f * (float) Math.sin(t * (3.6f + h * 4.2f) + h * TAU);
            return RamblerWaveformPrimitives.clamp((h > 0.34f ? tw : tw * 0.38f) * (0.45f + 0.55f * swp), 0f, 1f) * drive;
        }
        float w1 = 0.5f + 0.5f * (float) Math.sin(u * TAU * (sq ? 1.15f : 2.15f) - ph * 1.25f), w2 = 0.5f + 0.5f * (float) Math.cos(u * TAU * 3.1f + ph * 0.72f);
        return RamblerWaveformPrimitives.clamp(RamblerWaveformPrimitives.smoothstep(0.12f, 0.92f, w1 * 0.72f + w2 * 0.28f) * (1f - Math.abs(v - 0.5f) * 0.65f) * 1.08f, 0f, 1f) * drive;
    }

    private void drawPlasmaRect(Canvas c, float l, float top, float w, float h, float d, boolean dark, boolean isProc,
            String style, float tm, float ph, float env, float glowScale, float eff, boolean compact) {
        float cx = l + w * 0.5f, cy = top + h * 0.5f, gf = Math.min(1.65f, Math.max(0.25f, glowScale)), uStr = compact ? Math.max(0.8f, Math.min(w, h) / 64f) : d;
        int deep = chord5[0] & 0xFFFFFF, blue = chord5[1] & 0xFFFFFF, violet = chord5[2] & 0xFFFFFF, lav = chord5[3] & 0xFFFFFF, core = chord5[4] & 0xFFFFFF;
        if (compact) {
            float r = Math.min(w, h) * 0.48f, p = (0.86f + 0.14f * clock.slowEnvelope) * Math.min(1.25f, gf) * eff;
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, r * 1.18f, r * 1.18f, blue, 0.62f * p);
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, r * 0.96f, r * 0.96f, violet, 0.78f * p);
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx + r * 0.14f * (float) Math.cos(tm * 1.15f), cy - r * 0.12f * (float) Math.sin(tm * 0.95f), r * 0.74f, r * 0.74f, lav, 0.58f * p);
            cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx - r * 0.18f * (float) Math.sin(tm * 1.05f), cy + r * 0.14f * (float) Math.cos(tm * 1.25f), r * 0.46f, r * 0.46f, core, 0.36f * p);
        } else {
            float ca = (dark ? 0.42f : 0.26f) * (0.72f + 0.34f * clock.slowEnvelope) * gf * eff;
            for (int k = 0; k < 4; k++) {
                float u = (k * 0.253f + 0.12f) + 0.08f * (float) Math.sin(tm * (0.65f + k * 0.19f) + k * 1.618f);
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, l + w * u, top + h * (0.5f + 0.18f * (float) Math.cos(tm * (0.78f + k * 0.14f) + k * 2.1f)), w * 0.30f, h * 0.88f, chord5[k] & 0xFFFFFF, ca * (k == 1 || k == 2 ? 1f : 0.82f));
            }
        }
        switch (style) {
            case RamblerWaveformSettings.LISTENING_PLASMA_RIPPLES -> {
                float baseR = Math.min(w, h) * (compact ? 0.46f : 0.54f), swell = 0.78f + 0.30f * Math.min(1f, env); int rings = compact ? 3 : 5;
                for (int i = 0; i < rings; i++) {
                    float p = RamblerWaveformPrimitives.positiveMod(tm * (isProc ? 0.55f : 0.42f) + i / (float) rings, 1f);
                    float a = RamblerWaveformPrimitives.smoothstep(0f, 0.16f, p) * (1f - RamblerWaveformPrimitives.smoothstep(0.32f, 1f, p)) * eff; if (a <= 0.01f) continue;
                    float sx = compact ? (-baseR * 0.22f + p * baseR * 0.48f) : (l + w * (0.14f + 0.72f * p) - cx);
                    float rx = (compact ? baseR : Math.max(baseR * 1.25f, w * 0.22f)) * (0.45f + 0.70f * p) * swell, ry = (compact ? baseR : h * 0.46f) * (0.45f + 0.65f * p) * swell;
                    int sc = (i & 1) == 0 ? blue : violet; cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx + sx, cy, rx * 0.96f, ry * 0.96f, sc, a * (compact ? 0.46f : 0.36f) * gf);
                    scratchRect.set(cx + sx - rx, cy - ry, cx + sx + rx, cy + ry); float arcA = a * (compact ? 0.54f : 0.75f), sw = (compact ? 1.25f : 2.2f) * uStr * (1.20f - 0.50f * p);
                    drawPlasmaArc(c, (compact ? 2.6f : 2.2f) * uStr * (1.20f - 0.50f * p), arcA * 0.5f, 0.65f, sc, -110f + ph * 8f, 130f);
                    drawPlasmaArc(c, sw, arcA, 0.90f, core, -110f + ph * 8f, 130f); drawPlasmaArc(c, sw, a * 0.36f, 0.70f, deep, 80f + ph * 8f, 110f);
                }
            }
            case RamblerWaveformSettings.LISTENING_PLASMA_HALO -> {
                float pulse = 0.80f + 0.24f * (float) Math.sin(tm * 2.4f) + 0.16f * Math.min(1f, env);
                if (compact) {
                    float r = Math.min(w, h) * 0.42f * RamblerWaveformPrimitives.clamp(pulse, 0.74f, 1.04f);
                    cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, r * 0.95f, r * 0.95f, violet, 0.42f * gf * eff);
                    drawCircleStroke(c, cx, cy, r, 4.2f * uStr, 0.30f * gf * eff, 0.52f, blue); drawCircleStroke(c, cx, cy, r, 1.6f * uStr, 0.56f * eff, 0.85f, lav);
                    scratchRect.set(cx - r, cy - r, cx + r, cy + r); drawPlasmaArc(c, 2.1f * uStr, 0.76f * eff, 0.94f, core, (tm * 95f) % 360f, 88f);
                    cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx + r * 0.45f * (float) Math.cos(tm * 1.65f), cy + r * 0.45f * (float) Math.sin(tm * 1.65f), r * 0.42f, r * 0.42f, core, 0.44f * eff);
                } else {
                    float ins = Math.min(h * 0.10f, 5.5f * d), rad = Math.max(4f, (h - ins * 2f) * 0.5f); scratchRect.set(l + ins, top + ins, l + w - ins, top + h - ins);
                    drawRoundHalo(c, rad, 5.8f * d, (dark ? 0.32f : 0.20f) * gf * eff, 0.52f, blue);
                    drawRoundHalo(c, rad, 2.1f * d, 0.68f * eff, 0.88f, lav); drawRoundHalo(c, rad, 1.05f * d, 0.84f * eff, 0.96f, core);
                    float bh = w * 0.28f, bcx = l + (-0.2f + 1.4f * RamblerWaveformPrimitives.positiveMod(tm * (isProc ? 0.58f : 0.36f), 1f)) * w;
                    LinearGradient beam = beamCache.get(violet, core); shaderMatrix.setScale(bh * 2f, 1f); shaderMatrix.postTranslate(bcx - bh, top); beam.setLocalMatrix(shaderMatrix);
                    shaderFillPaint.setShader(beam); shaderFillPaint.setAlpha(RamblerWaveformPrimitives.toAlphaByte(0.42f * gf * eff, 0.65f));
                    scratchRect.set(l, top, l + w, top + h); c.drawRect(scratchRect, shaderFillPaint); shaderFillPaint.setShader(null);
                }
            }
            case RamblerWaveformSettings.LISTENING_PLASMA_VORTEX -> {
                float rx = w * (compact ? 0.41f : 0.48f), ry = h * (compact ? 0.41f : 0.42f), ts = 0.72f + 0.34f * Math.min(1.1f, env);
                for (int lp = 0; lp < 3; lp++) {
                    float rot = tm * (lp == 0 ? 1.15f : (lp == 1 ? -0.92f : 1.48f)) + lp * (TAU / 3f), cR = (float) Math.cos(rot), sR = (float) Math.sin(rot), asp = 0.55f + 0.28f * (float) Math.sin(ph * 0.6f + lp * 1.3f);
                    wavePath.rewind();
                    for (int i = 0; i <= 36; i++) {
                        float a = (i / 36f) * TAU, lx = rx * (float) Math.cos(a) * ts, ly = ry * asp * (float) Math.sin(a + 0.35f * (float) Math.sin(a * 2f + ph));
                        float px = cx + (compact ? (lx * cR - ly * sR) : (lx + 0.14f * ly * cR)), py = cy + (compact ? (lx * sR + ly * cR) : (ly * 0.95f + 0.22f * ry * (float) Math.sin(a * 2f + rot)));
                        if (i == 0) wavePath.moveTo(px, py); else wavePath.lineTo(px, py);
                    }
                    wavePath.close();
                    RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, lp == 0 ? violet : (lp == 1 ? blue : lav), (dark ? 0.28f : 0.18f) * gf * eff, 0.58f, (compact ? 3.8f : 4.6f) * uStr);
                    RamblerWaveformPrimitives.drawDualStroke(c, strokePaint, wavePath, lav, core, (compact ? 0.48f : 0.62f) * eff, 0.86f, (compact ? 1.6f : 2f) * uStr, (compact ? 0.64f : 0.82f) * eff, (compact ? 0.85f : 1.05f) * uStr);
                }
            }
            case RamblerWaveformSettings.LISTENING_PLASMA_FLARE -> {
                float minD = Math.min(w, h), maxRx = compact ? minD * 0.48f : w * 0.49f, maxRy = compact ? minD * 0.48f : h * 0.48f;
                float burst = 0.72f + 0.35f * Math.min(1.1f, env) + 0.14f * (float) Math.sin(tm * 3.8f), rotOff = tm * (isProc ? 0.55f : 0.38f);
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, minD * 0.55f, minD * 0.55f, core, (dark ? 0.56f : 0.36f) * gf * eff);
                for (int i = 0; i < FLARE_RAYS; i++) {
                    float ang = rotOff + i * (TAU / FLARE_RAYS), fl = 0.52f + 0.48f * (float) Math.sin(ph * 1.4f + i * 1.73f), lm = (0.45f + 0.55f * fl) * burst;
                    float cos = (float) Math.cos(ang), sin = (float) Math.sin(ang), x0 = cx + cos * minD * 0.08f, y0 = cy + sin * minD * 0.08f, x1 = cx + cos * maxRx * lm, y1 = cy + sin * maxRy * lm;
                    RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, x0, y0, x1, y1, violet, 0.24f * fl * gf * eff, 0.48f, (compact ? 3f : 3.8f) * uStr);
                    RamblerWaveformPrimitives.drawStrokeLine(c, strokePaint, x0, y0, x1, y1, (i % 3 == 0) ? core : ((i % 3 == 1) ? lav : blue), (0.42f + 0.44f * fl) * eff, 0.94f, (compact ? 1.05f : 1.35f) * uStr);
                }
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, minD * 0.34f, minD * 0.34f, core, 0.68f * eff);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx, cy, Math.max(1.5f * uStr, minD * (compact ? 0.09f : 0.12f) + minD * 0.025f * burst), core, 0.90f * eff, 1f);
            }
            default -> {
                float ss = compact ? 0.84f : 0.96f, sx = l + w * (0.5f - ss * 0.5f), spanW = w * ss, amp = h * (isProc ? 0.22f : (0.16f + 0.24f * Math.min(1.1f, env)));
                for (int s = 0; s < 3; s++) {
                    float sign = s == 0 ? 1f : (s == 1 ? -1f : 0.72f), lp = ph * (s == 0 ? 1.10f : (s == 1 ? -0.86f : 1.42f)) + s * 1.45f;
                    wavePath.rewind();
                    for (int i = 0; i < PLASMA_POINTS; i++) {
                        float u = i / (float) (PLASMA_POINTS - 1), edge = compact ? (float) Math.sin(u * PI) : (0.35f + 0.65f * (float) Math.sin(u * PI));
                        float y = cy + sign * (0.62f * (float) Math.sin(u * TAU * (1.4f + s * 0.55f) + lp) + 0.38f * (float) Math.cos(u * TAU * 3.1f - lp * 0.74f)) * amp * edge;
                        if (i == 0) wavePath.moveTo(sx + u * spanW, y); else wavePath.lineTo(sx + u * spanW, y);
                    }
                    if (gf > 0.2f) {
                        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, s == 0 ? violet : (s == 1 ? blue : lav), (compact ? 0.30f : (dark ? 0.28f : 0.18f)) * gf * eff, 0.55f, (s == 0 ? 6.4f : 4.4f) * uStr);
                        RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, lav, (s == 0 ? (compact ? 0.48f : 0.58f) : 0.30f) * eff, 0.82f, (s == 0 ? 2.6f : 1.8f) * uStr);
                    }
                    if (s < 2) RamblerWaveformPrimitives.drawStrokePath(c, strokePaint, wavePath, core, (s == 0 ? (compact ? 0.72f : 0.92f) : 0.48f) * eff, 0.96f, (s == 0 ? 1.15f : 0.80f) * uStr);
                }
                float orbU = 0.5f + 0.34f * (float) Math.sin(tm * 1.45f);
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, sx + orbU * spanW, cy + (0.62f * (float) Math.sin(orbU * TAU * 1.4f + ph * 1.1f)) * amp, Math.min(w, h) * 0.24f, Math.min(w, h) * 0.24f, core, 0.56f * eff);
            }
        }
    }

    private void drawPlasmaArc(Canvas c, float sw, float a, float maxA, int rgb, float st, float swp) { strokePaint.setStrokeWidth(sw); strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(a, maxA) << 24) | rgb); c.drawArc(scratchRect, st, swp, false, strokePaint); }
    private void drawCircleStroke(Canvas c, float cx, float cy, float r, float sw, float a, float maxA, int rgb) { strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(a, maxA) << 24) | rgb); strokePaint.setStrokeWidth(sw); c.drawCircle(cx, cy, r, strokePaint); }
    private void drawRoundHalo(Canvas c, float rad, float sw, float a, float maxA, int rgb) { strokePaint.setColor((RamblerWaveformPrimitives.toAlphaByte(a, maxA) << 24) | rgb); strokePaint.setStrokeWidth(sw); c.drawRoundRect(scratchRect, rad, rad, strokePaint); }

    private void drawSphereRect(Canvas c, float l, float top, float w, float h, float d, boolean dark, boolean isProc,
            String style, float tm, float ph, float env, float glowScale, float eff, boolean compact) {
        float cx = l + w * 0.5f, cy = top + h * 0.5f, gf = Math.min(1.6f, Math.max(0.25f, glowScale)), minD = Math.min(w, h);
        int deep = chord5[0] & 0xFFFFFF, mid = chord5[2] & 0xFFFFFF, bright = chord5[3] & 0xFFFFFF, core = chord5[4] & 0xFFFFFF;
        if (gf > 0.01f) {
            float bgA = (dark ? 0.22f : 0.14f) * (0.72f + 0.30f * clock.slowEnvelope) * gf * eff;
            if (compact) cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, minD * 0.50f, minD * 0.50f, mid, bgA);
            else {
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, l + w * 0.18f, cy, w * 0.26f, h * 0.78f, deep, bgA * 0.75f);
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, cx, cy, w * 0.34f, h * 0.88f, mid, bgA);
                cloudCache.drawCloud(c, glowPaint, shaderMatrix, scratchRect, l + w * 0.82f, cy, w * 0.26f, h * 0.78f, deep, bgA * 0.75f);
            }
        }
        if (RamblerWaveformSettings.LISTENING_SPHERE_GYRO.equals(style)) {
            float rx = compact ? minD * 0.44f : w * 0.46f, ry = compact ? minD * 0.38f : h * 0.43f, spin = tm * (isProc ? 1.15f : (0.72f + 0.55f * env));
            float dotBase = compact ? RamblerWaveformPrimitives.clamp(minD * 0.0125f, 0.80f, 2.35f) : RamblerWaveformPrimitives.clamp(minD * 0.014f, 1f, 2.1f * d);
            for (int ring = 0; ring < 2; ring++) {
                float tilt = ring == 0 ? 0.62f : -0.62f, ryw = spin * (ring == 0 ? 1f : -0.82f) + ring * 1.15f, cR = (float) Math.cos(ryw), sR = (float) Math.sin(ryw), cT = (float) Math.cos(tilt), sT = (float) Math.sin(tilt);
                for (int i = 0; i < GYRO_RING; i++) {
                    float a = (i / (float) GYRO_RING) * TAU, ex = (float) Math.cos(a) * rx, ez = (float) Math.sin(a) * rx * 0.88f, ey = (float) Math.sin(a) * ry * 0.90f;
                    float x1 = ex * cR - ez * sR, z1 = ex * sR + ez * cR, y2 = ey * cT - z1 * sT, z2 = ey * sT + z1 * cT, d01 = RamblerWaveformPrimitives.clamp(0.5f + z2 / (Math.max(rx, 1f) * 2f), 0f, 1f);
                    RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx + x1, cy + y2, dotBase * (0.62f + 0.72f * d01), d01 > 0.68f ? core : (d01 > 0.35f ? bright : (dark ? mid : deep)), (0.26f + 0.68f * d01) * eff, 0.96f);
                }
            }
            float aa = -0.68f + 0.28f * (float) Math.sin(ph * 0.55f), cA = (float) Math.cos(aa), sA = (float) Math.sin(aa);
            for (int i = 0; i < GYRO_AXIS; i++) {
                float u = (i / (float) (GYRO_AXIS - 1)) * 2f - 1f, edge = 1f - 0.32f * Math.abs(u);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, cx + u * rx * 0.96f * cA, cy + u * ry * 0.96f * sA, dotBase * (compact ? (0.82f + 0.32f * edge) : (1.05f + 0.45f * edge)), core, (0.78f * edge + 0.18f) * eff, 0.98f);
            }
            return;
        }
        int kind = RamblerWaveformSettings.LISTENING_SPHERE_MORPH.equals(style) ? 1 : RamblerWaveformSettings.LISTENING_SPHERE_MERIDIAN.equals(style) ? 2 : RamblerWaveformSettings.LISTENING_SPHERE_SWARM.equals(style) ? 3 : 0;
        float radiusY = minD * (compact ? 0.44f : 0.45f), radiusX = (compact || kind == 0 || kind == 2) ? radiusY : (w * 0.47f);
        float yaw = tm * (isProc ? 0.95f : (0.58f + 0.65f * env)), pitch = 0.36f + 0.18f * (float) Math.sin(tm * 0.62f);
        float cosY = (float) Math.cos(yaw), sinY = (float) Math.sin(yaw), cosP = (float) Math.cos(pitch), sinP = (float) Math.sin(pitch);
        int count = kind == 2 ? MERIDIAN_COUNT : (kind == 3 ? SWARM_COUNT : FIB_COUNT);
        float dotScale = compact ? RamblerWaveformPrimitives.clamp(minD * 0.0135f, 0.85f, 2.75f) : RamblerWaveformPrimitives.clamp(minD * 0.015f, 1f, 2.2f * d);
        for (int i = 0; i < count; i++) {
            float x0, y0, z0, sb = 1f;
            if (kind == 1) {
                float th = MORPH_THETA[i], phi = MORPH_PHI[i], def = 1f + (0.14f + 0.16f * Math.min(1f, env)) * (float) Math.sin(phi * 4f + ph * 1.15f) * (float) Math.cos(th * 3f - tm * 1.7f), sp = (float) Math.sin(phi);
                x0 = sp * (float) Math.cos(th) * def; y0 = (float) Math.cos(phi) * def; z0 = sp * (float) Math.sin(th) * def; sb = 0.95f + 0.35f * (def - 1f);
            } else if (kind == 2) { x0 = MER_X[i]; y0 = MER_Y[i]; z0 = MER_Z[i]; sb = 0.92f + 0.18f * Math.min(1f, env); }
            else if (kind == 3) {
                float ang = SWARM_THETA[i] + tm * (1.25f - 0.55f * SWARM_R[i]) * (isProc ? 1.15f : (0.8f + 0.6f * env)), r = SWARM_R[i] * (0.90f + 0.16f * (float) Math.sin(ph * 0.9f + i * 0.37f)), cp = (float) Math.cos(SWARM_PHI[i]);
                x0 = r * cp * (float) Math.cos(ang); y0 = r * (float) Math.sin(SWARM_PHI[i]) + 0.08f * (float) Math.sin(ang * 2f + ph); z0 = r * cp * (float) Math.sin(ang); sb = SWARM_SIZE[i];
            } else { float br = 1f + (0.04f + 0.14f * Math.min(1f, env)) * (float) Math.sin(FIB_Y[i] * 3.2f + ph * 1.1f); x0 = FIB_X[i] * br; y0 = FIB_Y[i] * br; z0 = FIB_Z[i] * br; }
            float rx0 = x0 * cosY + z0 * sinY, rz0 = -x0 * sinY + z0 * cosY, ry = y0 * cosP - rz0 * sinP, rz = y0 * sinP + rz0 * cosP, persp = 1.95f / (2.60f - rz * 0.62f);
            projX[i] = cx + rx0 * radiusX * persp; projY[i] = cy + ry * radiusY * persp; projZ[i] = rz;
            float d01 = RamblerWaveformPrimitives.clamp((rz + 1.05f) * 0.48f, 0f, 1f);
            projR[i] = Math.max(0.70f, (0.48f + 0.86f * d01) * sb * dotScale); projAlpha[i] = (0.20f + 0.78f * d01 * d01) * eff;
        }
        if (!compact && (kind == 0 || kind == 2)) {
            float ampY = minD * (0.28f + 0.14f * Math.min(1f, env));
            for (int i = 0; i < 38; i++) {
                float u = (i + 0.5f) / 38f, x = l + u * w, angle = u * TAU * 2.5f + tm * 1.55f, y = cy + (float) Math.cos(angle) * ampY * (0.55f + 0.45f * (float) Math.sin(u * PI + ph * 0.5f)), d01 = ((float) Math.sin(angle) + 1f) * 0.5f;
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, x, y, (0.75f + 1.05f * d01) * d, d01 > 0.65f ? core : (d01 > 0.35f ? bright : mid), (0.22f + 0.68f * d01) * eff, 0.95f);
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, x, cy - (y - cy) * 0.85f, (0.65f + 0.85f * (1f - d01)) * d, deep, (0.18f + 0.44f * (1f - d01)) * eff, 0.80f);
            }
        }
        for (int pass = 0; pass < 2; pass++) {
            boolean front = pass == 1;
            for (int i = 0; i < count; i++) if ((projZ[i] >= 0f) == front)
                RamblerWaveformPrimitives.drawFillCircle(c, fillPaint, projX[i], projY[i], projR[i], front ? (projZ[i] > 0.50f ? core : bright) : (dark ? mid : deep), projAlpha[i], 0.98f);
        }
    }
}
