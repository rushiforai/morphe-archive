package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import org.junit.Test;

// Pins the page script of "Hide cookie banners": only consent platform containers are hidden, the
// html/body scroll-lock classes are never hidden, and the script is one self-contained IIFE.
public class CookieBannersTest {

    @Test
    public void everyContainerIsHiddenByTheStyleSheetAndTheScript() {
        String css = CookieBanners.css();
        String hideRule = css.substring(0, css.indexOf('{'));
        assertEquals(new HashSet<>(Arrays.asList(CookieBanners.CONTAINERS)),
            new HashSet<>(Arrays.asList(hideRule.split(","))));
        assertTrue(css.startsWith(hideRule + "{display:none!important;"));
        assertEquals(String.join(",", CookieBanners.CONTAINERS), CookieBanners.selector());
        String script = CookieBanners.script();
        assertTrue(script.contains("var SEL=" + CookieBanners.jsString(CookieBanners.selector()) + ";"));
        assertTrue(script.contains("var CSS=" + CookieBanners.jsString(css) + ";"));
    }

    @Test
    public void containersAreSpecificConsentSelectors() {
        Set<String> seen = new HashSet<>();
        for (String container : CookieBanners.CONTAINERS) {
            assertTrue("duplicate " + container, seen.add(container));
            // One id, one class or the Sourcepoint id prefix; no tags, no combinators, no substring match.
            assertTrue(container, container.matches("[#.][A-Za-z][A-Za-z0-9_-]*|\\[id\\^=sp_message_container\\]"));
            assertFalse(container, container.contains("*="));
        }
        assertTrue(seen.contains("#onetrust-consent-sdk"));
        assertTrue(seen.contains("#didomi-host"));
        assertTrue(seen.contains("#CybotCookiebotDialog"));
    }

    @Test
    public void scrollLockClassesAreNeverHidden() {
        String css = CookieBanners.css();
        String hideRule = css.substring(0, css.indexOf('{'));
        Set<String> hidden = new HashSet<>(Arrays.asList(hideRule.split(",")));
        for (String lock : CookieBanners.SCROLL_LOCKS) {
            assertFalse(lock, hidden.contains("." + lock));
            assertFalse(lock, hidden.contains("#" + lock));
            assertTrue(lock, css.contains("html." + lock + ",html." + lock + " body,body." + lock));
        }
        assertTrue(Arrays.asList(CookieBanners.SCROLL_LOCKS).contains("didomi-popup-open"));
        // The script never rewrites position and never unlocks without a lock class.
        String script = CookieBanners.script();
        assertFalse(script, script.contains("position"));
        assertFalse(script, script.contains("force"));
        // The unlock rule only resets overflow, nothing that could hide the page.
        String unlock = css.substring(css.indexOf('}') + 1);
        assertTrue(unlock, unlock.endsWith("{overflow:auto!important}"));
        assertFalse(unlock, unlock.contains("display"));
        // No blanket html/body rule: every unlock selector names a lock class.
        for (String selector : unlock.substring(0, unlock.indexOf('{')).split(",")) {
            boolean named = false;
            for (String lock : CookieBanners.SCROLL_LOCKS) named |= selector.contains("." + lock);
            assertTrue(selector, named);
        }
    }

    @Test
    public void scriptIsOneGuardedIife() {
        String script = CookieBanners.script();
        assertTrue(script.startsWith("(function(){try{"));
        assertTrue(script.endsWith("}catch(e){}})();"));
        assertTrue(script.contains("if(w.__morpheCookieBanners){w.__morpheCookieBanners();return;}"));
        assertTrue(script.contains("MutationObserver"));
        assertFalse("raw line break", script.contains("\n") || script.contains("\r"));
        assertBalanced(script);
    }

    @Test
    public void jsStringEscapes() {
        assertEquals("'a\\'b\\\\c\\nd\\x3c/style'", CookieBanners.jsString("a'b\\c\nd</style"));
    }

    /** Brackets outside string literals pair up and every string literal is closed. */
    private static void assertBalanced(String js) {
        StringBuilder stack = new StringBuilder();
        char quote = 0;
        for (int i = 0; i < js.length(); i++) {
            char c = js.charAt(i);
            if (quote != 0) {
                if (c == '\\') i++;
                else if (c == quote) quote = 0;
                continue;
            }
            if (c == '\'' || c == '"') quote = c;
            else if (c == '(' || c == '[' || c == '{') stack.append(c);
            else if (c == ')' || c == ']' || c == '}') {
                assertTrue("unbalanced " + c + " at " + i, stack.length() > 0);
                char open = stack.charAt(stack.length() - 1);
                assertEquals("mismatch at " + i, "([{".indexOf(open), ")]}".indexOf(c));
                stack.setLength(stack.length() - 1);
            }
        }
        assertEquals("unclosed string", 0, quote);
        assertEquals("unclosed brackets " + stack, 0, stack.length());
    }
}
