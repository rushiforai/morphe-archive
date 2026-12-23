/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class KeptLookTest {
    private static final KeepDeleted.Persist REAL_PERSIST = KeepDeleted.persist;
    private static final KeepDeleted.Keys REAL_KEYS = KeepDeleted.keys;
    private static final long SELF = 99;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Object kept = new Object();
    private final Object plain = new Object();

    /** A bubble the way the patched one is: its own setAlpha asks the extension before the view gets the number. */
    private static final class Bubble extends View {
        int set;

        Bubble(Context context) { super(context); }

        @Override public void setAlpha(float alpha) {
            set++;
            super.setAlpha(KeptLook.faded(this, alpha));
        }
    }

    @Before public void reset() {
        restore();
        Map<String, String> saved = new HashMap<>();
        KeepDeleted.persist = new KeepDeleted.Persist() {
            @Override public String read(String key) { return saved.get(key); }

            @Override public boolean write(Map<String, String> entries) {
                saved.putAll(entries);
                return true;
            }
        };
        KeepDeleted.forgetAllForTests();
        KeepDeleted.remember(SELF, Arrays.asList(new long[] {10, 1}));
        KeepDeleted.keys = message -> new long[] {SELF, 10, message == kept ? 1 : 2};
    }

    @After public void restore() {
        PauseForTests.resume();
        for (StringSetting mark : Arrays.asList(Settings.DELETED_MARK, Settings.EDITED_MARK)) {
            SettingReadsForTests.mend(mark);
            mark.resetToDefault();
        }
        SettingReadsForTests.mend(Settings.FADE_DELETED);
        Settings.FADE_DELETED.resetToDefault();
        Settings.RED_DELETED_LABEL.resetToDefault();
        Settings.KEEP_DELETED_MESSAGES.resetToDefault();
        Settings.MESSAGE_MENU_DELETE_FOR_THEM.resetToDefault();
        KeepDeleted.measuring(null);
        KeepDeleted.persist = REAL_PERSIST;
        KeepDeleted.keys = REAL_KEYS;
        KeepDeleted.forgetAllForTests();
        HookStatus.clear();
    }

    private static Bubble bubble() { return new Bubble(RuntimeEnvironment.getApplication()); }

    private static String missing() { return HookStatus.missing(FamilyNames.KEEP_DELETED_MESSAGES).toString(); }

    @Test public void anEditedMessageSaysTheSavedWordAndTelegramsWithoutOne() {
        assertEquals("", Settings.EDITED_MARK.get());
        String stock = "edited";
        assertSame(stock, KeptLook.editedMark(stock));
        Settings.EDITED_MARK.save("changed");
        assertFalse("works with Keep deleted messages off", Settings.KEEP_DELETED_MESSAGES.get());
        assertEquals("changed", KeptLook.editedMark(stock));
        Settings.EDITED_MARK.save(" re\nwritten ");
        assertEquals("shown the way the editor would save it", "re written", KeptLook.editedMark(stock));
        Settings.EDITED_MARK.save("seventeen letters");
        assertSame("longer than the time's line takes", stock, KeptLook.editedMark(stock));

        Settings.EDITED_MARK.save("changed");
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertSame(stock, KeptLook.editedMark(stock));
        PauseForTests.resume();
        SettingReadsForTests.breakReads(Settings.EDITED_MARK);
        assertSame(stock, KeptLook.editedMark(stock));
    }

    @Test public void aKeptMessageSaysTheSavedWordAndTheRedCoversAllOfIt() {
        Settings.KEEP_DELETED_MESSAGES.save(true);
        Settings.RED_DELETED_LABEL.save(true);
        assertEquals("deleted 9:41 PM", label(kept).toString());
        Settings.DELETED_MARK.save("taken back");
        CharSequence text = label(kept);
        assertEquals("taken back 9:41 PM", text.toString());
        Spanned red = (Spanned) text;
        ForegroundColorSpan span = red.getSpans(0, red.length(), ForegroundColorSpan.class)[0];
        assertEquals("taken back", text.subSequence(red.getSpanStart(span), red.getSpanEnd(span)).toString());
        assertEquals("only a kept message carries it", "9:41 PM", label(plain).toString());

        SettingReadsForTests.breakReads(Settings.DELETED_MARK);
        assertEquals("deleted 9:41 PM", label(kept).toString());
    }

    private static CharSequence label(Object message) {
        KeepDeleted.measuring(message);
        return KeepDeleted.painted(KeepDeleted.labelled("9:41 PM"));
    }

    @Test public void aWordHasToBeCleanAndShort() {
        assertTrue("empty keeps the usual word", KeptLook.allowed(""));
        assertTrue(KeptLook.allowed("sixteen letters!"));
        assertFalse(KeptLook.allowed("seventeen letters"));
        assertFalse(KeptLook.allowed(" gone"));
        assertFalse(KeptLook.allowed("a\nb"));
        assertFalse(KeptLook.allowed(null));
        String bins = new String(Character.toChars(0x1F5D1));
        StringBuilder most = new StringBuilder();
        for (int i = 0; i < KeptLook.MAX_MARK_CODE_POINTS; i++) most.append(bins);
        assertTrue("counted in whole emoji", KeptLook.allowed(most.toString()));
        assertFalse(KeptLook.allowed(most + bins));
    }

    @Test public void onlyAKeptMessagesBubbleFadesAndGoesBackWhenItsReused() {
        Settings.KEEP_DELETED_MESSAGES.save(true);
        assertFalse("starts off", Settings.FADE_DELETED.get());
        Bubble bubble = bubble();
        KeptLook.showing(bubble, kept);
        assertEquals("off, the bubble isn't touched", 0, bubble.set);
        assertEquals(1f, bubble.getAlpha(), 0);

        Settings.FADE_DELETED.save(true);
        KeptLook.showing(bubble, plain);
        assertEquals("a message that isn't kept", 0, bubble.set);
        KeptLook.showing(bubble, kept);
        assertEquals(0.5f, bubble.getAlpha(), 0);
        KeptLook.showing(bubble, kept);
        assertEquals("laid out again with nothing new, it isn't set again", 1, bubble.set);
        // Telegram's list puts a bubble it moved or reused back to full strength.
        bubble.setAlpha(1f);
        assertEquals(0.5f, bubble.getAlpha(), 0);
        bubble.setAlpha(0f);
        assertEquals("a bubble on its way out still goes all the way", 0f, bubble.getAlpha(), 0);
        bubble.setAlpha(1f);

        KeptLook.showing(bubble, plain);
        assertEquals("the same view with the next message", 1f, bubble.getAlpha(), 0);
        bubble.setAlpha(1f);
        assertEquals(1f, bubble.getAlpha(), 0);
        Bubble other = bubble();
        KeptLook.showing(bubble, kept);
        other.setAlpha(0.8f);
        assertEquals("the bubble beside it", 0.8f, other.getAlpha(), 0);
        KeptLook.showing(bubble, null);
        assertEquals(1f, bubble.getAlpha(), 0);
    }

    @Test public void aBubbleThatsMovingKeepsTheStrengthItMovesAt() {
        Settings.KEEP_DELETED_MESSAGES.save(true);
        Settings.FADE_DELETED.save(true);
        Bubble bubble = bubble();
        bubble.setAlpha(0.6f);
        KeptLook.showing(bubble, kept);
        assertEquals(0.3f, bubble.getAlpha(), 0.001f);
        KeptLook.showing(bubble, plain);
        assertEquals(0.6f, bubble.getAlpha(), 0.001f);
    }

    @Test public void theFadeGoesWithTheLabel() {
        Settings.FADE_DELETED.save(true);
        Bubble bubble = bubble();
        KeptLook.showing(bubble, kept);
        assertEquals("nothing is labelled with both switches off", 1f, bubble.getAlpha(), 0);
        Settings.MESSAGE_MENU_DELETE_FOR_THEM.save(true);
        KeptLook.showing(bubble, kept);
        assertEquals("your own, deleted for them", 0.5f, bubble.getAlpha(), 0);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        KeptLook.showing(bubble, kept);
        assertEquals(1f, bubble.getAlpha(), 0);
        PauseForTests.resume();
        KeptLook.showing(bubble, kept);
        assertEquals(0.5f, bubble.getAlpha(), 0);
    }

    @Test public void aFailureLeavesTheBubbleAsItWas() {
        Settings.KEEP_DELETED_MESSAGES.save(true);
        Settings.FADE_DELETED.save(true);
        KeepDeleted.keys = message -> { throw new NoSuchFieldException("currentAccount"); };
        Bubble bubble = bubble();
        KeptLook.showing(bubble, kept);
        assertEquals(0, bubble.set);
        assertEquals(1f, bubble.getAlpha(), 0);
        assertTrue(missing(), missing().contains("fade"));
    }
}
