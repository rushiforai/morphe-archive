package app.voidhack.extension.applemusic.lyrics;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.voidhack.extension.applemusic.lyrics.LrclibModels.OverrideMode;
import app.voidhack.extension.applemusic.lyrics.LrclibModels.TrackOverride;
import app.voidhack.extension.applemusic.lyrics.LrclibModels.TrackQuery;

final class TrackPickerModel {
    private TrackPickerModel() {}

    static boolean matches(TrackQuery track, String lowerCaseFilter) {
        return lowerCaseFilter.isEmpty() || track.title.toLowerCase(Locale.ROOT).contains(lowerCaseFilter)
                || track.artist.toLowerCase(Locale.ROOT).contains(lowerCaseFilter)
                || track.album.toLowerCase(Locale.ROOT).contains(lowerCaseFilter);
    }

    static Set<String> assign(Map<String, TrackOverride> overrides, List<TrackQuery> tracks,
            OverrideMode mode, long now) {
        Set<String> changed = new HashSet<>();
        for (TrackQuery track : tracks) {
            TrackOverride exact = LrclibMatcher.findExactOverride(overrides, track);
            if (exact != null && (exact.mode == OverrideMode.FORCE_LOCAL_LRC
                    || (exact.mode == OverrideMode.FORCE_LRCLIB_ID && exact.lrclibId > 0L))) {
                // Keep existing explicit local files or pinned LRCLIB entries untouched during bulk auto-assign.
                continue;
            }
            String key = exact != null ? exact.trackKey : track.assignmentKey;
            if (key == null || key.isEmpty()) key = track.trackKey;
            overrides.put(key, new TrackOverride(key, track.title, track.artist,
                    mode, -1L, exact == null ? 0 : exact.offsetMs, now));
            changed.add(key);
        }
        return changed;
    }

    static boolean affected(Map<String, TrackOverride> overrides, Set<String> changed, TrackQuery track) {
        if (track == null || changed == null || changed.isEmpty()) return false;
        for (String key : changed) {
            if (LrclibMatcher.matchesAssignment(overrides, key, track)) return true;
        }
        return false;
    }
}
