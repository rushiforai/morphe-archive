package app.morphe.extension.chmate;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Portable settings export in one URL, with bounded input and decompression. */
final class SettingsProfileLink {
    static final int MAX_URI_LENGTH = 16384;
    private static final String VERSION = "profile=1.";
    private static final Pattern PAYLOAD = Pattern.compile("[A-Za-z0-9_-]+");

    private SettingsProfileLink() {}

    static boolean isProfile(String input) {
        int query = input.indexOf('?');
        return query >= 0 && input.startsWith("profile=", query + 1);
    }

    static boolean hasLinkShape(String url) {
        String prefix = SettingLinkRequest.URI_PREFIX + VERSION;
        return url.length() <= MAX_URI_LENGTH && url.startsWith(prefix)
                && PAYLOAD.matcher(url).region(prefix.length(), url.length()).matches();
    }

    static String encode(String json, int maxBytes) throws IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        if (data.length > maxBytes) throw new IOException("設定データが大きすぎます。");
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(buffer)) {
            gzip.write(data);
        }
        String link = SettingLinkRequest.URI_PREFIX + VERSION
                + Base64.getUrlEncoder().withoutPadding().encodeToString(buffer.toByteArray());
        if (link.length() > MAX_URI_LENGTH)
            throw new IOException("設定リンクが長すぎます。「設定ファイル（.haiagaru）」で共有してください。");
        return link;
    }

    static String decode(String url, int maxBytes) throws IOException {
        if (!hasLinkShape(url)) throw new IOException("対応していない設定共有リンクです。");
        String payload = url.substring(SettingLinkRequest.URI_PREFIX.length() + VERSION.length());
        try {
            byte[] compressed = Base64.getUrlDecoder().decode(payload);
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = gzip.read(buffer)) != -1) {
                    if (count > maxBytes - output.size()) throw new IOException("設定データが大きすぎます。");
                    output.write(buffer, 0, count);
                }
            }
            return output.toString("UTF-8");
        } catch (IllegalArgumentException invalid) {
            throw new IOException("対応していない設定共有リンクです。", invalid);
        }
    }
}
