package io.github.liongalahad.nuviotv.extension.shared.playback;

import android.net.Uri;

import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Describes a local text track in the native player's language and track selector. */
public final class SidecarSubtitleTrack {
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{M}\\p{N}]+");
    private static final Pattern TRAILING_MARKER = Pattern.compile(
            "(?i)default|forced|sdh|cc|captions?|closed|hearing|impaired|subs?|subtitles?|"
                    + "full|signs|and|songs|commentary|[0-9]{1,3}");
    private static final Pattern FORCED = Pattern.compile("(?i)(?:^|[^a-z0-9])forced(?:$|[^a-z0-9])");
    private static final Pattern CAPTIONS = Pattern.compile("(?i)(?:^|[^a-z0-9])(?:sdh|cc|hearing[ ._-]*impaired)(?:$|[^a-z0-9])");

    private SidecarSubtitleTrack() {}

    public static MediaItem.SubtitleConfiguration configuration(
            Uri uri, String videoName, String subtitleName, boolean onlySidecar) {
        String video = stem(videoName);
        String subtitle = stem(subtitleName);
        String tags = tagsAfterTitle(video, subtitle);
        Matcher words = WORD.matcher(tags);
        List<Integer> starts = new ArrayList<>();
        List<Integer> ends = new ArrayList<>();
        while (words.find()) {
            starts.add(words.start());
            ends.add(words.end());
        }
        int count = starts.size();
        String language = null;
        boolean hearingImpaired = false;
        while (count > 0) {
            String last = tags.substring(starts.get(count - 1), ends.get(count - 1));
            boolean marker = TRAILING_MARKER.matcher(last).matches();
            if (marker && !Character.isDigit(last.charAt(0))) {
                count--;
                continue;
            }
            // HI by itself is Hindi. After another language it marks a hearing-impaired track.
            if (last.equalsIgnoreCase("hi") && count > 1) {
                language = trailingLanguage(tags, starts, ends, count - 1);
                if (language != null) {
                    hearingImpaired = true;
                    break;
                }
            }
            language = trailingLanguage(tags, starts, ends, count);
            if (language != null || !marker) break;
            count--;
        }
        boolean forced = FORCED.matcher(tags).find();
        // The native auto-selector inspects this ID after exhausting the user's preferred tracks.
        String fallbackId = onlySidecar && language == null && !forced
                ? LocalSidecarSelection.TRACK_ID_PREFIX + Integer.toHexString(uri.hashCode()) : null;
        return new MediaItem.SubtitleConfiguration.Builder(uri)
                .setMimeType(mimeType(subtitleName))
                .setLanguage(language)
                .setLabel(subtitleName)
                .setId(fallbackId)
                .setSelectionFlags(forced ? C.SELECTION_FLAG_FORCED : 0)
                .setRoleFlags(hearingImpaired || CAPTIONS.matcher(tags).find() ? C.ROLE_FLAG_CAPTION : 0)
                .build();
    }

    private static String tagsAfterTitle(String video, String subtitle) {
        Matcher title = WORD.matcher(video);
        Matcher candidate = WORD.matcher(subtitle);
        int end = 0;
        while (title.find()) {
            if (!candidate.find() || !title.group().equalsIgnoreCase(candidate.group())) return subtitle;
            end = candidate.end();
        }
        return subtitle.substring(end);
    }

    private static String trailingLanguage(String tags, List<Integer> starts, List<Integer> ends, int count) {
        // Longest first so pt_BR and Latin American Spanish retain their regional meaning.
        for (int i = Math.max(0, count - 3); i < count; i++) {
            String phrase = tags.substring(starts.get(i), ends.get(count - 1));
            String language = SidecarLanguage.languageTag(phrase);
            if (language != null) return language;
        }
        return null;
    }

    private static String stem(String name) {
        if (name == null) return "";
        int dot = name.lastIndexOf('.');
        return Normalizer.normalize(dot > 0 ? name.substring(0, dot) : name, Normalizer.Form.NFC);
    }

    @androidx.annotation.OptIn(markerClass = androidx.media3.common.util.UnstableApi.class)
    private static String mimeType(String name) {
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        switch (extension) {
            case "srt": return MimeTypes.APPLICATION_SUBRIP;
            case "vtt":
            case "webvtt": return MimeTypes.TEXT_VTT;
            case "ass":
            case "ssa": return MimeTypes.TEXT_SSA;
            case "ttml":
            case "dfxp": return MimeTypes.APPLICATION_TTML;
            default: return MimeTypes.TEXT_UNKNOWN;
        }
    }
}
