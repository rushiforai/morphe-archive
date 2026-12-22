/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.bundle;

import org.gradle.api.DefaultTask;
import org.gradle.api.artifacts.result.ResolvedComponentResult;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

import java.io.IOException;

/**
 * What one extension payload is dexed from: the extension's releaseRuntimeClasspath, which is the
 * program input of the R8 step (D8 with minify off) whose output the Morphe plugin copies into the
 * bundle as its .mpe. R8 drops the classes the payload never reaches, so this is what it was given,
 * not what it kept. Registered on each extension by :patches, and resolved by a task of the
 * extension's own: Gradle refuses a :patches task reading another project's graph, with "Current
 * thread does not hold the state lock for project".
 */
@DisableCachingByDefault(because = "Reading a resolved graph again is as quick as fetching it from the cache")
public abstract class PayloadGraph extends DefaultTask {
    @Input
    public abstract Property<String> getPayload();

    @Input
    public abstract Property<ResolvedComponentResult> getGraph();

    /** "&lt;key&gt;\t&lt;path&gt;" for each library artifact the dex step is given. */
    @Input
    public abstract ListProperty<String> getArtifacts();

    @InputFiles
    @PathSensitive(PathSensitivity.NONE)
    public abstract ConfigurableFileCollection getArtifactFiles();

    @OutputFile
    public abstract RegularFileProperty getOutput();

    @TaskAction
    public void write() throws IOException {
        ResolvedComponentResult root = getGraph().get();
        Sbom.writeGraph(getOutput().get().getAsFile(), getPayload().get(), Sbom.key(root.getId()), Sbom.walk(root),
                Sbom.OwnedFile.read(getArtifacts().get()));
    }
}
