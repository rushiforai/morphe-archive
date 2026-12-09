/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Which patterns from a picked rules file could run long on one link (#142), and which can't. */
public class PatternGuardTest {
    private static void stalls(String regex) {
        assertTrue(regex + " could run long", PatternGuard.couldStall(regex));
    }

    private static void runs(String regex) {
        assertFalse(regex + " was turned away", PatternGuard.couldStall(regex));
    }

    @Test public void aRepeatedGroupThatSplitsTextManyWaysIsTurnedAway() {
        stalls("(a+)+$");
        stalls("^(?:[a-z0-9]+)*x");
        stalls("(a|a)*b");
        stalls("(?:a|ab)+c");
        stalls("(?:a?a?)*b");
        stalls("(.*a){20}");
        stalls("(?:\\w+\\s?)+$");
        stalls("(?:[a-z.]+\\.)*com");
    }

    @Test public void aRowOfRepeatsThatTakeTheSameCharactersIsTurnedAway() {
        stalls("a*a*a*b");
        stalls("^a*a*a*b");
        stalls(".*.*=x");
        stalls("\\d*\\d*y");
        stalls("^.{0,500}.{0,500}.{0,500}=");
        stalls(".*a.*a.*b");
        stalls("^(?:.*x)?(?:.*y)?(?:.*z)?w");
        StringBuilder optional = new StringBuilder("^");
        for (int i = 0; i < 30; i++) optional.append("a?");
        for (int i = 0; i < 30; i++) optional.append('a');
        stalls(optional.append('$').toString());
    }

    @Test public void fixedTextOrAnEndPinsWhereARepeatStops() {
        // The last repeat of a search with nothing after it never has to give back.
        runs("x\\d*\\d*");
        runs(".*url=([^&]*)");
        // ClearURLs' own redirections and raw rules: each .*? can only stop before text that turns
        // up at most once in its own length.
        runs("^https?:\\/\\/.*?partner-ads\\.com\\/.*?htmlurl=([^&]+)");
        runs("^https?:\\/\\/.*?awin1\\.com\\/.*?ued=([^&]+)");
        runs("^https?:\\/\\/(?:[a-z0-9-]+\\.)*?stripe\\.com\\/[^?]+.*?&?referrer=[^/?&]*");
        // Text that overlaps itself pins nothing.
        stalls("^.*aaaa.*aaaa.*b");
    }

    @Test public void whatThisReaderCantFollowIsTurnedAway() {
        stalls("(a)\\1");
        stalls("(?<n>a)\\k<n>");
        stalls("(?x)a b");
        stalls("\\Qa*\\E");
        stalls("a**");
        stalls("(unclosed");
        stalls("[unclosed");
    }

    @Test public void clearUrlsOwnShapesRun() {
        runs("^https?:\\/\\/(?:[a-z0-9-]+\\.)*?amazon(?:\\.[a-z]{2,}){1,}");
        runs("^https?:\\/\\/(?:[a-z0-9-]+\\.)*?google(?:\\.[a-z]{2,}){1,}\\/url\\?.*?(?:url|q)=(https?[^&]+)");
        runs("^(?:utm(?:_[a-z_]*)?)$");
        runs("^(?:(?:%3F)?ref_?)$");
        runs("\\/ref=[^\\/?]*");
        runs("(?:&|%26)?ref_?=[^&]*");
        runs("^https?:\\/\\/[^/]+\\/(?:a|b|c)\\/");
        runs("^a*a*b");
        runs("(?:a|b)*c");
        runs("(?>a+)+b");
        runs("a*+a*+a*+b");
    }
}
