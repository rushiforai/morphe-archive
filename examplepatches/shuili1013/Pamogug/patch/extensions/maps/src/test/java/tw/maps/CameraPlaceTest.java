package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class CameraPlaceTest {
    private static final RouteCameras ROUTE = RouteCamerasTest.route(0, 0, 0, 5000);

    private static CameraPlace place(String... kinds) {
        String[] rows = new String[kinds.length];
        for (int i = 0; i < rows.length; i++) rows[i] = RouteCamerasTest.row(0, 1000 + i, -1, 180, kinds[i], "甲路");
        List<CameraPlace> places = CameraPlace.of(new ArrayList<>(), ROUTE.passes(RouteCamerasTest.data(rows)));
        assertEquals(1, places.size());
        assertEquals(rows.length, places.get(0).cameras.size());
        return places.get(0);
    }

    private static void check(String title, CameraPlace.Kind kind, String... kinds) {
        assertEquals(title, place(kinds).title(true));
        assertEquals(kind, place(kinds).kind);
    }

    @Test public void saysWhatItIs() {
        check("測速照相 速限 50 km/h", CameraPlace.Kind.SPEED, "speed");
        check("區間測速 速限 50 km/h", CameraPlace.Kind.ZONE, "lane average speed");
        check("科技執法 闖紅燈照相", CameraPlace.Kind.ENFORCEMENT, "red");
        check("科技執法 闖紅燈測速照相 速限 50 km/h", CameraPlace.Kind.ENFORCEMENT, "red speed");
        check("科技執法 未停讓行人", CameraPlace.Kind.ENFORCEMENT, "pedestrian");
        check("科技執法 未依標線行駛", CameraPlace.Kind.ENFORCEMENT, "lane");
        check("科技執法 測速等 2 項 速限 50 km/h", CameraPlace.Kind.ENFORCEMENT, "lane speed");
        check("科技執法 闖紅燈等 4 項", CameraPlace.Kind.ENFORCEMENT, "red pedestrian turn lane");
        check("科技執法", CameraPlace.Kind.ENFORCEMENT, "something new");
        // Two devices at one junction are one place with one card.
        check("科技執法 闖紅燈測速照相 速限 50 km/h", CameraPlace.Kind.ENFORCEMENT, "speed", "red");
        check("科技執法 未停讓行人等 2 項", CameraPlace.Kind.ENFORCEMENT, "lane", "pedestrian");
        assertEquals("Enforcement: red light, speed 50 km/h", place("red speed").title(false));
        assertEquals("a limit only where speed is measured", 0, place("red").limit);
        assertEquals(50, place("red", "speed").limit);
    }

    @Test public void joinsTheTwoLists() {
        String row = "臺北市,中正區,甲路,警察局,分局," + RouteCamerasTest.at(0, 1000) + ",南北雙向,60\r\n";
        List<CameraPlace> all = CameraPlace.of(ROUTE.passes(SpeedCameraDataTest.parse(row)), ROUTE.passes(RouteCamerasTest.data(
                RouteCamerasTest.row(0, 500, -1, 180, "red", "甲路"), RouteCamerasTest.row(0, 1060, -1, 180, "red speed", "甲路"),
                RouteCamerasTest.row(0, 1500, -1, 180, "junction", "甲路"), RouteCamerasTest.row(0, 2000, -1, 180, "average", "甲路"))));
        assertEquals(4, all.size());
        assertEquals(500, all.get(0).metres, 1);
        assertEquals("資料來源：縣市警察局", all.get(0).source(true));
        CameraPlace both = all.get(1);
        assertEquals(1000, both.metres, 1);
        assertEquals(2, both.ids().size());
        assertEquals("the speed camera's comes first", 60, both.limit);
        assertEquals("科技執法 闖紅燈測速照相 速限 60 km/h", both.title(true));
        assertEquals("資料來源：警政署、縣市警察局", both.source(true));
        assertTrue(both.wanted(true, false) && both.wanted(false, true));
        assertFalse(both.wanted(false, false));
        assertFalse(all.get(0).wanted(true, false));
        assertEquals(CameraPlace.Kind.ZONE, all.get(3).kind);
    }
}
