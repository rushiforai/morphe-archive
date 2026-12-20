/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Gboard's words, as files in its own data folder:
 * - files/personal/userhistory: the words it learned from your typing (one .dict per language);
 * - files/personal: the personal dictionary per language, the words you told it to forget, the learned
 *   next-word model;
 * - databases/PersonalDictionary.db: the personal dictionary list the settings screen shows.
 * A backup is those files in a zip with the same paths, so a restore puts each one back where Gboard reads it.
 */
public final class GboardWords {
    /** First entry of every backup; a zip without it is not ours and is refused. */
    private static final String MARKER = "jigar-gboard-words.txt";
    private static final String[] FOLDERS = {"files/personal", "databases"};
    private static final String DATABASE = "databases/PersonalDictionary.db";

    private GboardWords() {}

    /** Writes the backup; returns how many files went in. */
    public static int backup(Context context, OutputStream out) throws IOException {
        File root = context.getDataDir();
        List<String> paths = new ArrayList<>();
        collect(new File(root, "files/personal"), "files/personal", paths);
        for (String suffix : new String[]{"", "-journal", "-wal", "-shm"}) {
            if (new File(root, DATABASE + suffix).isFile()) paths.add(DATABASE + suffix);
        }
        if (paths.isEmpty()) return 0;
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            zip.putNextEntry(new ZipEntry(MARKER));
            zip.write(("Gboard learned words and personal dictionary, saved by Jigar Morphe from "
                    + context.getPackageName() + "\n").getBytes("UTF-8"));
            zip.closeEntry();
            byte[] chunk = new byte[16384];
            for (String path : paths) {
                zip.putNextEntry(new ZipEntry(path));
                try (InputStream in = new FileInputStream(new File(root, path))) {
                    for (int read; (read = in.read(chunk)) > 0; ) zip.write(chunk, 0, read);
                }
                zip.closeEntry();
            }
        }
        return paths.size();
    }

    /** Puts the backup's files back; returns how many, or -1 when the file is not a Jigar Gboard backup. */
    public static int restore(Context context, InputStream in) throws IOException {
        File root = context.getDataDir();
        File staging = new File(context.getCacheDir(), "jigar-words-restore");
        delete(staging);
        int count = 0;
        boolean marked = false;
        byte[] chunk = new byte[16384];
        try (ZipInputStream zip = new ZipInputStream(in)) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                String name = entry.getName();
                if (MARKER.equals(name)) {
                    marked = true;
                    continue;
                }
                if (entry.isDirectory() || !allowed(name)) continue;
                File target = new File(staging, name);
                target.getParentFile().mkdirs();
                try (OutputStream file = new FileOutputStream(target)) {
                    for (int read; (read = zip.read(chunk)) > 0; ) file.write(chunk, 0, read);
                }
                count++;
            }
        }
        if (!marked || count == 0) {
            delete(staging);
            return marked ? 0 : -1;
        }
        // The whole backup was read before anything is replaced, so a broken file leaves Gboard's words untouched.
        for (String folder : FOLDERS) {
            File from = new File(staging, folder);
            if (!from.isDirectory()) continue;
            if (folder.equals("files/personal")) delete(new File(root, folder));
            else for (String suffix : new String[]{"", "-journal", "-wal", "-shm"}) new File(root, DATABASE + suffix).delete();
            move(from, new File(root, folder));
        }
        delete(staging);
        return count;
    }

    private static boolean allowed(String name) {
        if (name.contains("..") || name.startsWith("/")) return false;
        return name.startsWith("files/personal/") || name.startsWith(DATABASE);
    }

    private static void collect(File dir, String prefix, List<String> out) {
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File child : children) {
            String path = prefix + "/" + child.getName();
            if (child.isDirectory()) collect(child, path, out);
            else out.add(path);
        }
    }

    private static void move(File from, File to) throws IOException {
        if (from.isDirectory()) {
            to.mkdirs();
            File[] children = from.listFiles();
            if (children != null) for (File child : children) move(child, new File(to, child.getName()));
            return;
        }
        to.getParentFile().mkdirs();
        if (from.renameTo(to)) return;
        try (InputStream in = new FileInputStream(from); OutputStream out = new FileOutputStream(to)) {
            byte[] chunk = new byte[16384];
            for (int read; (read = in.read(chunk)) > 0; ) out.write(chunk, 0, read);
        }
    }

    private static void delete(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) delete(child);
        file.delete();
    }
}
