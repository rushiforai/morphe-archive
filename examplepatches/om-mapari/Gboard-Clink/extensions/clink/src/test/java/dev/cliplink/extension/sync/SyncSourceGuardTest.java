package dev.cliplink.extension.sync;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

/** Keeps the sync package independent of Android and the transport layer. */
public final class SyncSourceGuardTest {
    private static List<Path> syncSources() throws IOException {
        Path dir = Paths.get("src/main/java/dev/cliplink/extension/sync");
        try (Stream<Path> files = Files.list(dir)) {
            return files.filter(p -> p.toString().endsWith(".java")).collect(Collectors.toList());
        }
    }

    @Test
    public void syncSourcesExist() throws IOException {
        assertTrue(syncSources().size() >= 8);
    }

    @Test
    public void syncSourcesAreFreeOfAndroidAndForeignCode() throws IOException {
        List<String> forbidden = new ArrayList<>();
        forbidden.add("import android.");
        forbidden.add("import androidx.");
        forbidden.add("dev.cliplink.extension.core");
        forbidden.add("java.util.logging");
        forbidden.add("System.out");
        forbidden.add("System.err");
        forbidden.add("printStackTrace");
        for (Path file : syncSources()) {
            String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            for (String word : forbidden) {
                assertFalse(file + " must not contain '" + word + "'", text.contains(word));
            }
        }
    }

    @Test
    public void syncSourcesUseOnlyJava8Features() throws IOException {
        String[] newerApis = {" record ", "List.of(", "Map.of(", "Set.of(", ".isBlank()", ".strip()",
            "Files.readString", "var "};
        for (Path file : syncSources()) {
            String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            for (String api : newerApis) {
                assertFalse(file + " must not use '" + api + "'", text.contains(api));
            }
        }
    }
}
