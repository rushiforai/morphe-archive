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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.Toast;

import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor SSRF-Hardened Link Sandbox Inspector &amp; Tracking-Param Cleaner for Zalo.
 *
 * <p>Traces shortened links via HEAD-only requests (strictly blocking private/loopback/link-local
 * IP ranges), flags Vietnamese phishing lookalikes (VNeID, VN Banks, EVN, Tax/Police, e-commerce)
 * and Punycode homographs, and strips surveillance query params ({@code fbclid}, {@code utm_*},
 * {@code gclid}, {@code zarsrc}, {@code si}, {@code igsh}, {@code spm}) in 1 tap.</p>
 */
public final class ZaloLinkInspectorStudio {
    private ZaloLinkInspectorStudio() { }

    public static final int MAX_REDIRECT_HOPS = 5;
    private static final int TIMEOUT_MS = 4_000;

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
        "fbclid", "gclid", "gbraid", "wbraid", "msclkid", "ttclid", "igshid", "igsh",
        "si", "spm", "zarsrc", "_r", "ref_src", "ref_url", "mc_cid", "mc_eid",
        "yclid", "vero_id", "_hsenc", "_hsmi", "share_id", "utm_source", "utm_medium",
        "utm_campaign", "utm_term", "utm_content", "utm_id"
    ));

    private static final String[] VN_IMPERSONATION_KEYWORDS = new String[] {
        "vneid", "dichvucong", "bocongan", "tongcucthue", "vietcombank", "techcombank",
        "mbbank", "vpbank", "bidv", "agribank", "sacombank", "vietinbank", "tpbank",
        "zalopay", "momo", "evn", "shopee-vn", "tiki-vn", "lazada-vn"
    };

    private static final Set<String> OFFICIAL_SAFE_ROOTS = new HashSet<>(Arrays.asList(
        "gov.vn", "vietcombank.com.vn", "techcombank.com", "mbbank.com.vn",
        "vpbank.com.vn", "bidv.com.vn", "agribank.com.vn", "sacombank.com.vn",
        "vietinbank.vn", "tpb.vn", "zalopay.vn", "momo.vn", "evn.com.vn",
        "shopee.vn", "tiki.vn", "lazada.vn", "zalo.me", "zalo.vn", "github.com"
    ));

    public static final class InspectionReport {
        public final String inputUrl;
        public final String finalUrl;
        public final String cleanedUrl;
        public final List<String> hopChain;
        public final int riskScore; // 0..100
        public final List<String> warnings;

        public InspectionReport(String inputUrl, String finalUrl, String cleanedUrl,
                List<String> hopChain, int riskScore, List<String> warnings) {
            this.inputUrl = inputUrl;
            this.finalUrl = finalUrl;
            this.cleanedUrl = cleanedUrl;
            this.hopChain = hopChain;
            this.riskScore = riskScore;
            this.warnings = warnings;
        }
    }

    /** Strips tracking query parameters while preserving path, fragment, and functional params. */
    public static String stripTrackingParams(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return "";
        String trimmed = rawUrl.trim();
        int hashIdx = trimmed.indexOf('#');
        String fragment = hashIdx >= 0 ? trimmed.substring(hashIdx) : "";
        String withoutHash = hashIdx >= 0 ? trimmed.substring(0, hashIdx) : trimmed;
        int qIdx = withoutHash.indexOf('?');
        if (qIdx < 0) return trimmed;

        String base = withoutHash.substring(0, qIdx);
        String query = withoutHash.substring(qIdx + 1);
        StringBuilder kept = new StringBuilder();
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String rawKey = eq >= 0 ? pair.substring(0, eq) : pair;
            String keyLower = rawKey.toLowerCase(Locale.US);
            if (keyLower.startsWith("utm_") || TRACKING_PARAMS.contains(keyLower)) {
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        return kept.length() > 0 ? (base + "?" + kept + fragment) : (base + fragment);
    }

    /** Strictly blocks loopback, RFC1918 private, link-local, and multicast hosts against SSRF. */
    public static boolean isPublicSafeHost(String host) {
        if (host == null || host.trim().isEmpty()) return false;
        String h = host.trim().toLowerCase(Locale.US);
        if ("localhost".equals(h) || h.endsWith(".local") || h.endsWith(".internal")
                || h.equals("0.0.0.0") || h.equals("::1")) {
            return false;
        }
        if (h.startsWith("127.") || h.startsWith("10.") || h.startsWith("169.254.")
                || h.startsWith("192.168.") || h.startsWith("0.")) {
            return false;
        }
        if (h.startsWith("172.")) {
            String[] octets = h.split("\\.");
            if (octets.length >= 2) {
                try {
                    int second = Integer.parseInt(octets[1]);
                    if (second >= 16 && second <= 31) return false;
                } catch (NumberFormatException ignored) { }
            }
        }
        return true;
    }

    /** Offline static security analysis scoring Punycode, IP-literals, HTTP downgrade &amp; VN brand spoofs. */
    public static InspectionReport analyzeStatic(String inputUrl, String finalUrl,
            List<String> hops, boolean vi) {
        String target = (finalUrl != null && !finalUrl.trim().isEmpty()) ? finalUrl.trim() : inputUrl.trim();
        String cleaned = stripTrackingParams(target);
        List<String> warnings = new ArrayList<>();
        int risk = 0;

        try {
            URI uri = URI.create(target);
            String scheme = uri.getScheme() != null ? uri.getScheme().toLowerCase(Locale.US) : "";
            String host = uri.getHost() != null ? uri.getHost().toLowerCase(Locale.US) : "";

            if (!"https".equals(scheme)) {
                risk += 25;
                warnings.add(vi ? "Không dùng mã hóa HTTPS (dễ bị nghe lén/giả mạo)"
                    : "Non-HTTPS connection (unencrypted / downgrade risk)");
            }
            if (host.contains("xn--")) {
                risk += 45;
                warnings.add(vi ? "Tên miền Punycode/IDN dễ giả mạo ký tự đồng hình!"
                    : "Punycode/IDN homograph domain detected!");
            }
            if (host.matches("^[0-9.]+$")) {
                risk += 40;
                warnings.add(vi ? "Trỏ thẳng tới địa chỉ IP trần (cực kỳ đáng ngờ)"
                    : "Direct raw IP literal host (high phishing signal)");
            }
            if (!isPublicSafeHost(host)) {
                risk += 50;
                warnings.add(vi ? "Địa chỉ mạng nội bộ/localhost bị chặn chống SSRF"
                    : "Private/local network host blocked by SSRF guard");
            }
            if (!isOfficialSafeDomain(host)) {
                for (String kw : VN_IMPERSONATION_KEYWORDS) {
                    if (host.contains(kw)) {
                        risk += 45;
                        warnings.add(vi
                            ? ("CẢNH BÁO GIẢ MẠO: tên miền chứa \"" + kw + "\" nhưng KHÔNG phải tên miền chính chủ!")
                            : ("IMPERSONATION ALERT: host contains \"" + kw + "\" but is NOT an official domain!"));
                        break;
                    }
                }
            }
            if (target.toLowerCase(Locale.US).endsWith(".apk")) {
                risk += 35;
                warnings.add(vi ? "Link tải thẳng file cài đặt .apk — nguy cơ mã độc chiếm quyền!"
                    : "Direct .apk installer download — high malware risk!");
            }
        } catch (Throwable err) {
            risk += 30;
            warnings.add(vi ? "Cú pháp URL dị thường / không hợp lệ" : "Malformed URL syntax");
        }

        if (hops != null && hops.size() >= 3) {
            risk += 15;
            warnings.add(vi ? ("Chuyển hướng nhiều chặng (" + hops.size() + " bước)")
                : ("Multi-hop redirect chain (" + hops.size() + " hops)"));
        }

        return new InspectionReport(inputUrl, target, cleaned,
            hops != null ? hops : new ArrayList<>(), Math.min(100, risk), warnings);
    }

    /** Opens the interactive Link Sandbox Inspector modal from Zalo Aurora Command Deck. */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.CORE, activity);
        AuroraTokens.BrandSpec brand = ZaloUi.brandSpec(activity);

        String prefill = readClipboardUrl(activity);
        AuroraComponents.showGlassInputModal(activity, brand,
            vi ? "Soi Link Chống Lừa Đảo & Lọc Tracking" : "Anti-Scam Link Sandbox & Cleaner",
            vi ? "Dán link rút gọn (bit.ly, fb, tiktok, ngân hàng lạ...) để soi đích thật an toàn"
                : "Paste any shortened or suspicious URL to trace redirects safely via HEAD-only check",
            "https://...", prefill,
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI, 1024,
            vi ? "Soi Link Ngay" : "Inspect Link",
            raw -> {
                if (raw == null || raw.trim().isEmpty()) return;
                String candidate = raw.trim();
                if (!candidate.startsWith("http://") && !candidate.startsWith("https://")) {
                    candidate = "https://" + candidate;
                }
                traceAndShowReportAsync(activity, brand, candidate, vi);
            });
    }

    private static void traceAndShowReportAsync(Activity activity, AuroraTokens.BrandSpec brand,
            String startUrl, boolean vi) {
        Toast.makeText(activity,
            vi ? "Đang soi chuỗi chuyển hướng an toàn (HEAD-only)..."
                : "Tracing redirect chain safely (HEAD-only)...",
            Toast.LENGTH_SHORT).show();

        Thread worker = new Thread(() -> {
            List<String> hops = new ArrayList<>();
            hops.add(startUrl);
            String current = startUrl;
            for (int hop = 0; hop < MAX_REDIRECT_HOPS; hop++) {
                String next = resolveSingleHeadRedirect(current);
                if (next == null || next.isEmpty() || next.equals(current)) break;
                hops.add(next);
                current = next;
            }
            final InspectionReport rep = analyzeStatic(startUrl, current, hops, vi);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                showReportModal(activity, brand, rep, vi);
            });
        }, "ZaloLinkSandbox");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showReportModal(Activity activity, AuroraTokens.BrandSpec brand,
            InspectionReport rep, boolean vi) {
        String verdict = rep.riskScore >= 45
            ? (vi ? "NGUY HIỂM CAO (" + rep.riskScore + "/100)" : "HIGH RISK (" + rep.riskScore + "/100)")
            : (rep.riskScore >= 20
                ? (vi ? "CẦN CẢNH GIÁC (" + rep.riskScore + "/100)" : "CAUTION (" + rep.riskScore + "/100)")
                : (vi ? "CHƯA THẤY DẤU HIỆU LỪA ĐẢO (" + rep.riskScore + "/100)" : "LOW RISK (" + rep.riskScore + "/100)"));

        StringBuilder sb = new StringBuilder();
        sb.append("\u2022 ").append(vi ? "Đích cuối cùng:\n" : "Final Destination:\n").append(rep.finalUrl).append("\n\n");
        if (!rep.cleanedUrl.equals(rep.finalUrl)) {
            sb.append("\u2022 ").append(vi ? "Link sạch (đã gỡ tracking):\n" : "Cleaned URL (trackers stripped):\n")
                .append(rep.cleanedUrl).append("\n\n");
        }
        sb.append("\u2022 ").append(vi ? "Số chặng chuyển hướng: " : "Redirect Hops: ").append(rep.hopChain.size()).append('\n');
        if (!rep.warnings.isEmpty()) {
            sb.append('\n').append(vi ? "Cảnh báo phát hiện:" : "Detected Warnings:").append('\n');
            for (String w : rep.warnings) {
                sb.append("  - ").append(w).append('\n');
            }
        }

        AuroraComponents.showGlassMessageModal(activity, brand,
            vi ? "Kết Quả Soi Link An Toàn" : "Link Sandbox Report",
            verdict, sb.toString().trim(), false,
            vi ? "Chép Link Sạch" : "Copy Clean Link", () -> {
                try {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Clean URL", rep.cleanedUrl));
                        Toast.makeText(activity, vi ? "Đã chép link sạch!" : "Copied clean URL!",
                            Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) { }
            },
            rep.riskScore < 45 ? (vi ? "Mở Trình Duyệt" : "Open Browser") : null,
            rep.riskScore < 45 ? () -> {
                try {
                    activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(rep.cleanedUrl)));
                } catch (Throwable ignored) { }
            } : null,
            vi ? "Đóng" : "Close", null);
    }

    private static String resolveSingleHeadRedirect(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URI uri = URI.create(urlStr);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) return null;
            if (!isPublicSafeHost(host)) return null;
            InetAddress addr = InetAddress.getByName(host);
            if (addr.isAnyLocalAddress() || addr.isLoopbackAddress() || addr.isLinkLocalAddress()
                    || addr.isSiteLocalAddress() || addr.isMulticastAddress()) {
                return null;
            }
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("HEAD");
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", "KazeXor-LinkSandbox/5.1");
            int code = conn.getResponseCode();
            if (code >= 300 && code < 400) {
                String loc = conn.getHeaderField("Location");
                if (loc != null && !loc.trim().isEmpty()) {
                    return uri.resolve(loc.trim()).toString();
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    private static boolean isOfficialSafeDomain(String host) {
        for (String root : OFFICIAL_SAFE_ROOTS) {
            if (host.equals(root) || host.endsWith("." + root)) return true;
        }
        return false;
    }

    private static String readClipboardUrl(Context ctx) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                CharSequence t = cm.getPrimaryClip().getItemAt(0).coerceToText(ctx);
                if (t != null) {
                    String s = t.toString().trim();
                    if (s.startsWith("http://") || s.startsWith("https://")) return s;
                }
            }
        } catch (Throwable ignored) { }
        return "";
    }
}
