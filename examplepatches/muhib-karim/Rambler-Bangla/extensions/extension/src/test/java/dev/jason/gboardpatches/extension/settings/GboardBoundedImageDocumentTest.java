package dev.jason.gboardpatches.extension.settings;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Looper;
import java.io.ByteArrayInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ExecutorService;
import java.io.InputStream;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.BinaryDocumentConsumer;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class GboardBoundedImageDocumentTest {
    @Test public void slowDocumentReadDoesNotDelayExistingSettingsWrites() throws Exception {
        var activity = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get();
        Uri uri = Uri.parse("content://spacebar-test/slow.png");
        CountDownLatch reading = new CountDownLatch(1), release = new CountDownLatch(1);
        CountDownLatch settingsWritten = new CountDownLatch(1), imported = new CountDownLatch(1);
        InputStream stream = new ByteArrayInputStream(new byte[]{1, 2, 3}) {
            @Override public synchronized int read(byte[] bytes, int offset, int length) {
                reading.countDown();
                try { if (!release.await(5, TimeUnit.SECONDS)) throw new AssertionError("Read gate timeout"); }
                catch (InterruptedException failure) { Thread.currentThread().interrupt(); return -1; }
                return super.read(bytes, offset, length);
            }
        };
        Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri, stream);
        try {
            ReflectionHelpers.setField(activity, "pendingBinaryDocumentReader",
                    (BinaryDocumentConsumer) document -> imported.countDown());
            ReflectionHelpers.setField(activity, "pendingBinaryDocumentLimit", 10);
            Method result = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                    "handleOpenBinaryDocumentResult", int.class, Intent.class);
            result.setAccessible(true);
            result.invoke(activity, Activity.RESULT_OK, new Intent().setData(uri));
            assertTrue(reading.await(3, TimeUnit.SECONDS));
            ((ExecutorService) ReflectionHelpers.getField(activity, "backgroundStateExecutor"))
                    .execute(settingsWritten::countDown);
            assertTrue("An image provider must not block unrelated settings writes",
                    settingsWritten.await(1, TimeUnit.SECONDS));
        } finally {
            release.countDown();
            imported.await(3, TimeUnit.SECONDS);
            stopWorkers(activity);
        }
    }

    @Test public void rejectedDocumentWorkDoesNotEscapeTheActivityCallback() throws Exception {
        var activity = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get();
        stopWorkers(activity);
        ReflectionHelpers.setField(activity, "pendingBinaryDocumentReader", (BinaryDocumentConsumer) document -> fail());
        ReflectionHelpers.setField(activity, "pendingBinaryDocumentLimit", 10);
        Method result = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                "handleOpenBinaryDocumentResult", int.class, Intent.class);
        result.setAccessible(true);
        result.invoke(activity, Activity.RESULT_OK, new Intent().setData(Uri.parse("content://spacebar-test/late.png")));
    }

    private static void stopWorkers(GboardPatchesSettingsActivity activity) throws Exception {
        for (java.lang.reflect.Field field : GboardPatchesSettingsActivity.class.getDeclaredFields()) {
            if (ExecutorService.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                ((ExecutorService) field.get(activity)).shutdownNow();
            }
        }
    }

    @Test public void boundedReaderStopsAtLimitBeforeHandingOverTheImage() throws Exception {
        var activity = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get();
        Uri uri = Uri.parse("content://spacebar-test/too-large.png");
        Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                new ByteArrayInputStream(new byte[11]));
        Method read = GboardPatchesSettingsActivity.class.getDeclaredMethod("readBinaryDocument", Uri.class, int.class);
        read.setAccessible(true);
        InvocationTargetException failure = assertThrows(InvocationTargetException.class,
                () -> read.invoke(activity, uri, 10));
        assertTrue(failure.getCause() instanceof java.io.IOException);
        stopWorkers(activity);
    }

    @Test public void boundedImportRunsOffTheUiThreadAndCancelDoesNotCallConsumer() throws Exception {
        var activity = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get();
        Uri uri = Uri.parse("content://spacebar-test/icon.png");
        Shadows.shadowOf(activity.getContentResolver()).registerInputStream(uri,
                new ByteArrayInputStream(new byte[]{1, 2, 3}));
        CountDownLatch imported = new CountDownLatch(1);
        AtomicBoolean uiThread = new AtomicBoolean(true);
        BinaryDocumentConsumer consumer = document -> {
            uiThread.set(Looper.myLooper() == Looper.getMainLooper());
            assertEquals(3, document.getData().length);
            imported.countDown();
        };
        Method result = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                "handleOpenBinaryDocumentResult", int.class, Intent.class);
        result.setAccessible(true);
        try {
            ReflectionHelpers.setField(activity, "pendingBinaryDocumentReader", consumer);
            ReflectionHelpers.setField(activity, "pendingBinaryDocumentLimit", 10);
            result.invoke(activity, Activity.RESULT_CANCELED, null);
            assertEquals(1, imported.getCount());
            ReflectionHelpers.setField(activity, "pendingBinaryDocumentReader", consumer);
            ReflectionHelpers.setField(activity, "pendingBinaryDocumentLimit", 10);
            result.invoke(activity, Activity.RESULT_OK, new Intent().setData(uri));
            assertTrue(imported.await(5, TimeUnit.SECONDS));
            assertFalse(uiThread.get());
        } finally { stopWorkers(activity); }
    }

    @Test public void textDocumentReaderCapsBytesAndDeliversOnMainThread() throws Exception {
        var activity = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get();
        Uri oversizedUri = Uri.parse("content://text-test/too-large.txt");
        Shadows.shadowOf(activity.getContentResolver()).registerInputStream(
                oversizedUri, new ByteArrayInputStream(new byte[11]));
        Method readBounded = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                "readTextDocument", Uri.class, int.class);
        readBounded.setAccessible(true);
        InvocationTargetException failure = assertThrows(InvocationTargetException.class,
                () -> readBounded.invoke(activity, oversizedUri, 10));
        assertTrue(failure.getCause() instanceof java.io.IOException);

        Uri validUri = Uri.parse("content://text-test/config.json");
        CountDownLatch readStarted = new CountDownLatch(1);
        AtomicBoolean readOnMain = new AtomicBoolean(true);
        InputStream stream = new ByteArrayInputStream(
                "{\"ok\":true}".getBytes(java.nio.charset.StandardCharsets.UTF_8)) {
            @Override public synchronized int read(byte[] bytes, int offset, int length) {
                readOnMain.set(Looper.myLooper() == Looper.getMainLooper());
                readStarted.countDown();
                return super.read(bytes, offset, length);
            }
        };
        Shadows.shadowOf(activity.getContentResolver()).registerInputStream(validUri, stream);
        CountDownLatch delivered = new CountDownLatch(1);
        AtomicBoolean callbackOnMain = new AtomicBoolean(false);
        java.util.concurrent.atomic.AtomicReference<String> received =
                new java.util.concurrent.atomic.AtomicReference<>();
        try {
            ReflectionHelpers.setField(activity, "pendingTextDocumentReader",
                    (GboardPatchesSettingsContract.StringValueConsumer) text -> {
                        callbackOnMain.set(Looper.myLooper() == Looper.getMainLooper());
                        received.set(text);
                        delivered.countDown();
                    });
            Method result = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                    "handleOpenTextDocumentResult", int.class, Intent.class);
            result.setAccessible(true);
            result.invoke(activity, Activity.RESULT_OK, new Intent().setData(validUri));
            assertTrue(readStarted.await(3, TimeUnit.SECONDS));
            CountDownLatch executorDrained = new CountDownLatch(1);
            ((ExecutorService) ReflectionHelpers.getField(activity, "boundedDocumentExecutor"))
                    .execute(executorDrained::countDown);
            assertTrue(executorDrained.await(3, TimeUnit.SECONDS));
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(delivered.await(3, TimeUnit.SECONDS));
            assertFalse(readOnMain.get());
            assertTrue(callbackOnMain.get());
            assertEquals("{\"ok\":true}", received.get());
        } finally {
            stopWorkers(activity);
        }
    }

    @Test public void previewVideoAssetNamesAvoidPathCollisionsAndOpenExternalUrlHandlesBlanks()
            throws Exception {
        Method sanitize = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                "sanitizePreviewAssetFileName", String.class);
        sanitize.setAccessible(true);
        String first = (String) sanitize.invoke(null, "settings-previews/feature-a/demo.mp4");
        String second = (String) sanitize.invoke(null, "settings-previews/feature-b/demo.mp4");
        String sameNormalized = (String) sanitize.invoke(
                null, "settings-previews\\feature-a\\demo.mp4");
        assertNotEquals(first, second);
        assertEquals(first, sameNormalized);
        assertFalse(first.contains("/"));
        assertTrue(first.endsWith("demo.mp4"));

        Method sanitizeVersioned = GboardPatchesSettingsActivity.class.getDeclaredMethod(
                "sanitizePreviewAssetFileName", String.class, long.class);
        sanitizeVersioned.setAccessible(true);
        String v1 = (String) sanitizeVersioned.invoke(
                null, "settings-previews/feature-a/demo.mp4", 1_700_000_000_000L);
        String v2 = (String) sanitizeVersioned.invoke(
                null, "settings-previews/feature-a/demo.mp4", 1_700_000_005_000L);
        String v1Normalized = (String) sanitizeVersioned.invoke(
                null, "settings-previews\\feature-a\\demo.mp4", 1_700_000_000_000L);
        assertNotEquals(first, v1);
        assertNotEquals(v1, v2);
        assertEquals(v1, v1Normalized);
        assertFalse(v1.contains("/"));
        assertTrue(v1.endsWith("demo.mp4"));

        var activity = Robolectric.buildActivity(GboardPatchesSettingsActivity.class).get();
        try {
            android.content.pm.PackageInfo packageInfo =
                    activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            packageInfo.lastUpdateTime = 1_712_345_678_901L;
            Shadows.shadowOf(activity.getPackageManager()).installPackage(packageInfo);
            Method resolveUpdateTime = GboardPatchesSettingsActivity.class
                    .getDeclaredMethod("resolveAppLastUpdateTime");
            resolveUpdateTime.setAccessible(true);
            assertEquals(1_712_345_678_901L, ((Long) resolveUpdateTime.invoke(activity)).longValue());

            activity.openExternalUrl(null);
            activity.openExternalUrl("");
            activity.openExternalUrl("   ");
        } finally {
            stopWorkers(activity);
        }
    }
}
