package dev.jason.gboardpatches.extension.quickjs;

import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.net.URL;
import java.util.Map;

public final class QuickJsNgBridgeCredentialTest {
    @Test
    public void apiKeysAreNotSentOverPlainHttpToTheInternet() throws Exception {
        assertRefused("http://api.example.com/v1", Map.of("Authorization", "Bearer secret"));
        assertRefused("http://api.example.com/v1", Map.of("x-api-key", "secret"));
        assertRefused("http://8.8.8.8/v1", Map.of("X-Auth-Token", "secret"));
    }

    @Test
    public void httpsLocalServersAndPlainHeadersAreAllowed() throws Exception {
        allowed("https://api.example.com/v1", Map.of("Authorization", "Bearer secret"));
        allowed("http://192.168.1.10:8123/api", Map.of("Authorization", "Bearer secret"));
        allowed("http://localhost:8080/", Map.of("x-api-key", "secret"));
        allowed("http://homeassistant.local/api", Map.of("Authorization", "Bearer secret"));
        allowed("http://api.example.com/v1", Map.of("Content-Type", "application/json"));
        allowed("http://api.example.com/v1", null);
    }

    private static void allowed(String url, Map<String, String> headers) throws Exception {
        QuickJsNgBridge.requireHttpsForCredentials(new URL(url), headers);
    }

    private static void assertRefused(String url, Map<String, String> headers) throws Exception {
        try {
            QuickJsNgBridge.requireHttpsForCredentials(new URL(url), headers);
            Assert.fail("Expected " + url + " to be refused");
        } catch (IOException expected) {
            Assert.assertTrue(expected.getMessage().contains("https://"));
        }
    }
}
