/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Collections;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Secrets at rest: an AI key, V2Ray links and the local proxy's password, and private proxy lists
 * are sealed with a Keystore AES-GCM key. A value saved before is read as it was and sealed in its
 * place; without a Keystore it stays as it is; a sealed value that won't open reads as unset.
 * Robolectric has no Keystore, so the sealed path runs on software keys handed in the same way.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class SecretPrefsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private static final String PREFS = "hushtelegram_secret_prefs_test";

    /** Software keys standing in for the Keystore's. */
    static final class SoftwareKeys implements SecretPrefs.Keys {
        final SecretKey sealing;
        final SecretKey binding;

        SoftwareKeys() throws Exception {
            KeyGenerator aes = KeyGenerator.getInstance("AES");
            aes.init(256);
            sealing = aes.generateKey();
            byte[] hmac = new byte[32];
            new SecureRandom().nextBytes(hmac);
            binding = new SecretKeySpec(hmac, "HmacSHA256");
        }

        @Override public SecretKey sealing(boolean make) { return sealing; }
        @Override public SecretKey binding(boolean make) { return binding; }
    }

    /** A Keystore that holds no key yet and notes each time it's asked to make one. */
    static final class EmptyKeys implements SecretPrefs.Keys {
        int made;

        @Override public SecretKey sealing(boolean make) {
            if (make) made++;
            return null;
        }

        @Override public SecretKey binding(boolean make) {
            if (make) made++;
            return null;
        }
    }

    private final SecretPrefs.Keys realKeys = SecretPrefs.keys;

    @Before public void setUp() {
        OutsideTranslate.resetForTests();
        V2RayProxies.resetForTests();
    }

    @After public void restore() {
        SecretPrefs.keys = realKeys;
        prefs().edit().clear().commit();
        OutsideTranslate.saveService("", "", "");
        OutsideTranslate.resetForTests();
        V2RayProxies.Stored.LINKS.resetToDefault();
        V2RayProxies.Stored.LOCAL.resetToDefault();
        FreeProxies.Stored.LISTS.resetToDefault();
        V2RayProxies.resetForTests();
    }

    private static SharedPreferences prefs() {
        return Utils.getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @Test public void withoutAKeystoreValuesStayAsTheyAreAndNothingThrows() {
        assertEquals("sk-secret", SecretPrefs.seal("sk-secret"));
        assertEquals("", SecretPrefs.seal(""));
        assertEquals("sk-secret", SecretPrefs.open("sk-secret"));
        prefs().edit().putString("ai_key", "sk-secret").commit();
        assertEquals("sk-secret", SecretPrefs.read(prefs(), "ai_key"));
        assertEquals("never lost", "sk-secret", prefs().getString("ai_key", ""));
        assertEquals("", SecretPrefs.read(prefs(), "missing"));
        // A value sealed on a phone with a Keystore, read where there's none, is unset rather than an error.
        assertEquals("", SecretPrefs.open(SecretPrefs.PREFIX + "AAAAAAAAAAAAAAAAAAAAAAAAAAAA"));
    }

    @Test public void aSealedValueOpensToWhatWasSavedWithAFreshIvEachTime() throws Exception {
        SecretPrefs.keys = new SoftwareKeys();
        String sealed = SecretPrefs.seal("vless://id@example.com:443");
        assertTrue(sealed.startsWith(SecretPrefs.PREFIX));
        assertFalse(sealed.contains("example.com"));
        assertEquals("vless://id@example.com:443", SecretPrefs.open(sealed));
        String again = SecretPrefs.seal("vless://id@example.com:443");
        assertNotEquals("a new IV for every value", sealed, again);
        assertEquals("vless://id@example.com:443", SecretPrefs.open(again));
        byte[] both = java.util.Base64.getDecoder().decode(sealed.substring(SecretPrefs.PREFIX.length()));
        assertEquals("a 12-byte IV, then the text and a 16-byte tag", SecretPrefs.IV_BYTES + 26 + 16, both.length);
        assertEquals("", SecretPrefs.seal(""));
    }

    @Test public void aValueSavedBeforeSealingIsReadAndSealedInItsPlace() throws Exception {
        SecretPrefs.keys = new SoftwareKeys();
        prefs().edit().putString("ai_key", "sk-secret").commit();
        assertEquals("sk-secret", SecretPrefs.read(prefs(), "ai_key"));
        String stored = prefs().getString("ai_key", "");
        assertTrue(stored.startsWith(SecretPrefs.PREFIX));
        assertEquals("sk-secret", SecretPrefs.read(prefs(), "ai_key"));
        assertEquals("read again it isn't sealed twice", stored, prefs().getString("ai_key", ""));

        V2RayProxies.Stored.LOCAL.save("20123 user pass");
        assertEquals("20123 user pass", SecretPrefs.read(V2RayProxies.Stored.LOCAL));
        assertTrue(V2RayProxies.Stored.LOCAL.get().startsWith(SecretPrefs.PREFIX));
        assertEquals("20123 user pass", SecretPrefs.read(V2RayProxies.Stored.LOCAL));
    }

    @Test public void aSealedValueThatWontOpenReadsAsUnset() throws Exception {
        SecretPrefs.keys = new SoftwareKeys();
        prefs().edit().putString("ai_key", SecretPrefs.seal("sk-secret")).commit();
        // The Keystore's key went, as after a restore onto another phone.
        SecretPrefs.keys = new SoftwareKeys();
        assertEquals("", SecretPrefs.read(prefs(), "ai_key"));
        assertEquals("", SecretPrefs.open(SecretPrefs.PREFIX + "not base64 at all"));
        assertEquals("", SecretPrefs.open(SecretPrefs.PREFIX));
        // Nothing to open with is the same, and opening never makes a key that would take the old one's place.
        EmptyKeys empty = new EmptyKeys();
        SecretPrefs.keys = empty;
        String stored = prefs().getString("ai_key", "");
        assertEquals("", SecretPrefs.read(prefs(), "ai_key"));
        assertEquals("", SecretPrefs.open(stored));
        assertEquals(0, empty.made);
        assertEquals("the sealed value stays for its key", stored, prefs().getString("ai_key", ""));
    }

    @Test public void theAiKeyIsSavedSealedAndReadBack() throws Exception {
        SecretPrefs.keys = new SoftwareKeys();
        assertTrue(OutsideTranslate.saveService("https://ai.example.com/v1", "model", "sk-secret"));
        SharedPreferences saved = Utils.getContext().getSharedPreferences("hushtelegram_outside_translate", Context.MODE_PRIVATE);
        assertTrue(saved.getString("ai_key", "").startsWith(SecretPrefs.PREFIX));
        OutsideTranslate.resetForTests();
        assertEquals("sk-secret", OutsideTranslate.service().key);

        // A key saved by an earlier version still works, and is sealed once read.
        saved.edit().putString("ai_key", "sk-older").commit();
        OutsideTranslate.resetForTests();
        assertEquals("sk-older", OutsideTranslate.service().key);
        assertTrue(saved.getString("ai_key", "").startsWith(SecretPrefs.PREFIX));
    }

    @Test public void v2RayLinksAndOwnProxyListsAreSavedSealedAndReadBack() throws Exception {
        SecretPrefs.keys = new SoftwareKeys();
        assertTrue(V2RayProxies.saveLinks(Collections.singletonList("trojan://pw@one.example.com:443")));
        assertTrue(V2RayProxies.Stored.LINKS.get().startsWith(SecretPrefs.PREFIX));
        assertEquals(Collections.singletonList("trojan://pw@one.example.com:443"), V2RayProxies.pastedLinks());

        assertTrue(FreeProxies.saveLists(Arrays.asList("https://lists.example.com/mine?token=private")));
        assertTrue(FreeProxies.Stored.LISTS.get().startsWith(SecretPrefs.PREFIX));
        assertEquals(Collections.singletonList("https://lists.example.com/mine?token=private"), FreeProxies.ownLists());

        // Lists saved by an earlier version still read, and are sealed once read.
        FreeProxies.Stored.LISTS.save("https://lists.example.com/older");
        assertEquals(Collections.singletonList("https://lists.example.com/older"), FreeProxies.ownLists());
        assertTrue(FreeProxies.Stored.LISTS.get().startsWith(SecretPrefs.PREFIX));
    }

    @Test public void theDuressBindingIsAKeyedHashAndNoneWithoutAKeystore() throws Exception {
        assertNull(SecretPrefs.bind(new byte[32], true));
        SoftwareKeys keys = new SoftwareKeys();
        SecretPrefs.keys = keys;
        byte[] derived = new byte[32];
        Arrays.fill(derived, (byte) 7);
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        mac.init(keys.binding);
        assertArrayEquals(mac.doFinal(derived), SecretPrefs.bind(derived, false));
    }
}
