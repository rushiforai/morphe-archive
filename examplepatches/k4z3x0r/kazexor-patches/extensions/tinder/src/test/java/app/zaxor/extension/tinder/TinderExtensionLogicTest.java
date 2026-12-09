// extensions/tinder/src/test/java/app/zaxor/extension/tinder/TinderExtensionLogicTest.java
// Java / JUnit 4 / Comprehensive unit test suite for Tinder X0R non-root extension

package app.zaxor.extension.tinder;

import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class TinderExtensionLogicTest {

    @Before
    public void setUp() {
        TinderSettings.clearForTests();
        TinderVaultStore.initForTests(null);
        TinderSignature.setOwnPackageNameForTests(null);
    }

    @After
    public void tearDown() {
        TinderSettings.clearForTests();
        TinderVaultStore.initForTests(null);
        TinderSignature.setOwnPackageNameForTests(null);
    }

    /** Minimal in-memory SharedPreferences for deterministic JVM logic & security tests. */
    private static final class FakeSharedPreferences implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();

        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String key, String defValue) {
            Object v = data.get(key); return v instanceof String ? (String) v : defValue;
        }
        @Override @SuppressWarnings("unchecked")
        public Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = data.get(key); return v instanceof Set ? new HashSet<>((Set<String>) v) : defValues;
        }
        @Override public int getInt(String key, int defValue) {
            Object v = data.get(key); return v instanceof Integer ? (Integer) v : defValue;
        }
        @Override public long getLong(String key, long defValue) {
            Object v = data.get(key); return v instanceof Long ? (Long) v : defValue;
        }
        @Override public float getFloat(String key, float defValue) {
            Object v = data.get(key); return v instanceof Float ? (Float) v : defValue;
        }
        @Override public boolean getBoolean(String key, boolean defValue) {
            Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : defValue;
        }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public Editor edit() { return new FakeEditor(); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

        private final class FakeEditor implements Editor {
            private final Map<String, Object> pending = new HashMap<>();
            private final Set<String> removals = new HashSet<>();
            private boolean clearAll;

            @Override public Editor putString(String k, String v) { pending.put(k, v); return this; }
            @Override public Editor putStringSet(String k, Set<String> v) { pending.put(k, v == null ? null : new HashSet<>(v)); return this; }
            @Override public Editor putInt(String k, int v) { pending.put(k, v); return this; }
            @Override public Editor putLong(String k, long v) { pending.put(k, v); return this; }
            @Override public Editor putFloat(String k, float v) { pending.put(k, v); return this; }
            @Override public Editor putBoolean(String k, boolean v) { pending.put(k, v); return this; }
            @Override public Editor remove(String k) { removals.add(k); return this; }
            @Override public Editor clear() { clearAll = true; return this; }
            @Override public boolean commit() { apply(); return true; }
            @Override public void apply() {
                if (clearAll) data.clear();
                for (String r : removals) data.remove(r);
                for (Map.Entry<String, Object> e : pending.entrySet()) {
                    if (e.getValue() == null) data.remove(e.getKey());
                    else data.put(e.getKey(), e.getValue());
                }
            }
        }
    }

    @Test
    public void officialTinderCertificateMatchesVerifiedSha256AndSha1() throws Exception {
        byte[] der = Base64.getDecoder().decode(TinderSignature.OFFICIAL_CERT_BASE64);
        MessageDigest md256 = MessageDigest.getInstance("SHA-256");
        StringBuilder hex256 = new StringBuilder();
        for (byte b : md256.digest(der)) {
            hex256.append(String.format("%02x", b & 0xff));
        }
        assertEquals(TinderSignature.OFFICIAL_CERT_SHA256, hex256.toString());

        MessageDigest md1 = MessageDigest.getInstance("SHA-1");
        StringBuilder hex1 = new StringBuilder();
        for (byte b : md1.digest(der)) {
            hex1.append(String.format("%02x", b & 0xff));
        }
        assertEquals(TinderSignature.OFFICIAL_CERT_SHA1, hex1.toString());

        // GmsCore support helpers default off, activate cleanly when bundled
        assertFalse(TinderSignature.isGmscoreBundled());
        assertEquals(2, TinderSignature.gmsAvailability(2));
        assertTrue(TinderSignature.shouldBypassPlatformCredentialManager(true));
        TinderSignature.setGmscoreVendor("app.revanced");
        TinderSignature.setGmscoreBundled(true);
        assertEquals("app.revanced", TinderSignature.getGmscoreVendor());
        assertEquals(0, TinderSignature.gmsAvailability(2));
        assertFalse(TinderSignature.shouldBypassPlatformCredentialManager(true));
    }

    @Test
    public void patchFeatureEnumHas56UniqueIdsAndPrefKeys() {
        TinderPatchFeature[] all = TinderPatchFeature.values();
        assertEquals(56, all.length);
        Set<String> ids = new HashSet<>();
        Set<String> keys = new HashSet<>();
        for (TinderPatchFeature f : all) {
            assertTrue("Duplicate featureId: " + f.featureId, ids.add(f.featureId));
            assertTrue("Duplicate prefKey: " + f.prefKey, keys.add(f.prefKey));
            assertFalse(f.titleEn.isEmpty());
            assertFalse(f.titleVi.isEmpty());
            assertFalse(f.descEn.isEmpty());
            assertFalse(f.descVi.isEmpty());
        }
        assertTrue(TinderPatchFeature.BIOMETRIC_APP_LOCK.isSecurityCritical());
        assertTrue(TinderPatchFeature.PRIVACY_RECENTS_SHIELD.isSecurityCritical());
        assertFalse(TinderPatchFeature.UNLIMITED_REWIND.isSecurityCritical());
    }

    @Test
    public void urlCleanerStripsTrackingParamsFromTinderHostsOnly() {
        String dirty = "https://go.tinder.com/abc123?utm_source=ig&fbclid=xyz&af_dp=tinder%3A%2F%2F&keep=1#frag";
        assertEquals("https://go.tinder.com/abc123?keep=1#frag", TinderUrlCleaner.sanitizeUrl(dirty));

        String allDirty = "https://tinder.com/@username?utm_medium=share&si=999&tinder_ref=12";
        assertEquals("https://tinder.com/@username", TinderUrlCleaner.sanitizeUrl(allDirty));

        String nonTinder = "https://example.com/path?utm_source=keepme&fbclid=123";
        assertEquals(nonTinder, TinderUrlCleaner.sanitizeUrl(nonTinder));

        String shareMsg = "Check this profile https://link.tinder.com/p/42?utm_campaign=foo&gclid=bar now!";
        assertEquals("Check this profile https://link.tinder.com/p/42 now!", TinderUrlCleaner.sanitizeText(shareMsg));

        // Preserve OneLink routing parameters (deep_link_value, c, source) while stripping tracking params
        String oneLink = "https://tinder.onelink.me/9K8a?deep_link_value=profile42&c=invite&source=app&utm_source=ig&fbclid=zzz";
        assertEquals("https://tinder.onelink.me/9K8a?deep_link_value=profile42&c=invite&source=app",
                TinderUrlCleaner.sanitizeUrl(oneLink));

        // Issue #21: Preserve OAuth / OTP / Magic Link login URLs 100% untouched
        String oauthUrl = "https://tinder.com/oauth/callback?code=abc123&state=xyz&utm_source=keep_auth";
        assertEquals(oauthUrl, TinderUrlCleaner.sanitizeUrl(oauthUrl));
        String otpUrl = "https://gotinder.com/verify/otp?token=tok1&nonce=n2&ref=magic";
        assertEquals(otpUrl, TinderUrlCleaner.sanitizeUrl(otpUrl));
        assertTrue(TinderUrlCleaner.isAuthUrl(oauthUrl));
        assertFalse(TinderUrlCleaner.isAuthUrl("https://tinder.com/@username?utm_source=x"));
    }

    @Test
    public void vietnameseDiacriticFoldingMatchesExpectedQueries() {
        assertEquals("chan quang cao tren the quet", TinderI18n.foldForSearch("Chặn quảng cáo trên thẻ quẹt"));
        assertEquals("an trang thai dang nhap", TinderI18n.foldForSearch("Ẩn trạng thái đang nhập"));
        assertEquals("doi ten ung dung", TinderI18n.foldForSearch("Đổi tên ứng dụng"));
        assertTrue(TinderI18n.matchesQuery("quang cao", "Remove ads", "Chặn quảng cáo"));
        assertFalse(TinderI18n.matchesQuery("spotify", "Unlimited Rewind", "Quay lại không giới hạn"));
    }

    @Test
    public void loggerRedactsTokensJwtsCookiesAndPhonesWithoutCorruptingVersions() {
        String raw = "x-auth-token: abcd1234efgh5678 Authorization: Bearer opaque_secret_token_999 "
                + "\"authorization\": \"Bearer json_secret_token_777\" "
                + "Authorization=Basic dXNlcjpwYXNz "
                + "Cookie: session=abc; tinder_sid=xyz123\n"
                + "Set-Cookie: __cf_bm=secret_cookie_val; Path=/\n"
                + "JWT=eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.signature123 "
                + "email=user@example.com phone=+84912345678 fmt=(415) 555-0199 "
                + "ver=17.45.0 time=12:34:56";
        String redacted = TinderLogger.redact(raw);
        assertFalse(redacted.contains("abcd1234efgh5678"));
        assertFalse(redacted.contains("opaque_secret_token_999"));
        assertFalse(redacted.contains("json_secret_token_777"));
        assertFalse(redacted.contains("dXNlcjpwYXNz"));
        assertFalse(redacted.contains("tinder_sid=xyz123"));
        assertFalse(redacted.contains("secret_cookie_val"));
        assertFalse(redacted.contains("eyJhbGciOiJIUzI1NiJ9"));
        assertFalse(redacted.contains("user@example.com"));
        assertFalse(redacted.contains("+84912345678"));
        assertFalse(redacted.contains("(415) 555-0199"));
        assertTrue(redacted.contains("<REDACTED>"));
        assertTrue(redacted.contains("<REDACTED_JWT>"));
        assertTrue(redacted.contains("<REDACTED_EMAIL>"));
        assertTrue(redacted.contains("<REDACTED_PHONE>"));
        // Version numbers and timestamps must remain readable for diagnostics
        assertTrue(redacted.contains("17.45.0"));
        assertTrue(redacted.contains("12:34:56"));
    }

    @Test
    public void pinValidationAndPbkdf2HashWorkCorrectly() {
        assertTrue(TinderAppLock.isValidPinFormat("1234"));
        assertTrue(TinderAppLock.isValidPinFormat("12345678"));
        assertFalse(TinderAppLock.isValidPinFormat("123"));
        assertFalse(TinderAppLock.isValidPinFormat("123456789"));
        assertFalse(TinderAppLock.isValidPinFormat("12ab"));
        assertFalse(TinderAppLock.isValidPinFormat(null));

        byte[] salt1 = new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16};
        byte[] salt2 = new byte[]{16, 15, 14, 13, 12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1};
        String h1 = TinderAppLock.hashPinPbkdf2("2468", salt1);
        String h1Again = TinderAppLock.hashPinPbkdf2("2468", salt1);
        String h2 = TinderAppLock.hashPinPbkdf2("2468", salt2);
        String hWrong = TinderAppLock.hashPinPbkdf2("1357", salt1);

        assertNotNull(h1);
        assertTrue(h1.startsWith("pbkdf2$"));
        assertEquals(h1, h1Again);
        assertNotEquals(h1, h2);
        assertNotEquals(h1, hWrong);
    }

    @Test
    public void jsonExportExcludesSecurityKeysAndRejectsInvalidSchemas() throws Exception {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TinderSettings.initForTests(prefs);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.BIOMETRIC_APP_LOCK, true);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.PRIVACY_RECENTS_SHIELD, true);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.UNLIMITED_REWIND, false);

        String exported = TinderSettings.exportJson();
        JSONObject root = new JSONObject(exported);
        assertEquals("zaxor-tinder-settings-v1", root.getString("schema"));
        JSONObject features = root.getJSONObject("features");
        assertFalse(features.has(TinderPatchFeature.BIOMETRIC_APP_LOCK.prefKey));
        assertFalse(features.has(TinderPatchFeature.PRIVACY_RECENTS_SHIELD.prefKey));
        assertFalse(exported.contains(TinderSettings.KEY_PIN_HASH));
        assertFalse(exported.contains(TinderSettings.KEY_PIN_SALT));
        assertTrue(features.has(TinderPatchFeature.UNLIMITED_REWIND.prefKey));

        // Importing tampered payload trying to disable security features must NOT touch security keys
        String attackPayload = "{\"schema\":\"zaxor-tinder-settings-v1\",\"tinder_dimmer_level\":25,"
                + "\"features\":{\"tinder_biometric_app_lock\":false,\"tinder_privacy_recents_shield\":false,"
                + "\"tinder_unlimited_rewind\":true}}";
        assertTrue(TinderSettings.importJson(attackPayload));
        assertTrue(TinderSettings.isFeatureToggledOn(TinderPatchFeature.BIOMETRIC_APP_LOCK));
        assertTrue(TinderSettings.isFeatureToggledOn(TinderPatchFeature.PRIVACY_RECENTS_SHIELD));
        assertTrue(TinderSettings.isFeatureToggledOn(TinderPatchFeature.UNLIMITED_REWIND));
        assertEquals(25, TinderSettings.getDimmerLevel());

        // Reject invalid schemas, non-object features, oversized payloads (>64KB), and float dimmers
        assertFalse(TinderSettings.importJson("{\"schema\":\"wrong\"}"));
        assertFalse(TinderSettings.importJson("{\"schema\":\"zaxor-tinder-settings-v1\",\"features\":[1,2,3]}"));
        assertFalse(TinderSettings.importJson("not-json"));

        StringBuilder huge = new StringBuilder(70_000);
        huge.append("{\"schema\":\"zaxor-tinder-settings-v1\",\"pad\":\"");
        for (int i = 0; i < 66_000; i++) huge.append('a');
        huge.append("\"}");
        assertFalse(TinderSettings.importJson(huge.toString()));

        // Float dimmer value is ignored (keeps previous valid integer dimmer)
        assertTrue(TinderSettings.importJson("{\"schema\":\"zaxor-tinder-settings-v1\",\"tinder_dimmer_level\":12.9}"));
        assertEquals(25, TinderSettings.getDimmerLevel());
    }

    @Test
    public void masterPauseDisablesNormalFeaturesButPreservesSecurityFeatures() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TinderSettings.initForTests(prefs);
        TinderSettings.markApplied(TinderPatchFeature.UNLIMITED_REWIND.featureId);
        TinderSettings.markApplied(TinderPatchFeature.BIOMETRIC_APP_LOCK.featureId);
        TinderSettings.markApplied(TinderPatchFeature.PRIVACY_RECENTS_SHIELD.featureId);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.UNLIMITED_REWIND, true);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.BIOMETRIC_APP_LOCK, true);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.PRIVACY_RECENTS_SHIELD, true);

        assertEquals(3, TinderSettings.getActiveFeatureCount());
        assertTrue(TinderSettings.isFeatureActive(TinderPatchFeature.UNLIMITED_REWIND));

        TinderSettings.setMasterPaused(true);
        assertFalse(TinderSettings.isFeatureActive(TinderPatchFeature.UNLIMITED_REWIND));
        // Security-critical features remain active under Master Pause
        assertTrue(TinderSettings.isFeatureActive(TinderPatchFeature.BIOMETRIC_APP_LOCK));
        assertTrue(TinderSettings.isFeatureActive(TinderPatchFeature.PRIVACY_RECENTS_SHIELD));
        assertEquals(2, TinderSettings.getActiveFeatureCount());
    }

    @Test
    public void quickProfilesApplyAndUndoAtomicallyWithoutTouchingSecurity() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TinderSettings.initForTests(prefs);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.BIOMETRIC_APP_LOCK, true);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.AMOLED_THEME, false);
        TinderSettings.setDimmerLevel(0);

        assertFalse(TinderSettings.hasProfileUndoSnapshot());
        assertTrue(TinderSettings.applyQuickProfile("night_oled"));
        assertTrue(TinderSettings.hasProfileUndoSnapshot());
        assertTrue(TinderSettings.isFeatureToggledOn(TinderPatchFeature.AMOLED_THEME));
        assertEquals(28, TinderSettings.getDimmerLevel());
        assertTrue(TinderSettings.isFeatureToggledOn(TinderPatchFeature.BIOMETRIC_APP_LOCK));

        assertTrue(TinderSettings.undoLastQuickProfile());
        assertFalse(TinderSettings.hasProfileUndoSnapshot());
        assertFalse(TinderSettings.isFeatureToggledOn(TinderPatchFeature.AMOLED_THEME));
        assertEquals(0, TinderSettings.getDimmerLevel());
        assertTrue(TinderSettings.isFeatureToggledOn(TinderPatchFeature.BIOMETRIC_APP_LOCK));
    }

    @Test
    public void pinVerificationEnforcesLockoutAfterFiveFailedAttempts() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TinderSettings.initForTests(prefs);
        assertTrue(TinderAppLock.setPin("2468"));
        assertTrue(TinderAppLock.hasPinConfigured());
        assertTrue(TinderAppLock.verifyPin("2468"));
        assertEquals(0L, TinderAppLock.getRemainingLockoutMs());

        for (int i = 0; i < 4; i++) {
            assertFalse(TinderAppLock.verifyPin("0000"));
            assertEquals(0L, TinderAppLock.getRemainingLockoutMs());
        }
        // 5th consecutive failure triggers >= 30s lockout
        assertFalse(TinderAppLock.verifyPin("0000"));
        long rem = TinderAppLock.getRemainingLockoutMs();
        assertTrue("Expected >= 25s lockout, got " + rem, rem >= 25_000L && rem <= 31_000L);
        // Even the correct PIN is rejected while locked out
        assertFalse(TinderAppLock.verifyPin("2468"));
    }

    // ---- Distance Order Dynamic Reflection Tests ----

    private enum FakeTappySource { MainCardStack, CuratedCardStack, ProfilePreview }

    private static final class FakeCloudConfig {
        final FakeTappySource src;
        FakeCloudConfig(FakeTappySource src) { this.src = src; }
    }

    private static final class FakePill {
        final String icon;
        FakePill(String icon) { this.icon = icon; }
    }

    private static final class FakePage {
        final String label;
        final List<Object> items;
        FakePage(String label, List<Object> items) {
            this.label = label;
            this.items = items;
        }
    }

    @Test
    public void distanceOrderPromotesDistanceSlideOnMainAndCuratedOnly() {
        FakePage bio = new FakePage("bio", Collections.singletonList(new FakePill("bio")));
        FakePage passions = new FakePage("passions", Collections.singletonList(new FakePill("passions")));
        FakePage dist = new FakePage("dist", Collections.singletonList(new FakePill("distance")));
        List<FakePage> original = Arrays.asList(bio, passions, dist);

        // MainCardStack -> distance promoted to index 0, relative order of others preserved
        @SuppressWarnings("unchecked")
        List<FakePage> reordered = TinderDistanceOrder.rotateEssentialsFirstInternal(
                original, new FakeCloudConfig(FakeTappySource.MainCardStack));
        assertEquals(3, reordered.size());
        assertEquals("dist", reordered.get(0).label);
        assertEquals("bio", reordered.get(1).label);
        assertEquals("passions", reordered.get(2).label);
        // Original list never mutated
        assertEquals("bio", original.get(0).label);

        // CuratedCardStack -> also promoted
        @SuppressWarnings("unchecked")
        List<FakePage> curated = TinderDistanceOrder.rotateEssentialsFirstInternal(
                original, new FakeCloudConfig(FakeTappySource.CuratedCardStack));
        assertEquals("dist", curated.get(0).label);

        // ProfilePreview -> untouched
        @SuppressWarnings("unchecked")
        List<FakePage> ignored = TinderDistanceOrder.rotateEssentialsFirstInternal(
                original, new FakeCloudConfig(FakeTappySource.ProfilePreview));
        assertEquals("bio", ignored.get(0).label);
    }

    @Test
    public void versionBadgeAppendsOnceAndRespectsAppliedState() {
        assertEquals("17.45.0", TinderHooks.appendVersionBadge("17.45.0"));
        TinderSettings.markApplied(TinderPatchFeature.VERSION_WATERMARK.featureId);
        assertEquals("17.45.0 · Tinder X0R", TinderHooks.appendVersionBadge("17.45.0"));
        assertEquals("17.45.0 · Tinder X0R", TinderHooks.appendVersionBadge("17.45.0 · Tinder X0R"));
    }

    @Test
    public void consentPromptBlocksAutomaticPopupButPreservesManualSettingsNavigation() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TinderSettings.initForTests(prefs);
        TinderSettings.markApplied(TinderPatchFeature.DISABLE_CONSENT_PROMPT.featureId);
        // Default OFF -> never blocks
        assertFalse(TinderHooks.shouldBlockConsentPrompt(false));
        assertFalse(TinderHooks.shouldBlockConsentPrompt(true));

        // Enabled ON -> blocks automatic popup, still allows manual Settings navigation
        TinderSettings.setFeatureEnabled(TinderPatchFeature.DISABLE_CONSENT_PROMPT, true);
        assertTrue(TinderHooks.shouldBlockConsentPrompt(false));
        assertFalse(TinderHooks.shouldBlockConsentPrompt(true));
    }

    @Test
    public void signatureSpoofingRespectsOwnPackageAndStrictUidIsolation() {
        PackageInfo own = new PackageInfo();
        own.packageName = "com.tinder";
        // Before init (ownPackageName == null), no package matches without UID
        assertFalse(TinderSignature.isOwnPackageInfo(own));

        TinderSignature.setOwnPackageNameForTests("com.tinder");
        PackageInfo gms = new PackageInfo();
        gms.packageName = "com.google.android.gms";
        PackageInfo vending = new PackageInfo();
        vending.packageName = "com.android.vending";

        assertTrue(TinderSignature.isOwnPackageInfo(own));
        assertFalse(TinderSignature.isOwnPackageInfo(gms));
        assertFalse(TinderSignature.isOwnPackageInfo(vending));
        assertFalse(TinderSignature.isOwnPackageInfo(null));

        // Strict UID check: even if packageName matches, mismatched UID > 0 must NOT spoof
        PackageInfo foreignUidSamePkg = new PackageInfo();
        foreignUidSamePkg.packageName = "com.tinder";
        foreignUidSamePkg.applicationInfo = new ApplicationInfo();
        foreignUidSamePkg.applicationInfo.uid = 10999; // Process.myUid() is 0 in JVM stub -> mismatch
        assertFalse(TinderSignature.isOwnPackageInfo(foreignUidSamePkg));
    }

    @Test
    public void vaultStoreNotesSanitizeBiDiEnforceCapAndSupportCrud() {
        FakeSharedPreferences vaultPrefs = new FakeSharedPreferences();
        TinderVaultStore.initForTests(vaultPrefs);

        assertFalse(TinderVaultStore.addNote("   ", "Tag", "Body"));
        assertTrue(TinderVaultStore.addNote("Minh\u202EAnh\u0007", "Coffee\u2066", "Likes indie\u202D & pho"));
        List<TinderVaultStore.MatchNote> list = TinderVaultStore.getNotes();
        assertEquals(1, list.size());
        assertEquals("MinhAnh", list.get(0).name);
        assertEquals("Coffee", list.get(0).tag);
        assertEquals("Likes indie & pho", list.get(0).body);

        assertTrue(TinderVaultStore.deleteNote(list.get(0).id));
        assertTrue(TinderVaultStore.getNotes().isEmpty());

        for (int i = 0; i < 105; i++) {
            assertTrue(TinderVaultStore.addNote("Match " + i, "", "Note " + i));
        }
        assertEquals(TinderVaultStore.MAX_NOTES, TinderVaultStore.getNotes().size());
        assertEquals("Match 104", TinderVaultStore.getNotes().get(0).name);
        TinderVaultStore.clearNotes();
        assertTrue(TinderVaultStore.getNotes().isEmpty());
    }

    @Test
    public void vaultStoreOpenersAndDailySwipeGuardMilestonesWork() {
        FakeSharedPreferences settingsPrefs = new FakeSharedPreferences();
        FakeSharedPreferences vaultPrefs = new FakeSharedPreferences();
        TinderSettings.initForTests(settingsPrefs);
        TinderVaultStore.initForTests(vaultPrefs);
        TinderSettings.markApplied(TinderPatchFeature.DAILY_SWIPE_GUARD.featureId);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.DAILY_SWIPE_GUARD, true);

        // Openers CRUD + deduplication + bilingual built-ins
        assertFalse(TinderVaultStore.getBuiltInOpeners(true).isEmpty());
        assertFalse(TinderVaultStore.getBuiltInOpeners(false).isEmpty());
        assertTrue(TinderVaultStore.addCustomOpener("Coffee or ramen?"));
        assertTrue(TinderVaultStore.addCustomOpener("Coffee or ramen?"));
        assertEquals(1, TinderVaultStore.getCustomOpeners().size());
        assertTrue(TinderVaultStore.removeCustomOpener(0));
        assertTrue(TinderVaultStore.getCustomOpeners().isEmpty());

        // Swipe Guard cap clamping, 80%/100% single-fire milestones, and +25 snooze
        TinderVaultStore.setDailySwipeCap(5);
        assertEquals(TinderVaultStore.MIN_DAILY_SWIPE_CAP, TinderVaultStore.getDailySwipeCap());
        TinderVaultStore.setDailySwipeCap(50);
        assertEquals(50, TinderVaultStore.getEffectiveDailySwipeLimit());
        assertEquals(0, TinderVaultStore.evaluateSwipeGuardMilestone(39));
        assertEquals(80, TinderVaultStore.evaluateSwipeGuardMilestone(40));
        assertEquals(0, TinderVaultStore.evaluateSwipeGuardMilestone(42)); // already alerted 80% today
        assertEquals(100, TinderVaultStore.evaluateSwipeGuardMilestone(50));
        assertEquals(0, TinderVaultStore.evaluateSwipeGuardMilestone(55)); // already alerted 100% today

        int snoozed = TinderVaultStore.snoozeDailySwipeLimit();
        assertEquals(75, snoozed);
        assertEquals(75, TinderVaultStore.getEffectiveDailySwipeLimit());
        assertEquals("Snoozing must re-arm 100% alert at extended cap",
                100, TinderVaultStore.evaluateSwipeGuardMilestone(75));
    }

    @Test
    public void orientationModeRoundTripsAndClampsInJsonBackup() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TinderSettings.initForTests(prefs);
        TinderSettings.setOrientationMode(TinderSettings.ORIENT_FULL_SENSOR);
        assertEquals(TinderSettings.ORIENT_FULL_SENSOR, TinderSettings.getOrientationMode());

        String json = TinderSettings.exportJson();
        assertTrue(json.contains(TinderSettings.KEY_ORIENTATION_MODE));
        TinderSettings.setOrientationMode(TinderSettings.ORIENT_PORTRAIT);
        assertTrue(TinderSettings.importJson(json));
        assertEquals(TinderSettings.ORIENT_FULL_SENSOR, TinderSettings.getOrientationMode());

        // Out-of-range values clamp cleanly
        assertTrue(TinderSettings.importJson("{\"schema\":\"zaxor-tinder-settings-v1\",\"tinder_orientation_mode\":99}"));
        assertEquals(TinderSettings.ORIENT_FULL_SENSOR, TinderSettings.getOrientationMode());
    }

    @Test
    public void wavePFeaturesSessionTimerAndGlobalLocaleImportWork() {
        FakeSharedPreferences prefs = new FakeSharedPreferences();
        TinderSettings.initForTests(prefs);

        // Session break timer threshold clamping & evaluation
        TinderSettings.setSessionTimerMinutes(5);
        assertEquals(10, TinderSettings.getSessionTimerMinutes());
        TinderSettings.setSessionTimerMinutes(240);
        assertEquals(120, TinderSettings.getSessionTimerMinutes());
        TinderSettings.setSessionTimerMinutes(30);
        assertFalse(TinderWindowController.shouldTriggerSessionBreak(29 * 60_000L, 30));
        assertTrue(TinderWindowController.shouldTriggerSessionBreak(30 * 60_000L, 30));

        // JSON backup preserves session timer & global Aurora locale codes while rejecting junk
        String json = "{\"schema\":\"zaxor-tinder-settings-v1\",\"tinder_language\":\"ja\",\"tinder_session_timer_min\":45}";
        assertTrue(TinderSettings.importJson(json));
        assertEquals("ja", TinderSettings.getLanguage());
        assertEquals(45, TinderSettings.getSessionTimerMinutes());

        assertTrue(TinderSettings.importJson("{\"schema\":\"zaxor-tinder-settings-v1\",\"tinder_language\":\"invalid_xyz\"}"));
        assertEquals("ja", TinderSettings.getLanguage());

        // GmsCore / MicroG-RE helpers stay no-op unless bundled at patch time
        assertEquals(2, TinderSignature.gmsAvailability(2));
        assertTrue(TinderSignature.shouldBypassPlatformCredentialManager(true));
        TinderSignature.setGmscoreVendor("app.revanced");
        TinderSignature.setGmscoreBundled(true);
        assertEquals(0, TinderSignature.gmsAvailability(2));
        assertFalse(TinderSignature.shouldBypassPlatformCredentialManager(true));
        assertTrue(TinderSignature.isGmscoreBundled());
    }

    @Test
    public void waveRProxyRouterBrightnessAndFontScaleWorkCleanly() throws Exception {
        FakeSharedPreferences sp = new FakeSharedPreferences();
        TinderSettings.initForTests(sp);
        TinderSettings.markApplied(TinderPatchFeature.PER_APP_PROXY_ROUTER.featureId);
        TinderSettings.setFeatureEnabled(TinderPatchFeature.PER_APP_PROXY_ROUTER, true);
        TinderProxyRouter.configure("socks", "10.0.0.9", 9050);
        List<java.net.Proxy> ext = TinderProxyRouter.resolveForUri(new java.net.URI("https://api.gotinder.com/"), null);
        assertEquals(java.net.Proxy.Type.SOCKS, ext.get(0).type());
        List<java.net.Proxy> local = TinderProxyRouter.resolveForUri(new java.net.URI("http://127.0.0.1:8080/"), null);
        assertEquals(java.net.Proxy.NO_PROXY, local.get(0));

        TinderSettings.setBrightnessPct(120);
        assertEquals(100, TinderSettings.getBrightnessPct());
        TinderSettings.setBrightnessPct(10);
        assertEquals(50, TinderSettings.getBrightnessPct());
        TinderSettings.setFontScalePct(160);
        assertEquals(130, TinderSettings.getFontScalePct());
        TinderSettings.setFontScalePct(40);
        assertEquals(85, TinderSettings.getFontScalePct());
    }

    @Test
    public void urlCleanerPreservesOneLinkAuthTokensAndFragmentQueriesWhileCleaningAuthorPath() {
        // OneLink auth URL carrying token + af_dp must be preserved completely intact
        String oneLinkAuth = "https://tinder.onelink.me/9K8a?token=abc123&af_dp=tinder%3A%2F%2Flogin&pid=email";
        assertEquals(oneLinkAuth, TinderUrlCleaner.sanitizeUrl(oneLinkAuth));

        // Segment boundary: /author must NOT match /auth and should strip tracking params
        assertFalse(TinderUrlCleaner.isAuthUrl("https://tinder.com/author?utm_source=x"));
        assertEquals("https://tinder.com/author", TinderUrlCleaner.sanitizeUrl("https://tinder.com/author?utm_source=x"));

        // Auth path segments like /signin and /email-login stay protected
        assertTrue(TinderUrlCleaner.isAuthUrl("https://tinder.com/signin?utm_source=x"));
        assertTrue(TinderUrlCleaner.isAuthUrl("https://tinder.com/email-login?code_challenge=xyz"));

        // '?' inside SPA #fragment must NOT be mangled
        String spaFrag = "https://tinder.com/app#profile?utm_source=test";
        assertEquals(spaFrag, TinderUrlCleaner.sanitizeUrl(spaFrag));
    }
}
