/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Clean-room on-device Phishing &amp; Punycode Link Guard for Messenger X0R.
 *
 * <p>Evaluates clicked URLs (after unwrapping Meta's {@code l.facebook.com}/{@code l.messenger.com}
 * link shims) purely offline with zero telemetry: detects IDN Punycode ({@code xn--}), mixed-script
 * Cyrillic/Greek homograph characters, {@code @} authority spoofing, raw IP hosts, credential-bait
 * plain HTTP links, URL shorteners, and brand impersonation targeting Vietnamese banks, e-wallets,
 * government portals, and Meta/global services. 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerPhishingGuard {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Pattern IPV4_PATTERN =
            Pattern.compile("^(\\d{1,3}\\.){3}\\d{1,3}$");

    private static final Set<String> SHORTENERS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "bit.ly", "tinyurl.com", "rb.gy", "cutt.ly", "is.gd", "rebrand.ly",
            "s.id", "shorturl.at", "gg.gg", "t.ly", "tiny.cc", "ow.ly", "buff.ly", "v.gd"
    )));

    private static final Set<String> HIGH_ABUSE_TLDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "xyz", "top", "click", "loan", "buzz", "tk", "ml", "ga", "cf", "gq",
            "icu", "cfd", "sbs", "vip", "pw", "work", "cam", "rest", "monster", "shop", "online", "site"
    )));

    private static final Map<String, Set<String>> BRAND_OFFICIAL_DOMAINS;
    static {
        Map<String, Set<String>> m = new HashMap<>();
        m.put("vietcombank", setOf("vietcombank.com.vn"));
        m.put("techcombank", setOf("techcombank.com", "techcombank.com.vn"));
        m.put("mbbank", setOf("mbbank.com.vn"));
        m.put("vietinbank", setOf("vietinbank.vn"));
        m.put("bidv", setOf("bidv.com.vn"));
        m.put("agribank", setOf("agribank.com.vn"));
        m.put("tpbank", setOf("tpb.vn", "tpbank.vn"));
        m.put("vpbank", setOf("vpbank.com.vn"));
        m.put("sacombank", setOf("sacombank.com.vn"));
        m.put("momo", setOf("momo.vn"));
        m.put("zalopay", setOf("zalopay.vn"));
        m.put("vnpay", setOf("vnpay.vn"));
        m.put("viettelpay", setOf("viettelmoney.vn", "viettelpay.vn"));
        m.put("vneid", setOf("vneid.gov.vn", "bocongan.gov.vn"));
        m.put("dichvucong", setOf("dichvucong.gov.vn"));
        m.put("facebook", setOf("facebook.com", "fb.com", "fb.me", "facebook.net"));
        m.put("messenger", setOf("messenger.com", "m.me"));
        m.put("instagram", setOf("instagram.com", "instagr.am"));
        m.put("paypal", setOf("paypal.com", "paypal.me"));
        m.put("apple", setOf("apple.com", "icloud.com"));
        m.put("icloud", setOf("icloud.com", "apple.com"));
        m.put("binance", setOf("binance.com", "binance.us"));
        BRAND_OFFICIAL_DOMAINS = Collections.unmodifiableMap(m);
    }

    private static final String[] CREDENTIAL_PATH_HINTS = {
            "login", "signin", "verify", "confirm", "account", "security",
            "password", "otp", "banking", "wallet", "xacminh", "dangnhap", "khoiphuc", "nhanqua"
    };

    private static volatile String allowOnceUrl = "";
    private static volatile long allowOnceExpiresMs = 0L;

    private MessengerPhishingGuard() {}

    public static final class RiskReport {
        public final String normalizedUrl;
        public final String host;
        public final int score;
        public final List<String> reasons;

        RiskReport(String normalizedUrl, String host, int score, List<String> reasons) {
            this.normalizedUrl = normalizedUrl;
            this.host = host;
            this.score = score;
            this.reasons = Collections.unmodifiableList(reasons);
        }

        public boolean isRisky() {
            return score >= 40 && !reasons.isEmpty();
        }
    }

    /**
     * Hook entrypoint for external-browser {@code Intent} launchers ({@code SecureContextHelper}):
     * inspects {@code ACTION_VIEW} intents with http/https data URIs.
     */
    public static boolean interceptUnsafeIntent(Context ctx, Intent intent) {
        if (intent == null) return false;
        try {
            String act = intent.getAction();
            if (act != null && !Intent.ACTION_VIEW.equals(act)) return false;
            Uri data = intent.getData();
            if (data == null) return false;
            return interceptUnsafeUrl(ctx, data);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Hook entrypoint injected at top of {@code MessengerBrowserLauncher} and {@code InstagramLinkLauncher}.
     *
     * @return {@code true} if navigation was intercepted and a warning dialog was shown; {@code false} to proceed.
     */
    public static boolean interceptUnsafeUrl(Context ctx, Uri uri) {
        if (uri == null) return false;
        boolean phishingOn = MessengerSettings.isActive(MessengerPatchFeature.PHISHING_LINK_GUARD);
        boolean pipOn = MessengerSettings.isActive(MessengerPatchFeature.X0R_INLINE_VIDEO_PIP);
        if (!phishingOn && !pipOn) return false;
        try {
            String raw = uri.toString();
            if (raw == null || raw.isEmpty()) return false;
            String cleaned = unwrapAndNormalize(raw);
            if (isAllowedOnce(cleaned)) return false;

            if (phishingOn) {
                RiskReport report = analyzeUrl(cleaned);
                if (report.isRisky()) {
                    Activity hostAct = ctx instanceof Activity ? (Activity) ctx : MessengerRuntime.getCurrentActivity();
                    if (hostAct == null || hostAct.isFinishing() || hostAct.isDestroyed()) {
                        return false;
                    }
                    MAIN.post(() -> showWarningDialog(hostAct, report));
                    return true;
                }
            }
            if (pipOn && MessengerWave8Helpers.maybeOpenFloatingVideoPlayer(cleaned)) {
                return true;
            }
            return false;
        } catch (Throwable t) {
            MessengerLogger.w("PhishingLinkGuard skipped: " + t.getMessage());
            return false;
        }
    }

    /** Pure-JVM offline URL risk analyzer (unit-tested without Android runtime). */
    public static RiskReport analyzeUrl(String rawUrl) {
        String normalized = unwrapAndNormalize(rawUrl);
        List<String> reasons = new ArrayList<>();
        int score = 0;
        if (normalized.isEmpty()) {
            return new RiskReport("", "", 0, reasons);
        }

        URI parsed;
        try {
            parsed = new URI(normalized);
        } catch (Throwable ignored) {
            return new RiskReport(normalized, "", 0, reasons);
        }
        String scheme = parsed.getScheme() != null ? parsed.getScheme().toLowerCase(Locale.ROOT) : "";
        if (!"http".equals(scheme) && !"https".equals(scheme)) {
            return new RiskReport(normalized, "", 0, reasons);
        }

        String rawAuthority = parsed.getRawAuthority() != null ? parsed.getRawAuthority() : "";
        if (rawAuthority.contains("@")) {
            score += 80;
            reasons.add(MessengerI18n.t(
                    "Chứa ký tự '@' đánh lừa tên miền hiển thị",
                    "Contains '@' authority spoofing trick"));
        }

        String host = parsed.getHost();
        if (host == null || host.isEmpty()) {
            // Fallback for non-ASCII hosts where java.net.URI.getHost() returns null
            host = extractHostFallback(rawAuthority);
        }
        if (host.isEmpty()) {
            return new RiskReport(normalized, "", score, reasons);
        }
        String lowerHost = host.toLowerCase(Locale.ROOT);
        while (lowerHost.endsWith(".")) {
            lowerHost = lowerHost.substring(0, lowerHost.length() - 1);
        }

        // 1. Punycode IDN (xn--)
        boolean hasPunycode = false;
        for (String label : lowerHost.split("\\.")) {
            if (label.startsWith("xn--")) {
                hasPunycode = true;
                break;
            }
        }
        if (hasPunycode) {
            score += 75;
            reasons.add(MessengerI18n.t(
                    "Tên miền mã hóa Punycode (xn--) có nguy cơ giả mạo ký tự",
                    "Punycode IDN domain (xn--) — potential lookalike homograph"));
        }

        // 2. Non-ASCII / Mixed-script homograph (Cyrillic/Greek mixed with Latin)
        if (hasConfusableNonAscii(lowerHost)) {
            score += 80;
            reasons.add(MessengerI18n.t(
                    "Tên miền trộn ký tự lạ (Cyrillic/Hy Lạp) giả dạng chữ Latinh",
                    "Domain mixes non-Latin lookalike characters (homograph spoof)"));
        }

        // 3. Raw IP address host (IPv4 or IPv6)
        boolean isIpHost = IPV4_PATTERN.matcher(lowerHost).matches()
                || (lowerHost.startsWith("[") && lowerHost.endsWith("]"));
        if (isIpHost && !isPrivateLoopback(lowerHost)) {
            score += 70;
            reasons.add(MessengerI18n.t(
                    "Liên kết trỏ thẳng địa chỉ IP thay vì tên miền chính thức",
                    "Link points directly to a raw IP address instead of a domain"));
        }

        // 4. URL shortener hiding destination
        if (SHORTENERS.contains(lowerHost)) {
            score += 45;
            reasons.add(MessengerI18n.t(
                    "Liên kết rút gọn (" + lowerHost + ") ẩn địa chỉ đích thật",
                    "Shortened redirector (" + lowerHost + ") hides the true destination"));
        }

        // 5. Brand impersonation on non-official domain
        String brandHit = detectImpersonatedBrand(lowerHost);
        if (brandHit != null) {
            score += 75;
            reasons.add(MessengerI18n.t(
                    "Tên miền lạ có dấu hiệu giả mạo thương hiệu \"" + brandHit + "\"",
                    "Unofficial domain appears to impersonate \"" + brandHit + "\""));
        }

        // 6. Plain HTTP credential / login / OTP bait
        String pathAndQuery = ((parsed.getRawPath() != null ? parsed.getRawPath() : "")
                + " " + (parsed.getRawQuery() != null ? parsed.getRawQuery() : "")).toLowerCase(Locale.ROOT);
        boolean hasCredHint = false;
        for (String h : CREDENTIAL_PATH_HINTS) {
            if (pathAndQuery.contains(h) || lowerHost.contains(h)) {
                hasCredHint = true;
                break;
            }
        }
        if ("http".equals(scheme) && hasCredHint) {
            score += 55;
            reasons.add(MessengerI18n.t(
                    "Kết nối HTTP không mã hóa dẫn tới trang đăng nhập/xác minh",
                    "Unencrypted HTTP link pointing to a login/verification page"));
        }

        // 7. High-abuse TLD + suspicious keyword or deep deceptive subdomain
        String tld = extractTld(lowerHost);
        if (HIGH_ABUSE_TLDS.contains(tld) && (hasCredHint || lowerHost.split("\\.").length >= 4)) {
            score += 45;
            reasons.add(MessengerI18n.t(
                    "Đuôi tên miền rủi ro cao (." + tld + ") kèm từ khóa nhạy cảm",
                    "High-abuse TLD (." + tld + ") combined with deceptive path/subdomains"));
        }

        return new RiskReport(normalized, lowerHost, score, reasons);
    }

    private static void showWarningDialog(final Activity activity, final RiskReport report) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            boolean light = MessengerSettings.resolveUiLight(activity);
            StringBuilder body = new StringBuilder();
            body.append(MessengerI18n.t("Địa chỉ đích:\n", "Destination URL:\n"))
                    .append(report.normalizedUrl.length() > 260
                            ? report.normalizedUrl.substring(0, 259) + "…"
                            : report.normalizedUrl)
                    .append("\n\n")
                    .append(MessengerI18n.t("Lý do cảnh báo:\n", "Risk indicators:\n"));
            for (String r : report.reasons) {
                body.append("• ").append(r).append("\n");
            }
            body.append("\n").append(MessengerI18n.t(
                    "Không nhập mật khẩu, mã OTP ngân hàng hoặc tải tệp APK từ liên kết lạ.",
                    "Never enter passwords, bank OTP codes, or install APKs from untrusted links."));

            final MessengerSettingsUi ui = new MessengerSettingsUi(activity, light);
            android.widget.ScrollView scroller = new android.widget.ScrollView(activity);
            scroller.setVerticalScrollBarEnabled(false);
            android.widget.LinearLayout col = ui.column();
            ui.add(col, ui.notice(body.toString(), true), 0);
            final android.app.Dialog[] dlgRef = new android.app.Dialog[1];
            android.widget.Button openAnywayBtn = ui.destructiveButton(
                    MessengerI18n.t("Vẫn mở liên kết", "Open anyway"));
            openAnywayBtn.setOnClickListener(v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                allowOnceUrl = report.normalizedUrl;
                allowOnceExpiresMs = System.currentTimeMillis() + 6_000L;
                try {
                    Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(report.normalizedUrl));
                    view.addCategory(Intent.CATEGORY_BROWSABLE);
                    view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(view);
                } catch (Throwable err) {
                    MessengerLogger.w("PhishingLinkGuard override open failed: " + err.getMessage());
                }
            });
            ui.add(col, openAnywayBtn, 10);
            scroller.addView(col);
            dlgRef[0] = MessengerSettingsDialog.showAuroraSheetDialog(
                    activity, ui,
                    MessengerI18n.t("⚠ Cảnh báo liên kết đáng ngờ", "⚠ Suspicious Link Warning"),
                    null, scroller,
                    MessengerI18n.t("Đóng (An toàn)", "Block (Safe)"), null, null);
        } catch (Throwable t) {
            MessengerLogger.w("showWarningDialog failed: " + t.getMessage());
        }
    }

    private static String unwrapAndNormalize(String rawUrl) {
        if (rawUrl == null) return "";
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) return "";
        try {
            String cleaned = MessengerLinkCleaner.cleanUrlString(trimmed);
            return cleaned != null && !cleaned.isEmpty() ? cleaned : trimmed;
        } catch (Throwable ignored) {
            return trimmed;
        }
    }

    private static boolean isAllowedOnce(String normalized) {
        if (normalized == null || normalized.isEmpty()) return false;
        long exp = allowOnceExpiresMs;
        if (exp > 0L && System.currentTimeMillis() <= exp && normalized.equals(allowOnceUrl)) {
            allowOnceUrl = "";
            allowOnceExpiresMs = 0L;
            return true;
        }
        return false;
    }

    private static String extractHostFallback(String rawAuthority) {
        if (rawAuthority == null || rawAuthority.isEmpty()) return "";
        String a = rawAuthority;
        int at = a.lastIndexOf('@');
        if (at >= 0) a = a.substring(at + 1);
        if (a.startsWith("[")) {
            int end = a.indexOf(']');
            return end > 0 ? a.substring(0, end + 1) : a;
        }
        int colon = a.indexOf(':');
        return colon > 0 ? a.substring(0, colon) : a;
    }

    private static boolean hasConfusableNonAscii(String host) {
        for (int i = 0; i < host.length(); i++) {
            char c = host.charAt(i);
            if (c > 0x7F) {
                return true;
            }
        }
        return false;
    }

    private static boolean isPrivateLoopback(String host) {
        return "127.0.0.1".equals(host) || "0.0.0.0".equals(host) || "[::1]".equals(host);
    }

    private static String detectImpersonatedBrand(String lowerHost) {
        for (Map.Entry<String, Set<String>> e : BRAND_OFFICIAL_DOMAINS.entrySet()) {
            String brand = e.getKey();
            if (!lowerHost.contains(brand)) continue;
            boolean official = false;
            for (String allowed : e.getValue()) {
                if (lowerHost.equals(allowed) || lowerHost.endsWith("." + allowed)) {
                    official = true;
                    break;
                }
            }
            if (!official) {
                return brand;
            }
        }
        return null;
    }

    private static String extractTld(String lowerHost) {
        int dot = lowerHost.lastIndexOf('.');
        return (dot >= 0 && dot < lowerHost.length() - 1) ? lowerHost.substring(dot + 1) : "";
    }

    private static Set<String> setOf(String... items) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(items)));
    }

    static void clearTestState() {
        allowOnceUrl = "";
        allowOnceExpiresMs = 0L;
    }
}
