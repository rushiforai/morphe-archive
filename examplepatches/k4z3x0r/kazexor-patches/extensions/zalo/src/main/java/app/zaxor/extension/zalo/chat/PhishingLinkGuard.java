/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.IDN;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.Browser;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * 100% client-side, non-root anti-phishing & Punycode/IDN link guard for Zalo.
 *
 * <p>Intercepts tapped links before opening in Zalo's WebView or an external browser, flags:
 * <ul>
 *   <li>IDN / Punycode ({@code xn--}) and mixed-script Cyrillic/Greek homoglyph domains</li>
 *   <li>{@code @} userinfo authority spoofing (e.g. {@code https://vietcombank.com.vn@evil.xyz})</li>
 *   <li>Direct {@code .apk} / installer downloads and dangerous non-HTTP schemes</li>
 *   <li>Raw IPv4/IPv6/decimal/hex IP URLs</li>
 *   <li>Vietnamese bank, VNeID/government, e-wallet, courier, and Zalo lookalike domains (with strict official allowlist)</li>
 *   <li>URL shorteners ({@code bit.ly}, {@code tinyurl.com}, {@code bom.so}, etc.) with off-UI-thread SSRF-hardened HEAD-only redirect preview</li>
 * </ul>
 */
public final class PhishingLinkGuard {
    private static final String TAG = "PhishingLinkGuard";
    public static final int RISK_SAFE = 0;
    public static final int RISK_NOTICE = 1;
    public static final int RISK_WARNING = 2;
    public static final int RISK_CRITICAL = 3;

    public static final String REASON_DANGEROUS_SCHEME = "dangerous_scheme";
    public static final String REASON_PUNYCODE = "punycode";
    public static final String REASON_HOMOGLYPH = "homoglyph";
    public static final String REASON_USERINFO_SPOOF = "userinfo_spoof";
    public static final String REASON_DIRECT_APK = "direct_apk";
    public static final String REASON_BRAND_SPOOF = "brand_spoof";
    public static final String REASON_IP_LITERAL = "ip_literal";
    public static final String REASON_SUSPICIOUS_TLD = "suspicious_tld";
    public static final String REASON_SHORTENER = "shortener";
    public static final String REASON_BIDI_OVERRIDE = "bidi_override";

    private static final int MAX_REDIRECT_HOPS = 5;
    private static final int HEAD_TIMEOUT_MS = 3500;
    private static final long APPROVAL_TTL_MS = 15_000L;

    private static final ExecutorService UNSHORTEN_EXECUTOR = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "zaxor-link-guard");
        t.setDaemon(true);
        return t;
    });

    private static final Object APPROVAL_LOCK = new Object();
    private static final Map<String, Long> APPROVED_ONCE = new HashMap<>();

    /** Official Vietnamese & Zalo domains exempted from brand-impersonation alerts. */
    private static final Set<String> OFFICIAL_DOMAINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "zalo.me", "zaloapp.com", "zalo.vn", "zalopay.vn", "zing.vn", "vng.com.vn", "zdn.vn", "zadn.vn",
        "gov.vn", "chinhphu.vn", "dichvucong.gov.vn", "vneid.gov.vn", "bocongan.gov.vn",
        "gdt.gov.vn", "baohiemxahoi.gov.vn", "evn.com.vn",
        "vietcombank.com.vn", "techcombank.com", "techcombank.com.vn", "bidv.com.vn",
        "vietinbank.vn", "agribank.com.vn", "mbbank.com.vn", "acb.com.vn", "vpbank.com.vn",
        "tpb.vn", "sacombank.com.vn", "hdbank.com.vn", "vib.com.vn", "shb.com.vn", "ocb.com.vn",
        "msb.com.vn", "eximbank.com.vn", "seabank.com.vn", "lpbank.com.vn", "namabank.com.vn",
        "pvcombank.com.vn", "baca-bank.vn", "shinhan.com.vn", "timo.vn", "cake.vn",
        "momo.vn", "vnpay.vn", "shopeepay.vn", "viettelmoney.vn", "viettel.vn", "vnpt.vn", "mobifone.vn",
        "shopee.vn", "lazada.vn", "tiki.vn", "spx.vn", "ghn.vn", "ghtk.vn", "giaohangtietkiem.vn",
        "viettelpost.com.vn", "jtexpress.vn", "vnpost.vn", "facebook.com", "google.com", "youtube.com"
    )));

    /** Common URL shorteners whose destination should be previewed before opening. */
    private static final Set<String> SHORTENER_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "bit.ly", "bitly.com", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd", "v.gd",
        "rebrand.ly", "cutt.ly", "rb.gy", "shorturl.at", "tiny.cc", "short.io", "s.id",
        "bom.so", "bom.to", "s.net.vn", "by.com.vn", "rg.link", "l.linklyhq.com",
        "t.ly", "bl.ink", "lnkd.in", "shrtco.de", "urlz.fr", "kutt.it", "rotf.lol"
    )));

    /** High-abuse free/cheap TLDs frequently used in Vietnamese phishing campaigns. */
    private static final Set<String> SUSPICIOUS_TLDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "tk", "ml", "ga", "cf", "gq", "xyz", "top", "click", "cfd", "sbs", "icu", "vip", "buzz", "monster", "rest", "loan", "work"
    )));

    /** Brand stems commonly spoofed in Vietnamese Zalo scams. */
    private static final String[] PROTECTED_BRAND_STEMS = {
        "vietcombank", "vcbdigibank", "vietc0mbank", "vcb-", "-vcb",
        "techcombank", "techc0mbank", "bidv-", "-bidv", "smartbanking",
        "vietinbank", "agribank", "mbbank", "vpbank", "tpbank", "sacombank",
        "hdbank", "eximbank", "seabank", "lpbank",
        "vneid", "vneld", "dichvucong", "dichvuconq", "thuedientu", "baohiemxahoi", "bocongan", "congan",
        "zalopay", "zalo-pay", "zalo-vn", "zalo-support", "zalo-verify", "zalo-security", "zalo0",
        "momo-vn", "momo-pay", "vnpay-", "shopeepay-", "viettelpost-", "giaohangnhanh-"
    };

    /** Lure keywords that combine with suspicious TLDs to indicate credential phishing. */
    private static final String[] PHISHING_LURE_WORDS = {
        "login", "verify", "confirm", "secure", "account", "bank", "otp", "wallet",
        "xacminh", "xacthuc", "dangnhap", "nhanthuong", "trungthuong", "capnhat", "hoantien", "dichvu", "canhbao"
    };

    private static final String[] DANGEROUS_DOWNLOAD_EXTS = {
        ".apk", ".xapk", ".apkm", ".apks", ".aab", ".exe", ".msi", ".scr", ".bat", ".cmd", ".ps1"
    };

    private PhishingLinkGuard() { }

    /** Baked to {@code true} by {@code PhishingLinkGuardPatch} when applied. */
    public static boolean isPatchApplied() {
        return false;
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.PHISHING_LINK_GUARD, true);
    }

    public static boolean isUnshortenEnabled(Context context) {
        return isEnabled(context) && ZaxorPrefs.bool(context, ZaxorPrefs.PHISHING_UNSHORTEN_PREVIEW, true);
    }

    public static final class Analysis {
        public final String originalUrl;
        public final String host;
        public final String displayHost;
        public final int riskLevel;
        public final boolean isShortener;
        public final List<String> reasons;

        public Analysis(String originalUrl, String host, String displayHost,
                int riskLevel, boolean isShortener, List<String> reasons) {
            this.originalUrl = originalUrl == null ? "" : originalUrl;
            this.host = host == null ? "" : host;
            this.displayHost = displayHost == null ? "" : displayHost;
            this.riskLevel = riskLevel;
            this.isShortener = isShortener;
            this.reasons = reasons == null ? Collections.<String>emptyList() : Collections.unmodifiableList(reasons);
        }

        public boolean isSuspicious() {
            return riskLevel >= RISK_WARNING;
        }

        public boolean shouldPrompt(boolean promptShorteners) {
            return riskLevel >= RISK_WARNING || (promptShorteners && isShortener);
        }
    }

    /** Pure deterministic URL security analyzer (unit-tested directly without Android framework). */
    public static Analysis analyzeUrl(String rawUrl) {
        if (rawUrl == null) {
            return new Analysis("", "", "", RISK_SAFE, false, Collections.<String>emptyList());
        }
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty()) {
            return new Analysis("", "", "", RISK_SAFE, false, Collections.<String>emptyList());
        }

        List<String> reasons = new ArrayList<>();
        int risk = RISK_SAFE;

        if (containsBidiOverride(trimmed)) {
            reasons.add(REASON_BIDI_OVERRIDE);
            risk = Math.max(risk, RISK_CRITICAL);
        }

        String lower = trimmed.toLowerCase(Locale.ROOT);
        int schemeSep = lower.indexOf(':');
        String scheme = schemeSep > 0 ? lower.substring(0, schemeSep) : "";
        if ("javascript".equals(scheme) || "data".equals(scheme) || "file".equals(scheme)
                || "intent".equals(scheme) || "vbscript".equals(scheme)) {
            reasons.add(REASON_DANGEROUS_SCHEME);
            return new Analysis(trimmed, "", "", RISK_CRITICAL, false, reasons);
        }

        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return new Analysis(trimmed, "", "", risk, false, reasons);
        }

        // Extract raw authority before /, ?, #, \
        String rest = trimmed.substring(lower.startsWith("https://") ? 8 : 7);
        int authEnd = rest.length();
        for (int i = 0; i < rest.length(); i++) {
            char c = rest.charAt(i);
            if (c == '/' || c == '?' || c == '#' || c == '\\') {
                authEnd = i;
                break;
            }
        }
        String rawAuthority = rest.substring(0, authEnd);
        String rawPathAndQuery = authEnd < rest.length() ? rest.substring(authEnd) : "";

        // Detect @ userinfo spoofing (e.g. https://vietcombank.com.vn@evil.xyz)
        int atIdx = rawAuthority.lastIndexOf('@');
        String hostPort = rawAuthority;
        if (atIdx >= 0) {
            reasons.add(REASON_USERINFO_SPOOF);
            risk = Math.max(risk, RISK_CRITICAL);
            hostPort = rawAuthority.substring(atIdx + 1);
        }

        // Strip brackets / port
        String rawHost = stripPort(hostPort);
        while (rawHost.endsWith(".")) {
            rawHost = rawHost.substring(0, rawHost.length() - 1);
        }
        String lowerHost = rawHost.toLowerCase(Locale.ROOT);
        String displayHost = lowerHost;

        // 1. Direct APK / executable download detection
        String cleanPath = extractPathLower(rawPathAndQuery);
        for (String ext : DANGEROUS_DOWNLOAD_EXTS) {
            if (cleanPath.endsWith(ext)) {
                reasons.add(REASON_DIRECT_APK);
                risk = Math.max(risk, RISK_CRITICAL);
                break;
            }
        }

        // 2. Punycode / IDN detection (xn--)
        boolean hasPunycode = false;
        String[] labels = lowerHost.split("\\.");
        for (String label : labels) {
            if (label.startsWith("xn--")) {
                hasPunycode = true;
                break;
            }
        }
        if (hasPunycode) {
            reasons.add(REASON_PUNYCODE);
            risk = Math.max(risk, RISK_CRITICAL);
            try {
                displayHost = IDN.toUnicode(lowerHost);
            } catch (Throwable ignored) { }
        }

        // 3. Mixed-script / non-ASCII homoglyph detection on either raw or IDN-decoded host
        if (hasHomoglyphScriptRisk(rawHost) || hasHomoglyphScriptRisk(displayHost)) {
            if (!reasons.contains(REASON_HOMOGLYPH)) {
                reasons.add(REASON_HOMOGLYPH);
            }
            risk = Math.max(risk, RISK_CRITICAL);
        }

        // 4. Raw IPv4 / IPv6 / decimal / hex IP literal host
        if (isIpLiteralHost(lowerHost)) {
            reasons.add(REASON_IP_LITERAL);
            risk = Math.max(risk, RISK_WARNING);
        }

        // 5. Official domain check vs Vietnamese brand lookalike / suspicious TLD lure
        boolean official = isOfficialDomain(lowerHost);
        if (!official && !lowerHost.isEmpty()) {
            String normalizedLookalike = foldLookalikeDigits(lowerHost);
            for (String stem : PROTECTED_BRAND_STEMS) {
                if (lowerHost.contains(stem) || normalizedLookalike.contains(stem)) {
                    reasons.add(REASON_BRAND_SPOOF);
                    risk = Math.max(risk, RISK_CRITICAL);
                    break;
                }
            }
            String tld = labels.length >= 2 ? labels[labels.length - 1] : "";
            if (SUSPICIOUS_TLDS.contains(tld)) {
                String combined = lowerHost + cleanPath;
                for (String lure : PHISHING_LURE_WORDS) {
                    if (combined.contains(lure)) {
                        reasons.add(REASON_SUSPICIOUS_TLD);
                        risk = Math.max(risk, RISK_WARNING);
                        break;
                    }
                }
            }
        }

        // 6. URL shortener detection
        boolean shortener = !official && isShortenerHost(lowerHost);
        if (shortener) {
            reasons.add(REASON_SHORTENER);
            risk = Math.max(risk, RISK_NOTICE);
        }

        return new Analysis(trimmed, lowerHost, displayHost, risk, shortener, reasons);
    }

    /** Returns true when {@code host} matches an official allowlisted domain or subdomain. */
    public static boolean isOfficialDomain(String host) {
        if (host == null || host.isEmpty()) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        if (OFFICIAL_DOMAINS.contains(lower)) return true;
        for (String official : OFFICIAL_DOMAINS) {
            if (lower.endsWith("." + official)) return true;
        }
        return false;
    }

    public static boolean isShortenerHost(String host) {
        if (host == null || host.isEmpty()) return false;
        String lower = host.toLowerCase(Locale.ROOT);
        if (lower.startsWith("www.")) lower = lower.substring(4);
        return SHORTENER_HOSTS.contains(lower);
    }

    /** Detects Cyrillic, Greek, or non-ASCII lookalike characters mixed into domain labels. */
    public static boolean hasHomoglyphScriptRisk(String host) {
        if (host == null || host.isEmpty()) return false;
        boolean hasLatin = false;
        boolean hasSuspiciousNonAscii = false;
        for (int i = 0; i < host.length(); ) {
            int cp = host.codePointAt(i);
            i += Character.charCount(cp);
            if ((cp >= 'a' && cp <= 'z') || (cp >= 'A' && cp <= 'Z')) {
                hasLatin = true;
            } else if (cp > 0x7F) {
                Character.UnicodeBlock block = Character.UnicodeBlock.of(cp);
                if (block == Character.UnicodeBlock.CYRILLIC
                        || block == Character.UnicodeBlock.CYRILLIC_SUPPLEMENTARY
                        || block == Character.UnicodeBlock.GREEK
                        || block == Character.UnicodeBlock.GREEK_EXTENDED
                        || block == Character.UnicodeBlock.HALFWIDTH_AND_FULLWIDTH_FORMS
                        || block == Character.UnicodeBlock.MATHEMATICAL_ALPHANUMERIC_SYMBOLS
                        || block == Character.UnicodeBlock.LATIN_1_SUPPLEMENT
                        || block == Character.UnicodeBlock.LATIN_EXTENDED_A
                        || block == Character.UnicodeBlock.LATIN_EXTENDED_B
                        || block == Character.UnicodeBlock.IPA_EXTENSIONS
                        || block == Character.UnicodeBlock.ARMENIAN
                        || block == Character.UnicodeBlock.CHEROKEE) {
                    hasSuspiciousNonAscii = true;
                }
            }
        }
        return hasSuspiciousNonAscii && (hasLatin || containsNonAsciiLetter(host));
    }

    private static boolean containsNonAsciiLetter(String s) {
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            if (cp > 0x7F && Character.isLetter(cp)) return true;
        }
        return false;
    }

    /** Detects raw IPv4, IPv6, decimal-encoded IP, or hex-encoded IP hostnames. */
    public static boolean isIpLiteralHost(String host) {
        if (host == null || host.isEmpty()) return false;
        if (host.indexOf(':') >= 0) return true; // IPv6 literal (with or without brackets)
        if (host.startsWith("0x") && host.length() > 4 && host.matches("0x[0-9a-f]+")) return true;
        if (host.matches("[0-9]{7,10}")) return true; // Decimal IPv4 integer (e.g. 3232235777)
        String[] parts = host.split("\\.");
        if (parts.length == 4) {
            for (String p : parts) {
                if (p.isEmpty() || p.length() > 3 || !p.matches("[0-9]+")) return false;
                int v = Integer.parseInt(p);
                if (v < 0 || v > 255) return false;
            }
            return true;
        }
        return false;
    }

    /**
     * Pure SSRF guard validating raw IPv4 (4-byte) or IPv6 (16-byte) address bytes.
     * Returns {@code true} ONLY for globally routable public unicast addresses.
     */
    public static boolean isPublicIpBytes(byte[] raw) {
        if (raw == null) return false;
        if (raw.length == 4) {
            int b0 = raw[0] & 0xFF;
            int b1 = raw[1] & 0xFF;
            if (b0 == 0 || b0 == 10 || b0 == 127) return false; // 0/8, 10/8, loopback
            if (b0 == 100 && (b1 & 0xC0) == 64) return false; // 100.64.0.0/10 CGNAT
            if (b0 == 169 && b1 == 254) return false; // link-local
            if (b0 == 172 && b1 >= 16 && b1 <= 31) return false; // RFC1918
            if (b0 == 192 && b1 == 168) return false; // RFC1918
            if (b0 == 192 && b1 == 0 && (raw[2] & 0xFF) == 0) return false; // IETF protocol
            if (b0 == 198 && (b1 == 18 || b1 == 19)) return false; // benchmarking
            if (b0 >= 224) return false; // multicast + reserved
            return true;
        }
        if (raw.length == 16) {
            // Check IPv4-mapped IPv6 ::ffff:a.b.c.d
            boolean v4Mapped = true;
            for (int i = 0; i < 10; i++) {
                if (raw[i] != 0) { v4Mapped = false; break; }
            }
            if (v4Mapped && (raw[10] & 0xFF) == 0xFF && (raw[11] & 0xFF) == 0xFF) {
                return isPublicIpBytes(new byte[] { raw[12], raw[13], raw[14], raw[15] });
            }
            // :: and ::1
            boolean allZeroPrefix = true;
            for (int i = 0; i < 15; i++) {
                if (raw[i] != 0) { allZeroPrefix = false; break; }
            }
            if (allZeroPrefix && ((raw[15] & 0xFF) == 0 || (raw[15] & 0xFF) == 1)) return false;
            int first = raw[0] & 0xFF;
            int second = raw[1] & 0xFF;
            if ((first & 0xFE) == 0xFC) return false; // fc00::/7 ULA
            if (first == 0xFE && (second & 0xC0) == 0x80) return false; // fe80::/10 link-local
            if (first == 0xFE && (second & 0xC0) == 0xC0) return false; // fec0::/10 site-local
            if (first == 0xFF) return false; // multicast
            return true;
        }
        return false;
    }

    /** Resolves a shortened URL using strict HEAD-only, SSRF-hardened, non-cookie hops. */
    public static String resolveShortenerHeadOnly(String startUrl) {
        if (startUrl == null) return null;
        String current = startUrl.trim();
        for (int hop = 0; hop < MAX_REDIRECT_HOPS; hop++) {
            HttpURLConnection conn = null;
            try {
                URI uri = new URI(current);
                String scheme = uri.getScheme();
                if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {
                    return current;
                }
                if (uri.getRawUserInfo() != null) return current;
                String host = uri.getHost();
                if (host == null || host.isEmpty() || !isAllPublicAddresses(host)) {
                    return current;
                }
                URL url = uri.toURL();
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("HEAD");
                conn.setInstanceFollowRedirects(false);
                conn.setUseCaches(false);
                conn.setConnectTimeout(HEAD_TIMEOUT_MS);
                conn.setReadTimeout(HEAD_TIMEOUT_MS);
                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) ZaxorLinkGuard/1.0");
                int code = conn.getResponseCode();
                if (code >= 300 && code < 400) {
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.trim().isEmpty()) return current;
                    URI nextUri = uri.resolve(location.trim());
                    String nextStr = nextUri.toString();
                    String nextScheme = nextUri.getScheme();
                    if (!"http".equalsIgnoreCase(nextScheme) && !"https".equalsIgnoreCase(nextScheme)) {
                        return nextStr;
                    }
                    current = nextStr;
                } else {
                    return current;
                }
            } catch (Throwable ignored) {
                return current;
            } finally {
                if (conn != null) {
                    try { conn.disconnect(); } catch (Throwable ignored) { }
                }
            }
        }
        return current;
    }

    private static boolean isAllPublicAddresses(String host) {
        try {
            InetAddress[] addrs = InetAddress.getAllByName(host);
            if (addrs == null || addrs.length == 0) return false;
            for (InetAddress addr : addrs) {
                if (addr == null || addr.isAnyLocalAddress() || addr.isLoopbackAddress()
                        || addr.isLinkLocalAddress() || addr.isSiteLocalAddress()
                        || addr.isMulticastAddress() || !isPublicIpBytes(addr.getAddress())) {
                    return false;
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Hook entry point for {@code (host, url)} callers (JumpLinkOpen, BoardLinkOpen, ExternalLinks). */
    public static boolean shouldInterceptLink(Object host, String url) {
        try {
            if (url == null || url.trim().isEmpty()) return false;
            Context ctx = resolveContext(host);
            if (ctx == null) ctx = ZaloEnv.appContext(Patch.PHISHING_AND_PUNYCODE_LINK_GUARD);
            if (ctx == null || !isEnabled(ctx)) return false;

            String trimmed = url.trim();
            if (consumeApprovedOnce(trimmed)) return false;

            Analysis analysis = analyzeUrl(trimmed);
            boolean promptShorteners = isUnshortenEnabled(ctx);
            if (!analysis.shouldPrompt(promptShorteners)) return false;

            Activity activity = ZaloEnv.activityOf(ctx);
            if (activity == null) activity = ZaloEnv.topActivity(ctx);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return false;

            Hits.phishingAndPunycodeLinkGuard();
            final Activity hostAct = activity;
            final boolean doUnshorten = promptShorteners && analysis.isShortener;
            new Handler(Looper.getMainLooper()).post(() ->
                showWarningDialog(hostAct, analysis, doUnshorten));
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.PHISHING_AND_PUNYCODE_LINK_GUARD, TAG, "shouldInterceptLink failed", failure);
            return false;
        }
    }

    /** Hook entry point for {@code (url, Context)} callers (FeedSpanClick). */
    public static boolean shouldInterceptUrlFirst(String url, Context context) {
        return shouldInterceptLink(context, url);
    }

    private static void markApprovedOnce(String url) {
        if (url == null) return;
        long now = System.currentTimeMillis();
        synchronized (APPROVAL_LOCK) {
            pruneApprovalsLocked(now);
            APPROVED_ONCE.put(url.trim(), now + APPROVAL_TTL_MS);
        }
    }

    private static boolean consumeApprovedOnce(String url) {
        if (url == null) return false;
        long now = System.currentTimeMillis();
        synchronized (APPROVAL_LOCK) {
            pruneApprovalsLocked(now);
            Long expiry = APPROVED_ONCE.remove(url.trim());
            return expiry != null && expiry >= now;
        }
    }

    private static void pruneApprovalsLocked(long now) {
        Iterator<Map.Entry<String, Long>> it = APPROVED_ONCE.entrySet().iterator();
        while (it.hasNext()) {
            if (it.next().getValue() < now) it.remove();
        }
    }

    private static void showWarningDialog(Activity activity, Analysis initial, boolean resolveShortener) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.PHISHING_AND_PUNYCODE_LINK_GUARD, activity);

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 18));
        box.setBackground(bg);

        boolean critical = initial.riskLevel >= RISK_CRITICAL;
        int accent = critical ? 0xFFE53935 : (initial.riskLevel >= RISK_WARNING ? 0xFFFB8C00 : 0xFF1E88E5);

        TextView badge = new TextView(activity);
        badge.setText(riskBadgeText(initial.riskLevel, vi));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(0xFFFFFFFF);
        badge.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 4),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 4));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(accent);
        badgeBg.setCornerRadius(ZaloUi.px(activity, 999));
        badge.setBackground(badgeBg);
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.bottomMargin = ZaloUi.px(activity, 10);
        box.addView(badge, badgeLp);

        TextView title = ZaloUi.text(activity,
            critical
                ? (vi ? "Cảnh báo liên kết nguy hiểm!" : "Dangerous link detected!")
                : (initial.isShortener
                    ? (vi ? "Kiểm tra liên kết rút gọn" : "Shortened link preview")
                    : (vi ? "Cảnh báo liên kết đáng ngờ" : "Suspicious link warning")),
            darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        ScrollView scroll = new ScrollView(activity);
        LinearLayout bodyWrap = new LinearLayout(activity);
        bodyWrap.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(bodyWrap);

        TextView urlBox = ZaloUi.text(activity, initial.originalUrl, darkMode);
        urlBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        urlBox.setTypeface(Typeface.MONOSPACE);
        urlBox.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable urlBg = new GradientDrawable();
        urlBg.setColor(darkMode ? 0xFF1B1F27 : 0xFFF2F4F8);
        urlBg.setCornerRadius(ZaloUi.px(activity, 10));
        urlBox.setBackground(urlBg);
        LinearLayout.LayoutParams urlLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        urlLp.topMargin = ZaloUi.px(activity, 10);
        urlLp.bottomMargin = ZaloUi.px(activity, 10);
        bodyWrap.addView(urlBox, urlLp);

        TextView details = ZaloUi.text(activity, buildReasonsSummary(initial, vi), darkMode);
        details.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        details.setTextColor(ZaloUi.secondaryText(darkMode));
        details.setLineSpacing(ZaloUi.px(activity, 3), 1f);
        bodyWrap.addView(details);

        TextView resolvedView = ZaloUi.text(activity, "", darkMode);
        resolvedView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        resolvedView.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable resBg = new GradientDrawable();
        resBg.setColor(darkMode ? 0xFF182230 : 0xFFEAF2FF);
        resBg.setCornerRadius(ZaloUi.px(activity, 10));
        resolvedView.setBackground(resBg);
        LinearLayout.LayoutParams resLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resLp.topMargin = ZaloUi.px(activity, 10);
        resolvedView.setVisibility(resolveShortener ? View.VISIBLE : View.GONE);
        if (resolveShortener) {
            resolvedView.setText(vi
                ? "Đang giải mã đích đến an toàn (HEAD-only)..."
                : "Resolving final destination safely (HEAD-only)...");
        }
        bodyWrap.addView(resolvedView, resLp);

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scrollLp.bottomMargin = ZaloUi.px(activity, 14);
        box.addView(scroll, scrollLp);

        final String[] targetUrlHolder = new String[] { initial.originalUrl };

        // Primary safe button: Cancel (Safe)
        TextView cancelBtn = makeDialogButton(activity,
            vi ? "Hủy (An toàn)" : "Cancel (Stay safe)",
            0xFF2E7D32, 0xFFFFFFFF);
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        box.addView(cancelBtn, buttonParams(activity, 8));

        // Secondary row: Copy link + Open anyway (Browser)
        LinearLayout secondaryRow = new LinearLayout(activity);
        secondaryRow.setOrientation(LinearLayout.HORIZONTAL);

        TextView copyBtn = makeDialogButton(activity,
            vi ? "Sao chép link" : "Copy link",
            darkMode ? 0xFF262C36 : 0xFFE8ECF2,
            ZaloUi.primaryText(activity, darkMode));
        copyBtn.setOnClickListener(v -> {
            copyToClipboard(activity, targetUrlHolder[0]);
            Toast.makeText(activity,
                vi ? "Đã sao chép liên kết" : "Link copied to clipboard",
                Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        LinearLayout.LayoutParams halfLp1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        halfLp1.setMarginEnd(ZaloUi.px(activity, 6));
        secondaryRow.addView(copyBtn, halfLp1);

        TextView openBtn = makeDialogButton(activity,
            vi ? "Vẫn mở (Trình duyệt)" : "Open anyway",
            darkMode ? 0xFF3A2224 : 0xFFFDECEC,
            0xFFE53935);
        openBtn.setOnClickListener(v -> {
            String target = targetUrlHolder[0];
            markApprovedOnce(initial.originalUrl);
            markApprovedOnce(target);
            dialog.dismiss();
            Browser.open(activity, target, Patch.PHISHING_AND_PUNYCODE_LINK_GUARD);
        });
        LinearLayout.LayoutParams halfLp2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        halfLp2.setMarginStart(ZaloUi.px(activity, 6));
        secondaryRow.addView(openBtn, halfLp2);

        box.addView(secondaryRow);

        dialog.setContentView(box);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();

        if (resolveShortener) {
            Handler main = new Handler(Looper.getMainLooper());
            UNSHORTEN_EXECUTOR.execute(() -> {
                String resolved = resolveShortenerHeadOnly(initial.originalUrl);
                if (resolved == null || resolved.isEmpty()) resolved = initial.originalUrl;
                final String finalResolved = resolved;
                final Analysis destAnalysis = analyzeUrl(finalResolved);
                main.post(() -> {
                    if (!dialog.isShowing() || activity.isFinishing() || activity.isDestroyed()) return;
                    targetUrlHolder[0] = finalResolved;
                    boolean changed = !finalResolved.equals(initial.originalUrl);
                    StringBuilder sb = new StringBuilder();
                    sb.append(vi ? "Đích đến thực tế:\n" : "Final destination:\n");
                    sb.append(changed ? finalResolved : (vi ? "(Không chuyển hướng hoặc không thể phân giải)" : "(No redirect or could not resolve)"));
                    if (destAnalysis.riskLevel >= RISK_WARNING) {
                        sb.append("\n\n").append(buildReasonsSummary(destAnalysis, vi));
                        GradientDrawable warnBg = new GradientDrawable();
                        warnBg.setColor(darkMode ? 0xFF3A1E20 : 0xFFFFEBEE);
                        warnBg.setCornerRadius(ZaloUi.px(activity, 10));
                        resolvedView.setBackground(warnBg);
                        badge.setText(riskBadgeText(destAnalysis.riskLevel, vi));
                        GradientDrawable bBg = new GradientDrawable();
                        bBg.setColor(destAnalysis.riskLevel >= RISK_CRITICAL ? 0xFFE53935 : 0xFFFB8C00);
                        bBg.setCornerRadius(ZaloUi.px(activity, 999));
                        badge.setBackground(bBg);
                    } else if (changed) {
                        sb.append(vi ? "\n✓ Tên miền đích: " : "\n✓ Destination host: ").append(destAnalysis.displayHost);
                    }
                    resolvedView.setText(sb.toString());
                });
            });
        }
    }

    /** Formats bilingual human-readable explanation for every detected phishing signal. */
    public static String buildReasonsSummary(Analysis a, boolean vi) {
        if (a == null || a.reasons.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        if (!a.host.isEmpty()) {
            sb.append(vi ? "Tên miền thật: " : "Actual host: ").append(a.host);
            if (!a.displayHost.isEmpty() && !a.displayHost.equals(a.host)) {
                sb.append(" → ").append(a.displayHost);
            }
            sb.append('\n');
        }
        for (String r : a.reasons) {
            sb.append("• ");
            if (REASON_PUNYCODE.equals(r)) {
                sb.append(vi
                    ? "Tên miền Punycode/IDN (xn--) thường dùng để giả mạo ký tự giống hệt tên miền thật."
                    : "Punycode/IDN domain (xn--) often used to visually spoof trusted domains.");
            } else if (REASON_HOMOGLYPH.equals(r)) {
                sb.append(vi
                    ? "Chứa ký tự ngoại lai (Cyrillic/Hy Lạp/đồng dạng) trộn lẫn để đánh lừa mắt thường."
                    : "Contains mixed-script homoglyph characters designed to impersonate Latin letters.");
            } else if (REASON_USERINFO_SPOOF.equals(r)) {
                sb.append(vi
                    ? "Chứa dấu '@' che giấu tên miền thật phía sau (kỹ thuật lừa đảo kinh điển)."
                    : "Contains '@' userinfo spoofing to disguise the true destination host.");
            } else if (REASON_DIRECT_APK.equals(r)) {
                sb.append(vi
                    ? "Link tải trực tiếp tệp cài đặt APK/thực thi — cực kỳ cảnh giác mã độc giả mạo VNeID / Ngân hàng!"
                    : "Direct APK/executable download link — high malware risk (fake VNeID / banking apps)!");
            } else if (REASON_BRAND_SPOOF.equals(r)) {
                sb.append(vi
                    ? "Tên miền KHÔNG phải trang chính thức nhưng chứa từ khóa giả mạo Ngân hàng / VNeID / Dịch vụ công / Zalo!"
                    : "Unofficial domain impersonating a Vietnamese bank, government portal, or Zalo brand!");
            } else if (REASON_IP_LITERAL.equals(r)) {
                sb.append(vi
                    ? "Liên kết trỏ thẳng tới địa chỉ IP thô thay vì tên miền hợp lệ."
                    : "Points directly to a raw IP address instead of a legitimate domain name.");
            } else if (REASON_SUSPICIOUS_TLD.equals(r)) {
                sb.append(vi
                    ? "Đuôi miền rủi ro cao kết hợp từ khóa đăng nhập/xác minh/nhận thưởng."
                    : "High-abuse TLD combined with credential-lure keywords.");
            } else if (REASON_SHORTENER.equals(r)) {
                sb.append(vi
                    ? "Liên kết rút gọn che giấu địa chỉ đích — hãy kiểm tra đích đến thực tế trước khi mở."
                    : "Shortened URL hides its real destination — review the resolved target before opening.");
            } else if (REASON_BIDI_OVERRIDE.equals(r)) {
                sb.append(vi
                    ? "Chứa ký tự đảo chiều văn bản (Unicode Bidi) nhằm đánh lừa hiển thị URL."
                    : "Contains Unicode bidirectional override characters to spoof visible URL text.");
            } else if (REASON_DANGEROUS_SCHEME.equals(r)) {
                sb.append(vi
                    ? "Giao thức liên kết không an toàn (javascript/file/intent)."
                    : "Unsafe non-web URI scheme (javascript/file/intent).");
            }
            sb.append('\n');
        }
        return sb.toString().trim();
    }

    private static String riskBadgeText(int level, boolean vi) {
        if (level >= RISK_CRITICAL) return vi ? "⛔ RỦI RO CAO" : "⛔ HIGH RISK";
        if (level >= RISK_WARNING) return vi ? "⚠ CẢNH BÁO" : "⚠ WARNING";
        return vi ? "🔍 LINK RÚT GỌN" : "🔍 SHORTENED URL";
    }

    private static TextView makeDialogButton(Activity activity, String text, int bgColor, int textColor) {
        TextView btn = new TextView(activity);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 11),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        btn.setBackground(bg);
        return btn;
    }

    private static LinearLayout.LayoutParams buttonParams(Activity activity, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ZaloUi.px(activity, bottomDp);
        return lp;
    }

    private static void copyToClipboard(Context context, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText("URL", text);
                if (Build.VERSION.SDK_INT >= 24) {
                    PersistableBundle extras = new PersistableBundle();
                    extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
                    clip.getDescription().setExtras(extras);
                }
                cm.setPrimaryClip(clip);
            }
        } catch (Throwable ignored) { }
    }

    private static Context resolveContext(Object host) {
        if (host == null) return null;
        if (host instanceof Context) return (Context) host;
        if (host instanceof View) return ((View) host).getContext();
        try {
            Method m = host.getClass().getMethod("getContext");
            Object res = m.invoke(host);
            if (res instanceof Context) return (Context) res;
        } catch (Throwable ignored) { }
        return null;
    }

    private static boolean containsBidiOverride(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)
                    || c == 0x200E || c == 0x200F || c == 0x061C) {
                return true;
            }
        }
        return false;
    }

    private static String stripPort(String hostPort) {
        if (hostPort == null || hostPort.isEmpty()) return "";
        if (hostPort.startsWith("[")) {
            int close = hostPort.indexOf(']');
            return close > 0 ? hostPort.substring(1, close) : hostPort;
        }
        int colon = hostPort.indexOf(':');
        return colon >= 0 ? hostPort.substring(0, colon) : hostPort;
    }

    private static String extractPathLower(String pathAndQuery) {
        if (pathAndQuery == null || pathAndQuery.isEmpty()) return "";
        int end = pathAndQuery.length();
        int q = pathAndQuery.indexOf('?');
        int h = pathAndQuery.indexOf('#');
        if (q >= 0 && q < end) end = q;
        if (h >= 0 && h < end) end = h;
        return pathAndQuery.substring(0, end).toLowerCase(Locale.ROOT);
    }

    private static String foldLookalikeDigits(String host) {
        return host
            .replace('0', 'o')
            .replace('1', 'l')
            .replace('3', 'e')
            .replace('5', 's');
    }
}
