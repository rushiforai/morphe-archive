/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.settings.assistant;

import android.app.Activity;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.assistant.ActivitySettingsAssistantHost;
import app.morphe.extension.assistant.BuiltInSetting;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;

public final class YouTubeSettingsAssistantHost extends ActivitySettingsAssistantHost {
    private static final String SETTINGS_ACTIVITY =
            "com.google.android.apps.youtube.app.settings.SettingsActivity";
    private static final String BACK_EXTRA = "com.google.android.apps.youtube.app.settings.NavigateBackFinishes";
    private static final Set<String> LOOK_SCREEN_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "revanced_preference_screen_general",
            "revanced_preference_screen_navigation_bar",
            "revanced_preference_screen_feed",
            "revanced_preference_screen_player"
    )));

    private static final List<String> EXTRA_APP_WORDS = Collections.unmodifiableList(Arrays.asList(
            "youtube", "video", "videos", "short", "shorts", "player", "playback",
            "quality", "subtitle", "subtitles", "caption", "captions", "channel",
            "playlist", "comment", "feed", "sponsor", "dislike", "thumbnail",
            "title", "miniplayer", "seekbar", "gesture", "swipe", "discord"
    ));

    private static final List<String> EXTRA_STOP_WORDS = Collections.singletonList("youtube");

    public YouTubeSettingsAssistantHost(Activity activity, BaseSearchViewController controller) {
        super(activity, controller);
    }

    @Override
    public String getAppName() {
        return "YouTube";
    }

    @Override
    public Set<String> getLookScreenKeys() {
        return LOOK_SCREEN_KEYS;
    }

    @Override
    public List<String> getExtraAppWords() {
        return EXTRA_APP_WORDS;
    }

    @Override
    public List<String> getExtraStopWords() {
        return EXTRA_STOP_WORDS;
    }

    @Override
    public List<BuiltInSetting> getBuiltInSettings() {
        return YouTubeBuiltInSettings.get(page -> openBuiltIn(SETTINGS_ACTIVITY, page, null, BACK_EXTRA));
    }
}
