package dev.jason.gboardpatches.extension.prefs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

@RunWith(RobolectricTestRunner.class)
public final class SecretBoxTest {
    private SecretKey key;

    @Before
    public void setUp() throws Exception {
        key = generateKey();
        SecretBox.setKeyForTests(key);
    }

    @After
    public void tearDown() {
        SecretBox.clearKeyForTests();
    }

    @Test
    public void encryptsUtf8WithRandomIvAndDecryptsItBack() {
        String plaintext = "p@ssword-密碼-\n第二行";

        String first = SecretBox.encrypt(plaintext);
        String second = SecretBox.encrypt(plaintext);

        assertTrue(SecretBox.isEncrypted(first));
        assertTrue(SecretBox.isEncrypted(second));
        assertNotEquals(plaintext, first);
        assertNotEquals(first, second);
        assertEquals(plaintext, SecretBox.decrypt(first));
        assertEquals(plaintext, SecretBox.decrypt(second));
        assertEquals(first, SecretBox.encrypt(first));
    }

    @Test
    public void plaintextAndEmptyValuesPassThroughUnchanged() {
        assertEquals("plain-token", SecretBox.decrypt("plain-token"));
        assertEquals("", SecretBox.decrypt(""));
        assertNull(SecretBox.decrypt(null));
        assertEquals("", SecretBox.encrypt(""));
        assertNull(SecretBox.encrypt(null));
        assertEquals("enc1:already-encrypted", SecretBox.encrypt("enc1:already-encrypted"));
    }

    @Test
    public void malformedCiphertextFallsBackToTheStoredValue() {
        for (String stored : new String[]{
                "enc1:",
                "enc1:not-base64!!",
                "enc1:AAAA",
                "enc1:AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"}) {
            assertEquals(stored, SecretBox.decrypt(stored));
        }
    }

    @Test
    public void wrongKeyFailsClosedWithoutLeakingPlaintext() throws Exception {
        String encrypted = SecretBox.encrypt("credential");
        SecretBox.setKeyForTests(generateKey());

        assertEquals(encrypted, SecretBox.decrypt(encrypted));
    }

    @Test
    public void secretKeyCatalogCoversEveryPersistedCredential() {
        assertTrue(SecretBox.isSecretKey("pref_rce_token"));
        assertTrue(SecretBox.isSecretKey("pref_lan_ftp_password"));
        assertTrue(SecretBox.isSecretKey("pref_web_clipboard_loopback_ingress_token"));
        assertFalse(SecretBox.isSecretKey("pref_rce_url"));
        assertFalse(SecretBox.isSecretKey("pref_lan_ftp_enabled"));
        assertFalse(SecretBox.isSecretKey(null));
    }

    private static SecretKey generateKey() throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        return generator.generateKey();
    }
}
