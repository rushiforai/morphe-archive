/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavinhoque33, 2026-10-24
 * Modified by lavinhoque33, 2026-12-05
 */

package app.morphe.extension.youtube.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Objects;

import app.morphe.extension.shared.utils.Utils;

/**
 * Opens videos in the player of the running activity, used by the Premium-style queue.
 */
@SuppressWarnings("unused")
public final class LoadVideoPatch {

    /**
     * Interface to use obfuscated methods.
     */
    public interface PlayerInterface {
        // Method is added during patching.
        Parcelable patch_getIntentParcelable(Intent intent);
    }

    private static final String INTERNAL_MAIN_ACTIVITY =
            "com.google.android.apps.youtube.app.watchwhile.InternalMainActivity";

    private static WeakReference<PlayerInterface> playerInterfaceRef = new WeakReference<>(null);

    /**
     * Injection point.
     */
    public static void initialize(@NonNull PlayerInterface playerInterfaceInit) {
        playerInterfaceRef = new WeakReference<>(Objects.requireNonNull(playerInterfaceInit));
    }

    public static boolean isPlayerInterfaceAvailable() {
        return playerInterfaceRef.get() != null;
    }

    /**
     * Opens a video based on hardcoded parameters found in an obfuscated class.
     * It is generally faster than the solution that uses 'Intent.FLAG_ACTIVITY_NEW_TASK'.
     */
    public static void openVideoIntentWithInternalContext(String videoIdWithParams) {
        PlayerInterface playerInterface = playerInterfaceRef.get();
        Activity activity = Utils.getActivity();
        if (playerInterface == null || activity == null) {
            Utils.showToastShort(str("revanced_dismiss_player_not_available_toast"));
            return;
        }

        activity.startActivity(createWatchIntent(activity, playerInterface, videoIdWithParams));
    }

    /**
     * Creates the watch request of a video, which the player plays when it is handed to it. It needs no activity.
     *
     * @return The request, or null if the player interface is not available or the video is not valid.
     */
    @Nullable
    public static Parcelable createWatchRequest(String videoIdWithParams) {
        PlayerInterface playerInterface = playerInterfaceRef.get();
        if (playerInterface == null) {
            return null;
        }

        Intent intent = new Intent();
        putInventoryIdentifier(intent, videoIdWithParams);

        return playerInterface.patch_getIntentParcelable(intent);
    }

    private static Intent createWatchIntent(@Nullable Activity activity,
                                            PlayerInterface playerInterface,
                                            String videoIdWithParams) {
        // No video id is needed to put inside the Intent initialization.
        Intent intent = new Intent();
        intent.setComponent(new ComponentName(Objects.requireNonNull(activity), INTERNAL_MAIN_ACTIVITY));
        // NEW_TASK intent is not needed by this code.
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

        // Always put 'inventory_identifier' before 'watch', to ensure the patch works correctly.
        putInventoryIdentifier(intent, videoIdWithParams);

        // Get the needed Parcelable object from a static method,
        // which reads inventory_identifier inside the currently built Intent.
        intent.putExtra("watch", playerInterface.patch_getIntentParcelable(intent));

        return intent;
    }

    private static void putInventoryIdentifier(Intent intent, String videoIdWithParams) {
        intent.putExtra(
                "android.intent.extra.inventory_identifier",
                new String[]{"vnd.youtube://" + videoIdWithParams}
        );
    }
}
