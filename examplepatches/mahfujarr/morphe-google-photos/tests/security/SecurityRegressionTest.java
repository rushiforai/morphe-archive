import app.morphe.extension.shared.ByteTrieSearch;
import app.morphe.extension.shared.StringTrieSearch;
import app.morphe.extension.shared.patches.CdnAssetDownloader;
import app.morphe.extension.shared.patches.privacy.CleanShareProvider;
import app.morphe.extension.shared.patches.privacy.CleanShareScrubber;
import app.morphe.extension.shared.patches.privacy.SharePrivacyHook;
import app.morphe.extension.shared.patches.privacy.SharedLinkSanitizer;
import app.morphe.extension.shared.requests.DynamicLinkRedirectResolver;
import app.morphe.extension.shared.requests.ExportSafety;
import app.morphe.extension.shared.requests.Route;
import app.morphe.extension.shared.requests.TrustedGoogleMedia;
import app.morphe.extension.shared.diagnostics.DiagnosticRedactor;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.ArrayList;
import java.util.List;

/** Runs against production helpers, with fake HTTP connections and no network access. */
public final class SecurityRegressionTest {
    private static final List<FakeConnection> opened = new ArrayList<>();
    private static String redirect;
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static final class FakeConnection extends HttpURLConnection {
        boolean disconnected;
        FakeConnection(URL url) { super(url); }
        public int getResponseCode() { return url.getPath().equals("/redirect") ? 302 : (url.getPath().equals("/private") && getRequestProperty("Authorization") == null ? 401 : 200); }
        public String getHeaderField(String name) { return "Location".equals(name) ? redirect : null; }
        public void disconnect() { disconnected = true; }
        public boolean usingProxy() { return false; }
        public void connect() {}
    }

    private static void blocked(String value) throws Exception {
        int before = opened.size();
        try {
            TrustedGoogleMedia.open(value, "test-secret");
            throw new AssertionError("Allowed unsafe destination");
        } catch (IOException expected) {
            check(opened.size() == before, "Connected to unsafe destination");
        }
    }

    public static void main(String[] args) throws Exception {
        URL.setURLStreamHandlerFactory(protocol -> "https".equals(protocol) ? new URLStreamHandler() {
            protected URLConnection openConnection(URL url) {
                FakeConnection result = new FakeConnection(url);
                opened.add(result);
                return result;
            }
        } : null);

        for (String good : new String[]{"https://lh3.googleusercontent.com/private=d",
                "https://photos.google.com/path", "https://photos.googleapis.com/media",
                "https://LH3.GOOGLEUSERCONTENT.COM:443/media"}) {
            check(TrustedGoogleMedia.isMediaUrl(good), "Rejected Google media");
        }
        for (String bad : new String[]{null, "", "http://lh3.googleusercontent.com/private",
                "https://googleusercontent.com.attacker.invalid/x", "https://evilgoogleusercontent.com/x",
                "https://photos.google.com.attacker.invalid/x", "https://photos.google.com@attacker.invalid/x",
                "https://attacker@photos.google.com/x", "https://photos.google.com:8443/x",
                "https://photos.google.com./x", "https://photos.google.com\\@attacker.invalid/x",
                "https://photos.google.com%2eattacker.invalid/x", "file:///private", "javascript:alert(1)"}) {
            check(!TrustedGoogleMedia.isMediaUrl(bad), "Trusted unsafe media URL");
            blocked(bad);
        }
        check(TrustedGoogleMedia.isHost("https://PHOTOS.GOOGLE.COM:443/a", "photos.google.com"), "Host check");
        check(!TrustedGoogleMedia.isHost("https://photos.google.com.evil.invalid", "photos.google.com"), "WebView prefix bypass");
        check(!TrustedGoogleMedia.isHost("https://evil.invalid/?next=https://accounts.google.com", "accounts.google.com"), "WebView query bypass");

        HttpURLConnection direct = TrustedGoogleMedia.open("https://lh3.googleusercontent.com/private", "test-secret");
        check("Bearer test-secret".equals(direct.getRequestProperty("Authorization")), "Lost valid authentication");
        check(!direct.getInstanceFollowRedirects(), "Automatic redirect enabled");
        direct.disconnect();
        HttpURLConnection anonymous = TrustedGoogleMedia.open("https://lh3.googleusercontent.com/media", null);
        check(anonymous.getRequestProperty("Authorization") == null, "Anonymous request got credentials");
        anonymous.disconnect();

        redirect = "/private";
        int before = opened.size();
        TrustedGoogleMedia.open("https://lh3.googleusercontent.com/redirect", "test-secret").disconnect();
        check(opened.size() == before + 3, "Relative redirect failed");
        check(opened.get(before).disconnected, "Redirect connection leaked");
        check("Bearer test-secret".equals(opened.get(before + 2).getRequestProperty("Authorization")), "Valid redirect lost auth");
        for (String badRedirect : new String[]{"https://attacker.invalid/media", "//attacker.invalid/media",
                "http://lh3.googleusercontent.com/media", "https://photos.google.com.attacker.invalid/media",
                "https://user@lh3.googleusercontent.com/media", "https://lh3.googleusercontent.com:8443/media",
                "https://bad host/", "/redirect", null}) {
            redirect = badRedirect;
            before = opened.size();
            try {
                TrustedGoogleMedia.open("https://lh3.googleusercontent.com/redirect", "test-secret");
                throw new AssertionError("Unsafe redirect followed");
            } catch (IOException expected) {
                for (FakeConnection connection : opened.subList(before, opened.size())) {
                    check(connection.getURL().getHost().equals("lh3.googleusercontent.com"), "Secret sent off host");
                    check(connection.disconnected, "Failed redirect connection leaked");
                }
            }
        }
        check(DiagnosticRedactor.sanitize(null) == null, "Null log input");
        for (String input : new String[]{"HTTP 403 https://lh3.googleusercontent.com/private-photo-key?sig=private-secret",
                "Failed content://photos/private-secret", "file:///storage/private-secret.jpg",
                "user private-secret@example.org", "Authorization: Bearer private-secret",
                "Cookie: SID=private-secret; other=secret", "Bearer private-secret",
                "{\"access_token\":\"private-secret\"}", "refresh_token=private-secret",
                "password: private-secret", "rapt=private-secret", "bearer=private-secret",
                "password: \"a private-secret with spaces\"", "password='a private-secret with spaces'"}) {
            check(!DiagnosticRedactor.sanitize(input).contains("private-secret"), "Sensitive log content survived");
        }
        check(DiagnosticRedactor.sanitize("HTTP 403: download failed").equals("HTTP 403: download failed"), "Useful diagnostic removed");
        for (String badName : new String[]{"../outside.jpg", "/tmp/x.jpg", "a/b.jpg", "..", "", "a".repeat(300) + ".jpg"}) {
            String safe = app.morphe.extension.shared.requests.ExportSafety.filename(badName);
            check(!safe.contains("/") && !safe.contains("\\") && !safe.equals("..") && safe.length() <= 150, "Unsafe export name");
        }
        for (String formula : new String[]{"=HYPERLINK(1)", "  +1", "\t-1", "@SUM(1)", "=1\n+2"}) {
            check(app.morphe.extension.shared.requests.ExportSafety.csvCell(formula).startsWith("\"'"), "Spreadsheet formula survived");
        }
        check(!DiagnosticRedactor.sanitize("Failed /storage/emulated/0/DCIM/private-secret.jpg").contains("private-secret"), "Path survived");
        redirect = "https://photos.google.com/media";
        before = opened.size();
        TrustedGoogleMedia.open("https://lh3.googleusercontent.com/redirect", "test-secret").disconnect();
        check(opened.get(before + 1).getRequestProperty("Authorization") == null, "Token forwarded across hosts");

        // Media MIME resolution & video detection checks (Issue #92)
        for (String issueFile : new String[]{
                "IMG_1516-CINEMATIC.mp4",
                "IMG20250901112820-CINEMATIC.mp4",
                "IMG_20250901_204527-CINEMATIC.mp4",
                "IMG_0245-CINEMATIC.mp4"}) {
            check("video/mp4".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType(issueFile, null)), "Cinematic null MIME resolution: " + issueFile);
            check("video/mp4".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType(issueFile, "")), "Cinematic empty MIME resolution: " + issueFile);
            check("video/mp4".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType(issueFile, "image/jpeg")), "Cinematic conflicting MIME resolution: " + issueFile);
            check(app.morphe.extension.shared.requests.ExportSafety.isVideo(issueFile, null, 0), "Cinematic isVideo check: " + issueFile);
            check(app.morphe.extension.shared.requests.ExportSafety.isVideo(issueFile, "image/jpeg", 0), "Cinematic isVideo with image MIME: " + issueFile);
        }

        for (String issueMov : new String[]{"IMG_0311.MOV", "IMG_0309.MOV"}) {
            check("video/quicktime".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType(issueMov, null)), "MOV null MIME resolution: " + issueMov);
            check("video/quicktime".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType(issueMov, "")), "MOV empty MIME resolution: " + issueMov);
            check("video/quicktime".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType(issueMov, "image/jpeg")), "MOV conflicting MIME resolution: " + issueMov);
            check(app.morphe.extension.shared.requests.ExportSafety.isVideo(issueMov, null, 0), "MOV isVideo check: " + issueMov);
        }

        check("image/jpeg".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("photo.jpg", null)), "JPEG null MIME resolution");
        check("image/jpeg".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("photo.jpg", "video/mp4")), "JPEG conflicting MIME resolution");
        check(!app.morphe.extension.shared.requests.ExportSafety.isVideo("photo.jpg", null, 0), "JPEG isVideo false check");
        check(app.morphe.extension.shared.requests.ExportSafety.isVideo("photo.jpg", null, 5000), "Duration makes isVideo true");
        check("image/png".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("sample.png", null)), "PNG MIME resolution");
        check("image/heic".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("sample.heic", null)), "HEIC MIME resolution");
        check("image/webp".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("sample.webp", null)), "WEBP MIME resolution");
        check("video/webm".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("sample.webm", null)), "WEBM MIME resolution");
        check("video/x-matroska".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("sample.mkv", null)), "MKV MIME resolution");
        check("video/3gpp".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("sample.3gp", null)), "3GP MIME resolution");
        check("image/jpeg".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("no_extension", null)), "Indeterminate default to image/jpeg");
        check("video/mp4".equals(app.morphe.extension.shared.requests.ExportSafety.resolveMimeType("no_extension", "video/mp4")), "Indeterminate fallback to video");

        // Dynamic link redirect resolver checks (Issue #100)
        before = opened.size();
        String embedded = DynamicLinkRedirectResolver.resolve(
                "https://photos.app.goo.gl/?link=https%3A%2F%2Fphotos.google.com%2Fshare%2FAF1QipTest%3Fkey%3Dabc&apn=com.google.android.apps.photos");
        check("https://photos.google.com/share/AF1QipTest?key=abc".equals(embedded), "Failed to extract embedded ?link=");
        check(opened.size() == before, "Embedded ?link= should not open network connection");

        for (String badFdl : new String[]{
                null, "", "https://evil.invalid/abc", "https://photos.app.goo.gl.evil.invalid/abc",
                "https://user@photos.app.goo.gl/abc", "https://photos.app.goo.gl:8443/abc",
                "file:///etc/passwd", "javascript:alert(1)"}) {
            before = opened.size();
            check(DynamicLinkRedirectResolver.resolve(badFdl) == null, "Accepted unsafe FDL input: " + badFdl);
            check(opened.size() == before, "Connected to unsafe FDL host: " + badFdl);
        }

        redirect = "https://photos.google.com/share/AF1QipShared?key=xyz";
        before = opened.size();
        String resolvedShare = DynamicLinkRedirectResolver.resolve("http://photos.app.goo.gl/redirect");
        check("https://photos.google.com/share/AF1QipShared?key=xyz".equals(resolvedShare), "Failed to resolve short share link");
        check(opened.size() == before + 1, "Expected exactly 1 redirect hop");
        check(opened.get(before).disconnected, "Dynamic link connection leaked");
        check(opened.get(before).getRequestProperty("Authorization") == null, "Dynamic link sent auth header");

        redirect = "https://photos.app.goo.gl/?link=https%3A%2F%2Fphotos.google.com%2Fshare%2FAF1QipHop&apn=com.google.android.apps.photos";
        before = opened.size();
        String hopResolved = DynamicLinkRedirectResolver.resolve("https://photos.app.goo.gl/redirect");
        check("https://photos.google.com/share/AF1QipHop".equals(hopResolved), "Failed multi-hop ?link= resolution");
        check(opened.get(before).disconnected, "Hop connection leaked");

        for (String badTarget : new String[]{
                "https://evil.invalid/share/abc", "http://photos.google.com/share/abc",
                "https://photos.google.com.evil.invalid/share/abc", "https://user@photos.google.com/share/abc",
                "https://photos.google.com:8443/share/abc", "/redirect", null}) {
            redirect = badTarget;
            before = opened.size();
            check(DynamicLinkRedirectResolver.resolve("https://photos.app.goo.gl/redirect") == null,
                    "Allowed unsafe FDL redirect: " + badTarget);
            for (FakeConnection conn : opened.subList(before, opened.size())) {
                check(conn.disconnected, "Failed FDL redirect connection leaked");
                check("photos.app.goo.gl".equals(conn.getURL().getHost()), "Connected off shortlink host");
            }
        }
        // Non-redirect (200/404) must return null
        before = opened.size();
        check(DynamicLinkRedirectResolver.resolve("https://photos.app.goo.gl/not-found") == null, "Non-redirect should return null");
        check(opened.get(before).disconnected, "Non-redirect connection leaked");

        // Additional TrustedGoogleMedia checks: preAttachToken, rangeStart, 301/307/308, lh3.google.com, bare googleusercontent.com, DownloadException.reason
        check(TrustedGoogleMedia.isMediaUrl("https://lh3.google.com/media"), "lh3.google.com should be trusted");
        check(TrustedGoogleMedia.isMediaUrl("https://googleusercontent.com/media"), "bare googleusercontent.com should be trusted");

        HttpURLConnection preAuthConn = TrustedGoogleMedia.open("https://lh3.googleusercontent.com/private", "pre-secret", 4096L, true);
        check("Bearer pre-secret".equals(preAuthConn.getRequestProperty("Authorization")), "preAttachToken must send auth on first request");
        check("bytes=4096-".equals(preAuthConn.getRequestProperty("Range")), "rangeStart > 0 must send Range header");
        preAuthConn.disconnect();

        try {
            TrustedGoogleMedia.open("https://evil.invalid/x", "s");
            throw new AssertionError("Should throw DownloadException");
        } catch (TrustedGoogleMedia.DownloadException de) {
            check(de.reason == TrustedGoogleMedia.Reason.UNTRUSTED_HOST, "Expected UNTRUSTED_HOST reason");
        }

        // Additional DynamicLinkRedirectResolver checks: photos.sandbox.google.com, goo.gl hop, :80 vs :8080, %ZZ, MAX_REDIRECTS=5
        check("https://photos.sandbox.google.com/share/S1".equals(
                DynamicLinkRedirectResolver.resolve("https://photos.app.goo.gl/?link=https%3A%2F%2Fphotos.sandbox.google.com%2Fshare%2FS1")),
                "photos.sandbox.google.com target must be accepted");
        check(DynamicLinkRedirectResolver.resolve("https://photos.app.goo.gl/?link=%ZZ") == null,
                "Malformed %ZZ in ?link= must fail safely");
        check(DynamicLinkRedirectResolver.resolve("http://photos.app.goo.gl:8080/abc") == null,
                "Non-80 HTTP port on shortlink must be rejected");

        redirect = "https://goo.gl/hop1";
        String firstHop = DynamicLinkRedirectResolver.resolve("http://photos.app.goo.gl:80/redirect");
        check(firstHop == null, "6+ goo.gl redirect hops must hit MAX_REDIRECTS=5 limit and return null");

        // Additional DiagnosticRedactor checks: JWT, /sdcard/, /data/, /mnt/, Basic, tokens, 32KiB truncation
        for (String extraSecret : new String[]{
                "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJwcml2YXRlLXNlY3JldCJ9.sig_private_secret",
                "/sdcard/DCIM/private-secret.jpg",
                "/data/user/0/private-secret/file",
                "/mnt/vendor/private-secret",
                "Basic cHJpdmF0ZS1zZWNyZXQ=",
                "auth_token=private-secret",
                "id_token=private-secret",
                "api_key=private-secret",
                "SAPISID=private-secret",
                "HSID=private-secret",
                "SSID=private-secret"}) {
            check(!DiagnosticRedactor.sanitize(extraSecret).contains("private-secret")
                    && !DiagnosticRedactor.sanitize(extraSecret).contains("cHJpdmF0ZS1zZWNyZXQ"),
                    "Extra sensitive pattern survived: " + extraSecret);
        }
        String huge = "ok ".repeat(15000);
        String truncated = DiagnosticRedactor.sanitize(huge);
        check(truncated.endsWith(" [TRUNCATED]") && truncated.length() <= 32785,
                "DiagnosticRedactor must truncate >32768 chars");

        // Additional ExportSafety checks: null, quotes, leading dots, backslashes, >150 no-ext, same-category MIME
        check("".equals(ExportSafety.csvCell(null)), "csvCell(null) must return empty string");
        check("\"''abc\"".equals(ExportSafety.csvCell("'abc")), "csvCell must double leading apostrophe");
        check("\"a\"\"b\"".equals(ExportSafety.csvCell("a\"b")), "csvCell must escape quotes");
        check("photo.jpg".equals(ExportSafety.filename(null)), "filename(null) must fallback to photo.jpg");
        String dotName = ExportSafety.filename("...a\\b\u0001c");
        check(!dotName.startsWith(".") && !dotName.contains("\\") && !dotName.contains("\u0001"),
                "filename must strip leading dots, backslashes, and control chars");
        check(ExportSafety.filename("x".repeat(200)).length() == 150,
                "Long filename without extension must clamp to 150 chars");
        check("image/webp".equals(ExportSafety.resolveMimeType("photo.jpg", "image/webp")),
                "Same-category MIME override should preserve image/webp");

        // Route compilation & validation
        Route route = new Route(Route.Method.POST, "/v1/{account}/items/{item}");
        Route.CompiledRoute compiled = route.compile("acct1", "item2");
        check("/v1/acct1/items/item2".equals(compiled.getCompiledRoute()) && compiled.getMethod() == Route.Method.POST,
                "Route.compile substitution failed");
        boolean threwMismatch = false;
        try { new Route(Route.Method.GET, "/bad/{unclosed"); } catch (IllegalArgumentException expected) { threwMismatch = true; }
        check(threwMismatch, "Route must reject mismatched braces");
        boolean threwCount = false;
        try { route.compile("onlyOne"); } catch (IllegalArgumentException expected) { threwCount = true; }
        check(threwCount, "Route.compile must reject wrong param count");

        // StringTrieSearch & ByteTrieSearch
        StringTrieSearch strTrie = new StringTrieSearch("foobar", "football", "feet");
        check(strTrie.matches("my football game") && !strTrie.matches("unrelated"),
                "StringTrieSearch compressed leaf matching failed");
        List<Integer> matchIndices = new ArrayList<>();
        strTrie.addPattern("needle", (text, start, len, param) -> {
            matchIndices.add(start);
            return false; // continue searching
        });
        check(!strTrie.matches("needle and needle", "tag") && matchIndices.size() == 2,
                "TrieSearch callback return false should collect all matches");

        ByteTrieSearch byteTrie = new ByteTrieSearch(ByteTrieSearch.convertStringsToBytes("alpha", "beta"));
        check(byteTrie.matches("xx_beta_yy".getBytes(java.nio.charset.StandardCharsets.UTF_8)),
                "ByteTrieSearch failed on ASCII bytes");

        // CdnAssetDownloader URL & redirect validation + ya29 OAuth redaction
        check(CdnAssetDownloader.isTrustedCdnUrl("https://edgedl.me.gvt1.com/edgedl/photos/model.tflite"),
                "gvt1 CDN host should be trusted");
        check(CdnAssetDownloader.isTrustedCdnUrl("https://fonts.gstatic.com/s/a/font.ttf"),
                "gstatic CDN host should be trusted");
        for (String badCdn : new String[]{
                null, "", "http://www.gstatic.com/a.bin", "https://gstatic.com.evil.invalid/a.bin",
                "https://user@www.gstatic.com/a.bin", "https://www.gstatic.com:8443/a.bin", "https://evil.invalid/a.bin"}) {
            before = opened.size();
            check(!CdnAssetDownloader.isTrustedCdnUrl(badCdn), "Rejected unsafe CDN URL: " + badCdn);
            java.io.File dummyOut = java.io.File.createTempFile("cdn_bad_", ".bin");
            dummyOut.delete();
            check(!CdnAssetDownloader.download(badCdn, dummyOut, 1, null),
                    "CdnAssetDownloader.download must reject unsafe URL: " + badCdn);
            check(opened.size() == before, "CdnAssetDownloader connected to unsafe URL: " + badCdn);
        }
        redirect = "http://www.gstatic.com/downgrade.bin";
        before = opened.size();
        java.io.File downgradeOut = java.io.File.createTempFile("cdn_red_", ".bin");
        downgradeOut.delete();
        check(!CdnAssetDownloader.download("https://www.gstatic.com/redirect", downgradeOut, 1, null),
                "CdnAssetDownloader must reject HTTP downgrade redirect");
        check(opened.size() == before + 1 && opened.get(before).disconnected,
                "CdnAssetDownloader redirect connection must disconnect cleanly");

        check(!DiagnosticRedactor.sanitize("token ya29.a0AfH6SMC_1234567890ABCDEFGHIJKL").contains("ya29."),
                "Bare ya29 OAuth2 token must be redacted");

        // Hardened DiagnosticRedactor: PEM keys, JSON camelCase, cloud/AI/GitHub/AWS tokens, userinfo URI, E.164, UUID, IPv4, control chars, ReDoS bound
        String fakeGoogleKey = "AIza" + "SyD-1234567890123456789012345678901";
        String fakeGithubToken = "ghp" + "_1234567890abcdefghij1234567890abcdefgh";
        String fakeOpenAiKey = "sk-proj" + "-1234567890abcdefghij123456";
        String fakeAwsKey = "AKIA" + "IOSFODNN7EXAMPLE";
        for (String hardenedSecret : new String[]{
                "-----BEGIN RSA PRIVATE KEY-----\nMIIEowIBAAKCAQEAsecret\n-----END RSA PRIVATE KEY-----",
                "{\"accessToken\":\"tok_secret_value\",\"clientSecret\":\"cli_secret\"}",
                "{\"refreshToken\":\"ref_secret_value\",\"apiKey\":\"" + fakeGoogleKey + "\"}",
                fakeGithubToken,
                fakeOpenAiKey,
                fakeAwsKey,
                "ftp://alice:s3cr3tpass@example.org/file",
                "call +14155552671 now",
                "device 550e8400-e29b-41d4-a716-446655440000 logged",
                "ip 192.168.42.99 connected"}) {
            String sanitized = DiagnosticRedactor.sanitize(hardenedSecret);
            check(!sanitized.contains("secret") && !sanitized.contains("s3cr3tpass")
                    && !sanitized.contains("AIza" + "SyD") && !sanitized.contains("ghp" + "_")
                    && !sanitized.contains("sk-proj" + "-") && !sanitized.contains("AKIA" + "IOSFODNN7EXAMPLE")
                    && !sanitized.contains("+14155552671") && !sanitized.contains("550e8400-e29b")
                    && !sanitized.contains("192.168.42.99"),
                    "Hardened secret/PII survived redaction: " + sanitized);
        }
        check(DiagnosticRedactor.sanitize("line1\u0000\u0007\nline2").equals("line1\nline2"),
                "Control chars other than tab/CR/LF must be stripped");
        check(DiagnosticRedactor.sanitize("Photos v1.20.0.1 build").contains("v1.20.0.1"),
                "Version tags prefixed with v must not be misredacted as IPv4");

        // SharedLinkSanitizer tests
        check("https://photos.app.goo.gl/abc?key=AF1QipN9x".equals(
                SharedLinkSanitizer.sanitizeUrl("https://photos.app.goo.gl/abc?utm_source=share&key=AF1QipN9x&fbclid=123&si=xyz&igsh=ab")),
                "SharedLinkSanitizer must strip tracking params and keep album key");
        check("https://photos.google.com/share/S1#viewer".equals(
                SharedLinkSanitizer.sanitizeUrl("https://photos.google.com/share/S1?gclid=EAI&utm_campaign=c#viewer")),
                "SharedLinkSanitizer must strip all tracking params cleanly and keep fragment");
        String msgSan = SharedLinkSanitizer.sanitizeTextUrls("Look: https://photos.app.goo.gl/abc?si=123&key=K1!");
        check("Look: https://photos.app.goo.gl/abc?key=K1!".equals(msgSan),
                "SharedLinkSanitizer must sanitize text URLs preserving trailing punctuation: " + msgSan);

        // CleanShareScrubber tests: strips EXIF/XMP/IPTC/COM/Motion MP4, keeps ICC + Orientation
        java.io.ByteArrayOutputStream jpegIn = new java.io.ByteArrayOutputStream();
        jpegIn.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        // APP1 Exif (MM) with Orientation=6 and secret GPS/Camera marker bytes
        byte[] exifPayload = new byte[]{
                'E', 'x', 'i', 'f', 0, 0,
                'M', 'M', 0, 0x2A, 0, 0, 0, 8,
                0, 1,
                0x01, 0x12, 0, 3, 0, 0, 0, 1, 0, 6, 0, 0,
                0, 0, 0, 0,
                'G', 'P', 'S', '_', 'S', 'E', 'C', 'R', 'E', 'T', '_', 'L', 'A', 'T'
        };
        jpegIn.write(0xFF); jpegIn.write(0xE1);
        jpegIn.write(((exifPayload.length + 2) >> 8) & 0xFF); jpegIn.write((exifPayload.length + 2) & 0xFF);
        jpegIn.write(exifPayload);
        // COM comment marker
        byte[] comPayload = "SECRET_CAMERA_SERIAL".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        jpegIn.write(0xFF); jpegIn.write(0xFE);
        jpegIn.write(0); jpegIn.write(comPayload.length + 2);
        jpegIn.write(comPayload);
        // APP2 ICC_PROFILE (should preserve)
        byte[] iccPayload = "ICC_PROFILE\0test_icc".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        jpegIn.write(0xFF); jpegIn.write(0xE2);
        jpegIn.write(0); jpegIn.write(iccPayload.length + 2);
        jpegIn.write(iccPayload);
        // SOS + dummy entropy bytes + FF 00 stuffed byte + EOI + Motion Photo MP4 trailer
        jpegIn.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0, 4, 1, 2});
        jpegIn.write(new byte[]{0x11, (byte) 0xFF, 0x00, 0x22, (byte) 0xFF, (byte) 0xD9});
        jpegIn.write("ftypmp42MOTION_VIDEO_TRAILER".getBytes(java.nio.charset.StandardCharsets.UTF_8));

        java.io.ByteArrayOutputStream jpegOut = new java.io.ByteArrayOutputStream();
        check(CleanShareScrubber.scrubJpeg(new java.io.ByteArrayInputStream(jpegIn.toByteArray()), jpegOut),
                "CleanShareScrubber must succeed on valid JPEG");
        byte[] scrubbedBytes = jpegOut.toByteArray();
        String scrubbedAscii = new String(scrubbedBytes, java.nio.charset.StandardCharsets.ISO_8859_1);
        check(!scrubbedAscii.contains("GPS_SECRET_LAT")
                        && !scrubbedAscii.contains("SECRET_CAMERA_SERIAL")
                        && !scrubbedAscii.contains("MOTION_VIDEO_TRAILER"),
                "CleanShareScrubber must strip EXIF GPS, COM comments, and trailing Motion Photo MP4");
        check(scrubbedAscii.contains("ICC_PROFILE\0test_icc"),
                "CleanShareScrubber must preserve ICC color profile");
        check(scrubbedBytes[scrubbedBytes.length - 2] == (byte) 0xFF
                        && scrubbedBytes[scrubbedBytes.length - 1] == (byte) 0xD9,
                "CleanShareScrubber output must terminate cleanly right at EOI");
        check(scrubbedAscii.contains("Exif\0\0MM"),
                "CleanShareScrubber must retain minimal Orientation-only EXIF when Orientation=6");
        check(!CleanShareScrubber.scrubJpeg(
                new java.io.ByteArrayInputStream(new byte[]{(byte) 0x89, 'P', 'N', 'G'}),
                new java.io.ByteArrayOutputStream()),
                "CleanShareScrubber must return false on non-JPEG streams");

        // SharePrivacyHook & CleanShareProvider integration tests
        java.nio.file.Path secTmp = java.nio.file.Files.createTempDirectory("morphe-privacy-test");
        try {
            android.content.Context pCtx = new android.content.Context(secTmp.toFile(), secTmp.toFile());
            app.morphe.extension.shared.Utils.setContext(pCtx);
            SharePrivacyHook.setTestPatchIncludedOverride(true);
            SharePrivacyHook.setLinkSanitizerEnabled(pCtx, true);
            SharePrivacyHook.setCleanShareExifEnabled(pCtx, true);

            // Seed readable content URI containing our dirty JPEG
            android.net.Uri origJpegUri = android.net.Uri.parse("content://com.google.android.apps.photos.media/1");
            android.net.Uri origPngUri = android.net.Uri.parse("content://com.google.android.apps.photos.media/2");
            pCtx.getContentResolver().mockReadableUris.put(origJpegUri.toString(), jpegIn.toByteArray());
            pCtx.getContentResolver().mockReadableUris.put(origPngUri.toString(), new byte[]{(byte) 0x89, 'P', 'N', 'G', 0});

            android.content.Intent sendIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
            sendIntent.putExtra(android.content.Intent.EXTRA_STREAM, origJpegUri);
            sendIntent.putExtra(android.content.Intent.EXTRA_TEXT, "See photo: https://photos.app.goo.gl/xyz?utm_source=copy&key=K9");
            sendIntent.setClipData(new android.content.ClipData("Share", new String[]{"image/jpeg"},
                    new android.content.ClipData.Item("https://photos.app.goo.gl/xyz?fbclid=77", null, origJpegUri)));

            android.content.Intent chooser = SharePrivacyHook.createChooser(sendIntent, "Share via");
            android.content.Intent chosen = chooser.getParcelableExtra(android.content.Intent.EXTRA_INTENT);
            android.net.Uri cleanUri = chosen.getParcelableExtra(android.content.Intent.EXTRA_STREAM);
            check(cleanUri != null && cleanUri.toString().startsWith("content://com.google.android.apps.photos.morphe.cleanshare/clean_"),
                    "createChooser must rewrite EXTRA_STREAM to CleanShareProvider URI: " + cleanUri);
            check((chosen.getFlags() & android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0,
                    "Scrubbed intent must grant read URI permission");
            check("See photo: https://photos.app.goo.gl/xyz?key=K9".equals(chosen.getStringExtra(android.content.Intent.EXTRA_TEXT)),
                    "createChooser must strip tracking query params from EXTRA_TEXT");
            check(cleanUri.equals(chosen.getClipData().getItemAt(0).getUri())
                            && "https://photos.app.goo.gl/xyz".equals(chosen.getClipData().getItemAt(0).getText().toString()),
                    "ClipData inside chooser intent must share scrubbed URI and sanitized link");

            // Verify scrubbed bytes through CleanShareProvider
            CleanShareProvider provider = new CleanShareProvider();
            provider.attachInfoForTest(pCtx);
            android.os.ParcelFileDescriptor pfd = provider.openFile(cleanUri, "r");
            byte[] provBytes = java.nio.file.Files.readAllBytes(pfd.file.toPath());
            String provAscii = new String(provBytes, java.nio.charset.StandardCharsets.ISO_8859_1);
            check(!provAscii.contains("GPS_SECRET_LAT") && !provAscii.contains("MOTION_VIDEO_TRAILER"),
                    "CleanShareProvider file must have zero EXIF GPS or trailing Motion video");

            // Traversal and write-mode guards on CleanShareProvider
            boolean blockedWrite = false;
            try { provider.openFile(cleanUri, "w"); } catch (SecurityException expected) { blockedWrite = true; }
            check(blockedWrite, "CleanShareProvider must reject writable openFile modes");
            boolean blockedTraversal = false;
            try {
                provider.openFile(android.net.Uri.parse("content://com.google.android.apps.photos.morphe.cleanshare/..%2Fescape.jpg"), "r");
            } catch (java.io.FileNotFoundException expected) {
                blockedTraversal = true;
            }
            check(blockedTraversal, "CleanShareProvider must reject path traversal URIs");

            // ACTION_SEND_MULTIPLE: JPEG scrubbed, PNG left unchanged
            android.content.Intent multi = new android.content.Intent(android.content.Intent.ACTION_SEND_MULTIPLE);
            java.util.ArrayList<android.net.Uri> list = new java.util.ArrayList<>(java.util.Arrays.asList(origJpegUri, origPngUri));
            multi.putParcelableArrayListExtra(android.content.Intent.EXTRA_STREAM, list);
            SharePrivacyHook.sanitizeIntentInPlace(multi);
            java.util.ArrayList<android.net.Uri> outList = multi.getParcelableArrayListExtra(android.content.Intent.EXTRA_STREAM);
            check(outList.size() == 2
                            && outList.get(0).toString().contains(".morphe.cleanshare/")
                            && origPngUri.equals(outList.get(1)),
                    "ACTION_SEND_MULTIPLE must scrub JPEGs while preserving non-JPEG URIs");

            // Clipboard setPrimaryClip sanitization
            android.content.ClipboardManager cm = new android.content.ClipboardManager();
            SharePrivacyHook.setPrimaryClip(cm, android.content.ClipData.newPlainText(
                    "link", "https://photos.google.com/share/S?si=BAD&igsh=BAD&invite=OK"));
            check("https://photos.google.com/share/S?invite=OK".equals(cm.getPrimaryClip().getItemAt(0).getText().toString()),
                    "setPrimaryClip must strip tracking params cleanly");

            SharePrivacyHook.setTestPatchIncludedOverride(null);
            app.morphe.extension.shared.Utils.setContext(null);
        } finally {
            java.nio.file.Files.walk(secTmp).sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { java.nio.file.Files.deleteIfExists(p); } catch (Exception ignored) {}
            });
        }

        System.out.println("Passed " + checks + " security checks (no network).");
    }
}
