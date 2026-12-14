/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5293
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.lyrics;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.concurrent.CopyOnWriteArrayList;

import app.morphe.extension.music.patches.components.ActionButtonsFilter;
import app.morphe.extension.music.patches.lyrics.ui.PlayerLiveLyricsView;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.music.shared.VideoInformation;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarButtonCommand;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarButtonState;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarButtonViewModel;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarInnertubeCommand;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelBackgroundStyle;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelGlobalConfiguration;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelHeader;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelIdentifier;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelInitialState;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelResizeRestriction;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelSectionListRenderer;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelSurface;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelText;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelTitleHeaderRenderer;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ShowEngagementPanelEndpoint;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.VideoActionBarButton;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.VideoActionBarElement;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.VideoActionBarModel;
import app.morphe.extension.shared.patches.components.ByteArrayFilterGroup;
import app.morphe.extension.shared.utils.Logger;

/**
 * Enables the Lyrics button of the action bar under the player for tracks without official lyrics.
 */
@SuppressWarnings("unused")
public final class LyricsButtonPatch {

    private static final ByteArrayFilterGroup VIDEO_ACTION_BAR_TEMPLATE = new ByteArrayFilterGroup(
            null,
            "video_action_bar.eml"
    );

    /** The lyrics engagement panel, which the Lyrics button opens when the track has lyrics. */
    private static final String LYRICS_PANEL_TAG = "PAmusic_watch_lyrics_panel";

    /** Entity key of the background color the app gives the lyrics panel. */
    private static final String LYRICS_PANEL_BACKGROUND_COLOR_ENTITY_KEY =
            "EjtZVE1fV0FUQ0hfUEFHRV9FTkdBR0VNRU5UX1BBTkVMX0JBQ0tHUk9VTkRfQ09MT1JfRU5USVRZX0tFWSD9AygB";

    /** Implemented by the app's native command resolver during patching. */
    public interface CommandResolver {
        void patch_resolveLyricsCommand(byte[] command);
    }

    private static final CopyOnWriteArrayList<WeakReference<CommandResolver>> commandResolvers =
            new CopyOnWriteArrayList<>();

    /** Publish the command, title and track together: parsing can run off the UI thread. */
    @Nullable
    private static volatile PanelAction panelAction;

    record PanelAction(String videoId, String title, ActionBarInnertubeCommand command) {
        boolean canOpenFor(String currentVideoId, boolean buttonHidden) {
            return !buttonHidden && !videoId.isEmpty() && videoId.equals(currentVideoId);
        }
    }

    private LyricsButtonPatch() {
    }

    /** Injection point: learns the native resolvers as the app uses them. */
    public static synchronized void setCommandResolver(CommandResolver resolver) {
        if (!Settings.LYRICS_ENABLED.get()) {
            return;
        }

        for (WeakReference<CommandResolver> reference : commandResolvers) {
            CommandResolver existing = reference.get();
            if (existing == resolver) {
                return;
            }
            if (existing == null) {
                commandResolvers.remove(reference);
            }
        }
        commandResolvers.add(new WeakReference<>(resolver));
        if (panelAction != null) {
            PlayerLiveLyricsView.refreshTapTargets();
        }
    }

    @Nullable
    private static PanelAction getCurrentPanelAction() {
        PanelAction action = panelAction;
        return action != null && action.canOpenFor(
                VideoInformation.getVideoId(), Settings.HIDE_ACTION_BUTTON_LYRICS.get()) ? action : null;
    }

    @Nullable
    static String getCurrentButtonTitle() {
        PanelAction action = getCurrentPanelAction();
        return action == null ? null : action.title();
    }

    static boolean canOpenLyricsPanel() {
        if (getCurrentPanelAction() == null) {
            return false;
        }
        for (WeakReference<CommandResolver> reference : commandResolvers) {
            if (reference.get() != null) {
                return true;
            }
        }
        return false;
    }

    /** Resolves the button's command on the UI thread even when its view is not mounted. */
    static boolean openLyricsPanel() {
        PanelAction action = getCurrentPanelAction();
        if (action == null) {
            return false;
        }

        byte[] bytes = null;
        boolean dispatched = false;
        for (WeakReference<CommandResolver> reference : commandResolvers) {
            CommandResolver resolver = reference.get();
            if (resolver == null) {
                continue;
            }
            if (bytes == null) {
                bytes = action.command().toByteArray();
            }

            // Only the resolver wired to the active lyrics panel handles this command.
            try {
                resolver.patch_resolveLyricsCommand(bytes);
                dispatched = true;
            } catch (Exception ex) {
                Logger.printException(() -> "openLyricsPanel failure", ex);
            }
        }
        return dispatched;
    }

    private static void capturePanelAction(String videoId, String title, ActionBarButtonCommand command) {
        if (!videoId.isEmpty() && videoId.equals(VideoInformation.getVideoId())) {
            panelAction = new PanelAction(videoId, title, command.getInnertubeCommand());
            PlayerLiveLyricsView.refreshTapTargets();
        }
    }

    /**
     * Injection point.
     * <p>
     * The server disables the Lyrics button of the action bar under the player when it has no
     * lyrics for the track, and tapping it only shows a toast. The button is enabled again with
     * the command it has when the track has lyrics, so the panel can show third-party lyrics.
     */
    @Nullable
    public static byte[] enableLyricsButton(@Nullable byte[] bytes) {
        try {
            if (!Settings.LYRICS_ENABLED.get() || bytes == null
                    || !VIDEO_ACTION_BAR_TEMPLATE.check(bytes).isFiltered()) {
                return bytes;
            }

            String videoId = VideoInformation.getVideoId();
            VideoActionBarElement element = VideoActionBarElement.parseFrom(bytes);
            var type = element.getType();
            var component = type.getComponentType();
            var model = component.getModel();
            VideoActionBarModel actionBar = model.getVideoActionBarModel();

            for (int i = 0, count = actionBar.getButtonsCount(); i < count; i++) {
                VideoActionBarButton button = actionBar.getButtons(i);
                var holder = button.getButtonViewModel();
                ActionBarButtonViewModel viewModel = holder.getButtonViewModel();
                if (!viewModel.getIconName().contains(ActionButtonsFilter.LYRICS_ICON)) {
                    continue;
                }

                ActionBarButtonCommand command = panelCommandFor(viewModel);
                capturePanelAction(videoId, viewModel.getTitle(), command);
                if (viewModel.getState() != ActionBarButtonState.BUTTON_STATE_DISABLED) {
                    return bytes;
                }

                Logger.printDebug(() -> "Enabling Lyrics button");
                ActionBarButtonViewModel enabledViewModel = viewModel.toBuilder()
                        .setState(ActionBarButtonState.BUTTON_STATE_ACTIVE)
                        .setOnTap(command)
                        .clearOnDisabledTap()
                        .build();
                VideoActionBarButton enabledButton = button.toBuilder().setButtonViewModel(
                        holder.toBuilder().setButtonViewModel(enabledViewModel)).build();

                // The server puts a disabled Lyrics button last. Move it to where the button is
                // when the track has lyrics, which is right after the Like and Dislike buttons.
                final int lyricsIndex = actionBar.getButtons(0).getButtonViewModel()
                        .hasSegmentedLikeDislikeButtonViewModel() ? 1 : 0;
                VideoActionBarModel.Builder newActionBar = actionBar.toBuilder()
                        .removeButtons(i)
                        .addButtons(lyricsIndex, enabledButton);

                return element.toBuilder().setType(type.toBuilder().setComponentType(
                        component.toBuilder().setModel(model.toBuilder().setVideoActionBarModel(newActionBar)))
                ).build().toByteArray();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "enableLyricsButton failure", ex);
        }

        return bytes;
    }

    static ActionBarButtonCommand panelCommandFor(ActionBarButtonViewModel button) {
        if (button.getState() != ActionBarButtonState.BUTTON_STATE_DISABLED
                && button.getOnTap().hasInnertubeCommand()) {
            return button.getOnTap();
        }

        return showLyricsPanelCommand(button.getTitle());
    }

    /**
     * Same command as the server gives the Lyrics button of a track with lyrics, without the
     * parameters of the panel content. The response of the track updates the content of the
     * panel, and the third-party lyrics are shown over it.
     */
    private static ActionBarButtonCommand showLyricsPanelCommand(String title) {
        EngagementPanelIdentifier identifier = EngagementPanelIdentifier.newBuilder()
                .setSurface(EngagementPanelSurface.ENGAGEMENT_PANEL_SURFACE_WATCH)
                .setTag(LYRICS_PANEL_TAG)
                .build();

        EngagementPanelSectionListRenderer panel = EngagementPanelSectionListRenderer.newBuilder()
                .setHeader(EngagementPanelHeader.newBuilder().setEngagementPanelTitleHeaderRenderer(
                        EngagementPanelTitleHeaderRenderer.newBuilder().setTitle(
                                EngagementPanelText.newBuilder().setSimpleText(title))))
                .setDisablePullRefresh(true)
                .setIsPersistent(true)
                .setIdentifier(identifier)
                .setAllowReplace(true)
                .setResizeRestriction(EngagementPanelResizeRestriction.ENGAGEMENT_PANEL_RESIZE_RESTRICTION_DOWN_ONLY)
                .setBackgroundStyle(EngagementPanelBackgroundStyle.ENGAGEMENT_PANEL_BACKGROUND_STYLE_USING_ENTITY_COLOR)
                .setBackgroundColorEntityKey(LYRICS_PANEL_BACKGROUND_COLOR_ENTITY_KEY)
                .build();

        return ActionBarButtonCommand.newBuilder().setInnertubeCommand(
                ActionBarInnertubeCommand.newBuilder().setShowEngagementPanelEndpoint(
                        ShowEngagementPanelEndpoint.newBuilder()
                                .setIdentifier(identifier)
                                .setGlobalConfiguration(EngagementPanelGlobalConfiguration.newBuilder()
                                        .setInitialState(EngagementPanelInitialState.newBuilder()
                                                .setEngagementPanelSectionListRenderer(panel))
                                        .setReuseModelAndState(true))
                )
        ).build();
    }
}
