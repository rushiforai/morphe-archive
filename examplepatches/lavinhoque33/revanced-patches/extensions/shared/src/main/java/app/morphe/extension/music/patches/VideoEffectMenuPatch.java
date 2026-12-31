/*
 * Copyright 2026 Morphe.
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5137
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.music.patches;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Activity;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.MessageLite;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuIcon;
import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuItem;
import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuNavigationItem;
import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuText;
import app.morphe.extension.music.innertube.PlayerMenuOuterClass.PlayerMenuTextRun;
import app.morphe.extension.music.patches.utils.MusicLightTheme;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.patches.VideoEffectDialog;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Adds Video effect to the player menu while a video plays.
 */
@SuppressWarnings("unused")
public final class VideoEffectMenuPatch {

    /**
     * Icon of the Quality item. The app adds it to the player menu only while a video plays
     * that has more than one quality, and not while only the audio plays.
     */
    private static final int ICON_TYPE_SETTINGS_MATERIAL = 189;

    /**
     * Icon of an image with a sparkle.
     */
    private static final int ICON_TYPE_SPARK_IMAGE = 1100;

    /**
     * Color of the sheets of the app in dark mode.
     */
    @ColorInt
    private static final int SHEET_DARK_COLOR = 0xFF212121;

    private static final int SHEET_ANIMATION_DURATION = 200;

    private VideoEffectMenuPatch() {
    }

    private static PlayerMenuItem parseItem(MessageLite item) throws InvalidProtocolBufferException {
        return PlayerMenuItem.parseFrom(item.toByteArray());
    }

    /**
     * @return The index of the Quality item, or -1 if the items have none.
     */
    static int indexOfQualityItem(List<?> items) throws InvalidProtocolBufferException {
        for (int i = 0, size = items.size(); i < size; i++) {
            if (items.get(i) instanceof MessageLite item
                    && parseItem(item).getServiceItem().getIcon().getIconType() == ICON_TYPE_SETTINGS_MATERIAL) {
                return i;
            }
        }
        return -1;
    }

    /**
     * @return If the item is the video effect item that this patch added to the menu.
     */
    static boolean isVideoEffectItem(@Nullable Object item) throws InvalidProtocolBufferException {
        return item instanceof MessageLite message && parseItem(message).getNavigationItem().getVideoEffect();
    }

    private static boolean containsVideoEffectItem(List<?> items) throws InvalidProtocolBufferException {
        for (Object item : items) {
            if (isVideoEffectItem(item)) return true;
        }
        return false;
    }

    /**
     * Injection point.
     *
     * @param items The items that the app adds to the end of the player menu.
     * @return The menu item renderer of the video effect item, or null if the menu gets none.
     */
    @Nullable
    public static byte[] getVideoEffectMenuItem(List<?> items) {
        try {
            if (!Settings.VIDEO_EFFECT_MENU.get()
                    || indexOfQualityItem(items) < 0
                    || containsVideoEffectItem(items)) {
                return null;
            }

            // No command, so the app only closes the menu when the item is clicked.
            return PlayerMenuItem.newBuilder()
                    .setNavigationItem(PlayerMenuNavigationItem.newBuilder()
                            .setText(PlayerMenuText.newBuilder()
                                    .addRuns(PlayerMenuTextRun.newBuilder().setText(str("morphe_video_effect_title"))))
                            .setIcon(PlayerMenuIcon.newBuilder().setIconType(ICON_TYPE_SPARK_IMAGE))
                            .setVideoEffect(true))
                    .build()
                    .toByteArray();
        } catch (Exception ex) {
            Logger.printException(() -> "getVideoEffectMenuItem failure", ex);
            return null;
        }
    }

    /**
     * Injection point.
     *
     * @param item The item of {@link #getVideoEffectMenuItem(List)}.
     * @return The items with the video effect item after the Quality item.
     */
    public static List<?> addVideoEffectMenuItem(List<?> items, Object item) {
        try {
            List<Object> newItems = new ArrayList<>(items);
            newItems.add(indexOfQualityItem(items) + 1, item);
            return newItems;
        } catch (Exception ex) {
            Logger.printException(() -> "addVideoEffectMenuItem failure", ex);
            return items;
        }
    }

    /**
     * Injection point.
     * Called on the main thread when an item of a menu is clicked, before the app closes the menu.
     */
    public static void onMenuItemClick(@Nullable Object item) {
        try {
            if (!isVideoEffectItem(item)) return;

            // After the menu is closed.
            Utils.runOnMainThread(VideoEffectMenuPatch::showDialog);
        } catch (Exception ex) {
            Logger.printException(() -> "onMenuItemClick failure", ex);
        }
    }

    @ColorInt
    private static int getSheetColor() {
        return BaseThemeUtils.isDarkModeEnabled() ? SHEET_DARK_COLOR : MusicLightTheme.SURFACE;
    }

    private static void showDialog() {
        try {
            Activity activity = Utils.getActivity();
            if (activity == null) {
                Logger.printException(() -> "No activity to show the video effects in");
                return;
            }

            VideoEffectDialog.create(
                    activity,
                    getSheetColor(),
                    SHEET_ANIMATION_DURATION,
                    Settings.VIDEO_EFFECT::save,
                    // The app has no way to load the video again.
                    dialog -> Utils.showToastLong(str("morphe_music_video_effect_next_video"))
            ).show();
        } catch (Exception ex) {
            Logger.printException(() -> "showDialog failure", ex);
        }
    }
}
