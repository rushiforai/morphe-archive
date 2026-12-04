/*
 * Copyright (C) 2026 lavinhoque33
 * https://github.com/MorpheApp/morphe-patches/pull/5606
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.music.patches.misc;

import static app.morphe.extension.music.patches.misc.AlbumSongMatcher.parseLength;
import static app.morphe.extension.music.patches.misc.AlbumSongMatcher.variantWords;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.AUDIO_TYPE;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.VIDEO_TYPE;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.isVideoId;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.musicVideoType;
import static app.morphe.extension.music.patches.misc.EnableAudioVideoSwitchPatch.normalize;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.BiPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the song of a music video, or the music video of a song, when the two are different videos.
 *
 * <p>A pair is accepted by itself only for one recording: the same title, a matching artist, the same kind of
 * version (a live recording or a remix is another recording) and a plausible length. A version the app itself links
 * to the track is taken as it is. Several matches, such as an official video and an official audio, and versions that
 * are only likely the same recording, such as a video that adds the name of the artist in another script to its
 * title, are the caller's to put to the user: nothing here picks between them. Contains no Android code.
 */
final class SongVideoCounterpart {
    /** The search filter of the Songs tab, and of the Videos tab. */
    static final String SONGS_FILTER = "EgWKAQIIAWoKEAkQBRAKEAMQBA==";
    static final String VIDEOS_FILTER = "EgWKAQIQAWoKEAkQBRAKEAMQBA==";

    static final int MAX_CHOICES = 6;

    /** A music video is often longer than its song, with an intro or a scene: seen up to 61 s on a 3:22 song. */
    private static final int MIN_LENGTH_TOLERANCE_SECONDS = 60;
    private static final double LENGTH_TOLERANCE_FRACTION = 0.4;

    private static final String SEPARATOR = "\u2022";
    private static final Pattern BRACKETED = Pattern.compile("[(\\[]([^)\\]]*)[)\\]]");
    private static final Pattern TITLE_SEPARATOR = Pattern.compile("\\s+[-\u2013\u2014|]\\s+");
    private static final Pattern FEATURING_SEGMENT = Pattern.compile(
            "^\\s*(?:feat|ft|featuring|with|prod)\\b.*", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern INLINE_FEATURING = Pattern.compile(
            "\\s+(?:feat|ft|featuring)\\b.*$", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern FEATURING_WORD = Pattern.compile("\\b(?:feat|ft|featuring)\\b",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern NAME_SEPARATOR = Pattern.compile("^[\\s,&+]*$|^\\s*and\\s*$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern YEAR = Pattern.compile("(?:19|20)\\d\\d");

    /** Words of a title that name the upload, not the recording: they never tell two recordings apart. */
    private static final Set<String> UPLOAD_WORDS = Set.of(
            "official", "oficial", "officiel", "officielle", "ufficiale", "offiziell", "offizielle",
            "video", "videoclip", "clip", "mv", "music", "musica", "audio", "lyric", "lyrics", "lyrical",
            "visualizer", "visualiser", "hd", "hq", "uhd", "4k", "8k", "remaster", "remastered", "remasterizado",
            "digital", "explicit", "clean", "version", "album", "single", "mono", "stereo"
    );

    private SongVideoCounterpart() {
    }

    /**
     * One version of a track, as the up next panel or a search result lists it.
     *
     * @param type    The music video type, {@link EnableAudioVideoSwitchPatch#AUDIO_TYPE} for a song.
     * @param artists The artists in the order listed, without separators.
     * @param detail  What the listing says after the artists, the album of a song or the views of a video.
     * @param seconds The length, or 0 when the listing has none.
     */
    record Track(String videoId, String type, String title, List<String> artists, String detail, int seconds) {
        boolean isSong() {
            return AUDIO_TYPE.equals(type);
        }

        String firstArtist() {
            return artists.isEmpty() ? "" : artists.get(0);
        }
    }

    /** The track of the up next panel and the other versions the app links to it. */
    record Panel(@Nullable Track current, List<Track> linked) {
    }

    enum Kind {
        /** No other version found. */
        NONE,
        /** One version that is the same recording. */
        EXACT,
        /** Several versions that are the same recording, or versions that may be, to put to the user. */
        CHOICE
    }

    record Resolution(Kind kind, List<Track> tracks) {
        static final Resolution NONE = new Resolution(Kind.NONE, List.of());

        Track first() {
            return tracks.get(0);
        }
    }

    // region Finding the other version

    /**
     * The type of the other version of a track: a song has a music video and a music video has a song. Any other
     * kind of upload has no counterpart.
     */
    @Nullable
    static String wantedType(Track current) {
        if (AUDIO_TYPE.equals(current.type)) return VIDEO_TYPE;
        if (VIDEO_TYPE.equals(current.type)) return AUDIO_TYPE;
        return null;
    }

    /** The search that lists the wanted type: songs for a song, videos for a music video. */
    static String searchFilter(String wantedType) {
        return AUDIO_TYPE.equals(wantedType) ? SONGS_FILTER : VIDEOS_FILTER;
    }

    /** The version the app links to the track, which is the right one without any further check. */
    @Nullable
    static Track linkedVersion(Panel panel, String wantedType) {
        Track current = panel.current();
        for (Track version : panel.linked()) {
            if (version.type.equals(wantedType) && (current == null || !version.videoId.equals(current.videoId))) {
                return version;
            }
        }
        return null;
    }

    /** The words to search for: the title without what an upload adds to it, and the artist. */
    static String searchQuery(Track current) {
        String core = titleParts(current.title, current.artists).core;
        if (core.isEmpty()) return "";

        String artist = normalize(current.firstArtist());
        return artist.isEmpty() ? core : core + " " + artist;
    }

    /**
     * Picks the other version among the search results.
     *
     * @return One version that is the same recording, the versions to choose from closest in length first, or none.
     */
    static Resolution match(Track current, List<Track> results) {
        String wantedType = wantedType(current);
        if (wantedType == null) return Resolution.NONE;

        Map<String, Track> others = new LinkedHashMap<>();
        for (Track result : results) {
            if (result.type.equals(wantedType) && !result.videoId.equals(current.videoId)) {
                others.putIfAbsent(result.videoId, result);
            }
        }

        List<Track> same = likeliest(current, others.values(), SongVideoCounterpart::sameRecording);
        if (same.size() == 1) return new Resolution(Kind.EXACT, same);
        if (!same.isEmpty()) return new Resolution(Kind.CHOICE, same);

        // Nothing is the same recording for certain: what may be is left to the user.
        List<Track> alike = likeliest(current, others.values(), SongVideoCounterpart::similarRecording);
        return alike.isEmpty() ? Resolution.NONE : new Resolution(Kind.CHOICE, alike);
    }

    /**
     * The versions accepted, at most {@link #MAX_CHOICES}. The ones that credit a featured artist as the track does,
     * or do not as it does not, come first (a song and its version with a guest are two releases), then the closest
     * in length.
     */
    private static List<Track> likeliest(Track current, Iterable<Track> versions,
                                         BiPredicate<Track, Track> accepts) {
        List<Track> accepted = new ArrayList<>();
        for (Track version : versions) {
            if (accepts.test(current, version)) accepted.add(version);
        }

        boolean featured = creditsFeaturedArtist(current.title);
        accepted.sort(Comparator
                .comparingInt((Track version) -> creditsFeaturedArtist(version.title) == featured ? 0 : 1)
                .thenComparingInt(version -> lengthDistance(current, version)));
        return List.copyOf(accepted.subList(0, Math.min(accepted.size(), MAX_CHOICES)));
    }

    private static boolean creditsFeaturedArtist(String title) {
        return FEATURING_WORD.matcher(title).find();
    }

    private static int lengthDistance(Track current, Track other) {
        // A version with no length is the last to be offered.
        if (current.seconds <= 0 || other.seconds <= 0) return Integer.MAX_VALUE;

        return Math.abs(current.seconds - other.seconds);
    }

    // endregion

    // region Same recording

    static boolean sameRecording(Track current, Track other) {
        if (!sharesArtist(current.artists, other.artists) || !similarLength(current.seconds, other.seconds)) {
            return false;
        }

        TitleParts left = titleParts(current.title, current.artists);
        TitleParts right = titleParts(other.title, other.artists);
        return !left.core.isEmpty() && left.core.equals(right.core) && left.qualifiers.equals(right.qualifiers);
    }

    /**
     * The same artist, kind of version and plausible length, and a title that holds the other title: a music video
     * that adds the artist or another language to the name of the song. Likely, not certain.
     */
    static boolean similarRecording(Track current, Track other) {
        if (!sharesArtist(current.artists, other.artists) || !similarLength(current.seconds, other.seconds)) {
            return false;
        }
        if (!variantWords(current.title).equals(variantWords(other.title))) return false;

        String left = contentWords(current.title);
        String right = contentWords(other.title);
        return containsWords(left, right) || containsWords(right, left);
    }

    private static String contentWords(String title) {
        StringBuilder words = new StringBuilder();
        for (String word : normalize(title).split(" ")) {
            if (word.isEmpty() || UPLOAD_WORDS.contains(word) || YEAR.matcher(word).matches()) continue;

            if (words.length() > 0) words.append(' ');
            words.append(word);
        }
        return words.toString();
    }

    private static boolean containsWords(String text, String words) {
        return !words.isEmpty() && (" " + text + " ").contains(" " + words + " ");
    }

    private static boolean sharesArtist(List<String> left, List<String> right) {
        for (String name : left) {
            String comparable = normalize(name);
            if (comparable.isEmpty()) continue;

            for (String other : right) {
                if (comparable.equals(normalize(other))) return true;
            }
        }
        return false;
    }

    /** An unknown length is no reason to refuse a version. */
    static boolean similarLength(int firstSeconds, int secondSeconds) {
        if (firstSeconds <= 0 || secondSeconds <= 0) return true;

        double tolerance = Math.max(MIN_LENGTH_TOLERANCE_SECONDS,
                LENGTH_TOLERANCE_FRACTION * Math.min(firstSeconds, secondSeconds));
        return Math.abs(firstSeconds - secondSeconds) <= tolerance;
    }

    /**
     * What a title says: the name of the song, and what sets this recording apart (a live recording, a remix, an
     * acoustic version, a version named in brackets) without what only names the upload (official video, lyrics,
     * remaster, featured artists).
     */
    record TitleParts(String core, Set<String> qualifiers) {
    }

    static TitleParts titleParts(@Nullable String title, List<String> artists) {
        String text = title == null ? "" : title;

        List<String> segments = new ArrayList<>();
        Matcher bracketed = BRACKETED.matcher(text);
        while (bracketed.find()) segments.add(bracketed.group(1));

        String[] pieces = TITLE_SEPARATOR.split(BRACKETED.matcher(text).replaceAll(" ").trim());
        // Videos are often named "Artist - Title".
        int first = pieces.length > 1 && namesArtist(pieces[0], artists) ? 1 : 0;
        String main = INLINE_FEATURING.matcher(pieces[first]).replaceAll("");
        segments.addAll(Arrays.asList(pieces).subList(first + 1, pieces.length));

        Set<String> qualifiers = new TreeSet<>(variantWords(text));
        for (String segment : segments) {
            if (FEATURING_SEGMENT.matcher(segment).matches()) continue;

            for (String word : normalize(segment).split(" ")) {
                if (!word.isEmpty() && !UPLOAD_WORDS.contains(word) && !YEAR.matcher(word).matches()) {
                    qualifiers.add(word);
                }
            }
        }
        return new TitleParts(normalize(main), qualifiers);
    }

    /** The piece before the first dash names the artist, or all of them, as in "Artist - Title". */
    private static boolean namesArtist(String piece, List<String> artists) {
        String comparable = normalize(piece);
        if (comparable.isEmpty()) return false;

        List<String> names = new ArrayList<>();
        for (String artist : artists) {
            String name = normalize(artist);
            if (comparable.equals(name)) return true;
            names.add(name);
        }
        return comparable.equals(String.join(" ", names));
    }

    // endregion

    // region Reading the responses

    /**
     * Reads the up next panel of a track. A track with other versions is listed with them in one wrapper, the
     * primary version and its counterparts.
     */
    static Panel readPanel(JSONObject response, String videoId) {
        List<JSONObject> wrappers = new ArrayList<>();
        collect(response, "playlistPanelVideoWrapperRenderer", wrappers);
        for (JSONObject wrapper : wrappers) {
            List<Track> versions = wrapperVersions(wrapper);
            Track current = null;
            List<Track> others = new ArrayList<>();
            for (Track version : versions) {
                if (videoId.equals(version.videoId)) current = version;
                else others.add(version);
            }
            if (current != null) return new Panel(current, others);
        }

        List<JSONObject> rows = new ArrayList<>();
        collect(response, "playlistPanelVideoRenderer", rows);
        for (JSONObject row : rows) {
            Track track = panelTrack(row);
            if (track != null && videoId.equals(track.videoId)) return new Panel(track, List.of());
        }
        return new Panel(null, List.of());
    }

    private static List<Track> wrapperVersions(JSONObject wrapper) {
        List<Track> versions = new ArrayList<>();
        addVersion(versions, child(wrapper, "primaryRenderer", "playlistPanelVideoRenderer"));

        JSONArray counterparts = wrapper.optJSONArray("counterpart");
        for (int i = 0; counterparts != null && i < counterparts.length(); i++) {
            addVersion(versions, child(counterparts.optJSONObject(i),
                    "counterpartRenderer", "playlistPanelVideoRenderer"));
        }
        return versions;
    }

    private static void addVersion(List<Track> versions, @Nullable JSONObject row) {
        Track track = panelTrack(row);
        if (track != null) versions.add(track);
    }

    @Nullable
    static Track panelTrack(@Nullable JSONObject row) {
        if (row == null) return null;

        String videoId = row.optString("videoId", "");
        if (!isVideoId(videoId)) return null;

        JSONObject endpoint = child(row, "navigationEndpoint", "watchEndpoint");
        List<List<String>> byline = segments(runs(row.optJSONObject("longBylineText")));
        return new Track(videoId,
                endpoint == null ? "" : musicVideoType(endpoint),
                joinedRuns(row.optJSONObject("title")),
                artists(byline),
                detail(byline),
                parseLength(firstRun(row.optJSONObject("lengthText"))));
    }

    /** The versions a search lists as results, each with the artists, the detail and the length of its row. */
    static List<Track> searchTracks(JSONObject response) {
        List<JSONObject> rows = new ArrayList<>();
        collect(response, "musicResponsiveListItemRenderer", rows);

        List<Track> tracks = new ArrayList<>();
        for (JSONObject row : rows) {
            JSONArray columns = row.optJSONArray("flexColumns");
            if (columns == null || columns.length() < 2) continue;

            JSONArray titleRuns = columnRuns(columns, 0);
            JSONObject titleRun = titleRuns.optJSONObject(0);
            JSONObject endpoint = child(titleRun, "navigationEndpoint", "watchEndpoint");
            if (endpoint == null) continue;

            String videoId = endpoint.optString("videoId", "");
            if (!isVideoId(videoId)) continue;

            List<List<String>> byline = segments(columnRuns(columns, 1));
            // Artists, what follows them, the length.
            int seconds = byline.size() > 2 ? parseLength(String.join("", byline.get(byline.size() - 1))) : 0;
            tracks.add(new Track(videoId, musicVideoType(endpoint), joinedRuns(titleRuns), artists(byline),
                    detail(byline), seconds));
        }
        return tracks;
    }

    /** The runs of a line split at its separators: the artists, then what follows them, then the length. */
    private static List<List<String>> segments(JSONArray runs) {
        List<List<String>> segments = new ArrayList<>();
        List<String> segment = new ArrayList<>();
        for (int i = 0; i < runs.length(); i++) {
            JSONObject run = runs.optJSONObject(i);
            String text = run == null ? "" : run.optString("text", "");
            if (SEPARATOR.equals(text.trim())) {
                segments.add(segment);
                segment = new ArrayList<>();
            } else {
                segment.add(text);
            }
        }
        segments.add(segment);
        return segments;
    }

    private static List<String> artists(List<List<String>> byline) {
        List<String> artists = new ArrayList<>();
        for (String run : byline.get(0)) {
            String name = run.trim();
            if (!name.isEmpty() && !NAME_SEPARATOR.matcher(run).matches()) artists.add(name);
        }
        return artists;
    }

    private static String detail(List<List<String>> byline) {
        return byline.size() > 1 ? String.join("", byline.get(1)).trim() : "";
    }

    // endregion

    // region JSON

    @Nullable
    private static JSONObject child(@Nullable JSONObject object, String... names) {
        for (String name : names) {
            if (object == null) return null;
            object = object.optJSONObject(name);
        }
        return object;
    }

    private static void collect(Object node, String name, List<JSONObject> out) {
        if (node instanceof JSONObject object) {
            JSONObject match = object.optJSONObject(name);
            if (match != null) {
                out.add(match);
                return;
            }
            Iterator<String> keys = object.keys();
            while (keys.hasNext()) collect(object.opt(keys.next()), name, out);
        } else if (node instanceof JSONArray array) {
            for (int i = 0; i < array.length(); i++) collect(array.opt(i), name, out);
        }
    }

    private static JSONArray runs(@Nullable JSONObject text) {
        JSONArray runs = text == null ? null : text.optJSONArray("runs");
        return runs == null ? new JSONArray() : runs;
    }

    private static String joinedRuns(@Nullable JSONObject text) {
        return joinedRuns(runs(text));
    }

    private static String joinedRuns(JSONArray runs) {
        StringBuilder joined = new StringBuilder();
        for (int i = 0; i < runs.length(); i++) {
            JSONObject run = runs.optJSONObject(i);
            if (run != null) joined.append(run.optString("text", ""));
        }
        return joined.toString();
    }

    private static String firstRun(@Nullable JSONObject text) {
        JSONObject run = runs(text).optJSONObject(0);
        return run == null ? "" : run.optString("text", "");
    }

    private static JSONArray columnRuns(JSONArray columns, int index) {
        JSONObject column = columns.optJSONObject(index);
        JSONObject renderer = column == null
                ? null
                : column.optJSONObject("musicResponsiveListItemFlexColumnRenderer");
        return runs(renderer == null ? null : renderer.optJSONObject("text"));
    }

    // endregion
}
