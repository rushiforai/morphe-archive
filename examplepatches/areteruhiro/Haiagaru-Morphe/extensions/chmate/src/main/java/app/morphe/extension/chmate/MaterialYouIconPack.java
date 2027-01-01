package app.morphe.extension.chmate;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.util.AtomicFile;
import org.json.JSONObject;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Portable theme assets, loaded off the UI thread and never extracted to arbitrary paths. */
final class MaterialYouIconPack {
    private static final int MAX_ARCHIVE=16*1024*1024, MAX_ICON=1024*1024, MAX_ICONS=64;
    private static volatile List<Bitmap> images=Collections.emptyList();

    private MaterialYouIconPack() {}
    private static AtomicFile file(Context context) {
        return new AtomicFile(new File(context.getFilesDir(),"haiagaru-material-icons.zip"));
    }
    private static byte[] read(InputStream input,int limit) throws IOException {
        ByteArrayOutputStream result=new ByteArrayOutputStream();
        byte[] buffer=new byte[8192];
        for(int count;(count=input.read(buffer))!=-1;) {
            if(result.size()+count>limit)throw new IOException("テーマの容量が上限を超えています");
            result.write(buffer,0,count);
        }
        return result.toByteArray();
    }
    static final class Pack {
        final JSONObject theme;
        final List<Bitmap> icons;
        Pack(JSONObject theme,List<Bitmap> icons){this.theme=theme;this.icons=icons;}
    }
    static Pack decode(byte[] data) throws Exception {
        JSONObject theme=null;
        TreeMap<String,Bitmap> icons=new TreeMap<>();
        Set<String> names=new HashSet<>();
        int total=0;
        try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(data))){
            for(ZipEntry e;(e=zip.getNextEntry())!=null;){
                String name=e.getName();
                if(!names.add(name)||names.size()>MAX_ICONS+2)throw new IOException("テーマ内のファイル数または名前が無効です");
                if(e.isDirectory()&&"icons/".equals(name))continue;
                if("theme.json".equals(name)){
                    byte[] json=read(zip,65536);
                    theme=new JSONObject(new String(json,java.nio.charset.StandardCharsets.UTF_8));
                    MaterialYouEditor.validateTheme(theme);
                }else if(name.matches("icons/[A-Za-z0-9_-]{1,64}\\.(?i:png|jpg|jpeg|webp)")){
                    if(icons.size()>=MAX_ICONS)throw new IOException("アイコンは64枚までです");
                    byte[] encoded=read(zip,MAX_ICON);total+=encoded.length;
                    if(total>MAX_ARCHIVE)throw new IOException("アイコンの合計容量が上限を超えています");
                    BitmapFactory.Options options=new BitmapFactory.Options();
                    options.inJustDecodeBounds=true;
                    BitmapFactory.decodeByteArray(encoded,0,encoded.length,options);
                    int width=options.outWidth,height=options.outHeight;
                    if(width<1||height<1||width>4096||height>4096)throw new IOException("無効な画像: "+name);
                    options.inSampleSize=1;
                    while(Math.max(width,height)/options.inSampleSize>256)options.inSampleSize*=2;
                    options.inJustDecodeBounds=false;
                    Bitmap decoded=BitmapFactory.decodeByteArray(encoded,0,encoded.length,options);
                    if(decoded==null)throw new IOException("画像を読み込めません: "+name);
                    Bitmap icon=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
                    int side=Math.min(decoded.getWidth(),decoded.getHeight());
                    int x=(decoded.getWidth()-side)/2,y=(decoded.getHeight()-side)/2;
                    new Canvas(icon).drawBitmap(decoded,new Rect(x,y,x+side,y+side),new Rect(0,0,128,128),new Paint(Paint.FILTER_BITMAP_FLAG));
                    decoded.recycle();
                    icons.put(name,icon);
                }else throw new IOException("非対応のファイル名: "+name);
                zip.closeEntry();
            }
        }
        if(theme==null)throw new IOException("theme.json がありません");
        return new Pack(theme,Collections.unmodifiableList(new ArrayList<>(icons.values())));
    }
    static synchronized Pack install(Context context,InputStream input) throws Exception {
        byte[] data=read(input,MAX_ARCHIVE);
        Pack pack=decode(data);
        AtomicFile destination=file(context);
        FileOutputStream output=destination.startWrite();
        try{output.write(data);destination.finishWrite(output);}
        catch(IOException error){destination.failWrite(output);throw error;}
        images=pack.icons;
        return pack;
    }
    static synchronized void load(Context context){
        try(InputStream input=file(context).openRead()){
            images=decode(read(input,MAX_ARCHIVE)).icons;
        }catch(Exception ignored){images=Collections.emptyList();}
    }
    static synchronized void clear(Context context){file(context).delete();images=Collections.emptyList();}
    static synchronized void export(Context context,OutputStream output) throws Exception {
        try(ZipOutputStream zip=new ZipOutputStream(output)){
            zip.putNextEntry(new ZipEntry("theme.json"));
            zip.write(MaterialYouEditor.snapshot(FeatureSwitches.prefs(context),0).toString(2)
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8));
            zip.closeEntry();
            if(!file(context).getBaseFile().isFile())return;
            try(ZipInputStream in=new ZipInputStream(file(context).openRead())){
                for(ZipEntry entry;(entry=in.getNextEntry())!=null;){
                    if(entry.getName().matches("icons/[A-Za-z0-9_-]{1,64}\\.(?i:png|jpg|jpeg|webp)")){
                        zip.putNextEntry(new ZipEntry(entry.getName()));
                        zip.write(read(in,MAX_ICON));
                        zip.closeEntry();
                    }
                    in.closeEntry();
                }
            }
        }
    }
    static Bitmap select(String key){
        List<Bitmap> current=images;
        if(current.isEmpty()||key==null||key.isEmpty())return null;
        return current.get((key.hashCode()&0x7fffffff)%current.size());
    }
}
