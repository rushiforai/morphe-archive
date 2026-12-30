package app.morphe.extension.newx.misc;

import java.net.URI;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.utils.ToStringParser;
import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Removes share attribution/tracking parameters and optionally rewrites post/profile links
 * to permanent IDs and/or a configured custom sharing domain (preset or manual).
 *
 * The configured value is used as-is: no default extension is appended and no path is stripped.
 * A scheme prefix (case-insensitive) and trailing slashes are tolerated so
 * "HTTPS://fxtwitter.com/" behaves like "fxtwitter.com".
 */
public final class ShareUrlResolver {
    private static final String CUSTOM_DOMAIN_SETTING = "newx.content.custom_sharing_domain";
    private static final String CUSTOM_DOMAIN_PRESET_SETTING = "newx.links.custom_sharing_domain_preset";
    private static final String PRESET_CUSTOM = "custom";
    private static final String PERMANENT_LINKS_SETTING = "newx.links.permanent_share_links";
    private static final String REMOVE_SHARE_TRACKING_QUERY_SETTING = "newx.links.remove_share_tracking_query";
    private static final String VALIDATION_PATH = "/i/status/0";
    private static final Pattern STATUS_PATH = Pattern.compile("^/[^/]+/status/([0-9]+)(/.*)?$");
    private static final Pattern PROFILE_USER_PATH = Pattern.compile("^/i/user/([0-9]+)(?:/.*)?$");
    private static final Pattern NUMERIC_USER_ID = Pattern.compile("[0-9]+");
    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "t",
            "s",
            "a",
            "ref_src",
            "ref_url",
            "mx",
            "fbclid",
            "gclid",
            "si",
            "igsh"
    )));

    private ShareUrlResolver() {
    }

    public static boolean isValidCustomDomain(String input) {
        if (input == null) return false;

        String trimmedInput = input.trim();
        if (trimmedInput.isEmpty()) return true;

        String normalizedDomain = normalizeCustomDomain(trimmedInput);
        if (normalizedDomain.isEmpty()) return false;

        return isValidNormalizedDomain(normalizedDomain);
    }

    public static String rewriteSharedUrl(String urlString) {
        if (urlString == null) return null;

        boolean permanentLinks = readBoolean(PERMANENT_LINKS_SETTING, false);
        boolean removeTracking = readBoolean(REMOVE_SHARE_TRACKING_QUERY_SETTING, false);
        String customDomain = configuredCustomDomain();
        return rewriteSharedUrl(urlString, permanentLinks, removeTracking, customDomain);
    }

    static String rewriteSharedUrl(String urlString, String customDomainInput) {
        return rewriteSharedUrl(urlString, false, true, customDomainInput);
    }

    static String rewriteSharedUrl(
            String urlString,
            boolean removeShareTrackingParameter,
            String customDomainInput
    ) {
        return rewriteSharedUrl(urlString, false, removeShareTrackingParameter, customDomainInput);
    }

    static String rewriteSharedUrl(
            String urlString,
            boolean permanentLinksEnabled,
            boolean removeShareTrackingParameter,
            String customDomainInput
    ) {
        if (urlString == null) return null;

        String current = urlString;
        if (permanentLinksEnabled) {
            try {
                current = rewritePermanentPath(current);
            } catch (Exception exception) {
                NewXLogger.printException(() -> "Failed to rewrite NewX permanent URL", exception);
            }
        }
        if (removeShareTrackingParameter) {
            try {
                current = removeShareAttributionParameter(current);
            } catch (Exception exception) {
                NewXLogger.printException(() -> "Failed to strip NewX tracking parameters", exception);
            }
        }
        try {
            current = rewriteCustomDomain(current, customDomainInput);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to rewrite NewX custom sharing domain", exception);
        }
        return current;
    }

    /** Rewrites a profile route using the stable account ID when permanent links are enabled, plus tracking strip and custom domain. */
    public static String rewriteProfileUrl(String urlString, Object profile) {
        if (urlString == null) return null;

        boolean permanentLinks = readBoolean(PERMANENT_LINKS_SETTING, false);
        boolean removeTracking = readBoolean(REMOVE_SHARE_TRACKING_QUERY_SETTING, false);
        String customDomain = configuredCustomDomain();
        return rewriteProfileUrl(urlString, profile, permanentLinks, removeTracking, customDomain);
    }

    static String rewriteProfileUrl(
            String urlString,
            Object profile,
            boolean permanentLinksEnabled,
            boolean removeShareTrackingParameter,
            String customDomainInput
    ) {
        if (urlString == null) return null;

        String current = urlString;
        if (permanentLinksEnabled) {
            try {
                String userId = profileUserId(profile);
                if (userId == null) userId = profileUserIdFromUrl(current);
                if (userId != null) {
                    String fragment = extractRawFragment(current);
                    current = permanentUrl("/i/user/" + userId, null, fragment);
                }
            } catch (Exception exception) {
                NewXLogger.printException(() -> "Failed to rewrite NewX permanent profile link", exception);
            }
        }
        if (removeShareTrackingParameter) {
            try {
                current = removeShareAttributionParameter(current);
            } catch (Exception exception) {
                NewXLogger.printException(() -> "Failed to strip NewX profile tracking parameters", exception);
            }
        }
        try {
            current = rewriteCustomDomain(current, customDomainInput);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to rewrite NewX profile custom sharing domain", exception);
        }
        return current;
    }

    private static boolean readBoolean(String key, boolean defaultValue) {
        try {
            return SettingsRegistry.getBooleanOrDefault(key, defaultValue);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read NewX share setting " + key, exception);
            return defaultValue;
        }
    }

    private static String configuredCustomDomain() {
        try {
            String preset = SettingsRegistry.getStringOrDefault(CUSTOM_DOMAIN_PRESET_SETTING, PRESET_CUSTOM);
            if (preset != null) {
                String trimmedPreset = preset.trim();
                if (!trimmedPreset.isEmpty() && !PRESET_CUSTOM.equalsIgnoreCase(trimmedPreset)) {
                    return trimmedPreset;
                }
            }
            return SettingsRegistry.getStringOrDefault(CUSTOM_DOMAIN_SETTING, "");
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read NewX custom sharing domain setting", exception);
            return "";
        }
    }

    private static String rewritePermanentPath(String urlString) throws Exception {
        URL url = new URL(urlString);
        if (!isXHost(url.getHost())) return urlString;

        URI uri = url.toURI();
        String path = uri.getRawPath();
        String fragment = uri.getRawFragment();
        if (path == null) return urlString;

        Matcher status = STATUS_PATH.matcher(path);
        if (status.matches()) {
            String suffix = status.group(2) == null ? "" : status.group(2);
            return permanentUrl("/i/status/" + status.group(1) + suffix, uri.getRawQuery(), fragment);
        }

        Matcher profile = PROFILE_USER_PATH.matcher(path);
        if (profile.matches()) {
            return permanentUrl("/i/user/" + profile.group(1), null, fragment);
        }
        return urlString;
    }

    private static String extractRawFragment(String urlString) {
        int hashIndex = urlString.indexOf('#');
        if (hashIndex < 0 || hashIndex + 1 >= urlString.length()) return null;
        return urlString.substring(hashIndex + 1);
    }

    private static String profileUserId(Object profile) {
        if (profile == null) return null;

        String profileId = ToStringParser.fieldValue(profile.toString(), "id");
        return isNumericUserId(profileId) ? profileId : null;
    }

    private static String profileUserIdFromUrl(String urlString) throws Exception {
        URL url = new URL(urlString);
        if (!isXHost(url.getHost())) return null;

        String path = url.toURI().getRawPath();
        if (path == null) return null;
        Matcher profile = PROFILE_USER_PATH.matcher(path);
        return profile.matches() ? profile.group(1) : null;
    }

    private static boolean isNumericUserId(String userId) {
        return userId != null && NUMERIC_USER_ID.matcher(userId).matches();
    }

    static boolean isXHost(String host) {
        if (host == null) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        return "x.com".equals(lower)
                || "www.x.com".equals(lower)
                || "mobile.x.com".equals(lower)
                || "twitter.com".equals(lower)
                || "www.twitter.com".equals(lower)
                || "mobile.twitter.com".equals(lower);
    }

    private static String permanentUrl(String path, String query, String fragment) throws Exception {
        String file = query == null || query.isEmpty() ? path : path + "?" + query;
        String base = new URL("https", "x.com", -1, file).toExternalForm();
        return fragment == null || fragment.isEmpty() ? base : base + "#" + fragment;
    }

    private static String rewriteCustomDomain(String urlString, String customDomainInput) throws Exception {
        String customDomain = normalizeCustomDomain(customDomainInput == null ? "" : customDomainInput);
        if (customDomain.isEmpty() || !isValidNormalizedDomain(customDomain)) return urlString;

        URL url = new URL(urlString);
        if (!isXHost(url.getHost())) return urlString;
        String rewrittenUrl = new URL(url.getProtocol(), customDomain, url.getPort(), url.getFile()).toString();
        return url.getRef() == null ? rewrittenUrl : rewrittenUrl + "#" + url.getRef();
    }

    private static String removeShareAttributionParameter(String urlString) throws Exception {
        URL url = new URL(urlString);
        if (!isXHost(url.getHost())) return urlString;

        int fragmentIndex = urlString.indexOf('#');
        String fragment = fragmentIndex < 0 ? "" : urlString.substring(fragmentIndex);
        String withoutFragment = fragmentIndex < 0 ? urlString : urlString.substring(0, fragmentIndex);
        int queryIndex = withoutFragment.indexOf('?');
        if (queryIndex < 0) return urlString;

        String query = withoutFragment.substring(queryIndex + 1);
        StringBuilder retainedParameters = new StringBuilder();
        boolean removedParameter = false;
        boolean firstRetainedParameter = true;
        for (String parameter : query.split("&", -1)) {
            int valueSeparator = parameter.indexOf('=');
            String name = valueSeparator < 0 ? parameter : parameter.substring(0, valueSeparator);
            if (isTrackingParameter(name)) {
                removedParameter = true;
                continue;
            }
            if (!firstRetainedParameter) retainedParameters.append('&');
            retainedParameters.append(parameter);
            firstRetainedParameter = false;
        }
        if (!removedParameter) return urlString;

        StringBuilder result = new StringBuilder(withoutFragment.substring(0, queryIndex));
        if (!firstRetainedParameter) result.append('?').append(retainedParameters);
        return result.append(fragment).toString();
    }

    private static boolean isTrackingParameter(String name) {
        if (name == null || name.isEmpty()) return false;
        String lower = name.toLowerCase(Locale.ROOT);
        return TRACKING_PARAMS.contains(lower) || lower.startsWith("utm_");
    }

    static String normalizeCustomDomain(String input) {
        String normalized = input.trim();
        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.startsWith("https://")) {
            normalized = normalized.substring("https://".length());
        } else if (lower.startsWith("http://")) {
            normalized = normalized.substring("http://".length());
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static boolean isValidNormalizedDomain(String domain) {
        try {
            URI candidate = new URI("https://" + domain + VALIDATION_PATH);
            return domain.equalsIgnoreCase(candidate.getHost());
        } catch (Exception exception) {
            return false;
        }
    }
}
