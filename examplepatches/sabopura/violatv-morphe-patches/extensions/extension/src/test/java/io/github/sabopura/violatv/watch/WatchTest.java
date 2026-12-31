package io.github.sabopura.violatv.watch;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Activity;
import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.ads.StitchedAds;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.MemoryPreferences;
import io.github.sabopura.violatv.core.Switches;

/** The schedule of the favorite channels' job, its run, and the notifications it posts. */
public class WatchTest {
    private static final String ANSWER = "{\"data\":{\"users\":[{\"login\":\"nightowl\",\"displayName\":\"夜ふかし\",\"stream\":"
            + "{\"id\":\"42\",\"title\":\"【歌枠】\",\"game\":{\"name\":\"Overwatch\"}}}]}}";
    private final Executor worker = Watch.worker;
    private final int sdk = Watch.sdk;
    private final Locale locale = Locale.getDefault();
    private final java.util.TimeZone zone = java.util.TimeZone.getDefault();
    private Application app;
    private JobScheduler jobs;
    private NotificationManager notifications;
    private Resources resources;
    private final MemoryPreferences store = new MemoryPreferences();

    @Before
    public void phone() {
        Switches.reset();
        Watch.worker = Runnable::run;
        Watch.sdk = 33;
        app = mock(Application.class);
        when(app.getApplicationContext()).thenReturn(app);
        when(app.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        jobs = mock(JobScheduler.class);
        when(app.getSystemService(JobScheduler.class)).thenReturn(jobs);
        notifications = mock(NotificationManager.class);
        when(notifications.areNotificationsEnabled()).thenReturn(true);
        when(app.getSystemService(NotificationManager.class)).thenReturn(notifications);
        resources = mock(Resources.class);
        when(resources.getIdentifier(Notes.ICON, "drawable", "tv.twitch.android.app.violatv")).thenReturn(7);
        when(app.getResources()).thenReturn(resources);
        when(app.getSharedPreferences(Watch.FILE, Context.MODE_PRIVATE)).thenReturn(store);
    }

    @After
    public void reset() {
        java.util.TimeZone.setDefault(zone);
        Watch.worker = worker;
        Watch.sdk = sdk;
        Locale.setDefault(locale);
        Switches.reset();
    }

    private void watching(String... channels) {
        Switches.set(Features.INTERFACE_WATCH, true);
        Switches.list(Features.LIST_INTERFACE_WATCH_CHANNELS, channels);
    }

    @Test
    public void userNamesAndLinksCountAndOtherLinesAreSkipped() {
        watching("@Nightowl", "https://www.twitch.tv/Shroud/", "twitch.tv/nightowl", "夜ふかし", "m.twitch.tv/noob");
        assertArrayEquals(new String[] {"nightowl", "shroud", "noob"}, Watch.logins());
        String[] many = new String[Watch.MOST + 3];
        for (int i = 0; i < many.length; i++) many[i] = "c" + i;
        watching(many);
        assertEquals(Watch.MOST, Watch.logins().length);
    }

    /** A name typed in full-width letters, as a Japanese keyboard may, is the same channel (QA 1.1.0, R1a-4). */
    @Test
    public void aFullWidthNameIsTheSameChannel() {
        watching("ｎｉｇｈｔｏｗｌ");
        assertArrayEquals(new String[] {"nightowl"}, Watch.logins());
    }

    @Test
    public void sleepingHoursCrossMidnightOrNot() {
        Calendar time = Calendar.getInstance();
        time.set(Calendar.HOUR_OF_DAY, 23);
        assertTrue(Watch.quiet("23-7", time));
        assertFalse(Watch.quiet("0-8", time));
        assertFalse(Watch.quiet("off", time));
        time.set(Calendar.HOUR_OF_DAY, 3);
        assertTrue(Watch.quiet("23-7", time));
        assertTrue(Watch.quiet("1-9", time));
        time.set(Calendar.HOUR_OF_DAY, 9);
        assertFalse(Watch.quiet("1-9", time));
    }

    @Test
    public void theJobRunsOnlyWithChannelsAndSomethingToLookFor() {
        assertFalse(Watch.looking());
        watching();
        assertFalse(Watch.looking());
        watching("nightowl");
        assertTrue(Watch.looking());
        Switches.tick(Features.CHECK_INTERFACE_WATCH_TOGETHER, false);
        assertFalse(Watch.looking());
        Switches.list(Features.LIST_INTERFACE_WATCH_WORDS, "歌枠");
        assertTrue(Watch.looking());
        Switches.list(Features.LIST_INTERFACE_WATCH_WORDS);
        Switches.list(Features.LIST_INTERFACE_WATCH_GAMES, "Chess");
        assertTrue(Watch.looking());
    }

    @Test
    public void theAppsStartSchedulesEveryChosenMinutesOnceAndTheSwitchOffCancels() {
        watching("nightowl");
        Watch.start(app);
        verify(jobs).schedule(any());
        // Already scheduled with the same period: nothing again, as that would start the period over.
        JobInfo pending = mock(JobInfo.class);
        when(pending.getIntervalMillis()).thenReturn(30 * 60_000L);
        when(pending.isRequireBatteryNotLow()).thenReturn(true);
        when(jobs.getPendingJob(Watch.LOOK_JOB)).thenReturn(pending);
        Watch.refresh(app);
        verify(jobs, times(1)).schedule(any());
        Switches.choose(Features.CHOICE_INTERFACE_WATCH_EVERY, "15");
        Watch.refresh(app);
        verify(jobs, times(2)).schedule(any());
        // A job scheduled before the battery's condition came is scheduled again with it.
        when(pending.getIntervalMillis()).thenReturn(15 * 60_000L);
        when(pending.isRequireBatteryNotLow()).thenReturn(false);
        try (MockedConstruction<JobInfo.Builder> made = mockConstruction(JobInfo.Builder.class)) {
            Watch.refresh(app);
            verify(made.constructed().get(0)).setRequiresBatteryNotLow(true);
            verify(made.constructed().get(0)).setRequiresCharging(false);
        }
        when(pending.isRequireBatteryNotLow()).thenReturn(true);
        Switches.set(Features.INTERFACE_WATCH, false);
        Watch.refresh(app);
        verify(jobs).cancel(Watch.LOOK_JOB);
        when(jobs.getPendingJob(Watch.LOOK_JOB)).thenReturn(null);
        Watch.refresh(app);
        verify(jobs, times(1)).cancel(anyInt());
    }

    @Test
    public void fromAndroid14TheJobKeepsANamespaceOfItsOwn() {
        Watch.sdk = 34;
        JobScheduler named = mock(JobScheduler.class);
        when(jobs.forNamespace(Watch.NAMESPACE)).thenReturn(named);
        watching("nightowl");
        Watch.refresh(app);
        verify(named).schedule(any());
        verify(jobs, never()).schedule(any());
    }

    @Test
    public void aStoppedFeatureTakesItsJobsAwayAndAThrowStopsIt() {
        watching("nightowl");
        Switches.tick(Features.CHECK_INTERFACE_WATCH_MORNING, true);
        when(jobs.getPendingJob(anyInt())).thenReturn(mock(JobInfo.class));
        Guard.failed(Watch.FEATURE, new IllegalStateException("broken"));
        // Stopped, it has no work: neither job wakes the app for nothing.
        Watch.refresh(app);
        verify(jobs).cancel(Watch.LOOK_JOB);
        verify(jobs).cancel(Watch.MORNING_JOB);
        verify(jobs, never()).schedule(any());
        Switches.reset();
        watching("nightowl");
        when(app.getSystemService(JobScheduler.class)).thenThrow(new IllegalStateException("no scheduler"));
        Watch.refresh(app);
        assertTrue(Guard.failed(Watch.FEATURE));
        Application broken = mock(Application.class);
        when(broken.getApplicationContext()).thenThrow(new IllegalStateException("gone"));
        Watch.refresh(broken);
    }

    @Test
    public void turningItOnAsksForThePermissionToNotifyOnlyWhereItIsMissing() {
        Activity activity = mock(Activity.class);
        when(activity.checkSelfPermission(Watch.POST)).thenReturn(PackageManager.PERMISSION_DENIED);
        Watch.askToNotify(activity);
        verify(activity).requestPermissions(new String[] {Watch.POST}, Watch.ASK);
        when(activity.checkSelfPermission(Watch.POST)).thenReturn(PackageManager.PERMISSION_GRANTED);
        Watch.askToNotify(activity);
        Watch.sdk = 32;
        Watch.askToNotify(activity);
        verify(activity, times(1)).requestPermissions(any(), anyInt());
        doThrow(new IllegalStateException("finishing")).when(activity).checkSelfPermission(anyString());
        Watch.sdk = 33;
        Watch.askToNotify(activity);
        assertTrue(Guard.failed(Watch.FEATURE));
    }

    @Test
    public void aLookNotifiesWhatIsNewOnceAndSilentlyInTheSleepingHours() {
        watching("nightowl");
        Switches.list(Features.LIST_INTERFACE_WATCH_WORDS, "歌枠");
        Switches.choose(Features.CHOICE_INTERFACE_WATCH_QUIET, "off");
        Locale.setDefault(Locale.JAPAN);
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(eq(StitchedAds.GQL), anyString(), eq(Live.MOST_BYTES))).thenAnswer(call -> {
                JSONObject body = new JSONObject((String) call.getArgument(1));
                assertEquals("nightowl", body.getJSONObject("variables").getJSONArray("logins").getString(0));
                return ANSWER;
            });
            Watch.look(app, () -> false);
            Watch.look(app, () -> false);
        }
        verify(notifications, times(1)).notify(eq(Notes.TAG), anyInt(), any());
        verify(notifications, times(2)).createNotificationChannel(any(NotificationChannel.class));
        assertTrue(store.getString(Seen.KEY, "").contains("w|42|歌枠"));
        assertFalse(Guard.failed(Watch.FEATURE));
    }

    @Test
    public void startsSoonAloneKeepsTheJobAndNotesAChannelNearItsUsualTime() {
        watching("nightowl");
        Switches.tick(Features.CHECK_INTERFACE_WATCH_TOGETHER, false);
        assertFalse(Watch.looking());
        Switches.tick(Features.CHECK_INTERFACE_WATCH_SOON, true);
        assertTrue(Watch.looking());
        // The phone's clock somewhere it is around noon now, so 20 minutes on is still today.
        int utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).get(Calendar.HOUR_OF_DAY);
        int offset = Math.floorMod(12 - utc + 11, 24) - 11;
        java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone(String.format(Locale.ROOT, "GMT%+03d:00", offset)));
        // Three past streams on today's weekday, each starting 20 minutes from now.
        StringBuilder videos = new StringBuilder();
        java.text.SimpleDateFormat iso = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT);
        iso.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        long soon = System.currentTimeMillis() + 20 * 60_000L;
        for (int week = 1; week <= 3; week++) {
            String start = iso.format(new java.util.Date(soon - week * 7L * 24 * 60 * 60_000));
            videos.append(week == 1 ? "" : ",").append("{\"node\":{\"createdAt\":\"").append(start).append("\",\"lengthSeconds\":3600}}");
        }
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> ((String) call.getArgument(1)).contains("users(")
                    ? "{\"data\":{\"users\":[{\"login\":\"nightowl\",\"stream\":null}]}}"
                    : "{\"data\":{\"user\":{\"stream\":null,\"videos\":{\"edges\":[" + videos + "]}}}}");
            Watch.look(app, () -> false);
        }
        verify(notifications, times(1)).notify(eq(Notes.TAG), anyInt(), any());
        assertFalse(Guard.failed(Watch.FEATURE));
    }

    @Test
    public void aLookAndroidStoppedNotifiesNothingAndKeepsNothingAsTold() {
        watching("nightowl");
        Switches.list(Features.LIST_INTERFACE_WATCH_WORDS, "歌枠");
        Switches.tick(Features.CHECK_INTERFACE_WATCH_SOON, true);
        boolean[] stopped = {true};
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(ANSWER);
            // Stopped while the channels were asked.
            Watch.look(app, () -> stopped[0]);
            // Stopped while a rhythm was asked: the rhythm is kept, but nothing is told.
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenAnswer(call -> {
                if (((String) call.getArgument(1)).contains("users(")) return "{\"data\":{\"users\":[{\"login\":\"nightowl\",\"stream\":null}]}}";
                stopped[0] = true;
                return "{\"data\":{\"user\":{\"stream\":null,\"videos\":{\"edges\":[]}}}}";
            });
            stopped[0] = false;
            Watch.look(app, () -> stopped[0]);
            gql.verify(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt()), times(3));
            assertTrue(store.contains(Soon.KEPT + "nightowl"));
        }
        verify(notifications, never()).notify(anyString(), anyInt(), any());
        assertEquals("", store.getString(Seen.KEY, ""));
        assertFalse(Guard.failed(Watch.FEATURE));
    }

    @Test
    public void aDeadNetworkWaitsForTheNextRunAndBlockedNotificationsPostNothing() {
        watching("nightowl");
        Switches.list(Features.LIST_INTERFACE_WATCH_GAMES, "Overwatch");
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenThrow(new IOException("offline"));
            Watch.look(app, () -> false);
            assertEquals("", store.getString(Seen.KEY, ""));
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(ANSWER);
            when(notifications.areNotificationsEnabled()).thenReturn(false);
            Watch.look(app, () -> false);
        }
        verify(notifications, never()).notify(anyString(), anyInt(), any());
        // Told all the same: allowing notifications later brings no backlog.
        assertTrue(store.getString(Seen.KEY, "").contains("g|42|overwatch"));
        assertFalse(Guard.failed(Watch.FEATURE));
    }

    @Test
    public void restoringPermissionAfterMoreThanFiveMatchesDoesNotSendABacklog() throws Exception {
        String[] logins = new String[8];
        org.json.JSONArray users = new org.json.JSONArray();
        for (int i = 0; i < logins.length; i++) {
            logins[i] = "viewer" + i;
            users.put(new JSONObject().put("login", logins[i])
                    .put("stream", new JSONObject().put("id", "s" + i).put("title", "chess")));
        }
        watching(logins);
        Switches.list(Features.LIST_INTERFACE_WATCH_WORDS, "chess");
        String answer = new JSONObject().put("data", new JSONObject().put("users", users)).toString();
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(answer);
            when(notifications.areNotificationsEnabled()).thenReturn(false);
            Watch.look(app, () -> false);
            assertTrue(store.getString(Seen.KEY, "").contains("w|s7|chess"));
            when(notifications.areNotificationsEnabled()).thenReturn(true);
            Watch.look(app, () -> false);
        }
        verify(notifications, never()).notify(anyString(), anyInt(), any());
        assertFalse(Guard.failed(Watch.FEATURE));
    }

    @Test
    public void aLookWithNothingToLookForTakesTheJobAwayAndAThrowStopsTheFeature() {
        JobInfo pending = mock(JobInfo.class);
        when(jobs.getPendingJob(Watch.LOOK_JOB)).thenReturn(pending);
        Watch.look(app, () -> false);
        verify(jobs).cancel(Watch.LOOK_JOB);
        watching("nightowl");
        when(app.getSharedPreferences(anyString(), anyInt())).thenThrow(new IllegalStateException("locked"));
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(ANSWER);
            Watch.look(app, () -> false);
        }
        assertTrue(Guard.failed(Watch.FEATURE));
    }

    @Test
    public void notesComeQuietOrNotInTheirLanguageWithTwitchsIconOrTheApps() {
        Situations.Note note = new Situations.Note("g|1", Situations.GAME, "nightowl", "Nightowl is playing Chess", "Nightowl が Chess を配信中", "t", "t");
        Locale.setDefault(Locale.US);
        assertEquals(1, Notes.post(app, Collections.singletonList(note), true));
        assertEquals(0, Notes.post(app, Collections.emptyList(), false));
        when(resources.getIdentifier(anyString(), anyString(), anyString())).thenReturn(0);
        ApplicationInfo info = new ApplicationInfo();
        info.icon = 3;
        when(app.getApplicationInfo()).thenReturn(info);
        Notes.icon(app);
        verify(app).getApplicationInfo();
    }

    @Test
    public void theJobHandsItsWorkToTheWorkerAndEnds() {
        WatchJob job = spy(new WatchJob());
        doReturn(app).when(job).getApplicationContext();
        JobParameters params = mock(JobParameters.class);
        assertTrue(job.onStartJob(params));
        verify(job).jobFinished(params, false);
        assertTrue(job.onStopJob(params));
        // Android stops a run on the worker: the run sees it before its next ask and still ends the job.
        List<Runnable> waiting = new ArrayList<>();
        Watch.worker = waiting::add;
        watching("nightowl");
        Switches.list(Features.LIST_INTERFACE_WATCH_WORDS, "歌枠");
        assertTrue(job.onStartJob(params));
        assertTrue(job.onStopJob(params));
        try (MockedStatic<StitchedAds> gql = mockStatic(StitchedAds.class)) {
            gql.when(() -> StitchedAds.fetchText(anyString(), anyString(), anyInt())).thenReturn(ANSWER);
            waiting.get(0).run();
        }
        verify(notifications, never()).notify(anyString(), anyInt(), any());
        verify(job, times(2)).jobFinished(params, false);
        assertTrue(job.stops.isEmpty());
        // The morning's job goes to the digest; a run that throws still ends the job.
        when(params.getJobId()).thenReturn(Watch.MORNING_JOB);
        doThrow(new IllegalStateException("gone")).when(job).getApplicationContext();
        assertTrue(job.onStartJob(params));
        waiting.get(1).run();
        verify(job, times(3)).jobFinished(params, false);
        assertTrue(Guard.failed(Watch.FEATURE));
        Switches.reset();
        JobParameters broken = mock(JobParameters.class);
        when(broken.getJobId()).thenThrow(new IllegalStateException("recycled"));
        assertTrue(job.onStopJob(broken));
        assertTrue(Guard.failed(Watch.FEATURE));
        Switches.reset();
        Watch.worker = Runnable::run;
        doReturn(app).when(job).getApplicationContext();
        doThrow(new IllegalStateException("unbound")).when(job).jobFinished(params, false);
        job.done(params);
        assertTrue(Guard.failed(Watch.FEATURE));
        Switches.reset();
        Watch.worker = command -> {
            throw new IllegalStateException("shut down");
        };
        assertFalse(job.onStartJob(params));
        assertTrue(Guard.failed(Watch.FEATURE));
    }
}
