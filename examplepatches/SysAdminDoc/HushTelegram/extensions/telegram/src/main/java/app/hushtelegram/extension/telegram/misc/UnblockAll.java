/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.PatchFamily;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Unblock all on Telegram's list of blocked users. It asks first with how many there are, reads the
 * whole list once, and then unblocks one at a time with Telegram's own request. Somebody blocked
 * while it runs isn't on the list it read, so they stay blocked. Off by default.
 */
public final class UnblockAll {
    static final String TAG = "hushtelegram_unblock_all";
    /** The most of the list Telegram's server hands out at once. */
    static final int PAGE = 100;

    private UnblockAll() {
    }

    /** One page of the list: who's on it, by ID, as the request to unblock names them, and how many there are in all. */
    static final class Page {
        final Map<Long, Object> peers = new LinkedHashMap<>();
        /** How many entries the page had, those nothing is known of included. */
        int size;
        int count;
    }

    /** What this asks of Telegram, so the tests can stand in for it. */
    interface Telegram {
        /** The user signed in as [account], or 0. */
        long self(int account) throws Exception;

        /** How many are blocked as far as the phone knows, or below 0 before it has asked. */
        int known(int account) throws Exception;

        Page list(int account, int offset, int limit) throws Exception;

        void unblock(int account, Object peer) throws Exception;

        /** Has Telegram read the list again and show it. */
        void refresh(int account) throws Exception;
    }

    static volatile Telegram telegram = new Bridge();

    /** A count is out, so another tap waits for its answer. */
    private static final AtomicBoolean COUNTING = new AtomicBoolean();

    /**
     * Called first thing each time Telegram's list of blocked users resumes. Telegram has made the
     * screen's view by then, and the button goes in it once the call is done.
     */
    public static void resumed(Object screen) {
        if (!PatchFamily.Capability.UNBLOCK_ALL.installed()) return;
        HookStatus.invoked(FamilyNames.HIDE_BLOCKED_IN_GROUPS);
        Utils.runOnMainThread(() -> {
            try {
                if (blockedList(screen)) place(screenView(screen), account(screen));
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all screen", failure);
            }
        });
    }

    static boolean on() {
        try {
            return Utils.settingsReady() && Settings.UNBLOCK_ALL.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all switch", failure);
            return false;
        }
    }

    /** Puts the button in the screen's [view], once, while the switch is on. */
    static void place(View view, int account) {
        if (!(view instanceof FrameLayout)) return;
        FrameLayout frame = (FrameLayout) view;
        View found = frame.findViewWithTag(TAG);
        All button = found instanceof All ? (All) found : null;
        if (button == null) {
            if (!on()) return;
            button = new All(frame.getContext(), account);
            button.into(frame);
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all shown on the blocked list");
        }
        button.update();
    }

    /** The button, bottom right, above the navigation bar. */
    static final class All extends CornerButton {
        private final int account;

        All(Context context, int account) {
            super(context, TAG, L10n.t("Unblock all"), L10n.t("Unblock all"));
            this.account = account;
            setOnClickListener(tapped -> tap(getContext(), account));
        }

        /** Shown while the switch is on and somebody is blocked; gray while a job is going on. */
        @Override void update() {
            try {
                boolean show = on() && telegram.known(account) != 0;
                visible(show);
                if (show) paint(BulkJob.current() != null);
            } catch (Throwable failure) {
                HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all button", failure);
                setVisibility(GONE);
            }
        }
    }

    /** The tap: counts first, then asks. */
    static void tap(Context context, int account) {
        try {
            BulkJob going = BulkJob.current();
            if (going != null) {
                BulkJob.start(going, context);
                return;
            }
            Activity activity = BulkJob.activity(context);
            long self = telegram.self(account);
            if (activity == null || self <= 0) throw new IllegalStateException("no account to unblock for");
            if (!COUNTING.compareAndSet(false, true)) return;
            new Thread(() -> {
                int found = -1;
                String said = null;
                try {
                    found = telegram.list(account, 0, 1).count;
                } catch (ServerCall.Refused refused) {
                    if (refused.asksToWait()) said = L10n.t("Telegram asked to wait. Try again later.");
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all count", failure);
                } finally {
                    COUNTING.set(false);
                }
                if (said == null && found < 0) said = L10n.t("Couldn't read the list.");
                if (found == 0) said = L10n.t("Nobody is blocked.");
                int total = found;
                String answer = said;
                Utils.runOnMainThread(() -> {
                    if (answer != null) Utils.showToastShort(answer);
                    else ask(activity, total, new Job(account, self));
                });
            }, "HushTelegram count").start();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all tap", failure);
            Utils.showToastShort(L10n.t("Couldn't read the list."));
        }
    }

    private static void ask(Activity activity, int total, Job job) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        Utils.dialogBuilder(activity)
                .setTitle(L10n.t("Unblock all"))
                .setMessage(L10n.f("Blocked now: %1$d. They're unblocked one at a time. To block them again, you'd have to add each one yourself.", total))
                .setPositiveButton(L10n.t("Unblock"), (shown, which) -> {
                    if (on()) BulkJob.start(new BulkJob(FamilyNames.HIDE_BLOCKED_IN_GROUPS, L10n.t("Unblock all"), total, job), activity);
                })
                .setNegativeButton(L10n.t("Cancel"), null)
                .show();
    }

    /** Reads the list to its end, then unblocks everyone who was on it. */
    static final class Job implements BulkJob.Work {
        private final int account;
        private final long self;
        private final Set<Long> seen = new HashSet<>();
        private final ArrayDeque<Object> left = new ArrayDeque<>();
        private int offset;
        private boolean read;

        Job(int account, long self) {
            this.account = account;
            this.self = self;
        }

        @Override public boolean sameAccount() throws Exception {
            return telegram.self(account) == self;
        }

        @Override public int step() throws Exception {
            if (!read) {
                Page page = telegram.list(account, offset, PAGE);
                for (Map.Entry<Long, Object> each : page.peers.entrySet()) {
                    if (seen.add(each.getKey())) left.add(each.getValue());
                }
                offset += page.size;
                read = page.size == 0 || offset >= page.count;
                return 0;
            }
            Object next = left.peek();
            if (next == null) return -1;
            telegram.unblock(account, next);
            left.remove();
            return 1;
        }

        @Override public String progress(int done, int total) {
            return L10n.f("Unblocked %1$d of %2$d.", done, total);
        }

        @Override public String leftover() {
            return L10n.t("Telegram doesn't know the rest.");
        }

        @Override public void over(int done) throws Exception {
            HookStatus.counted(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all ended");
            if (done > 0 && sameAccount()) telegram.refresh(account);
        }
    }

    static void resetForTests() {
        COUNTING.set(false);
        telegram = new Bridge();
    }

    // Stubs. The patch writes their bodies.

    /** The screen's own view. */
    public static View screenView(Object screen) { return null; }

    /** The account the screen is in, or -1. */
    public static int account(Object screen) { return -1; }

    /** Whether the screen shows the blocked users, as against another list Telegram's class can show. */
    public static boolean blockedList(Object screen) { return false; }

    /** Telegram by name. Everything here keeps its name or is in the build's table. */
    static class Bridge implements Telegram {
        Object controller(int account) throws Exception {
            return DeleteMine.controllerOf(account);
        }

        Object connections(int account) throws Exception {
            return DeleteMine.connectionsOf(account);
        }

        private ServerCall calls(int account) throws Exception {
            return new ServerCall(connections(account));
        }

        @Override public long self(int account) throws Exception {
            return DeleteMine.selfOf(account);
        }

        @Override public int known(int account) throws Exception {
            Object controller = controller(account);
            return ServerCall.number(controller, "totalBlockedCount");
        }

        @Override public Page list(int account, int offset, int limit) throws Exception {
            ServerCall calls = calls(account);
            Object request = calls.make("TL_contacts_getBlocked");
            ServerCall.set(request, "offset", offset);
            ServerCall.set(request, "limit", limit);
            Object answer = calls.send(request);
            Object controller = controller(account);
            Map<Long, Object> known = new LinkedHashMap<>();
            for (Object user : (List<?>) ServerCall.get(answer, "users")) known.put(ServerCall.big(user, "id"), user);
            for (Object chat : (List<?>) ServerCall.get(answer, "chats")) known.put(-ServerCall.big(chat, "id"), chat);
            Page page = new Page();
            for (Object each : (List<?>) ServerCall.get(answer, "blocked")) {
                page.size++;
                long id = ServerCall.peer(ServerCall.get(each, "peer_id"));
                Object who = known.get(id);
                if (id == 0 || who == null) continue;
                Object peer = HostNames.method(controller.getClass(), "getInputPeer", calls.type("org.telegram.tgnet.TLObject")).invoke(controller, who);
                if (peer != null && ServerCall.peer(peer) == id) page.peers.put(id, peer);
            }
            // An answer that holds the whole list leaves its count at 0.
            page.count = Math.max(ServerCall.number(answer, "count"), page.size);
            return page;
        }

        @Override public void unblock(int account, Object peer) throws Exception {
            ServerCall calls = calls(account);
            Object request = calls.make("TL_contacts_unblock");
            ServerCall.set(request, "id", peer);
            calls.send(request);
        }

        @Override public void refresh(int account) throws Exception {
            Object controller = controller(account);
            Utils.runOnMainThread(() -> {
                try {
                    HostNames.method(controller.getClass(), "getBlockedPeers", boolean.class).invoke(controller, true);
                } catch (Throwable failure) {
                    HookStatus.threw(FamilyNames.HIDE_BLOCKED_IN_GROUPS, "Unblock all refresh", failure);
                }
            });
        }
    }
}
