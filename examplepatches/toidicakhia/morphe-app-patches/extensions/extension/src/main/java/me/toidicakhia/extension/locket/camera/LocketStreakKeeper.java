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

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.io.FileOutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.friends.LocketUsernameLookup;
import me.toidicakhia.extension.locket.privacy.LocketPrivateUpload;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Sends one blank "Only me" photo on a day without a Locket, so the streak does not end.
 *
 * <p>It uses Locket's own upload queue with the "Only me" recipient of {@link LocketPrivateUpload},
 * and {@link #onUpload} refuses to queue the photo if it would reach anybody else. Runs while Locket
 * is open, at most once a day per account, without any message; a failure is tried again at the
 * next launch.
 */
@SuppressWarnings("unused")
public final class LocketStreakKeeper {

    private static final String TAG = "LocketStreakKeeper";
    /** Leaves the launch alone and lets the streak and the upload queue load first. */
    private static final long START_DELAY_MS = 3_000L;
    private static final int SIZE = 720;
    private static final String SENT = "sent";

    private static volatile Object repository;
    private static volatile Long streakDays;
    private static volatile LocalDate streakDate;
    private static volatile String blankId = "";
    private static volatile LocalDate attempted;
    private static boolean scheduled;

    private LocketStreakKeeper() {}

    /** Hook: the send view model constructor, once signed in. Its first argument is the repository. */
    public static void onReady(Object appRepository) {
        repository = appRepository;
        schedule();
    }

    /** Hook: MainActivity.onResume, for a process that lives on into the next day. */
    public static void onResume() {
        attempted = null;
        if (repository != null) schedule();
    }

    /** Hook: the streak Locket got from its server: number of days and the last day that counted. */
    public static void onStreak(long days, Object lastDay) {
        if (lastDay instanceof LocalDate) {
            streakDays = days;
            streakDate = (LocalDate) lastDay;
            Context context = LocketPreferences.getAppContext();
            if (context != null && streakDate.equals(LocalDate.now())) LocketStreakReminder.markLit(context);
            if (repository != null) schedule();
        }
    }

    /** Last streak count observed from the server, or 0 when it has not loaded yet. */
    public static long currentStreakDays() {
        Long days = streakDays;
        return days == null ? 0L : days;
    }

    private static synchronized void schedule() {
        if (scheduled || !LocketSettings.STREAK_KEEPER.isActive() || LocalDate.now().equals(attempted)) {
            return;
        }
        scheduled = true;
        new Handler(Looper.getMainLooper()).postDelayed(
                () -> new Thread(LocketStreakKeeper::run, "locket-streak-keeper").start(), START_DELAY_MS);
    }

    private static void run() {
        File draftDir = null;
        try {
            Context context = LocketPreferences.getAppContext();
            Object repo = repository;
            String uid = LocketUsernameLookup.signedInUid();
            LocalDate today = LocalDate.now();
            if (context == null || repo == null || uid == null || today.equals(attempted)
                    || !LocketSettings.STREAK_KEEPER.isActive()) {
                return;
            }
            String state = LocketSettings.STREAK_KEEPER_STATE.get();
            blankId = queuedId(state, uid, today);
            if (!isNeeded(state, uid, today, streakDays, streakDate)) {
                LocketLogger.d(TAG, "Nothing to do today (streak " + streakDays + ", last day " + streakDate + ")");
                return;
            }
            attempted = today;
            UUID draftId = UUID.randomUUID();
            blankId = draftId.toString();
            File drafts = new File(context.getFilesDir(), "drafts");
            draftDir = new File(drafts, blankId);
            Object draft = blankDraft(drafts, draftDir, draftId);
            save(blankId);
            send(repo, draft);
            LocketLogger.i(TAG, "Blank photo handed to the upload queue");
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Not sent; tried again at the next launch", error);
            save(null);
            LocketDraftReflect.deleteTreeQuietly(draftDir);
            attempted = null;
        } finally {
            synchronized (LocketStreakKeeper.class) {
                scheduled = false;
            }
        }
    }

    /**
     * State is "uid|day|sent" or "uid|day|id of the queued photo". With a known streak, only one that
     * would end today is kept; an ended or empty one is not started again.
     */
    static boolean isNeeded(String state, String uid, LocalDate today, Long days, LocalDate lastDay) {
        if (state != null && state.startsWith(uid + "|" + today + "|")) {
            return false;
        }
        return days != null && lastDay != null && days > 0 && lastDay.equals(today.minusDays(1));
    }

    static String queuedId(String state, String uid, LocalDate today) {
        String prefix = uid + "|" + today + "|";
        String id = state != null && state.startsWith(prefix) ? state.substring(prefix.length()) : "";
        return SENT.equals(id) ? "" : id;
    }

    private static Object blankDraft(File drafts, File draftDir, UUID draftId) throws Exception {
        if (!draftDir.mkdirs()) {
            throw new IllegalStateException("Could not create draft directory");
        }
        File image = new File(draftDir, "capture.pending.jpg");
        Bitmap bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
        try (FileOutputStream out = new FileOutputStream(image)) {
            bitmap.eraseColor(Color.BLACK);
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)) {
                throw new IllegalStateException("Could not write the blank photo");
            }
        } finally {
            bitmap.recycle();
        }
        Object store = Reflect.constructor(Reflect.loadClass("po4"), File.class).newInstance(drafts);
        Object draft = LocketDraftReflect.finalizeDraft(store, draftId, UUID.randomUUID(), image, null);
        if (draft == null) {
            throw new IllegalStateException("Draft finalization returned null");
        }
        return LocketDraftReflect.ensureDraftMetadata(draft, 0L, null, TAG);
    }

    /** What the repository's own send (Lrm;->c) starts, with "Only me" as the only recipient. */
    private static void send(Object repo, Object draft) throws Exception {
        Object selection = Reflect.constructor(Reflect.loadClass("r4e"), List.class, boolean.class, Reflect.loadClass("j67"), Integer.class)
                .newInstance(Collections.singletonList(LocketPrivateUpload.ONLY_ME), false, null, 0);
        ReflectConstructor constructor = Reflect.constructor(Reflect.loadClass("dm"), Reflect.loadClass("rm"), Reflect.loadClass("sb9"),
                Reflect.loadClass("qd2"), selection.getClass(), Reflect.loadClass("em3"));
        Object work = constructor.newInstance(repo, draft, null, selection, null);
        Object scope = LocketDraftReflect.readField(LocketDraftReflect.readField(repo, "b"), "b");
        Object io = Reflect.field(Reflect.loadClass("l34"), "c").get(null);
        ReflectMethod start = Reflect.method(Reflect.loadClass("kod"), "h", Reflect.loadClass("ep3"),
                Reflect.loadClass("kotlin.coroutines.CoroutineContext"), Reflect.loadClass("hp3"),
                Reflect.loadClass("kotlin.jvm.functions.Function2"), int.class);
        start.invoke(null, scope, io, null, work, 2);
    }

    /**
     * Hook at the end of the queued upload constructor (Ly3e;): a = draft id, g = capture time,
     * h = recipients, i = self only, j = sent to all, m = stage. Throwing here stops the send.
     */
    public static void onUpload(Object upload) {
        String id = null;
        List<?> recipients = null;
        boolean selfOnly = false;
        boolean toAll = true;
        String stage = "";
        long capturedAt = 0L;
        try {
            id = (String) LocketDraftReflect.readField(upload, "a");
            recipients = (List<?>) LocketDraftReflect.readField(upload, "h");
            selfOnly = (Boolean) LocketDraftReflect.readField(upload, "i");
            toAll = (Boolean) LocketDraftReflect.readField(upload, "j");
            stage = ((Enum<?>) LocketDraftReflect.readField(upload, "m")).name();
            capturedAt = (Long) LocketDraftReflect.readField(upload, "g");
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Upload could not be read", error);
        }
        boolean blank = !blankId.isEmpty() && (id == null || blankId.equals(id));
        if (blank && !isPrivate(recipients, selfOnly, toAll)) {
            throw new IllegalStateException("Streak keeper: the blank photo is not private, not sending it");
        }
        try {
            Boolean outcome = LocketUploadStage.outcome(stage);
            boolean published = Boolean.TRUE.equals(outcome);
            boolean today = LocalDate.now().equals(
                    Instant.ofEpochMilli(capturedAt).atZone(ZoneId.systemDefault()).toLocalDate());
            if (published && today) {
                Context context = LocketPreferences.getAppContext();
                if (context != null) LocketStreakReminder.markLit(context);
            }
            if (LocketSettings.STREAK_KEEPER.isActive() && (blank || (published && today))) {
                // An unknown outcome may have reached the server, so it is not sent a second time.
                boolean failed = Boolean.FALSE.equals(outcome) && !"OUTCOME_UNKNOWN".equals(stage);
                save(published ? SENT : failed ? null : id);
            }
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Upload stage unavailable", error);
        }
    }

    static boolean isPrivate(List<?> recipients, boolean selfOnly, boolean toAll) {
        return recipients != null && recipients.isEmpty() && selfOnly && !toAll;
    }

    private static void save(String result) {
        Context context = LocketPreferences.getAppContext();
        String uid = LocketUsernameLookup.signedInUid();
        if (context == null || uid == null) {
            return;
        }
        String prefix = uid + "|" + LocalDate.now() + "|";
        String current = LocketSettings.STREAK_KEEPER_STATE.get();
        String next = result == null ? "" : prefix + result;
        // Later stages of an older upload never undo today's "sent".
        if (!next.equals(current) && !(prefix + SENT).equals(current)) {
            LocketSettings.STREAK_KEEPER_STATE.set(context, next);
            LocketLogger.d(TAG, "Today: " + (result == null ? "failed" : SENT.equals(result) ? SENT : "queued"));
        }
    }

    /** The blank photo is not worth keeping in the phone's gallery. */
    public static boolean isBlankFile(File file) {
        return !blankId.isEmpty() && file.getPath().contains(blankId);
    }
}
