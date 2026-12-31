/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.app.KeyguardManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.SystemClock;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Keeps voice and round video messages quiet while the phone is locked. Every way Telegram plays
 * one goes through its player's one play method: a tap in a chat, the play and skip buttons in the
 * notification and on the lock screen, a headset or car button, and the next message of a queue.
 * With the switch on and the lock screen showing, that method plays no voice or round video message
 * it isn't already playing, so nothing starts, resumes or skips to another one until you unlock.
 *
 * <p>What's already playing when the phone locks keeps playing: Telegram asks the same method again
 * for the message it's playing, for instance once the rest of its file has downloaded, and that
 * goes through. It ends where it ends, and the next one in a queue waits for an unlock. Pausing
 * still works from anywhere. Music, ordinary videos and calls never reach the check.
 *
 * <p>A refusal says why in a toast, but a toast from an app behind the lock screen is drawn under
 * it. So the same words also go in a silent notification, which the lock screen does show, and it
 * goes away as soon as the phone is unlocked.
 */
public final class LockedVoice {
    private LockedVoice() {}

    /** How long one refusal's toast covers the ones after it, so a queue or a held button shows one. */
    static final long QUIET_MILLIS = 3000L;

    /** Whether the lock screen is showing. Tests swap in their own. */
    static volatile BooleanSupplier locked = LockedVoice::keyguardLocked;

    /** Whether a message is a voice or round video message. Tests swap in their own, since only a patched app has the real one. */
    static volatile Predicate<Object> voice = LockedVoice::voiceOrRound;

    /** Says why nothing played, with nothing from the message in it. Tests swap in their own. */
    static volatile Runnable feedback = LockedVoice::tell;

    private static volatile long lastTold = Long.MIN_VALUE;

    /** The lock screen note's channel, named after the switch that makes it. */
    static final String CHANNEL = "hushtelegram_locked_voice";
    static final int NOTIFICATION_ID = 0x4854_4c56;
    /** How long the note stays at most, for an unlock Android never announces. */
    static final long NOTE_MILLIS = 10 * 60_000L;

    /** Listens for the unlock that takes the note away, while there's a note. */
    private static final AtomicReference<BroadcastReceiver> unlockWatch = new AtomicReference<>();

    /**
     * At the start of Telegram's play method, before it looks at anything.
     *
     * @param message the message Telegram is asked to play, or null
     * @param playing the message Telegram's player holds, or null
     * @param paused  whether Telegram's player is paused
     * @return true to refuse: the method answers false and plays nothing
     */
    public static boolean refuse(Object message, Object playing, boolean paused) {
        // Telegram answers false for no message itself.
        if (message == null || !on()) return false;
        // The message already playing: Telegram carries on with it, or restarts it once it has downloaded.
        if (message == playing && !paused) return false;
        try {
            if (!voice.test(message) || !locked.getAsBoolean()) return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.VOICE_ONE_AT_A_TIME, "locked phone check", failure);
            return false;
        }
        HookStatus.counted(FamilyNames.VOICE_ONE_AT_A_TIME, "voice kept quiet while locked");
        try {
            feedback.run();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.VOICE_ONE_AT_A_TIME, "locked phone toast", failure);
        }
        return true;
    }

    private static boolean on() {
        HookStatus.invoked(FamilyNames.VOICE_ONE_AT_A_TIME);
        try {
            return Utils.settingsReady() && Settings.LOCKED_VOICE_GUARD.get();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.VOICE_ONE_AT_A_TIME, "locked phone switch read", failure);
            return false;
        }
    }

    /** Whether Android's lock screen is showing. Without a context to ask, it says no. */
    static boolean keyguardLocked() {
        Context context = Utils.getContext();
        if (context == null) return false;
        KeyguardManager keyguard = (KeyguardManager) context.getSystemService(Context.KEYGUARD_SERVICE);
        return keyguard != null && keyguard.isKeyguardLocked();
    }

    /** One short toast and one lock screen note for a burst of refusals. */
    private static void tell() {
        long now = SystemClock.elapsedRealtime();
        long last = lastTold;
        if (last != Long.MIN_VALUE && now - last < QUIET_MILLIS) return;
        lastTold = now;
        Utils.showToastShort(L10n.t("Unlock your phone to play voice and video messages."));
        showNote();
    }

    /**
     * The toast's words where a locked phone shows them: a notification with no sound or vibration,
     * its text shown on the lock screen even when Android hides what other notifications say, gone
     * on unlock. A phone where Telegram may not post notifications gets the toast alone.
     */
    static void showNote() {
        Context context = Utils.getContext();
        if (context == null) return;
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager == null) return;
            String title = L10n.t("Keep voice messages quiet while locked");
            if (manager.getNotificationChannel(CHANNEL) == null) {
                // Default importance, since a silent channel's notifications may be left off the lock screen.
                NotificationChannel created = new NotificationChannel(CHANNEL, title, NotificationManager.IMPORTANCE_DEFAULT);
                created.setSound(null, null);
                created.enableVibration(false);
                created.setShowBadge(false);
                created.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
                manager.createNotificationChannel(created);
            }
            watchUnlock(context);
            int icon = 0;
            try {
                icon = context.getResources().getIdentifier("notification", "drawable", context.getPackageName());
            } catch (RuntimeException unreadable) {
                icon = 0;
            }
            String text = L10n.t("Unlock your phone to play voice and video messages.");
            Notification note = new Notification.Builder(context, CHANNEL)
                    .setSmallIcon(icon != 0 ? icon : android.R.drawable.ic_lock_lock)
                    .setContentTitle(title)
                    .setContentText(text)
                    .setStyle(new Notification.BigTextStyle().bigText(text))
                    .setVisibility(Notification.VISIBILITY_PUBLIC)
                    .setCategory(Notification.CATEGORY_STATUS)
                    .setOnlyAlertOnce(true)
                    .setAutoCancel(true)
                    .setLocalOnly(true)
                    .setTimeoutAfter(NOTE_MILLIS)
                    .build();
            manager.notify(NOTIFICATION_ID, note);
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.VOICE_ONE_AT_A_TIME, "locked phone note", failure);
        }
    }

    /** Takes the note away at the next unlock, then stops listening. */
    private static void watchUnlock(Context context) {
        if (unlockWatch.get() != null) return;
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override public void onReceive(Context received, Intent intent) {
                clearNote();
            }
        };
        if (!unlockWatch.compareAndSet(null, receiver)) return;
        IntentFilter filter = new IntentFilter(Intent.ACTION_USER_PRESENT);
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                // Exported on purpose: SystemUI sends USER_PRESENT under its own uid, and Android drops it for a
                // receiver marked not exported. It's a protected broadcast, so no app can fake an unlock.
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                context.registerReceiver(receiver, filter);
            }
        } catch (RuntimeException failure) {
            unlockWatch.compareAndSet(receiver, null);
            throw failure;
        }
    }

    /** Takes the lock screen note away and stops listening for the unlock. */
    static void clearNote() {
        BroadcastReceiver receiver = unlockWatch.getAndSet(null);
        Context context = Utils.getContext();
        if (context == null) return;
        try {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.cancel(NOTIFICATION_ID);
            if (receiver != null) context.unregisterReceiver(receiver);
        } catch (RuntimeException failure) {
            HookStatus.threw(FamilyNames.VOICE_ONE_AT_A_TIME, "locked phone note clear", failure);
        }
    }

    /** Lets a test start from no toast at all. */
    static void forgetToast() {
        lastTold = Long.MIN_VALUE;
    }

    /** Whether a message is a voice or round video message. The patch writes this from Telegram's own checks. */
    public static boolean voiceOrRound(Object message) {
        return false;
    }
}
