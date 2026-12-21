import app.morphe.patcher.patch.Patch;
import java.io.DataInputStream;
import java.lang.reflect.Modifier;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.TreeSet;
import java.util.jar.JarFile;

/** Build the Morphe v1 discovery index from the compiled bundle, without running patch code. */
public final class BuildPatchIndex {
    private static boolean exportsPatch(Class<?> owner) {
        return Arrays.stream(owner.getFields()).anyMatch(f ->
                Modifier.isStatic(f.getModifiers()) && Patch.class.isAssignableFrom(f.getType()))
            || Arrays.stream(owner.getMethods()).anyMatch(m ->
                Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 0
                    && Patch.class.isAssignableFrom(m.getReturnType()));
    }

    public static void main(String[] args) throws Exception {
        Path input = Path.of(args[0]);
        var owners = new TreeSet<String>();
        int major = 0;
        try (var jar = new JarFile(input.toFile());
             var loader = new URLClassLoader(new java.net.URL[]{input.toUri().toURL()},
                                            BuildPatchIndex.class.getClassLoader())) {
            for (var entry : jar.stream().toList()) {
                String path = entry.getName();
                if (!path.endsWith(".class") || path.startsWith("META-INF/")) continue;
                try (var data = new DataInputStream(jar.getInputStream(entry))) {
                    if (data.readInt() != 0xcafebabe) throw new IllegalArgumentException(path);
                    data.readUnsignedShort(); // minor
                    major = Math.max(major, data.readUnsignedShort());
                }
                String name = path.substring(0, path.length() - 6).replace('/', '.');
                if (exportsPatch(Class.forName(name, false, loader))) owners.add(name);
            }
        }
        if (owners.isEmpty()) throw new IllegalStateException("Bundle exports no patches");
        Files.writeString(Path.of(args[1]), "version=1\nmax-class-file-version=" + major
                + "\n" + String.join("\n", owners) + "\n");
    }
}
