package org.ungoogled.car;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Draws Waze Mod's data over Maps' car UI as Waze Mod draws its own Android Auto speedometer (AaSpeedo): the speed
 * limit sign (a red disc, a white face, the road-sign numerals), beside it the speed as a dark dial with an arc
 * (style 3), as a small badge with a dashed rim over the sign's edge (style 2), or not at all (style 4); the average
 * speed zone sign after them. Upcoming alerts can appear on a separate distance rail or as a compact nearest card.
 *
 * Where and how big is {@link OverlaySettings}. The icons and fonts are Waze Mod's and WazeHUD's, which the patch
 * copies into Maps' assets, under ungoogled/waze/.
 */
final class WazeOverlay implements FrameRelay.Overlay {
    private final AssetManager assets;
    private final OverlaySettings settings;
    private volatile WazeData data;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final WazeOverlayIcons icons;
    private final WazeAlertRail rail;
    private final OverlayPlacement speedometerPlacement = new OverlayPlacement();
    private final OverlayPlacement railPlacement = new OverlayPlacement();
    private WazeSpeedometer face;

    WazeOverlay(AssetManager assets, OverlaySettings settings) {
        this.assets = assets;
        this.settings = settings;
        icons = new WazeOverlayIcons(assets);
        rail = new WazeAlertRail(icons::alert);
    }

    void set(WazeData data) {
        this.data = data;
    }

    WazeData snapshot() {
        return data;
    }

    /** The distance to the vehicle ahead from xADAS, in metres (-1: none), and its verdict. */
    private volatile int leadMeters = -1, leadVerdict;

    void lead(int meters, int verdict) {
        leadMeters = meters;
        leadVerdict = verdict;
    }

    private volatile List<Rect> cards = Collections.emptyList();

    boolean setCards(List<Rect> next) {
        if (cards.equals(next)) return false;
        cards = next;
        return true;
    }

    @Override
    public void draw(Canvas canvas, Rect area, Rect safe, float density) {
        WazeData data = this.data;
        int leadMeters = settings.xadas ? this.leadMeters : -1;
        if (data == null && leadMeters < 0 || !settings.enabled) return;
        if (data == null) data = WazeData.NONE;
        boolean waze = data != WazeData.NONE;
        if (face == null) face = new WazeSpeedometer(assets);
        float scale = settings.scale / 100f;
        int style = settings.style;
        float diameter = Math.max(48, 88 * density * scale);

        // The cluster, as AaSpeedo lays it out.
        float clusterWidth = waze ? WazeSpeedometer.width(style, diameter) : 0;
        float clusterHeight = waze ? WazeSpeedometer.height(style, diameter) : 0;
        Bitmap average = data.averageZone ? icons.icon("alerts/no_passing_in.png") : null;
        float gap = Math.max(3, 6 * density * scale);
        float signsWidth = waze ? clusterWidth + (average == null ? 0 : gap + diameter) : 0;

        // The cards under it: the optional compact alert, then the vehicle ahead (xADAS).
        boolean useRail = settings.alertRail;
        float alertScale = settings.alertScale / 100f;
        WazeData.Alert alert = useRail ? null : data.alert;
        String distance = alert == null ? null : distance(alert.distance);
        float cardHeight = 48 * density * alertScale;
        float cardWidth = 0;
        if (alert != null) {
            digits(cardHeight * 0.5f);
            cardWidth = cardHeight * 0.2f + cardHeight * 0.75f + cardHeight * 0.2f + paint.measureText(distance) + cardHeight * 0.3f;
        }
        boolean showLead = leadMeters >= 0;
        float leadSize = showLead ? Math.max(diameter * 1.2f, 64) : 0;
        float width = Math.max(signsWidth, Math.max(cardWidth, leadSize));

        // Where each part starts, from the top of the overlay.
        float used = clusterHeight;
        float alertTop = 0, leadTop = 0;
        if (alert != null) {
            alertTop = used + (used > 0 ? gap : 0);
            used = alertTop + cardHeight;
        }
        if (showLead) {
            leadTop = used + (used > 0 ? gap : 0);
            used = leadTop + leadSize;
        }

        boolean right = settings.position == OverlaySettings.TOP_RIGHT;
        boolean ignoreSafeZone = settings.ignoreSpeedometerSafeZone;
        Rect viewport = new Rect(ignoreSafeZone ? area : safe);
        viewport.offset(-area.left, -area.top);
        float margin = 12 * density;
        int boxWidth = (int) Math.ceil(width);
        int boxHeight = (int) Math.ceil(used);
        // Wide Maps layouts put a column of map controls along the left edge.
        float leftInset = (safe.width() / density >= 720 ? 112 : 12) * density;
        int x = right ? Math.round(viewport.right - margin) - boxWidth : Math.round(viewport.left + leftInset);
        int y = Math.round(viewport.top + (right ? margin : 136 * density));
        Rect requested = new Rect(x, y, x + boxWidth, y + boxHeight);
        // Keep the limit sign large enough to read even when the available gap is very small.
        float minimum = settings.dynamicSpeedometer ? Math.min(1, 36 * density / diameter) : 1;
        List<Rect> cards = this.cards;
        OverlayPlacement.Result placement = speedometerPlacement.fit(viewport, requested, right, minimum,
                Math.round(8 * density), ignoreSafeZone ? Collections.emptyList() : cards);
        if (useRail && !data.upcoming.isEmpty()) {
            drawRail(canvas, data.upcoming, area, safe, density, alertScale, !right, cards,
                    placement == null ? null : placement.bounds);
        }
        if (placement == null) return;
        int saved = canvas.save();
        canvas.translate(area.left + placement.bounds.left, area.top + placement.bounds.top);
        canvas.scale(placement.scale, placement.scale);
        float signsLeft = right ? width - signsWidth : 0;

        if (waze) {
            face.draw(canvas, signsLeft, 0, diameter, style, data.limit, data.speed, data.overspeed);
            if (average != null) {
                canvas.drawBitmap(average, null, new RectF(signsLeft + clusterWidth + gap, 0,
                        signsLeft + clusterWidth + gap + diameter, diameter), image);
            }
        }

        if (showLead) {
            float dialLeft = right ? width - leadSize : 0;
            drawLead(canvas, dialLeft, leadTop, leadSize, leadMeters, leadVerdict, data.speed);
        }

        if (alert != null) {
            float cardLeft = right ? width - cardWidth : 0;
            RectF card = new RectF(cardLeft, alertTop, cardLeft + cardWidth, alertTop + cardHeight);
            drawCard(canvas, card, cardHeight, 0xCCE0E0E0);
            float iconSize = cardHeight * 0.75f;
            RectF box = new RectF(card.left + cardHeight * 0.2f, card.centerY() - iconSize / 2,
                    card.left + cardHeight * 0.2f + iconSize, card.centerY() + iconSize / 2);
            Bitmap icon = icons.alert(alert);
            if (icon != null) canvas.drawBitmap(icon, null, fit(icon, box), image);
            digits(cardHeight * 0.5f);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(Paint.Align.LEFT);
            Paint.FontMetrics metrics = paint.getFontMetrics();
            canvas.drawText(distance, box.right + cardHeight * 0.2f, card.centerY() - (metrics.ascent + metrics.descent) / 2, paint);
            paint.setTextAlign(Paint.Align.CENTER);
        }
        canvas.restoreToCount(saved);
    }

    private void drawRail(Canvas canvas, List<WazeData.Alert> alerts, Rect area, Rect safe, float density,
                          float alertScale, boolean right, List<Rect> cards, Rect speedometerBounds) {
        int margin = Math.round(12 * density);
        Rect viewport = new Rect(safe);
        viewport.offset(-area.left, -area.top);
        viewport.inset(margin, margin);
        if (viewport.isEmpty()) return;

        float unit = Math.min(density * alertScale, Math.min(viewport.width() / WazeAlertRail.WIDTH,
                Math.min(viewport.height(), safe.height() * 0.72f) / WazeAlertRail.HEIGHT));
        int width = (int) Math.ceil(WazeAlertRail.WIDTH * unit);
        int height = (int) Math.ceil(WazeAlertRail.HEIGHT * unit);
        int left = right ? viewport.right - width : viewport.left;
        int top = viewport.top + (viewport.height() - height) / 2;
        Rect requested = new Rect(left, top, left + width, top + height);
        float minimum = Math.min(1f, density * (OverlaySettings.ALERT_SCALES[0] / 100f) / unit);
        OverlayPlacement.Result placement = railPlacement.fit(viewport, requested, right, minimum,
                Math.round(8 * density), cards, speedometerBounds);
        if (placement == null) return;
        rail.draw(canvas, alerts, area.left + placement.bounds.left, area.top + placement.bounds.top,
                unit * placement.scale);
    }

    /** A dark rounded card with a thin rim of [rim]. */
    private void drawCard(Canvas canvas, RectF card, float cardHeight, int rim) {
        float corner = cardHeight * 0.25f;
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xE61B1F29);
        canvas.drawRoundRect(card, corner, corner, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1.5f, cardHeight * 0.04f));
        paint.setColor(rim);
        canvas.drawRoundRect(card, corner, corner, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(0);
    }

    /**
     * The minimum safe distance to the vehicle ahead, in metres, by speed in km/h (the Vietnamese rule: 35 m at 60,
     * 55 m up to 80, 70 m up to 100, 100 m up to 120). Under 60 the rule leaves it to the driver: it falls in step
     * with the speed here. xADAS does not share its own minimum.
     */
    static float minimumDistance(int speed) {
        if (speed > 100) return 100;
        if (speed > 80) return 70;
        if (speed > 60) return 55;
        return 35f * speed / 60f;
    }

    /**
     * The distance to the vehicle ahead, as xADAS' own small window draws it (xadas-hud-link, docs/hien-thi.md, round
     * screen 240x240, scaled to [size]): a 300 degree ring from 7 o'clock over the top to 5 o'clock, the distance scale
     * from 0 to twice the minimum, a red mark for the minimum at the top, the value arc coloured by the verdict, the
     * number and "m" in the middle, "xADAS" over it and the speed under it.
     */
    private void drawLead(Canvas canvas, float left, float top, float size, int meters, int verdict, int speed) {
        float u = size / 240f, cx = left + size / 2, cy = top + size / 2;
        int color = verdict == 1 ? 0xFF9BE89B : verdict == 2 ? 0xFFFF5252 : 0xFF8C96A0;
        paint.setPathEffect(null);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xF0000000);
        canvas.drawCircle(cx, cy, size / 2, paint);

        float minimum = speed >= 10 ? minimumDistance(speed) : 0;
        RectF ring = new RectF(cx - 100 * u, cy - 100 * u, cx + 100 * u, cy + 100 * u);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(12 * u);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(0xFF1F1F1F);
        canvas.drawArc(ring, 120, 300, false, paint);
        if (minimum > 0) {
            paint.setColor(0xFF571C1C);
            canvas.drawArc(ring, 120, 150, false, paint);
            float share = Math.max(0.02f, Math.min(1f, meters / (2 * minimum)));
            paint.setColor(color);
            canvas.drawArc(ring, 120, 300 * share, false, paint);
            paint.setStrokeCap(Paint.Cap.BUTT);
            paint.setStrokeWidth(5 * u);
            paint.setColor(0xFFFF5252);
            canvas.drawLine(cx, cy - 109 * u, cx, cy - 91 * u, paint);
        }
        paint.setStrokeCap(Paint.Cap.BUTT);
        if (verdict == 2) {
            paint.setStrokeWidth(3 * u);
            paint.setColor(0xFF8C2D2D);
            canvas.drawCircle(cx, cy, 118.5f * u, paint);
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setStrokeWidth(0);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        paint.setTextSize(15 * u);
        paint.setColor(0xFF6B737C);
        canvas.drawText("xADAS", cx, top + 62 * u, paint);
        paint.setTextSize((meters >= 100 ? 78 : 92) * u);
        paint.setColor(color);
        WazeSpeedometer.centered(canvas, paint, String.valueOf(meters), cx, top + 113 * u);
        paint.setTextSize(24 * u);
        paint.setColor((color & 0x00FFFFFF) | 0xBF000000);
        canvas.drawText("m", cx, top + 172 * u, paint);
        if (speed >= 0) {
            paint.setTextSize(20 * u);
            paint.setColor(0xFFA3ACB5);
            canvas.drawText(speed + " km/h", cx, top + 226 * u, paint);
        }
        paint.setTypeface(Typeface.DEFAULT);
    }

    private void digits(float size) {
        face.digits(paint, size);
    }

    private static String distance(int meters) {
        return meters >= 1000 ? String.format(Locale.ROOT, "%.1fKM", meters / 1000f) : meters + "M";
    }

    /** [bitmap] scaled into [box], keeping its proportions. */
    private static RectF fit(Bitmap bitmap, RectF box) {
        float scale = Math.min(box.width() / bitmap.getWidth(), box.height() / bitmap.getHeight());
        float w = bitmap.getWidth() * scale, h = bitmap.getHeight() * scale;
        return new RectF(box.centerX() - w / 2, box.centerY() - h / 2, box.centerX() + w / 2, box.centerY() + h / 2);
    }

}
