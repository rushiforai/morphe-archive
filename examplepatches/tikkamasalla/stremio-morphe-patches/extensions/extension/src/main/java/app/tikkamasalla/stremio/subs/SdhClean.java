package app.tikkamasalla.stremio.subs;

import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * What the screen gets: every shown English cue loses its sound descriptions and speaker names, from the first
 * cue on. {@link SdhLabels#cleanCueText} stays as it was (track scoring and recap reading rest on it); the
 * forms added here are for display only. Also counts what was done, for the log: never any subtitle text.
 */
public final class SdhClean {
    private SdhClean() {
    }

    /** Invisible direction marks. Stock 1.6.12 puts U+200E before every line, which hides every line start. */
    private static final Pattern INVISIBLE = Pattern.compile("[\\u200B\\u200E\\u200F\\u202A-\\u202E\\uFEFF]");
    /** A dash, italic tag or both before a line's text. */
    private static final String LEAD = "[ \\t]*(?:<i>)?[ \\t]*(?:[-\\u2013\\u2014][ \\t]*)?(?:<i>)?";

    // Brackets and colons that are speech: hidden from every remover under private-use characters.
    private static final String HIDDEN = "\uE000\uE001\uE002\uE003";
    private static final String SHOWN = "[]()";
    /** "(laughs) is what the script says": the sentence goes on about the bracket. */
    private static final Pattern SPOKEN_ABOUT = Pattern.compile("(?m)^(" + LEAD
            + ")([\\[(])([^\\[\\]()\\n]*)([\\])])(?=[ \\t]+(?:is|isn't|was|wasn't|are|were|means|meant)\\b)");
    /** "the box (the one by the door)": an aside inside a sentence starts like speech, not like a sound note. */
    private static final Pattern ASIDE = Pattern.compile("(?<=[^\\s.!?\\u2026\\-\\u2013\\u2014>:\\]\\[][ \\t]{0,3})\\("
            + "((?:the|a|an|or|and|my|your|our|his|her|their|this|that|which|who|if|but|as|except|including|not)\\b"
            + "[^()\\n]*)\\)");
    /** "I SAID: NO." is shouted speech, not a speaker called I SAID. */
    private static final Pattern SHOUTED = Pattern.compile("(?m)((?:^" + LEAD
            + "|(?<=[.!?\\u2026][ \\t])[-\\u2013\\u2014][ \\t]+)"
            + "(?:P\\.S\\.|(?:I|I'M|WE|YOU|IT|HE|SHE|THEY|THAT|THIS|HERE'S|THERE'S|WHAT)\\b[^:\\n]{0,24})):");
    private static final String NOTES = "[\\u2669\\u266A\\u266B\\u266C]";
    private static final Pattern NOTE_SIGNS = Pattern.compile(NOTES + "+");
    /** A whole line that is sung, between note signs, or a sound between spaced stars ("* cha, cha *"). */
    private static final Pattern WRAPPED_LINE = Pattern.compile("(?m)^" + LEAD + "(?:" + NOTES + "+[^\\n\\u2669\\u266A-\\u266C]*"
            + NOTES + "+|#[ \\t][^#\\n]*[ \\t]#|\\*[ \\t][^*\\n]*\\p{L}[^*\\n]*[ \\t]\\*)(?:[ \\t.!?,;:\\u2026]|</i>)*$");
    /** The same, sung across the lines of one cue. */
    private static final Pattern SUNG_CUE = Pattern.compile("^(?:\\s|<i>|[-\\u2013\\u2014])*" + NOTES + "+[^\\u2669\\u266A-\\u266C]*" + NOTES
            + "+(?:\\s|[.!?,;:\\u2026]|</i>)*$");

    private static final Pattern BRACKET = Pattern.compile("\\[[^\\[\\]]*\\]|\\([^()]*\\)");
    private static final Pattern EDGE_BEFORE = Pattern.compile("(?:\\s|<i>|[-\\u2013\\u2014\\u2669-\\u266C#])*");
    private static final Pattern EDGE_AFTER = Pattern.compile("(?:\\s|</i>|[.!?,;:\\u2026\\u2669-\\u266C#])*");
    /** *sighs*; a star touching a letter or another star is censoring ("f***"), not a note. */
    private static final Pattern STARRED = Pattern.compile("(?<![\\p{L}\\p{N}*])\\*"
            + "([^\\s*](?:[^*\\n]{0,58}[^\\s*])?)\\*(?![\\p{L}\\p{N}*])");
    private static final Pattern NAME_IN_PARENS = Pattern.compile("(?m)^(" + LEAD
            + ")\\((\\p{Lu}[\\p{L}'\\u2019.]+(?: (?:\\d{1,2}|\\p{Lu}[\\p{L}'\\u2019.]*))?)\\):?[ \\t]+"
            + "(?=[\"'\\u201C\\u266A]?\\p{Lu})");
    /** "Name:" or "Woman on phone:" at a line's start, or before a new dash turn inside the line. */
    private static final Pattern LABEL = Pattern.compile("(^" + LEAD + "|(?<=[.!?\\u2026][ \\t])[-\\u2013\\u2014][ \\t]+)"
            + "(\\p{Lu}[\\p{L}\\p{N}'\\u2019.#\\-]*(?:[ \\t]+(?:&|[\\p{L}\\p{N}'\\u2019.#\\-]+)){0,3})"
            + "(?:[ \\t]*(?:\\([^()\\n]{1,24}\\)|\\[[^\\[\\]\\n]{1,24}\\]))?:(?=[ \\t]|</i>|$)[ \\t]*");
    private static final Pattern CAPS_LINE = Pattern.compile("^" + LEAD
            + "(\\p{Lu}[\\p{Lu}'\\u2019.\\-]*\\p{Lu}(?:[ \\t]+[\\p{Lu}\\p{N}][\\p{Lu}\\p{N}'\\u2019\\-]*){0,2})"
            + "[ \\t]*(?:</i>)?$");
    private static final Pattern TAGS = Pattern.compile("</?[a-zA-Z][^>]*>");

    private static Set<String> words(String list) {
        return new HashSet<String>(Arrays.asList(list.split(" ")));
    }

    /** A word as the lists hold it: small, straight apostrophe, no full stop. */
    private static String key(String word) {
        String low = word.toLowerCase(java.util.Locale.US).replace('\u2019', '\'');
        return low.endsWith(".") ? low.substring(0, low.length() - 1) : low;
    }

    /** Words that make a label a role; these may be written small after the first word. */
    private static final Set<String> ROLES = words("man woman boy girl child kid guy lady men women kids children "
            + "narrator announcer reporter interviewer host anchor newscaster operator dispatcher caller husband wife "
            + "mother father mom dad lawyer attorney judge waiter waitress doctor nurse officer detective teacher "
            + "student crowd all both voice voices everyone everybody group driver guard captain agent sergeant "
            + "soldier cop police chief clerk attendant manager receptionist tv radio phone telephone intercom speaker "
            + "computer machine answering recording");
    /** Small words allowed between the words of a label. */
    private static final Set<String> JOINERS = words("on over in from of the and &");
    /** Words that open ordinary speech before a colon ("Listen:", "Rule one:", "Dear Mom:"). */
    private static final Set<String> NOT_A_NAME = words("i i'm i'd i'll i've you you're he she it we me him her us "
            + "them my your his our their its this that these those there here here's there's it's that's what "
            + "what's who who's where when why how which whose a an the and but or so if as at by for from in into "
            + "of on to with without about after before because than then though while until unless yes no ok okay "
            + "well now just not never always only also even still again yet too very look listen see remember note "
            + "notice warning caution danger attention answer question problem reason fact point truth idea plan "
            + "rule rules tip lesson step option update result results subject date time location place chapter "
            + "episode part act scene day week month year season number first second third last next final one two "
            + "three four five six seven eight nine ten say says said think thought know mean means want tell ask "
            + "call called let let's get got go come take make give keep stop start wait try hey hi hello dear "
            + "sorry thanks thank please yeah yep nope oh ah um uh new old good bad best worst real big "
            + "little previously tonight today tomorrow yesterday p.s ps re cc fyi correction translation definition "
            + "example exhibit item verdict sentence status mission objective target headline breaking news title "
            + "signed menu price total score level stage round name age sex height weight address motto slogan "
            + "password code bottom top meanwhile finally anyway actually basically seriously honestly guess love "
            + "trust believe help run fire police freeze move open out down enough clear surprise action cut silence "
            + "quiet later end continued do does don't can can't will won't ladies gentlemen he's she's we're "
            + "they're we'll we've we'd you'll you've you'd he'll she'll they'll they've they'd he'd she'd isn't "
            + "aren't wasn't weren't didn't doesn't haven't hasn't hadn't wouldn't couldn't shouldn't mustn't ain't");

    /**
     * The cue as it is shown: the same instance when nothing was to go, null when nothing is left to show, else
     * the speech alone (with the U+200E line marks again when it had them).
     */
    public static String clean(String raw) {
        if (raw == null) return null;
        String plain = INVISIBLE.matcher(raw).replaceAll("").replace("\r\n", "\n").replace('\r', '\n');
        String s = hide(plain);
        final String hidden = s;
        s = WRAPPED_LINE.matcher(s).replaceAll("");
        s = dropBracketLines(s);
        s = dropStarred(s);
        if (SUNG_CUE.matcher(s).matches()) return null;
        s = dropNamesInParens(s);
        if (SdhLabels.isSoundCue(s)) {
            s = SdhLabels.cleanCueText(s);
            if (s == null) return null;
        }
        s = NOTE_SIGNS.matcher(s).replaceAll("");
        s = dropStarred(dropSpeakers(s, plain.hashCode()));
        if (s.equals(hidden)) return raw;
        s = tidy(s);
        if (s == null) return null;
        for (int i = 0; i < HIDDEN.length(); i++) s = s.replace(HIDDEN.charAt(i), SHOWN.charAt(i));
        s = s.replace('\uE004', ':');
        return raw.indexOf('\u200E') < 0 ? s : "\u200E" + s.replace("\n", "\n\u200E");
    }

    private static String hide(String s) {
        Matcher about = SPOKEN_ABOUT.matcher(s);
        StringBuffer out = new StringBuffer();
        while (about.find()) {
            about.appendReplacement(out, "$1" + ("[".equals(about.group(2)) ? '\uE000' : '\uE002') + "$3"
                    + ("]".equals(about.group(4)) ? '\uE001' : '\uE003'));
        }
        about.appendTail(out);
        s = ASIDE.matcher(out).replaceAll("\uE002$1\uE003");
        return SHOUTED.matcher(s).replaceAll("$1\uE004");
    }

    /** A line, or whole lines, inside one pair of brackets, whatever the length. Sign translations stay. */
    private static String dropBracketLines(String s) {
        int from = 0;
        Matcher found = BRACKET.matcher(s);
        while (found.find(from)) {
            int lineStart = s.lastIndexOf('\n', found.start()) + 1;
            int lineEnd = s.indexOf('\n', found.end());
            if (lineEnd < 0) lineEnd = s.length();
            String inside = s.substring(found.start() + 1, found.end() - 1).trim();
            if (EDGE_BEFORE.matcher(s.substring(lineStart, found.start())).matches()
                    && EDGE_AFTER.matcher(s.substring(found.end(), lineEnd)).matches()
                    && !SdhLabels.isSignAnnotation(inside)) {
                s = s.substring(0, found.start()) + s.substring(found.end());
                from = lineStart;
                found = BRACKET.matcher(s);
            } else {
                from = found.end();
            }
        }
        return s;
    }

    private static String dropStarred(String s) {
        int from = 0;
        Matcher found = STARRED.matcher(s);
        while (found.find(from)) {
            int lineStart = s.lastIndexOf('\n', found.start()) + 1;
            int lineEnd = s.indexOf('\n', found.end());
            if (lineEnd < 0) lineEnd = s.length();
            String before = s.substring(lineStart, found.start());
            String after = s.substring(found.end(), lineEnd);
            boolean first = EDGE_BEFORE.matcher(before).matches();
            boolean last = EDGE_AFTER.matcher(after).matches();
            boolean afterSentence = before.trim().matches(".*[.!?\\u2026]");
            // "*No!*", "*Wait*", "*Smith*" are stressed speech: a note has no sentence mark and is small or a sound.
            String said = found.group(1);
            boolean note = !said.matches(".*[.!?].*")
                    && (Character.isLowerCase(said.charAt(0)) || SdhLabels.hasSoundWord(said));
            if (note && (first && (last || after.matches("[ \\t]+[\"'\\u201C]?\\p{Lu}.*"))
                    || last && afterSentence)) {
                s = s.substring(0, found.start()) + s.substring(found.end());
                from = lineStart;
                found = STARRED.matcher(s);
            } else {
                from = found.end();
            }
        }
        return s;
    }

    private static String dropNamesInParens(String s) {
        Matcher found = NAME_IN_PARENS.matcher(s);
        StringBuffer out = new StringBuffer();
        while (found.find()) {
            String first = key(found.group(2).split(" ")[0]);
            found.appendReplacement(out, Matcher.quoteReplacement(
                    NOT_A_NAME.contains(first) || isOrdinary(found.group(2)) ? found.group() : found.group(1)));
        }
        found.appendTail(out);
        return out.toString();
    }

    /** Distinct cues each label has opened in this track: speakers come back, "Note:" does not. */
    private static final Map<String, Set<Integer>> HEARD = new HashMap<String, Set<Integer>>();
    private static final int REGULAR = 3;

    private static synchronized boolean regular(String label, int cue) {
        Set<Integer> cues = HEARD.get(label);
        if (cues == null) HEARD.put(label, cues = new HashSet<Integer>());
        if (cues.size() < REGULAR) cues.add(cue);
        return cues.size() >= REGULAR;
    }

    /** One ordinary word ("Fine:"), or several and no role among them, written like a sentence, not in capitals. */
    private static boolean isOrdinary(String label) {
        if (label.equals(label.toUpperCase(java.util.Locale.US))) return false;
        for (String part : label.split("[ \\t]+")) {
            String word = key(part);
            if (ROLES.contains(word) || !SdhWords.ORDINARY.contains(word)) return false;
        }
        return true;
    }

    /** How words can begin: a letter or an opening mark, not a figure or a currency sign. */
    private static final String SPEECH_START = "[\\p{L}\"'\\u201C.\\u2026\\[(\\-\\u2013\\u2014\\u00BF\\u00A1].*";

    /** Speaker labels in normal case, and a name alone in capitals above its speech. */
    private static String dropSpeakers(String s, int cue) {
        String[] lines = s.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            // The line above has ended its sentence, so this line starts its own.
            boolean opens = i == 0 || bare(lines[i - 1]).isEmpty()
                    || bare(lines[i - 1]).matches(".*[.!?\\u2026\"'\\u201D\\u266A\\])]");
            String next = i + 1 < lines.length ? bare(lines[i + 1]) : "";
            Matcher caps = CAPS_LINE.matcher(lines[i]);
            if (opens && caps.matches() && isName(caps.group(1))
                    && next.matches("[\"'\\u201C]?\\p{Lu}.*") && !next.equals(next.toUpperCase(java.util.Locale.US))) {
                lines[i] = "";
                continue;
            }
            Matcher label = LABEL.matcher(lines[i]);
            int from = 0;
            while (label.find(from)) {
                from = label.end();
                boolean dashed = label.group(1).matches("(?s).*[-\\u2013\\u2014].*");
                if (!opens && !dashed) continue;
                boolean[] role = new boolean[1];
                String name = label.group(2);
                if (name.length() < 2 || !isLabel(name, role)) continue;
                String rest = bare(lines[i].substring(label.end()));
                // A value ("Speed: 60 mph") is not speech: such a label is no speaker, however often it comes.
                if (!rest.isEmpty() && !rest.matches(SPEECH_START)) continue;
                boolean often = regular(name, cue);
                if (!often && isOrdinary(name)) continue;
                // A label with nothing after it in the last line is all there is to it.
                boolean speech = often || (rest.isEmpty()
                        ? i + 1 >= lines.length || next.matches("[\"'\\u201C]?\\p{Lu}.*")
                        : rest.matches("[^\\p{Ll}].*"));
                if (!speech) continue;
                lines[i] = lines[i].substring(0, label.start()) + label.group(1) + lines[i].substring(label.end());
                from = Math.min(Math.max(1, label.start() + label.group(1).length()), lines[i].length());
                label = LABEL.matcher(lines[i]);
            }
        }
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < lines.length; i++) {
            if (i > 0) out.append('\n');
            out.append(lines[i]);
        }
        return out.toString();
    }

    private static String bare(String line) {
        String t = TAGS.matcher(line).replaceAll("").trim();
        return t.replaceFirst("^[-\\u2013\\u2014](?:[ \\t]+|$)", "");
    }

    private static boolean isName(String caps) {
        for (String word : caps.split("[ \\t]+")) {
            if (NOT_A_NAME.contains(key(word))) return false;
        }
        return true;
    }

    /** One to four words, each capitalised or a role word; role[0] tells whether a role word is among them. */
    private static boolean isLabel(String label, boolean[] role) {
        String[] parts = label.split("[ \\t]+");
        for (int i = 0; i < parts.length; i++) {
            String low = key(parts[i]);
            boolean capital = Character.isUpperCase(parts[i].charAt(0));
            if (ROLES.contains(low)) {
                if (i == 0 && !capital) return false;
                role[0] = true;
            } else if (i == 0 && "the".equals(low) && parts.length > 1
                    && ROLES.contains(key(parts[1]))) {
                continue;
            } else if (i > 0 && i + 1 < parts.length && JOINERS.contains(low)) {
                continue;
            } else if (role[0] && low.matches("#?\\d{1,2}")) {
                continue;
            } else if (!capital || NOT_A_NAME.contains(low)) {
                return false;
            }
        }
        return true;
    }

    /** Lines that lost everything go, and so does the dash of a turn that is now alone. Null: nothing left. */
    private static String tidy(String s) {
        List<String> kept = new ArrayList<String>();
        for (String line : s.split("\n")) {
            String t = SdhLabels.tidyItalicsAndSpaces(line);
            String text = TAGS.matcher(t).replaceAll("");
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (Character.isLetterOrDigit(c) || c == '?' || c == '\u2026' || text.contains("...")
                        || c >= '\uE000' && c <= '\uE004') {
                    kept.add(t);
                    break;
                }
            }
        }
        if (kept.isEmpty()) return null;
        if (kept.size() == 1 && !kept.get(0).matches(".+[ \\t][-\\u2013\\u2014][ \\t].*")) {
            return kept.get(0).replaceFirst(
                    "^((?:<i>)?)[-\\u2013\\u2014](?:[ \\t]+|(?=[\\p{L}\"'\\u201C\\[(]))", "$1");
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < kept.size(); i++) {
            if (i > 0) out.append('\n');
            out.append(kept.get(i));
        }
        return out.toString();
    }

    // ---- what was done, for the log -------------------------------------------------------

    private static final String TAG = "SdhAvoid";
    private static final long SUMMARY_MS = 5 * 60 * 1000L;
    /** Tests collect the lines here; null: logcat. */
    static List<String> sink;
    private static String track;
    private static String vid = "";
    private static int cues, cleaned, dropped;
    private static boolean unsaid;
    private static long saidAt;
    private static Set<String> onScreen = new HashSet<String>();

    /** Cleaning is on for this track; says so once. A different track ends the one before. */
    static synchronized void begin(String name, String videoId) {
        String id = videoId == null ? "" : videoId;
        if (name.equals(track) && (id.isEmpty() || vid.isEmpty() || vid.equals(id))) {
            if (vid.isEmpty()) vid = id;
            return;
        }
        end();
        track = name;
        vid = id;
        say("sdh clean on vid=" + vid + " track=" + track + " why=always");
    }

    /** One setCues call: the texts that came and what became of each (null: dropped). */
    static synchronized void frame(String[] in, String[] out, long nowMs) {
        Set<String> now = new HashSet<String>();
        for (int i = 0; i < in.length; i++) {
            if (in[i] == null) continue;
            now.add(in[i]);
            if (onScreen.contains(in[i])) continue;
            cues++;
            if (out[i] == null) dropped++;
            else if (!out[i].equals(in[i])) cleaned++;
            unsaid = true;
        }
        onScreen = now;
        if (saidAt == 0L) saidAt = nowMs;
        if (nowMs - saidAt >= SUMMARY_MS) {
            saidAt = nowMs;
            flush();
        }
    }

    /** Nothing on screen: a cue that comes again after this is a new one. */
    static synchronized void gap() {
        onScreen = new HashSet<String>();
    }

    /** Playback stopped: the counts so far, when they changed. */
    static synchronized void flush() {
        if (track == null || !unsaid) return;
        unsaid = false;
        say("sdh clean vid=" + vid + " cues=" + cues + " cleaned=" + cleaned + " dropped=" + dropped);
    }

    /** The track is left. */
    static synchronized void end() {
        flush();
        track = null;
        cues = 0;
        cleaned = 0;
        dropped = 0;
        saidAt = 0L;
        onScreen = new HashSet<String>();
        HEARD.clear();
    }

    private static void say(String line) {
        if (sink != null) sink.add(line);
        else Log.i(TAG, line);
    }
}
