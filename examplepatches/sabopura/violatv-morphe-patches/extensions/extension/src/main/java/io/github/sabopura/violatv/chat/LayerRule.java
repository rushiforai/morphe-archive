package io.github.sabopura.violatv.chat;

import java.text.BreakIterator;
import java.text.Normalizer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.emotes.Emotes;

/**
 * chat.layers' rule: whether a live message is a cheer (a burst of feeling the strip can count) or talk (a row to
 * read), from what the message says and who sent it, one message at a time, with no model and no memory beyond the
 * last [WAVE_MS]. Measured on recorded fast chats (D1), it takes 30 to 45% of the messages, and of 23 it took that
 * were read by eye, one leaned to talk. Talk, always: the streamer, moderators, VIPs and staff (of this channel, or
 * of the one sharing its chat); replies; a mention or an @; a first message; Bits; a link; a question mark; a message
 * the chat filters highlight or that names the viewer. A cheer: emotes and nothing else (or only punctuation);
 * laughter or a stock reaction of up to [SHORT] characters once the emotes are out; or the same words, of up to
 * [WAVE_LONGEST] characters, as [WAVE_PEOPLE] other people in the last [WAVE_MS] (a wave). A short answer (yes, no,
 * ok, a number) is not a stock reaction: it stays talk until it is a wave.
 */
final class LayerRule {
    static final long WAVE_MS = 10_000;
    static final int WAVE_PEOPLE = 3;
    /** How many recent messages a wave is looked for among: a fast chat brings about 120 in 10 seconds. */
    static final int WAVE_KEPT = 500;
    /** The longest words a wave is looked for: a longer message is talk, however many send it. */
    static final int WAVE_LONGEST = 40;
    /** The longest a reaction is, once the emotes are out. */
    static final int SHORT = 12;
    /** The most characters of a cheer's words the strip shows. */
    static final int LABEL = 12;

    /** Laughter, once plain: NFKC makes Korean's ㅋ and ㅎ the jamo ᄏ and ᄒ, so both are here. */
    static final Pattern LAUGH = Pattern.compile("^(?:w{2,}|草+|笑+|w*草w*|(?:ha){2,}h?|(?:he){2,}|(?:ja){2,}j?|(?:ka){2,}|k{3,}"
            + "|[ㅋᄏ]{2,}|[ㅎᄒ]{2,}|x+d+|lo+l+|lmf?a+o+|rofl|kek+w?|哈{2,}|8{3,}|w+草)$");
    static final Set<String> REACTIONS = new HashSet<>(Arrays.asList("gg", "ggs", "ggwp", "w", "ww", "l", "ll", "pog", "poggers",
            "pogchamp", "lul", "lol", "omg", "wow", "nice", "nt", "f", "o7", "?", "??", "!!", "lets go", "letsgo", "lfg", "ez", "clip",
            "clip it", "clipit", "nooo", "noo", "gg ez", "wtf", "bruh", "rip", "hype", "yay", "えぐ", "うま",
            "すご", "すごい", "きた", "キタ", "きたー", "おお", "おおお", "うおお", "ナイス", "ないす", "かわいい", "かわ", "えっ",
            "ああ", "やば", "やばい", "おつ", "乙", "88", "gg!", "nice!", "omegalul", "kekw", "monkas", "pepega",
            "sadge", "copium", "aware", "icant", "lmao", "lmfao", "gigachad"));
    static final Set<String> ROLES = new HashSet<>(Arrays.asList("broadcaster", "moderator", "vip", "staff", "admin", "global_mod"));
    private static final Pattern LINK = Pattern.compile("https?://|www\\.|\\.com\\b|\\.tv\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern REPEAT = Pattern.compile("(.)\\1{2,}");
    /** A run of one character, but of a digit: 1 and 11, or 10 and 100, are different answers. */
    private static final Pattern RUN = Pattern.compile("(\\P{Nd})\\1+");
    private static final Pattern LONG_RUN = Pattern.compile("(.)\\1{3,}");
    /** The character Chatterino and others add to send the same message twice; it says nothing. */
    static final String TAG_SPACE = "\uDB40\uDC00";

    /** What the strip shows for a cheer: its key (cheers of one key count together), its label, and its image's address or null. */
    static final class Cheer {
        final String key;
        final String label;
        final String image;

        Cheer(String key, String label, String image) {
            this.key = key;
            this.label = label;
            this.image = image;
        }
    }

    /** One message, as the rule reads it. */
    static final class Message {
        /** Its tags (IRC's), its sender's user name (plain) and its tokens as Twitch prints them. */
        final Map<?, ?> tags;
        final String user;
        final List<?> tokens;

        Message(Map<?, ?> tags, String user, List<?> tokens) {
            this.tags = tags;
            this.user = user;
            this.tokens = tokens;
        }
    }

    /** The recent words of each message, for the waves: when, by whom, and what. */
    private final ArrayDeque<Object[]> recent = new ArrayDeque<>();

    /**
     * A cheer, or null when [message] at [now] is talk. Its words join the recent ones (for the waves) unless who sent
     * it or what it holds (a mention, a link, a question…) made it talk first.
     */
    Cheer cheer(Message message, long now) {
        if (alwaysTalk(message)) return null;
        // The message's words, and its emotes: Twitch's (as tokens) and the other services' (as words of the text).
        StringBuilder words = new StringBuilder();
        List<String> emotes = new ArrayList<>();
        Map<String, String> images = new HashMap<>();
        for (Object token : message.tokens) {
            String printed = String.valueOf(token);
            String twitch = ChatText.emoteId(printed);
            if (twitch != null) {
                String name = ChatText.part(printed);
                emotes.add(name);
                images.put(name, String.format(Locale.ROOT, TWITCH_EMOTE, twitch));
                continue;
            }
            // A mention, a cheer of Bits, a link, a GIF or a token of a kind not known here: talk.
            String text = printed.startsWith("TextToken(") ? ChatText.part(printed) : null;
            if (text == null) return null;
            for (String word : Settings.SPACES.split(Settings.trim(text.replace(TAG_SPACE, "")))) {
                if (word.isEmpty()) continue;
                String url = Emotes.urlOf(word);
                if (url != null) {
                    emotes.add(word);
                    images.put(word, url);
                } else {
                    words.append(word).append(' ');
                }
            }
        }
        String rest = words.toString().trim();
        String plain = plain(rest);
        if (plain.contains("?") && !(emotes.isEmpty() && plain.matches("\\?{1,3}"))) return null;
        if (LINK.matcher(plain).find()) return null;
        String emote = mostOf(emotes);
        boolean emotesOnly = !emotes.isEmpty() && (plain.isEmpty() || punctuation(plain));
        if (plain.isEmpty() && emotes.isEmpty()) return null;
        if (emotesOnly) return new Cheer("emote:" + emote, emote, images.get(emote));
        String key = keyOf(plain);
        if (punctuation(plain)) return new Cheer(key, label(plain), null);
        // Only words join the waves: emotes alone and punctuation are cheers anyway, and would push the words out.
        int others = plain.codePointCount(0, plain.length()) <= WAVE_LONGEST ? wave(key, message.user, now) : 0;
        String squeezed = REPEAT.matcher(plain).replaceAll("$1$1");
        if (plain.length() <= SHORT && (LAUGH.matcher(plain.replace(" ", "")).matches() || REACTIONS.contains(plain) || REACTIONS.contains(squeezed))) {
            return new Cheer(key, label(rest), null);
        }
        if (others >= WAVE_PEOPLE) return new Cheer(key, label(rest), null);
        return null;
    }

    /** Whether [message] is talk whatever it says: by its sender's role, or as a reply, a first message, Bits, a highlight or a mention. */
    static boolean alwaysTalk(Message message) {
        Map<?, ?> tags = message.tags;
        if (tags == null || message.tokens == null) return true;
        // A shared chat's message from the other channel has its roles there as its source's badges.
        for (String of : new String[] {"badges", "source-badges"}) {
            String badges = tag(tags, of);
            if (badges == null) continue;
            for (String badge : badges.split(",")) {
                if (ROLES.contains(badge.split("/")[0])) return true;
            }
        }
        if ("1".equals(tag(tags, "mod")) || tag(tags, "reply-parent-msg-id") != null || "1".equals(tag(tags, "first-msg"))
                || tag(tags, "bits") != null) {
            return true;
        }
        String text = ChatText.of(message.tokens);
        if (text.contains("@") || text.contains("＠")) return true;
        String me = Mentions.login;
        if (me != null && me.equals(message.user)) return true;
        if (Mentions.mentions(message.user, message.tokens)) return true;
        String name = tag(tags, "display-name");
        return ChatVerdicts.HIGHLIGHT.equals(ChatVerdicts.of(message.user, name, ChatText.matched(message.tokens)));
    }

    /** The other people who sent [key] in the [WAVE_MS] before [now]; [key] from [user] joins them. */
    private int wave(String key, String user, long now) {
        while (!recent.isEmpty() && (now - (long) recent.peekFirst()[0] > WAVE_MS || recent.size() >= WAVE_KEPT)) recent.pollFirst();
        Set<String> people = new HashSet<>();
        for (Iterator<Object[]> it = recent.iterator(); it.hasNext(); ) {
            Object[] seen = it.next();
            if (key.equals(seen[2]) && seen[1] != null && !seen[1].equals(user)) people.add((String) seen[1]);
        }
        recent.addLast(new Object[] {now, user, key});
        return people.size();
    }

    /** Forgets the recent words (another channel). */
    void forget() {
        recent.clear();
    }

    static final String TWITCH_EMOTE = "https://static-cdn.jtvnw.net/emoticons/v2/%s/default/dark/2.0";

    /**
     * Whether [text] holds no letter or digit (punctuation, symbols, emoji), read a character at a time: Android's
     * regular expressions refuse UNICODE_CHARACTER_CLASS, and without it a word character is ASCII only on the JVM.
     */
    static boolean punctuation(String text) {
        for (int i = 0; i < text.length(); i = text.offsetByCodePoints(i, 1)) {
            if (Character.isLetterOrDigit(text.codePointAt(i))) return false;
        }
        return !text.isEmpty();
    }

    /** The emote named most often in [emotes] (the first of a tie), or null for none. */
    static String mostOf(List<String> emotes) {
        Map<String, Integer> counts = new HashMap<>();
        String most = null;
        for (String emote : emotes) {
            int count = counts.merge(emote, 1, Integer::sum);
            if (most == null || count > counts.get(most)) most = emote;
        }
        return most;
    }

    /**
     * Which cheers count together: laughter as one of a few kinds; other words with each run of a character (not of a
     * digit) made one and a long ending (ー, 〜) left off, so "しょこーー" and "しょこ", or "noooo" and "no", are the
     * same words, and "1" and "11" are not.
     */
    static String keyOf(String plain) {
        String squeezed = REPEAT.matcher(plain).replaceAll("$1$1");
        String bare = squeezed.replace(" ", "");
        if (LAUGH.matcher(plain.replace(" ", "")).matches() || LAUGH.matcher(bare).matches()) {
            if (bare.matches("[w草笑]+")) return "laugh:w";
            if (bare.contains("ㅋ") || bare.contains("ᄏ")) return "laugh:ㅋ";
            if (bare.contains("8")) return "laugh:8";
            return "laugh:lol";
        }
        String one = RUN.matcher(plain).replaceAll("$1");
        int end = one.length();
        while (end > 0 && "ー〜~".indexOf(one.charAt(end - 1)) >= 0) end--;
        return "text:" + (end == 0 ? plain : one.substring(0, end));
    }

    /**
     * A cheer's words as the strip shows them: runs of a letter at most three long, at most [LABEL] characters as one
     * sees them (an emoji of several code points is one, and is never cut in two).
     */
    static String label(String words) {
        String shown = LONG_RUN.matcher(words.trim()).replaceAll("$1$1$1");
        BreakIterator characters = BreakIterator.getCharacterInstance(Locale.ROOT);
        characters.setText(shown);
        // Where the first LABEL - 1 characters end; when there are no more than LABEL, all of it shows.
        int end = 0;
        for (int seen = 0; seen <= LABEL; seen++) {
            int next = characters.next();
            if (next == BreakIterator.DONE) return shown;
            if (seen == LABEL - 2) end = next;
        }
        return shown.substring(0, end) + "…";
    }

    /** [text] as matched: NFKC (full-width letters as plain ones, ？ as ?) and lower case. */
    static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).trim();
    }

    /** A tag's value, or null when it is missing or empty. */
    static String tag(Map<?, ?> tags, String name) {
        Object value = tags.get(name);
        return value == null || String.valueOf(value).isEmpty() ? null : String.valueOf(value);
    }
}
