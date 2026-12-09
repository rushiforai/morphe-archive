import app.morphe.extension.shared.requests.DynamicLinkRedirectResolver;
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

        System.out.println("Passed " + checks + " security checks (no network).");
    }
}
