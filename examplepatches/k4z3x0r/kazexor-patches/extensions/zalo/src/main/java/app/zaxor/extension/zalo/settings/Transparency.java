/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.*;
import org.json.JSONObject;
import app.zaxor.aurora.AuroraRedactor;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;
import static app.zaxor.extension.zalo.settings.Wave901.*;
import static app.zaxor.extension.zalo.settings.ConversationTools.label;
import static app.zaxor.extension.zalo.settings.LocalPolicy.*;

/** No message text, raw identifiers, preference values or account names in exported diagnostics. */
public final class Transparency {
    static final String[][] OPTIONS={
        {"history","Lab switch history and undo","Nhật ký và hoàn tác công tắc Lab","Only this session, up to 30 changes","Chỉ trong phiên này, tối đa 30 lần đổi"},
        {"profile","Chat confirmation profiles","Cấu hình xác nhận từng hội thoại","Long press a chat and open Chat tools","Nhấn giữ hội thoại rồi mở Công cụ chat"},
        {"night","Scheduled notification privacy","Ẩn nội dung thông báo theo giờ","New alerts only, local time, initially 22–07","Chỉ thông báo mới, giờ địa phương, ban đầu 22–07"},
        {"recipient","Confirm text recipient","Xác nhận người nhận tin chữ","Uses the existing send dialog, including its temporary unlock","Dùng hộp xác nhận sẵn có, tôn trọng thời gian mở khóa tạm"},
        {"copy","Checked copy in composer","Sao chép có cảnh báo khi soạn tin","Use Checked copy in the composer toolbar. No clipboard reads.","Chọn Sao chép có kiểm tra ở thanh soạn tin. Không đọc bộ nhớ tạm."},
        {"bytes","Check file size before sending","Kiểm tra dung lượng trước khi gửi tệp","Shows unknown when local file details are unavailable","Báo chưa xác định nếu thiếu thông tin tệp cục bộ"},
        {"network","Photo quality by network","Chất lượng ảnh theo mạng","Original on unmetered Wi-Fi, app default on mobile or metered Wi-Fi","Ảnh gốc trên Wi-Fi không tính phí, mặc định Zalo khi dùng dữ liệu di động hoặc Wi-Fi tính phí"},
        {"contrast","Bubble contrast","Độ tương phản bong bóng","Lighten in light mode, darken in dark mode","Tăng sáng ở giao diện sáng, giảm sáng ở giao diện tối"},
        {"vision","Large Lab controls","Chữ lớn và nút dễ chạm trong Lab","Reopen the Lab to apply","Mở lại Lab để áp dụng"}
    };
    static final Set<String> seen=ConcurrentHashMap.newKeySet();
    static void hit(String key){seen.add(key);}
    static final Map<String,String[]> catalog=new LinkedHashMap<>();
    static {
        for(String[] o:Studio.OPTIONS)catalog.put(Studio.PREFIX+o[0],o);
        for(String[] o:OPTIONS)catalog.put(P+o[0],o);
    }
    static String name(Context c,String key){
        if(key.equals(P+"from"))return label(c,"Start hour","Giờ bắt đầu");
        if(key.equals(P+"to"))return label(c,"End hour","Giờ kết thúc");
        if(key.equals(P+"strength"))return label(c,"Contrast level","Mức tương phản");
        String[] o=catalog.get(key);return o==null?key:label(c,o[1],o[2]);}
    static final class Change {
        final String key;final Boolean before,after;final long when=System.currentTimeMillis();
        Change(String key,Boolean before,Boolean after){this.key=key;this.before=before;this.after=after;}
    }
    static final class Journal implements SharedPreferences.OnSharedPreferenceChangeListener {
        final Map<String,Boolean> last=new HashMap<>();final Deque<Change> changes=new ArrayDeque<>();
        SharedPreferences prefs;
        synchronized void attach(SharedPreferences p){
            if(prefs==p)return;if(prefs!=null)prefs.unregisterOnSharedPreferenceChangeListener(this);
            prefs=p;last.clear();changes.clear();for(String k:catalog.keySet())last.put(k,value(k));p.registerOnSharedPreferenceChangeListener(this);
        }
        Boolean value(String key){return prefs.contains(key)?prefs.getBoolean(key,false):null;}
        public synchronized void onSharedPreferenceChanged(SharedPreferences p,String key){
            if(p!=prefs)return;
            if(key==null){last.clear();changes.clear();return;}
            if(key.equals("zaxor_master_pause")&&p.getBoolean(key,false)){changes.clear();return;}
            if(!catalog.containsKey(key))return;
            Boolean after=value(key),before=last.put(key,after);
            if(!p.getBoolean(P+"history",false)){changes.clear();return;}
            if(key.equals(P+"history")||Objects.equals(before,after)||p.getBoolean("zaxor_master_pause",false))return;
            changes.addFirst(new Change(key,before,after));while(changes.size()>30)changes.removeLast();hit("history");
        }
        synchronized boolean undo(Change expected){
            if(expected==null||expected!=changes.peekFirst()||!prefs.getBoolean(P+"history",false)||prefs.getBoolean("zaxor_master_pause",false)||!Objects.equals(value(expected.key),expected.after))return false;
            changes.removeFirst();last.put(expected.key,expected.before);SharedPreferences.Editor e=prefs.edit();
            if(expected.before==null)e.remove(expected.key);else e.putBoolean(expected.key,expected.before);e.apply();return true;
        }
    }
    static final Journal journal=new Journal();
    static void history(Activity a){
        if(!onHere(a,"history")){note(a,label(a,"Turn on Lab history first","Bật nhật ký Lab trước"));return;}
        StringBuilder text=new StringBuilder();Change first=journal.changes.peekFirst();
        for(Change x:journal.changes)text.append(android.text.format.DateFormat.format("HH:mm:ss",x.when)).append("  ").append(name(a,x.key)).append(" · ").append(Boolean.TRUE.equals(x.after)?label(a,"On","Bật"):label(a,"Off","Tắt")).append('\n');
        AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle(label(a,"Lab history","Nhật ký Lab")).setMessage(first==null?label(a,"No changes yet","Chưa có thay đổi"):text.toString()).setNegativeButton(android.R.string.cancel,null);
        if(first!=null)b.setPositiveButton(label(a,"Undo latest","Hoàn tác lần cuối"),(d,i)->note(a,journal.undo(first)?label(a,"Undone. Reopen Lab.","Đã hoàn tác. Mở lại Lab."):label(a,"Settings changed. Check again.","Cài đặt đã đổi. Hãy kiểm tra lại.")))
            .setNeutralButton(label(a,"Clear history","Xóa nhật ký"),(d,i)->journal.changes.clear());b.show();
    }
    static Map<String,Integer> numeric(JSONObject local){
        Map<String,Integer> values=new HashMap<>();
        if(local.opt(P+"strength") instanceof Integer s&&s>=1&&s<=3)values.put(P+"strength",s);
        if(local.opt(P+"from") instanceof Integer f&&local.opt(P+"to") instanceof Integer t&&hours(f,f,t)){
            values.put(P+"from",f);values.put(P+"to",t);
        }
        return values;
    }
    static Map<String,Object> changes(Map<String,?> current,String data)throws Exception{
        JSONObject root=new JSONObject(data);SettingsBackup.ParseResult parsed=SettingsBackup.parseBackupJson(root.getJSONObject("portable").toString());if(!parsed.isOk())throw new IOException();
        Map<String,Object> result=new TreeMap<>(parsed.entries);JSONObject local=root.getJSONObject("studio");result.putAll(numeric(local));
        for(String k:catalog.keySet())if(local.opt(k) instanceof Boolean b)result.put(k,b);
        for(int i=0;i<Studio.SHORTCUTS.length;i++){String k=Studio.PREFIX+"button_"+i;if(local.opt(k) instanceof Boolean b)result.put(k,b);}
        if(result.containsKey("send_original_photos"))result.putIfAbsent("default_photo_quality",Boolean.TRUE.equals(result.get("send_original_photos"))?"original":"default");
        result.entrySet().removeIf(x->Objects.equals(current.get(x.getKey()),x.getValue()));return result;
    }
    static void preview(Activity a,String ac,File file){
        io.execute(()->{try{
            if(file.length()>2097152)throw new IOException();String data=new String(java.nio.file.Files.readAllBytes(file.toPath()),java.nio.charset.StandardCharsets.UTF_8);
            SharedPreferences p=ZaxorPrefs.of(a);Map<String,?> before=p.getAll();Map<String,Object> diff=changes(before,data);StringBuilder text=new StringBuilder();
            for(String k:diff.keySet()){text.append(name(a,k));if(k.startsWith(P)&&diff.get(k) instanceof Integer n)text.append(" → ").append(n);if(diff.get(k) instanceof Boolean b)text.append(" → ").append(b?label(a,"On","Bật"):label(a,"Off","Tắt"));text.append('\n');}
            main.post(()->{if(a.isFinishing()||a.isDestroyed()||a!=ZaloEnv.topActivity(a)||!ac.equals(account())||ZaxorPrefs.isMasterPaused(a))return;
                if(diff.isEmpty()){note(a,label(a,"No differences","Không có thay đổi"));return;}
                new AlertDialog.Builder(a).setTitle(label(a,"Changes to restore · ","Thay đổi khi khôi phục · ")+diff.size()).setMessage(text.toString()).setNegativeButton(android.R.string.cancel,null)
                  .setPositiveButton(label(a,"Restore","Khôi phục"),(d,i)->{try{
                    if(!ac.equals(account())||a!=ZaloEnv.topActivity(a)||ZaxorPrefs.isMasterPaused(a)||!before.equals(p.getAll()))throw new IOException();
                    ArchiveTools.restore(p,data);note(a,label(a,"Restored. Restart Zalo.","Đã khôi phục. Mở lại Zalo."));
                  }catch(Exception ex){note(a,label(a,"Cannot restore. Check settings again.","Không thể khôi phục. Kiểm tra lại cài đặt."));}}).show();});
        }catch(Exception ex){note(a,label(a,"Cannot read snapshot","Không đọc được bản sao lưu"));}});
    }
    static List<String> overlaps(Map<String,?> p){
        ArrayList<String> out=new ArrayList<>();
        if(Boolean.TRUE.equals(p.get(P+"network"))&&(p.containsKey("default_photo_quality")||p.containsKey("send_original_photos")))out.add("network");
        if(Boolean.TRUE.equals(p.get(P+"recipient"))&&Boolean.TRUE.equals(p.get(Studio.PREFIX+"undo")))out.add("recipient");
        if(Boolean.TRUE.equals(p.get(Studio.PREFIX+"eco"))&&Boolean.TRUE.equals(p.get(Studio.PREFIX+"gif")))out.add("eco");
        if(Boolean.TRUE.equals(p.get(P+"profile"))&&Boolean.TRUE.equals(p.get(Studio.PREFIX+"guard")))out.add("profile");return out;
    }
    static String conflicts(Context c){StringBuilder out=new StringBuilder();for(String item:overlaps(ZaxorPrefs.of(c).getAll()))out.append(switch(item){
        case "network"->label(c,"Network policy overrides fixed photo quality on known networks.","Quy tắc mạng ưu tiên hơn chất lượng ảnh cố định trên mạng nhận diện được.");
        case "recipient"->label(c,"Recipient confirmation follows the countdown.","Xác nhận người nhận sau khi đếm ngược.");
        case "eco"->label(c,"Data saver already stops GIF autoplay.","Tiết kiệm dữ liệu đã tắt tự phát GIF.");
        default->label(c,"Global media confirmation covers chat profiles.","Xác nhận ảnh và tệp toàn cục đã bao gồm từng hội thoại.");}).append("\n\n");
        return out.length()==0?label(c,"No overlaps in four tested rules","Không trùng trong 4 quy tắc đã kiểm tra"):out.toString();}
    static String diagnostics(int api,int active,int count,boolean paused){return AuroraRedactor.redact("Zalo 26.12.01 · Lab E\nAndroid API "+api+"\nLab switches on = "+active+"\nOverlaps = "+count+"\nPause = "+paused+"\nEnd-to-end = MANUAL_TEST_REQUIRED");}
    static void report(Activity a){
        SharedPreferences p=ZaxorPrefs.of(a);int n=0;for(String k:catalog.keySet())if(available(k)&&p.getBoolean(k,false))n++;
        String text=diagnostics(Build.VERSION.SDK_INT,n,overlaps(p.getAll()).size(),ZaxorPrefs.isMasterPaused(a));
        new AlertDialog.Builder(a).setTitle(label(a,"Offline report","Báo cáo ngoại tuyến")).setMessage(text).setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton(label(a,"Save in Downloads","Lưu vào Tải xuống"),(d,i)->io.execute(()->{try{ArchiveTools.publish(a,text.getBytes(java.nio.charset.StandardCharsets.UTF_8),".txt","text/plain");note(a,label(a,"Saved in Download/Zalo","Đã lưu tại Download/Zalo"));}catch(Exception ex){note(a,label(a,"Export failed","Không xuất được"));}})).show();
    }
    static String sha(File file)throws Exception{
        MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new BufferedInputStream(new FileInputStream(file))){byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)md.update(buf,0,n);}
        StringBuilder b=new StringBuilder();for(byte v:md.digest())b.append(String.format(Locale.ROOT,"%02x",v&255));return b.toString();
    }
    static void info(Activity a,String title,String text){new AlertDialog.Builder(a).setTitle(title).setMessage(text).setPositiveButton(android.R.string.ok,null).show();}
    static String source(String id){return switch(id){
        case "ocr","dupes","pdf","size","backup"->"ArchiveTools.java · ChatExporter / SettingsBackup";
        case "translate"->"ComposerTools.java + ArchiveTools.java · MessageTranslator / Google Translate";
        case "undo","toolbar"->"ComposerTools.java · ConfirmSendGuard / RichTextToolbar";
        case "tint","contrast"->"Studio.java + LocalPolicy.java · ChatTextColor";
        case "quiet"->"Studio.java · OfficialAccounts";
        case "guard","recipient","bytes","profile"->"LocalPolicy.java + Studio.java · ConfirmSendGuard";
        case "network"->"LocalPolicy.java · ChatOptions / ConnectivityManager";
        case "night"->"LocalPolicy.java · NotificationPrivacyShield";
        case "vision"->"LocalPolicy.java · Android UI";
        case "copy"->"ComposerTools.java + LocalPolicy.java · ClipboardManager";
        case "history"->"Transparency.java · SharedPreferences";
        case "scripts"->"Studio.java · OCR script configuration";
        default->"Studio.java · ZaloRemoteConfig / ZaxorExtras";};}
    static void status(Activity a){
        List<String> keys=new ArrayList<>(catalog.keySet());keys.removeIf(k -> !available(k));String[] rows=new String[keys.size()];SharedPreferences p=ZaxorPrefs.of(a);
        for(int i=0;i<keys.size();i++){String k=keys.get(i);String id=catalog.get(k)[0];rows[i]=name(a,k)+"\n"+(p.getBoolean(k,false)?(ZaxorPrefs.isMasterPaused(a)?label(a,"Paused","Tạm dừng"):label(a,"On","Bật")):label(a,"Off","Tắt"))+(seen.contains(id)?label(a," · observed this session"," · đã đi qua mã trong phiên"):label(a," · not observed"," · chưa ghi nhận"));}
        new AlertDialog.Builder(a).setTitle(label(a,"Status and source","Trạng thái và nguồn mã")).setItems(rows,(d,i)->{
            String k=keys.get(i),id=catalog.get(k)[0];info(a,name(a,k),source(id)+"\n\n"+label(a,"Local addition using existing project and Android APIs. Observed does not prove delivery.","Phần bổ sung dùng giao diện sẵn có của dự án và Android. Đi qua mã chưa xác nhận kết quả cuối.")+"\n\n"+privacy(a,id)+"\n\nGPL-3.0-or-later · KazeXor\nhttps://github.com/k4z3x0r/kazexor-patches\nextensions/zalo · NOTICE · docs/PROVENANCE.md");}).show();
    }
    static String privacy(Context c,String id){return switch(id){
        case "translate"->label(c,"Selected text to Google only after approval.","Gửi chữ đã chọn đến Google sau khi xác nhận.");
        case "network"->"ACCESS_NETWORK_STATE · Wi-Fi / mobile";
        case "copy"->label(c,"Writes selected text after confirmation.","Ghi đoạn đã chọn vào bộ nhớ tạm sau xác nhận.");
        case "pdf"->label(c,"Unencrypted export in Downloads.","PDF không mã hóa ở Tải xuống.");
        case "ocr","size","dupes"->label(c,"Local files from recent records.","Tệp cục bộ từ các tin gần đây.");
        case "backup"->label(c,"App-private settings only.","Cài đặt riêng của ứng dụng.");
        default->label(c,"No additional Android permission requested by this option.","Tùy chọn này không xin thêm quyền Android.");};}
    static void pickHours(Activity a){String[] names=new String[24];for(int i=0;i<24;i++)names[i]=String.format(Locale.ROOT,"%02d:00",i);
        new AlertDialog.Builder(a).setTitle(label(a,"Start hour","Giờ bắt đầu")).setItems(names,(d,f)->new AlertDialog.Builder(a).setTitle(label(a,"End hour","Giờ kết thúc")).setItems(names,(x,t)->{
            if(t==f){note(a,label(a,"Choose different hours","Chọn hai giờ khác nhau"));return;}ZaxorPrefs.of(a).edit().putInt(P+"from",f).putInt(P+"to",t).apply();note(a,names[f]+" – "+names[t]);}).show()).show();}
    static void action(LinearLayout box,Context c,boolean dark,String title,java.util.function.Consumer<Activity> go){Studio.button(box,c,dark,title,()->{Activity a=ZaloEnv.topActivity(c);if(a!=null)go.accept(a);});}
    static void rows(LinearLayout box,Context c,SharedPreferences prefs,boolean dark,String lang){
        journal.attach(prefs);ZaloUi.addGroup(box,c,tr(lang,"Privacy and accessibility","Quyền riêng tư và trợ năng"),dark);
        for(String[] o:OPTIONS)row(box,c,prefs,dark,lang,P+o[0],o[1],o[2],o[3],o[4]);
        if(available("lab901e_night")) action(box,c,dark,tr(lang,"Choose privacy hours","Chọn giờ riêng tư"),Transparency::pickHours);
        if(available("lab901e_contrast")) action(box,c,dark,tr(lang,"Choose bubble contrast","Chọn độ tương phản"),a->new AlertDialog.Builder(a).setTitle(label(a,"Contrast","Độ tương phản")).setItems(new String[]{"20%","40%","60%"},(d,i)->ZaxorPrefs.of(a).edit().putInt(P+"strength",i+1).apply()).show());
        ZaloUi.addGroup(box,c,tr(lang,"X0R Transparency Center","Trung tâm minh bạch X0R"),dark);
        action(box,c,dark,tr(lang,"History and undo","Nhật ký và hoàn tác"),Transparency::history);
        action(box,c,dark,tr(lang,"Check overlaps","Kiểm tra xung đột"),a->info(a,label(a,"Overlaps","Thiết lập chồng nhau"),conflicts(a)));
        action(box,c,dark,tr(lang,"Status and source","Trạng thái và nguồn mã"),Transparency::status);
        action(box,c,dark,tr(lang,"Preview offline report","Xem trước báo cáo ngoại tuyến"),Transparency::report);
        action(box,c,dark,"SHA-256 · APK 26.12.01",a->io.execute(()->{try{String hash=sha(new File(a.getApplicationInfo().sourceDir));main.post(()->{if(!a.isDestroyed()&&!a.isFinishing()&&a==ZaloEnv.topActivity(a))info(a,"SHA-256 · APK",hash);});}catch(Exception ex){note(a,label(a,"Read failed","Không đọc được APK"));}}));
        if(onHere(c,"vision")){hit("vision");box.post(()->enlarge(box));}
    }
}
