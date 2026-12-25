package dev.mozkey.bridge;

import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/** Draws every state of the register button into build/word-offer.png, to be looked at. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, qualifiers = "w400dp-h800dp-xxhdpi")
public class WordOfferViewTest {
    private static final int[] LIGHT =
        {0xFFEEF0F4, 0xFFFFFFFF, 0xFF1F1F23, 0xFFFFE3A3, 0xFF5A4100, 0xFF0B57D0, 0xFFFFFFFF};
    private static final int[] DARK =
        {0xFF1B1C21, 0xFF2D2F36, 0xFFE3E3E8, 0xFF5C4718, 0xFFFFD98A, 0xFFA8C7FA, 0xFF1B1C21};
    private static final int[] SCIENCE =
        {0xFF1C3177, 0xFF2E4488, 0xFFF0F1F6, 0xFF5C4718, 0xFFFFD98A, 0xFFF7BB25, 0xFF1C3177};

    /** The cursor blinks: both seen within two seconds. */
    @Test public void cursorBlinks() {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        WordOfferView v = new WordOfferView(a);
        a.setContentView(v);
        v.show(WordOffer.EDIT, "豊大", "", LIGHT, false);
        v.field(WordOffer.WORD, true, "豊大", 2, 2);
        StringBuilder seen = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            ShadowLooper.idleMainLooper(100, java.util.concurrent.TimeUnit.MILLISECONDS);
            v.measure(View.MeasureSpec.makeMeasureSpec(1164, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(144, View.MeasureSpec.EXACTLY));
            v.layout(0, 0, 1164, 144);
            Bitmap b = Bitmap.createBitmap(1164, 144, Bitmap.Config.ARGB_8888);
            v.draw(new Canvas(b));
            // Between the outline's sides, at the middle of the text's line.
            boolean on = false;
            for (int x = 260; x < 400; x++) on |= b.getPixel(x, 90) == LIGHT[5];
            seen.append(on ? '|' : '.');
        }
        System.out.println("cursor " + seen);
        assertTrue(seen.toString(), seen.indexOf("|") >= 0 && seen.lastIndexOf(".") >= 0);
    }

    @Test public void draws() throws Exception {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        float d = a.getResources().getDisplayMetrics().density;
        Object[][] rows = {
            {WordOffer.OFFER, "豊大", "ほうだい", 0}, {WordOffer.OFFER, "豊大", "", 0},
            {WordOffer.EDIT, "レイ・ペンバー", "れいぺんばー", 0}, {WordOffer.EDIT, "豊大", "", 0},
            {WordOffer.EDIT, "亜里沙研究会連合会議", "ありさけんきゅうかいれんごうかいぎ", 1},
            {WordOffer.DONE, "豊大", "ほうだい", 0},
            {WordOffer.OFFER, "豊大", "ほうだい", 1}, {WordOffer.OFFER, "亜里沙研究会連合", "ありさけんきゅうかいれんごう", 0},
            {WordOffer.HIDDEN, "東科学", "とうかがく", 0}, {WordOffer.HIDDEN, "東科学", "とうかがく", 1},
            // Two rows.
            {WordOffer.EDIT, "レイ・ペンバー", "れいぺんばー", 0}, {WordOffer.EDIT, "豊大", "", 0},
            {WordOffer.EDIT, "亜里沙研究会連合会議", "ありさけんきゅうかいれんごうかいぎ", 1}};
        int w = Math.round(388 * d), h = Math.round(56 * d), wide = Math.round(260 * d);
        Bitmap out = Bitmap.createBitmap(3 * w, (rows.length + 3) * h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        int[][] pals = {LIGHT, DARK, SCIENCE};
        for (int p = 0; p < pals.length; p++) {
            for (int i = 0; i < rows.length; i++) {
                int two = i - (rows.length - 3), top = i * h + Math.max(0, two) * h, rh = two >= 0 ? 2 * h - Math.round(8 * d) : h;
                WordOfferView v = new WordOfferView(a);
                a.setContentView(v);
                v.setButtonHeight(Math.round(44 * d), i >= rows.length - 3 ? Math.round(4 * d) : -1);
                v.show((int) rows[i][0], (String) rows[i][1], (String) rows[i][2], pals[p], p > 0);
                if ((int) rows[i][0] == WordOffer.EDIT) {
                    String t = (String) rows[i][1], r = (String) rows[i][2];
                    boolean word = !r.isEmpty();
                    v.field(WordOffer.WORD, word, t, t.length() - (i == 2 ? 4 : 0), t.length());
                    v.field(WordOffer.READING, !word, r, 0, 0);
                }
                ShadowLooper.idleMainLooper(3200, java.util.concurrent.TimeUnit.MILLISECONDS);
                int rw = (int) rows[i][3] == 1 ? wide : w - Math.round(12 * d);
                v.measure(View.MeasureSpec.makeMeasureSpec(rw, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(rh, View.MeasureSpec.EXACTLY));
                v.layout(0, 0, rw, rh);
                int shown = 0;
                for (int j = 0; j < v.getChildCount(); j++) {
                    if (v.getChildAt(j).getVisibility() == View.VISIBLE) {
                        assertTrue(v.getChildAt(j).getWidth() > 0);
                        shown++;
                    }
                }
                assertTrue(shown >= 2);
                c.save();
                c.translate(p * w, top);
                c.clipRect(0, 0, w, rh);
                c.drawColor(pals[p][0]);
                c.translate(6 * d, 0);
                v.draw(c);
                c.restore();
                v.show(WordOffer.NONE, "", "", pals[p], false);
            }
        }
        File f = new File("build/word-offer.png");
        f.getParentFile().mkdirs();
        try (FileOutputStream o = new FileOutputStream(f)) {
            out.compress(Bitmap.CompressFormat.PNG, 90, o);
        }
    }

    /** Registering from a segment, and the check button with its book: build/word-segment.png. */
    @Test public void drawsFromSegment() throws Exception {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        float d = a.getResources().getDisplayMetrics().density;
        Object[][] rows = {{"標点かん", "ひょうてんかん", "", 1, 1}, {"", "ひょうてんかん", "", 1, 1},
            {"標点間", "ひょうてんかん", "文：標点間を", 1, 1}, {"標点間", "ひょうてんかん", "文：標点間を", 0, 1},
            {"標点間", "ひょうてんかん", "文：標点間を", 1, 0}};
        int w = Math.round(388 * d), h = Math.round(104 * d);
        Bitmap out = Bitmap.createBitmap(2 * w, (rows.length + 1) * h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        int[][] pals = {LIGHT, DARK};
        for (int p = 0; p < 2; p++) {
            for (int i = 0; i < rows.length; i++) {
                boolean two = (int) rows[i][3] == 1;
                WordOfferView v = new WordOfferView(a);
                a.setContentView(v);
                v.setButtonHeight(Math.round(44 * d), two ? Math.round(4 * d) : -1);
                v.fromSegment(true, (String) rows[i][2]);
                v.show(WordOffer.EDIT, "", "", pals[p], p > 0);
                String t = (String) rows[i][0], r = (String) rows[i][1];
                v.field(WordOffer.WORD, true, t, t.endsWith("かん") ? t.length() - 2 : t.length(), t.length());
                v.field(WordOffer.READING, false, r, 0, 0);
                ShadowLooper.idleMainLooper(3200, java.util.concurrent.TimeUnit.MILLISECONDS);
                int rw = w - Math.round(12 * d), rh = Math.round((two ? 96 : 48) * d);
                v.measure(View.MeasureSpec.makeMeasureSpec(rw, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(rh, View.MeasureSpec.EXACTLY));
                v.layout(0, 0, rw, rh);
                c.save();
                c.translate(p * w, i * h);
                c.clipRect(0, 0, w, h);
                c.drawColor(pals[p][0]);
                c.translate(6 * d, 4 * d);
                v.draw(c);
                c.restore();
            }
            c.save();
            c.translate(p * w, rows.length * h);
            c.clipRect(0, 0, w, h);
            c.drawColor(pals[p][0]);
            for (int k = 0; k < 2; k++) {
                CheckButton b = new CheckButton(a);
                a.setContentView(b);
                android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
                g.setColor(pals[p][5]);
                g.setCornerRadius(18 * d);
                b.setBackground(g);
                b.icon(LucideIcon.CHECK, pals[p][6]);
                if (k == 1) b.icon(LucideIcon.BOOK_PLUS, pals[p][6]);
                ShadowLooper.idleMainLooper(3200, java.util.concurrent.TimeUnit.MILLISECONDS);
                b.measure(View.MeasureSpec.makeMeasureSpec(Math.round(48 * d), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(Math.round(36 * d), View.MeasureSpec.EXACTLY));
                b.layout(0, 0, b.getMeasuredWidth(), b.getMeasuredHeight());
                c.save();
                c.translate((20 + 80 * k) * d, 20 * d);
                b.draw(c);
                c.restore();
            }
            c.restore();
        }
        File f = new File("build/word-segment.png");
        try (FileOutputStream o = new FileOutputStream(f)) {
            out.compress(Bitmap.CompressFormat.PNG, 100, o);
        }
        System.out.println(f.getAbsolutePath());
    }
}
