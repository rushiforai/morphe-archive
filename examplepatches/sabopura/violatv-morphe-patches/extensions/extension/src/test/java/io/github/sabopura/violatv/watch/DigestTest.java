package io.github.sabopura.violatv.watch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.app.NotificationManager;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.content.Context;
import android.content.res.Resources;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.Executor;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Switches;

/** The morning digest: last night's streams and clips of the listed channels, made once a morning, and its note. */
public class DigestTest {
    private static final long HOUR = 60 * 60_000L;
    @Rule
    public final TemporaryFolder disk = new TemporaryFolder();
    private final Executor worker = Watch.worker;
    private final Digest.Fetch pictures = Digest.pictures;
    private final Locale locale = Locale.getDefault();
    private final TimeZone zone = TimeZone.getDefault();
    private Application app;
    private JobScheduler jobs;
    private NotificationManager notifications;
    private final MemoryPreferences store = new MemoryPreferences();
    private final List<String> fetched = new ArrayList<>();

    private static String iso(long millis) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date(millis));
    }

    private static String video(long start, long seconds, String game, String... chapters) {
        StringBuilder moments = new StringBuilder();
        for (int i = 0; i < chapters.length; i++) {
            moments.append(i == 0 ? "" : ",").append("{\"node\":{\"details\":{\"game\":{\"displayName\":\"").append(chapters[i]).append("\"}}}}");
        }
        return "{\"node\":{\"createdAt\":\"" + iso(start) + "\",\"lengthSeconds\":" + seconds + ",\"game\":{\"displayName\":\"" + game
                + "\"},\"moments\":{\"edges\":[" + moments + "]}}}";
    }

    private static String clip(String slug, long views) {
        return "{\"node\":{\"slug\":\"" + slug + "\",\"title\":\"" + slug + " title\",\"viewCount\":" + views + ",\"durationSeconds\":38,"
                + "\"thumbnailURL\":\"https://static-cdn.jtvnw.net/twitch-video-assets/a/landscape/thumb/thumb-0-1920x1080.jpg\"}}";
    }

    /** The phone's clock somewhere it is [hour] o'clock now. */
    private static void clockAt(int hour) {
        int utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).get(Calendar.HOUR_OF_DAY);
        int offset = Math.floorMod(hour - utc + 11, 24) - 11;
        TimeZone.setDefault(TimeZone.getTimeZone(String.format(Locale.ROOT, "GMT%+03d:00", offset)));
    }

    @Before
    public void phone() {
        Switches.reset();
        Watch.worker = Runnable::run;
        Digest.pictures = (url, file, until) -> {
            fetched.add(url);
            Files.write(file.toPath(), new byte[] {1, 2, 3});
        };
        app = mock(Application.class);
        when(app.getApplicationContext()).thenReturn(app);
        when(app.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        when(app.getCacheDir()).thenAnswer(call -> disk.getRoot());
        jobs = mock(JobScheduler.class);
        when(app.getSystemService(JobScheduler.class)).thenReturn(jobs);
        notifications = mock(NotificationManager.class);
        when(notifications.areNotificationsEnabled()).thenReturn(true);
        when(app.getSystemService(NotificationManager.class)).thenReturn(notifications);
        Resources resources = mock(Resources.class);
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenReturn(7);
        when(app.getResources()).thenReturn(resources);
        when(app.getSharedPreferences(Watch.FILE, Context.MODE_PRIVATE)).thenReturn(store);
    }

    @After
    public void reset() {
        Watch.worker = worker;
        Digest.pictures = pictures;
        Locale.setDefault(locale);
        TimeZone.setDefault(zone);
        Switches.reset();
    }

    @Test
    public void theNightRunsFrom18OfTheDayBeforeAndAMorningIsFrom5To12() {
        Calendar now = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"), Locale.ROOT);
        now.clear();
        now.set(2026, Calendar.NOVEMBER, 29, 6, 12);
        Calendar from = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tokyo"), Locale.ROOT);
        from.setTimeInMillis(Digest.from(now));
        assertEquals(28, from.get(Calendar.DAY_OF_MONTH));
        assertEquals(18, from.get(Calendar.HOUR_OF_DAY));
        assertTrue(Digest.morning(now));
        now.set(Calendar.HOUR_OF_DAY, 4);
        assertFalse(Digest.morning(now));
        now.set(Calendar.HOUR_OF_DAY, 12);
        assertFalse(Digest.morning(now));
        assertEquals("2026-333", Digest.day(now));
    }

    @Test
    public void aChannelsNightHasTheStreamsThatRanInItTheirGamesInOrderAndThreeClips() throws Exception {
        long from = 1_000_000_000_000L;
        long now = from + 12 * HOUR;
        JSONObject data = new JSONObject("{\"user\":{\"login\":\"nightowl\",\"displayName\":\"夜ふかし\",\"videos\":{\"edges\":["
                + video(from + 4 * HOUR, 2 * 3600, "Just Chatting") + ","
                + video(from - HOUR, 3 * 3600, "Overwatch", "Overwatch", "Special Events") + ","
                + video(from - 30 * HOUR, 3600, "Chess") + ",null,{\"node\":{\"createdAt\":\"x\"}},"
                + "{\"node\":{\"createdAt\":\"" + iso(from) + "\",\"lengthSeconds\":999999}}]},\"clips\":{\"edges\":["
                + clip("a", 900) + ",null," + clip("b", 50) + ",{\"node\":{\"slug\":\"\"}}," + clip("c", 9) + "," + clip("d", 1) + "]}}}");
        JSONObject night = Digest.read(data, from, now);
        assertEquals("夜ふかし", night.getString("name"));
        assertEquals(from - HOUR, night.getLong("start"));
        assertEquals(from + 6 * HOUR, night.getLong("end"));
        assertEquals(300, night.getInt("minutes"));
        assertEquals("[\"Overwatch\",\"Special Events\",\"Just Chatting\"]", night.getJSONArray("games").toString());
        JSONArray clips = night.getJSONArray("clips");
        assertEquals(3, clips.length());
        assertEquals("c", clips.getJSONObject(2).getString("slug"));
        assertNull(Digest.read(new JSONObject("{\"user\":null}"), from, now));
        JSONObject quiet = Digest.read(new JSONObject("{\"user\":{\"login\":\"x\",\"displayName\":null}}"), from, now);
        assertEquals("x", quiet.getString("name"));
        assertEquals(0, quiet.getInt("minutes"));
        assertEquals(0, quiet.getJSONArray("clips").length());
    }

    @Test
    public void aStreamStillLiveCountsUpToNowAndItsVideoBeingRecordedIsLeftForIt() throws Exception {
        long from = 1_000_000_000_000L;
        long now = from + 12 * HOUR;
        long live = now - 2 * HOUR;
        JSONObject night = Digest.read(new JSONObject("{\"user\":{\"login\":\"nightowl\",\"stream\":{\"createdAt\":\"" + iso(live)
                + "\",\"game\":{\"displayName\":\"Chess\"}},\"videos\":{\"edges\":[" + video(live + 60_000, 7000, "Chess") + ","
                + video(from + HOUR, 3600, "Overwatch") + "]}}}"), from, now);
        assertTrue(night.getBoolean("live"));
        assertEquals(from + HOUR, night.getLong("start"));
        assertEquals(now, night.getLong("end"));
        assertEquals(180, night.getInt("minutes"));
        assertEquals("[\"Overwatch\",\"Chess\"]", night.getJSONArray("games").toString());
        // A live stream with no game, or a start not yet past, adds no game, or nothing.
        JSONObject plain = Digest.read(new JSONObject("{\"user\":{\"login\":\"x\",\"stream\":{\"createdAt\":\"" + iso(live) + "\"}}}"), from, now);
        assertEquals(0, plain.getJSONArray("games").length());
        JSONObject ahead = Digest.read(new JSONObject("{\"user\":{\"login\":\"x\",\"stream\":{\"createdAt\":\"" + iso(now + HOUR) + "\"}}}"), from, now);
        assertFalse(ahead.getBoolean("live"));
    }

    @Test
    public void theDigestFetchesSmallPicturesFromTwitchOnlyAndLeavesOutAChannelThatFails() throws Exception {
        File folder = new File(disk.getRoot(), Digest.FOLDER);
        assertTrue(folder.mkdirs());
        File old = new File(folder, "old.jpg");
        Files.write(old.toPath(), new byte[] {9});
        long now = System.currentTimeMillis();
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(eq(StitchedAds.GQL), anyString(), eq(Digest.MOST_BYTES))).thenAnswer(call -> {
                String login = new JSONObject((String) call.getArgument(1)).getJSONObject("variables").getString("login");
                if (login.equals("gone")) throw new IOException("offline");
                return "{\"data\":{\"user\":{\"login\":\"" + login + "\",\"videos\":{\"edges\":[" + video(now - 3 * HOUR, 3600, "Chess")
                        + "]},\"clips\":{\"edges\":[" + clip("a/b", 5) + ",{\"node\":{\"slug\":\"x\",\"thumbnailURL\":\"https://evil.example/x-1x1.jpg\"}}]}}}}";
            });
            // Nobody answering leaves the last digest and its pictures as they are.
            assertNull(Digest.make(app, new String[] {"gone"}, now - 12 * HOUR, now, () -> false));
            assertTrue(old.exists());
            // A run Android stopped, before its asks or among its pictures, keeps nothing new either.
            assertNull(Digest.make(app, new String[] {"nightowl"}, now - 12 * HOUR, now, () -> true));
            boolean[] stopped = {false};
            Digest.Fetch fetch = Digest.pictures;
            Digest.pictures = (url, file, until) -> {
                stopped[0] = true;
                fetch.into(url, file, until);
            };
            assertNull(Digest.make(app, new String[] {"nightowl", "nightowl"}, now - 12 * HOUR, now, () -> stopped[0]));
            assertTrue(old.exists());
            Digest.pictures = fetch;
            fetched.clear();
            JSONObject card = Digest.make(app, new String[] {"nightowl", "gone"}, now - 12 * HOUR, now, () -> false);
            assertEquals(1, card.getJSONArray("channels").length());
            JSONArray clips = card.getJSONArray("channels").getJSONObject(0).getJSONArray("clips");
            assertEquals("a_b.jpg", clips.getJSONObject(0).getString("picture"));
            assertEquals("", clips.getJSONObject(1).getString("picture"));
            // The new pictures wait beside the last card's until the new digest is kept.
            assertTrue(old.exists());
            Digest.settle(app);
        }
        assertEquals(1, fetched.size());
        assertTrue(fetched.get(0).endsWith("/thumb-0-320x180.jpg"));
        assertFalse(old.exists());
        assertTrue(new File(folder, "a_b.jpg").exists());
        assertFalse(new File(disk.getRoot(), Digest.COMING).exists());
        Digest.pictures = (url, file, until) -> {
            Files.write(file.toPath(), new byte[] {1});
            throw new IOException("cut off");
        };
        JSONObject clip = new JSONObject().put("slug", "z").put("url", "https://static-cdn.jtvnw.net/p/z-1920x1080.jpg");
        assertEquals("", Digest.picture(clip, folder, Long.MAX_VALUE));
        assertFalse(new File(folder, "z.jpg").exists());
        // Past the minute for the pictures, none is fetched.
        fetched.clear();
        Digest.pictures = (url, file, until) -> fetched.add(url);
        assertEquals("", Digest.picture(clip, folder, System.currentTimeMillis() - 1));
        assertTrue(fetched.isEmpty());
    }

    @Test
    public void aPictureIsReadWholeUpToItsLimitFromItsHostOnlyAndInTime() throws Exception {
        // android.jar has no HTTP server, so a plain socket answers, one request at a time.
        java.net.ServerSocket server = new java.net.ServerSocket(0, 8, java.net.InetAddress.getByName("127.0.0.1"));
        String host = "http://127.0.0.1:" + server.getLocalPort();
        Thread serving = new Thread(() -> {
            while (!server.isClosed()) {
                try (java.net.Socket client = server.accept()) {
                    java.io.BufferedReader request = new java.io.BufferedReader(new java.io.InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                    String path = request.readLine().split(" ")[1];
                    for (String header = request.readLine(); header != null && !header.isEmpty(); header = request.readLine()) {
                        // The headers are not needed.
                    }
                    byte[] body = path.equals("/big.jpg") ? new byte[Digest.PICTURE_BYTES + 10] : "picture".getBytes(StandardCharsets.UTF_8);
                    String head = path.equals("/moved.jpg") ? "302 Found\r\nLocation: " + host + "/small.jpg\r\nContent-Length: 0"
                            : "200 OK\r\nContent-Length: " + body.length;
                    java.io.OutputStream out = client.getOutputStream();
                    out.write(("HTTP/1.1 " + head + "\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                    if (!path.equals("/moved.jpg")) out.write(body);
                    out.flush();
                } catch (IOException closed) {
                    // The client left, or the test ended.
                }
            }
        });
        serving.setDaemon(true);
        serving.start();
        try {
            File copy = new File(disk.getRoot(), "copy.jpg");
            Digest.download(host + "/small.jpg", copy, Long.MAX_VALUE);
            assertEquals("picture", new String(Files.readAllBytes(copy.toPath()), StandardCharsets.UTF_8));
            assertTrue(failure(host + "/big.jpg", copy, Long.MAX_VALUE).contains("larger"));
            // A redirect could lead to another host: it is a failure, not followed.
            assertTrue(failure(host + "/moved.jpg", copy, Long.MAX_VALUE).contains("302"));
            assertTrue(failure(host + "/small.jpg", copy, 0).contains("too long"));
        } finally {
            server.close();
        }
    }

    private static String failure(String url, File file, long until) {
        try {
            Digest.download(url, file, until);
            throw new AssertionError(url + " was read");
        } catch (IOException failed) {
            return failed.getMessage();
        }
    }

    private static JSONObject card(int... minutes) throws Exception {
        JSONArray channels = new JSONArray();
        for (int i = 0; i < minutes.length; i++) {
            channels.put(new JSONObject().put("name", "C" + i).put("minutes", minutes[i])
                    .put("games", i == 0 ? new JSONArray().put("Chess") : new JSONArray()));
        }
        return new JSONObject().put("channels", channels);
    }

    @Test
    public void theNoteSaysWhoStreamedUpToThreeThenHowManyMore() throws Exception {
        assertNull(Digest.summary(card(0, 0), true));
        assertEquals("C0 1h (Chess), C2 30m", Digest.summary(card(60, 0, 30), false));
        assertEquals("C0 1 時間（Chess）、C1 1 分、C2 2 分、ほか 2 人", Digest.summary(card(60, 1, 2, 3, 4), true));
        assertEquals("C0 1h (Chess), C1 1m, C2 2m and 1 more", Digest.summary(card(60, 1, 2, 3), false));
    }

    @Test
    public void theNoteIsPostedQuietlyOnlyWithSomeoneAndWhileAllowed() throws Exception {
        Locale.setDefault(Locale.JAPAN);
        assertFalse(Digest.post(app, card(0)));
        assertTrue(Digest.post(app, card(90)));
        Locale.setDefault(Locale.US);
        when(notifications.areNotificationsEnabled()).thenReturn(false);
        assertFalse(Digest.post(app, card(90)));
        verify(notifications, times(1)).notify(eq(Notes.TAG), eq(Digest.NOTE), any());
    }

    private void digesting() {
        Switches.set(Features.INTERFACE_WATCH, true);
        Switches.list(Features.LIST_INTERFACE_WATCH_CHANNELS, "nightowl");
        Switches.tick(Features.CHECK_INTERFACE_WATCH_TOGETHER, false);
        Switches.tick(Features.CHECK_INTERFACE_WATCH_MORNING, true);
    }

    @Test
    public void aRunAndroidStopsOnceItsAsksAreAnsweredKeepsNothingAndTheNextMakesIt() throws Exception {
        digesting();
        clockAt(8);
        long now = System.currentTimeMillis();
        int[] asked = {0};
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> {
                asked[0]++;
                return "{\"data\":{\"user\":{\"login\":\"nightowl\",\"videos\":{\"edges\":[" + video(now - 5 * HOUR, 7200, "Chess") + "]}}}}";
            });
            // Android stops the run just as its ask is answered: the digest it made is neither kept nor told, and the
            // morning is not marked as done.
            Watch.morning(app, () -> asked[0] > 0);
            assertEquals(1, asked[0]);
            assertEquals("", store.getString(Digest.KEY, ""));
            assertEquals("", store.getString(Digest.MADE, ""));
            verify(notifications, never()).notify(eq(Notes.TAG), eq(Digest.NOTE), any());
            // The next run makes it.
            Watch.morning(app, () -> false);
            assertTrue(store.getString(Digest.KEY, "").contains("\"minutes\":120"));
        }
    }

    @Test
    public void theMorningJobRunsHourlyWhileChargingOnWiFiAndGoesWithTheCheck() {
        digesting();
        Watch.refresh(app);
        verify(jobs, times(1)).schedule(any());
        JobInfo hourly = mock(JobInfo.class);
        when(hourly.getIntervalMillis()).thenReturn(HOUR);
        when(jobs.getPendingJob(Watch.MORNING_JOB)).thenReturn(hourly);
        Watch.refresh(app);
        verify(jobs, times(1)).schedule(any());
        Switches.tick(Features.CHECK_INTERFACE_WATCH_MORNING, false);
        Watch.morning(app, () -> false);
        verify(jobs).cancel(Watch.MORNING_JOB);
    }

    @Test
    public void theFirstRunOfAMorningMakesTheDigestAndLaterOnesDoNothing() throws Exception {
        digesting();
        clockAt(8);
        Locale.setDefault(Locale.JAPAN);
        long now = System.currentTimeMillis();
        int[] asked = {0};
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> {
                asked[0]++;
                return "{\"data\":{\"user\":{\"login\":\"nightowl\",\"videos\":{\"edges\":[" + video(now - 5 * HOUR, 7200, "Chess") + "]}}}}";
            });
            // A run Android stopped asks nothing and keeps nothing.
            Watch.morning(app, () -> true);
            assertEquals(0, asked[0]);
            assertEquals("", store.getString(Digest.KEY, ""));
            WatchJob job = org.mockito.Mockito.spy(new WatchJob());
            org.mockito.Mockito.doReturn(app).when(job).getApplicationContext();
            JobParameters params = mock(JobParameters.class);
            when(params.getJobId()).thenReturn(Watch.MORNING_JOB);
            job.onStartJob(params);
            Watch.morning(app, () -> false);
            assertEquals(1, asked[0]);
            assertTrue(store.getString(Digest.KEY, "").contains("\"minutes\":120"));
            verify(notifications, times(1)).notify(eq(Notes.TAG), eq(Digest.NOTE), any());
            // A morning run with no answer marks nothing, and tries again at the next.
            store.edit().putString(Digest.MADE, "").apply();
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenThrow(new IOException("offline"));
            asked[0] = 0;
            Watch.morning(app, () -> false);
            assertEquals("", store.getString(Digest.MADE, ""));
            asked[0] = 1;
            // In the afternoon a new day's digest waits for the next morning.
            store.edit().putString(Digest.MADE, "").apply();
            clockAt(15);
            Watch.morning(app, () -> false);
            assertEquals(1, asked[0]);
            when(app.getSharedPreferences(anyString(), anyInt())).thenThrow(new IllegalStateException("locked"));
            Watch.morning(app, () -> false);
        }
        assertTrue(Guard.failed(Watch.FEATURE));
    }
}
