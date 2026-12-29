package app.morphe.extension.swiftkey.mods.theme;

import java.io.*;
import java.util.*;
import org.json.JSONObject;
import static app.morphe.extension.swiftkey.mods.theme.ThemeStudioRuntime.*;

/** Only gallery.json publishes a slot. A failed import cannot expose partial textures. */
final class ThemeGallery {
    final File root, index;
    private final JSONObject data, names;
    ThemeGallery(File root) throws Exception {
        this.root = root;
        index = new File(root,"gallery.json");
        if (index.exists()) {
            data = new JSONObject(readTextFile(index));
            names = data.getJSONObject("names");
        } else {
            names = new JSONObject();
            data = new JSONObject().put("names",names);
            String old = readTextFile(new File(root,"custom_style.json"));
            if (old != null && ThemeStudioEngine.isValidStyleJson(old)) {
                names.put("legacy", ThemeStudioEngine.extractThemeName(old,"Custom"));
                data.put("active","legacy");
            }
        }
    }
    String active() { return data.optString("active",""); }
    String name(String id) { return names.optString(id,""); }
    List<String> ids() {
        List<String> result = new ArrayList<>();
        for (Iterator<String> it=names.keys();it.hasNext();) result.add(it.next());
        Collections.sort(result,(a,b)->name(a).compareToIgnoreCase(name(b)));
        return result;
    }
    String find(String label) {
        for (String id:ids()) if (label.trim().equalsIgnoreCase(name(id))) return id;
        return null;
    }
    String unique(String label) {
        String next=label;
        for(int n=2;find(next)!=null;n++) next=label+" ("+n+")";
        return next;
    }
    File dir(String id) {
        if (id.isEmpty()) return null;
        if ("legacy".equals(id)) return root;
        if (!id.matches("[a-f0-9]{32}")) throw new IllegalArgumentException();
        return new File(new File(root,"gallery"),id);
    }
    String style(String id) { return readTextFile(new File(dir(id),"custom_style.json")); }
    private void commit() throws IOException {
        if (!writeTextFileAtomic(index,data.toString())) throw new IOException();
    }
    void select(String id) throws Exception {
        if (!id.isEmpty() && (!names.has(id) || !ThemeStudioEngine.isValidStyleJson(style(id)))) throw new IOException();
        data.put("active",id);
        commit();
    }
    void rename(String id,String label) throws Exception {
        String other=find(label);
        if (!names.has(id) || label.trim().isEmpty() || (other!=null && !other.equals(id))) throw new IOException();
        names.put(id,label.trim());
        commit();
    }
    void remove(String id) throws Exception {
        if (!names.has(id)) throw new IOException();
        names.remove(id);
        if (id.equals(active())) data.put("active","");
        commit();
        discard(id);
    }
    private void discard(String id) {
        if ("legacy".equals(id)) {
            new File(root,"custom_style.json").delete();
            new File(root,"gallery-config.json").delete();
            deleteRecursive(new File(root,"custom_assets"));
        } else deleteRecursive(dir(id));
    }
    private void copy(File src,File dst) throws IOException {
        if (src.isDirectory()) {
            File[] files=src.listFiles();
            if (files==null || !dst.mkdirs()) throw new IOException();
            for(File file:files) copy(file,new File(dst,file.getName()));
        } else try(InputStream in=new FileInputStream(src); OutputStream out=new FileOutputStream(dst)) {
            byte[] buf=new byte[16384]; int n;
            while((n=in.read(buf))!=-1) out.write(buf,0,n);
        }
    }
    void add(String label,String json,Map<String,byte[]> assets,String replace,String source) throws Exception {
        if (!Objects.equals(find(label),replace) || label.trim().isEmpty() || !ThemeStudioEngine.isValidStyleJson(json)) throw new IOException();
        String id=UUID.randomUUID().toString().replace("-","");
        File slot=dir(id), images=new File(slot,"custom_assets");
        if (!slot.mkdirs()) throw new IOException();
        try {
            if (!writeTextFileAtomic(new File(slot,"custom_style.json"),json) || !json.equals(style(id))) throw new IOException();
            ThemeStudioEngine.ThemeConfig cfg=new ThemeStudioEngine.ThemeConfig();
            if (source!=null) {
                File original=dir(source), old=new File(original,"custom_assets");
                if(old.exists()) copy(old,images);
                File file=new File(original,"gallery-config.json");
                if(!file.exists() && source.equals("legacy")) file=new File(root,"config.json");
                cfg=ThemeStudioEngine.configFromJson(readTextFile(file));
            } else for(Map.Entry<String,byte[]> entry:assets.entrySet()) {
                String path=normalizeRelativeAssetPath(entry.getKey());
                byte[] bytes=entry.getValue();
                if(path==null || bytes.length==0 || bytes.length>MAX_ASSET_BYTES) throw new IOException();
                File file=new File(images,path);
                if(!file.getCanonicalPath().startsWith(images.getCanonicalPath()+File.separator) || file.exists()) throw new IOException();
                file.getParentFile().mkdirs();
                try(OutputStream out=new FileOutputStream(file)){out.write(bytes);}
            }
            cfg.enabled=true;
            if(!writeTextFileAtomic(new File(slot,"gallery-config.json"),ThemeStudioEngine.configToJson(cfg))) throw new IOException();
            if(replace!=null) names.remove(replace);
            names.put(id,label.trim());
            data.put("active",id);
            commit();
        } catch(Exception e) { deleteRecursive(slot); throw e; }
        if(replace!=null) discard(replace);
    }
}
