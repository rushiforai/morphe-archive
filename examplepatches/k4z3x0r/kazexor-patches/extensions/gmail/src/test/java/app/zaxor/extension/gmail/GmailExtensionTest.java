// extensions/gmail/src/test/java/app/zaxor/extension/gmail/GmailExtensionTest.java
// JUnit 4 tests for Gmail X0R runtime extension (Links, Done, Safe, AppLock, AccountVisibility, Settings, Hooks & Feature Catalog)

package app.zaxor.extension.gmail;

import android.accounts.Account;
import android.content.SharedPreferences;

import com.google.common.util.concurrent.ListenableFuture;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class GmailExtensionTest {

    private InMemorySharedPreferences prefs;

    @Before
    public void setUp() {
        GmailSettings.clearForTests();
        GmailAppLock.resetForTests();
        prefs = new InMemorySharedPreferences();
        GmailSettings.initForTests(prefs);
        for (GmailPatchFeature f : GmailPatchFeature.values()) {
            GmailSettings.markApplied(f.featureId);
        }
    }

    @After
    public void tearDown() {
        GmailSettings.clearForTests();
        GmailAppLock.resetForTests();
    }

    @Test
    public void featureCatalogHasUniqueIdsAndCompleteBilingualMetadata() {
        Set<String> ids = new HashSet<>();
        Set<String> keys = new HashSet<>();
        assertTrue(GmailPatchFeature.values().length >= 20);
        for (GmailPatchFeature f : GmailPatchFeature.values()) {
            assertTrue("Duplicate featureId: " + f.featureId, ids.add(f.featureId));
            assertTrue("Duplicate prefKey: " + f.prefKey, keys.add(f.prefKey));
            assertFalse(f.titleEn.trim().isEmpty());
            assertFalse(f.titleVi.trim().isEmpty());
            assertFalse(f.descEn.trim().isEmpty());
            assertFalse(f.descVi.trim().isEmpty());
        }
    }

    @Test
    public void accountVisibilityHashesDeterministicallyAndExtractsViaAdapter() {
        GmailAccountVisibility.Adapter adapter = new GmailAccountVisibility.Adapter() {
            @Override public String id(Object value) { return "id-" + value; }
            @Override public String email(Object value) { return value + "@example.com"; }
        };
        Account a = GmailAccountVisibility.extractAccount("alice", adapter);
        assertNotNull(a);
        String h1 = GmailAccountVisibility.hashAccount(a);
        String h2 = GmailAccountVisibility.hashAccount(a);
        assertEquals(h1, h2);
        assertTrue(h1.length() >= 32);
        List<?> kept = GmailAccountVisibility.filterSwitcherAccounts(Collections.singletonList("alice"), "alice", adapter);
        assertEquals(1, kept.size());
    }

    @Test
    public void linksUnwrapsGoogleRedirectAndStripsTrackers() {
        String raw = "https://www.google.com/url?q=https%3A%2F%2Fexample.com%2Farticle%3Fid%3D42%26utm_source%3Dnewsletter%26fbclid%3Dabc123%26page%3D2%23top&sa=D";
        String cleaned = GmailLinks.cleanAlways(raw);
        assertEquals("https://example.com/article?id=42&page=2#top", cleaned);
    }

    @Test
    public void linksDropsNormalSafeRedirectUrlButPreservesPhishingWarning() {
        String normal = "gmail-link://?url=https%3A%2F%2Fexample.org%2F%3Futm_medium%3Demail&safeRedirectUrl=https%3A%2F%2Fwww.google.com%2Furl%3Fq%3Dhttps%253A%252F%252Fexample.org&msgId=1";
        String cleanedNormal = GmailLinks.cleanAlways(normal);
        assertFalse(cleanedNormal.contains("safeRedirectUrl="));
        assertFalse(cleanedNormal.contains("utm_medium"));
        assertTrue(cleanedNormal.contains("msgId=1"));

        String phishing = "gmail-link://?url=https%3A%2F%2Fphish.example&safeRedirectUrl=https%3A%2F%2Fwww.google.com%2Furl%3Fq%3Dphish&safeRedirectReason=SUSPICIOUS";
        String cleanedPhish = GmailLinks.cleanAlways(phishing);
        assertTrue(GmailLinks.hasPhishingWarning(phishing));
        assertTrue("Phishing safeRedirectUrl must be preserved!", cleanedPhish.contains("safeRedirectUrl="));
        assertTrue(cleanedPhish.contains("safeRedirectReason=SUSPICIOUS"));
    }

    @Test
    public void linksRespectsLiveToggleOffAndMasterPause() {
        String tracked = "https://example.com/news?utm_campaign=spring&keep=1";
        assertEquals("https://example.com/news?keep=1", GmailLinks.clean(tracked));

        GmailSettings.setFeatureEnabled(GmailPatchFeature.STRIP_LINK_TRACKERS, false);
        assertEquals(tracked, GmailLinks.clean(tracked));

        GmailSettings.setFeatureEnabled(GmailPatchFeature.STRIP_LINK_TRACKERS, true);
        GmailSettings.setMasterPaused(true);
        assertEquals(tracked, GmailLinks.clean(tracked));
    }

    @Test
    public void doneFuturesCompleteImmediatelyAndInvokeListeners() throws Exception {
        ListenableFuture<?> ads = GmailDone.noAds();
        assertTrue(ads.isDone());
        assertFalse(ads.isCancelled());
        assertFalse(ads.cancel(true));
        assertTrue(((List<?>) ads.get()).isEmpty());

        AtomicBoolean ran = new AtomicBoolean(false);
        ads.addListener(() -> ran.set(true), Runnable::run);
        assertTrue(ran.get());

        ListenableFuture<?> nothing = GmailDone.nothing();
        assertTrue(nothing.isDone());
        assertNull(nothing.get());
    }

    @Test
    public void safeCharAtHandlesEmptyAndOutOfBoundsStrings() {
        assertEquals((char) 0, GmailSafe.charAt(null, 0));
        assertEquals((char) 0, GmailSafe.charAt("", 0));
        assertEquals((char) 0, GmailSafe.charAt("abc", -1));
        assertEquals((char) 0, GmailSafe.charAt("abc", 3));
        assertEquals('b', GmailSafe.charAt("abc", 1));
    }

    @Test
    public void liveHookPredicatesToggleCleanly() {
        assertEquals(1, GmailHooks.filterShowImagesSetting(0));
        GmailSettings.setFeatureEnabled(GmailPatchFeature.BLOCK_REMOTE_IMAGES, false);
        assertEquals(0, GmailHooks.filterShowImagesSetting(0));

        assertFalse(GmailHooks.filterSmartComposeEnabled(true));
        GmailSettings.setFeatureEnabled(GmailPatchFeature.TURN_OFF_SMART_COMPOSE, false);
        assertTrue(GmailHooks.filterSmartComposeEnabled(true));

        assertFalse(GmailHooks.filterHideAiBool(true));
        GmailSettings.setFeatureEnabled(GmailPatchFeature.HIDE_AI, false);
        assertTrue(GmailHooks.filterHideAiBool(true));
    }

    @Test
    public void appLockPolicyRespectsGracePeriodAndDeviceSecurity() {
        assertFalse(GmailAppLock.shouldRequireUnlock(false, true, -1L, -1L, 5000L, 60));
        assertFalse(GmailAppLock.shouldRequireUnlock(true, false, -1L, -1L, 5000L, 60));
        assertTrue("First unlock always required", GmailAppLock.shouldRequireUnlock(true, true, -1L, -1L, 5000L, 60));
        assertFalse("Within 60s grace period", GmailAppLock.shouldRequireUnlock(true, true, 1000L, 10_000L, 55_000L, 60));
        assertTrue("After 60s grace period", GmailAppLock.shouldRequireUnlock(true, true, 1000L, 10_000L, 71_000L, 60));
        assertTrue("Immediate 0s lock", GmailAppLock.shouldRequireUnlock(true, true, 1000L, 10_000L, 10_000L, 0));
    }

    @Test
    public void jsonExportExcludesBiometricLockAndRoundTripsNonSensitiveSettings() {
        GmailSettings.setFeatureEnabled(GmailPatchFeature.BIOMETRIC_APP_LOCK, true);
        GmailSettings.setFeatureEnabled(GmailPatchFeature.EXTERNAL_LINK_GUARD, true);
        GmailSettings.setDimmerLevel(28);
        GmailSettings.setLanguage("vi");

        String json = GmailSettings.exportJson();
        assertNotNull(json);
        assertFalse("Biometric app lock must be excluded from JSON export", json.contains("biometric_app_lock"));
        assertTrue(json.contains("external_link_guard"));

        GmailSettings.setFeatureEnabled(GmailPatchFeature.EXTERNAL_LINK_GUARD, false);
        GmailSettings.setDimmerLevel(0);
        GmailSettings.setLanguage("en");

        assertTrue(GmailSettings.importJson(json));
        assertTrue(GmailSettings.isFeatureToggledOn(GmailPatchFeature.EXTERNAL_LINK_GUARD));
        assertEquals(28, GmailSettings.getDimmerLevel());
        assertEquals("vi", GmailSettings.getLanguage());
        String forged = json.replace("\"features\": {", "\"features\": {\"biometric_app_lock\": false, ");
        assertTrue(GmailSettings.importJson(forged));
        assertTrue("Forged JSON must never disable biometric app lock", GmailSettings.isFeatureToggledOn(GmailPatchFeature.BIOMETRIC_APP_LOCK));

        // Security regression (HIGH-1): forged masterPause JSON or active Master Pause must never disable App Lock or Recents Shield
        String forgedPause = "{\"schema\":\"zaxor-gmail-v1\",\"masterPause\":true}";
        assertTrue(GmailSettings.importJson(forgedPause));
        assertFalse("Forged JSON must never enable masterPause", GmailSettings.isMasterPaused());
        GmailSettings.setFeatureEnabled(GmailPatchFeature.PRIVACY_RECENTS_SHIELD, true);
        GmailSettings.setMasterPaused(true);
        assertTrue("Biometric App Lock must stay active during Master Pause", GmailSettings.isFeatureActive(GmailPatchFeature.BIOMETRIC_APP_LOCK));
        assertTrue("Recents Privacy Shield must stay active during Master Pause", GmailSettings.isFeatureActive(GmailPatchFeature.PRIVACY_RECENTS_SHIELD));
        GmailSettings.setMasterPaused(false);
    }

    @Test
    public void linksRejectsBackslashAndUserinfoHostSpoofingAndExposesPunycode() {
        // Security regression (MEDIUM-1): WHATWG backslash confusion & userinfo spoofing must fail closed
        assertNull(GmailLinks.extractVerifiedDisplayHost("https://evil.com\\@accounts.google.com/signin"));
        assertNull(GmailLinks.extractCleanPreviewUrl("https://evil.com\\@accounts.google.com/signin"));
        assertNull(GmailLinks.extractVerifiedDisplayHost("https://accounts.google.com@evil.com/signin"));
        assertNull(GmailLinks.extractCleanPreviewUrl("https://accounts.google.com@evil.com/signin"));
        assertEquals("example.com", GmailLinks.extractVerifiedDisplayHost("https://example.com/path?a=1"));
        String puny = GmailLinks.extractVerifiedDisplayHost("https://xn--80ak6aa92e.com/");
        assertNotNull(puny);
        assertTrue("IDN Punycode indicator must be shown: " + puny, puny.contains("Punycode: xn--80ak6aa92e.com"));
    }

    @Test
    public void microgPackageCheckScopesStrictlyToMorpheMicrog() {
        // Security regression (MEDIUM-2): only app.morphe.android.gms passes isMicrogPackage
        assertFalse(GmailSafe.isMicrogPackage(null));
        android.content.pm.PackageInfo microg = new android.content.pm.PackageInfo();
        microg.packageName = "app.morphe.android.gms";
        assertTrue(GmailSafe.isMicrogPackage(microg));
        android.content.pm.PackageInfo legacy = new android.content.pm.PackageInfo();
        legacy.packageName = "app.revanced.android.gms";
        assertFalse(GmailSafe.isMicrogPackage(legacy));
        android.content.pm.PackageInfo attacker = new android.content.pm.PackageInfo();
        attacker.packageName = "com.evil.spoof";
        assertFalse(GmailSafe.isMicrogPackage(attacker));
    }

    @Test
    public void quickProfilesApplyAndUndoCleanly() {
        GmailSettings.setFeatureEnabled(GmailPatchFeature.EXTERNAL_LINK_GUARD, false);
        GmailSettings.applyProfile(GmailSettings.QuickProfile.MAX_PRIVACY);
        assertTrue(GmailSettings.isFeatureToggledOn(GmailPatchFeature.EXTERNAL_LINK_GUARD));
        assertTrue(GmailSettings.isFeatureToggledOn(GmailPatchFeature.PRIVACY_RECENTS_SHIELD));
        assertTrue(GmailSettings.canUndoProfile());

        assertTrue(GmailSettings.undoLastProfile());
        assertFalse(GmailSettings.isFeatureToggledOn(GmailPatchFeature.EXTERNAL_LINK_GUARD));
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String k, String d) { Object v = data.get(k); return v instanceof String ? (String) v : d; }
        @SuppressWarnings("unchecked")
        @Override public Set<String> getStringSet(String k, Set<String> d) { Object v = data.get(k); return v instanceof Set ? (Set<String>) v : d; }
        @Override public int getInt(String k, int d) { Object v = data.get(k); return v instanceof Integer ? (Integer) v : d; }
        @Override public long getLong(String k, long d) { Object v = data.get(k); return v instanceof Long ? (Long) v : d; }
        @Override public float getFloat(String k, float d) { Object v = data.get(k); return v instanceof Float ? (Float) v : d; }
        @Override public boolean getBoolean(String k, boolean d) { Object v = data.get(k); return v instanceof Boolean ? (Boolean) v : d; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

        @Override
        public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                private final Set<String> removed = new HashSet<>();
                private boolean clearAll;

                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { removed.add(k); return this; }
                @Override public Editor clear() { clearAll = true; return this; }

                @Override
                public boolean commit() {
                    if (clearAll) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(staged);
                    return true;
                }

                @Override public void apply() { commit(); }
            };
        }
    }
}
