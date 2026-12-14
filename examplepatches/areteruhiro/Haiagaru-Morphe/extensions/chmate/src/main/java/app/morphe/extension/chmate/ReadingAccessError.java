package app.morphe.extension.chmate;

import java.util.Locale;

/** Presents the site's browser verification response without displaying its HTML or scripts. */
public final class ReadingAccessError {
    private static final String RESPONSE = "\n[サーバーからの応答]\n";

    public static String format(String message) {
        if (message == null) return null;
        int responseStart = message.indexOf(RESPONSE);
        if (responseStart < 0) return message;
        int statusStart = responseStart + RESPONSE.length();
        int statusEnd = message.indexOf('\n', statusStart);
        if (statusEnd < 0 || !message.startsWith("403 ", statusStart)) return message;

        String page = message.substring(statusEnd + 1, Math.min(message.length(), statusEnd + 1 + 65536))
                .toLowerCase(Locale.ROOT);
        boolean blocked = page.contains("sorry, you have been blocked");
        boolean challenge = page.contains("just a moment") || page.contains("attention required")
                || page.contains("/cdn-cgi/challenge-platform/");
        if (!page.contains("cloudflare") || (!blocked && !challenge)) return message;

        String reason = blocked ? "Cloudflareがこのアクセスを拒否しました。"
                : "Cloudflareのブラウザ確認が必要です。";
        return message.substring(0, statusEnd) + "\n\n" + reason
                + "\nスレのメニューから「ブラウザで開く」を選び、サイトの案内を確認してください。";
    }

    private ReadingAccessError() {}
}
