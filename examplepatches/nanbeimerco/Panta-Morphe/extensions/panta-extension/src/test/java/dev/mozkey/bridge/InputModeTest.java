package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.InputConnection;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

/** The simple input mode: Gboard's own typing, and only the settings that act there. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w400dp-h800dp-xhdpi")
public class InputModeTest {
    private Context app;
    private int exits;
    private Runnable exit;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        exit = DataJobs.exit;
        DataJobs.exit = () -> exits++;
        InputMode.forget();
    }

    @After public void tearDown() {
        ShadowLooper.runUiThreadTasksIncludingDelayedTasks();
        DataJobs.exit = exit;
        InputMode.forget();
    }

    private void choose(String mode) {
        Settings.prefs(app).edit().putString(Settings.INPUT_MODE, mode).commit();
        InputMode.forget();
    }

    private static View screen() {
        View root = Robolectric.buildActivity(SettingsActivity.class).setup().get().getWindow().getDecorView();
        ShadowLooper.idleMainLooper(1, TimeUnit.SECONDS);
        return root;
    }

    private static void tap(View root, String s) {
        View v = SettingsScreensTest.find(root, s);
        while (!v.hasOnClickListeners()) v = (View) v.getParent();
        v.performClick();
    }

    @Test public void liveUnlessChosen() {
        assertFalse(InputMode.simple());
        InputConnection ic = new BaseInputConnection(new View(app), true);
        assertNotSame(ic, SoftCommit.wrap(ic));
        assertFalse(Settings.bool(app, Settings.HOLD_ON_DELETE, false));
        assertEquals("", Settings.engineText(app));
    }

    @Test public void theSimpleModeLeavesTheEditorToGboard() {
        choose(Settings.MODE_SIMPLE);
        assertTrue(InputMode.simple());
        InputConnection ic = new BaseInputConnection(new View(app), true);
        assertSame(ic, SoftCommit.wrap(ic));
        assertEquals("", Settings.engineText(app));  // the mode is no setting of the engine's
        // Until the process ends it goes on as it started.
        Settings.prefs(app).edit().putString(Settings.INPUT_MODE, Settings.MODE_LIVE).commit();
        assertTrue(InputMode.simple());
    }

    @Test public void settingsOfLiveConversionAreNotShown() {
        View live = screen();
        for (String s : new String[] {"入力方式", "使い方", "データ管理", "キーの長押し", "スペースキー",
                "消している間は変換しない", "上段（文節の欄）"}) {
            assertTrue(s, SettingsScreensTest.shows(live, s));
        }
        choose(Settings.MODE_SIMPLE);
        View simple = screen();
        for (String s : new String[] {"入力方式", "シンプル（Gboardの変換）", "キーの長押し", "設定した内容は残ります", "複合辞書", "データ管理",
                "変換辞書", "未導入の間は、Gboardの候補だけが出ます"}) {
            assertTrue(s, SettingsScreensTest.shows(simple, s));
        }
        for (String s : new String[] {"使い方", "消している間は変換しない", "上段（文節の欄）", "学習", "予測", "Zenz"}) {
            assertFalse(s, SettingsScreensTest.shows(simple, s));
        }
    }

    @Test public void theCombinedDictionaryIsRestartedOnlyWithAFile() throws Exception {
        assertFalse(SettingsScreensTest.shows(screen(), "複合辞書"));
        choose(Settings.MODE_SIMPLE);
        assertTrue(Settings.bool(app, Settings.COMBINED, true));
        tap(screen(), "複合辞書");  // nothing uses it yet
        ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS);
        assertEquals(0, exits);
        assertFalse(Settings.bool(app, Settings.COMBINED, true));
        java.io.File f = DataAssets.mozcFile(app);
        try {
            try (java.io.RandomAccessFile r = new java.io.RandomAccessFile(f, "rw")) {
                r.setLength(DataAssets.MOZC_EXPECTED_BYTES);
            }
            View root = screen();
            assertTrue(SettingsScreensTest.shows(root, "複合辞書がオフの間は使いません"));
            tap(root, "複合辞書");
            ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS);
            assertEquals(1, exits);
            assertTrue(Settings.bool(app, Settings.COMBINED, false));
        } finally {
            f.delete();
        }
        assertEquals("", Settings.engineText(app));  // no setting of the engine's
    }

    @Test public void choosingAnotherModeRestartsTheKeyboard() {
        Settings.prefs(app).edit().putBoolean(Settings.HOLD_ON_DELETE, true).commit();
        View root = screen();
        tap(root, "ライブ変換");
        View d = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        tap(d, "ライブ変換");
        ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS);
        assertEquals(0, exits);  // the same one
        tap(root, "ライブ変換");
        d = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        tap(d, "シンプル（Gboardの変換）");
        ShadowLooper.idleMainLooper(3, TimeUnit.SECONDS);
        assertEquals(1, exits);
        assertTrue(Settings.simple(app));
        assertTrue(Settings.bool(app, Settings.HOLD_ON_DELETE, false));  // kept
    }
}
