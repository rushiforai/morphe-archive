package app.template.extension.aquamail;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Whether the text of a message says that something is attached. Whole words only; nothing is kept. */
final class AttachmentWords {
    private AttachmentWords() {
    }

    /** Longer texts are only read this far. */
    static final int MAX_LENGTH = 20000;

    private static final String SPACE = "[\\s\\u00A0]+";

    private static final Pattern WORDS = Pattern.compile("(?<![\\p{L}\\p{N}_])(?:"
            // English
            + "attach(?:ed|ing|ments?)?"
            // Danish, Norwegian
            + "|vedhæft(?:er|et|ede|ning|ningen|ninger|ningerne)?|vedl[aæ]g(?:t|te|ger)|bilag(?:et|ene)?"
            + "|vedlegg(?:et|ene|er)?"
            // Swedish
            + "|bifoga(?:r|d|t|de)?|bilag(?:a|an|or|orna)"
            // German: "Anlage" alone is also a plant or a facility
            + "|anhang|anhänge|anhängen|angehängt(?:e|en|er|es)?|beigefügt(?:e|en|er|es)?|anbei"
            + "|(?:in" + SPACE + "der|als)" + SPACE + "anlage"
            // French
            + "|ci-joint(?:e|s|es)?|pi[eè]ces?" + SPACE + "jointes?"
            // Spanish
            + "|adjunt(?:o|a|os|as|amos|ado|ados)"
            // Dutch
            + "|bijlagen?|bijgevoegde?|bijgaande?"
            + ")(?![\\p{L}\\p{N}_])", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    /** Whether the user's own part of {@code text} mentions an attachment. {@code signature} may be null. */
    static boolean mentioned(CharSequence text, String signature) {
        if (text == null) return false;
        CharSequence start = text.length() > MAX_LENGTH ? text.subSequence(0, MAX_LENGTH) : text;
        return WORDS.matcher(ownWords(withoutSignature(start.toString(), signature))).find();
    }

    /** {@code text} without the quoted lines of a plain text reply, web addresses and mail addresses. */
    private static String ownWords(String text) {
        StringBuilder own = new StringBuilder(text.length());
        for (String line : text.split("\n")) {
            if (line.trim().startsWith(">")) continue;
            for (String word : line.split(SPACE)) {
                if (!word.contains("://") && word.indexOf('@') < 0) own.append(word).append(' ');
            }
            own.append('\n');
        }
        return own.toString();
    }

    /** {@code text} without the last place that holds the signature, whatever its line breaks look like. */
    static String withoutSignature(String text, String signature) {
        if (signature == null || signature.trim().isEmpty()) return text;
        StringBuilder regex = new StringBuilder();
        for (String word : signature.trim().split(SPACE)) {
            if (word.isEmpty()) continue;
            if (regex.length() > 0) regex.append(SPACE);
            regex.append(Pattern.quote(word));
        }
        if (regex.length() == 0) return text;
        Matcher found = Pattern.compile(regex.toString()).matcher(text);
        int from = -1, to = -1;
        while (found.find()) {
            from = found.start();
            to = found.end();
        }
        return from < 0 ? text : text.substring(0, from) + "\n" + text.substring(to);
    }
}
