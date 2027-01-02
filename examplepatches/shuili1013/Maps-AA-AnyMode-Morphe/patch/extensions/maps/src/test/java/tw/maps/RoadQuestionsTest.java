package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RoadQuestionsTest {
    private static CameraPlace place(String kind, String... ids) {
        SpeedCameraData.Camera[] all = new SpeedCameraData.Camera[ids.length];
        for (int i = 0; i < ids.length; i++) all[i] = new SpeedCameraData.Camera(ids[i], false, true, false, false, 25, 121.5, 90, 90, 50, 0, "", CameraRoad.UNKNOWN, Collections.singletonList(kind));
        return new CameraPlace(100, Arrays.asList(all));
    }

    @Test public void onlyOnePointIsAskedAbout() {
        assertEquals("tw-abcd", RoadQuestions.point(place("speed", "tw-abcd")));
        assertEquals("tw-abcd", RoadQuestions.point(place("speed", "tw-abcd/local", "tw-abcd/local/1")));
        assertNull(RoadQuestions.point(place("speed", "tw-abcd", "tw-efgh")));
        assertNull(RoadQuestions.point(place("average", "tw-abcd")));
        assertNull(RoadQuestions.point(null));
    }

    @Test public void twoOfARouteAreChosenEachAsLikely() {
        java.util.Random random = new java.util.Random(1);
        int[] times = new int[10];
        for (int run = 0; run < 20_000; run++) {
            int open = RoadQuestions.A_TRIP;
            for (int i = 0; i < 10; i++) if (RoadQuestions.chosen(open, 9 - i, false, random.nextDouble())) { times[i]++; open--; }
            assertEquals(0, open);
        }
        for (int n : times) assertEquals(4000, n, 250);
    }

    @Test public void oneAUserReportedIsAlwaysAskedAboutWhileThereIsAQuestionLeft() {
        assertTrue(RoadQuestions.chosen(1, 50, true, 0.99));
        assertFalse(RoadQuestions.chosen(0, 0, true, 0));
    }

    @Test public void theSameIsAskedAgainAfterThirtyDays() {
        SharedPreferences answers = RuntimeEnvironment.getApplication().getSharedPreferences("q", Context.MODE_PRIVATE);
        long now = 1_800_000_000_000L, day = 24 * 60 * 60_000L;
        answers.edit().putLong("tw-new1", now - 29 * day).putLong("tw-old1", now - 31 * day).putLong("tw-ahead", now + day).commit();
        assertEquals(Collections.singleton("tw-new1"), RoadQuestions.lately(answers, now));
        assertEquals(1, answers.getAll().size());
    }

    @Test public void itIsAskedInTheWordsOfItsKind() {
        assertEquals("測速照相還在嗎？", RoadQuestions.title(place("speed", "tw-abcd"), true));
        assertEquals("科技執法還在嗎？", RoadQuestions.title(place("red", "tw-abcd"), true));
        assertEquals("Speed camera still there?", RoadQuestions.title(place("speed", "tw-abcd"), false));
    }
}
