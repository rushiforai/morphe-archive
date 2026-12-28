package app.schweizerle.extension.beeper.settings;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.os.SystemClock;

import app.schweizerle.extension.beeper.Bubbles;
import app.schweizerle.extension.beeper.DayPill;
import app.schweizerle.extension.beeper.Horizon;
import app.schweizerle.extension.beeper.Landscape;
import app.schweizerle.extension.beeper.Optics;
import app.schweizerle.extension.beeper.ReplyPuck;
import app.schweizerle.extension.beeper.RowGlass;
import app.schweizerle.extension.beeper.ScenePainter;
import app.schweizerle.extension.beeper.Surfaces;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** An open chat in dp. Its bubbles bend the scene like in Beeper, also while one is being pulled. */
final class ChatArt {
    static final float AVATAR_X = 64f, AVATAR_Y = 42f;
    static final int DAY = 24 * 60;
    static final String[] DAYS = {"Heute", "Gestern", "Mittwoch", "Dienstag"};
    /** How far a message has to be pulled for an answer. */
    static final float PULL_DP = 62f;
    private static final float MARGIN = 14f, PAD = 14f, LINE = 20f, GAP = 10f;
    private static final float DATE_TOP = StageArt.HEADER + 10, DATE_HEIGHT = 25f, COMPOSER = 62f, DIVIDER = 34f, CORNER = 18f;
    private static final float SWEEP_MS = 680f, POP_MS = 420f, DAWN_MS = 1100f;
    /** From the newest message upwards. Null stands for the line above new messages. */
    private static final Message[] MESSAGES = {
            new Message(false, "In zwanzig Minuten.", "Es gibt wieder Zimtschnecken!"),
            null,
            new Message(true, "Bin dabei. Wann?"),
            new Message(false, "Kaffee am Hafen?"),
            new Message(true, "Endlich Wochenende"),
            new Message(false, "Na, schon wach?")};

    private static final class Message {
        final boolean own;
        final String[] lines;

        Message(boolean own, String... lines) {
            this.own = own;
            this.lines = lines;
        }

        float height() {
            return lines.length * LINE + 20;
        }
    }

    private final StageArt a;
    private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape = new Path();
    private final RectF box = new RectF();
    private final ScenePainter.Pane pane = new ScenePainter.Pane();
    /** Minutes since midnight today. Negative values are the days before. */
    float clock = 18 * 60 + 42;
    float pull;
    boolean armed;
    long armedAt, sweptAt, dawnAt;
    /** Shows the small elements instead of the messages. */
    boolean detailed;
    final DetailArt details;

    ChatArt(StageArt art) {
        a = art;
        details = new DetailArt(art, this);
        icon.setStyle(Paint.Style.STROKE);
        icon.setStrokeWidth(1.9f);
        icon.setStrokeCap(Paint.Cap.ROUND);
        icon.setStrokeJoin(Paint.Join.ROUND);
    }

    RectF date(float w) {
        return new RectF(w / 2 - 60, DATE_TOP - 6, w / 2 + 60, DATE_TOP + DATE_HEIGHT + 6);
    }

    RectF bubbles(float w, float h) {
        float bottom = h - COMPOSER - GAP;
        float top = bottom - MESSAGES[0].height() - DIVIDER - 2 * GAP - MESSAGES[2].height();
        return new RectF(6, Math.max(DATE_TOP + DATE_HEIGHT + 4, top - 6), w - 6, bottom + 6);
    }

    /** Upper edge of what is new: the line above it and the newest message. */
    float newest(float h) {
        return h - COMPOSER - GAP - MESSAGES[0].height() - GAP - DIVIDER;
    }

    /** Whether something small is still moving: the light on the date, the drop or the dawn. */
    boolean isBusy() {
        long now = SystemClock.uptimeMillis();
        return now - sweptAt < SWEEP_MS || armed && now - armedAt < POP_MS || now - dawnAt < DAWN_MS;
    }

    void draw(Canvas c, Draft d, float w, float h) {
        header(c, d, w);
        String scene = StageArt.scene(d, Tool.Screen.CHAT);
        boolean bends = scene != null && StageArt.glass(d) && c.isHardwareAccelerated()
                && !Optics.CLEAR.equals(FINISH.get(d));
        if (bends) a.painter.scene(scene, a.look, w, h, 1f, a.motion, AVATAR_X, AVATAR_Y, 1f);
        pane.depth = DEPTH.get(d);
        pane.prism = Optics.PRISM.equals(FINISH.get(d));
        float bottom = h - COMPOSER - GAP;
        if (detailed) details.draw(c, d, w, h, bottom, StageArt.HEADER, bends);
        for (int i = 0; !detailed && i < MESSAGES.length; i++) {
            Message message = MESSAGES[i];
            float height = message == null ? DIVIDER : message.height();
            if (bottom - height < DATE_TOP + DATE_HEIGHT + 4) break;
            if (message == null) divider(c, d, bottom - height, w);
            else bubble(c, d, message, bottom - height, w, h, bends, i == 0 ? pull * PULL_DP : 0);
            bottom -= height + GAP;
        }
        // The date only floats while the chat scrolls.
        if (!detailed) capsule(c, d, w);
        composer(c, d, w, h);
        if (detailed) details.held(c, d, w, h);
    }

    private void header(Canvas c, Draft d, float w) {
        if (!StageArt.seeThrough(d) || StageArt.scene(d, Tool.Screen.CHAT) == null) {
            a.fill.setColor(a.surface);
            c.drawRect(0, 0, w, StageArt.HEADER, a.fill);
        }
        icon.setColor(a.ink);
        c.drawLine(27, 35, 20, 42, icon);
        c.drawLine(20, 42, 27, 49, icon);
        a.portrait(c, d, AVATAR_X, AVATAR_Y, 19, 0);
        a.label(c, Contacts.NAMES[0], 94, 40, 17, a.ink, true);
        a.label(c, "WhatsApp", 94, 57, 12.5f, a.secondary, false);
        a.fill.setColor(a.ink);
        for (int i = -1; i <= 1; i++) c.drawCircle(w - 26, 42 + 6.5f * i, 1.9f, a.fill);
    }

    private void bubble(Canvas c, Draft d, Message message, float top, float w, float h, boolean bends, float shift) {
        a.text.setTextSize(15);
        float width = 0;
        for (String line : message.lines) width = Math.max(width, a.text.measureText(line));
        width += 2 * PAD;
        float left = message.own ? w - MARGIN - width : MARGIN + shift, height = message.height();
        if (shift > 0) puck(c, d, MARGIN + 18, top + height / 2);
        int letters = body(c, d, message.own, new RectF(left, top, left + width, top + height), w, h, bends);
        for (int i = 0; i < message.lines.length; i++) {
            a.label(c, message.lines[i], left + PAD, top + 25 + LINE * i, 15, letters, false);
        }
    }

    /** An empty bubble. Returns the colour for what is written on it. */
    int body(Canvas c, Draft d, boolean own, RectF place, float w, float h, boolean bends) {
        float left = place.left, top = place.top, width = place.width(), height = place.height();
        boolean glass = StageArt.glass(d);
        String tint = BUBBLE_TINT.get(d);
        boolean theme = Bubbles.THEME.equals(tint);
        float opacity = OWN_BUBBLE_OPACITY.get(d);
        int color = !own ? glass ? alpha(a.surface, SURFACE_OPACITY.get(d)) : a.surface
                : !theme ? Bubbles.tinted(tint, a.dark, glass ? opacity : 1f)
                : glass ? Bubbles.own(a.primary, a.base, opacity)
                : RowGlass.blend(a.primary, a.base, Bubbles.SOLID_OWN_DEPTH);
        // The same decision as in the chat: Beeper's own ink on strong colour, else what reads best.
        boolean light = !own ? a.dark : theme && (!glass || opacity >= .75f) ? !a.dark
                : theme ? Bubbles.takesLightText(color, a.base) : a.dark;
        float radius = Math.min(height / 2, CORNER * CORNER_SCALE.get(d));
        box.set(0, 0, width, height);
        shape.rewind();
        shape.addRoundRect(box, radius, radius, Path.Direction.CW);
        c.save();
        c.translate(left, top);
        if (bends) {
            pane.radius = radius;
            a.painter.bend(c, shape, box, pane, left, top);
        }
        a.fill.setShader(null);
        a.fill.setColor(color);
        c.drawPath(shape, a.fill);
        if (glass) {
            Optics.illuminate(c, shape, box, radius, 1f, own ? color : a.primary, light, FINISH.get(d),
                    DEPTH.get(d), 1 - (top + height / 2) / h);
        }
        c.restore();
        return own ? light ? 0xfff5f8ff : 0xff14212d : a.ink;
    }

    private void divider(Canvas c, Draft d, float top, float w) {
        a.text.setTextSize(12.5f);
        String title = "Neue Nachrichten";
        float width = a.text.measureText(title), y = top + DIVIDER / 2;
        if (!DayPill.ORIGINAL.equals(DAY_STYLE.get(d))) {
            float t = Landscape.motion(true) ? Math.min(1f, (SystemClock.uptimeMillis() - dawnAt) / DAWN_MS) : 1f;
            c.save();
            c.translate(0, top);
            Horizon.paint(c, w, DIVIDER, a.base, RowGlass.onPaper(Contacts.tone(0), a.base), t);
            c.restore();
        }
        a.fill.setColor(alpha(a.primary, .5f));
        c.drawRect(MARGIN, y - .5f, (w - width) / 2 - 10, y + .5f, a.fill);
        c.drawRect((w + width) / 2 + 10, y - .5f, w - MARGIN, y + .5f, a.fill);
        a.label(c, title, (w - width) / 2, y + 4.5f, 12.5f, a.primary, false);
    }

    private void capsule(Canvas c, Draft d, float w) {
        String style = DAY_STYLE.get(d), day = DAYS[Math.min(DAYS.length - 1, -Math.floorDiv((int) Math.floor(clock), DAY))];
        a.text.setTextSize(13);
        float width = a.text.measureText(day) + 34;
        c.save();
        c.translate((w - width) / 2, DATE_TOP);
        if (DayPill.ORIGINAL.equals(style)) {
            a.fill.setColor(a.surface);
            c.drawRoundRect(0, 0, width, DATE_HEIGHT, 8, 8, a.fill);
        } else {
            float sweep = sweptAt == 0 || !Landscape.motion(true) ? 1f
                    : Math.min(1f, (SystemClock.uptimeMillis() - sweptAt) / SWEEP_MS);
            DayPill.capsule(c, width, DATE_HEIGHT, a.base, RowGlass.onPaper(Contacts.tone(0), a.base), style, clock, sweep);
        }
        a.label(c, day, 17, 17.3f, 13, a.ink, true);
        c.restore();
    }

    /** The drop behind a pulled message. */
    void puck(Canvas c, Draft d, float x, float y) {
        if (!REPLY.get(d)) return;
        float pop = armed ? Math.min(1f, (SystemClock.uptimeMillis() - armedAt) / POP_MS) : 0f;
        c.save();
        c.translate(x - 18, y - 18);
        ReplyPuck.paint(c, 36, 36, a.base, RowGlass.onPaper(Contacts.tone(0), a.base), Math.min(1f, pull), armed, pop);
        icon.setColor(a.ink);
        icon.setAlpha(Math.round(255 * Math.min(1f, pull * 1.4f)));
        c.drawLine(12, 17, 17, 12, icon);
        c.drawLine(12, 17, 17, 22, icon);
        c.drawLine(12, 17, 20, 17, icon);
        c.drawArc(16, 17, 24, 25, -90, 90, false, icon);
        icon.setAlpha(255);
        c.restore();
    }

    private void composer(Canvas c, Draft d, float w, float h) {
        float radius = Math.min(23, CORNER * CORNER_SCALE.get(d));
        a.rect.set(12, h - COMPOSER, w - 12, h - COMPOSER + 48);
        if (StageArt.glass(d)) Surfaces.previewDock(c, a.rect, radius, a.base, a.primary);
        a.fill.setShader(null);
        a.fill.setColor(StageArt.glass(d) ? alpha(a.surface, .45f * SURFACE_OPACITY.get(d)) : a.surface);
        c.drawRoundRect(a.rect, radius, radius, a.fill);
        float y = a.rect.centerY();
        icon.setColor(a.ink);
        c.drawLine(28, y, 40, y, icon);
        c.drawLine(34, y - 6, 34, y + 6, icon);
        a.label(c, "Nachricht", 56, y + 5, 15, a.secondary, false);
        icon.setColor(a.primary);
        c.drawLine(w - 34, y + 7, w - 34, y - 7, icon);
        c.drawLine(w - 40, y - 1, w - 34, y - 7, icon);
        c.drawLine(w - 28, y - 1, w - 34, y - 7, icon);
    }

    private static int alpha(int color, float a) {
        return (Math.round(255 * a) << 24) | (color & 0xffffff);
    }
}
