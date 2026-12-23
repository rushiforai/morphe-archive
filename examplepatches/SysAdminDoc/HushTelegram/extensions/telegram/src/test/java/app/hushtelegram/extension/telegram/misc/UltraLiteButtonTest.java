/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;

/** The chat list's Ultra lite mode button (#138), on a bar built the way GhostButtonTest builds Telegram's. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UltraLiteButtonTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final int BUTTON = 110;
    private final PorterDuffColorFilter barColor = new PorterDuffColorFilter(0xFF3A6D99, PorterDuff.Mode.MULTIPLY);

    private ActivityController<Activity> chats;
    private FrameLayout search;

    @Before public void setUp() {
        chats = Robolectric.buildActivity(Activity.class).setup();
        PatchFamilyForTests.installed(PatchFamily.Capability.ULTRA_LITE);
        Settings.ULTRA_LITE_BUTTON.save(true);
        ShadowToast.reset();
    }

    @After public void tearDown() {
        PatchFamilyForTests.resetCapabilities();
        PauseForTests.resume();
        Settings.ULTRA_LITE.resetToDefault();
        Settings.ULTRA_LITE_BUTTON.resetToDefault();
        SettingsLockForTests.forget();
        UltraLite.reset();
        chats.pause().stop().destroy();
    }

    /** The chat list's top bar on screen: a title, and a menu holding the search field and one button. */
    private GhostButtonTest.Menu shown() {
        Context context = chats.get();
        GhostButtonTest.Menu menu = new GhostButtonTest.Menu(context);
        FrameLayout bar = new FrameLayout(context);
        bar.addView(new View(context), new FrameLayout.LayoutParams(360, 90));
        search = new FrameLayout(context);
        search.setVisibility(View.GONE);
        menu.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        ImageView searchButton = new ImageView(context);
        searchButton.setColorFilter(barColor);
        menu.addView(searchButton, new LinearLayout.LayoutParams(BUTTON, ViewGroup.LayoutParams.MATCH_PARENT));
        bar.addView(menu, new FrameLayout.LayoutParams(-2, 90, Gravity.RIGHT));
        FrameLayout screen = new FrameLayout(context);
        screen.addView(bar, new FrameLayout.LayoutParams(720, 90));
        chats.get().setContentView(screen);
        ShadowLooper.idleMainLooper();
        SettingsEntry.watchChatListTitle(bar);
        ShadowLooper.idleMainLooper();
        return menu;
    }

    private static UltraLiteButton.Leaf leaf(ViewGroup menu) {
        UltraLiteButton.Leaf found = UltraLiteButton.find(menu);
        assertNotNull("no Ultra lite mode button on the chat list's bar", found);
        return found;
    }

    private static String toast() {
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }

    @Test public void theLeafSitsBeforeTelegramsButtonAtItsWidthAndInItsColor() {
        GhostButtonTest.Menu menu = shown();
        UltraLiteButton.Leaf leaf = leaf(menu);
        assertEquals(1, menu.indexOfChild(leaf));
        assertEquals(View.VISIBLE, leaf.getVisibility());
        assertEquals("the leaf isn't as wide as Telegram's buttons", BUTTON, leaf.getWidth());
        assertSame("the leaf isn't drawn in the bar's icon color", barColor, leaf.color());
        leaf.draw(new Canvas(Bitmap.createBitmap(BUTTON, 90, Bitmap.Config.ARGB_8888)));
    }

    @Test public void itComesAfterTheOtherButtonsHushTelegramAdds() {
        PatchFamilyForTests.installed(PatchFamily.Capability.ULTRA_LITE, PatchFamily.Capability.GHOST_MODE);
        GhostButtonTest.Menu menu = shown();
        assertEquals(menu.indexOfChild(ReadsButton.find(menu)) + 1, menu.indexOfChild(leaf(menu)));
    }

    @Test public void aTapTurnsTheModeOnAndOffAndSaysSo() {
        UltraLiteButton.Leaf leaf = leaf(shown());
        assertFalse(leaf.lite());
        leaf.performClick();
        assertEquals("Ultra lite mode on", toast());
        assertTrue(Settings.ULTRA_LITE.get());
        assertTrue(leaf.lite());
        AccessibilityNodeInfo read = AccessibilityNodeInfo.obtain();
        leaf.onInitializeAccessibilityNodeInfo(read);
        assertTrue("a screen reader hears it's on", read.isCheckable() && read.isChecked());
        assertEquals("Ultra lite mode", String.valueOf(leaf.getContentDescription()));
        leaf.draw(new Canvas(Bitmap.createBitmap(BUTTON, 90, Bitmap.Config.ARGB_8888)));

        leaf.performClick();
        assertEquals("Ultra lite mode off", toast());
        assertFalse(Settings.ULTRA_LITE.get());
        assertFalse(leaf.lite());
    }

    @Test public void whileSettingsAreLockedATapChangesNothingAndSaysSo() {
        UltraLiteButton.Leaf leaf = leaf(shown());
        assertTrue(SettingsLockForTests.lock());

        leaf.performClick();

        assertFalse("locked settings let the mode on", Settings.ULTRA_LITE.get());
        assertTrue(toast(), toast().startsWith("Settings are locked."));
        assertFalse(leaf.lite());
    }

    @Test public void theLeafFollowsItsSwitchTheModeAndThePause() {
        UltraLiteButton.Leaf leaf = leaf(shown());
        Settings.ULTRA_LITE.save(true);
        leaf.follow();
        assertTrue("turned on in the settings", leaf.lite());
        Settings.ULTRA_LITE_BUTTON.save(false);
        leaf.follow();
        assertEquals(View.GONE, leaf.getVisibility());
        Settings.ULTRA_LITE_BUTTON.save(true);
        leaf.follow();
        assertEquals(View.VISIBLE, leaf.getVisibility());
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        leaf.follow();
        assertEquals(View.GONE, leaf.getVisibility());
    }

    @Test public void theLeafStepsAsideWhileTheBarsSearchIsOpen() {
        UltraLiteButton.Leaf leaf = leaf(shown());
        search.setVisibility(View.VISIBLE);
        leaf.follow();
        assertEquals(View.GONE, leaf.getVisibility());
        search.setVisibility(View.GONE);
        leaf.follow();
        assertEquals(View.VISIBLE, leaf.getVisibility());
    }

    @Test public void theBarGetsOneButtonAndABuildWithoutTheModeGetsNone() {
        GhostButtonTest.Menu menu = shown();
        UltraLiteButton.place((ViewGroup) menu.getParent());
        int found = 0;
        for (int i = 0; i < menu.getChildCount(); i++) {
            if (menu.getChildAt(i) instanceof UltraLiteButton.Leaf) found++;
        }
        assertEquals(1, found);
        PatchFamilyForTests.installed();
        assertNull("a build without the mode got the button", UltraLiteButton.find(shown()));
    }
}
