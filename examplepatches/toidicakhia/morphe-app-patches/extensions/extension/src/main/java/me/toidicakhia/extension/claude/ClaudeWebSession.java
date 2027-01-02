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

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Translates a claude.ai web session (the {@code sessionKey} cookie obtained
 * by signing in on the website) into the account session that the Claude
 * Android app keeps in its own preferences.
 *
 * <p>Claude's native sign-in endpoints require a Play Integrity attestation
 * tied to the original signing certificate, which a re-signed build cannot
 * produce. The website login has no such requirement, and the app reads the
 * very same {@code sessionKey} cookie for its API calls, so copying the web
 * cookie into the app's cookie store signs the app in.</p>
 *
 * <p>The layout written here mirrors the stock app (1.261231.19):
 * <ul>
 *   <li>{@code app_prefs}: {@code app_last_account_id} plus the account id in
 *       {@code app_known_account_ids};</li>
 *   <li>{@code account_prefs<accountId>}: {@code selected_org_id} for the
 *       organization to open;</li>
 *   <li>{@code user_cookies_<accountId>}: serialized cookies keyed by
 *       {@code https://<domain><path>|<name>}.</li>
 * </ul>
 * </p>
 */
public final class ClaudeWebSession {
    static final String PRODUCTION_HOST = "claude.ai";
    static final String SESSION_COOKIE = "sessionKey";
    static final String LAST_ORG_COOKIE = "lastActiveOrg";
    private static final String APP_PREFS = "app_prefs";
    private static final String ACCOUNT_PREFS_PREFIX = "account_prefs";
    private static final String COOKIE_PREFS_PREFIX = "user_cookies_";
    private static final String KEY_LAST_ACCOUNT = "app_last_account_id";
    private static final String KEY_KNOWN_ACCOUNTS = "app_known_account_ids";
    private static final String KEY_SELECTED_ORG = "selected_org_id";

    private ClaudeWebSession() {}

    /** Account and organization resolved from {@code GET /api/bootstrap}. */
    static final class Account {
        final String uuid;
        final String email;
        final String organizationId;
        final String organizationName;

        Account(String uuid, String email, String organizationId, String organizationName) {
            this.uuid = uuid;
            this.email = email;
            this.organizationId = organizationId;
            this.organizationName = organizationName;
        }
    }

    /** Latest session cookie and organization saved in the app's cookie store. */
    static final class StoredSession {
        final String sessionKey;
        final String lastActiveOrganizationId;

        StoredSession(String sessionKey, String lastActiveOrganizationId) {
            this.sessionKey = sessionKey;
            this.lastActiveOrganizationId = lastActiveOrganizationId;
        }
    }

    /**
     * Reads the value of a serialized cookie written by {@link #serializedCookie}.
     * Returns null when the entry is missing, malformed or for another cookie.
     */
    static String cookieValue(String serialized, String expectedName) {
        if (serialized == null || serialized.isEmpty()) {
            return null;
        }
        try {
            JSONObject cookie = new JSONObject(serialized);
            if (!expectedName.equals(cookie.optString("name"))) {
                return null;
            }
            String value = cookie.optString("value", "");
            return value.isEmpty() ? null : value;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Reads the app's latest {@code sessionKey} and {@code lastActiveOrg} from
     * {@code user_cookies_<lastAccountId>}. Those entries are rewritten by the
     * app whenever Anthropic rotates the cookie, so they can be newer than the
     * WebView's own copy.
     */
    static StoredSession readStoredSession(Context context) {
        if (context == null) {
            return new StoredSession(null, null);
        }
        SharedPreferences appPrefs = context.getSharedPreferences(APP_PREFS, Context.MODE_PRIVATE);
        String accountId = appPrefs.getString(KEY_LAST_ACCOUNT, null);
        if (accountId == null || accountId.isEmpty()) {
            return new StoredSession(null, null);
        }
        SharedPreferences cookiePrefs = context.getSharedPreferences(
                COOKIE_PREFS_PREFIX + accountId, Context.MODE_PRIVATE);
        String sessionKey = cookieValue(
                cookiePrefs.getString(cookiePrefKey(PRODUCTION_HOST, "/", SESSION_COOKIE), null),
                SESSION_COOKIE);
        String lastActiveOrg = cookieValue(
                cookiePrefs.getString(cookiePrefKey(PRODUCTION_HOST, "/", LAST_ORG_COOKIE), null),
                LAST_ORG_COOKIE);
        return new StoredSession(sessionKey, lastActiveOrg);
    }

    /** Splits a {@code CookieManager.getCookie} string into name -> value. */
    static Map<String, String> parseCookieHeader(String header) {
        Map<String, String> cookies = new LinkedHashMap<>();
        if (header == null) {
            return cookies;
        }
        for (String part : header.split(";")) {
            String pair = part.trim();
            int separator = pair.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String name = pair.substring(0, separator).trim();
            String value = pair.substring(separator + 1).trim();
            if (!name.isEmpty() && !value.isEmpty()) {
                cookies.put(name, value);
            }
        }
        return cookies;
    }

    /** Final state of the cookies named in HTTP {@code Set-Cookie} headers. */
    static final class SetCookieResult {
        final Map<String, String> values = new LinkedHashMap<>();
        final Set<String> deleted = new LinkedHashSet<>();

        boolean isDeleted(String name) {
            return deleted.contains(name);
        }
    }

    private static final String[] HTTP_DATE_PATTERNS = {
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "EEEE, dd-MMM-yy HH:mm:ss zzz",
            "EEE, MMM d HH:mm:ss yyyy",
            "EEE, dd-MMM-yyyy HH:mm:ss zzz",
    };

    /** Parses an HTTP-date ({@code Expires=...}); returns Long.MIN_VALUE when malformed. */
    static long parseHttpDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Long.MIN_VALUE;
        }
        String trimmed = raw.trim();
        for (String pattern : HTTP_DATE_PATTERNS) {
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
            format.setTimeZone(TimeZone.getTimeZone("GMT"));
            format.setLenient(false);
            try {
                Date parsed = format.parse(trimmed);
                if (parsed != null) {
                    return parsed.getTime();
                }
            } catch (ParseException ignored) {
                // Try the next HTTP-date layout.
            }
        }
        return Long.MIN_VALUE;
    }

    /**
     * Applies HTTP {@code Set-Cookie} headers in order and returns the final
     * state of each named cookie. A cookie is deleted when its value is empty
     * or when {@code Max-Age} is zero or negative ({@code Max-Age} wins over
     * {@code Expires}); without {@code Max-Age}, a past {@code Expires} is a
     * deletion even when the value is non-empty. A deletion removes an earlier
     * value, and a later live set clears the deletion again.
     */
    static SetCookieResult parseSetCookieValues(List<String> headers) {
        SetCookieResult result = new SetCookieResult();
        if (headers == null) {
            return result;
        }
        long now = System.currentTimeMillis();
        for (String header : headers) {
            if (header == null) {
                continue;
            }
            String[] parts = header.split(";");
            if (parts.length == 0) {
                continue;
            }
            String pair = parts[0].trim();
            int separator = pair.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String name = pair.substring(0, separator).trim();
            if (name.isEmpty()) {
                continue;
            }
            String value = pair.substring(separator + 1).trim();
            if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
                value = value.substring(1, value.length() - 1);
            }
            boolean hasMaxAge = false;
            long maxAgeSeconds = 0;
            boolean hasExpires = false;
            long expiresAtMillis = Long.MIN_VALUE;
            for (int index = 1; index < parts.length; index++) {
                String attribute = parts[index].trim();
                int equals = attribute.indexOf('=');
                if (equals <= 0) {
                    continue;
                }
                String attributeName = attribute.substring(0, equals).trim();
                String attributeValue = attribute.substring(equals + 1).trim();
                if (attributeName.equalsIgnoreCase("Max-Age")) {
                    try {
                        maxAgeSeconds = Long.parseLong(attributeValue);
                        hasMaxAge = true;
                    } catch (NumberFormatException ignored) {
                        // Ignore a malformed Max-Age and fall back to Expires.
                    }
                } else if (attributeName.equalsIgnoreCase("Expires")) {
                    long parsed = parseHttpDate(attributeValue);
                    if (parsed != Long.MIN_VALUE) {
                        hasExpires = true;
                        expiresAtMillis = parsed;
                    }
                }
            }
            boolean deletion;
            if (value.isEmpty()) {
                deletion = true;
            } else if (hasMaxAge) {
                deletion = maxAgeSeconds <= 0;
            } else if (hasExpires) {
                deletion = expiresAtMillis <= now;
            } else {
                deletion = false;
            }
            if (deletion) {
                result.values.remove(name);
                result.deleted.add(name);
            } else {
                result.values.put(name, value);
                result.deleted.remove(name);
            }
        }
        return result;
    }

    /** Preference key the app's cookie store uses: protocol://domain+path|name. */
    static String cookiePrefKey(String domain, String path, String name) {
        return "https://" + domain + path + "|" + name;
    }

    /**
     * Serializes a cookie in the format the app's SerializableCookie expects
     * (name, value, expiresAt, domain, path, secure, httpOnly, hostOnly).
     */
    static String serializedCookie(
            String name,
            String value,
            String domain,
            String path,
            boolean secure,
            boolean httpOnly,
            boolean hostOnly) {
        try {
            JSONObject cookie = new JSONObject();
            cookie.put("name", name);
            cookie.put("value", value);
            cookie.put("expiresAt", JSONObject.NULL);
            cookie.put("domain", domain);
            cookie.put("path", path);
            cookie.put("secure", secure);
            cookie.put("httpOnly", httpOnly);
            cookie.put("hostOnly", hostOnly);
            return cookie.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException("Could not serialize cookie " + name, e);
        }
    }

    /**
     * Reads the signed-in account from a {@code GET /api/bootstrap} body.
     * Returns null when the response has no account (the session is not
     * signed in yet or was rejected). Otherwise picks the membership matching
     * {@code preferredOrganizationId} and falls back to the first membership.
     */
    static Account parseBootstrap(String json, String preferredOrganizationId) {
        if (json == null) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(json);
            JSONObject account = root.optJSONObject("account");
            if (account == null) {
                return null;
            }
            String uuid = account.optString("uuid", "");
            if (uuid.isEmpty()) {
                return null;
            }
            String email = account.optString("email_address", "");
            String organizationId = null;
            String organizationName = "";
            String firstOrganizationId = null;
            String firstName = "";
            JSONArray memberships = account.optJSONArray("memberships");
            if (memberships != null) {
                for (int index = 0; index < memberships.length(); index++) {
                    JSONObject membership = memberships.optJSONObject(index);
                    if (membership == null) {
                        continue;
                    }
                    JSONObject organization = membership.optJSONObject("organization");
                    if (organization == null) {
                        continue;
                    }
                    String id = organization.optString("uuid", "");
                    if (id.isEmpty()) {
                        continue;
                    }
                    String name = organization.optString("name", "");
                    if (firstOrganizationId == null) {
                        firstOrganizationId = id;
                        firstName = name;
                    }
                    if (preferredOrganizationId != null && preferredOrganizationId.equals(id)) {
                        organizationId = id;
                        organizationName = name;
                        break;
                    }
                }
            }
            if (organizationId == null) {
                organizationId = firstOrganizationId;
                organizationName = firstName;
            }
            return new Account(uuid, email, organizationId, organizationName);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Writes the account session that the app's account store, cookie store
     * and account preferences read on start-up.
     */
    static void saveSession(
            Context context,
            Account account,
            String sessionKey,
            String lastActiveOrganizationId) throws IOException {
        if (context == null || account == null || sessionKey == null || sessionKey.isEmpty()) {
            throw new IOException("Incomplete Claude session");
        }
        // Write the cookie and organization first, then select the account last.
        // If an earlier write fails the app store is left untouched, so the
        // account is never selected without its complete session state.
        SharedPreferences cookiePrefs = context.getSharedPreferences(
                COOKIE_PREFS_PREFIX + account.uuid, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = cookiePrefs.edit();
        editor.putString(
                cookiePrefKey(PRODUCTION_HOST, "/", SESSION_COOKIE),
                serializedCookie(SESSION_COOKIE, sessionKey, PRODUCTION_HOST, "/", true, true, false));
        if (lastActiveOrganizationId != null && !lastActiveOrganizationId.isEmpty()) {
            editor.putString(
                    cookiePrefKey(PRODUCTION_HOST, "/", LAST_ORG_COOKIE),
                    serializedCookie(LAST_ORG_COOKIE, lastActiveOrganizationId, PRODUCTION_HOST, "/",
                            true, false, false));
        }
        if (!editor.commit()) {
            throw new IOException("Could not save the Claude session cookie");
        }

        if (account.organizationId != null && !account.organizationId.isEmpty()) {
            SharedPreferences orgPrefs = context.getSharedPreferences(
                    ACCOUNT_PREFS_PREFIX + account.uuid, Context.MODE_PRIVATE);
            boolean orgSaved = orgPrefs.edit()
                    .putString(KEY_SELECTED_ORG, account.organizationId)
                    .commit();
            if (!orgSaved) {
                throw new IOException("Could not save the Claude organization preference");
            }
        }

        SharedPreferences appPrefs = context.getSharedPreferences(APP_PREFS, Context.MODE_PRIVATE);
        Set<String> known = new LinkedHashSet<>();
        Set<String> savedKnown = appPrefs.getStringSet(KEY_KNOWN_ACCOUNTS, null);
        if (savedKnown != null) {
            known.addAll(savedKnown);
        }
        known.add(account.uuid);
        boolean appSaved = appPrefs.edit()
                .putStringSet(KEY_KNOWN_ACCOUNTS, known)
                .putString(KEY_LAST_ACCOUNT, account.uuid)
                .commit();
        if (!appSaved) {
            throw new IOException("Could not save the Claude account preferences");
        }
    }
}
