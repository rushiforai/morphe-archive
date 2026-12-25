package app.voidhack.extension.applemusic.lyrics;

import android.content.Context;

import java.util.concurrent.ConcurrentHashMap;

final class LrclibStrings {
    private static final ConcurrentHashMap<String, Integer> ID_CACHE = new ConcurrentHashMap<>();

    private LrclibStrings() {}

    static int id(Context context, String type, String name) {
        if (context == null || type == null || name == null) return 0;
        String key = type + ':' + name;
        Integer cached = ID_CACHE.get(key);
        if (cached != null) return cached;
        int resolved = context.getResources().getIdentifier(name, type, context.getPackageName());
        ID_CACHE.putIfAbsent(key, resolved);
        return resolved;
    }

    static String text(Context context, String key, Object... args) {
        if (context == null) return key;
        int resId = id(context, "string", "voidhack_lrclib_" + key);
        if (resId == 0) {
            return fallback(key, args);
        }
        try {
            return args.length == 0 ? context.getString(resId) : context.getString(resId, args);
        } catch (RuntimeException ignored) {
            return fallback(key, args);
        }
    }

    private static String fallback(String key, Object... args) {
        switch (key) {
            case "playback_scope": return "Playback scope";
            case "predetermined_only": return "Only predetermined tracks";
            case "scope_both": return "Use local lyrics and LRCLIB only for tracks you choose. Other tracks use Apple Music lyrics. External warnings, pills, badges and source menus are hidden during playback.";
            case "scope_local": return "Use local lyrics only for tracks you choose. Other tracks use Apple Music lyrics. External warnings, pills, badges and source menus are hidden during playback.";
            case "scope_lrclib": return "Use LRCLIB only for tracks you choose. Other tracks use Apple Music lyrics. External warnings, pills, badges and source menus are hidden during playback.";
            case "predetermined_tracks": return "Predetermined tracks";
            case "tracks_unset": return "No tracks set";
            case "one_track": return "1 track";
            case "track_count": return String.format("%1$d tracks", args);
            case "predetermined_tip": return "Hold the lyrics button to open Lyrics settings. Choose a song in Predetermined tracks to change its source.";
            case "add_track": return "Add tracks";
            case "predetermined_empty": return "Choose songs from your library or recently played tracks.";
            case "clear_predetermined": return "Clear all predetermined tracks";
            case "match_recording": return "This recording";
            case "match_metadata": return "Matches title and artist";
            case "match_title": return "Matches title only";
            case "source_unavailable": return "No active source for this assignment";
            case "auto_folder": return "Automatic (local folder)";
            case "override_external_auto": return "Automatic (available external sources)";
            case "auto_external": return "Automatic (local folder / LRCLIB)";
            case "currently_playing": return "Now Playing";
            case "recent_tracks": return "Recent";
            case "filter_tracks": return "Search songs, artists or albums";
            case "already_set": return "Set";
            case "library_tab": return "Library";
            case "clear_filter": return "Clear search";
            case "library_loading": return "Loading library…";
            case "library_empty": return "No songs available. Sync your library, then try again.";
            case "recent_empty": return "Recently played songs will appear here.";
            case "no_tracks_found": return "No matching songs";
            case "library_retry": return "Retry";
            case "picker_one_song": return String.format("%1$s song", args);
            case "picker_song_count": return String.format("%1$s songs", args);
            case "picker_filtered_count": return String.format("%1$s / %2$s", args);
            case "picker_multiple": return "Select multiple";
            case "picker_select_all": return "Select all";
            case "picker_clear": return "Clear";
            case "picker_cancel": return "Cancel";
            case "picker_add_one": return String.format("Add %1$s track", args);
            case "picker_add": return String.format("Add %1$s tracks", args);
            case "picker_source": return "Lyrics source";
            case "track_settings": return "Track lyrics settings";
            case "settings_category": return "LRCLIB lyrics";
            case "settings_entry": return "LRCLIB lyrics settings";
            case "settings_title": return "LRCLIB lyrics";
            case "settings_category_local": return "Local lyrics";
            case "settings_entry_local": return "Local lyrics settings";
            case "settings_title_local": return "Local lyrics";
            case "settings_entry_lyrics":
            case "settings_title_lyrics": return "Lyrics settings";
            case "keep_controls_visible": return "Keep playback controls visible";
            case "keep_controls_visible_summary": return "Prevents playback controls from fading out automatically while lyrics are displayed.";
            case "frame_rate_limit": return "Lyrics frame rate limit";
            case "frame_rate_off": return "OFF (default)";
            case "frame_rate_fps": return String.format("%1$d fps", args);
            case "frame_rate_limit_summary": return "When enabled, syllable-synced lyrics use the selected limit and line-synced lyrics use 60 fps. Lower frame rates may save power.";
            case "badge_short": return "LRC";
            case "badge_ttml_short": return "TTML";
            case "pill_official": return "Official";
            case "pill_lrclib": return "LRCLIB";
            case "pill_local": return "Local lyrics";
            case "pill_loading": return "LRCLIB…";
            case "pill_loading_local": return "Local…";
            case "pill_search": return "Search LRCLIB";
            case "pill_add_local": return "Load lyrics";
            case "instrumental_message": return "Instrumental track (LRCLIB)";
            case "not_found_message": return "No lyrics found on LRCLIB\nTap to search, paste lyrics, or load a file";
            case "not_found_message_lrclib_only": return "No lyrics found on LRCLIB\nTap to search manually";
            case "not_found_message_local_only": return "No local lyrics found\nTap to paste lyrics or load a file";
            case "local_invalid_ttml": return "Could not read the Apple TTML, or it contains no lyrics.";
            case "paste_lyrics_status_ttml": return args.length == 0 ? "TTML" : String.format("TTML · %1$d lines", args);
            case "sheet_title": return "Lyrics source";
            case "back": return "Back";
            case "close": return "Close";
            default: return key;
        }
    }
}
