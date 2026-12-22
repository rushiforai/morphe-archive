/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6700
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.lyrics;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import app.morphe.extension.music.patches.lyrics.requests.LrcParser;
import app.morphe.extension.music.patches.lyrics.requests.TtmlParser;
import app.morphe.extension.shared.utils.Logger;

/**
 * The lyrics of the songs that have a stream copy, one entry per copy id. They sit apart from {@link LyricsCache},
 * so neither its trimming nor Clear stored lyrics removes what a downloaded song needs with no network. An entry
 * leaves with its copy.
 */
public final class DownloadedLyricsStore {

    /** How much the store holds. */
    public record Stats(long bytes, int songs) {
    }

    private static final String LRC_SUFFIX = ".lrc";
    private static final String RAW_SUFFIX = ".raw";
    private static final String ROMBED_SUFFIX = ".rombed.txt";
    private static final String SECTIONS_SUFFIX = ".sec.txt";
    private static final String TRANS_SEGMENT = ".trans.";
    private static final String TXT_SUFFIX = ".txt";
    private static final String TEMPORARY_SUFFIX = ".tmp";
    private static final String TTML_FORMAT_TYPE = "ttml";

    private DownloadedLyricsStore() {
    }

    public static boolean contains(@Nullable String copyId) {
        File file = lyricsFile(copyId);
        return file != null && file.isFile();
    }

    /** The saved lyrics of a copy with the translations and romanization saved beside them, or null. */
    @Nullable
    public static Lyrics load(@Nullable String copyId) {
        File file = lyricsFile(copyId);
        if (file == null || !file.isFile()) {
            return null;
        }

        try {
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            if (lines.isEmpty()) {
                return null;
            }

            LyricsCache.Header header = LyricsCache.parseHeaders(lines, 0);
            if (header.notFound()) {
                return null;
            }

            // An LRC line cannot hold a reading on the word, so a TTML answer is read back from its own text.
            String rawFormat = LyricsCache.readRaw(file);
            if (TTML_FORMAT_TYPE.equals(header.formatType()) && rawFormat != null && !rawFormat.isEmpty()) {
                Lyrics reread = TtmlParser.ttmlToLyrics(rawFormat, header.provider(), header.sourceUrl());
                if (reread != null && !reread.isEmpty()) {
                    return withSidecars(file, reread, header.credits(), header.about());
                }
            }

            String content = String.join("\n", lines.subList(header.contentStart(), lines.size()));
            List<LyricsLine> parsed = header.synced() ? LrcParser.parseSynced(content) : LrcParser.parsePlain(content);
            if (parsed.isEmpty()) {
                return null;
            }

            return new Lyrics(parsed, header.provider(), header.synced(),
                    aligned(readLineList(sidecar(file, ROMBED_SUFFIX)), parsed.size()),
                    aligned(readTranslations(file), parsed.size()),
                    null, header.songwriters(), header.credits(), rawFormat, header.formatType(),
                    header.sourceUrl(), header.about(), null);
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not load the downloaded lyrics of " + copyId, ex);
            return null;
        }
    }

    /** Saves the lyrics of a copy with the romanization and translations they carry. */
    public static void save(@Nullable String copyId, @Nullable Lyrics lyrics) {
        write(copyId, lyrics, false);
    }

    /**
     * Saves other lyrics for a copy. What was saved beside the earlier ones describes their lines, so it goes, but
     * only after the new file is in place: a failed write keeps the earlier lyrics whole.
     */
    public static void replace(@Nullable String copyId, @Nullable Lyrics lyrics) {
        write(copyId, lyrics, true);
    }

    private static void write(@Nullable String copyId, @Nullable Lyrics lyrics, boolean replaceSidecars) {
        if (lyrics == null || lyrics == Lyrics.NOT_FOUND || lyrics.isEmpty()) {
            return;
        }
        File file = lyricsFile(copyId);
        if (file == null) {
            return;
        }

        try {
            List<String> fileLines = new ArrayList<>();
            LyricsCache.appendLyrics(fileLines, lyrics, copyId);
            writeAtomically(file, String.join("\n", fileLines).getBytes(StandardCharsets.UTF_8));
            LyricsCache.writeRaw(file, lyrics.rawFormat());

            if (replaceSidecars) {
                deleteSidecars(file);
            }
            writeEmbeddedSidecars(file, lyrics);
        } catch (IOException ex) {
            Logger.printDebug(() -> "Could not save the downloaded lyrics of " + copyId, ex);
        }
    }

    private static void writeEmbeddedSidecars(File file, Lyrics lyrics) throws IOException {
        if (LyricsMerge.hasText(lyrics.romanization())) {
            writeLines(sidecar(file, ROMBED_SUFFIX), texts(lyrics.romanization()));
        }

        Map<String, List<LyricsLine>> translations = lyrics.translations();
        if (translations == null) {
            return;
        }
        for (Map.Entry<String, List<LyricsLine>> entry : translations.entrySet()) {
            if (LyricsMerge.hasText(entry.getValue())) {
                writeLines(translationFile(file, entry.getKey()), texts(entry.getValue()));
            }
        }
    }

    /** Everything saved beside the lyrics except their raw text, which the new write has just replaced. */
    private static void deleteSidecars(File file) {
        String rawName = file.getName() + RAW_SUFFIX;
        String prefix = file.getName() + ".";
        File[] sidecars = file.getParentFile().listFiles((dir, name) ->
                name.startsWith(prefix) && !name.equals(rawName));
        if (sidecars == null) {
            return;
        }
        for (File sidecar : sidecars) {
            sidecar.delete();
        }
    }

    /** Saves a translation of the saved lyrics, one line per lyric line. */
    public static void saveTranslation(@Nullable String copyId, @Nullable String language,
                                       @Nullable List<String> lines) {
        if (language == null || language.isEmpty()) {
            return;
        }
        File file = lyricsFile(copyId);
        if (file != null) {
            writeSidecar(translationFile(file, language), lines);
        }
    }

    /** Saves the section labels of the saved lyrics, one per lyric line. */
    public static void saveSections(@Nullable String copyId, @Nullable List<String> sections) {
        File file = lyricsFile(copyId);
        if (file != null) {
            writeSidecar(sidecar(file, SECTIONS_SUFFIX), sections);
        }
    }

    private static void writeSidecar(File target, @Nullable List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return;
        }
        try {
            writeLines(target, lines);
        } catch (IOException ex) {
            Logger.printDebug(() -> "Could not save " + target.getName(), ex);
        }
    }

    /** The saved section labels of a copy, when they line up with {@code expectedLines} lyric lines. */
    @Nullable
    public static List<String> loadSections(@Nullable String copyId, int expectedLines) {
        File file = lyricsFile(copyId);
        if (file == null || expectedLines <= 0) {
            return null;
        }
        File sections = sidecar(file, SECTIONS_SUFFIX);
        if (!sections.isFile()) {
            return null;
        }
        try {
            List<String> lines = Files.readAllLines(sections.toPath(), StandardCharsets.UTF_8);
            return lines.size() == expectedLines ? lines : null;
        } catch (IOException ex) {
            Logger.printDebug(() -> "Could not read the downloaded sections of " + copyId, ex);
            return null;
        }
    }

    /** Whether the saved lyrics of a copy come from the same provider and hold the same lines. */
    public static boolean matchesContent(@Nullable String copyId, @Nullable Lyrics candidate) {
        if (candidate == null || candidate == Lyrics.NOT_FOUND || candidate.isEmpty()) {
            return false;
        }
        Lyrics stored = load(copyId);
        return stored != null && stored.synced() == candidate.synced()
                && Objects.equals(stored.providerName(), candidate.providerName())
                && texts(stored.lines()).equals(texts(candidate.lines()));
    }

    /**
     * Whether the saved lyrics of a copy hold exactly these lines. A translation or a set of section labels that
     * was computed for other lines must not be saved beside them.
     */
    public static boolean matchesLines(@Nullable String copyId, @Nullable List<String> expectedLines) {
        if (expectedLines == null || expectedLines.isEmpty()) {
            return false;
        }
        Lyrics stored = load(copyId);
        return stored != null && texts(stored.lines()).equals(expectedLines);
    }

    /**
     * Copies the romanization and translations the lyrics cache keeps beside an entry, so a cached lyric that
     * becomes a downloaded one brings them along without a request.
     */
    static void promoteSidecars(@Nullable String copyId, LyricsCache.Sidecars cached) {
        File file = lyricsFile(copyId);
        if (file == null) {
            return;
        }
        copyIfPresent(cached.romanization(), sidecar(file, ROMBED_SUFFIX));
        for (Map.Entry<String, File> translation : cached.translations().entrySet()) {
            copyIfPresent(translation.getValue(), translationFile(file, translation.getKey()));
        }
    }

    private static void copyIfPresent(@Nullable File source, File target) {
        if (source == null || !source.isFile()) {
            return;
        }
        try {
            Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            Logger.printDebug(() -> "Could not keep " + source.getName() + " with the downloaded lyrics", ex);
        }
    }

    /** Deletes the lyrics of a copy and everything saved beside them. */
    public static boolean delete(@Nullable String copyId) {
        File file = lyricsFile(copyId);
        if (file == null) {
            return false;
        }
        String prefix = file.getName() + ".";
        File[] files = file.getParentFile().listFiles((dir, name) ->
                name.equals(file.getName()) || name.startsWith(prefix));
        if (files == null) {
            return false;
        }

        boolean deleted = false;
        for (File entry : files) {
            deleted |= entry.delete();
        }
        return deleted;
    }

    /**
     * Deletes the lyrics of every copy that is not in {@code copyIds}. An entry written after {@code copyIdsReadAt}
     * stays: it belongs to a copy that was kept while the ids were read.
     */
    public static void retainOnly(Set<String> copyIds, long copyIdsReadAt) {
        File directory = directory();
        File[] files = directory == null ? null : directory.listFiles();
        if (files == null) {
            return;
        }

        Set<String> kept = new HashSet<>(copyIds.size());
        for (String copyId : copyIds) {
            kept.add(fileName(copyId));
        }
        for (File file : files) {
            String name = file.getName();
            int suffix = name.indexOf(LRC_SUFFIX);
            String owner = suffix < 0 ? name : name.substring(0, suffix + LRC_SUFFIX.length());
            if (!kept.contains(owner) && file.lastModified() <= copyIdsReadAt) {
                file.delete();
            }
        }
    }

    public static Stats stats() {
        File directory = directory();
        File[] files = directory == null ? null : directory.listFiles();
        if (files == null) {
            return new Stats(0, 0);
        }

        long bytes = 0;
        int songs = 0;
        for (File file : files) {
            bytes += file.length();
            if (file.getName().endsWith(LRC_SUFFIX)) {
                songs++;
            }
        }
        return new Stats(bytes, songs);
    }

    /** Deletes every saved lyric. @return How many bytes were freed. */
    public static long clear() {
        File directory = directory();
        File[] files = directory == null ? null : directory.listFiles();
        if (files == null) {
            return 0;
        }

        long freed = 0;
        for (File file : files) {
            long length = file.length();
            if (file.delete()) {
                freed += length;
            }
        }
        return freed;
    }

    @Nullable
    private static File directory() {
        return LyricsDirectories.directory(LyricsDirectories.DOWNLOADED);
    }

    @Nullable
    private static File lyricsFile(@Nullable String copyId) {
        if (copyId == null || copyId.isEmpty()) {
            return null;
        }
        File directory = directory();
        return directory == null ? null : new File(directory, fileName(copyId));
    }

    private static String fileName(String copyId) {
        return LyricsCache.sanitizeFileComponent(copyId) + LRC_SUFFIX;
    }

    private static File sidecar(File lyricsFile, String suffix) {
        return new File(lyricsFile.getParentFile(), lyricsFile.getName() + suffix);
    }

    private static File translationFile(File lyricsFile, String language) {
        return sidecar(lyricsFile, TRANS_SEGMENT + LyricsCache.sanitizeFileComponent(language) + TXT_SUFFIX);
    }

    /** The saved romanization and translations fill in what the lyrics themselves do not carry. */
    private static Lyrics withSidecars(File file, Lyrics base, @Nullable List<String> credits,
                                       @Nullable String about) {
        int lineCount = base.lines().size();
        List<LyricsLine> romanization = base.romanization();
        if (!LyricsMerge.hasText(romanization)) {
            romanization = aligned(readLineList(sidecar(file, ROMBED_SUFFIX)), lineCount);
        }

        Map<String, List<LyricsLine>> translations = base.translations();
        Map<String, List<LyricsLine>> saved = aligned(readTranslations(file), lineCount);
        if (saved != null) {
            Map<String, List<LyricsLine>> merged = new HashMap<>(saved);
            if (translations != null) {
                merged.putAll(translations);
            }
            translations = merged;
        }

        return new Lyrics(base.lines(), base.providerName(), base.synced(), romanization, translations,
                base.romanizations(), base.songwriters(), credits != null ? credits : base.credits(),
                base.rawFormat(), base.formatType(), base.sourceUrl(), about != null ? about : base.about(),
                base.agentNames());
    }

    @Nullable
    private static Map<String, List<LyricsLine>> readTranslations(File lyricsFile) {
        String prefix = lyricsFile.getName() + TRANS_SEGMENT;
        File[] files = lyricsFile.getParentFile().listFiles((dir, name) ->
                name.startsWith(prefix) && name.endsWith(TXT_SUFFIX));
        if (files == null || files.length == 0) {
            return null;
        }

        Map<String, List<LyricsLine>> byLanguage = new HashMap<>();
        for (File file : files) {
            List<LyricsLine> lines = readLineList(file);
            if (lines != null) {
                String name = file.getName();
                byLanguage.put(name.substring(prefix.length(), name.length() - TXT_SUFFIX.length()), lines);
            }
        }
        return byLanguage.isEmpty() ? null : byLanguage;
    }

    @Nullable
    private static List<LyricsLine> readLineList(File file) {
        if (!file.isFile()) {
            return null;
        }
        try {
            List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
            if (lines.isEmpty()) {
                return null;
            }
            List<LyricsLine> parsed = new ArrayList<>(lines.size());
            for (String line : lines) {
                parsed.add(new LyricsLine(LyricsLine.NO_TIME, line));
            }
            return parsed;
        } catch (IOException ex) {
            Logger.printDebug(() -> "Could not read " + file.getName(), ex);
            return null;
        }
    }

    /** A list read by line index describes other lyrics when it does not hold an entry for every line. */
    @Nullable
    private static List<LyricsLine> aligned(@Nullable List<LyricsLine> lines, int lineCount) {
        return lines != null && lines.size() == lineCount ? lines : null;
    }

    @Nullable
    private static Map<String, List<LyricsLine>> aligned(@Nullable Map<String, List<LyricsLine>> byLanguage,
                                                         int lineCount) {
        if (byLanguage == null) {
            return null;
        }
        Map<String, List<LyricsLine>> result = new HashMap<>(byLanguage.size());
        for (Map.Entry<String, List<LyricsLine>> entry : byLanguage.entrySet()) {
            if (entry.getValue().size() == lineCount) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result.isEmpty() ? null : result;
    }

    private static List<String> texts(List<LyricsLine> lines) {
        List<String> texts = new ArrayList<>(lines.size());
        for (LyricsLine line : lines) {
            texts.add(Objects.toString(line.text(), ""));
        }
        return texts;
    }

    private static void writeLines(File target, List<String> lines) throws IOException {
        writeAtomically(target, String.join("\n", lines).getBytes(StandardCharsets.UTF_8));
    }

    /** Writes through a temporary file, so a failed write leaves the earlier file as it was. */
    private static void writeAtomically(File target, byte[] data) throws IOException {
        File temporary = new File(target.getParentFile(), target.getName() + TEMPORARY_SUFFIX);
        try {
            try (FileOutputStream output = new FileOutputStream(temporary)) {
                output.write(data);
            }
            Files.move(temporary.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            temporary.delete();
        }
    }
}
