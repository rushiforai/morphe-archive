package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.ParcelFileDescriptor;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;

/** Android 11+. Override named colors, never a player view or transparent layer. */
final class SurfaceColors {
    private static final String[] SURFACES = {"dark_mode_surface", "dark_surface",
        "design_dark_default_color_background", "design_dark_default_color_surface", "dialog_dark"};
    private static final Map<Resources,Boolean> installed = new WeakHashMap<>();
    private static ResourcesLoader loader;
    private static int applied, appliedAccent;

    static void install(Context c, int color) {
        int accent = PatchMenu.accent(c);
        if (color == 0 && accent == 0 && loader == null) return;
        try {
            Resources res = c.getResources();
            if (loader == null) loader = new ResourcesLoader();
            if (color != applied || accent != appliedAccent) {
                if (color == 0 && accent == 0) loader.clearProviders();
                else {
                    TreeMap<Integer,String> ids = new TreeMap<>();
                    int type = 0;
                    java.util.List<String> targets = new java.util.ArrayList<>(java.util.Arrays.asList(SURFACES));
                    for (String file : new String[]{"bth_footer_shape","bth_footer_shape_dark_surfaces"})
                        for (String suffix : new String[]{"solid_0_color","gradient_0_startcolor",
                                "gradient_0_centercolor","gradient_0_endcolor"})
                            targets.add("nql_"+file+"_"+suffix);
                    if (color == 0) targets.clear();
                    if (accent != 0) java.util.Collections.addAll(targets,
                            "shared_colors_special_action","soundcloud_orange","progressAbove","progressBelow",
                            "dark_mode_link","light_mode_link");
                    if (accent != 0) for (String part : new String[]{"played","remaining"}) {
                        for (int i=0; i<64; i++) {
                            String name="nql_wave_"+part+"_"+i;
                            if (res.getIdentifier(name,"color",c.getPackageName())==0) break;
                            targets.add(name);
                        }
                    }
                    for (String name : targets) {
                        int id = res.getIdentifier(name,"color",c.getPackageName());
                        if ((id >>> 24) != 127) continue;
                        type = (id >>> 16) & 255;
                        ids.put(id & 65535,name);
                    }
                    if (ids.isEmpty()) return;
                    File file = File.createTempFile("sc-theme-", ".arsc", c.getCacheDir());
                    try {
                        try (FileOutputStream stream = new FileOutputStream(file)) {
                            stream.write(table(c.getPackageName(),type,ids,color,accent));
                        }
                        try (ParcelFileDescriptor fd = ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY)) {
                            loader.setProviders(java.util.Collections.singletonList(ResourcesProvider.loadFromTable(fd,null)));
                        }
                    } finally { file.delete(); }
                }
                applied = color;
                appliedAccent = accent;
            }
            if (!installed.containsKey(res)) {
                res.addLoaders(loader);
                installed.put(res,true);
            }
        } catch (Exception | LinkageError error) {
            android.util.Log.w("NQLTheme","Cannot apply surface resources",error);
        }
    }

    // ResTable containing a single package, a color type and only the selected entries.
    static byte[] table(String pkg, int type, TreeMap<Integer,String> ids, int color) {
        return table(pkg,type,ids,color,0);
    }
    private static byte[] table(String pkg, int type, TreeMap<Integer,String> ids, int color,int accent) {
        int count = ids.lastKey()+1;
        ByteBuffer b = ByteBuffer.allocate(16384+count*8).order(ByteOrder.LITTLE_ENDIAN);
        int table = begin(b,2,12);
        b.putInt(1);
        pool(b,new String[0]);
        int pack = begin(b,0x200,288);
        b.putInt(127);
        for (int i=0; i<pkg.length() && i<127; i++) b.putChar(pkg.charAt(i));
        b.position(pack+268);
        b.putInt(288);
        b.position(pack+288);
        String[] types = new String[type];
        java.util.Arrays.fill(types,"?");
        types[type-1]="color";
        pool(b,types);
        b.putInt(pack+276,b.position()-pack);
        pool(b,ids.values().toArray(new String[0]));
        int spec = begin(b,0x202,16);
        b.putInt(type).putInt(count);
        for (int i=0;i<count;i++) b.putInt(ids.containsKey(i) ? 0x40000000 : 0);
        end(b,spec);
        int chunk = begin(b,0x201,84);
        b.putInt(type).putInt(count).putInt(84+count*4).putInt(64);
        b.position(chunk+84);
        int index=0;
        for (int i=0;i<count;i++) b.putInt(ids.containsKey(i) ? 16*index++ : -1);
        int key = 0;
        for (String name : ids.values()) {
            int value = color;
            if (name.startsWith("nql_wave_played_")) value = accent;
            else if (name.startsWith("nql_wave_remaining_")) value = (accent & 0xffffff) | 0x66000000;
            else if (accent != 0) switch (name) {
                case "progressBelow": value = (accent & 0xffffff) | 0x66000000; break;
                case "shared_colors_special_action": case "soundcloud_orange": case "progressAbove":
                case "dark_mode_link": case "light_mode_link": value = accent; break;
            }
            b.putInt(0x00020008).putInt(key++).putInt(0x1c000008).putInt(value);
        }
        end(b,chunk);
        end(b,pack);
        end(b,table);
        return java.util.Arrays.copyOf(b.array(),b.position());
    }

    private static void pool(ByteBuffer b,String[] values) {
        int start=begin(b,1,28);
        int data=28+4*values.length;
        b.putInt(values.length).putInt(0).putInt(0).putInt(data).putInt(0);
        b.position(start+data);
        for (int i=0;i<values.length;i++) {
            b.putInt(start+28+4*i,b.position()-start-data);
            String value=values[i];
            b.putChar((char)value.length());
            for (int j=0;j<value.length();j++) b.putChar(value.charAt(j));
            b.putChar((char)0);
        }
        while ((b.position()&3)!=0) b.put((byte)0);
        end(b,start);
    }
    private static int begin(ByteBuffer b,int kind,int header) {
        int start=b.position();
        b.putShort((short)kind).putShort((short)header).putInt(0);
        return start;
    }
    private static void end(ByteBuffer b,int start) { b.putInt(start+4,b.position()-start); }
}
