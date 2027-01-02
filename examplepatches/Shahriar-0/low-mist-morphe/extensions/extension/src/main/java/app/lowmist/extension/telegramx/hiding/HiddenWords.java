package app.lowmist.extension.telegramx.hiding;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.lowmist.extension.telegramx.settings.Settings;

/**
 * Words and phrases that hide a message. The user writes one in each line.
 */
public final class HiddenWords {

    private static volatile List<String> words = parse(Settings.HIDDEN_WORDS.get());

    private HiddenWords() {
    }

    public static void set(String text) {
        List<String> parsed = parse(text);
        StringBuilder lines = new StringBuilder();
        for (String word : parsed) {
            if (lines.length() > 0) lines.append('\n');
            lines.append(word);
        }
        Settings.HIDDEN_WORDS.save(lines.toString());
        words = parsed;
        HideMessagesPatch.refresh();
    }

    static List<String> parse(String text) {
        List<String> parsed = new ArrayList<>();
        for (String line : text.split("\n")) {
            String word = line.trim().toLowerCase(Locale.ROOT);
            if (!word.isEmpty() && !parsed.contains(word)) parsed.add(word);
        }
        return parsed;
    }

    static boolean hasWords() {
        return !words.isEmpty();
    }

    static boolean isHidden(TdApi.MessageContent content) {
        List<String> currentWords = words;
        if (currentWords.isEmpty()) return false;

        String text = getText(content);
        return text != null && containsWord(text, currentWords);
    }

    static boolean containsWord(String text, List<String> words) {
        String lowerCase = text.toLowerCase(Locale.ROOT);
        for (String word : words) {
            int start = lowerCase.indexOf(word);
            while (start >= 0) {
                if (isWhole(lowerCase, start, start + word.length())) return true;
                start = lowerCase.indexOf(word, start + 1);
            }
        }
        return false;
    }

    /**
     * "ad" must not hide "head". There is no end of a word next to a symbol, so "#ad" and "$$$" work too.
     */
    private static boolean isWhole(String text, int start, int end) {
        return !(start > 0 && isWordPart(text, start - 1) && isWordPart(text, start))
                && !(end < text.length() && isWordPart(text, end - 1) && isWordPart(text, end));
    }

    private static boolean isWordPart(String text, int index) {
        char character = text.charAt(index);
        return Character.isLetterOrDigit(character) || Character.isSurrogate(character) && Character.isLetter(
                Character.isLowSurrogate(character) ? text.codePointBefore(index + 1) : text.codePointAt(index));
    }

    @Nullable
    static String getText(TdApi.MessageContent content) {
        TdApi.FormattedText text;
        if (content instanceof TdApi.MessageText message) {
            text = message.text;
        } else if (content instanceof TdApi.MessagePhoto message) {
            text = message.caption;
        } else if (content instanceof TdApi.MessageVideo message) {
            text = message.caption;
        } else if (content instanceof TdApi.MessageAnimation message) {
            text = message.caption;
        } else if (content instanceof TdApi.MessageAudio message) {
            text = message.caption;
        } else if (content instanceof TdApi.MessageDocument message) {
            text = message.caption;
        } else if (content instanceof TdApi.MessageVoiceNote message) {
            text = message.caption;
        } else if (content instanceof TdApi.MessagePaidMedia message) {
            text = message.caption;
        } else if (content instanceof TdApi.MessagePoll message) {
            text = message.poll.question;
        } else {
            return null;
        }
        return text == null ? null : text.text;
    }
}
