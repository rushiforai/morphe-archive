/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.HushTelegramPause;
import app.hushtelegram.extension.shared.settings.PauseForTests;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.PatchFamilyForTests;
import app.hushtelegram.extension.telegram.settings.Settings;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.TLRPC;

/**
 * Mark as opened in the message menu (#120): offered on view-once or timed media that Keep
 * view-once and timed media holds, it sends Telegram's opened mark for that one message past Ghost
 * mode's gate, and the row goes away once it's sent.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = OpenedMarkTest.Menu.class, instrumentedPackages = "app.hushtelegram.extension.telegram.misc")
public class OpenedMarkTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    static final long PERSON = 100L;
    static final long GROUP = -200L;
    static final long SUPERGROUP = -300L;
    static final long UNKNOWN = -500L;

    /** A message as the open chat holds it. */
    static final class Message {
        final int id;
        final long dialog;
        final boolean timed;

        Message(int id, long dialog, boolean timed) {
            this.id = id;
            this.dialog = dialog;
            this.timed = timed;
        }
    }

    @Implements(value = MessageMenu.class, isInAndroidSdk = false)
    public static class Menu {
        static boolean secret;
        static Object selected;

        @Implementation protected static int id(Object message) { return ((Message) message).id; }
        @Implementation protected static long dialog(Object message) { return ((Message) message).dialog; }
        @Implementation protected static long sender(Object message) { return 77L; }
        @Implementation protected static int account(Object message) { return 0; }
        @Implementation protected static long selfId(int account) { return 5L; }
        @Implementation protected static boolean secret(long dialog) { return secret; }
        @Implementation protected static Object selected(Object chat) { return selected; }
    }

    /** Telegram's side: which media is timed, and its opened marks built the way its viewer sends them. */
    static final class Fake implements OpenedMark.Telegram {
        final List<Object> direct = new ArrayList<>();
        boolean directWorks = true;

        @Override public boolean receivedTimedMedia(Object message) { return ((Message) message).timed; }

        @Override public Object request(int account, long dialog, int id) {
            if (dialog == UNKNOWN) return null;
            if (dialog == SUPERGROUP) {
                TLRPC.TL_channels_readMessageContents mark = new TLRPC.TL_channels_readMessageContents();
                mark.channel = new TLRPC.TL_inputChannel();
                mark.channel.channel_id = -dialog;
                mark.id.add(id);
                return mark;
            }
            TLRPC.TL_messages_readMessageContents mark = new TLRPC.TL_messages_readMessageContents();
            mark.id.add(id);
            return mark;
        }

        @Override public boolean send(int account, Object request) {
            if (directWorks) direct.add(request);
            return directWorks;
        }

        @Override public long[] place(Object message) {
            return new long[] {0, ((Message) message).dialog, ((Message) message).id};
        }
    }

    /** The connection: every request passes Ghost mode's gate the way ConnectionsManager's send does. */
    static final class Wire implements GhostMode.Requests {
        final List<Object> out = new ArrayList<>();
        final List<Object> dropped = new ArrayList<>();

        @Override public int account() { return 0; }

        @Override public boolean send(int account, Object request, Object callback) {
            if (GhostMode.drop(request, callback)) dropped.add(request);
            else out.add(request);
            return true;
        }

        @Override public List<Integer> signedIn() { return Collections.singletonList(0); }
    }

    /** A build without Ghost mode: its send stub answers false. */
    static final class NoGhostMode implements GhostMode.Requests {
        @Override public int account() { return 0; }
        @Override public boolean send(int account, Object request, Object callback) { return false; }
        @Override public List<Integer> signedIn() { return Collections.singletonList(0); }
    }

    private static final OpenedMark.Telegram TELEGRAM = OpenedMark.telegram;
    private static final GhostMode.Requests REQUESTS = GhostMode.requests;
    private static final ReadReceipt.Telegram READS = ReadReceipt.telegram;
    private static final KeepTimedMedia.Telegram TIMED = KeepTimedMedia.telegram;

    private Context context;
    private Fake fake;
    private Wire wire;

    @Before public void setUp() {
        restore();
        context = RuntimeEnvironment.getApplication();
        fake = new Fake();
        OpenedMark.telegram = fake;
        wire = new Wire();
        GhostMode.requests = wire;
        PatchFamilyForTests.installed(PatchFamily.Capability.GHOST_MODE);
        Settings.KEEP_TIMED_MEDIA.save(true);
    }

    @After public void restore() {
        PauseForTests.resume();
        OpenedMark.telegram = TELEGRAM;
        OpenedMark.forgetSent();
        GhostMode.requests = REQUESTS;
        ReadReceipt.telegram = READS;
        KeepTimedMedia.telegram = TIMED;
        Settings.KEEP_TIMED_MEDIA.resetToDefault();
        Settings.KEEP_TIMED_OPENED.resetToDefault();
        Settings.GHOST_MODE.resetToDefault();
        Settings.GHOST_READS.resetToDefault();
        GhostMode.forgetHeld();
        PatchFamilyForTests.resetCapabilities();
        PatchFamilyForTests.reset();
        Menu.secret = false;
        Menu.selected = null;
        HookStatus.clear();
        ShadowToast.reset();
    }

    private static Message timed(long dialog, int id) { return new Message(id, dialog, true); }

    private void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static List<Integer> ids(Object mark) {
        return mark instanceof TLRPC.TL_channels_readMessageContents ? ((TLRPC.TL_channels_readMessageContents) mark).id
                : ((TLRPC.TL_messages_readMessageContents) mark).id;
    }

    @Test public void offeredOnTimedMediaThatKeepHolds() {
        assertTrue(OpenedMark.offered(timed(PERSON, 10)));
        assertTrue(OpenedMark.offered(timed(GROUP, 11)));
        assertTrue(OpenedMark.offered(timed(SUPERGROUP, 12)));

        assertFalse("media with no timer", OpenedMark.offered(new Message(13, PERSON, false)));
        assertFalse("a message still sending", OpenedMark.offered(timed(PERSON, -1)));
        Menu.secret = true;
        assertFalse("a secret chat marks it through its own service message", OpenedMark.offered(timed(PERSON, 14)));
    }

    @Test public void notOfferedWithKeepOffOrWhilePaused() {
        Settings.KEEP_TIMED_MEDIA.save(false);
        assertFalse(OpenedMark.offered(timed(PERSON, 10)));
        Settings.KEEP_TIMED_MEDIA.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertFalse(OpenedMark.offered(timed(PERSON, 10)));
    }

    @Test public void theMarkGoesOutPastGhostModeOnceAndTheRowGoesAway() {
        Settings.GHOST_MODE.save(true);
        // Telegram's own opened mark is kept back while Ghost mode is on.
        Object own = fake.request(0, PERSON, 40);
        wire.send(0, own, null);
        assertEquals(Collections.singletonList(own), wire.dropped);

        Message message = timed(PERSON, 33);
        OpenedMark.mark(context, message);
        idle();
        assertEquals(1, wire.out.size());
        assertEquals(Collections.singletonList(33), ids(wire.out.get(0)));
        assertTrue("Ghost mode's send carried it", fake.direct.isEmpty());
        assertEquals("Marked as opened.", ShadowToast.getTextOfLatestToast());
        assertTrue(String.join("\n", HookStatus.report()).contains("media marked opened from the message menu"));
        assertFalse("the row goes away once sent", OpenedMark.offered(message));
        assertTrue("other messages keep it", OpenedMark.offered(timed(PERSON, 34)));

        wire.send(0, fake.request(0, PERSON, 41), null);
        assertEquals("only that once", 1, wire.out.size());
    }

    @Test public void aSupergroupGoesByItsChannel() {
        OpenedMark.mark(context, timed(SUPERGROUP, 9));
        idle();
        TLRPC.TL_channels_readMessageContents mark = (TLRPC.TL_channels_readMessageContents) wire.out.get(0);
        assertEquals(300L, mark.channel.channel_id);
        assertEquals(Collections.singletonList(9), mark.id);
    }

    @Test public void aBuildWithoutGhostModeSendsItStraight() {
        GhostMode.requests = new NoGhostMode();
        OpenedMark.mark(context, timed(GROUP, 7));
        idle();
        assertEquals(1, fake.direct.size());
        assertEquals(Collections.singletonList(7), ids(fake.direct.get(0)));
        assertEquals("Marked as opened.", ShadowToast.getTextOfLatestToast());
    }

    @Test public void aMarkThatCantBeSentSaysSoAndKeepsTheRow() {
        Message unknown = timed(UNKNOWN, 9);
        OpenedMark.mark(context, unknown);
        idle();
        assertTrue(wire.out.isEmpty());
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
        assertTrue(OpenedMark.offered(unknown));

        GhostMode.requests = new NoGhostMode();
        fake.directWorks = false;
        Message unsent = timed(PERSON, 8);
        OpenedMark.mark(context, unsent);
        idle();
        assertEquals("Couldn't complete that action. Try again.", ShadowToast.getTextOfLatestToast());
        assertTrue(OpenedMark.offered(unsent));
    }

    @Test public void theMenuPutsItBeforeMessageDetailsAndItsChoiceSendsIt() {
        Message message = timed(PERSON, 21);
        List<Object> icons = new ArrayList<>(Collections.singletonList(0));
        List<Object> items = new ArrayList<>(Collections.singletonList("Message details"));
        List<Object> options = new ArrayList<>(Collections.singletonList(MessageMenu.DETAILS));
        assertTrue("the menu asks with only Keep view-once and timed media on", MessageMenuTools.any());
        MessageMenuTools.offer(new Object(), message, icons, items, options, false);
        assertEquals(Arrays.asList(MessageMenuTools.OPENED, MessageMenu.DETAILS), options);
        assertEquals("Mark as opened", items.get(0));

        Menu.selected = message;
        MessageMenu.chosen(new Object(), MessageMenuTools.OPENED);
        idle();
        assertEquals(1, wire.out.size());
        assertEquals(Collections.singletonList(21), ids(wire.out.get(0)));
    }

    @Test public void openingKeptMediaMarksItOpenedOnlyWithTheSwitchOnAndWhileReadsGoOut() {
        // #82: Keep view-once and timed media holds the timer back where the media opens.
        KeepTimedMedia.telegram = new KeepTimedMedia.Telegram() {
            @Override public boolean receivedTimedMedia(Object message) { return ((Message) message).timed; }
            @Override public boolean secretChat(Object message) { return false; }
            @Override public boolean secretDialog(long dialogId) { return false; }
        };
        Message message = timed(PERSON, 30);
        assertTrue(KeepTimedMedia.hold(message));
        assertTrue("off by default the sender isn't told", fake.direct.isEmpty());

        Settings.KEEP_TIMED_OPENED.save(true);
        Settings.GHOST_MODE.save(true);
        assertTrue(KeepTimedMedia.hold(message));
        assertTrue("Ghost mode keeps reads back, so the mark stays too", fake.direct.isEmpty());
        assertTrue(String.join("\n", HookStatus.report()).contains("opened marks kept back with read receipts"));

        Settings.GHOST_MODE.save(false);
        assertTrue("the copy here stays", KeepTimedMedia.hold(message));
        assertEquals(1, fake.direct.size());
        assertEquals(Collections.singletonList(30), ids(fake.direct.get(0)));
        assertTrue(KeepTimedMedia.hold(message));
        assertEquals("once per message", 1, fake.direct.size());
        assertFalse("Mark as opened has nothing left to do", OpenedMark.offered(message));
        assertFalse(KeepTimedMedia.hold(new Message(31, PERSON, false)));
        assertEquals("media with no timer goes Telegram's way", 1, fake.direct.size());
    }

    @Test public void markAsOpenedSendsTheReadReceiptTooWhileGhostModeKeepsItBack() {
        ReadReceipt.telegram = new ReadReceiptTest.Fake();
        Settings.GHOST_MODE.save(true);
        OpenedMark.mark(context, timed(PERSON, 33));
        idle();
        assertEquals("off, only the opened mark", 1, wire.out.size());

        Settings.KEEP_TIMED_OPENED.save(true);
        OpenedMark.mark(context, timed(PERSON, 34));
        idle();
        assertEquals(3, wire.out.size());
        assertEquals(Collections.singletonList(34), ids(wire.out.get(1)));
        assertEquals("the read up to that message", 34, ((TLRPC.TL_messages_readHistory) wire.out.get(2)).max_id);
        assertEquals("Marked as opened.", ShadowToast.getTextOfLatestToast());

        Settings.GHOST_MODE.save(false);
        OpenedMark.mark(context, timed(PERSON, 35));
        idle();
        assertEquals("the read already went out with the chat", 4, wire.out.size());
    }
}
