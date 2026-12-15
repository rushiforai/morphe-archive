/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.sound;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Guards Android 8+ {@link NotificationChannel} tones against Zalo silently wiping or resetting
 * user-customized notification sounds back to {@code null} or stock defaults on app launch/update.
 */
public final class NotificationSoundGuard {
    private static final String TAG = "NotificationSoundGuard";

    private NotificationSoundGuard() { }

    /** Enabled by default (non-destructive protection preserving user-selected notification sounds). */
    public static boolean isEnabled(Context context) {
        return context == null || ZaxorPrefs.bool(context, ZaxorPrefs.GUARD_NOTIF_SOUND_RESET, true);
    }

    public static boolean isEnabled() {
        return isEnabled(ZaloEnv.appContext(Patch.CUSTOM_SOUNDS));
    }

    /**
     * Pure-JVM decision policy (unit-tested):
     * <ul>
     *   <li>Never interferes with intentionally silent/progress/foreground/zaxor internal channels.</li>
     *   <li>Only blocks overwriting with {@code null} or stock default notification URI when the
     *       channel genuinely holds a user-customized non-default sound ({@code existingHasCustomSound}).</li>
     *   <li>Always allows Zalo to mute/silence channels that only hold stock default or no custom
     *       sound so Zalo's native "Disable new message sound" toggle works cleanly (Issue #231).</li>
     * </ul>
     */
    public static boolean shouldBlockSoundOverwrite(boolean guardEnabled, String channelId,
            boolean existingHasCustomSound, boolean incomingIsNull, boolean incomingIsDefault) {
        if (!guardEnabled) return false;
        String lower = channelId == null ? "" : channelId.toLowerCase(Locale.ROOT);
        if (lower.startsWith("zaxor_")
                || lower.contains("silent")
                || lower.contains("foreground")
                || lower.contains("ongoing")
                || lower.contains("progress")
                || lower.contains("download")
                || lower.contains("upload")
                || lower.contains("sync")
                || lower.contains("offline_notification")) {
            return false;
        }
        return existingHasCustomSound && (incomingIsNull || incomingIsDefault);
    }

    private static boolean isDefaultNotificationUri(Uri uri) {
        if (uri == null) return false;
        Uri def = Settings.System.DEFAULT_NOTIFICATION_URI;
        return def != null && def.equals(uri);
    }

    private static boolean isCustomChannelSound(Uri uri) {
        return uri != null && !isDefaultNotificationUri(uri);
    }

    /** Replaces Zalo's {@code NotificationChannel.setSound(Uri, AudioAttributes)} bridge invocations. */
    public static void applyChannelSound(NotificationChannel channel, Uri sound, AudioAttributes attrs) {
        if (channel == null) return;
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            // Only protect genuinely custom non-default channel sounds; never block silencing a
            // newly created or stock-default channel when the user turned off sound in Zalo (#231).
            boolean existingHasCustomSound = isCustomChannelSound(channel.getSound());
            boolean incomingNull = sound == null;
            boolean incomingDefault = isDefaultNotificationUri(sound);
            if (shouldBlockSoundOverwrite(isEnabled(), channel.getId(),
                    existingHasCustomSound, incomingNull, incomingDefault)) {
                return;
            }
            channel.setSound(sound, attrs);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_SOUNDS, TAG, "applyChannelSound failed", failure);
        }
    }

    /** Replaces Zalo's {@code NotificationManager.createNotificationChannel(NotificationChannel)} bridge. */
    public static void createNotificationChannelGuarded(NotificationManager manager, NotificationChannel channel) {
        if (manager == null || channel == null) return;
        if (Build.VERSION.SDK_INT < 26) return;
        try {
            if (isEnabled()) {
                NotificationChannel existing = manager.getNotificationChannel(channel.getId());
                if (existing != null && isCustomChannelSound(existing.getSound())) {
                    Uri incoming = channel.getSound();
                    if (shouldBlockSoundOverwrite(true, channel.getId(),
                            true, incoming == null, isDefaultNotificationUri(incoming))) {
                        channel.setSound(existing.getSound(), existing.getAudioAttributes());
                    }
                }
            }
            manager.createNotificationChannel(channel);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CUSTOM_SOUNDS, TAG, "createNotificationChannelGuarded failed", failure);
        }
    }
}
