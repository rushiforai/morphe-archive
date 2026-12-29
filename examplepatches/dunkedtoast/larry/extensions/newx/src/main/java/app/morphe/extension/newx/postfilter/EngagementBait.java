package app.morphe.extension.newx.postfilter;

import java.util.regex.Pattern;

/**
 * Detects posts written to farm engagement. An explicit trade ("like and RT to win", "comment X and
 * I'll DM you") is enough on its own. Softer hooks and the "one short sentence per paragraph" layout
 * are common in normal posts too, so two of those have to occur together.
 */
final class EngagementBait {
    private static final int MAX_LENGTH = 4000;
    private static final int MIN_PARAGRAPHS = 5;
    private static final int MIN_STRUCTURE_LENGTH = 150;
    private static final int SHORT_PARAGRAPH = 90;

    private static final Pattern[] TRADES = {
            pattern("\\b(like|rt|retweet|repost|follow)\\s*(\\+|&|and|,)\\s*(like|rt|retweet|repost|follow|comment|reply)\\b"
                    + ".{0,60}\\b(to (win|enter|get)|for a chance|giveaway|i'?ll (send|dm|follow))"),
            pattern("\\b(comment|reply|type|drop)\\b.{0,40}\\b(and|&) i'?ll (send|dm|share|follow)\\b"),
            pattern("\\b(rt|retweet|repost|like) (this )?if you\\b"),
            pattern("\\b(follow (for|4) follow|f4f|follow ?back guaranteed|i follow back)\\b"),
            pattern("\\bmust be following\\b.{0,40}\\b(dm|send)\\b"),
            pattern("\\bi'?ll pay\\b.{0,30}\\bin (the )?dms?\\b"),
            pattern("\\bgiving away\\b.{0,60}\\b\\d+ (lucky |random )?(winners|followers|people)\\b"),
    };

    /** A giveaway is bait once it also asks for an entry step; the steps are usually on their own lines. */
    private static final Pattern GIVEAWAY = pattern("\\b(giveaway|giving away|\\d+ (lucky |random )?winners)\\b");
    private static final Pattern ENTRY_STEP = pattern(
            "\\bto enter\\b"
                    + "|\\b(like|rt|retweet|repost|follow)\\W{1,12}(and\\W+)?(like|rt|retweet|repost|follow)\\b"
                    + "|\\b(must be|make sure (you are|you're)) following\\b"
                    + "|\\btag \\d+ (friends?|people)\\b");

    private static final Pattern[] HOOKS = {
            pattern("\\b(no ?one|nobody) is talking about\\b"),
            pattern("\\b(bookmark|save) this( (post|thread|now|before|for later)|[.!]|$)"),
            pattern("\\b(tag|send this to) (a friend|someone)\\b"),
            pattern("\\bagree or disagree\\b"),
            pattern("\\bdrop (your|a|an) .{1,40}\\b(below|in the (comments|replies))\\b"),
            pattern("\\b(let that sink in|read that again)\\b"),
            pattern("\\bfollow me for more\\b"),
            pattern("\\b(steal|copy) (this|my) (prompt|playbook|framework|template)s?\\b"),
            pattern("\\b\\d+ (ai )?(tools|websites|prompts|lessons|habits|rules)\\b.{0,60}\\b(you|your|will|that)\\b"),
    };

    private EngagementBait() {
    }

    static boolean matches(String text) {
        if (text == null || text.isEmpty()) return false;
        String sample = text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) : text;
        sample = sample.replace('\u2019', '\'');
        for (Pattern trade : TRADES) {
            if (trade.matcher(sample).find()) return true;
        }
        if (GIVEAWAY.matcher(sample).find() && ENTRY_STEP.matcher(sample).find()) return true;
        int signals = hasOneLineParagraphLayout(sample) ? 1 : 0;
        for (Pattern hook : HOOKS) {
            if (hook.matcher(sample).find() && ++signals >= 2) return true;
        }
        return false;
    }

    /** Many short single-line paragraphs separated by blank lines. Lists have no blank lines. */
    static boolean hasOneLineParagraphLayout(String text) {
        String trimmed = text.trim();
        if (trimmed.length() < MIN_STRUCTURE_LENGTH) return false;
        String[] paragraphs = trimmed.split("\\n[ \\t]*\\n\\s*");
        if (paragraphs.length < MIN_PARAGRAPHS) return false;
        int shortOnes = 0;
        for (String paragraph : paragraphs) {
            if (paragraph.length() <= SHORT_PARAGRAPH && paragraph.indexOf('\n') < 0) shortOnes++;
        }
        return shortOnes * 5 >= paragraphs.length * 4;
    }

    private static Pattern pattern(String regex) {
        return Pattern.compile(regex, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    }
}
