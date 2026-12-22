/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/2625
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.music.patches.lyrics;

import android.content.Context;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

import app.morphe.extension.music.patches.lyrics.SkipSegments;
import app.morphe.extension.music.patches.lyrics.CreditInfo;
import app.morphe.extension.music.patches.lyrics.Lyrics;
import app.morphe.extension.music.patches.lyrics.LyricsLine;
import app.morphe.extension.music.patches.lyrics.TrackInfo;
import app.morphe.extension.music.patches.lyrics.Word;
import app.morphe.extension.music.patches.lyrics.requests.LrcParser;
import app.morphe.extension.music.patches.lyrics.TTMLGenerator;
import app.morphe.extension.shared.utils.DownloadsFolder;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;

/**
 * Saves raw lyrics text to the device's Downloads directory via MediaStore.
 * No storage permissions required on API 29+.
 */
public final class LyricsFileSaver {

    private LyricsFileSaver() {
    }

    @Nullable
    public static String save(Context context, TrackInfo track, Lyrics lyrics,
                              @Nullable CreditInfo creditInfo,
                              @Nullable List<String> translatedLines,
                              @Nullable List<LyricsLine> romanizedLines,
                              @Nullable String translatedLang,
                              @Nullable String romanizedLang,
                              int lyricOffsetMs,
                              @Nullable List<SkipSegments.Seg> segs) {
        try {
            return saveUnchecked(context, track, lyrics, creditInfo,
                    translatedLines, romanizedLines, translatedLang, romanizedLang,
                    lyricOffsetMs, segs);
        } catch (Exception ex) {
            Logger.printException(() -> "save failure", ex);
            return null;
        }
    }

    @Nullable
    private static String saveUnchecked(Context context, TrackInfo track, Lyrics lyrics,
                                        @Nullable CreditInfo creditInfo,
                                        @Nullable List<String> translatedLines,
                                        @Nullable List<LyricsLine> romanizedLines,
                                        @Nullable String translatedLang,
                                        @Nullable String romanizedLang,
                                        int lyricOffsetMs,
                                        @Nullable List<SkipSegments.Seg> segs) {
        String primaryPath = saveSource(context, track, lyrics);
        if (primaryPath == null) {
            return null;
        }

        String ttmlContent = TTMLGenerator.generate(lyrics, track, creditInfo,
                translatedLines, romanizedLines, translatedLang, romanizedLang,
                lyricOffsetMs, segs);
        if (ttmlContent != null && !ttmlContent.isEmpty()) {
            writeFile(context, track, lyrics, ttmlContent, "ttml", true);
        }

        return primaryPath;
    }

    private static String saveSource(Context context, TrackInfo track, Lyrics lyrics) {
        String content = lyrics.rawFormat();
        String formatType = lyrics.formatType();

        if (content == null || content.isEmpty()) {
            if (lyrics.lines() == null || lyrics.lines().isEmpty()) {
                return null;
            }

            if ("krc".equals(formatType)) {
                content = rebuildKrc(lyrics.lines());
            } else if ("lrc".equals(formatType)) {
                content = rebuildLrc(lyrics.lines());
            } else if ("lyl".equals(formatType)) {
                content = rebuildLyricifyLines(lyrics.lines());
            } else if ("lys".equals(formatType)) {
                content = rebuildLyricifySyllable(lyrics.lines());
            } else if ("dzr.json".equals(formatType)) {
                content = rebuildDzrJson(lyrics.lines());
            } else if ("wsy".equals(formatType)) {
                return null;
            } else {
                content = rebuildPlainText(lyrics.lines());
                formatType = "txt";
            }
        }

        if (formatType == null || formatType.isEmpty()) {
            formatType = "txt";
        }

        return writeFile(context, track, lyrics, content, formatType, false);
    }

    @Nullable
    private static String writeFile(Context context, TrackInfo track, Lyrics lyrics,
                                    String content, String formatType, boolean isGenerated) {
        if (content == null || content.isEmpty()) {
            return null;
        }

        return DownloadsFolder.save(context, ResourceUtils.getString("morphe_custom_branding_name_entry_2"),
                fileName(track, lyrics, formatType, isGenerated), getMimeType(formatType), content);
    }

    private static String rebuildKrc(List<LyricsLine> lines) {
        StringBuilder sb = new StringBuilder(50 * lines.size());
        for (LyricsLine line : lines) {
            final long lineDuration = line.endTimeMs() - line.startTimeMs();
            sb.append('[').append(line.startTimeMs()).append(',').append(lineDuration).append(']');
            List<Word> words = line.words();
            if (words != null && !words.isEmpty()) {
                for (int i = 0, size = words.size(); i < size; i++) {
                    Word word = words.get(i);
                    final long offset = word.startMs() - line.startTimeMs();
                    final long wordDuration = word.endMs() - word.startMs();
                    sb.append('<').append(offset).append(',').append(wordDuration).append(",0>").append(word.text());
                }
            } else {
                sb.append(line.text());
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static String rebuildLrc(List<LyricsLine> lines) {
        StringBuilder sb = new StringBuilder(50 * lines.size());
        for (LyricsLine line : lines) {
            sb.append('[')
                    .append(LrcParser.formatCentiseconds(line.startTimeMs()))
                    .append(']')
                    .append(line.text())
                    .append('\n');
        }
        return sb.toString();
    }

    private static String rebuildLyricifyLines(List<LyricsLine> lines) {
        StringBuilder sb = new StringBuilder();
        sb.append("[type:LyricifyLines]\n");
        for (LyricsLine line : lines) {
            sb.append('[').append(line.startTimeMs())
                    .append(',').append(line.endTimeMs())
                    .append(']').append(line.text())
                    .append('\n');
        }
        return sb.toString();
    }

    private static String rebuildLyricifySyllable(List<LyricsLine> lines) {
        StringBuilder sb = new StringBuilder();
        sb.append("[from:AppleSyllable]\n");
        for (int i = 0; i < lines.size(); i++) {
            LyricsLine line = lines.get(i);
            sb.append('[').append(i + 1).append(']');
            if (line.hasWords()) {
                List<Word> words = line.words();
                for (int j = 0; j < words.size(); j++) {
                    Word word = words.get(j);
                    long durMs = word.endMs() - word.startMs();
                    sb.append(word.text())
                            .append('(').append(word.startMs())
                            .append(',').append(durMs).append(')');
                }
            } else {
                sb.append(line.text());
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private static String rebuildPlainText(List<LyricsLine> lines) {
        StringBuilder sb = new StringBuilder(50 * lines.size());
        for (int i = 0, size = lines.size(); i < size; i++) {
            if (i > 0) sb.append('\n');
            sb.append(lines.get(i).text());
        }
        return sb.toString();
    }

    private static String rebuildDzrJson(List<LyricsLine> lines) {
        JSONArray arr = new JSONArray();
        for (LyricsLine line : lines) {
            JSONObject obj = new JSONObject();
            try {
                final long ms = line.startTimeMs();
                obj.put("lrcTimestamp", "[" + LrcParser.formatCentiseconds(ms) + "]");
                obj.put("line", line.text());
                obj.put("milliseconds", ms);
                obj.put("duration", line.endTimeMs() - line.startTimeMs());
                arr.put(obj);
            } catch (Exception ex) {
                Logger.printDebug(() -> "rebuildDzrJson failure", ex);
            }
        }
        return arr.toString();
    }

    private static String fileName(TrackInfo track, Lyrics lyrics, String formatType, boolean isGenerated) {
        String name = DownloadsFolder.sanitizeFileName(track.artist() + " - " + track.title());
        String provider;
        if (isGenerated && "ttml".equals(formatType)) {
            provider = "Morphe";
        } else {
            provider = DownloadsFolder.sanitizeFileName(lyrics.providerName());
        }
        if (!provider.isEmpty()) {
            name += " [" + provider + "]";
        }
        return name + "." + formatType;
    }

    private static String getMimeType(String formatType) {
        return switch (formatType) {
            case "ttml" -> "application/ttml+xml";
            case "lyricsfile.yaml" -> "text/yaml";
            case "json", "mxm.json", "sp.json", "dzr.json", "ytm.json" -> "application/json";
            case "plain", "txt" -> "text/plain";
            default -> "application/octet-stream";
        };
    }
}
