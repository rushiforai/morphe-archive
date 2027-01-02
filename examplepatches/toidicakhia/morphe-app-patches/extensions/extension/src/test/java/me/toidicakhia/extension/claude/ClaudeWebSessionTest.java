/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General
 * Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.claude;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClaudeWebSessionTest {

    private static final String BOOTSTRAP_TWO_ORGS = "{"
            + "\"account\":{"
            + "\"uuid\":\"acc-1\","
            + "\"email_address\":\"user@example.com\","
            + "\"memberships\":["
            + "{\"organization\":{\"uuid\":\"org-personal\",\"name\":\"Personal\"}},"
            + "{\"organization\":{\"uuid\":\"org-work\",\"name\":\"Work\"}}"
            + "]},"
            + "\"growthbook\":{\"features\":{}}}";

    @Test
    void parsesCookieHeaderFromWebView() {
        Map<String, String> cookies = ClaudeWebSession.parseCookieHeader(
                "sessionKey=sk-ant-sid01-abc=; lastActiveOrg=org-work;  __cf_bm=xyz");
        assertEquals(3, cookies.size());
        assertEquals("sk-ant-sid01-abc=", cookies.get("sessionKey"));
        assertEquals("org-work", cookies.get("lastActiveOrg"));
        assertEquals("xyz", cookies.get("__cf_bm"));

        assertTrue(ClaudeWebSession.parseCookieHeader(null).isEmpty());
        assertTrue(ClaudeWebSession.parseCookieHeader("").isEmpty());
        assertTrue(ClaudeWebSession.parseCookieHeader("broken; =value; nameonly").isEmpty());
    }

    @Test
    void buildsTheKeyAndJsonTheAppCookieStoreReads() throws Exception {
        assertEquals("https://claude.ai/|sessionKey",
                ClaudeWebSession.cookiePrefKey("claude.ai", "/", "sessionKey"));

        String serialized = ClaudeWebSession.serializedCookie(
                "sessionKey", "sk-ant-sid01-abc", "claude.ai", "/", true, true, false);
        JSONObject cookie = new JSONObject(serialized);
        assertEquals("sessionKey", cookie.getString("name"));
        assertEquals("sk-ant-sid01-abc", cookie.getString("value"));
        assertTrue(cookie.isNull("expiresAt"));
        assertEquals("claude.ai", cookie.getString("domain"));
        assertEquals("/", cookie.getString("path"));
        assertTrue(cookie.getBoolean("secure"));
        assertTrue(cookie.getBoolean("httpOnly"));
        assertEquals(false, cookie.getBoolean("hostOnly"));
    }

    @Test
    void readsTheValueOfAStoredSessionCookie() {
        String serialized = ClaudeWebSession.serializedCookie(
                "sessionKey", "sk-ant-sid01-rotated", "claude.ai", "/", true, true, false);
        assertEquals("sk-ant-sid01-rotated",
                ClaudeWebSession.cookieValue(serialized, "sessionKey"));
        assertNull(ClaudeWebSession.cookieValue(serialized, "lastActiveOrg"));
        assertNull(ClaudeWebSession.cookieValue(null, "sessionKey"));
        assertNull(ClaudeWebSession.cookieValue("", "sessionKey"));
        assertNull(ClaudeWebSession.cookieValue("not json", "sessionKey"));
        assertNull(ClaudeWebSession.cookieValue("{\"name\":\"sessionKey\"}", "sessionKey"));
    }

    @Test
    void extractsRotatedCookiesFromSetCookieHeaders() {
        List<String> headers = Arrays.asList(
                "sessionKey=sk-ant-sid01-rotated; Path=/; Domain=claude.ai; Secure; HttpOnly; SameSite=Lax",
                "lastActiveOrg=org-work; Path=/; Domain=claude.ai; Secure",
                "sessionKey=sk-ant-sid01-final; Path=/; Secure",
                "broken-header-without-value",
                "=noname; Path=/");
        ClaudeWebSession.SetCookieResult result = ClaudeWebSession.parseSetCookieValues(headers);
        assertEquals(2, result.values.size());
        assertEquals("sk-ant-sid01-final", result.values.get("sessionKey"));
        assertEquals("org-work", result.values.get("lastActiveOrg"));
        assertFalse(result.isDeleted("sessionKey"));
        assertFalse(result.isDeleted("lastActiveOrg"));
        assertFalse(result.isDeleted("broken"));
        assertTrue(ClaudeWebSession.parseSetCookieValues(null).values.isEmpty());
        assertTrue(ClaudeWebSession.parseSetCookieValues(
                Arrays.asList((String) null)).values.isEmpty());
    }

    @Test
    void deletionSetCookieRemovesALiveSessionAndALaterLiveSetClearsTheDeletion() {
        List<String> headers = Arrays.asList(
                "sessionKey=sk-ant-sid01-live; Path=/; Secure",
                "sessionKey=; Path=/; Secure; Max-Age=0",
                "lastActiveOrg=; Path=/; Max-Age=0");
        ClaudeWebSession.SetCookieResult result = ClaudeWebSession.parseSetCookieValues(headers);
        assertNull(result.values.get("sessionKey"));
        assertTrue(result.isDeleted("sessionKey"));
        assertNull(result.values.get("lastActiveOrg"));
        assertTrue(result.isDeleted("lastActiveOrg"));

        List<String> reversed = Arrays.asList(
                "sessionKey=; Path=/; Secure; Max-Age=0",
                "sessionKey=sk-ant-sid01-fresh; Path=/; Secure");
        ClaudeWebSession.SetCookieResult fresh = ClaudeWebSession.parseSetCookieValues(reversed);
        assertEquals("sk-ant-sid01-fresh", fresh.values.get("sessionKey"));
        assertFalse(fresh.isDeleted("sessionKey"));
    }

    @Test
    void treatsNegativeMaxAgeAndPastExpiresAsDeletion() {
        String past = "Expires=Thu, 01 Jan 1970 00:00:00 GMT";
        String future = "Expires=Fri, 01 Jan 2100 00:00:00 GMT";
        List<String> headers = Arrays.asList(
                "sessionKey=sk-ant-sid01-live; Path=/; Secure",
                "sessionKey=sk-ant-sid01-neg; Path=/; Max-Age=-2",
                "lastActiveOrg=org-old; Path=/; " + past,
                "maxAgeWins=live; Path=/; Max-Age=60; " + past,
                "futureCookie=future; Path=/; " + future);
        ClaudeWebSession.SetCookieResult result = ClaudeWebSession.parseSetCookieValues(headers);
        assertNull(result.values.get("sessionKey"));
        assertTrue(result.isDeleted("sessionKey"));
        assertNull(result.values.get("lastActiveOrg"));
        assertTrue(result.isDeleted("lastActiveOrg"));
        assertEquals("live", result.values.get("maxAgeWins"));
        assertFalse(result.isDeleted("maxAgeWins"));
        assertEquals("future", result.values.get("futureCookie"));
        assertFalse(result.isDeleted("futureCookie"));
        assertTrue(ClaudeWebSession.parseHttpDate("not a date") == Long.MIN_VALUE);
    }

    @Test
    void parsesAccountAndFallsBackToFirstMembership() {
        ClaudeWebSession.Account account =
                ClaudeWebSession.parseBootstrap(BOOTSTRAP_TWO_ORGS, null);
        assertNotNull(account);
        assertEquals("acc-1", account.uuid);
        assertEquals("user@example.com", account.email);
        assertEquals("org-personal", account.organizationId);
        assertEquals("Personal", account.organizationName);
    }

    @Test
    void prefersTheOrganizationFromTheLastActiveOrgCookie() {
        ClaudeWebSession.Account account =
                ClaudeWebSession.parseBootstrap(BOOTSTRAP_TWO_ORGS, "org-work");
        assertNotNull(account);
        assertEquals("org-work", account.organizationId);
        assertEquals("Work", account.organizationName);

        ClaudeWebSession.Account unknown = ClaudeWebSession.parseBootstrap(
                BOOTSTRAP_TWO_ORGS, "org-not-a-member");
        assertNotNull(unknown);
        assertEquals("org-personal", unknown.organizationId);
    }

    @Test
    void returnsNullWhenTheResponseHasNoSignedInAccount() {
        assertNull(ClaudeWebSession.parseBootstrap(
                "{\"account\":null,\"growthbook\":{}}", null));
        assertNull(ClaudeWebSession.parseBootstrap("{}", null));
        assertNull(ClaudeWebSession.parseBootstrap("not json", null));
        assertNull(ClaudeWebSession.parseBootstrap(null, null));

        ClaudeWebSession.Account noMemberships =
                ClaudeWebSession.parseBootstrap("{\"account\":{\"uuid\":\"acc-2\"}}", null);
        assertNotNull(noMemberships);
        assertEquals("acc-2", noMemberships.uuid);
        assertNull(noMemberships.organizationId);
    }
}
