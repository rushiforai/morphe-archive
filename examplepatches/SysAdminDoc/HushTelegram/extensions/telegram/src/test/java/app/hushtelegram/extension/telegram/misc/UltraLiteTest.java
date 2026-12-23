/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.telegram.messenger.MessageObject;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.SettingReadsForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;

/** Ultra lite mode's switch, its essential chats, and what waits while it's on (#138). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UltraLiteTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final long NEWS = 42;
    private static final long CLUB = 43;
    private static final long WORK = 44;

    /** The channels with a chat screen open, by Telegram's own lookup: where one sits, or below zero. */
    public static class Open {
        final Map<Long, Object> channels = new HashMap<>();

        public int indexOfKey(long channel) {
            return channels.containsKey(channel) ? 0 : -1;
        }

        public Object get(long channel) {
            return channels.get(channel);
        }
    }

    /** Telegram's controller for one account, which asks the mode first, as the patched one does. */
    public static class Controller {
        private final Open needShortPollChannels = new Open();
        final List<Long> fetched = new ArrayList<>();

        protected void getChannelDifference(long channel) {
            getChannelDifference(channel, 0, 0, null);
        }

        void getChannelDifference(long channel, int type, long task, Object peer) {
            if (UltraLite.holdDifference(this, channel, type, task)) return;
            fetched.add(channel);
        }
    }

    private final Controller first = new Controller();
    private final Controller second = new Controller();
    private final List<Runnable> waiting = new ArrayList<>();
    private final List<Long> waits = new ArrayList<>();

    @Before public void setUp() {
        reset();
        PatchFamilyForTests.installed(PatchFamily.Capability.ULTRA_LITE);
        UltraLite.main = Runnable::run;
        UltraLite.later = (millis, task) -> {
            waits.add(millis);
            waiting.add(task);
        };
    }

    @After public void reset() {
        PauseForTests.resume();
        PatchFamilyForTests.resetCapabilities();
        SettingReadsForTests.mend(Settings.ULTRA_LITE);
        Settings.ULTRA_LITE.resetToDefault();
        Utils.getContext().getSharedPreferences(PickedChats.PREFS, Context.MODE_PRIVATE).edit().clear().commit();
        PickedChats.forget();
        UltraLite.reset();
        DataSaverDownloads.reset();
        HookStatus.clear();
    }

    private static void turn(boolean on) {
        Settings.ULTRA_LITE.save(on);
        UltraLite.switched();
    }

    private static void essential(Long... dialogs) {
        PickedChats.ESSENTIAL.save(new HashSet<>(Arrays.asList(dialogs)));
        UltraLite.essentialsChanged();
    }

    /** Runs what was put off, once each. */
    private void later() {
        while (!waiting.isEmpty()) waiting.remove(0).run();
    }

    private static MessageObject message(long dialog) {
        MessageObject message = new MessageObject();
        message.messageOwner = saved(dialog);
        return message;
    }

    private static TLRPC.Message saved(long dialog) {
        TLRPC.Message message = new TLRPC.Message();
        message.dialog_id = dialog;
        return message;
    }

    private static ArrayList<Object> list(Object... messages) {
        return new ArrayList<>(Arrays.asList(messages));
    }

    @Test public void offByDefaultAndEverythingIsStock() {
        assertFalse(Settings.ULTRA_LITE.get());
        assertFalse(UltraLite.on());
        assertNull(UltraLite.statusLine());
        assertFalse(DataSaverDownloads.hold());
        first.getChannelDifference(NEWS);
        assertEquals(Collections.singletonList(NEWS), first.fetched);
        ArrayList<Object> messages = list(message(-NEWS));
        assertSame(messages, UltraLite.notices(messages));
        assertTrue(PickedChats.WAITING.chats().isEmpty());
    }

    @Test public void aBuildWithoutThePartsOrAPausedAppIsStockEvenWithTheSwitchOn() {
        turn(true);
        assertTrue(UltraLite.on());
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse(UltraLite.on());
        assertFalse(DataSaverDownloads.hold());
        PauseForTests.resume();
        assertTrue(UltraLite.on());
        PatchFamilyForTests.installed();
        assertFalse(UltraLite.on());
        PatchFamilyForTests.installed(PatchFamily.Capability.ULTRA_LITE);
        SettingReadsForTests.breakReads(Settings.ULTRA_LITE);
        assertFalse("a switch that can't be read is off", UltraLite.on());
    }

    /** The mode's whole promise: a day with it on changes nothing but its own switch, which goes back too. */
    @Test public void turningItOnAndOffLeavesEverySettingTheWayItWas() {
        Settings.DATA_SAVER_DOWNLOADS.save(true);
        Settings.BEST_QUALITY_STORIES.save(true);
        Context context = Utils.getContext();
        context.getSharedPreferences("mainconfig", Context.MODE_PRIVATE).edit().putString("mobilePreset", "13_13_13_13").putBoolean("streamMedia", true).commit();
        try {
            Map<String, Object> before = everySetting();
            turn(true);
            assertTrue(DataSaverDownloads.hold());
            first.getChannelDifference(NEWS);
            UltraLite.notices(list(message(-NEWS)));
            assertNotNull(UltraLite.statusLine());
            Map<String, Object> during = everySetting();
            assertEquals(Boolean.TRUE, during.put(Settings.ULTRA_LITE.key, before.get(Settings.ULTRA_LITE.key)));
            assertEquals("only its own switch is saved while it's on", before, during);
            turn(false);
            later();
            assertEquals(before, everySetting());
            assertFalse(UltraLite.holdsDownloads());
            assertNull(UltraLite.statusLine());
            assertEquals("nothing is left waiting", Collections.emptySet(), PickedChats.WAITING.chats());
        } finally {
            Settings.DATA_SAVER_DOWNLOADS.resetToDefault();
            Settings.BEST_QUALITY_STORIES.resetToDefault();
        }
    }

    /** What HushTelegram has saved for each setting, and what Telegram has in its own. */
    private static Map<String, Object> everySetting() {
        Map<String, Object> all = new LinkedHashMap<>();
        for (Setting<?> each : Setting.allLoadedSettings()) all.put(each.key, each.savedValue());
        assertTrue(all.size() > 100);
        all.putAll(Utils.getContext().getSharedPreferences("mainconfig", Context.MODE_PRIVATE).getAll());
        return all;
    }

    @Test public void theModeAndWhatWaitsSurviveARestart() {
        turn(true);
        essential(-WORK);
        first.getChannelDifference(NEWS);
        assertTrue(first.fetched.isEmpty());

        UltraLite.reset();
        PickedChats.forget();
        UltraLite.main = Runnable::run;
        UltraLite.later = (millis, task) -> waiting.add(task);
        assertTrue(UltraLite.on());
        assertNotNull(UltraLite.statusLine());
        assertTrue(UltraLite.essential(-WORK));
        Controller next = new Controller();
        next.getChannelDifference(CLUB);
        assertTrue("still held", next.fetched.isEmpty());
        turn(false);
        later();
        assertEquals("both runs' channels catch up", new HashSet<>(Arrays.asList(NEWS, CLUB)), new HashSet<>(next.fetched));
        assertEquals(2, next.fetched.size());
    }

    /** The app was closed by the time the mode went off, so the first channel that asks brings the rest along. */
    @Test public void channelsHeldBeforeARestartCatchUpWhenTheModeIsAlreadyOff() {
        turn(true);
        first.getChannelDifference(NEWS);
        first.getChannelDifference(CLUB);
        Settings.ULTRA_LITE.save(false);
        UltraLite.reset();
        PickedChats.forget();
        UltraLite.main = Runnable::run;
        UltraLite.later = (millis, task) -> waiting.add(task);
        Controller next = new Controller();
        next.getChannelDifference(WORK);
        later();
        assertEquals(new HashSet<>(Arrays.asList(NEWS, CLUB, WORK)), new HashSet<>(next.fetched));
        assertEquals("each once", 3, next.fetched.size());
        assertTrue(PickedChats.WAITING.chats().isEmpty());
    }

    @Test public void onlyChannelsNobodyPickedOrOpenedWait() {
        turn(true);
        essential(-WORK);
        first.needShortPollChannels.channels.put(CLUB, new ArrayList<>());

        first.getChannelDifference(NEWS);
        assertTrue("one in the background waits", first.fetched.isEmpty());
        first.getChannelDifference(WORK);
        first.getChannelDifference(CLUB);
        assertEquals("an essential one and one on screen don't", Arrays.asList(WORK, CLUB), first.fetched);
        assertEquals(Collections.singleton(-NEWS), PickedChats.WAITING.chats());

        first.getChannelDifference(NEWS, 0, 7, null);
        assertEquals("a saved request is finished", Arrays.asList(WORK, CLUB, NEWS), first.fetched);
        first.getChannelDifference(NEWS);
        first.getChannelDifference(NEWS, 1, 0, null);
        assertEquals("opening the chat asks right away", Arrays.asList(WORK, CLUB, NEWS, NEWS), first.fetched);
        assertTrue("and then it isn't owed anymore", PickedChats.WAITING.chats().isEmpty());
    }

    @Test public void turningItOffFetchesWhatWaitedOneAfterAnother() {
        turn(true);
        for (long channel : new long[]{NEWS, CLUB, WORK}) first.getChannelDifference(channel);
        second.getChannelDifference(NEWS);
        turn(false);
        assertEquals("one right away", 1, first.fetched.size());
        assertEquals(1, waiting.size());
        waiting.remove(0).run();
        assertEquals("the next after a moment", 2, first.fetched.size());
        later();
        assertEquals(new HashSet<>(Arrays.asList(NEWS, CLUB, WORK)), new HashSet<>(first.fetched));
        assertEquals("every account asks, since the list doesn't say whose channel it is", new HashSet<>(first.fetched), new HashSet<>(second.fetched));
        assertEquals(Arrays.asList(UltraLite.BETWEEN_MS, UltraLite.BETWEEN_MS, UltraLite.BETWEEN_MS), waits);
    }

    @Test public void aChannelThatBecomesEssentialCatchesUpAndTheOthersKeepWaiting() {
        turn(true);
        first.getChannelDifference(NEWS);
        first.getChannelDifference(CLUB);
        essential(-NEWS);
        later();
        assertEquals(Collections.singletonList(NEWS), first.fetched);
        assertEquals(Collections.singleton(-CLUB), PickedChats.WAITING.chats());
    }

    @Test public void turningItBackOnStopsTheCatchUp() {
        turn(true);
        first.getChannelDifference(NEWS);
        first.getChannelDifference(CLUB);
        turn(false);
        assertEquals(1, first.fetched.size());
        turn(true);
        later();
        assertEquals(1, first.fetched.size());
        assertEquals(1, PickedChats.WAITING.chats().size());
        turn(false);
        later();
        assertEquals(2, first.fetched.size());
    }

    @Test public void onlyEssentialChatsNotify() {
        turn(true);
        essential(-WORK, 5L);
        MessageObject friend = message(5);
        MessageObject work = message(-WORK);
        MessageObject code = message(NonContacts.SERVICE);
        assertEquals(list(friend, work, code), UltraLite.notices(list(message(6), friend, message(-NEWS), work, code)));
        ArrayList<Object> all = list(friend, code);
        assertSame("nothing to take out", all, UltraLite.notices(all));
        assertEquals(list(), UltraLite.notices(list(message(6))));

        // The list Telegram makes after a start holds the messages it saved, not the objects around them.
        TLRPC.Message kept = saved(-WORK);
        assertEquals(list(kept), UltraLite.notices(list(saved(-NEWS), kept)));
        assertNull(UltraLite.notices(null));
        turn(false);
        assertEquals(1, UltraLite.notices(list(message(6))).size());
    }

    @Test public void aSignInRequestARingingCallAndWhatCannotBeReadStillNotify() {
        turn(true);
        MessageObject signIn = message(6);
        signIn.isOauthPush = true;
        MessageObject ringing = message(-NEWS);
        ringing.messageOwner.action = new TLRPC.TL_messageActionConferenceCall();
        MessageObject joined = message(-NEWS);
        joined.messageOwner.action = new TLRPC.MessageAction();
        Object unknown = new Object();
        assertEquals(list(signIn, ringing, unknown), UltraLite.notices(list(signIn, joined, ringing, unknown)));
        MessageObject nowhere = message(0);
        assertEquals("one without a chat", list(nowhere), UltraLite.notices(list(nowhere)));
    }

    @Test public void aTelegramThatMovedItsOpenChannelsKeepsFetching() {
        turn(true);
        class Moved {
            final List<Long> needShortPollChannels = new ArrayList<>();
        }
        assertFalse(UltraLite.holdDifference(new Object(), NEWS, 0, 0));
        assertFalse(UltraLite.holdDifference(new Moved(), NEWS, 0, 0));
        assertTrue(PickedChats.WAITING.chats().isEmpty());
    }

    @Test public void automaticDownloadsWaitWithoutDataSaverAndTelegramChecksThemAgainAfter() {
        List<Object> checked = new ArrayList<>();
        DataSaverDownloads.later = Runnable::run;
        DataSaverDownloads.checker = checked::add;
        Object downloads = new Object();
        assertFalse(DataSaverDownloads.holdMask(downloads));
        turn(true);
        assertTrue(DataSaverDownloads.hold());
        assertTrue(DataSaverDownloads.holdMask(downloads));
        checked.clear();
        turn(false);
        assertFalse(DataSaverDownloads.holdMask(downloads));
        assertTrue("Telegram looks at its queue again", checked.contains(downloads));
    }

    /** Turned by a backup or a pause, no one calls the mode: the next question notices. */
    @Test public void aSwitchTurnedSomewhereElseIsNoticedByTheNextQuestion() {
        turn(true);
        first.getChannelDifference(NEWS);
        Settings.ULTRA_LITE.save(false);
        assertFalse(UltraLite.on());
        later();
        assertEquals(Collections.singletonList(NEWS), first.fetched);
    }
}
