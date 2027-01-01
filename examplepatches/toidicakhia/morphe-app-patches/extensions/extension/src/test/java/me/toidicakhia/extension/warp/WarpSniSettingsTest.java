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
package me.toidicakhia.extension.warp;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class WarpSniSettingsTest {

    @AfterEach
    void tearDown() throws Exception {
        setBuildDefaultHostname(null);
    }

    @Test
    void normalizeHostnameAcceptsValidHostnames() {
        assertEquals("www.cloudflare.com", WarpSniRuntime.normalizeHostname("www.cloudflare.com"));
        assertEquals("www.cloudflare.com", WarpSniRuntime.normalizeHostname("  WWW.CloudFlare.COM  "));
        assertEquals("cdnjs.cloudflare.com", WarpSniRuntime.normalizeHostname("cdnjs.cloudflare.com"));
        assertEquals("a-b.c-d.example", WarpSniRuntime.normalizeHostname("a-b.c-d.example"));
        assertEquals("localhost", WarpSniRuntime.normalizeHostname("localhost"));
        // Exactly 30 characters is the MASQUE SNI slot limit.
        assertEquals("aaaaaaaaaa.bbbbbbbbbb.ccccc123",
                WarpSniRuntime.normalizeHostname("aaaaaaaaaa.bbbbbbbbbb.ccccc123"));
    }

    @Test
    void normalizeHostnameRejectsInvalidHostnames() {
        assertNull(WarpSniRuntime.normalizeHostname(null));
        assertNull(WarpSniRuntime.normalizeHostname(""));
        assertNull(WarpSniRuntime.normalizeHostname("   "));
        // 31 characters exceeds the slot limit.
        assertNull(WarpSniRuntime.normalizeHostname("aaaaaaaaaa.bbbbbbbbbb.ccccc1234"));
        assertNull(WarpSniRuntime.normalizeHostname("-bad.com"));
        assertNull(WarpSniRuntime.normalizeHostname("bad-.com"));
        assertNull(WarpSniRuntime.normalizeHostname("bad..com"));
        assertNull(WarpSniRuntime.normalizeHostname(".bad.com"));
        assertNull(WarpSniRuntime.normalizeHostname("bad.com."));
        assertNull(WarpSniRuntime.normalizeHostname("bad_host.com"));
        assertNull(WarpSniRuntime.normalizeHostname("bad host.com"));
        assertNull(WarpSniRuntime.normalizeHostname("bad/host.com"));
    }

    @Test
    void normalizeHostnameIsLocaleIndependent() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            // Turkish lowercasing maps 'I' to a dotless 'i'; hostnames must not
            // depend on the device locale (the patcher side validates with
            // locale-invariant lowercasing).
            assertEquals("imagedelivery.net", WarpSniRuntime.normalizeHostname("IMAGEDELIVERY.NET"));
            assertEquals("cdnjs.cloudflare.com", WarpSniRuntime.normalizeHostname("CDNJS.CLOUDFLARE.COM"));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    void buildDefaultFallbackIsCached() throws Exception {
        setBuildDefaultHostname(null);

        // No context means APK detection cannot run and the fallback applies.
        // It must be cached so reopening the settings row/dialog does not
        // redo the APK lookup on the UI thread every time.
        assertEquals("www.cloudflare.com", WarpSniRuntime.getBuildDefaultHostname(null));
        assertEquals("www.cloudflare.com", buildDefaultHostname());
    }

    @Test
    void customHostnameIsSeparateFromEffectiveHostname() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();

        // Nothing saved: there is no custom hostname (the dialog starts
        // blank and shows the build default as the hint), while the
        // effective hostname shown in the settings row is the build default.
        assertNull(WarpSniRuntime.getCustomHostname(prefs));
        assertEquals("", WarpSniSettings.initialDialogText(WarpSniRuntime.getCustomHostname(prefs)));
        assertEquals("build.example.com",
                WarpSniRuntime.getConfiguredHostname(prefs, "build.example.com"));

        WarpSniRuntime.saveCustomHostname(prefs, "CDNJS.cloudflare.com");
        assertEquals("cdnjs.cloudflare.com", WarpSniRuntime.getCustomHostname(prefs));
        assertEquals("cdnjs.cloudflare.com",
                WarpSniSettings.initialDialogText(WarpSniRuntime.getCustomHostname(prefs)));
        assertEquals("cdnjs.cloudflare.com",
                WarpSniRuntime.getConfiguredHostname(prefs, "build.example.com"));

        // Reset (saving null) clears the custom hostname and restores the
        // build default as the effective hostname.
        WarpSniRuntime.saveCustomHostname(prefs, null);
        assertNull(WarpSniRuntime.getCustomHostname(prefs));
        assertEquals("build.example.com",
                WarpSniRuntime.getConfiguredHostname(prefs, "build.example.com"));
    }

    @Test
    void invalidStoredHostnameIsIgnored() {
        InMemorySharedPreferences prefs = new InMemorySharedPreferences();
        prefs.edit().putString("custom_sni_hostname", "bad_host").commit();

        assertNull(WarpSniRuntime.getCustomHostname(prefs));
        assertEquals("build.example.com",
                WarpSniRuntime.getConfiguredHostname(prefs, "build.example.com"));
    }

    @Test
    void dialogRejectsInvalidButAcceptsBlankInput() {
        // Blank means "use the build default", like the Reset button.
        assertFalse(WarpSniSettings.shouldRejectInput(""));
        assertFalse(WarpSniSettings.shouldRejectInput("   "));
        assertFalse(WarpSniSettings.shouldRejectInput("Valid.example.com"));
        assertFalse(WarpSniSettings.shouldRejectInput("  valid.example.com  "));

        assertTrue(WarpSniSettings.shouldRejectInput("-bad.com"));
        assertTrue(WarpSniSettings.shouldRejectInput("bad_host.com"));
        assertTrue(WarpSniSettings.shouldRejectInput("aaaaaaaaaa.bbbbbbbbbb.ccccc1234"));
    }

    @Test
    void restartAppWithoutActivityDoesNothing() {
        // No activity means no launch intent to restart with; the caller
        // falls back to telling the user to restart WARP manually.
        assertFalse(WarpSniSettings.restartApp(null));
    }

    @Test
    void codeSiteEncodingMatchesLengthsWrittenByThePatcher() throws Exception {
        // Length immediates the runtime re-patches into libwarp_mobile.so
        // after the user saves a custom SNI; these bytes must match the
        // encodings the patcher verifies against the original library.
        assertArrayEquals(new byte[] {(byte) 0xAD, 0x02, (byte) 0x80, 0x52},
                encodeCodeSite("ARM64", 13, 21));
        assertArrayEquals(new byte[] {21, 0x27}, encodeCodeSite("THUMB_MOVS8", 7, 21));
        assertArrayEquals(new byte[] {0x4F, (byte) 0xF0, 21, 3},
                encodeCodeSite("THUMB_MOVW", 3, 21));
        assertArrayEquals(new byte[] {(byte) 0xBA, 21, 0, 0, 0},
                encodeCodeSite("X86", 0xBA, 21));
        assertArrayEquals(new byte[] {(byte) 0xB8, 21, 0, 0, 0},
                encodeCodeSite("X8664", 0xB8, 21));
        assertArrayEquals(new byte[] {0x41, (byte) 0xBF, 21, 0, 0, 0},
                encodeCodeSite("X8664_REX", 0xBF, 21));
    }

    private static byte[] encodeCodeSite(String kindField, int register, int length) throws Exception {
        ReflectField kind = Reflect.declaredField(WarpSniRuntime.class, kindField);
        Class<?> siteClass = Reflect.loadClass("me.toidicakhia.extension.warp.WarpSniRuntime$CodeSite");
        ReflectConstructor siteConstructor = Reflect.constructor(siteClass, long.class, int.class, int.class);
        Object site = siteConstructor.newInstance(0L, kind.getInt(null), register);
        ReflectMethod encode = Reflect.declaredMethod(WarpSniRuntime.class, "encodeCodeSite", siteClass, int.class);
        return (byte[]) encode.invoke(null, site, length);
    }

    private static String buildDefaultHostname() throws Exception {
        ReflectField field = Reflect.declaredField(WarpSniRuntime.class, "buildDefaultHostname");
        return (String) field.get(null);
    }

    private static void setBuildDefaultHostname(String value) throws Exception {
        ReflectField field = Reflect.declaredField(WarpSniRuntime.class, "buildDefaultHostname");
        field.set(null, value);
    }
}
