package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.util.Collections;
import java.util.Map;

public class LoginTokenManagerTest {
    @Test
    public void roundTripsLoginTokenPayloadThroughJson() {
        Map<String, String> extra = Collections.singletonMap(
                LoginTokenManager.KEY_LEGACY_USER_INFO,
                "{\"verified\":true}"
        );
        LoginTokenManager.LoginTokenPayload original = new LoginTokenManager.LoginTokenPayload(
                LoginTokenManager.FORMAT_VERSION,
                "alice_dev",
                LoginTokenManager.DEFAULT_ACCOUNT_TYPE,
                "1234567890123",
                "alice_dev",
                "Alice \"Dev\" \\ Team\nLine2",
                "1234567890123-AbCdEfGhIjKlMnOpQrStUvWxYz",
                "sEcReT_ToKeN_1234567890",
                extra
        );

        String json = LoginTokenManager.serializeTokenPayload(original);
        LoginTokenManager.LoginTokenPayload parsed = LoginTokenManager.parseTokenPayload(json);

        assertEquals(original.version, parsed.version);
        assertEquals(original.accountName, parsed.accountName);
        assertEquals(original.accountType, parsed.accountType);
        assertEquals(original.userId, parsed.userId);
        assertEquals(original.username, parsed.username);
        assertEquals(original.displayName, parsed.displayName);
        assertEquals(original.oauthToken, parsed.oauthToken);
        assertEquals(original.oauthTokenSecret, parsed.oauthTokenSecret);
        assertEquals(
                "{\"verified\":true}",
                parsed.extraUserData.get(LoginTokenManager.KEY_LEGACY_USER_INFO)
        );
        assertEquals(
                LoginTokenManager.LITE_VERSION_VALUE,
                parsed.extraUserData.get(LoginTokenManager.KEY_LITE_VERSION)
        );
    }

    @Test
    public void parsesLegacyPikoExportFormat() {
        String legacyJson =
                "{"
                        + "\"name\":\"legacy_user\","
                        + "\"type\":\"com.twitter.android.auth.login\","
                        + "\"userdata\":{"
                        + "  \"account_user_id\":\"987654321\","
                        + "  \"com.twitter.android.username\":\"legacy_user\","
                        + "  \"com.twitter.android.name\":\"Legacy Name\""
                        + "},"
                        + "\"tokens\":{"
                        + "  \"com.twitter.android.oauth.token\":\"tok_123\","
                        + "  \"com.twitter.android.oauth.token.secret\":\"sec_456\""
                        + "}"
                        + "}";

        LoginTokenManager.LoginTokenPayload parsed = LoginTokenManager.parseTokenPayload(legacyJson);
        assertEquals("legacy_user", parsed.accountName);
        assertEquals("987654321", parsed.userId);
        assertEquals("legacy_user", parsed.username);
        assertEquals("Legacy Name", parsed.displayName);
        assertEquals("tok_123", parsed.oauthToken);
        assertEquals("sec_456", parsed.oauthTokenSecret);
    }

    @Test
    public void rejectsInvalidOrIncompletePayloads() {
        assertParseThrows(null);
        assertParseThrows("");
        assertParseThrows("{not json");
        assertParseThrows("{\"user_id\":\"123\",\"oauth_token\":\"only_token\"}");
        assertParseThrows("{\"oauth_token\":\"tok\",\"oauth_token_secret\":\"sec\"}");
        assertParseThrows("{\"user_id\":\"not_a_number\",\"oauth_token\":\"tok\",\"oauth_token_secret\":\"sec\"}");
        assertParseThrows("{\"user_id\":\"0\",\"oauth_token\":\"tok\",\"oauth_token_secret\":\"sec\"}");
    }

    @Test
    public void sanitizesFilenameComponents() {
        assertEquals("alice_dev", LoginTokenManager.sanitizeFilenameComponent("alice_dev"));
        assertEquals("user_name_1", LoginTokenManager.sanitizeFilenameComponent("user/name 1"));
        assertEquals("account", LoginTokenManager.sanitizeFilenameComponent("   "));
        assertEquals("account", LoginTokenManager.sanitizeFilenameComponent(null));
    }

    private static void assertParseThrows(String json) {
        try {
            LoginTokenManager.parseTokenPayload(json);
            fail("Expected IllegalArgumentException for: " + json);
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }
}
