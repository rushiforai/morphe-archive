/*
 * Copyright 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.lyrics;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarButtonCommand;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarButtonState;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarButtonViewModel;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ActionBarInnertubeCommand;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.EngagementPanelIdentifier;
import app.morphe.extension.shared.innertube.MusicVideoActionBarElementOuterClass.ShowEngagementPanelEndpoint;

public class LyricsButtonPatchTest {
    @Test
    public void enabledButtonKeepsServerCommandRatherThanReplacingItWithAnEmptyPanel() {
        var command = ActionBarButtonCommand.newBuilder().setInnertubeCommand(
                ActionBarInnertubeCommand.newBuilder().setShowEngagementPanelEndpoint(
                        ShowEngagementPanelEndpoint.newBuilder().setIdentifier(
                                EngagementPanelIdentifier.newBuilder().setTag("native_lyrics_panel"))))
                .build();
        var button = ActionBarButtonViewModel.newBuilder()
                .setTitle("Lyrics")
                .setState(ActionBarButtonState.BUTTON_STATE_ACTIVE)
                .setOnTap(command)
                .build();

        assertEquals(command, LyricsButtonPatch.panelCommandFor(button));
    }

    @Test
    public void disabledOrMissingActionOpensTheLocalizedLyricsPanel() {
        var unavailableButton = ActionBarButtonViewModel.newBuilder().setTitle("Letras");
        for (var state : new ActionBarButtonState[] {
                ActionBarButtonState.BUTTON_STATE_DISABLED, ActionBarButtonState.BUTTON_STATE_ACTIVE
        }) {
            var endpoint = LyricsButtonPatch.panelCommandFor(unavailableButton.setState(state).build())
                    .getInnertubeCommand().getShowEngagementPanelEndpoint();

            assertEquals("PAmusic_watch_lyrics_panel", endpoint.getIdentifier().getTag());
            var configuration = endpoint.getGlobalConfiguration();
            assertTrue(configuration.getReuseModelAndState());
            var title = configuration.getInitialState().getEngagementPanelSectionListRenderer().getHeader()
                    .getEngagementPanelTitleHeaderRenderer().getTitle();
            assertEquals("Letras", title.getSimpleText());
        }
    }

    @Test
    public void cachedActionCannotBypassHidingOrOpenForAnotherTrack() {
        var button = ActionBarButtonViewModel.newBuilder().setTitle("Lyrics").build();
        var command = LyricsButtonPatch.panelCommandFor(button).getInnertubeCommand();
        var action = new LyricsButtonPatch.PanelAction("track-a", "Lyrics", command);
        var actionWithoutTrack = new LyricsButtonPatch.PanelAction("", "Lyrics", command);

        assertTrue(action.canOpenFor("track-a", false));
        assertFalse(action.canOpenFor("track-a", true));
        assertFalse(action.canOpenFor("track-b", false));
        assertFalse(actionWithoutTrack.canOpenFor("", false));
    }
}
