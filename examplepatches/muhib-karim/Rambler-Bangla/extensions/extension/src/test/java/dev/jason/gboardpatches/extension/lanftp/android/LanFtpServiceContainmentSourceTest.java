package dev.jason.gboardpatches.extension.lanftp.android;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.IOException;
import java.net.BindException;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpServiceContainmentSourceTest {
    @Test public void startupFailureTextClassifiesCauseWithoutLeakingUriOrPath() {
        String sensitive = "Unable to query content://secret/tree at /sdcard/private/file.zip";
        String storage = LanFtpService.startupFailureReason(new IOException(sensitive));
        String port = LanFtpService.startupFailureReason(new BindException(sensitive));
        String root = LanFtpService.startupFailureReason(new LanFtpService.StartupFailureException(LanFtpService.StartupFailureReason.ROOT_PERMISSION, new IOException(sensitive)));
        String wifi = LanFtpService.startupFailureReason(new LanFtpService.StartupFailureException(LanFtpService.StartupFailureReason.PRIVATE_WIFI, null));
        assertEquals("FTP storage or network setup failed", storage); assertEquals("FTP control port is unavailable", port);
        assertEquals("FTP root folder permission is unavailable; select the root folder again", root);
        assertEquals("Connect the phone to a private Wi-Fi LAN first", wifi);
        assertFalse(storage.contains("content://") || storage.contains("/sdcard"));
        assertFalse(port.contains("content://") || port.contains("/sdcard"));
        assertFalse(root.contains("content://") || root.contains("/sdcard"));
    }
    @Test public void serviceUsesNonStickyTimeoutContract() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        assertContainsAll(service, "return START_NOT_STICKY", "void onTimeout(int startId, int fgsType)");
        assertFalse(service.contains("void onDestroy() {\n" + "        destroyed = true;\n" + "        generation.incrementAndGet();\n" + "        mainHandler.removeCallbacksAndMessages(null);\n" + "        shutdownRuntime();"));
    }
    @Test public void lifecycleAndFtpWorkAreBoundedAndCaughtAtThreadBoundary() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        String engine = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/runtime/LanFtpEngine.java");
        String session = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/runtime/LanFtpSession.java");
        String lifecycle = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpLifecycleExecutor.java");
        assertTrue(lifecycle.contains("new ArrayBlockingQueue<>(1)"));
        assertContainsAll(service, "catch (Throwable throwable)", "onLost(Network network)", "onLinkPropertiesChanged(");
        assertContainsAll(engine, "MAX_ACTIVE_TRANSFERS = 2", "new LanFtpSessionExecutor(", "new LanFtpConnectionAdmissionFilter(");
        assertContainsAll(engine, "new InetSocketAddress(bindInetAddress, config.controlPort())");
        assertContainsAll(session, "MAX_CONTROL_LINE_BYTES", "LanFtpConnectionAdmissionFilter.release(this)", "catch (Throwable ignored)");
        assertContainsAll(session, "hasMaxLoggedInCapacity()");
    }
    @Test public void dataCommandCleanupClosesTheSocketEvenWhenStateResetThrows() throws Exception {
        String support = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/runtime/LanFtpDataCommandSupport.java");
        int finish = support.indexOf("static void finish(LanFtpSession session)"); int reset = support.indexOf("session.resetState();", finish);
        int close = support.indexOf("closeDataConnection();", reset);
        int outerTry = support.indexOf("try {", finish);
        int outerFinally = support.indexOf("finally {", outerTry);
        assertTrue(finish >= 0 && reset > finish && close > reset); assertTrue(outerTry < reset && outerFinally > reset && outerFinally < close);
    }
    @Test public void providerContainsEveryCallBranchAtTheBinderBoundary() throws Exception {
        String provider = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpStatusProvider.java");
        assertContainsAll(provider, "return handleCall(method, arg, extras);", "catch (Throwable throwable)", "private Bundle handleCall(");
    }
    @Test public void foregroundStartFailureDisablesTheSavedRequestAndPropagatesToController() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        String controller = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpServerController.java");
        assertContainsAll(service, "static boolean requestStart(", "LanFtpPreferences.setEnabled(preferences, false);");
        assertContainsAll(controller, "if (!LanFtpService.requestStart(", "LanFtpPreferences.setEnabled(preferences(), false)");
    }
    @Test public void destroyPublishesStoppedAndRemovesNotificationOnlyAfterRuntimeShutdown() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        int onDestroy = service.indexOf("public void onDestroy()"); int onBind = service.indexOf("public IBinder onBind", onDestroy);
        String destroyBody = service.substring(onDestroy, onBind);
        assertTrue(destroyBody.contains("scheduleRuntimeShutdown(this::completeDestroyAfterRuntimeShutdown);"));
        assertContainsNone(destroyBody, "LanFtpRuntimeRegistry.reset();", "notifications.stop(failed);");
        int shutdown = service.indexOf("shutdownRuntime();", service.indexOf("private void scheduleRuntimeShutdown"));
        int completion = service.indexOf("afterShutdown.run();", shutdown); assertTrue(shutdown >= 0 && completion > shutdown);
        assertContainsAll(service, "releasedActiveService = ACTIVE_SERVICE.compareAndSet(this, null);", "if (releasedActiveService && !failed)");
        assertContainsAll(service, "if (releasedActiveService && notifications != null)");
    }
    @Test public void callbacksUseOneFailClosedThrowableBoundary() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        for (String boundary : new String[]{
            "idle handler", "transfer status handler", "session-count observer", "transfer-count observer", "session-activity observer", "network lost", "network properties changed", "foreground-service timeout"
        }) { assertTrue(boundary, service.contains("runContainedCallback(\"" + boundary + "\"")); }
        assertTrue(service.contains("handleContainedCallbackFailure("));
    }
    @Test public void tileContainsSynchronousAndDeferredSystemUiCallbacks() throws Exception {
        String tile = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpTileService.java");
        int listening = tile.indexOf("public void onStartListening()"); int added = tile.indexOf("public void onTileAdded()", listening);
        int click = tile.indexOf("public void onClick()", added); int toggle = tile.indexOf("private void toggleTileSafely()", click);
        int permission = tile.indexOf("private void openPermissionSettings(", toggle); String listeningBody = tile.substring(listening, added);
        String addedBody = tile.substring(added, click); String clickBody = tile.substring(click, toggle);
        String toggleBody = tile.substring(toggle, permission);
        for (String callback : new String[]{
            listeningBody, addedBody, clickBody, toggleBody
        }) {
            assertTrue(callback.contains("try {"));
            assertTrue(callback.contains("catch (Throwable ignored)"));
        }
        assertTrue(clickBody.contains("unlockAndRun(this::toggleTileSafely)"));
    }
    @Test public void tileImmediatelyReflectsRequestedStateAndBoundedlyReconcilesRuntime() throws Exception {
        String tile = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpTileService.java");
        String activity = read("src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsActivity.java");
        assertContainsAll(tile, "boolean requestedEnabled = controller.toggle();", "updateTile(requestedEnabled);");
        assertFalse(tile.contains("requestVisibleFeatureRefresh("));
        assertContainsAll(tile, "scheduleRuntimeReconciliation();", "RUNTIME_RECONCILIATION_DELAYS_MS", "mainHandler.postDelayed(", "state.active()");
        assertContainsAll(tile, "GboardSettingsText.get(this,"); assertFalse(tile.contains("getString("));
        assertTrue(tile.indexOf("tile.setState(") < tile.indexOf("tile.setSubtitle("));
        assertTrue(tile.indexOf("tile.updateTile();") < tile.indexOf("tile.setSubtitle(")); assertTrue(tile.contains("catch (Throwable ignored)"));
        assertFalse(tile.contains("postAtTime(")); assertTrue(activity.contains("syncVisibleFeatureLifecycle();"));
    }
    @Test public void quiescePrecedesQueuedShutdownAndLocksReleaseLast() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        int onDestroy = service.indexOf("public void onDestroy()"); int onBind = service.indexOf("public IBinder onBind", onDestroy);
        String destroyBody = service.substring(onDestroy, onBind);
        assertTrue(destroyBody.indexOf("quiesceCurrentRuntime();") < destroyBody.indexOf("scheduleRuntimeShutdown("));
        int shutdown = service.indexOf("private void shutdownRuntime()");
        int registerNetwork = service.indexOf("private void registerNetworkCallback", shutdown);
        String shutdownBody = service.substring(shutdown, registerNetwork);
        assertTrue(shutdownBody.indexOf("currentEngine.stop();") < shutdownBody.lastIndexOf("runtimeLocks.release();"));
        int apply = service.indexOf("private void applySnapshotSafely"); int orderlyStop = service.indexOf("private void requestOrderlyStop", apply);
        String applyBody = service.substring(apply, orderlyStop); assertFalse(applyBody.contains("cleanupExpiredPartials("));
        assertTrue(applyBody.indexOf("shutdownRuntime();") < applyBody.indexOf("replacement.start();"));
        assertTrue(applyBody.contains("engine != replacement"));
    }
    @Test public void asynchronousStartupFailurePersistsDisabledAndIsObservedByController() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        String provider = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpStatusProvider.java");
        String controller = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpServerController.java");
        int failure = service.indexOf("private void failAndStop("); int scheduling = service.indexOf("private void scheduleRuntimeShutdown", failure);
        String body = service.substring(failure, scheduling);
        assertTrue(body.indexOf("LanFtpPreferences.setEnabled(") < body.indexOf("publishRuntimeStatus("));
        assertTrue(provider.contains("KEY_STARTUP_FAILED")); assertTrue(controller.contains("result.getBoolean(LanFtpStatusProvider.KEY_STARTUP_FAILED"));
    }
    @Test public void rapidToggleUsesLatestLifecycleCommandAndCanStopInactiveEnabledState() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        String controller = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpServerController.java");
        String notification = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpNotificationController.java");
        assertTrue(controller.contains("if (current.config().enabled())"));
        assertFalse(controller.contains("if (current.config().enabled() && current.active())"));
        assertContainsAll(service, "lifecycleExecutor.replaceQueuedTask(", "int requestedStopStartId = latestStartId;");
        assertContainsAll(service, "long requestedStopGeneration = generation.incrementAndGet();", "if (requestedStopGeneration != generation.get())");
        assertContainsAll(service, "stopSelfResult(requestedStopStartId)", "stopServiceAfterFailure(requestedStopGeneration, requestedStopStartId)");
        assertFalse(service.contains("stopSelfResult(latestStartId)"));
        assertTrue(service.contains("failed = false;\n" + "            publishRuntimeStatus(LanFtpRuntimeStatus.starting(), false);"));
        assertTrue(notification.contains("ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE"));
        assertFalse(notification.contains("ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC"));
    }
    @Test public void runtimeLocksUseHighPerformanceWifiMode() throws Exception {
        String locks = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpRuntimeLockController.java");
        assertTrue(locks.contains("WifiManager.WIFI_MODE_FULL_HIGH_PERF")); assertFalse(locks.contains("WifiManager.WIFI_MODE_FULL,"));
        assertTrue(locks.contains("GboardPatches:LanFtpRuntime"));
    }
    @Test public void runtimeLockReleaseRetriesWithoutDiscardingFailedHandles() throws Exception {
        String locks = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpRuntimeLockController.java");
        assertContainsAll(locks, "RELEASE_ATTEMPTS = 2", "for (int attempt = 0; wakeLock != null && attempt < RELEASE_ATTEMPTS;");
        assertContainsAll(locks, "for (int attempt = 0; wifiLock != null && attempt < RELEASE_ATTEMPTS;");
        assertContainsNone(locks, "}\n        wakeLock = null;", "}\n        wifiLock = null;");
    }
    @Test public void engineTeardownContainsEachIndependentResourcePhase() throws Exception {
        String engine = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/runtime/LanFtpEngine.java");
        assertContainsAll(engine, "closeTransfers(configuredTransfers);", "closeTransfers(currentTransfers);");
        assertFalse(engine.contains("configuredTransfers.close();"));
        assertContainsAll(engine, "currentSessionExecutor.shutdownNow();\n" + "            } catch (Throwable ignored)");
        assertContainsAll(engine, "currentTransfers.quiesce();\n" + "            } catch (Throwable ignored)");
    }
    @Test public void activeListenerKeepsRuntimeLocksHeldBeforeAnyClientConnects() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        int lockUpdateStart = service.indexOf("private void updateRuntimeLocksLocked()");
        int lockUpdateEnd = service.indexOf("private String runningNotificationStatusLocked()", lockUpdateStart);
        assertTrue(lockUpdateStart >= 0 && lockUpdateEnd > lockUpdateStart); String lockUpdate = service.substring(lockUpdateStart, lockUpdateEnd);
        assertTrue(lockUpdate.contains("if (engine != null && !destroyed)")); assertFalse(lockUpdate.contains("sessionCount > 0 || transferCount > 0"));
        assertTrue(service.indexOf("updateRuntimeLocksLocked()") != service.lastIndexOf("updateRuntimeLocksLocked()"));
        int listenerStarted = service.indexOf("replacement.start();");
        int runningPublished = service.indexOf("publishRunningStateLocked(false);", listenerStarted);
        assertTrue(listenerStarted >= 0 && runningPublished > listenerStarted);
        assertTrue(service.substring(listenerStarted, runningPublished).contains("updateRuntimeLocksLocked();"));
    }
    @Test public void engineOwnsSessionCallbacksBeforeListenerCanAccept() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        int enginePublished = service.indexOf("engine = replacement;"); int listenerStarted = service.indexOf("replacement.start();");
        int networkCallbackRegistered = service.indexOf("registerNetworkCallback(network);"); assertTrue(enginePublished >= 0);
        assertTrue(listenerStarted >= 0); assertTrue(networkCallbackRegistered >= 0); assertTrue(enginePublished < listenerStarted);
        assertFalse(service.substring(listenerStarted, networkCallbackRegistered).contains("sessionCount = 0;"));
    }
    @Test public void startupFailureLeavesAnActionableNonOngoingNotification() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        String notifications = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpNotificationController.java");
        assertContainsAll(service, "notifications.updateFailure(reason);", "notifications.stop(failed);");
        assertContainsAll(notifications, "void updateFailure(String status)", "failurePublished", "if (failurePublished)", ".setOngoing(!failure)");
        assertContainsAll(notifications, "if (!failure)", "STOP_FOREGROUND_DETACH", "controller.settingsPendingIntent(0)");
        assertContainsAll(notifications, "controller.stopPendingIntent(1)");
    }
    @Test public void startCommandCarriesCompleteImmutableConfigurationSnapshot() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        String codec = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpServiceCommand.java");
        for (String extra : new String[]{
            "EXTRA_CONTROL_PORT", "EXTRA_PASSIVE_START", "EXTRA_PASSIVE_END", "EXTRA_MAX_SESSIONS", "EXTRA_IDLE_TIMEOUT_MS", "EXTRA_READ_ONLY", "EXTRA_ALLOW_ANONYMOUS", "EXTRA_USERNAME", "EXTRA_PASSWORD", "EXTRA_ROOT_TREE_URI"
        }) { assertTrue(extra, codec.contains(".putExtra(" + extra)); }
        assertContainsAll(service, "Intent snapshotIntent = new Intent(intent)", "LanFtpServiceCommand.decode(intent)");
    }
    private static String read(String path) throws Exception {
        return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
