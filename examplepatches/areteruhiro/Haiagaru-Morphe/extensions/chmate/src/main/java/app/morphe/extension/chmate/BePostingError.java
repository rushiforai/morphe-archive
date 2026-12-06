package app.morphe.extension.chmate;

/** The 5ch error parser can surface the page's inquiry-copy script as text. */
public final class BePostingError {
    public static String displayMessage(String message) {
        if (message == null || !message.contains("function copyInqID(")) return message;
        java.util.regex.Matcher error = java.util.regex.Pattern.compile(
                "(?i)ERROR\\s*[:：]\\s*BE\\s*ログイン").matcher(message);
        if (!error.find()) return message;
        String reason = org.jsoup.Jsoup.parse(message.substring(error.start())).text().trim();
        return reason + "\n\nChMateの書き込み画面でBEにログインし直してから、もう一度お試しください。";
    }

    private BePostingError() {}
}
