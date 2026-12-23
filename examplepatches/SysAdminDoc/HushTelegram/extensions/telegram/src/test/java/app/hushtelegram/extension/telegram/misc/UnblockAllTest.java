/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;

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
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;
import org.telegram.tgnet.RequestDelegate;
import org.telegram.tgnet.TLObject;
import org.telegram.tgnet.TLRPC;

/** Unblock all: only who was on the list when it was agreed to, one at a time, never without a yes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, shadows = UnblockAllTest.Host.class)
public class UnblockAllTest {
    private static final int ACCOUNT = 3;
    private static final long SELF = 777L, OTHER = 42L;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private final Server server = new Server();

    @Before public void setUp() {
        restore();
        PatchFamilyForTests.installed(PatchFamily.Capability.UNBLOCK_ALL);
        UnblockAll.telegram = server;
        BulkJob.pauseMs = 0;
    }

    @After public void restore() {
        if (BulkJob.current() != null) BulkJob.current().stop();
        until("the job ends", () -> BulkJob.current() == null);
        BulkJob.pauseMs = 1_000L;
        PauseForTests.resume();
        PatchFamilyForTests.reset();
        Settings.UNBLOCK_ALL.resetToDefault();
        UnblockAll.resetForTests();
        HookStatus.clear();
        ShadowToast.reset();
        ShadowAlertDialog.reset();
    }

    private static void until(String what, BooleanSupplier done) {
        long end = System.nanoTime() + 20_000_000_000L;
        while (true) {
            ShadowLooper.idleMainLooper();
            if (done.getAsBoolean()) return;
            if (System.nanoTime() > end) throw new AssertionError(what + " never happened");
            Thread.yield();
        }
    }

    private static Screen screen() {
        Screen screen = new Screen();
        screen.activity = Robolectric.buildActivity(Activity.class).setup().get();
        screen.view = new FrameLayout(screen.activity);
        screen.activity.setContentView(screen.view);
        return screen;
    }

    private static View button(Screen screen) {
        UnblockAll.resumed(screen);
        ShadowLooper.idleMainLooper();
        return screen.view.findViewWithTag(UnblockAll.TAG);
    }

    private static AlertDialog dialog() {
        return ShadowAlertDialog.getLatestAlertDialog();
    }

    private static String text(AlertDialog dialog) {
        return String.valueOf(shadowOf(dialog).getMessage());
    }

    private static AlertDialog tap(Screen screen) {
        View button = button(screen);
        assertNotNull(button);
        button.performClick();
        until("an answer to the count", () -> dialog() != null || ShadowToast.getLatestToast() != null);
        return dialog();
    }

    private static AlertDialog agree(AlertDialog question) {
        question.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        until("the job ends", () -> BulkJob.current() == null);
        ShadowLooper.idleMainLooper();
        return dialog();
    }

    @Test public void offPausedOrNotInTheBuildLeavesTheScreenAlone() {
        server.block(3);
        assertFalse(Settings.UNBLOCK_ALL.get());
        assertNull("off", button(screen()));
        Settings.UNBLOCK_ALL.save(true);
        PauseForTests.pause(HushTelegramPause.Reason.SWITCH);
        assertNull("paused", button(screen()));
        PauseForTests.resume();
        PatchFamilyForTests.installed();
        assertNull("a build this didn't fit", button(screen()));
        PatchFamilyForTests.installed(PatchFamily.Capability.UNBLOCK_ALL);
        Screen other = screen();
        other.blocked = false;
        assertNull("another list the same screen can show", button(other));
        assertNotNull(button(screen()));
        assertTrue("nothing is asked of Telegram until it's tapped", server.asked.isEmpty());
    }

    @Test public void theButtonGoesInOnceAndLeavesWithTheSwitchOrTheLastOneBlocked() {
        Settings.UNBLOCK_ALL.save(true);
        server.block(1);
        Screen screen = screen();
        View button = button(screen);
        assertEquals(View.VISIBLE, button.getVisibility());
        assertSame(button, button(screen));
        assertEquals(1, screen.view.getChildCount());
        server.known = 0;
        assertEquals("nobody left to unblock", View.GONE, button(screen).getVisibility());
        server.known = -1;
        assertEquals("before the phone has asked", View.VISIBLE, button(screen).getVisibility());
        Settings.UNBLOCK_ALL.save(false);
        assertEquals(View.GONE, button(screen).getVisibility());
    }

    @Test public void itAsksFirstWithTheCount() {
        Settings.UNBLOCK_ALL.save(true);
        server.block(130);
        AlertDialog question = tap(screen());
        assertEquals("Unblock all", String.valueOf(shadowOf(question).getTitle()));
        assertTrue(text(question), text(question).startsWith("Blocked now: 130."));
        assertEquals("the count alone was asked for", Collections.singletonList("list 0 1"), server.asked);
        question.getButton(AlertDialog.BUTTON_NEGATIVE).performClick();
        ShadowLooper.idleMainLooper();
        assertNull(BulkJob.current());
        assertEquals(1, server.asked.size());
    }

    @Test public void everyoneOnTheListIsUnblockedOneByOneAndNobodyElse() {
        Settings.UNBLOCK_ALL.save(true);
        List<String> all = server.block(230);
        // Somebody blocked while it runs wasn't agreed to.
        server.after = () -> {
            if (server.unblocked.size() == 1) server.list.add(0, "late");
        };
        AlertDialog end = agree(tap(screen()));
        assertEquals("Unblocked 230 of 230.", text(end));
        assertEquals(all, server.unblocked);
        assertEquals(Collections.singletonList("late"), server.list);
        assertEquals("the whole list is read before the first one", Arrays.asList("list 0 1", "list 0 100", "list 100 100", "list 200 100"),
                server.asked.subList(0, 4));
        assertEquals("Telegram's own list is read again once", 1, server.refreshed);
    }

    @Test public void theFirstFloodWaitAnotherAccountOrStopEndsIt() {
        Settings.UNBLOCK_ALL.save(true);
        server.block(9);
        server.after = () -> {
            if (server.unblocked.size() == 4) server.refusal = new ServerCall.Refused(420, "FLOOD_WAIT_60");
        };
        assertEquals("Unblocked 4 of 9.\n\nTelegram asked to wait. Try again later.", text(agree(tap(screen()))));
        assertEquals(4, server.unblocked.size());

        ShadowAlertDialog.reset();
        server.refusal = null;
        server.after = () -> {
            if (server.unblocked.size() == 6) server.self = OTHER;
        };
        assertEquals("Unblocked 2 of 5.\n\nThe account changed, so it stopped there.", text(agree(tap(screen()))));
        assertEquals("another account's list isn't asked for", 1, server.refreshed);

        ShadowAlertDialog.reset();
        server.self = SELF;
        server.after = () -> {
            if (server.unblocked.size() == 7) BulkJob.current().stop();
        };
        assertEquals("Unblocked 1 of 3.", text(agree(tap(screen()))));
    }

    @Test public void anEmptyListOrNoAnswerSaysSo() {
        Settings.UNBLOCK_ALL.save(true);
        server.known = -1;
        assertNull(tap(screen()));
        assertEquals("Nobody is blocked.", ShadowToast.getTextOfLatestToast());
        ShadowToast.reset();
        server.refusal = new ServerCall.Refused(500, "INTERNAL");
        assertNull(tap(screen()));
        assertEquals("Couldn't read the list.", ShadowToast.getTextOfLatestToast());
        ShadowToast.reset();
        server.refusal = new ServerCall.Refused(420, "FLOOD_WAIT_5");
        assertNull(tap(screen()));
        assertEquals("Telegram asked to wait. Try again later.", ShadowToast.getTextOfLatestToast());
    }

    /** Telegram's connection manager for one account. */
    public static final class Manager {
        final List<TLObject> sent = new ArrayList<>();
        TLObject answer;

        public int sendRequest(TLObject request, RequestDelegate delegate, int flags) {
            sent.add(request);
            delegate.run(answer, null);
            return 1;
        }

        public void cancelRequest(int token, boolean notifyServer) { }
    }

    /** Telegram's message controller. */
    public static final class Controller {
        public int totalBlockedCount = 12;
        final List<Boolean> read = new ArrayList<>();

        public TLRPC.InputPeer getInputPeer(TLObject who) {
            TLRPC.InputPeer peer = who instanceof TLRPC.User ? new TLRPC.TL_inputPeerUser() : new TLRPC.TL_inputPeerChannel();
            if (who instanceof TLRPC.User) peer.user_id = ((TLRPC.User) who).id;
            else peer.channel_id = ((TLRPC.Chat) who).id;
            return peer;
        }

        public void getBlockedPeers(boolean reset) { read.add(reset); }
    }

    @Test public void theRequestsAreTelegramsOwn() throws Exception {
        Manager manager = new Manager();
        Controller controller = new Controller();
        UnblockAll.Bridge bridge = new UnblockAll.Bridge() {
            @Override Object controller(int account) { return controller; }
            @Override Object connections(int account) { return manager; }
        };
        TLRPC.contacts_Blocked list = new TLRPC.contacts_Blocked();
        TLRPC.TL_user user = new TLRPC.TL_user();
        user.id = OTHER;
        list.users.add(user);
        TLRPC.TL_channel channel = new TLRPC.TL_channel();
        channel.id = 9L;
        list.chats.add(channel);
        for (int i = 0; i < 3; i++) {
            TLRPC.TL_peerBlocked blocked = new TLRPC.TL_peerBlocked();
            blocked.peer_id = i == 1 ? new TLRPC.TL_peerChannel() : new TLRPC.TL_peerUser();
            if (i == 1) blocked.peer_id.channel_id = 9L;
            else blocked.peer_id.user_id = i == 0 ? OTHER : 66L;
            list.blocked.add(blocked);
        }
        list.count = 40;
        manager.answer = list;
        assertEquals(12, bridge.known(ACCOUNT));
        UnblockAll.Page page = bridge.list(ACCOUNT, 100, 100);
        TLRPC.TL_contacts_getBlocked asked = (TLRPC.TL_contacts_getBlocked) manager.sent.get(0);
        assertEquals(100, asked.offset);
        assertEquals(100, asked.limit);
        assertFalse("the list of people who can't see your stories is another one", asked.my_stories_from);
        assertEquals(40, page.count);
        assertEquals("one nothing is known of still counts for the next page", 3, page.size);
        assertEquals(Arrays.asList(OTHER, -9L), new ArrayList<>(page.peers.keySet()));

        manager.answer = new TLObject();
        bridge.unblock(ACCOUNT, page.peers.get(OTHER));
        TLRPC.TL_contacts_unblock request = (TLRPC.TL_contacts_unblock) manager.sent.get(1);
        assertEquals(OTHER, request.id.user_id);
        assertFalse(request.my_stories_from);
        bridge.refresh(ACCOUNT);
        ShadowLooper.idleMainLooper();
        assertEquals(Collections.singletonList(true), controller.read);
    }

    /** Telegram's server: it holds the list, hands it out by the page, and notes what's asked of it. */
    private static final class Server implements UnblockAll.Telegram {
        final List<String> list = Collections.synchronizedList(new ArrayList<>());
        final List<String> asked = Collections.synchronizedList(new ArrayList<>());
        final List<String> unblocked = Collections.synchronizedList(new ArrayList<>());
        volatile long self = SELF;
        volatile int known;
        volatile int refreshed;
        volatile ServerCall.Refused refusal;
        volatile Runnable after = () -> { };

        List<String> block(int count) {
            for (int i = 1; i <= count; i++) list.add("p" + i);
            known = count;
            return new ArrayList<>(list);
        }

        @Override public long self(int account) { return account == ACCOUNT ? self : 0; }

        @Override public int known(int account) { return known; }

        @Override public UnblockAll.Page list(int account, int offset, int limit) throws Exception {
            asked.add("list " + offset + " " + limit);
            if (refusal != null) throw refusal;
            UnblockAll.Page page = new UnblockAll.Page();
            page.count = list.size();
            for (int i = offset; i < Math.min(list.size(), offset + limit); i++) {
                page.size++;
                page.peers.put((long) list.get(i).hashCode(), list.get(i));
            }
            return page;
        }

        @Override public void unblock(int account, Object peer) throws Exception {
            asked.add("unblock " + peer);
            if (refusal != null) throw refusal;
            unblocked.add((String) peer);
            list.remove(peer);
            after.run();
        }

        @Override public void refresh(int account) { refreshed++; }
    }

    /** Telegram's screen as the stubs see it. */
    static final class Screen {
        Activity activity;
        FrameLayout view;
        boolean blocked = true;
    }

    @Implements(value = UnblockAll.class, isInAndroidSdk = false)
    public static class Host {
        @Implementation protected static View screenView(Object screen) { return ((Screen) screen).view; }
        @Implementation protected static int account(Object screen) { return ACCOUNT; }
        @Implementation protected static boolean blockedList(Object screen) { return ((Screen) screen).blocked; }
    }
}
