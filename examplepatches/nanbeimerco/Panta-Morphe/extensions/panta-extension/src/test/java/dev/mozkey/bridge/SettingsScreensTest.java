package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import dev.mozkey.bridge.meltype.LanguageMemory;
import java.io.File;
import java.lang.reflect.Field;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

/** The settings' screens: the learned words, and that they open on older Androids. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h800dp-xhdpi")
public class SettingsScreensTest {
    private LanguageMemory memory;

    @Before public void setUp() throws Exception {
        memory = new LanguageMemory(File.createTempFile("learned", ".tsv"));
        setMemory(memory);
    }

    @After public void tearDown() throws Exception {
        setMemory(null);
    }

    private static void setMemory(LanguageMemory m) throws Exception {
        Field f = MeltypeBridge.class.getDeclaredField("memory");
        f.setAccessible(true);
        f.set(null, m);
    }

    static TextView find(View v, String s) {
        if (v instanceof TextView && ((TextView) v).getText().toString().contains(s)) return (TextView) v;
        if (!(v instanceof ViewGroup)) return null;
        for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
            TextView t = find(((ViewGroup) v).getChildAt(i), s);
            if (t != null) return t;
        }
        return null;
    }

    static boolean shows(View v, String s) {
        return find(v, s) != null;
    }

    /** Taps what says [s], or the row it is in. */
    private static void tap(View root, String s) {
        View v = find(root, s);
        assertNotNull("no " + s, v);
        while (!v.hasOnClickListeners()) v = (View) v.getParent();
        v.performClick();
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
    }

    private static View dialog() {
        Dialog d = ShadowDialog.getLatestDialog();
        assertTrue(d.isShowing());
        View v = d.getWindow().getDecorView();
        v.measure(View.MeasureSpec.makeMeasureSpec(700, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1400, View.MeasureSpec.AT_MOST));
        v.layout(0, 0, v.getMeasuredWidth(), v.getMeasuredHeight());
        return v;
    }

    @Test public void aLearnedWordIsDeletedAfterAQuestion() {
        memory.remember("mario", true, true, null);
        memory.remember("saga", false, true, null);
        SettingsActivity a = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        View root = a.getWindow().getDecorView();
        ShadowLooper.idleMainLooper(12, java.util.concurrent.TimeUnit.SECONDS);  // no dictionary here to wait for
        tap(root, "学習した日英の語を管理");
        View list = dialog();
        assertTrue(shows(list, "saga → 日本語"));
        tap(list, "mario → 英語");
        assertEquals(2, memory.count());  // not at the tap
        assertTrue(shows(dialog(), "「mario → 英語」を削除しますか？"));
        tap(dialog(), "キャンセル");
        assertEquals(2, memory.count());

        tap(root, "学習した日英の語を管理");
        tap(dialog(), "mario → 英語");
        tapButton("削除");
        assertEquals(1, memory.count());
        assertFalse(a.isFinishing());
        assertSame(root, a.getWindow().getDecorView());
        assertTrue(shows(root, "1 語を学習済み"));  // the same screen, where it was scrolled to

        tap(root, "学習した日英の語を管理");
        tap(dialog(), "すべて削除");
        assertEquals(1, memory.count());
        tapButton("削除");
        assertEquals(0, memory.count());
        assertTrue(shows(root, "学習した語はまだありません"));
        tap(root, "学習した日英の語を管理");
        assertTrue(shows(dialog(), "覚えた語はここに並びます"));
    }

    private static void tapButton(String s) {
        tapExactly(dialog(), s);
        ShadowLooper.idleMainLooper(1, java.util.concurrent.TimeUnit.SECONDS);
    }

    private static boolean tapExactly(View v, String s) {
        if (v instanceof TextView && ((TextView) v).getText().toString().equals(s)) return v.performClick();
        if (v instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
                if (tapExactly(((ViewGroup) v).getChildAt(i), s)) return true;
            }
        }
        return false;
    }

    @Test public void thousandsOfLearnedWords() {
        for (int i = 0; i < 1500; i++) {
            memory.remember("w" + (char) ('a' + i / 676) + (char) ('a' + i / 26 % 26) + (char) ('a' + i % 26), true, true, null);
        }
        SettingsActivity a = Robolectric.buildActivity(SettingsActivity.class).setup().get();
        tap(a.getWindow().getDecorView(), "学習した日英の語を管理");
        View d = dialog();
        ListView l = list(d);
        assertEquals(1500, l.getCount());
        assertTrue("" + l.getChildCount(), l.getChildCount() > 3 && l.getChildCount() < 40);
        TextView close = find(d, "閉じる");  // under the list, on the screen
        Rect r = new Rect();
        close.getDrawingRect(r);
        ((ViewGroup) d).offsetDescendantRectToMyCoords(close, r);
        assertTrue(r + " in " + d.getHeight(), r.bottom <= d.getHeight() && r.height() > 0);
    }

    private static ListView list(View v) {
        if (v instanceof ListView) return (ListView) v;
        if (!(v instanceof ViewGroup)) return null;
        for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
            ListView l = list(((ViewGroup) v).getChildAt(i));
            if (l != null) return l;
        }
        return null;
    }

    private void openAll() {
        ActivityController<SettingsActivity> s = Robolectric.buildActivity(SettingsActivity.class).setup();
        View root = s.get().getWindow().getDecorView();
        assertTrue(shows(root, "日本語入力"));
        tap(root, "キーの長押し");
        assertTrue(shows(dialog(), "キーの長押し"));
        ShadowDialog.getLatestDialog().dismiss();
        s.recreate().pause().stop().destroy();
        for (int screen : new int[] {TutorialActivity.HUB, TutorialActivity.WELCOME, 0}) {
            Intent i = new Intent(RuntimeEnvironment.getApplication(), TutorialActivity.class)
                .putExtra(TutorialActivity.SCREEN, screen);
            Robolectric.buildActivity(TutorialActivity.class, i).setup().pause().stop().destroy();
        }
    }

    /** Older than Android 10, whose own classes are not here: it has none of the newer calls either. */
    @Test @Config(sdk = 28) public void openOnAndroid9() {
        openAll();
    }

    @Test @Config(sdk = 30) public void openOnAndroid11() {
        openAll();
    }

    @Test public void openOnAndroid14() {
        openAll();
    }
}
