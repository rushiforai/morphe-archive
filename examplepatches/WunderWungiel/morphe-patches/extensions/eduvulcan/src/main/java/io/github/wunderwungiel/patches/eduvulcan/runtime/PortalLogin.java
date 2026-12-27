package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/** The portal's normal login contract: form parsing, its proof of work and response classification. No I/O. */
public final class PortalLogin {
    private static final String RETURN_PATH = "/dostep-do-dziennika";
    public static final URI LOGIN = URI.create("https://eduvulcan.pl/logowanie?ReturnUrl=%2Fdostep-do-dziennika%2F");
    public static final URI USER_INFO = URI.create("https://eduvulcan.pl/Account/QueryUserInfo");
    // The live portal uses difficulty 100000 and 15 rounds. The bounds keep a changed page from draining the battery.
    private static final long MIN_DIFFICULTY = 10000;
    private static final int MAX_ROUNDS = 64;
    private static final long MAX_NONCE = 10000000;

    private PortalLogin() { }

    public enum Outcome {
        SUCCESS(false), UNAVAILABLE(false),
        /** The portal refused the login without naming the password as the reason. */
        RETURNED(false),
        REJECTED(true), VERIFICATION_REQUIRED(true),
        CONSENT_REQUIRED(true), PASSWORD_CHANGE_REQUIRED(true), UNKNOWN_STEP(true);

        /** The stored password must not be sent again until the owner acts. */
        public final boolean needsOwner;

        Outcome(boolean needsOwner) { this.needsOwner = needsOwner; }
    }

    public static final class Form {
        public final String token;
        public final String challenge;
        public final long difficulty;
        public final int rounds;

        private Form(String token, String challenge, long difficulty, int rounds) {
            this.token = token;
            this.challenge = challenge;
            this.difficulty = difficulty;
            this.rounds = rounds;
        }
    }

    /** @return null unless this is a complete login form; its challenge is null when the page carries none */
    @Nullable
    public static Form parseForm(String html) {
        Document doc = Jsoup.parse(html);
        Element token = doc.selectFirst("input[name=__RequestVerificationToken]");
        if (token == null || token.attr("value").isEmpty() || doc.selectFirst("input[name=UserName]") == null ||
            doc.selectFirst("input[name=Password]") == null) return null;
        Element captcha = doc.selectFirst("div.captcha-wrapper[data-challenge]");
        if (captcha == null || captcha.attr("data-challenge").isEmpty()) return new Form(token.attr("value"), null, 0, 0);
        try {
            return new Form(token.attr("value"), captcha.attr("data-challenge"),
                Long.parseLong(captcha.attr("data-difficulty")), Integer.parseInt(captcha.attr("data-rounds")));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Each round finds the smallest positive nonce for which the first 32 bits of SHA-256(prefix + nonce) are below the
     * difficulty, then appends it to the prefix.
     */
    public static String solve(String challenge, long difficulty, int rounds) {
        if (difficulty < MIN_DIFFICULTY || rounds < 1 || rounds > MAX_ROUNDS) {
            throw new IllegalStateException("Unexpected proof of work parameters");
        }
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
        StringBuilder prefix = new StringBuilder(challenge);
        StringBuilder answer = new StringBuilder();
        for (int round = 0; round < rounds; round++) {
            byte[] base = prefix.toString().getBytes(StandardCharsets.ISO_8859_1);
            long nonce = 1;
            while (true) {
                if (nonce > MAX_NONCE) throw new IllegalStateException("Proof of work limit exceeded");
                digest.update(base);
                byte[] hash = digest.digest(Long.toString(nonce).getBytes(StandardCharsets.ISO_8859_1));
                long head = (hash[0] & 0xffL) << 24 | (hash[1] & 0xffL) << 16 | (hash[2] & 0xffL) << 8 | (hash[3] & 0xffL);
                if (head < difficulty) break;
                nonce++;
            }
            if (round > 0) answer.append(';');
            answer.append(nonce);
            prefix.append(nonce);
        }
        return answer.toString();
    }

    public static String userInfoBody(String user, String token) {
        return "alias=" + PortalSite.encode(user) + "&__RequestVerificationToken=" + PortalSite.encode(token);
    }

    public static String body(String user, String password, String captcha, String token) {
        return "UserName=" + PortalSite.encode(user) + "&Password=" + PortalSite.encode(password) +
            "&captcha-response=" + PortalSite.encode(captcha) + "&__RequestVerificationToken=" + PortalSite.encode(token);
    }

    /** Classifies the answer to the credentials POST. Anything unfamiliar is left to the owner. */
    public static Outcome classify(int status, URI redirect, String html) {
        if (status >= 500 || status == 408 || status == 429) return Outcome.UNAVAILABLE;
        // An expired form, but also a locked account. Only a few more attempts may follow.
        if (status >= 400) return Outcome.RETURNED;
        if (status >= 300 && status < 400) {
            if (redirect == null || redirect.getPath() == null || !"https".equals(redirect.getScheme()) ||
                !"eduvulcan.pl".equals(redirect.getHost()) || redirect.getPort() != -1) return Outcome.UNKNOWN_STEP;
            String path = redirect.getPath().toLowerCase(Locale.ROOT);
            if (path.equals(RETURN_PATH) || path.equals(RETURN_PATH + "/")) return Outcome.SUCCESS;
            if (path.contains("weryfikacja")) return Outcome.VERIFICATION_REQUIRED;
            if (path.startsWith("/konto/zgody")) return Outcome.CONSENT_REQUIRED;
            if (path.contains("haslo") || path.contains("hasla")) return Outcome.PASSWORD_CHANGE_REQUIRED;
            return Outcome.UNKNOWN_STEP;
        }
        Document doc = Jsoup.parse(html);
        if (doc.selectFirst("form#formTwoFactor, form[action*=weryfikacja]") != null) return Outcome.VERIFICATION_REQUIRED;
        if (doc.selectFirst("form#formConsents, form[action*=/konto/zgody]") != null) return Outcome.CONSENT_REQUIRED;
        if (doc.selectFirst("form#formChangePassword, form[action*=zmianaHasla]") != null) return Outcome.PASSWORD_CHANGE_REQUIRED;
        if (doc.selectFirst("input[name=Password]") == null) return Outcome.UNKNOWN_STEP;
        return passwordError(doc) ? Outcome.REJECTED : Outcome.RETURNED;
    }

    /**
     * The form also comes back after a refused proof of work or an expired token. A REJECTED login is deleted, so the
     * page must show an error about the password. Its exact wording was never captured.
     */
    private static boolean passwordError(Document doc) {
        for (Element error : doc.select(".message-snackbar-error, .message-error, .field-validation-error, .validation-summary-errors")) {
            boolean hidden = error.attr("style").replace(" ", "").toLowerCase(Locale.ROOT).contains("display:none");
            if (!hidden && error.text().toLowerCase(Locale.ROOT).contains("hasł")) return true;
        }
        return false;
    }
}
