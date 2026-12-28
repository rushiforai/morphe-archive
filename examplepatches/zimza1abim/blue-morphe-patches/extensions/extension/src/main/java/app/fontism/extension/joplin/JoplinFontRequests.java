package app.fontism.extension.joplin;

import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Serves the selected font to the app's WebViews and adds the font style to the note pages
 * Joplin writes to its own storage, so they are styled before their first paint.
 * No file-origin relaxation or base64 duplication.
 */
public final class JoplinFontRequests {
    private static final java.util.concurrent.atomic.AtomicBoolean reported = new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean pageReported = new java.util.concurrent.atomic.AtomicBoolean();
    private static final int MAX_PAGE_BYTES = 32 * 1024 * 1024;
    private static final java.util.regex.Pattern HEAD = java.util.regex.Pattern.compile("<head(?:\\s[^>]*)?>", java.util.regex.Pattern.CASE_INSENSITIVE);
    private JoplinFontRequests() {}
    public static WebResourceResponse intercept(WebResourceRequest request) {
        android.net.Uri uri = request.getUrl();
        if ("file".equals(uri.getScheme())) return request.isForMainFrame() ? page(uri) : null;
        if (!"https".equals(uri.getScheme()) || !"morphe-font.invalid".equals(uri.getHost())) return null;
        Map<String, String> headers = new HashMap<>();
        headers.put("Access-Control-Allow-Origin", "*");
        headers.put("Cache-Control", "no-store");
        headers.put("X-Content-Type-Options", "nosniff");
        try {
            String path = uri.getPath();
            File font = path == null ? null : JoplinFontStore.webFont(path);
            if (!"GET".equals(request.getMethod()) || font == null) throw new java.io.IOException("Unknown font revision");
            FileInputStream stream = new FileInputStream(font);
            if (reported.compareAndSet(false, true)) android.util.Log.i("JoplinFontPatch", "WebView font stream opened");
            return new WebResourceResponse("font/ttf", null, 200, "OK", headers, stream);
        } catch (Exception error) {
            android.util.Log.w("JoplinFontPatch", "Font response unavailable", error);
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", headers, new ByteArrayInputStream(new byte[0]));
        }
    }

    /** The app's own HTML file with the font style at the top of its head, or null to load it as is. */
    private static WebResourceResponse page(android.net.Uri uri) {
        try {
            JoplinFontInjector.Snapshot font = JoplinFontInjector.current();
            if (font == null || font.base == null || font.webFile == null || uri.getPath() == null) return null;
            File file = new File(uri.getPath());
            if (!file.getName().endsWith(".html") || !JoplinFontStore.isAppFile(file)
                    || file.length() == 0 || file.length() > MAX_PAGE_BYTES) return null;
            String html = new String(JoplinFontStore.readFully(file), StandardCharsets.UTF_8);
            java.util.regex.Matcher head = HEAD.matcher(html);
            int at = head.find() ? head.end() : 0;
            if (at == 0 && html.regionMatches(true, 0, "<!doctype", 0, 9)) at = html.indexOf('>') + 1;
            String page = html.substring(0, at) + JoplinFontWebView.headStyle(font) + html.substring(at);
            if (pageReported.compareAndSet(false, true)) android.util.Log.i("JoplinFontPatch", "Note page styled before first paint");
            return new WebResourceResponse("text/html", "utf-8", new ByteArrayInputStream(page.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception | OutOfMemoryError error) {
            android.util.Log.w("JoplinFontPatch", "Note page loaded without the early font style", error);
            return null;
        }
    }
}
