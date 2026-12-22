/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.tables;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.InputDirectory;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

import java.io.IOException;

/** Writes the translation tables into the class the extension carries, and stops on a row it can't use. */
@CacheableTask
public abstract class GenerateL10nTables extends DefaultTask {
    @InputDirectory
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract DirectoryProperty getTables();

    @OutputDirectory
    public abstract DirectoryProperty getOutputDir();

    @TaskAction
    public void generate() throws IOException {
        try {
            getLogger().info(L10nTables.generate(getTables().get().getAsFile().toPath(),
                    getOutputDir().get().getAsFile().toPath()));
        } catch (IllegalArgumentException badRow) {
            throw new GradleException(badRow.getMessage(), badRow);
        }
    }
}
