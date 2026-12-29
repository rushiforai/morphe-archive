package app.agcclean.extension.heic;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/**
 * Turns a stand-in JPEG into a HEIC photo. The stand-in is what the app handles until it publishes the photo: a small JPEG with all metadata,
 * the ticket for the compressed photo behind it, and for a Motion Photo the video behind that.
 */
final class HeicFile {
    private static final byte[] MARK = "AGC HEVC photo 2".getBytes(StandardCharsets.US_ASCII);
    private static final String EXIF = "Exif\0\0", XMP = "http://ns.adobe.com/xap/1.0/\0", PROFILE = "ICC_PROFILE\0";
    private static final int VPS = 32, SPS = 33, PPS = 34, FIRST_NOT_PICTURE = 32;
    private static final int VIDEO_BOX_HEADER = 8;

    /** Hands out the compressed photo for a ticket. */
    interface Pictures { HevcPicture get(int ticket) throws Exception; }

    static byte[] standIn(byte[] smallJpeg, int width, int height, int ticket) {
        return ByteBuffer.allocate(smallJpeg.length + MARK.length + 12).put(smallJpeg).put(MARK).putInt(width).putInt(height).putInt(ticket).array();
    }

    /** The HEIC photo, or null if the file isn't a stand-in. */
    static byte[] convert(byte[] file, Pictures pictures) throws Exception {
        int mark = file.length > 2 && (file[0] & 255) == 0xff && (file[1] & 255) == 0xd8 ? find(file, MARK, 0) : -1;
        if (mark < 0) return null;
        ByteBuffer photo = ByteBuffer.wrap(file);
        photo.position(mark + MARK.length);
        int width = photo.getInt(), height = photo.getInt();
        HevcPicture picture = pictures.get(photo.getInt());
        byte[] video = new byte[photo.remaining()];
        photo.get(video);

        byte[] exif = segment(file, 0xe1, EXIF), xmp = segment(file, 0xe1, XMP), profile = segment(file, 0xe2, PROFILE);
        if (exif != null) exif = withSize(exif, width, height);
        int turns = exif == null ? 0 : quarterTurnsLeft(exif);
        List<Item> items = new ArrayList<>();
        items.add(new Item("hvc1", new byte[0], lengthPrefixed(picture.data)));
        if (exif != null) items.add(new Item("Exif", new byte[0], join(int32(EXIF.length()), text(EXIF), exif)));
        if (xmp != null) items.add(new Item("mime", text("application/rdf+xml\0"), text(adaptXmp(new String(xmp, StandardCharsets.UTF_8)))));

        byte[] type = box("ftyp", text("heic"), int32(0), text("mif1"), text("heic"));
        byte[] properties = properties(width, height, picture.parameters, profile == null ? null : from(profile, 2), turns);
        int dataStart = type.length + meta(items, properties, 0).length + 8;
        byte[] heic = join(type, meta(items, properties, dataStart), box("mdat", contents(items)));
        return video.length == 0 ? heic : join(heic, box("mpvd", video));
    }

    private static final class Item {
        final String type; final byte[] info, content;
        Item(String type, byte[] info, byte[] content) { this.type = type; this.info = info; this.content = content; }
    }

    private static byte[][] contents(List<Item> items) {
        byte[][] contents = new byte[items.size()][];
        for (int i = 0; i < contents.length; i++) contents[i] = items.get(i).content;
        return contents;
    }

    private static byte[] meta(List<Item> items, byte[] properties, int dataStart) {
        byte[] locations = join(new byte[] {0x44, 0}, int16(items.size())), entries = int16(items.size()), references = new byte[0];
        for (int i = 0, at = dataStart; i < items.size(); at += items.get(i++).content.length) {
            Item item = items.get(i);
            int id = i + 1;
            locations = join(locations, int16(id), int16(0), int16(1), int32(at), int32(item.content.length));
            entries = join(entries, box("infe", int32(id == 1 ? 0x02000000 : 0x02000001), int16(id), int16(0), text(item.type), new byte[1], item.info));
            if (id > 1) references = join(references, box("cdsc", int16(id), int16(1), int16(1)));
        }
        return box("meta", int32(0),
            box("hdlr", int32(0), int32(0), text("pict"), new byte[13]),
            box("pitm", int32(0), int16(1)),
            box("iloc", int32(0), locations),
            box("iinf", int32(0), entries),
            references.length == 0 ? references : box("iref", int32(0), references),
            properties);
    }

    private static byte[] properties(int width, int height, byte[] parameters, byte[] profile, int turns) {
        List<byte[]> boxes = new ArrayList<>();
        boxes.add(decoderSettings(parameters));
        boxes.add(box("ispe", int32(0), int32(width), int32(height)));
        boxes.add(box("pixi", int32(0), new byte[] {3, 8, 8, 8}));
        // sRGB colours, stored as full-range BT.601 like in a JPEG.
        boxes.add(box("colr", text("nclx"), int16(1), int16(13), int16(6), new byte[] {(byte) 0x80}));
        if (profile != null) boxes.add(box("colr", text("prof"), profile));
        if (turns != 0) boxes.add(box("irot", new byte[] {(byte) turns}));
        byte[] uses = join(int32(1), int16(1), new byte[] {(byte) boxes.size()});
        for (int i = 1; i <= boxes.size(); i++) uses = join(uses, new byte[] {(byte) (i == 1 || turns != 0 && i == boxes.size() ? 0x80 | i : i)});
        return box("iprp", box("ipco", boxes.toArray(new byte[0][])), box("ipma", int32(0), uses));
    }

    private static byte[] decoderSettings(byte[] parameters) {
        byte[] arrays = new byte[0], level = null;
        for (byte[] unit : units(parameters)) {
            int type = unitType(unit);
            if (type != VPS && type != SPS && type != PPS) continue;
            if (type == SPS) level = java.util.Arrays.copyOfRange(withoutEscapes(unit), 3, 15);
            arrays = join(arrays, new byte[] {(byte) (0x80 | type)}, int16(1), int16(unit.length), unit);
        }
        if (level == null) throw new IllegalArgumentException("no picture settings");
        return box("hvcC", new byte[] {1}, level, new byte[] {(byte) 0xf0, 0, (byte) 0xfc, (byte) 0xfd, (byte) 0xf8, (byte) 0xf8, 0, 0, 0x0f, 3}, arrays);
    }

    private static byte[] lengthPrefixed(byte[] picture) {
        byte[] result = new byte[0];
        for (byte[] unit : units(picture)) if (unitType(unit) < FIRST_NOT_PICTURE) result = join(result, int32(unit.length), unit);
        return result;
    }

    private static int unitType(byte[] unit) { return unit[0] >> 1 & 63; }

    private static List<byte[]> units(byte[] stream) {
        List<byte[]> units = new ArrayList<>();
        byte[] startCode = {0, 0, 1};
        for (int start = find(stream, startCode, 0); start >= 0; ) {
            int next = find(stream, startCode, start += 3), end = next < 0 ? stream.length : next;
            while (end > start && stream[end - 1] == 0) end--;
            units.add(java.util.Arrays.copyOfRange(stream, start, end));
            start = next;
        }
        return units;
    }

    private static byte[] withoutEscapes(byte[] unit) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < unit.length; i++) if (i < 2 || unit[i] != 3 || unit[i - 1] != 0 || unit[i - 2] != 0) out.write(unit[i]);
        return out.toByteArray();
    }

    /** The contents of the JPEG segment that starts with `name`, without the name. */
    private static byte[] segment(byte[] file, int marker, String name) {
        ByteBuffer jpeg = ByteBuffer.wrap(file);
        for (int at = 2; (file[at] & 255) == 0xff && (file[at + 1] & 255) != 0xda; at += 2 + (jpeg.getShort(at + 2) & 0xffff)) {
            int end = at + 2 + (jpeg.getShort(at + 2) & 0xffff);
            byte[] start = text(name);
            if ((file[at + 1] & 255) == marker && find(java.util.Arrays.copyOfRange(file, at + 4, Math.min(end, at + 4 + start.length)), start, 0) == 0)
                return java.util.Arrays.copyOfRange(file, at + 4 + start.length, end);
        }
        return null;
    }

    /** Google's debugging notes in the extended XMP are left out. Readers find the video behind the header of its box. */
    private static String adaptXmp(String xmp) {
        return xmp.replaceFirst("\\s*xmpNote:HasExtendedXMP=\"[^\"]*\"", "").replace("Item:Mime=\"image/jpeg\"", "Item:Mime=\"image/heic\"")
            .replaceFirst("(Item:Semantic=\"Primary\"\\s+Item:Length=\"0\"\\s+Item:Padding=\")0\"", "$1" + VIDEO_BOX_HEADER + "\"");
    }

    /**
     * The same tags with the photo's size and an orientation in the main directory, which moves to the end to make room.
     * Without them, Android's gallery index reads the size with swapped bytes.
     */
    private static byte[] withSize(byte[] exif, int width, int height) {
        ByteOrder order = exif[0] == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN;
        ByteBuffer tags = ByteBuffer.wrap(exif).order(order);
        int main = tags.getInt(4), count = tags.getShort(main) & 0xffff, details = entry(tags, main, 0x8769);
        if (details >= 0) {
            put(tags, entry(tags, tags.getInt(details + 8), 0xa002), width);
            put(tags, entry(tags, tags.getInt(details + 8), 0xa003), height);
        }
        TreeMap<Integer, byte[]> entries = new TreeMap<>();
        entries.put(0x112, shortEntry(order, 0x112, 1));
        for (int i = 0; i < count; i++) entries.put(tags.getShort(main + 2 + i * 12) & 0xffff, java.util.Arrays.copyOfRange(exif, main + 2 + i * 12, main + 14 + i * 12));
        entries.put(0x100, shortEntry(order, 0x100, width));
        entries.put(0x101, shortEntry(order, 0x101, height));
        int start = exif.length + exif.length % 2;
        ByteBuffer result = ByteBuffer.allocate(start + 6 + entries.size() * 12).order(order).put(exif).putInt(4, start);
        result.position(start);
        result.putShort((short) entries.size());
        for (byte[] entry : entries.values()) result.put(entry);
        return result.putInt(tags.getInt(main + 2 + count * 12)).array();
    }

    private static byte[] shortEntry(ByteOrder order, int tag, int value) {
        return ByteBuffer.allocate(12).order(order).putShort((short) tag).putShort((short) 3).putInt(1).putShort((short) value).array();
    }

    private static int quarterTurnsLeft(byte[] exif) {
        ByteBuffer tags = ByteBuffer.wrap(exif).order(exif[0] == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
        int entry = entry(tags, tags.getInt(4), 0x112), orientation = entry < 0 ? 1 : tags.getShort(entry + 8);
        return orientation == 3 ? 2 : orientation == 6 ? 3 : orientation == 8 ? 1 : 0;
    }

    private static int entry(ByteBuffer tags, int directory, int tag) {
        for (int i = 0, count = tags.getShort(directory) & 0xffff; i < count; i++)
            if ((tags.getShort(directory + 2 + i * 12) & 0xffff) == tag) return directory + 2 + i * 12;
        return -1;
    }

    private static void put(ByteBuffer tags, int entry, int value) {
        if (entry < 0) return;
        if (tags.getShort(entry + 2) == 3) tags.putShort(entry + 8, (short) value);
        else tags.putInt(entry + 8, value);
    }

    private static int find(byte[] in, byte[] what, int from) {
        search:
        for (int i = from; i <= in.length - what.length; i++) {
            for (int j = 0; j < what.length; j++) if (in[i + j] != what[j]) continue search;
            return i;
        }
        return -1;
    }

    private static byte[] from(byte[] bytes, int start) { return java.util.Arrays.copyOfRange(bytes, start, bytes.length); }
    private static byte[] text(String text) { return text.getBytes(StandardCharsets.UTF_8); }
    private static byte[] int16(int value) { return new byte[] {(byte) (value >> 8), (byte) value}; }
    private static byte[] int32(int value) { return ByteBuffer.allocate(4).putInt(value).array(); }

    private static byte[] box(String type, byte[]... contents) {
        byte[] content = join(contents);
        return join(int32(content.length + 8), text(type), content);
    }

    private static byte[] join(byte[]... parts) {
        int length = 0;
        for (byte[] part : parts) length += part.length;
        ByteBuffer all = ByteBuffer.allocate(length);
        for (byte[] part : parts) all.put(part);
        return all.array();
    }
}
