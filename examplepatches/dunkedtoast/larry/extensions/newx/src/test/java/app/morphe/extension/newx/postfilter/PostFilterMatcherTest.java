package app.morphe.extension.newx.postfilter;

import static org.junit.Assert.*;

import org.junit.Test;

import java.util.List;

public final class PostFilterMatcherTest {
    private static PostFilterRuleStore.Snapshot rule(String phrase, boolean content, boolean usernames) {
        return PostFilterRuleStore.snapshotOf(List.of(new PostFilterRule("id", phrase, content, usernames, true)));
    }

    private static String match(String text, PostFilterRuleStore.Snapshot rules) {
        return PostFilterMatcher.findMatchReason(text, "some_user42", rules);
    }

    @Test public void literalRulesStillWork() {
        assertNotNull(match("Buy NOW please", rule("buy now", true, false)));
        assertNull(match("Buy it", rule("buy now", true, false)));
    }

    @Test public void regexMatchesContentAndUsernamesSeparately() {
        assertEquals("REGEX_MAIN_TEXT", match("Win $500 today", rule("/\\$\\d+/", true, false)));
        assertNull(match("Win money", rule("/\\$\\d+/", true, false)));
        assertEquals("REGEX_USERNAME", match("hi", rule("/user\\d+$/", false, true)));
        assertNull(match("user42", rule("/^nope/", false, true)));
    }

    @Test public void regexKeepsCaseOfCharacterClasses() {
        assertNull(match("   ", rule("/\\S/", true, false)));
        assertNotNull(match("CRYPTO", rule("/crypto/", true, false)));
    }

    @Test public void invalidRegexIsReportedAndNeverMatches() {
        assertTrue(new PostFilterRule("id", "/(/", true, false, true).hasInvalidRegex());
        assertFalse(rule("/(/", true, false).hasEnabledRules());
        assertFalse(new PostFilterRule("id", "//", true, false, true).isRegex());
    }

    @Test public void baitVariantIsCachedAndKeepsRules() {
        PostFilterRuleStore.Snapshot rules = rule("spoiler", true, false);
        assertSame(rules.withEngagementBait(), rules.withEngagementBait());
        assertNotNull(match("a spoiler", rules.withEngagementBait()));
        assertEquals("ENGAGEMENT_BAIT", match("RT if you agree", rules.withEngagementBait()));
        assertNull(match("RT if you agree", rules));
    }

    @Test public void hidesBait() {
        for (String text : List.of(
                "Giving away a PS5! Like and RT to win",
                "Comment \"AI\" and I\u2019ll DM you the full guide",
                "Repost this if you love your mom",
                "F4F let's grow together",
                "Nobody is talking about this.\n\nBookmark this before it's gone",
                "I was broke at 25.\n\nI had no job.\n\nThen I found one habit.\n\nIt changed everything I knew.\n\n"
                        + "Now I make more in a day than I did in a year.\n\nLet that sink in."
        )) assertTrue(text, EngagementBait.matches(text));
    }

    /** Layouts seen in real giveaway posts. */
    @Test public void hidesMultiLineGiveaways() {
        for (String text : List.of(
                "$100 GIVEAWAY\n\nWe're giving back $100 to one winner!\n\nTo enter:\n\n\u2705 Follow\n\n\u2764\uFE0F Like & RT this post",
                "ANY PC UP TO $2500 GIVEAWAY\n\nFollow @someone\nLike & Retweet\nTag 2 Friends",
                "$20 giveaway to 5 followers!\n\ndrop a \u2764\uFE0F + reply\n\n*must be following to win",
                "We're giving away $100 USDT to 10 lucky winners!",
                "I\u2019m giving away a total of $10,000 to celebrate!\n\nRT+LIKE",
                "Make a request between $100 - $4890\n\nI'll pay a few in dm\n\nMake sure you are following me"
        )) assertTrue(text, EngagementBait.matches(text));
    }

    @Test public void keepsPostsThatOnlyMentionGiveawaysOrWinning() {
        for (String text : List.of(
                "To enter the final they need to win on Sunday",
                "I won a giveaway for the first time in my life",
                "Giving away my old desk, pick up in Pune",
                "Are giveaways even legal without published rules?",
                "I like retweet buttons more than quote buttons",
                "when the artist open comms but u gotta dm for the prices"
        )) assertFalse(text, EngagementBait.matches(text));
    }

    @Test public void keepsNormalPosts() {
        for (String text : List.of(
                "I like and follow this artist, go see them live",
                "Bookmark this thread, it's a great explanation of B-trees",
                "Reply to the email and I'll be there at 5",
                "Shipping list:\n- eggs\n- milk\n- bread\n- butter\n- a very long list item to pad this out for the length check, "
                        + "which should not count as a bait layout at all",
                "We released 2.0 today.\n\nIt is faster.\n\nIt uses less memory.\n\nIt fixes 40 bugs.\n\n"
                        + "Thanks to everyone who sent reports and patches over the last year.",
                "Nobody is talking about the budget vote and it happens tomorrow"
        )) assertFalse(text, EngagementBait.matches(text));
        assertFalse(EngagementBait.matches(null));
    }
}
