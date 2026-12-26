package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;

/** The lessons, the word field that opens filled, and every screen drawn into build/tutorial.png. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 34, qualifiers = "w400dp-h800dp-xhdpi")
public class TutorialTest {
    private static List<String[]> segs(String... s) {
        List<String[]> out = new ArrayList<>();
        for (String x : s) out.add(x.split(":"));
        return out;
    }

    private static int step(int lesson, String first, String... s) {
        return TutorialLesson.ALL[lesson].step(lesson, segs(s), first);
    }

    @Test public void lessons() {
        assertEquals(0, step(0, null, "今日:きょう:0"));
        assertEquals(1, step(0, null, "今日は:きょうは:0", "いい:いい:0"));
        assertEquals(0, step(1, "合う", "公園で:こうえんで:0", "合う:あう:0"));
        assertEquals(1, step(1, "合う", "公園で:こうえんで:0", "合う:あう:1"));
        assertEquals(TutorialLesson.DONE, step(1, "合う", "公園で:こうえんで:0", "会う:あう:0"));
        assertEquals(TutorialLesson.LOST, step(1, "合う", "公園:こうえん:0"));
        assertEquals(0, step(2, null, "ここでは:ここでは:0", "着物を:きものを:0", "脱ぐ:ぬぐ:0"));
        assertEquals(TutorialLesson.DONE, step(2, null, "ここで:ここで:0", "履物を:はきものを:0", "脱ぐ:ぬぐ:0"));
        assertEquals(0, step(3, null, "木漏れ日:こもれび:0", "コーヒー:こーひー:0"));
        assertEquals(1, step(3, null, "木漏れ日コーヒー:こもれびこーひー:0"));
        assertEquals(2, step(3, null, "木漏れ日コーヒー:こもれびこーひー:1"));
    }

    /** Another phone's words may segment it otherwise: then it is set to the lesson's. */
    @Test public void whatALessonBeginsWith() {
        assertTrue(TutorialLesson.begins(1, segs("公園で:こうえんで:0", "合う:あう:0")));
        assertFalse(TutorialLesson.begins(1, segs("公園:こうえん:0", "出会う:であう:0")));
        assertFalse(TutorialLesson.begins(1, segs("公園で:こうえんで:0", "会う:あう:0")));
        assertEquals("K\tこうえんで\t公園で\nK\tあう\t合う\n", TutorialLesson.spec(1));
        for (int i = 1; i < 4; i++) {
            StringBuilder b = new StringBuilder();
            List<String[]> segs = new ArrayList<>();
            for (String l : TutorialLesson.spec(i).split("\n")) {
                String[] f = l.split("\t");
                b.append(f[1]);
                segs.add(new String[] {f[2], f[1], "0"});
            }
            assertEquals(TutorialLesson.ALL[i].reading, b.toString());
            assertTrue(TutorialLesson.begins(i, segs));
            assertEquals(0, TutorialLesson.ALL[i].step(i, segs, "合う"));
        }
    }

    // ---- the word field

    private static void put(String name, Object v) throws Exception {
        Field f = WordOffer.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, v);
    }

    private static String word() throws Exception {
        Field t = WordOffer.class.getDeclaredField("typed"), a = WordOffer.class.getDeclaredField("at");
        t.setAccessible(true);
        a.setAccessible(true);
        String s = ((String[]) t.get(null))[0];
        int at = ((int[]) a.get(null))[0];
        return s.substring(0, at) + "|" + s.substring(at);
    }

    private static void opened(String w) throws Exception {
        Field t = WordOffer.class.getDeclaredField("typed"), a = WordOffer.class.getDeclaredField("at");
        t.setAccessible(true);
        a.setAccessible(true);
        ((String[]) t.get(null))[0] = w;
        ((int[]) a.get(null))[0] = w.length();
        put("field", 0);
        put("state", WordOffer.EDIT);
        put("composing", "");
        put("composingText", "");
        put("draining", false);
        put("fromSegment", true);
        put("capturing", true);
        put("selected", true);
    }

    @Test public void theWordIsSelectedAtFirst() throws Exception {
        opened("木漏れ日コーヒー");
        WordOffer.captureCommit("", false, false);  // Gboard letting go of its composition
        assertEquals("木漏れ日コーヒー|", word());
        for (int i = 0; i < 4; i++) WordOffer.captureDelete(false);
        assertEquals("木漏れ日|", word());
        WordOffer.captureCommit("珈琲", false, false);
        assertEquals("木漏れ日珈琲|", word());

        opened("九紋竜");
        WordOffer.captureComposing("こ");
        assertEquals("|", word());
        WordOffer.captureCommit("公紋竜", false, false);
        assertEquals("公紋竜|", word());

        opened("九紋竜");
        WordOffer.captureCommit("豊", false, false);
        assertEquals("豊|", word());

        opened("九紋竜");
        WordOffer.captureMove(-1);
        assertEquals("|九紋竜", word());
        WordOffer.captureMove(1);
        WordOffer.captureDelete(false);
        WordOffer.captureCommit("公", false, false);
        assertEquals("公|紋竜", word());

        opened("九紋竜");
        WordOffer.tapField(WordOffer.WORD, 1);
        WordOffer.captureDelete(false);
        assertEquals("|紋竜", word());
        put("capturing", false);
        put("fromSegment", false);
        put("state", WordOffer.NONE);
        put("selected", false);
    }

    // ---- the notice in the strip

    @Test public void whoIsTold() {
        android.content.Context ctx = RuntimeEnvironment.getApplication();
        assertEquals(TutorialNotice.NEEDS_DATA, TutorialNotice.next(ctx));
        TutorialActivity.prefs(ctx).edit().putInt("notice_shown", 2).commit();
        assertEquals(TutorialNotice.NEEDS_DATA, TutorialNotice.next(ctx));
        TutorialActivity.prefs(ctx).edit().putInt("notice_shown", 3).commit();
        assertEquals(TutorialNotice.NONE, TutorialNotice.next(ctx));
        TutorialActivity.prefs(ctx).edit().clear().commit();
        TutorialNotice.off(ctx);
        assertEquals(TutorialNotice.NONE, TutorialNotice.next(ctx));
        // Opening the tutorial by any way ends it.
        TutorialActivity.prefs(ctx).edit().clear().commit();
        Robolectric.buildActivity(TutorialActivity.class).setup();
        assertEquals(TutorialNotice.NONE, TutorialNotice.next(ctx));
        android.view.inputmethod.EditorInfo e = new android.view.inputmethod.EditorInfo();
        e.packageName = "other";
        e.inputType = android.text.InputType.TYPE_CLASS_TEXT;
        assertTrue(TutorialNotice.field(e, "own"));
        assertFalse(TutorialNotice.field(e, "other"));
        e.inputType = android.text.InputType.TYPE_CLASS_NUMBER;
        assertFalse(TutorialNotice.field(e, "own"));
    }

    @Test public void drawsTheNotice() throws Exception {
        Activity a = Robolectric.buildActivity(Activity.class).setup().get();
        int[][] pals = {{0xFFEEF0F4, 0xFFFFFFFF, 0xFF1F1F23, 0xFFFFE3A3, 0xFF5A4100, 0xFF0B57D0, 0xFFFFFFFF},
            {0xFF1B1C21, 0xFF2D2F36, 0xFFE3E3E8, 0xFF5C4718, 0xFFFFD98A, 0xFFA8C7FA, 0xFF1B1C21}};
        Bitmap out = Bitmap.createBitmap(1600, 3 * 120, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        for (int p = 0; p < 2; p++) {
            for (int k = 1; k <= 3; k++) {
                TutorialNotice v = new TutorialNotice(a);
                a.setContentView(v);
                v.show(k, pals[p]);
                ShadowLooper.idleMainLooper(1500, java.util.concurrent.TimeUnit.MILLISECONDS);
                c.save();
                c.translate(p * 800, (k - 1) * 120);
                c.clipRect(0, 0, 800, 112);
                c.drawColor(pals[p][0]);
                draw(v, c, 12, 776, 112);
                c.restore();
            }
        }
        try (FileOutputStream o = new FileOutputStream(new File("build/tutorial-notice.png"))) {
            out.compress(Bitmap.CompressFormat.PNG, 90, o);
        }
    }

    // ---- the screens

    private static void draw(View v, Canvas c, int x, int w, int h) {
        v.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY));
        v.layout(0, 0, w, h);
        c.save();
        c.translate(x, 0);
        c.clipRect(0, 0, w, h);
        v.draw(c);
        c.restore();
    }

    private static boolean has(View v, String s) {
        if (v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof TextView && ((TextView) v).getText().toString().contains(s)) return true;
        if (v instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) if (has(((ViewGroup) v).getChildAt(i), s)) return true;
        }
        return false;
    }

    private static EditText edit(View v) {
        if (v instanceof EditText) return (EditText) v;
        if (v instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
                EditText e = edit(((ViewGroup) v).getChildAt(i));
                if (e != null) return e;
            }
        }
        return null;
    }

    private void screens(String file) throws Exception {
        Intent in = new Intent(RuntimeEnvironment.getApplication(), TutorialActivity.class)
            .putExtra(TutorialActivity.SCREEN, TutorialActivity.WELCOME);
        TutorialActivity a = Robolectric.buildActivity(TutorialActivity.class, in).setup().get();
        View root = ((ViewGroup) a.findViewById(android.R.id.content)).getChildAt(0);
        int w = 800, tall = 1560, low = 880;  // low: what the keyboard and the strip leave
        Bitmap out = Bitmap.createBitmap(w * 9, tall, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(new SettingsActivity.Palette(a).background);
        int at = 0;
        ShadowLooper.idleMainLooper(1500, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue(has(root, "ようこそ"));
        draw(root, c, w * at++, w, tall);
        String[][] begin = {{"今日は:きょうは:0", "いい:いい:0"}, {"公園で:こうえんで:0", "合う:あう:0"},
            {"ここでは:ここでは:0", "着物を:きものを:0", "脱ぐ:ぬぐ:0"}, {"木漏れ日:こもれび:0", "コーヒー:こーひー:0"}};
        for (int i = 0; i < 4; i++) {
            a.show(i);
            ShadowLooper.idleMainLooper(700, java.util.concurrent.TimeUnit.MILLISECONDS);
            assertTrue(Tutorial.active());
            assertTrue(Settings.engineText(a).contains("history_learning_level=NO_HISTORY"));
            a.onStrip(segs(begin[i]));
            if (i == 1) {
                assertTrue(has(root, "直したい「合う」をタップ"));
                a.onStrip(segs("公園で:こうえんで:0", "合う:あう:1"));
                a.onCovered(104);  // the strip came up for the candidates
            } else a.onCovered(0);
            if (i == 3) a.onRegistering(true);
            ShadowLooper.idleMainLooper(700, java.util.concurrent.TimeUnit.MILLISECONDS);
            edit(root).setText("今日はいい天気");
            draw(root, c, w * at++, w, low);
            switch (i) {
                case 0: android.os.SystemClock.setCurrentTimeMillis(android.os.SystemClock.uptimeMillis() + 900); a.onClosed(); break;
                case 1: a.onStrip(segs("公園で:こうえんで:0", "会う:あう:0")); break;
                case 2: a.onStrip(segs("ここで:ここで:0", "履物を:はきものを:0", "脱ぐ:ぬぐ:0")); break;
                default:
                    WordStore.add(a, "こもれびこーひー", "木漏れ日珈琲");  // as WordOffer does before it tells
                    a.onRegistered("木漏れ日珈琲", "こもれびこーひー");
                    break;
            }
            ShadowLooper.idleMainLooper(1500, java.util.concurrent.TimeUnit.MILLISECONDS);
            assertTrue("lesson " + i, has(root, TutorialLesson.ALL[i].end));
            if (i == 1) draw(root, c, w * at++, w, low);
        }
        a.show(TutorialActivity.FINISH);
        ShadowLooper.idleMainLooper(1500, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertFalse(Tutorial.active());
        assertFalse(Settings.engineText(a).contains("NO_HISTORY"));
        assertTrue(has(root, "消す"));
        draw(root, c, w * at++, w, tall);
        a.show(TutorialActivity.HUB);
        ShadowLooper.idleMainLooper(1500, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertTrue(has(root, "もう一度はじめから"));
        draw(root, c, w * at++, w, tall);

        // The word field as it opens.
        Activity b = Robolectric.buildActivity(Activity.class).setup().get();
        WordOfferView v = new WordOfferView(b);
        b.setContentView(v);
        v.setButtonHeight(88, 8);
        v.fromSegment(true, "");
        v.show(WordOffer.EDIT, "", "", new int[] {0xFFEEF0F4, 0xFFFFFFFF, 0xFF1F1F23, 0xFFFFE3A3, 0xFF5A4100, 0xFF0B57D0, 0xFFFFFFFF}, false);
        v.field(WordOffer.WORD, true, "木漏れ日コーヒー", 8, 8, true);
        v.field(WordOffer.READING, false, "こもれびこーひー", 0, 0);
        ShadowLooper.idleMainLooper(3200, java.util.concurrent.TimeUnit.MILLISECONDS);
        draw(v, c, w * at, w, 200);
        try (FileOutputStream o = new FileOutputStream(new File(file))) {
            out.compress(Bitmap.CompressFormat.PNG, 90, o);
        }
    }

    @org.junit.After public void forgetTheWords() throws Exception {
        Field f = WordStore.class.getDeclaredField("words");
        f.setAccessible(true);
        f.set(null, null);
    }

    @Test public void drawsLight() throws Exception {
        screens("build/tutorial.png");
    }

    @Test @Config(sdk = 34, qualifiers = "w400dp-h800dp-night-xhdpi") public void drawsDark() throws Exception {
        screens("build/tutorial-dark.png");
    }
}
