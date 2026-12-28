package app.schweizerle.extension.beeper.settings;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import app.schweizerle.extension.beeper.MenuSurface;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** Beeper's settings list with an open dropdown, in dp. */
final class MenuArt {
    private static final String[] ITEMS = {"Darstellung", "Konten", "Benachrichtigungen", "Speicher", "Datenschutz", "Hilfe"};
    private static final String[] ENTRIES = {"Alle anzeigen", "Ungelesen zuerst", "Stumm ans Ende"};
    private static final float TOP = 86f, TILE = 60f, ENTRY = 46f, POPUP_TOP = 58f, POPUP_WIDTH = 188f;
    private static final float CORNER = 13f, MAX_CORNER = 22f;

    /** How far the dropdown has opened, from 0 to 1. */
    float open = 1;
    private final StageArt a;

    MenuArt(StageArt art) {
        a = art;
    }

    static RectF tiles(float w) {
        return new RectF(12, TOP, w - 12, TOP + ITEMS.length * TILE);
    }

    static RectF popup(float w) {
        return new RectF(w - 16 - POPUP_WIDTH, POPUP_TOP, w - 16, POPUP_TOP + ENTRIES.length * ENTRY + 12);
    }

    void draw(Canvas c, Draft d, float w) {
        a.label(c, "Einstellungen", 20, 49, 22, a.ink, true);
        a.fill.setColor(a.ink);
        for (int i = -1; i <= 1; i++) c.drawCircle(w - 26, 42 + 6.5f * i, 1.9f, a.fill);
        float corner = Math.min(MAX_CORNER, CORNER * CORNER_SCALE.get(d)), amount = MENU_TINT.get(d);
        for (int i = 0; i < ITEMS.length; i++) {
            float y = TOP + TILE * i;
            RectF box = new RectF(12, y, w - 12, y + TILE - 3);
            if (MenuSurface.LIST.equals(TILES.get(d))) {
                MenuSurface.listTile(c, box, 1, corner * .7f, LIST_STYLE.get(d), amount, a.base, a.primary);
            } else {
                MenuSurface.render(c, box, 1, corner * .7f, false, TILES.get(d), amount, a.base, a.primary);
            }
            a.label(c, ITEMS[i], 70, box.centerY() + 5, 15, a.ink, false);
            glyph(c, i, 40, box.centerY());
        }
        if (open <= 0) return;
        RectF popup = popup(w);
        float scale = .82f + .18f * open;
        c.saveLayerAlpha(null, Math.round(255 * open));
        c.scale(scale, scale, popup.right, popup.top);
        drawPopup(c, d, popup, corner, amount);
        c.restore();
    }

    private void glyph(Canvas c, int item, float x, float y) {
        Paint p = a.fill;
        p.setShader(null);
        p.setColor(a.ink);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f);
        p.setStrokeCap(Paint.Cap.ROUND);
        if (item == 0) {
            for (int n = -1; n <= 1; n++) {
                float knob = n == 0 ? x + 4 : x - 3;
                c.drawLine(x - 9, y + n * 6, knob - 2, y + n * 6, p);
                c.drawLine(knob + 2, y + n * 6, x + 9, y + n * 6, p);
                c.drawCircle(knob, y + n * 6, 2, p);
            }
        } else if (item == 1) {
            c.drawCircle(x, y - 4, 4, p);
            c.drawArc(x - 8, y + 2, x + 8, y + 13, 180, 180, false, p);
        } else if (item == 2) {
            c.drawArc(x - 6, y - 8, x + 6, y + 6, 180, 180, false, p);
            c.drawLine(x - 6, y - 1, x - 8, y + 5, p);
            c.drawLine(x + 6, y - 1, x + 8, y + 5, p);
            c.drawLine(x - 8, y + 5, x + 8, y + 5, p);
            c.drawPoint(x, y + 8.5f, p);
        } else if (item == 4) {
            c.drawRoundRect(x - 7, y - 2, x + 7, y + 8, 2.5f, 2.5f, p);
            c.drawArc(x - 4.5f, y - 9.5f, x + 4.5f, y + 1, 180, 180, false, p);
            c.drawLine(x - 4.5f, y - 4, x - 4.5f, y - 2, p);
            c.drawLine(x + 4.5f, y - 4, x + 4.5f, y - 2, p);
        } else if (item == 5) {
            c.drawCircle(x, y, 8.5f, p);
            c.drawArc(x - 2.8f, y - 5, x + 2.8f, y + .6f, 180, 230, false, p);
            c.drawPoint(x, y + 4.4f, p);
        } else {
            for (int n = -1; n <= 1; n++) c.drawRoundRect(x - 9, y + 6 * n - 1.8f, x + 9, y + 6 * n + 1.8f, 1.4f, 1.4f, p);
        }
        p.setStyle(Paint.Style.FILL);
    }

    private void drawPopup(Canvas c, Draft d, RectF box, float corner, float amount) {
        Paint p = a.fill;
        p.setColor(a.base);
        p.setShadowLayer(14, 0, 6, a.dark ? 0x90000000 : 0x401b2940);
        c.drawRoundRect(box, corner, corner, p);
        p.clearShadowLayer();
        MenuSurface.render(c, box, 1, corner, true, POPUP.get(d), amount, a.base, a.primary);
        for (int i = 0; i < ENTRIES.length; i++) {
            a.label(c, ENTRIES[i], box.left + 20, box.top + 6 + ENTRY * i + 28, 15, i == 0 ? a.primary : a.ink, i == 0);
        }
    }
}
