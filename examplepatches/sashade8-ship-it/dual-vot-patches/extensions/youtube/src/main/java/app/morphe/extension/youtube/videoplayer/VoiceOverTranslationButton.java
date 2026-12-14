/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.videoplayer;

import android.view.View;
import android.widget.ImageView;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.youtube.patches.voiceovertranslation.VOTBottomSheet;
import app.morphe.extension.youtube.patches.voiceovertranslation.VoiceOverTranslationCoordinator;
import app.morphe.extension.youtube.settings.Settings;

@SuppressWarnings("unused")
public final class VoiceOverTranslationButton {

    private static final Runnable STATE_REFRESH_CALLBACK =
            VoiceOverTranslationButton::refreshActivatedState;

    private static WeakReference<ImageView> overlayButtonRef = new WeakReference<>(null);

    /** Injection point. */
    public static void initializeButton(View controlsView) {
        try {
            if (!Settings.VOT_ENABLED.get()) return;

            VoiceOverTranslationCoordinator.addOnStateChangeCallback(STATE_REFRESH_CALLBACK);

            ImageView button = PlayerOverlayButton.addButton(
                    controlsView,
                    PlayerButton.VOICE_OVER_TRANSLATION,
                    PlayerIcons.name("morphe_yt_vot"),
                    view -> {
                        VoiceOverTranslationCoordinator.toggleOfficial();
                        refreshActivatedState();
                    },
                    view -> {
                        VOTBottomSheet.show(view.getContext());
                        return true;
                    });
            overlayButtonRef = new WeakReference<>(button);
            if (button != null) {
                button.setContentDescription(ResourceUtils.getString("morphe_vot_screen_title"));
                PlayerOverlayButton.setToggleAccessibilityDelegate(button, VoiceOverTranslationCoordinator::isOfficialActive);
            }
            refreshActivatedState();
        } catch (Exception ex) {
            Logger.printException(() -> "initializeButton failure", ex);
        }
    }

    private static void refreshActivatedState() {
        Utils.verifyOnMainThread();
        try {
            final int alpha = VoiceOverTranslationCoordinator.isOfficialActive() ? 255 : 128;
            ImageView overlay = overlayButtonRef.get();
            if (overlay != null) {
                overlay.setImageAlpha(alpha);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "refreshActivatedState failure", ex);
        }
    }
}
