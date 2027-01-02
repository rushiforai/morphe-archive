package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class SentencesTest {
    private static CameraPlace place(int limit, int slow, String... kinds) {
        return new CameraPlace(0, Collections.singletonList(new SpeedCameraData.Camera("a", false, true, false, false, 0, 0, -1, 0, limit, slow,
                "", null, Arrays.asList(kinds))));
    }

    private static void says(String chinese, String english, CameraPlace place, int metres, int speed) {
        assertEquals(chinese, Sentences.ahead(place, metres, speed, true));
        assertEquals(english, Sentences.ahead(place, metres, speed, false));
    }

    @Test public void aCamera() {
        says("前方 300 公尺有測速照相，速限 50，目前時速 62", "Speed camera in 300 meters, limit 50. Your speed is 62", place(50, 0, "speed"), 304, 62);
        says("前方 300 公尺有測速照相，速限 50", "Speed camera in 300 meters, limit 50", place(50, 0, "speed"), 304, Sentences.UNKNOWN);
        says("前方 300 公尺有測速照相，目前時速 62", "Speed camera in 300 meters. Your speed is 62", place(0, 0, "speed"), 304, 62);
        says("前方 300 公尺有測速照相", "Speed camera in 300 meters", place(0, 0, "speed"), 304, Sentences.UNKNOWN);
        says("前方 300 公尺有測速照相，速限 60，慢車道 50，目前時速 62", "Speed camera in 300 meters, limit 60, slow lane 50. Your speed is 62", place(60, 50, "speed"), 304, 62);
        says("前方 500 公尺有區間測速，速限 70，目前時速 82", "Average speed check in 500 meters, limit 70. Your speed is 82", place(70, 0, "average"), 510, 82);
        says("前方 500 公尺進入區間測速", "Average speed check in 500 meters", place(0, 0, "average"), 510, Sentences.UNKNOWN);
    }

    @Test public void enforcement() {
        says("前方 150 公尺有科技執法，闖紅燈", "Traffic enforcement in 150 meters, red light", place(50, 0, "red"), 149, 62);
        says("前方 150 公尺有科技執法", "Traffic enforcement in 150 meters", place(0, 0, "red", "lane", "turn"), 149, 62);
        says("前方 150 公尺有科技執法", "Traffic enforcement in 150 meters", place(0, 0, "something new"), 149, 62);
        says("前方 150 公尺有科技執法測速，速限 50，目前時速 62", "Traffic enforcement in 150 meters, limit 50. Your speed is 62", place(50, 0, "red", "speed"), 149, 62);
    }

    @Test public void theNumberIsRightWhenItIsHeard() {
        assertEquals("50 km/h, a sentence after 0.3 s and its number a second later", 92, Sentences.heard(110, 50 / 3.6, 300), 1);
        assertEquals("no faster than is known", 110, Sentences.heard(110, Double.NaN, 300));
        assertEquals("standing", 110, Sentences.heard(110, 0, 300));
        assertEquals(10, Sentences.heard(12, 30, 300));
        assertEquals("the last position is a second old", 27.8, Sentences.driven(27.8, 1000), 0.1);
        assertEquals("nobody knows after that", 2 * 27.8, Sentences.driven(27.8, 60_000), 0.1);
        assertEquals(true, Sentences.right(110, 97, false));
        assertEquals("said anew", false, Sentences.right(110, 90, false));
        assertEquals("rather than not at all", true, Sentences.right(110, 90, true));
    }

    @Test public void onWhichOfTwoRoads() {
        CameraPlace camera = place(50, 0, "speed"), red = place(0, 0, "red");
        assertEquals("前方 300 公尺有測速照相，速限 50，目前時速 62，平面道路上", Sentences.ahead(camera, 304, 62, "平面道路上", true));
        assertEquals("Speed camera in 300 meters, limit 50. Your speed is 62. It is at street level", Sentences.ahead(camera, 304, 62, "at street level", false));
        assertEquals("前方 150 公尺有科技執法，闖紅燈，高架道路上", Sentences.ahead(red, 149, 62, "高架道路上", true));
        assertEquals("Traffic enforcement in 150 meters, red light, on the elevated road", Sentences.ahead(red, 149, 62, "on the elevated road", false));
    }

    @Test public void distancesAreRoundedAsEverywhere() {
        CameraPlace camera = place(0, 0, "speed");
        for (String[] each : new String[][] {{"44", "40 公尺", "40 meters"}, {"287", "290 公尺", "290 meters"}, {"330", "350 公尺", "350 meters"}, {"640", "650 公尺", "650 meters"},
                {"975", "1 公里", "1 kilometer"}, {"1000", "1 公里", "1 kilometer"}, {"1240", "1.2 公里", "1.2 kilometers"}, {"2000", "2 公里", "2 kilometers"}}) {
            says("前方 " + each[1] + "有測速照相", "Speed camera in " + each[2], camera, Integer.parseInt(each[0]), Sentences.UNKNOWN);
        }
    }

    @Test public void theRest() {
        assertEquals("超速，目前時速 62，速限 50", Sentences.speeding(62, 50, true));
        assertEquals("You are speeding. 62, limit 50", Sentences.speeding(62, 50, false));
        assertEquals("進入區間測速，速限 70", Sentences.entered(70, true));
        assertEquals("進入區間測速", Sentences.entered(0, true));
        assertEquals("Average speed check, limit 70", Sentences.entered(70, false));
        assertEquals("平均時速 75，超過速限 5", Sentences.average(75, 70, true));
        assertEquals("Average speed 75, 5 over the limit", Sentences.average(75, 70, false));
        assertEquals("區間測速終點，平均時速 68", Sentences.left(68, true));
        assertEquals("區間測速終點", Sentences.left(Sentences.UNKNOWN, true));
        assertEquals("End of average speed check, average 68", Sentences.left(68, false));
        assertEquals("通過", Sentences.passed(true));
        for (int metres = 1; metres < 3000; metres += 7) assertFalse(Sentences.ahead(place(50, 0, "speed"), metres, 62, true).contains("米"));
    }
}
