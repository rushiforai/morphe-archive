import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Fails when the committed extension dex is missing a class its Java sources define.
 *
 * <p>Gradle can leave {@code dexBuilder} up to date after new sources land, so
 * {@code syncExtension} happily copies a dex that predates them: the patch bundle then ships
 * without the runtime class the Kotlin side injects calls to, and the only symptom is a
 * {@code NoClassDefFoundError} on a phone. Comparing the sources against the dex catches that at
 * build time.
 *
 * <p>Usage: {@code java tools/bindings/ExtensionDexCoverage.java <java-source-root> <extension.rve>}
 */
public final class ExtensionDexCoverage {

    /** The package a source file declares, which need not match the directory it sits in. */
    private static final Pattern PACKAGE = Pattern.compile("(?m)^\\s*package\\s+([\\w.$]+)\\s*;");

    /** A declaration that starts a type at column 0, i.e. a top-level one. */
    private static final Pattern TOP_LEVEL_TYPE = Pattern.compile(
            "^(?:public\\s+|final\\s+|abstract\\s+|sealed\\s+|non-sealed\\s+|strictfp\\s+)*"
                    + "(?:class|interface|enum|record)\\s+([A-Za-z_$][A-Za-z0-9_$]*)");

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("usage: ExtensionDexCoverage <java-source-root> <extension.rve>");
            System.exit(2);
        }
        Path sourceRoot = Path.of(args[0]);
        Path dexFile = Path.of(args[1]);
        if (!Files.isDirectory(sourceRoot)) {
            System.err.println("Error: extension Java source root not found: " + sourceRoot);
            System.exit(2);
        }
        if (!Files.isRegularFile(dexFile)) {
            System.err.println("Error: extension dex not found: " + dexFile);
            System.exit(2);
        }

        // Dex stores each type as its descriptor, so a byte search is exact and needs no parser.
        String dexText = new String(Files.readAllBytes(dexFile), StandardCharsets.ISO_8859_1);

        List<Path> sources;
        try (Stream<Path> walk = Files.walk(sourceRoot)) {
            sources = walk.filter(path -> path.toString().endsWith(".java"))
                    .sorted(Comparator.comparing(Path::toString))
                    .toList();
        }

        List<String> missing = new ArrayList<>();
        for (Path source : sources) {
            String relative = sourceRoot.relativize(source).toString().replace('\\', '/');
            String fileName = relative.substring(relative.lastIndexOf('/') + 1);
            if (fileName.equals("package-info.java") || fileName.equals("module-info.java")) {
                continue;
            }
            String packagePath = packagePath(source);
            for (String type : topLevelTypes(source, fileName.substring(0, fileName.length() - 5))) {
                String descriptor = "L" + (packagePath.isEmpty() ? "" : packagePath + "/") + type + ";";
                if (!dexText.contains(descriptor)) {
                    missing.add(descriptor + "  (" + relative + ")");
                }
            }
        }

        if (missing.isEmpty()) {
            System.out.println("ok: extension dex defines every class of the " + sources.size()
                    + " Java sources");
            return;
        }
        System.err.println("Error: " + dexFile + " is missing " + missing.size()
                + " class(es) its Java sources define:");
        for (String entry : missing) {
            System.err.println("  " + entry);
        }
        System.err.println("       A stale dex can also mean Gradle skipped dexing: delete");
        System.err.println("       extension/extensions/extension/build/{intermediates/project_dex_archive,"
                + "morphe} and rerun ./tools/build-extension.sh --update.");
        System.exit(1);
    }

    /**
     * The declared package as a descriptor path. Reading the declaration is what makes the check
     * correct for sources that were moved into a subdirectory without a package rewrite.
     */
    private static String packagePath(Path source) throws IOException {
        Matcher matcher = PACKAGE.matcher(Files.readString(source, StandardCharsets.UTF_8));
        return matcher.find() ? matcher.group(1).replace('.', '/') : "";
    }

    /**
     * The file's own type plus any other top-level type declared beside it, which a Java file may
     * hold (interfaces in particular). Nested types are reached through their outer class and are
     * skipped, which keeps the check about what the file defines.
     */
    private static List<String> topLevelTypes(Path source, String primaryName) throws IOException {
        List<String> names = new ArrayList<>();
        names.add(primaryName);
        int depth = 0;
        for (String line : Files.readAllLines(source, StandardCharsets.UTF_8)) {
            String trimmed = line.trim();
            boolean comment = trimmed.startsWith("//")
                    || trimmed.startsWith("*")
                    || trimmed.startsWith("/*");
            if (!comment && depth == 0) {
                Matcher matcher = TOP_LEVEL_TYPE.matcher(line);
                if (matcher.find()) {
                    String name = matcher.group(1);
                    if (!names.contains(name)) {
                        names.add(name);
                    }
                }
            }
            if (!comment) {
                depth += count(line, '{') - count(line, '}');
                if (depth < 0) {
                    depth = 0;
                }
            }
        }
        return names;
    }

    private static int count(String line, char target) {
        int total = 0;
        for (int index = 0; index < line.length(); index++) {
            if (line.charAt(index) == target) {
                total++;
            }
        }
        return total;
    }
}
