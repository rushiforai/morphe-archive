package app.template.extension.shazam;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.io.IOException;
import java.util.TimeZone;

public class SongHistoryCsvTest {
    private static final String HEADER = "\uFEFFTitle,Artist,Date and time,Track key\r\n";

    private static String csv(SongHistoryCsv.Songs songs, String zone) throws IOException {
        StringBuilder out = new StringBuilder();
        SongHistoryCsv.write(out, songs.list, TimeZone.getTimeZone(zone));
        return out.toString();
    }

    @Test
    public void ordinaryTextStaysAsItIs() {
        assertEquals("Æblegrød 東京 🎵", SongHistoryCsv.cell("Æblegrød 東京 🎵"));
        assertEquals("1999", SongHistoryCsv.cell("1999"));
        assertEquals("Rock 'n' Roll", SongHistoryCsv.cell("Rock 'n' Roll"));
        assertEquals("AC-DC=x", SongHistoryCsv.cell("AC-DC=x"));
    }

    @Test
    public void nothingIsAnEmptyCell() {
        assertEquals("", SongHistoryCsv.cell(null));
        assertEquals("", SongHistoryCsv.cell(""));
    }

    @Test
    public void separatorsQuotesAndLineBreaksAreQuoted() {
        assertEquals("\"Me, Myself\"", SongHistoryCsv.cell("Me, Myself"));
        assertEquals("\"Say \"\"Hi\"\"\"", SongHistoryCsv.cell("Say \"Hi\""));
        assertEquals("\"a\nb\"", SongHistoryCsv.cell("a\nb"));
        assertEquals("\"a\r\nb\"", SongHistoryCsv.cell("a\r\nb"));
        assertEquals("\"a;b\"", SongHistoryCsv.cell("a;b"));
        assertEquals("\" x\"", SongHistoryCsv.cell(" x"));
    }

    @Test
    public void formulasBecomeText() {
        assertEquals("'=1+1", SongHistoryCsv.cell("=1+1"));
        assertEquals("'+1", SongHistoryCsv.cell("+1"));
        assertEquals("'-", SongHistoryCsv.cell("-"));
        assertEquals("'@home", SongHistoryCsv.cell("@home"));
        assertEquals("'\uFF1D1", SongHistoryCsv.cell("\uFF1D1"));
        assertEquals("\"'=HYPERLINK(\"\"http://x\"\",\"\"y\"\")\"", SongHistoryCsv.cell("=HYPERLINK(\"http://x\",\"y\")"));
        assertEquals("' =1", SongHistoryCsv.cell(" =1"));
        assertEquals("\"'\t=1\"", SongHistoryCsv.cell("\t=1"));
        assertEquals("\"'\r=1\"", SongHistoryCsv.cell("\r=1"));
    }

    @Test
    public void severalArtistsGiveOneLine() throws IOException {
        SongHistoryCsv.Songs songs = new SongHistoryCsv.Songs();
        songs.add("a", 0L, "11", "One", "First");
        songs.add("a", 0L, "11", "One", "Second");
        songs.add("a", 0L, "11", "One", "First");
        songs.add("b", 1000L, "11", "One", "First"); // the same song, recognised again
        songs.add("c", 2000L, "12", null, null);
        assertEquals(
                HEADER
                        + "One,\"First, Second\",1970-01-01T00:00:00Z,11\r\n"
                        + "One,First,1970-01-01T00:00:01Z,11\r\n"
                        + ",,1970-01-01T00:00:02Z,12\r\n",
                csv(songs, "UTC"));
    }

    @Test
    public void timeIsThePhonesZoneAtThatMoment() throws IOException {
        SongHistoryCsv.Songs songs = new SongHistoryCsv.Songs();
        songs.add("winter", 1767225600000L, "1", "W", "A");
        songs.add("summer", 1782864000000L, "2", "S", "B");
        assertEquals(
                HEADER + "W,A,2026-01-01T01:00:00+01:00,1\r\nS,B,2026-07-01T02:00:00+02:00,2\r\n",
                csv(songs, "Europe/Copenhagen"));
    }

    @Test
    public void noSongsGiveOnlyTheHeader() throws IOException {
        assertEquals(HEADER, csv(new SongHistoryCsv.Songs(), "UTC"));
    }
}
