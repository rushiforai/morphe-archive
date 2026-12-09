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
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class PinnedSearchTest {
    /** The stories row's height on the chat list, in pixels, while there is one. */
    private static final int STORIES = 200;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void reset() { restore(); }
    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.KEEP_SEARCH_FIELD);
        Settings.KEEP_SEARCH_FIELD.resetToDefault();
        PinnedSearch.clearForTests();
        HookStatus.clear();
    }

    private static String report() { return String.join("\n", HookStatus.report()); }

    /**
     * Telegram's chat list as the patched app runs it: {@link #setScrollY} asks the runtime first,
     * the way the hook at the top of the setter does, then keeps what it answers.
     */
    private static final class ChatList {
        int stories = STORIES;
        float scrollY;

        void setScrollY(float value) {
            scrollY = PinnedSearch.offset(stories, this, value);
        }
    }

    @Test public void offByDefaultTheBarMovesAsTelegramAsks() {
        assertFalse(Settings.KEEP_SEARCH_FIELD.get());
        ChatList chats = new ChatList();
        chats.setScrollY(-344f);
        assertEquals(-344f, chats.scrollY, 0f);
        chats.setScrollY(0f);
        assertEquals(0f, chats.scrollY, 0f);
        assertTrue(report().contains(FamilyNames.HIDE_CONTACTS_TAB));
        assertFalse(report().contains("search field kept"));
    }

    @Test public void onTheBarStopsWhereTheStoriesRowEnds() {
        Settings.KEEP_SEARCH_FIELD.save(true);
        ChatList chats = new ChatList();
        // The stories row still folds away: down to its height the bar goes where Telegram asks.
        for (float asked : new float[] {0f, -1f, -150f, -STORIES}) {
            chats.setScrollY(asked);
            assertEquals(asked, chats.scrollY, 0f);
        }
        assertFalse(report().contains("search field kept"));
        // Past it the search field would start to go, so the bar stays there.
        for (float asked : new float[] {-STORIES - 0.5f, -300f, -344f}) {
            chats.setScrollY(asked);
            assertEquals(-STORIES, chats.scrollY, 0f);
        }
        assertTrue(report().contains("search field kept"));
        // Scrolling back up brings the stories row back as Telegram has it.
        chats.setScrollY(-80f);
        assertEquals(-80f, chats.scrollY, 0f);
    }

    @Test public void withNoStoriesRowTheBarStaysWhereItStarts() {
        Settings.KEEP_SEARCH_FIELD.save(true);
        ChatList chats = new ChatList();
        chats.stories = 0;
        chats.setScrollY(-144f);
        assertEquals(0f, chats.scrollY, 0f);
        // A height Telegram can't have counts as no stories row.
        chats.stories = -5;
        chats.setScrollY(-144f);
        assertEquals(0f, chats.scrollY, 0f);
    }

    @Test public void pausingAnEarlyStartOrAnUnreadableSwitchLeavesTheBarToTelegram() {
        Settings.KEEP_SEARCH_FIELD.save(true);
        ChatList chats = new ChatList();
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            chats.setScrollY(-344f);
            assertEquals(reason.name(), -344f, chats.scrollY, 0f);
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> {
            chats.setScrollY(-300f);
            assertEquals(-300f, chats.scrollY, 0f);
        });
        SettingReadsForTests.breakReads(Settings.KEEP_SEARCH_FIELD);
        chats.setScrollY(-344f);
        assertEquals(-344f, chats.scrollY, 0f);
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void closingTheSettingsMovesEachChatListAgainToWhatTelegramLastAsked() {
        ChatList chats = new ChatList();
        ChatList archive = new ChatList();
        chats.setScrollY(-344f);
        archive.setScrollY(-120f);
        List<Object> moved = new ArrayList<>();
        PinnedSearch.scroll = (screen, offset) -> {
            moved.add(screen);
            ((ChatList) screen).setScrollY(offset);
        };
        // Turned on: the list scrolled past the stories row gets its search field back.
        Settings.KEEP_SEARCH_FIELD.save(true);
        PinnedSearch.settingsClosed();
        ShadowLooper.idleMainLooper();
        assertEquals(2, moved.size());
        assertTrue(moved.contains(chats) && moved.contains(archive));
        assertEquals(-STORIES, chats.scrollY, 0f);
        assertEquals(-120f, archive.scrollY, 0f);
        assertTrue(report().contains("search field placed again"));
        // Turned off: it goes back to where Telegram asked, not where the switch held it.
        Settings.KEEP_SEARCH_FIELD.save(false);
        PinnedSearch.settingsClosed();
        ShadowLooper.idleMainLooper();
        assertEquals(-344f, chats.scrollY, 0f);
        assertEquals(-120f, archive.scrollY, 0f);
    }

    @Test public void closingTheSettingsBeforeAnyChatListMovedDoesNothing() {
        List<Object> moved = new ArrayList<>();
        PinnedSearch.scroll = (screen, offset) -> moved.add(screen);
        PinnedSearch.settingsClosed();
        ShadowLooper.idleMainLooper();
        assertEquals(List.of(), moved);
        // The stub as shipped, on a build the patch couldn't fill it for, does nothing either.
        PinnedSearch.clearForTests();
        new ChatList().setScrollY(-344f);
        PinnedSearch.settingsClosed();
        ShadowLooper.idleMainLooper();
        assertTrue(HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB).isEmpty());
    }

    @Test public void aChatListThatFailsToMoveDoesntStopTheOthers() {
        ChatList broken = new ChatList();
        ChatList chats = new ChatList();
        broken.setScrollY(-344f);
        chats.setScrollY(-344f);
        Settings.KEEP_SEARCH_FIELD.save(true);
        PinnedSearch.scroll = (screen, offset) -> {
            if (screen == broken) throw new IllegalStateException("gone");
            ((ChatList) screen).setScrollY(offset);
        };
        PinnedSearch.settingsClosed();
        ShadowLooper.idleMainLooper();
        assertEquals(-STORIES, chats.scrollY, 0f);
        assertTrue(String.join("\n", HookStatus.missing(FamilyNames.HIDE_CONTACTS_TAB)).contains("search field after the settings"));
    }
}
