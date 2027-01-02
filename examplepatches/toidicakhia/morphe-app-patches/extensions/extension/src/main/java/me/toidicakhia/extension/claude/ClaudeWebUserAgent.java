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

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds the browser identity the Web sign-in WebView advertises. The default
 * WebView identity carries {@code ; wv} in the user agent and an "Android
 * WebView" brand in the user-agent client hints; Google's account pages reject
 * that combination with "This browser or app may not be secure". This class
 * derives the reduced Chrome for Android identity from the WebView's own
 * Chromium version so both the user agent and the client-hint metadata match
 * the Chrome app.
 */
final class ClaudeWebUserAgent {
    /** Chromium's GREASE brand and version for Chrome 133. */
    static final String GREASE_BRAND = "Not(A:Brand";

    static final String GREASE_MAJOR_VERSION = "99";
    static final String GREASE_FULL_VERSION = "99.0.0.0";

    private static final String FALLBACK_MAJOR_VERSION = "131";
    private static final String FALLBACK_FULL_VERSION = "131.0.0.0";
    private static final Pattern CHROME_VERSION =
            Pattern.compile("Chrome/([0-9]+)(?:\\.([0-9.]+))?");

    final String userAgent;
    final String majorVersion;
    final String fullVersion;

    private ClaudeWebUserAgent(String userAgent, String majorVersion, String fullVersion) {
        this.userAgent = userAgent;
        this.majorVersion = majorVersion;
        this.fullVersion = fullVersion;
    }

    /**
     * Builds the reduced Chrome for Android user agent from the WebView's
     * default user agent, for example
     * {@code ... (Linux; Android 16; sdk_gphone64_x86_64 Build/...; wv) ... Chrome/133.0.6943.137 ...}
     * becomes
     * {@code Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36
     * (KHTML, like Gecko) Chrome/133.0.0.0 Mobile Safari/537.36}.
     */
    static ClaudeWebUserAgent fromDefaultUserAgent(String defaultUserAgent) {
        String majorVersion = FALLBACK_MAJOR_VERSION;
        String fullVersion = FALLBACK_FULL_VERSION;
        if (defaultUserAgent != null) {
            Matcher matcher = CHROME_VERSION.matcher(defaultUserAgent);
            if (matcher.find()) {
                String parsedMajor = matcher.group(1);
                String parsedSuffix = matcher.group(2);
                if (parsedMajor != null && !parsedMajor.isEmpty()) {
                    majorVersion = parsedMajor;
                    fullVersion = parsedSuffix == null || parsedSuffix.isEmpty()
                            ? parsedMajor + ".0.0.0"
                            : parsedMajor + "." + parsedSuffix;
                }
            }
        }
        String userAgent = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 "
                + "(KHTML, like Gecko) Chrome/" + majorVersion
                + ".0.0.0 Mobile Safari/537.36";
        return new ClaudeWebUserAgent(userAgent, majorVersion, fullVersion);
    }

    /**
     * Formats {@code Build.VERSION.RELEASE} the way Chrome reports
     * {@code sec-ch-ua-platform-version}: three dot-separated components. On
     * Android 16 ({@code RELEASE="16"}) Chrome sends {@code "16.0.0"}.
     */
    static String platformVersion(String buildRelease) {
        if (buildRelease == null) {
            return "";
        }
        String trimmed = buildRelease.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String[] parts = trimmed.split("\\.");
        StringBuilder version = new StringBuilder();
        int count = 0;
        for (int index = 0; index < parts.length && count < 3; index++) {
            String part = parts[index].trim();
            if (part.isEmpty()) {
                continue;
            }
            if (count > 0) {
                version.append('.');
            }
            version.append(part);
            count++;
        }
        if (count == 0) {
            return "";
        }
        while (count < 3) {
            version.append(".0");
            count++;
        }
        return version.toString();
    }
}
