/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.bundle;

import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.artifacts.result.ResolvedComponentResult;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.provider.SetProperty;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.work.DisableCachingByDefault;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The CycloneDX SBOM of the release bundle, written beside it in build/release: every resolved
 * component the bundle carries and the version it resolved to, with the graph between them.
 *
 * <p>Two things go into a bundle. The Morphe plugin's jar task takes the runtime classpath's
 * artifacts less every module, by group and name, that the patcher-provided classpath holds,
 * since the patcher that loads the bundle brings those itself; buildAndroid dexes that jar. And
 * each extension's payload is dexed from its releaseRuntimeClasspath. So the patcher, smali and
 * everything they bring are left out, with compile-only libraries, test graphs and the build's
 * own plugins, and the SBOM says so in its metadata. An SBOM listing the patcher's graph would
 * hold the release to advisories in code it doesn't ship, and to versions the Manager that loads
 * it doesn't use either.
 *
 * <p>Checked against the bundle before it's written. Every file the bundle carries has to come from
 * the patch module's own output or from a library listed here, every library listed here has to
 * have files in it, and the payloads have to be the ones the extension projects describe. A
 * plugin release that bundled differently would otherwise leave an SBOM that describes the
 * rules above and not the file. Nothing here reads the clock: the timestamp is the pinned one
 * the bundle carries, and the serial number is derived from the bundle's hash, so a rebuild of
 * the same commit writes the same bytes.
 */
@DisableCachingByDefault(because = "It describes the bundle beside it, which is never cached")
public abstract class WriteReleaseSbom extends DefaultTask {
    /**
     * Written by the plugin itself: the manifest by the jar task, which leaves every library's
     * own out, classes.dex by buildAndroid, and (2.2.0 and later) META-INF/morphe/patch-classes,
     * its index of this module's patch classes. Every library jar has a manifest too, so a
     * library would otherwise count as carried on the strength of a file that isn't its.
     */
    private static final Set<String> GENERATED =
            Set.of("META-INF/MANIFEST.MF", "classes.dex", "META-INF/morphe/patch-classes");

    @InputFile
    @PathSensitive(PathSensitivity.NAME_ONLY)
    public abstract RegularFileProperty getBundle();

    @Input
    public abstract Property<String> getBundleVersion();

    @Input
    public abstract Property<Long> getEpochSeconds();

    @Input
    public abstract Property<String> getGradleVersion();

    @Input
    public abstract Property<String> getSourceUrl();

    @Input
    public abstract Property<ResolvedComponentResult> getRuntimeGraph();

    /** "&lt;key&gt;\t&lt;path&gt;" for each library artifact of the runtime classpath. */
    @Input
    public abstract ListProperty<String> getRuntimeArtifacts();

    @InputFiles
    @PathSensitive(PathSensitivity.NONE)
    public abstract ConfigurableFileCollection getRuntimeArtifactFiles();

    /** "&lt;group&gt;:&lt;name&gt;" of every module the patcher-provided classpath holds. */
    @Input
    public abstract SetProperty<String> getProvidedModules();

    /** The patch module's own classes and resources, which the jar carries as they are. */
    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileCollection getOwnOutput();

    @InputFiles
    @PathSensitive(PathSensitivity.NONE)
    public abstract ConfigurableFileCollection getPayloadGraphs();

    @OutputFile
    public abstract RegularFileProperty getOutput();

    /** One component of the SBOM, with everything the graphs say about it gathered up. */
    private static final class Component {
        final String ref;
        final String type;
        final String group;
        final String name;
        final String version;
        final String purl;
        final SortedSet<String> carriers = new TreeSet<>();
        final SortedMap<String, String> artifacts = new TreeMap<>();
        final SortedSet<String> dependsOn = new TreeSet<>();
        String hash;

        Component(String ref, String type, String group, String name, String version, String purl) {
            this.ref = ref;
            this.type = type;
            this.group = group;
            this.name = name;
            this.version = version;
            this.purl = purl;
        }

        Map<String, Object> describe() {
            Map<String, Object> entry = object("type", type, "bom-ref", ref);
            if (group != null) entry.put("group", group);
            entry.put("name", name);
            entry.put("version", version);
            entry.put("scope", "required");
            String single = hash != null ? hash : artifacts.size() == 1 ? artifacts.get(artifacts.firstKey()) : null;
            if (single != null) entry.put("hashes", List.of(sha(single)));
            if (purl != null) entry.put("purl", purl);
            List<Object> properties = new ArrayList<>();
            properties.add(property("hushpinterest:carried-by", String.join(", ", carriers)));
            artifacts.forEach((file, content) ->
                    properties.add(property("hushpinterest:artifact", file + " sha256:" + content)));
            if (purl == null && type.equals("library")) {
                properties.add(property("hushpinterest:first-party", "built from this repository"));
            }
            entry.put("properties", properties);
            return entry;
        }
    }

    /** The components found so far, by reference, and how to add one graph's share of them. */
    private static final class Components {
        final SortedMap<String, Component> found = new TreeMap<>();
        private final String version;

        Components(String version) {
            this.version = version;
        }

        void add(Map<String, Sbom.Node> nodes, Set<String> listed, String carrier,
                 Map<String, List<Sbom.Hashed>> artifacts) {
            for (String key : listed) {
                Sbom.Node node = Sbom.node(nodes, key);
                Component component = found.computeIfAbsent(ref(node), ref -> node.isModule()
                        ? new Component(ref, "library", node.group, node.name, node.version, ref)
                        : new Component(ref, "library", null, node.name, version, null));
                component.carriers.add(carrier);
                for (Sbom.Hashed artifact : artifacts.getOrDefault(key, List.of())) {
                    component.artifacts.put(artifact.name(), artifact.sha256());
                }
                for (String target : Sbom.listedDependsOn(nodes, listed, key)) {
                    component.dependsOn.add(ref(Sbom.node(nodes, target)));
                }
            }
        }
    }

    @TaskAction
    public void write() throws IOException {
        File bundleFile = getBundle().get().getAsFile();
        String bundleName = bundleFile.getName();
        String version = getBundleVersion().get();
        String bundleHash = Sbom.sha256(bundleFile);

        SortedSet<String> bundleFiles = new TreeSet<>();
        SortedMap<String, String> payloadHashes = new TreeMap<>();
        try (ZipFile zip = new ZipFile(bundleFile)) {
            for (ZipEntry entry : Collections.list(zip.entries())) {
                String name = entry.getName();
                if (entry.isDirectory()) continue;
                bundleFiles.add(name);
                if (name.startsWith("extensions/") && name.endsWith(".mpe")) {
                    payloadHashes.put(name, Sbom.sha256(zip.getInputStream(entry).readAllBytes()));
                }
            }
        }

        ResolvedComponentResult runtimeRoot = getRuntimeGraph().get();
        SortedMap<String, Sbom.Node> runtimeNodes = Sbom.walk(runtimeRoot);
        List<Sbom.OwnedFile> bundled = bundledLibraries(runtimeNodes);
        requireExplained(bundleName, bundleFiles, payloadHashes.keySet(), bundled);

        List<File> graphFiles = new ArrayList<>(getPayloadGraphs().getFiles());
        graphFiles.sort(Comparator.comparing(File::getPath));
        List<Sbom.Graph> graphs = new ArrayList<>();
        SortedSet<String> described = new TreeSet<>();
        for (File file : graphFiles) {
            Sbom.Graph graph = Sbom.readGraph(file);
            graphs.add(graph);
            described.add(graph.payload());
        }
        if (!described.equals(payloadHashes.keySet())) {
            throw new GradleException(bundleName + " carries the payloads " + named(payloadHashes.keySet())
                    + ", and the extension projects the Morphe plugin dexes describe " + named(described)
                    + ". The SBOM can't say what the difference is made of.");
        }

        Components components = new Components(version);
        String runtimeRootKey = Sbom.key(runtimeRoot.getId());
        SortedSet<String> carried = new TreeSet<>(Set.of(runtimeRootKey));
        Map<String, List<Sbom.Hashed>> bundledHashes = new TreeMap<>();
        for (Sbom.OwnedFile library : bundled) {
            carried.add(library.owner());
            bundledHashes.computeIfAbsent(library.owner(), key -> new ArrayList<>())
                    .add(new Sbom.Hashed(library.file().getName(), Sbom.sha256(library.file())));
        }
        components.add(runtimeNodes, carried, bundleName, bundledHashes);
        SortedSet<String> bundleDependsOn = new TreeSet<>(Set.of(ref(Sbom.node(runtimeNodes, runtimeRootKey))));
        for (Sbom.Graph graph : graphs) {
            SortedSet<String> listed = new TreeSet<>();
            for (Sbom.Node node : graph.nodes().values()) {
                if (!node.isModule() || graph.artifacts().containsKey(node.key)) listed.add(node.key);
            }
            components.add(graph.nodes(), listed, graph.payload(), graph.artifacts());
            Component payload = new Component(graph.payload(), "file", null, graph.payload(), version, null);
            payload.hash = payloadHashes.get(graph.payload());
            payload.carriers.add(bundleName);
            payload.dependsOn.add(ref(Sbom.node(graph.nodes(), graph.root())));
            components.found.put(graph.payload(), payload);
            bundleDependsOn.add(graph.payload());
        }

        Sbom.writeLines(getOutput().get().getAsFile(),
                List.of(Sbom.json(document(bundleName, bundleHash, components.found.values(), bundleDependsOn))));
    }

    /** The runtime classpath's libraries the plugin's jar task puts in the bundle, as it picks them. */
    private List<Sbom.OwnedFile> bundledLibraries(Map<String, Sbom.Node> runtimeNodes) {
        Set<String> provided = getProvidedModules().get();
        List<Sbom.OwnedFile> bundled = new ArrayList<>();
        for (Sbom.OwnedFile library : Sbom.OwnedFile.read(getRuntimeArtifacts().get())) {
            Sbom.Node node = runtimeNodes.get(library.owner());
            if (node == null) {
                throw new GradleException("The runtime classpath has an artifact of " + library.owner()
                        + ", which its graph doesn't reach.");
            }
            if (!provided.contains(node.group + ":" + node.name)) bundled.add(library);
        }
        return bundled;
    }

    /** Stops on a file in the bundle nothing accounts for, and on a library it holds nothing of. */
    private void requireExplained(String bundleName, Set<String> bundleFiles, Set<String> payloads,
                                  List<Sbom.OwnedFile> bundled) throws IOException {
        Set<String> explained = new HashSet<>(GENERATED);
        explained.addAll(payloads);
        for (File root : getOwnOutput().getFiles()) {
            if (root.isDirectory()) explained.addAll(Sbom.filesUnder(root));
        }
        SortedMap<String, Boolean> carried = new TreeMap<>();
        for (Sbom.OwnedFile library : bundled) {
            Set<String> names = new HashSet<>(Sbom.entryNames(library.file()));
            names.removeAll(GENERATED);
            explained.addAll(names);
            carried.merge(library.owner(), names.stream().anyMatch(bundleFiles::contains), Boolean::logicalOr);
        }
        List<String> unexplained = bundleFiles.stream().filter(file -> !explained.contains(file)).toList();
        if (!unexplained.isEmpty()) {
            throw new GradleException(bundleName + " carries "
                    + String.join(", ", unexplained.subList(0, Math.min(5, unexplained.size())))
                    + (unexplained.size() > 5 ? " and " + (unexplained.size() - 5) + " more" : "")
                    + ", which neither the patch module's own output nor a library the SBOM lists provides. "
                    + "The Morphe plugin bundled something this SBOM would leave out.");
        }
        List<String> absent = carried.keySet().stream().filter(key -> !carried.get(key)).toList();
        if (!absent.isEmpty()) {
            throw new GradleException("The SBOM would list " + String.join(", ", absent) + " as carried by "
                    + bundleName + ", but the bundle holds none of their files.");
        }
    }

    private Map<String, Object> document(String bundleName, String bundleHash, Collection<Component> components,
                                         SortedSet<String> bundleDependsOn) {
        List<Object> dependencies = new ArrayList<>();
        dependencies.add(object("ref", bundleName, "dependsOn", bundleDependsOn));
        for (Component component : components) {
            dependencies.add(object("ref", component.ref, "dependsOn", component.dependsOn));
        }
        byte[] serial = ("hushpinterest:" + bundleName + ":" + bundleHash).getBytes(StandardCharsets.UTF_8);
        return object(
                "bomFormat", "CycloneDX",
                "specVersion", "1.6",
                "serialNumber", "urn:uuid:" + UUID.nameUUIDFromBytes(serial),
                "version", 1,
                "metadata", object(
                        "timestamp", Instant.ofEpochSecond(getEpochSeconds().get()).toString(),
                        "tools", object("components", List.of(object(
                                "type", "application", "name", "Gradle", "version", getGradleVersion().get()))),
                        "component", object(
                                "type", "file",
                                "bom-ref", bundleName,
                                "name", bundleName,
                                "version", getBundleVersion().get(),
                                "hashes", List.of(sha(bundleHash)),
                                "externalReferences", List.of(object("type", "vcs", "url", getSourceUrl().get()))),
                        "properties", List.of(
                                property("hushpinterest:covers",
                                        "What " + bundleName + " carries: the patch classes and the libraries the "
                                                + "Morphe plugin bundles with them (:patches runtimeClasspath less "
                                                + "every module :patches patcherProvidedClasspath holds), and what "
                                                + "each extension payload is dexed from (its releaseRuntimeClasspath, "
                                                + "which R8 is given as program input)."),
                                property("hushpinterest:leaves-out",
                                        "The Morphe patcher, smali and everything they bring, which the Manager or "
                                                + "CLI that loads the bundle supplies; compile-only libraries; test "
                                                + "and lint graphs; and the build's own plugins and tools."))),
                "components", components.stream().map(Component::describe).toList(),
                "dependencies", dependencies);
    }

    private static String ref(Sbom.Node node) {
        return node.isModule() ? Sbom.purl(node.group, node.name, node.version) : "project" + node.name;
    }

    private static String named(Set<String> payloads) {
        return payloads.isEmpty() ? "(none)" : String.join(", ", payloads);
    }

    private static Map<String, Object> property(String name, String value) {
        return object("name", name, "value", value);
    }

    private static Map<String, Object> sha(String content) {
        return object("alg", "SHA-256", "content", content);
    }

    /** A JSON object with its names in the order given. */
    private static Map<String, Object> object(Object... namesAndValues) {
        Map<String, Object> object = new LinkedHashMap<>();
        for (int at = 0; at < namesAndValues.length; at += 2) {
            object.put((String) namesAndValues[at], namesAndValues[at + 1]);
        }
        return object;
    }
}
