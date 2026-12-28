package org.ungoogled.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;

/**
 * Pure Canvas renderer for the compact Navigation turn preview card plus native lane guidance pill.
 * Uses pre-allocated Paint/RectF/Path/buffer instances and avoids View.setShadowLayer for hardware acceleration.
 */
final class TurnPreviewRenderer {
    private static final String TAG = "UA-TURN-RND";
    static final int CARD_BG_DAY = 0xFF005A4E;
    static final int CARD_DARK_DAY = 0xFF004239;
    static final int CARD_BORDER_DAY = 0x24FFFFFF;

    static final int CARD_BG_NIGHT = 0xFF004D43;
    static final int CARD_DARK_NIGHT = 0xFF00362F;
    static final int CARD_BORDER_NIGHT = 0x29FFFFFF;

    static final int WHITE = 0xFFFFFFFF;
    private static final int RING_FAINT = 0x47FFFFFF;
    private static final int DIM_BRANCH = 0x52FFFFFF;
    private static final int SECONDARY_STROKE = 0x7AFFFFFF;
    private static final int SECONDARY_ARROW = 0xE6FFFFFF;
    private static final int RB_CENTER_FILL = 0x38000000;
    static final int SHADOW = 0x38000000;

    private float density;
    private float textDensity;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    final Typeface boldFace = Typeface.create("sans-serif", Typeface.BOLD);

    private final RectF cardRect = new RectF();
    private final RectF shadowRect = new RectF();
    private final RectF laneRect = new RectF();
    private final RectF activeRect = new RectF();
    private final RectF ovalRect = new RectF();
    private final Path clipPath = new Path();
    private final Path polyPath = new Path();
    private final Path iconPath = new Path();
    private final Path arrowPath = new Path();

    private final float[] arrowVerts = new float[8];
    // [ax, ay, cx, cy, startDeg, sweepDeg, d, r] reused by appendFilletArc.
    private final float[] filletBuf = new float[8];

    TurnPreviewRenderer(float density, float scaledDensity) {
        updateMetrics(density, scaledDensity);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        fillPaint.setStyle(Paint.Style.FILL);
    }

    void updateMetrics(float density, float scaledDensity) {
        this.density = density > 0f ? density : 1f;
        float sd = scaledDensity > 0f ? scaledDensity : this.density;
        this.textDensity = Math.min(sd, this.density * 1.15f);
    }

    static float computeSafeTurnShiftX(float minRelX, float maxRelX, float halfBoxW) {
        float pad = Math.max(0f, halfBoxW * 0.08f);
        float limit = Math.max(1f, halfBoxW - pad);
        if (maxRelX > limit && minRelX > -limit) {
            return -Math.min(maxRelX - limit, minRelX + limit);
        }
        if (minRelX < -limit && maxRelX < limit) {
            return Math.min(-limit - minRelX, limit - maxRelX);
        }
        return 0f;
    }

    private float dp(float v) {
        return v * density;
    }

    private float sp(float v) {
        return v * textDensity;
    }

    void draw(
            Canvas canvas,
            TurnPreviewData data,
            Rect anchor,
            int overlayW,
            int overlayH,
            boolean showNextPill,
            View laneView,
            boolean night,
            boolean rtl) {
        float s = computeLayout(data, anchor, overlayW, overlayH, showNextPill, laneView, rtl,
                cardRect, activeRect, laneRect);
        if (s <= 0f) return;

        int cardBg = night ? CARD_BG_NIGHT : CARD_BG_DAY;
        int cardDark = night ? CARD_DARK_NIGHT : CARD_DARK_DAY;
        int cardBorder = night ? CARD_BORDER_NIGHT : CARD_BORDER_DAY;

        drawCard(canvas, data, cardRect, activeRect, s, rtl, cardBg, cardDark, cardBorder);

        if (!laneRect.isEmpty() && laneView != null) {
            drawLaneStrip(canvas, laneView, laneRect, s, cardDark, cardBorder);
        }
    }

    float computeLayout(TurnPreviewData data, Rect anchor, int overlayW, int overlayH,
                        boolean showNextPill, View laneView, boolean rtl,
                        RectF outCard, RectF outPill, RectF outLane) {
        outCard.setEmpty();
        outPill.setEmpty();
        outLane.setEmpty();
        if (data == null || data.stepCount == 0 || anchor == null || anchor.width() <= 0
                || overlayW <= 0 || overlayH <= 0) {
            return 0f;
        }

        float densityF = density > 0f ? density : 1f;
        float availHDp = Math.max(1f, (overlayH - anchor.top) / densityF);
        float cardScale = clamp(availHDp / 480f, 0.72f, 1.0f);
        float margin = dp(8f);
        float leftBound;
        float rightBound;
        float maxAvailW;
        if (rtl) {
            rightBound = Math.min(overlayW - margin, anchor.right);
            maxAvailW = rightBound - margin;
            leftBound = margin;
        } else {
            leftBound = Math.max(margin, anchor.left);
            rightBound = leftBound;
            maxAvailW = overlayW - leftBound - margin;
        }
        if (maxAvailW < dp(64f)) return 0f;

        float targetW = (overlayW > overlayH) ? Math.min(anchor.width(), dp(380f)) : anchor.width();
        float fullCardW = clamp(targetW, Math.min(anchor.width(), maxAvailW), maxAvailW);
        float cardW = Math.min(fullCardW, dp(120f) * cardScale);
        if (cardW <= 0f) return 0f;
        float cardH = cardW * (136f / 120f);
        float effectiveScale = cardW / dp(120f);
        float cardLeft = rtl
                ? clamp(rightBound - cardW, margin, Math.max(margin, overlayW - cardW - margin))
                : leftBound;
        float top = anchor.top;
        outCard.set(cardLeft, top, cardLeft + cardW, top + cardH);
        float bottom = outCard.bottom;

        if (showNextPill && data.stepCount >= 2) {
            float pillW = cardW;
            float pillH = dp(34f) * effectiveScale;
            float pillTop = bottom + dp(5f) * effectiveScale;
            float pillLeft = rtl ? (outCard.right - pillW) : cardLeft;
            outPill.set(pillLeft, pillTop, pillLeft + pillW, pillTop + pillH);
            bottom = outPill.bottom;
        }

        if (laneView != null && laneView.getWidth() > 0 && laneView.getHeight() > 0) {
            float maxLaneW = Math.min(fullCardW, maxAvailW);
            if (maxLaneW > dp(16f)) {
                float laneScale = effectiveScale;
                float lw = laneView.getWidth() * laneScale;
                float lh = laneView.getHeight() * laneScale;
                float laneW = clamp(lw + dp(16f) * laneScale,
                        Math.min(cardW, maxLaneW), maxLaneW);
                float laneTop = bottom + dp(4f) * effectiveScale;
                float laneLeft = rtl
                        ? clamp(outCard.right - laneW, margin,
                                Math.max(margin, overlayW - laneW - margin))
                        : clamp(cardLeft, margin,
                                Math.max(margin, overlayW - laneW - margin));
                outLane.set(laneLeft, laneTop, laneLeft + laneW, laneTop + lh);
            }
        }
        return effectiveScale;
    }

    void drawCardSurface(Canvas canvas, RectF rect, float rx, int bgColor, int borderColor) {
        shadowRect.set(rect.left, rect.top + dp(2f), rect.right, rect.bottom + dp(2f));
        fillPaint.setColor(SHADOW);
        canvas.drawRoundRect(shadowRect, rx, rx, fillPaint);

        fillPaint.setColor(bgColor);
        canvas.drawRoundRect(rect, rx, rx, fillPaint);

        if (borderColor != 0) {
            strokePaint.setColor(borderColor);
            strokePaint.setStrokeWidth(dp(1f));
            canvas.drawRoundRect(rect, rx, rx, strokePaint);
        }
    }

    private void drawCard(
            Canvas canvas,
            TurnPreviewData data,
            RectF card,
            RectF pill,
            float s,
            boolean rtl,
            int cardBg,
            int cardDark,
            int cardBorder) {
        float left = card.left;
        float top = card.top;
        float w = card.width();
        float rx = dp(18f) * s;
        drawCardSurface(canvas, card, rx, cardBg, 0);

        int save = canvas.save();
        clipPath.reset();
        clipPath.addRoundRect(card, rx, rx, Path.Direction.CW);
        canvas.clipPath(clipPath);
        try {
            drawJunction(canvas, data,
                    left + dp(6f) * s, top + dp(6f) * s,
                    w - dp(12f) * s, dp(98f) * s,
                    s);

            TurnPreviewData.StepInfo s0 = data.steps[0];
            drawFittedCenteredText(canvas, s0.distText, left + w * 0.5f, top + dp(119f) * s, w - dp(16f) * s,
                    sp(24f) * s, sp(14f) * s, WHITE, boldFace);
        } finally {
            canvas.restoreToCount(save);
        }

        if (cardBorder != 0) {
            strokePaint.setColor(cardBorder);
            strokePaint.setStrokeWidth(dp(1f));
            canvas.drawRoundRect(card, rx, rx, strokePaint);
        }

        if (data.stepCount >= 2 && !pill.isEmpty()) {
            drawNextPill(canvas, data.steps[1], pill, s, rtl, cardDark, cardBorder);
        }
    }

    void drawNextPill(
            Canvas canvas,
            TurnPreviewData.StepInfo s1,
            RectF pill,
            float s,
            boolean rtl,
            int cardDark,
            int cardBorder) {
        if (s1 == null || pill == null || pill.isEmpty()) return;
        float pillTop = pill.top;
        float pillW = pill.width();
        float pillH = pill.height();
        float pillRx = dp(11f) * s;
        drawCardSurface(canvas, pill, pillRx, cardDark, cardBorder);

        float iconSize = dp(22f) * s;
        float iconPad = dp(10f) * s;
        float iconY = pillTop + (pillH - iconSize) * 0.5f;
        if (rtl) {
            float iconX = pill.right - iconPad - iconSize;
            drawManeuverIcon(canvas, s1, iconX, iconY, iconSize, WHITE, 0.95f);
            float textRight = iconX - dp(6f) * s;
            float availW = Math.max(dp(24f) * s, textRight - (pill.left + dp(8f) * s));
            drawFittedRightText(canvas, s1.distText, textRight, pill.centerY(), availW,
                    sp(15f) * s, sp(11.5f) * s, WHITE, boldFace);
        } else {
            float iconX = pill.left + iconPad;
            drawManeuverIcon(canvas, s1, iconX, iconY, iconSize, WHITE, 0.95f);
            float s1TextX = pill.left + dp(38f) * s;
            drawFittedLeftText(canvas, s1.distText, s1TextX, pill.centerY(),
                    Math.max(dp(24f) * s, pill.right - s1TextX - dp(8f) * s),
                    sp(15f) * s, sp(11.5f) * s, WHITE, boldFace);
        }
    }

    void drawLaneStrip(
            Canvas canvas,
            View laneView,
            RectF rect,
            float effectiveScale,
            int cardDark,
            int cardBorder) {
        int lw = laneView.getWidth();
        int lh = laneView.getHeight();
        if (lw <= 0 || lh <= 0 || rect.isEmpty()) return;
        drawCardSurface(canvas, rect, dp(12f) * effectiveScale, cardDark, cardBorder);

        clipPath.reset();
        clipPath.addRoundRect(rect, dp(12f) * effectiveScale, dp(12f) * effectiveScale, Path.Direction.CW);

        int prevDensity = canvas.getDensity();
        int save = canvas.save();
        try {
            canvas.clipPath(clipPath);
            float scale = Math.min(effectiveScale, rect.width() / lw);
            if (scale <= 0f || !Float.isFinite(scale)) scale = effectiveScale;
            float dx = rect.left + (rect.width() - lw * scale) * 0.5f;
            float dy = rect.top + (rect.height() - lh * scale) * 0.5f;
            canvas.translate(dx, dy);
            canvas.scale(scale, scale);
            laneView.draw(canvas);
        } catch (RuntimeException e) {
            Log.w(TAG, "Lane view draw failed", e);
        } finally {
            canvas.restoreToCount(save);
            canvas.setDensity(prevDensity);
        }
    }

    private void drawJunction(
            Canvas canvas,
            TurnPreviewData data,
            float x,
            float y,
            float w,
            float h,
            float s) {
        if (w <= dp(4f) || h <= dp(4f)) return;

        float baseSw = Math.max(4.5f, Math.round(76f * s * 0.10f * 2f) / 2f) * density;
        if (data.isRoundabout) {
            drawRoundaboutFixedB(canvas, x, y, w, h, data.roundaboutSweepDeg,
                    data.isRoundaboutUturn, data.leftHandTraffic, data.roundaboutExit,
                    baseSw, s, false, WHITE);
            return;
        }

        TurnPreviewData.StepInfo s0 = data.steps[0];
        int m0 = s0.maneuver;
        if (TurnPreviewData.isDestination(m0)) {
            drawDestinationOptical(canvas, m0, x, y, w, h, dp(5f) * s, baseSw);
            return;
        }
        if (m0 == TurnPreviewData.M_UTURN_LEFT || m0 == TurnPreviewData.M_UTURN_RIGHT) {
            drawUturnFixed(canvas, x + w * 0.5f, y + h * 0.5f, dp(43.5f) * s, baseSw,
                    m0 == TurnPreviewData.M_UTURN_LEFT);
            return;
        }
        if (data.allowDimBranch
                && (m0 == TurnPreviewData.M_MERGE_LEFT || m0 == TurnPreviewData.M_MERGE_RIGHT)) {
            drawMergeFixedB(canvas, x, y, w, h, m0 == TurnPreviewData.M_MERGE_LEFT,
                    s0.turnDeg, baseSw, s, false, WHITE, DIM_BRANCH);
            return;
        }
        if (m0 == TurnPreviewData.M_MERGE) {
            drawSymmetricMergeFixedB(canvas, x, y, w, h, baseSw, s, false, WHITE);
            return;
        }
        if (data.allowDimBranch
                && (m0 == TurnPreviewData.M_FORK_LEFT || m0 == TurnPreviewData.M_FORK_RIGHT)) {
            drawTurnFixedB(canvas, x, y, w, h, s0.turnDeg, baseSw, s, false,
                    true, forkDimDeg(s0.turnDeg), 0.78f, WHITE, DIM_BRANCH);
            return;
        }
        if (data.allowDimBranch
                && (m0 == TurnPreviewData.M_OFF_RAMP_LEFT || m0 == TurnPreviewData.M_OFF_RAMP_RIGHT)) {
            drawTurnFixedB(canvas, x, y, w, h, s0.turnDeg, baseSw, s, false,
                    true, offRampDimDeg(s0.turnDeg), 0.75f, WHITE, DIM_BRANCH);
            return;
        }
        if (data.hasChainStep && data.stepCount >= 2 && data.steps[1] != null) {
            drawChainFixedB(canvas, x, y, w, h, s0.turnDeg, data.steps[1].turnDeg,
                    data.steps[1].distMeters, baseSw, s);
            return;
        }
        if (m0 == TurnPreviewData.M_STRAIGHT || m0 == TurnPreviewData.M_DEPART
                || Math.abs(s0.turnDeg) < 1e-3f) {
            drawStraightFixedB(canvas, x, y, w, h, baseSw, s, false, WHITE);
            return;
        }
        drawTurnFixedB(canvas, x, y, w, h, s0.turnDeg, baseSw, s, false,
                false, 0f, 0f, WHITE, DIM_BRANCH);
    }

    private static float forkDimDeg(float turnDeg) {
        float th = Math.abs(turnDeg);
        float d = turnDeg < 0f ? -1f : 1f;
        return th <= 90f ? -d * 35f : 0f;
    }

    private static float offRampDimDeg(float turnDeg) {
        float th = Math.abs(turnDeg);
        float d = turnDeg < 0f ? -1f : 1f;
        return -d * Math.max(0f, 18f - th) * 0.75f;
    }

    private void drawTurnFixedB(
            Canvas canvas,
            float x,
            float y,
            float w,
            float h,
            float turnDegSigned,
            float baseSw,
            float s,
            boolean isPill,
            boolean hasDim,
            float dimDegSigned,
            float dimWidthFrac,
            int mainColor,
            int dimColor) {
        float thetaDeg = Math.abs(turnDegSigned);
        if (thetaDeg < 1e-3f) {
            drawStraightFixedB(canvas, x, y, w, h, baseSw, s, isPill, mainColor);
            return;
        }
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        float arm = isPill ? dp(8.6f) * s : dp(43.5f) * s;
        float dir = turnDegSigned < 0f ? -1f : 1f;
        double theta = Math.toRadians(thetaDeg);
        float interior = 180f - thetaDeg;
        float t = clamp((60f - interior) / 50f, 0f, 1f);
        float sw = baseSw * (1f - 0.30f * t);
        float halfS = sw * 0.5f;
        float alen = sw * (isPill ? 1.90f : (1.85f - 0.14f * t));
        float ahw = sw * (isPill ? 1.32f : (1.28f - 0.12f * t));
        float cosT = (float) Math.cos(theta);
        float sinT = (float) Math.sin(theta);
        float r = Math.max(baseSw * 0.36f, baseSw * 1.35f * (1f - 0.74f * t));
        if (thetaDeg <= 100f) {
            r = Math.min(r, arm * 0.24f);
        }

        float bx = 0f, by = 0f, ux = 0f, uy = 0f, tx = 0f, ty = 0f;
        for (int it = 0; it < 4; it++) {
            bx = dir * r * (1f - cosT);
            by = -r * sinT;
            ux = dir * sinT;
            uy = -cosT;
            float leg = Math.max(alen * 1.15f,
                    (float) Math.sqrt(Math.max(0f, arm * arm - bx * bx)) - r * sinT);
            tx = bx + leg * ux;
            ty = by + leg * uy;
            if (thetaDeg > 100f) {
                computeArrowVertices(bx, by, tx, ty, alen, ahw);
                float wg = Math.min(dir * arrowVerts[2], dir * arrowVerts[6]) - halfS;
                if (wg < sw * 0.38f) {
                    r += (sw * 0.38f - wg) / Math.max(0.05f, 1f - cosT);
                    continue;
                }
            }
            break;
        }

        if (!isPill && thetaDeg > 110f) {
            computeArrowVertices(bx, by, tx, ty, alen, ahw);
            float farX = dir * 2f * r;
            float minRelX = Math.min(-halfS,
                    Math.min(Math.min(0f, farX - halfS),
                            Math.min(arrowVerts[0], Math.min(arrowVerts[2], arrowVerts[6]))));
            float maxRelX = Math.max(halfS,
                    Math.max(Math.max(0f, farX + halfS),
                            Math.max(arrowVerts[0], Math.max(arrowVerts[2], arrowVerts[6]))));
            cx += computeSafeTurnShiftX(minRelX, maxRelX, w * 0.5f);
        }

        if (hasDim) {
            double dr = Math.toRadians(dimDegSigned);
            float dimPx = arm * 0.86f;
            strokePaint.setColor(dimColor);
            strokePaint.setStrokeWidth(sw * dimWidthFrac);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            canvas.drawLine(cx, cy, cx + (float) Math.sin(dr) * dimPx,
                    cy - (float) Math.cos(dr) * dimPx, strokePaint);
        }

        float ccX = cx + dir * r;
        float entryY = cy + arm;
        float trim = alen * 0.72f;
        ovalRect.set(ccX - r, cy - r, ccX + r, cy + r);
        polyPath.reset();
        polyPath.moveTo(cx, entryY);
        polyPath.lineTo(cx, cy);
        polyPath.arcTo(ovalRect, dir > 0f ? 180f : 0f, dir * thetaDeg, false);
        polyPath.lineTo(cx + tx - ux * trim, cy + ty - uy * trim);
        strokePaint.setColor(mainColor);
        strokePaint.setStrokeWidth(sw);
        strokePaint.setStrokeCap(Paint.Cap.BUTT);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(polyPath, strokePaint);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setColor(mainColor);
        canvas.drawCircle(cx, entryY, halfS, fillPaint);
        drawCrispArrowPolygon(canvas, cx + bx, cy + by, cx + tx, cy + ty, alen, ahw, mainColor);
    }

    private void drawStraightFixedB(
            Canvas canvas,
            float x,
            float y,
            float w,
            float h,
            float baseSw,
            float s,
            boolean isPill,
            int mainColor) {
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        float arm = isPill ? dp(8.6f) * s : dp(43.5f) * s;
        float sw = baseSw;
        float halfS = sw * 0.5f;
        float alen = sw * (isPill ? 1.90f : 1.85f);
        float ahw = sw * (isPill ? 1.32f : 1.28f);
        float trim = alen * 0.72f;

        strokePaint.setColor(mainColor);
        strokePaint.setStrokeWidth(sw);
        strokePaint.setStrokeCap(Paint.Cap.BUTT);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawLine(cx, cy + arm, cx, cy - arm + trim, strokePaint);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setColor(mainColor);
        canvas.drawCircle(cx, cy + arm, halfS, fillPaint);
        drawCrispArrowPolygon(canvas, cx, cy - arm + alen, cx, cy - arm, alen, ahw, mainColor);
    }

    private void drawMergeFixedB(
            Canvas canvas,
            float x,
            float y,
            float w,
            float h,
            boolean mergeLeft,
            float turnDegSigned,
            float baseSw,
            float s,
            boolean isPill,
            int mainColor,
            int dimColor) {
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        float arm = isPill ? dp(8.6f) * s : dp(43.5f) * s;
        float thetaDeg = clamp(Math.abs(turnDegSigned),
                TurnPreviewData.MIN_TURN_DEFLECTION_DEG,
                TurnPreviewData.MAX_MERGE_DEFLECTION_DEG);
        double theta = Math.toRadians(thetaDeg);
        float inDir = mergeLeft ? 1f : -1f;
        float t = clamp((thetaDeg - 120f) / 50f, 0f, 1f);
        float sw = baseSw * (1f - 0.30f * t);
        float halfS = sw * 0.5f;
        float alen = sw * (isPill ? 1.90f : (1.85f - 0.14f * t));
        float ahw = sw * (isPill ? 1.32f : (1.28f - 0.12f * t));
        float cosT = (float) Math.cos(theta);
        float sinT = (float) Math.sin(theta);
        float r = Math.max(baseSw * 0.36f, baseSw * 1.35f * (1f - 0.74f * t));
        if (thetaDeg > 100f) {
            r = Math.max(r, (sw + sw * 0.55f) / Math.max(0.02f, 1f - cosT));
        } else {
            r = Math.min(r, arm * 0.24f);
        }

        float t2x = inDir * r * (1f - cosT);
        float t2y = r * sinT;
        float leg = Math.max(sw * 1.4f,
                (float) Math.sqrt(Math.max(0f, arm * arm - t2x * t2x)) - r * sinT);
        float farX = cx + t2x + inDir * sinT * leg;
        float farY = cy + t2y + cosT * leg;
        float tipY = cy - arm;

        double dimRad = Math.toRadians(-inDir * Math.max(0f, 18f - thetaDeg) * 0.6f);
        float dimPx = arm * 0.88f;
        strokePaint.setColor(dimColor);
        strokePaint.setStrokeWidth(sw * 0.78f);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawLine(cx, cy, cx + (float) Math.sin(dimRad) * dimPx,
                cy + (float) Math.cos(dimRad) * dimPx, strokePaint);

        float ccX = cx + inDir * r;
        float trim = alen * 0.72f;
        ovalRect.set(ccX - r, cy - r, ccX + r, cy + r);
        polyPath.reset();
        polyPath.moveTo(farX, farY);
        polyPath.lineTo(cx + t2x, cy + t2y);
        polyPath.arcTo(ovalRect, inDir > 0f ? (180f - thetaDeg) : thetaDeg, inDir * thetaDeg, false);
        polyPath.lineTo(cx, tipY + trim);
        strokePaint.setColor(mainColor);
        strokePaint.setStrokeWidth(sw);
        strokePaint.setStrokeCap(Paint.Cap.BUTT);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(polyPath, strokePaint);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setColor(mainColor);
        canvas.drawCircle(farX, farY, halfS, fillPaint);
        drawCrispArrowPolygon(canvas, cx, tipY + alen, cx, tipY, alen, ahw, mainColor);
    }

    private void drawSymmetricMergeFixedB(
            Canvas canvas,
            float x,
            float y,
            float w,
            float h,
            float baseSw,
            float s,
            boolean isPill,
            int mainColor) {
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        float arm = isPill ? dp(8.6f) * s : dp(43.5f) * s;
        float sw = baseSw;
        float halfS = sw * 0.5f;
        float alen = sw * (isPill ? 1.90f : 1.85f);
        float ahw = sw * (isPill ? 1.32f : 1.28f);
        float entryY = cy + arm;
        float tipY = cy - arm;
        float trim = alen * 0.72f;
        float mergeY = cy - arm * 0.08f;
        float legSpread = arm * 0.56f;

        polyPath.reset();
        polyPath.moveTo(cx - legSpread, entryY);
        polyPath.cubicTo(cx - legSpread, cy + arm * 0.36f, cx, cy + arm * 0.28f, cx, mergeY);
        polyPath.lineTo(cx, tipY + trim);
        polyPath.moveTo(cx + legSpread, entryY);
        polyPath.cubicTo(cx + legSpread, cy + arm * 0.36f, cx, cy + arm * 0.28f, cx, mergeY);
        polyPath.lineTo(cx, tipY + trim);
        strokePaint.setColor(mainColor);
        strokePaint.setStrokeWidth(sw);
        strokePaint.setStrokeCap(Paint.Cap.BUTT);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(polyPath, strokePaint);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setColor(mainColor);
        canvas.drawCircle(cx - legSpread, entryY, halfS, fillPaint);
        canvas.drawCircle(cx + legSpread, entryY, halfS, fillPaint);
        drawCrispArrowPolygon(canvas, cx, tipY + alen, cx, tipY, alen, ahw, mainColor);
    }

    private void drawUturnFixed(
            Canvas canvas,
            float cx,
            float cy,
            float arm,
            float baseSw,
            boolean left) {
        float dir = left ? -1f : 1f;
        float sw = baseSw;
        float halfS = sw * 0.5f;
        float alen = sw * 1.85f;
        float ahw = sw * 1.30f;
        float archR = Math.max(sw * 1.45f, arm * 0.44f);
        float inX = cx - dir * archR;
        float outX = cx + dir * archR;
        float topArchY = cy - arm + halfS + archR;
        float entryY = cy + arm;
        float tipY = cy + arm;
        float lineEndY = Math.max(topArchY, tipY - alen * 0.72f);

        ovalRect.set(cx - archR, topArchY - archR, cx + archR, topArchY + archR);
        polyPath.reset();
        polyPath.moveTo(inX, entryY);
        polyPath.lineTo(inX, topArchY);
        polyPath.arcTo(ovalRect, left ? 0f : 180f, left ? -180f : 180f, false);
        polyPath.lineTo(outX, lineEndY);
        strokePaint.setColor(WHITE);
        strokePaint.setStrokeWidth(sw);
        strokePaint.setStrokeCap(Paint.Cap.BUTT);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(polyPath, strokePaint);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setColor(WHITE);
        canvas.drawCircle(inX, entryY, halfS, fillPaint);
        drawCrispArrowPolygon(canvas, outX, topArchY, outX, tipY, alen, ahw, WHITE);
    }

    private void drawChainFixedB(
            Canvas canvas,
            float x,
            float y,
            float w,
            float h,
            float t0,
            float t1,
            int dist1Meters,
            float baseSw,
            float s) {
        if (dist1Meters > 120 || Math.abs(t0) > 150f || Math.abs(t1) > 150f) {
            drawTurnFixedB(canvas, x, y, w, h, t0, baseSw, s, false,
                    false, 0f, 0f, WHITE, DIM_BRANCH);
            return;
        }
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        float arm = dp(43.5f) * s;
        float minInterior = Math.min(180f - Math.abs(t0), 180f - Math.abs(t1));
        float t = clamp((60f - minInterior) / 50f, 0f, 1f);
        float sw = baseSw * (1f - 0.30f * t);
        float halfS = sw * 0.5f;
        float alen = sw * (1.85f - 0.14f * t);
        float ahw = sw * (1.28f - 0.12f * t);
        double r0 = Math.toRadians(t0);
        double r1Tot = Math.toRadians(t0 + t1);
        float u0x = (float) Math.sin(r0);
        float u0y = (float) -Math.cos(r0);
        float u1x = (float) Math.sin(r1Tot);
        float u1y = (float) -Math.cos(r1Tot);
        float seg1Base = dp(30f) * s * (0.85f + 0.30f * (clamp(dist1Meters, 0f, 120f) / 120f));
        float seg2Base = dp(28f) * s;
        float p0y = cy + arm;
        float xMax = x + w;
        float yMax = y + h;

        float lo = 0.35f;
        float hi = 1.0f;
        for (int i = 0; i < 20; i++) {
            float mid = (lo + hi) * 0.5f;
            if (chainFits(cx, p0y, cx, cy, u0x, u0y, u1x, u1y,
                    seg1Base * mid, seg2Base * mid, sw, alen, ahw, x, y, xMax, yMax)) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        float seg1 = seg1Base * lo;
        float seg2 = seg2Base * lo;
        if (!chainFits(cx, p0y, cx, cy, u0x, u0y, u1x, u1y,
                seg1, seg2, sw, alen, ahw, x, y, xMax, yMax)) {
            drawTurnFixedB(canvas, x, y, w, h, t0, baseSw, s, false,
                    false, 0f, 0f, WHITE, DIM_BRANCH);
            return;
        }

        float p2x = cx + u0x * seg1;
        float p2y = cy + u0y * seg1;
        float p3x = p2x + u1x * seg2;
        float p3y = p2y + u1y * seg2;
        float rBase = Math.max(baseSw * 0.36f, baseSw * 1.35f * (1f - 0.74f * t));
        float trim = Math.min(alen * 0.72f, seg2 * 0.85f);
        float r1 = Math.max(dp(0.1f), capFilletRadius(rBase, arm, seg1, Math.abs(t0)));
        float r2 = Math.max(dp(0.1f), capFilletRadius(rBase, seg1, Math.max(dp(0.5f), seg2 - trim), Math.abs(t1)));

        polyPath.reset();
        polyPath.moveTo(cx, p0y);
        appendFilletArc(polyPath, cx, p0y, cx, cy, p2x, p2y, r1);
        float d2 = appendFilletArc(polyPath, cx, cy, p2x, p2y, p3x, p3y, r2);
        polyPath.lineTo(p3x - u1x * trim, p3y - u1y * trim);
        strokePaint.setColor(SECONDARY_STROKE);
        strokePaint.setStrokeWidth(sw);
        strokePaint.setStrokeCap(Paint.Cap.BUTT);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawPath(polyPath, strokePaint);

        polyPath.reset();
        polyPath.moveTo(cx, p0y);
        appendFilletArc(polyPath, cx, p0y, cx, cy, p2x, p2y, r1);
        polyPath.lineTo(p2x - u0x * d2, p2y - u0y * d2);
        strokePaint.setColor(WHITE);
        canvas.drawPath(polyPath, strokePaint);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);

        fillPaint.setColor(WHITE);
        canvas.drawCircle(cx, p0y, halfS, fillPaint);
        drawCrispArrowPolygon(canvas, p2x, p2y, p3x, p3y, alen, ahw, SECONDARY_ARROW);
    }

    private boolean chainFits(
            float p0x,
            float p0y,
            float p1x,
            float p1y,
            float u0x,
            float u0y,
            float u1x,
            float u1y,
            float seg1,
            float seg2,
            float sw,
            float alen,
            float ahw,
            float x,
            float y,
            float xMax,
            float yMax) {
        if (seg1 < sw * 1.4f || seg2 < alen * 1.25f) return false;
        float p2x = p1x + u0x * seg1;
        float p2y = p1y + u0y * seg1;
        float p3x = p2x + u1x * seg2;
        float p3y = p2y + u1y * seg2;
        if (TurnPreviewData.segmentsIntersect(p0x, p0y, p1x, p1y, p2x, p2y, p3x, p3y)) return false;
        if (TurnPreviewData.distPointToSegment(p3x, p3y, p0x, p0y, p1x, p1y) < sw * 1.8f) return false;
        if (!inBox(p0x, p0y, x, y, xMax, yMax) || !inBox(p1x, p1y, x, y, xMax, yMax)
                || !inBox(p2x, p2y, x, y, xMax, yMax) || !inBox(p3x, p3y, x, y, xMax, yMax)) {
            return false;
        }
        computeArrowVertices(p2x, p2y, p3x, p3y, alen, ahw);
        return inBox(arrowVerts[0], arrowVerts[1], x, y, xMax, yMax)
                && inBox(arrowVerts[2], arrowVerts[3], x, y, xMax, yMax)
                && inBox(arrowVerts[4], arrowVerts[5], x, y, xMax, yMax)
                && inBox(arrowVerts[6], arrowVerts[7], x, y, xMax, yMax);
    }

    private static boolean inBox(float px, float py, float x, float y, float xMax, float yMax) {
        return px >= x && px <= xMax && py >= y && py <= yMax;
    }

    private static float capFilletRadius(float rBase, float lPrev, float lNext, float thDeg) {
        float halfTan = Math.max(0.05f, (float) Math.tan(Math.toRadians(Math.max(6f, thDeg) * 0.5f)));
        return Math.min(rBase, (0.45f * Math.min(lPrev, lNext)) / halfTan);
    }

    // Android Path lacks HTML Canvas's 5-arg arcTo(x1, y1, x2, y2, r); returns tangent pullback d.
    private float appendFilletArc(
            Path path,
            float x0,
            float y0,
            float x1,
            float y1,
            float x2,
            float y2,
            float radius) {
        if (!computeFilletArc(x0, y0, x1, y1, x2, y2, radius, filletBuf)) {
            path.lineTo(x1, y1);
            return 0f;
        }
        float ccX = filletBuf[2];
        float ccY = filletBuf[3];
        float r = filletBuf[7];
        ovalRect.set(ccX - r, ccY - r, ccX + r, ccY + r);
        path.lineTo(filletBuf[0], filletBuf[1]);
        path.arcTo(ovalRect, filletBuf[4], filletBuf[5], false);
        return filletBuf[6];
    }

    static boolean computeFilletArc(
            float x0,
            float y0,
            float x1,
            float y1,
            float x2,
            float y2,
            float radius,
            float[] out) {
        float l1 = (float) Math.hypot(x1 - x0, y1 - y0);
        float l2 = (float) Math.hypot(x2 - x1, y2 - y1);
        if (l1 < 1e-4f || l2 < 1e-4f || radius < 1e-3f) return false;
        float inX = (x1 - x0) / l1;
        float inY = (y1 - y0) / l1;
        float outX = (x2 - x1) / l2;
        float outY = (y2 - y1) / l2;
        float cross = inX * outY - inY * outX;
        float dot = clamp(inX * outX + inY * outY, -1f, 1f);
        double theta = Math.atan2(Math.abs(cross), dot);
        if (theta < 0.01 || theta > Math.PI - 0.01) return false;
        double halfTan = Math.tan(theta * 0.5);
        float r = radius;
        float d = (float) (r * halfTan);
        float maxD = Math.min(l1, l2) * 0.49f;
        if (d > maxD) {
            d = maxD;
            r = (float) (d / halfTan);
        }
        if (r < 1e-4f) return false;
        float ax = x1 - inX * d;
        float ay = y1 - inY * d;
        float turnSign = cross > 0f ? 1f : -1f;
        float ccX = ax + turnSign * (-inY) * r;
        float ccY = ay + turnSign * inX * r;
        float startDeg = (float) Math.toDegrees(Math.atan2(ay - ccY, ax - ccX));
        float sweepDeg = (float) (turnSign * Math.toDegrees(theta));
        out[0] = ax;
        out[1] = ay;
        out[2] = ccX;
        out[3] = ccY;
        out[4] = startDeg;
        out[5] = sweepDeg;
        out[6] = d;
        out[7] = r;
        return true;
    }

    private void drawRoundaboutFixedB(
            Canvas canvas,
            float x,
            float y,
            float w,
            float h,
            int rawSweep,
            boolean isUturn,
            boolean lht,
            String exitDigit,
            float baseSw,
            float s,
            boolean isPill,
            int mainColor) {
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        float r = isPill ? dp(4.3f) * s : dp(20.0f) * s;
        float tipR = isPill ? dp(9.6f) * s : dp(44.5f) * s;
        float entryLen = isPill ? dp(4.4f) * s : dp(20.0f) * s;
        float ringWidthFrac = isPill ? 0.72f : 0.60f;

        if (isUturn || rawSweep >= TurnPreviewData.ROUNDABOUT_UTURN_MIN_DEG) {
            float sw = baseSw;
            float halfS = sw * 0.5f;
            float alen = sw * 1.85f;
            float ahw = sw * 1.30f;
            float legX = r * 0.54f;
            float legTopY = (float) Math.sqrt(Math.max(1e-4f, r * r - legX * legX));
            float neckLen = Math.max(dp(0.5f) * s, Math.min(r * 0.38f, tipR - legTopY - halfS - alen));
            float tipRelY = Math.min(tipR, legTopY + halfS + neckLen + alen);
            float inX = cx + (lht ? -legX : legX);
            float outX = cx + (lht ? legX : -legX);
            float topY = cy + legTopY;
            float entryY = cy + r + entryLen;
            float tipY = cy + tipRelY;
            float lineEndY = Math.max(topY, tipY - alen * 0.72f);

            fillPaint.setColor(RB_CENTER_FILL);
            canvas.drawCircle(cx, cy, r, fillPaint);
            strokePaint.setColor(RING_FAINT);
            strokePaint.setStrokeWidth(sw * ringWidthFrac);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            canvas.drawCircle(cx, cy, r, strokePaint);

            float startDeg = (float) Math.toDegrees(Math.atan2(legTopY, legX));
            ovalRect.set(cx - r, cy - r, cx + r, cy + r);
            polyPath.reset();
            polyPath.moveTo(inX, entryY);
            polyPath.lineTo(inX, topY);
            if (!lht) {
                polyPath.arcTo(ovalRect, startDeg, -(180f + 2f * startDeg), false);
            } else {
                polyPath.arcTo(ovalRect, 180f - startDeg, 180f + 2f * startDeg, false);
            }
            strokePaint.setColor(mainColor);
            strokePaint.setStrokeWidth(sw);
            canvas.drawPath(polyPath, strokePaint);

            strokePaint.setStrokeCap(Paint.Cap.BUTT);
            canvas.drawLine(outX, topY, outX, lineEndY, strokePaint);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);

            drawCrispArrowPolygon(canvas, outX, topY, outX, tipY, alen, ahw, mainColor);
            if (!isPill) {
                drawRoundaboutExitDigit(canvas, exitDigit, cx, cy, r, sw, mainColor);
            }
            return;
        }

        int rawSw = rawSweep > 0 ? rawSweep : 270;
        float sweep = clamp(rawSw,
                TurnPreviewData.ROUNDABOUT_MIN_SWEEP_DEG,
                TurnPreviewData.ROUNDABOUT_MAX_SWEEP_DEG);
        boolean nearSide = sweep < 180f;
        float gapDeg = Math.min(sweep, 360f - sweep);
        float t = clamp((62f - gapDeg) / 52f, 0f, 1f);
        float sw = baseSw * (1f - 0.28f * t);
        float halfS = sw * 0.5f;
        float alen = sw * (1.85f - 0.14f * t);
        float ahw = sw * (isPill ? 1.35f : (1.30f - 0.12f * t));
        double exitRad = Math.toRadians(lht ? (90f + sweep) : (90f - sweep));
        float uxE = (float) Math.cos(exitRad);
        float uyE = (float) Math.sin(exitRad);
        float delta = (float) (28.0 * Math.pow(t, 1.15));

        float attachSweep = sweep, ax = 0f, ay = 0f, tipX = 0f, tipY = 0f;
        for (int it = 0; it < 6; it++) {
            attachSweep = nearSide ? (sweep + delta) : (sweep - delta);
            double attachRad = Math.toRadians(lht ? (90f + attachSweep) : (90f - attachSweep));
            ax = r * (float) Math.cos(attachRad);
            ay = r * (float) Math.sin(attachRad);
            float dot = ax * uxE + ay * uyE;
            float exitLen = Math.max(alen * 1.15f,
                    (float) Math.sqrt(Math.max(0f, tipR * tipR - (r * r - dot * dot))) - dot);
            tipX = ax + uxE * exitLen;
            tipY = ay + uyE * exitLen;
            if (gapDeg < 62f && delta < 38f) {
                computeArrowVertices(ax, ay, tipX, tipY, alen, ahw);
                float wg = Math.min(
                        TurnPreviewData.distPointToSegment(arrowVerts[2], arrowVerts[3], 0f, r, 0f, r + entryLen),
                        TurnPreviewData.distPointToSegment(arrowVerts[6], arrowVerts[7], 0f, r, 0f, r + entryLen))
                        - halfS;
                if (wg < sw * 0.40f) {
                    delta = Math.min(38f, delta + 3f);
                    continue;
                }
            }
            break;
        }

        fillPaint.setColor(RB_CENTER_FILL);
        canvas.drawCircle(cx, cy, r, fillPaint);
        strokePaint.setColor(RING_FAINT);
        strokePaint.setStrokeWidth(sw * ringWidthFrac);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        canvas.drawCircle(cx, cy, r, strokePaint);

        float trim = alen * 0.72f;
        ovalRect.set(cx - r, cy - r, cx + r, cy + r);
        polyPath.reset();
        polyPath.moveTo(cx, cy + r + entryLen);
        polyPath.lineTo(cx, cy + r);
        polyPath.arcTo(ovalRect, 90f, lht ? attachSweep : -attachSweep, false);
        polyPath.lineTo(cx + tipX - uxE * trim, cy + tipY - uyE * trim);
        strokePaint.setColor(mainColor);
        strokePaint.setStrokeWidth(sw);
        canvas.drawPath(polyPath, strokePaint);

        drawCrispArrowPolygon(canvas, cx + ax, cy + ay, cx + tipX, cy + tipY, alen, ahw, mainColor);
        if (!isPill) {
            drawRoundaboutExitDigit(canvas, exitDigit, cx, cy, r, sw, mainColor);
        }
    }

    private void drawDestinationOptical(
            Canvas canvas,
            int maneuver,
            float x,
            float y,
            float w,
            float h,
            float margin,
            float strokeW) {
        float availW = Math.max(dp(20f), w - margin * 2f);
        float availH = Math.max(dp(20f), h - margin * 2f);
        float S = Math.min(availW, availH);
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        float pinR = S * 0.27f;
        float tipLen = S * 0.30f;
        float pinCx = cx;
        boolean leftDest = maneuver == TurnPreviewData.M_DESTINATION_LEFT;
        boolean rightDest = maneuver == TurnPreviewData.M_DESTINATION_RIGHT;
        if (leftDest || rightDest) {
            float stemX = rightDest ? cx - S * 0.28f : cx + S * 0.28f;
            strokePaint.setColor(DIM_BRANCH);
            strokePaint.setStrokeWidth(strokeW * 0.85f);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawLine(stemX, cy - S * 0.42f, stemX, cy + S * 0.42f, strokePaint);
            pinCx = rightDest ? cx + S * 0.20f : cx - S * 0.20f;
        }
        float pinCy = cy - tipLen * 0.45f;
        float tipY = pinCy + pinR + tipLen;
        fillPaint.setColor(WHITE);
        polyPath.reset();
        polyPath.moveTo(pinCx - pinR * 0.84f, pinCy + pinR * 0.52f);
        polyPath.lineTo(pinCx, tipY);
        polyPath.lineTo(pinCx + pinR * 0.84f, pinCy + pinR * 0.52f);
        polyPath.close();
        canvas.drawPath(polyPath, fillPaint);
        canvas.drawCircle(pinCx, pinCy, pinR, fillPaint);
        fillPaint.setColor(RB_CENTER_FILL);
        canvas.drawCircle(pinCx, pinCy, Math.max(1f, pinR * 0.40f), fillPaint);
    }

    private void drawRoundaboutExitDigit(
            Canvas canvas,
            String digit,
            float cx,
            float cy,
            float rPx,
            float strokeW,
            int color) {
        if (digit == null || digit.isEmpty()) return;
        float holeD = Math.max(0f, 2f * rPx - strokeW);
        float digitSize = clamp(Math.round(holeD * 0.62f), dp(12f), dp(22f));
        textPaint.setTypeface(boldFace);
        textPaint.setTextSize(digitSize);
        textPaint.setColor(color);
        float tw = textPaint.measureText(digit);
        if (tw > holeD * 0.86f && tw > 0f) {
            digitSize *= (holeD * 0.86f) / tw;
            textPaint.setTextSize(digitSize);
            tw = textPaint.measureText(digit);
        }
        float baseline = cy - (textPaint.ascent() + textPaint.descent()) * 0.5f;
        canvas.drawText(digit, cx - tw * 0.5f, baseline, textPaint);
    }

    private void computeArrowVertices(float x1, float y1, float x2, float y2, float arrowLen, float arrowHalfW) {
        double ang = Math.atan2(y2 - y1, x2 - x1);
        float ux = (float) Math.cos(ang);
        float uy = (float) Math.sin(ang);
        float nx = -uy;
        float ny = ux;
        float bx = x2 - ux * arrowLen;
        float by = y2 - uy * arrowLen;
        arrowVerts[0] = x2;
        arrowVerts[1] = y2;
        arrowVerts[2] = bx + nx * arrowHalfW;
        arrowVerts[3] = by + ny * arrowHalfW;
        arrowVerts[4] = bx + ux * (arrowLen * 0.18f);
        arrowVerts[5] = by + uy * (arrowLen * 0.18f);
        arrowVerts[6] = bx - nx * arrowHalfW;
        arrowVerts[7] = by - ny * arrowHalfW;
    }

    void drawCrispArrowPolygon(
            Canvas canvas,
            float x1,
            float y1,
            float x2,
            float y2,
            float arrowLen,
            float arrowHalfW,
            int color) {
        computeArrowVertices(x1, y1, x2, y2, arrowLen, arrowHalfW);
        arrowPath.reset();
        arrowPath.moveTo(arrowVerts[0], arrowVerts[1]);
        arrowPath.lineTo(arrowVerts[2], arrowVerts[3]);
        arrowPath.lineTo(arrowVerts[4], arrowVerts[5]);
        arrowPath.lineTo(arrowVerts[6], arrowVerts[7]);
        arrowPath.close();
        fillPaint.setColor(color);
        canvas.drawPath(arrowPath, fillPaint);
    }

    void drawFittedCenteredText(
            Canvas canvas,
            String text,
            float cx,
            float centerY,
            float maxW,
            float prefSp,
            float minSp,
            int color,
            Typeface face) {
        if (text == null || text.isEmpty()) return;
        float size = fitTextSize(text, maxW, prefSp, minSp, face);
        textPaint.setTypeface(face);
        textPaint.setTextSize(size);
        textPaint.setColor(color);
        float baselineY = centerY - (textPaint.ascent() + textPaint.descent()) * 0.5f;
        CharSequence rendered = maybeEllipsize(text, maxW);
        float tw = textPaint.measureText(rendered, 0, rendered.length());
        canvas.drawText(rendered, 0, rendered.length(), cx - tw * 0.5f, baselineY, textPaint);
    }

    float prepareFittedText(String text, float maxW, float prefSp, float minSp, Typeface face, CharSequence[] outRendered) {
        if (text == null || text.isEmpty() || outRendered == null || outRendered.length == 0) {
            if (outRendered != null && outRendered.length > 0) outRendered[0] = "";
            return 0f;
        }
        float size = fitTextSize(text, maxW, prefSp, minSp, face);
        textPaint.setTypeface(face);
        textPaint.setTextSize(size);
        CharSequence rendered = maybeEllipsize(text, maxW);
        outRendered[0] = rendered;
        return textPaint.measureText(rendered, 0, rendered.length());
    }

    void drawPreparedText(Canvas canvas, CharSequence rendered, float x, float centerY, int color) {
        if (canvas == null || rendered == null || rendered.length() == 0) return;
        textPaint.setColor(color);
        float baselineY = centerY - (textPaint.ascent() + textPaint.descent()) * 0.5f;
        canvas.drawText(rendered, 0, rendered.length(), x, baselineY, textPaint);
    }

    private void drawFittedLeftText(
            Canvas canvas,
            String text,
            float x,
            float centerY,
            float maxW,
            float prefSp,
            float minSp,
            int color,
            Typeface face) {
        if (text == null || text.isEmpty()) return;
        float size = fitTextSize(text, maxW, prefSp, minSp, face);
        textPaint.setTypeface(face);
        textPaint.setTextSize(size);
        textPaint.setColor(color);
        float baselineY = centerY - (textPaint.ascent() + textPaint.descent()) * 0.5f;
        CharSequence rendered = maybeEllipsize(text, maxW);
        canvas.drawText(rendered, 0, rendered.length(), x, baselineY, textPaint);
    }

    private void drawFittedRightText(
            Canvas canvas,
            String text,
            float rightX,
            float centerY,
            float maxW,
            float prefSp,
            float minSp,
            int color,
            Typeface face) {
        if (text == null || text.isEmpty()) return;
        float size = fitTextSize(text, maxW, prefSp, minSp, face);
        textPaint.setTypeface(face);
        textPaint.setTextSize(size);
        textPaint.setColor(color);
        float baselineY = centerY - (textPaint.ascent() + textPaint.descent()) * 0.5f;
        CharSequence rendered = maybeEllipsize(text, maxW);
        float tw = textPaint.measureText(rendered, 0, rendered.length());
        canvas.drawText(rendered, 0, rendered.length(), rightX - tw, baselineY, textPaint);
    }

    private CharSequence maybeEllipsize(String text, float maxW) {
        float limit = Math.max(dp(12f), maxW);
        if (textPaint.measureText(text) <= limit) return text;
        return TextUtils.ellipsize(text, textPaint, limit, TextUtils.TruncateAt.END);
    }

    private float fitTextSize(String text, float maxW, float prefSp, float minSp, Typeface face) {
        textPaint.setTypeface(face);
        float size = prefSp;
        while (size > minSp) {
            textPaint.setTextSize(size);
            if (textPaint.measureText(text) <= maxW) break;
            size -= Math.max(0.5f, dp(1f));
        }
        return Math.max(minSp, size);
    }

    void drawManeuverIcon(
            Canvas canvas,
            TurnPreviewData.StepInfo step,
            float x,
            float y,
            float size,
            int color,
            float alpha) {
        float s = size / 24f;
        float pillScale = size / dp(22f);
        int mainColor = alphaColor(color, alpha);
        int dimColor = alphaColor(color, alpha * 0.38f);
        float turnBaseSw = dp(2.5f) * pillScale;
        float rbBaseSw = dp(2.4f) * pillScale;

        switch (step.maneuver) {
            case TurnPreviewData.M_LEFT:
            case TurnPreviewData.M_RIGHT:
            case TurnPreviewData.M_SLIGHT_LEFT:
            case TurnPreviewData.M_SLIGHT_RIGHT:
            case TurnPreviewData.M_SHARP_LEFT:
            case TurnPreviewData.M_SHARP_RIGHT:
                drawTurnFixedB(canvas, x, y, size, size, step.turnDeg, turnBaseSw, pillScale,
                        true, false, 0f, 0f, mainColor, dimColor);
                break;
            case TurnPreviewData.M_FORK_LEFT:
            case TurnPreviewData.M_FORK_RIGHT:
                drawTurnFixedB(canvas, x, y, size, size, step.turnDeg, turnBaseSw, pillScale,
                        true, true, forkDimDeg(step.turnDeg), 0.78f, mainColor, dimColor);
                break;
            case TurnPreviewData.M_OFF_RAMP_LEFT:
            case TurnPreviewData.M_OFF_RAMP_RIGHT:
                drawTurnFixedB(canvas, x, y, size, size, step.turnDeg, turnBaseSw, pillScale,
                        true, true, offRampDimDeg(step.turnDeg), 0.75f, mainColor, dimColor);
                break;
            case TurnPreviewData.M_MERGE_LEFT:
            case TurnPreviewData.M_MERGE_RIGHT:
                drawMergeFixedB(canvas, x, y, size, size,
                        step.maneuver == TurnPreviewData.M_MERGE_LEFT, step.turnDeg,
                        turnBaseSw, pillScale, true, mainColor, dimColor);
                break;
            case TurnPreviewData.M_MERGE:
                drawSymmetricMergeFixedB(canvas, x, y, size, size, turnBaseSw, pillScale, true, mainColor);
                break;
            case TurnPreviewData.M_ROUNDABOUT:
                drawRoundaboutFixedB(canvas, x, y, size, size, step.roundaboutSweepDeg,
                        step.isRoundaboutUturn, step.leftHandTraffic, null,
                        rbBaseSw, pillScale, true, mainColor);
                break;
            case TurnPreviewData.M_UTURN_LEFT: {
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
                strokePaint.setColor(mainColor);
                strokePaint.setStrokeWidth(2.7f * s);
                iconPath.reset();
                iconPath.moveTo(x + 17f * s, y + 20f * s);
                iconPath.lineTo(x + 17f * s, y + 9f * s);
                ovalRect.set(x + 7f * s, y + 4f * s, x + 17f * s, y + 14f * s);
                iconPath.arcTo(ovalRect, 0f, -180f, false);
                iconPath.lineTo(x + 7f * s, y + 18f * s);
                canvas.drawPath(iconPath, strokePaint);
                drawPolylineTip(canvas, x + 3.5f * s, y + 14.5f * s, x + 7f * s, y + 18.5f * s, x + 10.5f * s, y + 14.5f * s);
                break;
            }
            case TurnPreviewData.M_UTURN_RIGHT: {
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
                strokePaint.setColor(mainColor);
                strokePaint.setStrokeWidth(2.7f * s);
                iconPath.reset();
                iconPath.moveTo(x + 7f * s, y + 20f * s);
                iconPath.lineTo(x + 7f * s, y + 9f * s);
                ovalRect.set(x + 7f * s, y + 4f * s, x + 17f * s, y + 14f * s);
                iconPath.arcTo(ovalRect, 180f, 180f, false);
                iconPath.lineTo(x + 17f * s, y + 18f * s);
                canvas.drawPath(iconPath, strokePaint);
                drawPolylineTip(canvas, x + 13.5f * s, y + 14.5f * s, x + 17f * s, y + 18.5f * s, x + 20.5f * s, y + 14.5f * s);
                break;
            }
            case TurnPreviewData.M_DESTINATION: {
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
                strokePaint.setColor(mainColor);
                strokePaint.setStrokeWidth(2.7f * s);
                iconPath.reset();
                fillPaint.setColor(mainColor);
                canvas.drawCircle(x + 12f * s, y + 9.5f * s, 4.5f * s, fillPaint);
                iconPath.moveTo(x + 12f * s, y + 21f * s);
                iconPath.lineTo(x + 12f * s, y + 14f * s);
                canvas.drawPath(iconPath, strokePaint);
                break;
            }
            case TurnPreviewData.M_DESTINATION_LEFT: {
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
                strokePaint.setColor(dimColor);
                strokePaint.setStrokeWidth(2.3f * s);
                canvas.drawLine(x + 16f * s, y + 21f * s, x + 16f * s, y + 4.5f * s, strokePaint);
                strokePaint.setColor(mainColor);
                strokePaint.setStrokeWidth(2.7f * s);
                fillPaint.setColor(mainColor);
                canvas.drawCircle(x + 9f * s, y + 9.5f * s, 4.5f * s, fillPaint);
                iconPath.reset();
                iconPath.moveTo(x + 9f * s, y + 21f * s);
                iconPath.lineTo(x + 9f * s, y + 14f * s);
                canvas.drawPath(iconPath, strokePaint);
                break;
            }
            case TurnPreviewData.M_DESTINATION_RIGHT: {
                strokePaint.setStrokeCap(Paint.Cap.ROUND);
                strokePaint.setStrokeJoin(Paint.Join.ROUND);
                strokePaint.setColor(dimColor);
                strokePaint.setStrokeWidth(2.3f * s);
                canvas.drawLine(x + 8f * s, y + 21f * s, x + 8f * s, y + 4.5f * s, strokePaint);
                strokePaint.setColor(mainColor);
                strokePaint.setStrokeWidth(2.7f * s);
                fillPaint.setColor(mainColor);
                canvas.drawCircle(x + 15f * s, y + 9.5f * s, 4.5f * s, fillPaint);
                iconPath.reset();
                iconPath.moveTo(x + 15f * s, y + 21f * s);
                iconPath.lineTo(x + 15f * s, y + 14f * s);
                canvas.drawPath(iconPath, strokePaint);
                break;
            }
            case TurnPreviewData.M_DEPART:
            case TurnPreviewData.M_STRAIGHT:
            default:
                drawStraightFixedB(canvas, x, y, size, size, turnBaseSw, pillScale, true, mainColor);
                break;
        }
    }

    private void drawPolylineTip(Canvas canvas, float x1, float y1, float xm, float ym, float x2, float y2) {
        iconPath.reset();
        iconPath.moveTo(x1, y1);
        iconPath.lineTo(xm, ym);
        iconPath.lineTo(x2, y2);
        canvas.drawPath(iconPath, strokePaint);
    }

    private static int alphaColor(int color, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(((color >>> 24) & 0xFF) * alpha)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
