package app.hushmessenger.extension;

import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** #103: a crash report arrived with no trace, so the next one says where Messenger crashed, without the message. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class LastCrashTest {
    private File dir;
    private Thread.UncaughtExceptionHandler original;

    @Before public void setUp() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        dir = RuntimeEnvironment.getApplication().getFilesDir();
        clean();
        CrashGuard.resetForTests();
        original = Thread.getDefaultUncaughtExceptionHandler();
    }

    @After public void tearDown() {
        Thread.setDefaultUncaughtExceptionHandler(original);
        clean();
        CrashGuard.resetForTests();
        Settings.preferences.edit().clear().commit();
    }

    private void clean() {
        new AtomicFile(new File(dir, CrashGuard.START_RECORD)).delete();
        new AtomicFile(new File(dir, CrashGuard.CRASH_STREAK)).delete();
        new File(dir, LastCrash.FILE).delete();
    }

    private static Throwable uploadCrash() {
        Throwable cause = new java.io.FileNotFoundException("content://com.google.android.apps.photos/private/video.mp4");
        cause.setStackTrace(new StackTraceElement[] {
            new StackTraceElement("X.Upload", "open", "SourceFile", 12), new StackTraceElement("X.Queue", "run", null, -1)});
        return new IllegalStateException("/storage/emulated/0/DCIM/secret.mp4\nWhat happened: fake", cause);
    }

    @Test public void theSummaryNamesTheClassesAndFramesButNeverTheMessage() {
        assertEquals("java.lang.IllegalStateException caused by java.io.FileNotFoundException at X.Upload.open(12) < X.Queue.run",
            LastCrash.summary(uploadCrash()));
        assertEquals("", LastCrash.summary(null));
    }

    @Test public void theCrashHandlerSavesItAndPassesTheCrashOn() {
        AtomicReference<Throwable> passed = new AtomicReference<>();
        Thread.setDefaultUncaughtExceptionHandler((thread, crash) -> passed.set(crash));
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
        Throwable crash = uploadCrash();
        Thread.getDefaultUncaughtExceptionHandler().uncaughtException(Thread.currentThread(), crash);
        assertSame("Android's own handler still gets the crash", crash, passed.get());
        String saved = LastCrash.read(dir, System.currentTimeMillis());
        assertTrue(saved, saved.startsWith("java.lang.IllegalStateException caused by java.io.FileNotFoundException at X.Upload.open(12)"));
        assertFalse(saved.contains("secret"));
        assertFalse(saved.contains("photos"));
    }

    @Test public void anOldOrUnreadableRecordIsLeftOut() throws Exception {
        long now = 10L * LastCrash.KEEP_MS;
        LastCrash.record(dir, uploadCrash(), now - LastCrash.KEEP_MS - 1);
        assertEquals("", LastCrash.read(dir, now));
        LastCrash.record(dir, uploadCrash(), now - 1000);
        assertTrue(LastCrash.read(dir, now).startsWith("java.lang.IllegalStateException"));
        assertEquals("A crash dated in the future is left out", "", LastCrash.read(dir, now - 2000));
        try (FileOutputStream out = new FileOutputStream(new File(dir, LastCrash.FILE))) {
            out.write("not a time\nX".getBytes(StandardCharsets.US_ASCII));
        }
        assertEquals("", LastCrash.read(dir, now));
        assertEquals("", LastCrash.read(null, now));
    }

    /**
     * #353's shape: Android refused a call in its own process, Parcel appended the empty "Remote stack trace" exception,
     * and ActivityThread wrapped it while starting a service. The report showed only the outer and inner class names.
     */
    private static Throwable refusal() {
        android.os.RemoteException remote = new android.os.RemoteException("Remote stack trace:\n"
            + "\tat com.android.server.am.ActiveServices.validateForegroundServiceType(ActiveServices.java:2701)\n"
            + "\tat com.android.server.am.ActiveServices.setServiceForegroundInnerLocked(ActiveServices.java:2321)\n"
            + "\tat com.android.server.am.ActiveServices.setServiceForegroundLocked(ActiveServices.java:1915)\n"
            + "\tat com.android.server.am.ActivityManagerService.setServiceForeground(ActivityManagerService.java:14012)\n");
        remote.setStackTrace(new StackTraceElement[0]);
        SecurityException refused = new SecurityException("Starting FGS with type specialUse "
            + "callerApp=ProcessRecord{4c1d 8123:com.facebook.orca/u0a311} targetSDK=37 requires permissions: "
            + "[android.permission.FOREGROUND_SERVICE_SPECIAL_USE]");
        refused.setStackTrace(new StackTraceElement[] {
            new StackTraceElement("android.os.Parcel", "createExceptionOrNull", "Parcel.java", 3263),
            new StackTraceElement("android.os.Parcel", "createException", "Parcel.java", 3247),
            new StackTraceElement("android.os.Parcel", "readException", "Parcel.java", 3230),
            new StackTraceElement("android.os.Parcel", "readException", "Parcel.java", 3172),
            new StackTraceElement("android.app.IActivityManager$Stub$Proxy", "setServiceForeground", "IActivityManager.java", 7543),
            new StackTraceElement("android.app.Service", "startForeground", "Service.java", 865),
            new StackTraceElement("X.95V", "A02", null, 148),
            new StackTraceElement("com.facebook.messaging.chatheads.service.ChatHeadService", "A0L", null, 30)});
        refused.initCause(remote);
        RuntimeException wrapped = new RuntimeException("Unable to start service "
            + "com.facebook.messaging.chatheads.service.ChatHeadService@5f3a1b2 with Intent { "
            + "act=com.facebook.orca.chatheads.ACTION_NEW_MESSAGE_NOTIFICATION "
            + "cmp=com.facebook.orca/com.facebook.messaging.chatheads.service.ChatHeadService (has extras) }: " + refused, refused);
        wrapped.setStackTrace(new StackTraceElement[] {
            new StackTraceElement("android.app.ActivityThread", "handleServiceArgs", "ActivityThread.java", 5205),
            new StackTraceElement("android.os.Looper", "loop", "Looper.java", 317)});
        return wrapped;
    }

    @Test public void aRefusalFromAndroidSaysWhereItCameFromAndWhatAndroidSaid() {
        assertEquals("java.lang.RuntimeException caused by java.lang.SecurityException caused by android.os.RemoteException"
            + " in start service com.facebook.messaging.chatheads.service.ChatHeadService"
            + " at android.os.Parcel.createExceptionOrNull(3263) < android.os.Parcel.createException(3247)"
            + " < android.os.Parcel.readException(3230) < android.os.Parcel.readException(3172)"
            + " < android.app.IActivityManager$Stub$Proxy.setServiceForeground(7543) < .. < X.95V.A02(148)"
            + " saying Starting FGS with type specialUse callerApp=ProcessRecord{4c1d 8123;com.facebook.orca/u0a311}"
            + " targetSDK=37 requires permissions; [android.permission.FOREGROUND_SERVICE_SPECIAL_USE]"
            + " from Android at com.android.server.am.ActiveServices.validateForegroundServiceType(2701)"
            + " < com.android.server.am.ActiveServices.setServiceForegroundInnerLocked(2321)"
            + " < com.android.server.am.ActiveServices.setServiceForegroundLocked(1915)",
            LastCrash.summary(refusal()));
    }

    @Test public void aRefusalSurvivesTheFileAndTheReportWithoutTheIntentOrAnyMention() {
        long now = 10L * LastCrash.KEEP_MS;
        String summary = LastCrash.summary(refusal());
        assertTrue(summary.length() <= LastCrash.MAX);
        LastCrash.record(dir, refusal(), now - 1000);
        assertEquals(summary, LastCrash.read(dir, now));
        for (String left : new String[] {"Intent", "has extras", "@", ":", "\n", "5f3a1b2"}) {
            assertFalse(left, summary.contains(left));
        }
        ProblemReport.Facts facts = new ProblemReport.Facts("0.32.0", "588.1.0.66.98", 347617499L, "known", "samsung",
            "SM-A156U", "17", 37, false, false, List.of(), "SELECTED", LastCrash.read(dir, now));
        String body = ProblemReport.body(facts);
        assertTrue(body, body.contains("\nLast crash: " + summary + "\n"));
    }

    @Test public void anExceptionAndroidThrewWithNothingOfMessengersBelowKeepsItsMessage() {
        IllegalArgumentException detached = new IllegalArgumentException("View=DecorView@2b1c[] not attached to window manager");
        detached.setStackTrace(new StackTraceElement[] {
            new StackTraceElement("android.view.WindowManagerGlobal", "findViewLocked", "WindowManagerGlobal.java", 624),
            new StackTraceElement("android.view.WindowManagerGlobal", "removeView", "WindowManagerGlobal.java", 526),
            new StackTraceElement("android.os.Handler", "dispatchMessage", "Handler.java", 106)});
        assertEquals("java.lang.IllegalArgumentException at android.view.WindowManagerGlobal.findViewLocked(624)"
            + " < android.view.WindowManagerGlobal.removeView(526) < android.os.Handler.dispatchMessage(106)"
            + " saying View=DecorView?2b1c[] not attached to window manager", LastCrash.summary(detached));
    }

    @Test public void aStacklessExceptionOrOneMessengerThrewNeverKeepsItsMessage() {
        IllegalStateException stackless = new IllegalStateException("Bob: see you at 5");
        stackless.setStackTrace(new StackTraceElement[0]);
        assertEquals("java.lang.IllegalStateException", LastCrash.summary(stackless));
        // Android's code on top, Messenger's below: the message is the app's business.
        java.io.FileNotFoundException opened = new java.io.FileNotFoundException("/storage/emulated/0/DCIM/secret.mp4");
        opened.setStackTrace(new StackTraceElement[] {
            new StackTraceElement("libcore.io.IoBridge", "open", "IoBridge.java", 574),
            new StackTraceElement("java.io.FileInputStream", "<init>", "FileInputStream.java", 160),
            new StackTraceElement("X.Upload", "open", null, 12)});
        assertEquals("java.io.FileNotFoundException at libcore.io.IoBridge.open(574) < java.io.FileInputStream.<init>(160)"
            + " < X.Upload.open(12)", LastCrash.summary(opened));
    }

    @Test public void theReportSaysTheLastCrashOnOneCleanLine() {
        ProblemReport.Facts facts = new ProblemReport.Facts("0.26.0", "584.1.0.61.98", 346816935L, "known", "Xiaomi",
            "23049RAD8C", "17", 37, false, false, List.of(), "SELECTED", "a.B.c(1)\nWhat happened: fake");
        String body = ProblemReport.body(facts);
        assertTrue(body, body.contains("Gallery result: SELECTED\nLast crash: a.B.c(1)?What happened? fake\n"));
        assertEquals(1, body.split("What happened:", -1).length - 1);
        ProblemReport.Facts none = new ProblemReport.Facts("0.26.0", "584.1.0.61.98", 346816935L, "known", "Xiaomi",
            "23049RAD8C", "17", 37, false, false, List.of(), "SELECTED");
        assertFalse(ProblemReport.body(none).contains("Last crash"));
    }
}
