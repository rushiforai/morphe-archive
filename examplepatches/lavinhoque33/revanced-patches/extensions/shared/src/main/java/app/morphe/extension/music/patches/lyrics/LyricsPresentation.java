/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4002
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02.
 */

package app.morphe.extension.music.patches.lyrics;

import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.util.List;
import java.util.regex.Pattern;

import app.morphe.extension.music.patches.lyrics.ArtistLineCycle;
import app.morphe.extension.music.patches.lyrics.Lyrics;
import app.morphe.extension.music.patches.lyrics.LyricsLine;
import app.morphe.extension.music.patches.lyrics.LyricsTextFormatter;
import app.morphe.extension.music.patches.lyrics.MiniLyricsFormatter;
import app.morphe.extension.music.patches.lyrics.MiniLyricsTimeline;
import app.morphe.extension.music.patches.lyrics.TrackVersion;
import app.morphe.extension.music.patches.lyrics.requests.LyricsRequests;
import app.morphe.extension.music.patches.lyrics.ui.LyricsSpanBuilder;
import app.morphe.extension.music.settings.Settings;

/**
 * Display only formatting shared by the lyrics panel, the miniplayer and the media session.
 * The lyrics themselves are never changed. Only used on the main thread.
 */
public final class LyricsPresentation {

    private static final ArtistLineCycle artistCycle = new ArtistLineCycle();
    @Nullable
    private static Lyrics timelineLyrics;
    private static long timelineDurationMs;
    @Nullable
    private static MiniLyricsTimeline timeline;
    @Nullable
    private static LyricsLine chunksLine;
    private static long chunksEndMs;
    private static int chunksLimit;
    private static boolean chunksCapitalize;
    private static boolean chunksStrip;
    private static float chunksMultiplier = 1;
    private static int chunksHanMode = LyricsTextFormatter.HAN_NONE;
    private static List<MiniLyricsFormatter.Chunk> chunks = List.of();

    // The panel's only/dual mode, shared so the miniplayer and the media session mirror its main line.
    @Nullable
    private static List<String> sharedTranslatedLines;
    @Nullable
    private static List<LyricsLine> sharedRomanizedLines;
    private static boolean sharedShowTranslation;
    private static boolean sharedShowRomanization;

    private static final String INSTRUMENTAL_NOTE = "\u266A";
    private static final Pattern WHITESPACE_RUN = Pattern.compile("\\s+");

    private LyricsPresentation() {
    }

    /** If any of the filters that change the displayed text are on. */
    public static boolean isFormattingEnabled() {
        return Settings.LYRICS_FORCE_CAPITALIZE.get() || Settings.LYRICS_STRIP_TRAILING_PUNCTUATION.get()
                || Settings.LYRICS_HAN_FORM.get();
    }

    public static LyricsTextFormatter.Result format(String text) {
        return LyricsTextFormatter.format(text, Settings.LYRICS_FORCE_CAPITALIZE.get(),
                Settings.LYRICS_STRIP_TRAILING_PUNCTUATION.get(), hanMode());
    }

    /** Han direction: none unless on and the translation target resolves to a Chinese script. */
    public static int hanMode() {
        if (!Settings.LYRICS_HAN_FORM.get()) {
            return LyricsTextFormatter.HAN_NONE;
        }
        final String script = LyricsRequests.resolvedScript(LyricsRequests.translationLanguage());
        if ("Hant".equalsIgnoreCase(script)) {
            return LyricsTextFormatter.HAN_TRADITIONAL;
        }
        if ("Hans".equalsIgnoreCase(script)) {
            return LyricsTextFormatter.HAN_SIMPLIFIED;
        }
        return LyricsTextFormatter.HAN_NONE;
    }

    public static String formatText(String text) {
        return isFormattingEnabled() ? format(text).text() : text;
    }

    /**
     * The frames of the track format. A version the backend reported replaces the title with
     * the backend's title without the version, which {v} then shows.
     */
    private static List<String> trackFrames(@Nullable String title, @Nullable String artist) {
        TrackVersion version = LyricsManager.getInstance().getCurrentVersion();
        return MiniLyricsFormatter.trackFrames(Settings.LYRICS_MINI_TRACK_FORMAT.get(),
                version == null ? title : version.title(), artist,
                version == null ? null : version.variant(),
                Settings.LYRICS_MINI_ARTIST_CHAR_LIMIT.get(),
                Settings.LYRICS_MINI_FULL_WIDTH_MULTIPLIER.get());
    }

    /** The track format frame currently shown. */
    public static String trackLabel(@Nullable String title, @Nullable String artist) {
        return artistCycle.current(trackFrames(title, artist));
    }

    /** Starts the track format frames over, as the track changed. */
    public static void resetTrackCycle() {
        artistCycle.reset();
    }

    /**
     * Records the panel's current only/dual mode for the shared devices.
     */
    public static void setMainLineOnlyState(boolean translationOnly, boolean romanizeOnly,
                                            @Nullable List<String> translatedLines,
                                            @Nullable List<LyricsLine> romanizedLines) {
        sharedShowTranslation = translationOnly;
        sharedShowRomanization = romanizeOnly;
        sharedTranslatedLines = translatedLines;
        sharedRomanizedLines = romanizedLines;
    }

    /**
     * The main line under the current only/dual mode; null falls back to the original.
     */
    @Nullable
    private static String onlyModeOverride(LyricsLine line, int index) {
        OnlyModeText onlyMode = onlyModeText(line, index);
        return onlyMode == null ? null : onlyMode.main();
    }

    /**
     * The two slots of the current only/dual mode; null when the panel is in neither.
     * In single modes only the main slot is filled. The main slot stays null when the mode has
     * nothing for the line, so the original is shown.
     */
    @Nullable
    private static OnlyModeText onlyModeText(LyricsLine line, int index) {
        if (!sharedShowTranslation && !sharedShowRomanization) {
            return null;
        }
        String translation = sharedShowTranslation
                ? LyricsSpanBuilder.translationAt(line, index, sharedTranslatedLines) : null;
        String romanization = sharedShowRomanization
                ? LyricsSpanBuilder.romanizationForOnlyMode(line, index, sharedRomanizedLines) : null;
        if (romanization != null && romanization.isEmpty()) {
            romanization = null;
        }
        if (isDualMode()) {
            // Swap puts the translation or the reading first.
            final boolean mainIsRoma = !Settings.LYRICS_SWAP_TRANS_ROMA.get();
            String first = mainIsRoma ? romanization : translation;
            String second = mainIsRoma ? translation : romanization;
            return first != null ? new OnlyModeText(first, second) : new OnlyModeText(second, null);
        }
        return new OnlyModeText(translation != null ? translation : romanization, null);
    }

    private static boolean isDualMode() {
        return sharedShowTranslation && sharedShowRomanization;
    }

    /** Advances the track format frames along with the lyric, and returns the lyric. */
    @Nullable
    private static String present(@Nullable String text, @Nullable LyricsLine line,
                                  @Nullable String title, @Nullable String artist) {
        artistCycle.update(trackFrames(title, artist), new FrameKey(line, text),
                SystemClock.elapsedRealtime(), Settings.LYRICS_MINI_ARTIST_MIN_MS.get(),
                Settings.LYRICS_MINI_ARTIST_MAX_MS.get());
        return text;
    }

    /**
     * The text the miniplayer and the media session show at a playback position.
     *
     * @return Null if no lyric applies and the track title should be shown instead.
     * An empty string is a blank instrumental frame the user configured.
     */
    @Nullable
    public static String miniLine(Lyrics lyrics, long durationMs, long positionMs,
                                  @Nullable String title, @Nullable String artist) {
        MiniLyricsTimeline lineTimeline = timelineFor(lyrics, durationMs);

        List<LyricsLine> lines = lyrics.lines();
        final long position = MiniLyricsFormatter.selectionPosition(positionMs,
                Settings.LYRICS_MINI_NEXT_OFFSET_MS.get());
        MiniLyricsTimeline.Selection selection = lineTimeline.at(position);

        MiniLyricsTimeline.Vocal vocal = selection.vocal();
        if (vocal != null) {
            return present(vocalText(lines, vocal, position), vocal.line(), title, artist);
        }

        MiniLyricsTimeline.Gap gap = selection.gap();
        MiniLyricsTimeline.Vocal previous = gap == null ? selection.previous() : gap.previous();
        // The text the previous line ended with.
        String previousText = previous == null ? null : vocalText(lines, previous, previous.endMs() - 1);
        if (gap == null) {
            // A pause between lines keeps the previous line.
            return present(previousText, previous == null ? null : previous.line(), title, artist);
        }

        return present(MiniLyricsFormatter.instrumental(Settings.LYRICS_MINI_INSTRUMENTAL.get(),
                gap.startMs(), gap.endMs(), position, title, artist,
                previousText == null ? title : previousText), null, title, artist);
    }

    /** The miniplayer, the media session and the strip share one timeline of the lyrics on hand. */
    private static synchronized MiniLyricsTimeline timelineFor(Lyrics lyrics, long durationMs) {
        if (timeline == null || lyrics != timelineLyrics || durationMs != timelineDurationMs) {
            timeline = new MiniLyricsTimeline(lyrics.lines(), durationMs);
            timelineLyrics = lyrics;
            timelineDurationMs = durationMs;
        }
        return timeline;
    }

    /**
     * The frame of the full-player strip at a playback position. It follows the miniplayer's
     * timeline: an instrumental break is a note, and a pause between two lines keeps the line sung
     * before it. Unlike the miniplayer, it shows the whole line and ignores the miniplayer's
     * formats and look-ahead.
     */
    public static StripFrame stripFrame(Lyrics lyrics, long durationMs, long positionMs) {
        MiniLyricsTimeline.Selection selection = timelineFor(lyrics, durationMs).at(positionMs);

        StripFrame frame;
        if (selection.vocal() != null) {
            frame = stripFrameOf(selection.vocal());
        } else if (selection.gap() != null) {
            frame = StripFrame.INSTRUMENTAL;
        } else if (selection.previous() != null) {
            frame = stripFrameOf(selection.previous());
        } else {
            frame = StripFrame.BLANK;
        }

        // Dual mode keeps its second row, so a line without a second reading does not resize the strip.
        return isDualMode() && frame.secondary() == null ? frame.withSecondary("") : frame;
    }

    private static StripFrame stripFrameOf(MiniLyricsTimeline.Vocal vocal) {
        final LyricsLine line = vocal.line();
        OnlyModeText onlyMode = onlyModeText(line, vocal.index());

        String main = onlyMode == null ? null : stripText(onlyMode.main());
        if (main == null || main.isEmpty()) {
            main = stripText(originalText(line));
        }
        if (main == null || main.isEmpty()) {
            return StripFrame.BLANK;
        }

        String secondary = onlyMode == null ? null : stripText(onlyMode.secondary());
        return new StripFrame(main, secondary == null || secondary.isEmpty() ? null : secondary, false);
    }

    /** The text of the line as the panel draws it: a background vocal loses its brackets. */
    private static String originalText(LyricsLine line) {
        final String text = line.text();
        return line.isBG() || LyricsBracketSplitter.isBracketedVocal(text)
                ? LyricsBracketSplitter.stripAllBrackets(text)
                : text;
    }

    /** The strip is one row high per slot, so line breaks and runs of spaces are folded. */
    @Nullable
    private static String stripText(@Nullable String text) {
        return text == null ? null : WHITESPACE_RUN.matcher(formatText(text)).replaceAll(" ").trim();
    }

    private static String vocalText(List<LyricsLine> lines, MiniLyricsTimeline.Vocal vocal, long positionMs) {
        LyricsLine line = vocal.line();
        final int index = vocal.index();
        String onlyModeText = onlyModeOverride(line, index);
        if (onlyModeText != null) {
            final boolean cap = Settings.LYRICS_FORCE_CAPITALIZE.get();
            final boolean strip = Settings.LYRICS_STRIP_TRAILING_PUNCTUATION.get();
            String text = LyricsTextFormatter.format(onlyModeText, cap, strip, hanMode()).text();
            return text.isEmpty() ? "" : MiniLyricsFormatter.encapsulate(
                    Settings.LYRICS_MINI_ENCAPSULATION.get(), text,
                    MiniLyricsFormatter.repeatCount(lines, index));
        }
        final int limit = Settings.LYRICS_MINI_CHAR_LIMIT.get();
        final boolean capitalize = Settings.LYRICS_FORCE_CAPITALIZE.get();
        final boolean strip = Settings.LYRICS_STRIP_TRAILING_PUNCTUATION.get();
        final float multiplier = Settings.LYRICS_MINI_FULL_WIDTH_MULTIPLIER.get();
        final int hanMode = hanMode();
        if (line != chunksLine || vocal.endMs() != chunksEndMs || limit != chunksLimit
                || capitalize != chunksCapitalize || strip != chunksStrip
                || multiplier != chunksMultiplier || hanMode != chunksHanMode) {
            chunks = MiniLyricsFormatter.chunks(line, vocal.endMs(), limit, capitalize, strip,
                    multiplier, hanMode);
            chunksLine = line;
            chunksEndMs = vocal.endMs();
            chunksLimit = limit;
            chunksCapitalize = capitalize;
            chunksStrip = strip;
            chunksMultiplier = multiplier;
            chunksHanMode = hanMode;
        }

        return MiniLyricsFormatter.current(chunks, positionMs, Settings.LYRICS_MINI_ENCAPSULATION.get(),
                MiniLyricsFormatter.repeatCount(lines, vocal.index()));
    }

    private record OnlyModeText(@Nullable String main, @Nullable String secondary) {
    }

    /**
     * What the full-player strip shows at one position.
     *
     * @param secondary Null when the strip has no second row. Empty when dual mode keeps the row
     *                  but the line has no second reading.
     * @param instrumental The main text is the note of an instrumental break, not a lyric.
     */
    public record StripFrame(String main, @Nullable String secondary, boolean instrumental) {

        /** Synced lyrics apply, but no line is sung or kept on screen at this position. */
        static final StripFrame BLANK = new StripFrame("", null, false);

        static final StripFrame INSTRUMENTAL = new StripFrame(INSTRUMENTAL_NOTE, null, true);

        StripFrame withSecondary(@Nullable String text) {
            return new StripFrame(main, text, instrumental);
        }
    }

    /** The lyric shown with a track format frame. The line tells apart repeats of the same text. */
    private record FrameKey(@Nullable LyricsLine line, @Nullable String text) {
    }
}
