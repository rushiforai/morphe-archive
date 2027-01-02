package io.github.kelsios.artistfix;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Copies a folder so that there is either all of it or nothing. Pure Java. */
final class FileCopy {

    private FileCopy() {
    }

    static void copyAll(File from, File to) throws IOException {
        File unfinished = new File(to.getParentFile(), to.getName() + ".tmp");
        delete(unfinished);
        try {
            copy(from, unfinished);
            Files.move(unfinished.toPath(), to.toPath(), StandardCopyOption.ATOMIC_MOVE);
        } finally {
            delete(unfinished);
        }
    }

    private static void copy(File from, File to) throws IOException {
        File[] inside = from.listFiles();
        if (inside == null) {
            Files.copy(from.toPath(), to.toPath());
            return;
        }
        Files.createDirectories(to.toPath());
        for (File file : inside) {
            // Left over from an interrupted write.
            if (!file.getName().endsWith(".tmp")) {
                copy(file, new File(to, file.getName()));
            }
        }
    }

    private static void delete(File file) {
        File[] inside = file.listFiles();
        for (File f : inside == null ? new File[0] : inside) {
            delete(f);
        }
        file.delete();
    }
}
