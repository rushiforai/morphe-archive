/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Send without sound: Telegram's own "silent_" flag, answered as each message is made. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SilentSendTest {
    private static final long PERSON = 777;
    private static final long GROUP = -1001;
    private static final long CHANNEL = -1002;
    /** A secret chat's ID, which Telegram marks with a bit of its own above every person's. */
    private static final long SECRET = 0x4000000000000005L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private SharedPreferences flags;

    @Before public void reset() {
        restore();
        flags = RuntimeEnvironment.getApplication().getSharedPreferences("silent-send-test", Context.MODE_PRIVATE);
        flags.edit().clear().commit();
        SilentSend.channels = chatId -> -chatId == CHANNEL;
    }

    @After public void restore() {
        PauseForTests.resume();
        SettingReadsForTests.mend(Settings.SEND_SILENTLY);
        Settings.SEND_SILENTLY.resetToDefault();
        SilentSend.channels = SilentSend.TELEGRAM;
        HookStatus.clear();
    }

    private void saved(long chat, boolean silent) {
        flags.edit().putBoolean("silent_" + chat, silent).commit();
    }

    private boolean sent(long chat) {
        boolean sent = SilentSend.send(flags, "silent_" + chat, 0);
        assertEquals("the read R8 gave a helper answers the same", sent, SilentSend.joined("silent_", chat, flags, 0));
        return sent;
    }

    private boolean bell(long chat) {
        return SilentSend.bell(flags, "silent_" + chat, 0);
    }

    /** Off, each chat's own flag decides, as in Telegram. */
    @Test public void offByDefaultTelegramsOwnFlagDecides() {
        assertFalse(Settings.SEND_SILENTLY.get());
        for (long chat : new long[]{PERSON, GROUP, CHANNEL, SECRET}) {
            assertFalse(sent(chat));
            assertFalse(bell(chat));
            assertTrue("Telegram's own answer for no flag is kept", SilentSend.send(flags, "silent_" + chat, 1));
            saved(chat, true);
            assertTrue(sent(chat));
            assertTrue(bell(chat));
        }
    }

    /**
     * On, a person, a group and a secret chat all get it silently, and a flag Telegram wrote for the
     * last message, which was sent with a sound, doesn't count.
     */
    @Test public void onPeopleGroupsAndSecretChatsGetItSilently() {
        Settings.SEND_SILENTLY.save(true);
        for (long chat : new long[]{PERSON, GROUP, SECRET}) {
            assertTrue(sent(chat));
            saved(chat, false);
            assertTrue("a flag left by the last message", sent(chat));
            saved(chat, true);
            assertTrue(sent(chat));
        }
        assertTrue(String.join("\n", HookStatus.report()).contains(SilentSend.QUIET));
        // Turned off again, the next message has its sound back.
        Settings.SEND_SILENTLY.save(false);
        saved(PERSON, false);
        assertFalse(sent(PERSON));
    }

    /** A channel starts out silent, and once its bell was tapped the bell decides either way. */
    @Test public void aChannelsBellKeepsItsSay() {
        Settings.SEND_SILENTLY.save(true);
        assertTrue(sent(CHANNEL));
        assertTrue("the bell shows what a post would do", bell(CHANNEL));
        saved(CHANNEL, false);
        assertFalse(sent(CHANNEL));
        assertFalse(bell(CHANNEL));
        assertTrue(String.join("\n", HookStatus.report()).contains(SilentSend.BELL));
        saved(CHANNEL, true);
        assertTrue(sent(CHANNEL));
        assertTrue(bell(CHANNEL));
    }

    /** The message box only shows a bell in a channel, so no other chat's answer changes. */
    @Test public void onlyAChannelsBellChanges() {
        Settings.SEND_SILENTLY.save(true);
        assertFalse(bell(PERSON));
        assertFalse(bell(GROUP));
        assertFalse(bell(SECRET));
    }

    /** Pause, an early start, an unreadable switch or a chat that can't be asked about leave Telegram's answer. */
    @Test public void pausingAnEarlyStartOrAFailureKeepsTelegramsAnswer() {
        Settings.SEND_SILENTLY.save(true);
        for (HushTelegramPause.Reason reason : HushTelegramPause.Reason.values()) {
            if (reason == HushTelegramPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), sent(PERSON));
            assertFalse(reason.name(), bell(CHANNEL));
            PauseForTests.resume();
        }
        SettingsContextRule.withoutContext(() -> assertFalse(sent(PERSON)));
        SettingReadsForTests.breakReads(Settings.SEND_SILENTLY);
        assertFalse(sent(PERSON));
        assertFalse(HookStatus.missing(FamilyNames.ASK_BEFORE_STICKER).isEmpty());
        SettingReadsForTests.mend(Settings.SEND_SILENTLY);
        HookStatus.clear();

        SilentSend.channels = chatId -> { throw new NoSuchFieldException("broadcast"); };
        assertFalse(sent(GROUP));
        assertFalse(bell(GROUP));
        saved(GROUP, true);
        assertTrue("a saved flag still counts", sent(GROUP));
        assertTrue("a person needs no asking", sent(PERSON));
        assertFalse(HookStatus.missing(FamilyNames.ASK_BEFORE_STICKER).isEmpty());
    }

    /** A chat is looked up in every account, and a supergroup or an unknown chat isn't a channel. */
    @Test public void aChannelIsFoundInWhicheverAccountHasIt() throws Exception {
        assertEquals(true, Accounts.broadcastIn(Controller.class, 3, 2));
        assertEquals("a supergroup", false, Accounts.broadcastIn(Controller.class, 3, 3));
        assertNull("a chat no account has loaded", Accounts.broadcastIn(Controller.class, 3, 4));
        assertNull("an account that isn't there", Accounts.broadcastIn(Controller.class, 1, 2));
    }

    /** Telegram's controller as the lookup calls it: the first account has no chats, the second none loaded, the third two. */
    public static final class Controller {
        private final int account;

        private Controller(int account) { this.account = account; }

        public static Controller getInstance(int account) {
            return account == 0 ? null : new Controller(account);
        }

        public Chat getChat(Long id) {
            if (account != 2 || id > 3) return null;
            Chat chat = new Chat();
            chat.broadcast = id == 2;
            chat.megagroup = id == 3;
            return chat;
        }
    }

    public static final class Chat {
        public boolean broadcast;
        public boolean megagroup;
    }
}
