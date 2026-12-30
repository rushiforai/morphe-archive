/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import android.content.Intent;
import android.net.Uri;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Rewrites incoming deep-link intents for known Twitter/X proxy domains (fxtwitter, vxtwitter,
 * fixupx, xcancel, etc.) to {@code x.com} so NewX's native router handles them directly.
 */
public final class CustomDeepLinkRouter {
    static final String HANDLE_CUSTOM_DOMAINS_SETTING = "newx.links.handle_custom_domains";
    private static final String TARGET_HOST = "x.com";

    private static final Set<String> CUSTOM_DOMAINS = createCustomDomains();

    private CustomDeepLinkRouter() {
    }

    private static Set<String> createCustomDomains() {
        Set<String> domains = new HashSet<>();
        domains.add("fxtwitter.com");
        domains.add("vxtwitter.com");
        domains.add("fixupx.com");
        domains.add("fixvx.com");
        domains.add("twittpr.com");
        domains.add("xcancel.com");
        domains.add("girlcockx.com");
        domains.add("cunnyx.com");
        domains.add("stupidpenisx.com");
        return Collections.unmodifiableSet(domains);
    }

    /**
     * Hook target invoked from {@code MainActivity.onCreate} and {@code MainActivity.onNewIntent}.
     * Rewrites the intent's data URI authority in-place to {@code x.com} when enabled and matched.
     */
    public static void rewriteIntent(@Nullable Intent intent) {
        if (intent == null) return;
        try {
            if (!isEnabled()) return;
            Uri data = intent.getData();
            if (data == null) return;
            String original = data.toString();
            String rewritten = rewriteUrl(original);
            if (rewritten != null && !rewritten.equals(original)) {
                intent.setData(Uri.parse(rewritten));
            }
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to rewrite NewX custom deep-link intent", exception);
        }
    }

    static boolean isEnabled() {
        return SettingsRegistry.getBooleanOrDefault(HANDLE_CUSTOM_DOMAINS_SETTING, true);
    }

    /** Returns {@code true} if {@code host} equals or is a subdomain of a supported proxy domain. */
    public static boolean isCustomHost(@Nullable String host) {
        if (host == null || host.isEmpty()) return false;
        String normalized = host.trim().toLowerCase(Locale.ROOT);
        while (normalized.endsWith(".")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.isEmpty()) return false;
        if (CUSTOM_DOMAINS.contains(normalized)) return true;
        for (String domain : CUSTOM_DOMAINS) {
            if (normalized.length() > domain.length()
                    && normalized.endsWith(domain)
                    && normalized.charAt(normalized.length() - domain.length() - 1) == '.') {
                return true;
            }
        }
        return false;
    }

    /**
     * Rewrites an {@code http} or {@code https} URL whose host matches a supported custom domain
     * to {@code x.com}, preserving the scheme, raw path, raw query, and raw fragment verbatim.
     */
    @Nullable
    public static String rewriteUrl(@Nullable String url) {
        if (url == null || url.isEmpty()) return url;

        int schemeEnd = url.indexOf("://");
        if (schemeEnd <= 0) return url;

        String scheme = url.substring(0, schemeEnd);
        if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) {
            return url;
        }

        int authorityStart = schemeEnd + 3;
        int authorityEnd = findAuthorityEnd(url, authorityStart);
        if (authorityEnd <= authorityStart) return url;

        String authority = url.substring(authorityStart, authorityEnd);
        String host = extractHost(authority);
        if (!isCustomHost(host)) return url;

        return url.substring(0, authorityStart) + TARGET_HOST + url.substring(authorityEnd);
    }

    /** Respects the user's {@code newx.links.handle_custom_domains} setting before rewriting. */
    @Nullable
    static String rewriteUrlIfEnabled(@Nullable String url) {
        if (!isEnabled()) return url;
        return rewriteUrl(url);
    }

    private static int findAuthorityEnd(String url, int start) {
        int len = url.length();
        for (int i = start; i < len; i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#') {
                return i;
            }
        }
        return len;
    }

    @Nullable
    private static String extractHost(String authority) {
        int atIndex = authority.lastIndexOf('@');
        String hostPort = atIndex >= 0 ? authority.substring(atIndex + 1) : authority;
        if (hostPort.isEmpty() || hostPort.startsWith("[")) {
            return null;
        }
        int colonIndex = hostPort.indexOf(':');
        return colonIndex >= 0 ? hostPort.substring(0, colonIndex) : hostPort;
    }
}
