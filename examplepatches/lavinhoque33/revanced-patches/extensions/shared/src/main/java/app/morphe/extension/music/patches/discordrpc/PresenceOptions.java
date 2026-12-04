/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.discordrpc;

/**
 * What the user chose to show in the presence, read once for each update. Blank templates and labels
 * are already replaced by their defaults.
 */
final class PresenceOptions {
    final DiscordRpcPatch.ActivityName activityName;
    final String detailsTemplate;
    final String stateTemplate;
    final boolean showTimestamps;
    final boolean showAlbum;
    final boolean showButtons;
    final String buttonLabel;
    final boolean hideWhenPaused;

    PresenceOptions(DiscordRpcPatch.ActivityName activityName, String detailsTemplate, String stateTemplate,
                    boolean showTimestamps, boolean showAlbum, boolean showButtons, String buttonLabel,
                    boolean hideWhenPaused) {
        this.activityName = activityName;
        this.detailsTemplate = detailsTemplate;
        this.stateTemplate = stateTemplate;
        this.showTimestamps = showTimestamps;
        this.showAlbum = showAlbum;
        this.showButtons = showButtons;
        this.buttonLabel = buttonLabel;
        this.hideWhenPaused = hideWhenPaused;
    }

    /**
     * @param playing If the track plays.
     * @param stopped If playback ended or failed, which shows nothing even when paused tracks are shown.
     * @return If the track is shown in the presence.
     */
    boolean shows(boolean playing, boolean stopped) {
        return !stopped && (playing || !hideWhenPaused);
    }
}
