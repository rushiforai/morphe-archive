package org.ungoogled.ui;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

/**
 * Renders live Blitzer.de / OSM speed-trap warning cards directly onto Android Auto's
 * FrameRelay hardware Surface inside uncovered (safe) car UI bounds.
 * D8-safe: zero lambdas, zero anonymous inner classes, zero per-frame allocations.
 */
public final class BlitzerCarOverlay {
    private BlitzerCarOverlay() {}

    static final int COLOR_URGENT = 0xFFEF4444;
    static final int COLOR_APPROACH = 0xFFF59E0B;
    static final int COLOR_POLICE = 0xFF38BDF8;
    static final int COLOR_REDLIGHT = 0xFFF43F5E;
    private static final int COLOR_BG = 0xEC0F141C;
    private static final int COLOR_TRACK = 0x2EFFFFFF;
    private static final int COLOR_ROUTE_BADGE = 0xFF10B981;

    private static final Object DRAW_LOCK = new Object();

    private static volatile WeakReference<Object> frameRelayRef = new WeakReference<>(null);
    private static volatile Field safeField;
    private static volatile Field densityField;
    private static volatile Method redrawMethod;
    private static volatile boolean reflectionBound = false;

    private static boolean paintsInitialized = false;
    private static Paint bgPaint;
    private static Paint borderPaint;
    private static Paint badgeFillPaint;
    private static Paint speedBgPaint;
    private static Paint speedRingPaint;
    private static Paint speedNumPaint;
    private static Paint distPaint;
    private static Paint titlePaint;
    private static Paint metaPaint;
    private static Paint trackPaint;
    private static Paint progressPaint;
    private static Paint iconStrokePaint;

    private static final Rect SCRATCH_SAFE = new Rect();
    private static final Rect SCRATCH_UNCOVERED = new Rect();
    private static final RectF SCRATCH_CARD = new RectF();
    private static final RectF SCRATCH_TRACK = new RectF();
    private static final RectF SCRATCH_FILL = new RectF();
    private static final RectF SCRATCH_BADGE = new RectF();

    public static void onFrameRelay(Object relay) {
        if (relay == null) return;
        frameRelayRef = new WeakReference<>(relay);
        bindRelayReflectionIfNeeded(relay);
        MobileSpeedCameras.onCarProjectionActive(true);
    }

    public static void drawFrame(Object relay, Canvas canvas, Rect area) {
        if (relay != null) {
            if (frameRelayRef.get() != relay) {
                onFrameRelay(relay);
            } else {
                MobileSpeedCameras.touchCarProjectionHeartbeat();
            }
        }
        if (canvas == null || area == null || area.isEmpty()) return;
        if (!MobileSpeedCameras.ON || !MobileSpeedCameras.AA_ALERTS) return;

        MobileSpeedCameras.CarAlertSnapshot alert = MobileSpeedCameras.getCarAlertSnapshot();
        if (alert == null) return;

        Rect safe = readRelaySafeRect(relay);
        float density = readRelayDensity(relay);

        synchronized (DRAW_LOCK) {
            ensurePaints();
            computeBannerRectInto(area, safe, density, SCRATCH_CARD);
            if (SCRATCH_CARD.isEmpty()) return;

            float dp = normalizeDensity(density);
            int accent = severityColor(alert.kind, alert.distM, alert.passed);
            float cardH = SCRATCH_CARD.height();
            float corner = Math.min(20f * dp, cardH * 0.28f);

            canvas.drawRoundRect(SCRATCH_CARD, corner, corner, bgPaint);

            borderPaint.setColor(accent);
            borderPaint.setStrokeWidth(Math.max(2.0f, 2.4f * dp));
            canvas.drawRoundRect(SCRATCH_CARD, corner, corner, borderPaint);

            float padH = 12f * dp;
            float badgeSize = Math.min(54f * dp, cardH - 16f * dp);
            float badgeLeft = SCRATCH_CARD.left + padH;
            float badgeTop = SCRATCH_CARD.top + (cardH - badgeSize) * 0.5f - 2f * dp;
            float badgeCx = badgeLeft + badgeSize * 0.5f;
            float badgeCy = badgeTop + badgeSize * 0.5f;

            String speedNum = parseSpeedDigits(alert.vmax);
            if (!speedNum.isEmpty()) {
                float r = badgeSize * 0.5f;
                canvas.drawCircle(badgeCx, badgeCy, r, speedBgPaint);
                speedRingPaint.setStrokeWidth(Math.max(3.0f, badgeSize * 0.115f));
                canvas.drawCircle(badgeCx, badgeCy, r - speedRingPaint.getStrokeWidth() * 0.5f, speedRingPaint);
                speedNumPaint.setTextSize(speedNum.length() >= 3 ? badgeSize * 0.36f : badgeSize * 0.44f);
                Paint.FontMetrics fm = speedNumPaint.getFontMetrics();
                float textY = badgeCy - (fm.ascent + fm.descent) * 0.5f;
                canvas.drawText(speedNum, badgeCx, textY, speedNumPaint);
            } else {
                SCRATCH_BADGE.set(badgeLeft, badgeTop, badgeLeft + badgeSize, badgeTop + badgeSize);
                badgeFillPaint.setColor((accent & 0x00FFFFFF) | 0x38000000);
                float br = badgeSize * 0.28f;
                canvas.drawRoundRect(SCRATCH_BADGE, br, br, badgeFillPaint);
                drawCameraGlyph(canvas, badgeCx, badgeCy, badgeSize, accent, dp);
            }

            float textLeft = badgeLeft + badgeSize + 12f * dp;
            float textRight = SCRATCH_CARD.right - padH;
            float availTextW = Math.max(40f, textRight - textLeft);

            String distStr = alert.passed
                    ? I18n.tr("PASSED", "PASSIERT")
                    : formatDistance(alert.distM, I18n.isGerman());
            distPaint.setColor(alert.passed || alert.distM <= 220.0 ? accent : 0xFFFFFFFF);
            distPaint.setTextSize(Math.min(25f * dp, cardH * 0.36f));
            Paint.FontMetrics dfm = distPaint.getFontMetrics();
            float topBaseline = SCRATCH_CARD.top + 11f * dp - dfm.ascent;
            canvas.drawText(distStr, textLeft, topBaseline, distPaint);

            String tag = alert.passed
                    ? ""
                    : (alert.onRoute ? I18n.tr("ON ROUTE", "AUF ROUTE") : I18n.tr("AHEAD", "VORAUS"));
            if (!tag.isEmpty()) {
                metaPaint.setTextSize(Math.min(11.5f * dp, cardH * 0.16f));
                float tagW = metaPaint.measureText(tag);
                if (distPaint.measureText(distStr) + tagW + 18f * dp <= availTextW) {
                    metaPaint.setColor(alert.onRoute ? COLOR_ROUTE_BADGE : 0xFF94A3B8);
                    metaPaint.setTextAlign(Paint.Align.RIGHT);
                    canvas.drawText(tag, textRight, topBaseline - 2f * dp, metaPaint);
                    metaPaint.setTextAlign(Paint.Align.LEFT);
                }
            }

            String sub = buildSubtitle(alert);
            titlePaint.setTextSize(Math.min(15f * dp, cardH * 0.22f));
            Paint.FontMetrics tfm = titlePaint.getFontMetrics();
            float subBaseline = topBaseline + (tfm.descent - tfm.ascent) + 5f * dp;
            String clippedSub = clipText(sub, titlePaint, availTextW);
            canvas.drawText(clippedSub, textLeft, subBaseline, titlePaint);

            float barH = Math.max(3f, 4f * dp);
            float barLeft = SCRATCH_CARD.left + corner * 0.55f;
            float barRight = SCRATCH_CARD.right - corner * 0.55f;
            float barBottom = SCRATCH_CARD.bottom - 5f * dp;
            if (barRight > barLeft + 8f) {
                SCRATCH_TRACK.set(barLeft, barBottom - barH, barRight, barBottom);
                canvas.drawRoundRect(SCRATCH_TRACK, barH * 0.5f, barH * 0.5f, trackPaint);
                double scale = Math.max(150.0, alert.railScaleM);
                double frac = alert.passed ? 1.0 : Math.max(0.06, Math.min(1.0, 1.0 - (alert.distM / scale)));
                float fillRight = barLeft + (float) ((barRight - barLeft) * frac);
                SCRATCH_FILL.set(barLeft, barBottom - barH, fillRight, barBottom);
                progressPaint.setColor(accent);
                canvas.drawRoundRect(SCRATCH_FILL, barH * 0.5f, barH * 0.5f, progressPaint);
            }
        }
    }

    static void requestRedraw() {
        Object relay = frameRelayRef.get();
        if (relay == null) return;
        Method m = redrawMethod;
        if (m == null) {
            bindRelayReflectionIfNeeded(relay);
            m = redrawMethod;
        }
        if (m == null) return;
        try {
            m.invoke(relay);
        } catch (Throwable ignored) {}
    }

    static String formatDistance(double distM, boolean german) {
        if (Double.isNaN(distM) || Double.isInfinite(distM) || distM < 0.0) {
            return "--";
        }
        if (distM < 20.0) {
            return german ? "JETZT!" : "NOW!";
        }
        if (distM < 100.0) {
            int rounded = Math.max(20, ((int) Math.round(distM / 5.0)) * 5);
            return rounded + " m";
        }
        if (distM < 995.0) {
            int rounded = ((int) Math.round(distM / 10.0)) * 10;
            if (rounded >= 1000) return "1.0 km";
            return rounded + " m";
        }
        double km = distM / 1000.0;
        return String.format(Locale.US, km >= 10.0 ? "%.0f km" : "%.1f km", km);
    }

    static int severityColor(int kind, double distM, boolean passed) {
        if (passed || (!Double.isNaN(distM) && distM <= 250.0)) {
            return COLOR_URGENT;
        }
        if (kind == MobileSpeedCameras.KIND_MOBILE_REDLIGHT) {
            return COLOR_REDLIGHT;
        }
        if (kind == MobileSpeedCameras.KIND_POLICE) {
            return COLOR_POLICE;
        }
        return COLOR_APPROACH;
    }

    static RectF computeBannerRect(Rect area, Rect safe, float density) {
        RectF out = new RectF();
        computeBannerRectInto(area, safe, density, out);
        return out;
    }

    private static void computeBannerRectInto(Rect area, Rect safe, float density, RectF out) {
        out.setEmpty();
        if (area == null || area.isEmpty()) return;

        SCRATCH_UNCOVERED.set(area);
        if (safe != null && !safe.isEmpty()) {
            int l = Math.max(area.left, safe.left);
            int t = Math.max(area.top, safe.top);
            int r = Math.min(area.right, safe.right);
            int b = Math.min(area.bottom, safe.bottom);
            if ((r - l) >= 180 && (b - t) >= 84) {
                SCRATCH_UNCOVERED.set(l, t, r, b);
            }
        }

        float dp = normalizeDensity(density);
        float availW = SCRATCH_UNCOVERED.width();
        float availH = SCRATCH_UNCOVERED.height();
        if (availW <= 0f || availH <= 0f) return;

        float marginX = Math.min(18f * dp, availW * 0.06f);
        float targetW = Math.max(250f * dp, Math.min(410f * dp, availW * 0.56f));
        float cardW = Math.min(availW - marginX * 2f, targetW);
        if (cardW < 140f) cardW = Math.max(100f, availW - 8f);

        float targetH = Math.max(60f * dp, Math.min(82f * dp, availH * 0.24f));
        float cardH = Math.min(availH - 12f * dp, targetH);
        if (cardH < 52f) cardH = Math.min(availH, 60f);

        float left = SCRATCH_UNCOVERED.left + (availW - cardW) * 0.5f;
        float top = SCRATCH_UNCOVERED.top + Math.max(8f * dp, Math.min(16f * dp, availH * 0.045f));
        if (top + cardH > SCRATCH_UNCOVERED.bottom - 4f) {
            top = Math.max(SCRATCH_UNCOVERED.top + 4f, SCRATCH_UNCOVERED.bottom - cardH - 4f);
        }
        out.set(left, top, left + cardW, top + cardH);
    }

    private static float normalizeDensity(float density) {
        if (Float.isNaN(density) || density <= 0.5f) return 1.5f;
        return Math.max(1.0f, Math.min(3.5f, density));
    }

    private static synchronized void bindRelayReflectionIfNeeded(Object relay) {
        if (reflectionBound || relay == null) return;
        reflectionBound = true;
        Class<?> cls = relay.getClass();
        try {
            safeField = MapsCameraBridge.findDeclaredFieldRecursive(cls, "safe");
        } catch (Throwable ignored) {}
        try {
            densityField = MapsCameraBridge.findDeclaredFieldRecursive(cls, "density");
        } catch (Throwable ignored) {}
        try {
            redrawMethod = MapsCameraBridge.findNoArgMethodRecursive(cls, "redraw");
        } catch (Throwable ignored) {}
    }

    private static Rect readRelaySafeRect(Object relay) {
        if (relay == null || safeField == null) return null;
        try {
            Object obj = safeField.get(relay);
            if (obj instanceof Rect) {
                SCRATCH_SAFE.set((Rect) obj);
                return SCRATCH_SAFE;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static float readRelayDensity(Object relay) {
        if (relay == null || densityField == null) return 1.5f;
        try {
            return densityField.getFloat(relay);
        } catch (Throwable ignored) {
            return 1.5f;
        }
    }

    private static void ensurePaints() {
        if (paintsInitialized) return;
        paintsInitialized = true;

        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(COLOR_BG);

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);

        badgeFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        badgeFillPaint.setStyle(Paint.Style.FILL);

        speedBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        speedBgPaint.setStyle(Paint.Style.FILL);
        speedBgPaint.setColor(0xFFF8FAFC);

        speedRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        speedRingPaint.setStyle(Paint.Style.STROKE);
        speedRingPaint.setColor(0xFFDC2626);

        speedNumPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        speedNumPaint.setTypeface(Typeface.DEFAULT_BOLD);
        speedNumPaint.setColor(0xFF0F172A);
        speedNumPaint.setTextAlign(Paint.Align.CENTER);

        distPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        distPaint.setTypeface(Typeface.DEFAULT_BOLD);
        distPaint.setTextAlign(Paint.Align.LEFT);

        titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setTypeface(Typeface.DEFAULT_BOLD);
        titlePaint.setColor(0xFFE2E8F0);
        titlePaint.setTextAlign(Paint.Align.LEFT);

        metaPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        metaPaint.setTypeface(Typeface.DEFAULT_BOLD);
        metaPaint.setTextAlign(Paint.Align.LEFT);

        trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        trackPaint.setStyle(Paint.Style.FILL);
        trackPaint.setColor(COLOR_TRACK);

        progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        progressPaint.setStyle(Paint.Style.FILL);

        iconStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        iconStrokePaint.setStyle(Paint.Style.STROKE);
    }

    private static void drawCameraGlyph(Canvas canvas, float cx, float cy, float size, int accent, float dp) {
        iconStrokePaint.setColor(accent);
        iconStrokePaint.setStrokeWidth(Math.max(2f, 2.4f * dp));
        float rOuter = size * 0.28f;
        canvas.drawCircle(cx, cy, rOuter, iconStrokePaint);
        float rInner = size * 0.11f;
        progressPaint.setColor(accent);
        canvas.drawCircle(cx, cy, rInner, progressPaint);
    }

    private static String parseSpeedDigits(String vmax) {
        if (vmax == null || vmax.isEmpty() || "?".equals(vmax)) return "";
        StringBuilder sb = new StringBuilder(4);
        for (int i = 0; i < vmax.length(); i++) {
            char c = vmax.charAt(i);
            if (c >= '0' && c <= '9') sb.append(c);
            else if (sb.length() > 0) break;
        }
        return sb.toString();
    }

    private static String buildSubtitle(MobileSpeedCameras.CarAlertSnapshot alert) {
        StringBuilder sb = new StringBuilder(48);
        if (alert.title != null && !alert.title.isEmpty()) {
            sb.append(alert.title);
        }
        if (alert.street != null && !alert.street.isEmpty()) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append(alert.street);
        }
        return sb.length() > 0 ? sb.toString() : I18n.tr("Speed trap", "Blitzer");
    }

    private static String clipText(String text, Paint paint, float maxWidth) {
        if (text == null || text.isEmpty() || paint.measureText(text) <= maxWidth) return text;
        String ell = "...";
        float ellW = paint.measureText(ell);
        if (maxWidth <= ellW) return "";
        int end = text.length();
        while (end > 0 && paint.measureText(text, 0, end) + ellW > maxWidth) {
            end--;
        }
        return end <= 0 ? "" : text.substring(0, end) + ell;
    }
}
