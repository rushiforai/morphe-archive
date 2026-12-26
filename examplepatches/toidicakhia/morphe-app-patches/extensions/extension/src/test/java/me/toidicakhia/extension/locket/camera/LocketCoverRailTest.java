/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Tests for Locket camera overlay static reference hygiene, null safety, and picker handling.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.view.Window;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.extra.LocketExtraDialog;
import me.toidicakhia.extension.locket.lock.LocketBiometricLock;
import me.toidicakhia.extension.locket.privacy.LocketAccountPrivacy;
import me.toidicakhia.extension.locket.privacy.LocketHideFromRecents;
import me.toidicakhia.extension.locket.privacy.LocketScreenshotPrivacy;
import org.junit.jupiter.api.Test;

class LocketCoverRailTest {

    private static final class StubActivity extends Activity {
        boolean finishing;
        boolean destroyed;

        @Override
        public boolean isFinishing() {
            return finishing;
        }

        @Override
        public boolean isDestroyed() {
            return destroyed;
        }

        @Override
        public Window getWindow() {
            return null;
        }
    }

    private static StubActivity allocateStubActivity(boolean finishing, boolean destroyed) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        StubActivity activity = (StubActivity) allocateInstance.invoke(unsafe, StubActivity.class);
        activity.finishing = finishing;
        activity.destroyed = destroyed;
        return activity;
    }

    private static boolean holdsActivityOrView(Class<?> type, Set<Class<?>> visited) {
        if (type == null || type.isPrimitive() || !visited.add(type)) {
            return false;
        }
        if (Activity.class.isAssignableFrom(type)
                || View.class.isAssignableFrom(type)
                || Window.class.isAssignableFrom(type)
                || Dialog.class.isAssignableFrom(type)) {
            return true;
        }
        String name = type.getName();
        if (!name.startsWith("me.toidicakhia.extension.")) {
            return false;
        }
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (holdsActivityOrView(field.getType(), visited)) {
                return true;
            }
        }
        return false;
    }

    private static String extractMethodBody(String src, String signature) {
        int start = src.indexOf(signature);
        assertTrue(start >= 0, "Could not locate method signature: " + signature);
        int openBrace = src.indexOf('{', start + signature.length());
        assertTrue(openBrace >= 0, "Could not locate opening brace for: " + signature);
        int depth = 0;
        boolean inLineComment = false;
        boolean inBlockComment = false;
        boolean inString = false;
        boolean inChar = false;
        for (int i = openBrace; i < src.length(); i++) {
            char c = src.charAt(i);
            char next = i + 1 < src.length() ? src.charAt(i + 1) : '\0';
            if (inLineComment) {
                if (c == '\n') {
                    inLineComment = false;
                }
                continue;
            }
            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
                continue;
            }
            if (inString) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            if (inChar) {
                if (c == '\\') {
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
                continue;
            }
            if (c == '/' && next == '/') {
                inLineComment = true;
                i++;
            } else if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
            } else if (c == '"') {
                inString = true;
            } else if (c == '\'') {
                inChar = true;
            } else if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return src.substring(openBrace + 1, i);
                }
            }
        }
        throw new AssertionError("Unbalanced braces for method: " + signature);
    }

    @Test
    void noCameraOverlayStaticFieldHoldsStrongActivityOrViewReference() throws Exception {
        Class<?>[] overlayClasses = {
                LocketCoverRail.class,
                LocketMicrophone.class,
                LocketZoomPicker.class,
                LocketTimer.class,
                LocketDisableHaptics.class,
                LocketFilmStyle.class,
                LocketGridOverlay.class,
                LocketVolumeZoom.class,
                LocketBrightnessBoost.class,
                LocketKeepAwake.class,
                LocketHighRefreshRate.class,
                LocketFlashlight.class,
                LocketPreviewWarp.class,
                LocketAccountPrivacy.class,
                LocketScreenshotPrivacy.class,
                LocketHideFromRecents.class,
                LocketBiometricLock.class,
                LocketExtraDialog.class,
                Class.forName("me.toidicakhia.extension.locket.extra.LocketConfigEditorDialog"),
                Class.forName("me.toidicakhia.extension.locket.extra.LocketToolsDialogs")
        };
        for (Class<?> overlayClass : overlayClasses) {
            for (Field field : overlayClass.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                assertFalse(
                        holdsActivityOrView(field.getType(), new HashSet<>()),
                        overlayClass.getSimpleName() + "." + field.getName() + " (" + field.getType().getSimpleName()
                                + ") must not strongly hold an Activity, View, Window, Dialog, or View-holder");
            }
        }
    }

    @Test
    void overlayEntryPointsIgnoreNullActivitySafely() {
        assertDoesNotThrow(() -> LocketCoverRail.install(null));
        assertDoesNotThrow(() -> LocketMicrophone.installButton(null));
        assertDoesNotThrow(() -> LocketZoomPicker.refresh());
        assertDoesNotThrow(() -> LocketTimer.apply(null));
        assertDoesNotThrow(() -> LocketTimer.refresh(null));
        assertDoesNotThrow(() -> LocketDisableHaptics.apply(null));
        assertDoesNotThrow(() -> LocketFilmStyle.toggleCarousel(null));
        assertDoesNotThrow(() -> LocketFilmStyle.applyPreviewTint(null));
        assertDoesNotThrow(() -> LocketFilmStyle.showGroupedSheet(null));
        assertDoesNotThrow(() -> LocketGridOverlay.apply(null));
        assertDoesNotThrow(() -> LocketVolumeZoom.apply(null));
        assertDoesNotThrow(() -> LocketBrightnessBoost.apply(null));
        assertDoesNotThrow(() -> LocketKeepAwake.apply(null));
        assertDoesNotThrow(() -> LocketHighRefreshRate.apply(null));
        assertDoesNotThrow(() -> LocketFlashlight.apply(null));
        assertDoesNotThrow(() -> LocketAccountPrivacy.invalidate(null));
        assertDoesNotThrow(() -> LocketScreenshotPrivacy.apply(null));
        assertDoesNotThrow(() -> LocketHideFromRecents.apply(null));
        assertDoesNotThrow(() -> LocketBiometricLock.apply(null));
    }

    @Test
    void overlayEntryPointsIgnoreNullWindowAndFinishingOrDestroyedActivity() throws Exception {
        String[] featureIds = {
                "volumeZoom",
                "cameraFilmStyle",
                "hideAccountDetails",
                "cameraTimer",
                "screenshotPrivacy",
                "flashlight"
        };
        boolean[] savedFlags = new boolean[featureIds.length];
        for (int i = 0; i < featureIds.length; i++) {
            savedFlags[i] = LocketSettings.isApplied(featureIds[i]);
            LocketSettings.markApplied(featureIds[i]);
        }
        try {
            StubActivity[] activities = {
                    allocateStubActivity(false, false),
                    allocateStubActivity(true, false),
                    allocateStubActivity(false, true)
            };
            for (StubActivity activity : activities) {
                assertDoesNotThrow(() -> LocketCoverRail.install(activity));
                assertDoesNotThrow(() -> LocketMicrophone.installButton(activity));
                assertDoesNotThrow(() -> LocketZoomPicker.refresh());
                assertDoesNotThrow(() -> LocketTimer.apply(activity));
                assertDoesNotThrow(() -> LocketTimer.refresh(activity));
                assertDoesNotThrow(() -> LocketDisableHaptics.apply(activity));
                assertDoesNotThrow(() -> LocketFilmStyle.toggleCarousel(activity));
                assertDoesNotThrow(() -> LocketFilmStyle.applyPreviewTint(activity));
                assertDoesNotThrow(() -> LocketGridOverlay.apply(activity));
                assertDoesNotThrow(() -> LocketVolumeZoom.apply(activity));
                assertDoesNotThrow(() -> LocketBrightnessBoost.apply(activity));
                assertDoesNotThrow(() -> LocketKeepAwake.apply(activity));
                assertDoesNotThrow(() -> LocketHighRefreshRate.apply(activity));
                if (activity.isFinishing() || activity.isDestroyed()) {
                    assertDoesNotThrow(() -> LocketFlashlight.apply(activity));
                }
                assertDoesNotThrow(() -> LocketAccountPrivacy.invalidate(activity));
                assertDoesNotThrow(() -> LocketScreenshotPrivacy.apply(activity));
                assertDoesNotThrow(() -> LocketBiometricLock.apply(activity));
            }
        } finally {
            for (int i = 0; i < featureIds.length; i++) {
                if (savedFlags[i]) {
                    LocketSettings.markApplied(featureIds[i]);
                } else {
                    LocketSettings.unmarkApplied(featureIds[i]);
                }
            }
        }
    }

    @Test
    void noLocketClassDereferencesGetDecorViewDirectlyWithoutNullCheck() throws Exception {
        Path locketDir = Paths.get("src/main/java/me/toidicakhia/extension/locket");
        try (Stream<Path> walk = Files.walk(locketDir)) {
            List<Path> javaFiles = walk
                    .filter(p -> p.toString().endsWith(".java"))
                    .collect(Collectors.toList());
            assertFalse(javaFiles.isEmpty(), "Expected Locket Java sources under " + locketDir);
            for (Path file : javaFiles) {
                String src = new String(Files.readAllBytes(file), StandardCharsets.UTF_8)
                        .replace("\r\n", "\n");
                assertFalse(
                        src.contains(".getDecorView()."),
                        file.getFileName() + " must null-check getDecorView() instead of chaining .getDecorView().");
                assertFalse(
                        src.contains("(FrameLayout) activity.getWindow().getDecorView()"),
                        file.getFileName() + " must guard getWindow() != null and instanceof FrameLayout before casting decor view");
                assertFalse(
                        src.contains("(ViewGroup) activity.getWindow().getDecorView()"),
                        file.getFileName() + " must guard getWindow() != null and instanceof ViewGroup before casting decor view");
                assertFalse(
                        src.contains("activity.getApplication().register"),
                        file.getFileName() + " must null-check activity.getApplication() before registering callbacks");
            }
        }
        Path compactScalePath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/camera/LocketCompactPreviewScale.java");
        String compactSrc = new String(Files.readAllBytes(compactScalePath), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        assertTrue(
                compactSrc.contains("WeakReference<Activity> activityRef"),
                "LocketCompactPreviewScale must hold Activity via WeakReference instead of capturing it in Application ComponentCallbacks2");
        String onConfigBody = extractMethodBody(compactSrc, "public void onConfigurationChanged(");
        assertFalse(
                Pattern.compile("\\bapplyDensity\\s*\\(\\s*activity\\s*\\)").matcher(onConfigBody).find(),
                "LocketCompactPreviewScale ComponentCallbacks2 must resolve activityRef.get() instead of strongly capturing activity");
        assertTrue(
                Pattern.compile("\\bactivityRef\\.get\\s*\\(\\s*\\)").matcher(onConfigBody).find(),
                "LocketCompactPreviewScale onConfigurationChanged must resolve activityRef.get()");
    }

    @Test
    void handlePickerResultIgnoresForeignRequestCodesAndHandlesNullIntent() {
        assertFalse(LocketCoverRail.handlePickerResult(1234, Activity.RESULT_OK, null));
        assertTrue(LocketCoverRail.handlePickerResult(0xC0DE, Activity.RESULT_CANCELED, null));
        assertTrue(LocketCoverRail.handlePickerResult(0xC0DE, Activity.RESULT_OK, null));
    }

    @Test
    void nullInputsHandledSafelyInCoverRailAndCameraControls() {
        assertDoesNotThrow(() -> LocketCoverRail.captureDispatcher(null));
        assertDoesNotThrow(() -> LocketCameraControls.findPreviewHost(null));
    }

    private enum FakeGateState {
        ENABLED,
        DISABLED
    }

    @SuppressWarnings("unused")
    private static final class FakeBoxedGoldAccess {
        public String a = "a";
        public String b = "b";
        public String c = "c";
        public String d = "d";
        public Long e = 10_000L;
        public Long f = 10_000L;
    }

    @Test
    void recordVideoHandlesImmutableGateMapAndBoxedLongDurations() throws Exception {
        boolean prevApplied = LocketSettings.isApplied("recordVideo");
        Field prefsField = LocketPreferences.class.getDeclaredField("cachedPreferences");
        prefsField.setAccessible(true);
        Object prevPrefs = prefsField.get(null);
        try {
            prefsField.set(null, null);
            LocketSettings.markApplied("recordVideo");
            java.util.Map<String, FakeGateState> raw = new java.util.LinkedHashMap<>();
            raw.put("VIDEO", FakeGateState.DISABLED);
            raw.put("LONGER_VIDEO", FakeGateState.DISABLED);
            raw.put("OTHER", FakeGateState.DISABLED);
            java.util.Map<String, FakeGateState> immutable = java.util.Collections.unmodifiableMap(raw);

            Object result = LocketRecordVideo.enableVideoGates(immutable);
            assertTrue(result instanceof java.util.Map);
            @SuppressWarnings("unchecked")
            java.util.Map<String, FakeGateState> updated = (java.util.Map<String, FakeGateState>) result;
            assertTrue(updated.get("VIDEO") == FakeGateState.ENABLED);
            assertTrue(updated.get("LONGER_VIDEO") == FakeGateState.ENABLED);
            assertTrue(updated.get("OTHER") == FakeGateState.DISABLED);

            FakeBoxedGoldAccess boxed = new FakeBoxedGoldAccess();
            Object extended = LocketRecordVideo.extendDurations(boxed);
            assertTrue(extended == boxed, "Boxed Long fields must mutate in place");
            assertTrue(boxed.e != null && boxed.e > 10_000L);
            assertTrue(boxed.f != null && boxed.f > 10_000L);

            FakeBoxedGoldAccess nullBoxed = new FakeBoxedGoldAccess();
            nullBoxed.e = null;
            nullBoxed.f = null;
            Object extendedNull = LocketRecordVideo.extendDurations(nullBoxed);
            assertTrue(extendedNull == nullBoxed, "Null boxed Long fields must mutate in place");
            assertTrue(nullBoxed.e != null && nullBoxed.e > 10_000L);
            assertTrue(nullBoxed.f != null && nullBoxed.f > 10_000L);
        } finally {
            if (prevApplied) {
                LocketSettings.markApplied("recordVideo");
            } else {
                LocketSettings.unmarkApplied("recordVideo");
            }
            prefsField.set(null, prevPrefs);
        }
    }

    @Test
    void invokeShutterToggleStartReturnsFalseWithoutLockingWhenCallbackMissingOrFails()
            throws Exception {
        Field triggerField = LocketCoverRail.class.getDeclaredField("shutterTrigger");
        Field pickBField = LocketCoverRail.class.getDeclaredField("pickFunctionB");
        Field videoWantedField = LocketCoverRail.class.getDeclaredField("videoWanted");
        Field railRecordingField = LocketCoverRail.class.getDeclaredField("railRecording");
        Field activityRefField = LocketCoverRail.class.getDeclaredField("pickerActivityRef");
        Field cameraStateField = LocketCoverRail.class.getDeclaredField("cameraState");
        triggerField.setAccessible(true);
        pickBField.setAccessible(true);
        videoWantedField.setAccessible(true);
        railRecordingField.setAccessible(true);
        activityRefField.setAccessible(true);
        cameraStateField.setAccessible(true);

        Method toggleStart = LocketCoverRail.class.getDeclaredMethod("invokeShutterToggleStart");
        toggleStart.setAccessible(true);

        Object prevTrigger = triggerField.get(null);
        Object prevPickB = pickBField.get(null);
        boolean prevVideoWanted = videoWantedField.getBoolean(null);
        boolean prevRailRecording = railRecordingField.getBoolean(null);
        Object prevActivityRef = activityRefField.get(null);
        Object prevCameraState = cameraStateField.get(null);
        try {
            triggerField.set(null, new Object());
            pickBField.set(null, null);
            videoWantedField.setBoolean(null, false);
            railRecordingField.setBoolean(null, false);
            activityRefField.set(null, new java.lang.ref.WeakReference<Activity>(null));
            cameraStateField.set(null, null);

            assertFalse((Boolean) toggleStart.invoke(null),
                    "invokeShutterToggleStart must return false when pickFunctionB is null");
            assertFalse(railRecordingField.getBoolean(null),
                    "railRecording must not be locked when pickFunctionB is null");
            assertFalse(videoWantedField.getBoolean(null),
                    "videoWanted must not be set when pickFunctionB is null");

            // Non-null callback lacking a 1-arg invoke() fails synchronously when decor == null.
            pickBField.set(null, new Object());
            assertFalse((Boolean) toggleStart.invoke(null),
                    "invokeShutterToggleStart must return false when invokeFunction1 fails");
            assertFalse(railRecordingField.getBoolean(null),
                    "railRecording must roll back when invokeFunction1 fails");
            assertFalse(videoWantedField.getBoolean(null),
                    "videoWanted must roll back when invokeFunction1 fails");
        } finally {
            triggerField.set(null, prevTrigger);
            pickBField.set(null, prevPickB);
            videoWantedField.setBoolean(null, prevVideoWanted);
            railRecordingField.setBoolean(null, prevRailRecording);
            activityRefField.set(null, prevActivityRef);
            cameraStateField.set(null, prevCameraState);
        }
    }

    @Test
    void shutterCancelAnimatorsClearsRecordingAndListenersBeforeCancellingProgress() throws Exception {
        Path sourcePath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/camera/LocketCoverRail.java");
        String src = new String(Files.readAllBytes(sourcePath), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        String cancelBody = extractMethodBody(src, "void cancelAnimators()");
        int clearRecording = cancelBody.indexOf("recording = false;");
        int removeListeners = cancelBody.indexOf("progressAnimator.removeAllListeners();");
        int cancelProgress = cancelBody.indexOf("progressAnimator.cancel();");
        assertTrue(
                clearRecording >= 0 && removeListeners > clearRecording && cancelProgress > removeListeners,
                "cancelAnimators() must clear recording and remove listeners before cancelling progressAnimator");

        String installBody = extractMethodBody(src, "public static void install(Activity activity)");
        int newRailViews = installBody.indexOf("RailViews views = new RailViews(activity);");
        assertTrue(newRailViews >= 0, "Could not locate RailViews allocation in install()");
        String installHeader = installBody.substring(0, newRailViews);
        assertTrue(installHeader.contains("appliedPickedUri = null;"),
                "install() must reset appliedPickedUri for fresh RailViews");
        assertTrue(installHeader.contains("lastThumbnailId = 0L;"),
                "install() must reset lastThumbnailId for fresh RailViews");

        String pollBody = extractMethodBody(src, "private static void poll(");
        assertTrue(
                Pattern.compile("decor\\.isAttachedToWindow\\s*\\(\\s*\\)").matcher(pollBody).find(),
                "poll() must check decor.isAttachedToWindow() before rescheduling");
        assertTrue(
                Pattern.compile("else\\s*\\{[^}]*clearActivityRefs\\s*\\(\\s*activity\\s*,\\s*views\\s*\\)").matcher(pollBody).find(),
                "poll() must call clearActivityRefs(activity, views) in else branch when window detaches or activity ends");

        assertTrue(
                src.contains("private static final class PickedThumbnail"),
                "LocketCoverRail must pack picked thumbnail bitmap and URI into an immutable PickedThumbnail holder");
        assertTrue(
                Pattern.compile("private\\s+static\\s+volatile\\s+PickedThumbnail\\s+pickedThumbnail\\s*;").matcher(src).find(),
                "LocketCoverRail must hold PickedThumbnail in a single volatile field to prevent torn reads");
        assertFalse(
                src.contains("pickedThumbnailUri"),
                "LocketCoverRail must not keep a separate pickedThumbnailUri volatile field");

        String videoToggleBody = extractMethodBody(src, "private static boolean invokeShutterToggleStart(Runnable onDeferredStart)");
        assertTrue(
                videoToggleBody.contains("LocketTimer.interceptShutterAction"),
                "Cover-rail tap-to-record video start must route through LocketTimer.interceptShutterAction");
    }

    @Test
    void clearActivityRefsClearsAll18StaticRefsAndDeadFlashButtonIsRemoved() throws Exception {
        Path railPath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/camera/LocketCoverRail.java");
        String src = new String(Files.readAllBytes(railPath), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        String clearBody = extractMethodBody(src, "private static void clearActivityRefs(");
        String[] clearedFields = {
                "galleryFunctionA", "galleryFunctionB",
                "pickFunctionA", "pickFunctionB",
                "videoFunction2", "flipFunction", "captionsFunction",
                "sendSlot", "cameraState", "pickDispatcher",
                "previewFunctionA", "previewFunctionB", "previewFunctionC",
                "sendSy6", "s79Holder", "sendReactor", "sendFunctionW",
                "videoModeEffect"
        };
        for (String field : clearedFields) {
            assertTrue(
                    Pattern.compile("\\b" + field + "\\s*=\\s*null\\s*;").matcher(clearBody).find(),
                    "clearActivityRefs must null out static field: " + field);
        }
        assertFalse(
                src.contains("flashButton"),
                "Dead flashButton code must be removed from LocketCoverRail");
        assertTrue(
                src.contains("public static void onCoverLayoutChanged(Activity"),
                "LocketCoverRail must expose onCoverLayoutChanged(Activity) for mid-session fold/unfold");

        Path scalePath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/camera/LocketCompactPreviewScale.java");
        String scaleSrc = new String(Files.readAllBytes(scalePath), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        assertTrue(
                scaleSrc.contains("LocketCoverRail.onCoverLayoutChanged("),
                "LocketCompactPreviewScale must notify LocketCoverRail.onCoverLayoutChanged on fold/unfold");
    }

    /** Mirrors stock {@code hn}: mode byte in {@code a}, ActivityResultCallback method {@code e}. */
    public static final class FakePickDispatcher {
        public final byte a = 6;
        Object received;

        public void e(Object uri) {
            received = uri;
        }
    }

    @Test
    void railPickIsDeliveredThroughTheStockResultCallback() {
        FakePickDispatcher dispatcher = new FakePickDispatcher();
        Object uri = new Object();
        assertTrue(LocketCoverRail.dispatchPick(dispatcher, uri));
        org.junit.jupiter.api.Assertions.assertSame(uri, dispatcher.received);
        assertFalse(LocketCoverRail.dispatchPick(null, uri));
        assertFalse(LocketCoverRail.dispatchPick(new Object(), uri));
    }

    @Test
    void reviewStateReadsPhotoAndVideoReviewButNotFastCapture() {
        assertTrue(LocketCoverRail.isReviewOpen(new FakeCaptureUi(true, false, false)));
        assertTrue(LocketCoverRail.isReviewOpen(new FakeCaptureUi(false, false, true)));
        assertFalse(LocketCoverRail.isReviewOpen(new FakeCaptureUi(false, true, false)));
        assertFalse(LocketCoverRail.isReviewOpen(null));
    }

    public static final class FakeCaptureUi {
        public final boolean a;
        public final boolean g;
        public final boolean n;

        FakeCaptureUi(boolean review, boolean fastPhotoCapture, boolean videoReview) {
            this.a = review;
            this.g = fastPhotoCapture;
            this.n = videoReview;
        }
    }
}
