/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.bundle;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.artifacts.component.ComponentIdentifier;
import org.gradle.api.artifacts.component.ModuleComponentIdentifier;
import org.gradle.api.artifacts.component.ProjectComponentIdentifier;
import org.gradle.api.artifacts.result.DependencyResult;
import org.gradle.api.artifacts.result.ResolvedComponentResult;
import org.gradle.api.artifacts.result.ResolvedDependencyResult;
import org.gradle.api.artifacts.result.UnresolvedDependencyResult;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/** Build, test and provided inputs, kept separate from the libraries the release bundle carries. */
@DisableCachingByDefault(because = "Reading a resolved graph again is as quick as fetching it from the cache")
public abstract class BuildDependencyGraph extends DefaultTask {
    @Input
    public abstract MapProperty<String, ResolvedComponentResult> getGraphs();

    /**
     * A strict external-module artifact view downloads every listed artifact and invokes Gradle's
     * checksum verification. Merely walking allComponents can leave unresolved edges unnoticed.
     */
    @InputFiles
    @PathSensitive(PathSensitivity.NONE)
    public abstract ConfigurableFileCollection getArtifactFiles();

    @OutputFile
    public abstract RegularFileProperty getOutput();

    @TaskAction
    public void write() throws IOException {
        SortedSet<String> lines = new TreeSet<>();
        for (Map.Entry<String, ResolvedComponentResult> graph : new TreeMap<>(getGraphs().get()).entrySet()) {
            String configuration = field(graph.getKey());
            ResolvedComponentResult root = graph.getValue();
            lines.add("graph\t" + configuration);
            Set<ComponentIdentifier> seen = new HashSet<>();
            ArrayDeque<ResolvedComponentResult> queue = new ArrayDeque<>(List.of(root));
            while (!queue.isEmpty()) {
                ResolvedComponentResult component = queue.removeFirst();
                if (!seen.add(component.getId())) continue;
                if (component != root) {
                    if (component.getId() instanceof ModuleComponentIdentifier module) {
                        lines.add(String.join("\t", "module", field(module.getGroup()), field(module.getModule()),
                                field(module.getVersion()), configuration));
                    } else if (!(component.getId() instanceof ProjectComponentIdentifier)) {
                        throw new GradleException("The build dependency report can't name "
                                + component.getId().getDisplayName() + " on " + configuration + ".");
                    }
                }
                for (DependencyResult dependency : component.getDependencies()) {
                    // An unresolved constraint is a failure too. Check before following or
                    // dropping any edge; filtering constraints first can conceal this case.
                    if (!(dependency instanceof ResolvedDependencyResult resolved)) {
                        String failure = dependency instanceof UnresolvedDependencyResult unresolved
                                ? unresolved.getFailure().getMessage() : null;
                        throw new GradleException(dependency.getRequested().getDisplayName()
                                + " did not resolve on " + configuration + (failure == null ? "." : ": " + failure));
                    }
                    queue.addLast(resolved.getSelected());
                }
            }
        }
        // Also force empty graph views to resolve. An artifact failure must never become a
        // shortened report, including a dependency-verification refusal.
        getArtifactFiles().getFiles();
        Sbom.writeLines(getOutput().get().getAsFile(), lines);
    }

    private static String field(String value) {
        if (value.isBlank() || value.indexOf('\t') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new GradleException("The build dependency report can't name [" + value + "].");
        }
        return value;
    }
}
