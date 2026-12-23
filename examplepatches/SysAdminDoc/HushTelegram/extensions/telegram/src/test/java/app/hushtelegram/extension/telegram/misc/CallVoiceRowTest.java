/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CallVoiceRowTest {
    /** Telegram's icon beside the invite link row. */
    private static final int LINK = 0x7f080123;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final List<String> added = new ArrayList<>();
    private ActivityController<Activity> screen;
    private LinearLayout menu;

    /** One of Telegram's menu rows: an icon and its text in a frame. */
    private static final class SubItem extends FrameLayout {
        final ImageView icon;
        final TextView text;

        SubItem(Context context, String label) {
            super(context);
            icon = new ImageView(context);
            text = new TextView(context);
            text.setText(label);
            addView(icon);
            addView(text);
        }

        void color(int color) {
            icon.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.MULTIPLY));
            text.setTextColor(color);
        }
    }

    @Before public void setUp() {
        reset();
        PatchFamilyForTests.inBuild(PatchFamily.DISABLE_CALL_DEBUG);
        PatchFamilyForTests.installed(PatchFamily.Capability.CALL_VOICE_CHANGER);
        screen = Robolectric.buildActivity(Activity.class).setup();
        menu = new LinearLayout(screen.get());
        CallVoiceRow.telegram = (to, id, icon, text) -> {
            added.add(id + " " + icon + " " + text);
            SubItem row = new SubItem(screen.get(), text);
            ((LinearLayout) to).addView(row);
            return row;
        };
    }

    @After public void tearDown() {
        screen.close();
        CallVoiceRow.telegram = CallVoiceRow::addRow;
        reset();
    }

    private static void reset() {
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        PatchFamilyForTests.resetCapabilities();
        Settings.CALL_VOICE_CHANGER.resetToDefault();
        Settings.CALL_VOICE.resetToDefault();
        CallRecorder.resetForTests();
        CallVoice.resetForTests();
        ShadowToast.reset();
    }

    private SubItem row() {
        return (SubItem) menu.getChildAt(0);
    }

    private String toast() {
        ShadowLooper.idleMainLooper();
        return ShadowToast.getTextOfLatestToast();
    }

    @Test public void telegramsMenuIsItsOwnWithTheSwitchOff() {
        CallVoiceRow.menu(menu, LINK);
        assertEquals(0, menu.getChildCount());
        Settings.CALL_VOICE_CHANGER.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        CallVoiceRow.menu(menu, LINK);
        PauseForTests.resume();
        PatchFamilyForTests.installed();
        CallVoiceRow.menu(menu, LINK);
        assertEquals(0, menu.getChildCount());
        // Nor does its own tap with the switch off, or a tap on Telegram's rows, change anything.
        Settings.CALL_VOICE_CHANGER.save(false);
        CallVoiceRow.tapped(CallVoiceRow.MENU_ID);
        assertEquals(null, toast());
    }

    @Test public void theRowNamesTheVoiceAndTakesItsNeighborsColors() {
        Settings.CALL_VOICE_CHANGER.save(true);
        Settings.CALL_VOICE.save(VoiceChanger.ROBOT);
        CallVoiceRow.menu(menu, LINK);
        assertEquals(1, added.size());
        assertEquals(CallVoiceRow.MENU_ID + " " + LINK + " Voice changer: Robot", added.get(0));
        assertTrue(row().icon.getDrawable() instanceof CallVoiceRow.Wave);

        SubItem link = new SubItem(screen.get(), "Share Invite Link");
        link.color(0xFFABCDEF);
        menu.addView(link);
        screen.get().setContentView(menu);
        ShadowLooper.idleMainLooper();
        assertEquals(0xFFABCDEF, row().text.getCurrentTextColor());
        assertSame(link.icon.getColorFilter(), row().icon.getColorFilter());

        // Telegram repaints its rows as the screen opens up. The next time the menu shows, this one follows.
        link.color(Color.WHITE);
        Settings.CALL_VOICE.save(VoiceChanger.BABY);
        screen.get().setContentView(new View(screen.get()));
        screen.get().setContentView(menu);
        ShadowLooper.idleMainLooper();
        assertEquals("Voice changer: Baby", row().text.getText().toString());
        assertEquals(Color.WHITE, row().text.getCurrentTextColor());

        // Turned off in settings meanwhile, it goes.
        Settings.CALL_VOICE_CHANGER.save(false);
        screen.get().setContentView(new View(screen.get()));
        screen.get().setContentView(menu);
        ShadowLooper.idleMainLooper();
        assertEquals(View.GONE, row().getVisibility());
    }

    @Test public void aTapTurnsTheVoiceOffForThisCallAndBackOn() {
        Settings.CALL_VOICE_CHANGER.save(true);
        CallVoiceRow.menu(menu, LINK);
        for (int other : new int[] {-1, 1, 8, LINK}) CallVoiceRow.tapped(other);
        assertEquals(null, toast());
        assertTrue(CallVoice.onThisCall());

        CallVoiceRow.tapped(CallVoiceRow.MENU_ID);
        assertFalse(CallVoice.onThisCall());
        assertEquals("Others in this call hear your own voice", toast());
        CallVoiceRow.shown(row());
        assertEquals("Voice changer: off", row().text.getText().toString());
        assertTrue("the switch itself stays on", Settings.CALL_VOICE_CHANGER.get());

        CallVoiceRow.tapped(CallVoiceRow.MENU_ID);
        assertTrue(CallVoice.onThisCall());
        assertEquals("Others in this call hear your changed voice", toast());
    }

    @Test public void aMenuThatWontTakeTheRowIsLeftAlone() {
        Settings.CALL_VOICE_CHANGER.save(true);
        CallVoiceRow.telegram = (to, id, icon, text) -> { throw new ClassCastException("another menu"); };
        CallVoiceRow.menu(menu, LINK);
        CallVoiceRow.telegram = (to, id, icon, text) -> null;
        CallVoiceRow.menu(menu, LINK);
        CallVoiceRow.menu(null, LINK);
        assertEquals(0, menu.getChildCount());
        CallVoiceRow.shown(new SubItem(screen.get(), ""));
    }

    @Test public void theWaveIsDrawnWhiteForTelegramsFilterToColor() {
        CallVoiceRow.Wave wave = new CallVoiceRow.Wave(screen.get());
        int size = wave.getIntrinsicWidth();
        assertEquals(size, wave.getIntrinsicHeight());
        Bitmap picture = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        wave.setBounds(0, 0, size, size);
        wave.draw(new Canvas(picture));
        assertEquals(Color.WHITE, picture.getPixel(size / 2, size / 2));
        assertEquals("nothing at the edge", 0, Color.alpha(picture.getPixel(0, size / 2)));
        wave.setColorFilter(new PorterDuffColorFilter(Color.RED, PorterDuff.Mode.MULTIPLY));
        picture.eraseColor(0);
        wave.draw(new Canvas(picture));
        assertEquals(Color.RED, picture.getPixel(size / 2, size / 2));
    }
}
