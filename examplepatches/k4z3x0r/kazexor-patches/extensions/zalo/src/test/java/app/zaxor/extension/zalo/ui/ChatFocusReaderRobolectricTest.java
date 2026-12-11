package app.zaxor.extension.zalo.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Verifies the redesigned iOS 26 Blue Liquid Glass {@link ChatFocusReader} capsule:
 * programmatic vector buttons (zero raw emojis/text glyphs), safe vertical drag clamping,
 * focus mode toggle hiding/restoring the chat composer, and live Quick-Jump visibility sync.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class ChatFocusReaderRobolectricTest {

    /** Simulates Zalo's ChatView fields referenced by baked field getters. */
    @SuppressWarnings("unused")
    public static final class FakeChatView {
        public View S1; // inputBar
        public View L1; // listView
        public View p1; // actionBar
    }

    private ActivityController<Activity> controller;
    private Activity activity;

    @Before
    public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup();
        activity = controller.get();
        ZaxorPrefs.of(activity).edit().clear().commit();
    }

    @After
    public void tearDown() {
        controller.pause().stop().destroy();
    }

    @Test
    public void verticalClampAndBlueGlassPaletteRespectBoundsAndContrast() {
        // Parent height 2200, pill 324, minBottom 372, minTop 288 -> maxBottom = 1588
        assertEquals(372, ChatFocusReader.clampBottomMarginPx(50, 2200, 324, 372, 288));
        assertEquals(1588, ChatFocusReader.clampBottomMarginPx(2000, 2200, 324, 372, 288));
        assertEquals(800, ChatFocusReader.clampBottomMarginPx(800, 2200, 324, 372, 288));

        int[] light = ChatFocusReader.resolveCapsulePalette(false, 0xFF0068FF);
        int[] dark = ChatFocusReader.resolveCapsulePalette(true, 0xFF3D8BFF);
        assertEquals(5, light.length);
        assertEquals(5, dark.length);
        assertEquals(0xFF0068FF, light[2]);
        assertTrue("Light glass fill must stay bright and legible", ZaloUi.colorLuminance(light[0]) > 220);
        assertTrue("Dark glass fill must stay deep", ZaloUi.colorLuminance(dark[0]) < 60);
    }

    @Test
    public void attachesVectorCapsuleWithZeroEmojiTogglesFocusModeAndSyncsQuickJump() {
        ZaxorPrefs.of(activity).edit()
            .putBoolean(ZaxorPrefs.CHAT_FOCUS_READER, true)
            .putBoolean(ZaxorPrefs.CHAT_QUICK_JUMP, true)
            .commit();

        FrameLayout root = new FrameLayout(activity);
        View list = new View(activity);
        View inputBar = new View(activity);
        View actionBar = new View(activity);
        root.addView(list, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(inputBar);
        root.addView(actionBar);
        activity.setContentView(root);

        FakeChatView chatView = new FakeChatView();
        chatView.L1 = list;
        chatView.S1 = inputBar;
        chatView.p1 = actionBar;

        ChatFocusReader.attachChat(chatView, root);
        ShadowLooper.idleMainLooper();

        View pill = root.findViewWithTag("zaxor-chat-focus-pill");
        assertNotNull("Redesigned focus capsule must be attached", pill);
        assertEquals(View.VISIBLE, pill.getVisibility());

        View topBtn = pill.findViewWithTag("zaxor-focus-top");
        View focusBtn = pill.findViewWithTag("zaxor-focus-toggle");
        View botBtn = pill.findViewWithTag("zaxor-focus-bot");
        assertNotNull(topBtn);
        assertNotNull(focusBtn);
        assertNotNull(botBtn);
        assertFalse("Top button must be a custom programmatic vector View, not raw text", topBtn instanceof TextView);
        assertFalse("Focus button must be a custom programmatic vector View, not system emoji", focusBtn instanceof TextView);
        assertFalse("Bottom button must be a custom programmatic vector View, not raw text", botBtn instanceof TextView);

        // Tap focus toggle -> hides composer, keeps header (hideHeader defaults false)
        assertTrue(focusBtn.performClick());
        assertEquals(View.GONE, inputBar.getVisibility());
        assertEquals(View.VISIBLE, actionBar.getVisibility());

        // Tap again -> restores composer cleanly
        assertTrue(focusBtn.performClick());
        assertEquals(View.VISIBLE, inputBar.getVisibility());

        // Disabling Quick Jump hides top/bottom jump buttons and dividers live on refreshAll
        ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.CHAT_QUICK_JUMP, false).commit();
        ChatFocusReader.refreshAll();
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, topBtn.getVisibility());
        assertEquals(View.GONE, botBtn.getVisibility());
        assertEquals(View.VISIBLE, focusBtn.getVisibility());
    }
}
