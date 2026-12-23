/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ChannelNewsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private FakeHost fake;
    private Object screen;
    private Object delegate;
    private FakeChat chat;

    private static final class FakeChat {
        long id = 42L;
        boolean inNews;
        boolean notInChat;
    }

    private static final class FakeHeaderItem {
        final int id;
        String text;
        int visibility = View.VISIBLE;

        FakeHeaderItem(int id, String text) {
            this.id = id;
            this.text = text;
        }
    }

    private static final class FakeHost implements ChannelNews.Host {
        boolean stockNews = true;
        boolean requesting;
        boolean joining;
        boolean hasHeader = true;
        FakeChat chat;
        Object chatScreen;
        FakeHeaderItem addedItem;
        final List<String> calls = new ArrayList<>();
        Runnable pendingJoinDone;

        @Override public boolean stockIsNewsChannel(Object chatActivity) { return stockNews; }
        @Override public Object currentChat(Object chatActivity) { return chat; }
        @Override public boolean isInNews(Object c) { return ((FakeChat) c).inNews; }
        @Override public long chatId(Object c) { return ((FakeChat) c).id; }
        @Override public boolean isNotInChat(Object c) { return ((FakeChat) c).notInChat; }
        @Override public boolean isMembershipRequesting(Object chatActivity) { return requesting; }
        @Override public boolean isJoiningChannel(Object chatActivity, long id) { return joining; }
        @Override public void changeChannelNews(Object chatActivity, boolean news, boolean leave, boolean addedToNews) {
            calls.add("change:" + news + "," + leave + "," + addedToNews);
        }
        @Override public void joinIntoNews(Object chatActivity, Runnable onDone) {
            calls.add("joinIntoNews");
            pendingJoinDone = onDone;
        }
        @Override public Object reloadCurrentChat(Object chatActivity) {
            calls.add("reload");
            return chat;
        }
        @Override public void updateBottomOverlay(Object chatActivity) {
            calls.add("updateOverlay");
        }
        @Override public boolean hasHeader(Object chatActivity) { return hasHeader; }
        @Override public Object addHeaderItem(Object chatActivity, int id, int icon, String text) {
            addedItem = new FakeHeaderItem(id, text);
            calls.add("addHeader:" + id + ":" + text);
            return addedItem;
        }
        @Override public void setHeaderText(Object item, String text) {
            ((FakeHeaderItem) item).text = text;
            calls.add("setText:" + text);
        }
        @Override public void setHeaderVisibility(Object item, int visibility) {
            ((FakeHeaderItem) item).visibility = visibility;
            calls.add("setVis:" + visibility);
        }
        @Override public Object chatOf(Object delegate) { return chatScreen; }
    }

    @Before public void setUp() {
        restore();
        fake = new FakeHost();
        screen = new Object();
        delegate = new Object();
        chat = new FakeChat();
        fake.chat = chat;
        fake.chatScreen = screen;
        ChannelNews.host = fake;
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.CLASSIC_CHANNEL_BAR);
        Settings.CLASSIC_CHANNEL_BAR.resetToDefault();
        ChannelNews.clearForTests();
        HookStatus.clear();
    }

    private static String report() { return String.join("\n", HookStatus.report()); }

    @Test public void offByDefaultAndPausedKeepStockNewsBar() {
        assertFalse(Settings.CLASSIC_CHANNEL_BAR.get());
        assertTrue(ChannelNews.useNewsBar(true));
        assertFalse(ChannelNews.useNewsBar(false));

        Settings.CLASSIC_CHANNEL_BAR.save(true);
        assertFalse(ChannelNews.useNewsBar(true));
        assertTrue(report().contains("classic channel bar shown"));

        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertTrue(reason.name(), ChannelNews.useNewsBar(true));
            assertFalse(reason.name(), ChannelNews.onClassicNewsJoinClick(screen));
            PauseForTests.resume();
        }
    }

    @Test public void inNewsChannelShowsClassicJoinAndMovesToChatsOnTap() {
        Settings.CLASSIC_CHANNEL_BAR.save(true);
        chat.inNews = true;
        chat.notInChat = false;

        // Treated as not-in-chat for the Join overlay while in_news == true.
        assertTrue(ChannelNews.treatAsNotInChat(screen, false));
        // Ordinary joined channel (inNews == false) stays joined (shows Mute/Unmute).
        chat.inNews = false;
        assertFalse(ChannelNews.treatAsNotInChat(screen, false));

        // Tapping Join on an in_news channel moves it from News into Chats.
        chat.inNews = true;
        assertTrue(ChannelNews.onClassicNewsJoinClick(screen));
        assertEquals(List.of("change:false,false,false"), fake.calls);

        // In-flight request keeps spinner active and ignores duplicate taps.
        fake.calls.clear();
        fake.requesting = true;
        assertTrue(ChannelNews.stillRequesting(screen, false));
        assertTrue(ChannelNews.onClassicNewsJoinClick(screen));
        assertTrue(fake.calls.isEmpty());
    }

    @Test public void headerMenuAddsUpdatesHidesAndHandlesAllThreeChannelStates() {
        Settings.CLASSIC_CHANNEL_BAR.save(true);
        chat.inNews = false;
        chat.notInChat = true;

        ChannelNews.headerMenu(screen);
        assertNotNull(fake.addedItem);
        assertEquals(ChannelNews.HEADER_ITEM, fake.addedItem.id);
        assertEquals("Add to News", fake.addedItem.text);
        assertEquals(View.VISIBLE, fake.addedItem.visibility);

        // Unrelated header click passes through untouched.
        assertFalse(ChannelNews.headerClick(delegate, -72));

        // Clicking Add to News on an unjoined channel calls joinIntoNews, then finishes moving to News.
        fake.calls.clear();
        assertTrue(ChannelNews.headerClick(delegate, ChannelNews.HEADER_ITEM));
        assertEquals(List.of("joinIntoNews"), fake.calls);
        assertNotNull(fake.pendingJoinDone);

        // Server joined channel with in_news still false -> callback calls changeChannelNews(true, false, true).
        fake.calls.clear();
        chat.notInChat = false;
        chat.inNews = false;
        fake.pendingJoinDone.run();
        assertTrue(fake.calls.contains("change:true,false,true"));

        // Once in_news == true, header updates to Remove from News and click removes/leaves.
        fake.calls.clear();
        chat.inNews = true;
        ChannelNews.headerMenu(screen);
        assertEquals("Remove from News", fake.addedItem.text);
        assertEquals(View.VISIBLE, fake.addedItem.visibility);
        assertTrue(ChannelNews.headerClick(delegate, ChannelNews.HEADER_ITEM));
        assertTrue(fake.calls.contains("change:false,true,false"));

        // Joined channel in Chats: clicking Add to News calls changeChannelNews(true, false, true).
        fake.calls.clear();
        chat.inNews = false;
        chat.notInChat = false;
        assertTrue(ChannelNews.headerClick(delegate, ChannelNews.HEADER_ITEM));
        assertEquals(List.of("change:true,false,true"), fake.calls);

        // Turning switch off hides the existing header item and swallows stray clicks.
        Settings.CLASSIC_CHANNEL_BAR.save(false);
        fake.calls.clear();
        ChannelNews.headerMenu(screen);
        assertEquals(View.GONE, fake.addedItem.visibility);
        assertTrue(ChannelNews.headerClick(delegate, ChannelNews.HEADER_ITEM));
        assertEquals(List.of("setVis:" + View.GONE), fake.calls);
    }

    @Test public void unreadableSettingFallsBackToStockSafely() {
        Settings.CLASSIC_CHANNEL_BAR.save(true);
        SettingReadsForTests.breakReads(Settings.CLASSIC_CHANNEL_BAR);
        assertTrue(ChannelNews.useNewsBar(true));
        assertFalse(ChannelNews.onClassicNewsJoinClick(screen));
        assertFalse(HookStatus.missing(FamilyNames.HIDE_CHANNEL_BUTTONS).isEmpty());
    }
}
