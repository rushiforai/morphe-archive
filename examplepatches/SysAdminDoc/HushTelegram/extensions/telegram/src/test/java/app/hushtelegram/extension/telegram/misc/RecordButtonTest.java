/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RecordButtonTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.HIDE_RECORD_BUTTON);
        Settings.HIDE_RECORD_BUTTON.resetToDefault();
        SettingReadsForTests.mend(Settings.RECORD_VOICE_ONLY);
        Settings.RECORD_VOICE_ONLY.resetToDefault();
        SettingReadsForTests.mend(Settings.RECORD_ROUND_ONLY);
        Settings.RECORD_ROUND_ONLY.resetToDefault();
        HookStatus.clear();
    }

    private static String report() { return String.join("\n", HookStatus.report()); }

    /**
     * The chat bar's record button as the patched app has it: its draw and its touch handler ask the
     * hook first thing, and a touch it takes starts a recording.
     */
    private static final class Button extends FrameLayout {
        int drawn;
        int recordings;

        Button(Context context) {
            super(context);
            View icon = new View(context);
            addView(icon, new LayoutParams(40, 40));
        }

        @Override protected void dispatchDraw(Canvas canvas) {
            if (RecordButton.hidden(this)) return;
            drawn++;
            super.dispatchDraw(canvas);
        }

        @Override public boolean onTouchEvent(MotionEvent event) {
            if (RecordButton.hidden(this)) return false;
            if (event.getAction() == MotionEvent.ACTION_DOWN) recordings++;
            return true;
        }
    }

    private static Button button() {
        Button button = new Button(RuntimeEnvironment.getApplication());
        button.measure(View.MeasureSpec.makeMeasureSpec(48, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(48, View.MeasureSpec.EXACTLY));
        button.layout(0, 0, 48, 48);
        return button;
    }

    private static boolean press(View view) {
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 20f, 20f, 0);
        try {
            return view.dispatchTouchEvent(down);
        } finally {
            down.recycle();
        }
    }

    private static void draw(View view) {
        view.draw(new Canvas(Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)));
    }

    /** Telegram's check of the chat bar's round video mode: the chat allows it and its in-app camera switch is on. */
    private static boolean roundVideo(boolean chatAllows, boolean inAppCamera) {
        boolean has = chatAllows;
        if (RecordButton.camera(inAppCamera ? 1 : 0) == 0) has = false;
        return has;
    }

    /**
     * Telegram's choice of the record button's mode as a chat opens: the saved mode, round video
     * where voice messages aren't taken and the chat can record round video. True is round video.
     */
    private static boolean opensOnRoundVideo(boolean savedRound, boolean chatTakesVoice, boolean canRecordRound) {
        boolean voice = RecordButton.voice(chatTakesVoice ? 1 : 0) != 0;
        if (!voice && !savedRound) return canRecordRound;
        return savedRound;
    }

    /** Telegram's hold on the record button in voice mode: a voice message starts only where the chat takes them. */
    private static boolean holdRecordsVoice(boolean chatTakesVoice) {
        return RecordButton.voice(chatTakesVoice ? 1 : 0) != 0;
    }

    @Test public void roundOnlyOpensOnRoundVideoAndAHoldNeverRecordsVoice() {
        assertFalse(Settings.RECORD_ROUND_ONLY.get());
        assertFalse("off, the saved voice mode stays", opensOnRoundVideo(false, true, true));
        assertTrue(holdRecordsVoice(true));
        assertFalse(report().contains("voice message recording left out"));
        Settings.RECORD_ROUND_ONLY.save(true);
        assertTrue("the saved voice mode gives way to round video", opensOnRoundVideo(false, true, true));
        assertTrue(opensOnRoundVideo(true, true, true));
        assertFalse("no camera to switch to: the button stays as Telegram has it", opensOnRoundVideo(false, true, false));
        assertFalse(holdRecordsVoice(true));
        assertFalse(holdRecordsVoice(false));
        assertEquals(0, RecordButton.voice(1));
        assertEquals(0, RecordButton.voice(0));
        assertTrue(report().contains("voice message recording left out"));
        // Round video itself goes on as Telegram has it.
        assertTrue(roundVideo(true, true));
        Settings.RECORD_ROUND_ONLY.save(false);
        assertTrue(holdRecordsVoice(true));
        assertEquals(1, RecordButton.voice(1));
    }

    @Test public void offByDefaultTheButtonDrawsAndRecordsAsTelegramHasIt() {
        assertFalse(Settings.HIDE_RECORD_BUTTON.get());
        assertFalse(Settings.RECORD_VOICE_ONLY.get());
        Button button = button();
        draw(button);
        assertEquals(1, button.drawn);
        assertTrue(press(button));
        assertEquals(1, button.recordings);
        assertTrue(roundVideo(true, true));
        assertFalse("Telegram's own switch still turns it off", roundVideo(true, false));
        assertTrue(report().contains(FamilyNames.ASK_BEFORE_STICKER));
        assertFalse(report().contains("record button hidden"));
        assertFalse(report().contains("round video recording left out"));
    }

    @Test public void hiddenTheButtonDrawsNothingAndATouchStartsNothingButItStillCountsAsShowing() {
        Settings.HIDE_RECORD_BUTTON.save(true);
        Button button = button();
        draw(button);
        assertEquals(0, button.drawn);
        assertFalse("the touch goes on to what's under it", press(button));
        assertEquals(0, button.recordings);
        // Telegram swaps in Send by the button's visibility as you type, so it stays visible.
        assertEquals(View.VISIBLE, button.getVisibility());
        assertTrue(report().contains("record button hidden"));
        // Turning it off brings the button back on its next frame.
        Settings.HIDE_RECORD_BUTTON.save(false);
        draw(button);
        assertEquals(1, button.drawn);
        assertTrue(press(button));
        assertEquals(1, button.recordings);
    }

    @Test public void voiceOnlyLeavesRoundVideoOutWhereTelegramWouldOfferIt() {
        Settings.RECORD_VOICE_ONLY.save(true);
        assertFalse(roundVideo(true, true));
        assertFalse(roundVideo(false, true));
        assertFalse(roundVideo(true, false));
        assertEquals(0, RecordButton.camera(1));
        assertEquals(0, RecordButton.camera(0));
        assertTrue(report().contains("round video recording left out"));
        // The button itself still draws and records voice.
        Button button = button();
        draw(button);
        assertEquals(1, button.drawn);
        assertTrue(press(button));
        Settings.RECORD_VOICE_ONLY.save(false);
        assertTrue(roundVideo(true, true));
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchKeepsTheButtonAsTelegramHasIt() {
        Settings.HIDE_RECORD_BUTTON.save(true);
        Settings.RECORD_VOICE_ONLY.save(true);
        Settings.RECORD_ROUND_ONLY.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), RecordButton.hidden(new Object()));
            assertEquals(reason.name(), 1, RecordButton.camera(1));
            assertEquals(reason.name(), 1, RecordButton.voice(1));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> {
            assertFalse(RecordButton.hidden(new Object()));
            assertEquals(1, RecordButton.camera(1));
            assertEquals(1, RecordButton.voice(1));
        });
        SettingReadsForTests.breakReads(Settings.HIDE_RECORD_BUTTON);
        SettingReadsForTests.breakReads(Settings.RECORD_VOICE_ONLY);
        SettingReadsForTests.breakReads(Settings.RECORD_ROUND_ONLY);
        assertFalse(RecordButton.hidden(new Object()));
        assertEquals(1, RecordButton.camera(1));
        assertEquals(1, RecordButton.voice(1));
        assertFalse(HookStatus.missing(FamilyNames.ASK_BEFORE_STICKER).isEmpty());
    }
}
