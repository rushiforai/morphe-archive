package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CameraRoadTest {
    @Test public void whatIsAboveTheStreets() {
        for (String up : new String[] {"台北市東西向快速道路", "市民大道高架道路", "建國高架道路", "水源快速道路", "台64線", "國道1號", "Civic Blvd Expressway", "台74線"}) assertEquals(up, true, above(1500, new RouteCameras.Road(0, up)));
        for (String down : new String[] {"", "市民大道二段", "市民大道", "西濱公路", "濱海路", "台1線", "Civic Blvd", "台61線"}) assertEquals(down, false, above(1500, new RouteCameras.Road(0, down)));
    }

    private static boolean above(double at, RouteCameras.Road... roads) {
        return CameraRoad.above(Arrays.asList(roads), RouteCamerasTest.route(0, 0, 0, 500, 0, 1000, 0, 1500, 0, 2000).begins(Arrays.asList(roads)), at);
    }

    @Test public void aboveOnTheRoute() {
        RouteCameras.Road street = new RouteCameras.Road(0, "市民大道一段"), up = new RouteCameras.Road(2, "台北市東西向快速道路"),
                ramp = new RouteCameras.Road(2, "台北市東西向快速道路", "ON_RAMP", up.keys);
        assertEquals(true, above(1500, street, up));
        assertEquals("still in the street", false, above(500, street, up));
        assertEquals("too near to the change", false, above(1100, street, up));
        assertEquals("on the ramp", false, above(1250, street, ramp));
        assertEquals(true, above(1500, street, ramp));
        assertEquals("nothing known", false, above(1500));
        assertEquals("no name", false, above(1500, street, new RouteCameras.Road(2, "")));
    }

    private static String read(String place) {
        CameraRoad r = CameraRoad.of(place);
        return r.expressway + "|" + r.beneath + "|" + String.join(",", r.streets);
    }

    @Test public void readsTheLevelFromTheAddress() {
        String[][] expected = {
                {"台64線快速公路23公里（往西）", "T64||"}, {"台65線快速公路1.8公里（往板橋）", "T65||"}, {"國道十號東向14.7公里", "N10||"},
                {"臺84線快速公路10.2公里處", "T84||"}, {"台61桃園段46.85K處", "T61||"}, {"萬瑞快速道路(台62線)3.4K(西行)", "T62||"},
                {"中環路2段台65線高架下（新泰路401巷29號對面）", "|T65|S中環路,S新泰路"}, {"中環路3段台65線下橋墩（往中原路）", "|T65|S中環路"},
                {"快速路一段與986巷口(台66線快速道路24k+160下方)", "|T66|S快速路"},
                {"中正路1203號前（往中山路方向）", "||S中正路"}, {"澄觀路與鳳仁路口", "||S澄觀路,S鳳仁路"},
                // On either level, or a crossing of the expressway itself.
                {"水源路、源遠路(台62下匝道處)", "||"}, {"台68線竹東匝道口與北興路三段", "||"}, {"中豐路與台68線路口", "||"}, {"台61線南下平面50.8K處", "||"},
                {"西濱路一段與西濱路二段265巷口(台61線)", "||"}, {"大安區台61線143.5K(近南埔路)", "||"}, {"建國高架道和平東路上方", "||"},
                {"水源快速道路同安街口", "||"}, {"桃園交流道南下入口環道", "||"}, {"大海里1鄰7號", "||"}, {"", "||"},
        };
        for (String[] e : expected) assertEquals(e[0], e[1], read(e[0]));
    }

    private static RouteCameras.Road step(int from, String kind, String... names) {
        List<RouteStep.Cue> cues = new ArrayList<>();
        for (String name : names) cues.add(new RouteStep.Cue("TYPE_TO_ROAD_NAME", name, null));
        return RouteStep.road(from, names.length == 0 ? "" : names[0], kind, "", cues);
    }

    /** Whether a camera 12 m beside a route north, 1000 m along it, is announced. The steps begin every 500 m. */
    private static boolean announced(String address, RouteCameras.Road... roads) {
        SpeedCameraData data = RouteCamerasTest.data(RouteCamerasTest.row(12, 1000, -1, 180, "speed", address));
        return !RouteCamerasTest.route(0, 0, 0, 500, 0, 1000, 0, 1500, 0, 2000).passes(data, Arrays.asList(roads)).isEmpty();
    }

    @Test public void leavesAnExpresswayCameraOutInTheStreetBeneath() {
        String camera = "台64線快速公路23公里（往西）";
        assertEquals(false, announced(camera, step(0, "TURN", "106甲縣道", "中正路")));
        assertEquals(false, announced(camera, step(0, "TURN", "Zhongzheng Rd")));
        assertTrue(announced(camera, step(0, "MERGE", "台64線")));
        assertTrue("one of its names", announced(camera, step(0, "MERGE", "台15線", "台64線")));
        assertTrue("getting on right after", announced(camera, step(0, "TURN", "中正路"), step(2, "MERGE", "台64線")));
        assertTrue("a ramp", announced(camera, step(0, "ON_RAMP", "中正路")));
        assertTrue("no name", announced(camera, step(0, "TURN")));
        assertTrue("no steps", announced(camera));
        assertTrue("maybe the same by another name", announced("台61線60.1公里處", step(0, "TURN", "西濱路三段")));
        assertTrue(announced(camera, step(0, "TURN", "新北環河快速道路")));
    }

    @Test public void leavesAStreetCameraOutUpOnTheExpressway() {
        String camera = "中正路1203號前（往中山路方向）";
        assertEquals(false, announced(camera, step(0, "MERGE", "台64線")));
        assertEquals("well up the ramp", false, announced(camera, step(1, "ON_RAMP", "National Freeway 1")));
        assertTrue("at the foot of it", announced(camera, step(0, "TURN", "中正路"), step(2, "ON_RAMP", "台64線")));
        assertTrue("down again", announced(camera, step(0, "MERGE", "台64線"), step(1, "OFF_RAMP", "台64線")));
        assertTrue(announced(camera, step(0, "TURN", "中正路")));
        assertTrue("a road with crossings", announced(camera, step(0, "MERGE", "台61線")));
        assertEquals("but not above that", false, announced("快速路一段與986巷口(台66線快速道路24k+160下方)", step(0, "MERGE", "台66線")));
        assertTrue("may be on either", announced("水源路、源遠路(台62下匝道處)", step(0, "MERGE", "台62線")));
    }

    /** The old check went by the first name of a step only. */
    @Test public void knowsARoadByAnyOfItsNames() {
        assertTrue(announced("麥金路749號前", step(0, "TURN", "基金一路", "麥金路")));
        assertEquals(false, announced("麥金路749號前", step(0, "TURN", "基金一路")));
    }

    @Test public void readsMostOfTheList() throws Exception {
        int up = 0, street = 0, unsure = 0;
        long start = System.nanoTime();
        for (SpeedCameraData data : new SpeedCameraData[] {SpeedCameraData.parse(SpeedCameraDataTest.bundled()), SpeedCameraData.parse(SpeedCameraDataTest.bundledTech())}) {
            for (SpeedCameraData.Camera c : data.cameras) if (!c.level.expressway.isEmpty()) up++; else if (!c.level.streets.isEmpty()) street++; else unsure++;
        }
        System.out.println("up " + up + ", in the streets " + street + ", unsure " + unsure + ", " + (System.nanoTime() - start) / 1_000_000 + " ms");
        assertTrue(up > 200 && street > 2000);
        assertEquals(Collections.emptyList(), CameraRoad.UNKNOWN.streets);
    }
}
