/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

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
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.TLRPC;

/**
 * The ignore list for groups (#127): the profile menu row that fills it, the list it keeps, and the
 * three places Hide blocked users in groups' hooks leave an ignored person out.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = {IgnoredUsersTest.NativeMenu.class, IgnoredUsersTest.Messages.class},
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
    }

    static final class Message {
        final long chat;
        final long sender;
        final boolean post;
        final Message quoted;

        Message(long chat, long sender, boolean post, Message quoted) {
            this.chat = chat;
            this.sender = sender;
            this.post = post;
            this.quoted = quoted;
        }
    }

    private static final long GROUP = -42L;
    private static final long SUPERGROUP = -1001234567890L;
    private static final long ANN = 42L;
    private static final long BOB = 43L;
    private static final long ME = 1L;

    private IntSupplier account;
    private LongPredicate mine;
    private IgnoredUsers.Users users;

    @Before public void swap() {
        account = IgnoredUsers.account;
        mine = IgnoredUsers.mine;
        users = IgnoredUsers.users;
        IgnoredUsers.account = () -> 0;
        IgnoredUsers.mine = id -> id == ME;
        IgnoredUsers.users = (shown, id) -> null;
        restoreSettings();
        ShadowToast.reset();
    }

    @After public void restore() {
        IgnoredUsers.account = account;
        IgnoredUsers.mine = mine;
        IgnoredUsers.users = users;
        restoreSettings();
        NativeMenu.dismisses = 0;
    }

    private static void restoreSettings() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.IGNORE_LIST);
        SettingReadsForTests.mend(Settings.IGNORED_USERS);
        SettingReadsForTests.mend(Settings.HIDE_BLOCKED_IN_GROUPS);
        Settings.IGNORE_LIST.resetToDefault();
        Settings.IGNORED_USERS.resetToDefault();
        Settings.HIDE_BLOCKED_IN_GROUPS.resetToDefault();
        HookStatus.clear();
        BlockedSenders.resetPaging();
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

    // ---- Words ------------------------------------------------------------------------------------

    @Test public void theToastsFitTwoLinesInEveryLanguage() {
        String[] toasts = {"Ignored in groups", "No longer ignored", "Nobody ignored yet", "Couldn't save that. Try again."};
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

    private static Message reply(long chat, long sender, Message quoted) {
        return new Message(chat, sender, false, quoted);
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
}
