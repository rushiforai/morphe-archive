package me.toidicakhia.extension.locket.privacy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketComposeBridge;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

class LocketAccountPrivacyTest {

    private enum FakeSettingsRow {
        PHONE, EMAIL, EDIT_NAME, BIRTHDAY
    }

    public static final class FakeSnapshotIntState {
        int value;
        int readCount;
        int writeCount;

        public int h() {
            readCount++;
            return value;
        }

        public void i(int newValue) {
            writeCount++;
            value = newValue;
        }
    }

    private boolean savedApplied;

    @BeforeEach
    void setUp() throws Exception {
        savedApplied = LocketSettings.isApplied("hideAccountDetails");
        resetComposeBridgeForTest();
        setPausedForTest(null);
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", null);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (savedApplied) {
            LocketSettings.markApplied("hideAccountDetails");
        } else {
            LocketSettings.unmarkApplied("hideAccountDetails");
        }
        setPausedForTest(null);
        setPreferencesField("appContext", null);
        setPreferencesField("cachedPreferences", null);
        resetComposeBridgeForTest();
    }

    @Test
    void identifiesPhoneEmailAndEditNameRowKinds() {
        assertTrue(LocketAccountPrivacy.isSensitiveRowKind(FakeSettingsRow.PHONE));
        assertTrue(LocketAccountPrivacy.isSensitiveRowKind(FakeSettingsRow.EMAIL));
        assertTrue(LocketAccountPrivacy.isSensitiveRowKind(FakeSettingsRow.EDIT_NAME));
        assertFalse(LocketAccountPrivacy.isSensitiveRowKind(FakeSettingsRow.BIRTHDAY));
        assertFalse(LocketAccountPrivacy.isSensitiveRowKind("PHONE"));
        assertFalse(LocketAccountPrivacy.isSensitiveRowKind("EDIT_NAME"));
        assertFalse(LocketAccountPrivacy.isSensitiveRowKind(null));
    }

    @Test
    void masksPhoneEmailAndNameOnlyWhenActiveAndNonBlank() {
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, "user@example.com", true));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.PHONE, "+84 912 345 678", true));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.PHONE, "0912345678", true));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EDIT_NAME, "Akira", true));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskProfileHeaderName("Akira", true));

        // Blank/null preserved so "Add email" / "Add phone" / fallback name stay intact
        assertEquals("", LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, "", true));
        assertEquals("   ", LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.PHONE, "   ", true));
        assertNull(LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, null, true));
        assertEquals("", LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EDIT_NAME, "", true));
        assertEquals("  ", LocketAccountPrivacy.maskProfileHeaderName("  ", true));
        assertNull(LocketAccountPrivacy.maskProfileHeaderName(null, true));

        // Inactive or non-sensitive rows pass through unchanged
        assertEquals("user@example.com",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, "user@example.com", false));
        assertEquals("Akira",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EDIT_NAME, "Akira", false));
        assertEquals("Akira",
                LocketAccountPrivacy.maskProfileHeaderName("Akira", false));
        assertEquals("2000-01-01",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.BIRTHDAY, "2000-01-01", true));
    }

    @Test
    void publicHookShortCircuitsNonSensitiveRowsAndObeysActiveAndMasterPauseState() throws Exception {
        FakeSnapshotIntState fakeSettingsTick = new FakeSnapshotIntState();
        setSettingsTickStateForTest(fakeSettingsTick);

        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        setPreferencesField("cachedPreferences", prefs);

        // (a) Non-sensitive rows short-circuit before observing the Compose settings tick
        assertEquals("2000-01-01", LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.BIRTHDAY, "2000-01-01"));
        assertEquals("+84 912 345 678", LocketAccountPrivacy.maskSettingsRowValue("PHONE", "+84 912 345 678"));
        assertEquals("Akira", LocketAccountPrivacy.maskSettingsRowValue("EDIT_NAME", "Akira"));
        assertEquals("user@example.com", LocketAccountPrivacy.maskSettingsRowValue(null, "user@example.com"));
        assertEquals(0, fakeSettingsTick.readCount);

        // (b) Sensitive rows & profile header observe the settings tick and obey HIDE_ACCOUNT_DETAILS.isActive()
        LocketSettings.unmarkApplied("hideAccountDetails");
        prefs.edit()
                .putBoolean(LocketSettings.HIDE_ACCOUNT_DETAILS.key(), true)
                .putBoolean(LocketSettings.PAUSED.key(), false)
                .apply();
        assertEquals("user@example.com",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, "user@example.com"));
        assertEquals("Akira",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EDIT_NAME, "Akira"));
        assertEquals("Akira", LocketAccountPrivacy.maskProfileHeaderName("Akira"));
        assertEquals(3, fakeSettingsTick.readCount);

        // Applied + setting disabled -> pass through unchanged
        LocketSettings.markHideAccountDetailsPatchApplied();
        prefs.edit().putBoolean(LocketSettings.HIDE_ACCOUNT_DETAILS.key(), false).apply();
        assertEquals("user@example.com",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, "user@example.com"));
        assertEquals("Akira", LocketAccountPrivacy.maskProfileHeaderName("Akira"));
        assertEquals(5, fakeSettingsTick.readCount);

        // Applied + setting enabled + not paused -> masks non-blank email/phone/name, preserves blank/null
        prefs.edit().putBoolean(LocketSettings.HIDE_ACCOUNT_DETAILS.key(), true).apply();
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, "user@example.com"));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.PHONE, "+84 912 345 678"));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EDIT_NAME, "Akira"));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskProfileHeaderName("Akira"));
        assertEquals("", LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, ""));
        assertNull(LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.PHONE, null));
        assertNull(LocketAccountPrivacy.maskProfileHeaderName(null));
        assertEquals(12, fakeSettingsTick.readCount);

        // Master Pause enabled -> unmasks immediately even when toggle is enabled
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), true).apply();
        assertEquals("user@example.com",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EMAIL, "user@example.com"));
        assertEquals("+84 912 345 678",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.PHONE, "+84 912 345 678"));
        assertEquals("Akira",
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EDIT_NAME, "Akira"));
        assertEquals("Akira", LocketAccountPrivacy.maskProfileHeaderName("Akira"));
        assertEquals(16, fakeSettingsTick.readCount);

        // Master Pause cleared -> masks again
        prefs.edit().putBoolean(LocketSettings.PAUSED.key(), false).apply();
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskSettingsRowValue(FakeSettingsRow.EDIT_NAME, "Akira"));
        assertEquals(LocketAccountPrivacy.MASKED_PLACEHOLDER,
                LocketAccountPrivacy.maskProfileHeaderName("Akira"));
        assertEquals(18, fakeSettingsTick.readCount);
    }

    @Test
    void invalidateAdvancesSettingsTickSafely() {
        int before = LocketComposeBridge.observeSettingsTick();
        assertDoesNotThrow(() -> LocketAccountPrivacy.invalidate(null));
        assertEquals(before + 1, LocketComposeBridge.observeSettingsTick());
    }

    private static void setPreferencesField(String name, Object value) throws Exception {
        ReflectField field = Reflect.declaredField(LocketPreferences.class, name);
        field.set(null, value);
    }

    private static void setPausedForTest(Boolean value) throws Exception {
        ReflectMethod setter = Reflect.declaredMethod(LocketSettings.class, "setPausedForTest", Boolean.class);
        setter.invoke(null, value);
    }

    private static void resetComposeBridgeForTest() throws Exception {
        ReflectMethod reset = Reflect.declaredMethod(LocketComposeBridge.class, "resetForTest");
        reset.invoke(null);
    }

    private static void setSettingsTickStateForTest(Object state) throws Exception {
        ReflectMethod setter = Reflect.declaredMethod(LocketComposeBridge.class, "setSettingsTickStateForTest", Object.class);
        setter.invoke(null, state);
    }
}
