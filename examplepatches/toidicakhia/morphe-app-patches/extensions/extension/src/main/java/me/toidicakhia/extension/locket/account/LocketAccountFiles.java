/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.account;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.StandardCopyOption;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Keeps one set of app data per account inside the app's private storage. A switch is only written
 * down here; {@link #applyPending} moves the files at the next start, before the app opens any
 * of them. Every step is a rename that can be repeated, so an interrupted switch is completed at
 * the start after.
 */
final class LocketAccountFiles {
    /** Folders that hold an account: login, databases, history and widget state. */
    static final String[] FOLDERS = {"shared_prefs", "files", "databases", "no_backup"};
    private static final String ROOT = "locket_accounts";
    private static final String INDEX = "index.json";
    private static final String PENDING = "pending.json";

    private final File dataDir;
    private final File root;

    LocketAccountFiles(File dataDir) {
        this.dataDir = dataDir;
        this.root = new File(dataDir, ROOT);
    }

    /** Locket Extra's own settings, logs, filters and font are shared by every account. */
    static boolean isShared(String folder, String name) {
        if ("shared_prefs".equals(folder)) {
            return name.startsWith("morphe_");
        }
        return "files".equals(folder) && (name.equals("logs") || name.equals("locket_luts")
                || name.startsWith("akira_custom_font"));
    }

    /** {"active": id, "accounts": [{"id", "uid", "name", "username"}]}; empty before first use. */
    JSONObject index() throws IOException, JSONException {
        JSONObject index = read(new File(root, INDEX));
        return index == null ? new JSONObject().put("active", "").put("accounts", new JSONArray()) : index;
    }

    void saveIndex(JSONObject index) throws IOException {
        write(new File(root, INDEX), index);
    }

    void requestSwitch(String from, String to, String widgetFriends) throws IOException, JSONException {
        if (!isId(from) || !isId(to) || from.equals(to)) {
            throw new IOException("Invalid account switch");
        }
        write(new File(root, PENDING), new JSONObject().put("from", from).put("to", to)
                .put("stored", false).put("widgetFriends", widgetFriends));
    }

    boolean hasPending() {
        return new File(root, PENDING).isFile();
    }

    /** Returns true when an account was switched. */
    boolean applyPending(java.util.function.Consumer<String> restoreWidgetFriends) throws IOException, JSONException {
        File file = new File(root, PENDING);
        JSONObject pending = read(file);
        if (pending == null) {
            return false;
        }
        String from = pending.getString("from");
        String to = pending.getString("to");
        if (!isId(from) || !isId(to) || from.equals(to)) {
            Files.deleteIfExists(file.toPath());
            return false;
        }
        if (!pending.getBoolean("stored")) {
            move(dataDir, folder(from));
            write(file, pending.put("stored", true));
        }
        move(folder(to), dataDir);
        saveIndex(index().put("active", to));
        if (pending.has("widgetFriends")) {
            restoreWidgetFriends.accept(pending.getString("widgetFriends"));
        }
        Files.deleteIfExists(file.toPath());
        return true;
    }

    private void move(File source, File target) throws IOException {
        for (String name : FOLDERS) {
            File[] entries = new File(source, name).listFiles();
            if (entries == null) {
                continue;
            }
            File into = new File(target, name);
            Files.createDirectories(into.toPath());
            for (File entry : entries) {
                if (!isShared(name, entry.getName())) {
                    moveEntry(entry, new File(into, entry.getName()));
                }
            }
        }
    }

    private static void moveEntry(File source, File destination) throws IOException {
        boolean sourceIsDir = source.isDirectory() && !Files.isSymbolicLink(source.toPath());
        boolean destIsDir = destination.isDirectory() && !Files.isSymbolicLink(destination.toPath());
        if (sourceIsDir && destIsDir) {
            File[] children = source.listFiles();
            if (children == null) {
                throw new IOException("Could not list directory: " + source);
            }
            for (File child : children) {
                moveEntry(child, new File(destination, child.getName()));
            }
            Files.deleteIfExists(source.toPath());
            return;
        }
        if (sourceIsDir && Files.exists(destination.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            Files.deleteIfExists(destination.toPath());
        } else if (!sourceIsDir && destIsDir) {
            deleteTree(destination);
        }
        moveAtomicOrReplace(source, destination);
    }

    private static void moveAtomicOrReplace(File source, File destination) throws IOException {
        try {
            Files.move(source.toPath(), destination.toPath(),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException unsupported) {
            Files.move(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Deletes the stored data of an account that is not in use. */
    void delete(String id) throws IOException, JSONException {
        if (!isId(id) || id.equals(index().optString("active"))) {
            throw new IOException("Account is in use");
        }
        deleteTree(folder(id));
    }

    private static void deleteTree(File file) throws IOException {
        File[] children = Files.isSymbolicLink(file.toPath()) ? null : file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteTree(child);
            }
        }
        Files.deleteIfExists(file.toPath());
    }

    private File folder(String id) {
        return new File(root, id);
    }

    static boolean isId(String id) {
        return id != null && id.matches("a[0-9]{1,18}");
    }

    private static JSONObject read(File file) throws IOException, JSONException {
        return file.isFile()
                ? new JSONObject(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8))
                : null;
    }

    private static void write(File file, JSONObject json) throws IOException {
        Files.createDirectories(file.getParentFile().toPath());
        File part = new File(file.getPath() + ".part");
        Files.write(part.toPath(), json.toString().getBytes(StandardCharsets.UTF_8));
        Files.move(part.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING);
    }
}
