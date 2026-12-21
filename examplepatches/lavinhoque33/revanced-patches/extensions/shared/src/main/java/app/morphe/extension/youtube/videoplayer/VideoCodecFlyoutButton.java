/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.videoplayer;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.content.Context;
import android.widget.ListView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.shared.settings.preference.CustomDialogListPreference.ListPreferenceArrayAdapter;
import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.ui.SheetBottomDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.FlyoutUtils;
import app.morphe.extension.youtube.patches.videocodec.VideoCodec;
import app.morphe.extension.youtube.patches.videocodec.VideoCodecPatch;
import app.morphe.extension.youtube.patches.videocodec.VideoCodecPatch.OfferedCodecs;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PipDismissHelper;
import app.morphe.extension.youtube.shared.RootView;
import app.morphe.extension.youtube.shared.VideoInformation;

/**
 * Flyout menu item that opens the list of video codecs of the video that plays.
 */
@SuppressWarnings("unused")
public class VideoCodecFlyoutButton {

    private static final int DIALOG_ANIMATION_DURATION = ResourceUtils.getInteger("fade_duration_fast");

    /**
     * Share of the screen height the list may take up.
     */
    private static final int MAX_LIST_HEIGHT_PERCENT = 40;

    /**
     * Value of the entry that goes back to the codec the app picks.
     */
    private static final String AUTOMATIC_VALUE = "";

    /**
     * Adds a menu item to the player settings flyout menu.
     */
    public static int addFlyoutButton(Object flyoutPanel, int nextButtonIndex, boolean isTopFlyout) {
        if (Settings.VIDEO_CODEC_FLYOUT_BUTTON.get() && isTopFlyout && !RootView.isShortsActive()) {
            nextButtonIndex = FlyoutUtils.addFlyoutButton(
                    flyoutPanel,
                    ResourceUtils.getDrawable("morphe_ic_video_codec"),
                    str("morphe_video_codec_title"),
                    v -> {
                        FlyoutUtils.dismissFlyout();
                        showDialog(v.getContext());
                    },
                    nextButtonIndex
            );
        }
        return nextButtonIndex;
    }

    private static void showDialog(Context context) {
        try {
            String videoId = VideoInformation.getStartingOrPlayingVideoId();
            List<VideoCodec> codecs = getCodecsToOffer(videoId);
            if (videoId.isEmpty() || codecs.isEmpty()) {
                Utils.showToastShort(str("morphe_video_codec_unavailable_toast"));
                return;
            }

            VideoCodec overridden = VideoCodecPatch.getOverrideCodec(videoId);
            VideoCodec playing = VideoCodecPatch.getPlayingCodec(videoId);
            // The check mark is the codec that plays, which is not the chosen one if the player could not use it.
            VideoCodec marked = playing != null ? playing : overridden;

            SheetBottomDialog.SlideDialog dialog = createDialog(
                    context, videoId, codecs, marked, overridden, overridden != null);
            PipDismissHelper.dismissOnPip(dialog);
            dialog.show();
        } catch (Exception ex) {
            Logger.printException(() -> "showDialog failure", ex);
        }
    }

    /**
     * @return The codecs the video has that can be chosen, and the one that is chosen or plays.
     */
    private static List<VideoCodec> getCodecsToOffer(String videoId) {
        OfferedCodecs offered = VideoCodecPatch.getOffered(videoId);
        VideoCodec playing = VideoCodecPatch.getPlayingCodec(videoId);
        VideoCodec overridden = VideoCodecPatch.getOverrideCodec(videoId);

        List<VideoCodec> codecs = new ArrayList<>();
        for (VideoCodec codec : VideoCodec.values()) {
            boolean offeredByVideo = offered != null && offered.maxHeights().containsKey(codec);
            if ((offeredByVideo && VideoCodecPatch.isSelectable(codec)) || codec == playing || codec == overridden) {
                codecs.add(codec);
            }
        }
        return codecs;
    }

    private static SheetBottomDialog.SlideDialog createDialog(Context context, String videoId,
                                                              List<VideoCodec> codecs,
                                                              @Nullable VideoCodec marked,
                                                              @Nullable VideoCodec overridden,
                                                              boolean hasOverride) {
        SheetBottomDialog.DraggableLinearLayout mainLayout = SheetBottomDialog.createMainLayout(
                context, BaseThemeUtils.getDialogBackgroundColor());
        mainLayout.setPadding(Dim.dp16, 0, Dim.dp16, Dim.dp16);
        mainLayout.addView(SheetBottomDialog.createTitle(
                context, str("morphe_video_codec_title"), BaseThemeUtils.getAppForegroundColor()));

        ListView listView = new ListView(context) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(
                        Dim.getScreenHeight() * MAX_LIST_HEIGHT_PERCENT / 100, MeasureSpec.AT_MOST));
            }
        };
        listView.setDivider(null);
        listView.setAdapter(createAdapter(context, videoId, codecs, marked, hasOverride));
        mainLayout.addView(listView);

        SheetBottomDialog.SlideDialog dialog = SheetBottomDialog.createSlideDialog(
                context, mainLayout, DIALOG_ANIMATION_DURATION);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            try {
                ListPreferenceArrayAdapter adapter = (ListPreferenceArrayAdapter) parent.getAdapter();
                onEntrySelected(dialog, videoId, adapter.getEntryValue(position).toString(), marked, overridden);
            } catch (Exception ex) {
                Logger.printException(() -> "Video codec selection failure", ex);
            }
        });

        return dialog;
    }

    private static ListPreferenceArrayAdapter createAdapter(Context context, String videoId,
                                                            List<VideoCodec> codecs,
                                                            @Nullable VideoCodec marked,
                                                            boolean hasOverride) {
        OfferedCodecs offered = VideoCodecPatch.getOffered(videoId);

        List<CharSequence> entries = new ArrayList<>();
        List<CharSequence> values = new ArrayList<>();
        if (hasOverride) {
            entries.add(str("morphe_video_codec_entry_automatic"));
            values.add(AUTOMATIC_VALUE);
        }
        for (VideoCodec codec : codecs) {
            entries.add(getEntryText(codec, offered));
            values.add(codec.key);
        }

        return new ListPreferenceArrayAdapter(context,
                CustomDialogListPreference.LAYOUT_REVANCED_CUSTOM_LIST_ITEM_CHECKED,
                entries.toArray(new CharSequence[0]),
                values.toArray(new CharSequence[0]),
                marked == null ? "" : marked.key);
    }

    private static String getEntryText(VideoCodec codec, @Nullable OfferedCodecs offered) {
        String name = str("morphe_video_codec_entry_" + codec.key);
        Integer maxHeight = offered == null ? null : offered.maxHeights().get(codec);
        return maxHeight == null || maxHeight <= 0
                ? name
                : str("morphe_video_codec_entry_with_height", name, maxHeight);
    }

    private static void onEntrySelected(SheetBottomDialog.SlideDialog dialog, String videoId, String value,
                                        @Nullable VideoCodec playing, @Nullable VideoCodec overridden) {
        VideoCodec chosen = VideoCodec.fromKey(value);
        // Nothing to reload when the video already uses the codec, by choice or by default.
        if (chosen != null && (overridden != null ? chosen == overridden : chosen == playing)) {
            dialog.dismiss();
            return;
        }

        if (chosen == null) {
            VideoCodecPatch.clearOverride();
        } else {
            VideoCodecPatch.setOverride(videoId, chosen, VideoInformation.getVideoTimeInSeconds());
        }
        Logger.printDebug(() -> "Reloading " + videoId + " with video codec " + chosen);

        VideoEffectFlyoutButton.reloadVideo(dialog);
    }

    /**
     * Called when the codec that was chosen did not play. The video is loaded again, without the choice,
     * from where it was.
     */
    public static void onChoiceFailed(VideoCodec codec, long positionSeconds) {
        Utils.showToastLong(str("morphe_video_codec_failed_toast", str("morphe_video_codec_entry_" + codec.key)));
        VideoEffectFlyoutButton.reloadVideo(null, positionSeconds);
    }
}
