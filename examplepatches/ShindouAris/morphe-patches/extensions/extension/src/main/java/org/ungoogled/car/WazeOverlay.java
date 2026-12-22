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

/**
 * Draws Waze Mod's data over Maps' car UI as Waze Mod draws its own Android Auto speedometer (AaSpeedo): the speed
 * limit sign (a red disc, a white face, the road-sign numerals), beside it the speed as a dark dial with an arc
 * (style 3), as a small badge with a dashed rim over the sign's edge (style 2), or not at all (style 4); the average
 * speed zone sign after them. Upcoming alerts can appear on a distance rail or in a list.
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
    // Keep independent fit results for the header alone and each possible V3 row count.
    private final OverlayPlacement[] speedometerPlacements = {
            new OverlayPlacement(), new OverlayPlacement(), new OverlayPlacement()
    };
    private final OverlayPlacement speedometerWithRailPlacement = new OverlayPlacement();
    private final OverlayPlacement alertPlacement = new OverlayPlacement();
    private WazeSpeedometer face;
    private IntegratedSpeedometer integrated;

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
    public boolean draw(Canvas canvas, Rect area, Rect safe, float density) {
        WazeData data = this.data;
        int style = settings.style;
        boolean v3 = style == OverlaySettings.STYLE_INTEGRATED;
        boolean showSpeed = settings.showV3Speed;
        if (!v3) integrated = null;
        else if (integrated == null || integrated.showSpeed != showSpeed) {
            integrated = new IntegratedSpeedometer(icons, showSpeed);
        }
        int leadMeters = settings.xadas ? this.leadMeters : -1;
        if (!settings.enabled || (!v3 && data == null && leadMeters < 0)) return false;
        if (data == null) data = WazeData.NONE;
        boolean waze = v3 || data != WazeData.NONE;
        float scale = settings.scale / 100f;
        float diameter = Math.max(48, 88 * density * scale);

        // The cluster, as AaSpeedo lays it out.
        float clusterWidth = v3 ? integrated.width(diameter)
                : waze ? WazeSpeedometer.width(style, diameter) : 0;
        Bitmap average = data.averageZone ? icons.icon("alerts/no_passing_in.png") : null;
        float gap = Math.max(3, 6 * density * scale);
        float signsWidth = waze ? clusterWidth + (average == null ? 0 : gap + diameter) : 0;

        // xADAS stays below the speedometer.
        boolean showLead = leadMeters >= 0;
        float leadSize = showLead ? Math.max(diameter * 1.2f, 64) : 0;
        float width = Math.max(signsWidth, leadSize);
        float leadTop = waze ? diameter + (showLead ? gap : 0) : 0;

        boolean right = settings.position == OverlaySettings.TOP_RIGHT;
        boolean ignoreSafeZone = settings.ignoreSpeedometerSafeZone;
        Rect viewport = new Rect(ignoreSafeZone ? area : safe);
        viewport.offset(-area.left, -area.top);
        float margin = 12 * density;
        int boxWidth = (int) Math.ceil(width);
        // Wide Maps layouts put a column of map controls along the left edge.
        float leftInset = (safe.width() / density >= 720 ? 112 : 12) * density;
        int x = right ? Math.round(viewport.right - margin) - boxWidth : Math.round(viewport.left + leftInset);
        int y = Math.round(viewport.top + (right ? margin : 136 * density));
        Rect requested;
        // Keep the limit sign large enough to read even when the available gap is very small.
        float minimum = settings.dynamicSpeedometer ? Math.min(1, 36 * density / diameter) : 1;
        List<Rect> cards = this.cards;
        List<Rect> speedometerCards = ignoreSafeZone ? Collections.emptyList() : cards;
        int overlayGap = Math.round(8 * density);
        // On a very short viewport keep the nearest alert, then the header, in that order.
        int capacity = v3 ? 2 : 0;
        OverlayPlacement.Result placement;
        while (true) {
            float tail = v3 ? integrated.height(diameter, capacity) - diameter : 0;
            // OverlayPlacement retains the request as its cache key.
            requested = new Rect(x, y, x + boxWidth, y + (int) Math.ceil(leadTop + leadSize + tail));
            placement = speedometerPlacements[capacity].fit(viewport, requested, right, minimum, overlayGap, speedometerCards);
            if (placement != null || capacity == 0) break;
            capacity--;
        }
        int alertPosition = settings.alertPosition;
        boolean useRail = settings.alertRail;
        List<WazeData.Alert> alerts = useRail ? data.upcoming : data.upcomingList;
        if (!v3 && !alerts.isEmpty()) {
            WazeAlertRail.Layout layout = useRail ? WazeAlertRail.Layout.RAIL : WazeAlertRail.Layout.COLUMN;
            float alertWidth = layout.width(alerts.size());
            float alertHeight = layout.height(alerts.size(), false);
            boolean alertRight = alertPosition == OverlaySettings.ALERTS_AUTO
                    ? !right : alertPosition == OverlaySettings.ALERTS_RIGHT;
            Rect alertViewport = alertViewport(area, safe, density, alertRight);
            Rect speedBounds = placement == null ? null : placement.bounds;
            int center = safe.centerX() - area.left;
            boolean sameSide = speedBounds != null && (right == alertRight
                    || (speedBounds.centerX() >= center) == alertRight);
            OverlayPlacement.Result railPosition = placeRail(alertViewport, safe, alertWidth, alertHeight,
                    density, alertRight, overlayGap, cards, sameSide ? null : speedBounds);
            if (sameSide && railPosition != null) {
                // Give the rail the edge first, then fit the speedometer toward the map.
                Rect inner = new Rect(viewport);
                if (alertRight) inner.right = Math.min(inner.right, railPosition.bounds.left - overlayGap);
                else inner.left = Math.max(inner.left, railPosition.bounds.right + overlayGap);
                OverlayPlacement.Result innerPlacement = speedometerWithRailPlacement.fit(inner, requested,
                        right, minimum, overlayGap, speedometerCards);
                if (innerPlacement != null) {
                    placement = innerPlacement;
                } else {
                    // Keep a fixed-size speedometer when the inner space is too narrow.
                    Rect outer = new Rect(alertViewport);
                    if (alertRight) outer.left = Math.max(outer.left, speedBounds.right + overlayGap);
                    else outer.right = Math.min(outer.right, speedBounds.left - overlayGap);
                    railPosition = placeRail(outer, safe, alertWidth, alertHeight,
                            density, alertRight, overlayGap, cards, null);
                }
            }
            if (railPosition != null) {
                int saved = canvas.save();
                canvas.translate(area.left + railPosition.bounds.left, area.top + railPosition.bounds.top);
                rail.draw(canvas, alerts, layout, railPosition.scale, false, 0);
                canvas.restoreToCount(saved);
            }
        }
        if (placement == null) return false;
        int saved = canvas.save();
        canvas.translate(area.left + placement.bounds.left, area.top + placement.bounds.top);
        canvas.scale(placement.scale, placement.scale);
        float signsLeft = right ? width - signsWidth : 0;

        boolean animating = false;
        if (waze) {
            if (v3) {
                animating = integrated.draw(canvas, signsLeft, diameter, data, capacity);
                leadTop = integrated.visibleHeight(diameter) + gap;
            } else {
                if (face == null) face = new WazeSpeedometer(assets);
                face.draw(canvas, signsLeft, 0, diameter, style, data.limit, data.speed, data.overspeed);
            }
            if (average != null) {
                canvas.drawBitmap(average, null, new RectF(signsLeft + clusterWidth + gap, 0,
                        signsLeft + clusterWidth + gap + diameter, diameter), image);
            }
        }

        if (showLead) {
            float dialLeft = right ? width - leadSize : 0;
            drawLead(canvas, dialLeft, leadTop, leadSize, leadMeters, leadVerdict, data.speed);
        }

        canvas.restoreToCount(saved);
        return animating;
    }

    private static Rect alertViewport(Rect area, Rect safe, float density, boolean right) {
        int margin = Math.round(12 * density);
        Rect viewport = new Rect(safe);
        viewport.offset(-area.left, -area.top);
        viewport.inset(margin, margin);
        if (right) viewport.left = viewport.centerX();
        else viewport.right = viewport.centerX();
        return viewport;
    }

    private OverlayPlacement.Result placeRail(Rect viewport, Rect safe, float alertWidth, float alertHeight,
                                              float density, boolean right, int gap, List<Rect> cards, Rect occupied) {
        if (viewport.isEmpty()) return null;
        float unit = Math.min(density * settings.alertScale / 100f, Math.min(viewport.width() / alertWidth,
                Math.min(viewport.height(), safe.height() * 0.72f) / alertHeight));
        int width = (int) Math.ceil(alertWidth * unit), height = (int) Math.ceil(alertHeight * unit);
        int left = right ? viewport.right - width : viewport.left;
        int top = viewport.top + (viewport.height() - height) / 2;
        Rect requested = new Rect(left, top, left + width, top + height);
        float minimum = Math.min(1f, density * (OverlaySettings.ALERT_SCALES[0] / 100f) / unit);
        OverlayPlacement.Result placement = alertPlacement.fit(viewport, requested, right, minimum, gap, cards, occupied);
        return placement == null ? null : new OverlayPlacement.Result(placement.bounds, unit * placement.scale);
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
}
