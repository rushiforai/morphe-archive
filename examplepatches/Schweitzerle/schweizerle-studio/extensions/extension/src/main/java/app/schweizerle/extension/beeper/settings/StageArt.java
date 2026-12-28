package app.schweizerle.extension.beeper.settings;

import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;

import app.schweizerle.extension.beeper.Badges;
import app.schweizerle.extension.beeper.ChatMotion;
import app.schweizerle.extension.beeper.InboxFinish;
import app.schweizerle.extension.beeper.InboxHeader;
import app.schweizerle.extension.beeper.Optics;
import app.schweizerle.extension.beeper.ParticleLayer;
import app.schweizerle.extension.beeper.RowGlass;
import app.schweizerle.extension.beeper.ScenePainter;
import app.schweizerle.extension.beeper.SchemeColors;
import app.schweizerle.extension.beeper.Surfaces;

import static app.schweizerle.extension.beeper.settings.Options.*;

/**
 * Draws one of Beeper's screens from a draft, with the same code Beeper gets. All sizes are in dp,
 * so the stage shows natural size and a card shows the same picture smaller.
 */
final class StageArt {
    static final float HEADER = ParticleLayer.PREVIEW_HEADER, ROW = 72f;
    /** The list scrolls through this many rows. */
    static final int ROWS = 14;
    private static final float TOP_INSET = 10f, GROUND = 88f, MELT_FOOT = 34f;
    private static final int FALLBACK_ACCENT = 0xffa6d9fc;

    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint melt = new Paint();
    final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    final Path path = new Path();
    final RectF rect = new RectF();
    final ScenePainter painter = new ScenePainter();
    final ScenePainter.Look look = new ScenePainter.Look();
    final ChatMotion.Motion motion = new ChatMotion.Motion();
    int primary, base, ink, surface, secondary;
    boolean dark;
    /** Draws the current picture once more when a part of it had not been ready. May run on any thread. */
    Runnable redraw = () -> { };
    /** Dp the inbox has been scrolled. */
    float scroll;
    /** Clock of the inbox scene. It rests like in Beeper while nobody touches the list. */
    long inboxClock;

    private final InboxHeader header = new InboxHeader();
    private final InboxFinish.Look decor = new InboxFinish.Look();
    private final RowGlass.Sample[] samples = new RowGlass.Sample[ROWS];
    private final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    final ChatArt chat = new ChatArt(this);
    final MenuArt menus = new MenuArt(this);
    private final OverviewArt overview = new OverviewArt(this);

    StageArt(boolean night) {
        painter.portrait(Contacts.portrait());
        melt.setBlendMode(BlendMode.DST_IN);
        for (int i = 0; i < ROWS; i++) samples[i] = new RowGlass.Sample();
        theme(night);
    }

    /** Beeper's own colours if this is the theme it shows, otherwise a matching counterpart. */
    void theme(boolean night) {
        int known = SchemeColors.primaryColor(), accent = known == 0 ? FALLBACK_ACCENT : known;
        if (known != 0 && SchemeColors.isKnown() && SchemeColors.isDark() == night) {
            primary = accent;
            base = SchemeColors.baseColor();
        } else {
            float[] hsv = new float[3];
            Color.colorToHSV(accent, hsv);
            hsv[1] = night ? Math.min(.42f, hsv[1]) : Math.max(.62f, hsv[1]);
            hsv[2] = night ? .97f : .56f;
            primary = Color.HSVToColor(hsv);
            base = RowGlass.blend(night ? 0xff10141b : 0xfffbfcfe, primary, .035f);
        }
        dark = night;
        ink = dark ? 0xfff5f8ff : 0xff19232d;
        surface = RowGlass.blend(base, primary, .12f);
        secondary = RowGlass.blend(ink, base, .2f);
    }

    static boolean seeThrough(Draft d) {
        return Build.VERSION.SDK_INT >= 33 && GLASS_BARS.get(d);
    }

    static boolean glass(Draft d) {
        return Surfaces.MATERIAL_GLASS.equals(MATERIAL.get(d));
    }

    /** The scene behind a screen, or null where Beeper's plain colour stays. */
    static String scene(Draft d, Tool.Screen screen) {
        if (Build.VERSION.SDK_INT < 33 || screen == Tool.Screen.MENUS) return null;
        String scene = screen == Tool.Screen.CHAT ? BACKDROP.get(d) ? CHAT_SCENE.get(d) : null
                : GLASS_BARS.get(d) ? LIST_BACKGROUND.get(d) : null;
        return ScenePainter.NONE.equals(scene) ? null : scene;
    }

    /** Draws a screen of w by h dp. Still pictures do not move with the clock. */
    void draw(Canvas c, Draft d, Tool.Screen screen, float w, float h, boolean live) {
        if (screen == Tool.Screen.LOOKS) {
            overview.draw(c, d, w, h, live);
            return;
        }
        sampled(d, () -> {
            backdrop(c, d, screen, w, h, live);
            if (screen == Tool.Screen.INBOX) {
                ground(c, d, w, h);
                inbox(c, d, w, h);
            } else if (screen == Tool.Screen.CHAT) {
                chat.draw(c, d, w, h);
            } else {
                menus.draw(c, d, w);
            }
        });
    }

    /** The top of the inbox and the end of a chat on one card. Their grounds melt into each other. */
    void pair(Canvas c, Draft d, float w, float h) {
        float seam = chat.newest(h), chats = HEADER + ROW * Math.max(1, (int) ((seam - HEADER) / ROW));
        melt.setShader(new LinearGradient(0, HEADER + ROW, 0, seam, Color.BLACK, Color.TRANSPARENT, Shader.TileMode.CLAMP));
        sampled(d, () -> {
            backdrop(c, d, Tool.Screen.CHAT, w, h, false);
            c.save();
            c.clipRect(0, seam, w, h);
            chat.draw(c, d, w, h);
            c.restore();
            c.saveLayer(0, 0, w, seam, null);
            backdrop(c, d, Tool.Screen.INBOX, w, h, false);
            ground(c, d, w, seam + MELT_FOOT);
            // Further than the layer, whose last row of pixels may only be covered in part.
            c.drawRect(0, 0, w, h, melt);
            c.restore();
            c.save();
            c.clipRect(0, 0, w, chats);
            inbox(c, d, w, h);
            c.restore();
        });
    }

    /** Runs with the colours and the glass of a draft instead of the saved ones. */
    private void sampled(Draft d, Runnable drawing) {
        SchemeColors.sample(base);
        Optics.sample(glass(d) ? FINISH.get(d) : Optics.CLEAR, DEPTH.get(d));
        try {
            drawing.run();
        } finally {
            SchemeColors.sample(0);
            Optics.sample(null, 0);
        }
    }

    /** Only colour and scene. */
    void backdrop(Canvas c, Draft d, Tool.Screen screen, float w, float h, boolean live) {
        fill.setShader(null);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(base);
        c.drawRect(0, 0, w, h, fill);
        String scene = scene(d, screen);
        // The small elements of a chat shine in these colours without a scene, too.
        if (scene == null && screen == Tool.Screen.CHAT) look.lightFrom(Contacts.portrait(), primary);
        if (scene == null || !c.isHardwareAccelerated()) return;
        describe(d, screen, scene, live);
        painter.draw(c, scene, look, w, h, 1f, motion, ChatArt.AVATAR_X, ChatArt.AVATAR_Y, 1f);
    }

    private void describe(Draft d, Tool.Screen screen, String scene, boolean live) {
        boolean inChat = screen == Tool.Screen.CHAT;
        look.base = base;
        look.opacity = (!inChat ? LIST_OPACITY : ScenePainter.needsPicture(scene) ? STRENGTH : PRINT_OPACITY).get(d);
        look.grain = GRAIN.get(d);
        look.blur = BLUR.get(d);
        look.saturation = SATURATION.get(d);
        look.brightness = BRIGHTNESS.get(d);
        look.drift = live && (!inChat || DRIFT.get(d));
        look.clock = inChat ? -1 : inboxClock;
        if (inChat) look.lightFrom(Contacts.portrait(), primary);
        else look.lightFrom(primary);
    }

    float maxScroll(float h) {
        return Math.max(0, HEADER + ROWS * ROW - h);
    }

    /** What lies between the scene and the chats. */
    private void ground(Canvas c, Draft d, float w, float h) {
        if (seeThrough(d)) drawHeader(c, d, w);
        decor(c, d, w, h);
    }

    private void inbox(Canvas c, Draft d, float w, float h) {
        c.save();
        c.clipRect(0, HEADER, w, h);
        int first = (int) (scroll / ROW);
        for (int i = first; i < ROWS && HEADER + i * ROW - scroll < h; i++) row(c, d, i, HEADER + i * ROW - scroll, w);
        c.restore();
        label(c, "Postfach", 20, 49, 22, ink, true);
        fill.setStyle(Paint.Style.STROKE);
        fill.setStrokeWidth(1.9f);
        fill.setStrokeCap(Paint.Cap.ROUND);
        fill.setColor(ink);
        c.drawCircle(w - 66, 40, 7, fill);
        c.drawLine(w - 61, 45, w - 55.5f, 50.5f, fill);
        fill.setStyle(Paint.Style.FILL);
        for (int i = -1; i <= 1; i++) c.drawCircle(w - 26, 42 + 6.5f * i, 1.9f, fill);
    }

    private void drawHeader(Canvas c, Draft d, float w) {
        // The two uppermost chats colour the header and hand over while the list scrolls.
        float at = scroll / ROW;
        int first = (int) at;
        float part = at - first;
        header.draw(c, w, TOP_INSET, 1, base, primary, BAR_STYLE.get(d), 1f,
                RowGlass.blend(Contacts.tone(first), Contacts.tone(first + 1), part),
                RowGlass.blend(Contacts.tone(first + 1), Contacts.tone(first + 2), part),
                HEADER_LIGHT.get(d), HEADER_REACH.get(d));
    }

    /** The decor behind header and list. Its ground is the lower edge of the screen. */
    void decor(Canvas c, Draft d, float w, float h) {
        if (!seeThrough(d)) return;
        boolean link = LINK_FINISH.get(d);
        decor.list = INBOX_FINISH.get(d);
        decor.listDetail = INBOX_DETAIL.get(d);
        decor.header = link ? decor.list : HEADER_FINISH.get(d);
        decor.headerDetail = link ? decor.listDetail : HEADER_DETAIL.get(d);
        decor.base = base;
        decor.accent = primary;
        decor.split = HEADER;
        decor.ground = h;
        decor.redraw = redraw;
        InboxFinish.draw(c, decor, w, h);
    }

    private void row(Canvas c, Draft d, int index, float top, float w) {
        int i = index % Contacts.COUNT;
        String style = LIST_STYLE.get(d);
        boolean unread = Contacts.UNREAD[i] > 0, styled = !RowGlass.LIST_OFF.equals(style);
        float mix = PROFILE_MIX.get(d), y = top + ROW / 2;
        int tone = RowGlass.onPaper(Contacts.tone(i), base);
        if (styled) {
            samples[index].draw(c, top, w, ROW, style, tone, RowGlass.onPaper(Contacts.echo(i), base),
                    LIST_TINT.get(d), mix, unread, base, primary);
        }
        portrait(c, d, 46, y, 24, i);
        label(c, Contacts.NAMES[i], 84, y - 4, 16, ink, unread);
        label(c, Contacts.MESSAGES[i], 84, y + 17, 14, secondary, false);
        text.setTextSize(12);
        float time = text.measureText(Contacts.TIMES[i]);
        label(c, Contacts.TIMES[i], w - 20 - time, y - 5, 12, unread ? primary : secondary, false);
        if (!unread) return;
        rect.set(w - 41, y + 4, w - 20, y + 24);
        if (styled) RowGlass.drawPreviewBadge(c, rect, RowGlass.blend(primary, tone, mix), primary, base);
        else {
            fill.setColor(primary);
            c.drawRoundRect(rect, 10, 10, fill);
        }
        label(c, String.valueOf(Contacts.UNREAD[i]), w - 34, y + 18.5f, 12, base, true);
    }

    void portrait(Canvas c, Draft d, float x, float y, float radius, int contact) {
        Contacts.draw(c, x, y, radius, contact, fill, path);
        String badge = BADGE_STYLE.get(d);
        if (Badges.STYLE_HIDDEN.equals(badge)) return;
        float at = radius * .72f;
        fill.setColor(Badges.STYLE_GLASS.equals(badge) ? Badges.ringColor() : base);
        c.drawCircle(x + at, y + at, radius * .36f, fill);
        fill.setColor(Contacts.NETWORKS[contact % Contacts.COUNT]);
        c.drawCircle(x + at, y + at, radius * .23f, fill);
    }

    void label(Canvas c, String s, float x, float y, float size, int color, boolean bold) {
        text.setTextSize(size);
        text.setTypeface(bold ? medium : Typeface.DEFAULT);
        text.setColor(color);
        c.drawText(s, x, y, text);
    }

    /** What lies at a point of the screen, or null. */
    Tool at(Tool.Screen screen, Draft d, float x, float y, float w, float h) {
        if (screen == Tool.Screen.INBOX) {
            RectF ground = area(Tool.DECOR, d, w, h);
            return y < HEADER ? Tool.HEADER : ground != null && ground.contains(x, y) ? Tool.DECOR : Tool.ROWS;
        }
        if (screen == Tool.Screen.CHAT && chat.detailed && y > HEADER && y < h - 62) return Tool.DETAILS;
        // An open dropdown lies on top of the tiles.
        if (screen == Tool.Screen.MENUS && menus.open > .5f && MenuArt.popup(w).contains(x, y)) return Tool.POPUP;
        for (Tool tool : screen.tools()) {
            RectF area = area(tool, d, w, h);
            if (area != null && area.contains(x, y)) return tool;
        }
        return screen == Tool.Screen.CHAT ? Tool.CHAT_SCENE : null;
    }

    /** The part of the screen a tool changes, or null if that is all of it. */
    RectF area(Tool tool, Draft d, float w, float h) {
        switch (tool) {
            case HEADER:
                return new RectF(0, 0, w, HEADER);
            case ROWS:
                return new RectF(0, HEADER, w, h);
            case DECOR:
                return InboxFinish.isGround(INBOX_FINISH.get(d)) ? new RectF(0, h - GROUND, w, h) : null;
            case BUBBLES:
                return chat.bubbles(w, h);
            case MOMENTS:
                return chat.date(w);
            case TILES:
                return MenuArt.tiles(w);
            case POPUP:
                return MenuArt.popup(w);
            default:
                return null;
        }
    }
}
