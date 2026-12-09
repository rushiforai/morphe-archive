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
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class RecentStickersTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** MediaDataController's lists: recent stickers, masks, favorites, greetings. */
    private static final int STICKERS = 0;
    private static final int MASKS = 1;
    private static final int FAVORITES = 2;
    private static final int GREETINGS = 3;
    /** The server's stickers_recent_limit today. */
    private static final int SERVER = 200;

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.RECENT_STICKERS);
        Settings.RECENT_STICKERS.resetToDefault();
        HookStatus.clear();
    }

    /** What getRecentStickers cuts a list to, the way the patched method asks: the list at its start, then the 20. */
    private static int cut(int type) {
        RecentStickers.kind(type);
        return RecentStickers.shown(RecentStickers.TELEGRAM);
    }

    @Test public void byDefaultThePanelShowsTelegramsTwenty() {
        assertEquals(RecentStickers.TELEGRAM, (int) Settings.RECENT_STICKERS.get());
        assertEquals(20, cut(STICKERS));
        assertEquals(SERVER, RecentStickers.kept(STICKERS, SERVER));
        assertEquals(30, RecentStickers.kept(STICKERS, 30));
        assertTrue(String.join("\n", HookStatus.report()).contains(FamilyNames.CHANGE_STICKER_SIZE));
    }

    @Test public void aBiggerNumberShowsThatManyRecentStickers() {
        for (int picked : new int[]{50, 100, 200}) {
            Settings.RECENT_STICKERS.save(picked);
            assertEquals(String.valueOf(picked), picked, cut(STICKERS));
        }
    }

    @Test public void onlyTheRecentStickersListGrows() {
        Settings.RECENT_STICKERS.save(200);
        for (int other : new int[]{MASKS, FAVORITES, GREETINGS, 5, 6}) {
            assertEquals(String.valueOf(other), 20, cut(other));
            assertEquals(String.valueOf(other), 30, RecentStickers.kept(other, 30));
        }
        // A cut nobody named a list for, or a second cut after the first, stays Telegram's.
        assertEquals(20, RecentStickers.shown(20));
        RecentStickers.kind(STICKERS);
        assertEquals(200, RecentStickers.shown(20));
        assertEquals("the list is read once", 20, RecentStickers.shown(20));
    }

    @Test public void eachThreadCarriesItsOwnList() throws Exception {
        Settings.RECENT_STICKERS.save(100);
        RecentStickers.kind(STICKERS);
        AtomicInteger other = new AtomicInteger();
        Thread masks = new Thread(() -> other.set(cut(MASKS)));
        masks.start();
        masks.join();
        assertEquals(20, other.get());
        assertEquals("this thread's list is still the stickers'", 100, RecentStickers.shown(20));
    }

    @Test public void thePhoneKeepsThePickOnlyWhereTheServersLimitIsSmaller() {
        Settings.RECENT_STICKERS.save(100);
        assertEquals("the server keeps more already", SERVER, RecentStickers.kept(STICKERS, SERVER));
        assertEquals(100, RecentStickers.kept(STICKERS, 30));
        assertEquals(100, RecentStickers.kept(STICKERS, 100));
    }

    @Test public void aSavedNumberThatIsntOneOfTheChoicesReadsAsTelegrams() {
        for (int choice : RecentStickers.CHOICES) assertEquals(choice, RecentStickers.choice(choice));
        for (int other : new int[]{0, 19, 21, 75, 199, -50, Integer.MAX_VALUE}) {
            assertEquals(String.valueOf(other), RecentStickers.TELEGRAM, RecentStickers.choice(other));
        }
        Settings.RECENT_STICKERS.save(75);
        assertEquals(20, cut(STICKERS));
        Settings.RECENT_STICKERS.save(1000);
        assertEquals("kept within its range when saved", 200, (int) Settings.RECENT_STICKERS.get());
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableNumberKeepsTelegramsLimits() {
        Settings.RECENT_STICKERS.save(200);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 20, cut(STICKERS));
            assertEquals(reason.name(), 30, RecentStickers.kept(STICKERS, 30));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(20, cut(STICKERS)));
        SettingReadsForTests.breakReads(Settings.RECENT_STICKERS);
        assertEquals(20, cut(STICKERS));
        assertEquals(30, RecentStickers.kept(STICKERS, 30));
        assertFalse(HookStatus.missing(FamilyNames.CHANGE_STICKER_SIZE).isEmpty());
    }
}
