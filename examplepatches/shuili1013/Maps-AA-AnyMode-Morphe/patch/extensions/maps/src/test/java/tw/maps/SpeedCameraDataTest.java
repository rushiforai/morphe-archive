package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class SpeedCameraDataTest {
    static final String HEADER = "CityName,RegionName,Address,DeptNm,BranchNm,Longitude,Latitude,direct,limit\r\n"
            + "設置縣市,設置市區鄉鎮,設置地址,管轄警局,管轄分局,經度,緯度,拍攝方向,速限\r\n";
    /** Real rows. */
    static final String KINMEN = "金門縣,金湖鎮,金湖鎮黃海路(陽明湖路段),金門縣警察局,金湖分局,118.43147,24.458809,南北雙向,60\r\n";
    static final String PINGTUNG =
            "屏東縣,萬丹鄉,台27線62.1K公館外環道,屏東縣政府警察局,屏東分局,120.48206,22.61914,南向60北向70,60\r\n";

    static byte[] bundled() throws Exception {
        return Files.readAllBytes(Paths.get("../../patches/src/main/resources/tw_speed_cameras/cameras.csv"));
    }

    static byte[] bundledTech() throws Exception {
        return Files.readAllBytes(Paths.get("../../patches/src/main/resources/tw_tech_enforcement/points.csv"));
    }

    static byte[] directions() throws Exception {
        return Files.readAllBytes(Paths.get("../../patches/src/main/resources/tw_speed_cameras/directions.csv"));
    }

    static SpeedCameraData parseTech(String rows) {
        return SpeedCameraData.parse(("Longitude,Latitude,heading,width,limit,kinds,county,datasets,Address\n" + rows)
                .getBytes(StandardCharsets.UTF_8));
    }

    static SpeedCameraData parse(String rows) {
        return SpeedCameraData.parse((HEADER + rows).getBytes(StandardCharsets.UTF_8));
    }

    @Test public void readsTheBundledFile() throws Exception {
        SpeedCameraData data = SpeedCameraData.parse(bundled());
        assertEquals(1909, data.rows);
        assertEquals(0, data.bad);
        assertEquals("three rows have a limit for each way, three places are there twice", 1909, data.cameras.size());
        assertTrue(data.plausible(1908));
        for (SpeedCameraData.Camera c : data.cameras) assertTrue(c.limit >= 25 && c.limit <= 110);
    }

    @Test public void readsHowManyDirections() throws Exception {
        int understood = 0, oneWay = 0, rows = 0;
        for (String line : new String(bundled(), StandardCharsets.UTF_8).split("\r?\n")) {
            if (rows++ < 2) continue;
            String direct = line.split(",")[7];
            if (SpeedCameraData.understood(direct)) understood++;
            if (SpeedCameraData.heading(direct) >= 0) oneWay++;
        }
        System.out.println("directions understood: " + understood + " of " + (rows - 2) + ", one way: " + oneWay);
        assertEquals(1909, rows - 2);
        assertTrue("understood " + understood, understood >= 1800);
    }

    @Test public void readsDirections() {
        Object[][] expected = {
                {"北向南", 180}, {"南往北", 0}, {"西南向東北", 45}, {"東往西向", 270}, {"往南", 180}, {" 往北", 0}, {"南向", 180},
                {"南下車道", 180}, {"北上方向", 0}, {"往北上方向", 0}, {"往南方向", 180}, {"介壽路往北", 0}, {"西向(區間測速)", 270},
                {"南向北(超速闖紅燈)", 0}, {"雙向", -1}, {"南北雙向（區間測速）", -1}, {"東往西(雙向)", -1}, {"南北向", -1}, {"往東西向", -1},
                {"南向北(區間測速) 北向南(區間測速)", -1}, {"南北雙向兼南下闖紅燈", -1}, {"南向60北向70", -1},
        };
        for (Object[] e : expected) {
            assertEquals((String) e[0], e[1], SpeedCameraData.heading((String) e[0]));
            assertTrue((String) e[0], SpeedCameraData.understood((String) e[0]));
        }
    }

    @Test public void doesNotTakePlacesForDirections() {
        for (String s : new String[] {"往南崁方向", "往台北市", "往大溪方向", "往環中東路方向", "中山北路上往平鎮", "往新莊方向", "往下山",
                "單向", "往台66快速道路方向", "往榮民南路", "路口", "大金往烈嶼(區間測速)", "北向東", ""}) {
            assertEquals(s, -1, SpeedCameraData.heading(s));
            assertFalse(s, SpeedCameraData.understood(s));
        }
    }

    @Test public void aLimitForEachWay() {
        List<SpeedCameraData.Camera> c = parse(PINGTUNG).cameras;
        assertEquals(2, c.size());
        assertEquals(180, c.get(0).heading);
        assertEquals(60, c.get(0).limit);
        assertEquals(0, c.get(1).heading);
        assertEquals(70, c.get(1).limit);
    }

    @Test public void repairsSwappedAndDropsBadPositions() {
        SpeedCameraData data = parse(KINMEN
                + "金門縣,金湖鎮,a,b,c,24.458809,118.53147,南北雙向,60\r\n"      // swapped
                + "金門縣,金湖鎮,a,b,c,0,0,雙向,60\r\n"
                + "金門縣,金湖鎮,a,b,c,,,雙向,60\r\n"
                + "金門縣,金湖鎮,a,b,c,250000.1,2700000.2,雙向,60\r\n"           // projected metres
                + "金門縣,金湖鎮,\r\n"
                + "金門縣,金湖鎮,\"a, \"\"b\"\"\",b,c, 118.4 ,24.4,雙向,abc\r\n");
        assertEquals(7, data.rows);
        assertEquals(4, data.bad);
        assertEquals(3, data.cameras.size());
        assertEquals(24.458809, data.cameras.get(1).lat, 0);
        assertEquals(118.53147, data.cameras.get(1).lng, 0);
        assertEquals("unknown limit", 0, data.cameras.get(2).limit);
        assertFalse(data.plausible(0));
    }

    @Test public void readsOtherEncodingsAndRefusesOtherFiles() {
        byte[] big5 = (HEADER + KINMEN).getBytes(Charset.forName("Big5"));
        assertEquals(1, SpeedCameraData.parse(big5).cameras.size());
        for (String other : new String[] {"", "<html><body>維護中</body></html>", "a,b,c\r\n1,2,3\r\n"}) {
            assertThrows(IllegalArgumentException.class, () -> SpeedCameraData.parse(other.getBytes(StandardCharsets.UTF_8)));
        }
    }

    @Test public void aSuddenLossIsNotPlausible() throws Exception {
        String all = new String(bundled(), StandardCharsets.UTF_8);
        SpeedCameraData half = SpeedCameraData.parse(all.substring(0, all.length() * 6 / 10).getBytes(StandardCharsets.UTF_8));
        assertTrue(half.cameras.size() > 1000);
        assertFalse(half.plausible(1908));
    }

    @Test public void readsTheTechnologyEnforcement() throws Exception {
        SpeedCameraData data = SpeedCameraData.parse(bundledTech());
        assertEquals(0, data.bad);
        assertEquals("one id for each", data.rows, data.cameras.size());
        assertTrue("" + data.rows, data.rows > 1400);
        java.util.Map<SpeedCameraData.Type, Integer> types = new java.util.EnumMap<>(SpeedCameraData.Type.class);
        for (SpeedCameraData.Camera c : data.cameras) types.merge(c.type, 1, Integer::sum);
        System.out.println("technology enforcement " + data.rows + " " + types);
        assertEquals(SpeedCameraData.Type.values().length, types.size());
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (SpeedCameraData.Camera c : data.cameras) ids.add(c.id);
        for (SpeedCameraData.Camera c : SpeedCameraData.parse(bundled()).cameras) assertTrue(c.id, ids.add(c.id));
    }

    /** Real rows of the bundled list, and one of the national one. */
    @Test public void readsWhatIsEnforced() {
        List<SpeedCameraData.Camera> c = parseTech(
                "121.508167,25.050497,-1,0,,red pedestrian turn lane,臺北市,135957,大同區鄭州路與西寧北路口\n"
                + "120.522890,24.218611,17,90,90,average speed,臺中市,172725,台61線快速道路157.8K至151.6K(南向北)\n"
                + "120.537485,23.696799,90,90,60,red box turn lane speed,雲林縣,178357,雲林縣斗六市大學路與中山路路口\n"
                + "121.488356,24.988417,250,90,,lane,國道,100855,中和交流道國道3號南向35.55 公里\n").cameras;
        assertEquals(SpeedCameraData.Type.RED_LIGHT, c.get(0).type);
        assertEquals("tech:2505050,12150817,-1", c.get(0).id);
        assertEquals(SpeedCameraData.Type.ZONE, c.get(1).type);
        assertEquals(SpeedCameraData.Type.RED_LIGHT_AND_SPEED, c.get(2).type);
        assertEquals(90, c.get(2).heading);
        assertEquals(60, c.get(2).limit);
        assertEquals(SpeedCameraData.Type.OTHER, c.get(3).type);
        c = parse(KINMEN + "金門縣,金寧鄉,金門大橋5K至0.5K(西向),金門縣警察局,金城分局,118.303476,24.452068,大金往烈嶼(區間測速),60\r\n").cameras;
        assertEquals(SpeedCameraData.Type.FIXED_SPEED, c.get(0).type);
        assertEquals("speed:2445881,11843147,-1", c.get(0).id);
        assertEquals(SpeedCameraData.Type.ZONE, c.get(1).type);
    }

    /** 台9線 68.6K has both, facing both ways; and five rows say what they are in the address only. */
    @Test public void aZoneIsNotTheCameraAtItsStart() throws Exception {
        SpeedCameraData data = SpeedCameraData.parse(bundled(), directions());
        int zones = 0, fixed = 0, addressed = 0;
        for (SpeedCameraData.Camera c : data.cameras) {
            if (c.lat == 24.849024 && c.lng == 121.79389) {
                if (c.type == SpeedCameraData.Type.ZONE) zones++; else fixed++;
            }
            for (double[] at : new double[][] {{25.128988, 121.697014}, {25.124674, 121.77938}, {25.10219, 121.7531}, {25.090601, 121.549255}, {25.011496, 121.5559}}) {
                if (c.lat != at[0] || c.lng != at[1]) continue;
                addressed++;
                assertEquals(c.id, SpeedCameraData.Type.ZONE, c.type);
                assertEquals(java.util.Collections.singletonList("average"), c.kinds);
            }
        }
        assertEquals(1, zones);
        assertEquals(1, fixed);
        assertEquals(5, addressed);
    }

    @Test public void aNumberedRoadRunsAnyWayButBack() {
        String freeway = "國道一號,,國道一號北向82.1公里,國道公路警察局,第二公路警察大隊,121.05,24.86,往北,110\r\n";
        SpeedCameraData.Camera c = parse(freeway).cameras.get(0);
        assertTrue(c.watches(240));
        assertTrue(c.watches(130));
        assertFalse(c.watches(180));
        c = parse(freeway.replace("國道一號北向82.1公里", "中山路100號")).cameras.get(0);
        assertTrue(c.watches(280));
        assertFalse(c.watches(240));
    }

    private static SpeedCameraData.Camera at(SpeedCameraData data, double lat, double lng) {
        for (SpeedCameraData.Camera c : data.cameras) if (c.lat == lat && c.lng == lng) return c;
        throw new AssertionError("no camera at " + lat + "," + lng);
    }

    /** Checked by hand on a map: 往大溪, 往體育大學, a freeway that runs west there, and one the lists disagree on. */
    @Test public void knowsBetterThanTheList() throws Exception {
        SpeedCameraData plain = SpeedCameraData.parse(bundled()), data = SpeedCameraData.parse(bundled(), directions());
        assertEquals(1909, data.rows);
        assertTrue(data.cameras.size() >= plain.cameras.size());
        SpeedCameraData.Camera daxi = at(data, 24.907955, 121.28657), sports = at(data, 25.021631, 121.362755);
        assertEquals("介壽路 runs south to Daxi", 164, daxi.heading);
        assertTrue(daxi.watches(180));
        assertFalse(daxi.watches(0));
        assertEquals("振興路 climbs north-east", 53, sports.heading);
        assertFalse(sports.watches(235));
        assertTrue("across the bearing either way counts", sports.watches(145) && sports.watches(325));
        // 25.04396,121.30055 was 25 degrees, 04 minutes, 39.6 seconds: near Taipei, not in Taoyuan.
        assertEquals(1, data.bad);
        assertTrue(at(plain, 25.04396, 121.30055).road.startsWith("國道"));
        assertEquals("國道一號", at(data, 25.077667, 121.501528).road);
        for (SpeedCameraData.Camera c : data.cameras) {
            assertFalse("left out, it is a junction in Taipei", c.lat == 25.042383 && c.lng == 121.53301);
        }
        int freeways = 0, undirected = 0, changed = 0;
        for (SpeedCameraData.Camera c : data.cameras) {
            if (c.road.startsWith("國道") && c.width == 110) freeways++;
            if (c.heading < 0) undirected++;
        }
        java.util.Map<String, SpeedCameraData.Camera> before = new java.util.HashMap<>();
        for (SpeedCameraData.Camera c : plain.cameras) before.put(c.id, c);
        for (SpeedCameraData.Camera c : data.cameras) {
            if (before.containsKey(c.id) && before.get(c.id).heading != c.heading) changed++;
        }
        System.out.println("directions known better " + changed + ", freeways " + freeways + ", both or unknown " + undirected
                + " of " + data.cameras.size());
        assertTrue("the ids stay", changed > 200);
        assertTrue("" + freeways, freeways >= 150);
        assertEquals("without the file as before", plain.cameras.size(), SpeedCameraData.parse(bundled(), null).cameras.size());
    }

    @Test public void readsTheRoad() throws Exception {
        String[][] expected = {
                {"文化一路雙向", "文化一路與文青路口", "文化一路"}, {"復興路上往中壢", "復興路與民族路口", "復興路"},
                {"南北雙向", "文化一路與文青路口", ""}, {"往大溪方向", "康莊路三段632號對面（台4線34K+200處）", "康莊路三段"},
                {"北向南", "金湖鎮黃海路(陽明湖路段)", "黃海路"}, {"往北", "國道五號北向34.9公里", "國道五號"},
                {"台15線南北雙向", "台15線與某某路口", "台15線"}, {"雙向", "大海里1鄰7號", ""},
                {"東南向西北", "台64線快速公路23公里（往西）", "台64線"}, {"南北", "台61線西濱快速公路85.2公里處", "台61線"},
        };
        for (String[] e : expected) assertEquals(e[1], e[2], SpeedCameraData.road(e[0], e[1]));
        int named = 0;
        SpeedCameraData data = SpeedCameraData.parse(bundled());
        for (SpeedCameraData.Camera c : data.cameras) if (!c.road.isEmpty()) named++;
        System.out.println("directions: road named for " + named + " of " + data.cameras.size());
        assertTrue("" + named, named > 1000);
    }

    /** New Taipei writes "(雙向)" after the address and one direction in its column. */
    @Test public void bothWaysInTheAddress() {
        String row = "新北市,蘆洲區,中山二路187號（雙向）,新北市政府警察局,交通大隊,121.4,25.0,西南向東北,50\r\n";
        assertEquals(-1, parse(row).cameras.get(0).heading);
        assertEquals(45, parse(row.replace("（雙向）", "")).cameras.get(0).heading);
    }

    @Test public void nearFindsAllWithinAKilometre() throws Exception {
        SpeedCameraData data = SpeedCameraData.parse(bundled());
        for (int i = 0; i < data.cameras.size(); i += 7) {
            SpeedCameraData.Camera at = data.cameras.get(i);
            List<SpeedCameraData.Camera> near = data.near(at.lat, at.lng);
            for (SpeedCameraData.Camera c : data.cameras) {
                double m = Math.hypot((c.lat - at.lat) * 110750, (c.lng - at.lng) * 111320 * Math.cos(Math.toRadians(at.lat)));
                if (m <= 1050) assertTrue(near.contains(c));
            }
        }
    }

    @Test public void ratherNoRoadThanAWrongOne() {
        for (String[] e : new String[][] {
                {"台1己線2.3公里處", "台1己線"}, {"台2己線北向1.1公里", "台2己線"}, {"竹南鎮台1己線1.3公里與明勝路口處", ""},
                {"西屯區市政路123號前", "市政路"}, {"西屯區市政路與環中路口", ""}, {"環市路與公教路口處（清寧橋前）", ""}, {"承德路市民大道口(東北)", ""},
                {"園區三路121號台積電旁", "園區三路"}, {"新竹科學園區園區三路世界先進前", "園區三路"}, {"新竹科學園區竹村七路近靜心湖出入口", "竹村七路"},
                {"工業區一路100對面", "工業區一路"}, {"西屯區工業區一路100號對面", "工業區一路"}, {"臺中市新社區中和街二段", "中和街二段"}, {"臺南市新市區中正路", "中正路"},
                {"和美鎮台61乙與彰新路6段路口", ""}, {"臺19甲17.2公里與新生南路路口", ""}, {"大寮區市道188號與華中路口", ""}, {"南投市南崗一(二)路與民族路口", ""},
                {"建國高架道和平東路上方", ""}, {"市民高架道下光復南路", ""}, {"白沙鄉赤崁村聯外橋樑北端出口岔路", ""}, {"社內里大洲五號橋T字路口", ""},
                {"三民中山高西側便道與九如一路口", ""}, {"三民大昌二路420巷口", "大昌二路"}, {"三民路一段(復興空廚前)", "三民路一段"},
                {"中正區、中山區市民高架道路(近臺北車站及臺北轉運站上方)", "市民高架道路"}, {"中正區基隆市中正路1號", "中正路"}, {"中華路與中華路1483巷口", ""}}) {
            assertEquals(e[0], e[1], SpeedCameraData.road("", e[0]));
        }
    }
}
