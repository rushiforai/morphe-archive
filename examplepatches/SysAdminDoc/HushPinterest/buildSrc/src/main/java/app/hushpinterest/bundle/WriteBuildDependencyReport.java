/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.bundle;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/** The one report of what every {@link BuildDependencyGraph} found, as JSON. */
@DisableCachingByDefault(because = "Writing the report again is as quick as fetching it from the cache")
public abstract class WriteBuildDependencyReport extends DefaultTask {
    @InputFiles
    @PathSensitive(PathSensitivity.NONE)
    public abstract ConfigurableFileCollection getGraphFiles();

    @Input
    public abstract Property<String> getGradleVersion();

    @OutputFile
    public abstract RegularFileProperty getOutput();

    @TaskAction
    public void write() throws IOException {
        SortedSet<String> configurations = new TreeSet<>();
        SortedMap<String, Map<String, Object>> components = new TreeMap<>();
        SortedMap<String, SortedSet<String>> origins = new TreeMap<>();
        List<File> files = new ArrayList<>(getGraphFiles().getFiles());
        files.sort(Comparator.comparing(File::getPath));
        for (File file : files) {
            for (String line : Files.readAllLines(file.toPath())) {
                if (line.isBlank()) continue;
                String[] fields = line.split("\t", -1);
                if (fields.length == 2 && fields[0].equals("graph")) {
                    configurations.add(fields[1]);
                } else if (fields.length == 5 && fields[0].equals("module")) {
                    String purl = Sbom.purl(fields[1], fields[2], fields[3]);
                    SortedSet<String> origin = origins.computeIfAbsent(purl, key -> new TreeSet<>());
                    origin.add(fields[4]);
                    Map<String, Object> component = new LinkedHashMap<>();
                    component.put("group", fields[1]);
                    component.put("name", fields[2]);
                    component.put("version", fields[3]);
                    component.put("purl", purl);
                    component.put("configurations", origin);
                    components.put(purl, component);
                } else {
                    throw new GradleException(file + " has an invalid build dependency row: " + line);
                }
            }
        }
        if (configurations.isEmpty() || components.isEmpty()) {
            throw new GradleException("The resolved build dependency report has no configurations or modules.");
        }
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("schemaVersion", 1);
        report.put("gradleVersion", getGradleVersion().get());
        report.put("configurations", configurations);
        report.put("components", components.values());
        Sbom.writeLines(getOutput().get().getAsFile(), List.of(Sbom.json(report)));
        getLogger().lifecycle("Resolved build dependencies: " + components.size() + " modules on "
                + configurations.size() + " configurations");
    }
}
