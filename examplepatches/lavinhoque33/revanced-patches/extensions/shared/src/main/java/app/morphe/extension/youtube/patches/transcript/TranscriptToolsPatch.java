/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5783
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.settings.YouTubeActivityHook.useBoldFlyoutIcons;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.utils.FlyoutUtils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.EngagementPanel;
import app.morphe.extension.youtube.utils.ThemeUtils;

/**
 * Adds the buttons of {@link TranscriptSearchPatch} and {@link CopyTranscript} to the header of the
 * transcript panel, and their items to the video menus.
 */
@SuppressWarnings("unused")
public final class TranscriptToolsPatch {

    /**
     * Panel with chapters and transcript.
     */
    private static final String TIMELINE_PANEL_ID = "engagement-panel-timeline-view-consolidated";

    private static final String BUTTONS_TAG = "morphe_transcript_buttons";

    // The close button of the header is thin in all app versions, while the menus can have bold icons.
    private static final String PANEL_ICON_SEARCH = "morphe_transcript_search_button";
    private static final String PANEL_ICON_COPY = "yt_outline_copy_black_24";
    private static final String PANEL_ICON_SAVE = "yt_outline_download_black_24";
    private static final String FLYOUT_ICON_SAVE = useBoldFlyoutIcons()
            ? "yt_outline_experimental_download_vd_theme_24"
            : PANEL_ICON_SAVE;
    private static final String FLYOUT_ICON_SEARCH = useBoldFlyoutIcons()
            ? "morphe_transcript_search_button_bold"
            : "morphe_transcript_search_button_idle";
    private static final String FLYOUT_ICON_COPY = useBoldFlyoutIcons()
            ? "yt_outline_experimental_copy_vd_theme_24"
            : "yt_outline_copy_black_24";

    private static WeakReference<ImageView> searchButtonRef = new WeakReference<>(null);

    /**
     * Title of the transcript panel in the language of the app, such as "Transcript".
     */
    private static String transcriptPanelTitle = "";

    private TranscriptToolsPatch() {
    }

    public static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    /**
     * Injection point.
     * Called on the main thread when the header of any engagement panel is set up. Panels reuse their header.
     */
    public static void onPanelHeaderBound(@Nullable View closeButton) {
        if (closeButton == null || !(closeButton.getParent() instanceof ViewGroup header)) {
            return;
        }

        View buttons = header.findViewWithTag(BUTTONS_TAG);
        if (buttons != null) {
            buttons.setVisibility(View.GONE);
        }
        if (!TranscriptSearchPatch.isEnabled() && !Settings.COPY_TRANSCRIPT.get()) {
            return;
        }

        // The panel is opened after its header is set up.
        header.post(() -> {
            try {
                if (isTranscriptPanel(header)) {
                    showButtons(header, closeButton);
                }
            } catch (Exception ex) {
                Logger.printException(() -> "onPanelHeaderBound failure", ex);
            }
        });
    }

    /**
     * Returning to the transcript from another panel, such as the chapters, does not open it again,
     * so the last opened panel is not the transcript then. The title still tells that it is shown.
     */
    private static boolean isTranscriptPanel(ViewGroup header) {
        String title = findTitle(header);
        String panelId = EngagementPanel.getLastOpenedPanelId();
        // Such as PAmodern_transcript_view.
        if (panelId != null && (panelId.contains("transcript") || panelId.equals(TIMELINE_PANEL_ID))) {
            transcriptPanelTitle = title;
            return true;
        }
        return !title.isEmpty() && title.equals(transcriptPanelTitle);
    }

    /**
     * @return The first text shown in the view, or empty if there is none.
     */
    private static String findTitle(View view) {
        if (view.getVisibility() != View.VISIBLE) {
            return "";
        }
        if (view instanceof TextView textView) {
            return textView.getText().toString();
        }

        if (view instanceof ViewGroup group) {
            for (int i = 0, count = group.getChildCount(); i < count; i++) {
                String title = findTitle(group.getChildAt(i));
                if (!title.isEmpty()) {
                    return title;
                }
            }
        }
        return "";
    }

    private static void showButtons(ViewGroup header, View closeButton) {
        View buttons = header.findViewWithTag(BUTTONS_TAG);
        if (buttons == null) {
            ViewGroup.LayoutParams params = createButtonsLayoutParams(header, closeButton);
            if (params == null) {
                Logger.printDebug(() -> "Unsupported panel header layout: " + header.getClass().getName());
                return;
            }

            buttons = createButtons(header.getContext());
            header.addView(buttons, header.indexOfChild(closeButton), params);
        }
        buttons.setVisibility(View.VISIBLE);

        ImageView searchButton = searchButtonRef.get();
        if (searchButton != null) {
            searchButton.setVisibility(TranscriptSearchPatch.isRegularPlayerOpen() ? View.VISIBLE : View.GONE);
        }
        updateSearchButtonIcon();
    }

    /**
     * @return The layout parameters to place the buttons before the close button, or null if the header
     *         has a layout that is not known.
     */
    @Nullable
    private static ViewGroup.LayoutParams createButtonsLayoutParams(ViewGroup header, View closeButton) {
        if (header instanceof LinearLayout) {
            return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Dim.dp48);
        }
        if (header instanceof RelativeLayout && closeButton.getId() != View.NO_ID) {
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, Dim.dp48);
            params.addRule(RelativeLayout.START_OF, closeButton.getId());
            params.addRule(RelativeLayout.CENTER_VERTICAL);
            return params;
        }
        return null;
    }

    private static LinearLayout createButtons(Context context) {
        LinearLayout buttons = new LinearLayout(context);
        buttons.setTag(BUTTONS_TAG);

        if (TranscriptSearchPatch.isEnabled()) {
            ImageView searchButton = addButton(buttons, PANEL_ICON_SEARCH,
                    "morphe_transcript_search_menu_title", view -> TranscriptSearchPatch.openSearch());
            searchButtonRef = new WeakReference<>(searchButton);
        }
        if (Settings.COPY_TRANSCRIPT.get()) {
            ImageView copyButton = addButton(buttons, PANEL_ICON_COPY, "morphe_transcript_copy_title",
                    view -> CopyTranscript.copyPlayingVideo());
            copyButton.setOnLongClickListener(view -> {
                CopyTranscript.showOptions(view);
                return true;
            });
            addButton(buttons, PANEL_ICON_SAVE, "morphe_transcript_save_title", CopyTranscript::showOptions);
        }
        return buttons;
    }

    private static ImageView addButton(LinearLayout buttons, String icon, String title,
                                       View.OnClickListener onClick) {
        Context context = buttons.getContext();
        ImageView button = new ImageView(context);
        button.setImageDrawable(TranscriptViews.createIcon(icon, ThemeUtils.getAppForegroundColor()));
        button.setContentDescription(str(title));
        button.setPadding(Dim.dp12, Dim.dp12, Dim.dp12, Dim.dp12);
        button.setBackgroundResource(ThemeUtils.getThemeResourceId(
                context, android.R.attr.selectableItemBackgroundBorderless));
        button.setOnClickListener(onClick);
        buttons.addView(button, new LinearLayout.LayoutParams(Dim.dp48, Dim.dp48));
        return button;
    }

    /**
     * The search icon is filled while there are matches.
     */
    static void updateSearchButtonIcon() {
        ImageView button = searchButtonRef.get();
        if (button != null) {
            button.setImageLevel(TranscriptSearchPatch.hasHitsOfPlayer() ? 1 : 0);
        }
    }

    /**
     * Called by {@link FlyoutUtils}.
     *
     * @param isTopPlayerMenu If the menu is the menu of the player, and not one of its submenus.
     * @param shortsVideoId   Id of the video if the menu is a menu of a Short, otherwise empty.
     */
    public static int addFlyoutButtons(Object flyoutPanel, int nextButtonIndex,
                                       boolean isTopPlayerMenu, String shortsVideoId) {
        if (!shortsVideoId.isEmpty()) {
            return Settings.COPY_TRANSCRIPT.get() && Settings.COPY_TRANSCRIPT_SHORTS_FLYOUT.get()
                    ? addFlyoutButton(flyoutPanel, nextButtonIndex, FLYOUT_ICON_COPY,
                            "morphe_transcript_copy_title", () -> CopyTranscript.copyShort(shortsVideoId))
                    : nextButtonIndex;
        }

        if (!isTopPlayerMenu || !TranscriptSearchPatch.isRegularPlayerOpen()) return nextButtonIndex;
        if (TranscriptSearchPatch.isEnabled() && Settings.TRANSCRIPT_SEARCH_FLYOUT.get()) {
            nextButtonIndex = addFlyoutButton(flyoutPanel, nextButtonIndex, FLYOUT_ICON_SEARCH,
                    "morphe_transcript_search_menu_title", TranscriptSearchPatch::openSearch);
        }

        // Also available when this video has no transcript panel of its own.
        var playlist = PlaylistTranscripts.current();
        if (playlist == null) return nextButtonIndex;
        return addFlyoutButton(flyoutPanel, nextButtonIndex, FLYOUT_ICON_SAVE, PlaylistTranscripts.TITLE, () -> {
            var activity = Utils.getActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                CopyTranscript.choosePlaylistFormat(activity, playlist,
                        Settings.COPY_TRANSCRIPT_TIMESTAMPS.get(), null, null);
            }
        });
    }

    private static int addFlyoutButton(Object flyoutPanel, int index, String icon, String title, Runnable onClick) {
        Drawable drawable = ResourceUtils.getDrawable(icon);
        return FlyoutUtils.addFlyoutButton(flyoutPanel, drawable, str(title), view -> {
            FlyoutUtils.dismissFlyout();
            onClick.run();
        }, index);
    }
}
