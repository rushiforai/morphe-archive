package tools.phase1;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The private work space of one run and the no-clobber publication of its only output. Work space and the
 * unpublished output live in one private directory next to the output path, on the same filesystem, and are
 * removed on every exit.
 */
final class Output implements AutoCloseable {
    /** A path that this tool will not use: not an expected rejection, a usage error. */
    static final class Unusable extends Exception {
        private static final long serialVersionUID = 1L;

        Unusable(String message) {
            super(message);
        }
    }

    private static final Set<PosixFilePermission> SHARED = Set.of(
            PosixFilePermission.GROUP_READ, PosixFilePermission.GROUP_WRITE, PosixFilePermission.GROUP_EXECUTE,
            PosixFilePermission.OTHERS_READ, PosixFilePermission.OTHERS_WRITE, PosixFilePermission.OTHERS_EXECUTE);

    private static final String USER = System.getProperty("user.name");

    final Path out;
    final Path work;

    private Output(Path out, Path work) {
        this.out = out;
        this.work = work;
    }

    /**
     * Requires an absent output path in a private directory of the user, reached without symlinks or
     * {@code ..} through trusted directories (see {@link #trusted}), then creates the private work directory
     * next to it. Missing directories are created private, only after every existing component was checked.
     */
    static Output open(Path requested) throws Mg1, Unusable, IOException {
        Path out = plain(requested.toAbsolutePath());
        Path parent = out.getParent();
        if (parent == null) throw new Unusable("The output needs a parent directory");

        List<Path> missing = new ArrayList<>();
        Path prefix = parent.getRoot();
        trusted(prefix);
        for (Path name : parent) {
            prefix = prefix.resolve(name);
            if (!missing.isEmpty() || !Files.exists(prefix, LinkOption.NOFOLLOW_LINKS)) {
                if (Files.isSymbolicLink(prefix)) throw new Unusable("The output directory path contains a symlink");
                missing.add(prefix);
            } else {
                trusted(prefix);
            }
        }
        requireAbsent(out);
        for (Path directory : missing) {
            Files.createDirectory(directory, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
        }
        controlled(parent);
        Path work = Files.createTempDirectory(parent, ".phase1-");
        return new Output(out, work);
    }

    /** The absolute path without {@code .} components; a {@code ..} component is refused, not resolved. */
    private static Path plain(Path absolute) throws Unusable {
        Path path = absolute.getRoot();
        for (Path name : absolute) {
            if (name.toString().equals("..")) throw new Unusable("The path contains ..");
            if (!name.toString().equals(".")) path = path.resolve(name);
        }
        return path;
    }

    /** {@code output/exists} unless nothing, not even a dangling symlink, is at the path. */
    static void requireAbsent(Path out) throws Mg1 {
        if (Files.exists(out, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(out)) throw new Mg1("output", "exists", 0, 1);
    }

    /**
     * A real directory, not a symlink, that only the user or root can change: owned by the user or root,
     * writable by the group only if it is the user's own group, never writable by others unless it is a
     * sticky directory of root, such as /tmp.
     */
    private static void trusted(Path directory) throws Unusable, IOException {
        PosixFileAttributes attributes = Files.readAttributes(directory, PosixFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        if (attributes.isSymbolicLink()) throw new Unusable("The path contains a symlink: " + directory);
        if (!attributes.isDirectory()) throw new Unusable("The path contains a non-directory: " + directory);
        int mode = (Integer) Files.getAttribute(directory, "unix:mode", LinkOption.NOFOLLOW_LINKS);
        boolean root = attributes.owner().getName().equals("root");
        boolean sticky = (mode & 01000) != 0;
        if (!root && !attributes.owner().getName().equals(USER)) throw new Unusable("The path contains a directory of another user: " + directory);
        if (attributes.permissions().contains(PosixFilePermission.GROUP_WRITE) && !attributes.group().getName().equals(USER) && !(root && sticky)) {
            throw new Unusable("The path contains a directory writable by another group: " + directory);
        }
        if (attributes.permissions().contains(PosixFilePermission.OTHERS_WRITE) && !(root && sticky)) {
            throw new Unusable("The path contains a directory writable by others: " + directory);
        }
    }

    /** The directory is a real directory of the user that no one else can use. */
    private static void controlled(Path parent) throws Unusable, IOException {
        if (!parent.toRealPath().equals(parent)) throw new Unusable("The output directory path contains a symlink");
        if (!Files.isDirectory(parent, LinkOption.NOFOLLOW_LINKS)) throw new Unusable("The output parent is not a directory");
        var user = parent.getFileSystem().getUserPrincipalLookupService().lookupPrincipalByName(System.getProperty("user.name"));
        if (!Files.getOwner(parent, LinkOption.NOFOLLOW_LINKS).equals(user)) throw new Unusable("The output directory belongs to another user");
        Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(parent, LinkOption.NOFOLLOW_LINKS);
        if (permissions.stream().anyMatch(SHARED::contains)) throw new Unusable("The output directory is not private");
    }

    /**
     * The plain absolute path of {@code source}, a regular file that only the user or root can change,
     * reached without symlinks or {@code ..} through trusted directories (see {@link #trusted}).
     */
    static Path trustedFile(Path source) throws Unusable, IOException {
        Path path = plain(source.toAbsolutePath());
        Path parent = path.getParent();
        if (parent == null) throw new Unusable("Not a regular file: " + source);
        Path prefix = parent.getRoot();
        trusted(prefix);
        for (Path component : parent) {
            prefix = prefix.resolve(component);
            if (!Files.exists(prefix, LinkOption.NOFOLLOW_LINKS)) throw new Unusable("Not a regular file: " + source);
            trusted(prefix);
        }
        PosixFileAttributes attributes;
        try {
            attributes = Files.readAttributes(path, PosixFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        } catch (java.nio.file.NoSuchFileException e) {
            throw new Unusable("Not a regular file: " + source);
        }
        if (attributes.isSymbolicLink() || !attributes.isRegularFile()) throw new Unusable("Not a regular file (symlinks are refused): " + source);
        String owner = attributes.owner().getName();
        if (!owner.equals(USER) && !owner.equals("root")) throw new Unusable("The file belongs to another user: " + source);
        if (attributes.permissions().contains(PosixFilePermission.OTHERS_WRITE)
                || attributes.permissions().contains(PosixFilePermission.GROUP_WRITE) && !attributes.group().getName().equals(USER)) {
            throw new Unusable("The file is writable by others: " + source);
        }
        return path;
    }

    /**
     * A private read-only copy of the bytes of {@code source}, a trusted file (see {@link #trustedFile}), in
     * a new file of the work directory. The source is opened without following links and never changed.
     */
    Path snapshot(Path source, String name) throws Unusable, IOException {
        Path path = trustedFile(source);
        Path copy = work.resolve(name);
        try (InputStream in = Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS);
                OutputStream to = Files.newOutputStream(copy, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            in.transferTo(to);
        }
        Files.setPosixFilePermissions(copy, PosixFilePermissions.fromString("r--------"));
        return copy;
    }

    Path unpublished() {
        return work.resolve("output.apk");
    }

    Path patcherWork() throws IOException {
        return Files.createDirectory(work.resolve("patcher"));
    }

    /**
     * Verifies the written APK, hashes it and removes everything else of the work directory, then publishes
     * it with a hard link that never replaces an existing file, and removes the work directory. If anything
     * fails after the link, the published file is removed again, but only while it is still this output.
     *
     * @return The SHA-256 of the published output.
     */
    String publish(Phase1DexVerifier verifier) throws Mg1, IOException {
        Path temp = unpublished();
        if (!Files.isRegularFile(temp, LinkOption.NOFOLLOW_LINKS)) throw new Mg1("output", "integrity", 1, 0);
        try {
            verifier.verifyApkFile(temp.toFile());
        } catch (Phase1DexVerifier.Failure e) {
            throw new Mg1("output", "integrity", 1, 0);
        }
        String sha256 = Preflight.sha256(temp);
        try (Stream<Path> children = Files.list(work)) {
            for (Path child : children.toList()) if (!child.equals(temp)) deleteTree(child);
        }
        Object key = Files.readAttributes(temp, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS).fileKey();
        if (key == null) throw new IOException("The filesystem gives no file identity to check publication against");

        try {
            Files.createLink(out, temp);
        } catch (FileAlreadyExistsException e) {
            throw new Mg1("output", "exists", 0, 1);
        }
        try {
            Files.delete(temp);
            Files.delete(work);
        } catch (IOException | RuntimeException e) {
            unpublish(key, e);
            throw e;
        }
        return sha256;
    }

    /** Removes the published output after a failure, unless another file took its place. */
    private void unpublish(Object key, Exception cause) {
        try {
            if (Files.exists(out, LinkOption.NOFOLLOW_LINKS)
                    && key.equals(Files.readAttributes(out, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS).fileKey())) {
                Files.delete(out);
            }
        } catch (IOException e) {
            cause.addSuppressed(e);
        }
    }

    /** Removes the work directory and everything in it. */
    @Override
    public void close() throws IOException {
        deleteTree(work);
    }

    static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root, LinkOption.NOFOLLOW_LINKS)) return;
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path directory, IOException e) throws IOException {
                if (e != null) throw e;
                Files.delete(directory);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
