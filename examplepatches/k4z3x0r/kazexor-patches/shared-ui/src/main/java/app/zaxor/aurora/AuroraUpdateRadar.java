/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * 100% Opt-In Manual Release Checker for KazeXor Patches (Aurora X0R v5.1).
 *
 * <p>NEVER runs in the background. Only fires an HTTPS GET to the official pinned GitHub raw
 * bundle manifest when the user explicitly taps "Check X0R Update" in the Support Center.</p>
 */
public final class AuroraUpdateRadar {
    private AuroraUpdateRadar() { }

    public static final String OFFICIAL_BUNDLE_MANIFEST_URL =
        "https://raw.githubusercontent.com/k4z3x0r/kazexor-patches/main/patches-bundle.json";
    public static final String OFFICIAL_RELEASES_URL =
        "https://github.com/k4z3x0r/kazexor-patches/releases/latest";

    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int READ_TIMEOUT_MS = 5_000;
    private static final int MAX_MANIFEST_BYTES = 32_768;

    public static final class BundleReleaseInfo {
        public final boolean ok;
        public final String version;
        public final String downloadUrl;
        public final String description;
        public final String createdAt;
        public final String error;

        public BundleReleaseInfo(boolean ok, String version, String downloadUrl,
                String description, String createdAt, String error) {
            this.ok = ok;
            this.version = version != null ? version : "";
            this.downloadUrl = downloadUrl != null ? downloadUrl : "";
            this.description = description != null ? description : "";
            this.createdAt = createdAt != null ? createdAt : "";
            this.error = error != null ? error : "";
        }
    }

    /** Strictly validates that an update manifest URL is HTTPS and hosted on GitHub raw. */
    public static boolean isAllowedUpdateUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.trim().isEmpty()) return false;
        try {
            URI uri = URI.create(rawUrl.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            return "https".equalsIgnoreCase(scheme)
                && host != null
                && "raw.githubusercontent.com".equalsIgnoreCase(host);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Compares two semantic version strings (e.g. {@code "v1.102.0"} vs {@code "1.101.1"}).
     * Stable releases outrank matching pre-releases (e.g. {@code 1.102.0 > 1.102.0-dev.1}).
     */
    public static int compareSemVer(String a, String b) {
        String na = normalizeVer(a);
        String nb = normalizeVer(b);
        if (na.equals(nb)) return 0;

        String[] aSplit = splitCoreAndPre(na);
        String[] bSplit = splitCoreAndPre(nb);

        int[] av = parseTriple(aSplit[0]);
        int[] bv = parseTriple(bSplit[0]);
        for (int i = 0; i < 3; i++) {
            if (av[i] != bv[i]) return Integer.compare(av[i], bv[i]);
        }

        boolean aPre = !aSplit[1].isEmpty();
        boolean bPre = !bSplit[1].isEmpty();
        if (!aPre && bPre) return 1;
        if (aPre && !bPre) return -1;
        return aSplit[1].compareToIgnoreCase(bSplit[1]);
    }

    /** Zero-dependency parser for KazeXor {@code patches-bundle.json}. */
    public static BundleReleaseInfo parseBundleJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new BundleReleaseInfo(false, "", "", "", "", "Empty manifest");
        }
        String ver = extractJsonStringField(json, "version");
        if (ver.isEmpty()) {
            return new BundleReleaseInfo(false, "", "", "", "", "Missing version field");
        }
        String download = extractJsonStringField(json, "download_url");
        String desc = extractJsonStringField(json, "description");
        String created = extractJsonStringField(json, "created_at");
        return new BundleReleaseInfo(true, ver, download, desc, created, "");
    }

    /** Performs an opt-in background HTTPS check and displays a Spatial Glass status modal. */
    public static void checkNowAsync(Activity activity, AuroraTokens.BrandSpec brand, String uiLang) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equals(uiLang);
        final String currentVer = brand != null && brand.bundleVersion != null
            ? AuroraDiagnosticReport.stripLeadingV(brand.bundleVersion)
            : "";

        Toast.makeText(activity,
            vi ? "Đang kiểm tra bản KazeXor X0R mới nhất..." : "Checking latest KazeXor X0R release...",
            Toast.LENGTH_SHORT).show();

        Thread worker = new Thread(() -> {
            final BundleReleaseInfo info = fetchLatestManifest(OFFICIAL_BUNDLE_MANIFEST_URL);
            new Handler(Looper.getMainLooper()).post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (!info.ok) {
                    AuroraComponents.showGlassMessageModal(activity, brand,
                        vi ? "Không thể kiểm tra cập nhật" : "Update Check Failed",
                        vi ? "Vui lòng kiểm tra kết nối mạng hoặc mở GitHub trực tiếp"
                            : "Please check your connection or open GitHub Releases directly",
                        (vi ? "Chi tiết: " : "Details: ") + info.error, false,
                        vi ? "Mở GitHub Releases" : "Open GitHub Releases",
                        () -> AuroraDiagnosticReport.openHttpsUrl(activity, OFFICIAL_RELEASES_URL, uiLang),
                        null, null,
                        vi ? "Đóng" : "Close", null);
                    return;
                }

                boolean hasUpdate = !currentVer.isEmpty() && compareSemVer(info.version, currentVer) > 0;
                String title = hasUpdate
                    ? (vi ? ("Có bản X0R mới: v" + info.version) : ("New X0R Release: v" + info.version))
                    : (vi ? ("Bạn đang dùng bản mới nhất!") : ("You Are Up to Date!"));
                String sub = hasUpdate
                    ? (vi ? ("Đang cài v" + currentVer + " \u2192 Mới nhất v" + info.version)
                        : ("Installed v" + currentVer + " \u2192 Latest v" + info.version))
                    : (vi ? ("Phiên bản hiện tại: v" + (currentVer.isEmpty() ? info.version : currentVer))
                        : ("Current bundle: v" + (currentVer.isEmpty() ? info.version : currentVer)));

                StringBuilder body = new StringBuilder();
                body.append("\u2022 ").append(vi ? "Bản mới nhất trên GitHub: v" : "Latest Official Bundle: v")
                    .append(info.version).append('\n');
                if (!info.createdAt.isEmpty()) {
                    body.append("\u2022 ").append(vi ? "Ngày phát hành: " : "Published: ")
                        .append(info.createdAt).append('\n');
                }
                if (!info.description.isEmpty()) {
                    String cleanNotes = info.description.trim();
                    if (cleanNotes.length() > 420) cleanNotes = cleanNotes.substring(0, 420) + "...";
                    body.append('\n').append(cleanNotes);
                }
                if (hasUpdate) {
                    body.append("\n\n").append(vi
                        ? "Mở Morphe Manager và cập nhật nguồn bản vá KazeXor để patch lại bản mới nhất."
                        : "Open Morphe Manager and refresh KazeXor Patches to re-patch with the newest release.");
                }

                AuroraComponents.showGlassMessageModal(activity, brand,
                    title, sub, body.toString().trim(), false,
                    vi ? "Mở GitHub Releases" : "Open GitHub Releases",
                    () -> AuroraDiagnosticReport.openHttpsUrl(activity, OFFICIAL_RELEASES_URL, uiLang),
                    null, null,
                    vi ? "Đóng" : "Close", null);
            });
        }, "AuroraUpdateRadar");
        worker.setDaemon(true);
        worker.start();
    }

    private static BundleReleaseInfo fetchLatestManifest(String urlStr) {
        if (!isAllowedUpdateUrl(urlStr)) {
            return new BundleReleaseInfo(false, "", "", "", "", "Blocked non-official update URL");
        }
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "KazeXor-AuroraUpdateRadar/5.1");
            int code = conn.getResponseCode();
            if (code != 200) {
                return new BundleReleaseInfo(false, "", "", "", "", "HTTP " + code);
            }
            InputStream in = conn.getInputStream();
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[2048];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                if (total + n > MAX_MANIFEST_BYTES) {
                    baos.write(buf, 0, MAX_MANIFEST_BYTES - total);
                    break;
                }
                baos.write(buf, 0, n);
                total += n;
            }
            in.close();
            return parseBundleJson(new String(baos.toByteArray(), StandardCharsets.UTF_8));
        } catch (Throwable err) {
            return new BundleReleaseInfo(false, "", "", "", "",
                err.getClass().getSimpleName() + ": " + (err.getMessage() != null ? err.getMessage() : "Network error"));
        } finally {
            if (conn != null) {
                try { conn.disconnect(); } catch (Throwable ignored) { }
            }
        }
    }

    private static String normalizeVer(String raw) {
        if (raw == null) return "0.0.0";
        String s = raw.trim();
        if (s.startsWith("v") || s.startsWith("V")) s = s.substring(1);
        return s.isEmpty() ? "0.0.0" : s;
    }

    private static String[] splitCoreAndPre(String ver) {
        int dash = ver.indexOf('-');
        if (dash < 0) return new String[] { ver, "" };
        return new String[] { ver.substring(0, dash), ver.substring(dash + 1) };
    }

    private static int[] parseTriple(String core) {
        int[] out = new int[] { 0, 0, 0 };
        String[] parts = core.split("\\.");
        for (int i = 0; i < Math.min(3, parts.length); i++) {
            String digits = parts[i].replaceAll("[^0-9]", "");
            if (!digits.isEmpty()) {
                try { out[i] = Integer.parseInt(digits); } catch (NumberFormatException ignored) { }
            }
        }
        return out;
    }

    private static String extractJsonStringField(String json, String fieldName) {
        String key = "\"" + fieldName + "\"";
        int idx = json.indexOf(key);
        if (idx < 0) return "";
        int colon = json.indexOf(':', idx + key.length());
        if (colon < 0) return "";
        int startQuote = json.indexOf('"', colon + 1);
        if (startQuote < 0) return "";
        StringBuilder sb = new StringBuilder();
        boolean escaped = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (escaped) {
                if (c == 'n') sb.append('\n');
                else if (c == 'r') sb.append('\r');
                else if (c == 't') sb.append('\t');
                else sb.append(c);
                escaped = false;
            } else if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                return sb.toString();
            } else {
                sb.append(c);
            }
        }
        return "";
    }
}
