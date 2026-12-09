// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderUrlCleaner.java
// Java / Android API 26+ / Tracking-parameter sanitizer for shared & copied Tinder links

package app.zaxor.extension.tinder;

import android.content.Intent;

import java.net.URI;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class TinderUrlCleaner {

    private static final Pattern URL_RE = Pattern.compile("https?://[^\\s<>\"'\\)\\]]+");

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "gclid", "dclid", "msclkid", "si", "pid",
            "af_dp", "af_web_dp", "af_channel", "af_adset", "af_ad", "af_sub1", "af_sub2",
            "af_sub3", "af_sub4", "af_sub5", "af_force_deeplink", "af_c_id",
            "shortlink", "is_retargeting", "source_caller",
            "tinder_ref", "ref", "referral", "campaign", "share_id"
    )));

    private static final Set<String> AUTH_PROTECTED_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "state", "nonce", "code", "code_challenge", "code_challenge_method", "code_verifier",
            "redirect_uri", "response_type", "client_id",
            "scope", "token", "access_token", "id_token", "auth", "session", "otp", "login", "verify"
    )));

    private static final Pattern AUTH_PATH_SEGMENT_RE = Pattern.compile(
            "/(?:oauth|login|signin|sign-in|email-login|sms-auth|auth|sso|verify|otp|callback|magic)(?:/|$)",
            Pattern.CASE_INSENSITIVE
    );

    private TinderUrlCleaner() {
    }

    public static boolean isAuthUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        try {
            URI uri = URI.create(url);
            String path = uri.getPath();
            if (path != null && AUTH_PATH_SEGMENT_RE.matcher(path).find()) {
                return true;
            }
        } catch (Throwable ignored) {
            int qIdx = url.indexOf('?');
            int hIdx = url.indexOf('#');
            int end = url.length();
            if (qIdx >= 0 && qIdx < end) end = qIdx;
            if (hIdx >= 0 && hIdx < end) end = hIdx;
            if (AUTH_PATH_SEGMENT_RE.matcher(url.substring(0, end)).find()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isTinderHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        return lower.equals("tinder.com") || lower.endsWith(".tinder.com")
                || lower.equals("gotinder.com") || lower.endsWith(".gotinder.com")
                || lower.equals("tinder.onelink.me");
    }

    public static String sanitizeUrl(String url) {
        if (url == null || url.isEmpty()) return url;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int firstHash = url.indexOf('#');
        if (firstHash >= 0 && firstHash < qIdx) {
            // '?' lives inside an SPA #fragment, not a query string
            return url;
        }
        try {
            if (isAuthUrl(url)) {
                return url;
            }
            URI uri = URI.create(url);
            if (!isTinderHost(uri.getHost())) {
                return url;
            }
            int hashIdx = url.indexOf('#', qIdx);
            String base = url.substring(0, qIdx);
            String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
            String fragment = hashIdx >= 0 ? url.substring(hashIdx) : "";

            String[] parts = query.split("&");
            // If ANY query parameter is an auth/OAuth/OTP/PKCE/magic-link key, preserve the entire URL untouched
            for (String part : parts) {
                if (part.isEmpty()) continue;
                int eq = part.indexOf('=');
                String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
                if (AUTH_PROTECTED_PARAMS.contains(key)) {
                    return url;
                }
            }

            StringBuilder kept = new StringBuilder();
            boolean changed = false;
            for (String part : parts) {
                if (part.isEmpty()) {
                    changed = true;
                    continue;
                }
                int eq = part.indexOf('=');
                String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
                if (TRACKING_PARAMS.contains(key) || key.startsWith("utm_") || key.startsWith("af_")) {
                    changed = true;
                    continue;
                }
                if (kept.length() > 0) kept.append('&');
                kept.append(part);
            }
            if (!changed) return url;
            return kept.length() > 0 ? base + "?" + kept + fragment : base + fragment;
        } catch (Throwable ignored) {
            return url;
        }
    }

    public static String sanitizeText(String input) {
        if (input == null || input.isEmpty()) return input;
        if (!input.contains("http://") && !input.contains("https://")) return input;
        Matcher m = URL_RE.matcher(input);
        StringBuffer sb = new StringBuffer();
        boolean anyChanged = false;
        while (m.find()) {
            String raw = m.group();
            String cleaned = sanitizeUrl(raw);
            if (!raw.equals(cleaned)) {
                anyChanged = true;
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!anyChanged) return input;
        m.appendTail(sb);
        return sb.toString();
    }

    /** Hook for ClipData.newPlainText(CharSequence label, CharSequence text). */
    public static CharSequence sanitizeClipboardText(CharSequence text) {
        if (text == null) return null;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.SANITIZE_SHARING_LINKS)) return text;
        String raw = text.toString();
        String cleaned = sanitizeText(raw);
        if (!raw.equals(cleaned)) {
            TinderHooks.recordHit(TinderPatchFeature.SANITIZE_SHARING_LINKS.featureId);
            return cleaned;
        }
        return text;
    }

    /** Hook for Intent.putExtra(String name, String value). */
    public static String sanitizeIntentExtraString(String name, String value) {
        if (value == null || !Intent.EXTRA_TEXT.equals(name)) return value;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.SANITIZE_SHARING_LINKS)) return value;
        String cleaned = sanitizeText(value);
        if (!value.equals(cleaned)) {
            TinderHooks.recordHit(TinderPatchFeature.SANITIZE_SHARING_LINKS.featureId);
        }
        return cleaned;
    }

    /** Hook for Intent.putExtra(String name, CharSequence value). */
    public static CharSequence sanitizeIntentExtraCharSequence(String name, CharSequence value) {
        if (value == null || !Intent.EXTRA_TEXT.equals(name)) return value;
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.SANITIZE_SHARING_LINKS)) return value;
        String raw = value.toString();
        String cleaned = sanitizeText(raw);
        if (!raw.equals(cleaned)) {
            TinderHooks.recordHit(TinderPatchFeature.SANITIZE_SHARING_LINKS.featureId);
            return cleaned;
        }
        return value;
    }
}
