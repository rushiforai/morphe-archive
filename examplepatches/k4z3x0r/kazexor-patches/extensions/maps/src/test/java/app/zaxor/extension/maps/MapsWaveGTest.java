package app.zaxor.extension.maps;

import org.junit.Test;
import static org.junit.Assert.*;

public final class MapsWaveGTest {
    @Test
    public void vietmapWidgetReader_parsesSpeedsAndDistancesAccurately() {
        assertEquals(60, MapsVietmapWidgetReader.parseSpeed("60", 10, 160));
        assertEquals(0, MapsVietmapWidgetReader.parseSpeed("0", 0, 250));
        assertEquals(-1, MapsVietmapWidgetReader.parseSpeed("5", 10, 160));
        assertEquals(-1, MapsVietmapWidgetReader.parseSpeed("999", 0, 250));
        assertEquals(-1, MapsVietmapWidgetReader.parseSpeed("abc", 0, 250));

        assertEquals(350, MapsVietmapWidgetReader.parseMeters("350 m"));
        assertEquals(350, MapsVietmapWidgetReader.parseMeters("350m"));
        assertEquals(1200, MapsVietmapWidgetReader.parseMeters("1.2 km"));
        assertEquals(1250, MapsVietmapWidgetReader.parseMeters("1,25 km"));
        assertEquals(1500, MapsVietmapWidgetReader.parseMeters("1.500"));
        assertEquals(-1, MapsVietmapWidgetReader.parseMeters("1.5"));
        assertEquals(-1, MapsVietmapWidgetReader.parseMeters(""));

        assertEquals("450m", MapsVietmapWidgetReader.formatDistance(450));
        assertEquals("1.3km", MapsVietmapWidgetReader.formatDistance(1300));
    }

    @Test
    public void vietmapSnapshot_formatsOverspeedAndCameraHudBadges() {
        MapsVietmapWidgetReader.Snapshot normal = new MapsVietmapWidgetReader.Snapshot(
                52, 60, false, 300, -1, true, 1000L);
        assertEquals("VML 60 CAM 300m", normal.formatHudBadge());

        MapsVietmapWidgetReader.Snapshot overspeed = new MapsVietmapWidgetReader.Snapshot(
                74, 60, true, 1200, 50, false, 2000L);
        assertEquals("VML !74/60 \u219250 1.2km", overspeed.formatHudBadge());

        MapsVietmapWidgetReader.Snapshot empty = new MapsVietmapWidgetReader.Snapshot(
                -1, -1, false, -1, -1, false, 3000L);
        assertEquals("", empty.formatHudBadge());
    }
}
