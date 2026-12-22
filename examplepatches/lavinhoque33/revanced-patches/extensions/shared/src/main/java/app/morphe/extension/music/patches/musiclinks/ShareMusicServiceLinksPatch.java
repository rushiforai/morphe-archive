/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6548
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.musiclinks;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.ActivityOptions;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.service.chooser.ChooserAction;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Adds a button to the system share sheet of songs that copies the link of the song on another
 * music service, picked in {@link ShareMusicServiceLinkActivity}.
 */
@SuppressWarnings("unused")
public final class ShareMusicServiceLinksPatch {

    private static final String LINK_ICON = "yt_outline_link_vd_theme_24";

    private ShareMusicServiceLinksPatch() {
    }

    /**
     * Injection point.
     *
     * @param chooser System share sheet that the app opens.
     */
    @SuppressWarnings("deprecation")
    public static void addShareButton(Intent chooser) {
        try {
            Intent send = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
            String videoId = send == null ? null
                    : MusicServiceLinks.findVideoId(send.getCharSequenceExtra(Intent.EXTRA_TEXT));
            if (videoId == null) return;

            Context context = Utils.getContext();
            Intent picker = ShareMusicServiceLinkActivity.createIntent(context, videoId);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                chooser.putExtra(Intent.EXTRA_CHOOSER_CUSTOM_ACTIONS, new ChooserAction[]{
                        new ChooserAction.Builder(
                                linkIcon(context),
                                str("morphe_music_share_music_service_link_share_button"),
                                createPickerIntent(context, picker)
                        ).build()
                });
            } else {
                // Older share sheets have no buttons of their own.
                chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{picker});
            }
        } catch (Exception ex) {
            Logger.printException(() -> "addShareButton failure", ex);
        }
    }

    /**
     * The share sheet opens the picker while the app is in the background.
     */
    private static PendingIntent createPickerIntent(Context context, Intent picker) {
        Bundle options = ActivityOptions.makeBasic()
                .setPendingIntentCreatorBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
                .toBundle();

        // Not updated, as the options of an existing one would not change.
        return PendingIntent.getActivity(context, 0, picker,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_CANCEL_CURRENT, options);
    }

    /**
     * @return The link icon of the app, or the icon of the app if this version has no link icon.
     */
    private static Icon linkIcon(Context context) {
        final int linkIcon = ResourceUtils.getDrawableIdentifier(LINK_ICON);

        return Icon.createWithResource(context, linkIcon != 0 ? linkIcon : context.getApplicationInfo().icon);
    }
}
