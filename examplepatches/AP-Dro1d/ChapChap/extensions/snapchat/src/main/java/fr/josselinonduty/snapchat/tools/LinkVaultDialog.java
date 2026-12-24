package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.josselinonduty.snapchat.tools.Net;
import fr.josselinonduty.snapchat.ui.Ui;
import fr.josselinonduty.snapchat.vault.VaultSaver;

/** On-device fallback for the Modex downloader: direct links, plus public OpenGraph/video URLs. */
public final class LinkVaultDialog extends Dialog {
    private static final long MAX_BYTES = 250L * 1024L * 1024L;

    private static final Pattern META_PROP_FIRST = Pattern.compile(
            "(?is)<meta[^>]+(?:property|name)\\s*=\\s*[\"'](og:video(?::url|:secure_url)?|og:image|twitter:player:stream|twitter:image)[\"'][^>]*?content\\s*=\\s*[\"']([^\"']+)[\"']");
    private static final Pattern META_CONTENT_FIRST = Pattern.compile(
            "(?is)<meta[^>]+content\\s*=\\s*[\"']([^\"']+)[\"'][^>]*?(?:property|name)\\s*=\\s*[\"'](og:video(?::url|:secure_url)?|og:image|twitter:player:stream|twitter:image)[\"']");
    private static final Pattern VIDEO_SRC = Pattern.compile("(?is)<(?:video|source)[^>]+src\\s*=\\s*[\"']([^\"']+)[\"']");
    private static final Pattern JSON_MEDIA = Pattern.compile(
            "(?is)\"(?:playAddr|downloadAddr|video_url|contentUrl)\"\\s*:\\s*\"([^\"]+)\"");

    private final Activity activity;
    private final Handler main = new Handler(Looper.getMainLooper());
    private EditText input;
    private TextView logView;
    private TextView downloadButton;
    private boolean busy = false;

    public LinkVaultDialog(Activity activity) {
        super(activity, android.R.style.Theme_Translucent_NoTitleBar);
        this.activity = activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            window.setGravity(Gravity.CENTER);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.55f;
            window.setAttributes(lp);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        buildUi();
    }

    private void buildUi() {
        Context c = getContext();
        FrameLayout outer = new FrameLayout(c);
        int pad = Ui.dp(c, 12f);
        outer.setPadding(pad, pad, pad, pad);

        LinearLayout panel = Ui.vertical(c);
        panel.setBackground(Ui.panelBackground(c));
        panel.setPadding(Ui.dp(c, 18f), Ui.dp(c, 16f), Ui.dp(c, 18f), Ui.dp(c, 16f));
        panel.setElevation(Ui.dpf(c, 16f));

        LinearLayout header = Ui.horizontal(c);
        LinearLayout titles = Ui.vertical(c);
        titles.addView(Ui.title(c, "Link Vault", 21f, Ui.textPrimary(c)));
        TextView sub = Ui.text(c, "Direct media + public OpenGraph downloader (Modex on-device fallback)", 11.5f, Ui.textSecondary(c), 0);
        sub.setPadding(0, Ui.dp(c, 3f), 0, 0);
        titles.addView(sub);
        header.addView(titles, Ui.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView close = Ui.button(c, "Close", false);
        close.setOnClickListener(v -> dismiss());
        header.addView(close);
        panel.addView(header);

        input = new EditText(c);
        input.setHint(Loc.t("Paste a direct media URL or public post URL"));
        input.setHintTextColor(Ui.textSecondary(c));
        input.setTextColor(Ui.textPrimary(c));
        input.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 14f);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setBackground(Ui.rounded(Ui.themeMode() == 0 ? 0x18000000 : 0x1AFFFFFF, Ui.dpf(c, 14f), Ui.stroke(c), Ui.dpf(c, 1f)));
        input.setPadding(Ui.dp(c, 13f), Ui.dp(c, 11f), Ui.dp(c, 13f), Ui.dp(c, 11f));
        panel.addView(input, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, Ui.dp(c, 14f), 0, 0));

        LinearLayout actions = Ui.horizontal(c);
        TextView paste = Ui.button(c, "Paste", false);
        paste.setOnClickListener(v -> {
            String clip = LinkTools.readClipboard(activity);
            if (clip == null || clip.trim().isEmpty()) {
                Toast.makeText(activity, Loc.t("Clipboard is empty"), Toast.LENGTH_SHORT).show();
                return;
            }
            input.setText(LinkTools.cleanText(clip.trim()));
            input.setSelection(input.getText().length());
        });
        downloadButton = Ui.button(c, "Download", true);
        downloadButton.setOnClickListener(v -> startDownload());
        actions.addView(paste, Ui.margins(Ui.lp(0, Ui.dp(c, 40f), 1f), 0, Ui.dp(c, 10f), Ui.dp(c, 8f), 0));
        actions.addView(downloadButton, Ui.lp(0, Ui.dp(c, 40f), 1.6f));
        panel.addView(actions, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, Ui.dp(c, 10f), 0, 0));

        logView = Ui.text(c, "Ready. Saves into Pictures / Movies / Music / Download → SnapVault.", 12f, Ui.textSecondary(c), 0);
        logView.setPadding(Ui.dp(c, 2f), Ui.dp(c, 4f), Ui.dp(c, 2f), 0);
        logView.setMaxLines(9);
        panel.addView(logView, Ui.margins(Ui.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT), 0, Ui.dp(c, 10f), 0, 0));

        outer.addView(panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(outer);
    }

    private void appendLog(String line) {
        logView.append("\n" + line);
    }

    private void startDownload() {
        if (busy) return;
        String url = input.getText().toString().trim();
        if (url.isEmpty()) url = LinkTools.readClipboard(activity).trim();
        if (url.isEmpty() || !(url.startsWith("http://") || url.startsWith("https://"))) {
            Toast.makeText(activity, Loc.t("Paste an http(s) link first"), Toast.LENGTH_SHORT).show();
            return;
        }
        final String finalUrl = LinkTools.cleanText(url);
        input.setText(finalUrl);
        busy = true;
        downloadButton.setAlpha(0.55f);
        downloadButton.setText(Loc.t("Working…"));
        logView.setText(Loc.t("Resolving ") + finalUrl);
        final Context appContext = activity.getApplicationContext();
        new Thread(() -> {
            final StringBuilder log = new StringBuilder();
            String result = null;
            String error = null;
            try {
                result = fetchAndSave(appContext, finalUrl, null, 0, log);
            } catch (Throwable t) {
                error = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
            }
            final String finalResult = result;
            final String finalError = error;
            final String finalLog = log.toString().trim();
            main.post(() -> {
                if (!isShowing()) return;
                busy = false;
                downloadButton.setAlpha(1f);
                downloadButton.setText(Loc.t("Download"));
                logView.setText(Loc.t(""));
                if (!finalLog.isEmpty()) logView.append(finalLog + "\n");
                if (finalResult != null) {
                    logView.append("✓ Saved " + finalResult);
                } else {
                    logView.append("✗ " + finalError);
                }
            });
        }, "SnapTweaksLinkVault").start();
    }

    private static String fetchAndSave(Context context, String url, String referer, int depth, StringBuilder log) throws Exception {
        HttpURLConnection conn = null;
        URL current = new URL(url);
        for (int redirect = 0; redirect < 7; redirect++) {
            conn = (HttpURLConnection) current.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", Net.UA);
            conn.setRequestProperty("Accept", "*/*");
            if (referer != null) conn.setRequestProperty("Referer", referer);
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null) throw new java.io.IOException("Redirect without Location");
                current = new URL(current, loc);
                conn = null;
                continue;
            }
            if (code < 200 || code >= 300) throw new java.io.IOException("HTTP " + code);
            break;
        }
        if (conn == null) throw new java.io.IOException("Too many redirects");
        try {
            String contentType = conn.getContentType();
            String mime = contentType == null ? "" : contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
            String lowerUrl = current.toString().toLowerCase(Locale.ROOT);
            boolean html = mime.contains("html") || mime.contains("xml") && !mime.contains("image")
                    || (mime.isEmpty() && (lowerUrl.endsWith(".html") || lowerUrl.endsWith("/") || !lowerUrl.matches(".*\\.(jpg|jpeg|png|webp|gif|mp4|webm|mov|mp3|m4a|ogg|wav)(\\?.*)?$")));
            if (html && depth < 1) {
                byte[] body;
                try (InputStream in = conn.getInputStream()) {
                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                    byte[] buf = new byte[16384];
                    int n, total = 0;
                    while ((n = in.read(buf)) > 0) {
                        total += n;
                        if (total > 2_500_000) break;
                        out.write(buf, 0, n);
                    }
                    body = out.toByteArray();
                }
                String htmlText = new String(body, java.nio.charset.StandardCharsets.UTF_8);
                log.append("Page detected (").append(body.length / 1024).append(" KB), scanning OpenGraph/video tags…\n");
                List<String> candidates = extractMediaCandidates(htmlText);
                if (candidates.isEmpty()) throw new java.io.IOException("No public media URL found (login-only or unsupported site)");
                String picked = candidates.get(0);
                for (String cand : candidates) {
                    if (cand.toLowerCase(Locale.ROOT).matches(".*\\.(mp4|webm|mov|m4v)(\\?.*)?$")) {
                        picked = cand;
                        break;
                    }
                }
                log.append("Found ").append(candidates.size()).append(" candidate(s), fetching media…\n");
                return fetchAndSave(context, picked, current.toString(), depth + 1, log);
            }
            if (html) throw new java.io.IOException("That link is a web page, not direct media");
            long contentLength = conn.getContentLength();
            if (contentLength > MAX_BYTES) throw new java.io.IOException("File is too large (" + VaultSaver.humanSize(contentLength) + ")");
            String mimeGuess = mime.isEmpty() ? mimeFromUrl(lowerUrl) : mime;
            if (mimeGuess.isEmpty()) mimeGuess = "application/octet-stream";
            String name = filenameFromDisposition(conn.getHeaderField("Content-Disposition"));
            if (name == null) name = filenameFromUrl(lowerUrl);
            name = VaultSaver.cleanFilename(name);
            String ext = Net.extensionForMime(mimeGuess);
            if (ext.isEmpty()) ext = extensionFromUrl(lowerUrl);
            if (ext.isEmpty()) ext = "bin";
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            if (!name.contains(".")) name = name + ext;
            name = "LinkVault_" + stamp + "_" + name;
            log.append("Downloading ").append(mimeGuess).append(contentLength > 0 ? " · " + VaultSaver.humanSize(contentLength) : "").append("…");
            try (InputStream in = conn.getInputStream()) {
                return VaultSaver.save(context, in, name, mimeGuess, MAX_BYTES);
            }
        } finally {
            conn.disconnect();
        }
    }

    private static List<String> extractMediaCandidates(String html) {
        List<String> out = new ArrayList<>();
        Matcher m = META_PROP_FIRST.matcher(html);
        while (m.find()) addCandidate(out, html, m.group(1), m.group(2));
        m = META_CONTENT_FIRST.matcher(html);
        while (m.find()) addCandidate(out, html, m.group(2), m.group(1));
        m = VIDEO_SRC.matcher(html);
        while (m.find()) addCandidate(out, html, "video", m.group(1));
        m = JSON_MEDIA.matcher(html);
        while (m.find()) addCandidate(out, html, "json", m.group(1));
        return out;
    }

    private static void addCandidate(List<String> out, String html, String key, String raw) {
        String value = decodeHtml(raw).trim();
        value = value.replace("\\u002F", "/").replace("\\/", "/");
        if (value.startsWith("//")) value = "https:" + value;
        if (!(value.startsWith("http://") || value.startsWith("https://") || value.startsWith("/"))) return;
        if (value.toLowerCase(Locale.ROOT).contains(".m3u8")) return;
        if (out.contains(value)) return;
        // og:image often points at a tiny thumbnail; put video candidates before images.
        if (key.startsWith("og:video") || key.startsWith("twitter:player") || key.equals("video") || key.equals("json")) {
            out.add(0, value);
        } else {
            out.add(value);
        }
    }

    private static String decodeHtml(String s) {
        return s.replace("&amp;", "&").replace("&#x2F;", "/").replace("&#47;", "/").replace("&quot;", "\"")
                .replace("&#x27;", "'").replace("&lt;", "<").replace("&gt;", ">");
    }

    private static String filenameFromDisposition(String cd) {
        if (cd == null) return null;
        Matcher m = Pattern.compile("(?i)filename\\*?=(?:UTF-8''|\"?)([^;\"]+)").matcher(cd);
        if (m.find()) {
            try {
                return java.net.URLDecoder.decode(m.group(1).trim(), "UTF-8");
            } catch (Throwable ignored) {
                return m.group(1).trim();
            }
        }
        return null;
    }

    private static String filenameFromUrl(String url) {
        try {
            String path = new URL(url).getPath();
            int slash = path.lastIndexOf('/');
            String name = slash >= 0 ? path.substring(slash + 1) : path;
            if (name.isEmpty()) return "media";
            return java.net.URLDecoder.decode(name, "UTF-8");
        } catch (Throwable t) {
            return "media";
        }
    }

    private static String mimeFromUrl(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        if (lower.matches(".*\\.(jpg|jpeg)(\\?.*)?$")) return "image/jpeg";
        if (lower.matches(".*\\.png(\\?.*)?$")) return "image/png";
        if (lower.matches(".*\\.webp(\\?.*)?$")) return "image/webp";
        if (lower.matches(".*\\.gif(\\?.*)?$")) return "image/gif";
        if (lower.matches(".*\\.mp4(\\?.*)?$")) return "video/mp4";
        if (lower.matches(".*\\.webm(\\?.*)?$")) return "video/webm";
        if (lower.matches(".*\\.mov(\\?.*)?$")) return "video/quicktime";
        if (lower.matches(".*\\.mp3(\\?.*)?$")) return "audio/mpeg";
        if (lower.matches(".*\\.m4a(\\?.*)?$")) return "audio/mp4";
        if (lower.matches(".*\\.ogg(\\?.*)?$")) return "audio/ogg";
        if (lower.matches(".*\\.wav(\\?.*)?$")) return "audio/wav";
        return "";
    }

    private static String extensionFromUrl(String url) {
        int q = url.indexOf('?');
        String clean = q >= 0 ? url.substring(0, q) : url;
        int dot = clean.lastIndexOf('.');
        int slash = clean.lastIndexOf('/');
        if (dot > slash && dot >= 0 && clean.length() - dot <= 6) return clean.substring(dot);
        return "";
    }
}
