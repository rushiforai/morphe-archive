package app.geminipatch.extension;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.TreeMap;

/** A small Android resource table containing only named, night-qualified surface colors. */
final class BlackPalette {
    // Package renaming changes the manifest, not the original resource table.
    static final String PACKAGE = "com.google.android.googlequicksearchbox";
    private static final String[] COLORS = {
        "ai_mode_sys_color_surface", "aim_sys_color_surface", "sds_sys_color_surface",
        "sds_sys_color_surface_experiment", "legacy_sds_sys_color_surface_dark",
        // Google bottom navigation uses container colors, independent of the search field.
        "sds_sys_color_surface_container", "sds_sys_color_surface_container_experiment",
        "googleapp_native_viewer_header_surface", "agsa_color_dark_background",
        "assistant_gem_sys_color_surface", "assistant_gem_sys_color_dark_surface",
        "assistant_gem_sys_color_surface_dim", "assistant_gem_sys_color_dark_surface_dim",
        "assistant_gem_sys_color_surface_container_lowest", "assistant_gem_sys_color_dark_surface_container_lowest",
        "assistant_lumi_sys_color_surface_dim", "assistant_lumi_sys_color_dark_surface_dim",
        "gm3_sys_color_surface", "gm3_sys_color_dark_surface", "gm3_sys_color_dark_surface_dim",
        "gm3_sys_color_dark_surface_container_lowest", "gm3_sys_color_dark_surface_container_low",
        "gm3_sys_color_dark_surface_container", "ghs_sys_color_dark_surface_container",
        "gm3_sys_color_surface_container_lowest", "gm3_sys_color_surface_container_low",
        "gm3_sys_color_surface_container", "gm3_sys_color_surface_dim"
    };

    static ResourcesLoader create(Context context) throws IOException {
        Resources res = context.getResources();
        String pkg = PACKAGE;
        TreeMap<Integer, String> colors = new TreeMap<>();
        for (String name : COLORS) {
            int id = res.getIdentifier(name, "color", pkg);
            if ((id >>> 24) == 0x7f) colors.put(id, name);
        }
        if (colors.isEmpty()) throw new IOException("No supported surface colors");
        byte[] table = build(pkg, colors);
        File file = File.createTempFile("surfaces", ".arsc", context.getCacheDir());
        try {
            try (FileOutputStream out = new FileOutputStream(file)) { out.write(table); }
            try (ParcelFileDescriptor fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)) {
                ResourcesLoader loader = new ResourcesLoader();
                loader.addProvider(ResourcesProvider.loadFromTable(fd, null));
                return loader;
            }
        } finally {
            file.delete();
        }
    }

    private static void pool(ByteBuffer out, ArrayList<String> names) {
        int start = out.position(), data = 28 + 4 * names.size();
        out.putShort((short) 1).putShort((short) 28).putInt(0).putInt(names.size())
                .putInt(0).putInt(0).putInt(data).putInt(0);
        out.position(start + data);
        int index = start + 28;
        for (String name : names) {
            out.putInt(index, out.position() - start - data);
            index += 4;
            out.putShort((short) name.length());
            for (int i = 0; i < name.length(); i++) out.putChar(name.charAt(i));
            out.putChar((char) 0);
        }
        while (out.position() % 4 != 0) out.put((byte) 0);
        out.putInt(start + 4, out.position() - start);
    }

    private static byte[] build(String pkg, TreeMap<Integer, String> colors) {
        int type = (colors.firstKey() >>> 16) & 255;
        int count = (colors.lastKey() & 0xffff) + 1;
        ByteBuffer out = ByteBuffer.allocate(16384 + 8 * count).order(ByteOrder.LITTLE_ENDIAN);
        out.putShort((short) 2).putShort((short) 12).putInt(0).putInt(1);
        pool(out, new ArrayList<String>());
        int base = out.position();
        out.putShort((short) 0x200).putShort((short) 288).putInt(0).putInt(0x7f);
        for (int i = 0; i < pkg.length(); i++) out.putChar(pkg.charAt(i));
        out.position(base + 268);
        out.putInt(288).putInt(type).putInt(0).putInt(colors.size()).putInt(0);
        ArrayList<String> types = new ArrayList<>();
        for (int i = 1; i < type; i++) types.add("unused" + i);
        types.add("color");
        pool(out, types);
        out.putInt(base + 276, out.position() - base);
        pool(out, new ArrayList<>(colors.values()));

        // ResTable_typeSpec and sparse overrides in a dense entry-offset array.
        out.putShort((short) 0x202).putShort((short) 16).putInt(16 + 4 * count).putInt(type).putInt(count);
        int flags = out.position();
        out.position(flags + 4 * count);
        int data = 84 + 4 * count;
        out.putShort((short) 0x201).putShort((short) 84).putInt(data + 16 * colors.size())
                .putInt(type).putInt(count).putInt(data);
        int config = out.position();
        out.putInt(64);
        out.put(config + 29, (byte) 0x20); // uiMode night
        out.position(config + 64);
        int offsets = out.position();
        for (int i = 0; i < count; i++) out.putInt(-1);
        int index = 0;
        for (int id : colors.keySet()) {
            int offset = (id & 0xffff) * 4;
            out.putInt(flags + offset, 0x1000); // CONFIG_UI_MODE
            out.putInt(offsets + offset, index * 16);
            out.putInt(8).putInt(index++).putInt(0x1c000008).putInt(0xff000000);
        }
        out.putInt(4, out.position());
        out.putInt(base + 4, out.position() - base);
        return java.util.Arrays.copyOf(out.array(), out.position());
    }
}
