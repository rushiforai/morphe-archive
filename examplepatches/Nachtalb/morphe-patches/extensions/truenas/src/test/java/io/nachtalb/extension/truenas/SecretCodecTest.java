package io.nachtalb.extension.truenas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.security.GeneralSecurityException;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class SecretCodecTest {
    private static final String API_KEY = "1-abcDEF0123456789abcDEF0123456789abcDEF0123456789abcDEF0123456789";

    private static SecretKey newKey() throws GeneralSecurityException {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        return generator.generateKey();
    }

    @Test
    public void roundTripHidesThePlainText() throws Exception {
        SecretKey key = newKey();
        String stored = SecretCodec.encrypt(key, API_KEY);

        assertTrue(SecretCodec.isEncrypted(stored));
        assertFalse(stored.contains(API_KEY));
        assertNotEquals(stored, SecretCodec.encrypt(key, API_KEY));
        assertEquals(API_KEY, SecretCodec.decrypt(key, stored));
    }

    @Test
    public void plainTextIsNotMistakenForEncrypted() {
        assertFalse(SecretCodec.isEncrypted(API_KEY));
    }

    @Test
    public void wrongKeyOrTamperedValueIsRejected() throws Exception {
        String stored = SecretCodec.encrypt(newKey(), API_KEY);

        assertThrows(GeneralSecurityException.class, () -> SecretCodec.decrypt(newKey(), stored));
        assertThrows(GeneralSecurityException.class,
                () -> SecretCodec.decrypt(newKey(), SecretCodec.PREFIX + "not base64!"));
        assertThrows(GeneralSecurityException.class,
                () -> SecretCodec.decrypt(newKey(), SecretCodec.PREFIX + "AAAA"));
    }
}
