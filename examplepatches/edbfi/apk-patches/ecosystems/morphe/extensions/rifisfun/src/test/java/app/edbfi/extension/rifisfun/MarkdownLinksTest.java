// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

/** The patch's switch; the fix itself is tested in the shared behaviour. */
public class MarkdownLinksTest {
    @Test
    public void staysOffUntilThePatchTurnsItOn() {
        String html = "<p>[x](<a href=\"/u/x\">u/x</a>)</p>";
        assertSame(html, MarkdownLinks.fix(html));
        assertNull(MarkdownLinks.fix(null));
    }
}
