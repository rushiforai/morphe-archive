package app.spicetify.extension.spotify.extensions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class LocalDataTest {
    private final Context context = RuntimeEnvironment.getApplication();

    @Test
    public void aFullListOfWhatTheUserWroteRefusesANewEntryButStillUpdatesAnOldOne() throws JSONException {
        LocalData data = new LocalData("test_kept", 2, false);
        assertTrue(data.put(context, "a", entry(1)));
        assertTrue(data.put(context, "b", entry(2)));

        assertFalse(data.put(context, "c", entry(3)));
        assertTrue(data.put(context, "a", entry(4)));

        assertNull(data.get(context, "c"));
        assertEquals(4, data.get(context, "a").getInt("n"));
    }

    @Test
    public void aFullListOfCountsDropsTheOneChangedLongestAgo_andItsOrderSurvivesARestart() throws JSONException {
        LocalData data = new LocalData("test_evicted", 2, true);
        data.put(context, "a", entry(1));
        data.put(context, "b", entry(2));
        data.put(context, "a", entry(3));

        assertTrue(data.put(context, "c", entry(4)));

        LocalData restarted = new LocalData("test_evicted", 2, true);
        assertEquals(Arrays.asList("a", "c"), new ArrayList<>(restarted.all(context).keySet()));
        assertEquals(3, restarted.get(context, "a").getInt("n"));
        restarted.clear(context);
        assertTrue(new LocalData("test_evicted", 2, true).all(context).isEmpty());
    }

    private static JSONObject entry(int n) throws JSONException {
        return new JSONObject().put("n", n);
    }
}
