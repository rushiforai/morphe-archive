package app.schweizerle.extension.beeper.settings;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import app.schweizerle.extension.beeper.RowGlass;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** Three phones with Beeper's screens, because a look changes all of them at once. */
final class OverviewArt {
    /** Size in dp of the screens before they are made smaller. */
    static final float WIDTH = 330f, HEIGHT = 640f;
    /** The chat is in front. */
    private static final Tool.Screen[] BACK_TO_FRONT = {Tool.Screen.INBOX, Tool.Screen.MENUS, Tool.Screen.CHAT};
    private static final float MARGIN = 14f, CAPTION = 24f, SIDE_SCALE = .82f, MIDDLE_SHARE = .48f, GAP = 16f, CORNER = 30f;

    private final StageArt a;
    private final Path outline = new Path();
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);

    OverviewArt(StageArt art) {
        a = art;
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(1.2f);
    }

    /** Where a screen is shown on a stage of w by h dp. */
    static RectF phone(Tool.Screen screen, float w, float h) {
        float width = Math.min(w * MIDDLE_SHARE, (h - 2 * MARGIN - CAPTION) * WIDTH / HEIGHT);
        float x = w / 2, y = (h - CAPTION) / 2;
        if (screen != Tool.Screen.CHAT) {
            float small = width * SIDE_SCALE;
            float away = Math.min(w / 2 - MARGIN - small / 2, (width + small) / 2 + GAP);
            x += screen == Tool.Screen.INBOX ? -away : away;
            width = small;
        }
        float height = width * HEIGHT / WIDTH;
        return new RectF(x - width / 2, y - height / 2, x + width / 2, y + height / 2);
    }

    static Tool.Screen at(float x, float y, float w, float h) {
        for (int i = BACK_TO_FRONT.length - 1; i >= 0; i--) {
            RectF phone = phone(BACK_TO_FRONT[i], w, h);
            if (x >= phone.left && x <= phone.right && y >= phone.top && y <= phone.bottom + CAPTION) return BACK_TO_FRONT[i];
        }
        return null;
    }

    void draw(Canvas c, Draft d, float w, float h, boolean live) {
        a.fill.setShader(null);
        a.fill.setStyle(Paint.Style.FILL);
        a.fill.setColor(RowGlass.blend(a.base, a.dark ? 0xff000000 : a.ink, a.dark ? .35f : .07f));
        c.drawRect(0, 0, w, h, a.fill);
        for (Tool.Screen screen : BACK_TO_FRONT) phone(c, d, screen, phone(screen, w, h), live);
        RectF middle = phone(Tool.Screen.CHAT, w, h);
        for (Tool.Screen screen : BACK_TO_FRONT) caption(c, screen, middle, phone(screen, w, h));
    }

    /** All names stand on one line, each under the part of its phone that can be seen. */
    private void caption(Canvas c, Tool.Screen screen, RectF middle, RectF phone) {
        float x = screen == Tool.Screen.INBOX ? (phone.left + Math.min(phone.right, middle.left)) / 2
                : screen == Tool.Screen.MENUS ? (Math.max(phone.left, middle.right) + phone.right) / 2 : middle.centerX();
        a.text.setTextSize(12.5f);
        a.label(c, screen.title, x - a.text.measureText(screen.title) / 2, middle.bottom + 18, 12.5f, a.secondary, false);
    }

    private void phone(Canvas c, Draft d, Tool.Screen screen, RectF place, boolean live) {
        float scale = place.width() / WIDTH, corner = CORNER * scale;
        a.fill.setShader(null);
        a.fill.setColor(a.base);
        a.fill.setShadowLayer(16, 0, 6, a.dark ? 0xb0000000 : 0x55182838);
        c.drawRoundRect(place, corner, corner, a.fill);
        a.fill.clearShadowLayer();
        outline.rewind();
        outline.addRoundRect(place, corner, corner, Path.Direction.CW);
        c.save();
        c.clipPath(outline);
        c.translate(place.left, place.top);
        c.scale(scale, scale);
        a.draw(c, d, screen, WIDTH, HEIGHT, live);
        c.restore();
        edge.setColor(RowGlass.blend(a.base, a.ink, a.dark ? .24f : .18f));
        c.drawPath(outline, edge);
    }
}
