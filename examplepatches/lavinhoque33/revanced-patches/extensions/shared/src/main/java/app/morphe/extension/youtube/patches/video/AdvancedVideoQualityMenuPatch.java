/*
 * Portions of this file are ported from Morphe:
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavinhoque33, 2026-12-01.
 * Modified by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.video;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.FeedVideoCardsPatch;
import app.morphe.extension.youtube.patches.utils.ProtoNode;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.RootView;
import app.morphe.extension.youtube.utils.VideoUtils;

/**
 * This patch contains the logic to always open the advanced video quality menu.
 */
@SuppressWarnings("unused")
public class AdvancedVideoQualityMenuPatch {
    /**
     * Interface to use the obfuscated quality menu of a player.
     */
    public interface QualityMenu {
        // Methods are added during patching.

        /**
         * @return If the menu has qualities to select. The menu does not open otherwise.
         */
        boolean patch_isAvailable();

        void patch_openAdvancedQualityMenu();
    }

    /**
     * The quality menus, and the activity of each one. YouTube has a quality menu for each kind of player.
     */
    private static final Map<QualityMenu, WeakReference<Activity>> qualityMenus = new WeakHashMap<>();

    private static final String QUICK_QUALITY_MENU_TEMPLATE = "quick_quality_sheet_content.e";

    private static final int INNERTUBE_COMMAND_FIELD = 169495254;
    private static final int COMMAND_TRACKING_FIELD = 2;
    private static final int SHOW_SHEET_COMMAND_FIELD = 443434441;
    private static final int ELEMENTS_COMMAND_FIELD = 204158123;
    private static final int SERIAL_COMMAND_FIELD = 170382656;
    private static final int SERIAL_COMMAND_COMMANDS_FIELD = 1;
    private static final int HIDE_SHEET_COMMAND_FIELD = 225399221;
    private static final int HIDE_SHEET_ENABLED_FIELD = 1;
    /**
     * Opens the quality menu of the player that is open, a Short or a regular video.
     */
    private static final int VIDEO_QUALITY_PICKER_ENDPOINT_FIELD = 77611383;
    /**
     * A field that the app does not have, see {@link #replaceQuickQualityMenu(List)}.
     */
    private static final int REPLACED_COMMAND_FIELD = 1;
    /**
     * Style of the list of the qualities that shows the current quality above the qualities.
     * The server gives it only to some accounts, the other styles show the qualities alone.
     */
    private static final int QUALITY_LIST_WITH_CURRENT_QUALITY_STYLE = 3;

    /** Sizes of the drag handle of the sheets of YouTube, for the apps that have no resources for them. */
    private static final float DRAG_HANDLE_WIDTH_DIP = 40;
    private static final float DRAG_HANDLE_HEIGHT_DIP = 4;
    private static final float DRAG_HANDLE_TOP_MARGIN_DIP = 8;

    /** Width of the newer sheets of the player in landscape. */
    private static final float LANDSCAPE_SHEET_WIDTH_DIP = 400;

    /**
     * Injection point.
     * <p>
     * The quality item of the player menu of regular videos and Shorts has the command that shows the quick
     * quality menu. The list of the qualities is a menu of that menu, so the item opens the quality menu
     * of the player instead, which shows the list with {@link #openAdvancedQualityMenu(boolean)}.
     */
    public static byte[] openQualityMenuOfPlayer(byte[] bytes) {
        try {
            if (!Settings.ADVANCED_VIDEO_QUALITY_MENU.get()
                    || !FeedVideoCardsPatch.getElementText(bytes).contains(QUICK_QUALITY_MENU_TEMPLATE)) {
                return bytes;
            }

            List<ProtoNode> element = ProtoNode.parse(bytes);
            if (element != null && replaceQuickQualityMenu(element)) {
                Logger.printDebug(() -> "Replaced the quick quality menu");
                return ProtoNode.write(element);
            }
        } catch (Exception ex) {
            Logger.printException(() -> "openQualityMenuOfPlayer failure", ex);
        }
        return bytes;
    }

    /**
     * Replaces the innermost commands that show the quick quality menu, as a command can also show
     * a player menu with the quality item. The replaced command is kept in the new command,
     * as the quality item is found by the quick quality menu in its buffer. Only the command that shows
     * the menu is replaced, as the commands that hold it close the player menu of regular videos.
     *
     * @return If a command was replaced.
     */
    static boolean replaceQuickQualityMenu(List<ProtoNode> message) throws IOException {
        boolean replaced = false;
        for (ProtoNode node : message) {
            if (node.children == null) {
                continue;
            }

            if (replaceQuickQualityMenu(node.children)) {
                replaced = true;
            } else if (showsQuickQualityMenu(node.children)) {
                node.setPayload(openQualityMenuCommand(node));
                replaced = true;
            }
        }
        return replaced;
    }

    /**
     * @return The command that hides the player menu, and then opens the quality menu of the player.
     * It keeps the tracking of the replaced command, and the replaced command itself.
     */
    private static byte[] openQualityMenuCommand(ProtoNode replacedCommand) throws IOException {
        byte[] openMenu = ProtoNode.encodeMessage(INNERTUBE_COMMAND_FIELD,
                ProtoNode.encodeMessage(VIDEO_QUALITY_PICKER_ENDPOINT_FIELD,
                        ProtoNode.encodeMessage(REPLACED_COMMAND_FIELD, replacedCommand.getPayload())));
        byte[] hidePlayerMenu = ProtoNode.encodeMessage(HIDE_SHEET_COMMAND_FIELD,
                ProtoNode.encode(output -> output.writeBool(HIDE_SHEET_ENABLED_FIELD, true)));
        byte[] commands = ProtoNode.encodeMessage(ELEMENTS_COMMAND_FIELD,
                ProtoNode.encodeMessage(SERIAL_COMMAND_FIELD, ProtoNode.concat(
                        ProtoNode.encodeMessage(SERIAL_COMMAND_COMMANDS_FIELD, hidePlayerMenu),
                        ProtoNode.encodeMessage(SERIAL_COMMAND_COMMANDS_FIELD, openMenu))));

        ProtoNode tracking = ProtoNode.field(replacedCommand.children, COMMAND_TRACKING_FIELD);
        return tracking == null
                ? commands
                : ProtoNode.concat(ProtoNode.encodeMessage(COMMAND_TRACKING_FIELD, tracking.getPayload()), commands);
    }

    /**
     * @return If the command shows the quick quality menu itself.
     */
    private static boolean showsQuickQualityMenu(List<ProtoNode> command) {
        for (ProtoNode node : command) {
            if (node.children != null && node.getFieldNumber() == SHOW_SHEET_COMMAND_FIELD
                    && new String(node.getPayload(), StandardCharsets.ISO_8859_1)
                    .contains(QUICK_QUALITY_MENU_TEMPLATE)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Injection point.
     */
    public static void setQualityMenu(@NonNull QualityMenu menu, @NonNull Activity activity) {
        synchronized (qualityMenus) {
            qualityMenus.put(menu, new WeakReference<>(activity));
        }
    }

    /**
     * Injection point.
     * <p>
     * Opens the quality menu of a player. While neither a regular video nor a Short is known to be open,
     * YouTube can open a menu that never gets the qualities, such as the menu of the Short that
     * was open before the app was. The other menus of the activity all have the qualities of the video
     * that is playing.
     *
     * @param original If the menu with all the qualities is opened, instead of the quick menu.
     * @return If the quality menu was opened here. The menu does not open itself then.
     */
    public static boolean openAvailableQualityMenu(@NonNull QualityMenu menu, boolean original) {
        try {
            if (!Settings.ADVANCED_VIDEO_QUALITY_MENU.get()) {
                return false;
            }

            QualityMenu availableMenu = menu.patch_isAvailable() ? menu : findAvailableMenuOfActivity(menu);
            if (availableMenu == null) {
                // No menu has qualities, so the menu announces that it is unavailable.
                return false;
            }

            if (!original && opensCustomShortsMenu()) {
                Activity dialogActivity = getDialogActivity(menu);
                if (dialogActivity != null) {
                    Utils.runOnMainThread(() -> VideoUtils.showCustomVideoQualityFlyoutMenu(dialogActivity));
                    return true;
                }

                Logger.printDebug(() -> "No activity to show the custom quality dialog in");
            }

            if (availableMenu != menu) {
                Logger.printDebug(() -> "Opening the quality menu that has the qualities");
                availableMenu.patch_openAdvancedQualityMenu();
                return true;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "openAvailableQualityMenu failure", ex);
        }
        return false;
    }

    /**
     * Opens the quality menu of the Short that is open, for the Quality button of the Shorts action buttons.
     * <p>
     * It opens the menu the Quality row of the Shorts menu opens: the menu of this fork when both advanced quality
     * menu settings are on, and the list of the qualities of the app otherwise. The menu of this fork needs only
     * the qualities of the video, so it is also the menu when the app has no list that can be opened.
     * Main thread only.
     *
     * @return If a quality menu was opened.
     */
    public static boolean openQualityMenuOfShort() {
        try {
            Activity activity = Utils.getActivity();
            if (!canShowDialog(activity)) {
                Logger.printDebug(() -> "No activity to show the quality menu in");
                return false;
            }

            if (!(Settings.ADVANCED_VIDEO_QUALITY_MENU.get() && Settings.ADVANCED_VIDEO_QUALITY_MENU_TYPE.get())) {
                QualityMenu availableMenu = findAvailableMenuOfActivity(activity);
                if (availableMenu != null) {
                    availableMenu.patch_openAdvancedQualityMenu();
                    return true;
                }
            }

            VideoUtils.showCustomVideoQualityFlyoutMenu(activity);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "openQualityMenuOfShort failure", ex);
        }
        return false;
    }

    /**
     * The quick menu of the player menu of a regular video is replaced by the list of the qualities,
     * and Shorts can show the menu of the app instead.
     */
    private static boolean opensCustomShortsMenu() {
        return Settings.ADVANCED_VIDEO_QUALITY_MENU_TYPE.get() && RootView.isShortsActive();
    }

    @Nullable
    private static QualityMenu findAvailableMenuOfActivity(@NonNull QualityMenu menu) {
        Activity activity = getActivityOfMenu(menu);
        return activity == null ? null : findAvailableMenuOfActivity(activity, menu);
    }

    @Nullable
    private static QualityMenu findAvailableMenuOfActivity(@NonNull Activity activity) {
        return findAvailableMenuOfActivity(activity, null);
    }

    /**
     * @param excluded A menu that is not looked at, as it is known to have no qualities.
     */
    @Nullable
    private static QualityMenu findAvailableMenuOfActivity(@NonNull Activity activity,
                                                           @Nullable QualityMenu excluded) {
        List<QualityMenu> menus;
        synchronized (qualityMenus) {
            menus = new ArrayList<>(qualityMenus.keySet());
        }

        for (QualityMenu otherMenu : menus) {
            if (otherMenu != null && otherMenu != excluded && isMenuOfActivity(otherMenu, activity)
                    && otherMenu.patch_isAvailable()) {
                return otherMenu;
            }
        }
        return null;
    }

    private static boolean isMenuOfActivity(@NonNull QualityMenu menu, @NonNull Activity activity) {
        return getActivityOfMenu(menu) == activity;
    }

    @Nullable
    private static Activity getActivityOfMenu(@NonNull QualityMenu menu) {
        synchronized (qualityMenus) {
            WeakReference<Activity> activityRef = qualityMenus.get(menu);
            return activityRef == null ? null : activityRef.get();
        }
    }

    /**
     * The window of a dialog needs the token of an activity, so the application context cannot show it.
     * The activity of the menu is the one that shows the player. The activity of the app is the same one,
     * unless the menu was not registered.
     *
     * @return The activity that shows a dialog now, or null if there is none.
     */
    @Nullable
    static Activity getDialogActivity(@NonNull QualityMenu menu) {
        Activity menuActivity = getActivityOfMenu(menu);
        if (canShowDialog(menuActivity)) {
            return menuActivity;
        }

        Activity appActivity = Utils.getActivity();
        return canShowDialog(appActivity) ? appActivity : null;
    }

    private static boolean canShowDialog(@Nullable Activity activity) {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    /**
     * Injection point.
     * <p>
     * Quality menu of the player of regular videos or Shorts.
     *
     * @param original If the menu with all the qualities is opened, instead of the quick menu.
     */
    public static boolean openAdvancedQualityMenu(boolean original) {
        return original || Settings.ADVANCED_VIDEO_QUALITY_MENU.get();
    }

    /**
     * Injection point.
     *
     * @param style Style of the list of the qualities, from the server.
     */
    public static int getQualityListStyle(int style) {
        return Settings.ADVANCED_VIDEO_QUALITY_MENU.get() ? QUALITY_LIST_WITH_CURRENT_QUALITY_STYLE : style;
    }

    /**
     * Injection point.
     * <p>
     * The list of the qualities is one of the older sheets of the app, which are as wide as the screen on phones.
     * The app no longer opens them from the player in landscape, where its newer sheets are a panel in the middle
     * of the screen, so in landscape they get the width of that panel instead of covering the whole player.
     *
     * @param width Width that the app gives to the window, which is the whole screen on phones.
     */
    public static int getSheetWidth(Window window, int width) {
        try {
            if (width != ViewGroup.LayoutParams.MATCH_PARENT) {
                return width;
            }

            DisplayMetrics metrics = window.getContext().getResources().getDisplayMetrics();
            if (metrics.widthPixels > metrics.heightPixels) {
                return Math.min(metrics.widthPixels, Utils.dipToPixels(LANDSCAPE_SHEET_WIDTH_DIP));
            }
        } catch (Exception ex) {
            Logger.printException(() -> "getSheetWidth failure", ex);
        }
        return width;
    }

    /**
     * Injection point.
     * <p>
     * The list of the qualities has no drag handle, unlike the other sheets of the player.
     * The handle is the one of the sheets of YouTube, with its drawable and sizes.
     *
     * @param view The view of the list of the qualities.
     */
    public static void addDragHandle(View view) {
        try {
            if (!Settings.ADVANCED_VIDEO_QUALITY_MENU.get() || !(view instanceof LinearLayout list)) {
                return;
            }

            keepQualityListScrollable(list);

            Context context = view.getContext();
            View handle = new View(context);
            handle.setBackgroundResource(
                    Utils.getResourceIdentifierOrThrow(context, "bottom_panel_gripper", "drawable"));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    getHandleSize(context, "yt_sys_measurement_size_hero", DRAG_HANDLE_WIDTH_DIP),
                    getHandleSize(context, "yt_sys_measurement_size_min", DRAG_HANDLE_HEIGHT_DIP));
            params.gravity = Gravity.CENTER_HORIZONTAL;
            params.topMargin = getHandleSize(context, "yt_sys_measurement_size_mini", DRAG_HANDLE_TOP_MARGIN_DIP);

            list.addView(handle, 0, params);
        } catch (Exception ex) {
            Logger.printException(() -> "addDragHandle failure", ex);
        }
    }

    /**
     * The old quality sheet puts its title, choices and footer in a single ListView. Keep vertical
     * drags inside that list when it overflows, leaving the separate handle for moving the sheet.
     * Check on each gesture since rotation and changes to the available qualities can both change this.
     */
    static void keepQualityListScrollable(LinearLayout sheet) {
        ListView list = findQualityList(sheet);
        if (list != null) {
            list.setOnTouchListener(new QualityListTouch(list));
        }
    }

    @Nullable
    private static ListView findQualityList(ViewGroup parent) {
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof ListView list) {
                return list;
            }
            if (child instanceof ViewGroup group) {
                ListView list = findQualityList(group);
                if (list != null) {
                    return list;
                }
            }
        }
        return null;
    }

    private static final class QualityListTouch extends GestureDetector.SimpleOnGestureListener
            implements View.OnTouchListener {
        private final ListView list;
        private final GestureDetector detector;
        private boolean tracking;
        private boolean dragging;

        QualityListTouch(ListView list) {
            this.list = list;
            detector = new GestureDetector(list.getContext(), this);
            detector.setOnDoubleTapListener(null);
            detector.setIsLongpressEnabled(false);
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                dragging = false;
                tracking = list.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE
                        && (list.canScrollList(1) || list.canScrollList(-1));
                if (tracking) {
                    list.getParent().requestDisallowInterceptTouchEvent(true);
                }
            }
            if (!tracking) {
                return false;
            }

            detector.onTouchEvent(event);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                tracking = false;
            }
            return dragging;
        }

        @Override
        public boolean onScroll(MotionEvent down, MotionEvent move, float distanceX, float distanceY) {
            if (!dragging) {
                if (Math.abs(distanceY) <= Math.abs(distanceX)) {
                    return false;
                }

                // Let ListView handle taps. Once past touch slop, cancel the pressed row and its nested
                // scroll before moving the adapter directly, without offering the sheet a pre-scroll.
                dragging = true;
                MotionEvent cancel = MotionEvent.obtain(move);
                cancel.setAction(MotionEvent.ACTION_CANCEL);
                list.onTouchEvent(cancel);
                cancel.recycle();
            }

            list.scrollListBy(Math.round(distanceY));
            return true;
        }

        @Override
        public boolean onFling(MotionEvent down, MotionEvent up, float velocityX, float velocityY) {
            if (dragging) {
                list.fling(Math.round(-velocityY));
            }
            return dragging;
        }
    }

    /**
     * @return The size from the resources of the app, or the size in dip if the app has no such resource.
     */
    private static int getHandleSize(Context context, String dimenName, float defaultDip) {
        final int dimenId = Utils.getResourceIdentifier(context, dimenName, "dimen");
        if (dimenId == 0) {
            return Utils.dipToPixels(defaultDip);
        }

        Resources resources = context.getResources();
        return resources.getDimensionPixelSize(dimenId);
    }
}
