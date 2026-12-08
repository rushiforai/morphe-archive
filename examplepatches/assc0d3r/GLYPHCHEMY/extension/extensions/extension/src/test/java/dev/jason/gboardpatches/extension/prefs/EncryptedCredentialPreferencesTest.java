package dev.jason.gboardpatches.extension.prefs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import dev.jason.gboardpatches.extension.lanftp.config.LanFtpPreferences;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPreferences;
import dev.zioyre.ramblercustomendpoint.CustomEndpointSettings;

@RunWith(RobolectricTestRunner.class)
public final class EncryptedCredentialPreferencesTest {
    private static final String LOOPBACK_TOKEN =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final String REPLACEMENT_LOOPBACK_TOKEN =
            "fedcba9876543210fedcba9876543210fedcba9876543210fedcba9876543210";

    private Context context;
    private SharedPreferences lanFtp;
    private SharedPreferences webClipboard;
    private SharedPreferences customEndpoint;

    @Before
    public void setUp() throws Exception {
        SecretBox.setKeyForTests(generateKey());
        context = RuntimeEnvironment.getApplication();
        lanFtp = context.getSharedPreferences("test_lan_ftp_encrypted", Context.MODE_PRIVATE);
        webClipboard = context.getSharedPreferences(
                "test_web_clipboard_encrypted", Context.MODE_PRIVATE);
        customEndpoint = context.getSharedPreferences(
                CustomEndpointSettings.PREFS_FILE, Context.MODE_PRIVATE);
        lanFtp.edit().clear().commit();
        webClipboard.edit().clear().commit();
        customEndpoint.edit().clear().commit();
    }

    @After
    public void tearDown() {
        SecretBox.clearKeyForTests();
    }

    @Test
    public void lanFtpReadsEncryptedPasswordAndWritesAnEncryptedReplacement() {
        String encrypted = SecretBox.encrypt("abcdef");
        assertTrue(SecretBox.isEncrypted(encrypted));
        lanFtp.edit()
                .putString(LanFtpPreferences.PREF_KEY_PASSWORD, encrypted)
                .putLong(LanFtpPreferences.PREF_KEY_PASSWORD_REVISION, 7L)
                .commit();

        assertEquals("abcdef", LanFtpPreferences.read(lanFtp).password);
        assertEquals(encrypted, lanFtp.getString(LanFtpPreferences.PREF_KEY_PASSWORD, null));

        assertTrue(LanFtpPreferences.setPassword(lanFtp, "ghijkl"));
        String stored = lanFtp.getString(LanFtpPreferences.PREF_KEY_PASSWORD, null);
        assertTrue(SecretBox.isEncrypted(stored));
        assertNotEquals("ghijkl", stored);
        assertEquals("ghijkl", SecretBox.decrypt(stored));
        assertEquals("ghijkl", LanFtpPreferences.read(lanFtp).password);
        assertEquals(8L, LanFtpPreferences.read(lanFtp).passwordRevision);
    }

    @Test
    public void webClipboardReadsEncryptedLoopbackTokenAndWritesAnEncryptedReplacement() {
        String encrypted = SecretBox.encrypt(LOOPBACK_TOKEN);
        assertTrue(SecretBox.isEncrypted(encrypted));
        webClipboard.edit()
                .putString(WebClipboardPreferences.PREF_KEY_LOOPBACK_INGRESS_TOKEN, encrypted)
                .commit();

        WebClipboardPreferences.ensureDefaults(webClipboard);
        assertEquals(LOOPBACK_TOKEN,
                WebClipboardPreferences.getLoopbackIngressToken(webClipboard));
        assertEquals(encrypted, webClipboard.getString(
                WebClipboardPreferences.PREF_KEY_LOOPBACK_INGRESS_TOKEN, null));

        WebClipboardPreferences.setLoopbackIngressToken(
                webClipboard, REPLACEMENT_LOOPBACK_TOKEN);
        String stored = webClipboard.getString(
                WebClipboardPreferences.PREF_KEY_LOOPBACK_INGRESS_TOKEN, null);
        assertTrue(SecretBox.isEncrypted(stored));
        assertNotEquals(REPLACEMENT_LOOPBACK_TOKEN, stored);
        assertEquals(REPLACEMENT_LOOPBACK_TOKEN, SecretBox.decrypt(stored));
        assertEquals(REPLACEMENT_LOOPBACK_TOKEN,
                WebClipboardPreferences.getLoopbackIngressToken(webClipboard));
    }

    @Test
    public void customEndpointReadsEncryptedTokenAndWritesAnEncryptedReplacement() {
        String storedToken = "stored-rce-token";
        customEndpoint.edit()
                .putString(CustomEndpointSettings.KEY_TOKEN, SecretBox.encrypt(storedToken))
                .commit();
        assertEquals(storedToken, CustomEndpointSettings.read(customEndpoint).token);

        String replacement = "replacement-rce-token";
        CustomEndpointSettings.write(context, new CustomEndpointSettings.Snapshot(
                true,
                "wss://example.test/dictation",
                replacement,
                CustomEndpointSettings.MODE_STT_LLM,
                "en",
                true,
                true,
                CustomEndpointSettings.DEFAULT_SILENCE_TIMEOUT_MS,
                "",
                true,
                false,
                true,
                false,
                true,
                true,
                false));

        String stored = customEndpoint.getString(CustomEndpointSettings.KEY_TOKEN, null);
        assertTrue(SecretBox.isEncrypted(stored));
        assertNotEquals(replacement, stored);
        assertEquals(replacement, SecretBox.decrypt(stored));
        assertEquals(replacement, CustomEndpointSettings.read(customEndpoint).token);
    }

    private static SecretKey generateKey() throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(256);
        return generator.generateKey();
    }
}
