/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5927
 *
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.music.settings.assistant;

import android.app.Activity;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import app.morphe.extension.assistant.ActivitySettingsAssistantHost;
import app.morphe.extension.assistant.BuiltInSetting;
import app.morphe.extension.shared.settings.search.BaseSearchViewController;

public final class MusicSettingsAssistantHost extends ActivitySettingsAssistantHost {
    private static final String MAIN_ACTIVITY = "com.google.android.apps.youtube.music.activities.MusicActivity";
    private static final String SETTINGS_ACTIVITY =
            "com.google.android.apps.youtube.music.settings.SettingsCompatActivity";
    private static final String SETTINGS_HEADERS =
            "com.google.android.apps.youtube.music.settings.fragment.SettingsHeadersFragment";
    private static final String BACK_EXTRA = ":android:no_headers";
    private static final Set<String> LOOK_SCREEN_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "revanced_preference_screen_general",
            "revanced_preference_screen_action_bar",
            "revanced_preference_screen_navigation",
            "revanced_preference_screen_feed"
    )));

    private static final List<String> EXTRA_APP_WORDS = Collections.unmodifiableList(Arrays.asList(
            "music", "song", "songs", "album", "artist", "playlist", "lyrics",
            "player", "playback", "quality", "video", "sponsor", "dislike",
            "scrobbling", "discord", "feed", "tab", "ads"
    ));

    private static final List<String> EXTRA_STOP_WORDS = Collections.unmodifiableList(
            Arrays.asList("youtube", "music"));

    public MusicSettingsAssistantHost(Activity activity, BaseSearchViewController controller) {
        super(activity, controller);
    }

    public static boolean isMusic(Activity activity) {
        return canLoadClass(activity, MAIN_ACTIVITY);
    }

    @Override
    public String getAppName() {
        return "YouTube Music";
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
        return MusicBuiltInSettings.get(page -> openBuiltIn(SETTINGS_ACTIVITY, page, SETTINGS_HEADERS, BACK_EXTRA));
    }
}
