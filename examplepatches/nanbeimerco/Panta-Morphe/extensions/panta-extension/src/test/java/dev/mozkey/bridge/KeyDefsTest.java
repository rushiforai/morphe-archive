package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.pm.PackageInfo;
import java.io.File;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

/** After another install Gboard reads its keys anew, also when its own version is the same. */
@RunWith(RobolectricTestRunner.class)
public class KeyDefsTest {
    @Rule public TemporaryFolder dir = new TemporaryFolder();

    private static String installedAt(long time) {
        Context ctx = RuntimeEnvironment.getApplication();
        PackageInfo info = shadowOf(ctx.getPackageManager()).getInternalMutablePackageInfo(ctx.getPackageName());
        info.lastUpdateTime = time;
        return KeyDefs.folder(ctx);
    }

    @Test public void anotherNameAfterAnotherInstall() {
        String first = installedAt(1000);
        assertTrue(first.startsWith("kb_def"));
        assertEquals("the same install", first, installedAt(1000));
        assertNotEquals(first, installedAt(2000));
        assertEquals("never fails", "kb_def", KeyDefs.folder(null));
    }

    @Test public void clearsOnlyTheOldKeys() throws Exception {
        File parent = dir.getRoot();
        for (String n : new String[] {"kb_def|OS>15", "kb_defold|OS>15", "kb_defnew|OS>15", "themes|OS>15"}) {
            // Windows has no | and > in names.
            File f = new File(parent, n.replace('|', '%').replace('>', '='));
            assertTrue(f.mkdirs() && new File(f, "def").createNewFile());
        }
        KeyDefs.clearOthers(parent, "kb_defnew");
        assertFalse(new File(parent, "kb_def%OS=15").exists());
        assertFalse(new File(parent, "kb_defold%OS=15").exists());
        assertTrue(new File(parent, "kb_defnew%OS=15/def").exists());
        assertTrue(new File(parent, "themes%OS=15/def").exists());
        KeyDefs.clearOthers(new File(parent, "none"), "kb_defnew");
    }
}
