package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.media.*;
import android.os.Bundle;
import android.view.*;
import android.widget.FrameLayout;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;

import org.json.JSONObject;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerIssueFixesV403Test {
    private static final String SAMPLE_SHA_APK = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final String SAMPLE_SHA_MPP = "fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210";
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
        resetAll();
        RamblerDynamicConfig.FEATURE_ROW_SWIPE_UNDO = true; RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true; RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
    }

    @After
    public void tearDown() { resetAll(); }

    private static void resetAll() {
        RamblerAutoUpdater.setHttpClientForTesting(null); RamblerRowSwipeRuntime.resetForTesting();
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(null); RamblerBluetoothAudioRuntime.resetForTesting();
        RamblerCustomInstructionRules.clearForTesting(); RamblerMuseStatsBridge.setBackendForTesting(null);
        RamblerFlagRuntime.resetForTesting(); GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
    }

    @Test
    public void updaterFallsBackToWebReleasesAndSha256SumsOnApi403AndRespectsCooldown() throws Exception {
        final AtomicInteger apiCalls = new AtomicInteger(), redirectCalls = new AtomicInteger();
        final long nowMs = 1_800_000_000_000L, resetSec = (nowMs / 1000L) + 1200L;
        RamblerAutoUpdater.setHttpClientForTesting(new RamblerAutoUpdater.UpdateHttpClient() {
            @Override public RamblerAutoUpdater.HttpResult fetchReleaseApi(String u, String e) { apiCalls.incrementAndGet(); return new RamblerAutoUpdater.HttpResult(403, "", "", "", "0", String.valueOf(resetSec)); }
            @Override public RamblerAutoUpdater.HttpResult fetchLatestRedirect(String u) {
                redirectCalls.incrementAndGet(); assertEquals(RamblerAutoUpdater.LATEST_WEB_RELEASE_URL, u);
                return new RamblerAutoUpdater.HttpResult(302, "", "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.18.0", "", "", "");
            }
            @Override public String fetchText(String u, String a) {
                assertEquals("https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.18.0/SHA256SUMS.txt", u);
                return SAMPLE_SHA_MPP + "  patches-40.18.0.mpp\n" + SAMPLE_SHA_APK + "  RamblerBangla-v40.18.0-gboard-18.5.4-arm64-v8a.apk\n";
            }
            @Override public long fetchContentLength(String u) {
                assertEquals("https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.18.0/RamblerBangla-v40.18.0-gboard-18.5.4-arm64-v8a.apk", u);
                return 92_345_678L;
            }
        });
        RamblerAutoUpdater.ReleaseInfo first = RamblerAutoUpdater.fetchLatestReleaseInfo(app, nowMs);
        assertNotNull(first); assertEquals("v40.18.0", first.tagName); assertEquals("40.18.0", first.version);
        assertEquals("RamblerBangla-v40.18.0-gboard-18.5.4-arm64-v8a.apk", first.apkName); assertTrue(first.hasDirectApk());
        assertEquals(92_345_678L, first.apkSizeBytes);
        assertEquals("https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.18.0/SHA256SUMS.txt", first.sha256SumsUrl);
        assertEquals(1, apiCalls.get()); assertEquals(1, redirectCalls.get());

        RamblerAutoUpdater.ReleaseInfo second = RamblerAutoUpdater.fetchLatestReleaseInfo(app, nowMs + 120_000L);
        assertNotNull(second); assertEquals("v40.18.0", second.tagName);
        assertEquals(1, apiCalls.get()); assertEquals(2, redirectCalls.get());
    }

    @Test
    public void updaterUsesCachedReleaseJsonOnApi304NotModified() throws Exception {
        final String sampleJson = "{\"tag_name\":\"v40.8.0\",\"html_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.8.0\","
                + "\"body\":\"Changelog preview\",\"assets\":[{\"name\":\"RamblerBangla-v40.8.0-gboard-18.5.4-arm64-v8a.apk\",\"size\":91000000,"
                + "\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.8.0/RamblerBangla-v40.8.0-gboard-18.5.4-arm64-v8a.apk\"},"
                + "{\"name\":\"SHA256SUMS.txt\",\"size\":200,\"browser_download_url\":\"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v40.8.0/SHA256SUMS.txt\"}]}";
        final AtomicInteger apiCalls = new AtomicInteger(), fallbackCalls = new AtomicInteger();
        final String[] lastEtag = new String[1];
        RamblerAutoUpdater.setHttpClientForTesting(new RamblerAutoUpdater.UpdateHttpClient() {
            @Override public RamblerAutoUpdater.HttpResult fetchReleaseApi(String u, String e) {
                lastEtag[0] = e;
                return new RamblerAutoUpdater.HttpResult(apiCalls.incrementAndGet() == 1 ? 200 : 304, apiCalls.get() == 1 ? sampleJson : "", "", "W/\"etag-v408\"", "59", "");
            }
            @Override public RamblerAutoUpdater.HttpResult fetchLatestRedirect(String u) { fallbackCalls.incrementAndGet(); return new RamblerAutoUpdater.HttpResult(500, "", "", "", "", ""); }
            @Override public String fetchText(String u, String a) { fallbackCalls.incrementAndGet(); return ""; }
            @Override public long fetchContentLength(String u) { return -1L; }
        });
        assertEquals("v40.8.0", RamblerAutoUpdater.fetchLatestReleaseInfo(app, 1_800_000_000_000L).tagName);
        assertNull(lastEtag[0]);
        assertEquals("v40.8.0", RamblerAutoUpdater.fetchLatestReleaseInfo(app, 1_800_000_060_000L).tagName);
        assertEquals("W/\"etag-v408\"", lastEtag[0]); assertEquals(0, fallbackCalls.get());
    }

    @Test
    public void updaterRejectsUntrustedRedirectAndMaliciousSha256FilenamesAndGivesClear403Error() {
        for (String bad : new String[]{
                "https://evil.example/muhib-karim/Rambler-Bangla/releases/tag/v99.0.0",
                "https://github.com/other/repo/releases/tag/v99.0.0",
                "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40..0",
                "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0?x=1"
        }) assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation(bad));
        assertEquals("v40.3.0", RamblerAutoUpdater.parseReleaseTagFromRedirectLocation("https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0"));
        assertNull(RamblerAutoUpdater.parsePrimaryApkNameFromSha256Sums(SAMPLE_SHA_APK + "  ../evil.apk\n"));
        assertNull(RamblerAutoUpdater.parsePrimaryApkNameFromSha256Sums("not-a-valid-sha  RamblerBangla-v40.3.0.apk\n"));
        assertEquals("RamblerBangla-v40.3.0-gboard-18.5.4-arm64-v8a.apk",
                RamblerAutoUpdater.parsePrimaryApkNameFromSha256Sums(SAMPLE_SHA_MPP + "  patches-40.3.0.mpp\n" + SAMPLE_SHA_APK + "  *RamblerBangla-v40.3.0-gboard-18.5.4-arm64-v8a.apk\n"));

        RamblerAutoUpdater.setHttpClientForTesting(new RamblerAutoUpdater.UpdateHttpClient() {
            @Override public RamblerAutoUpdater.HttpResult fetchReleaseApi(String u, String e) { return new RamblerAutoUpdater.HttpResult(403, "", "", "", "0", ""); }
            @Override public RamblerAutoUpdater.HttpResult fetchLatestRedirect(String u) throws IOException { throw new IOException("Offline"); }
            @Override public String fetchText(String u, String a) throws IOException { throw new IOException("Offline"); }
            @Override public long fetchContentLength(String u) { return -1L; }
        });
        try { RamblerAutoUpdater.fetchLatestReleaseInfo(app, 1_800_000_000_000L); fail(); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("rate-limited") && expected.getMessage().contains("HTTP 403")); }
    }

    @Test
    public void ridmikSpacebarSwipeCyclesLanguagesBothWaysAndPreservesTapAndLongPress() {
        RamblerTestFixtures.FakeLanguageBackend langBackend = new RamblerTestFixtures.FakeLanguageBackend(RamblerTestFixtures.sampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, false);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_RIGHT_NEXT);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageStyle(app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_RIDMIK);

        FrameLayout keyboard = new FrameLayout(app); View spacebar = new View(app); int spaceId = 0x7f0b4031;
        spacebar.setId(spaceId); RamblerRowSwipeRuntime.seedKeyNameForTesting(spaceId, "key_pos_space");
        keyboard.addView(spacebar); keyboard.layout(0, 0, 900, 540); spacebar.layout(150, 400, 750, 520);

        assertEquals("en-US", langBackend.getActiveLanguage(app).languageTag);
        // Ridmik / AOSP: the slide must cross 80% of the spacebar width and commits on finger-up.
        assertTrue(dispatchHorizontalSwipe(keyboard, 200f, 460f, 700f, 460f, 1000L, 45L));
        assertEquals("bn-BD", langBackend.getActiveLanguage(app).languageTag); assertEquals(1, GboardRamblerScriptFix.currentLayout3());
        assertTrue(dispatchHorizontalSwipe(keyboard, 200f, 460f, 700f, 460f, 2000L, 45L));
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag); assertEquals(2, GboardRamblerScriptFix.currentLayout3());
        assertTrue(dispatchHorizontalSwipe(keyboard, 700f, 460f, 200f, 460f, 3000L, 45L));
        assertEquals("bn-BD", langBackend.getActiveLanguage(app).languageTag);
        // A slow slide that starts moving before the long-press timeout still commits after 600 ms.
        assertTrue(dispatchHorizontalSwipe(keyboard, 200f, 460f, 700f, 460f, 3200L, 950L));
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag);
        // A short slide under 80% of the spacebar width does not switch language.
        assertTrue(dispatchHorizontalSwipe(keyboard, 300f, 460f, 360f, 460f, 3600L, 45L));
        assertEquals("bn-XU", langBackend.getActiveLanguage(app).languageTag);

        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT);
        assertTrue(dispatchHorizontalSwipe(keyboard, 700f, 460f, 200f, 460f, 4000L, 45L));
        assertEquals("en-US", langBackend.getActiveLanguage(app).languageTag);

        assertFalse(touch(keyboard, 5000L, 5000L, MotionEvent.ACTION_DOWN, 400f, 460f));
        assertFalse(touch(keyboard, 5000L, 5040L, MotionEvent.ACTION_UP, 402f, 461f));
        assertEquals("en-US", langBackend.getActiveLanguage(app).languageTag);

        assertFalse(touch(keyboard, 6000L, 6000L, MotionEvent.ACTION_DOWN, 400f, 460f));
        assertFalse(touch(keyboard, 6000L, 6350L, MotionEvent.ACTION_MOVE, 402f, 460f));
        assertFalse(touch(keyboard, 6000L, 6380L, MotionEvent.ACTION_MOVE, 470f, 460f));
        assertFalse(touch(keyboard, 6000L, 6400L, MotionEvent.ACTION_UP, 470f, 460f));
        assertEquals("en-US", langBackend.getActiveLanguage(app).languageTag);

        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(app, false);
        assertFalse(dispatchHorizontalSwipe(keyboard, 300f, 460f, 370f, 460f, 7000L, 45L));
        assertEquals("en-US", langBackend.getActiveLanguage(app).languageTag);
    }

    @Test
    public void quickSpacebarSwipeIsTheDefaultAndTriggersOnShortFlick() {
        assertEquals(RamblerEnhancementsSettings.SPACEBAR_SWIPE_STYLE_QUICK,
                RamblerEnhancementsSettings.readSpacebarSwipeLanguageStyle(app));
        RamblerTestFixtures.FakeLanguageBackend langBackend = new RamblerTestFixtures.FakeLanguageBackend(RamblerTestFixtures.sampleLanguages(3));
        RamblerVoiceOrbLanguageBridge.setBackendForTesting(langBackend);
        RamblerEnhancementsSettings.writeRowSwipeUndoEnabled(app, false);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_RIGHT_NEXT);

        FrameLayout keyboard = new FrameLayout(app); View spacebar = new View(app); int spaceId = 0x7f0b4032;
        spacebar.setId(spaceId); RamblerRowSwipeRuntime.seedKeyNameForTesting(spaceId, "key_pos_space");
        keyboard.addView(spacebar); keyboard.layout(0, 0, 900, 540); spacebar.layout(150, 400, 750, 520);

        assertEquals("en-US", langBackend.getActiveLanguage(app).languageTag);
        assertTrue(dispatchHorizontalSwipe(keyboard, 200f, 460f, 260f, 460f, 1000L, 45L));
        assertEquals("bn-BD", langBackend.getActiveLanguage(app).languageTag);
    }

    @Test
    public void customInstructionsMirrorPersistsAndInjectsUnconditionallyOnEnglishKeyboard() {
        assertTrue(RamblerMuseStatsBridge.writeCustomInstruction(app, "Keep sentences concise and direct."));
        assertEquals("Keep sentences concise and direct.", RamblerMuseStatsBridge.readCustomInstruction(app));

        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        Bundle bundle = new Bundle();
        RamblerCustomInstructionRules.applyToBundle(bundle, app, "com.whatsapp");
        ArrayList<String> prefs = bundle.getStringArrayList("user_preferences");
        assertNotNull(prefs); assertEquals(1, prefs.size());
        assertTrue(prefs.get(0).contains("<custom_instruction>") && prefs.get(0).contains("Keep sentences concise and direct."));

        assertTrue(RamblerMuseStatsBridge.writeCustomInstruction(app, ""));
        assertEquals("", RamblerMuseStatsBridge.readCustomInstruction(app));
    }

    @Test
    public void bluetoothPhoneMicPolicyPinsBuiltInMicOnlyWhenBluetoothConnectedWithoutWiredUsb() {
        RamblerBluetoothAudioRuntime.DeviceDescriptor mic = new RamblerBluetoothAudioRuntime.DeviceDescriptor(10, AudioDeviceInfo.TYPE_BUILTIN_MIC);
        RamblerBluetoothAudioRuntime.DeviceDescriptor sco = new RamblerBluetoothAudioRuntime.DeviceDescriptor(20, AudioDeviceInfo.TYPE_BLUETOOTH_SCO);
        RamblerBluetoothAudioRuntime.DeviceDescriptor ble = new RamblerBluetoothAudioRuntime.DeviceDescriptor(21, RamblerBluetoothAudioRuntime.TYPE_BLE_HEADSET_COMPAT);
        RamblerBluetoothAudioRuntime.DeviceDescriptor a2dp = new RamblerBluetoothAudioRuntime.DeviceDescriptor(22, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP);
        RamblerBluetoothAudioRuntime.DeviceDescriptor wired = new RamblerBluetoothAudioRuntime.DeviceDescriptor(30, AudioDeviceInfo.TYPE_WIRED_HEADSET);
        RamblerBluetoothAudioRuntime.DeviceDescriptor usb = new RamblerBluetoothAudioRuntime.DeviceDescriptor(31, AudioDeviceInfo.TYPE_USB_HEADSET);
        RamblerBluetoothAudioRuntime.DeviceDescriptor hp = new RamblerBluetoothAudioRuntime.DeviceDescriptor(32, AudioDeviceInfo.TYPE_WIRED_HEADPHONES);

        assertEquals(-1, RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(Collections.singletonList(mic), Collections.emptyList()));
        assertEquals(10, RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(Arrays.asList(mic, sco), Collections.emptyList()));
        assertEquals(10, RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(Arrays.asList(mic, ble), Collections.emptyList()));
        assertEquals(10, RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(Collections.singletonList(mic), Collections.singletonList(a2dp)));
        assertEquals(-1, RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(Arrays.asList(mic, sco, wired), Collections.emptyList()));
        assertEquals(-1, RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(Arrays.asList(mic, sco, usb), Collections.emptyList()));
        assertEquals(10, RamblerBluetoothAudioRuntime.decidePreferredBuiltInMicId(Arrays.asList(mic, sco), Collections.singletonList(hp)));
    }

    @Test
    public void bluetoothAudioModesControlRoutingTimeoutKeepWarmAndFlush() {
        RamblerBluetoothAudioRuntime.setContextForTesting(app); RamblerFlagRuntime.seedApplicationContext(app);
        final AtomicInteger clearCount = new AtomicInteger(); final List<Runnable> scheduled = new ArrayList<>(); final long[] lastDelayMs = new long[1];
        RamblerBluetoothAudioRuntime.setClearActionForTesting(am -> clearCount.incrementAndGet());
        RamblerBluetoothAudioRuntime.setSchedulerForTesting(new RamblerBluetoothAudioRuntime.DelayScheduler() {
            @Override public void postDelayed(Runnable r, long d) { lastDelayMs[0] = d; scheduled.add(r); }
            @Override public void removeCallbacks(Runnable r) { scheduled.remove(r); }
        });
        AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE); assertNotNull(am);

        assertEquals(RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC, RamblerEnhancementsSettings.readBluetoothAudioMode(app));
        assertFalse(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, true));
        assertEquals(2000L, RamblerBluetoothAudioRuntime.resolveScoTimeoutMs(2000L));
        RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am);
        assertEquals(1, clearCount.get()); assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());

        RamblerEnhancementsSettings.writeBluetoothAudioMode(app, RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST);
        RamblerEnhancementsSettings.writeBluetoothScoKeepWarmSec(app, 45);
        assertTrue(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, false));
        assertEquals(RamblerBluetoothAudioRuntime.FAST_SCO_TIMEOUT_MS, RamblerBluetoothAudioRuntime.resolveScoTimeoutMs(2000L));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(new Object(), RamblerFlagRuntime.ENABLE_USE_BLUETOOTH_SETTING_FLAG, Boolean.FALSE));

        RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am);
        assertEquals(1, clearCount.get()); assertEquals(45_000L, lastDelayMs[0]);
        assertTrue(RamblerBluetoothAudioRuntime.hasPendingClearForTesting()); assertEquals(1, scheduled.size());

        RamblerBluetoothAudioRuntime.onAudioFocusRequested();
        assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting()); assertTrue(scheduled.isEmpty());

        RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am); assertTrue(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());
        RamblerBluetoothAudioRuntime.flushPendingClearIfAny();
        assertEquals(2, clearCount.get()); assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());

        RamblerBluetoothAudioRuntime.onInputViewClosed(); RamblerBluetoothAudioRuntime.handleClearCommunicationDevice(am);
        assertEquals(3, clearCount.get()); assertFalse(RamblerBluetoothAudioRuntime.hasPendingClearForTesting());
        RamblerBluetoothAudioRuntime.onInputViewStarted();

        RamblerEnhancementsSettings.writeBluetoothAudioMode(app, RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_STOCK);
        assertTrue(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, true));
        assertFalse(RamblerBluetoothAudioRuntime.overrideUseBluetoothMic(app, false));
        assertEquals(2000L, RamblerBluetoothAudioRuntime.resolveScoTimeoutMs(2000L));
    }

    @Test
    public void updaterRejectsRateLimitOverflowAndHostPortUserInfoBypass() throws Exception {
        long nowMs = 1_800_000_000_000L;
        assertEquals(nowMs + 15L * 60L * 1000L, RamblerAutoUpdater.computeRateLimitCooldownEpochMs(nowMs, "0", "9223372036854775807"));
        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation("https://user:pass@github.com/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0"));
        assertNull(RamblerAutoUpdater.parseReleaseTagFromRedirectLocation("https://github.com:8443/muhib-karim/Rambler-Bangla/releases/tag/v40.3.0"));
        assertFalse(RamblerAutoUpdater.isAllowedRedirectUrl(new URL("https://user@github.com/muhib-karim/Rambler-Bangla/releases/download/v40.3.0/app.apk")));
        assertFalse(RamblerAutoUpdater.isAllowedRedirectUrl(new URL("https://github.com:8443/muhib-karim/Rambler-Bangla/releases/download/v40.3.0/app.apk")));
        assertTrue(RamblerAutoUpdater.isAllowedRedirectUrl(new URL("https://github.com:443/muhib-karim/Rambler-Bangla/releases/download/v40.3.0/app.apk")));
    }

    @Test
    public void backupRoundTripPreservesSpacebarSwipeAndBluetoothAudioSettings() throws Exception {
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageEnabled(app, true);
        RamblerEnhancementsSettings.writeSpacebarSwipeLanguageDirection(app, RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT);
        RamblerEnhancementsSettings.writeBluetoothAudioMode(app, RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST);
        RamblerEnhancementsSettings.writeBluetoothScoKeepWarmSec(app, 60);

        String json = RamblerBackupManager.exportJson(app);
        JSONObject beh = new JSONObject(json).getJSONObject("behavior");
        assertTrue(beh.getBoolean("spacebarSwipeLanguageEnabled")); assertEquals("earbuds_fast", beh.getString("bluetoothAudioMode")); assertEquals(60, beh.getInt("bluetoothScoKeepWarmSec"));

        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
        assertFalse(RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(app));
        assertEquals(RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_PHONE_MIC, RamblerEnhancementsSettings.readBluetoothAudioMode(app));
        assertTrue(RamblerBackupManager.importJson(app, json).success);
        assertTrue(RamblerEnhancementsSettings.readSpacebarSwipeLanguageEnabled(app));
        assertEquals(RamblerEnhancementsSettings.SPACEBAR_SWIPE_DIR_LEFT_NEXT, RamblerEnhancementsSettings.readSpacebarSwipeLanguageDirection(app));
        assertEquals(RamblerEnhancementsSettings.BLUETOOTH_AUDIO_MODE_EARBUDS_FAST, RamblerEnhancementsSettings.readBluetoothAudioMode(app));
        assertEquals(60, RamblerEnhancementsSettings.readBluetoothScoKeepWarmSec(app));
    }

    private static boolean touch(View t, long d, long e, int a, float x, float y) {
        MotionEvent ev = MotionEvent.obtain(d, e, a, x, y, 0);
        try { return RamblerRowSwipeRuntime.onKeyboardTouchEvent(t, ev); } finally { ev.recycle(); }
    }

    private static boolean dispatchHorizontalSwipe(View target, float sx, float sy, float ex, float ey, long dt, long dur) {
        boolean consumed = touch(target, dt, dt, MotionEvent.ACTION_DOWN, sx, sy);
        for (int i = 1; i <= 4; i++) {
            float f = i / 4f;
            consumed |= touch(target, dt, dt + (dur * i) / 4, MotionEvent.ACTION_MOVE, sx + (ex - sx) * f, sy + (ey - sy) * f);
        }
        return consumed | touch(target, dt, dt + dur + 5L, MotionEvent.ACTION_UP, ex, ey);
    }
}
