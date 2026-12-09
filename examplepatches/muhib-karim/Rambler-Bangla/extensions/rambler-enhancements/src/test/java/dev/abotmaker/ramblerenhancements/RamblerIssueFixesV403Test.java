package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.app.Application;
import android.content.Context;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * End-to-end regression tests for v40.3.0 fixes (GitHub issues #121 and #122):
 * <ul>
 *   <li>#121: Rate-limit-proof GitHub auto-updater (ETag 304 cache + zero-API-quota
 *       {@code github.com/releases/latest} + {@code SHA256SUMS.txt} fallback + clear 403 copy).</li>
 *   <li>#122.1: Ridmik-style horizontal Spacebar swipe to cycle keyboard languages.</li>
 *   <li>#122.2: Rambler custom instructions credential-storage fallback mirror &amp; unconditional
 *       Bundle injection.</li>
 *   <li>#122.3: Low-latency Bluetooth earbuds audio routing (0ms Phone Mic + Fast Earbuds Keep-Warm
 *       SCO + 800ms timeout + keyboard-close flush).</li>
 * </ul>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerIssueFixesV403Test {

    private static final String SAMPLE_SHA_APK =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final String SAMPLE_SHA_MPP =
            "fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210";

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit();
        RamblerAutoUpdater.setHttpClientForTesting(null);
        RamblerRowSwipeRuntime.resetForTesting();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
        RamblerBluetoothAudioRuntime.resetForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerMuseStatsBridge.setBackendForTesting(null);
        RamblerFlagRuntime.resetForTesting();
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);

        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = true;
        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
    }

    @After
    public void tearDown() {
        RamblerAutoUpdater.setHttpClientForTesting(null);
        RamblerRowSwipeRuntime.resetForTesting();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
        RamblerBluetoothAudioRuntime.resetForTesting();
        RamblerCustomInstructionRules.clearForTesting();
        RamblerMuseStatsBridge.setBackendForTesting(null);
        RamblerFlagRuntime.resetForTesting();
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
    }

    // -------------------------------------------------------------------------
    // Issue #121: Rate-limit-proof GitHub auto-updater (HTTP 403 fallback + ETag 304)
    // -------------------------------------------------------------------------

    @Test
    public void updaterFallsBackToWebReleasesAndSha256SumsOnApi403AndRespectsCooldown() throws Exception {
        final AtomicInteger apiCalls = new AtomicInteger(0);
        final AtomicInteger redirectCalls = new AtomicInteger(0);
        final long nowMs = 1_800_000_000_000L;
        final long resetEpochSec = (nowMs / 1000L) + 1200L; // +20 minutes

        RamblerAutoUpdater.setHttpClientForTesting(new RamblerAutoUpdater.UpdateHttpClient() {
            @Override
            public RamblerAutoUpdater.HttpResult fetchReleaseApi(String url, String ifNoneMatch) {
                apiCalls.incrementAndGet();
                return new RamblerAutoUpdater.HttpResult(
                        403, "", "", "", "0", String.valueOf(resetEpochSec));
            }

            @Override
            public RamblerAutoUpdater.HttpResult fetchLatestRedirect(String url) {
                redirectCalls.incrementAndGet();
                assertEquals(RamblerAutoUpdater.LATEST_WEB_RELEASE_URL, url);
                return new RamblerAutoUpdater.HttpResult(
                        302,
                        "",
                        "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.11.0",
                        "",
                        "",
                        "");
            }

            @Override
            public String fetchText(String url, String accept) {
                assertEquals(
                        "https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.11.0/SHA256SUMS.txt",
                        url);
                return SAMPLE_SHA_MPP + "  patches-40.11.0.mpp\n"
                        + SAMPLE_SHA_APK + "  RamblerBangla-v40.11.0-gboard-18.5.4-arm64-v8a.apk\n";
            }

            @Override
            public long fetchContentLength(String url) {
                assertEquals(
                        "https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.11.0/RamblerBangla-v40.11.0-gboard-18.5.4-arm64-v8a.apk",
                        url);
                return 92_345_678L;
            }
        });

        RamblerAutoUpdater.ReleaseInfo first =
                RamblerAutoUpdater.fetchLatestReleaseInfo(app, nowMs);
        assertNotNull(first);
        assertEquals("v40.11.0", first.tagName);
        assertEquals("40.11.0", first.version);
        assertEquals("RamblerBangla-v40.11.0-gboard-18.5.4-arm64-v8a.apk", first.apkName);
        assertTrue(first.hasDirectApk());
        assertEquals(92_345_678L, first.apkSizeBytes);
        assertEquals(
                "https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.11.0/SHA256SUMS.txt",
                first.sha256SumsUrl);
        assertEquals(1, apiCalls.get());
        assertEquals(1, redirectCalls.get());

        // Second check 2 minutes later skips api.github.com completely during cooldown.
        RamblerAutoUpdater.ReleaseInfo second =
                RamblerAutoUpdater.fetchLatestReleaseInfo(app, nowMs + 120_000L);
        assertNotNull(second);
        assertEquals("v40.11.0", second.tagName);
        assertEquals("Should skip rate-limited API during cooldown", 1, apiCalls.get());
        assertEquals(2, redirectCalls.get());
    }

    @Test
    public void updaterUsesCachedReleaseJsonOnApi304NotModified() throws Exception {
        final String sampleJson = "{"
                + "\"tag_name\":\"v40.8.0\","
                + "\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.8.0\","
                + "\"body\":\"Changelog preview\","
                + "\"assets\":["
                + "{\"name\":\"RamblerBangla-v40.8.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":91000000,"
                + "\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.8.0/RamblerBangla-v40.8.0-gboard-18.5.4-arm64-v8a.apk\"},"
                + "{\"name\":\"SHA256SUMS.txt\",\"size\":200,"
                + "\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.8.0/SHA256SUMS.txt\"}"
                + "]}";
        final AtomicInteger apiCalls = new AtomicInteger(0);
        final AtomicInteger fallbackCalls = new AtomicInteger(0);
        final String[] lastIfNoneMatch = new String[1];

        RamblerAutoUpdater.setHttpClientForTesting(new RamblerAutoUpdater.UpdateHttpClient() {
            @Override
            public RamblerAutoUpdater.HttpResult fetchReleaseApi(String url, String ifNoneMatch) {
                lastIfNoneMatch[0] = ifNoneMatch;
                if (apiCalls.incrementAndGet() == 1) {
                    return new RamblerAutoUpdater.HttpResult(
                            200, sampleJson, "", "W/\"etag-v408\"", "59", "");
                }
                return new RamblerAutoUpdater.HttpResult(
                        304, "", "", "W/\"etag-v408\"", "59", "");
            }

            @Override
            public RamblerAutoUpdater.HttpResult fetchLatestRedirect(String url) {
                fallbackCalls.incrementAndGet();
                return new RamblerAutoUpdater.HttpResult(500, "", "", "", "", "");
            }

            @Override
            public String fetchText(String url, String accept) {
                fallbackCalls.incrementAndGet();
                return "";
            }

            @Override
            public long fetchContentLength(String url) {
                return -1L;
            }
        });

        RamblerAutoUpdater.ReleaseInfo first =
                RamblerAutoUpdater.fetchLatestReleaseInfo(app, 1_800_000_000_000L);
        assertEquals("v40.8.0", first.tagName);
        assertNull(lastIfNoneMatch[0]);

        RamblerAutoUpdater.ReleaseInfo second =
                RamblerAutoUpdater.fetchLatestReleaseInfo(app, 1_800_000_060_000L);
        assertEquals("v40.8.0", second.tagName);
        assertEquals("W/\"etag-v408\"", lastIfNoneMatch[0]);
        assertEquals(0, fallbackCalls.get());
    }

    @Test
    public void updaterRejectsUntrustedRedirectAndMaliciousSha256FilenamesAndGivesClear403Error() {
        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(
                "https://evil.example/muhib-karim/Rambler-Bangla/releases/tag/v99.0.0"));
        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(
                "https://github.com/other/repo/releases/tag/v99.0.0"));
        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(
                "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40..0"));
        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(
                "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0?x=1"));
        assertEquals(
                "v40.3.0",
                RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(
                        "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0"));

        assertNull(RamblerAutoUpdater.parsePrimaryApkNameFromSha256Sums(
                SAMPLE_SHA_APK + "  ../evil.apk\n"));
        assertNull(RamblerAutoUpdater.parsePrimaryApkNameFromSha256Sums(
                "not-a-valid-sha  RamblerBangla-v40.3.0.apk\n"));
        assertEquals(
                "RamblerBangla-v40.3.0-gboard-18.5.4-arm64-v8a.apk",
                RamblerAutoUpdater.parsePrimaryApkNameFromSha256Sums(
                        SAMPLE_SHA_MPP + "  patches-40.3.0.mpp\n"
                                + SAMPLE_SHA_APK + "  *RamblerBangla-v40.3.0-gboard-18.5.4-arm64-v8a.apk\n"));

        RamblerAutoUpdater.setHttpClientForTesting(new RamblerAutoUpdater.UpdateHttpClient() {
            @Override
            public RamblerAutoUpdater.HttpResult fetchReleaseApi(String url, String ifNoneMatch) {
                return new RamblerAutoUpdater.HttpResult(403, "", "", "", "0", "");
            }

            @Override
            public RamblerAutoUpdater.HttpResult fetchLatestRedirect(String url) throws IOException {
                throw new IOException("Offline");
            }

            @Override
            public String fetchText(String url, String accept) throws IOException {
                throw new IOException("Offline");
            }

            @Override
            public long fetchContentLength(String url) {
                return -1L;
            }
        });
        try {
            RamblerAutoUpdater.fetchLatestReleaseInfo(app, 1_800_000_000_000L);
            fail("Expected IOException when both API and fallback fail");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("rate-limited"));
            assertTrue(expected.getMessage().contains("HTTP 403"));
        }
    }

    // -------------------------------------------------------------------------
    // Issue #122.1: Ridmik-style Spacebar Swipe to Switch Language
    // -------------------------------------------------------------------------

    @Test
    public void ridmikSpacebarSwipeCyclesLanguagesBothWaysAndPreservesTapAndLongPress() {
        FakeLanguageBackend langBackend = new FakeLanguageBackend();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);

        // Even with Row 2/3 Undo OFF, enabling Spacebar swipe language must work independently.
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, false);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(
                app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_RIGHT_NEXT);

        FrameLayout keyboard = new FrameLayout(app);
        View spacebar = new View(app);
        int spaceId = 0x7f0b4031;
        spacebar.setId(spaceId);
        RamblerRowSwipeRuntime.seedKeyNameForTesting(spaceId, "key_pos_space");
        keyboard.addView(spacebar);
        keyboard.layout(0, 0, 900, 540);
        spacebar.layout(150, 400, 750, 520);

        // 1. Swipe right on Spacebar -> EN -> বাংলা
        assertEquals("en-US", langBackend.getActiveLanguage(app).languageTag);
        assertTrue(dispatchHorizontalSwipe(keyboard, 300f, 460f, 360f, 460f, 1000L, 45L));
        assertEquals("bn-BD", langBackend.getActiveLanguage(app).languageTag);
        assertEquals(1, GboardRamblerScriptFix.currentLayout3());

        // 2. Swipe right again -> বাংলা -> abc→বাং (Mixed)
        assertTrue(dispatchHorizontalSwipe(keyboard, 300f, 460f, 360f, 460f, 2000L, 45L));
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag);
        assertEquals(2, GboardRamblerScriptFix.currentLayout3());

        // 3. Swipe left -> back to বাংলা
        assertTrue(dispatchHorizontalSwipe(keyboard, 450f, 460f, 390f, 460f, 3000L, 45L));
        assertEquals("bn-BD", langBackend.getActiveLanguage(app).languageTag);

        // 4. Reverse direction setting: left -> Next (bn-XU)
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(
                app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT);
        assertTrue(dispatchHorizontalSwipe(keyboard, 450f, 460f, 390f, 460f, 4000L, 45L));
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag);

        // 5. Normal tap passes through without switching language
        MotionEvent down = MotionEvent.obtain(5000L, 5000L, MotionEvent.ACTION_DOWN, 400f, 460f, 0);
        MotionEvent up = MotionEvent.obtain(5000L, 5040L, MotionEvent.ACTION_UP, 402f, 461f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(keyboard, down));
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(keyboard, up));
        down.recycle();
        up.recycle();
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag);

        // 6. Long-press (stationary past 320ms) then slight slide disqualifies swipe -> Rambler long-press preserved
        MotionEvent lpDown = MotionEvent.obtain(6000L, 6000L, MotionEvent.ACTION_DOWN, 400f, 460f, 0);
        MotionEvent lpHold = MotionEvent.obtain(6000L, 6350L, MotionEvent.ACTION_MOVE, 402f, 460f, 0);
        MotionEvent lpMove = MotionEvent.obtain(6000L, 6380L, MotionEvent.ACTION_MOVE, 470f, 460f, 0);
        MotionEvent lpUp = MotionEvent.obtain(6000L, 6400L, MotionEvent.ACTION_UP, 470f, 460f, 0);
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(keyboard, lpDown));
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(keyboard, lpHold));
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(keyboard, lpMove));
        assertFalse(RamblerRowSwipeRuntime.onKeyboardTouchEvent(keyboard, lpUp));
        lpDown.recycle();
        lpHold.recycle();
        lpMove.recycle();
        lpUp.recycle();
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag);

        // 7. Turning feature OFF leaves Spacebar swipes completely untouched
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(app, false);
        assertFalse(dispatchHorizontalSwipe(keyboard, 300f, 460f, 370f, 460f, 7000L, 45L));
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag);
    }

    // -------------------------------------------------------------------------
    // Issue #122.2: Rambler Custom Instructions Fallback & Unconditional Injection
    // -------------------------------------------------------------------------

    @Test
    public void customInstructionsMirrorPersistsAndInjectsUnconditionallyOnEnglishKeyboard() {
        // Without Gboard's reflected qvt prefs on classpath, credential-storage fallback still saves & reads.
        assertTrue(RamblerMuseStatsBridge.writeCustomInstruction(
                app, "Keep sentences concise and direct."));
        assertEquals(
                "Keep sentences concise and direct.",
                RamblerMuseStatsBridge.readCustomInstruction(app));

        // Even on English keyboard with zero per-app rules, Bundle receives <custom_instruction>.
        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        Bundle bundle = new Bundle();
        RamblerCustomInstructionRules.applyToBundle(bundle, app, "com.whatsapp");
        ArrayList<String> prefs = bundle.getStringArrayList("user_preferences");
        assertNotNull(prefs);
        assertEquals(1, prefs.size());
        assertTrue(prefs.get(0).contains("<custom_instruction>"));
        assertTrue(prefs.get(0).contains("Keep sentences concise and direct."));

        // Clearing removes both native & fallback cleanly.
        assertTrue(RamblerMuseStatsBridge.writeCustomInstruction(app, ""));
        assertEquals("", RamblerMuseStatsBridge.readCustomInstruction(app));
    }

    // -------------------------------------------------------------------------
    // Issue #122.3: Bluetooth Earbuds Low-Latency Audio Engine
    // -------------------------------------------------------------------------

    @Test
    public void bluetoothPhoneMicPolicyPinsBuiltInMicOnlyWhenBluetoothConnectedWithoutWiredUsb() {
        RamblerBluetoothAudioRuntime.DeviceDescriptor builtInMic =
                new RamblerBluetoothAudioRuntime.DeviceDescriptor(10, AudioDeviceInfo.TYPE_BUILTIN_MIC);
        RamblerBluetoothAudioRuntime.DeviceDescriptor btSco =
                new RamblerBluetoothAudioRuntime.DeviceDescriptor(20, AudioDeviceInfo.TYPE_BLUETOOTH_SCO);
        RamblerBluetoothAudioRuntime.DeviceDescriptor btBle =
                new RamblerBluetoothAudioRuntime.DeviceDescriptor(21, RamblerBluetoothAudioRuntime.TYPE_BLE_HEADSET_COMPAT);
        RamblerBluetoothAudioRuntime.DeviceDescriptor btA2dpOut =
                new RamblerBluetoothAudioRuntime.DeviceDescriptor(22, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP);
        RamblerBluetoothAudioRuntime.DeviceDescriptor wiredHeadsetMic =
                new RamblerBluetoothAudioRuntime.DeviceDescriptor(30, AudioDeviceInfo.TYPE_WIRED_HEADSET);
        RamblerBluetoothAudioRuntime.DeviceDescriptor usbHeadsetMic =
                new RamblerBluetoothAudioRuntime.DeviceDescriptor(31, AudioDeviceInfo.TYPE_USB_HEADSET);
        RamblerBluetoothAudioRuntime.DeviceDescriptor wiredHeadphonesOut =
                new RamblerBluetoothAudioRuntime.DeviceDescriptor(32, AudioDeviceInfo.TYPE_WIRED_HEADPHONES);

        // No Bluetooth -> no override
        assertEquals(
                -1,
                RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(
                        Collections.singletonList(builtInMic), Collections.emptyList()));

        // Bluetooth SCO input connected -> pin built-in mic
        assertEquals(
                10,
                RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(
                        Arrays.asList(builtInMic, btSco), Collections.emptyList()));

        // Bluetooth LE Audio headset connected -> pin built-in mic
        assertEquals(
                10,
                RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(
                        Arrays.asList(builtInMic, btBle), Collections.emptyList()));

        // Bluetooth A2DP earbuds output connected (before SCO active) -> pin built-in mic
        assertEquals(
                10,
                RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(
                        Collections.singletonList(builtInMic),
                        Collections.singletonList(btA2dpOut)));

        // Bluetooth + wired headset mic -> keep wired headset (no override)
        assertEquals(
                -1,
                RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(
                        Arrays.asList(builtInMic, btSco, wiredHeadsetMic), Collections.emptyList()));

        // Bluetooth + USB headset mic -> keep USB headset (no override)
        assertEquals(
                -1,
                RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(
                        Arrays.asList(builtInMic, btSco, usbHeadsetMic), Collections.emptyList()));

        // Bluetooth + wired headphones without mic -> still pin built-in mic
        assertEquals(
                10,
                RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(
                        Arrays.asList(builtInMic, btSco),
                        Collections.singletonList(wiredHeadphonesOut)));
    }

    @Test
    public void bluetoothAudioModesControlRoutingTimeoutKeepWarmAndFlush() {
        RamblerBluetoothAudioRuntime.setContextForTesting(app);
        RamblerFlagRuntime.seedApplicationContext(app);

        final AtomicInteger clearCount = new AtomicInteger(0);
        final List<Runnable> scheduled = new ArrayList<Runnable>();
        final long[] lastDelayMs = new long[1];

        RamblerBluetoothAudioRuntime.setClearActionForTesting(am -> clearCount.incrementAndGet());
        RamblerBluetoothAudioRuntime.setSchedulerForTesting(new RamblerBluetoothAudioRuntime.DelayScheduler() {
            @Override
            public void postDelayed(Runnable runnable, long delayMs) {
                lastDelayMs[0] = delayMs;
                scheduled.add(runnable);
            }

            @Override
            public void removeCallbacks(Runnable runnable) {
                scheduled.remove(runnable);
            }
        });

        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
        assertNotNull(am);

        // 1. Default mode: phone_mic (0ms delay)
        assertEquals(
                RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC,
                RamblerEnhancementsSettings.readBluetoothAudioMode(app));
        assertFalse(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, true));
        assertEquals(2000L, RamblerBluetoothAudioRuntime.resolveScoTimeoutMs(2000L));
        RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am);
        assertEquals(1, clearCount.get());
        assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());

        // 2. Fast Earbuds Mic (Keep SCO Warm)
        RamblerEnhancementsSettings.writeBluetoothAudioMode(
                app, RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST);
        RamblerEnhancementsSettings.writeBluetoothScoKeepWarmSec(app, 45);
        assertTrue(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, false));
        assertEquals(
                RamblerBluetoothAudioRuntime.FAST_SCO_TIMEOUT_MS,
                RamblerBluetoothAudioRuntime.resolveScoTimeoutMs(2000L));
        assertEquals(
                Boolean.TRUE,
                RamblerFlagRuntime.applyFlagByName(
                        new Object(),
                        RamblerFlagRuntime.ENABLE_USE_BLUETOOTH_SETTING_FLAG,
                        Boolean.FALSE));

        // Release focus defers clearCommunicationDevice by 45s
        RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am);
        assertEquals("Should defer SCO clear in earbuds_fast mode", 1, clearCount.get());
        assertEquals(45_000L, lastDelayMs[0]);
        assertTrue(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());
        assertEquals(1, scheduled.size());

        // Next dictation cancels pending keep-warm timer (0ms reuse!)
        RamblerBluetoothAudioRuntime.onAudioFocusRequested();
        assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());
        assertTrue(scheduled.isEmpty());

        // Defer again, then keyboard closes -> flush releases immediately
        RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am);
        assertTrue(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());
        RamblerBluetoothAudioRuntime.flushPendingClearIfAny();
        assertEquals(2, clearCount.get());
        assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());

        // Keyboard already closed before async releaseFocus() must clear immediately (no stale SCO).
        RamblerBluetoothAudioRuntime.onInputViewClosed();
        RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am);
        assertEquals(3, clearCount.get());
        assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());
        RamblerBluetoothAudioRuntime.onInputViewStarted();

        // 3. Stock mode passes through untouched
        RamblerEnhancementsSettings.writeBluetoothAudioMode(
                app, RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_STOCK);
        assertTrue(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, true));
        assertFalse(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, false));
        assertEquals(2000L, RamblerBluetoothAudioRuntime.resolveScoTimeoutMs(2000L));
    }

    @Test
    public void updaterRejectsRateLimitOverflowAndHostPortUserInfoBypass() throws Exception {
        long nowMs = 1_800_000_000_000L;
        long overflowReset = RamblerAutoUpdater.computeRateLimitCooldownEpochMs(
                nowMs, "0", "9223372036854775807");
        assertEquals(nowMs + 15L * 60L * 1000L, overflowReset);

        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(
                "https://user:pass@github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0"));
        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(
                "https://github.com:8443/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0"));
        assertFalse(RamblerAutoUpdater.isAllowedRedirectUrl(
                new java.net.URL("https://user@github.com/muhib-karim/Rambler-Bangla/releases/download/v40.3.0/app.apk")));
        assertFalse(RamblerAutoUpdater.isAllowedRedirectUrl(
                new java.net.URL("https://github.com:8443/muhib-karim/Rambler-Bangla/releases/download/v40.3.0/app.apk")));
        assertTrue(RamblerAutoUpdater.isAllowedRedirectUrl(
                new java.net.URL("https://github.com:443/muhib-karim/Rambler-Bangla/releases/download/v40.3.0/app.apk")));
    }

    @Test
    public void backupRoundTripPreservesSpacebarSwipeAndBluetoothAudioSettings() throws Exception {
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(
                app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT);
        RamblerEnhancementsSettings.writeBluetoothAudioMode(
                app, RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST);
        RamblerEnhancementsSettings.writeBluetoothScoKeepWarmSec(app, 60);

        String json = RamblerBackupManager.exportJson(app);
        org.json.JSONObject behavior = new org.json.JSONObject(json).getJSONObject("behavior");
        assertTrue(behavior.getBoolean("spacebarSwipeLanguageEnabled"));
        assertEquals("earbuds_fast", behavior.getString("bluetoothAudioMode"));
        assertEquals(60, behavior.getInt("bluetoothScoKeepWarmSec"));

        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit();
        assertFalse(RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(app));
        assertEquals(
                RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC,
                RamblerEnhancementsSettings.readBluetoothAudioMode(app));

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, json);
        assertTrue(res.success);
        assertTrue(RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(app));
        assertEquals(
                RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT,
                RamblerEnhancementsSettings.readSpacebarSwipeLanguageDirection(app));
        assertEquals(
                RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST,
                RamblerEnhancementsSettings.readBluetoothAudioMode(app));
        assertEquals(60, RamblerEnhancementsSettings.readBluetoothScoKeepWarmSec(app));
    }

    // -------------------------------------------------------------------------
    // Test helpers
    // -------------------------------------------------------------------------

    private static boolean dispatchHorizontalSwipe(
            View target, float startX, float startY, float endX, float endY, long downTime, long durationMs) {
        boolean consumed = false;
        MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, startX, startY, 0);
        consumed |= RamblerRowSwipeRuntime.onKeyboardTouchEvent(target, down);
        down.recycle();

        int steps = 4;
        for (int i = 1; i <= steps; i++) {
            float frac = (float) i / steps;
            float x = startX + (endX - startX) * frac;
            float y = startY + (endY - startY) * frac;
            long t = downTime + (durationMs * i) / steps;
            MotionEvent move = MotionEvent.obtain(downTime, t, MotionEvent.ACTION_MOVE, x, y, 0);
            consumed |= RamblerRowSwipeRuntime.onKeyboardTouchEvent(target, move);
            move.recycle();
        }

        MotionEvent up = MotionEvent.obtain(downTime, downTime + durationMs + 5L, MotionEvent.ACTION_UP, endX, endY, 0);
        consumed |= RamblerRowSwipeRuntime.onKeyboardTouchEvent(target, up);
        up.recycle();
        return consumed;
    }

    private static final class FakeLanguageBackend implements RamblerVoiceOrbLanguageBridge.Backend {
        private final List<RamblerVoiceOrbLanguageBridge.LanguageOption> options =
                new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>(Arrays.asList(
                        new RamblerVoiceOrbLanguageBridge.LanguageOption(
                                new Object(), "EN", "English", "en-US", "qwerty", true),
                        new RamblerVoiceOrbLanguageBridge.LanguageOption(
                                new Object(), "\u09ac\u09be\u0982\u09b2\u09be", "Bengali",
                                "bn-BD", "ime_bengali_bangladesh", false),
                        new RamblerVoiceOrbLanguageBridge.LanguageOption(
                                new Object(), "abc\u2192\u09ac\u09be\u0982", "Bangla Phonetic",
                                "bn-XU", "transliteration", false)));

        @Override
        public List<RamblerVoiceOrbLanguageBridge.LanguageOption> getEnabledLanguages(Context context) {
            return Collections.unmodifiableList(new ArrayList<RamblerVoiceOrbLanguageBridge.LanguageOption>(options));
        }

        @Override
        public RamblerVoiceOrbLanguageBridge.LanguageOption getActiveLanguage(Context context) {
            for (RamblerVoiceOrbLanguageBridge.LanguageOption opt : options) {
                if (opt.active) {
                    return opt;
                }
            }
            return options.get(0);
        }

        @Override
        public boolean switchTo(Context context, RamblerVoiceOrbLanguageBridge.LanguageOption option) {
            boolean found = false;
            for (int i = 0; i < options.size(); i++) {
                RamblerVoiceOrbLanguageBridge.LanguageOption cur = options.get(i);
                boolean match = cur.languageTag.equals(option.languageTag)
                        && cur.layoutId.equals(option.layoutId);
                if (match) {
                    found = true;
                }
                options.set(i, cur.withActive(match));
            }
            return found;
        }

        @Override
        public boolean openNativeVoiceToolbar(Context context) {
            return true;
        }

        @Override
        public boolean exitNativeVoiceToolbar(Context context) {
            return true;
        }
    }
}
