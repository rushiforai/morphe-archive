package me.toidicakhia.extension.locket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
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

import me.toidicakhia.extension.locket.LocketSettings;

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
        assertFalse(LocketSettings.isFullResAvatarActive());
        assertSame(original, LocketAvatarHook.wrapAvatarModifier(validUrl, original));
        assertEquals(0, chainCalls.get());

        // Mark applied, then disable toggle -> still inactive.
        LocketSettings.markFullResAvatarPatchApplied();
        prefs.edit().putBoolean(LocketSettings.KEY_FULL_RES_AVATAR, false).apply();
        assertFalse(LocketSettings.isFullResAvatarActive());
        assertSame(original, LocketAvatarHook.wrapAvatarModifier(validUrl, original));
        assertEquals(0, chainCalls.get());

        // Re-enable toggle, pause globally -> still inactive.
        prefs.edit()
                .putBoolean(LocketSettings.KEY_FULL_RES_AVATAR, true)
                .putBoolean(LocketSettings.KEY_PAUSED, true)
                .apply();
        assertFalse(LocketSettings.isFullResAvatarActive());
        assertSame(original, LocketAvatarHook.wrapAvatarModifier(validUrl, original));
        assertEquals(0, chainCalls.get());

        // Unpause -> active, but invalid URL or null modifier must stay unchanged.
        prefs.edit().putBoolean(LocketSettings.KEY_PAUSED, false).apply();
        assertTrue(LocketSettings.isFullResAvatarActive());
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
        assertTrue(LocketSettings.isFullResAvatarActive());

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
        Method runMethod = Runnable.class.getMethod("run");

        Runnable proxy = (Runnable) Proxy.newProxyInstance(
                Runnable.class.getClassLoader(),
                new Class<?>[]{Runnable.class},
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
        InvocationTargetException wrapped = new InvocationTargetException(root);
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
                src.contains("continuationGetContext = continuationIface.getMethod(\"getContext\")"),
                "ComposeBridge must resolve Continuation.getContext()");
        assertTrue(
                src.contains("bridge.continuationGetContext.invoke(completionCont)"),
                "PointerEventLoop.getContext() must delegate to completionCont.getContext()");
        assertTrue(
                src.contains("createCoroutineFailure(bridge.loader, cause)"),
                "PointerEventLoop.onResume catch block must build kotlin.Result.Failure");
        assertTrue(
                src.contains("Class.forName(\"kotlin.ResultKt\"")
                        && src.contains("Class.forName(\"kotlin.Result$Failure\""),
                "createCoroutineFailure must support ResultKt.createFailure and Result$Failure ctor");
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
    }

    private static void resetSettingsState(SharedPreferences prefs) throws Exception {
        Field appContext = LocketSettings.class.getDeclaredField("appContext");
        appContext.setAccessible(true);
        appContext.set(null, null);

        Field cachedPreferences = LocketSettings.class.getDeclaredField("cachedPreferences");
        cachedPreferences.setAccessible(true);
        cachedPreferences.set(null, prefs);

        Field applied = LocketSettings.class.getDeclaredField("fullResAvatarPatchApplied");
        applied.setAccessible(true);
        applied.setBoolean(null, false);
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override
        public Map<String, ?> getAll() {
            return new HashMap<>(data);
        }

        @Override
        public String getString(String key, String defValue) {
            Object v = data.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = data.get(key);
            return v instanceof Set ? new HashSet<>((Set<String>) v) : defValues;
        }

        @Override
        public int getInt(String key, int defValue) {
            Object v = data.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public long getLong(String key, long defValue) {
            Object v = data.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public float getFloat(String key, float defValue) {
            Object v = data.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        public boolean getBoolean(String key, boolean defValue) {
            Object v = data.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public boolean contains(String key) {
            return data.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                private final Set<String> removed = new HashSet<>();
                private boolean clear;

                @Override
                public Editor putString(String key, String value) {
                    staged.put(key, value);
                    return this;
                }

                @Override
                public Editor putStringSet(String key, Set<String> values) {
                    staged.put(key, values == null ? null : new HashSet<>(values));
                    return this;
                }

                @Override
                public Editor putInt(String key, int value) {
                    staged.put(key, value);
                    return this;
                }

                @Override
                public Editor putLong(String key, long value) {
                    staged.put(key, value);
                    return this;
                }

                @Override
                public Editor putFloat(String key, float value) {
                    staged.put(key, value);
                    return this;
                }

                @Override
                public Editor putBoolean(String key, boolean value) {
                    staged.put(key, value);
                    return this;
                }

                @Override
                public Editor remove(String key) {
                    removed.add(key);
                    return this;
                }

                @Override
                public Editor clear() {
                    clear = true;
                    return this;
                }

                @Override
                public boolean commit() {
                    apply();
                    return true;
                }

                @Override
                public void apply() {
                    if (clear) {
                        data.clear();
                    }
                    for (String key : removed) {
                        data.remove(key);
                    }
                    for (Map.Entry<String, Object> entry : staged.entrySet()) {
                        if (entry.getValue() == null) {
                            data.remove(entry.getKey());
                        } else {
                            data.put(entry.getKey(), entry.getValue());
                        }
                    }
                }
            };
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
        }
    }
}
