package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** The Spade dispatcher's entry: every report but minute-watched dropped while on, its callback told it went. */
public class UsageReportsTest {
    private final List<Object> completed = new ArrayList<>();

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
        completed.clear();
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    /** Whether the dispatcher drops [event]; the callbacks told it went land in [completed]. */
    private boolean drops(String event, Object callback, boolean completionFails) {
        try (MockedStatic<UsageReports> reports = mockStatic(UsageReports.class, CALLS_REAL_METHODS)) {
            reports.when(() -> UsageReports.sent(any(), any())).thenAnswer(call -> {
                if (completionFails) throw new IllegalStateException("already resumed");
                return completed.add(call.getArgument(0));
            });
            return UsageReports.drop(event, callback);
        }
    }

    @Test
    public void onReportsAreDroppedAndTheirCallbackToldTheyWent() {
        Object callback = new Object();
        assertTrue(drops("screen_view", callback, false));
        assertEquals(1, completed.size());
        assertSame(callback, completed.get(0));
        assertTrue(drops("mobile_latency_event", null, false));
        assertEquals(1, completed.size());
    }

    @Test
    public void onWatchTimeStillGoes() {
        assertFalse(drops("minute-watched", new Object(), false));
        assertTrue(completed.isEmpty());
    }

    @Test
    public void offEveryReportGoes() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_USAGE_REPORTS] = false;
        switches(values);
        assertFalse(drops("screen_view", new Object(), false));
        assertTrue(completed.isEmpty());
    }

    @Test
    public void aFailedCompletionLetsTheReportGo() {
        assertFalse(drops("screen_view", new Object(), true));
        assertTrue(Guard.failed(Features.PRIVACY_USAGE_REPORTS));
        assertFalse(drops("video-play", null, false));
    }

    @Test
    public void aFailureLetsTheReportGo() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_USAGE_REPORTS));
        assertFalse(drops("screen_view", new Object(), false));
        assertTrue(Guard.failed(Features.PRIVACY_USAGE_REPORTS));
    }

    /** A sendSpadeEvents request carrying [events], as React Native's JavaScript sends it. */
    private static String batch(String encoding, String... events) throws Exception {
        JSONArray list = new JSONArray();
        for (String event : events) list.put(new JSONObject().put("event", event).put("properties", new JSONObject().put("user_id", "1")));
        JSONObject input = new JSONObject().put("data", Base64.getEncoder().encodeToString(UsageReports.gzip(list.toString())))
                .put("repository", "ultralight").put("encoding", encoding);
        return new JSONObject().put("query", "mutation SendEvents($input: SendSpadeEventsInput!) { sendSpadeEvents(input: $input) { statusCode } }")
                .put("variables", new JSONObject().put("input", input)).toString();
    }

    /** The event names a sendSpadeEvents request carries. */
    private static List<String> events(String body) throws Exception {
        JSONObject input = new JSONObject(body).getJSONObject("variables").getJSONObject("input");
        JSONArray list = new JSONArray(UsageReports.gunzip(Base64.getDecoder().decode(input.getString("data"))));
        List<String> names = new ArrayList<>();
        for (int i = 0; i < list.length(); i++) names.add(list.getJSONObject(i).getString("event"));
        return names;
    }

    /** What React Native's fetch reads under [key] when the map holds [value]. */
    private static String read(String key, String value) {
        try (MockedStatic<UsageReports> reports = mockStatic(UsageReports.class, CALLS_REAL_METHODS)) {
            reports.when(() -> UsageReports.readString(any(), anyString())).thenReturn(value);
            return UsageReports.body(new Object(), key);
        }
    }

    @Test
    public void onABatchLeavesWithOnlyWatchTime() throws Exception {
        String sent = read("string", batch("GZIP_B64", "pageview", "minute-watched", "benchmark_api_query", "minute-watched"));
        assertEquals(Arrays.asList("minute-watched", "minute-watched"), events(sent));
        assertEquals("ultralight", new JSONObject(sent).getJSONObject("variables").getJSONObject("input").getString("repository"));
        assertEquals(Arrays.asList(), events(read("string", batch("GZIP_B64", "pageview"))));
    }

    @Test
    public void onABatchOfOnlyWatchTimeAndOtherBodiesAreSentAsTheyWere() throws Exception {
        String watch = batch("GZIP_B64", "minute-watched");
        assertSame(watch, read("string", watch));
        String query = "{\"query\":\"query Feed { items }\"}";
        assertSame(query, read("string", query));
        assertEquals("multipart", read("formData", "multipart"));
        assertEquals(null, read("string", null));
    }

    @Test
    public void offBatchesAreSentAsTheyWere() throws Exception {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_USAGE_REPORTS] = false;
        switches(values);
        String all = batch("GZIP_B64", "pageview", "minute-watched");
        assertSame(all, read("string", all));
    }

    @Test
    public void anUnknownBatchIsSentAsItWasAndStopsTheFeature() throws Exception {
        String plain = batch("PLAIN", "pageview");
        assertSame(plain, read("string", plain));
        assertTrue(Guard.failed(Features.PRIVACY_USAGE_REPORTS));
        assertThrows(IOException.class, () -> UsageReports.gunzip(new byte[] {1, 2, 3}));
    }

    @Test
    public void aFailedSwitchReadSendsTheBatchAsItWas() throws Exception {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_USAGE_REPORTS));
        String all = batch("GZIP_B64", "pageview", "minute-watched");
        assertSame(all, read("string", all));
        assertTrue(Guard.failed(Features.PRIVACY_USAGE_REPORTS));
    }
}
