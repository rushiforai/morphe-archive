package local.privatecar;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Waze owns the skin directory. Only the private copies are authoritative. */
final class CarFiles {
    final File storage, skins;

    CarFiles(File storage, File skins) {
        this.storage = storage;
        this.skins = skins;
    }

    private static boolean valid(String name) {
        return name.matches("pc_[a-f0-9]{32}_(model\\.obj|texture_normal\\.png)");
    }

    boolean available(String name) {
        return valid(name) && (new File(storage, name).length() > 0 ||
                new File(skins, name).length() > 0);
    }

    void prepare(String name) throws IOException {
        if (!valid(name)) throw new IOException("Invalid car asset name");
        File source = new File(storage, name);
        File target = new File(skins, name);
        // Adopt surviving v1.0/1.1 imports before relying on the skin cache.
        if (source.length() == 0) copy(target, source);
        // Names are unique per import, so a replacement never reuses a cached name.
        if (target.length() != source.length()) copy(source, target);
    }

    private static void copy(File source, File target) throws IOException {
        if (!source.isFile() || source.length() == 0) throw new IOException("Missing car asset");
        File dir = target.getParentFile();
        Files.createDirectories(dir.toPath());
        File temp = File.createTempFile("pc_", ".tmp", dir);
        try {
            Files.copy(source.toPath(), temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            temp.delete();
        }
    }

    void remove(String name) {
        if (!valid(name)) return;
        new File(storage, name).delete();
        new File(skins, name).delete();
    }
}
