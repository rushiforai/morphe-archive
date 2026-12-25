/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.provider.MediaStore;
import android.text.*;
import android.widget.*;
import app.zaxor.extension.zalo.chat.ChatExporter;
import app.zaxor.extension.zalo.chat.ChatExporter.Record;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.*;
import org.json.JSONObject;
import static app.zaxor.extension.zalo.settings.Wave901.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;
import static app.zaxor.extension.zalo.settings.Studio.*;

public final class ArchiveTools {
    static final java.util.concurrent.ExecutorService workers=java.util.concurrent.Executors.newFixedThreadPool(2);
    static boolean visible(Activity a,String ac,String id,String action){return !a.isFinishing()&&!a.isDestroyed()&&a==ZaloEnv.resumedActivity(a)&&accessible(a,ac,id)&&enabled(a,action);}
    static void open(Activity a,String ac,String id,String action){
        open(a, ac, id, action, null);
    }
    static void open(Activity a, String ac, String id, String action, CalendarJump jump) {
        AlertDialog.Builder prompt=new AlertDialog.Builder(a).setTitle(title(a,action)).setNegativeButton(android.R.string.cancel,null);
        EditText input=new EditText(a);
        if(action.equals("ocr")){input.setHint(label(a,"Find text in up to 20 recent images","Tìm chữ trong tối đa 20 ảnh gần nhất"));prompt.setView(input);}
        else if(action.equals("pdf"))prompt.setMessage(label(a,"Save up to 500 recent messages in Downloads/Zalo as a readable PDF?","Lưu tối đa 500 tin gần đây thành PDF không mã hóa trong Download/Zalo?"));
        else prompt.setMessage(label(a,"Read up to 500 recent messages on this device? No files will be deleted.","Đọc tối đa 500 tin gần đây trên máy? Không xóa tệp nào."));
        prompt.setPositiveButton(android.R.string.ok,(d,w)->{
            String query=input.getText().toString().trim();if(action.equals("ocr")&&query.isEmpty())return;
            if(!visible(a,ac,id,action))return;note(a,label(a,"Processing on this device…","Đang xử lý trên máy…"));
            workers.execute(()->{try{
                if(!accessible(a,ac,id))return;
                List<Record> rows = ChatExporter.loadForTools(a, id, true, jump == null ? null : jump::remember);
                if(rows==null||rows.isEmpty())throw new IOException();
                if(!accessible(a,ac,id)||!enabled(a,action))return;
                if(action.equals("calendar")) {
                    ChatCalendar calendar = new ChatCalendar(a, ac, id, rows, jump);
                    main.post(calendar::show);
                    return;
                }
                if(action.equals("translate")){
                    ArrayList<String> texts=new ArrayList<>();for(int j=rows.size()-1;j>=0&&texts.size()<30;j--){Record r=rows.get(j);if(!r.outgoing&&!r.body.trim().isEmpty())texts.add(r.body);}
                    main.post(()->{if(!visible(a,ac,id,action))return;if(texts.isEmpty()){note(a,label(a,"No incoming text","Không có tin chữ đến"));return;}
                        new AlertDialog.Builder(a).setTitle(label(a,"Select a message","Chọn tin cần dịch")).setItems(texts.toArray(new String[0]),(dialog,i)->{if(visible(a,ac,id,action))ComposerTools.translate(a,texts.get(i),null,0,0);}).show();});return;
                }
                if (action.equals("photos")) {
                    PhotoBatch.prepare(a, ac, id, media(a, rows));
                    return;
                }
                String result;
                if(action.equals("pdf")){byte[] bytes=pdf(rows);if(!accessible(a,ac,id)||!enabled(a,action))return;publish(a,bytes);SessionResults.record(SessionResults.Operation.PDF, SessionResults.Result.SAVED);result=label(a,"Saved under Downloads/Zalo","Đã lưu trong Download/Zalo");}
                else{List<File> files=media(a,rows);if(action.equals("ocr"))result=search(a,ac,id,files,query);else result=summary(a,files,action.equals("dupes"));}
                String text=result;main.post(()->{if(visible(a,ac,id,action))new AlertDialog.Builder(a).setTitle(title(a,action)).setMessage(text).setPositiveButton(android.R.string.ok,null).show();});
            }catch(Exception|LinkageError|OutOfMemoryError ex){if(action.equals("pdf"))SessionResults.record(SessionResults.Operation.PDF, SessionResults.Result.FAILED);note(a,label(a,"No readable data or operation unavailable","Chưa có dữ liệu đọc được hoặc không thể xử lý"));}});
        }).show();
    }
    static List<File> media(Context c,List<Record> rows)throws IOException{
        Set<File> distinct=new LinkedHashSet<>();String cache=c.getCacheDir().getCanonicalPath()+File.separator,mediaDir=new File(c.getFilesDir(),"zalo").getCanonicalPath()+File.separator;
        for(int i=rows.size()-1;i>=0;i--){String path=rows.get(i).localPhotoPath;if(path==null||!path.startsWith("/")||path.contains(".."))continue;
            File f=new File(path).getCanonicalFile();String name=f.getPath();if(!name.startsWith("/storage/")&&!name.startsWith(cache)&&!name.startsWith(mediaDir))continue;
            if(f.isFile()&&f.canRead()&&f.length()>0)distinct.add(f);
        }return new ArrayList<>(distinct);
    }
    static boolean photo(File f){return f.getName().toLowerCase(Locale.ROOT).matches(".*\\.(png|jpe?g|webp|heif|heic|gif|bmp)$");}
    static String digest(File f)throws Exception{
        MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream stream=new BufferedInputStream(new FileInputStream(f))){byte[] buf=new byte[65536];int n;while((n=stream.read(buf))!=-1)md.update(buf,0,n);}
        return Base64.getEncoder().encodeToString(md.digest());
    }
    static List<List<File>> duplicates(List<File> files)throws Exception{
        Map<Long,List<File>> sizes=new LinkedHashMap<>();for(File f:new LinkedHashSet<>(files))if(photo(f)||f.getName().toLowerCase(Locale.ROOT).matches(".*\\.(mp4|mov|mkv|webm|3gp)$"))sizes.computeIfAbsent(f.length(),k->new ArrayList<>()).add(f);
        Map<String,List<File>> groups=new LinkedHashMap<>();for(List<File> bucket:sizes.values())if(bucket.size()>1)for(File f:bucket)groups.computeIfAbsent(digest(f),k->new ArrayList<>()).add(f);
        List<List<File>> result=new ArrayList<>();for(List<File> group:groups.values())if(group.size()>1)result.add(group);return result;
    }
    static String summary(Context c,List<File> files,boolean find)throws Exception{
        long size=0;for(File f:files)size+=f.length();StringBuilder b=new StringBuilder().append(files.size()).append(label(c," accessible files · "," tệp truy cập được · ")).append(android.text.format.Formatter.formatFileSize(c,size));
        if(find){List<List<File>> groups=duplicates(files);b.append("\n").append(groups.size()).append(label(c," duplicate groups"," nhóm trùng"));
            for(List<File> set:groups){b.append("\n\n");for(File f:set)b.append(f.getName()).append("\n");}}
        else{files.sort((x,y)->Long.compare(y.length(),x.length()));for(int i=0;i<Math.min(12,files.size());i++){File f=files.get(i);b.append("\n").append(f.getName()).append(" · ").append(android.text.format.Formatter.formatFileSize(c,f.length()));}}
        return b.toString();
    }
    static byte[] pdf(List<Record> rows)throws IOException{
        TextPaint ink=new TextPaint(Paint.ANTI_ALIAS_FLAG);ink.setTextSize(12);ink.setColor(Color.BLACK);
        java.text.SimpleDateFormat date=new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",Locale.ROOT);
        PdfDocument doc=new PdfDocument();try(ByteArrayOutputStream out=new ByteArrayOutputStream()){
            PdfDocument.Page page=null;int y=0,number=0;try{
                for(Record row:rows){String text=date.format(new Date(row.timestamp))+"    "+row.sender+"\n"+row.body;
                    StaticLayout layout=StaticLayout.Builder.obtain(text,0,text.length(),ink,515).setIncludePad(false).build();
                    int first=0;while(first<layout.getLineCount()){
                        if(page==null||y>774){if(page!=null){doc.finishPage(page);page=null;}if(++number>250)throw new IOException();
                            page=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,number).create());page.getCanvas().drawText("Zalo  ·  "+number,40,817,ink);y=40;}
                        int top=layout.getLineTop(first),last=first;
                        while(last+1<layout.getLineCount()&&layout.getLineBottom(last+1)-top<=790-y)last++;
                        int height=layout.getLineBottom(last)-top;Canvas canvas=page.getCanvas();canvas.save();canvas.clipRect(40,y,555,y+height);canvas.translate(40,y-top);layout.draw(canvas);canvas.restore();y+=height+10;first=last+1;
                    }
                }
            }finally{if(page!=null)doc.finishPage(page);}
            doc.writeTo(out);return out.toByteArray();
        }finally{doc.close();}
    }
    static void publish(Context c,byte[] bytes)throws IOException{publish(c,bytes,".pdf","application/pdf");}
    static void publish(Context c,byte[] bytes,String suffix,String mime)throws IOException{
        ContentResolver r=c.getContentResolver();ContentValues v=new ContentValues();v.put("_display_name","Zalo-"+System.currentTimeMillis()+suffix);v.put("mime_type",mime);v.put("relative_path","Download/Zalo");v.put("is_pending",1);
        Uri uri=r.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);if(uri==null)throw new IOException();boolean done=false;
        try{try(OutputStream stream=r.openOutputStream(uri)){if(stream==null)throw new IOException();stream.write(bytes);}v.clear();v.put("is_pending",0);if(r.update(uri,v,null,null)!=1)throw new IOException();done=true;}finally{if(!done)r.delete(uri,null,null);}
    }
    static String fold(String s){return Normalizer.normalize(s.toLowerCase(Locale.ROOT).replace('đ','d'),Normalizer.Form.NFD).replaceAll("\\p{M}+","");}
    public static String engine(){return "";}
    static String recognize(Bitmap image,String script)throws Exception{
        Class<?> type=Class.forName(engine());Object worker=type.getDeclaredConstructor().newInstance();Method client=null,scan=null;
        for(Method m:type.getDeclaredMethods())if(Arrays.equals(m.getParameterTypes(),new Class[]{String.class})&&Closeable.class.isAssignableFrom(m.getReturnType()))client=m;
        if(client==null)throw new NoSuchMethodException();
        for(Method m:type.getDeclaredMethods())if(Modifier.isStatic(m.getModifiers())&&m.getParameterCount()==2&&m.getParameterTypes()[0]==client.getReturnType())scan=m;
        if(scan==null)throw new NoSuchMethodException();Class<?> input=scan.getParameterTypes()[1];
        try(Closeable recognizer=(Closeable)client.invoke(worker,script)){
            Object result=scan.invoke(null,recognizer,input.getConstructor(Bitmap.class).newInstance(image));
            for(Field field:result.getClass().getDeclaredFields())if(field.getType()==List.class){field.setAccessible(true);StringBuilder b=new StringBuilder();
                for(Object block:(List<?>)field.get(result))for(Field part:block.getClass().getDeclaredFields())if(part.getType()==String.class){part.setAccessible(true);String value=(String)part.get(block);if(value!=null&&!value.matches("(und|en|vi|zh|ja|ko)"))b.append(value).append('\n');}
                return b.toString();}
        }throw new IOException("model unavailable");
    }
    static String search(Context c,String ac,String id,List<File> files,String query){
        int checked=0,failed=0,matched=0;StringBuilder names=new StringBuilder();String wanted=fold(query);
        for(File f:files){if(checked+failed>=20||!enabled(c,"ocr")||!accessible(c,ac,id))break;if(!photo(f))continue;
            Bitmap image=null;try{BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;BitmapFactory.decodeFile(f.getPath(),o);o.inSampleSize=1;
                while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>1600)o.inSampleSize*=2;o.inJustDecodeBounds=false;image=BitmapFactory.decodeFile(f.getPath(),o);if(image==null)throw new IOException();
                boolean ok=false,found=false;for(String script:enabled(c,"scripts")?new String[]{"latin","chinese","japanese","korean"}:new String[]{"latin"}){
                    try{String text=recognize(image,script);ok=true;if(fold(text).contains(wanted)){found=true;break;}}catch(Exception ignored){} }
                if(!ok){failed++;continue;}checked++;if(found){matched++;names.append("\n").append(f.getName());}
            }catch(Exception ex){failed++;}finally{if(image!=null)image.recycle();}
        }
        return label(c,"Matches / scanned ","Khớp / đã quét ")+matched+" / "+checked+"\n"+label(c,"Unreadable or missing model ","Không đọc được hoặc thiếu mô hình ")+failed+names;
    }
    static File folder(Context c,String ac){return new File(c.getNoBackupFilesDir(),"studio-"+ConversationTools.token(ac,"backup"));}
    static File[] files(File folder){File[] f=folder.listFiles((dir,name)->name.matches("[0-9]{13}\\.json"));if(f==null)return new File[0];Arrays.sort(f,Comparator.reverseOrder());return f;}
    static boolean snapshot(File dir,Map<String,?> prefs,long now)throws Exception{
        File[] previous=files(dir);if(previous.length>0&&now-previous[0].lastModified()<86400000L&&now>=previous[0].lastModified())return false;
        if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException();String json=SettingsBackup.exportToJson(prefs,"26.12.01");if(!SettingsBackup.parseBackupJson(json).isOk())throw new IOException();
        JSONObject local=new JSONObject();for(String k:Transparency.catalog.keySet()){if(prefs.get(k) instanceof Boolean b)local.put(k,b);}
        for(int i=0;i<SHORTCUTS.length;i++){String k=PREFIX+"button_"+i;if(prefs.get(k) instanceof Boolean b)local.put(k,b);}
        for(String key:new String[]{LocalPolicy.P+"from",LocalPolicy.P+"to",LocalPolicy.P+"strength",ViewerSpeed.RATE})if(prefs.get(key) instanceof Integer n)local.put(key,n);
        byte[] data=new JSONObject().put("portable",new JSONObject(json)).put("studio",local).toString().getBytes(StandardCharsets.UTF_8);
        File temp=File.createTempFile("snapshot-",".part",dir),dest=new File(dir,now+".json");try{
            try(FileOutputStream stream=new FileOutputStream(temp)){stream.write(data);stream.getFD().sync();}
            if(!temp.renameTo(dest))throw new IOException();dest.setLastModified(now);
        }finally{temp.delete();}
        File[] after=files(dir);for(int i=3;i<after.length;i++)after[i].delete();return true;
    }
    public static void startup(){try{Context c=ctx();if(c==null)return;main.postDelayed(()->{if(!enabled(c,"backup"))return;String ac=account();if(!ConversationTools.valid(ac))return;
        io.execute(()->{try{if(enabled(c,"backup")&&ac.equals(account())){snapshot(folder(c,ac),ZaxorPrefs.of(c).getAll(),System.currentTimeMillis());Transparency.hit("backup");}}catch(Exception ignored){note(c,label(c,"Snapshot failed","Sao lưu thất bại"));}});},5000);}catch(RuntimeException ignored){}}
    static void restore(SharedPreferences prefs,String data)throws Exception{
        JSONObject root=new JSONObject(data);SettingsBackup.ParseResult parsed=SettingsBackup.parseBackupJson(root.getJSONObject("portable").toString());if(!parsed.isOk())throw new IOException();
        JSONObject local=root.getJSONObject("studio");SettingsBackup.applyParsed(prefs,parsed);SharedPreferences.Editor ed=prefs.edit();
        for(Map.Entry<String,Integer> entry:Transparency.numeric(local).entrySet())ed.putInt(entry.getKey(),entry.getValue());
        for(String k:Transparency.catalog.keySet()){if(local.opt(k) instanceof Boolean b)ed.putBoolean(k,b);}
        for(int i=0;i<SHORTCUTS.length;i++){String k=PREFIX+"button_"+i;if(local.opt(k) instanceof Boolean b)ed.putBoolean(k,b);}ed.apply();
    }
    static void snapshots(Activity a){if(a==null)return;String ac=account();if(!ConversationTools.valid(ac)){note(a,label(a,"Sign in first","Cần đăng nhập trước"));return;}
        File[] list=files(folder(a,ac));if(list.length==0){note(a,label(a,"Enable backups and reopen Zalo","Bật sao lưu rồi mở lại Zalo"));return;}
        String[] names=new String[list.length];for(int i=0;i<list.length;i++)names[i]=new Date(list[i].lastModified()).toString();
        new AlertDialog.Builder(a).setTitle(label(a,"Restore a snapshot","Khôi phục cài đặt")).setItems(names,(dialog,index)->Transparency.preview(a,ac,list[index])).show();
    }
}
