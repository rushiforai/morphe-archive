/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6548
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.musiclinks;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Pair;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import app.morphe.extension.music.patches.musiclinks.MusicServiceLinks.Service;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Opened by the button of the system share sheet. Asks for the music service to copy the link of,
 * without a layout of its own, and closes with the dialog.
 */
@SuppressWarnings("unused")
public final class ShareMusicServiceLinkActivity extends Activity {

    private static final String EXTRA_VIDEO_ID = "morphe_video_id";

    @Nullable
    private Dialog dialog;

    static Intent createIntent(Context context, String videoId) {
        return new Intent(context, ShareMusicServiceLinkActivity.class).putExtra(EXTRA_VIDEO_ID, videoId);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String videoId = getIntent().getStringExtra(EXTRA_VIDEO_ID);
        if (videoId == null) {
            finish();
            return;
        }

        // The only button of the dialog itself closes it.
        Pair<Dialog, LinearLayout> ui = CustomDialog.create(
                this,
                str("morphe_music_share_music_service_link_title"),
                null,
                null,
                getString(android.R.string.cancel),
                () -> { },
                null,
                null,
                null,
                false);
        dialog = ui.first;

        for (Service service : Service.values()) {
            addServiceButton(ui, service, videoId);
        }

        dialog.setOnDismissListener(d -> finish());
        dialog.show();
    }

    /**
     * Adds the button of a service above the button row of the dialog.
     */
    private void addServiceButton(Pair<Dialog, LinearLayout> ui, Service service, String videoId) {
        Button button = CustomDialog.createButton(this, ui.first, service.displayName,
                () -> copyLink(service, videoId), false, true);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Dim.dp36);
        params.bottomMargin = Dim.dp8;

        ui.second.addView(button, ui.second.getChildCount() - 1, params);
    }

    @Override
    protected void onDestroy() {
        // Still open if the activity is recreated, such as when the screen rotates. The listener is
        // removed first, as it would also finish the new activity.
        if (dialog != null) {
            dialog.setOnDismissListener(null);
            dialog.dismiss();
        }

        super.onDestroy();
    }

    private static void copyLink(Service service, String videoId) {
        Utils.runOnBackgroundThread(() -> {
            String link = null;
            try {
                link = MusicServiceLinks.findLink(service, videoId);
            } catch (Exception ex) {
                Logger.printInfo(() -> "Could not find the " + service.displayName + " link of: " + videoId, ex);
            }

            String finalLink = link;
            Utils.runOnMainThread(() -> {
                if (finalLink == null) {
                    Utils.showToastShort(
                            str("morphe_music_share_music_service_link_not_found", service.displayName));
                    return;
                }

                Logger.printDebug(() -> "Copied " + finalLink);
                Utils.setClipboard(finalLink);
                Utils.showToastShort(str("morphe_music_share_music_service_link_copied", service.displayName));
            });
        });
    }
}
