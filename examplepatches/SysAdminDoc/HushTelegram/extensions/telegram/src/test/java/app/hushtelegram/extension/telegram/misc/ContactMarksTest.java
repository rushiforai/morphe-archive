/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

/** What counts as a phone number, a username or a link to someone, and what only looks like one (#130). */
public class ContactMarksTest {
    private static List<String> found(String text) {
        List<String> parts = new ArrayList<>();
        for (int[] range : ContactMarks.find(text)) parts.add(text.substring(range[0], range[1]));
        return parts;
    }

    private static void finds(String text, String... parts) {
        assertEquals(text, Arrays.asList(parts), found(text));
    }

    private static void passes(String... texts) {
        for (String text : texts) assertEquals(text, Collections.<String>emptyList(), found(text));
    }

    @Test public void phoneNumbersInTheFormatsPeopleWriteThem() {
        finds("Call +1 (555) 010-0123 today", "+1 (555) 010-0123");
        finds("(555) 010-0123", "(555) 010-0123");
        finds("555-0100, ask for Sam", "555-0100");
        finds("555.010.0123", "555.010.0123");
        finds("It's 5550100123.", "5550100123");
        finds("UK 020 7946 0958 or +44 20 7946 0958", "020 7946 0958", "+44 20 7946 0958");
        finds("+33 1 99 00 12 34", "+33 1 99 00 12 34");
        finds("06 12 34 56 78", "06 12 34 56 78");
        finds("8 (900) 555-01-23", "8 (900) 555-01-23");
        finds("+(44) 20 7946 0958", "+(44) 20 7946 0958");
        finds("tel:5550100", "5550100");
        finds("https://wa.me/15550100123", "15550100123");
        // The date before it stays, and one number after another goes whole.
        finds("Since 12.21.2026: 555-010-0123", "555-010-0123");
    }

    @Test public void digitsOfOtherScriptsAreANumberToo() {
        char zero = 0x0660;
        StringBuilder number = new StringBuilder("+");
        for (int digit : new int[] {9, 6, 6, 5, 0, 5, 5, 5, 0, 1, 2, 3}) number.append((char) (zero + digit));
        finds("x " + number, number.toString());
    }

    @Test public void theNumberKeepsOnlyItsOwnPunctuation() {
        finds("(call 555-010-0123)", "555-010-0123");
        finds("555-010-0123, then 555-010-0145", "555-010-0123", "555-010-0145");
    }

    @Test public void datesTimesAmountsAndAddressesAreNotPhoneNumbers() {
        passes("12.21.2026", "2026-12-21", "2026-12-21 10:30", "21.12.2026 10:30", "20261221", "10:30:15", "1 500 000", "12.500.000 views",
                "$5551234", "192.168.1.100", "3.14159265", "1,234,567", "Order #5550100", "555010", "https://example.com/5550100");
    }

    @Test public void digitsInsideAWordAreNotAPhoneNumber() {
        passes("a5550100123", "build_5550100123", "5550100x", "sha1f5550100123");
    }

    @Test public void usernamesAreFoundAndEmailAddressesAreNot() {
        finds("Ask @alice_b or (@Bob99).", "@alice_b", "@Bob99");
        finds("@alice", "@alice");
        passes("me@example.com", "first.last@example.com", "a-b@example.com", "a+b@example.com", "@ home", "@1st", "@ab");
    }

    @Test public void linksToAPersonGroupOrChannelAreFoundWhole() {
        finds("See https://t.me/alice/12?single, ok", "https://t.me/alice/12?single");
        finds("t.me/alice", "t.me/alice");
        finds("T.ME/Alice", "T.ME/Alice");
        finds("(http://telegram.me/alice)", "http://telegram.me/alice");
        finds("alice.t.me", "alice.t.me");
        finds("https://www.t.me/alice", "https://www.t.me/alice");
        finds("tg://resolve?domain=alice", "tg://resolve?domain=alice");
        // Invites and private chats have no name in the link, and still open the group.
        finds("t.me/+AbCdEf_123", "t.me/+AbCdEf_123");
        finds("t.me/joinchat/AbCdEf", "t.me/joinchat/AbCdEf");
        finds("t.me/c/1234567/89", "t.me/c/1234567/89");
        finds("t.me/addlist/AbCdEf", "t.me/addlist/AbCdEf");
        finds("t.me/+15550100123", "t.me/+15550100123");
    }

    @Test public void linksToSomethingElseStay() {
        passes("t.me", "t.me/", "t.me/addstickers/Cats", "t.me/share/url?url=x", "t.me/proxy?server=x", "t.me/iv?url=x", "pit.me/alice", "t.media/alice",
                "mail@t.me", "https://example.com/alice", "telegram.org/faq");
    }

    @Test public void aFindInsideAnotherComesOutAsOne() {
        finds("https://t.me/alice?phone=15550100123", "https://t.me/alice?phone=15550100123");
        finds("@alice t.me/+15550100123", "@alice", "t.me/+15550100123");
        List<int[]> joined = ContactMarks.joined(Arrays.asList(new int[] {5, 9}, new int[] {0, 3}, new int[] {3, 4}, new int[] {6, 7}));
        assertEquals(2, joined.size());
        assertArrayEquals(new int[] {0, 4}, joined.get(0));
        assertArrayEquals(new int[] {5, 9}, joined.get(1));
    }

    @Test public void lettersThatGrowInLowerCaseDontMoveTheFind() {
        // A capital I with a dot turns into two characters in lower case.
        String text = (char) 0x0130 + " T.me/Alice";
        finds(text, "T.me/Alice");
    }

    @Test public void anyTelegramLinkMeansItsPreviewNamesSomeone() {
        for (String text : new String[] {"t.me/alice", "https://t.me/addstickers/Cats", "see tg://user?id=5", "telegram.dog/x", "T.me"}) {
            assertTrue(text, ContactMarks.telegramLink(text));
        }
        for (String text : new String[] {"https://example.com", "pit.me/alice", "t.media", ""}) assertFalse(text, ContactMarks.telegramLink(text));
        assertFalse(ContactMarks.telegramLink(null));
        assertTrue(ContactMarks.find(null).isEmpty());
        assertTrue(ContactMarks.find("").isEmpty());
    }

    @Test public void aNameStandsOnItsOwnBetweenWordsAndAnywhereInScriptsWithoutSpaces() {
        assertTrue(ContactMarks.alone("Hi Ann!", 3, 6));
        assertFalse(ContactMarks.alone("Hi Anna!", 3, 6));
        assertFalse(ContactMarks.alone("JoAnn", 2, 5));
        char[] chinese = {0x6211, 0x662F, 0x5F20, 0x4F1F, 0x5417};
        assertTrue(ContactMarks.alone(new String(chinese), 2, 4));
    }
}
