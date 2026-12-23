/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.graphics.Typeface;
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
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
// Real font weights need Robolectric's native graphics; the legacy shadows report 0.
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class SystemFontTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String[] ROBOTO = {"fonts/rmedium.ttf", "fonts/rmediumitalic.ttf", "fonts/ritalic.ttf",
            "fonts/rextrabold.ttf", "fonts/rcondensedbold.ttf", "fonts/rmono.ttf"};

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.USE_SYSTEM_FONT);
        Settings.USE_SYSTEM_FONT.resetToDefault();
        Settings.CODE_FONT.resetToDefault();
        SystemFont.startAgain();
        HookStatus.clear();
    }

    @Test public void offByDefaultKeepsTelegramsFiles() {
        assertFalse(Settings.USE_SYSTEM_FONT.get());
        for (String asset : ROBOTO) assertNull(asset, SystemFont.typeface(asset));
    }

    @Test public void onAnswersEveryRobotoFileWithThePhonesFace() {
        Settings.USE_SYSTEM_FONT.save(true);
        for (String asset : ROBOTO) assertNotNull(asset, SystemFont.typeface(asset));
        assertSame(Typeface.MONOSPACE, SystemFont.typeface("fonts/rmono.ttf"));
        assertTrue(String.join("\n", HookStatus.report()).contains("system font used 7"));
    }

    @Test public void weightsAndStylesFollowTheFileTheyReplace() {
        assertFace("fonts/rmedium.ttf", 500, false);
        assertFace("fonts/rmediumitalic.ttf", 500, true);
        assertFace("fonts/ritalic.ttf", 400, true);
        assertFace("fonts/rextrabold.ttf", 800, false);
        assertFace("fonts/rcondensedbold.ttf", 700, false);
    }

    @Test public void digitsInstantViewAndUnknownFilesKeepTelegramsOwn() {
        Settings.USE_SYSTEM_FONT.save(true);
        Typeface stock = Typeface.create(Typeface.SERIF, 500, false);
        for (String asset : new String[]{"fonts/num.otf", "fonts/mw_bold.ttf", "fonts/mw_bolditalic.ttf", "fonts/gram.ttf",
                "fonts/custom.ttf", ""}) {
            assertNull(asset, SystemFont.typeface(asset));
            assertSame(asset, stock, SystemFont.built(asset, stock));
        }
        assertNull(SystemFont.typeface(null));
        assertSame(stock, SystemFont.built(null, stock));
        assertNull(SystemFont.built("fonts/rmono_var.ttf", null));
        assertFalse(String.join("\n", HookStatus.report()).contains("system font used"));
    }

    @Test public void walletsMonoFollowsTheSwitchAtTheWeightWalletAskedFor() {
        Typeface medium = Typeface.create(Typeface.SERIF, 500, false);
        Typeface bold = Typeface.create(Typeface.SERIF, 700, false);
        assertSame("off by default", medium, SystemFont.built("fonts/rmono_var.ttf", medium));
        Settings.USE_SYSTEM_FONT.save(true);
        for (Typeface built : new Typeface[]{medium, bold}) {
            Typeface face = SystemFont.built("fonts/rmono_var.ttf", built);
            assertNotSame(built, face);
            assertEquals(built.getWeight(), face.getWeight());
            assertFalse(face.isItalic());
            assertEquals(Typeface.create(Typeface.MONOSPACE, built.getWeight(), false), face);
        }
        assertSame("the old Android path through the loader", Typeface.MONOSPACE, SystemFont.typeface("fonts/rmono_var.ttf"));
        assertTrue(String.join("\n", HookStatus.report()).contains("system font used 3"));
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertSame("paused", bold, SystemFont.built("fonts/rmono_var.ttf", bold));
        PauseForTests.resume();
        SettingsContextRule.withoutContext(() -> assertSame("early start", bold, SystemFont.built("fonts/rmono_var.ttf", bold)));
        SettingReadsForTests.breakReads(Settings.USE_SYSTEM_FONT);
        assertSame("unreadable switch", bold, SystemFont.built("fonts/rmono_var.ttf", bold));
        assertFalse(HookStatus.missing(FamilyNames.USE_SYSTEM_FONT).isEmpty());
    }

    @Test public void codeFollowsItsOwnPickAndTheRestStaysThePhones() {
        assertEquals("", Settings.CODE_FONT.defaultValue);
        Settings.CODE_FONT.save(SystemFont.CODE_TELEGRAM);
        assertNull("the switch is off", SystemFont.typeface("fonts/rmono.ttf"));
        Settings.USE_SYSTEM_FONT.save(true);
        assertNull("Telegram's own file", SystemFont.typeface("fonts/rmono.ttf"));
        Typeface wallet = Typeface.create(Typeface.SERIF, 500, false);
        assertSame("and Wallet's own weight of it", wallet, SystemFont.built("fonts/rmono_var.ttf", wallet));
        assertNotNull("other text is still the phone's", SystemFont.typeface("fonts/rmedium.ttf"));
        Settings.CODE_FONT.save(SystemFont.CODE_SERIF);
        Typeface serif = SystemFont.typeface("fonts/rmono.ttf");
        assertTrue("code keeps its columns", SystemFont.fixedWidth(serif));
        Settings.CODE_FONT.save("comic");
        assertSame("a choice from nowhere", Typeface.MONOSPACE, SystemFont.typeface("fonts/rmono.ttf"));
    }

    /**
     * Telegram names the phone's monospace itself when it draws code in a message, so the pick has to
     * reach that face too. It used to change only the few places that load Telegram's font file, and
     * code in chats stayed as it was.
     */
    @Test public void codeInMessagesTakesThePickAndEveryOtherFaceStays() {
        Typeface phone = Typeface.MONOSPACE;
        assertSame("off by default", phone, SystemFont.monospace(phone));
        SystemFont.startAgain();
        Settings.CODE_FONT.save(SystemFont.CODE_SERIF);
        assertSame("a pick waits for the switch", phone, SystemFont.monospace(phone));
        SystemFont.startAgain();

        Settings.USE_SYSTEM_FONT.save(true);
        Typeface code = SystemFont.monospace(phone);
        assertSame("the pick", SystemFont.preview(RuntimeEnvironment.getApplication(), SystemFont.CODE_SERIF), code);
        assertNotSame("isn't the phone's monospace", phone, code);
        for (Typeface other : new Typeface[]{Typeface.DEFAULT, Typeface.DEFAULT_BOLD, Typeface.SERIF}) {
            assertSame("other styles", other, SystemFont.monospace(other));
        }
        assertNull(SystemFont.monospace(null));

        Settings.CODE_FONT.save(SystemFont.CODE_PHONE);
        assertSame("lines already laid out keep their face until a restart", code, SystemFont.monospace(phone));
        SystemFont.startAgain();
        assertSame(phone, SystemFont.monospace(phone));
    }

    @Test public void codeInMessagesStaysThePhonesWhilePausedEarlyOrUnreadable() {
        Typeface phone = Typeface.MONOSPACE;
        Settings.USE_SYSTEM_FONT.save(true);
        Settings.CODE_FONT.save(SystemFont.CODE_SERIF);
        SettingsContextRule.withoutContext(() -> assertSame("early start", phone, SystemFont.monospace(phone)));
        assertNotSame("the early answer isn't kept", phone, SystemFont.monospace(phone));
        SystemFont.startAgain();
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertSame("paused", phone, SystemFont.monospace(phone));
        PauseForTests.resume();
        SystemFont.startAgain();
        SettingReadsForTests.breakReads(Settings.USE_SYSTEM_FONT);
        assertSame("unreadable switch", phone, SystemFont.monospace(phone));
        assertFalse(HookStatus.missing(FamilyNames.USE_SYSTEM_FONT).isEmpty());
    }

    @Test public void onlyAFixedWidthFaceDrawsCode() {
        assertTrue(SystemFont.fixedWidth(Typeface.MONOSPACE));
        assertFalse(SystemFont.fixedWidth(Typeface.DEFAULT));
        assertFalse(SystemFont.fixedWidth(null));
    }

    @Test public void pausingOrAnEarlyStartKeepsTelegramsFiles() {
        Settings.USE_SYSTEM_FONT.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertNull(reason.name(), SystemFont.typeface("fonts/rmedium.ttf"));
            assertTrue(Settings.USE_SYSTEM_FONT.savedValue());
            PauseForTests.resume();
            assertNotNull(reason.name(), SystemFont.typeface("fonts/rmedium.ttf"));
        }
        SettingsContextRule.withoutContext(() -> assertNull(SystemFont.typeface("fonts/rmedium.ttf")));
    }

    @Test public void unreadableSwitchKeepsTelegramsFilesAndReportsIt() {
        Settings.USE_SYSTEM_FONT.save(true);
        assertNotNull(SystemFont.typeface("fonts/rmedium.ttf"));
        SettingReadsForTests.breakReads(Settings.USE_SYSTEM_FONT);
        assertNull(SystemFont.typeface("fonts/rmedium.ttf"));
        assertFalse(HookStatus.missing(FamilyNames.USE_SYSTEM_FONT).isEmpty());
    }

    private static void assertFace(String asset, int weight, boolean italic) {
        Typeface face = SystemFont.forAsset(asset);
        assertNotNull(asset, face);
        assertEquals(asset + " weight", weight, face.getWeight());
        assertEquals(asset + " italic", italic, face.isItalic());
    }
}
