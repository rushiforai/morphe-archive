package dev.rikunode.futatabi.imageng;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Read only the exact selected thumbnail from the existing Flutter cache.
 * No downloading, storing URLs, writing the cache, or guessing a thumbnail variant.
 * A missing/ambiguous ledger entry fails open (returns null).
 */
public final class ImageNgCacheLookup {
    private static final String MANAGER = "MyJsonCacheManager";
    private static final int MAX_LEDGER = 8 * 1024 * 1024;
    private static final int MAX_IMAGE = 12_000_000;
    private static final int MAX_ROWS = 50_000;

    private ImageNgCacheLookup() {}

    public static ImageNgFeatures extract(Context context, ImageNgCatalogIndex.Key key) {
        if (context == null) return null;
        try {
            // Canonicalize only the OS-provided roots; reject redirected children.
            return extract(new File(context.getFilesDir().getCanonicalFile(), MANAGER + ".json"),
                    new File(context.getCacheDir().getCanonicalFile(), MANAGER), key);
        } catch (IOException | SecurityException ignored) {
            return null;
        }
    }

    static ImageNgFeatures extract(File ledger, File cache, ImageNgCatalogIndex.Key key) {
        if(key==null)return null;
        return extractBatch(ledger,cache,Collections.singletonList(key)).get(key);
    }

    static boolean matches(String url, ImageNgCatalogIndex.Key key) {
        if (url == null || key == null) return false;
        String suffix = (key.variant == ImageNgCatalogIndex.Variant.CAT ? "cat/" : "thumb/")
                + key.number + "s.jpg";
        switch (key.board) {
            case "img": case "may":
                return url.equals("https://" + key.board + ".2chan.net/b/" + suffix)
                        || url.equals("http://" + key.board + ".2chan.net/b/" + suffix);
            case "jun":
                return url.equals("https://jun.2chan.net/jun/" + suffix)
                        || url.equals("http://jun.2chan.net/jun/" + suffix);
            case "aimoge": case "animanch": case "mebuki":
                return url.equals("http://127.0.0.1:18765/" + key.board + "/" + suffix);
            default: return false;
        }
    }

    /** Decode only the requested identities using one stable ledger snapshot.
     * A duplicate or malformed entry invalidates that key, not unrelated keys.
     * No path, URL or image survives this call.
     */
    public static Map<ImageNgCatalogIndex.Key,ImageNgFeatures> extractBatch(
            Context context, Collection<ImageNgCatalogIndex.Key> requested) {
        if(context==null)return Collections.emptyMap();
        try {
            return extractBatch(new File(context.getFilesDir().getCanonicalFile(),MANAGER+".json"),
                new File(context.getCacheDir().getCanonicalFile(),MANAGER),requested);
        } catch(IOException | SecurityException ignored){return Collections.emptyMap();}
    }

    static Map<ImageNgCatalogIndex.Key,ImageNgFeatures> extractBatch(File ledger,File cache,
            Collection<ImageNgCatalogIndex.Key> requested) {
        if(requested==null||requested.isEmpty())return Collections.emptyMap();
        try {
            Map<String,ImageNgCatalogIndex.Key> wanted=new HashMap<>();
            Set<ImageNgCatalogIndex.Key> keys=new LinkedHashSet<>();
            for(ImageNgCatalogIndex.Key k:requested) {
                if(k==null||!keys.add(k))continue;
                String base;
                switch(k.board){
                    case "img":case "may":base=k.board+".2chan.net/b/";break;
                    case "jun":base="jun.2chan.net/jun/";break;
                    default:base="127.0.0.1:18765/"+k.board+"/";break;
                }
                String path=base+(k.variant==ImageNgCatalogIndex.Variant.CAT?"cat/":"thumb/")+k.number+"s.jpg";
                wanted.put("http://"+path,k);
                if(!base.startsWith("127."))wanted.put("https://"+path,k);
                if(keys.size()==2048)break;
            }
            if(!cache.isDirectory()||!cache.getCanonicalFile().equals(cache.getAbsoluteFile()))
                return Collections.emptyMap();
            byte[] snapshot=readStable(ledger,MAX_LEDGER);
            JSONArray rows=new JSONArray(new String(snapshot,StandardCharsets.UTF_8));
            if(rows.length()>MAX_ROWS)return Collections.emptyMap();
            Map<ImageNgCatalogIndex.Key,String> paths=new HashMap<>();
            Set<ImageNgCatalogIndex.Key> ambiguous=new HashSet<>();
            for(int i=0;i<rows.length();i++){
                JSONObject row=rows.getJSONObject(i);
                Object url=row.opt("url");
                if(!(url instanceof String))continue;
                ImageNgCatalogIndex.Key key=wanted.get(url);
                if(key==null||ambiguous.contains(key))continue;
                Object cacheKey=row.opt("key");
                if(cacheKey!=null&&cacheKey!=JSONObject.NULL&&!url.equals(cacheKey))continue;
                Object path=row.opt("relativePath");
                if(!(path instanceof String)||!((String)path).matches(
                    "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-1[0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}\\.[a-zA-Z0-9]{1,16}")
                    ||paths.containsKey(key)){
                    ambiguous.add(key);paths.remove(key);continue;
                }
                paths.put(key,(String)path);
            }
            Map<ImageNgCatalogIndex.Key,ImageNgFeatures> result=new LinkedHashMap<>();
            for(ImageNgCatalogIndex.Key key:keys){
                String path=paths.get(key);
                if(path==null)continue;
                try{
                    ImageNgFeatures f=ImageNgDecoder.extract(readStable(new File(cache,path),MAX_IMAGE),
                        ImageNgFeatures.Kind.THUMBNAIL);
                    if(f!=null)result.put(key,f);
                }catch(Exception | OutOfMemoryError ignored){}
            }
            return Arrays.equals(snapshot,readStable(ledger,MAX_LEDGER))?result:Collections.emptyMap();
        }catch(Exception | OutOfMemoryError ignored){return Collections.emptyMap();}
    }

    private static byte[] readStable(File path, int max) throws IOException {
        if (!path.getCanonicalFile().equals(path.getAbsoluteFile()) || !path.isFile())
            throw new IOException("Unrecognized cache entry");
        long size = path.length(), time = path.lastModified();
        if (size <= 0 || size > max || time <= 0) throw new IOException("Invalid cache size");
        byte[] data = new byte[(int)size];
        try (FileInputStream in = new FileInputStream(path)) {
            int at = 0;
            while (at < data.length) {
                int n = in.read(data, at, data.length - at);
                if (n <= 0) throw new IOException("Short read");
                at += n;
            }
            if (in.read() != -1) throw new IOException("Changed cache size");
        }
        if (path.length() != size || path.lastModified() != time
                || !path.getCanonicalFile().equals(path.getAbsoluteFile()))
            throw new IOException("Changed cache entry");
        return data;
    }
}
