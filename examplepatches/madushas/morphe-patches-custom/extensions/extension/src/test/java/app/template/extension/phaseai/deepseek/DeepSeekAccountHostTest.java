package app.template.extension.phaseai.deepseek;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import app.template.extension.phaseai.accounts.AccountSession;

import org.junit.Test;

public class DeepSeekAccountHostTest {
    @Test
    public void parsesUserInfoAndUsesEmailLabel() {
        String json = "{\"id\":\"user-1\",\"token\":\"secret-token\",\"email\":\"alice-account\"}";
        AccountSession session = DeepSeekAccountHost.parseSession(json);
        assertNotNull(session);
        assertEquals("user-1", session.id());
        assertEquals("alice-account", session.label());
        assertEquals(json, session.payload());
    }

    @Test
    public void masksMobileAndFallsBackToFirstIdProfile() {
        String mobile = "{\"id\":\"user-2\",\"token\":\"t\",\"email\":\"\",\"mobile_number\":\"13800138000\"}";
        assertEquals("138****8000", DeepSeekAccountHost.parseSession(mobile).label());
        String profile = "{\"id\":\"user-3\",\"token\":\"t\",\"id_profiles\":[{\"name\":\"Bob\"}]}";
        assertEquals("Bob", DeepSeekAccountHost.parseSession(profile).label());
        String fallback = "{\"id\":\"user-4\",\"token\":\"t\"}";
        assertEquals("", DeepSeekAccountHost.parseSession(fallback).label());
    }

    @Test
    public void rejectsMissingTokenInvalidIdAndMalformedJson() {
        assertNull(DeepSeekAccountHost.parseSession(null));
        assertNull(DeepSeekAccountHost.parseSession(""));
        assertNull(DeepSeekAccountHost.parseSession("not-json"));
        assertNull(DeepSeekAccountHost.parseSession("{\"id\":\"user-1\",\"token\":\"\"}"));
        assertNull(DeepSeekAccountHost.parseSession("{\"id\":\"../bad\",\"token\":\"t\"}"));
        assertNull(DeepSeekAccountHost.parseSession("{\"id\":123,\"token\":\"t\"}"));
    }
}
