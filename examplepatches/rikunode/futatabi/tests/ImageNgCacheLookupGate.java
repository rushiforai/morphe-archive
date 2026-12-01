package dev.rikunode.futatabi.imageng;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

/** Android-only fixture gate; never touches the installed app's cache. */
public final class ImageNgCacheLookupGate {
    static final String[] BASES = {
        "https://img.2chan.net/b/", "https://may.2chan.net/b/", "https://jun.2chan.net/jun/",
        "http://127.0.0.1:18765/aimoge/", "http://127.0.0.1:18765/animanch/",
        "http://127.0.0.1:18765/mebuki/"
    };
    static final String ID = "1234567890123";
    static final String NAME = "12345678-1234-1234-9234-123456789abc.jpg";
    static int checks;
    static void check(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
        checks++;
    }
    static void write(File f, byte[] b) throws Exception {
        try (FileOutputStream out = new FileOutputStream(f)) { out.write(b); }
    }
    static JSONObject row(String url, String name) throws Exception {
        return new JSONObject().put("url", url).put("key",url).put("relativePath",name);
    }
    static void ledger(File f, JSONObject... rows) throws Exception {
        JSONArray a = new JSONArray();
        for (JSONObject row: rows) a.put(row);
        write(f,a.toString().getBytes(StandardCharsets.UTF_8));
    }
    public static void main(String[] args) throws Exception {
        File root = new File(args[0]);
        if (!root.mkdir()) throw new AssertionError("fresh fixture directory required");
        File cache = new File(root,"MyJsonCacheManager"), ledger = new File(root,"MyJsonCacheManager.json");
        if (!cache.mkdir()) throw new AssertionError("cache directory");
        File image = new File(cache, NAME);
        try {
            Bitmap bm = Bitmap.createBitmap(64, 48, Bitmap.Config.ARGB_8888);
            try {
                for (int y=0;y<48;y++) for(int x=0;x<64;x++)
                    bm.setPixel(x,y,0xff000000|(((x*7+y*3)&255)*0x010101));
                try (FileOutputStream out = new FileOutputStream(image)) {
                    check(bm.compress(Bitmap.CompressFormat.JPEG,85,out),"JPEG fixture");
                }
            } finally { bm.recycle(); }
            for (int i=0;i<BASES.length;i++) for (ImageNgCatalogIndex.Variant variant: ImageNgCatalogIndex.Variant.values()) {
                String base = BASES[i], url = base+(variant==ImageNgCatalogIndex.Variant.CAT?"cat/":"thumb/")+ID+"s.jpg";
                ImageNgCatalogIndex.Key key = ImageNgCatalogIndex.key(base,ID,variant);
                check(key!=null&&ImageNgCacheLookup.matches(url,key),"identity");
                ledger(ledger,row(url,NAME));
                ImageNgFeatures f = ImageNgCacheLookup.extract(ledger,cache,key);
                check(f!=null && f.kind==ImageNgFeatures.Kind.THUMBNAIL && f.phash!=null && f.dhash!=null && Math.abs(f.aspectRatio-4.0/3)<0.001,"actual decoder");
                String other = base+(variant==ImageNgCatalogIndex.Variant.CAT?"thumb/":"cat/")+ID+"s.jpg";
                ledger(ledger,row(other,NAME));
                check(ImageNgCacheLookup.extract(ledger,cache,key)==null,"other variant");
                ledger(ledger,row(url,NAME).put("key","resized_"+url));
                check(ImageNgCacheLookup.extract(ledger,cache,key)==null,"resized key");
                ledger(ledger,row(url,NAME),row(url,NAME));
                check(ImageNgCacheLookup.extract(ledger,cache,key)==null,"duplicate");
                ledger(ledger,row(url,"../"+NAME));
                check(ImageNgCacheLookup.extract(ledger,cache,key)==null,"path escape");
                if(i<3) {
                    ledger(ledger,row(url.replace("https:","http:"),NAME));
                    check(ImageNgCacheLookup.extract(ledger,cache,key)!=null,"stock HTTP alias");
                }
                ledger(ledger,row(url+"?x=1",NAME));
                check(ImageNgCacheLookup.extract(ledger,cache,key)==null,"unverified URL suffix");
            }
            java.util.List<ImageNgCatalogIndex.Key> keys=new java.util.ArrayList<>();
            java.util.List<JSONObject> all=new java.util.ArrayList<>();
            for(String base:BASES)for(ImageNgCatalogIndex.Variant variant:ImageNgCatalogIndex.Variant.values()){
                keys.add(ImageNgCatalogIndex.key(base,ID,variant));
                all.add(row(base+(variant==ImageNgCatalogIndex.Variant.CAT?"cat/":"thumb/")+ID+"s.jpg",NAME));
            }
            ledger(ledger,all.toArray(new JSONObject[0]));
            java.util.Map<ImageNgCatalogIndex.Key,ImageNgFeatures> batch=ImageNgCacheLookup.extractBatch(ledger,cache,keys);
            check(batch.size()==12,"batch all boards and variants");
            for(ImageNgCatalogIndex.Key key:keys)check(batch.get(key)!=null&&batch.get(key).sha256.equals(batch.get(keys.get(0)).sha256),"batch exact identity");
            all.add(all.get(0));
            ledger(ledger,all.toArray(new JSONObject[0]));
            batch=ImageNgCacheLookup.extractBatch(ledger,cache,keys);
            check(batch.size()==11&&!batch.containsKey(keys.get(0)),"batch duplicate isolated");
            check(ImageNgCacheLookup.extractBatch(ledger,cache,java.util.Collections.singletonList(keys.get(0))).isEmpty(),"single ambiguous batch");
            System.out.println("PASS "+checks+" assertions; Android JPEG decoding, six board identities, two variants, fail-open cache lookup");
        } finally {
            image.delete(); ledger.delete(); cache.delete(); root.delete();
        }
    }
}
