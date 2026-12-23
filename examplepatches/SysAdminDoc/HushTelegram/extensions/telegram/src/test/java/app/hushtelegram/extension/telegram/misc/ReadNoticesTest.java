/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowNotificationManager;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Tell me when my message is read (#168), with Telegram's updates and tables stood in for. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ReadNoticesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final long ME = 1000;
    private static final long ALEX = 5;
    private static final long BEA = 6;
    private static final long GROUP = -70;
    private static final Object CONTROLLER = new Object();

    /** An update that says your messages in [dialog] were read up to [max]. */
    private static final class Read {
        final long dialog;
        final int max;

        Read(long dialog, int max) {
            this.dialog = dialog;
            this.max = max;
        }
    }

    static final class Fake implements ReadNotices.Telegram {
        final Map<Long, Integer> known = new HashMap<>();
        final Map<Long, ReadNotices.Chat> loaded = new HashMap<>();
        final Map<Long, ReadNotices.Chat> stored = new HashMap<>();
        final Map<Integer, Long> selves = new HashMap<>();
        int account;
        long open;
        boolean locked;
        boolean notifies = true;
        boolean broken;

        @Override public int account(Object controller) { return account; }
        @Override public long dialog(Object update) { return update instanceof Read ? ((Read) update).dialog : 0; }
        @Override public int readTo(Object update) { return ((Read) update).max; }
        @Override public int known(Object controller, long dialog) {
            if (broken) throw new IllegalStateException("no table");
            Integer mark = known.get(dialog);
            return mark == null ? -1 : mark;
        }
        @Override public long self(int account) { return selves.containsKey(account) ? selves.get(account) : 0; }
        @Override public long open(int account) { return open; }
        @Override public boolean locked() { return locked; }
        @Override public boolean notifies(int account) { return notifies; }
        @Override public ReadNotices.Chat chat(int account, long dialog, boolean stored) {
            ReadNotices.Chat found = loaded.get(dialog);
            return found != null || !stored ? found : this.stored.get(dialog);
        }
    }

    private final Executor work = ReadNotices.work;
    private final Fake telegram = new Fake();

    @Before public void setUp() {
        reset();
        ReadNotices.work = Runnable::run;
        ReadNotices.telegram = telegram;
        telegram.selves.put(0, ME);
        telegram.selves.put(1, 2000L);
        telegram.loaded.put(ALEX, new ReadNotices.Chat("Alex Kim", false));
        telegram.loaded.put(BEA, new ReadNotices.Chat("Bea ", false));
        telegram.loaded.put(GROUP, new ReadNotices.Chat("Book club", false));
    }

    @After public void tearDown() {
        ReadNotices.work = work;
        reset();
    }

    private static void reset() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.READ_NOTICES);
        Settings.READ_NOTICES.resetToDefault();
        Settings.READ_NOTICES_GROUPS.resetToDefault();
        Settings.READ_NOTICES_PICKED.resetToDefault();
        Settings.HIDDEN_CHATS.resetToDefault();
        context().getSharedPreferences(ReadNotices.PREFS, Context.MODE_PRIVATE).edit().clear().commit();
        context().getSharedPreferences(HiddenChats.PREFS, Context.MODE_PRIVATE).edit().clear().commit();
        ReadNotices.resetForTests();
        HookStatus.clear();
    }

    private static Context context() {
        return RuntimeEnvironment.getApplication();
    }

    private static NotificationManager manager() {
        return context().getSystemService(NotificationManager.class);
    }

    private static ShadowNotificationManager shown() {
        return shadowOf(manager());
    }

    private static Notification of(int account, long dialog) {
        return shown().getNotification(ReadNotices.tag(account, dialog), ReadNotices.NOTIFICATION_ID);
    }

    private static String title(Notification notification) {
        return String.valueOf(notification.extras.getCharSequence(Notification.EXTRA_TITLE));
    }

    private static void arrive(Object... updates) {
        ReadNotices.updates(CONTROLLER, Arrays.asList(updates));
    }

    private static Set<Long> chats(Long... ids) {
        return new LinkedHashSet<>(Arrays.asList(ids));
    }

    @Test public void offUntilTurnedOnAndWhilePausedOrUnreadable() {
        arrive(new Read(ALEX, 10));
        assertEquals(0, shown().size());
        Settings.READ_NOTICES.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            arrive(new Read(ALEX, 11));
            assertEquals(reason.name(), 0, shown().size());
            PauseForTests.resume();
        }
        SettingReadsForTests.breakReads(Settings.READ_NOTICES);
        arrive(new Read(ALEX, 12));
        assertEquals(0, shown().size());
        assertFalse(HookStatus.missing(FamilyNames.SILENCE_NON_CONTACTS).isEmpty());
    }

    @Test public void aReadInAPrivateChatShowsOneQuietNotificationThatOpensTheChat() {
        Settings.READ_NOTICES.save(true);
        arrive(new Object(), new Read(ALEX, 10), null);
        assertEquals(1, shown().size());
        Notification notification = of(0, ALEX);
        assertEquals("Alex Kim read your message", title(notification));
        NotificationChannel channel = manager().getNotificationChannel(ReadNotices.CHANNEL);
        assertEquals("no sound and no pop-up", NotificationManager.IMPORTANCE_LOW, channel.getImportance());
        assertEquals("Read messages", String.valueOf(channel.getName()));
        assertFalse(channel.canShowBadge());
        assertTrue("it goes with a tap", (notification.flags & Notification.FLAG_AUTO_CANCEL) != 0);

        Intent open = shadowOf(notification.contentIntent).getSavedIntent();
        assertTrue(open.getAction(), open.getAction().startsWith("com.tmessages.openchat"));
        assertEquals("org.telegram.ui.LaunchActivity", open.getComponent().getClassName());
        assertEquals(0, open.getIntExtra("currentAccount", -1));
        assertEquals(ALEX, open.getLongExtra("userId", 0));
        assertFalse(open.hasExtra("chatId"));
        assertTrue(String.join("\n", HookStatus.report()).contains("read notice shown 1"));
    }

    @Test public void eachMarkCountsOnce() {
        Settings.READ_NOTICES.save(true);
        telegram.known.put(ALEX, 10);
        arrive(new Read(ALEX, 9), new Read(ALEX, 10));
        assertEquals("Telegram already had those", 0, shown().size());
        arrive(new Read(ALEX, 12), new Read(ALEX, 11));
        assertEquals("one chat, one notification", 1, shown().size());
        assertEquals("the newest of the two", Collections.singletonMap(ALEX, 12),
                ReadNotices.marks(CONTROLLER, Arrays.asList(new Read(ALEX, 12), new Read(ALEX, 11))));

        manager().cancelAll();
        arrive(new Read(ALEX, 12));
        assertEquals("the server sent the same mark again", 0, shown().size());
        arrive(new Read(ALEX, 13));
        assertEquals(1, shown().size());
        // Each account has its own chat with the same person.
        telegram.account = 1;
        arrive(new Read(ALEX, 13));
        assertEquals(2, shown().size());
        assertEquals("Alex Kim read your message", title(of(1, ALEX)));
        assertNotEquals("each opens its own", shadowOf(of(0, ALEX).contentIntent).getSavedIntent().getAction(),
                shadowOf(of(1, ALEX).contentIntent).getSavedIntent().getAction());
    }

    @Test public void theChatOnScreenYourselfBotsAndChannelsStayQuiet() {
        Settings.READ_NOTICES.save(true);
        Settings.READ_NOTICES_GROUPS.save(true);
        telegram.open = ALEX;
        telegram.loaded.put(ME, new ReadNotices.Chat("Me", true));
        telegram.loaded.put(8L, new ReadNotices.Chat("Weather bot", true));
        telegram.loaded.put(-90L, new ReadNotices.Chat("News", true));
        arrive(new Read(ALEX, 10), new Read(ME, 11), new Read(8, 12), new Read(-90, 13), new Read(404, 14));
        assertEquals(0, shown().size());
        telegram.open = 0;
        arrive(new Read(ALEX, 15));
        assertEquals("once it's closed", 1, shown().size());
    }

    @Test public void groupsHaveTheirOwnSwitchAndNameNobody() {
        Settings.READ_NOTICES.save(true);
        arrive(new Read(GROUP, 10));
        assertEquals(0, shown().size());
        Settings.READ_NOTICES_GROUPS.save(true);
        arrive(new Read(GROUP, 11));
        assertEquals("Someone in Book club read your message", title(of(0, GROUP)));
        Intent open = shadowOf(of(0, GROUP).contentIntent).getSavedIntent();
        assertEquals("Telegram takes a group's own number", 70, open.getLongExtra("chatId", 0));
        assertFalse(open.hasExtra("userId"));
    }

    @Test public void onlyPickedChatsCountWithThatSwitchOnAndEachAccountHasItsOwn() {
        Settings.READ_NOTICES.save(true);
        Settings.READ_NOTICES_PICKED.save(true);
        arrive(new Read(ALEX, 10));
        assertEquals("nothing picked yet", 0, shown().size());
        assertTrue(ReadNotices.pick(ME, chats(ALEX, GROUP)));
        arrive(new Read(ALEX, 11), new Read(BEA, 11), new Read(GROUP, 11));
        assertEquals("the picked group still waits for the groups switch", 1, shown().size());
        assertEquals("Alex Kim read your message", title(of(0, ALEX)));
        telegram.account = 1;
        arrive(new Read(ALEX, 12));
        assertNull("the other account picked nobody", of(1, ALEX));
        // The picks wait while the switch is off.
        Settings.READ_NOTICES_PICKED.save(false);
        arrive(new Read(BEA, 12));
        assertEquals("Bea read your message", title(of(1, BEA)));
        assertEquals(chats(ALEX, GROUP), ReadNotices.picked(ME));
        assertTrue(ReadNotices.pick(ME, Collections.emptySet()));
        assertTrue(ReadNotices.picked(ME).isEmpty());
        assertFalse("no account, nowhere to keep it", ReadNotices.pick(0, chats(ALEX)));
    }

    @Test public void whatEachChoiceLetsThrough() {
        Set<Long> none = Collections.emptySet();
        assertTrue(ReadNotices.wanted(ALEX, ME, 0, false, none, null));
        assertFalse("open on screen", ReadNotices.wanted(ALEX, ME, ALEX, false, none, null));
        assertTrue("another chat is open", ReadNotices.wanted(ALEX, ME, BEA, false, none, null));
        assertFalse("Saved Messages", ReadNotices.wanted(ME, ME, 0, true, none, chats(ME)));
        assertFalse("no chat", ReadNotices.wanted(0, ME, 0, true, none, null));
        assertFalse("groups are off", ReadNotices.wanted(GROUP, ME, 0, false, none, chats(GROUP)));
        assertTrue(ReadNotices.wanted(GROUP, ME, 0, true, none, null));
        assertFalse("hidden from the chat list", ReadNotices.wanted(ALEX, ME, 0, false, chats(ALEX), chats(ALEX)));
        assertFalse("not picked", ReadNotices.wanted(ALEX, ME, 0, false, none, none));
        assertTrue(ReadNotices.wanted(ALEX, ME, 0, false, none, chats(ALEX)));
    }

    @Test public void aChatHiddenFromTheChatListIsNeverNamed() {
        Settings.READ_NOTICES.save(true);
        Settings.HIDDEN_CHATS.save(true);
        assertTrue(HiddenChats.hide(ME, chats(ALEX)));
        arrive(new Read(ALEX, 10), new Read(BEA, 10));
        assertNull(of(0, ALEX));
        assertEquals("Bea read your message", title(of(0, BEA)));
    }

    @Test public void telegramsPasscodeAndAccountChoiceAreKept() {
        Settings.READ_NOTICES.save(true);
        telegram.locked = true;
        arrive(new Read(ALEX, 10));
        assertEquals("Your message was read", title(of(0, ALEX)));
        manager().cancelAll();
        telegram.notifies = false;
        arrive(new Read(ALEX, 11));
        assertEquals("Telegram doesn't notify for this account either", 0, shown().size());
        telegram.notifies = true;
        telegram.locked = false;
        // Someone Telegram hasn't loaded comes from its database, and a deleted account has no name.
        telegram.loaded.clear();
        telegram.stored.put(ALEX, new ReadNotices.Chat("Alex Kim", false));
        telegram.stored.put(BEA, new ReadNotices.Chat(" ", false));
        arrive(new Read(ALEX, 12), new Read(BEA, 12));
        assertEquals("Alex Kim read your message", title(of(0, ALEX)));
        assertEquals("Your message was read", title(of(0, BEA)));
    }

    /** Android drops an app's 51st notification, so catching up must leave room for Telegram's messages. */
    @Test public void aLongCatchUpKeepsOnlyTheNewestFew() {
        Settings.READ_NOTICES.save(true);
        Notification message = new Notification.Builder(context(), "messages").setSmallIcon(android.R.drawable.stat_notify_chat).build();
        manager().notify(1, message);
        Object[] reads = new Object[30];
        for (int i = 0; i < reads.length; i++) {
            telegram.loaded.put(100L + i, new ReadNotices.Chat("Person " + i, false));
            reads[i] = new Read(100 + i, 10);
        }
        arrive(reads);
        assertEquals("ours, and Telegram's own", ReadNotices.SHOWN + 1, shown().size());
        assertEquals("Person 29 read your message", title(of(0, 129)));
        assertEquals("the message stays", message, shown().getNotification(1));
        // A later read in a chat that already has one takes its place, with none taken down for it.
        arrive(new Read(129, 11));
        assertEquals(ReadNotices.SHOWN + 1, shown().size());
    }

    @Test public void aFailureNeverReachesTelegramsUpdates() {
        Settings.READ_NOTICES.save(true);
        telegram.broken = true;
        arrive(new Read(ALEX, 10));
        ReadNotices.updates(CONTROLLER, null);
        ReadNotices.updates(null, Collections.singletonList(new Read(ALEX, 10)));
        ReadNotices.updates(CONTROLLER, "not a list");
        assertEquals(0, shown().size());
        assertTrue(String.join("\n", HookStatus.report()).contains("read notice updates"));
        // An account that's signing out has no user ID.
        telegram.broken = false;
        telegram.account = 3;
        arrive(new Read(ALEX, 11));
        telegram.account = -1;
        arrive(new Read(ALEX, 12));
        assertEquals(0, shown().size());
    }
}
