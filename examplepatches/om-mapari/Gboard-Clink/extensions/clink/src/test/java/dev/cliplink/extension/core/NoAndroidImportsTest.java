package dev.cliplink.extension.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** The core must run on a plain JVM. So it must not use Android classes or sun.* classes. */
public class NoAndroidImportsTest {
    private static File coreDir() {
        String relative = "src/main/java/dev/cliplink/extension/core";
        File dir = new File(relative);
        if (!dir.isDirectory()) {
            dir = new File("extensions/clink/" + relative);
        }
        return dir;
    }

    private static List<File> sources() {
        File[] files = coreDir().listFiles();
        List<File> result = new ArrayList<File>();
        if (files != null) {
            for (File f : files) {
                if (f.getName().endsWith(".java")) {
                    result.add(f);
                }
            }
        }
        return result;
    }

    @Test
    public void coreSourcesAreFound() {
        assertTrue("core directory not found: " + coreDir().getAbsolutePath(), coreDir().isDirectory());
        assertTrue(sources().size() > 20);
    }

    @Test
    public void noCoreSourceImportsAndroid() throws IOException {
        for (File f : sources()) {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                String text = line.trim();
                assertFalse(f.getName() + ": " + text, text.startsWith("import android."));
                assertFalse(f.getName() + ": " + text, text.startsWith("import androidx."));
                assertFalse(f.getName() + ": " + text, text.startsWith("import dalvik."));
                assertFalse(f.getName() + ": " + text, text.startsWith("import sun."));
                assertFalse(f.getName() + ": " + text, text.startsWith("import com.sun."));
                assertFalse(f.getName() + ": " + text, text.startsWith("import org.json."));
                // A full name in the code is as bad as an import.
                assertFalse(f.getName() + ": " + text, text.contains("android.util.Log"));
            }
        }
    }

    @Test
    public void noCoreSourceUsesJavaRecordsOrVar() throws IOException {
        for (File f : sources()) {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                String text = line.trim();
                if (text.startsWith("//") || text.startsWith("*") || text.startsWith("/*")) {
                    continue;
                }
                assertFalse(f.getName() + ": " + text, text.matches("^(public |private |static |final )*record\\s+\\w+\\(.*"));
                assertFalse(f.getName() + ": " + text, text.matches("^var\\s+\\w+\\s*=.*"));
            }
        }
    }

    @Test
    public void noCoreSourceWritesToStandardOutputOrLogs() throws IOException {
        for (File f : sources()) {
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                String text = line.trim();
                assertFalse(f.getName() + ": " + text, text.contains("System.out"));
                assertFalse(f.getName() + ": " + text, text.contains("System.err"));
                assertFalse(f.getName() + ": " + text, text.contains("printStackTrace"));
            }
        }
    }
}
