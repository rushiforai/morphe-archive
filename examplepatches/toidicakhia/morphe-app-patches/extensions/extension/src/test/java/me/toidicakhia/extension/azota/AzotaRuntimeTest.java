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
package me.toidicakhia.extension.azota;

import android.app.Activity;
import android.content.Intent;
import android.net.AzotaTestUri;
import android.net.Uri;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AzotaRuntimeTest {

    @BeforeEach
    void setUp() {
        AzotaRuntime.resetForTest();
    }

    @AfterEach
    void tearDown() {
        AzotaRuntime.resetForTest();
    }

    @Test
    void defaultBuildPatchFlagsOnlySetPairIp() {
        assertEquals(AzotaRuntime.BUILD_FLAG_PAIRIP, AzotaRuntime.getBuildPatchFlags());
        assertFalse(AzotaRuntime.isFirebaseCertSpoofApplied());
    }

    @Test
    void detectMicroGVendorPackageFindsSuffixMetaDataKey() {
        Map<String, String> meta = Map.of("app.revanced.MICROG_PACKAGE_NAME", "app.revanced.android.gms");
        assertEquals("app.revanced.android.gms", AzotaRuntime.detectMicroGVendorPackage(meta));
        assertNull(AzotaRuntime.detectMicroGVendorPackage(Map.of("other.key", "val")));
    }

    @Test
    void deepLinkUriMatcherAcceptsPatchesSettingsFlagOnly() {
        assertTrue(AzotaRuntime.isPatchesSettingsUri("azotastudent", "open", "1"));
        assertTrue(AzotaRuntime.isPatchesSettingsUri("AZOTASTUDENT", "OPEN", "true"));
        assertFalse(AzotaRuntime.isPatchesSettingsUri("azotastudent", "open", "0"));
        assertFalse(AzotaRuntime.isPatchesSettingsUri("https", "student2.azota.vn", "1"));
    }

    @Test
    void stringsHonorNotice7cAndExactCreditsMetadata() {
        AzotaStrings en = AzotaStrings.forLanguage("en");
        AzotaStrings vi = AzotaStrings.forLanguage("vi");
        assertEquals("Patches Settings", en.entryTitle);
        assertEquals("Cài đặt bản vá", vi.entryTitle);
        assertFalse(en.sheetTitle.toLowerCase(Locale.ROOT).contains("morphe"));
        assertFalse(vi.sheetTitle.toLowerCase(Locale.ROOT).contains("morphe"));
        assertEquals("toidicakhia", AzotaStrings.AUTHOR);
        assertEquals("https://discord.gg/evvcz7Muyj", AzotaStrings.DISCORD_URL);
        assertEquals("https://ko-fi.com/toidicakhia", AzotaStrings.KOFI_URL);
        assertEquals("GPL-3.0", AzotaStrings.LICENSE);
        assertTrue(en.disclaimer.contains("official repository"));
        assertFalse(vi.disclaimer.isBlank());
    }

    @Test
    void handleIntentOpensSettingsForValidDeepLinkAndDedupsSameIntent() throws Exception {
        Activity activity = allocate(Activity.class);
        List<Activity> opened = new ArrayList<>();
        AzotaRuntime.setSettingsOpener(opened::add);

        Intent valid = new StubIntent(new AzotaTestUri(true, "azotastudent", "open", Map.of("patches_settings", "1")));
        assertTrue(AzotaRuntime.handleIntent(activity, valid));
        assertEquals(1, opened.size());
        assertSame(activity, opened.get(0));

        // Same Intent instance must be ignored on replay
        assertFalse(AzotaRuntime.handleIntent(activity, valid));
        assertEquals(1, opened.size());
    }

    @Test
    void handleIntentRejectsWrongSchemeHostAndOpaqueUrisWithoutThrowing() throws Exception {
        Activity activity = allocate(Activity.class);
        List<Activity> opened = new ArrayList<>();
        AzotaRuntime.setSettingsOpener(opened::add);

        assertFalse(AzotaRuntime.handleIntent(activity, null));
        assertFalse(AzotaRuntime.handleIntent(activity, new StubIntent(null)));
        assertFalse(AzotaRuntime.handleIntent(activity,
                new StubIntent(new AzotaTestUri(true, "https", "open", Map.of("patches_settings", "1")))));
        assertFalse(AzotaRuntime.handleIntent(activity,
                new StubIntent(new AzotaTestUri(true, "azotastudent", "other", Map.of("patches_settings", "1")))));
        assertFalse(AzotaRuntime.handleIntent(activity,
                new StubIntent(new AzotaTestUri(true, "azotastudent", "open", Map.of("patches_settings", "0")))));

        // Opaque URIs throw UnsupportedOperationException if getQueryParameter() is called before guards
        assertFalse(AzotaRuntime.handleIntent(activity, new StubIntent(new AzotaTestUri(false, "mailto", null, null))));
        assertFalse(AzotaRuntime.handleIntent(activity, new StubIntent(new AzotaTestUri(false, "tel", null, null))));
        assertFalse(AzotaRuntime.handleIntent(activity, new StubIntent(new AzotaTestUri(false, "azotastudent", null, null))));
        assertEquals(0, opened.size());
    }

    private static final class StubIntent extends Intent {
        private final Uri data;

        StubIntent(Uri data) {
            this.data = data;
        }

        @Override
        public Uri getData() {
            return data;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocate(Class<T> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocate = unsafeClass.getMethod("allocateInstance", Class.class);
        return (T) allocate.invoke(unsafe, type);
    }
}
