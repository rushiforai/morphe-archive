package dev.rikunode.futatabi.morpheprobe;

import android.app.Instrumentation;
import android.os.Bundle;
import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import dev.rikunode.futatabi.imageng.ImageNgCacheLookup;
import dev.rikunode.futatabi.imageng.ImageNgCatalogIndex;
import dev.rikunode.futatabi.imageng.ImageNgFeatures;

public final class ImageNgMorpheProbe extends Instrumentation {
    private static final String[][] PREFIXES = {
        {"img","https://img.2chan.net/b/cat/","https://img.2chan.net/b/thumb/","http://img.2chan.net/b/cat/","http://img.2chan.net/b/thumb/"},
        {"may","https://may.2chan.net/b/cat/","https://may.2chan.net/b/thumb/","http://may.2chan.net/b/cat/","http://may.2chan.net/b/thumb/"},
        {"jun","https://jun.2chan.net/jun/cat/","https://jun.2chan.net/jun/thumb/","http://jun.2chan.net/jun/cat/","http://jun.2chan.net/jun/thumb/"},
        {"aimoge","http://127.0.0.1:18765/aimoge/cat/","http://127.0.0.1:18765/aimoge/thumb/"},
        {"animanch","http://127.0.0.1:18765/animanch/cat/","http://127.0.0.1:18765/animanch/thumb/"},
        {"mebuki","http://127.0.0.1:18765/mebuki/cat/","http://127.0.0.1:18765/mebuki/thumb/"}
    };
    private static byte[] read(File f,int max)throws Exception {
        if(!f.isFile()||f.length()<=0||f.length()>max)throw new Exception("missing/oversized ledger");
        try(FileInputStream in=new FileInputStream(f);ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){if(out.size()+n>max)throw new Exception("ledger limit");out.write(b,0,n);}return out.toByteArray();
        }
    }
    private static long[] tree(File f){long[] v=new long[2];File[] a=f.listFiles();if(a==null)return v;for(File x:a){if(x.isFile()){v[0]++;v[1]+=x.length();}}return v;}
    @Override public void onCreate(Bundle b){super.onCreate(b);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();
        try {
            Context c=getTargetContext(); if (!"com.nanasaki.ftutter.videogate".equals(c.getPackageName())) throw new IllegalStateException("Isolated clone required"); File ledger=new File(c.getFilesDir(),"MyJsonCacheManager.json");
            File cache=new File(c.getCacheDir(),"MyJsonCacheManager");
            result.putBoolean("ledger_exists",ledger.isFile());
            result.putLong("ledger_bytes",ledger.isFile()?ledger.length():0);
            long[] stats=tree(cache);result.putLong("cache_file_count",stats[0]);result.putLong("cache_bytes",stats[1]);
            if(!ledger.isFile()){finish(1,result);return;}
            JSONArray rows=new JSONArray(new String(read(ledger,8*1024*1024),StandardCharsets.UTF_8));
            result.putInt("ledger_rows",rows.length());
            Map<String,Integer> candidates=new LinkedHashMap<>(),features=new LinkedHashMap<>();
            int malformed=0, resized=0, attempted=0;
            for(int i=0;i<rows.length()&&i<50000;i++){
                JSONObject row=rows.optJSONObject(i);if(row==null){malformed++;continue;}
                String url=row.optString("url","");String keyValue=row.optString("key","");
                for(String[] p:PREFIXES){
                    for(int v=1;v<p.length;v++){
                        String prefix=p[v];if(!url.startsWith(prefix)||!url.endsWith("s.jpg"))continue;
                        String number=url.substring(prefix.length(),url.length()-5);
                        if(!number.matches("[0-9]{10,20}"))continue;
                        String board=p[0],variant=(v%2==1)?"CAT":"THUMB";
                        String k=board+"/"+variant;candidates.put(k,candidates.getOrDefault(k,0)+1);

                        if(!keyValue.isEmpty()&&!keyValue.equals(url)){resized++;continue;}
                        ImageNgCatalogIndex.Key identity=ImageNgCatalogIndex.key(prefix.substring(0,prefix.indexOf(variant.equals("CAT")?"cat/":"thumb/")),number,
                            ImageNgCatalogIndex.Variant.valueOf(variant));
                        if(identity==null || attempted>=64)continue; attempted++;
                        ImageNgFeatures f=ImageNgCacheLookup.extract(c,identity);
                        if(f!=null){features.put(k,features.getOrDefault(k,0)+1);}
                    }
                }
            }
            result.putString("board_variant_candidates",candidates.toString());
            result.putString("board_variant_decoded",features.toString());
            result.putInt("resized_key_rows",resized);
            result.putInt("attempted_decodes",attempted);
            result.putInt("malformed_rows",malformed);
            finish(0,result);
        } catch(Throwable e) {result.putString("error",e.getClass().getSimpleName()+": "+String.valueOf(e.getMessage()));finish(2,result);}
    }
}
