package tools.audit;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Test-only APK entries in order with their compression method, read and written with the JDK. Writing
 * recomputes sizes and CRCs. No checker code is used here.
 */
final class ZipFixture {
    record Item(String name, byte[] data, int method) {
    }

    final List<Item> items;

    ZipFixture(List<Item> items) {
        this.items = items;
    }

    static ZipFixture read(byte[] apk) throws IOException {
        List<Item> items = new ArrayList<>();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(apk))) {
            for (ZipEntry entry; (entry = zip.getNextEntry()) != null; ) {
                items.add(new Item(entry.getName(), zip.readAllBytes(), entry.getMethod()));
            }
        }
        return new ZipFixture(items);
    }

    byte[] get(String name) {
        for (Item item : items) if (item.name.equals(name)) return item.data;
        throw new IllegalStateException("fixture has no " + name);
    }

    ZipFixture with(String name, byte[] data) {
        List<Item> copy = new ArrayList<>();
        boolean found = false;
        for (Item item : items) {
            if (item.name.equals(name)) {
                copy.add(new Item(name, data, item.method));
                found = true;
            } else {
                copy.add(item);
            }
        }
        if (!found) throw new IllegalStateException("fixture has no " + name);
        return new ZipFixture(copy);
    }

    ZipFixture without(String name) {
        List<Item> copy = new ArrayList<>();
        for (Item item : items) if (!item.name.equals(name)) copy.add(item);
        if (copy.size() == items.size()) throw new IllegalStateException("fixture has no " + name);
        return new ZipFixture(copy);
    }

    ZipFixture plus(String name, byte[] data, int method) {
        List<Item> copy = new ArrayList<>(items);
        copy.add(new Item(name, data, method));
        return new ZipFixture(copy);
    }

    byte[] write() throws IOException {
        return write(0);
    }

    /** Stored entries start {@code shift} bytes past a multiple of four, as zipalign does for zero. */
    byte[] write(int shift) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(64 * 1024 * 1024);
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            zip.setLevel(1);
            for (Item item : items) {
                ZipEntry entry = new ZipEntry(item.name);
                entry.setMethod(item.method);
                if (item.method == ZipEntry.STORED) {
                    CRC32 crc = new CRC32();
                    crc.update(item.data);
                    entry.setSize(item.data.length);
                    entry.setCompressedSize(item.data.length);
                    entry.setCrc(crc.getValue());
                    int header = 30 + item.name.getBytes(java.nio.charset.StandardCharsets.UTF_8).length + 4;
                    int padding = Math.floorMod(shift - bytes.size() - header, 4);
                    byte[] extra = {0x35, (byte) 0xD9, (byte) padding, 0, 0, 0, 0};
                    entry.setExtra(java.util.Arrays.copyOf(extra, 4 + padding));
                }
                zip.putNextEntry(entry);
                zip.write(item.data);
                zip.closeEntry();
            }
        }
        return bytes.toByteArray();
    }
}
