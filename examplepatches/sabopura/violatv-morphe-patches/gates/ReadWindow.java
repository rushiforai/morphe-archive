import android.os.Environment;
import com.android.uiautomator.testrunner.UiAutomatorTestCase;
import java.io.File;

/** UI Automator's window dump without the shell command's idle wait. Run only by the phone tour. */
public final class ReadWindow extends UiAutomatorTestCase {
    public void testRead() throws Exception {
        String name = getParams().getString("file");
        assertTrue(name.matches("violatv-[a-f0-9]{16}\\.xml"));
        File temp = new File("/data/local/tmp");
        // On the S23 the test runner already sets ANDROID_DATA to the shell's temp folder.
        // UiDevice still appends local/tmp. Remove only empty folders created by this test.
        File dir = new File(Environment.getDataDirectory(), "local/tmp");
        assertTrue(dir.equals(temp) || dir.equals(new File(temp, "local/tmp")));
        assertEquals(dir, dir.getCanonicalFile());
        File parent = dir.getParentFile();
        boolean outer = !dir.equals(temp) && parent.mkdir();
        boolean inner = !dir.equals(temp) && dir.mkdir();
        File xml = new File(dir, name);
        assertFalse(xml.exists());
        try {
            getUiDevice().dumpWindowHierarchy(name);
            assertTrue(xml.length() > 0);
            if (!dir.equals(temp)) assertTrue(xml.renameTo(new File(temp, name)));
        } finally {
            if (!dir.equals(temp) && xml.exists()) xml.delete();
            if (inner) dir.delete();
            if (outer) parent.delete();
        }
    }
}
