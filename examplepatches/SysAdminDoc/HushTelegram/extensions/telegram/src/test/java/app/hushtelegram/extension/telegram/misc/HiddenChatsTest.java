/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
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
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import android.view.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class HiddenChatsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private HiddenChatsForTests.Fake telegram;

    @Before public void setUp() {
        // The chat list, the archive (folder 1) and a folder of its own, with one tab's list.
        telegram = HiddenChatsForTests.use(new HiddenChatsForTests.Fake().folder(0, 11, 12, 13).folder(1, 14).folder(2, 12));
        HiddenChatsForTests.Filter tab = new HiddenChatsForTests.Filter();
        tab.dialogs.add(new HiddenChatsForTests.Dialog(11));
        tab.dialogs.add(new HiddenChatsForTests.Dialog(12));
        telegram.filters = new Object[]{tab, null};
        telegram.users.put(0, 1000L);
        telegram.users.put(1, 2000L);
        Settings.HIDDEN_CHATS.resetToDefault();
        HookStatus.clear();
    }

    @After public void tearDown() {
        HiddenChatsForTests.restore();
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.HIDDEN_CHATS);
        Settings.HIDDEN_CHATS.resetToDefault();
        HookStatus.clear();
    }

    private String report() {
        return String.join("\n", HookStatus.report());
    }

    private List<String> tab() {
        return Collections.singletonList(String.valueOf(telegram.filterDialogs(telegram.filters[0])));
    }

    private static LinkedHashSet<Long> ids(Long... ids) {
        return new LinkedHashSet<>(Arrays.asList(ids));
    }

    @Test public void offByDefaultEveryChatStays() {
        HiddenChats.hide(1000, ids(12L));
        assertFalse(Settings.HIDDEN_CHATS.get());
        HiddenChats.prune(new Object());
        assertEquals(Arrays.asList("0: [11, 12, 13]", "1: [14]", "2: [12]"), telegram.lists());
        assertTrue(report(), report().contains(FamilyNames.HIDE_FOLDER_COUNTERS + ": invoked 1"));
        assertFalse(report(), report().contains(HiddenChats.LEFT_OUT));
    }

    @Test public void onTheHiddenChatsLeaveEveryFolderAndTab() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L, 14L));
        HiddenChats.prune(new Object());
        // The folder that held only a hidden chat is left empty, so Telegram drops it with the other empty ones.
        assertEquals(Arrays.asList("0: [11, 13]", "1: []", "2: []"), telegram.lists());
        assertEquals(Collections.singletonList("[11]"), tab());
        assertTrue(report(), report().contains(HiddenChats.LEFT_OUT));
        // A sort with nothing to leave out counts nothing.
        HookStatus.clear();
        HiddenChats.prune(new Object());
        assertFalse(report(), report().contains(HiddenChats.LEFT_OUT));
    }

    @Test public void eachAccountKeepsItsOwnHiddenChats() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(11L));
        HiddenChats.hide(2000, ids(13L));
        assertEquals(ids(11L), HiddenChats.hidden(1000));
        assertEquals(ids(13L), HiddenChats.hidden(2000));
        // The sort reads the user its own controller belongs to, not the account shown.
        telegram.controllerUser = 2000;
        telegram.selected = 0;
        HiddenChats.prune(new Object());
        assertEquals("0: [11, 12]", telegram.lists().get(0));
        // No one signed in hides nothing and saves nothing.
        telegram.controllerUser = 0;
        assertFalse(HiddenChats.hide(0, ids(11L)));
        assertEquals(Collections.emptySet(), HiddenChats.hidden(0));
        // An empty pick clears the account's list.
        assertTrue(HiddenChats.hide(1000, Collections.emptySet()));
        assertEquals(Collections.emptySet(), HiddenChats.hidden(1000));
        assertEquals(ids(13L), HiddenChats.hidden(2000));
    }

    @Test public void pauseMissingContextAndBrokenReadsLeaveEveryChat() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L));
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            HiddenChats.prune(new Object());
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> HiddenChats.prune(new Object()));
        SettingReadsForTests.breakReads(Settings.HIDDEN_CHATS);
        HiddenChats.prune(new Object());
        SettingReadsForTests.mend(Settings.HIDDEN_CHATS);
        assertEquals(Arrays.asList("0: [11, 12, 13]", "1: [14]", "2: [12]"), telegram.lists());
        // Telegram's side changing under the hook leaves the lists as they were and says so.
        HiddenChatsForTests.use(new HiddenChatsForTests.Fake() {
            @Override public long dialogId(Object dialog) { throw new IllegalStateException("Telegram changed"); }
        }.folder(0, 12));
        HiddenChats.prune(new Object());
        assertTrue(report(), report().contains("hidden chats"));
        assertFalse(report(), report().contains(HiddenChats.LEFT_OUT));
    }

    @Test public void theSettingsPageSeesTheChatsArchivedOnesAndHiddenOnesTelegramDropped() {
        telegram.chats(0, 0, 11, 12).chats(0, 1, 14, 12);
        telegram.names.put(11L, "Alice");
        telegram.names.put(12L, "  ");
        telegram.names.put(14L, "Old news");
        HiddenChats.hide(1000, ids(14L, 99L));
        HiddenChats.Shown shown = HiddenChats.shown();
        assertEquals(1000L, shown.user);
        assertEquals(0, shown.account);
        List<String> names = new ArrayList<>();
        for (HiddenChats.Chat chat : shown.chats) names.add(chat.id + "=" + chat.name);
        // Each once, a blank name falls back to the id, and a hidden chat Telegram doesn't list now still shows to untick.
        assertEquals(Arrays.asList("11=Alice", "12=12", "14=Old news", "99=99"), names);
        assertArrayEquals(new boolean[]{false, false, true, true}, shown.ticked());
        // Another account shows its own.
        telegram.selected = 1;
        assertEquals(2000L, HiddenChats.shown().user);
        assertEquals(Collections.emptySet(), HiddenChats.shown().hidden);
        // Telegram's side can't be read: the page hears it, nothing throws.
        telegram.broken = true;
        assertNull(HiddenChats.shown());
        assertTrue(report(), report().contains("chat list for hiding"));
        // The report names the first hook that broke, so the refresh's own failure gets a clean slate.
        HookStatus.clear();
        HiddenChats.refreshAll();
        assertTrue(report(), report().contains("chat list refresh"));
    }

    @Test public void yourOwnChatIsSavedMessagesNotYourName() {
        telegram.chats(0, 0, 1000, 11);
        telegram.names.put(1000L, "M");
        telegram.names.put(11L, "Alice");
        List<String> names = new ArrayList<>();
        for (HiddenChats.Chat chat : HiddenChats.shown().chats) names.add(chat.id + "=" + chat.name);
        assertEquals(Arrays.asList("1000=Saved Messages", "11=Alice"), names);
    }

    @Test public void aHiddenPinnedChatKeepsItsPlaceInThePinOrderTelegramSends() {
        Object controller = new Object();
        // Pins 13 (5), hidden 12 (4), 11 (3), hidden 15 (6) in the archive, then the unpinned 16 and hidden 17.
        ArrayList<Object> list = new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(13).pin(5),
            new HiddenChatsForTests.Dialog(12).pin(4), new HiddenChatsForTests.Dialog(11).pin(3),
            new HiddenChatsForTests.Dialog(16), new HiddenChatsForTests.Dialog(17)));
        ArrayList<Object> archive = new ArrayList<>(Collections.singletonList(new HiddenChatsForTests.Dialog(15).pin(6)));
        telegram.folders.clear();
        telegram.folders.put(0, list);
        telegram.folders.put(1, archive);
        // Off, the list goes through as it is.
        HiddenChats.hide(1000, ids(12L, 15L, 17L));
        HiddenChats.prune(controller);
        assertTrue(list == HiddenChats.pinOrder(controller, 0, list));
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.prune(controller);
        assertEquals("[13, 11, 16]", list.toString());
        HookStatus.clear();
        Object order = HiddenChats.pinOrder(controller, 0, list);
        // The hidden pin goes back between the pins it sat between, the unpinned hidden chat stays out, and the list on screen doesn't change.
        assertEquals("[13, 12, 11, 16]", order.toString());
        assertEquals("[13, 11, 16]", list.toString());
        assertTrue(report(), report().contains(HiddenChats.KEPT_PINNED));
        // Each folder gets its own: the archive's hidden pin goes first in the archive's order.
        assertEquals("[15, 18]", HiddenChats.pinOrder(controller, 1, new ArrayList<>(Collections.singletonList(
            new HiddenChatsForTests.Dialog(18).pin(2)))).toString());
        // Another controller, an empty list, and a chat unticked since the sort all leave the list alone.
        assertTrue(list == HiddenChats.pinOrder(new Object(), 0, list));
        ArrayList<Object> empty = new ArrayList<>();
        assertTrue(empty == HiddenChats.pinOrder(controller, 0, empty));
        HiddenChats.hide(1000, ids(15L, 17L));
        assertTrue(list == HiddenChats.pinOrder(controller, 0, list));
        // Switched off after the sort, nothing comes back either.
        HiddenChats.hide(1000, ids(12L));
        Settings.HIDDEN_CHATS.save(false);
        assertTrue(list == HiddenChats.pinOrder(controller, 0, list));
    }

    @Test public void aPinOrderThatCantBeReadGoesOutAsTelegramMadeIt() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L));
        Object controller = new Object();
        ArrayList<Object> list = new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(11).pin(1),
            new HiddenChatsForTests.Dialog(12).pin(2)));
        telegram.folders.clear();
        telegram.folders.put(0, list);
        HiddenChats.prune(controller);
        HiddenChatsForTests.use(new HiddenChatsForTests.Fake() {
            @Override public boolean pinned(Object dialog) { throw new IllegalStateException("Telegram changed"); }
        });
        HookStatus.clear();
        assertTrue(list == HiddenChats.pinOrder(controller, 0, list));
        assertTrue(report(), report().contains("pinned order"));
    }

    @Test public void anUnpinFromAnotherDeviceSticksOnAHiddenChat() {
        Object controller = new Object();
        long secret = 0x4000000000000007L;
        HiddenChatsForTests.Dialog gone = new HiddenChatsForTests.Dialog(12).pin(4);
        HiddenChatsForTests.Dialog stays = new HiddenChatsForTests.Dialog(14).pin(2);
        HiddenChatsForTests.Dialog hiddenSecret = new HiddenChatsForTests.Dialog(secret).pin(1);
        ArrayList<Object> list = new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(13).pin(5), gone, stays, hiddenSecret));
        telegram.folders.clear();
        telegram.folders.put(0, list);
        // Off, nothing here touches a pin.
        HiddenChats.hide(1000, ids(12L, 14L, secret));
        HiddenChats.prune(controller);
        ArrayList<Long> named = new ArrayList<>(Arrays.asList(13L, 14L));
        HiddenChats.serverPins(controller, 0, named);
        assertTrue(gone.pinned);
        assertEquals(Arrays.asList(13L, 14L), named);
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.prune(controller);
        // Another folder's answer and another controller's leave these alone too.
        HiddenChats.serverPins(controller, 1, named);
        HiddenChats.serverPins(new Object(), 0, named);
        assertTrue(gone.pinned);
        HiddenChats.serverPins(controller, 0, named);
        assertFalse(gone.pinned);
        assertEquals(0, gone.pinnedNum);
        // A chat the server still names keeps its pin, and a secret chat's pin was never the server's to drop.
        assertTrue(stays.pinned);
        assertEquals(2, stays.pinnedNum);
        assertTrue(hiddenSecret.pinned);
        assertEquals(Arrays.asList(13L, 14L, secret), named);
        // So the next order Telegram sends doesn't put the unpinned chat back.
        assertEquals("[13, 14, " + secret + "]", HiddenChats.pinOrder(controller, 0, list).toString());
    }

    @Test public void serverPinsThatCantBeReadLeaveEveryPinAlone() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L));
        Object controller = new Object();
        HiddenChatsForTests.Dialog hidden = new HiddenChatsForTests.Dialog(12).pin(2);
        telegram.folders.clear();
        telegram.folders.put(0, new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(11).pin(1), hidden)));
        HiddenChats.prune(controller);
        HiddenChatsForTests.use(new HiddenChatsForTests.Fake() {
            @Override public boolean pinned(Object dialog) { throw new IllegalStateException("Telegram changed"); }
        });
        HookStatus.clear();
        HiddenChats.serverPins(controller, 0, new ArrayList<>(Collections.singletonList(11L)));
        assertTrue(hidden.pinned);
        assertTrue(report(), report().contains("server pins"));
    }

    @Test public void hiddenPinsTakeTheirRoomInTheChatListsPinLimit() {
        Object controller = new Object();
        long secret = 0x4000000000000007L;
        telegram.users.put(0, 1000L);
        telegram.users.put(1, 2000L);
        telegram.folders.clear();
        telegram.folders.put(0, new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(13).pin(5),
            new HiddenChatsForTests.Dialog(12).pin(4), new HiddenChatsForTests.Dialog(14).pin(3),
            new HiddenChatsForTests.Dialog(secret).pin(2), new HiddenChatsForTests.Dialog(17))));
        telegram.folders.put(1, new ArrayList<>(Collections.singletonList(new HiddenChatsForTests.Dialog(15).pin(6))));
        HiddenChats.hide(1000, ids(12L, 14L, 15L, 17L, secret));
        // Off, the limit is Telegram's.
        HiddenChats.prune(controller);
        assertEquals(5, HiddenChats.pinRoom(5));
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.prune(controller);
        // Two pins hidden: the unpinned chat, the archive's pin and the secret chat's own limit don't count.
        assertEquals(3, HiddenChats.pinRoom(5));
        assertEquals(0, HiddenChats.pinRoom(1));
        // Another account's list has its own limit.
        telegram.selected = 1;
        assertEquals(5, HiddenChats.pinRoom(5));
        telegram.selected = 0;
        // A chat unticked since the sort has given its room back.
        HiddenChats.hide(1000, ids(14L));
        assertEquals(4, HiddenChats.pinRoom(5));
    }

    /** #24: the forward picker, a folder tab's and the share sheet don't give a hidden chat away. */
    @Test public void hiddenChatsStayOutOfTheForwardAndShareLists() {
        long saved = 1000L;
        telegram.users.put(0, saved);
        ArrayList<Object> everyChat = new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(saved),
            new HiddenChatsForTests.Dialog(11), new HiddenChatsForTests.Dialog(12)));
        telegram.forward.addAll(everyChat);
        HiddenChatsForTests.Filter tab = (HiddenChatsForTests.Filter) telegram.filters[0];
        tab.forward.addAll(everyChat);
        ArrayList<Object> quick = new ArrayList<>(Arrays.asList(saved, 11L, 12L, 40L));
        HiddenChats.hide(1000, ids(saved, 12L));

        // Off, every list is Telegram's, and the sheet gets Telegram's own list back.
        HiddenChats.prune(new Object());
        assertEquals(3, telegram.forward.size());
        assertSame(everyChat, HiddenChats.shareSheetChats(everyChat));
        HiddenChats.quickShareIds(quick);
        assertEquals(4, quick.size());

        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.prune(new Object());
        // Saved Messages stays: it's what the pickers lead with, and it isn't private from anyone.
        assertEquals(Arrays.asList(saved, 11L), idsOf(telegram.forward));
        assertEquals(Arrays.asList(saved, 11L), idsOf(tab.forward));
        ArrayList<?> sheet = HiddenChats.shareSheetChats(everyChat);
        assertEquals(Arrays.asList(saved, 11L), idsOf(sheet));
        assertEquals("the list the rest of Telegram walks keeps every chat", 3, everyChat.size());
        HiddenChats.quickShareIds(quick);
        assertEquals(Arrays.asList(saved, 11L, 40L), quick);
    }

    /** A Telegram that changed can't cost anyone the share sheet. */
    @Test public void aShareSheetThatCantReadTheHiddenChatsListsThemAll() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L));
        telegram.broken = true;
        ArrayList<Object> chats = new ArrayList<>(Collections.singletonList(new HiddenChatsForTests.Dialog(12)));
        HookStatus.clear();
        assertSame(chats, HiddenChats.shareSheetChats(chats));
        assertTrue(report(), report().contains("share sheet"));
        ArrayList<Object> quick = new ArrayList<>(Collections.singletonList(12L));
        HiddenChats.quickShareIds(quick);
        assertEquals(1, quick.size());
    }

    private static List<Object> idsOf(List<?> dialogs) {
        List<Object> found = new ArrayList<>();
        for (Object dialog : dialogs) found.add(((HiddenChatsForTests.Dialog) dialog).id);
        return found;
    }

    @Test public void aPinLimitThatCantBeReadStaysTelegrams() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L));
        HiddenChatsForTests.use(new HiddenChatsForTests.Fake() {
            @Override public int selectedAccount() { throw new IllegalStateException("Telegram changed"); }
        });
        HookStatus.clear();
        assertEquals(5, HiddenChats.pinRoom(5));
        assertTrue(report(), report().contains("pin limit"));
    }

    @Test public void aSortThatBreaksKeepsOnlyWhatItTookOut() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L, 14L));
        Object controller = new Object();
        telegram.folders.clear();
        telegram.folders.put(0, new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(11).pin(1),
            new HiddenChatsForTests.Dialog(12).pin(2))));
        HiddenChats.prune(controller);
        // The next sort breaks before it reads a folder: the pin the last one took out isn't sent again.
        HiddenChatsForTests.use(new HiddenChatsForTests.Fake() {
            @Override public android.util.SparseArray<?> folders(Object c) { throw new IllegalStateException("Telegram changed"); }
        });
        HiddenChats.prune(controller);
        ArrayList<Object> list = new ArrayList<>(Collections.singletonList(new HiddenChatsForTests.Dialog(11).pin(1)));
        assertTrue(list == HiddenChats.pinOrder(controller, 0, list));
        // One that breaks in the archive still puts back the pin it took out of the chat list.
        HiddenChatsForTests.Fake halfway = new HiddenChatsForTests.Fake() {
            @Override public long dialogId(Object dialog) {
                if (((HiddenChatsForTests.Dialog) dialog).id == 14) throw new IllegalStateException("Telegram changed");
                return super.dialogId(dialog);
            }
        };
        halfway.folders.put(0, new ArrayList<>(Arrays.asList(new HiddenChatsForTests.Dialog(11).pin(1),
            new HiddenChatsForTests.Dialog(12).pin(2))));
        halfway.folders.put(1, new ArrayList<>(Collections.singletonList(new HiddenChatsForTests.Dialog(14).pin(3))));
        HiddenChatsForTests.use(halfway);
        HiddenChats.prune(controller);
        assertEquals("[12, 11]", HiddenChats.pinOrder(controller, 0, list).toString());
        ArrayList<Object> archive = new ArrayList<>(Collections.singletonList(new HiddenChatsForTests.Dialog(15).pin(1)));
        assertTrue(archive == HiddenChats.pinOrder(controller, 1, archive));
    }

    @Test public void aRefreshSortsTheAccountAgainAndCountsItsUnreadChatsAgain() {
        HiddenChats.refresh(1);
        assertEquals(Collections.singletonList(1), telegram.resorted);
        assertEquals(Collections.singletonList(1), telegram.recounted);
    }

    @Test public void refreshingThemAllTakesEachSignedInAccountNotOnlyTheOneShown() {
        // Slots 0 and 1 are signed in, 2 and 3 aren't, and the second account is on screen.
        telegram.selected = 1;
        HiddenChats.refreshAll();
        assertEquals(Arrays.asList(0, 1), telegram.resorted);
        assertEquals(Arrays.asList(0, 1), telegram.recounted);
    }

    @Test public void theUnreadCountsSkipOnlyTheHiddenChatsOfTheStoragesOwnAccount() {
        HiddenChats.hide(1000, ids(12L));
        HiddenChats.hide(2000, ids(13L));
        Object storage = new Object();
        // Off by default: every chat counts.
        assertFalse(HiddenChats.uncounted(storage, 12));
        Settings.HIDDEN_CHATS.save(true);
        assertTrue(HiddenChats.uncounted(storage, 12));
        assertFalse(HiddenChats.uncounted(storage, 11));
        assertFalse(HiddenChats.uncounted(storage, 13));
        // A row with no chat id is never a hidden chat.
        assertFalse(HiddenChats.uncounted(storage, 0));
        assertTrue(report(), report().contains(HiddenChats.UNCOUNTED));
        // The storage reads the user its own account belongs to, not the account shown.
        telegram.controllerUser = 2000;
        assertTrue(HiddenChats.uncounted(storage, 13));
        assertFalse(HiddenChats.uncounted(storage, 12));
        telegram.controllerUser = 0;
        assertFalse(HiddenChats.uncounted(storage, 13));
    }

    @Test public void pauseMissingContextAndBrokenReadsCountEveryChat() {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(12L));
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), HiddenChats.uncounted(new Object(), 12));
            PauseForTests.resume();
        }
        boolean[] counted = {true};
        SettingsContextRule.withoutContext(() -> counted[0] = !HiddenChats.uncounted(new Object(), 12));
        assertTrue(counted[0]);
        SettingReadsForTests.breakReads(Settings.HIDDEN_CHATS);
        assertFalse(HiddenChats.uncounted(new Object(), 12));
        SettingReadsForTests.mend(Settings.HIDDEN_CHATS);
        assertFalse(report(), report().contains(HiddenChats.UNCOUNTED));
        // Telegram's side changing under the hook counts the chat and says so.
        HiddenChatsForTests.use(new HiddenChatsForTests.Fake() {
            @Override public long controllerUser(Object controller) { throw new IllegalStateException("Telegram changed"); }
        });
        assertFalse(HiddenChats.uncounted(new Object(), 12));
        assertTrue(report(), report().contains("unread counts"));
    }

    @Test public void theLongPressItemFollowsTheSwitch() {
        Object list = new Object();
        HiddenChats.menuItem(list, new Object());
        assertEquals(Arrays.asList("48544801 Hide from chat list", "48544802 Ghost mode exception", "48544803 Fake typing",
                "48544804 Record calls here", "48544807 Rename on this phone", "48544808 Ask assistant",
                "48544818 Lock chat", "48544819 Unlock chat"), telegram.menu);
        View item = telegram.items.get(HiddenChats.MENU_ID);
        assertEquals(View.GONE, item.getVisibility());
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.menuShown(list);
        assertEquals(View.VISIBLE, item.getVisibility());
        Settings.HIDDEN_CHATS.save(false);
        HiddenChats.menuShown(list);
        assertEquals(View.GONE, item.getVisibility());
        // Another chat list's check leaves this one's item alone.
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.menuShown(new Object());
        assertEquals(View.GONE, item.getVisibility());
        assertFalse(report(), report().contains("threw"));
    }

    @Test public void aTapOnTheItemHidesThePickedChatsAndClosesTheSelection() throws Exception {
        Settings.HIDDEN_CHATS.save(true);
        HiddenChats.hide(1000, ids(13L));
        telegram.picked.addAll(Arrays.asList(11L, 12L));
        assertEquals(HiddenChats.CLOSE_SELECTION, HiddenChats.menuChoice(new Object(), HiddenChats.MENU_ID));
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        assertEquals(ids(13L, 11L, 12L), HiddenChats.hidden(1000));
        assertEquals(Collections.singletonList(0), telegram.resorted);
        assertEquals("Hidden from your chat list.", String.valueOf(ShadowToast.getTextOfLatestToast()));
        // The other account's chats are its own.
        assertEquals(Collections.emptySet(), HiddenChats.hidden(2000));
    }

    @Test public void everyOtherIdAndAnEmptyPickGoOnAsTheyCame() throws Exception {
        assertEquals(0x6a, HiddenChats.menuChoice(new Object(), 0x6a));
        assertEquals(-1, HiddenChats.menuChoice(new Object(), -1));
        // Nothing picked: the selection closes and nothing is saved.
        assertEquals(HiddenChats.CLOSE_SELECTION, HiddenChats.menuChoice(new Object(), HiddenChats.MENU_ID));
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
        assertEquals(Collections.emptySet(), HiddenChats.hidden(1000));
        assertTrue(telegram.resorted.isEmpty());
        assertNull(ShadowToast.getTextOfLatestToast());
    }

    @Test public void aBrokenReadLeavesTheTapToTelegram() {
        telegram.picked.add(11L);
        telegram.broken = true;
        assertEquals(HiddenChats.MENU_ID, HiddenChats.menuChoice(new Object(), HiddenChats.MENU_ID));
        assertTrue(report(), report().contains("hide from chat list"));
        assertEquals(Collections.emptySet(), HiddenChats.hidden(1000));
    }
}
