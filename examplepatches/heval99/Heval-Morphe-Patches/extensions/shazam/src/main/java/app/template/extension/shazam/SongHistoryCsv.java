package app.template.extension.shazam;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * The exported song history as CSV (RFC 4180: comma, CRLF, quotes doubled). Plain Java, so it has unit tests; the
 * database and the file are {@link SongHistoryExport}'s.
 */
final class SongHistoryCsv {
    /** Lets spreadsheets recognise UTF-8. */
    private static final char BOM = '\uFEFF';
    private static final String LINE_END = "\r\n";

    /** One recognised song. */
    static final class Song {
        final String requestId;
        final long time;
        final String trackKey;
        final String title;
        final List<String> artists = new ArrayList<>();

        Song(String requestId, long time, String trackKey, String title) {
            this.requestId = requestId;
            this.time = time;
            this.trackKey = trackKey;
            this.title = title;
        }
    }

    /** Joins the database's rows, one per artist, to one entry per recognition. Rows of one recognition come together. */
    static final class Songs {
        final List<Song> list = new ArrayList<>();

        void add(String requestId, long time, String trackKey, String title, String artist) {
            Song last = list.isEmpty() ? null : list.get(list.size() - 1);
            if (last == null || !last.requestId.equals(requestId)) {
                last = new Song(requestId, time, trackKey, title);
                list.add(last);
            }
            if (artist != null && !artist.trim().isEmpty() && !last.artists.contains(artist)) last.artists.add(artist);
        }
    }

    private SongHistoryCsv() {
    }

    static void write(Appendable out, List<Song> songs, TimeZone zone) throws IOException {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.ROOT);
        format.setTimeZone(zone);
        out.append(BOM);
        line(out, "Title", "Artist", "Date and time", "Track key");
        for (Song song : songs) {
            line(out, song.title, String.join(", ", song.artists), format.format(new Date(song.time)), song.trackKey);
        }
    }

    private static void line(Appendable out, String... cells) throws IOException {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) out.append(',');
            out.append(cell(cells[i]));
        }
        out.append(LINE_END);
    }

    /** The text as one cell: a spreadsheet shows it as text, never runs it as a formula. */
    static String cell(String text) {
        if (text == null || text.isEmpty()) return "";
        String safe = startsFormula(text) ? "'" + text : text;
        boolean quote = false;
        for (int i = 0; i < safe.length() && !quote; i++) {
            char c = safe.charAt(i);
            // Some spreadsheets split at a semicolon or a tab instead of a comma.
            quote = c == '"' || c == ',' || c == ';' || c == '\t' || c == '\r' || c == '\n';
        }
        // Spaces at the ends are kept only inside quotes.
        quote |= safe.charAt(0) == ' ' || safe.charAt(safe.length() - 1) == ' ';
        return quote ? '"' + safe.replace("\"", "\"\"") + '"' : safe;
    }

    /** A formula may start behind blanks and control characters, and with the full-width forms of the signs. */
    private static boolean startsFormula(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c <= ' ' || c == '\u00A0' || c == '\u3000' || c == BOM) continue;
            return "=+-@\uFF1D\uFF0B\uFF0D\uFF20".indexOf(c) >= 0;
        }
        return false;
    }
}
