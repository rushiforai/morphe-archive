/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.bundle;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Writes NOTICE into a Java constant, so the Licenses row shows exactly the file the repository
 * ships. Morphe's section 7b notice has to reach the person using the app, and a hand-kept copy
 * would drift from NOTICE the first time either changed.
 */
@CacheableTask
public abstract class GenerateLicenseNotice extends DefaultTask {
    @InputFile
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract RegularFileProperty getNotice();

    @OutputDirectory
    public abstract DirectoryProperty getOutputDir();

    @TaskAction
    public void generate() throws IOException {
        String text = Files.readString(getNotice().get().getAsFile().toPath()).replace("\r\n", "\n");
        Path folder = getOutputDir().get().getAsFile().toPath()
                .resolve("app/hushpinterest/extension/pinterest/settings");
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("LicenseNotice.java"),
                "package app.hushpinterest.extension.pinterest.settings;\n\n"
                        + "/** Generated from NOTICE by :extensions:pinterest:generateLicenseNotice. Do not edit. */\n"
                        + "public final class LicenseNotice {\n"
                        + "    public static final String TEXT = \"" + literal(text) + "\";\n\n"
                        + "    private LicenseNotice() {\n    }\n}\n");
    }

    private static String literal(String text) {
        StringBuilder literal = new StringBuilder();
        for (int at = 0; at < text.length(); at++) {
            char ch = text.charAt(at);
            switch (ch) {
                case '\\' -> literal.append("\\\\");
                case '"' -> literal.append("\\\"");
                case '\n' -> literal.append("\\n");
                default -> {
                    if (ch < 0x20 || ch > 0x7e) literal.append(String.format("\\u%04x", (int) ch));
                    else literal.append(ch);
                }
            }
        }
        return literal.toString();
    }
}
