/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

/**
 * The numbers of the items HushTelegram adds to a chat's menu at the top (#162, #156).
 *
 * <p>Telegram 13.4's R8 keeps a lazily added item's number in a byte, so the menu hands its
 * delegate {@code (byte) number}. The old numbers came back as 6 to 15, Telegram's own items:
 * Translate this chat did nothing, and Expand all quotes opened the self-destruct timer, which
 * crashed any chat that isn't a secret one.
 */
public class ChatHeaderNumbersTest {
    private static int[] numbers() {
        return new int[] {
            OutsideTranslate.HEADER_ITEM, OutsideTranslate.HEADER_LANGUAGE, MyMessages.ITEM, ChatReveal.SPOILERS_ITEM,
            ChatReveal.QUOTES_ITEM, ReadsMenu.ITEM, AdminTools.ITEM, IgnoredUsers.ITEM,
        };
    }

    @Test public void everyNumberComesBackFromTelegramsByteUnchanged() {
        for (int number : numbers()) {
            assertEquals("0x" + Integer.toHexString(number) + " as the delegate gets it", number, (int) (byte) number);
        }
    }

    /** 13.4.4's chat menu delegate answers -2, -1, 0, 10 to 33, 40, 59 to 75, 888 and 889, and 13.4.6's compares the same numbers. */
    @Test public void noNumberIsTelegramsOwnOrAnotherItems() {
        Set<Integer> seen = new HashSet<>();
        for (int number : numbers()) {
            assertTrue(number + " sits below Telegram's back (-1) and -2", number < -2);
            assertTrue(number + " belongs to one item", seen.add(number));
        }
    }
}
