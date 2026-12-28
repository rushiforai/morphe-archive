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
// Unit tests for the Quick snap send flow and the upload stage watcher.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketQuickSnapTest {

    enum ReturnPhase { IDLE, RETURNING, FINISHED }

    enum VideoPhase { NONE, STARTING }

    enum Stage { PREPARED, UPLOADING, PUBLISHED, RETRY_WAIT, FAILED }

    static final class Draft {
        final UUID a = UUID.randomUUID();
    }

    /** Same fields and constructor order as Lum2;. */
    static final class CaptureState {
        final boolean a;
        final boolean b;
        final ReturnPhase c;
        final Draft d;
        final boolean e;
        final boolean f;
        final Integer g;
        final boolean h;
        final boolean i;
        final Long j;
        final UUID k;
        final Object l;
        final Object m;
        final boolean n;
        final boolean o;
        final VideoPhase p;
        final long q;
        final boolean r;

        CaptureState(boolean a, boolean b, ReturnPhase c, Draft d, boolean e, boolean f, Integer g, boolean h,
                boolean i, Long j, UUID k, Object l, Object m, boolean n, boolean o, VideoPhase p, long q, boolean r) {
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
            this.f = f;
            this.g = g;
            this.h = h;
            this.i = i;
            this.j = j;
            this.k = k;
            this.l = l;
            this.m = m;
            this.n = n;
            this.o = o;
            this.p = p;
            this.q = q;
            this.r = r;
        }

        static CaptureState of(boolean busy, boolean sent, Draft draft, boolean failed, UUID id, VideoPhase phase) {
            return new CaptureState(busy, sent, ReturnPhase.IDLE, draft, failed, false, null, false, false, 7L, id,
                    "preview", "provisional", true, false, phase, 2500L, false);
        }
    }

    public static final class CaptureModel {
        final List<String> calls = new ArrayList<>();

        public boolean h(boolean sent, boolean video) {
            calls.add("h:" + sent + ":" + video);
            return true;
        }

        public void j() {
            calls.add("j");
        }
    }

    /** Same shape as Lig;. */
    public static final class SendLambda {
        static final List<Object> SENT = new ArrayList<>();
        final Object b;
        final Object c;
        final Object d;
        final Object e;
        final Object f;
        final byte a;

        public SendLambda(Object b, Object c, Object d, Object e, Object f, byte a) {
            this.b = b;
            this.c = c;
            this.d = d;
            this.e = e;
            this.f = f;
            this.a = a;
            LocketQuickSnap.captureSendReactor(this, b, c, d, e, f, a);
        }

        public Object invoke() {
            Sender sender = (Sender) ((SendAction) c).c;
            Recipients recipients = sender == null ? null : (Recipients) sender.j.a.value;
            if (recipients != null && !recipients.d && !recipients.h) {
                SENT.add(((CaptureState) b).d);
            }
            return null;
        }
    }

    /** Same fields as La5e;: Send only works while recipients are loaded. */
    static final class Recipients {
        final List<String> a;
        final boolean d;
        final boolean g = false;
        final boolean h;

        Recipients(List<String> a, boolean loading, boolean busy) {
            this.a = a;
            this.d = loading;
            this.h = busy;
        }
    }

    public static final class Flow {
        Object value;

        public Object getValue() {
            return value;
        }
    }

    static final class FlowHolder {
        final Flow a = new Flow();
    }

    static final class Sender {
        final FlowHolder j = new FlowHolder();
    }

    /** The page around the camera: like stock, it loads the recipients only while it holds a draft. */
    public final class Page {
        final List<Object> drafts = new ArrayList<>();
        final Sender sender = new Sender();

        Page() {
            sender.j.a.value = new Recipients(List.of(), true, false);
        }

        public Object invoke(Object value) {
            drafts.add(value);
            sender.j.a.value = new Recipients(List.of("Alice"), value == null, false);
            return null;
        }
    }

    /** Same field as Lv17;. */
    static final class SendAction {
        final Object c;

        SendAction(Object c) {
            this.c = c;
        }
    }

    static final class QueuedUpload {
        final String a;
        final Stage m;

        QueuedUpload(String a, Stage m) {
            this.a = a;
            this.m = m;
        }
    }

    private final InMemorySharedPreferences prefs = new InMemorySharedPreferences();
    private final Deque<Runnable> tasks = new ArrayDeque<>();
    private final List<String> messages = new ArrayList<>();
    private final CaptureModel model = new CaptureModel();
    private final UUID id = UUID.randomUUID();
    private final Draft draft = new Draft();
    private final Page page = new Page();
    private SendLambda stock;

    @BeforeEach
    void setUp() throws Exception {
        Field cached = LocketPreferences.class.getDeclaredField("cachedPreferences");
        cached.setAccessible(true);
        cached.set(null, prefs);
        LocketSettings.markQuickSnapPatchApplied();
        LocketSettings.QUICK_SNAP.set(prefs, true);
        LocketQuickSnap.resetForTest();
        LocketQuickSnap.setForTest((task, delay) -> tasks.add(task), messages::add);
        SendLambda.SENT.clear();
        LocketLogger.clear();
        LocketQuickSnap.captureDraftReporter(page, null, null, LocketQuickSnap.DRAFT_REPORT_KIND);
        stock = new SendLambda(null, new SendAction(page.sender), model, "me", "pending", LocketQuickSnap.SEND_KIND);
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketQuickSnap.resetForTest();
        LocketSettings.unmarkApplied("quickSnap");
        Field cached = LocketPreferences.class.getDeclaredField("cachedPreferences");
        cached.setAccessible(true);
        cached.set(null, null);
    }

    private CaptureState photo(boolean busy, boolean sent, Draft value) {
        return CaptureState.of(busy, sent, value, false, id, VideoPhase.NONE);
    }

    private String log() {
        return LocketLogger.getLogText();
    }

    @Test
    void theScreenNeverSeesThePhoto() {
        CaptureState shown = (CaptureState) LocketQuickSnap.uiState(photo(true, false, null));
        assertTrue(shown.a);
        assertNull(shown.l);
        assertNull(shown.m);
        assertFalse(shown.n);

        shown = (CaptureState) LocketQuickSnap.uiState(photo(false, false, draft));
        assertNull(shown.d);
        assertTrue(shown.a, "the shutter stays off until the photo is sent");
        assertEquals(id, shown.k);
        assertEquals(7L, shown.j);

        shown = (CaptureState) LocketQuickSnap.uiState(photo(false, true, draft));
        assertFalse(shown.b);
        assertEquals(ReturnPhase.IDLE, shown.c);
    }

    @Test
    void sendsTheRealDraftThenReturnsToTheCamera() {
        LocketQuickSnap.uiState(photo(true, false, null));
        assertTrue(tasks.isEmpty());

        CaptureState real = photo(false, false, draft);
        Object first = LocketQuickSnap.uiState(real);
        assertSame(first, LocketQuickSnap.uiState(real));
        assertEquals(1, tasks.size());
        tasks.remove().run();
        assertEquals(List.of(draft), page.drafts, "the page must hold the draft to load the recipients");
        assertTrue(SendLambda.SENT.isEmpty());
        tasks.remove().run();
        assertEquals(List.of(draft), SendLambda.SENT);
        assertEquals(List.of("locket.quick_snap_uploading"), messages);

        LocketQuickSnap.uiState(photo(false, true, draft));
        while (!tasks.isEmpty()) {
            tasks.remove().run();
        }
        assertEquals(1, SendLambda.SENT.size());
        assertEquals(List.of("h:true:false", "j"), model.calls);
        assertEquals(Arrays.asList(draft, null), page.drafts, "the page must let go of the sent draft");

        LocketUploadStage.onUpload(new QueuedUpload(draft.a.toString(), Stage.RETRY_WAIT));
        assertTrue(tasks.isEmpty());
        LocketUploadStage.onUpload(new QueuedUpload(draft.a.toString(), Stage.PUBLISHED));
        tasks.remove().run();
        assertEquals(List.of("locket.quick_snap_uploading", "locket.quick_snap_sent"), messages);
    }

    @Test
    void opensTheReviewPageWhenSendNeverAnswers() {
        CaptureState real = photo(false, false, draft);
        LocketQuickSnap.uiState(real);
        while (!tasks.isEmpty()) {
            tasks.remove().run();
        }
        assertEquals(LocketQuickSnap.MAX_ATTEMPTS - 1, SendLambda.SENT.size());
        assertTrue(log().contains("no answer after " + LocketQuickSnap.MAX_ATTEMPTS + " tries, recipients loading=false"));
        assertFalse(log().contains("Alice"));
        assertEquals(List.of("locket.quick_snap_uploading", "locket.quick_snap_failed"), messages);
        assertSame(real, LocketQuickSnap.uiState(real));
        assertTrue(tasks.isEmpty());
    }

    @Test
    void logsWhyItGaveUp() {
        assertGivesUp("draft report not captured", () -> LocketQuickSnap.captureDraftReporter(page, null, null, (byte) 16));
        assertGivesUp("Send button not captured", () -> LocketQuickSnap.captureDraftReporter(page, null, null,
                LocketQuickSnap.DRAFT_REPORT_KIND));
        assertGivesUp("Send action missing", () -> {
            LocketQuickSnap.captureDraftReporter(page, null, null, LocketQuickSnap.DRAFT_REPORT_KIND);
            stock = new SendLambda(null, null, model, "me", "pending", LocketQuickSnap.SEND_KIND);
        });
        assertGivesUp("recipients not set up", () -> {
            LocketQuickSnap.captureDraftReporter(page, null, null, LocketQuickSnap.DRAFT_REPORT_KIND);
            stock = new SendLambda(null, new SendAction(null), model, "me", "pending", LocketQuickSnap.SEND_KIND);
        });
        Object other = new Object[] {null, "action"};
        assertGivesUp("exception java.lang.NoSuchFieldException", () -> {
            LocketQuickSnap.captureDraftReporter(page, null, null, LocketQuickSnap.DRAFT_REPORT_KIND);
            LocketQuickSnap.captureSendReactor(other, null, null, null, null, null, LocketQuickSnap.SEND_KIND);
        });
    }

    private void assertGivesUp(String reason, Runnable capture) {
        LocketQuickSnap.resetForTest();
        LocketQuickSnap.setForTest((task, delay) -> tasks.add(task), messages::add);
        LocketLogger.clear();
        capture.run();
        CaptureState real = photo(false, false, draft);
        LocketQuickSnap.uiState(real);
        while (!tasks.isEmpty()) {
            tasks.remove().run();
        }
        assertSame(real, LocketQuickSnap.uiState(real));
        assertTrue(log().contains(reason), () -> reason + " not in " + log());
    }

    @Test
    void keepsWaitingWhileLocketIsBusyWithThePhoto() {
        LocketQuickSnap.uiState(photo(false, false, draft));
        tasks.remove().run();
        page.sender.j.a.value = new Recipients(List.of("Alice"), false, true);
        for (int i = 0; i < LocketQuickSnap.MAX_ATTEMPTS + 5; i++) {
            tasks.remove().run();
        }
        assertEquals(List.of("locket.quick_snap_uploading"), messages);
    }

    @Test
    void leavesVideosImportsAndDraftsAlone() {
        CaptureState video = CaptureState.of(true, false, null, false, id, VideoPhase.STARTING);
        assertSame(video, LocketQuickSnap.uiState(video));
        CaptureState imported = CaptureState.of(false, false, draft, false, null, VideoPhase.NONE);
        assertSame(imported, LocketQuickSnap.uiState(imported));
        assertTrue(tasks.isEmpty());
        assertTrue(messages.isEmpty());
    }

    @Test
    void reportsAFailedCaptureOnce() {
        LocketQuickSnap.uiState(photo(true, false, null));
        CaptureState failed = CaptureState.of(false, false, null, true, null, VideoPhase.NONE);
        assertSame(failed, LocketQuickSnap.uiState(failed));
        assertSame(failed, LocketQuickSnap.uiState(failed));
        assertEquals(List.of("locket.quick_snap_failed"), messages);
    }

    @Test
    void doesNothingWhenTurnedOff() {
        CaptureState real = photo(false, false, draft);
        assertNotSame(real, LocketQuickSnap.uiState(real));
        LocketSettings.QUICK_SNAP.set(prefs, false);
        assertSame(real, LocketQuickSnap.uiState(real));
        tasks.remove().run();
        assertTrue(SendLambda.SENT.isEmpty());
        assertTrue(messages.isEmpty());
    }

    @Test
    void ignoresOtherLambdasOfTheSameClass() {
        new SendLambda(null, null, null, null, null, (byte) 3);
        LocketQuickSnap.uiState(photo(false, false, draft));
        tasks.remove().run();
        tasks.remove().run();
        assertEquals(1, SendLambda.SENT.size());
        assertNotSame(null, stock);
    }

    @Test
    void uploadStagesMapToAnOutcome() {
        assertEquals(Boolean.TRUE, LocketUploadStage.outcome("PUBLISHED"));
        assertEquals(Boolean.FALSE, LocketUploadStage.outcome("REJECTED"));
        assertNull(LocketUploadStage.outcome("PUBLISHING"));
        assertNull(LocketUploadStage.outcome("RETRY_WAIT"));
    }
}
