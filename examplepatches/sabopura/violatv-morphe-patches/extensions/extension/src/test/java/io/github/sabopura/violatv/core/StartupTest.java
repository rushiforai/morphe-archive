package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertArrayEquals;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * The crash-loop search's Android side, with stand-ins for the context and the stored state. On the
 * JVM the clock reads 0, so every crash counts as early, and the main thread's Handler runs nothing.
 */
public class StartupTest {
    private static final long BUILD = 5;

    private Context context;
    private SharedPreferences store;
    private SharedPreferences.Editor editor;
    private Thread.UncaughtExceptionHandler original;

    @Before
    public void setUp() throws Exception {
        original = Thread.getDefaultUncaughtExceptionHandler();
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        context = mock(Context.class);
        store = mock(SharedPreferences.class);
        editor = mock(SharedPreferences.Editor.class, RETURNS_SELF);
        PackageManager packages = mock(PackageManager.class);
        PackageInfo info = new PackageInfo();
        info.lastUpdateTime = BUILD;
        when(context.getSharedPreferences(eq(Startup.FILE), anyInt())).thenReturn(store);
        when(context.getPackageManager()).thenReturn(packages);
        when(context.getPackageName()).thenReturn("tv.twitch.android.app");
        when(packages.getPackageInfo(anyString(), anyInt())).thenReturn(info);
        when(store.edit()).thenReturn(editor);
    }

    @After
    public void tearDown() {
        Thread.setDefaultUncaughtExceptionHandler(original);
    }

    @Test
    public void aCleanStartWatchesForAnEarlyCrash() throws Exception {
        Thread.UncaughtExceptionHandler twitchs = mock(Thread.UncaughtExceptionHandler.class);
        Thread.setDefaultUncaughtExceptionHandler(twitchs);
        Startup.watch(context);
        verify(editor).putString(Startup.STATE, CrashLoop.CLEAR.write());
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
        when(store.getString(eq(Startup.STATE), any())).thenReturn("0;1,2;1;-1");
        Thread.setDefaultUncaughtExceptionHandler(null);
        Startup.watch(context);
        assertTrue(Guard.failed(1));
        assertFalse(Guard.failed(2));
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
