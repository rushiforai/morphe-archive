package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

/**
 * The crash-loop search's Android side and isolated :asr process startup, with stand-ins for the context and stored state.
 */
public class StartupTest {
    private static final long BUILD = 5;

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private Application context;
    private SharedPreferences store;
    private SharedPreferences.Editor editor;
    private Thread.UncaughtExceptionHandler original;
    private int savedSdk;
    private String savedCmdline;
    private Supplier<String> savedProcessName;

    @Before
    public void setUp() throws Exception {
        original = Thread.getDefaultUncaughtExceptionHandler();
        savedSdk = Startup.sdk;
        savedCmdline = Startup.cmdlinePath;
        savedProcessName = Startup.processName;
        Startup.isolatedAsr = false;
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        Switches.reset();
        context = mock(Application.class);
        store = mock(SharedPreferences.class);
        editor = mock(SharedPreferences.Editor.class, RETURNS_SELF);
        PackageManager packages = mock(PackageManager.class);
        PackageInfo info = new PackageInfo();
        info.lastUpdateTime = BUILD;
        when(context.getApplicationContext()).thenReturn(context);
        when(context.getFilesDir()).thenReturn(temp.newFolder("files"));
        when(context.getSharedPreferences(anyString(), anyInt())).thenReturn(store);
        when(context.getPackageManager()).thenReturn(packages);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(packages.getPackageInfo(anyString(), anyInt())).thenReturn(info);
        when(store.edit()).thenReturn(editor);
        when(store.getString(anyString(), any())).thenAnswer(inv -> inv.getArgument(1));
        when(store.getBoolean(anyString(), anyBoolean())).thenAnswer(inv -> inv.getArgument(1));
    }

    @After
    public void tearDown() throws Exception {
        Thread.setDefaultUncaughtExceptionHandler(original);
        Startup.sdk = savedSdk;
        Startup.cmdlinePath = savedCmdline;
        Startup.processName = savedProcessName;
        Startup.isolatedAsr = false;
        for (Class<?> cls : new Class<?>[]{Settings.class, Journal.class, Trace.class}) {
            for (String fieldName : new String[]{"preferences", "store"}) {
                try {
                    Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    f.set(null, null);
                } catch (NoSuchFieldException ignored) {
                }
            }
        }
        Switches.reset();
    }

    @Test
    public void isolatedAsrProcessSkipsCrashLoopAppStartAndTwitchApplication() {
        assertFalse(Startup.isIsolatedAsrProcess(null));
        assertFalse(Startup.isIsolatedAsrProcess("tv.twitch.android.app"));
        assertTrue(Startup.isIsolatedAsrProcess("tv.twitch.android.app:asr"));
        assertFalse(Startup.skipInIsolatedAsr());

        Startup.processName = () -> "tv.twitch.android.app:asr";
        try (MockedStatic<AppStart> appStart = mockStatic(AppStart.class)) {
            // When CORE_SELF_REPAIR is off in stored prefs (G6), isolated skip does not alter TwitchApplication lifecycle
            when(store.getBoolean(eq(Features.KEYS[Features.CORE_SELF_REPAIR]), anyBoolean())).thenReturn(false);
            assertFalse(Startup.onCreate(context));
            assertFalse(Startup.skipInIsolatedAsr());

            // With CORE_SELF_REPAIR enabled, :asr skips onCreate and latches isolatedAsr for onConfigurationChanged/onTrimMemory
            when(store.getBoolean(anyString(), anyBoolean())).thenAnswer(inv -> inv.getArgument(1));
            Switches.reset();
            org.mockito.Mockito.clearInvocations(context);
            appStart.clearInvocations();
            assertTrue(Startup.onCreate(context));
            assertTrue(Startup.skipInIsolatedAsr());
            // Must NOT touch violatv_startup CrashLoop prefs or run AppStart in :asr
            verify(context, never()).getSharedPreferences(eq(Startup.FILE), anyInt());
            appStart.verifyNoInteractions();

            // Disabling CORE_SELF_REPAIR after startup disables skipInIsolatedAsr immediately
            Switches.set(Features.CORE_SELF_REPAIR, false);
            assertFalse(Startup.skipInIsolatedAsr());
            Switches.reset();
            assertTrue(Startup.skipInIsolatedAsr());
        }

        // Unexpected error inside skipInIsolatedAsr trips Guard cleanly and returns false
        try (MockedStatic<Settings> st = mockStatic(Settings.class)) {
            st.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR))
                    .thenThrow(new RuntimeException("boom"))
                    .thenReturn(true);
            assertFalse(Startup.skipInIsolatedAsr());
        }
        assertTrue(Guard.failed(Features.CORE_SELF_REPAIR));
    }

    @Test
    public void mainProcessOnCreateRunsFullStartupAndHandlesFailures() throws Exception {
        Startup.processName = () -> "tv.twitch.android.app";
        try (MockedStatic<AppStart> appStart = mockStatic(AppStart.class)) {
            assertFalse(Startup.onCreate(context));
            verify(context).getSharedPreferences(eq(Startup.FILE), anyInt());
            appStart.verify(() -> AppStart.run(eq(context), any()));

            // Also cover paused=true and self-repair=false branches
            Switches.pause(true);
            Switches.set(Features.CORE_SELF_REPAIR, false);
            assertFalse(Startup.onCreate(context));
        }

        // Invalid application object trips Guard cleanly and still returns false so Twitch starts
        Switches.reset();
        assertFalse(Startup.onCreate(new Object()));
        assertTrue(Guard.failed(Features.CORE_SELF_REPAIR));
    }

    @Test
    public void readProcessNameCoversApi28AndProcCmdlineFallbacks() throws Exception {
        File cmdFile = temp.newFile("cmdline");
        try (FileOutputStream fos = new FileOutputStream(cmdFile)) {
            fos.write("tv.twitch.android.app:asr\0ignored".getBytes(StandardCharsets.UTF_8));
        }
        Startup.cmdlinePath = cmdFile.getAbsolutePath();

        try (MockedStatic<Application> appStatic = mockStatic(Application.class)) {
            Startup.sdk = Build.VERSION_CODES.P;
            appStatic.when(Application::getProcessName).thenReturn("tv.twitch.android.app:asr");
            assertEquals("tv.twitch.android.app:asr", Startup.readProcessName());

            // Null / empty on API 28 falls back to /proc/self/cmdline
            appStatic.when(Application::getProcessName).thenReturn(null);
            assertEquals("tv.twitch.android.app:asr", Startup.readProcessName());
            appStatic.when(Application::getProcessName).thenReturn("");
            assertEquals("tv.twitch.android.app:asr", Startup.readProcessName());
        }

        // Pre-API 28 reads /proc/self/cmdline directly (including non-NUL-terminated, empty, and missing files)
        Startup.sdk = Build.VERSION_CODES.O_MR1;
        File noNullFile = temp.newFile("cmdline_nonull");
        try (FileOutputStream fos = new FileOutputStream(noNullFile)) {
            fos.write("tv.twitch.android.app:asr".getBytes(StandardCharsets.UTF_8));
        }
        Startup.cmdlinePath = noNullFile.getAbsolutePath();
        assertEquals("tv.twitch.android.app:asr", Startup.readProcessName());

        File emptyFile = temp.newFile("cmdline_empty");
        Startup.cmdlinePath = emptyFile.getAbsolutePath();
        assertEquals("", Startup.readProcessName());

        Startup.cmdlinePath = new File(temp.getRoot(), "does_not_exist").getAbsolutePath();
        assertEquals("", Startup.readProcessName());
    }

    @Test
    public void aCleanStartWatchesForAnEarlyCrash() throws Exception {
        Thread.UncaughtExceptionHandler twitchs = mock(Thread.UncaughtExceptionHandler.class);
        Thread.setDefaultUncaughtExceptionHandler(twitchs);
        List<Runnable> delayed = new ArrayList<>();
        try (MockedConstruction<Handler> handlers = mockConstruction(Handler.class, (mock, ctx) ->
                when(mock.postDelayed(any(Runnable.class), anyLong())).thenAnswer(inv -> {
                    delayed.add(inv.getArgument(0));
                    return true;
                }))) {
            Startup.watch(context);
        }
        assertEquals(1, delayed.size());
        delayed.get(0).run();
        verify(editor, org.mockito.Mockito.atLeastOnce()).putString(Startup.STATE, CrashLoop.CLEAR.write());
        Thread.UncaughtExceptionHandler installed = Thread.getDefaultUncaughtExceptionHandler();
        assertNotNull(installed);
        RuntimeException crash = new RuntimeException("crash");
        installed.uncaughtException(Thread.currentThread(), crash);
        verify(editor).putBoolean(Startup.CRASHED, true);
        verify(twitchs).uncaughtException(Thread.currentThread(), crash);
        // Whatever fails while the crash is kept, Twitch's handler still gets it.
        installed.uncaughtException(null, crash);
        verify(twitchs).uncaughtException(null, crash);
    }

    @Test
    public void aSearchStopsItsTrialForThisStart() throws Exception {
        when(store.getLong(eq(Startup.UPDATE), anyLong())).thenReturn(BUILD);
        when(store.getString(eq(Startup.STATE), any())).thenReturn("0;1,2,3;1,2;-1");
        Thread.setDefaultUncaughtExceptionHandler(null);
        Startup.watch(context);
        assertTrue(Guard.failed(1));
        assertTrue(Guard.failed(2));
        assertFalse(Guard.failed(3));
        Thread.getDefaultUncaughtExceptionHandler().uncaughtException(Thread.currentThread(), new RuntimeException());
    }

    @Test
    public void anEarlyCrashOfTheLastStartIsCounted() throws Exception {
        when(store.getLong(eq(Startup.UPDATE), anyLong())).thenReturn(BUILD);
        when(store.getBoolean(eq(Startup.CRASHED), anyBoolean())).thenReturn(true);
        Startup.watch(context);
        // The unpatched JVM ledger applies nothing, so there is nothing to stop yet: the crash is counted.
        verify(editor).putString(Startup.STATE, "1;;;-1");
    }

    @Test
    public void surviving() {
        Startup.survived(store, new CrashLoop(0, new int[] {3, 4}, new int[] {3}, CrashLoop.NONE));
        verify(editor).putString(Startup.STATE, "0;;;3");
        Startup.survived(store, CrashLoop.CLEAR);
        Startup.survived(null, CrashLoop.CLEAR);
        assertTrue(Guard.failed(Features.CORE_SELF_REPAIR));
    }

    @Test
    public void theCandidatesAreTheAppliedFeaturesButSelfRepairAndAFoundCulprit() {
        Patched patched = Patched.parse("{\"twitch\":\"32.2.0\",\"applied\":{\""
                + Features.KEYS[Features.CORE_SELF_REPAIR] + "\":[],\""
                + Features.KEYS[Features.CORE_SETTINGS] + "\":[],\""
                + Features.KEYS[Features.FIX_PUSH_NOTIFICATIONS] + "\":[]},\"skipped\":{}}");
        int[] both = {Features.FIX_PUSH_NOTIFICATIONS, Features.CORE_SETTINGS};
        Arrays.sort(both);
        assertArrayEquals(both, Startup.candidates(patched, CrashLoop.NONE));
        assertArrayEquals(new int[] {Features.CORE_SETTINGS}, Startup.candidates(patched, Features.FIX_PUSH_NOTIFICATIONS));
    }
}
