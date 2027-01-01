package app.mcpengu.extension.sbrsecuredns;

import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Chromium 148 built-in DNS-over-HTTPS provider catalog (extracted directly from
 * {@code net::DohProviderEntry::GetList()} in {@code libterrace.so}), RFC 8484 / Chromium
 * {@code DnsOverHttpsConfig} URL template validation, and live DoH reachability probing.
 */
public final class SecureDnsProviders {
    private SecureDnsProviders() {
    }

    public static final class Provider {
        public final String name;
        public final String template;
        public final String privacyPolicyUrl;
        private final String[] alternateTemplates;

        Provider(String name, String template, String privacyPolicyUrl, String... alternateTemplates) {
            this.name = name;
            this.template = template;
            this.privacyPolicyUrl = privacyPolicyUrl;
            this.alternateTemplates = alternateTemplates;
        }

        public boolean matchesTemplate(String candidate) {
            if (candidate == null) return false;
            String trimmed = candidate.trim();
            if (trimmed.equalsIgnoreCase(template)) return true;
            if (stripDnsVar(trimmed).equalsIgnoreCase(stripDnsVar(template))) return true;
            if (alternateTemplates != null) {
                for (String alt : alternateTemplates) {
                    if (trimmed.equalsIgnoreCase(alt)
                            || stripDnsVar(trimmed).equalsIgnoreCase(stripDnsVar(alt))) {
                        return true;
                    }
                }
            }
            return false;
        }

        private static String stripDnsVar(String t) {
            if (t.endsWith("{?dns}")) return t.substring(0, t.length() - 6);
            return t;
        }
    }

    /**
     * Built-in UI providers matching Chromium's {@code DohProviderEntry::GetList()} in
     * {@code libterrace.so} (30.x & 31.x).
     */
    public static final Provider[] PROVIDERS = new Provider[]{
            new Provider(
                    "Cloudflare (1.1.1.1)",
                    "https://chrome.cloudflare-dns.com/dns-query",
                    "https://developers.cloudflare.com/1.1.1.1/privacy/public-dns-resolver/",
                    "https://cloudflare-dns.com/dns-query",
                    "https://1.1.1.1/dns-query"
            ),
            new Provider(
                    "Google (Public DNS)",
                    "https://dns.google/dns-query{?dns}",
                    "https://developers.google.com/speed/public-dns/privacy",
                    "https://dns.google/dns-query",
                    "https://8.8.8.8/dns-query"
            ),
            new Provider(
                    "Quad9 (9.9.9.9)",
                    "https://dns.quad9.net/dns-query",
                    "https://www.quad9.net/home/privacy/"
            ),
            new Provider(
                    "CleanBrowsing (Family Filter)",
                    "https://doh.cleanbrowsing.org/doh/family-filter{?dns}",
                    "https://cleanbrowsing.org/privacy",
                    "https://doh.cleanbrowsing.org/doh/family-filter"
            ),
            new Provider(
                    "OpenDNS",
                    "https://doh.opendns.com/dns-query{?dns}",
                    "https://www.cisco.com/c/en/us/about/legal/privacy-full.html",
                    "https://doh.opendns.com/dns-query"
            ),
            new Provider(
                    "NextDNS",
                    "https://chromium.dns.nextdns.io",
                    "https://nextdns.io/privacy",
                    "https://dns.nextdns.io"
            ),
            new Provider(
                    "DNS.SB",
                    "https://doh.dns.sb/dns-query{?dns}",
                    "https://dns.sb/privacy/",
                    "https://doh.dns.sb/dns-query"
            ),
            new Provider(
                    "DNS4EU Public Service (Protective)",
                    "https://protective.joindns4.eu/dns-query{?dns}",
                    "https://app-eu1.hubspotdocuments.com/documents/142290803/view/1331719984?accessId=b505d9"
            ),
            new Provider(
                    "CZ.NIC ODVR",
                    "https://odvr.nic.cz/doh",
                    "https://www.nic.cz/odvr/"
            ),
            new Provider(
                    "IIJ (Public DNS)",
                    "https://public.dns.iij.jp/dns-query",
                    "https://policy.public.dns.iij.jp/"
            ),
    };

    /** Returns the index in {@link #PROVIDERS} matching {@code templates}, or -1 if custom. */
    public static int findProviderIndex(String templates) {
        if (templates == null || templates.trim().isEmpty()) return -1;
        String trimmed = templates.trim();
        for (int i = 0; i < PROVIDERS.length; i++) {
            if (PROVIDERS[i].matchesTemplate(trimmed)) return i;
        }
        return -1;
    }

    /**
     * Validates one or more space-separated DoH URL templates according to Chromium's
     * {@code net::DnsOverHttpsConfig::FromString} rules (RFC 8484 URI template, {@code https}
     * scheme, valid host, no fragment or credentials, optional {@code {?dns}} or {@code {dns}}
     * variable only).
     *
     * @return normalized space-separated templates when valid, or {@code null} when invalid.
     */
    private static final int MAX_TEMPLATES = 8;
    private static final int MAX_TEMPLATES_LENGTH = 2048;
    private static final ExecutorService PROBE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sbr-doh-probe");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicInteger PROBE_GEN = new AtomicInteger();
    private static final AtomicReference<HttpURLConnection> ACTIVE_PROBE_CONN = new AtomicReference<>();

    public static String validateTemplates(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_TEMPLATES_LENGTH) return null;
        String[] parts = trimmed.split("\\s+");
        if (parts.length > MAX_TEMPLATES) return null;
        StringBuilder normalized = new StringBuilder();
        for (String part : parts) {
            if (!isValidSingleTemplate(part)) return null;
            if (normalized.length() > 0) normalized.append(' ');
            normalized.append(part);
        }
        return normalized.length() > 0 ? normalized.toString() : null;
    }

    private static boolean isValidSingleTemplate(String tpl) {
        if (tpl == null || tpl.isEmpty()) return false;
        // Reject fragments; DoH URI templates never carry fragments.
        if (tpl.indexOf('#') >= 0) return false;

        // Validate that any {dns}/{?dns} variable appears ONLY in path or query, never in scheme/authority.
        int braceIdx = tpl.indexOf('{');
        if (braceIdx >= 0) {
            int schemeEnd = tpl.indexOf("://");
            if (schemeEnd < 0) return false;
            int pathStart = tpl.indexOf('/', schemeEnd + 3);
            int queryStart = tpl.indexOf('?', schemeEnd + 3);
            int authEnd = (pathStart >= 0 && queryStart >= 0)
                    ? Math.min(pathStart, queryStart)
                    : Math.max(pathStart, queryStart);
            if (authEnd < 0 || braceIdx < authEnd) return false;
        }

        // Validate RFC 6570 brace expressions: only {dns} and {?dns} (at most once) are valid
        // for RFC 8484 GET templates; POST templates have no braces at all.
        String expanded = expandDnsTemplate(tpl, "AAABAAABAAAAAAAAA3d3dwZnb29nbGUDY29tAAABAAE");
        if (expanded == null) return false;

        try {
            URI uri = new URI(expanded);
            String scheme = uri.getScheme();
            if (scheme == null || !"https".equals(scheme.toLowerCase(Locale.US))) return false;
            if (uri.getRawUserInfo() != null) return false;
            String host = uri.getHost();
            if (host == null || host.isEmpty()) return false;
            if (host.startsWith("[")) {
                if (!host.endsWith("]")) return false;
            } else if (!"localhost".equalsIgnoreCase(host)) {
                if (!host.contains(".")) return false;
                if (host.startsWith(".") || host.endsWith(".") || host.contains("..")) return false;
                String[] labels = host.split("\\.", -1);
                for (String label : labels) {
                    if (label.isEmpty() || label.startsWith("-") || label.endsWith("-")) {
                        return false;
                    }
                }
            }
            int port = uri.getPort();
            return port == -1 || (port >= 1 && port <= 65535);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Expands {@code {?dns}} or {@code {dns}} in a single server template with {@code dnsParam}.
     * Returns {@code null} if malformed braces or unknown template variables are present.
     */
    static String expandDnsTemplate(String tpl, String dnsParam) {
        int open = tpl.indexOf('{');
        if (open < 0) {
            return tpl.indexOf('}') >= 0 ? null : tpl;
        }
        int close = tpl.indexOf('}', open + 1);
        if (close < 0) return null;
        // Disallow nested '{' inside {...} or multiple template expressions.
        if (tpl.indexOf('{', open + 1) >= 0 || tpl.indexOf('}', close + 1) >= 0) return null;

        String expr = tpl.substring(open + 1, close);
        String prefix = tpl.substring(0, open);
        String suffix = tpl.substring(close + 1);
        if ("?dns".equals(expr)) {
            char sep = prefix.indexOf('?') >= 0 ? '&' : '?';
            return prefix + sep + "dns=" + dnsParam + suffix;
        }
        if ("dns".equals(expr)) {
            return prefix + dnsParam + suffix;
        }
        return null;
    }

    public interface ProbeCallback {
        void onResult(boolean reachable);
    }

    /**
     *RFC 8484 DNS wireformat query for {@code www.gstatic.com} (QTYPE=A, QCLASS=IN, RD=1),
     * matching Chromium's own {@code kKnownGoodDnsQuery} DoH probe target.
     */
    private static final byte[] PROBE_DNS_QUERY = new byte[]{
            0x00, 0x00, // ID = 0 (RFC 8484 section 4.1 recommends 0 for HTTP cacheability)
            0x01, 0x00, // Flags: QR=0, OPCODE=0, RD=1
            0x00, 0x01, // QDCOUNT = 1
            0x00, 0x00, // ANCOUNT = 0
            0x00, 0x00, // NSCOUNT = 0
            0x00, 0x00, // ARCOUNT = 0
            0x03, 'w', 'w', 'w',
            0x07, 'g', 's', 't', 'a', 't', 'i', 'c',
            0x03, 'c', 'o', 'm',
            0x00,       // root label
            0x00, 0x01, // QTYPE = A
            0x00, 0x01  // QCLASS = IN
    };

    /**
     * Probes the configured DoH template(s) asynchronously on a background thread, mirroring
     * Chromium's {@code SecureDnsProviderPreference} server verification check. Succeeds as soon
     * as any template in the space-separated list answers with a valid DNS response.
     */
    public static void probeTemplatesAsync(final String templates, final ProbeCallback callback) {
        if (callback == null) return;
        final int gen = PROBE_GEN.incrementAndGet();
        HttpURLConnection prev = ACTIVE_PROBE_CONN.getAndSet(null);
        if (prev != null) {
            try { prev.disconnect(); } catch (Throwable ignored) { }
        }
        final String valid = validateTemplates(templates);
        if (valid == null) {
            callback.onResult(false);
            return;
        }
        PROBE_EXECUTOR.execute(() -> {
            if (PROBE_GEN.get() != gen) return;
            String[] servers = valid.split("\\s+");
            for (String server : servers) {
                if (PROBE_GEN.get() != gen) return;
                if (probeSingleServer(server, gen)) {
                    if (PROBE_GEN.get() == gen) callback.onResult(true);
                    return;
                }
            }
            if (PROBE_GEN.get() == gen) callback.onResult(false);
        });
    }

    private static boolean probeSingleServer(String tpl, int gen) {
        HttpURLConnection conn = null;
        try {
            boolean useGet = tpl.contains("{");
            String urlStr;
            if (useGet) {
                String b64 = Base64.encodeToString(
                        PROBE_DNS_QUERY, Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
                urlStr = expandDnsTemplate(tpl, b64);
                if (urlStr == null) return false;
            } else {
                urlStr = tpl;
            }
            if (PROBE_GEN.get() != gen) return false;
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            ACTIVE_PROBE_CONN.set(conn);
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            conn.setInstanceFollowRedirects(false);
            conn.setUseCaches(false);
            conn.setRequestProperty("Accept", "application/dns-message");
            if (useGet) {
                conn.setRequestMethod("GET");
            } else {
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/dns-message");
                conn.setFixedLengthStreamingMode(PROBE_DNS_QUERY.length);
                try (OutputStream out = conn.getOutputStream()) {
                    out.write(PROBE_DNS_QUERY);
                }
            }
            int status = conn.getResponseCode();
            if (status != 200) return false;
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream buf = new ByteArrayOutputStream(128);
                byte[] chunk = new byte[512];
                int n;
                while ((n = in.read(chunk)) >= 0) {
                    buf.write(chunk, 0, n);
                    if (buf.size() > 65535) break;
                }
                byte[] resp = buf.toByteArray();
                // Valid DNS message header is >= 12 bytes, QR bit (0x80 of byte 2) == 1,
                // and RCODE (low 4 bits of byte 3) == 0 (NOERROR).
                return resp.length >= 12
                        && (resp[2] & 0x80) != 0
                        && (resp[3] & 0x0f) == 0;
            }
        } catch (Throwable ignored) {
            return false;
        } finally {
            ACTIVE_PROBE_CONN.compareAndSet(conn, null);
            if (conn != null) {
                try {
                    conn.disconnect();
                } catch (Throwable ignored) {
                }
            }
        }
    }
}
