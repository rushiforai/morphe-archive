package dev.rikunode.futatabi.imageng;

import android.content.Context;
import java.io.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Guarded in-process transport; only numeric, transient catalog identities cross JNI. */
final class ImageNgNative {
    private static final String[] BASES={"https://img.2chan.net/b/","https://may.2chan.net/b/",
        "https://jun.2chan.net/jun/","http://127.0.0.1:18765/aimoge/",
        "http://127.0.0.1:18765/animanch/","http://127.0.0.1:18765/mebuki/"};
    private ImageNgNative(){}
    private static final String SHA="92b081dc5304308f5c5691ca626716e0a4d481d97670ab19e9d636779bb504f4";
    private static final int SIZE=6304;
    private static boolean verified(File f)throws Exception{
        if(!f.isFile()||f.length()!=SIZE||!f.getCanonicalFile().equals(f.getAbsoluteFile()))return false;
        MessageDigest md=MessageDigest.getInstance("SHA-256");
        try(InputStream in=new FileInputStream(f)){
            byte[] buf=new byte[4096];int n,total=0;
            while((n=in.read(buf))!=-1){total+=n;if(total>SIZE)return false;md.update(buf,0,n);}
            if(total!=SIZE)return false;
        }
        StringBuilder hash=new StringBuilder();
        for(byte b:md.digest())hash.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
        return SHA.contentEquals(hash);
    }
    // Patcher versions may compress newly added native libraries even when
    // extractNativeLibs=false. Load the verified resource from private code cache instead.
    static synchronized boolean load(Context context){
        File tmp=null;
        try{
            File dir=context.getCodeCacheDir().getCanonicalFile();
            File target=new File(dir,"futatabi-imageng-"+SHA+".so");
            if(!verified(target)){
                tmp=File.createTempFile("futatabi-imageng-", ".tmp",dir);
                try(InputStream in=context.getAssets().open("futatabi-image-ng/runtime.bin");
                    FileOutputStream out=new FileOutputStream(tmp)){
                    if(!tmp.setReadOnly())throw new IOException("native resource permissions");
                    byte[] buf=new byte[4096];int n,total=0;
                    while((n=in.read(buf))!=-1){total+=n;if(total>SIZE)throw new IOException("native resource length");out.write(buf,0,n);}
                    if(total!=SIZE)throw new IOException("native resource length");
                    out.getFD().sync();
                }
                if(!verified(tmp)||!tmp.renameTo(target))throw new IOException("native resource verification");
            }
            if(!verified(target)||!target.setReadOnly())return false;
            System.load(target.getAbsolutePath());return true;
        }catch(Exception|LinkageError e){android.util.Log.w("FutatabiImageNg","Native resource load failed: "+e.getClass().getSimpleName()+": "+e.getMessage());return false;}
        finally{if(tmp!=null&&tmp.exists())tmp.delete();}
    }
    static native int publish(int variant,byte[] rows);
    private static native byte[] selected();
    private static native byte[] observed();
    static final class Observation {
        final long sequence;
        final ImageNgCatalogIndex.Key key;
        Observation(long sequence,ImageNgCatalogIndex.Key key){this.sequence=sequence;this.key=key;}
    }
    static Observation selection(){return parse(selected(),0);}
    static List<Observation> observations(){
        byte[] bytes=observed();
        List<Observation> list=new ArrayList<>();
        if(bytes==null||bytes.length%28!=0||bytes.length>512*28)return list;
        for(int i=0;i<bytes.length;i+=28){
            Observation o=parse(bytes,i);
            if(o!=null)list.add(o);
        }
        return list;
    }
    private static Observation parse(byte[] b,int at){
        if(b==null||at<0||at+28>b.length)return null;
        long seq=0;
        for(int j=0;j<4;j++)seq|=(long)(b[at+j]&255)<<(8*j);
        int board=b[at+4]&255,v=b[at+5]&255,n=b[at+6]&255;
        if(seq==0||(seq&1)!=0||board<1||board>6||v>1||n<10||n>20)return null;
        ImageNgCatalogIndex.Key key=ImageNgCatalogIndex.key(BASES[board-1],
            new String(b,at+7,n,StandardCharsets.US_ASCII),ImageNgCatalogIndex.Variant.values()[v]);
        return key==null?null:new Observation(seq,key);
    }
}
