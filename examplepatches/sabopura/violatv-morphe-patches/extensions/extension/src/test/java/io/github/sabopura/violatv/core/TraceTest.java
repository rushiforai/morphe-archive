package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;

/** The detailed log: on for 30 minutes, the device's facts, each feature's first read, notes, failures and crashes, in a file. */
public class TraceTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private final MemoryPreferences stored = new MemoryPreferences();

    @Before
    @After
    public void forget() {
        write("active", false);
        write("until", 0L);
        write("file", null);
        write("store", null);
        Arrays.fill((boolean[]) read("REACHED"), false);
        Switches.reset();
        forgetApp();
    }

    @Test
    public void offItNotesNothingAndWithoutAFileItHoldsNothing() {
        assertFalse(Trace.on());
        assertEquals(0, Trace.minutesLeft());
        Trace.note(Features.DANMAKU_CHAT, "nothing");
        Trace.reached(Features.DANMAKU_CHAT, true);
        Trace.failed(Features.DANMAKU_CHAT, new IllegalStateException("x"));
        Trace.crash(Thread.currentThread(), new IllegalStateException("x"));
        assertTrue(Trace.lines().isEmpty());
        Trace.clear();
        // On before the app's start hands over a context: nothing to write to, and nothing throws.
        Context context = context(folder.getRoot(), 1080, 2400, 2.625f, Configuration.ORIENTATION_PORTRAIT);
        Trace.start(context);
        assertTrue(Trace.on());
        Trace.note(Features.DANMAKU_CHAT, "nowhere");
        Trace.crash(Thread.currentThread(), new IllegalStateException("nowhere"));
        assertTrue(Trace.lines().isEmpty());
        // A context without a folder for files is no better.
        App.set(context(null, 1080, 2400, 2.625f, Configuration.ORIENTATION_PORTRAIT));
        assertTrue(Trace.lines().isEmpty());
    }

    @Test
    public void onItWritesTheDeviceTheFirstReadOfEachFeatureAndNotesUntilItIsTurnedOff() {
        Context context = app();
        Trace.start(context);
        assertTrue(Trace.on());
        assertEquals(30, Trace.minutesLeft());
        assertTrue((Long) stored.values.get(Trace.UNTIL) > System.currentTimeMillis());
        Settings.enabled(Features.DANMAKU_CHAT);
        Settings.enabled(Features.DANMAKU_CHAT);
        Switches.set(Features.CHAT_FILTERS, false);
        Settings.enabled(Features.CHAT_FILTERS);
        Trace.note(Features.ADS_COVER, "an ad from https://usher.ttvnw.net/a.m3u8?token=secret\nthen more");
        Trace.note(Features.ADS_COVER, null);
        List<String> lines = Trace.lines();
        assertEquals(1, count(lines, " danmaku.chat reached (" + (Features.DEFAULT_ON[Features.DANMAKU_CHAT] ? "on" : "off") + ")"));
        assertEquals(1, count(lines, " chat.filters reached (off)"));
        List<String> notes = notes(lines);
        assertEquals(3, notes.size());
        assertTrue(notes.get(0), notes.get(0).matches("\\d\\d-\\d\\d \\d\\d:\\d\\d:\\d\\d\\.\\d{3} detailed log on for 30 minutes; .*"));
        assertTrue(notes.get(0), notes.get(0).contains(", screen 411x914 dp at 2.625x, portrait; app tv.twitch.android.app 32.2.0; language "));
        assertTrue(notes.get(1).endsWith(" ads.cover an ad from https://usher.ttvnw.net/a.m3u8?… then more"));
        assertTrue(notes.get(2).endsWith(" ads.cover null"));
        Trace.stop(context);
        assertFalse(Trace.on());
        assertEquals(0L, stored.values.get(Trace.UNTIL));
        Trace.stop(context);
        notes = notes(Trace.lines());
        assertEquals(4, notes.size());
        assertTrue(notes.get(3).endsWith(" detailed log off"));
        Trace.clear();
        assertTrue(Trace.lines().isEmpty());
    }

    @Test
    public void afterThirtyMinutesItTurnsItselfOff() {
        Trace.start(app());
        write("until", System.currentTimeMillis() - 1);
        assertFalse(Trace.on());
        assertFalse(Trace.active);
        assertFalse(stored.values.containsKey(Trace.UNTIL));
        assertEquals(0, Trace.minutesLeft());
        // Without a stored file (before any start), it turns off all the same.
        write("store", null);
        write("active", true);
        assertFalse(Trace.on());
    }

    @Test
    public void aClockSetBackEndsTheLogRatherThanStretchIt() {
        // QA 1.1.0, R1b-3: turned on, then the phone's clock set back a day: "1470 minutes" left, and it kept recording.
        Trace.start(app());
        write("until", System.currentTimeMillis() + Trace.SPAN + 24 * 60 * 60_000L);
        assertFalse(Trace.on());
        assertEquals(0, Trace.minutesLeft());
        assertFalse(stored.values.containsKey(Trace.UNTIL));
    }

    @Test
    public void aClockNudgedBackByItsNetworkKeepsTheLogOn() {
        // The review of R1b: a correction of a few seconds just after the log was turned on ended it at once.
        Trace.start(app());
        write("until", System.currentTimeMillis() + Trace.SPAN + 5_000L);
        assertTrue(Trace.on());
    }

    @Test
    public void aStartCarriesOnALogTurnedOnBefore() {
        Context context = app();
        stored.values.put(Trace.UNTIL, System.currentTimeMillis() + 60_000);
        Trace.attach(context);
        assertTrue(Trace.on());
        assertEquals(1, Trace.minutesLeft());
        assertTrue(notes(Trace.lines()).get(0).contains(" started; "));
        stored.values.put(Trace.UNTIL, System.currentTimeMillis() - 1);
        Trace.attach(context);
        assertFalse(Trace.on());
        stored.values.remove(Trace.UNTIL);
        Trace.attach(context);
        assertFalse(Trace.active);
        assertEquals(1, notes(Trace.lines()).size());
    }

    @Test
    public void theFactsSayLandscapeAndAnUnknownVersion() {
        Context context = context(folder.getRoot(), 2400, 1080, 3f, Configuration.ORIENTATION_LANDSCAPE);
        String facts = Trace.facts(context);
        assertTrue(facts, facts.endsWith("), screen 800x360 dp at 3x, landscape; app tv.twitch.android.app ?; language " + java.util.Locale.getDefault().toLanguageTag()));
    }

    @Test
    public void aFailureAndACrashKeepTheirWholeTraceAndTheirCauses() {
        Trace.start(app());
        IllegalStateException error = new IllegalStateException("no player");
        error.setStackTrace(frames(30));
        Throwable cause = new IOException("refused");
        for (int i = 0; i < 6; i++) cause = new RuntimeException("deeper " + i, cause);
        error.initCause(cause);
        Guard.failed(Features.DANMAKU_CHAT, error);
        Trace.crash(new Thread("player"), error);
        List<String> lines = Trace.lines();
        // Guard reads self-repair's switch first, which is its first read in this process.
        assertEquals(1, count(lines, " core.self_repair reached (" + (Features.DEFAULT_ON[Features.CORE_SELF_REPAIR] ? "on" : "off") + ")"));
        lines = notes(lines);
        assertTrue(lines.get(1).endsWith(" danmaku.chat failed: java.lang.IllegalStateException: no player"));
        assertEquals("    at a.b.C.m(C.java:0)", lines.get(2));
        assertEquals("20 frames at most", "    at a.b.C.m(C.java:19)", lines.get(21));
        assertTrue(lines.get(22).startsWith("  caused by: java.lang.RuntimeException: deeper 5"));
        long causes = lines.stream().filter(line -> line.startsWith("  caused by: ")).count();
        assertEquals("5 errors at most, twice", 8, causes);
        String crash = lines.stream().filter(line -> line.contains(" crash in player: ")).findFirst().orElse("");
        assertTrue(crash, crash.endsWith(" crash in player: java.lang.IllegalStateException: no player"));
        // An error without a message or a trace still reads.
        Throwable bare = new NullPointerException();
        bare.setStackTrace(new StackTraceElement[0]);
        assertEquals("java.lang.NullPointerException", Trace.stack(bare));
    }

    @Test
    public void aCrashWhileTheWriterIsStuckIsWrittenStraightAwayAndOnce() throws Exception {
        Trace.start(app());
        CountDownLatch held = new CountDownLatch(1);
        ((ExecutorService) read("WRITER")).execute(() -> {
            try {
                held.await();
            } catch (InterruptedException ignored) {
                // The test lets it go.
            }
        });
        // An interrupted wait gives up at once, as a long one would.
        Thread.currentThread().interrupt();
        Trace.crash(new Thread("main"), new IllegalStateException("stuck"));
        assertFalse(Thread.interrupted());
        File file = new File(folder.getRoot(), Trace.NAME);
        assertTrue(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).contains(" crash in main: java.lang.IllegalStateException: stuck"));
        held.countDown();
        assertEquals(1, count(Trace.lines(), " crash in main: java.lang.IllegalStateException: stuck"));
    }

    @Test
    public void pastHalfAMegabyteTheFileKeepsItsNewestHalfFromALinesStart() throws IOException {
        File file = new File(folder.getRoot(), Trace.NAME);
        StringBuilder text = new StringBuilder();
        for (int i = 0; text.length() <= Trace.MOST; i++) text.append("line ").append(i).append(" of the detailed log\n");
        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(text.toString().getBytes(StandardCharsets.UTF_8));
        }
        Trace.append(file, "the newest");
        assertTrue(file.length() <= Trace.MOST / 2);
        List<String> lines = Files.readAllLines(file.toPath());
        assertTrue(lines.get(0), lines.get(0).matches("line \\d+ of the detailed log"));
        assertEquals("the newest", lines.get(lines.size() - 1));
    }

    @Test
    public void aFileThatCantBeWrittenOrReadLosesItsLinesAndNothingThrows() {
        assertTrue(new File(folder.getRoot(), Trace.NAME).mkdir());
        Trace.start(app());
        Trace.note(Features.DANMAKU_CHAT, "lost");
        assertTrue(Trace.lines().isEmpty());
    }

    @Test
    public void theReportSaysTheScreenAndHowLongTheDetailedLogIs() {
        Context context = app();
        String device = Report.device(context);
        assertTrue(device, device.matches(".* .*, Android .* \\(SDK \\d+\\), screen 411x914 dp at 2\\.625x"));
        Patched patched = Patched.parse("{}");
        assertTrue(Report.text("app", "device", patched, Arrays.asList()).contains("\nDetailed log: off\nLog:\n"));
        Trace.start(context);
        Trace.note(Features.DANMAKU_CHAT, "laid on player_pane");
        assertTrue(Report.text("app", "device", patched, Arrays.asList()).matches("(?s).*\nDetailed log: recording, \\d+ lines\n.*"));
        assertTrue(Report.issue("app", "device", patched, Arrays.asList(), -1).matches(".*Detailed%20log%3A%20recording%2C%20\\d+%20lines.*"));
        Trace.stop(context);
        String saved = Report.saved("app", "device", patched, Arrays.asList("11-28 10:00:00 started"));
        assertTrue(saved, saved.startsWith("ViolaTV report\n"));
        assertTrue(saved, saved.matches("(?s).*\nDetailed log: \\d+ lines\nLog:\n11-28 10:00:00 started\nDetailed log:\n.* laid on player_pane\n.*"));
        assertTrue(saved, saved.endsWith(" detailed log off\n"));
    }

    /** How many of [lines] end with [end]. */
    private static long count(List<String> lines, String end) {
        return lines.stream().filter(line -> line.endsWith(end)).count();
    }

    /**
     * [lines] without the first reads of switches: other tests' threads (an emote list loading, the playlist proxy) may
     * still read theirs while the log is on, and those come in between.
     */
    private static List<String> notes(List<String> lines) {
        return lines.stream().filter(line -> !line.contains(" reached (")).collect(java.util.stream.Collectors.toList());
    }

    /** The app's context, with its folder for files, as the app's start hands it over. */
    private Context app() {
        Context context = context(folder.getRoot(), 1080, 2400, 2.625f, Configuration.ORIENTATION_PORTRAIT);
        App.set(context);
        return context;
    }

    private Context context(File files, int width, int height, float density, int orientation) {
        Context context = mock(Context.class);
        Resources resources = mock(Resources.class);
        DisplayMetrics screen = new DisplayMetrics();
        screen.widthPixels = width;
        screen.heightPixels = height;
        screen.density = density;
        Configuration configuration = new Configuration();
        configuration.orientation = orientation;
        when(context.getApplicationContext()).thenReturn(context);
        when(context.getFilesDir()).thenReturn(files);
        when(context.getSharedPreferences(eq(Journal.FILE), anyInt())).thenReturn(stored);
        when(context.getResources()).thenReturn(resources);
        when(resources.getDisplayMetrics()).thenReturn(screen);
        when(resources.getConfiguration()).thenReturn(configuration);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        if (orientation == Configuration.ORIENTATION_PORTRAIT) {
            PackageManager packages = mock(PackageManager.class);
            PackageInfo info = new PackageInfo();
            info.versionName = "32.2.0";
            when(context.getPackageManager()).thenReturn(packages);
            try {
                when(packages.getPackageInfo(anyString(), anyInt())).thenReturn(info);
            } catch (PackageManager.NameNotFoundException impossible) {
                throw new AssertionError(impossible);
            }
        }
        return context;
    }

    private static StackTraceElement[] frames(int count) {
        StackTraceElement[] frames = new StackTraceElement[count];
        for (int i = 0; i < count; i++) frames[i] = new StackTraceElement("a.b.C", "m", "C.java", i);
        return frames;
    }

    private static void forgetApp() {
        try {
            Field field = App.class.getDeclaredField("context");
            field.setAccessible(true);
            field.set(null, null);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    private static Object read(String name) {
        try {
            Field field = Trace.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    private static void write(String name, Object value) {
        try {
            Field field = Trace.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }
}
