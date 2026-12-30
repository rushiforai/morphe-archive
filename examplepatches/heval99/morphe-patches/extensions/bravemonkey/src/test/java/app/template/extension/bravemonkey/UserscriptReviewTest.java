package app.template.extension.bravemonkey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** The code shown before a script is installed (#298). */
public class UserscriptReviewTest {
    private static Userscript script(String... files) {
        Userscript script = new Userscript();
        script.source = "main();";
        for (int i = 0; i < files.length; i++) {
            script.requires.add("https://cdn.example.com/" + i + ".js");
            script.requireSources.add(files[i]);
        }
        return script;
    }

    @Test
    public void withoutExtraFilesOnlyTheScriptIsShown() {
        assertEquals("main();", script().reviewText(10, 1000));
    }

    @Test
    public void everyExtraFileIsShownWithItsAddress() {
        String text = script("one();", "two();").reviewText(10, 1000);
        assertTrue(text.startsWith("main();"));
        assertTrue(text.contains("https://cdn.example.com/0.js (6 characters) ====\none();"));
        assertTrue(text.contains("https://cdn.example.com/1.js (6 characters) ====\ntwo();"));
        assertFalse(text.contains("cut here"));
    }

    @Test
    public void aLongFileIsCutAndSaysSo() {
        String text = script("0123456789abc").reviewText(10, 1000);
        assertTrue(text.contains("(13 characters) ====\n0123456789\n==== cut here, 3 more characters ===="));
        assertFalse(text.contains("abc"));
    }

    @Test
    public void allFilesTogetherAreCutToo() {
        String text = script("0123456789", "abcdefghij").reviewText(10, 12);
        assertTrue(text.contains("(10 characters) ====\n0123456789"));
        assertTrue(text.contains("(10 characters) ====\nab\n==== cut here, 8 more characters ===="));
    }

    private static Userscript asking(int files) {
        Userscript script = new Userscript();
        for (int i = 0; i < files; i++) script.requires.add("https://cdn.example.com/" + i + ".js");
        return script;
    }

    private static String failure(Userscript script, MonkeyStore.Stop stop, MonkeyStore.Fetcher fetcher) {
        try {
            MonkeyStore.loadRequires(script, stop, fetcher);
            return null;
        } catch (Exception error) {
            return error.getMessage();
        }
    }

    @Test
    public void extraFilesAreLoadedInOrder() {
        Userscript script = asking(2);
        assertNull(failure(script, () -> { }, (url, stop) -> url.substring(url.lastIndexOf('/') + 1)));
        assertEquals(java.util.Arrays.asList("0.js", "1.js"), script.requireSources);
    }

    @Test
    public void tooManyExtraFilesDownloadNothing() {
        int[] downloads = {0};
        String message = failure(asking(MonkeyStore.MAX_REQUIRES + 1), () -> { }, (url, stop) -> {
            downloads[0]++;
            return "";
        });
        assertTrue(message, message.contains("at most " + MonkeyStore.MAX_REQUIRES));
        assertEquals(0, downloads[0]);
    }

    @Test
    public void extraFilesThatAreTooLargeTogetherStop() {
        String file = new String(new char[MonkeyStore.MAX_DOWNLOAD]);
        int[] downloads = {0};
        String message = failure(asking(MonkeyStore.MAX_REQUIRES), () -> { }, (url, stop) -> {
            downloads[0]++;
            return file;
        });
        assertTrue(message, message.contains("too large together"));
        assertEquals(MonkeyStore.MAX_REQUIRES_CHARS / MonkeyStore.MAX_DOWNLOAD + 1, downloads[0]);
    }

    @Test
    public void closingTheScreenStopsTheDownloads() {
        int[] downloads = {0};
        MonkeyStore.Stop closed = () -> {
            if (downloads[0] == 1) throw new Exception("cancelled");
        };
        assertEquals("cancelled", failure(asking(5), closed, (url, stop) -> {
            downloads[0]++;
            return "";
        }));
        assertEquals(1, downloads[0]);
    }

    @Test
    public void closingTheScreenStopsAFileHalfway() {
        try {
            ScriptDatabase.read(new java.io.ByteArrayInputStream(new byte[100]), 1000, () -> { throw new Exception("cancelled"); });
            throw new AssertionError("read on");
        } catch (Exception stopped) {
            assertEquals("cancelled", stopped.getMessage());
        }
    }

    @Test
    public void theInstalledCopyKeepsTheReviewedFiles() {
        assertEquals(script("one();").requireSources, script("one();").copy().requireSources);
    }
}
