package app.template.extension.brave;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SpeedDialLogicTest {
    @Test
    public void columnsFollowTheWidthWithinFourToEight() {
        assertEquals(4, SpeedDialLogic.columns(0));
        assertEquals(4, SpeedDialLogic.columns(300));
        assertEquals(5, SpeedDialLogic.columns(380));
        assertEquals(8, SpeedDialLogic.columns(900));
    }

    @Test
    public void hostDropsSchemeUserPortPathAndWww() {
        assertEquals("example.com", SpeedDialLogic.hostOf("https://www.Example.com/a?b#c"));
        assertEquals("example.com", SpeedDialLogic.hostOf("http://user:pw@example.com:8080/"));
        assertEquals("[::1]", SpeedDialLogic.hostOf("http://[::1]:80/x"));
        assertEquals("news.ycombinator.com", SpeedDialLogic.hostOf("https://news.ycombinator.com"));
        assertNull(SpeedDialLogic.hostOf("javascript:alert(1)"));
        assertNull(SpeedDialLogic.hostOf("file:///sdcard/a.html"));
        assertNull(SpeedDialLogic.hostOf(null));
    }

    @Test
    public void letterComesFromHostThenTitle() {
        assertEquals("E", SpeedDialLogic.letterFor("Zebra", "https://www.example.com/"));
        assertEquals("Z", SpeedDialLogic.letterFor("  zebra", "javascript:void(0)"));
        assertEquals("?", SpeedDialLogic.letterFor("!!", null));
        assertEquals("9", SpeedDialLogic.letterFor(null, "https://9gag.com/"));
    }

    @Test
    public void colourIsStableAndOpaque() {
        int a = SpeedDialLogic.colorFor("example.com");
        assertEquals(a, SpeedDialLogic.colorFor("example.com"));
        assertEquals(0xFF, a >>> 24);
        assertEquals(0xFF, SpeedDialLogic.colorFor(null) >>> 24);
    }

    @Test
    public void tileTitleFallsBackToHostThenSpec() {
        assertEquals("Mail", SpeedDialLogic.tileTitle(" Mail ", "https://mail.example.com/"));
        assertEquals("mail.example.com", SpeedDialLogic.tileTitle("", "https://mail.example.com/"));
        assertEquals("about:blank", SpeedDialLogic.tileTitle(null, "about:blank"));
    }

    @Test
    public void folderUrlIsTheManagerFolderUrl() {
        assertEquals("chrome-native://bookmarks/folder/42", SpeedDialLogic.folderUrl("42"));
    }

    @Test
    public void folderPathNeverGoesAboveTheRoot() {
        SpeedDialLogic.FolderPath path = new SpeedDialLogic.FolderPath();
        Object root = "mobile";
        path.setRoot(root);
        assertTrue(path.atRoot());
        assertSame(root, path.current());
        path.up();
        assertTrue(path.atRoot());
        assertSame(root, path.current());

        path.open("a", "A");
        path.open("b", "B");
        assertEquals(2, path.depth());
        assertEquals("b", path.current());
        assertEquals("B", path.currentTitle());
        path.up();
        assertEquals("a", path.current());
        path.up();
        path.up();
        assertTrue(path.atRoot());
        assertSame(root, path.current());
        assertNull(path.currentTitle());
    }

    @Test
    public void sameRootKeepsTheOpenedFolderAndANewRootResets() {
        SpeedDialLogic.FolderPath path = new SpeedDialLogic.FolderPath();
        path.setRoot("mobile");
        path.open("a", "A");
        path.setRoot(new String("mobile"));
        assertEquals("a", path.current());
        path.setRoot("account-mobile");
        assertTrue(path.atRoot());
        assertEquals("account-mobile", path.current());
        path.open(null, "ignored");
        assertTrue(path.atRoot());
        assertFalse(path.depth() > 0);
    }
}
