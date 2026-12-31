/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.graphics.Bitmap;
import android.graphics.Color;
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
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
// Drawing text into a bitmap needs Robolectric's native graphics; the legacy shadows draw nothing.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SystemEmojiTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** A code every phone font draws, standing in for an emoji: Robolectric carries no emoji font. */
    private static final String DRAWABLE = "A";
    /** A private use code point, which no font Android ships draws. */
    private static final int PRIVATE_USE = 0xE000;

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.USE_SYSTEM_EMOJI);
        Settings.USE_SYSTEM_EMOJI.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offByDefaultKeepsTelegramsPicture() {
        assertFalse(Settings.USE_SYSTEM_EMOJI.get());
        Bitmap stock = stock();
        assertSame(stock, SystemEmoji.image(DRAWABLE, stock));
    }

    @Test public void onDrawsTheEmojiThePhonesWayAtTheSameSize() {
        Settings.USE_SYSTEM_EMOJI.save(true);
        Bitmap stock = stock();
        Bitmap drawn = SystemEmoji.image(DRAWABLE, stock);
        assertNotSame(stock, drawn);
        assertEquals(stock.getWidth(), drawn.getWidth());
        assertEquals(stock.getHeight(), drawn.getHeight());
        assertEquals("the corner is clear, not Telegram's picture", Color.TRANSPARENT, drawn.getPixel(0, 0));
        assertTrue("the emoji is drawn", inked(drawn) > drawn.getWidth());
        assertTrue(String.join("\n", HookStatus.report()).contains("system emoji drawn 1"));
    }

    @Test public void anEmojiThePhoneCantDrawKeepsTelegramsPicture() {
        Settings.USE_SYSTEM_EMOJI.save(true);
        Bitmap stock = stock();
        assertSame(stock, SystemEmoji.image(new String(Character.toChars(PRIVATE_USE)), stock));
        assertSame(stock, SystemEmoji.image("", stock));
        assertFalse(String.join("\n", HookStatus.report()).contains("system emoji drawn"));
    }

    @Test public void nothingToDrawPassesThrough() {
        Settings.USE_SYSTEM_EMOJI.save(true);
        Bitmap stock = stock();
        assertSame(stock, SystemEmoji.image(null, stock));
        assertNull(SystemEmoji.image(DRAWABLE, null));
    }

    @Test public void pausedEarlyOrUnreadableKeepsTelegramsPicture() {
        Settings.USE_SYSTEM_EMOJI.save(true);
        Bitmap stock = stock();
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertSame(reason.name(), stock, SystemEmoji.image(DRAWABLE, stock));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertSame("early start", stock, SystemEmoji.image(DRAWABLE, stock)));
        SettingReadsForTests.breakReads(Settings.USE_SYSTEM_EMOJI);
        assertSame("unreadable switch", stock, SystemEmoji.image(DRAWABLE, stock));
        assertFalse(HookStatus.missing(FamilyNames.USE_SYSTEM_FONT).isEmpty());
    }

    /** Telegram's picture, a solid square so anything drawn over it shows. */
    private static Bitmap stock() {
        Bitmap stock = Bitmap.createBitmap(66, 66, Bitmap.Config.ARGB_8888);
        stock.eraseColor(Color.RED);
        return stock;
    }

    private static int inked(Bitmap bitmap) {
        int inked = 0;
        for (int y = 0; y < bitmap.getHeight(); y++) {
            for (int x = 0; x < bitmap.getWidth(); x++) {
                if (Color.alpha(bitmap.getPixel(x, y)) > 0) inked++;
            }
        }
        return inked;
    }
}
