/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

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
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {ForwardCountsTest.Posts.class}, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class ForwardCountsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /**
     * Stands in for Telegram's posts: an Integer is a post forwarded that many times, and counts
     * are written the way Telegram shortens them. The fixture test checks the real reads.
     */
    @Implements(value = ForwardCounts.class, isInAndroidSdk = false)
    public static class Posts {
        @Implementation protected static int forwards(Object message) {
            return message instanceof Integer ? (Integer) message : 0;
        }

        @Implementation protected static String shortCount(int count) {
            return count >= 1000 ? (count / 1000) + "K" : String.valueOf(count);
        }
    }

    private static final String VIEWS = "12.3K";

    @Before public void reset() {
        restore();
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.FORWARD_COUNTS);
        Settings.FORWARD_COUNTS.resetToDefault();
        HookStatus.clear();
    }

    @Test public void offByDefaultTheViewsAreTelegramsOwn() {
        assertFalse(Settings.FORWARD_COUNTS.get());
        assertEquals(VIEWS, ForwardCounts.views(34, VIEWS));
    }

    @Test public void onTheForwardCountGoesAfterTheViewsWrittenTheWayTheViewsAre() {
        Settings.FORWARD_COUNTS.save(true);
        assertEquals(VIEWS + "  " + ForwardCounts.MARK + " 34", ForwardCounts.views(34, VIEWS));
        assertEquals(VIEWS + "  " + ForwardCounts.MARK + " 2K", ForwardCounts.views(2_400, VIEWS));
        // The arrow is the text form of the hooked arrow, never the emoji.
        assertEquals(2, ForwardCounts.MARK.length());
        assertEquals(0x21AA, ForwardCounts.MARK.charAt(0));
        assertEquals(0xFE0E, ForwardCounts.MARK.charAt(1));
        // A post nobody forwarded, or that isn't a post, keeps Telegram's text.
        assertEquals(VIEWS, ForwardCounts.views(0, VIEWS));
        assertEquals(VIEWS, ForwardCounts.views("not a message", VIEWS));
        assertEquals(VIEWS, ForwardCounts.views(null, VIEWS));
        assertNull(ForwardCounts.views(34, null));
        assertEquals("", ForwardCounts.views(34, ""));
    }

    @Test public void pauseAnEarlyStartOrAnUnreadableSwitchKeepsTelegramsViews() {
        Settings.FORWARD_COUNTS.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), VIEWS, ForwardCounts.views(34, VIEWS));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(VIEWS, ForwardCounts.views(34, VIEWS)));
        SettingReadsForTests.breakReads(Settings.FORWARD_COUNTS);
        assertEquals(VIEWS, ForwardCounts.views(34, VIEWS));
        assertFalse(HookStatus.missing(FamilyNames.SHOW_LOCAL_IDS).isEmpty());
    }
}
