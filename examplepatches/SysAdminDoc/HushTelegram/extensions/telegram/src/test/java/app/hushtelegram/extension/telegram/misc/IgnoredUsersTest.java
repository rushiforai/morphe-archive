/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.IntSupplier;
import java.util.function.LongPredicate;

import app.hushtelegram.extension.shared.L10nTablesForTests;
import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import app.hushtelegram.extension.telegram.settings.SettingsEntry;
import app.hushtelegram.extension.telegram.settings.SettingsLockForTests;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.TLRPC;

/**
 * The ignore list for groups (#127): the profile menu row that fills it, the list it keeps, and the
 * three places Hide blocked users in groups' hooks leave an ignored person out. Then the follow-ups:
 * the one-group list a long press on a picture fills, the group's own menu item that shows it, and
 * reaction pictures, typing and the chat list's preview.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {IgnoredUsersTest.NativeMenu.class, IgnoredUsersTest.Messages.class,
        IgnoredUsersTest.Header.class, IgnoredUsersTest.Pictures.class},
        instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class IgnoredUsersTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** The fixture test checks the real menu bridge; this one adds a plain row to a plain menu. */
    @Implements(value = LocalIds.class, isInAndroidSdk = false)
    public static class NativeMenu {
        static int dismisses;
        @Implementation protected static View nativeAddRow(Object menu, String text) {
            TextView row = new TextView(((View) menu).getContext());
            row.setText(text);
            ((FrameLayout) menu).addView(row);
            return row;
        }
        @Implementation protected static void nativeDismiss(Object menu) { dismisses++; }
    }

    /** What the patch's field reads answer for a {@link Message}, in place of Telegram's. */
    @Implements(value = BlockedSenders.class, isInAndroidSdk = false)
    public static class Messages {
        @Implementation protected static long chat(Object message) { return ((Message) message).chat; }
        @Implementation protected static long sender(Object message) { return ((Message) message).sender; }
        @Implementation protected static boolean post(Object message) { return ((Message) message).post; }
        @Implementation protected static Object quoted(Object message) { return ((Message) message).quoted; }
        @Implementation protected static int account(Object message) { return ((Message) message).account; }
        @Implementation protected static int messageId(Object message) { return ((Message) message).id; }
        /** A person is a {@link Long} here: a reaction picture, a who-reacted row and a typing entry alike. */
        @Implementation protected static long userOf(Object user) { return user instanceof Long ? (Long) user : 0L; }
        @Implementation protected static long peerUser(Object row) { return row instanceof Long ? (Long) row : 0L; }
        @Implementation protected static long typingUser(Object typing) { return typing instanceof Long ? (Long) typing : 0L; }
        @Implementation protected static Object reactedMessage(Object list) { return ((Reactions) list).message; }
        /** Whether this build tells voice messages apart; a build that can't offers no voice row. */
        static boolean voicesKnown = true;
        @Implementation protected static boolean voiceOrRound(Object message) { return ((Message) message).voice; }
        @Implementation protected static boolean voicesKnown() { return voicesKnown; }
    }

    /** My messages' stubs for a group's menu at the top, which the ignore list's item uses too. */
    @Implements(value = MyMessages.class, isInAndroidSdk = false)
    public static class Header {
        @Implementation protected static boolean hasHeader(Object chat) { return ((Chat) chat).hasHeader; }
        @Implementation protected static boolean group(Object chat) { return ((Chat) chat).group; }
        @Implementation protected static Object chatOf(Object delegate) { return delegate; }
        @Implementation protected static long dialog(Object chat) { return ((Chat) chat).dialog; }
        @Implementation protected static Object addHeaderItem(Object chat, int id, int icon, String text) {
            ((Chat) chat).items.put(id, text);
            return text;
        }
    }

    /**
     * The picture press's stubs: a chat screen's delegate is the group's {@link Long} ID, a
     * preview's data is the person, the preview is a plain layout and the picture's menu a list.
     */
    @Implements(value = IgnoredUsers.class, isInAndroidSdk = false)
    public static class Pictures {
        static int closed;
        @Implementation protected static long avatarGroup(Object delegate) { return (Long) delegate; }
        @Implementation protected static Object previewObject(Object data) { return data; }
        @Implementation protected static Object addPreviewRow(Object layout, int icon, String text, boolean last) {
            TextView row = new TextView(((View) layout).getContext());
            row.setText(text);
            ((FrameLayout) layout).addView(row);
            return row;
        }
        @Implementation protected static void closePreview(Object layout) { closed++; }
        @SuppressWarnings("unchecked")
        @Implementation protected static void addOption(Object options, int icon, String text, Runnable action) {
            ((List<Object[]>) options).add(new Object[]{text, action});
        }
    }

    static final class Message {
        final long chat;
        final long sender;
        final boolean post;
        final Message quoted;
        int id;
        int account;
        /** A voice message or a round video. */
        boolean voice;
        /** Who first sent it, for a forward; nothing in the patch reads it, as Telegram's sender is who posted it here. */
        long forwardedFrom;

        Message(long chat, long sender, boolean post, Message quoted) {
            this.chat = chat;
            this.sender = sender;
            this.post = post;
            this.quoted = quoted;
        }
    }

    /** The list of who reacted to [message]. */
    static final class Reactions {
        final Message message;
        Reactions(Message message) { this.message = message; }
    }

    static final class Chat {
        boolean hasHeader = true;
        boolean group = true;
        long dialog = GROUP;
        final java.util.Map<Integer, String> items = new java.util.LinkedHashMap<>();
    }

    private static final long GROUP = -42L;
    private static final long SUPERGROUP = -1001234567890L;
    private static final long ANN = 42L;
    private static final long BOB = 43L;
    private static final long ME = 1L;

    private IntSupplier account;
    private LongPredicate mine;
    private IgnoredUsers.Users users;
    private IgnoredUsers.Titles titles;
    private java.util.function.LongSupplier clock;
    private final long[] now = {1000L};

    @Before public void swap() {
        account = IgnoredUsers.account;
        mine = IgnoredUsers.mine;
        users = IgnoredUsers.users;
        titles = IgnoredUsers.titles;
        clock = IgnoredUsers.clock;
        IgnoredUsers.account = () -> 0;
        IgnoredUsers.mine = id -> id == ME;
        IgnoredUsers.users = (shown, id) -> null;
        IgnoredUsers.titles = (shown, group) -> null;
        IgnoredUsers.clock = () -> now[0];
        restoreSettings();
        ShadowToast.reset();
    }

    @After public void restore() {
        IgnoredUsers.account = account;
        IgnoredUsers.mine = mine;
        IgnoredUsers.users = users;
        IgnoredUsers.titles = titles;
        IgnoredUsers.clock = clock;
        restoreSettings();
        NativeMenu.dismisses = 0;
        Pictures.closed = 0;
        Messages.voicesKnown = true;
    }

    private static void restoreSettings() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.IGNORE_LIST);
        SettingReadsForTests.mend(Settings.IGNORED_USERS);
        SettingReadsForTests.mend(Settings.IGNORED_IN_GROUPS);
        SettingReadsForTests.mend(Settings.HIDDEN_VOICES);
        SettingReadsForTests.mend(Settings.HIDE_BLOCKED_IN_GROUPS);
        Settings.IGNORE_LIST.resetToDefault();
        Settings.IGNORED_USERS.resetToDefault();
        Settings.IGNORED_IN_GROUPS.resetToDefault();
        Settings.HIDDEN_VOICES.resetToDefault();
        SettingsLockForTests.forget();
        Settings.HIDE_BLOCKED_IN_GROUPS.resetToDefault();
        HookStatus.clear();
        BlockedSenders.resetPaging();
        BlockedSenders.resetForTests();
        IgnoredUsers.resetForTests();
        MyMessages.resetForTests();
    }

    // ---- What groups leave out --------------------------------------------------------------------

    @Test public void offByDefaultAnIgnoredPersonStillShowsAndNotifies() {
        assertFalse(Settings.IGNORE_LIST.get());
        assertFalse(Settings.IGNORE_LIST.defaultValue);
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        assertEquals(0, BlockedSenders.type(said(GROUP, ANN), 0));
        assertFalse(BlockedSenders.skipNotification(said(GROUP, ANN), false));
        assertFalse(BlockedSenders.hideReply(reply(GROUP, BOB, said(GROUP, ANN))));
        assertEquals(0, rows(ANN, 0).getChildCount());
    }

    @Test public void onAnIgnoredPersonsGroupMessagesQuotesAndNotificationsAreLeftOut() {
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save(ANN + "," + 7);
        // Hide blocked users in groups stays off: the ignore list works on its own switch.
        assertFalse(Settings.HIDE_BLOCKED_IN_GROUPS.get());

        assertEquals("a message in a group", BlockedSenders.HIDDEN, BlockedSenders.type(said(GROUP, ANN), 0));
        assertEquals("a photo in a supergroup", BlockedSenders.HIDDEN, BlockedSenders.type(said(SUPERGROUP, ANN), 1));
        assertEquals("their join, a service message", BlockedSenders.HIDDEN, BlockedSenders.type(said(SUPERGROUP, ANN), 10));
        assertEquals("someone else", 0, BlockedSenders.type(said(GROUP, BOB), 0));
        assertEquals("a private chat with them", 0, BlockedSenders.type(said(ANN, ANN), 0));
        assertEquals("a channel's post", 0, BlockedSenders.type(new Message(SUPERGROUP, ANN, true, null), 0));
        assertEquals("Telegram's own hidden message", -1, BlockedSenders.type(said(GROUP, ANN), -1));

        assertTrue(BlockedSenders.skipNotification(said(GROUP, ANN), false));
        assertFalse(BlockedSenders.skipNotification(said(GROUP, BOB), false));
        assertFalse(BlockedSenders.skipNotification(said(ANN, ANN), false));

        assertTrue("a reply to them drops its quote", BlockedSenders.hideReply(reply(GROUP, BOB, said(GROUP, ANN))));
        assertFalse(BlockedSenders.hideReply(reply(GROUP, ANN, said(GROUP, BOB))));
        assertFalse(BlockedSenders.hideReply(reply(ANN, ME, said(ANN, ANN))));
        assertFalse(BlockedSenders.hideReply(reply(GROUP, BOB, null)));

        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("ignored person's message hidden"));
        assertTrue(report, report.contains("ignored person's notification skipped"));
        assertTrue(report, report.contains("reply quote hidden"));
    }

    @Test public void pausedEarlyOrUnreadableEveryMessageKeepsItsType() {
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, BlockedSenders.type(said(GROUP, ANN), 0));
            assertFalse(reason.name(), BlockedSenders.skipNotification(said(GROUP, ANN), false));
            assertFalse(reason.name(), BlockedSenders.hideReply(reply(GROUP, BOB, said(GROUP, ANN))));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertEquals(0, BlockedSenders.type(said(GROUP, ANN), 0)));
        SettingReadsForTests.breakReads(Settings.IGNORED_USERS);
        assertEquals("an unreadable list", 0, BlockedSenders.type(said(GROUP, ANN), 0));
        assertEquals("and again, from what was read", 0, BlockedSenders.type(said(GROUP, ANN), 0));
        SettingReadsForTests.mend(Settings.IGNORED_USERS);
        SettingReadsForTests.breakReads(Settings.IGNORE_LIST);
        assertEquals("an unreadable switch", 0, BlockedSenders.type(said(GROUP, ANN), 0));
        assertFalse(BlockedSenders.skipNotification(said(GROUP, ANN), false));
    }

    // ---- The list ---------------------------------------------------------------------------------

    @Test public void theListKeepsEachPersonOnceInTheOrderAddedAndTheLastTwoHundred() {
        assertEquals(Arrays.asList(7L, 5L), new ArrayList<>(IgnoredUsers.parse("5, 7,x,-3,5,0,")));
        assertTrue(IgnoredUsers.parse(null).isEmpty());
        assertTrue(IgnoredUsers.parse("").isEmpty());
        StringBuilder many = new StringBuilder();
        for (long id = 1; id <= IgnoredUsers.LIMIT + 5; id++) many.append(id).append(',');
        List<Long> kept = new ArrayList<>(IgnoredUsers.parse(many.toString()));
        assertEquals(IgnoredUsers.LIMIT, kept.size());
        assertEquals(Long.valueOf(6), kept.get(0));

        assertTrue(IgnoredUsers.set(ANN, true));
        assertTrue(IgnoredUsers.set(BOB, true));
        assertTrue(IgnoredUsers.set(ANN, true));
        assertEquals("43,42", Settings.IGNORED_USERS.get());
        assertTrue(IgnoredUsers.set(BOB, false));
        assertEquals("42", Settings.IGNORED_USERS.get());
        assertFalse("no such person", IgnoredUsers.set(0, true));
        Settings.IGNORED_USERS.save(many.toString());
        assertTrue(IgnoredUsers.set(ANN + 1000, true));
        assertEquals(IgnoredUsers.LIMIT, IgnoredUsers.count());
        assertTrue(IgnoredUsers.ids().contains(ANN + 1000));
    }

    @Test public void theSummaryCountsAndTheListNamesThemNewestFirst() {
        assertEquals("Nobody ignored yet", IgnoredUsers.summary());
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        assertEquals("1 person ignored", IgnoredUsers.summary());
        Settings.IGNORED_USERS.save(ANN + "," + BOB);
        assertEquals("2 people ignored", IgnoredUsers.summary());

        TLRPC.User ann = new TLRPC.User();
        ann.id = ANN;
        ann.first_name = "Ann";
        ann.last_name = "Lee";
        IgnoredUsers.users = (shown, id) -> shown == 0 && id == ANN ? ann : null;
        List<IgnoredUsers.Entry> entries = IgnoredUsers.entries();
        assertEquals(2, entries.size());
        assertEquals(BOB, entries.get(0).id);
        assertEquals("User ID 43", entries.get(0).label);
        assertEquals("Ann Lee\nUser ID 42", entries.get(1).label);

        IgnoredUsers.users = (shown, id) -> { throw new NoSuchMethodException("getUser"); };
        assertEquals("User ID 42", IgnoredUsers.entries().get(1).label);
        IgnoredUsers.account = () -> -1;
        assertEquals("no account showing", "User ID 42", IgnoredUsers.entries().get(1).label);

        assertEquals("No longer ignored", IgnoredUsers.unignore(BOB));
        assertEquals("42", Settings.IGNORED_USERS.get());
        assertEquals("1 person ignored", IgnoredUsers.summary());
    }

    // ---- The profile menu -------------------------------------------------------------------------

    @Test public void onlyAnotherPersonsProfileGetsTheRow() {
        Settings.IGNORE_LIST.save(true);
        FrameLayout menu = rows(ANN, 0);
        assertEquals(1, menu.getChildCount());
        TextView row = (TextView) menu.getChildAt(0);
        assertEquals("Ignore in groups", row.getText().toString());
        assertEquals("Ignore in groups", String.valueOf(row.getContentDescription()));
        assertEquals("a group or channel", 0, rows(0, 5).getChildCount());
        assertEquals("your own account", 0, rows(ME, 0).getChildCount());
        assertEquals("both at once", 0, rows(ANN, 5).getChildCount());
    }

    @Test public void tappingTheRowIgnoresAndTappingAgainStops() {
        Settings.IGNORE_LIST.save(true);
        TextView row = (TextView) rows(ANN, 0).getChildAt(0);
        assertTrue(row.performClick());
        assertEquals("Ignored in groups", ShadowToast.getTextOfLatestToast());
        assertEquals(1, NativeMenu.dismisses);
        assertEquals("42", Settings.IGNORED_USERS.get());
        assertEquals(BlockedSenders.HIDDEN, BlockedSenders.type(said(GROUP, ANN), 0));
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("Stop ignoring in groups", row.getText().toString());
        assertEquals("Stop ignoring in groups", String.valueOf(row.getContentDescription()));
        assertEquals("Stop ignoring in groups", ((TextView) rows(ANN, 0).getChildAt(0)).getText().toString());

        assertTrue(row.performClick());
        assertEquals("No longer ignored", ShadowToast.getTextOfLatestToast());
        assertEquals("", Settings.IGNORED_USERS.get());
        assertEquals(0, BlockedSenders.type(said(GROUP, ANN), 0));
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals("Ignore in groups", row.getText().toString());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("person ignored") && report.contains("person no longer ignored"));
    }

    @Test public void aSwitchChangePauseOrAnUnreadableSwitchHidesTheRow() {
        Settings.IGNORE_LIST.save(true);
        View row = rows(ANN, 0).getChildAt(0);
        Settings.IGNORE_LIST.save(false);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.GONE, row.getVisibility());
        assertTrue(row.performClick());
        assertEquals("", Settings.IGNORED_USERS.get());
        assertEquals(0, NativeMenu.dismisses);
        Settings.IGNORE_LIST.save(true);
        row.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(View.VISIBLE, row.getVisibility());
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, rows(ANN, 0).getChildCount());
            row.getViewTreeObserver().dispatchOnPreDraw();
            assertEquals(reason.name(), View.GONE, row.getVisibility());
            PauseForTests.resume();
            row.getViewTreeObserver().dispatchOnPreDraw();
            assertEquals(View.VISIBLE, row.getVisibility());
        }
        SettingsContextRule.withoutContext(() -> assertEquals(0, rows(ANN, 0).getChildCount()));
        SettingReadsForTests.breakReads(Settings.IGNORE_LIST);
        assertEquals(0, rows(ANN, 0).getChildCount());
    }

    @Test public void theProfileMenuHookAddsTheRowAfterTheOthers() {
        Settings.IGNORE_LIST.save(true);
        FrameLayout menu = new FrameLayout(RuntimeEnvironment.getApplication());
        LocalIds.addToProfile(menu, ANN, 0);
        TextView last = (TextView) menu.getChildAt(menu.getChildCount() - 1);
        assertEquals("Ignore in groups", last.getText().toString());
    }

    // ---- Ignored in one group --------------------------------------------------------------------

    @Test public void aPersonIgnoredInOneGroupIsLeftOutThereAlone() {
        Settings.IGNORE_LIST.save(true);
        assertTrue(IgnoredUsers.setIn(GROUP, ANN, true));
        assertEquals(GROUP + ":" + ANN, Settings.IGNORED_IN_GROUPS.get());
        assertEquals("the list from 0.0.28 is left as it was", "", Settings.IGNORED_USERS.get());

        assertEquals(BlockedSenders.HIDDEN, BlockedSenders.type(said(GROUP, ANN), 0));
        assertEquals("another group", 0, BlockedSenders.type(said(SUPERGROUP, ANN), 0));
        assertEquals("someone else there", 0, BlockedSenders.type(said(GROUP, BOB), 0));
        assertTrue(BlockedSenders.skipNotification(said(GROUP, ANN), false));
        assertFalse(BlockedSenders.skipNotification(said(SUPERGROUP, ANN), false));
        assertTrue(BlockedSenders.hideReply(reply(GROUP, BOB, said(GROUP, ANN))));
        assertFalse(BlockedSenders.hideReply(reply(SUPERGROUP, BOB, said(SUPERGROUP, ANN))));
        assertEquals("1 person ignored", IgnoredUsers.summary());

        assertFalse("a private chat isn't a group", IgnoredUsers.setIn(BOB, ANN, true));
        assertFalse("nobody", IgnoredUsers.setIn(GROUP, 0, true));
        assertTrue(IgnoredUsers.set(ANN, true));
        assertEquals("one person, in all groups and in one", "1 person ignored", IgnoredUsers.summary());
        assertTrue(IgnoredUsers.setIn(SUPERGROUP, BOB, true));
        assertEquals("2 people ignored", IgnoredUsers.summary());

        Settings.IGNORE_LIST.save(false);
        assertEquals("the switch off", 0, BlockedSenders.type(said(SUPERGROUP, BOB), 0));
    }

    @Test public void theOneGroupListKeepsEachPairOnceInTheOrderAddedAndTheLastTwoHundred() {
        assertEquals(Arrays.asList("-5:42", "-7:42"), IgnoredUsers.parsePairs("-7:42, 5:42,-5:42,x,-5:-1,-7:42,-5:0,42,"));
        assertTrue(IgnoredUsers.parsePairs(null).isEmpty());
        assertTrue(IgnoredUsers.parsePairs("").isEmpty());
        StringBuilder many = new StringBuilder();
        for (long id = 1; id <= IgnoredUsers.LIMIT + 5; id++) many.append("-1:").append(id).append(',');
        List<String> kept = IgnoredUsers.parsePairs(many.toString());
        assertEquals(IgnoredUsers.LIMIT, kept.size());
        assertEquals("-1:6", kept.get(0));
        assertEquals(2, IgnoredUsers.countInGroups("-5:42,-7:42,-5:43"));

        assertTrue(IgnoredUsers.allowedInGroups(""));
        assertFalse(IgnoredUsers.allowedInGroups(null));
        assertTrue(IgnoredUsers.allowedInGroups("-5:42,-1001234567890:43"));
        assertFalse(IgnoredUsers.allowedInGroups("-5:42,-5:42"));
        assertFalse(IgnoredUsers.allowedInGroups("-5:42,"));

        assertTrue(IgnoredUsers.setIn(GROUP, ANN, true));
        assertTrue(IgnoredUsers.setIn(SUPERGROUP, BOB, true));
        assertTrue(IgnoredUsers.setIn(GROUP, ANN, true));
        assertEquals(SUPERGROUP + ":" + BOB + "," + GROUP + ":" + ANN, Settings.IGNORED_IN_GROUPS.get());
        assertTrue(IgnoredUsers.inGroup(GROUP, ANN));
        assertFalse(IgnoredUsers.inGroup(SUPERGROUP, ANN));
        assertTrue(IgnoredUsers.listed(SUPERGROUP, BOB));
        assertFalse(IgnoredUsers.listed(GROUP, BOB));
        assertTrue(IgnoredUsers.setIn(GROUP, ANN, false));
        assertEquals(SUPERGROUP + ":" + BOB, Settings.IGNORED_IN_GROUPS.get());
        Settings.IGNORED_IN_GROUPS.save(many.toString());
        assertTrue(IgnoredUsers.setIn(GROUP, ANN, true));
        assertEquals(IgnoredUsers.LIMIT, IgnoredUsers.parsePairs(Settings.IGNORED_IN_GROUPS.get()).size());
        assertTrue(IgnoredUsers.inGroup(GROUP, ANN));
    }

    @Test public void theSettingsListNamesTheGroupAndATapTakesOffThatEntryAlone() {
        Settings.IGNORED_USERS.save(Long.toString(BOB));
        Settings.IGNORED_IN_GROUPS.save(GROUP + ":" + ANN + "," + SUPERGROUP + ":" + ANN);
        IgnoredUsers.titles = (shown, group) -> group == SUPERGROUP ? "Book club" : null;
        assertEquals("2 people ignored", IgnoredUsers.summary());

        List<IgnoredUsers.Entry> entries = IgnoredUsers.entries();
        assertEquals(3, entries.size());
        assertEquals(0L, entries.get(0).chat);
        assertEquals("User ID 43", entries.get(0).label);
        assertEquals(SUPERGROUP, entries.get(1).chat);
        assertEquals(ANN, entries.get(1).id);
        assertEquals("User ID 42\nOnly in Book club", entries.get(1).label);
        assertEquals(GROUP, entries.get(2).chat);
        assertEquals("User ID 42\nOnly in one group", entries.get(2).label);
        IgnoredUsers.titles = (shown, group) -> { throw new NoSuchMethodException("getChat"); };
        assertEquals("User ID 42\nOnly in one group", IgnoredUsers.entries().get(1).label);

        assertEquals("No longer ignored", IgnoredUsers.remove(entries.get(1)));
        assertEquals(GROUP + ":" + ANN, Settings.IGNORED_IN_GROUPS.get());
        assertEquals("43", Settings.IGNORED_USERS.get());
        assertEquals("No longer ignored", IgnoredUsers.remove(entries.get(0)));
        assertEquals("", Settings.IGNORED_USERS.get());
        assertEquals(GROUP + ":" + ANN, Settings.IGNORED_IN_GROUPS.get());
    }

    // ---- A group's menu at the top ----------------------------------------------------------------

    @Test public void aGroupsMenuGetsItsIgnoredListOnceWithTheSwitchOn() {
        Chat group = new Chat();
        MyMessages.headerMenu(group);
        assertTrue("off by default", group.items.isEmpty());

        Settings.IGNORE_LIST.save(true);
        assertFalse("My messages stays off", Settings.MY_MESSAGES.get());
        MyMessages.headerMenu(group);
        MyMessages.headerMenu(group);
        assertEquals(java.util.Collections.singletonMap(IgnoredUsers.ITEM, "Ignored in this group"), group.items);

        Chat channel = new Chat();
        channel.group = false;
        MyMessages.headerMenu(channel);
        assertTrue("a channel", channel.items.isEmpty());
        Chat bare = new Chat();
        bare.hasHeader = false;
        MyMessages.headerMenu(bare);
        assertTrue("a chat that built no menu", bare.items.isEmpty());
        MyMessages.headerMenu(null);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            Chat paused = new Chat();
            MyMessages.headerMenu(paused);
            assertTrue(reason.name(), paused.items.isEmpty());
            PauseForTests.resume();
        }
    }

    @Test public void theGroupsItemListsWhoIsLeftOutThereAndATapTakesThemOff() {
        Settings.IGNORE_LIST.save(true);
        Chat group = new Chat();
        assertFalse("Telegram's own items pass through", IgnoredUsers.headerClick(group, 5));
        assertTrue(MyMessages.headerClick(group, IgnoredUsers.ITEM));
        ShadowLooper.idleMainLooper();
        assertEquals("Nobody is ignored in this group", ShadowToast.getTextOfLatestToast());

        Settings.IGNORED_USERS.save(Long.toString(BOB));
        Settings.IGNORED_IN_GROUPS.save(GROUP + ":" + ANN + "," + SUPERGROUP + ":" + 7);
        SettingsEntry.OpenWhenResumed watcher = new SettingsEntry.OpenWhenResumed();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            watcher.onActivityResumed(controller.get());
            assertTrue(MyMessages.headerClick(group, IgnoredUsers.ITEM));
            ShadowLooper.idleMainLooper();
            android.app.AlertDialog list = ShadowAlertDialog.getLatestAlertDialog();
            assertTrue(list.isShowing());
            assertEquals("Tap someone to stop ignoring them", String.valueOf(shadowOf(list).getTitle()));
            String[] rows = new String[shadowOf(list).getItems().length];
            for (int i = 0; i < rows.length; i++) rows[i] = String.valueOf(shadowOf(list).getItems()[i]);
            assertArrayEquals("this group's own first, then everyone's", new String[]{"User ID 42", "User ID 43\nIn all groups"}, rows);
            shadowOf(list).clickOnItem(0);
            ShadowLooper.idleMainLooper();
            assertEquals("No longer ignored", ShadowToast.getTextOfLatestToast());
            assertEquals("the other group's stays", SUPERGROUP + ":" + 7, Settings.IGNORED_IN_GROUPS.get());
            assertEquals(Long.toString(BOB), Settings.IGNORED_USERS.get());
            assertTrue(String.join("\n", HookStatus.report()).contains("group ignore list opened"));

            Settings.IGNORE_LIST.save(false);
            ShadowToast.reset();
            assertTrue("an item left open after the switch went off is still ours", MyMessages.headerClick(group, IgnoredUsers.ITEM));
            ShadowLooper.idleMainLooper();
            assertNull(ShadowToast.getLatestToast());

            Settings.IGNORE_LIST.save(true);
            controller.get().finish();
            assertTrue(MyMessages.headerClick(group, IgnoredUsers.ITEM));
            ShadowLooper.idleMainLooper();
            assertEquals("a screen on its way out", "Couldn't open that. Try again.", ShadowToast.getTextOfLatestToast());
            watcher.onActivityPaused(controller.get());
        }
    }

    @Test public void whileSettingsAreLockedNobodyIsIgnoredOrTakenOffTheList() {
        Settings.IGNORE_LIST.save(true);
        assertTrue(SettingsLockForTests.lock());

        TextView row = (TextView) rows(ANN, 0).getChildAt(0);
        assertTrue(row.performClick());
        assertSaysLocked();
        assertEquals("", Settings.IGNORED_USERS.get());

        for (int i = 0; i < 3; i++) {
            FrameLayout preview = preview();
            IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
            IgnoredUsers.avatarPreview(preview, ANN);
            IgnoredUsers.avatarRows(preview);
            assertEquals(3, preview.getChildCount());
            assertTrue(preview.getChildAt(i).performClick());
            assertSaysLocked();
        }
        assertEquals("", Settings.IGNORED_USERS.get());
        assertEquals("", Settings.IGNORED_IN_GROUPS.get());
        assertEquals("", Settings.HIDDEN_VOICES.get());

        // The group's list still opens to look at, and a tap in it takes nobody off.
        Settings.IGNORED_IN_GROUPS.save(GROUP + ":" + ANN);
        SettingsEntry.OpenWhenResumed watcher = new SettingsEntry.OpenWhenResumed();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            watcher.onActivityResumed(controller.get());
            assertTrue(MyMessages.headerClick(new Chat(), IgnoredUsers.ITEM));
            ShadowLooper.idleMainLooper();
            shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(0);
            assertSaysLocked();
            assertEquals(GROUP + ":" + ANN, Settings.IGNORED_IN_GROUPS.get());
            watcher.onActivityPaused(controller.get());
        }
    }

    private static void assertSaysLocked() {
        ShadowLooper.idleMainLooper();
        String said = ShadowToast.getTextOfLatestToast();
        assertNotNull("nothing said the settings are locked", said);
        assertTrue(said, said.startsWith("Settings are locked."));
        ShadowToast.reset();
    }

    // ---- A long press on a picture ----------------------------------------------------------------

    @Test public void aLongPressOnAPictureInAGroupOffersIgnoringThemThereOrInAllGroups() {
        Settings.IGNORE_LIST.save(true);
        FrameLayout preview = preview();
        IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
        IgnoredUsers.avatarPreview(preview, ANN);
        IgnoredUsers.avatarRows(preview);
        assertEquals(Arrays.asList("Ignore in this group", "Ignore in all groups", "Hide their voice messages here"), texts(preview));
        // Telegram fills the preview in again once it has the full profile, and its rows go first.
        preview.removeAllViews();
        now[0] += 3000;
        IgnoredUsers.avatarPreview(preview, ANN);
        IgnoredUsers.avatarRows(preview);
        assertEquals(Arrays.asList("Ignore in this group", "Ignore in all groups", "Hide their voice messages here"), texts(preview));

        assertTrue(preview.getChildAt(0).performClick());
        ShadowLooper.idleMainLooper();
        assertEquals(1, Pictures.closed);
        assertEquals("Now ignored in this group", ShadowToast.getTextOfLatestToast());
        assertEquals(GROUP + ":" + ANN, Settings.IGNORED_IN_GROUPS.get());
        assertEquals(BlockedSenders.HIDDEN, BlockedSenders.type(said(GROUP, ANN), 0));
        assertEquals(0, BlockedSenders.type(said(SUPERGROUP, ANN), 0));

        // Already left out there, so a press there offers nothing.
        FrameLayout again = preview();
        IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
        IgnoredUsers.avatarPreview(again, ANN);
        IgnoredUsers.avatarRows(again);
        assertEquals(0, again.getChildCount());

        FrameLayout elsewhere = preview();
        IgnoredUsers.avatarPressed(SUPERGROUP, new Object(), ANN);
        IgnoredUsers.avatarPreview(elsewhere, ANN);
        IgnoredUsers.avatarRows(elsewhere);
        assertTrue(elsewhere.getChildAt(1).performClick());
        ShadowLooper.idleMainLooper();
        assertEquals("Ignored in groups", ShadowToast.getTextOfLatestToast());
        assertEquals(Long.toString(ANN), Settings.IGNORED_USERS.get());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("person ignored in one group") && report.contains("picture preview rows added"));
    }

    @Test public void onlyAFreshPressOnSomeoneElseInAGroupWithTheSwitchOnGetsTheRows() {
        Settings.IGNORE_LIST.save(true);
        assertEquals("a private chat", 0, pressed(ANN, ANN, ANN));
        assertEquals("your own account", 0, pressed(GROUP, ME, ME));
        assertEquals("a chat's picture", 0, pressed(GROUP, -7L, -7L));
        assertEquals("the preview is someone else's", 0, pressed(GROUP, ANN, BOB));
        IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
        now[0] += IgnoredUsers.PRESS_WINDOW_MS + 1;
        FrameLayout late = preview();
        IgnoredUsers.avatarPreview(late, ANN);
        IgnoredUsers.avatarRows(late);
        assertEquals("a preview long after the press", 0, late.getChildCount());

        // A preview reused for another person forgets the press.
        FrameLayout reused = preview();
        IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
        IgnoredUsers.avatarPreview(reused, ANN);
        now[0] += 5000;
        IgnoredUsers.avatarPreview(reused, BOB);
        IgnoredUsers.avatarRows(reused);
        assertEquals(0, reused.getChildCount());

        Settings.IGNORE_LIST.save(false);
        assertEquals("the switch off", 0, pressed(GROUP, ANN, ANN));
        Settings.IGNORE_LIST.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 0, pressed(GROUP, ANN, ANN));
            PauseForTests.resume();
        }
        IgnoredUsers.avatarPressed(null, null, null);
        IgnoredUsers.avatarPreview(null, null);
        IgnoredUsers.avatarRows(null);
        assertEquals(3, pressed(GROUP, ANN, ANN));
    }

    @Test public void wherePictureHasNoPreviewItsOwnMenuGetsTheRows() {
        Settings.IGNORE_LIST.save(true);
        List<Object[]> options = new ArrayList<>();
        IgnoredUsers.avatarPressed(GROUP, new Object(), BOB);
        IgnoredUsers.avatarOptions(options);
        assertEquals(3, options.size());
        assertEquals("Ignore in this group", options.get(0)[0]);
        assertEquals("Ignore in all groups", options.get(1)[0]);
        assertEquals("Hide their voice messages here", options.get(2)[0]);
        ((Runnable) options.get(0)[1]).run();
        ShadowLooper.idleMainLooper();
        assertEquals("Now ignored in this group", ShadowToast.getTextOfLatestToast());
        assertEquals(GROUP + ":" + BOB, Settings.IGNORED_IN_GROUPS.get());

        List<Object[]> later = new ArrayList<>();
        IgnoredUsers.avatarOptions(later);
        assertTrue("one press, one menu", later.isEmpty());
        IgnoredUsers.avatarPressed(SUPERGROUP, new Object(), BOB);
        now[0] += IgnoredUsers.PRESS_WINDOW_MS + 1;
        IgnoredUsers.avatarOptions(later);
        assertTrue("a menu long after the press", later.isEmpty());
        IgnoredUsers.avatarPressed(SUPERGROUP, new Object(), BOB);
        IgnoredUsers.avatarOptions(later);
        ((Runnable) later.get(1)[1]).run();
        ShadowLooper.idleMainLooper();
        assertEquals("Ignored in groups", ShadowToast.getTextOfLatestToast());
        assertEquals(Long.toString(BOB), Settings.IGNORED_USERS.get());
        IgnoredUsers.avatarOptions(null);
    }

    // ---- Reactions, typing and the chat list's preview --------------------------------------------

    @Test public void anIgnoredPersonsReactionPicturesStayOffTheirGroupsChipsAndList() {
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        Settings.IGNORED_IN_GROUPS.save(SUPERGROUP + ":" + BOB);

        ArrayList<Object> pictures = people(BOB, ANN);
        BlockedSenders.reactionsOf(said(GROUP, ME));
        assertTrue("the chip falls back to the server's count", BlockedSenders.reactors(pictures).isEmpty());
        assertEquals("Telegram's own list is never changed", people(BOB, ANN), pictures);
        ArrayList<Object> others = people(BOB, 7L);
        assertSame(others, BlockedSenders.reactors(others));
        BlockedSenders.reactionsOf(said(SUPERGROUP, ME));
        assertTrue("ignored in that group alone", BlockedSenders.reactors(people(BOB)).isEmpty());
        BlockedSenders.reactionsOf(said(ANN, ME));
        assertSame("a private chat", pictures, BlockedSenders.reactors(pictures));
        BlockedSenders.reactionsOf(new Message(SUPERGROUP, ANN, true, null));
        assertSame("a channel's post", pictures, BlockedSenders.reactors(pictures));

        ArrayList<Object> rows = people(ANN, BOB, -100L, ANN, 7L);
        BlockedSenders.reacted(new Reactions(said(GROUP, ME)), rows);
        assertEquals(people(BOB, -100L, 7L), rows);
        ArrayList<Object> there = people(ANN, BOB);
        BlockedSenders.reacted(new Reactions(said(SUPERGROUP, ME)), there);
        assertEquals(people(), there);
        ArrayList<Object> alone = people(ANN, BOB);
        BlockedSenders.reacted(new Reactions(said(ANN, ME)), alone);
        assertEquals("a private chat", people(ANN, BOB), alone);
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("reaction picture hidden") && report.contains("reaction left out of the list"));

        Settings.IGNORE_LIST.save(false);
        BlockedSenders.reactionsOf(said(GROUP, ME));
        assertSame(pictures, BlockedSenders.reactors(pictures));
        ArrayList<Object> off = people(ANN);
        BlockedSenders.reacted(new Reactions(said(GROUP, ME)), off);
        assertEquals(people(ANN), off);
    }

    @Test public void anIgnoredPersonsTypingStaysOutOfTheirGroups() {
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        Settings.IGNORED_IN_GROUPS.save(SUPERGROUP + ":" + BOB);

        ArrayList<Object> typing = people(BOB, ANN, 7L);
        assertEquals(people(BOB, 7L), BlockedSenders.typing(GROUP, typing));
        assertEquals("Telegram's own list is never changed", people(BOB, ANN, 7L), typing);
        assertEquals(people(), BlockedSenders.typing(SUPERGROUP, people(BOB)));
        ArrayList<Object> nobody = people(BOB, 7L);
        assertSame(nobody, BlockedSenders.typing(GROUP, nobody));
        assertSame("a private chat", typing, BlockedSenders.typing(ANN, typing));
        assertSame("no chat", typing, BlockedSenders.typing(null, typing));
        assertTrue(String.join("\n", HookStatus.report()).contains("typing hidden"));
        Settings.IGNORE_LIST.save(false);
        assertSame(typing, BlockedSenders.typing(GROUP, typing));
    }

    @Test public void aGroupsPreviewShowsTheNewestMessageFromSomeoneNotIgnored() {
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        Message older = said(GROUP, BOB, 5);
        Message oldest = said(GROUP, 7L, 3);
        Message newest = said(GROUP, ANN, 6);
        // Messages Telegram loads pass the type hook, which keeps the newest one not ignored.
        assertEquals(0, BlockedSenders.type(older, 0));
        assertEquals(0, BlockedSenders.type(oldest, 0));
        assertEquals(BlockedSenders.HIDDEN, BlockedSenders.type(newest, 0));

        assertEquals(people(older), BlockedSenders.preview(people(newest)));
        assertNull("a group with nothing else loaded shows Telegram's own text", BlockedSenders.preview(people(said(-9L, ANN, 1))));
        Message otherAccount = said(GROUP, ANN, 7);
        otherAccount.account = 1;
        assertNull("each account keeps its own", BlockedSenders.preview(people(otherAccount)));

        ArrayList<Object> fine = people(said(GROUP, 7L, 8));
        assertSame(fine, BlockedSenders.preview(fine));
        assertEquals("what a row previews counts too", fine, BlockedSenders.preview(people(newest)));

        Settings.IGNORED_USERS.save(ANN + "," + 7L);
        assertNull("the one kept got ignored since", BlockedSenders.preview(people(newest)));
        ArrayList<Object> privately = people(said(ANN, ANN, 9));
        assertSame(privately, BlockedSenders.preview(privately));
        assertNull(BlockedSenders.preview(null));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("preview replaced") && report.contains("preview left empty"));
        Settings.IGNORE_LIST.save(false);
        ArrayList<Object> off = people(newest);
        assertSame(off, BlockedSenders.preview(off));
    }

    @Test public void pausedTheNewPlacesLeaveEverythingAsTelegramHasIt() {
        Settings.IGNORE_LIST.save(true);
        Settings.IGNORED_USERS.save(Long.toString(ANN));
        BlockedSenders.type(said(GROUP, BOB, 5), 0);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            ArrayList<Object> list = people(ANN);
            BlockedSenders.reactionsOf(said(GROUP, ME));
            assertSame(reason.name(), list, BlockedSenders.reactors(list));
            BlockedSenders.reacted(new Reactions(said(GROUP, ME)), list);
            assertEquals(reason.name(), people(ANN), list);
            assertSame(reason.name(), list, BlockedSenders.typing(GROUP, list));
            ArrayList<Object> top = people(said(GROUP, ANN, 6));
            assertSame(reason.name(), top, BlockedSenders.preview(top));
            PauseForTests.resume();
        }
    }

    // ---- Voice messages hidden in one group (#177) ------------------------------------------------

    @Test public void theirVoiceMessagesAndRoundVideosAreLeftOutOfThatGroupAlone() {
        Settings.IGNORE_LIST.save(true);
        assertTrue(IgnoredUsers.setVoice(GROUP, ANN, true));
        assertEquals(GROUP + ":" + ANN, Settings.HIDDEN_VOICES.get());
        assertEquals("the ignore lists are left as they were", "", Settings.IGNORED_IN_GROUPS.get());
        assertEquals("", Settings.IGNORED_USERS.get());

        // The patch's stub answers yes for a voice message and for a round video alike.
        assertEquals("a voice message", BlockedSenders.HIDDEN, BlockedSenders.type(voiced(GROUP, ANN), 2));
        assertEquals("a round video", BlockedSenders.HIDDEN, BlockedSenders.type(voiced(GROUP, ANN), 5));
        assertEquals("their text stays", 0, BlockedSenders.type(said(GROUP, ANN), 0));
        assertEquals("their photo stays", 1, BlockedSenders.type(said(GROUP, ANN), 1));
        assertEquals("their voice message in another group stays", 2, BlockedSenders.type(voiced(SUPERGROUP, ANN), 2));
        assertEquals("someone else's voice message stays", 2, BlockedSenders.type(voiced(GROUP, BOB), 2));
        assertEquals("a private chat with them", 2, BlockedSenders.type(voiced(ANN, ANN), 2));
        // A forward's sender is whoever posted it in the group, not whoever first recorded it.
        Message forwardedByThem = voiced(GROUP, ANN);
        forwardedByThem.forwardedFrom = BOB;
        assertEquals("a voice message they forwarded", BlockedSenders.HIDDEN, BlockedSenders.type(forwardedByThem, 2));
        Message forwardedOfTheirs = voiced(GROUP, BOB);
        forwardedOfTheirs.forwardedFrom = ANN;
        assertEquals("theirs, forwarded by someone else", 2, BlockedSenders.type(forwardedOfTheirs, 2));

        assertTrue(BlockedSenders.skipNotification(voiced(GROUP, ANN), false));
        assertFalse(BlockedSenders.skipNotification(said(GROUP, ANN), false));
        assertFalse(BlockedSenders.skipNotification(voiced(SUPERGROUP, ANN), false));
        assertTrue("a reply drops its quote of one", BlockedSenders.hideReply(reply(GROUP, BOB, voiced(GROUP, ANN))));
        assertFalse("and keeps its quote of their text", BlockedSenders.hideReply(reply(GROUP, BOB, said(GROUP, ANN))));

        BlockedSenders.reactionsOf(said(GROUP, ME));
        ArrayList<Object> pictures = people(ANN, BOB);
        assertSame("their reactions stay", pictures, BlockedSenders.reactors(pictures));
        ArrayList<Object> typing = people(ANN);
        assertSame("their typing stays", typing, BlockedSenders.typing(GROUP, typing));
        assertEquals("they aren't ignored", 0, IgnoredUsers.groupEntries(GROUP).stream().filter(entry -> !entry.voice).count());
        assertEquals("1 person ignored", IgnoredUsers.summary());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("hidden voice message left out") && report.contains("reply quote hidden"));

        Settings.IGNORE_LIST.save(false);
        assertEquals("the switch off", 2, BlockedSenders.type(voiced(GROUP, ANN), 2));
        assertFalse(BlockedSenders.skipNotification(voiced(GROUP, ANN), false));
        assertFalse(BlockedSenders.hideReply(reply(GROUP, BOB, voiced(GROUP, ANN))));
        Settings.IGNORE_LIST.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertEquals(reason.name(), 2, BlockedSenders.type(voiced(GROUP, ANN), 2));
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.HIDDEN_VOICES);
        assertEquals("an unreadable list", 2, BlockedSenders.type(voiced(GROUP, ANN), 2));
    }

    @Test public void theVoiceListKeepsEachPairOnceAndTheLastTwoHundred() {
        assertFalse("a private chat isn't a group", IgnoredUsers.setVoice(BOB, ANN, true));
        assertFalse("nobody", IgnoredUsers.setVoice(GROUP, 0, true));
        assertTrue(IgnoredUsers.setVoice(GROUP, ANN, true));
        assertTrue(IgnoredUsers.setVoice(SUPERGROUP, BOB, true));
        assertTrue(IgnoredUsers.setVoice(GROUP, ANN, true));
        assertEquals(SUPERGROUP + ":" + BOB + "," + GROUP + ":" + ANN, Settings.HIDDEN_VOICES.get());
        assertTrue(IgnoredUsers.voiceHidden(GROUP, ANN));
        assertFalse(IgnoredUsers.voiceHidden(SUPERGROUP, ANN));
        assertFalse("hiding voice messages isn't ignoring", IgnoredUsers.listed(GROUP, ANN));
        assertTrue(IgnoredUsers.setVoice(GROUP, ANN, false));
        assertEquals(SUPERGROUP + ":" + BOB, Settings.HIDDEN_VOICES.get());

        StringBuilder many = new StringBuilder();
        for (long id = 1; id <= IgnoredUsers.LIMIT + 5; id++) many.append("-1:").append(id).append(',');
        Settings.HIDDEN_VOICES.save(many.toString());
        assertTrue(IgnoredUsers.setVoice(GROUP, ANN, true));
        assertEquals(IgnoredUsers.LIMIT, IgnoredUsers.parsePairs(Settings.HIDDEN_VOICES.get()).size());
        assertTrue(IgnoredUsers.voiceHidden(GROUP, ANN));
    }

    @Test public void aGroupsPreviewSkipsTheirVoiceMessageButNotTheirText() {
        Settings.IGNORE_LIST.save(true);
        Settings.HIDDEN_VOICES.save(GROUP + ":" + ANN);
        Message text = said(GROUP, ANN, 5);
        Message voice = voiced(GROUP, ANN, 6);
        assertEquals(0, BlockedSenders.type(text, 0));
        assertEquals("a hidden voice message is never kept as the stand-in", BlockedSenders.HIDDEN, BlockedSenders.type(voice, 2));
        assertEquals("their older text stands in", people(text), BlockedSenders.preview(people(voice)));

        ArrayList<Object> others = people(voiced(GROUP, BOB, 7));
        assertSame("someone else's voice message stays on top", others, BlockedSenders.preview(others));
        Settings.HIDDEN_VOICES.save(GROUP + ":" + ANN + "," + GROUP + ":" + BOB);
        assertNull("the one kept got hidden since", BlockedSenders.preview(people(voiced(GROUP, ANN, 8))));
        ArrayList<Object> theirText = people(said(GROUP, ANN, 9));
        assertSame("their text on top stays", theirText, BlockedSenders.preview(theirText));
    }

    @Test public void bothListsMarkTheEntryVoiceMessagesOnlyAndATapShowsThemAgain() {
        Settings.IGNORED_IN_GROUPS.save(GROUP + ":" + BOB);
        Settings.HIDDEN_VOICES.save(SUPERGROUP + ":" + ANN + "," + GROUP + ":" + ANN);
        IgnoredUsers.titles = (shown, group) -> group == SUPERGROUP ? "Book club" : null;
        assertEquals("2 people ignored", IgnoredUsers.summary());

        List<IgnoredUsers.Entry> entries = IgnoredUsers.entries();
        assertEquals(3, entries.size());
        assertFalse(entries.get(0).voice);
        assertEquals("User ID 43\nOnly in one group", entries.get(0).label);
        assertTrue(entries.get(1).voice);
        assertEquals(GROUP, entries.get(1).chat);
        assertEquals(ANN, entries.get(1).id);
        assertEquals("newest first", "User ID 42\nVoice messages only\nOnly in one group", entries.get(1).label);
        assertTrue(entries.get(2).voice);
        assertEquals("User ID 42\nVoice messages only\nOnly in Book club", entries.get(2).label);

        Settings.IGNORED_USERS.save(Long.toString(7L));
        List<IgnoredUsers.Entry> here = IgnoredUsers.groupEntries(GROUP);
        String[] labels = new String[here.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = here.get(i).label;
        assertArrayEquals("ignored here, voice messages hidden here, then everyone's",
                new String[]{"User ID 43", "User ID 42\nVoice messages only", "User ID 7\nIn all groups"}, labels);

        assertEquals("Voice messages show again", IgnoredUsers.remove(here.get(1)));
        assertEquals("Book club's stays", SUPERGROUP + ":" + ANN, Settings.HIDDEN_VOICES.get());
        assertEquals(GROUP + ":" + BOB, Settings.IGNORED_IN_GROUPS.get());
        assertEquals("No longer ignored", IgnoredUsers.remove(here.get(0)));
        assertEquals(SUPERGROUP + ":" + ANN, Settings.HIDDEN_VOICES.get());
        assertEquals("Voice messages show again", IgnoredUsers.remove(IgnoredUsers.entries().get(1)));
        assertEquals("", Settings.HIDDEN_VOICES.get());
        assertEquals("7", Settings.IGNORED_USERS.get());
    }

    @Test public void theLongPressRowHidesTheirVoiceMessagesThereAndThenGoes() {
        Settings.IGNORE_LIST.save(true);
        FrameLayout preview = preview();
        IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
        IgnoredUsers.avatarPreview(preview, ANN);
        IgnoredUsers.avatarRows(preview);
        assertTrue(preview.getChildAt(2).performClick());
        ShadowLooper.idleMainLooper();
        assertEquals(1, Pictures.closed);
        assertEquals("Voice messages hidden here", ShadowToast.getTextOfLatestToast());
        assertEquals(GROUP + ":" + ANN, Settings.HIDDEN_VOICES.get());
        assertEquals("they aren't ignored", "", Settings.IGNORED_IN_GROUPS.get());
        assertEquals(BlockedSenders.HIDDEN, BlockedSenders.type(voiced(GROUP, ANN), 2));
        assertEquals(0, BlockedSenders.type(said(GROUP, ANN), 0));
        assertTrue(String.join("\n", HookStatus.report()).contains("voice messages hidden in one group"));

        FrameLayout again = preview();
        IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
        IgnoredUsers.avatarPreview(again, ANN);
        IgnoredUsers.avatarRows(again);
        assertEquals("hidden there already", Arrays.asList("Ignore in this group", "Ignore in all groups"), texts(again));
        assertEquals("and another group offers all three", 3, pressed(SUPERGROUP, ANN, ANN));

        List<Object[]> options = new ArrayList<>();
        IgnoredUsers.avatarPressed(SUPERGROUP, new Object(), BOB);
        IgnoredUsers.avatarOptions(options);
        assertEquals("Hide their voice messages here", options.get(2)[0]);
        ((Runnable) options.get(2)[1]).run();
        ShadowLooper.idleMainLooper();
        assertEquals("Voice messages hidden here", ShadowToast.getTextOfLatestToast());
        assertEquals(GROUP + ":" + ANN + "," + SUPERGROUP + ":" + BOB, Settings.HIDDEN_VOICES.get());

        Settings.IGNORE_LIST.save(false);
        assertEquals("a row left open after the switch went off saves nothing", "Couldn't save that. Try again.",
                IgnoredUsers.hideVoices(new long[]{GROUP, BOB}));
        assertEquals(GROUP + ":" + ANN + "," + SUPERGROUP + ":" + BOB, Settings.HIDDEN_VOICES.get());
    }

    @Test public void aBuildThatCantTellVoiceMessagesApartOffersNoVoiceRow() {
        Settings.IGNORE_LIST.save(true);
        Messages.voicesKnown = false;
        FrameLayout layout = preview();
        IgnoredUsers.avatarPressed(GROUP, new Object(), ANN);
        IgnoredUsers.avatarPreview(layout, ANN);
        IgnoredUsers.avatarRows(layout);
        assertEquals(Arrays.asList("Ignore in this group", "Ignore in all groups"), texts(layout));
        List<Object[]> options = new ArrayList<>();
        IgnoredUsers.avatarPressed(GROUP, new Object(), BOB);
        IgnoredUsers.avatarOptions(options);
        assertEquals(2, options.size());
    }

    // ---- Words ------------------------------------------------------------------------------------

    @Test public void theToastsFitTwoLinesInEveryLanguage() {
        String[] toasts = {"Ignored in groups", "No longer ignored", "Nobody ignored yet", "Couldn't save that. Try again.",
                "Now ignored in this group", "Nobody is ignored in this group", "Couldn't open that. Try again.",
                "Voice messages hidden here", "Voice messages show again"};
        for (String toast : toasts) {
            assertTrue(toast, toast.length() <= 64);
            assertFitsATwoLineToast("en", toast);
            for (String language : new String[]{"bg", "de", "es", "in", "it", "pt-rbr", "ru", "tr", "zh-hans"}) {
                String row = L10nTablesForTests.of(language).get(toast);
                assertNotNull(language + ": " + toast, row);
                assertFitsATwoLineToast(language, row);
            }
        }
    }

    @Test public void everyCountHasItsRussianForms() {
        java.util.Map<String, String> ru = L10nTablesForTests.of("ru");
        for (String key : new String[]{"%1$d person ignored", "%1$d people ignored", "%1$d people ignored|few", "%1$d people ignored|many"}) {
            assertNotNull(key, ru.get(key));
            assertTrue(key, String.format(Locale.ROOT, ru.get(key), 5).contains("5"));
        }
    }

    // ---- Helpers ----------------------------------------------------------------------------------

    private static Message said(long chat, long sender) {
        return new Message(chat, sender, false, null);
    }

    private static Message said(long chat, long sender, int id) {
        Message message = said(chat, sender);
        message.id = id;
        return message;
    }

    /** A voice message or round video [sender] posted in [chat]. */
    private static Message voiced(long chat, long sender) {
        Message message = said(chat, sender);
        message.voice = true;
        return message;
    }

    private static Message voiced(long chat, long sender, int id) {
        Message message = voiced(chat, sender);
        message.id = id;
        return message;
    }

    private static Message reply(long chat, long sender, Message quoted) {
        return new Message(chat, sender, false, quoted);
    }

    private static ArrayList<Object> people(Object... items) {
        return new ArrayList<>(Arrays.asList(items));
    }

    private static FrameLayout preview() {
        return new FrameLayout(RuntimeEnvironment.getApplication());
    }

    private static List<String> texts(FrameLayout layout) {
        List<String> texts = new ArrayList<>();
        for (int i = 0; i < layout.getChildCount(); i++) texts.add(((TextView) layout.getChildAt(i)).getText().toString());
        return texts;
    }

    /** How many rows a press on [user]'s picture in [group] adds to a preview showing [shown]. */
    private static int pressed(long group, long user, long shown) {
        FrameLayout layout = preview();
        IgnoredUsers.avatarPressed(group, new Object(), user);
        IgnoredUsers.avatarPreview(layout, shown);
        IgnoredUsers.avatarRows(layout);
        return layout.getChildCount();
    }

    private static FrameLayout rows(long userId, long chatId) {
        FrameLayout menu = new FrameLayout(RuntimeEnvironment.getApplication());
        IgnoredUsers.addToProfile(menu, userId, chatId);
        return menu;
    }

    /** A toast line holds about 34 characters on a small phone; 28 leaves room for wider letters. */
    private static void assertFitsATwoLineToast(String language, String text) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && line.length() + 1 + word.length() > 28) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        if (line.length() > 0) lines.add(line.toString());
        assertTrue(language + ": " + text, lines.size() <= 2);
        for (String each : lines) assertTrue(language + ": " + each, each.length() <= 28);
    }

    /** The list can be gone through while paused, and taking one off it keeps the rest. */
    @Test public void theListIsReadAndEditedWhilePaused() {
        Settings.IGNORED_USERS.save("5,6");
        Settings.IGNORED_IN_GROUPS.save("-7:8,-7:9");
        Settings.HIDDEN_VOICES.save("-7:10,-7:11");
        String summary = IgnoredUsers.summary();
        int shown = IgnoredUsers.entries().size();
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertEquals(summary, IgnoredUsers.summary());
        assertEquals(shown, IgnoredUsers.entries().size());
        assertTrue(IgnoredUsers.set(5, false));
        assertTrue(IgnoredUsers.setIn(-7, 8, false));
        assertTrue(IgnoredUsers.setVoice(-7, 10, false));
        assertEquals("6", Settings.IGNORED_USERS.savedValue());
        assertEquals("-7:9", Settings.IGNORED_IN_GROUPS.savedValue());
        assertEquals("-7:11", Settings.HIDDEN_VOICES.savedValue());
    }
}
