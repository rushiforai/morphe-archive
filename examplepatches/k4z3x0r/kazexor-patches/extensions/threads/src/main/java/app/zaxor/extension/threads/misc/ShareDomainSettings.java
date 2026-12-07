/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.extension.threads.misc;

import java.util.Locale;

import app.zaxor.extension.threads.settings.Settings;
import app.zaxor.extension.threads.settings.SettingsStatus;
import app.zaxor.extension.threads.shared.Utils;
import app.zaxor.extension.threads.shared.settings.StringSetting;

/** Custom domain rewriting for shared Threads links (e.g. vxthreads.net, fixthreads.net, threads.net). */
public final class ShareDomainSettings {
    public static final String MODE_ORIGINAL = "original";
    public static final String MODE_THREADS_NET = "threads.net";
    public static final String MODE_VXTHREADS = "vxthreads.net";
    public static final String MODE_FIXTHREADS = "fixthreads.net";
    public static final String MODE_CUSTOM = "custom";

    public static final StringSetting SHARE_DOMAIN_MODE =
            new StringSetting("zaxor_threads_share_domain_mode", MODE_ORIGINAL, false);

    public static final StringSetting SHARE_DOMAIN_CUSTOM =
            new StringSetting("zaxor_threads_share_domain_custom", "", false);

    private ShareDomainSettings() {
    }

    /** Returns the sanitized target host, or null if domain rewriting is off or set to original. */
    public static String activeHost() {
        if (!SettingsStatus.customShareDomain() || !Utils.settingsReady() || !Settings.CUSTOM_SHARE_DOMAIN.get()) {
            return null;
        }
        String mode = SHARE_DOMAIN_MODE.get();
        if (mode == null || mode.isEmpty() || MODE_ORIGINAL.equals(mode)) return null;
        String candidate = MODE_CUSTOM.equals(mode) ? SHARE_DOMAIN_CUSTOM.get() : mode;
        return sanitizeHost(candidate);
    }

    /**
     * Strictly validates a target share domain (RFC 1123 multi-label DNS name with alphabetic TLD).
     * Rejects cleartext {@code http://}, bare IPv4/IPv6 literals, userinfo ({@code @}), backslashes,
     * ports, queries, fragments, whitespace, and malformed DNS labels.
     */
    public static String sanitizeHost(String raw) {
        if (raw == null) return null;
        String h = raw.trim().toLowerCase(Locale.ROOT);
        if (h.isEmpty()) return null;
        if (h.startsWith("https://")) {
            h = h.substring(8);
            int slash = h.indexOf('/');
            if (slash >= 0) h = h.substring(0, slash);
        } else if (h.contains("://")) {
            return null;
        }
        // Reject any delimiter, credential, backslash, port, query, fragment, or control char.
        for (int i = 0; i < h.length(); i++) {
            char c = h.charAt(i);
            if (c <= 0x20 || c >= 0x7F) return null;
            if (c == '@' || c == '\\' || c == ':' || c == '?' || c == '#' || c == '/') return null;
        }
        while (h.endsWith(".")) h = h.substring(0, h.length() - 1);
        if (h.isEmpty() || h.length() > 128) return null;

        String[] labels = h.split("\\.", -1);
        if (labels.length < 2) return null;
        for (String label : labels) {
            if (label.isEmpty() || label.length() > 63) return null;
            if (label.charAt(0) == '-' || label.charAt(label.length() - 1) == '-') return null;
            for (int i = 0; i < label.length(); i++) {
                char c = label.charAt(i);
                boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '-';
                if (!ok) return null;
            }
        }
        // Require at least one letter in the TLD label to reject bare IPv4 literals (e.g. 127.0.0.1).
        String tld = labels[labels.length - 1];
        boolean hasAlpha = false;
        for (int i = 0; i < tld.length(); i++) {
            char c = tld.charAt(i);
            if (c >= 'a' && c <= 'z') {
                hasAlpha = true;
                break;
            }
        }
        return hasAlpha ? h : null;
    }

    /**
     * Rewrites {@code https://threads.com} / {@code www.threads.com} / {@code threads.net} /
     * {@code www.threads.net} host to a sanitized {@code targetHost}.
     */
    public static String rewriteThreadsHost(String url, String targetHost) {
        if (url == null || targetHost == null) return url;
        String safeHost = sanitizeHost(targetHost);
        if (safeHost == null) return url;

        int colon = url.indexOf(':');
        if (colon <= 0) return url;
        String scheme = url.substring(0, colon).toLowerCase(Locale.ROOT);
        if (!"https".equals(scheme)) return url;
        if (!url.startsWith("//", colon + 1)) return url;

        int hostStart = colon + 3;
        int hostEnd = url.length();
        for (int i = hostStart; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#' || c == '\\') {
                hostEnd = i;
                break;
            }
        }
        String authority = url.substring(hostStart, hostEnd);
        if (authority.indexOf('@') >= 0 || authority.indexOf('\\') >= 0 || authority.indexOf(':') >= 0) {
            return url;
        }
        String currentHost = authority.toLowerCase(Locale.ROOT);
        if (!"threads.com".equals(currentHost)
                && !"www.threads.com".equals(currentHost)
                && !"threads.net".equals(currentHost)
                && !"www.threads.net".equals(currentHost)) {
            return url;
        }
        return url.substring(0, hostStart) + safeHost + url.substring(hostEnd);
    }
}
