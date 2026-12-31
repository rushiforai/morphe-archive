package io.github.sabopura.violatv.fix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.ActivityManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.PowerManager;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

public class NotificationCheckTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Before
    @After
    public void reset() {
        Switches.reset();
        NotificationCheck.sdk = 0;
    }

    /** A phone with Google Play services, registered, notifications allowed, Live Now on, battery unrestricted. */
    private static NotificationCheck.Phone well() {
        NotificationCheck.Phone phone = new NotificationCheck.Phone();
        phone.googleServices = true;
        phone.installation = NotificationCheck.REGISTERED;
        phone.token = true;
        phone.pushFix = true;
        phone.allowed = true;
        phone.live = NotificationManager.IMPORTANCE_HIGH;
        return phone;
    }

    private static NotificationChannel channel(String id, String name, String about, int importance) {
        NotificationChannel channel = mock(NotificationChannel.class);
        when(channel.getId()).thenReturn(id);
        when(channel.getName()).thenReturn(name);
        when(channel.getDescription()).thenReturn(about);
        when(channel.getImportance()).thenReturn(importance);
        return channel;
    }

    private Context phone(Map<String, ?> tokens, int interruption, boolean ignoring, boolean restricted, NotificationChannel... channels) throws Exception {
        Context context = mock(Context.class);
        PackageManager packages = mock(PackageManager.class);
        ApplicationInfo google = new ApplicationInfo();
        google.enabled = true;
        when(packages.getApplicationInfo(NotificationCheck.GOOGLE_SERVICES, 0)).thenReturn(google);
        when(context.getPackageManager()).thenReturn(packages);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        File noBackup = folder.newFolder();
        write(new File(noBackup, "PersistedInstallation.W0RFRkFVTFRd.json"), "{\"Fid\":\"x\",\"Status\":3}");
        when(context.getNoBackupFilesDir()).thenReturn(noBackup);
        when(context.getFilesDir()).thenReturn(null);
        SharedPreferences kept = mock(SharedPreferences.class);
        doReturnAll(kept, tokens);
        when(context.getSharedPreferences(NotificationCheck.TOKENS, Context.MODE_PRIVATE)).thenReturn(kept);
        NotificationManager notifications = mock(NotificationManager.class);
        when(notifications.areNotificationsEnabled()).thenReturn(true);
        when(notifications.getNotificationChannels()).thenReturn(java.util.Arrays.asList(channels));
        when(notifications.getCurrentInterruptionFilter()).thenReturn(interruption);
        when(context.getSystemService(Context.NOTIFICATION_SERVICE)).thenReturn(notifications);
        PowerManager power = mock(PowerManager.class);
        when(power.isIgnoringBatteryOptimizations("tv.twitch.android.app.violatv")).thenReturn(ignoring);
        when(context.getSystemService(Context.POWER_SERVICE)).thenReturn(power);
        ActivityManager activities = mock(ActivityManager.class);
        when(activities.isBackgroundRestricted()).thenReturn(restricted);
        when(context.getSystemService(Context.ACTIVITY_SERVICE)).thenReturn(activities);
        return context;
    }

    @SuppressWarnings("unchecked")
    private static void doReturnAll(SharedPreferences kept, Map<String, ?> tokens) {
        when((Map<String, Object>) kept.getAll()).thenReturn((Map<String, Object>) tokens);
    }

    private static void write(File file, String text) throws IOException {
        Files.write(file.toPath(), text.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void aPhoneThatCouldNotBeReadIsNoAllClear() {
        List<NotificationCheck.Line> unread = java.util.Collections.singletonList(
                new NotificationCheck.Line(NotificationCheck.NOTE, "Notifications", "Couldn't read this phone", NotificationCheck.NONE, null));
        assertEquals("Couldn't read this phone", NotificationCheck.summary(unread, false));
    }

    @Test
    public void aPhoneThatGetsNotificationsShowsNothingStoppingThem() throws Exception {
        Map<String, String> tokens = new HashMap<>();
        tokens.put("|T|1234|*", "{\"token\":\"abc\"}");
        NotificationChannel live = channel(NotificationCheck.LIVE, "Live Now", "When a channel you follow goes live", NotificationManager.IMPORTANCE_HIGH);
        NotificationCheck.sdk = 34;
        List<NotificationCheck.Line> lines = NotificationCheck.check(phone(tokens, NotificationManager.INTERRUPTION_FILTER_ALL, true, false, live), true, false).lines;
        assertEquals(NotificationCheck.GOOD, NotificationCheck.worst(lines));
        assertEquals("Nothing on this phone stops Twitch's notifications.", NotificationCheck.summary(lines, false));
        assertEquals("この端末で Twitch の通知を止めているものはありません。", NotificationCheck.summary(lines, true));
        assertEquals(5, lines.size());
        assertEquals("Registered with Google", lines.get(1).title);
        assertEquals(NotificationCheck.CHANNEL, lines.get(3).fix);
        assertEquals("Unrestricted.", lines.get(4).detail);
    }

    @Test
    public void whatThePhoneSaysIsRead() throws Exception {
        NotificationCheck.sdk = 34;
        NotificationCheck.Phone read = NotificationCheck.read(phone(new HashMap<>(), NotificationManager.INTERRUPTION_FILTER_PRIORITY, false, true), false);
        assertTrue(read.googleServices);
        assertEquals(NotificationCheck.REGISTERED, read.installation);
        assertFalse(read.token);
        assertFalse(read.pushFix);
        assertTrue(read.allowed);
        assertEquals(-1, read.live);
        assertTrue(read.quiet);
        assertTrue(read.optimized);
        assertTrue(read.restricted);
        // Before Android 9 no app is restricted in the background.
        NotificationCheck.sdk = 27;
        assertFalse(NotificationCheck.read(phone(new HashMap<>(), NotificationManager.INTERRUPTION_FILTER_ALL, true, true), true).restricted);
    }

    @Test
    public void twitchsKindsAreListedWithTheirSwitchAndTheUnwantedOnesSaySo() throws Exception {
        Context context = phone(new HashMap<>(), NotificationManager.INTERRUPTION_FILTER_ALL, true, false,
                channel("h_other_notifs_channel", "Other", null, NotificationManager.IMPORTANCE_DEFAULT),
                channel(NotificationCheck.MARKETING, null, "", NotificationManager.IMPORTANCE_NONE),
                channel("cast_media_notification", "Cast", null, NotificationManager.IMPORTANCE_LOW),
                channel(NotificationCheck.RECOMMENDED, "Recommended Content", "Recommended channels", NotificationManager.IMPORTANCE_HIGH),
                channel("1" + NotificationCheck.LIVE, "Live Now", "When a channel you follow goes live", NotificationManager.IMPORTANCE_HIGH));
        NotificationCheck.Phone read = NotificationCheck.read(context, true);
        assertEquals(NotificationManager.IMPORTANCE_HIGH, read.live);
        assertEquals("1" + NotificationCheck.LIVE, read.liveId);
        assertEquals("1" + NotificationCheck.LIVE, NotificationCheck.said(read, false).get(3).channel);
        List<NotificationCheck.Line> kinds = NotificationCheck.check(context, true, false).kinds;
        // The cast's channel is the app's, not one of Twitch's kinds of notifications.
        assertEquals(4, kinds.size());
        assertEquals("On · When a channel you follow goes live", kinds.get(0).detail);
        assertFalse(NotificationCheck.unwanted(kinds.get(0)));
        assertEquals("On · Recommended channels\nChannels you don't follow, picked by Twitch. Turned off, what comes from channels you follow still arrives.", kinds.get(1).detail);
        assertTrue(NotificationCheck.unwanted(kinds.get(1)));
        assertEquals(NotificationCheck.MARKETING, kinds.get(2).title);
        assertEquals(NotificationCheck.NOTE, kinds.get(2).state);
        assertEquals("Off · Twitch's promotions and featured picks, not news from a channel you follow.", kinds.get(2).detail);
        assertFalse(NotificationCheck.unwanted(kinds.get(2)));
        assertEquals("On", kinds.get(3).detail);
        assertEquals(NotificationCheck.CHANNEL, kinds.get(3).fix);
        List<NotificationCheck.Line> japanese = NotificationCheck.check(context, true, true).kinds;
        assertTrue(japanese.get(1).detail.startsWith("オン · Recommended channels\nフォローしていない"));
        assertTrue(japanese.get(2).detail.startsWith("オフ · Twitch の宣伝"));
        assertFalse(NotificationCheck.unwanted(new NotificationCheck.Line(NotificationCheck.GOOD, "t", "d", NotificationCheck.NONE, null)));
    }

    @Test
    public void beforeTwitchMadeItsKindsOneLineSaysSo() throws Exception {
        for (boolean japanese : new boolean[] {false, true}) {
            List<NotificationCheck.Line> kinds = NotificationCheck.check(phone(new HashMap<>(), NotificationManager.INTERRUPTION_FILTER_ALL, true, false), true, japanese).kinds;
            assertEquals(1, kinds.size());
            assertEquals(NotificationCheck.NONE, kinds.get(0).fix);
            assertFalse(NotificationCheck.unwanted(kinds.get(0)));
        }
        Context broken = mock(Context.class);
        when(broken.getPackageManager()).thenThrow(new IllegalStateException("gone"));
        assertTrue(NotificationCheck.check(broken, true, false).kinds.isEmpty());
        assertTrue(Guard.failed(Features.CORE_NOTIFICATION_CHECK));
    }

    @Test
    public void aPhoneThatCantBeReadSaysSoAndStopsTheCheck() {
        Context context = mock(Context.class);
        when(context.getPackageManager()).thenThrow(new IllegalStateException("gone"));
        List<NotificationCheck.Line> lines = NotificationCheck.check(context, true, true).lines;
        assertEquals(1, lines.size());
        assertEquals("この端末の状態を読めませんでした。", lines.get(0).detail);
        assertEquals(NotificationCheck.NOTE, NotificationCheck.worst(lines));
        assertTrue(Guard.failed(Features.CORE_NOTIFICATION_CHECK));
        assertEquals("Couldn't read this phone's state.", NotificationCheck.check(context, true, false).lines.get(0).detail);
    }

    @Test
    public void googlePlayServicesAreThereOnlyWhenInstalledAndEnabled() throws Exception {
        PackageManager packages = mock(PackageManager.class);
        when(packages.getApplicationInfo(anyString(), anyInt())).thenThrow(new PackageManager.NameNotFoundException());
        assertFalse(NotificationCheck.installed(packages, NotificationCheck.GOOGLE_SERVICES));
        PackageManager disabled = mock(PackageManager.class);
        when(disabled.getApplicationInfo(anyString(), anyInt())).thenReturn(new ApplicationInfo());
        assertFalse(NotificationCheck.installed(disabled, NotificationCheck.GOOGLE_SERVICES));
    }

    @Test
    public void theInstallationsRecordIsReadFromEitherFolderAndRegisteredWins() throws IOException {
        File first = folder.newFolder("a");
        File second = folder.newFolder("b");
        assertEquals(-1, NotificationCheck.installation(first, null, new File(first, "missing")));
        write(new File(first, "PersistedInstallation.one.json"), "{\"Status\":4}");
        write(new File(first, "PersistedInstallation.two.txt"), "{\"Status\":3}");
        write(new File(first, "other.json"), "{\"Status\":3}");
        assertEquals(NotificationCheck.REGISTER_ERROR, NotificationCheck.installation(first));
        write(new File(second, "PersistedInstallation.three.json"), "{\"Status\":3}");
        write(new File(second, "PersistedInstallation.four.json"), "{\"Status\":1}");
        assertEquals(NotificationCheck.REGISTERED, NotificationCheck.installation(second, first));
        assertEquals(NotificationCheck.REGISTERED, NotificationCheck.installation(first, second));
    }

    @Test
    public void aBrokenMissingOrHugeRecordReadsAsNone() throws IOException {
        File broken = folder.newFile("broken.json");
        write(broken, "{not json");
        assertEquals(-1, NotificationCheck.status(broken));
        assertEquals(-1, NotificationCheck.status(new File(folder.getRoot(), "missing.json")));
        File huge = folder.newFile("huge.json");
        write(huge, "{\"Status\":3," + " ".repeat(NotificationCheck.MOST_BYTES) + "}");
        assertEquals(-1, NotificationCheck.status(huge));
        File plain = folder.newFile("plain.json");
        write(plain, "{}");
        assertEquals(-1, NotificationCheck.status(plain));
    }

    @Test
    public void aTokenIsAKeptValueUnderAPushKey() {
        Map<String, Object> kept = new HashMap<>();
        kept.put("|S||P|", "1");
        kept.put(null, "x");
        kept.put("[DEFAULT]|T|1|*", "");
        assertFalse(NotificationCheck.token(kept));
        kept.put("[DEFAULT]|T|2|*", null);
        assertFalse(NotificationCheck.token(kept));
        kept.put("[DEFAULT]|T|3|*", "{\"token\":\"t\"}");
        assertTrue(NotificationCheck.token(kept));
    }

    @Test
    public void aPhoneWithoutGooglePlayServicesSkipsTheRegistration() {
        NotificationCheck.Phone phone = well();
        phone.googleServices = false;
        List<NotificationCheck.Line> lines = NotificationCheck.said(phone, true);
        assertEquals("Google Play 開発者サービス", lines.get(0).title);
        assertEquals(NotificationCheck.BAD, lines.get(0).state);
        assertEquals("通知の許可", lines.get(1).title);
        assertEquals("Not on this phone. Twitch's notifications come through Google, so none can arrive.", NotificationCheck.said(phone, false).get(0).detail);
        assertEquals("1 thing stops notifications: Google Play services", NotificationCheck.summary(NotificationCheck.said(phone, false), false));
    }

    @Test
    public void eachStepThatStopsNotificationsSaysSoAndPointsToItsFix() {
        NotificationCheck.Phone phone = well();
        phone.allowed = false;
        phone.live = NotificationManager.IMPORTANCE_NONE;
        phone.quiet = true;
        for (boolean japanese : new boolean[] {false, true}) {
            List<NotificationCheck.Line> lines = NotificationCheck.said(phone, japanese);
            assertEquals(6, lines.size());
            assertEquals(NotificationCheck.APP_NOTIFICATIONS, lines.get(2).fix);
            assertEquals(NotificationCheck.CHANNEL, lines.get(3).fix);
            assertEquals(NotificationCheck.LIVE, lines.get(3).channel);
            assertEquals(NotificationCheck.NOTE, lines.get(5).state);
            assertEquals(NotificationCheck.BAD, NotificationCheck.worst(lines));
        }
        assertEquals("2 things stop notifications: Notification permission", NotificationCheck.summary(NotificationCheck.said(phone, false), false));
        assertEquals("2 つが通知を止めています：通知の許可", NotificationCheck.summary(NotificationCheck.said(phone, true), true));
        phone.allowed = true;
        phone.live = -1;
        for (boolean japanese : new boolean[] {false, true}) {
            NotificationCheck.Line live = NotificationCheck.said(phone, japanese).get(3);
            assertEquals(NotificationCheck.NOTE, live.state);
            assertEquals(NotificationCheck.NONE, live.fix);
        }
        phone.live = NotificationManager.IMPORTANCE_DEFAULT;
        assertEquals("オンです。", NotificationCheck.said(phone, true).get(3).detail);
    }

    @Test
    public void theRegistrationSaysWhetherGoogleAcceptedTheApp() {
        assertEquals("unknown until the phone has been checked", NotificationCheck.installation(), new NotificationCheck.Phone().installation);
        NotificationCheck.Phone phone = well();
        for (boolean japanese : new boolean[] {false, true}) {
            phone.token = true;
            assertEquals(NotificationCheck.GOOD, NotificationCheck.registration(phone, japanese).state);
            phone.token = false;
            phone.installation = -1;
            assertEquals(NotificationCheck.WARN, NotificationCheck.registration(phone, japanese).state);
            phone.installation = NotificationCheck.REGISTER_ERROR;
            phone.pushFix = true;
            NotificationCheck.Line refused = NotificationCheck.registration(phone, japanese);
            assertEquals(NotificationCheck.REPORT, refused.fix);
            phone.pushFix = false;
            NotificationCheck.Line unfixed = NotificationCheck.registration(phone, japanese);
            assertEquals(NotificationCheck.BAD, unfixed.state);
            assertFalse(unfixed.detail.equals(refused.detail));
        }
        assertTrue(NotificationCheck.registration(phone, false).detail.contains("“Push notifications”"));
    }

    @Test
    public void theBatterySaysWhatHoldsNotificationsBack() {
        NotificationCheck.Phone phone = well();
        for (boolean japanese : new boolean[] {false, true}) {
            phone.restricted = true;
            NotificationCheck.Line restricted = NotificationCheck.battery(phone, japanese);
            assertEquals(NotificationCheck.BAD, restricted.state);
            assertEquals(NotificationCheck.APP_DETAILS, restricted.fix);
            assertTrue(restricted.detail.contains(japanese ? "スリープ状態のアプリ" : "Sleeping apps"));
            phone.restricted = false;
            phone.optimized = true;
            NotificationCheck.Line optimized = NotificationCheck.battery(phone, japanese);
            assertEquals(NotificationCheck.NOTE, optimized.state);
            assertEquals(NotificationCheck.UNRESTRICT_BATTERY, optimized.fix);
            assertTrue(optimized.detail.contains(japanese ? "押すとその場で電池の「制限なし」を許可できます" : "Tap to allow unrestricted battery use in one step"));
            assertTrue(optimized.detail.contains(japanese ? "スリープ状態のアプリ" : "Sleeping apps"));
            phone.optimized = false;
            NotificationCheck.Line free = NotificationCheck.battery(phone, japanese);
            assertEquals(NotificationCheck.GOOD, free.state);
            assertEquals(NotificationCheck.APP_DETAILS, free.fix);
        }
    }

    @Test
    public void aFixOpensItsAndroidPageAndALineWithoutOneOpensNothing() {
        Context context = mock(Context.class);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app.violatv");
        NotificationCheck.Line none = new NotificationCheck.Line(NotificationCheck.GOOD, "t", "d", NotificationCheck.NONE, null);
        NotificationCheck.Line report = new NotificationCheck.Line(NotificationCheck.BAD, "t", "d", NotificationCheck.REPORT, null);
        assertFalse(NotificationCheck.open(context, none));
        assertFalse(NotificationCheck.open(context, report));
        for (int fix : new int[] {NotificationCheck.APP_NOTIFICATIONS, NotificationCheck.CHANNEL, NotificationCheck.APP_DETAILS, NotificationCheck.UNRESTRICT_BATTERY}) {
            assertTrue(NotificationCheck.open(context, new NotificationCheck.Line(NotificationCheck.BAD, "t", "d", fix, NotificationCheck.LIVE)));
        }
        verify(context, times(4)).startActivity(any(Intent.class));
        assertNull(NotificationCheck.page("p", none));
    }

    @Test
    public void aPhoneWithoutThePageOpensTheAppsInfoAndOneThatFailsStopsTheCheck() {
        Context missing = mock(Context.class);
        doThrow(new ActivityNotFoundException()).doNothing().when(missing).startActivity(any(Intent.class));
        assertTrue(NotificationCheck.open(missing, new NotificationCheck.Line(NotificationCheck.BAD, "t", "d", NotificationCheck.CHANNEL, NotificationCheck.LIVE)));
        verify(missing, times(2)).startActivity(any(Intent.class));
        assertFalse(Guard.failed(Features.CORE_NOTIFICATION_CHECK));
        Context blockedPrompt = mock(Context.class);
        doThrow(new SecurityException("blocked")).doNothing().when(blockedPrompt).startActivity(any(Intent.class));
        assertTrue(NotificationCheck.open(blockedPrompt, new NotificationCheck.Line(NotificationCheck.NOTE, "t", "d", NotificationCheck.UNRESTRICT_BATTERY, null)));
        verify(blockedPrompt, times(2)).startActivity(any(Intent.class));
        assertFalse(Guard.failed(Features.CORE_NOTIFICATION_CHECK));
        Context broken = mock(Context.class);
        doThrow(new SecurityException("no")).when(broken).startActivity(any(Intent.class));
        assertFalse(NotificationCheck.open(broken, new NotificationCheck.Line(NotificationCheck.BAD, "t", "d", NotificationCheck.APP_DETAILS, null)));
        assertTrue(Guard.failed(Features.CORE_NOTIFICATION_CHECK));
    }
}
