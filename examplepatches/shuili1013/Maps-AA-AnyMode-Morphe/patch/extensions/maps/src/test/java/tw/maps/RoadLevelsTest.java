package tw.maps;

import static org.junit.Assert.assertEquals;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RoadLevelsTest {
    private static CameraPlace place(String... ids) {
        List<SpeedCameraData.Camera> cameras = new ArrayList<>();
        for (String id : ids) cameras.add(new SpeedCameraData.Camera(id, false, true, false, false, 0, 0, -1, 0, 50, 0, "", null, Collections.singletonList("speed")));
        return new CameraPlace(0, cameras);
    }

    @Test public void onlyWhereThereAreTwo() throws Exception {
        RoadLevels levels = RoadLevels.read("{\"format\":\"tw-road-levels\",\"up\":[\"a\"],\"down\":[\"b\",\"c\"]}");
        assertEquals("高架道路上", levels.words(place("a"), true));
        assertEquals("on the elevated road", levels.words(place("a/local"), false));
        assertEquals("平面道路上", levels.words(place("b", "c/local/2"), true));
        assertEquals("at street level", levels.words(place("b"), false));
        assertEquals("", levels.words(place("d"), true));
        assertEquals(true, levels.differ("a", "b/local") && levels.differ("c", "a"));
        assertEquals("not known", false, levels.differ("a", "d") || levels.differ("b", "c") || levels.differ("a", "a"));
        assertEquals("one place with cameras on both", "", levels.words(place("a", "b"), true));
    }

    @Test public void theBundledOnes() throws Exception {
        for (String up : new String[] {"", "../", "../../"}) {
            Path file = Paths.get(up + "patches/src/main/resources/tw_road_levels/levels.json");
            if (!Files.exists(file)) continue;
            RoadLevels levels = RoadLevels.read(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
            assertEquals("the viaduct of Civic Boulevard", "高架道路上", levels.words(place("tw-6ygvq5r6"), true));
            assertEquals("and the street under it", "平面道路上", levels.words(place("tw-dkh05659"), true));
            assertEquals("台74線35K and the junction beneath it", true, levels.differ("tw-p8yt6m95", "tw-0qbq8tmm"));
            return;
        }
        throw new AssertionError("no levels.json");
    }

    @Test public void whatIsToBeRead() {
        CameraAhead.Item item = new CameraAhead.Item(7, 1304, place("a"));
        CruiseAlert.Text text = CruiseAlert.text(item, 304, "高架道路上", true);
        assertEquals("測速照相", text.title);
        assertEquals("300 公尺 · 高架道路上", text.where);
        assertEquals("the same while the distance reads the same", true, text.same(CruiseAlert.text(item, 301, "高架道路上", true)));
        assertEquals(false, text.same(CruiseAlert.text(item, 250, "高架道路上", true)));
        assertEquals("300 m", CruiseAlert.text(item, 304, "", false).where);
    }
}
