package app.schweizerle.extension.beeper.settings;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

import app.schweizerle.extension.beeper.RowTint;

/** Invented people for the stage, with drawn portraits. The studio never shows real chats. */
final class Contacts {
    static final String[] NAMES = {"Mila", "Boulderclub", "Tom", "Aylin", "WG Sonnenseite", "Noah", "Lesekreis"};
    static final String[] MESSAGES = {"Es gibt wieder Zimtschnecken!", "Heute wieder um sieben?", "Perfekt, bis später!",
            "Die Fotos sind da", "Wer hat den Kellerschlüssel?", "Das Album musst du hören", "Kapitel neun bis Sonntag"};
    static final String[] TIMES = {"18:42", "17:56", "16:02", "15:20", "13:47", "11:08", "Gestern"};
    static final int[] UNREAD = {2, 0, 0, 1, 0, 0, 0};
    static final int[] NETWORKS = {0xff46d18f, 0xff77baff, 0xff77baff, 0xffd98cf0, 0xff46d18f, 0xffb0a4ff, 0xff46d18f};
    private static final int[] GROUND = {0xfff8a783, 0xff74b6b0, 0xffafa3eb, 0xffe57d96, 0xfff1c766, 0xff4f7fd0, 0xff8fb573};
    private static final int[] DETAIL = {0xff335b78, 0xffffefbf, 0xffe79770, 0xff5d3b8c, 0xffb7533c, 0xfff2b84f, 0xfffff3dc};
    static final int COUNT = NAMES.length;
    private static final int[] TONES = new int[COUNT], ECHOES = new int[COUNT];
    private static final float RADIUS = 22f;
    private static final int PICTURE_PX = 264;
    private static Bitmap portrait;

    static {
        for (int i = 0; i < COUNT; i++) {
            TONES[i] = RowTint.harmonize(GROUND[i], RowTint.PRIMARY_VALUE);
            ECHOES[i] = RowTint.harmonize(DETAIL[i], RowTint.SECONDARY_VALUE);
        }
    }

    private Contacts() {
    }

    static int tone(int i) {
        return TONES[i % COUNT];
    }

    static int echo(int i) {
        return ECHOES[i % COUNT];
    }

    /** The first contact's picture, as Beeper would find it in its cache. */
    static Bitmap portrait() {
        if (portrait == null) {
            portrait = Bitmap.createBitmap(PICTURE_PX, PICTURE_PX, Bitmap.Config.ARGB_8888);
            portrait.eraseColor(GROUND[0]);
            Canvas c = new Canvas(portrait);
            c.scale(PICTURE_PX / 44f, PICTURE_PX / 44f);
            draw(c, 22, 22, RADIUS, 0, new Paint(Paint.ANTI_ALIAS_FLAG), new Path());
        }
        return portrait;
    }

    static void draw(Canvas c, float x, float y, float radius, int contact, Paint p, Path path) {
        int i = contact % COUNT;
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        c.save();
        c.translate(x, y);
        c.scale(radius / RADIUS, radius / RADIUS);
        path.rewind();
        path.addCircle(0, 0, RADIUS, Path.Direction.CW);
        c.clipPath(path);
        p.setColor(GROUND[i]);
        c.drawCircle(0, 0, RADIUS + 1, p);
        switch (i) {
            case 0:
                person(c, p, 0xff522639, DETAIL[i], 0xffffce9e, true);
                break;
            case 1:
                hills(c, p, path);
                break;
            case 2:
                person(c, p, 0xff302949, 0xff624684, 0xffe79770, false);
                break;
            case 3:
                p.setColor(0xff2b1a2b);
                c.drawCircle(1, -17, 5.5f, p);
                person(c, p, 0xff2b1a2b, DETAIL[i], 0xffd99a72, false);
                break;
            case 4:
                house(c, p, path);
                break;
            case 5:
                person(c, p, 0xffd98a3d, DETAIL[i], 0xfff6c7a2, false);
                p.setColor(0xffd98a3d);
                c.drawRoundRect(-7, 4, 8, 13, 7, 7, p);
                break;
            default:
                book(c, p, path);
                break;
        }
        c.restore();
    }

    private static void person(Canvas c, Paint p, int hair, int shirt, int skin, boolean longHair) {
        p.setColor(hair);
        c.drawRoundRect(-13, -16, 12, longHair ? 15 : 2, 12, 12, p);
        p.setColor(shirt);
        c.drawCircle(0, 25, 16, p);
        p.setColor(skin);
        c.drawRoundRect(-4, 1, 4, 13, 4, 4, p);
        c.drawOval(-9, -11, 10, 9, p);
        p.setColor(hair);
        c.drawOval(-12, -14, 6, -6, p);
        c.drawCircle(-2, -1, 1.15f, p);
        c.drawCircle(6, -1, 1.15f, p);
    }

    private static void hills(Canvas c, Paint p, Path path) {
        p.setColor(0xffffefbf);
        c.drawCircle(9, -8, 6, p);
        path.rewind();
        path.moveTo(-26, 12);
        path.lineTo(-7, -13);
        path.lineTo(5, 6);
        path.lineTo(12, -3);
        path.lineTo(28, 13);
        path.lineTo(0, 36);
        path.close();
        p.setColor(0xff20404d);
        c.drawPath(path, p);
    }

    private static void house(Canvas c, Paint p, Path path) {
        p.setColor(0xfffff1cf);
        c.drawRect(-10, -1, 10, 16, p);
        path.rewind();
        path.moveTo(-14, 0);
        path.lineTo(0, -14);
        path.lineTo(14, 0);
        path.close();
        p.setColor(0xffb7533c);
        c.drawPath(path, p);
        c.drawRect(-3, 6, 3, 16, p);
        p.setColor(0xff5d8a4f);
        c.drawRect(-24, 14, 24, 24, p);
    }

    private static void book(Canvas c, Paint p, Path path) {
        p.setColor(0xfffff3dc);
        for (int side = -1; side <= 1; side += 2) {
            path.rewind();
            path.moveTo(0, -7);
            path.quadTo(side * 7, -12, side * 14, -8);
            path.lineTo(side * 14, 8);
            path.quadTo(side * 7, 4, 0, 9);
            path.close();
            c.drawPath(path, p);
        }
        p.setColor(0xff4f7048);
        c.drawRect(-.7f, -7, .7f, 9, p);
        for (int line = 0; line < 3; line++) {
            c.drawRect(-11, -5 + 4 * line, -3.5f, -4 + 4 * line, p);
            c.drawRect(3.5f, -5 + 4 * line, 11, -4 + 4 * line, p);
        }
    }
}
