package app.morphe.extension.swiftkey.mods.layout;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

final class LayoutStudioArchive {
    static final int MAX_ARCHIVE_BYTES = 16 * 1024 * 1024;
    private static final int MAX_LAYOUT_BYTES = 2 * 1024 * 1024;
    private static final int MAX_LAYOUTS = 256;
    private static final String MANIFEST = "layout-studio.json";
    private static final String PREFIX = "layouts/";
    private static final byte[] VERSION = "{\"format\":\"swiftkey-layout-studio\",\"version\":1}"
            .getBytes(StandardCharsets.UTF_8);

    private LayoutStudioArchive() {}

    static byte[] encode(Map<String, byte[]> layouts) throws IOException {
        if (layouts.isEmpty() || layouts.size() > MAX_LAYOUTS) throw new IOException("Invalid layout count");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        int total = VERSION.length;
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            write(zip, MANIFEST, VERSION);
            for (Map.Entry<String, byte[]> entry : layouts.entrySet()) {
                validate(entry.getKey(), entry.getValue());
                total += entry.getValue().length;
                if (total > MAX_ARCHIVE_BYTES) throw new IOException("Layout archive too large");
                write(zip, PREFIX + entry.getKey() + ".json", entry.getValue());
            }
        }
        if (bytes.size() > MAX_ARCHIVE_BYTES) throw new IOException("Layout archive too large");
        return bytes.toByteArray();
    }

    // Other ZIP formats belong to the existing JBak2 importer.
    static Map<String, byte[]> read(byte[] bytes) throws IOException {
        if (!LayoutPresets.isZip(bytes)) return null;
        if (bytes.length > MAX_ARCHIVE_BYTES) throw new IOException("Layout archive too large");
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry = zip.getNextEntry();
            if (entry == null || !MANIFEST.equals(entry.getName())) return null;
            if (!Arrays.equals(readBounded(zip, 1024), VERSION)) {
                throw new IOException("Unsupported Layout Studio archive");
            }
            Map<String, byte[]> layouts = new LinkedHashMap<>();
            int total = VERSION.length;
            while ((entry = zip.getNextEntry()) != null) {
                String path = entry.getName();
                if (layouts.size() >= MAX_LAYOUTS || !path.startsWith(PREFIX) || !path.endsWith(".json")) {
                    throw new IOException("Invalid layout archive entry");
                }
                String name = path.substring(PREFIX.length(), path.length() - 5);
                byte[] layout = readBounded(zip, Math.min(MAX_LAYOUT_BYTES, MAX_ARCHIVE_BYTES - total));
                validate(name, layout);
                if (layouts.put(name, layout) != null) throw new IOException("Duplicate layout: " + name);
                total += layout.length;
            }
            int end = bytes.length - 22;
            if (layouts.isEmpty() || end < 0 || bytes[end] != 'P' || bytes[end + 1] != 'K'
                    || bytes[end + 2] != 5 || bytes[end + 3] != 6) {
                throw new IOException("Incomplete layout archive");
            }
            int entries = (bytes[end + 10] & 255) | ((bytes[end + 11] & 255) << 8);
            if (entries != layouts.size() + 1) throw new IOException("Incomplete layout archive");
            return layouts;
        }
    }

    static byte[] readBounded(InputStream stream, int limit) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = stream.read(buffer)) != -1) {
            if (n > limit - out.size()) throw new IOException("File too large");
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }

    private static void validate(String name, byte[] layout) throws IOException {
        if (!name.matches("keyboard_layout_[a-z0-9_]{1,180}") || layout.length > MAX_LAYOUT_BYTES
                || SwiftKeyLayoutCodec.parseZlib(layout).rows.isEmpty()) {
            throw new IOException("Invalid layout: " + name);
        }
    }

    private static void write(ZipOutputStream zip, String name, byte[] data) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(data);
        zip.closeEntry();
    }
}
