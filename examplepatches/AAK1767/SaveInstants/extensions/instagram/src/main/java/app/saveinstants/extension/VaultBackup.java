package app.saveinstants.extension;

import android.content.Context;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import app.saveinstants.extension.InstantsVault.Item;

/** Portable backup of saved media and vault metadata. CDN URLs stay in the private database. */
final class VaultBackup {
    private static final String MANIFEST = "manifest.properties";
    private static final int MAX_ITEMS = 20_000;
    private static final long MAX_MANIFEST_BYTES = 16 * VaultMedia.MIB;
    private static final long MAX_MEDIA_BYTES = 16 * 1024 * VaultMedia.MIB;
    private static final Pattern MEDIA_ENTRY = Pattern.compile("media/[0-9]{1,5}\\.(jpg|png|webp|mp4)");

    private VaultBackup() {}

    static final class Summary {
        final int items;
        final int withMedia;

        Summary(int items, int withMedia) {
            this.items = items;
            this.withMedia = withMedia;
        }
    }

    static Summary write(Context context, OutputStream output) throws IOException {
        List<Item> items = InstantsVault.Database.get(context).allItems();
        if (items.size() > MAX_ITEMS) throw new IOException("Too many Instants in the vault");

        Properties manifest = new Properties();
        manifest.setProperty("format", "SaveInstants/1");
        manifest.setProperty("count", Integer.toString(items.size()));
        int withMedia = 0;
        long bytes = 0;
        try (ZipOutputStream zip = new ZipOutputStream(output)) {
            zip.setLevel(Deflater.NO_COMPRESSION);
            for (int index = 0; index < items.size(); index++) {
                Item item = items.get(index);
                File offline = VaultMedia.offlineFile(context, item);
                boolean video = offline == null ? item.isVideo : VaultMedia.isVideo(offline);
                String extension = MediaSave.extensionOf(offline == null ? item.mediaUrl() : offline.getName(), video);
                File temporary = null;
                try {
                    if (offline == null && item.mediaUrl() != null) {
                        try (InputStream input = VaultMedia.openRemote(item.mediaUrl())) {
                            temporary = VaultMedia.stage(context, input, extension, VaultMedia.maxBytes(item.isVideo));
                        } catch (IOException | RuntimeException unavailable) {
                            VaultMedia.discard(temporary);
                            temporary = null;
                            Logger.printDebug(() -> "Couldn't include media in the backup: " + unavailable);
                        }
                    }
                    File media = offline == null ? temporary : offline;
                    String entry = null;
                    if (media != null) {
                        bytes += media.length();
                        if (bytes > MAX_MEDIA_BYTES) throw new IOException("Backup exceeds the archive size limit");
                        entry = "media/" + index + "." + extension;
                        try (InputStream input = new FileInputStream(media)) {
                            zip.putNextEntry(new ZipEntry(entry));
                            VaultMedia.copy(input, zip, VaultMedia.maxBytes(video));
                            zip.closeEntry();
                        }
                        withMedia++;
                    }
                    writeItem(manifest, index, item, entry);
                } finally {
                    VaultMedia.discard(temporary);
                }
            }
            zip.putNextEntry(new ZipEntry(MANIFEST));
            manifest.store(zip, "Save Instants vault backup");
            zip.closeEntry();
        }
        return new Summary(items.size(), withMedia);
    }

    static Summary read(Context context, InputStream input) throws IOException {
        Map<String, File> staged = new LinkedHashMap<>();
        try {
            Properties manifest = null;
            long remaining = MAX_MEDIA_BYTES;
            try (ZipInputStream zip = new ZipInputStream(input)) {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null) {
                    String name = entry.getName();
                    if (name.equals(MANIFEST) && manifest == null) {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        VaultMedia.copy(zip, bytes, MAX_MANIFEST_BYTES);
                        manifest = new Properties();
                        manifest.load(new ByteArrayInputStream(bytes.toByteArray()));
                    } else if (MEDIA_ENTRY.matcher(name).matches() && !staged.containsKey(name)
                            && staged.size() < MAX_ITEMS) {
                        String extension = name.substring(name.lastIndexOf('.') + 1);
                        File file = VaultMedia.stage(context, zip, extension,
                                Math.min(remaining, VaultMedia.maxBytes(extension.equals("mp4"))));
                        remaining -= file.length();
                        staged.put(name, file);
                    } else {
                        throw new IOException("Unexpected or duplicate entry in Save Instants backup");
                    }
                    zip.closeEntry();
                }
            }
            List<Item> items = readItems(manifest, staged);
            Map<String, File> byFileName = new LinkedHashMap<>();
            for (File file : staged.values()) byFileName.put(file.getName(), file);
            InstantsVault.Database.get(context).restore(items, byFileName);
            return new Summary(items.size(), staged.size());
        } finally {
            for (File file : staged.values()) VaultMedia.discard(file);
        }
    }

    static void writeItem(Properties manifest, int index, Item item, String entry) {
        String key = index + ".";
        manifest.setProperty(key + "id", item.mediaId);
        manifest.setProperty(key + "sender", item.username);
        manifest.setProperty(key + "video", Boolean.toString(entry == null ? item.isVideo : entry.endsWith(".mp4")));
        manifest.setProperty(key + "favorite", Boolean.toString(item.favorite));
        manifest.setProperty(key + "captured", Long.toString(item.capturedAtMs));
        if (item.takenAtMs != null) manifest.setProperty(key + "taken", Long.toString(item.takenAtMs));
        if (entry != null) manifest.setProperty(key + "file", entry);
    }

    static List<Item> readItems(Properties manifest, Map<String, File> staged) throws IOException {
        if (manifest == null || !"SaveInstants/1".equals(manifest.getProperty("format"))) {
            throw new IOException("Unrecognized Save Instants backup format");
        }
        Set<String> ids = new HashSet<>();
        Set<String> files = new HashSet<>();
        try {
            int count = Integer.parseInt(manifest.getProperty("count"));
            if (count < 0 || count > MAX_ITEMS) throw new IOException("Invalid vault item count");
            List<Item> items = new ArrayList<>(count);
            for (int index = 0; index < count; index++) {
                String key = index + ".";
                String id = manifest.getProperty(key + "id", "");
                String sender = manifest.getProperty(key + "sender", "");
                if (id.isEmpty() || id.length() > 128 || sender.length() > 128 || !ids.add(InstantsVault.basePk(id))) {
                    throw new IOException("Invalid or duplicate Instant in the backup");
                }
                boolean video = Boolean.parseBoolean(manifest.getProperty(key + "video"));
                boolean favorite = Boolean.parseBoolean(manifest.getProperty(key + "favorite"));
                long captured = Long.parseLong(manifest.getProperty(key + "captured"));
                String takenString = manifest.getProperty(key + "taken");
                Long taken = takenString == null ? null : Long.valueOf(takenString);
                String entry = manifest.getProperty(key + "file");
                File media = entry == null ? null : staged.get(entry);
                if (entry != null && (media == null || !files.add(entry) || video != entry.endsWith(".mp4")
                        || !entry.startsWith("media/" + index + "."))) {
                    throw new IOException("Missing or invalid media in the backup");
                }
                items.add(new Item(id, sender, null, null, video, taken, captured, favorite,
                        media == null ? null : media.getName(), media == null ? 0L : media.length()));
            }
            if (files.size() != staged.size()) throw new IOException("Backup contains unlisted media");
            return items;
        } catch (NumberFormatException invalid) {
            throw new IOException("Invalid vault metadata", invalid);
        }
    }
}
