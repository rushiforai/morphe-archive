/*
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 */
package app.hushpinterest.bundle;

import org.gradle.api.GradleException;
import org.gradle.api.artifacts.component.ComponentIdentifier;
import org.gradle.api.artifacts.component.ModuleComponentIdentifier;
import org.gradle.api.artifacts.component.ProjectComponentIdentifier;
import org.gradle.api.artifacts.result.DependencyResult;
import org.gradle.api.artifacts.result.ResolvedComponentResult;
import org.gradle.api.artifacts.result.ResolvedDependencyResult;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** What the SBOM and dependency report tasks share: reading resolved graphs, and writing them down. */
public final class Sbom {
    private Sbom() {
    }

    /** A component of a resolved graph, keyed the way the graph files name it. */
    static final class Node {
        final String key;
        final String kind;
        final String group;
        final String name;
        final String version;
        final SortedSet<String> dependsOn = new TreeSet<>();

        Node(String key, String kind, String group, String name, String version) {
            this.key = key;
            this.kind = kind;
            this.group = group;
            this.name = name;
            this.version = version;
        }

        boolean isModule() {
            return kind.equals("module");
        }
    }

    /** An artifact and the component it belongs to, as a task input holds it: "&lt;key&gt;\t&lt;path&gt;". */
    record OwnedFile(String owner, File file) {
        static List<OwnedFile> read(List<String> lines) {
            List<OwnedFile> files = new ArrayList<>();
            for (String line : lines) {
                int tab = line.indexOf('\t');
                files.add(new OwnedFile(line.substring(0, tab), new File(line.substring(tab + 1))));
            }
            return files;
        }
    }

    /** A file as the SBOM names it. */
    record Hashed(String name, String sha256) {
    }

    /**
     * One resolved graph as a graph file holds it: payload, root and components, with the artifacts
     * the dex step or the jar is given by the component that owns them.
     */
    record Graph(String payload, String root, SortedMap<String, Node> nodes, SortedMap<String, List<Hashed>> artifacts) {
    }

    public static String key(ComponentIdentifier id) {
        if (id instanceof ModuleComponentIdentifier module) {
            return module.getGroup() + ":" + module.getModule() + ":" + module.getVersion();
        }
        if (id instanceof ProjectComponentIdentifier project) return "project " + project.getProjectPath();
        throw unnameable(id);
    }

    private static GradleException unnameable(ComponentIdentifier id) {
        return new GradleException("The SBOM can't name " + id.getDisplayName() + ", a "
                + id.getClass().getSimpleName() + ".");
    }

    /**
     * Every component the graph reaches from its root, with the ones each depends on directly.
     * A constraint edge brings no component of its own, so it's not followed. A dependency that
     * didn't resolve stops the build: the SBOM can't say what it would have been.
     */
    static SortedMap<String, Node> walk(ResolvedComponentResult root) {
        SortedMap<String, Node> nodes = new TreeMap<>();
        ArrayDeque<ResolvedComponentResult> queue = new ArrayDeque<>(List.of(root));
        while (!queue.isEmpty()) {
            ResolvedComponentResult component = queue.removeFirst();
            String key = key(component.getId());
            if (nodes.containsKey(key)) continue;
            Node node;
            if (component.getId() instanceof ModuleComponentIdentifier module) {
                node = new Node(key, "module", module.getGroup(), module.getModule(), module.getVersion());
            } else if (component.getId() instanceof ProjectComponentIdentifier project) {
                node = new Node(key, "project", "", project.getProjectPath(), "");
            } else {
                throw unnameable(component.getId());
            }
            nodes.put(key, node);
            for (DependencyResult dependency : component.getDependencies()) {
                if (dependency.isConstraint()) continue;
                if (!(dependency instanceof ResolvedDependencyResult resolved)) {
                    throw new GradleException(dependency.getRequested().getDisplayName() + " did not resolve for "
                            + key + ", so the SBOM can't say what it is.");
                }
                node.dependsOn.add(key(resolved.getSelected().getId()));
                queue.addLast(resolved.getSelected());
            }
        }
        return nodes;
    }

    static Node node(Map<String, Node> nodes, String key) {
        Node node = nodes.get(key);
        if (node == null) throw new GradleException("The resolved graph names " + key + " and doesn't hold it.");
        return node;
    }

    /** The listed components a component reaches, looking through the ones left out of the SBOM. */
    static SortedSet<String> listedDependsOn(Map<String, Node> nodes, Set<String> listed, String from) {
        SortedSet<String> found = new TreeSet<>();
        Set<String> seen = new HashSet<>(Set.of(from));
        ArrayDeque<String> queue = new ArrayDeque<>(node(nodes, from).dependsOn);
        while (!queue.isEmpty()) {
            String next = queue.removeFirst();
            if (!seen.add(next)) continue;
            if (listed.contains(next)) {
                found.add(next);
            } else if (nodes.containsKey(next)) {
                queue.addAll(nodes.get(next).dependsOn);
            }
        }
        return found;
    }

    private static MessageDigest sha256() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static String sha256(byte[] bytes) {
        return HexFormat.of().formatHex(sha256().digest(bytes));
    }

    public static String sha256(File file) throws IOException {
        MessageDigest digest = sha256();
        try (InputStream input = Files.newInputStream(file.toPath())) {
            byte[] buffer = new byte[1 << 16];
            for (int read = input.read(buffer); read >= 0; read = input.read(buffer)) digest.update(buffer, 0, read);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /** Every file under a folder, by its path from there. */
    static Set<String> filesUnder(File folder) throws IOException {
        Path root = folder.toPath();
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .map(path -> root.relativize(path).toString().replace(File.separatorChar, '/'))
                    .collect(Collectors.toSet());
        }
    }

    /** The files an artifact holds, by the path they'd have inside the bundle. */
    static Set<String> entryNames(File artifact) throws IOException {
        if (artifact.isDirectory()) return filesUnder(artifact);
        try (ZipFile zip = new ZipFile(artifact)) {
            return Collections.list(zip.entries()).stream().filter(entry -> !entry.isDirectory())
                    .map(ZipEntry::getName).collect(Collectors.toSet());
        }
    }

    /** A purl segment, percent-encoded outside the characters the purl spec leaves as they are. */
    private static String purlSegment(String text) {
        StringBuilder segment = new StringBuilder();
        for (byte signed : text.getBytes(StandardCharsets.UTF_8)) {
            int c = signed & 0xff;
            boolean plain = c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9'
                    || c == '.' || c == '-' || c == '_' || c == '~';
            if (plain) segment.append((char) c);
            else segment.append(String.format("%%%02X", c));
        }
        return segment.toString();
    }

    static String purl(String group, String name, String version) {
        return "pkg:maven/" + purlSegment(group) + "/" + purlSegment(name) + "@" + purlSegment(version);
    }

    /** Writes the lines, each ended by a newline, making the folder they go in. */
    static void writeLines(File file, Collection<String> lines) throws IOException {
        Files.createDirectories(file.toPath().getParent());
        Files.writeString(file.toPath(), String.join("\n", lines) + "\n");
    }

    static void writeGraph(File file, String payload, String root, Map<String, Node> nodes, List<OwnedFile> artifacts)
            throws IOException {
        List<String> lines = new ArrayList<>(List.of("payload\t" + payload, "root\t" + root));
        for (Node node : nodes.values()) {
            lines.add(String.join("\t", "node", node.key, node.kind, node.group, node.name, node.version));
            for (String target : node.dependsOn) lines.add(String.join("\t", "edge", node.key, target));
        }
        List<OwnedFile> sorted = new ArrayList<>(artifacts);
        sorted.sort(Comparator.comparing(OwnedFile::owner).thenComparing(artifact -> artifact.file().getName()));
        for (OwnedFile artifact : sorted) {
            lines.add(String.join("\t", "artifact", artifact.owner(), artifact.file().getName(), sha256(artifact.file())));
        }
        writeLines(file, lines);
    }

    static Graph readGraph(File file) throws IOException {
        String payload = null;
        String root = null;
        SortedMap<String, Node> nodes = new TreeMap<>();
        List<String[]> edges = new ArrayList<>();
        SortedMap<String, List<Hashed>> artifacts = new TreeMap<>();
        for (String line : Files.readAllLines(file.toPath())) {
            if (line.isEmpty()) continue;
            String[] fields = line.split("\t", -1);
            switch (fields[0]) {
                case "payload" -> payload = fields[1];
                case "root" -> root = fields[1];
                case "node" -> nodes.put(fields[1], new Node(fields[1], fields[2], fields[3], fields[4], fields[5]));
                case "edge" -> edges.add(fields);
                case "artifact" -> artifacts.computeIfAbsent(fields[1], owner -> new ArrayList<>())
                        .add(new Hashed(fields[2], fields[3]));
                default -> throw new GradleException(file + " has a line the SBOM task doesn't read: " + line);
            }
        }
        for (String[] edge : edges) node(nodes, edge[1]).dependsOn.add(edge[2]);
        if (payload == null) throw new GradleException(file + " names no payload.");
        if (root == null) throw new GradleException(file + " names no root.");
        return new Graph(payload, root, nodes, artifacts);
    }

    private static void quote(StringBuilder out, String text) {
        out.append('"');
        for (int at = 0; at < text.length(); at++) {
            char ch = text.charAt(at);
            if (ch == '\\') out.append("\\\\");
            else if (ch == '"') out.append("\\\"");
            else if (ch == '\n') out.append("\\n");
            else if (ch < 0x20 || ch > 0x7e) out.append(String.format("\\u%04x", (int) ch));
            else out.append(ch);
        }
        out.append('"');
    }

    /** JSON in the order the maps were built, two spaces a level, ASCII only. */
    static String json(Object value) {
        StringBuilder out = new StringBuilder();
        json(out, value, "");
        return out.toString();
    }

    private static void json(StringBuilder out, Object value, String indent) {
        if (value == null || value instanceof Number || value instanceof Boolean) {
            out.append(value);
        } else if (value instanceof String text) {
            quote(out, text);
        } else if (value instanceof Map<?, ?> map) {
            items(out, map.entrySet(), '{', '}', indent);
        } else if (value instanceof Iterable<?> list) {
            items(out, list, '[', ']', indent);
        } else {
            throw new GradleException("The SBOM can't hold a " + value.getClass().getSimpleName() + ".");
        }
    }

    private static void items(StringBuilder out, Iterable<?> items, char open, char close, String indent) {
        Iterator<?> each = items.iterator();
        out.append(open);
        if (each.hasNext()) {
            String inner = indent + "  ";
            do {
                Object item = each.next();
                out.append('\n').append(inner);
                if (item instanceof Map.Entry<?, ?> entry) {
                    quote(out, entry.getKey().toString());
                    out.append(": ");
                    json(out, entry.getValue(), inner);
                } else {
                    json(out, item, inner);
                }
                if (each.hasNext()) out.append(',');
            } while (each.hasNext());
            out.append('\n').append(indent);
        }
        out.append(close);
    }
}
