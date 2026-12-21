package fr.josselinonduty.snapchat;

import android.content.res.Resources;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Finds the app's font resources by the name written inside each font file. */
final class Fonts {
    private static final int NAME_TABLE = 0x6E616D65; // "name"
    private static final int POSTSCRIPT_NAME = 6;

    private static Map<String, Integer> ids;

    private Fonts() {}

    static synchronized Map<String, Integer> ids(Resources resources) {
        if (ids == null) {
            ids = new HashMap<>();
            int first = firstFont(resources);
            if (first != 0) index(resources, first);
        }
        return ids;
    }

    /** Id of the first font resource, or 0. Resource type numbers change between builds. */
    private static int firstFont(Resources resources) {
        for (int type = 1; type <= 0xFF; type++) {
            int id = 0x7f000000 | type << 16;
            try {
                if ("font".equals(resources.getResourceTypeName(id))) return id;
            } catch (Resources.NotFoundException noSuchType) {
                // Unused type number.
            }
        }
        return 0;
    }

    private static void index(Resources resources, int first) {
        for (int id = first; ; id++) {
            try (InputStream file = resources.openRawResource(id)) {
                String name = postScriptName(read(file));
                if (name != null) ids.put(name, id);
            } catch (Resources.NotFoundException end) {
                return;
            } catch (IOException | RuntimeException unreadable) {
                Log.w("PatchSettings", "unreadable font " + Integer.toHexString(id), unreadable);
            }
        }
    }

    private static byte[] read(InputStream file) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[16384];
        for (int count; (count = file.read(buffer)) != -1; ) bytes.write(buffer, 0, count);
        return bytes.toByteArray();
    }

    /** Reads name ID 6 from a TrueType or OpenType file; null for anything else. */
    private static String postScriptName(byte[] font) {
        ByteBuffer data = ByteBuffer.wrap(font);
        if (font.length < 12) return null;
        int tables = data.getShort(4) & 0xFFFF;
        for (int i = 0; i < tables && 12 + 16 * (i + 1) <= font.length; i++) {
            int record = 12 + 16 * i;
            if (data.getInt(record) != NAME_TABLE) continue;
            int table = data.getInt(record + 8);
            int count = data.getShort(table + 2) & 0xFFFF;
            int strings = table + (data.getShort(table + 4) & 0xFFFF);
            for (int j = 0; j < count; j++) {
                int name = table + 6 + 12 * j;
                if (data.getShort(name + 6) != POSTSCRIPT_NAME) continue;
                boolean windows = data.getShort(name) == 3;
                int length = data.getShort(name + 8) & 0xFFFF;
                int offset = strings + (data.getShort(name + 10) & 0xFFFF);
                return new String(font, offset, length,
                        windows ? StandardCharsets.UTF_16BE : StandardCharsets.ISO_8859_1);
            }
        }
        return null;
    }
}
