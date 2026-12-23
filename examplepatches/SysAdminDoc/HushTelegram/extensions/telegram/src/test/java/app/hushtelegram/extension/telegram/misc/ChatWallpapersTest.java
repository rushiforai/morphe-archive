/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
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

/** Ignore wallpapers others set: what Telegram's lookup of a chat's wallpaper answers. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ChatWallpapersTest {
    private static final String COPY = "0a0b0c";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Object wallpaper = new Object();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.IGNORE_CHAT_WALLPAPERS);
        Settings.IGNORE_CHAT_WALLPAPERS.resetToDefault();
        HookStatus.clear();
    }

    /** A person's profile as Telegram loads it, with its mark for a wallpaper the other person picked. */
    public static final class Profile {
        public boolean wallpaper_overridden;

        Profile(boolean theirs) { wallpaper_overridden = theirs; }
    }

    private void assertStock(String why) {
        assertSame(why, wallpaper, ChatWallpapers.person(new Profile(true), wallpaper));
        assertSame(why, wallpaper, ChatWallpapers.group(wallpaper));
        assertSame(why, COPY, ChatWallpapers.saved(COPY));
    }

    @Test public void offByDefaultEveryWallpaperShows() {
        assertFalse(Settings.IGNORE_CHAT_WALLPAPERS.get());
        assertStock("off");
    }

    @Test public void onOnlyYourOwnWallpaperShows() {
        Settings.IGNORE_CHAT_WALLPAPERS.save(true);
        assertNull("the other person's", ChatWallpapers.person(new Profile(true), wallpaper));
        assertSame("one you picked for this chat", wallpaper, ChatWallpapers.person(new Profile(false), wallpaper));
        assertNull("an admin's", ChatWallpapers.group(wallpaper));
        assertNull("a copy that doesn't say whose it was", ChatWallpapers.saved(COPY));
        assertTrue(String.join("\n", HookStatus.report()).contains(ChatWallpapers.IGNORED));
        Settings.IGNORE_CHAT_WALLPAPERS.save(false);
        assertStock("turned off again");
    }

    /** A chat with no wallpaper stays that way, on or off. */
    @Test public void noWallpaperIsNeverMadeUp() {
        for (boolean on : new boolean[]{false, true}) {
            Settings.IGNORE_CHAT_WALLPAPERS.save(on);
            assertNull(ChatWallpapers.person(new Profile(true), null));
            assertNull(ChatWallpapers.group(null));
            assertNull(ChatWallpapers.saved(null));
        }
    }

    /** Pause, an early start, an unreadable switch or a profile without the mark leave Telegram's answer. */
    @Test public void pausingAnEarlyStartOrAFailureKeepsTelegramsAnswer() {
        Settings.IGNORE_CHAT_WALLPAPERS.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertStock(reason.name());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertStock("an early start"));
        SettingReadsForTests.breakReads(Settings.IGNORE_CHAT_WALLPAPERS);
        assertStock("an unreadable switch");
        assertFalse(HookStatus.missing(FamilyNames.AMOLED_BLACK).isEmpty());
        SettingReadsForTests.mend(Settings.IGNORE_CHAT_WALLPAPERS);
        HookStatus.clear();

        assertSame("a profile without the mark", wallpaper, ChatWallpapers.person(new Object(), wallpaper));
        assertFalse(HookStatus.missing(FamilyNames.AMOLED_BLACK).isEmpty());
    }
}
