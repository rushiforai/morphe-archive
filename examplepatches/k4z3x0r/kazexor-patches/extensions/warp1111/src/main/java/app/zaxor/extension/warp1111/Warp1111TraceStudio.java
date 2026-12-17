/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/main/java/app/zaxor/extension/warp1111/Warp1111TraceStudio.java

package app.zaxor.extension.warp1111;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

public final class Warp1111TraceStudio {

    public static final String TRACE_ENDPOINT = "https://1.1.1.1/cdn-cgi/trace";

    public static final String ACT_DIAGNOSTICS = "com.cloudflare.app.presentation.settings.diagnostics.DiagnosticsActivity";
    public static final String ACT_CONNECTION_INFO = "com.cloudflare.app.presentation.settings.ConnectionInfoActivity";
    public static final String ACT_CONNECTION_OPTIONS = "com.cloudflare.app.presentation.settings.ConnectionOptionsActivity";
    public static final String ACT_DNS_LOGS = "com.cloudflare.app.presentation.logs.dnslogs.DnsLogActivity";
    public static final String ACT_EXCLUDED_APPS = "com.cloudflare.app.presentation.excludeapps.ManageBlockedAppsActivity";
    public static final String ACT_SPLIT_TUNNEL_ROUTES = "com.cloudflare.app.presentation.splittunnelroutes.SplitTunnelRoutesActivity";
    public static final String ACT_TRUSTED_NETWORKS = "com.cloudflare.app.presentation.trustednetworks.TrustedNetworksActivity";
    public static final String ACT_FAMILIES_DNS = "com.cloudflare.app.presentation.settings.dnssettings.FamiliesSettingsActivity";
    public static final String ACT_TUNNEL_PROTOCOL = "com.cloudflare.app.presentation.settings.TunnelProtocolActivity";
    public static final String ACT_LOCAL_DOMAIN = "com.cloudflare.app.presentation.localdomainfallback.LocalDomainFallbackActivity";
    public static final String ACTION_PRIVATE_DNS_SETTINGS = "android.settings.PRIVATE_DNS_SETTINGS";

    private static final Map<String, String> IATA_COLO_MAP;

    static {
        Map<String, String> m = new HashMap<>();
        m.put("SGN", "Ho Chi Minh City, VN");
        m.put("HAN", "Hanoi, VN");
        m.put("DAD", "Da Nang, VN");
        m.put("SIN", "Singapore, SG");
        m.put("HKG", "Hong Kong, HK");
        m.put("NRT", "Tokyo, JP");
        m.put("KIX", "Osaka, JP");
        m.put("ICN", "Seoul, KR");
        m.put("TPE", "Taipei, TW");
        m.put("KHH", "Kaohsiung, TW");
        m.put("BKK", "Bangkok, TH");
        m.put("KUL", "Kuala Lumpur, MY");
        m.put("MNL", "Manila, PH");
        m.put("CGK", "Jakarta, ID");
        m.put("PNH", "Phnom Penh, KH");
        m.put("VTE", "Vientiane, LA");
        m.put("SYD", "Sydney, AU");
        m.put("MEL", "Melbourne, AU");
        m.put("AKL", "Auckland, NZ");
        m.put("BOM", "Mumbai, IN");
        m.put("DEL", "New Delhi, IN");
        m.put("MAA", "Chennai, IN");
        m.put("BLR", "Bengaluru, IN");
        m.put("DXB", "Dubai, AE");
        m.put("DOH", "Doha, QA");
        m.put("FRA", "Frankfurt, DE");
        m.put("MUC", "Munich, DE");
        m.put("DUS", "Dusseldorf, DE");
        m.put("AMS", "Amsterdam, NL");
        m.put("LHR", "London, GB");
        m.put("MAN", "Manchester, GB");
        m.put("CDG", "Paris, FR");
        m.put("MRS", "Marseille, FR");
        m.put("MAD", "Madrid, ES");
        m.put("MXP", "Milan, IT");
        m.put("ZRH", "Zurich, CH");
        m.put("VIE", "Vienna, AT");
        m.put("WAW", "Warsaw, PL");
        m.put("PRG", "Prague, CZ");
        m.put("ARN", "Stockholm, SE");
        m.put("HEL", "Helsinki, FI");
        m.put("LAX", "Los Angeles, US");
        m.put("SJC", "San Jose, US");
        m.put("SFO", "San Francisco, US");
        m.put("SEA", "Seattle, US");
        m.put("DFW", "Dallas, US");
        m.put("ORD", "Chicago, US");
        m.put("IAD", "Ashburn, US");
        m.put("EWR", "Newark, US");
        m.put("ATL", "Atlanta, US");
        m.put("MIA", "Miami, US");
        m.put("DEN", "Denver, US");
        m.put("BOS", "Boston, US");
        m.put("YYZ", "Toronto, CA");
        m.put("YVR", "Vancouver, CA");
        m.put("GRU", "Sao Paulo, BR");
        IATA_COLO_MAP = Collections.unmodifiableMap(m);
    }

    private Warp1111TraceStudio() {}

    public static final class TraceSnapshot {
        public final boolean ok;
        public final long rttMs;
        public final String colo;
        public final String coloCity;
        public final String warpMode;
        public final String gatewayMode;
        public final String tlsVersion;
        public final String sniState;
        public final String httpProtocol;
        public final String ipAddress;
        public final String ipFamily;
        public final String locCountry;
        public final String cipherSuite;
        public final String errorMessage;

        TraceSnapshot(boolean ok, long rttMs, String colo, String coloCity,
                String warpMode, String gatewayMode, String tlsVersion,
                String sniState, String httpProtocol, String ipAddress,
                String ipFamily, String locCountry, String cipherSuite,
                String errorMessage) {
            this.ok = ok;
            this.rttMs = rttMs;
            this.colo = colo;
            this.coloCity = coloCity;
            this.warpMode = warpMode;
            this.gatewayMode = gatewayMode;
            this.tlsVersion = tlsVersion;
            this.sniState = sniState;
            this.httpProtocol = httpProtocol;
            this.ipAddress = ipAddress;
            this.ipFamily = ipFamily;
            this.locCountry = locCountry;
            this.cipherSuite = cipherSuite;
            this.errorMessage = errorMessage;
        }
    }

    public static String decodeColoCity(String iata) {
        if (iata == null || iata.trim().isEmpty()) return "Unknown POP";
        String upper = iata.trim().toUpperCase(Locale.US);
        String city = IATA_COLO_MAP.get(upper);
        return city != null ? (upper + " · " + city) : upper;
    }

    public static String detectIpFamily(String ip) {
        if (ip == null || ip.trim().isEmpty()) return "Unknown";
        String s = ip.trim();
        if (s.indexOf(':') >= 0) return "IPv6";
        if (s.indexOf('.') >= 0) return "IPv4";
        return "Unknown";
    }

    public static String redactIp(String ip) {
        if (ip == null || ip.trim().isEmpty()) return "N/A";
        String s = ip.trim();
        if (s.indexOf(':') >= 0) {
            String[] parts = s.split(":");
            if (parts.length >= 2) {
                return parts[0] + ":" + parts[1] + ":****";
            }
            return "IPv6:****";
        }
        int lastDot = s.lastIndexOf('.');
        if (lastDot > 0) {
            return s.substring(0, lastDot) + ".xxx";
        }
        return "***.***.***.xxx";
    }

    public static TraceSnapshot parseTracePayload(String rawPayload, long rttMs, String cipherSuite) {
        if (rawPayload == null || rawPayload.trim().isEmpty()) {
            return new TraceSnapshot(false, rttMs, "", "Unknown POP", "off", "off",
                    "", "", "", "", "Unknown", "", cipherSuite != null ? cipherSuite : "", "Empty trace payload");
        }
        Map<String, String> kv = new HashMap<>();
        String[] lines = rawPayload.split("\\r?\\n");
        for (String line : lines) {
            if (line == null) continue;
            int eq = line.indexOf('=');
            if (eq > 0) {
                String k = line.substring(0, eq).trim().toLowerCase(Locale.US);
                String v = line.substring(eq + 1).trim();
                kv.put(k, v);
            }
        }
        String colo = valueOr(kv, "colo", "").toUpperCase(Locale.US);
        String warp = valueOr(kv, "warp", "off").toLowerCase(Locale.US);
        String gateway = valueOr(kv, "gateway", "off").toLowerCase(Locale.US);
        String tls = valueOr(kv, "tls", "TLS");
        String sni = valueOr(kv, "sni", "unknown");
        String http = valueOr(kv, "http", "https");
        String ip = valueOr(kv, "ip", "");
        String loc = valueOr(kv, "loc", "").toUpperCase(Locale.US);
        boolean valid = !colo.isEmpty() || !ip.isEmpty() || kv.containsKey("warp");
        return new TraceSnapshot(
                valid,
                Math.max(0L, rttMs),
                colo,
                decodeColoCity(colo),
                warp,
                gateway,
                tls,
                sni,
                http,
                ip,
                detectIpFamily(ip),
                loc,
                cipherSuite != null ? cipherSuite : "",
                valid ? "" : "Unrecognized trace response"
        );
    }

    private static String valueOr(Map<String, String> map, String key, String fallback) {
        String v = map.get(key);
        return (v != null && !v.isEmpty()) ? v : fallback;
    }

    public static TraceSnapshot runBlockingTraceProbe() {
        long startNs = System.nanoTime();
        HttpsURLConnection conn = null;
        try {
            URL url = new URL(TRACE_ENDPOINT);
            conn = (HttpsURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5500);
            conn.setReadTimeout(5500);
            conn.setUseCaches(false);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Accept", "text/plain");
            conn.setRequestProperty("Cache-Control", "no-cache");

            int code = conn.getResponseCode();
            long rttMs = (System.nanoTime() - startNs) / 1_000_000L;
            String cipher = "";
            try {
                cipher = conn.getCipherSuite();
            } catch (Throwable ignored) {}

            if (code < 200 || code >= 300) {
                return new TraceSnapshot(false, rttMs, "", "Unknown POP", "off", "off",
                        "", "", "", "", "Unknown", "", cipher, "HTTP " + code);
            }
            StringBuilder sb = new StringBuilder();
            try (InputStream is = conn.getInputStream();
                 BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                int lines = 0;
                while ((line = reader.readLine()) != null && lines < 32) {
                    sb.append(line).append('\n');
                    lines++;
                }
            }
            return parseTracePayload(sb.toString(), rttMs, cipher);
        } catch (Throwable err) {
            long rttMs = (System.nanoTime() - startNs) / 1_000_000L;
            String msg = err.getClass().getSimpleName() + (err.getMessage() != null ? (": " + err.getMessage()) : "");
            return new TraceSnapshot(false, rttMs, "", "Unknown POP", "off", "off",
                    "", "", "", "", "Unknown", "", "", msg);
        } finally {
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {}
            }
        }
    }

    public static String formatSnapshotReport(TraceSnapshot snap, boolean vi, boolean maskIp) {
        if (snap == null) return "";
        if (!snap.ok) {
            return (vi ? "Không kết nối được 1.1.1.1/cdn-cgi/trace (" : "Trace probe failed (")
                    + snap.errorMessage + ")";
        }
        String warpBadge;
        if ("plus".equalsIgnoreCase(snap.warpMode)) {
            warpBadge = "WARP+ ACTIVE";
        } else if ("on".equalsIgnoreCase(snap.warpMode)) {
            warpBadge = "WARP TUNNEL ON";
        } else {
            warpBadge = "WARP OFF (Direct / DNS-Only)";
        }
        String shownIp = maskIp ? redactIp(snap.ipAddress) : (snap.ipAddress.isEmpty() ? "N/A" : snap.ipAddress);
        StringBuilder sb = new StringBuilder();
        sb.append(vi ? "Trạng thái hầm: " : "Tunnel State: ").append(warpBadge).append('\n');
        sb.append(vi ? "Độ trễ HTTP RTT: " : "Edge HTTP RTT: ").append(snap.rttMs).append(" ms\n");
        sb.append(vi ? "Trạm POP Cloudflare: " : "Cloudflare POP (colo): ").append(snap.coloCity).append('\n');
        sb.append(vi ? "Giao thức & TLS: " : "Protocol & TLS: ").append(snap.httpProtocol)
                .append(" · ").append(snap.tlsVersion)
                .append(" (SNI: ").append(snap.sniState).append(")\n");
        sb.append(vi ? "Hệ địa chỉ IP: " : "Egress IP Family: ").append(snap.ipFamily)
                .append(" · ").append(shownIp);
        if (!snap.locCountry.isEmpty()) {
            sb.append(" (").append(snap.locCountry).append(')');
        }
        sb.append('\n');
        sb.append(vi ? "Zero Trust Gateway: " : "Zero Trust Gateway: ").append(snap.gatewayMode);
        if (!snap.cipherSuite.isEmpty()) {
            sb.append('\n').append("TLS Cipher: ").append(snap.cipherSuite);
        }
        return sb.toString();
    }

    public static boolean launchInternalActivity(Activity host, boolean vi, String... candidateClasses) {
        if (host == null || candidateClasses == null) return false;
        String pkg = host.getPackageName();
        for (String clsName : candidateClasses) {
            if (clsName == null || clsName.isEmpty()) continue;
            try {
                Intent intent = new Intent();
                intent.setClassName(pkg, clsName);
                host.startActivity(intent);
                return true;
            } catch (Throwable ignored) {}
        }
        Toast.makeText(
                host,
                AuroraI18n.localize(
                        vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode(),
                        "Screen unavailable on this WARP build",
                        "Màn hình này không khả dụng trên bản WARP hiện tại"),
                Toast.LENGTH_SHORT
        ).show();
        return false;
    }

    public static void launchSystemPrivateDns(Activity host, boolean vi) {
        if (host == null) return;
        String[] actions = new String[]{
                ACTION_PRIVATE_DNS_SETTINGS,
                Settings.ACTION_WIRELESS_SETTINGS,
                Settings.ACTION_SETTINGS
        };
        for (String action : actions) {
            try {
                Intent intent = new Intent(action);
                host.startActivity(intent);
                return;
            } catch (Throwable ignored) {}
        }
        Toast.makeText(
                host,
                AuroraI18n.localize(
                        vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode(),
                        "Unable to open Android network settings",
                        "Không mở được cài đặt mạng của Android"),
                Toast.LENGTH_SHORT
        ).show();
    }

    public static void show(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Warp1111Settings.init(activity);

        final AuroraTokens.BrandSpec brand = Warp1111SettingsDialog.brandSpec(activity);
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        final boolean vi = Warp1111Settings.isVietnamese();
        final String langMode = vi ? AuroraI18n.LANG_VI : AuroraI18n.getActiveLanguageMode();

        final Dialog dialog = AuroraComponents.createFullscreenDialog(activity, p, cfg);
        final FrameLayout host = new FrameLayout(activity);
        host.setBackground(AuroraGraphics.makeCanvasBackground(p));
        AuroraI18n.applyLayoutDirection(host, langMode);
        dialog.setContentView(host);

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(activity, 16);
        content.setPadding(pad, pad, pad, pad * 2);
        scroll.addView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        host.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "Cloudflare Edge Trace & Tunnel Studio",
                        "Trạm Chẩn Đoán Cloudflare Edge & Đường Hầm")));

        final TextView outputCard = new TextView(activity);
        outputCard.setTextColor(p.textPrimary);
        outputCard.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        outputCard.setTypeface(Typeface.MONOSPACE);
        int cardPad = AuroraMotion.dp(activity, 14);
        outputCard.setPadding(cardPad, cardPad, cardPad, cardPad);
        outputCard.setBackground(AuroraGraphics.makeGlassCard(activity, p, false, true, 0));
        outputCard.setText(AuroraI18n.localize(langMode,
                "Press 'Run Live Edge Trace' to measure HTTPS RTT, Cloudflare POP colo, WARP tunnel mode, TLS/SNI, and IP family using standard TLS verification.",
                "Bấm 'Chạy Kiểm Tra Edge Trace' để đo độ trễ RTT HTTPS chuẩn, trạm POP Cloudflare (colo), trạng thái hầm WARP, TLS/SNI và hệ IP."));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.topMargin = AuroraMotion.dp(activity, 8);
        cardLp.bottomMargin = AuroraMotion.dp(activity, 10);
        content.addView(outputCard, cardLp);

        final TraceSnapshot[] latestSnap = new TraceSnapshot[1];
        final boolean[] maskIp = new boolean[]{true};
        final Handler mainHandler = new Handler(Looper.getMainLooper());

        final Runnable triggerProbe = () -> {
            outputCard.setText(AuroraI18n.localize(langMode,
                    "Probing https://1.1.1.1/cdn-cgi/trace over verified TLS...",
                    "Đang đo https://1.1.1.1/cdn-cgi/trace qua kết nối TLS chuẩn..."));
            Thread worker = new Thread(() -> {
                final TraceSnapshot snap = runBlockingTraceProbe();
                mainHandler.post(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    latestSnap[0] = snap;
                    outputCard.setText(formatSnapshotReport(snap, vi, maskIp[0]));
                });
            }, "zaxor-warp-edge-trace");
            worker.setDaemon(true);
            worker.start();
        };

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "⚡ Run Live Edge Trace (RTT + Colo POP)", "⚡ Chạy Kiểm Tra Edge Trace (RTT + Colo POP)"),
                1, v -> triggerProbe.run()));

        content.addView(AuroraComponents.makeSwitchRow(activity, p,
                AuroraI18n.localize(langMode, "Mask Egress IP for Screenshot Privacy", "Che một phần IP để chụp màn hình an toàn"),
                AuroraI18n.localize(langMode, "Redacts last IPv4/IPv6 octets inside the trace card.", "Ẩn cụm số cuối địa chỉ IPv4/IPv6 trên bảng kết quả."),
                maskIp[0],
                (sw, checked) -> {
                    maskIp[0] = checked;
                    if (latestSnap[0] != null) {
                        outputCard.setText(formatSnapshotReport(latestSnap[0], vi, maskIp[0]));
                    }
                }));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "📋 Copy Redacted Trace Report", "📋 Sao Chép Báo Cáo Chẩn Đoán Đã Che IP"),
                1, v -> {
                    TraceSnapshot s = latestSnap[0];
                    if (s == null) {
                        Toast.makeText(activity,
                                AuroraI18n.localize(langMode, "Run a trace check first", "Hãy chạy kiểm tra Edge Trace trước"),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("WARP Edge Trace", formatSnapshotReport(s, vi, true)));
                        Toast.makeText(activity,
                                AuroraI18n.localize(langMode, "Copied redacted trace summary", "Đã chép báo cáo chẩn đoán an toàn"),
                                Toast.LENGTH_SHORT).show();
                    }
                }));

        content.addView(AuroraComponents.makeSectionHeading(activity, p,
                AuroraI18n.localize(langMode,
                        "1-Tap Cloudflare Tunnel & DNS Command Deck",
                        "Bảng Mở Nhanh Tính Năng Đường Hầm & DNS")));

        addDeckButton(content, activity, p, langMode,
                "🩺 Native Happy Eyeballs & Traceroute Diagnostics",
                "🩺 Chẩn Đoán Kết Nối & Traceroute Gốc",
                () -> launchInternalActivity(activity, vi, ACT_DIAGNOSTICS));

        addDeckButton(content, activity, p, langMode,
                "📡 Connection Options & Endpoint Info",
                "📡 Tùy Chọn Kết Nối & Thông Tin Đường Hầm",
                () -> launchInternalActivity(activity, vi, ACT_CONNECTION_INFO, ACT_CONNECTION_OPTIONS));

        addDeckButton(content, activity, p, langMode,
                "📜 Live DNS Query Log Inspector",
                "📜 Nhật Ký Truy Vấn DNS Trực Tiếp",
                () -> launchInternalActivity(activity, vi, ACT_DNS_LOGS));

        addDeckButton(content, activity, p, langMode,
                "🧩 Excluded Apps (Per-App Split Tunnel)",
                "🧩 Loại Trừ Ứng Dụng (Split-Tunnel App)",
                () -> launchInternalActivity(activity, vi, ACT_EXCLUDED_APPS));

        addDeckButton(content, activity, p, langMode,
                "🛣️ Split-Tunnel IP / CIDR Route Rules",
                "🛣️ Tuyến Đường IP / CIDR Split-Tunnel",
                () -> launchInternalActivity(activity, vi, ACT_SPLIT_TUNNEL_ROUTES));

        addDeckButton(content, activity, p, langMode,
                "📶 Trusted Wi-Fi Networks (Auto-Pause)",
                "📶 Mạng Wi-Fi Tin Cậy (Tự Tạm Dừng VPN)",
                () -> launchInternalActivity(activity, vi, ACT_TRUSTED_NETWORKS));

        addDeckButton(content, activity, p, langMode,
                "🛡️ 1.1.1.1 for Families (Malware & Adult Filter)",
                "🛡️ DNS Gia Đình 1.1.1.1 (Chặn Mã Độc / Nội Dung Độc Hại)",
                () -> launchInternalActivity(activity, vi, ACT_FAMILIES_DNS));

        addDeckButton(content, activity, p, langMode,
                "⚙️ WireGuard / MASQUE Tunnel Protocol",
                "⚙️ Chọn Giao Thức WireGuard / MASQUE",
                () -> launchInternalActivity(activity, vi, ACT_TUNNEL_PROTOCOL));

        addDeckButton(content, activity, p, langMode,
                "🏠 Local Domain Fallback Rules",
                "🏠 Ngoại Lệ Tên Miền Nội Bộ (Local Domain)",
                () -> launchInternalActivity(activity, vi, ACT_LOCAL_DOMAIN));

        addDeckButton(content, activity, p, langMode,
                "🔐 Android System Private DNS (DoT)",
                "🔐 Cài Đặt Private DNS Hệ Thống Android",
                () -> launchSystemPrivateDns(activity, vi));

        content.addView(AuroraComponents.makeButton(activity, p,
                AuroraI18n.localize(langMode, "Close Studio", "Đóng Trạm Chẩn Đoán"),
                1, v -> dialog.dismiss()));

        dialog.show();
        triggerProbe.run();
    }

    private static void addDeckButton(LinearLayout parent, Activity activity,
            AuroraTokens.AuroraPalette p, String langMode,
            String labelEn, String labelVi, Runnable onTap) {
        View btn = AuroraComponents.makeButton(
                activity, p, AuroraI18n.localize(langMode, labelEn, labelVi), 1, v -> onTap.run());
        parent.addView(btn);
    }
}
