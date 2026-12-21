/*
 * Copyright (C) 2026 toidicakhia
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
// Unit tests for LocketQuickSnap transition state, reactor capture, and localized Send matching.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class LocketQuickSnapTest {

    public static final class FakeGl2 {
        public final boolean a;
        public final boolean g;

        FakeGl2(boolean a, boolean g) {
            this.a = a;
            this.g = g;
        }
    }

    @AfterEach
    void tearDown() {
        LocketQuickSnap.resetForTest();
    }

    @Test
    void captureSendReactorAcceptsOnlyKindThree() throws Exception {
        Object ignored = new Object();
        Object expected = new Object();
        LocketQuickSnap.captureSendReactor(ignored, null, null, null, null, null, (byte) 2);
        Field reactorField = LocketQuickSnap.class.getDeclaredField("sendReactor");
        reactorField.setAccessible(true);
        assertEquals(null, ((WeakReference<?>) reactorField.get(null)).get());

        LocketQuickSnap.captureSendReactor(expected, null, null, null, null, null, (byte) 3);
        assertSame(expected, ((WeakReference<?>) reactorField.get(null)).get());
    }

    @Test
    void inactiveQuickSnapCancelsPendingDispatchAndDoesNotSchedule() {
        AtomicInteger scheduled = new AtomicInteger();
        AtomicInteger cancelled = new AtomicInteger();
        LocketQuickSnap.setSchedulerForTest(new LocketQuickSnap.DispatchScheduler() {
            @Override
            public void schedule(Runnable runnable, long delayMs) {
                scheduled.incrementAndGet();
            }

            @Override
            public void cancel(Runnable runnable) {
                cancelled.incrementAndGet();
            }
        });

        LocketQuickSnap.onCameraState(new FakeGl2(true, false));
        assertEquals(0, scheduled.get());
        assertTrue(cancelled.get() >= 1);

        LocketQuickSnap.dispatchSendForTest();
    }

    @Test
    void matchesSendDescriptionSupportsEnglishAndLocalizedLabels() {
        assertTrue(LocketQuickSnap.matchesSendDescription("Send"));
        assertTrue(LocketQuickSnap.matchesSendDescription("  send  "));
        assertTrue(LocketQuickSnap.matchesSendDescription("Gửi"));
        assertTrue(LocketQuickSnap.matchesSendDescription("Envoyer"));
        assertTrue(LocketQuickSnap.matchesSendDescription("Enviar"));
        assertTrue(LocketQuickSnap.matchesSendDescription("送信"));
        assertFalse(LocketQuickSnap.matchesSendDescription(null));
        assertFalse(LocketQuickSnap.matchesSendDescription(""));
        assertFalse(LocketQuickSnap.matchesSendDescription("Cancel"));
    }

    @Test
    void resetClearsStateFlagsAndReactor() throws Exception {
        Object reactor = new Object();
        LocketQuickSnap.captureSendReactor(reactor, null, null, null, null, null, (byte) 3);
        LocketQuickSnap.resetForTest();

        Field reactorField = LocketQuickSnap.class.getDeclaredField("sendReactor");
        reactorField.setAccessible(true);
        Field wasOpenField = LocketQuickSnap.class.getDeclaredField("wasReviewOpen");
        wasOpenField.setAccessible(true);
        Field dispatchedField = LocketQuickSnap.class.getDeclaredField("sendDispatchedForCurrentReview");
        dispatchedField.setAccessible(true);

        assertEquals(null, ((WeakReference<?>) reactorField.get(null)).get());
        assertFalse(wasOpenField.getBoolean(null));
        assertFalse(dispatchedField.getBoolean(null));
    }
}
