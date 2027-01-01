package me.toidicakhia.extension.locket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectProxy;

class LocketAvatarUrlTest {

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        resetSettingsState(prefs);
        LocketAvatarHook.resetForTest();
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketAvatarHook.resetForTest();
        resetSettingsState(null);
    }

    @Test
    void acceptsValidHttpsAllowlistedAvatarUrls() {
        String firebase = "https://firebasestorage.googleapis.com/v0/b/locket-img/o/users%2Fabc%2Favatar.jpg?alt=media";
        String gcs = "https://storage.googleapis.com/locket-prod/avatars/123.jpg";
        String googleUser = "https://lh3.googleusercontent.com/a/ACg8ocK12345=s512-c";
        String locketCdn = "https://cdn.locketcamera.com/avatars/user42.webp";
        String locketCam = "https://media.locket.cam/profile/u1.png";
        String locketApp = "https://img.locket.app/u/avatar.jpg";
        String cloudfront = "https://d123abc.cloudfront.net/avatars/u1.jpg";

        assertEquals(firebase, LocketAvatarDialog.sanitizeAvatarUrl(firebase));
        assertEquals(gcs, LocketAvatarDialog.sanitizeAvatarUrl(gcs));
        assertEquals(googleUser, LocketAvatarDialog.sanitizeAvatarUrl(googleUser));
        assertEquals(locketCdn, LocketAvatarDialog.sanitizeAvatarUrl(locketCdn));
        assertEquals(locketCam, LocketAvatarDialog.sanitizeAvatarUrl(locketCam));
        assertEquals(locketApp, LocketAvatarDialog.sanitizeAvatarUrl(locketApp));
        assertEquals(cloudfront, LocketAvatarDialog.sanitizeAvatarUrl(cloudfront));

        // Trims surrounding whitespace and handles uppercase host.
        assertEquals(
                "https://CDN.LOCKETCAMERA.COM/avatars/u1.jpg",
                LocketAvatarDialog.sanitizeAvatarUrl("  https://CDN.LOCKETCAMERA.COM/avatars/u1.jpg  ")
        );
    }

    @Test
    void rejectsNonHttpsAndUntrustedOrPrivateUrls() {
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl(null));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl(""));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("   "));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("http://firebasestorage.googleapis.com/v0/b/locket-img/o/a.jpg"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("file:///etc/passwd"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("content://media/external/images/media/1"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("https://evil.example.com/a.jpg"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("https://127.0.0.1/a.jpg"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("https://firebasestorage.googleapis.com.evil.com/a.jpg"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("https://notlocketcamera.com/a.jpg"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("https://attacker@firebasestorage.googleapis.com/a.jpg"));
        assertNull(LocketAvatarDialog.sanitizeAvatarUrl("https://[invalid-uri"));
    }

    @Test
    void wrapAvatarModifierReturnsOriginalUnchangedWhenInactiveOrInvalid() {
        Object original = new Object();
        AtomicInteger chainCalls = new AtomicInteger();
        LocketAvatarHook.setModifierChainerForTest((modifier, url) -> {
            chainCalls.incrementAndGet();
            return new Object();
        });

        String validUrl = "https://firebasestorage.googleapis.com/v0/b/locket-img/o/avatar.jpg";

        // Patch not yet marked applied -> inactive.
        assertFalse(LocketSettings.FULL_RES_AVATAR.isActive());
        assertSame(original, LocketAvatarHook.wrapAvatarModifier(validUrl, original));
        assertEquals(0, chainCalls.get());

        // Mark applied, then disable toggle -> still inactive.
        LocketSettings.markFullResAvatarPatchApplied();
        prefs.edit().putBoolean(LocketSettings.FULL_RES_AVATAR.key(), false).apply();
        assertFalse(LocketSettings.FULL_RES_AVATAR.isActive());
        assertSame(original, LocketAvatarHook.wrapAvatarModifier(validUrl, original));
        assertEquals(0, chainCalls.get());

        // Re-enable toggle, pause globally -> still inactive.
        prefs.edit()
                .putBoolean(LocketSettings.FULL_RES_AVATAR.key(), true)
                .putBoolean(LocketSettings.PAUSED.key(), true)
                .apply();
        assertFalse(LocketSettings.FULL_RES_AVATAR.isActive());
        assertSame(original, LocketAvatarHook.wrapAvatarModifier(validUrl, original));
        assertEquals(0, chainCalls.get());

        // Unpause -> active, but invalid URL or null modifier must stay unchanged.
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), false).apply();
        assertTrue(LocketSettings.FULL_RES_AVATAR.isActive());
        assertNull(LocketAvatarHook.wrapAvatarModifier(validUrl, null));
        assertSame(original, LocketAvatarHook.wrapAvatarModifier("https://evil.example.com/a.jpg", original));
        assertSame(original, LocketAvatarHook.wrapAvatarModifier(null, original));
        assertEquals(0, chainCalls.get());

        // Valid URL + active + non-null modifier -> wraps.
        Object wrapped = LocketAvatarHook.wrapAvatarModifier(validUrl, original);
        assertNotSame(original, wrapped);
        assertEquals(1, chainCalls.get());
    }

    @Test
    void wrapTaggedImageModifierOnlyWrapsAvatarTags() {
        LocketSettings.markFullResAvatarPatchApplied();
        assertTrue(LocketSettings.FULL_RES_AVATAR.isActive());

        Object original = new Object();
        Object wrappedSentinel = new Object();
        AtomicReference<String> capturedUrl = new AtomicReference<>();
        AtomicInteger chainCalls = new AtomicInteger();
        LocketAvatarHook.setModifierChainerForTest((modifier, url) -> {
            chainCalls.incrementAndGet();
            capturedUrl.set(url);
            return wrappedSentinel;
        });

        String validUrl = "https://cdn.locketcamera.com/avatars/group1.jpg";

        assertSame(original, LocketAvatarHook.wrapTaggedImageModifier(validUrl, "moment-photo", original));
        assertSame(original, LocketAvatarHook.wrapTaggedImageModifier(validUrl, null, original));
        assertSame(original, LocketAvatarHook.wrapTaggedImageModifier(validUrl, "", original));
        assertEquals(0, chainCalls.get());

        assertSame(wrappedSentinel, LocketAvatarHook.wrapTaggedImageModifier(validUrl, "group-avatar-upload", original));
        assertEquals(1, chainCalls.get());
        assertEquals(validUrl, capturedUrl.get());

        assertSame(wrappedSentinel, LocketAvatarHook.wrapTaggedImageModifier(validUrl, "group-byline-avatar", original));
        assertEquals(2, chainCalls.get());

        assertSame(wrappedSentinel, LocketAvatarHook.wrapTaggedImageModifier(validUrl, "PROFILE_AVATAR", original));
        assertEquals(3, chainCalls.get());
    }

    @Test
    void invokeUnwrappedPropagatesTargetCancellationThroughProxy() throws Exception {
        CancellationException expected = new CancellationException("detached");
        Runnable throwingTarget = () -> {
            throw expected;
        };
        ReflectMethod runMethod = Reflect.method(Runnable.class, "run");

        Runnable proxy = ReflectProxy.newProxy(
                Runnable.class.getClassLoader(),
                Runnable.class,
                (p, m, args) -> LocketAvatarHook.invokeUnwrapped(runMethod, throwingTarget)
        );

        CancellationException actual = assertThrows(CancellationException.class, proxy::run);
        assertSame(expected, actual);
    }

    @Test
    void resolveSaveMimeTypePrefersDecodedBoundsOverGenericHttpContentType() {
        assertEquals("image/png",
                LocketAvatarDialog.resolveSaveMimeType("image/png", "application/octet-stream"));
        assertEquals("image/webp",
                LocketAvatarDialog.resolveSaveMimeType("image/webp", "application/octet-stream"));
        assertEquals("image/jpeg",
                LocketAvatarDialog.resolveSaveMimeType("image/jpeg", "image/png"));
        assertEquals("image/png",
                LocketAvatarDialog.resolveSaveMimeType(null, "image/png; charset=utf-8"));
        assertEquals("image/webp",
                LocketAvatarDialog.resolveSaveMimeType("", "image/webp"));
        assertEquals("image/jpeg",
                LocketAvatarDialog.resolveSaveMimeType(null, "application/octet-stream"));
        assertEquals("image/jpeg",
                LocketAvatarDialog.resolveSaveMimeType(null, null));

        assertEquals(".png", LocketAvatarDialog.extensionForMimeType("image/png"));
        assertEquals(".webp", LocketAvatarDialog.extensionForMimeType("image/webp"));
        assertEquals(".jpg", LocketAvatarDialog.extensionForMimeType("image/jpeg"));
        assertEquals(".jpg", LocketAvatarDialog.extensionForMimeType(null));
    }

    @Test
    void unwrapTargetExceptionUnwrapsInvocationTargetException() {
        CancellationException root = new CancellationException("cancelled");
        Throwable wrapped = Reflect.constructor(
                Reflect.loadClass("java.lang.reflect.InvocationTargetException"),
                Throwable.class).newInstance(root);
        assertSame(root, LocketAvatarHook.unwrapTargetException(wrapped));
        assertSame(root, LocketAvatarHook.unwrapTargetException(root));
    }

    @Test
    void avatarHookDelegatesCoroutineContextAndResumesCompletionOnFailure() throws Exception {
        Path hookPath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/ui/LocketAvatarHook.java");
        String src = new String(Files.readAllBytes(hookPath), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        assertTrue(
                src.contains("continuationGetContext = Reflect.method(continuationIface, \"getContext\")"),
                "ComposeBridge must resolve Continuation.getContext()");
        assertTrue(
                src.contains("bridge.continuationGetContext.invoke(completionCont)"),
                "PointerEventLoop.getContext() must delegate to completionCont.getContext()");
        assertTrue(
                src.contains("createCoroutineFailure(bridge.loader, cause)"),
                "PointerEventLoop.onResume catch block must build kotlin.Result.Failure");
    }

    @Test
    void coroutineFailureFallsBackToTheObfuscatedResultFailure() throws Exception {
        IllegalStateException error = new IllegalStateException("boom");
        // Stock 2.6.2 has no kotlin.ResultKt / kotlin.Result$Failure, only the renamed class.
        ClassLoader stockLike = new ClassLoader(getClass().getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.startsWith("kotlin.Result")) {
                    throw new ClassNotFoundException(name);
                }
                return super.loadClass(name, resolve);
            }
        };
        Object failure = LocketAvatarHook.createCoroutineFailure(stockLike, error);
        assertEquals("h2d", failure == null ? null : failure.getClass().getName());
        assertSame(error, Reflect.field(failure.getClass(), "a").get(failure));
    }

    @Test
    void avatarDialogDisconnectsOnResponseCodeFailureAndUsesDecodedMime() throws Exception {
        Path dialogPath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/ui/LocketAvatarDialog.java");
        String src = new String(Files.readAllBytes(dialogPath), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");
        assertTrue(
                src.contains("status = conn.getResponseCode();")
                        && src.contains("conn.disconnect();\n                throw ex;"),
                "openValidatedConnection() must disconnect HttpURLConnection if getResponseCode() throws");
        assertTrue(
                src.contains("resolveSaveMimeType(bounds.outMimeType, contentType)"),
                "startFetch() must prefer decoded bounds.outMimeType over generic HTTP Content-Type");
        assertTrue(
                src.contains(
                        "LocketBottomSheetChrome.configureWindow(getWindow(), backdropView, cardContainer, dp(24), dp(20), false, true)"),
                "LocketAvatarDialog must pass applyLegacy=true for API 28-29 inset support");
        assertTrue(
                src.contains("LocketUiKit.setHeadingRole(title)"),
                "LocketAvatarDialog title must have accessibility heading role");
        assertTrue(
                src.contains("backdrop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO)"),
                "Backdrop scrim must not be TalkBack-focusable");
        assertTrue(
                src.contains("LocketStrings.t(\"locket.retry\")") && src.contains("this::retryFetch"),
                "LocketAvatarDialog must expose a localized Retry CTA on load error");
        assertTrue(
                src.contains("final int previewBoxPx = resolvePreviewTargetPx();"),
                "previewBox size must be captured on UI thread before spawning background worker");
        assertTrue(
                src.contains("LocketUiKit.shouldShowClipboardToast()"),
                "Clipboard toast must be gated on API < 33");
        assertTrue(
                src.contains("LocketStrings.t(\"locket.saving\")"),
                "Save button must show localized Saving... state while writing");
    }

    @Test
    void avatarDialogFormatsPlainLanguageHttpErrors() {
        assertEquals("This profile picture is no longer available.",
                LocketAvatarDialog.formatHttpError(404));
        assertEquals("Couldn't access this profile picture.",
                LocketAvatarDialog.formatHttpError(403));
        assertEquals("Image server is temporarily unavailable. Try again.",
                LocketAvatarDialog.formatHttpError(503));
        assertFalse(LocketAvatarDialog.formatHttpError(500).contains("HTTP 500"));
    }

    @Test
    void avatarHookTracksLastSeenSanitizedUrlForAccessibilityFallback() {
        LocketSettings.markFullResAvatarPatchApplied();
        Object original = new Object();
        LocketAvatarHook.setModifierChainerForTest((modifier, url) -> new Object());

        assertNull(LocketAvatarHook.getLastSeenAvatarUrl());
        LocketAvatarHook.wrapAvatarModifier("https://evil.example.com/a.jpg", original);
        assertNull(LocketAvatarHook.getLastSeenAvatarUrl());

        String valid = "https://cdn.locketcamera.com/avatars/a11y.jpg";
        LocketAvatarHook.wrapAvatarModifier(valid, original);
        assertEquals(valid, LocketAvatarHook.getLastSeenAvatarUrl());

        LocketAvatarHook.clearLastSeenAvatarUrl();
        assertNull(LocketAvatarHook.getLastSeenAvatarUrl());

        LocketAvatarHook.wrapAvatarModifier(valid, original);
        assertEquals(valid, LocketAvatarHook.getLastSeenAvatarUrl());

        LocketAvatarHook.resetForTest();
        assertNull(LocketAvatarHook.getLastSeenAvatarUrl());
    }

    private static void resetSettingsState(SharedPreferences prefs) throws Exception {
        ReflectField appContext = Reflect.declaredField(LocketPreferences.class, "appContext");
        appContext.set(null, null);

        ReflectField cachedPreferences = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        cachedPreferences.set(null, prefs);

        LocketSettings.unmarkApplied("fullResAvatar");
    }
}
