/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.privacy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketRuntime;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.history.LocketQuickActionPill;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketGhostModeTest {

    private final AtomicLong fakeNowMs = new AtomicLong(1_000_000L);
    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        LocketGhostMode.resetForTest();
        prefs = new InMemorySharedPreferences();
        setPrefs(prefs);
        LocketSettings.markGhostLocketsPatchApplied();
        LocketSettings.markGhostChatPatchApplied();
        setGhostLockets(true);
        setGhostChat(true);
        setShowMarkIcon(true);
        setPaused(false);
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketGhostMode.resetForTest();
        LocketSettings.unmarkApplied("ghostLockets");
        LocketSettings.unmarkApplied("ghostChat");
        setPrefs(null);
    }

    @Test
    void momentBypassTokenIsAtomicOneShotAndBlocksSubsequentCalls() throws Exception {
        LocketGhostMode.setTestHooks(fakeNowMs::get, 5_000L, null, null);

        // Unarmed default: blocked whenever Ghost Lockets is active.
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("moment_1"));
        assertTrue(LocketGhostMode.shouldSkipAutoMarkMomentViewed("moment_1"));

        // Arm one-shot token for moment_1.
        LocketGhostMode.armMomentBypassToken("moment_1");

        // Peek inside Lxe.w does not skip AND does not consume the token.
        assertFalse(LocketGhostMode.shouldSkipAutoMarkMomentViewed("moment_1"));
        assertFalse(LocketGhostMode.shouldSkipAutoMarkMomentViewed("moment_1"));
        // Unrelated moment still blocked.
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("moment_other"));

        // First call to shouldBlockMarkMomentViewed consumes token -> allows ONCE.
        assertFalse(LocketGhostMode.shouldBlockMarkMomentViewed("moment_1"));
        // Every subsequent call is blocked again.
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("moment_1"));
        assertTrue(LocketGhostMode.shouldSkipAutoMarkMomentViewed("moment_1"));

        // Concurrent race: 8 threads contend on one armed token; exactly 1 passes.
        LocketGhostMode.armMomentBypassToken("moment_race");
        int threads = 8;
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger allowed = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    try {
                        go.await();
                    } catch (InterruptedException ignored) {
                    }
                    if (!LocketGhostMode.shouldBlockMarkMomentViewed("moment_race")) {
                        allowed.incrementAndGet();
                    }
                }));
            }
            ready.await();
            go.countDown();
            for (Future<?> f : futures) {
                f.get();
            }
        } finally {
            pool.shutdownNow();
        }
        assertEquals(1, allowed.get(), "Exactly one thread must consume the one-shot moment token");
    }

    @Test
    void chatBypassTokenIsAtomicOneShotAndRespectsExpiry() throws Exception {
        LocketGhostMode.setTestHooks(fakeNowMs::get, 2_000L, null, null);

        assertTrue(LocketGhostMode.shouldBlockMarkChatRead("conv_a"));

        // Armed token allows exactly once.
        LocketGhostMode.armChatBypassToken("conv_a");
        assertTrue(LocketGhostMode.shouldBlockMarkChatRead("conv_b"));
        assertFalse(LocketGhostMode.shouldBlockMarkChatRead("conv_a"));
        assertTrue(LocketGhostMode.shouldBlockMarkChatRead("conv_a"));

        // Expired token must still block.
        LocketGhostMode.armChatBypassToken("conv_exp");
        fakeNowMs.addAndGet(2_500L);
        assertTrue(LocketGhostMode.shouldBlockMarkChatRead("conv_exp"));

        // Concurrent race: exactly 1 passes.
        LocketGhostMode.armChatBypassToken("conv_race");
        int threads = 8;
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);
        AtomicInteger allowed = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int i = 0; i < threads; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    try {
                        go.await();
                    } catch (InterruptedException ignored) {
                    }
                    if (!LocketGhostMode.shouldBlockMarkChatRead("conv_race")) {
                        allowed.incrementAndGet();
                    }
                }));
            }
            ready.await();
            go.countDown();
            for (Future<?> f : futures) {
                f.get();
            }
        } finally {
            pool.shutdownNow();
        }
        assertEquals(1, allowed.get(), "Exactly one thread must consume the one-shot chat token");
    }

    @Test
    void markMomentAsViewedNowFlipsViewedStateSynchronouslyUnder16msAndInvokesXeW() {
        FakeHistoryVm fakeLje = new FakeHistoryVm();
        LocketGhostMode.captureHistoryViewModel(fakeLje);

        assertFalse(LocketGhostMode.isMomentMarkedViewed("m_sync_1"));
        long startNs = System.nanoTime();
        boolean ok = LocketGhostMode.markMomentAsViewedNow("m_sync_1");
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertTrue(ok);
        assertTrue(LocketGhostMode.isMomentMarkedViewed("m_sync_1"));
        assertTrue(elapsedMs < 16L, "Expected synchronous flip <16ms, took " + elapsedMs + "ms");
        assertEquals("m_sync_1", fakeLje.lastMarkedMomentId);
        // Inside fakeLje.w("m_sync_1"), the token was NOT skipped at entry,
        // and consuming inside Lrt5 succeeds once then blocks.
        assertFalse(fakeLje.skippedAtEntry);
        assertFalse(LocketGhostMode.shouldBlockMarkMomentViewed("m_sync_1"));
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("m_sync_1"));
    }

    @Test
    void markMomentAsViewedNowRollsBackWhenViewModelMissingOrInvokerThrows() {
        // Missing Lje ViewModel: must return false and leave moment unviewed.
        assertFalse(LocketGhostMode.markMomentAsViewedNow("m_missing_vm"));
        assertFalse(LocketGhostMode.isMomentMarkedViewed("m_missing_vm"));
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("m_missing_vm"));

        // Throwing invoker: must roll back viewed cache AND clear armed token.
        LocketGhostMode.captureHistoryViewModel(new Object());
        LocketGhostMode.setTestHooks(
                fakeNowMs::get,
                5_000L,
                (vm, id) -> {
                    throw new IllegalStateException("boom");
                },
                null
        );
        assertFalse(LocketGhostMode.markMomentAsViewedNow("m_throw"));
        assertFalse(LocketGhostMode.isMomentMarkedViewed("m_throw"));
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("m_throw"));
    }

    @Test
    void markActiveChatAsReadNowFlipsSynchronouslyAndClearsWhenLeavingChat() {
        AtomicReference<Object> launchedVm = new AtomicReference<>();
        AtomicLong launchedTs = new AtomicLong();
        AtomicReference<Boolean> allowedDuringLaunch = new AtomicReference<>();
        LocketGhostMode.setTestHooks(
                fakeNowMs::get,
                5_000L,
                null,
                (vm, ts) -> {
                    launchedVm.set(vm);
                    launchedTs.set(ts);
                    // Simulate Lgd.d running with the armed one-shot bypass token.
                    allowedDuringLaunch.set(!LocketGhostMode.shouldBlockMarkChatRead(((FakeChatVm) vm).b));
                }
        );

        FakeChatVm chatVm = new FakeChatVm("conv_42");
        LocketGhostMode.captureActiveChat(chatVm, 1_700_000_000_000L);
        assertTrue(LocketGhostMode.hasActiveChat());
        assertEquals("conv_42", LocketGhostMode.getActiveConversationId());
        assertFalse(LocketGhostMode.isActiveChatMarkedRead());

        long startNs = System.nanoTime();
        boolean ok = LocketGhostMode.markActiveChatAsReadNow();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        assertTrue(ok);
        assertTrue(elapsedMs < 16L, "Expected synchronous chat read flip <16ms, took " + elapsedMs + "ms");
        assertTrue(LocketGhostMode.isActiveChatMarkedRead());
        assertEquals(chatVm, launchedVm.get());
        assertEquals(1_700_000_000_000L, launchedTs.get());
        assertEquals(Boolean.TRUE, allowedDuringLaunch.get());
        // Token consumed: subsequent auto-read calls are blocked again.
        assertTrue(LocketGhostMode.shouldBlockMarkChatRead("conv_42"));

        // A newer message timestamp makes the chat unread again.
        LocketGhostMode.captureActiveChat(chatVm, 1_700_000_050_000L);
        assertFalse(LocketGhostMode.isActiveChatMarkedRead());

        // Leaving chat (Ld87.d onCleared) clears active chat state cleanly.
        LocketGhostMode.clearActiveChat(chatVm);
        assertFalse(LocketGhostMode.hasActiveChat());
        assertEquals("", LocketGhostMode.getActiveConversationId());
        assertFalse(LocketGhostMode.markActiveChatAsReadNow());
    }

    @Test
    void directChatCaptureBlocksReadReceiptUntilManualBypassAndLaunchesDirectRead() {
        AtomicReference<Object> launchedVm = new AtomicReference<>();
        AtomicReference<String> launchedPeer = new AtomicReference<>();
        AtomicReference<String> launchedConv = new AtomicReference<>();
        LocketGhostMode.setTestHooks(
                fakeNowMs::get,
                5_000L,
                null,
                null,
                (vm, peerId, convId) -> {
                    launchedVm.set(vm);
                    launchedPeer.set(peerId);
                    launchedConv.set(convId);
                }
        );

        FakeDirectChatVm chatVm = new FakeDirectChatVm("peer_9", "conv_direct_7");
        LocketGhostMode.captureDirectChat(chatVm);
        assertTrue(LocketGhostMode.hasActiveChat());
        assertEquals("conv_direct_7", LocketGhostMode.getActiveConversationId());

        // The 2.6.2 direct READ receipt collector (Lv8.a) is blocked while Ghost chat is on.
        FakeDirectReadReceipt receipt = new FakeDirectReadReceipt("conv_direct_7");
        assertTrue(LocketGhostMode.shouldBlockDirectRead(receipt));

        // One-shot bypass token lets exactly one receipt through.
        LocketGhostMode.armChatBypassToken("conv_direct_7");
        assertFalse(LocketGhostMode.shouldBlockDirectRead(receipt));
        assertTrue(LocketGhostMode.shouldBlockDirectRead(receipt));

        // Manual eye tap flips local state synchronously and sends the direct READ command.
        assertFalse(LocketGhostMode.isActiveChatMarkedRead());
        long startNs = System.nanoTime();
        boolean ok = LocketGhostMode.markActiveChatAsReadNow();
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;
        assertTrue(ok);
        assertTrue(elapsedMs < 16L, "Expected synchronous direct chat flip <16ms, took " + elapsedMs + "ms");
        assertTrue(LocketGhostMode.isActiveChatMarkedRead());
        assertEquals(chatVm, launchedVm.get());
        assertEquals("peer_9", launchedPeer.get());
        assertEquals("conv_direct_7", launchedConv.get());
        // Direct chat does not arm a bypass token: the next automatic READ receipt is
        // still blocked so the manual mark cannot leak a later auto-read.
        assertTrue(LocketGhostMode.shouldBlockDirectRead(receipt));

        // Leaving the chat (Ltf4.d onCleared) clears active chat state.
        LocketGhostMode.clearActiveChat(chatVm);
        assertFalse(LocketGhostMode.hasActiveChat());
        assertFalse(LocketGhostMode.markActiveChatAsReadNow());

        // Ghost chat OFF: READ receipts are never blocked.
        setGhostChat(false);
        assertFalse(LocketGhostMode.shouldBlockDirectRead(new FakeDirectReadReceipt("conv_direct_7")));
    }

    @Test
    void directReadReceiptWithoutConversationFallsBackToActiveChatAndFailsClosed() {
        FakeDirectChatVm chatVm = new FakeDirectChatVm("peer_1", "conv_fallback");
        LocketGhostMode.captureDirectChat(chatVm);

        // Receipt object without a readable conversation id falls back to the active chat.
        assertTrue(LocketGhostMode.shouldBlockDirectRead(new Object()));
        LocketGhostMode.armChatBypassToken("conv_fallback");
        assertFalse(LocketGhostMode.shouldBlockDirectRead(new Object()));

        // No active chat and no conversation id: still blocked while Ghost chat is on.
        LocketGhostMode.clearActiveChat(chatVm);
        assertTrue(LocketGhostMode.shouldBlockDirectRead(new Object()));
    }

    @Test
    void leavingConversationRouteClearsActiveChatAndReopenCapturesAgain() {
        FakeDirectChatVm chatVm = new FakeDirectChatVm("peer_7", "conv_route_1");
        LocketGhostMode.captureDirectChat(chatVm);
        assertTrue(LocketGhostMode.hasActiveChat());

        // Still on a conversation route: state is kept.
        FakeHost host = new FakeHost(new FakeStack(new d7(new qpe())));
        LocketGhostMode.onNavigationRouteChanged(host);
        assertTrue(LocketGhostMode.hasActiveChat());

        // Back to the chat list (not a conversation route): state is cleared, and the
        // outgoing conversation composable cannot recapture while it is still composed
        // during its exit animation.
        LocketGhostMode.onNavigationRouteChanged(new FakeHost(new FakeStack(new Object())));
        assertFalse(LocketGhostMode.hasActiveChat());
        LocketGhostMode.captureDirectChat(chatVm);
        assertFalse(LocketGhostMode.hasActiveChat());

        // Re-entering the conversation route then recaptures the retained ViewModel.
        LocketGhostMode.onNavigationRouteChanged(new FakeHost(new FakeStack(new d7(new qpe()))));
        LocketGhostMode.captureDirectChat(chatVm);
        assertTrue(LocketGhostMode.hasActiveChat());
        assertEquals("conv_route_1", LocketGhostMode.getActiveConversationId());

        // Group conversation route is also treated as a conversation screen.
        LocketGhostMode.onNavigationRouteChanged(new FakeHost(new FakeStack(new d7(new spe()))));
        assertTrue(LocketGhostMode.hasActiveChat());
    }

    @Test
    void ghostShowMarkIconToggleIsIndependentFromGhostBlocking() {
        setGhostLockets(true);
        setGhostChat(true);

        // Icon ON -> both blocking AND icon visibility active.
        setShowMarkIcon(true);
        assertTrue(LocketGhostMode.shouldShowMomentMarkIcon());
        assertTrue(LocketGhostMode.shouldShowChatMarkIcon());
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("m_indep"));
        assertTrue(LocketGhostMode.shouldBlockMarkChatRead("c_indep"));
        assertEquals(
                LocketQuickActionPill.MASK_GHOST_VIEW,
                LocketQuickActionPill.computeVisibleButtons(
                        true, false, false, false, false, false, false,
                        LocketGhostMode.shouldShowMomentMarkIcon())
        );

        // Icon OFF -> icons hidden, BUT ghost blocking remains 100% active!
        setShowMarkIcon(false);
        assertFalse(LocketGhostMode.shouldShowMomentMarkIcon());
        assertFalse(LocketGhostMode.shouldShowChatMarkIcon());
        assertTrue(LocketGhostMode.shouldBlockMarkMomentViewed("m_indep"));
        assertTrue(LocketGhostMode.shouldSkipAutoMarkMomentViewed("m_indep"));
        assertTrue(LocketGhostMode.shouldBlockMarkChatRead("c_indep"));
        assertEquals(
                0,
                LocketQuickActionPill.computeVisibleButtons(
                        true, false, false, false, false, false, false,
                        LocketGhostMode.shouldShowMomentMarkIcon())
        );

        // Ghost OFF with icon ON -> icons hidden AND blocking off.
        setGhostLockets(false);
        setGhostChat(false);
        setShowMarkIcon(true);
        assertFalse(LocketGhostMode.shouldShowMomentMarkIcon());
        assertFalse(LocketGhostMode.shouldShowChatMarkIcon());
        assertFalse(LocketGhostMode.shouldBlockMarkMomentViewed("m_indep"));
        assertFalse(LocketGhostMode.shouldSkipAutoMarkMomentViewed("m_indep"));
        assertFalse(LocketGhostMode.shouldBlockMarkChatRead("c_indep"));
    }

    @Test
    void viewedAndReadCachesRemainBounded() {
        // The caches hold ViewModels weakly; keep the fakes strongly reachable for the whole test.
        List<Object> retainedViewModels = new ArrayList<>();
        FakeHistoryVm fakeLje = new FakeHistoryVm();
        retainedViewModels.add(fakeLje);
        LocketGhostMode.captureHistoryViewModel(fakeLje);
        for (int i = 0; i < LocketGhostMode.MAX_VIEWED_MOMENTS + 50; i++) {
            assertTrue(LocketGhostMode.markMomentAsViewedNow("m_" + i));
        }
        assertEquals(LocketGhostMode.MAX_VIEWED_MOMENTS, LocketGhostMode.viewedCacheSize());

        LocketGhostMode.setTestHooks(fakeNowMs::get, 5_000L, null, (vm, ts) -> {});
        for (int i = 0; i < LocketGhostMode.MAX_READ_CHATS + 25; i++) {
            FakeChatVm chatVm = new FakeChatVm("conv_" + i);
            retainedViewModels.add(chatVm);
            LocketGhostMode.captureActiveChat(chatVm, 1000L + i);
            assertTrue(LocketGhostMode.markActiveChatAsReadNow());
        }
        assertEquals(LocketGhostMode.MAX_READ_CHATS, LocketGhostMode.readChatCacheSize());
        assertEquals(LocketGhostMode.MAX_READ_CHATS + 26, retainedViewModels.size());
    }

    @Test
    void runtimeDoesNotInjectDeadGhostRemoteConfigKeys() {
        Map<String, String> values = new HashMap<>();
        LocketRuntime.addConfigConstants(values);
        LocketRuntime.addGhostChatConfigConstant(values);
        LocketRuntime.addGhostLocketsConfigConstant(values);
        assertFalse(values.containsKey("android_ghost_chat"));
        assertFalse(values.containsKey("android_mark_moment_as_viewed"));
    }

    private void setGhostLockets(boolean enabled) {
        prefs.edit().putBoolean(LocketSettings.GHOST_LOCKETS.key(), enabled).apply();
    }

    private void setGhostChat(boolean enabled) {
        prefs.edit().putBoolean(LocketSettings.GHOST_CHAT.key(), enabled).apply();
    }

    private void setShowMarkIcon(boolean enabled) {
        prefs.edit().putBoolean(LocketSettings.GHOST_SHOW_MARK_ICON.key(), enabled).apply();
    }

    private void setPaused(boolean paused) {
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), paused).apply();
    }

    private static void setPrefs(SharedPreferences prefs) throws Exception {
        ReflectField f = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        f.set(null, prefs);
    }

    @SuppressWarnings("unused")
    private static final class FakeHistoryVm {
        String lastMarkedMomentId;
        boolean skippedAtEntry;

        public void w(String momentId) {
            skippedAtEntry = LocketGhostMode.shouldSkipAutoMarkMomentViewed(momentId);
            lastMarkedMomentId = momentId;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeChatVm {
        public final String b;

        FakeChatVm(String conversationId) {
            this.b = conversationId;
        }
    }

    /** Mirrors Ltf4 field layout: b=repo, c=own uid, d=peer uid, e=conversation id. */
    @SuppressWarnings("unused")
    private static final class FakeDirectChatVm {
        public final Object b = new Object();
        public final String c = "own_uid";
        public final String d;
        public final String e;

        FakeDirectChatVm(String peerId, String conversationId) {
            this.d = peerId;
            this.e = conversationId;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeHost {
        public final FakeStack j;

        FakeHost(FakeStack stack) {
            this.j = stack;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeStack {
        private final Object top;

        FakeStack(Object top) {
            this.top = top;
        }

        public Object c() {
            return top;
        }
    }

    @SuppressWarnings("unused")
    private static final class d7 {
        public final Object a;

        d7(Object destination) {
            this.a = destination;
        }
    }

    @SuppressWarnings("unused")
    private static final class qpe {}

    @SuppressWarnings("unused")
    private static final class spe {}

    /** Mirrors Lv8 fields read by shouldBlockDirectRead: c holds the conversation id. */
    @SuppressWarnings("unused")
    private static final class FakeDirectReadReceipt {
        public final Object b = new Object();
        public final String c;

        FakeDirectReadReceipt(String conversationId) {
            this.c = conversationId;
        }
    }
}
