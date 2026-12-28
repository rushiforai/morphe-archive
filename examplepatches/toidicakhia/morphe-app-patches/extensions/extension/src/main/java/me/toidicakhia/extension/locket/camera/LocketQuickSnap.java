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
package me.toidicakhia.extension.locket.camera;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Quick snap: the shutter sends the photo at once and only a short message shows.
 *
 * <p>The camera screen draws from the capture state ({@code Lum2;}). While a shutter photo is being
 * sent, the screen is given a copy without the photo, so the review page, its caption keyboard and
 * the send animation never open. The real state is used to call the stock Send action.
 *
 * <p>The page around the camera learns about a new draft from that same state, and it only loads the
 * recipients while it holds one. Send ignores taps until they are loaded, so the draft is handed to
 * the page here. If sending does not work in time, the copy is dropped and the normal review page
 * opens with the photo intact.
 */
@SuppressWarnings("unused")
public final class LocketQuickSnap {

    interface Scheduler {
        void post(Runnable task, long delayMs);
    }

    interface Messenger {
        void show(String stringId);
    }

    /** Number of the Send lambda among those sharing the class {@code Lig;}. */
    static final byte SEND_KIND = 4;
    /** Number of the effect that reports the draft among those sharing the class {@code Li6;}. */
    static final byte DRAFT_REPORT_KIND = 17;
    static final long RETRY_MS = 200L;
    /** The recipients start loading with the draft, and Send ignores taps until they are there. */
    static final int MAX_ATTEMPTS = 75;
    /** Used instead while Locket is still busy with the photo it accepted. */
    static final int MAX_ATTEMPTS_BUSY = 300;

    private static final String TAG = "LocketQuickSnap";
    private static final String FIELDS = "abcdefghijklmnopqr";

    private static volatile WeakReference<Activity> hostActivity = new WeakReference<>(null);
    private static volatile WeakReference<Object> sendReactor = new WeakReference<>(null);
    private static volatile WeakReference<Object> draftReporter = new WeakReference<>(null);
    private static volatile Scheduler scheduler = LocketQuickSnap::postOnMain;
    private static volatile Messenger messenger = LocketQuickSnap::toast;

    // Composition and the scheduled tasks both run on the main thread.
    private static UUID session;
    private static UUID givenUp;
    private static Object latest;
    private static Object maskedFrom;
    private static Object masked;
    private static int attempts;
    private static boolean draftReported;
    private static String problem;
    private static boolean sending;
    private static boolean finishing;
    private static boolean invoking;

    private LocketQuickSnap() {}

    public static void setHostActivity(Activity activity) {
        hostActivity = new WeakReference<>(activity);
    }

    /** Hook on the {@code Lig;} constructor: (this, capture state, send action, capture model, user, pending flag). */
    public static void captureSendReactor(Object thiz, Object arg1, Object arg2, Object arg3, Object arg4,
            Object arg5, byte kind) {
        if (kind == SEND_KIND && thiz != null && !invoking) {
            sendReactor = new WeakReference<>(thiz);
        }
    }

    /**
     * Hook on the {@code Li6;} constructor: (report, capture state, continuation, kind). The report
     * takes the draft, or null, and stores it in the page around the camera.
     */
    public static void captureDraftReporter(Object report, Object state, Object continuation, byte kind) {
        if (kind == DRAFT_REPORT_KIND && report != null) {
            draftReporter = new WeakReference<>(report);
        }
    }

    /** Hook on the camera screen: returns the capture state it should draw. */
    public static Object uiState(Object state) {
        try {
            return next(state);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Quick snap unavailable", error);
            leave(state);
            return state;
        }
    }

    private static Object next(Object state) throws ReflectiveOperationException {
        if (state == null || !LocketSettings.QUICK_SNAP.isActive()) {
            leave(state);
            return state;
        }
        LocketComposeBridge.observeCameraTick();
        Object id = read(state, "k");
        // Only the shutter's photo capture carries an id. Imports, restored drafts and videos do not.
        if (!(id instanceof UUID) || !"NONE".equals(String.valueOf(read(state, "p")))) {
            if (session != null && Boolean.TRUE.equals(read(state, "e"))) {
                LocketLogger.w(TAG, "Locket could not take the photo");
                messenger.show("locket.quick_snap_failed");
            }
            leave(state);
            return state;
        }
        if (id.equals(givenUp)) {
            return state;
        }
        if (!id.equals(session)) {
            leave(state);
            session = (UUID) id;
        }
        latest = state;
        if (Boolean.TRUE.equals(read(state, "b"))) {
            if (!finishing) {
                finishing = true;
                scheduler.post(() -> finish((UUID) id), 0L);
            }
        } else if (read(state, "d") != null && !sending) {
            sending = true;
            scheduler.post(() -> send((UUID) id), 0L);
        }
        if (maskedFrom != state) {
            masked = withoutPhoto(state);
            maskedFrom = state;
        }
        return masked;
    }

    private static void send(UUID id) {
        if (!id.equals(session) || finishing) {
            return;
        }
        if (!LocketSettings.QUICK_SNAP.isActive()) {
            giveUp(id, "turned off while sending");
            return;
        }
        if (attempts >= MAX_ATTEMPTS && (attempts >= MAX_ATTEMPTS_BUSY || !isBusySending())) {
            giveUp(id, "no answer after " + attempts + " tries, " + problem);
            return;
        }
        try {
            if (attempts++ == 0) {
                messenger.show("locket.quick_snap_uploading");
                watchUpload();
            }
            if (!draftReported) {
                // Send is tried on the next round, once the page has reset itself for this draft.
                draftReported = reportDraft(read(latest, "d"));
                problem = draftReported ? "the page has just received the photo" : "draft report not captured";
            } else {
                // Repeating is safe: Send ignores a draft that is being sent or was sent already.
                problem = invokeSend();
            }
        } catch (Throwable error) {
            Throwable cause = error instanceof InvocationTargetException && error.getCause() != null
                    ? error.getCause() : error;
            LocketLogger.w(TAG, "Send action failed", cause);
            giveUp(id, "exception " + cause.getClass().getName());
            return;
        }
        scheduler.post(() -> send(id), RETRY_MS);
    }

    /** Hands the draft to the page around the camera, as the stock effect does. False if not captured yet. */
    private static boolean reportDraft(Object draft) throws ReflectiveOperationException {
        Object report = draftReporter.get();
        if (report == null) {
            return false;
        }
        Method invoke = report.getClass().getMethod("invoke", Object.class);
        invoke.setAccessible(true);
        invoke.invoke(report, draft);
        return true;
    }

    /** The screen never saw this draft, so the stock effect will not tell the page that it is gone. */
    private static void withdrawDraft() {
        if (!draftReported) {
            return;
        }
        draftReported = false;
        try {
            if (!reportDraft(null)) {
                LocketLogger.w(TAG, "Could not clear the sent photo, draft report not captured");
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            LocketLogger.w(TAG, "Could not clear the sent photo", error);
        }
    }

    private static void watchUpload() throws ReflectiveOperationException {
        Object draftId = read(read(latest, "d"), "a");
        if (draftId instanceof UUID) {
            LocketUploadStage.watch((UUID) draftId, published -> scheduler.post(() -> messenger.show(
                    published ? "locket.quick_snap_sent" : "locket.quick_snap_not_sent"), 0L));
        }
    }

    /**
     * Builds the stock Send lambda again, this time around the real capture state, and runs it.
     *
     * @return what may keep Send from doing anything, for the log
     */
    private static String invokeSend() throws Exception {
        Object stock = sendReactor.get();
        if (stock == null) {
            return "Send button not captured";
        }
        Object action = read(stock, "c");
        if (action == null) {
            return "Send action missing";
        }
        String before = describeRecipients(action);
        for (Constructor<?> constructor : stock.getClass().getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != 6 || types[0] != Object.class || types[5] != byte.class) {
                continue;
            }
            constructor.setAccessible(true);
            invoking = true;
            try {
                Object send = constructor.newInstance(latest, read(stock, "c"), read(stock, "d"),
                        read(stock, "e"), read(stock, "f"), SEND_KIND);
                LocketDraftReflect.invokeFunction0(send);
            } finally {
                invoking = false;
            }
            return before;
        }
        throw new NoSuchMethodException("Send lambda constructor");
    }

    /** Recipient state ({@code La5e;}) behind the Send action ({@code Lv17;}), or null before it is set up. */
    private static Object recipients(Object action) throws ReflectiveOperationException {
        Object sender = read(action, "c");
        if (sender == null) {
            return null;
        }
        Object flow = read(read(sender, "j"), "a");
        Method getValue = flow.getClass().getMethod("getValue");
        getValue.setAccessible(true);
        return getValue.invoke(flow);
    }

    /** Only flags and a count: names and captions must not reach the log. */
    private static String describeRecipients(Object action) {
        try {
            Object state = recipients(action);
            if (state == null) {
                return "recipients not set up";
            }
            Object all = read(state, "a");
            return "recipients loading=" + read(state, "d") + " failed=" + read(state, "g")
                    + " busy=" + read(state, "h") + " count=" + (all instanceof List ? ((List<?>) all).size() : -1);
        } catch (ReflectiveOperationException | RuntimeException error) {
            return "recipients unreadable (" + error.getClass().getSimpleName() + ")";
        }
    }

    private static boolean isBusySending() {
        try {
            Object stock = sendReactor.get();
            Object action = stock == null ? null : read(stock, "c");
            Object state = action == null ? null : recipients(action);
            return state != null && Boolean.TRUE.equals(read(state, "h"));
        } catch (ReflectiveOperationException | RuntimeException error) {
            return false;
        }
    }

    /** Puts the camera back in its idle state, as the stock screen does when its animation ends. */
    private static void finish(UUID id) {
        if (!id.equals(session)) {
            return;
        }
        try {
            Object stock = sendReactor.get();
            Object model = stock == null ? null : read(stock, "d");
            if (model == null) {
                throw new IllegalStateException("Capture model unavailable");
            }
            Object reset = model.getClass().getMethod("h", boolean.class, boolean.class).invoke(model, true, false);
            if (!Boolean.TRUE.equals(reset)) {
                throw new IllegalStateException("Capture state was not reset");
            }
            withdrawDraft();
            model.getClass().getMethod("j").invoke(model);
        } catch (Throwable error) {
            // The photo is on its way. Showing the real state lets the stock screen close itself.
            LocketLogger.w(TAG, "Could not return to the camera", error);
            givenUp = id;
            LocketComposeBridge.notifyCameraChanged();
        }
    }

    private static void giveUp(UUID id, String reason) {
        LocketLogger.w(TAG, "Gave up, opening the review page: " + reason);
        try {
            LocketUploadStage.forget((UUID) read(read(latest, "d"), "a"));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Nothing was watched.
        }
        reset();
        givenUp = id;
        messenger.show("locket.quick_snap_failed");
        LocketComposeBridge.notifyCameraChanged();
    }

    /** Ends the session. The real state is drawn next, and only a draft in it reaches the page by itself. */
    private static void leave(Object state) {
        boolean draftGone;
        try {
            draftGone = state == null || read(state, "d") == null;
        } catch (ReflectiveOperationException error) {
            draftGone = true;
        }
        if (draftReported && draftGone) {
            // Runs in composition, where the page must not be changed.
            scheduler.post(() -> {
                if (session == null) {
                    draftReported = true;
                    withdrawDraft();
                }
            }, 0L);
        }
        reset();
    }

    private static void reset() {
        session = null;
        latest = null;
        maskedFrom = null;
        masked = null;
        attempts = 0;
        draftReported = false;
        problem = null;
        sending = false;
        finishing = false;
    }

    /**
     * Copy of the capture state for the screen: busy, so the shutter stays off, and without the sent
     * flag (b), the return animation (c), the draft (d), the previews (l, m) and early review (n).
     */
    static Object withoutPhoto(Object state) throws ReflectiveOperationException {
        for (Constructor<?> constructor : state.getClass().getDeclaredConstructors()) {
            Class<?>[] types = constructor.getParameterTypes();
            if (types.length != FIELDS.length()) {
                continue;
            }
            Object[] values = new Object[types.length];
            for (int i = 0; i < values.length; i++) {
                values[i] = read(state, FIELDS.substring(i, i + 1));
            }
            values[0] = true;
            values[1] = false;
            values[2] = types[2].getEnumConstants()[0];
            values[3] = null;
            values[11] = null;
            values[12] = null;
            values[13] = false;
            constructor.setAccessible(true);
            return constructor.newInstance(values);
        }
        throw new NoSuchMethodException("Capture state constructor");
    }

    private static Object read(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void postOnMain(Runnable task, long delayMs) {
        new Handler(Looper.getMainLooper()).postDelayed(task, delayMs);
    }

    private static void toast(String stringId) {
        Activity activity = hostActivity.get();
        if (activity != null) {
            LocketUiKit.toast(activity.getApplicationContext(), LocketStrings.t(stringId));
        }
    }

    static void setForTest(Scheduler testScheduler, Messenger testMessenger) {
        scheduler = testScheduler;
        messenger = testMessenger;
    }

    public static void resetForTest() {
        reset();
        givenUp = null;
        invoking = false;
        hostActivity = new WeakReference<>(null);
        sendReactor = new WeakReference<>(null);
        draftReporter = new WeakReference<>(null);
        scheduler = LocketQuickSnap::postOnMain;
        messenger = LocketQuickSnap::toast;
        LocketUploadStage.resetForTest();
    }
}
