package tw.maps;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Against the very file that is patched into Maps. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class LargeRoadsTest {
    static LargeRoads roads;

    static LargeRoads load() throws Exception {
        for (String up : new String[] {"", "../", "../../", "../../../"}) {
            java.nio.file.Path file = Paths.get(up + "patches/src/main/resources/tw_large_motorcycle/roads.json");
            if (Files.exists(file)) return LargeRoads.read(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
        }
        throw new AssertionError("no roads.json");
    }

    @BeforeClass public static void read() throws Exception { roads = load(); }

    static LargeRoads.Stretch section(String id) {
        for (LargeRoads.Stretch s : roads.barred) if (s.id.equals(id)) return s;
        throw new AssertionError(id);
    }

    private static double[][] back(double[][] line) {
        double[][] out = new double[line.length][];
        for (int i = 0; i < line.length; i++) out[i] = line[line.length - 1 - i];
        return out;
    }

    private static double length(double[][] line) {
        double sum = 0;
        for (int i = 1; i < line.length; i++) sum += LargeRoads.metres(line[i - 1], line[i]);
        return sum;
    }

    @Test public void allSectionsAreThereInBothDirections() {
        double[] official = {1340, 5235, 6100, 4330, 2760, 2400};
        String[] numbers = {"65", "74", "76", "78", "82", "88"};
        for (int i = 0; i < 6; i++) for (int way = 1; way <= 2; way++) {
            LargeRoads.Stretch s = section("mr-" + numbers[i] + "-" + way);
            assertEquals("台" + numbers[i], s.road);
            assertFalse(s.whole);
            assertTrue(s.id + " " + length(s.line), length(s.line) > .6 * official[i] && length(s.line) < 1.7 * official[i]);
            assertTrue(s.id, s.past.length > 0);
            for (double[] p : s.past) assertTrue(s.id, near(p, s.line) < 3000);
        }
        int freeways = 0;
        for (LargeRoads.Stretch s : roads.barred) {
            if (s.whole) freeways++;
            // The one freeway where they may go, by the announcement of its first kilometres.
            assertFalse(s.road.equals("國道3甲"));
            assertTrue(s.road, !s.whole || s.road.matches("國道[0-9]+甲?"));
        }
        assertTrue(freeways > 40);
    }

    private static double near(double[] p, double[][] line) {
        double best = Double.MAX_VALUE;
        for (double[] q : line) best = Math.min(best, LargeRoads.metres(p, q));
        return best;
    }

    @Test public void aSectionCountsWhenItIsNamed() {
        LargeRoads.Stretch s = section("mr-74-1");
        for (String text : new String[] {"走台74線", "於臺74線靠左", "Take Provincial Highway 74", "Take Expressway 74 toward"}) {
            Map<LargeRoads.Stretch, Double> on = roads.on(s.line, null, text);
            assertEquals(text, 1, on.size());
            assertEquals(length(s.line), on.get(s), 150);
        }
        // The street below the viaduct has the same line and another name.
        assertTrue(roads.on(s.line, null, "走環中東路七段").isEmpty());
        assertTrue(roads.on(s.line, null, "走台740線").isEmpty());
    }

    @Test public void theOtherWayIsTheOtherCarriageway() {
        LargeRoads.Stretch s = section("mr-74-1");
        for (LargeRoads.Stretch on : roads.on(back(s.line), null, "台74線").keySet()) assertEquals("mr-74-2", on.id);
    }

    @Test public void aFreewayCountsWithoutItsNameWhenItIsLong() {
        LargeRoads.Stretch longest = null;
        for (LargeRoads.Stretch s : roads.barred) if (s.whole && (longest == null || length(s.line) > length(longest.line))) longest = s;
        assertTrue(roads.on(longest.line, null, "").containsKey(longest));
        // A few hundred metres are only taken for it if it is written there.
        List<double[]> some = new ArrayList<>();
        double sum = 0;
        for (int i = 0; i < longest.line.length && sum < 700; i++) {
            if (i > 0) {
                double[] a = longest.line[i - 1], b = longest.line[i];
                double far = LargeRoads.metres(a, b), t = Math.min(1, (700 - sum) / far);
                some.add(new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t});
                sum += far;
            } else some.add(longest.line[0]);
        }
        double[][] few = some.toArray(new double[0][]);
        assertTrue(roads.on(few, null, "走中山路").isEmpty());
        assertFalse(roads.on(few, null, "走國道1號").isEmpty());
    }

    private static List<LargeRoads.Step> steps(Object... fromAndRoad) {
        List<LargeRoads.Step> out = new ArrayList<>();
        for (int i = 0; i < fromAndRoad.length; i += 2) out.add(new LargeRoads.Step((Integer) fromAndRoad[i], (String) fromAndRoad[i + 1]));
        return out;
    }

    private static double[][] joined(double[][] a, double[][] b, int points) {
        List<double[]> out = new ArrayList<>(java.util.Arrays.asList(a));
        for (int i = 0; i < Math.min(points, b.length); i++) out.add(b[i]);
        return out.toArray(new double[0][]);
    }

    @Test public void theRoadOfEachStepCounts() {
        LargeRoads.Stretch s = section("mr-74-1");
        assertEquals(1, roads.on(s.line, steps(0, "台74線 環中東路"), "").size());
        // Signs to it, but on the street below.
        assertTrue(roads.on(s.line, steps(0, "環中東路七段"), "往台74線").isEmpty());
        assertTrue(roads.on(s.line, steps(0, ""), "往台74線").isEmpty());
        int half = s.line.length / 2;
        double on = roads.on(s.line, steps(0, "環中東路七段", half, "台74線"), "").values().iterator().next();
        assertEquals(length(java.util.Arrays.copyOfRange(s.line, half, s.line.length)), on, 150);
    }

    @Test public void theViaductInKaohsiungLeadsIntoTheFreeway() {
        double[][] freeway = null;
        LargeRoads.Stretch s = section("mr-dazhong-1");
        double[] end = s.line[s.line.length - 1];
        for (LargeRoads.Stretch f : roads.barred) if (f.road.equals("國道10") && LargeRoads.metres(end, f.line[0]) < 30) freeway = f.line;
        assertNotNull(freeway);
        assertTrue(section("mr-dazhong-2").line.length > 1);
        double[][] way = joined(s.line, freeway, 8);
        Map<LargeRoads.Stretch, Double> on = roads.on(way, steps(0, "都會快速公路 高雄都會區快速道路", s.line.length, "國道10號"), "");
        assertEquals(length(s.line), on.get(s), 150);
        assertEquals(2, on.size());
        assertTrue(roads.on(way, steps(0, "市5鄉道 大中二路"), "都會快速公路 往國道10號").isEmpty());
        assertEquals(1, roads.on(s.line, steps(0, "高雄都會區快速道路"), "").size());
        assertEquals(1, roads.on(section("mr-dazhong-2").line, steps(0, "國道10號"), "").size());
    }

    /** As answered on 2026-12-31: over the open part of the viaduct, down at the last exit, and on below it and freeway 10. */
    @Test public void aRealWayBelowTheFreewayIsAllowed() {
        double[][] way = LargeRoads.line("immiCwng}Ub@e@NUTo@F_@BW?o@Gi@K_@a@w@oEsFS]cCwC[i@s@}@}@}AI?G@iB~AGTBRhAbBLDHALEv@y@FIRQJGvK~MXj@RbA@d@Ed@O`@UXs@RqBLsACSDm@Yw@k@[a@Sc@Us@K}A?{@Hy@Jo@^wAXy@l@y@XQLSXYhJ}IJLLKhBmB`DuDhBmCh@cA`@i@t@yApAuCPg@rAeDZkAn@yBTBXuBLaBDiCK{FAqBBo@FWJaAb@mEfKlA`Gh@tUpCbBLrD`@");
        List<LargeRoads.Step> steps = steps(0, "", 28, "", 39, "都會快速公路 高雄都會區快速道路", 52, "", 55, "市5鄉道 大中二路", 64, "市5鄉道 大中二路(國1北 台南)", 68, "市5鄉道 大中二路", 75, "市5鄉道 大中二路", 78, "民族一路 縱貫公路", 83, "");
        String text = "國道10號 大中路 都會快速公路 高雄都會區快速道路 國道1號 大中二路";
        assertFalse(roads.on(way, null, text).isEmpty());
        assertTrue(roads.on(way, steps, text).isEmpty());
    }

    @Test public void theCoastIsForLongWaysAlongIt() {
        double[] taichung = {24.1372, 120.6860}, taoyuan = {24.9937, 121.3010}, hualien = {23.99, 121.60}, yilan = {24.75, 121.75}, changhua = {24.08, 120.54};
        LargeRoads.Along north = roads.coast(taichung, taoyuan), south = roads.coast(taoyuan, taichung);
        assertNotNull(north);
        assertNotNull(south);
        assertTrue(north.north && !south.north);
        for (int i = 1; i < north.places.length; i++) assertTrue(north.places[i][0] > north.places[i - 1][0]);
        for (int i = 1; i < south.places.length; i++) assertTrue(south.places[i][0] < south.places[i - 1][0]);
        assertNull(roads.coast(hualien, yilan));
        assertNull(roads.coast(taichung, changhua));
        LargeRoads.Along whole = roads.coast(new double[] {22.99, 120.20}, new double[] {25.15, 121.40});
        assertTrue(whole.places.length <= LargeRoads.MOST);
    }

    @Test public void anotherFormatIsNotRead() {
        for (String bad : new String[] {"", "{}", "{\"format\":\"tw-large-motorcycle\",\"version\":2,\"barred\":[],\"along\":[]}"}) {
            try {
                LargeRoads.read(bad);
            } catch (org.json.JSONException e) {
                continue;
            }
            throw new AssertionError(bad);
        }
    }

    @Test public void linesAreEncodedPolylines() {
        double[][] line = LargeRoads.line("_p~iF~ps|U_ulLnnqC_mqNvxq`@");
        assertArrayEquals(new double[] {38.5, -120.2}, line[0], 1e-9);
        assertArrayEquals(new double[] {43.252, -126.453}, line[2], 1e-9);
    }
}
