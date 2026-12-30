/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
*/


package app.morphe.extension.instagram.patches.story;

import static app.morphe.extension.instagram.utils.IgStr.str;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.entity.MediaData;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.instagram.patches.download.DownloadUtils;
import app.morphe.extension.crimera.ObjectBrowser;

import com.instagram.common.session.UserSession;
import instagram.features.stories.fragment.ReelViewerFragment;

public class StoryButton {
    private static boolean VIEW_STORY_MENTIONS;
    private static boolean ENABLE_DOWNLOAD;
    private static boolean DEBUG;

    static{
        VIEW_STORY_MENTIONS = Pref.viewStoryMentions() && SettingsStatus.viewStoryMentions;
        ENABLE_DOWNLOAD = Pref.enableDownload() && SettingsStatus.downloadMedia;
        DEBUG = Pref.pikoDebug();
    }

    private static final Map<String, String> MENU_OPTIONS = new ConcurrentHashMap<>();
    private static volatile String QR_MENU_TITLE;

    public static void registerMenuTitle(String title, String option) {
        if (title == null || option == null) return;
        if (option.equals("remove_from_highlight_option")
                || option.equals("edit_story_option")) {
            MENU_OPTIONS.put(title, option);
        }
    }

    public static void registerQrMenuTitle(String title) {
        if (title != null) {
            QR_MENU_TITLE = title;
        }
    }

    public static int storyMenuIcon(CharSequence title) {
        return title == null ? 0 : storyMenuIcon(title.toString());
    }

    public static int storyMenuIcon(String title) {
        if (title == null) return 0;
        if (title.equals(str("piko_debug"))) return storyIcon("piko_story_debug_icon");
        if (title.equals(str("piko_view_story_mentions"))) return storyIcon("piko_story_mention_icon");
        if (title.equals(str("piko_download_options"))
                || title.equals(str("piko_download_with_external_downloader"))
                || title.equals(str("piko_category_download_media"))) {
            return storyIcon("piko_story_download_icon");
        }
        String option = MENU_OPTIONS.get(title);
        if ("remove_from_highlight_option".equals(option)) {
            return storyIcon("piko_story_remove_highlight_icon");
        }
        if ("edit_story_option".equals(option)) {
            return storyIcon("piko_story_edit_highlight_icon");
        }
        String qrTitle = QR_MENU_TITLE;
        if (qrTitle != null && qrTitle.equals(title)) {
            return storyIcon("instagram_scan_qr_outline_24");
        }
        return 0;
    }

    private static int storyIcon(String name) {
        try {
            return ResourceUtils.getIdentifier(ResourceType.DRAWABLE, name);
        } catch (Exception ex) {
            Logger.printException(() -> "Failed to resolve story menu icon", ex);
            return 0;
        }
    }

    public static ArrayList addButtons(ArrayList buttonList){
        if(DEBUG){
            buttonList.add(str("piko_debug"));
        }
        if(VIEW_STORY_MENTIONS){
            buttonList.add(str("piko_view_story_mentions"));
        }
        if(ENABLE_DOWNLOAD){
            buttonList.add(str("piko_download_options"));
        }
        if(Pref.downloadWithExternalDownloader()){
            buttonList.add(str("piko_download_with_external_downloader"));
        }

        return buttonList;
    }

    public static boolean storyDialogAction(CharSequence buttonText, Activity activity, UserSession session,
                                            Object mediaObject, Object reel,
                                            DialogInterface.OnDismissListener onDismiss, Object fragment, String moduleName) {
        boolean mentions = buttonText.equals(str("piko_view_story_mentions"));
        if (!mentions && !buttonText.equals(str("piko_download_options"))
                && !buttonText.equals(str("piko_category_download_media"))) {
            return false;
        }

        DialogInterface.OnDismissListener close = onDismiss;
        if (fragment instanceof ReelViewerFragment) {
            ReelViewerFragment viewer = (ReelViewerFragment) fragment;
            viewer.pikoStoryDialogOpen = true;
            pauseViewer(viewer, "context_switch");
            close = dialog -> {
                viewer.pikoStoryDialogOpen = false;
                if (onDismiss != null) onDismiss.onDismiss(dialog);
                else resumeViewer(viewer, "resume", false);
            };
        }
        if (mentions) {
            ViewStoryMentionsPatch.viewMentions(activity, session, mediaObject, moduleName, close);
        } else {
            DownloadUtils.showStoryDownloadOptions(activity, session, mediaObject, reel, close);
        }
        return true;
    }

    // The patch supplies the viewer's native playback methods.
    private static void pauseViewer(ReelViewerFragment viewer, String reason) {}
    private static void resumeViewer(ReelViewerFragment viewer, String reason, boolean force) {}

    public static boolean storyButtonAction(CharSequence buttonText, Context ctx, Object mediaObject){
        try {
            if (buttonText.equals(str("piko_debug"))) {
                ObjectBrowser.browseObject(ctx, new MediaData(mediaObject));
                return true;
            } else if (buttonText.equals(str("piko_download_with_external_downloader"))) {
                DownloadUtils.externalDownloader(mediaObject,0);

                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Failed storyButtonAction", ex);
        }
        return false;
    }
}
