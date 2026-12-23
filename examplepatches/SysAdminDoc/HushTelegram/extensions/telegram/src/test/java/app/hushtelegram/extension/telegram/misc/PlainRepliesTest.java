/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Plain replies and quotes: which lines leave a person's colors for the theme's own. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PlainRepliesTest {
    private static final int NONE = -1;
    private static final int REPLY = 0;
    private static final int QUOTE = 1;
    private static final int CODE = 2;
    private static final int LINK = 3;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.PLAIN_REPLIES);
        Settings.PLAIN_REPLIES.resetToDefault();
        HookStatus.clear();
    }

    private void assertStock(String why) {
        for (int kind : new int[]{REPLY, QUOTE, CODE, LINK}) assertFalse(why + ", kind " + kind, PlainReplies.plain(NONE, kind));
    }

    @Test public void offByDefaultEveryLineKeepsItsColors() {
        assertFalse(Settings.PLAIN_REPLIES.get());
        assertStock("off");
    }

    @Test public void onRepliesQuotesAndLinkPreviewsTurnPlain() {
        Settings.PLAIN_REPLIES.save(true);
        for (int kind : new int[]{REPLY, QUOTE, LINK}) assertTrue("kind " + kind, PlainReplies.plain(NONE, kind));
        assertFalse("a code block has the theme's color already", PlainReplies.plain(NONE, CODE));
        assertTrue(String.join("\n", HookStatus.report()).contains(PlainReplies.PLAIN));
        Settings.PLAIN_REPLIES.save(false);
        assertStock("turned off again");
    }

    /** The page where you pick your own color has to show that color, the first one included. */
    @Test public void theColorPagePreviewKeepsTheColorBeingTriedOut() {
        Settings.PLAIN_REPLIES.save(true);
        for (int picked : new int[]{0, 5, 12}) for (int kind : new int[]{REPLY, QUOTE, LINK}) assertFalse(PlainReplies.plain(picked, kind));
    }

    @Test public void pausingAnEarlyStartOrAFailureKeepsTelegramsColors() {
        Settings.PLAIN_REPLIES.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertStock(reason.name());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertStock("an early start"));
        assertEquals("none of that is a failure", 0, HookStatus.missing(FamilyNames.AMOLED_BLACK).size());
        SettingReadsForTests.breakReads(Settings.PLAIN_REPLIES);
        assertStock("an unreadable switch");
        assertFalse(HookStatus.missing(FamilyNames.AMOLED_BLACK).isEmpty());
    }
}
