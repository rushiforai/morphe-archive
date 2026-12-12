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

    private volatile List<Rect> cards = Collections.emptyList();

    boolean setCards(List<Rect> next) {
        if (cards.equals(next)) return false;
        cards = next;
        return true;
    }

    @Override
    public void draw(Canvas canvas, Rect area, Rect safe, float density) {
        WazeData data = this.data;
        if (data == null || !settings.enabled) return;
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

        // The card under it: the optional compact alert.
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
        float width = Math.max(signsWidth, cardWidth);

        // Where each part starts, from the top of the overlay.
        float used = clusterHeight;
        float alertTop = 0;
        if (alert != null) {
            alertTop = used + (used > 0 ? gap : 0);
            used = alertTop + cardHeight;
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
